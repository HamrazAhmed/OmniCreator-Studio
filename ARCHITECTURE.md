# Architecture & Technical Design — OmniCreator Studio

## 1. Architectural Overview

**OmniCreator Studio** is a security-first, offline-capable Android application that serves as a multi-account content creator command center. It manages AI model accounts, social media channel identities, content scripts with full attribution, and isolated per-niche social platform sessions — all protected by hardware-backed AES-256-GCM encryption.

### Design Principles
- **Encryption-First Storage:** All sensitive session data (platform cookies) is encrypted via the Android Hardware Keystore before touching Room SQLite.
- **Multi-Identity Isolation:** Each content niche maintains its own sandboxed WebView sessions, preventing cookie leakage between social identities.
- **Full Attribution Chain:** Every script records which AI model, email account, prompt, niche, and social channel produced it.
- **Portable Encrypted Backups:** PBKDF2-derived AES-256-GCM encryption ensures backups can be restored on any device without hardware-bound keys.

---

## 2. System Architecture Diagram

```mermaid
flowchart TD
    subgraph UI ["Jetpack Compose UI Layer"]
        MA[MainActivity]
        Dashboard[Dashboard Screen]
        Scripts[Scripts & Attribution Screen]
        Accounts[AI & Social Accounts Screen]
        Sandbox[Niche Vault Hub & Sandboxed WebViews]
    end

    subgraph State ["ViewModel & State Layer"]
        VM[CreatorViewModel]
        Filters["Script Filters (query, AI, niche, platform, status)"]
        NicheState["Niche Selection & Active Platform State"]
        BackupState["Backup URI, Passphrase, Drive Email State"]
    end

    subgraph Data ["Repository & Persistence Layer"]
        Repo[CreatorRepository]
        DB[(AppDatabase - Room SQLite)]
        ScriptDao[ScriptProjectDao]
        AiDao[AiModelAccountDao]
        SocialDao[SocialAccountDao]
        NicheDao[NicheProfileDao]
    end

    subgraph Security ["Security & Encryption Layer"]
        SV[SecurityVault]
        HWKeystore["Android Hardware Keystore (TEE)"]
        PBKDF2["PBKDF2WithHmacSHA256 Key Derivation"]
        BVM[BackupVaultManager]
    end

    MA --> VM
    Dashboard --> VM
    Scripts --> VM
    Accounts --> VM
    Sandbox --> VM

    VM --> Filters
    VM --> NicheState
    VM --> BackupState
    VM --> Repo
    VM --> SV

    Repo --> ScriptDao --> DB
    Repo --> AiDao --> DB
    Repo --> SocialDao --> DB
    Repo --> NicheDao --> DB

    SV --> HWKeystore
    SV --> PBKDF2
    BVM --> SV
    VM --> BVM
```

---

## 3. Encryption Architecture

The app uses a **dual-layer encryption model**: hardware-bound encryption for live session data and portable passphrase-derived encryption for backups.

```mermaid
sequenceDiagram
    autonumber
    actor User
    participant WebView as Sandboxed WebView (e.g. TikTok)
    participant VM as CreatorViewModel
    participant SV as SecurityVault
    participant HW as Android Hardware Keystore (TEE)
    participant DB as Room SQLite

    User->>WebView: Logs into TikTok inside niche sandbox
    User->>WebView: Taps "Save & Encrypt Session"
    WebView->>VM: saveEncryptedSession(nicheId, "tiktok", rawCookies)
    VM->>SV: encrypt(rawCookies)
    SV->>HW: AES-256-GCM encrypt with hardware-bound key
    HW-->>SV: IV + ciphertext
    SV-->>VM: Base64(IV || ciphertext)
    VM->>DB: UPDATE niche_profiles SET tiktokEncryptedSession = encrypted

    Note over User,DB: On next launch, cookies are decrypted and injected into a clean WebView

    User->>WebView: Opens TikTok sandbox again
    VM->>DB: SELECT tiktokEncryptedSession FROM niche_profiles
    DB-->>VM: encrypted blob
    VM->>SV: decrypt(encryptedBlob)
    SV->>HW: AES-256-GCM decrypt
    HW-->>SV: rawCookies
    SV-->>VM: plaintext cookies
    VM->>WebView: resetAndRestoreIsolatedCookies(url, cookies)
    WebView-->>User: TikTok loads with saved session
```

