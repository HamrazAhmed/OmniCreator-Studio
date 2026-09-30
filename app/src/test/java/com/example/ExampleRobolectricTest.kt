package com.example

import android.content.Context
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import com.example.data.entity.AiModelAccountEntity
import com.example.data.entity.NicheProfileEntity
import com.example.data.entity.ScriptProjectEntity
import com.example.data.entity.SocialAccountEntity
import com.example.security.BackupVaultManager
import com.example.security.SecurityVault
import com.example.security.WebViewSecurityPolicy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("OmniCreator Studio", appName)
    }

    @Test
    fun `portable encrypted google drive backup and restore roundtrip`() {
        val scripts = listOf(
            ScriptProjectEntity(
                id = 10L,
                title = "AI Workflow Secret",
                hook = "Stop writing scripts manually",
                body = "Use multi-account attribution.",
                callToAction = "Follow for more",
                promptUsed = "Write a viral hook",
                aiModelAccountId = 1L,
                aiModelAccountEmail = "creator.us@example.com",
                aiProvider = "ChatGPT",
                nicheId = 2L,
                nicheName = "Tech & AI Empire",
                targetSocialAccountId = 3L,
                targetSocialHandle = "@techpulse.us",
                targetPlatform = "TikTok",
                status = "SCRIPTED",
                tags = "AI,Tech"
            )
        )
        val aiAccounts = listOf(
            AiModelAccountEntity(
                id = 1L,
                provider = "ChatGPT",
                accountEmail = "creator.us@example.com",
                accountLabel = "USA Tech GPT",
                purposeOrPersona = "Viral scripts",
                subscriptionTier = "Plus / Pro",
                notes = "Primary account"
            )
        )
        val socialAccounts = listOf(
            SocialAccountEntity(
                id = 3L,
                platform = "TikTok",
                handle = "@techpulse.us",
                displayName = "TechPulse US",
                targetRegion = "USA",
                niche = "Tech",
                notes = "Main channel"
            )
        )
        val niches = listOf(
            NicheProfileEntity(
                id = 2L,
                nicheName = "Tech & AI Empire",
                targetRegion = "USA",
                description = "USA Tech channels",
                tiktokHandle = "@techpulse.us",
                instagramHandle = "@techpulse.ig",
                facebookHandle = "@techpulse.fb",
                youtubeHandle = "@techpulse.yt"
            )
        )

        val passphrase = "MySecretDriveVaultKey2026"
        val payload = BackupVaultManager.createEncryptedBackupPayload(
            scripts = scripts,
            aiAccounts = aiAccounts,
            socialAccounts = socialAccounts,
            nicheProfiles = niches,
            passphrase = passphrase,
            driveAccountEmail = "creator.us@example.com"
        )

        assertTrue(payload.contains("AES-256-GCM-PBKDF2"))
        assertFalse(payload.contains("creator.us@example.com"))
        val restored = BackupVaultManager.parseEncryptedBackupPayload(payload, passphrase)
        assertEquals("creator.us@example.com", restored.driveAccountEmail)
        assertEquals(1, restored.scripts.size)
        assertEquals("AI Workflow Secret", restored.scripts.first().title)
        assertEquals(1, restored.aiAccounts.size)
        assertEquals("creator.us@example.com", restored.aiAccounts.first().accountEmail)
        assertEquals(1, restored.nicheProfiles.size)
        assertEquals("Tech & AI Empire", restored.nicheProfiles.first().nicheName)
    }

    @Test
    fun `webview domain allowlist blocks suffix spoofing and cleartext http`() {
        assertTrue(
            WebViewSecurityPolicy.isAllowedHttpsUrl(
                Uri.parse("https://accounts.google.com/signin"),
                WebViewSecurityPolicy.GOOGLE_DRIVE_DOMAINS
            )
        )
        assertFalse(
            WebViewSecurityPolicy.isAllowedHttpsUrl(
                Uri.parse("https://evilgoogle.com/phish"),
                WebViewSecurityPolicy.GOOGLE_DRIVE_DOMAINS
            )
        )
        assertFalse(
            WebViewSecurityPolicy.isAllowedHttpsUrl(
                Uri.parse("http://www.tiktok.com/login"),
                WebViewSecurityPolicy.SOCIAL_PLATFORM_DOMAINS
            )
        )
    }

    @Test
    fun `app pin configuration and verification lifecycle`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        BackupVaultManager.clearAppPin(context)
        assertFalse(BackupVaultManager.isAppPinConfigured(context))

        BackupVaultManager.setAppPin(context, "4826")
        assertTrue(BackupVaultManager.isAppPinConfigured(context))
        assertTrue(BackupVaultManager.verifyAppPin(context, "4826"))
        assertFalse(BackupVaultManager.verifyAppPin(context, "1234"))
    }

    @Test
    fun `portable encryption roundtrip and pin hashing`() {
        val secret = "session_cookie_token=abc123; secure=true"
        val pass = "StrongStudioPass2026!"
        val encrypted = SecurityVault.encryptPortable(secret, pass)

        assertNotEquals(secret, encrypted)
        assertEquals(secret, SecurityVault.decryptPortable(encrypted, pass))

        val (salt, digest) = SecurityVault.hashPin("7391")
        assertTrue(SecurityVault.verifyPin("7391", salt, digest))
        assertFalse(SecurityVault.verifyPin("0000", salt, digest))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `blank portable passphrase throws`() {
        SecurityVault.encryptPortable("sensitive-data", "   ")
    }
}
