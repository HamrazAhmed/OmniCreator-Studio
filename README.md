# OmniCreator Studio

**OmniCreator Studio** is a local-first Android workspace built for solo content creators and small digital agencies who manage **multiple AI accounts** (ChatGPT, Claude, Gemini, Perplexity), **multiple social media channels** (TikTok, Instagram, Facebook, YouTube), and **separate brand niches**—all from one organized, encrypted app.

---

## What Is This App & What Is Its Purpose?

When you run more than one brand or content page (for example, a *Tech & AI* channel alongside a *Finance* channel), workflow chaos sets in quickly:
- You forget **which AI account and prompt** generated a specific script.
- You constantly log in and out of **different TikTok/Instagram/YouTube accounts** in the same browser.
- Your drafts live in scattered notes with no clear status (`Idea` vs. `Scripted` vs. `Published`).

**OmniCreator Studio solves that by combining four tools into one private Android app:**
1. **Account Registry:** Keep an organized directory of your AI subscriptions and social channels (metadata only—no passwords or OAuth tokens stored).
2. **Script & Prompt Attribution:** Write scripts with structured **Hook / Body / CTA** sections linked directly to the AI account, prompt, niche, and target channel that produced them.
3. **Isolated Niche Containers:** Group channels into **Niches** and open TikTok, Instagram, Facebook, or YouTube inside a sandboxed WebView that swaps and AES-256-encrypts cookies per niche—so accounts stay separated.
4. **Encrypted Backup Vault:** Automatically snapshot your scripts, accounts, and encrypted sessions into a passphrase-protected AES-256-GCM vault file (locally or via Android Storage Access Framework / Google Drive).

---

## Core Capabilities

- **Home Dashboard:** Pipeline breakdown (`IDEA` -> `SCRIPTED` -> `RECORDED` -> `PUBLISHED`), summary stats, and 1-tap quick launch into any niche's platform workspace.
- **Scripts Hub:** Multi-criteria filtering by search text, AI account, niche, platform, and production stage.
- **AI & Social Directory:** Track AI tools (provider, email, persona, plan) and social handles (platform, region, niche) plus 1-tap launch into AI web portals (`chatgpt.com`, `claude.ai`, `gemini.google.com`, `perplexity.ai`).
- **Niche Vault Hub:** Per-niche WebView containers with isolated cookie restoration, an expandable in-screen script teleprompter drawer, and one-tap **Copy Hook / Body / CTA / Mark Published** actions.
- **Dual-Layer Encryption:** Hardware-backed **Android Keystore (`AES-256-GCM`)** for live session cookies on-device, paired with **PBKDF2-HMAC-SHA256** encrypted portable backups for moving between devices.

---

## Tech Stack

- **Language & UI:** Kotlin, Jetpack Compose, Material 3 (Dark/Light studio theme)
- **Persistence:** Room SQLite (`4` entities, `4` DAOs), Kotlin Coroutines & `StateFlow`
- **Security:** `AndroidKeyStore` (`AES/GCM/NoPadding`), `PBKDF2WithHmacSHA256`, `allowBackup="false"`, hardened WebView settings
- **Architecture & System Design:** See **[SYSTEM_DESIGN.md](SYSTEM_DESIGN.md)** (and [ARCHITECTURE.md](ARCHITECTURE.md)) for full diagrams, encryption specs, database ER schemas, and execution flows.

---

## Running Locally

### Prerequisites
- [Android Studio](https://developer.android.com/studio) (Ladybug or newer)
- Android SDK 36 / JDK 11+
- Android device or emulator (API 24+)

### Steps
1. **Clone the repository:**
   ```bash
   git clone https://github.com/HamrazAhmed/OmniCreator-Studio.git
   cd OmniCreator-Studio
   ```
2. **Optional environment config:** Copy `.env.example` to `.env` if you want to supply your own optional `GEMINI_API_KEY`. *(The app builds and runs completely offline without any API key or `google-services.json`.)*
3. **Build and run:**
   ```bash
   ./gradlew installDebug
   ```
   Or open the folder in Android Studio and click **Run**.

---

## Documentation

- **[SYSTEM_DESIGN.md](SYSTEM_DESIGN.md)** — Full technical architecture, component diagrams, dual-layer cryptography design, database ER diagram, sequence flows, and security trade-offs.
- **[ARCHITECTURE.md](ARCHITECTURE.md)** — High-level architecture reference and security hardening log.
- **[USER_MANUAL.md](USER_MANUAL.md)** — Step-by-step end-user guide.

---

## License

Licensed under the [MIT License](LICENSE).