### Backup Encryption (Portable)

```mermaid
sequenceDiagram
    autonumber
    actor User
    participant VM as CreatorViewModel
    participant BVM as BackupVaultManager
    participant SV as SecurityVault
    participant FS as Internal Storage / Drive URI

    User->>VM: triggerManualBackupSync()
    VM->>BVM: createEncryptedBackupPayload(scripts, aiAccounts, socials, niches, passphrase)
    BVM->>SV: decrypt each niche's hardware-bound cookies
    SV-->>BVM: raw cookies (plaintext in memory only)
    BVM->>BVM: Serialize all data to JSON
    BVM->>SV: encryptPortable(jsonPayload, passphrase)
    SV->>SV: Generate random 16-byte salt + 12-byte IV
    SV->>SV: PBKDF2WithHmacSHA256(passphrase, salt, 12000 iterations) → 256-bit AES key
    SV->>SV: AES-256-GCM encrypt JSON payload
    SV-->>BVM: Base64(salt || IV || ciphertext)
    BVM->>FS: Write JSON wrapper with cipher metadata + encrypted payload
    FS-->>User: Backup saved to internal storage and/or linked Drive URI
```

---

## 4. Database Schema

```mermaid
erDiagram
    AiModelAccountEntity {
        long id PK
        string provider
        string accountEmail
        string accountLabel
        string purposeOrPersona
        string subscriptionTier
        string notes
        long createdAt
    }

    SocialAccountEntity {
        long id PK
        string platform
        string handle
        string displayName
        string targetRegion
        string niche
        string notes
        long createdAt
    }

    NicheProfileEntity {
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

    ScriptProjectEntity {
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

    AiModelAccountEntity ||--o{ ScriptProjectEntity : "produces"
    NicheProfileEntity ||--o{ ScriptProjectEntity : "targets"
    SocialAccountEntity ||--o{ ScriptProjectEntity : "publishes to"
```

---

## 5. Security Hardening Applied

| Vulnerability | Severity | Fix Applied |
| :--- | :---: | :--- |
| `SecurityVault.encrypt()` silently fell back to plaintext Base64 on failure | **Critical** | Changed to `throw e` — encryption must never silently produce unencrypted output. |
| `SecurityVault.decrypt()` silently fell back to raw Base64 decode on failure | **High** | Changed to return empty string with stack trace — prevents returning unencrypted data as "decrypted". |
| Hardcoded shared passphrase `"OmniCreatorDefaultVaultKey2026"` used if user never sets one | **High** | Replaced with dynamic high-entropy UUID key generation per device, saved in encrypted preferences, while maintaining backwards-compatible decryption for legacy backups. |
| Overly permissive WebView file and content provider access | **High** | Explicitly set `settings.allowFileAccess = false` and `settings.allowContentAccess = false` across all WebView instances to prevent local file theft. |
| Unrestricted URL loading in Google Drive Login WebView | **Medium** | Restricted `shouldOverrideUrlLoading` to trusted Google authentication and drive origins (`*.google.com`, `*.googleusercontent.com`, `*.gstatic.com`). |
| Insecure ADB Backup Flag in Manifest | **Medium** | Set `android:allowBackup="false"` to prevent unauthenticated database and session extraction via ADB. |
| `fallbackToDestructiveMigration()` in Room database | **Medium** | Acceptable for v1 dev iterations but should be replaced with proper migration scripts before production release. |
| Debug signing config referenced `debug.keystore` that doesn't exist | **Build Blocker** | Made conditional: falls back to default Android SDK debug keystore if file is absent. |
| `.gitignore` was minimal — missing APK, AAB, zip, Firebase config exclusions | **High** | Fully hardened with comprehensive exclusion rules. |
