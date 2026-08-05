# System Design — OmniCreator Studio

**OmniCreator Studio** is a local-first Android workspace for managing multiple AI model accounts, multi-brand social media channels, attributed content scripts, and isolated platform WebView sessions under dual-layer AES-256-GCM cryptography.

---

## 1. System Goals & Design Principles

1. **Multi-Brand / Multi-Niche Isolation:** Creators running distinct brand verticals (e.g., *Tech & AI* vs. *Finance & Solopreneur*) need separate TikTok, Instagram, Facebook, and YouTube logins without cross-contamination in a single shared browser.
2. **Full Content Attribution:** Every script records the exact AI provider, account email, prompt, niche, target handle, and lifecycle stage (`IDEA` -> `SCRIPTED` -> `RECORDED` -> `PUBLISHED`).
3. **Zero Plaintext Secret Storage:** The app stores zero social passwords or OAuth tokens. Live session cookies are encrypted with hardware-bound keys (`AndroidKeyStore`), and portable backups use passphrase-derived keys (`PBKDF2WithHmacSHA256`).
4. **Offline-First Reactivity:** All local data lives in Room SQLite (`omni_creator_db`) and streams to Jetpack Compose via Kotlin `StateFlow` with reactive filtering and background auto-sync.

---

## 2. High-Level Architecture

The application follows **Unidirectional Data Flow (UDF)** across four primary layers:

```mermaid
flowchart TD
    subgraph UI ["Jetpack Compose UI Layer"]
        MA["MainActivity (OmniCreatorApp)"]
        Dash["DashboardScreen"]
        Scripts["ScriptsScreen"]
        Accounts["AccountsScreen"]
        Sandbox["SandboxWorkspaceScreen"]
        Dialogs["CRUD & BackupVaultDialog"]
    end

    subgraph VM ["State & Orchestration Layer"]
        CVM["CreatorViewModel"]
        FilterStream["Reactive 5-Way Filter (combine)"]
        SyncWatcher["Background Auto-Sync Watcher"]
    end

    subgraph Data ["Persistence Layer (Room v3)"]
        Repo["CreatorRepository"]
        DB[("AppDatabase: omni_creator_db")]
        S_Dao["ScriptProjectDao"]
        A_Dao["AiModelAccountDao"]
        Soc_Dao["SocialAccountDao"]
        N_Dao["NicheProfileDao"]
    end

    subgraph Security ["Security & Cloud Durability Layer"]
        SV["SecurityVault"]
        KS["AndroidKeyStore (TEE)"]
        PBKDF2["PBKDF2WithHmacSHA256"]
        BVM["BackupVaultManager"]
        SAF["SAF URI / Internal Cloud Snapshot"]
    end

    MA --> Dash & Scripts & Accounts & Sandbox & Dialogs
    MA --> CVM
    CVM --> FilterStream & SyncWatcher
    CVM --> Repo
    Repo --> S_Dao & A_Dao & Soc_Dao & N_Dao --> DB
    CVM --> SV & BVM
    SV --> KS & PBKDF2
    BVM --> SV & SAF
```

### Layer Responsibilities

| Layer | Key Classes | Responsibility |
|---|---|---|
| **UI (`ui/`)** | `MainActivity`, `DashboardScreen`, `ScriptsScreen`, `AccountsScreen`, `SandboxWorkspaceScreen`, `BackupVaultDialog` | Renders Material 3 views, hosts isolated Android `WebView`s, captures user actions, and observes `StateFlow` streams via `collectAsStateWithLifecycle()`. |
| **ViewModel (`viewmodel/`)** | `CreatorViewModel` | Holds reactive filter/workspace state, orchestrates Room CRUD on `viewModelScope`, encrypts/decrypts WebView cookies, and triggers background encrypted backups. |
| **Data (`data/`)** | `AppDatabase`, `CreatorRepository`, 4 DAOs, 4 Entities | Manages offline SQLite persistence (`omni_creator_db`, Room v3) and seeds initial demo profiles on first launch. |
| **Security (`security/`)** | `SecurityVault`, `BackupVaultManager` | Implements hardware-bound AES-256-GCM session encryption, PBKDF2 portable vault encryption, per-device UUID passphrase generation, and SAF/internal snapshot persistence. |

---

## 3. Domain Model & Database Schema

`AppDatabase` stores four Room tables. `ScriptProjectEntity` uses nullable foreign-key references alongside denormalized display columns (`aiModelAccountEmail`, `aiProvider`, `nicheName`, `targetSocialHandle`) so list filtering and card rendering execute with zero SQL join overhead.

