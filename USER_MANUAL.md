# User Manual — OmniCreator Studio

Welcome to **OmniCreator Studio**! This guide walks you through managing your multi-account AI content creation workflow: registering AI model logins, writing scripts with full attribution, organizing social channels into niche workspaces, and publishing content through isolated, encrypted platform containers.

---

## 1. Quick Start

1. **Open the App:** Tap the OmniCreator Studio icon on your Android device.
2. **Dashboard Loads Automatically:** You'll see the command center with starter data (sample AI accounts, social channels, niche profiles, and scripts) preloaded for reference.
3. **No Account or API Key Required:** The app runs fully offline. Firebase AI integration is optional.
4. **Set Your Vault Passphrase:** Tap the green **"Google Drive Sync"** badge in the top bar → set a strong passphrase to protect your encrypted backups.

---

## 2. The 3-Step Content Creation Workflow

The dashboard shows a visual workflow strip guiding you through the complete process:

```text
Step 1: Register your AI Logins (Claude, ChatGPT, Gemini)
  ↓
Step 2: Write scripts attributed to those AI accounts
  ↓
Step 3: Open your Niche Vault, log into the social platform, and publish
```

---

## 3. Feature Walkthrough

### Tab 1: Dashboard (Home)

Your command center showing:
- **Production Pipeline Bar:** Visual breakdown of scripts by stage — `Ideas`, `Scripted`, `Recorded`, `Published`. Tap any stage to filter.
- **Quick-Launch Niche Cards:** Each niche (e.g., *Tech & AI Empire — USA*) shows 4 platform pills (IG, FB, TT, YT). Tap any pill to instantly jump into that platform's isolated login container.
- **Recent Scripts & Attribution:** See your 3 most recent scripts with their AI model source, niche target, and current status.

---

### Tab 2: Scripts & Attribution

**Creating a New Script:**
1. Tap **"+ New Script"** (from Dashboard or Scripts tab).
2. Fill in:
   - **Title:** e.g., *"3 Secret AI Tools You Need in 2026"*
   - **Hook:** The first line viewers see (the scroll-stopper).
   - **Body:** The main content and talking points.
   - **Call to Action:** e.g., *"Comment 'TOOLS' and I'll DM you the links!"*
   - **Prompt Used:** The exact AI prompt that generated this script.
3. **Attribute the Source:**
   - Select the **AI Account** that wrote it (e.g., *Claude 3.5 Sonnet — creator.tier1@example.com*).
   - Select the **Niche** it belongs to (e.g., *Tech & AI Empire*).
   - Select the **Target Social Account** (e.g., *@tech_ai_usa on TikTok*).
4. Set the **Status:** `IDEA` → `SCRIPTED` → `RECORDED` → `PUBLISHED`.
5. Tap **Save**.

**Filtering Scripts:**
- Use the search bar or the filter chips (by AI account, niche, platform, or status) to find specific scripts.
- Tap **"Reset Filters"** to clear all active filters.

---

### Tab 3: AI & Social Accounts

**AI Model Accounts:**
- Register every AI model login you use: **ChatGPT**, **Claude**, **Gemini**, **Perplexity**, etc.
- Record the Gmail email associated with each account, subscription tier (Free / Plus / Pro / Team), and the persona or purpose (e.g., *"High viral retention hooks"*).
- Tap **"Open in Workspace"** to launch the AI provider's web interface inside a sandboxed WebView.

**Social Accounts:**
- Register your social media channels (TikTok handles, Instagram pages, YouTube channels, Facebook pages).
- Tag each with its target region (USA, UK, Global) and content niche.

---

### Tab 4: Niche Vault Hub (Sandboxed Workspaces)

This is the core power feature. Each niche workspace groups 4 social platform containers with fully isolated, encrypted sessions.

**Step 1: Select or Create a Niche**
- Tap an existing niche card (e.g., *"Tech & AI Empire — USA"*) or tap **"+ New Niche"**.
- Configure the niche name, target region, description, and the 4 platform handles (@tiktok, @instagram, @facebook, @youtube).

**Step 2: Open a Platform Container**
- Tap any of the 4 platform tiles (Instagram, Facebook, TikTok, YouTube).
- A full-screen sandboxed WebView opens, loading that platform's website.

**Step 3: Log In and Save Your Session**
- Log into the platform normally inside the WebView.
- Once logged in, tap the **green Save button** in the top bar.
- Your session cookies are **encrypted with AES-256-GCM** using the Android Hardware Keystore and stored locally.
- Next time you open this container, your session is automatically restored — no need to log in again.

**Clearing a Session:**
- Tap the **red Delete button** in the container header to wipe the encrypted session for that specific niche + platform combination.

**Session Isolation:**
- Your *Tech & AI Empire* TikTok session is completely separate from your *Finance & Solopreneur* TikTok session. Cookies never cross between niches.

---

## 4. Encrypted Backup & Restore

1. Tap the green **"Google Drive Sync"** badge in the top-right corner.
2. **Set a Vault Passphrase:** Enter a strong passphrase that you will remember. This encrypts your backup with AES-256-GCM + PBKDF2.
3. **Link a Backup File (Optional):** Tap "Link Auto-Backup" to select a file location on your phone or Google Drive folder.
4. **Manual Sync:** Tap "Sync Now" to trigger an immediate encrypted backup.
5. **Restore from Backup:** Select a backup file and enter your passphrase to restore all scripts, AI accounts, social channels, niche profiles, and re-encrypted session cookies onto a new device.

---

## 5. Dark Mode & Light Mode

Tap the **Sun/Moon icon** in the top-right corner to toggle between dark and light studio themes. The dark theme is enabled by default for a professional studio feel.

---

## 6. Important Security Notes

- **Sessions are hardware-encrypted:** Even if someone copies the database file off your phone, the session cookies cannot be decrypted without the same hardware device.
- **Backups are passphrase-encrypted:** Portable AES-256-GCM encryption with PBKDF2 key derivation. Without your passphrase, the backup file is useless.
- **No passwords stored:** OmniCreator Studio never asks for or stores social media passwords or OAuth tokens. Session cookies are captured only after you manually log in inside the sandbox.
- **Set a strong vault passphrase** — the default passphrase is a known placeholder and should be changed immediately.