```mermaid
erDiagram
    ai_model_accounts {
        long id PK
        string provider
        string accountEmail
        string accountLabel
        string purposeOrPersona
        string subscriptionTier
        string notes
        long createdAt
    }

    social_accounts {
        long id PK
        string platform
        string handle
        string displayName
        string targetRegion
        string niche
        string notes
        long createdAt
    }

    niche_profiles {
        long id PK
        string nicheName
        string targetRegion
        string description
        string tiktokHandle
        string tiktokEncryptedSession
        long tiktokLastLoginTime
        string instagramHandle
        string instagramEncryptedSession
        long instagramLastLoginTime
        string facebookHandle
        string facebookEncryptedSession
        long facebookLastLoginTime
        string youtubeHandle
        string youtubeEncryptedSession
        long youtubeLastLoginTime
        long createdAt
        long updatedAt
    }

    script_projects {
        long id PK
        string title
        string hook
        string body
        string callToAction
        string promptUsed
        long aiModelAccountId FK
        string aiModelAccountEmail
        string aiProvider
        long nicheId FK
        string nicheName
        long targetSocialAccountId FK
        string targetSocialHandle
        string targetPlatform
        string status
        string tags
        long createdAt
        long updatedAt
    }

    ai_model_accounts ||--o{ script_projects : "attributed_to"
    niche_profiles ||--o{ script_projects : "scoped_to"
    social_accounts ||--o{ script_projects : "targeted_at"
```

---

## 4. Core Capabilities & Technical Mechanics

### 4.1 Reactive Script Filtering & Production Pipeline
`CreatorViewModel` combines five independent `MutableStateFlow` inputs (`searchQuery`, `filterAiAccountId`, `filterNicheId`, `filterPlatform`, `filterStatus`) with the live `scripts` Room stream using `kotlinx.coroutines.flow.combine`:
- Full-text substring matching runs across `title`, `hook`, `body`, `aiModelAccountEmail`, `nicheName`, and `targetSocialHandle`.
- Pipeline stages track progression across `IDEA` -> `SCRIPTED` -> `RECORDED` -> `PUBLISHED`, reflected on the `DashboardScreen` summary counters and status progress bar.

### 4.2 Per-Niche WebView Session Isolation
Android shares a single process-wide `CookieManager` across WebViews. To isolate accounts per **Niche + Platform** pair (e.g., *Niche A TikTok* vs. *Niche B TikTok*):
1. Before loading a container in `ActivePlatformWebViewContainer`, `LaunchedEffect(niche.id, platform)` pauses WebView creation (`isSessionReady = false`).
2. `CreatorViewModel.getDecryptedSession()` decrypts that specific `(niche, platform)` cookie blob from Room using `SecurityVault.decrypt()`.
3. `resetAndRestoreIsolatedCookies()` asynchronously removes all active cookies via `CookieManager.removeAllCookies()`, clears DOM storage via `WebStorage.getInstance().deleteAllData()`, injects only the decrypted cookies for the target origin (`tiktok.com`, `instagram.com`, `business.facebook.com`, or `studio.youtube.com`), and flushes to disk.
4. Once `isSessionReady = true`, the hardened `WebView` renders (`allowFileAccess = false`, `allowContentAccess = false`, `javaScriptEnabled = true`, `domStorageEnabled = true`).
5. On page load completion (`onPageFinished`) or manual **Save**, updated cookies are read from `CookieManager`, encrypted via `SecurityVault.encrypt()`, and written back to that niche's column in `niche_profiles`.

### 4.3 Embedded Teleprompter & AI Web Workspaces
- **In-Workspace Teleprompter Drawer:** Inside any active social platform WebView, the workspace resolves the highest-priority unpublished script matching `(nicheId, platform)` and exposes an expandable drawer with **Copy Hook**, **Copy Body**, **Copy CTA**, **Copy All**, and **Mark Published**.
- **AI Portal Launcher (`ActiveAiWebContainer`):** Opens `chatgpt.com`, `claude.ai`, `gemini.google.com`, or `perplexity.ai` with a single-tap button to copy the registered AI account email and a **Save Script** shortcut to capture generated output straight into Room.

### 4.4 Dual-Layer Cryptographic Architecture
Two separate AES-256-GCM encryption schemes handle **device-local speed** vs. **cross-device portability**:

| Aspect | Layer 1: Live Session Storage | Layer 2: Portable Vault Backups |
|---|---|---|
| **Class / Method** | `SecurityVault.encrypt()` / `decrypt()` | `SecurityVault.encryptPortable()` / `decryptPortable()` |
| **Key Source** | `AndroidKeyStore` symmetric AES key (`OmniCreatorSessionVaultKey_v1`) | `PBKDF2WithHmacSHA256` (`12,000` iterations, 256-bit key) |
| **Cipher** | `AES/GCM/NoPadding` (128-bit tag) | `AES/GCM/NoPadding` (128-bit tag) |
| **Salt / IV** | Randomized Keystore IV (12 bytes) | Random 16-byte `SecureRandom` salt + 12-byte IV |
| **Wire Format** | `Base64(IV \|\| ciphertext)` | `Base64(salt \|\| IV \|\| ciphertext)` |
| **Failure Mode** | Encrypt throws exception (fail-closed); decrypt returns `""` | Throws on invalid payload or wrong passphrase (GCM auth tag mismatch) |

> **Why two layers?** `AndroidKeyStore` keys cannot be exported off the device hardware. During backup creation (`BackupVaultManager.createEncryptedBackupPayload`), cookies are decrypted in memory using the local Keystore and immediately re-encrypted inside the portable PBKDF2 JSON container (`AES-256-GCM-PBKDF2`). On restore to a new phone, the process runs in reverse and re-seals every cookie into the new device's Keystore.

### 4.5 Auto-Sync Backup & Google Drive Integration
- **Automatic Change Detection:** A background coroutine on `Dispatchers.IO` observes `combine(scripts, aiAccounts, socialAccounts, nicheProfiles, linkedBackupUri)` and automatically writes an encrypted snapshot whenever content changes.
- **Storage Targets (`BackupVaultManager`):**
  1. Internal cloud-backed snapshot (`filesDir/omnicreator_google_drive_cloud_vault.json`) + `BackupManager.dataChanged()` notification.
  2. Any user-selected **Storage Access Framework (SAF)** URI (such as a linked Google Drive file) persisted via `takePersistableUriPermission`.
- **Per-Device Default Vault Key:** If the user has not entered a custom passphrase, `getVaultPassphrase()` generates a device-unique random UUID, encrypts it with `SecurityVault`, and stores it in `SharedPreferences` (`omni_creator_backup_prefs`).
- **Google Drive Web Session:** Inside `BackupVaultDialog`, an optional Drive sign-in WebView restricts navigation exclusively to `*.google.com`, `*.googleusercontent.com`, and `*.gstatic.com`.

---

## 5. End-to-End Execution Flows

### 5.1 Niche Platform Sandbox Session Switch

```mermaid
sequenceDiagram
    autonumber
    actor Creator
    participant UI as SandboxWorkspaceScreen
    participant VM as CreatorViewModel
    participant SV as SecurityVault / Keystore
    participant DB as Room (niche_profiles)
    participant CM as Android CookieManager / WebView

    Creator->>UI: Selects Niche + Platform (e.g., TikTok)
    UI->>VM: getDecryptedSession(niche, "tiktok")
    VM->>SV: decrypt(tiktokEncryptedSession)
    SV-->>VM: decryptedCookieString
    UI->>CM: removeAllCookies() + deleteAllData()
    UI->>CM: setCookie(origin, decryptedCookieString) + flush()
    UI->>CM: WebView.loadUrl("https://www.tiktok.com")
    CM-->>UI: onPageFinished(url)
    UI->>CM: getCookie(url)
    UI->>VM: saveEncryptedSession(niche.id, "tiktok", cookies)
    VM->>SV: encrypt(cookies)
    SV-->>VM: Base64(IV || ciphertext)
    VM->>DB: updateNicheProfile(tiktokEncryptedSession)
```

### 5.2 Encrypted Backup & Cross-Device Restore

```mermaid
sequenceDiagram
    autonumber
    actor Creator
    participant VM as CreatorViewModel
    participant BVM as BackupVaultManager
    participant SV as SecurityVault
    participant Store as SAF Drive URI / Internal Snapshot
    participant Repo as CreatorRepository

    Note over Creator,Store: Backup Flow (Auto-Sync or Manual)
    Creator->>VM: Data modified or manual sync triggered
    VM->>BVM: createEncryptedBackupPayload(data, passphrase)
    BVM->>SV: decrypt() each niche platform cookie
    BVM->>SV: encryptPortable(fullJson, passphrase)
    SV-->>BVM: Base64(salt || IV || ciphertext)
    BVM->>Store: Write JSON wrapper (cipher metadata + payload)

    Note over Creator,Repo: Restore Flow (Same or New Device)
    Creator->>VM: Pick backup URI + enter passphrase
    VM->>BVM: parseEncryptedBackupPayload(fileContent, passphrase)
    BVM->>SV: decryptPortable(payload, passphrase)
    SV-->>BVM: Verified JSON plaintext
    BVM->>SV: encrypt() cookies into target device Keystore
    BVM-->>VM: DecryptedBackupBundle
    VM->>Repo: restoreAllFromBackup(...)
```

---

## 6. Security Controls & Architectural Trade-Offs

### Hardened Controls in Place
- **`android:allowBackup="false"`** in `AndroidManifest.xml` prevents unencrypted ADB extraction of `omni_creator_db` and preferences.
- **`allowFileAccess = false` & `allowContentAccess = false`** disabled across all `WebView` instances.
- **Origin Whitelisting** in the Google Drive backup WebView rejects navigation outside `*.google.com`, `*.googleusercontent.com`, and `*.gstatic.com`.
- **Fail-Closed Cryptography** ensures encryption exceptions abort the operation rather than persisting plaintext.

### Known Trade-Offs & Future Enhancements
1. **Sequential Cookie Isolation:** Because Android's `CookieManager` is a singleton per app process, switching between two niches clears and swaps cookies cleanly one container at a time rather than supporting split-screen simultaneous sessions.
2. **Room Migrations:** `AppDatabase` currently uses `.fallbackToDestructiveMigration()` (v3); production updates that alter table schemas should supply explicit `Migration(3, 4)` objects.
3. **Key Derivation Cost:** `PBKDF2_ITERATIONS` is set to `12,000` for fast UI responsiveness on older devices; future releases can bump this parameter in `SecurityVault` for higher brute-force resistance on modern hardware.
