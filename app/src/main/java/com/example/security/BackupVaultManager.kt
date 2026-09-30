package com.example.security

import android.app.backup.BackupManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.data.entity.AiModelAccountEntity
import com.example.data.entity.NicheProfileEntity
import com.example.data.entity.ScriptProjectEntity
import com.example.data.entity.SocialAccountEntity
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class DecryptedBackupBundle(
    val scripts: List<ScriptProjectEntity>,
    val aiAccounts: List<AiModelAccountEntity>,
    val socialAccounts: List<SocialAccountEntity>,
    val nicheProfiles: List<NicheProfileEntity>,
    val exportedAt: Long,
    val driveAccountEmail: String = ""
)

object BackupVaultManager {
    private const val PREFS_NAME = "omni_creator_backup_prefs"
    private const val KEY_AUTO_BACKUP_URI = "auto_backup_uri"
    private const val KEY_LAST_SYNC_TIME = "last_sync_time"
    private const val KEY_VAULT_PASSPHRASE = "vault_passphrase"
    private const val KEY_CONNECTED_DRIVE_EMAIL = "connected_drive_email"
    private const val KEY_DRIVE_ENCRYPTED_COOKIES = "drive_encrypted_cookies"
    private const val KEY_APP_PIN_SALT = "app_pin_salt"
    private const val KEY_APP_PIN_DIGEST = "app_pin_digest"
    private const val MIN_PASSPHRASE_LENGTH = 8
    private const val CLOUD_SNAPSHOT_FILENAME = "omnicreator_google_drive_cloud_vault.json"

    fun isAppPinConfigured(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val salt = prefs.getString(KEY_APP_PIN_SALT, "") ?: ""
        val digest = prefs.getString(KEY_APP_PIN_DIGEST, "") ?: ""
        return salt.isNotBlank() && digest.isNotBlank()
    }

    fun setAppPin(context: Context, pin: String) {
        val (saltB64, digestB64) = SecurityVault.hashPin(pin.trim())
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_APP_PIN_SALT, saltB64)
            .putString(KEY_APP_PIN_DIGEST, digestB64)
            .apply()
    }

    fun verifyAppPin(context: Context, pin: String): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val salt = prefs.getString(KEY_APP_PIN_SALT, "") ?: ""
        val digest = prefs.getString(KEY_APP_PIN_DIGEST, "") ?: ""
        return SecurityVault.verifyPin(pin.trim(), salt, digest)
    }

    fun clearAppPin(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .remove(KEY_APP_PIN_SALT)
            .remove(KEY_APP_PIN_DIGEST)
            .apply()
    }

    fun getConnectedDriveEmail(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_CONNECTED_DRIVE_EMAIL, "") ?: ""
    }

    fun setConnectedDriveEmail(context: Context, email: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_CONNECTED_DRIVE_EMAIL, email.trim()).apply()
        notifyGoogleDriveBackupAgent(context)
    }

    fun getDriveDecryptedCookies(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val encrypted = prefs.getString(KEY_DRIVE_ENCRYPTED_COOKIES, "") ?: ""
        return if (encrypted.isNotBlank()) SecurityVault.decrypt(encrypted) else ""
    }

    fun setDriveEncryptedCookies(context: Context, rawCookies: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (rawCookies.isBlank()) {
            prefs.edit().remove(KEY_DRIVE_ENCRYPTED_COOKIES).apply()
        } else {
            prefs.edit().putString(KEY_DRIVE_ENCRYPTED_COOKIES, SecurityVault.encrypt(rawCookies)).apply()
        }
    }

    fun getLinkedBackupUri(context: Context): Uri? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val uriStr = prefs.getString(KEY_AUTO_BACKUP_URI, null) ?: return null
        return try {
            Uri.parse(uriStr)
        } catch (_: Exception) {
            null
        }
    }

    fun setLinkedBackupUri(context: Context, uri: Uri?) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                )
            } catch (_: Exception) {
            }
            prefs.edit().putString(KEY_AUTO_BACKUP_URI, uri.toString()).apply()
        } else {
            prefs.edit().remove(KEY_AUTO_BACKUP_URI).apply()
        }
    }

    fun getLastSyncTime(context: Context): Long {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getLong(KEY_LAST_SYNC_TIME, 0L)
    }

    private fun setLastSyncTime(context: Context, timestamp: Long) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putLong(KEY_LAST_SYNC_TIME, timestamp).apply()
    }

    fun getVaultPassphrase(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val encrypted = prefs.getString(KEY_VAULT_PASSPHRASE, null)
        if (!encrypted.isNullOrBlank()) {
            val decrypted = SecurityVault.decrypt(encrypted)
            if (decrypted.isNotBlank()) return decrypted
        }
        val uniquePass = SecurityVault.generateRandomSecretToken(24)
        setVaultPassphrase(context, uniquePass)
        return uniquePass
    }

    fun setVaultPassphrase(context: Context, passphrase: String) {
        val clean = passphrase.trim()
        require(clean.length >= MIN_PASSPHRASE_LENGTH) {
            "Backup passphrase must be at least $MIN_PASSPHRASE_LENGTH characters"
        }
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_VAULT_PASSPHRASE, SecurityVault.encrypt(clean)).apply()
    }

    fun createEncryptedBackupPayload(
        scripts: List<ScriptProjectEntity>,
        aiAccounts: List<AiModelAccountEntity>,
        socialAccounts: List<SocialAccountEntity>,
        nicheProfiles: List<NicheProfileEntity>,
        passphrase: String,
        driveAccountEmail: String = ""
    ): String {
        val root = JSONObject()
        root.put("version", 1)
        root.put("exportedAt", System.currentTimeMillis())
        root.put("driveAccountEmail", driveAccountEmail)

        val scriptsArr = JSONArray()
        scripts.forEach { s ->
            scriptsArr.put(
                JSONObject().apply {
                    put("id", s.id)
                    put("title", s.title)
                    put("hook", s.hook)
                    put("body", s.body)
                    put("callToAction", s.callToAction)
                    put("promptUsed", s.promptUsed)
                    put("aiModelAccountId", s.aiModelAccountId ?: -1L)
                    put("aiModelAccountEmail", s.aiModelAccountEmail)
                    put("aiProvider", s.aiProvider)
                    put("nicheId", s.nicheId ?: -1L)
                    put("nicheName", s.nicheName)
                    put("targetSocialAccountId", s.targetSocialAccountId ?: -1L)
                    put("targetSocialHandle", s.targetSocialHandle)
                    put("targetPlatform", s.targetPlatform)
                    put("status", s.status)
                    put("tags", s.tags)
                    put("createdAt", s.createdAt)
                    put("updatedAt", s.updatedAt)
                }
            )
        }
        root.put("scripts", scriptsArr)

        val aiArr = JSONArray()
        aiAccounts.forEach { a ->
            aiArr.put(
                JSONObject().apply {
                    put("id", a.id)
                    put("provider", a.provider)
                    put("accountEmail", a.accountEmail)
                    put("accountLabel", a.accountLabel)
                    put("purposeOrPersona", a.purposeOrPersona)
                    put("subscriptionTier", a.subscriptionTier)
                    put("notes", a.notes)
                    put("createdAt", a.createdAt)
                }
            )
        }
        root.put("aiAccounts", aiArr)

        val socialArr = JSONArray()
        socialAccounts.forEach { s ->
            socialArr.put(
                JSONObject().apply {
                    put("id", s.id)
                    put("platform", s.platform)
                    put("handle", s.handle)
                    put("displayName", s.displayName)
                    put("targetRegion", s.targetRegion)
                    put("niche", s.niche)
                    put("notes", s.notes)
                    put("createdAt", s.createdAt)
                }
            )
        }
        root.put("socialAccounts", socialArr)

        val nicheArr = JSONArray()
        nicheProfiles.forEach { n ->
            // Decrypt hardware-bound cookies before wrapping in portable AES-256 backup
            nicheArr.put(
                JSONObject().apply {
                    put("id", n.id)
                    put("nicheName", n.nicheName)
                    put("targetRegion", n.targetRegion)
                    put("description", n.description)
                    put("tiktokHandle", n.tiktokHandle)
                    put("tiktokRawCookies", SecurityVault.decrypt(n.tiktokEncryptedSession))
                    put("tiktokLastLoginTime", n.tiktokLastLoginTime)
                    put("instagramHandle", n.instagramHandle)
                    put("instagramRawCookies", SecurityVault.decrypt(n.instagramEncryptedSession))
                    put("instagramLastLoginTime", n.instagramLastLoginTime)
                    put("facebookHandle", n.facebookHandle)
                    put("facebookRawCookies", SecurityVault.decrypt(n.facebookEncryptedSession))
                    put("facebookLastLoginTime", n.facebookLastLoginTime)
                    put("youtubeHandle", n.youtubeHandle)
                    put("youtubeRawCookies", SecurityVault.decrypt(n.youtubeEncryptedSession))
                    put("youtubeLastLoginTime", n.youtubeLastLoginTime)
                    put("createdAt", n.createdAt)
                    put("updatedAt", n.updatedAt)
                }
            )
        }
        root.put("nicheProfiles", nicheArr)

        val wrapper = JSONObject()
        wrapper.put("app", "OmniCreatorStudio")
        wrapper.put("version", 2)
        wrapper.put("cipher", "AES-256-GCM-PBKDF2")
        wrapper.put("kdfIterations", SecurityVault.PBKDF2_ITERATIONS)
        wrapper.put("payload", SecurityVault.encryptPortable(root.toString(), passphrase, SecurityVault.PBKDF2_ITERATIONS))
        return wrapper.toString(2)
    }

    fun parseEncryptedBackupPayload(
        fileContent: String,
        passphrase: String
    ): DecryptedBackupBundle {
        val wrapper = JSONObject(fileContent.trim())
        val cipher = wrapper.optString("cipher", "")
        require(cipher == "AES-256-GCM-PBKDF2") { "Unsupported vault cipher format" }
        val iterations = if (wrapper.has("kdfIterations")) {
            wrapper.getInt("kdfIterations")
        } else {
            12_000
        }
        val encryptedPayload = wrapper.getString("payload")
        val decryptedJson = SecurityVault.decryptPortable(encryptedPayload, passphrase, iterations)
        val root = JSONObject(decryptedJson)

        val exportedAt = root.optLong("exportedAt", System.currentTimeMillis())
        val driveAccountEmail = root.optString("driveAccountEmail", "")

        val scripts = mutableListOf<ScriptProjectEntity>()
        val scriptsArr = root.optJSONArray("scripts") ?: JSONArray()
        for (i in 0 until scriptsArr.length()) {
            val obj = scriptsArr.getJSONObject(i)
            val aiId = obj.optLong("aiModelAccountId", -1L).takeIf { it > 0 }
            val nicheId = obj.optLong("nicheId", -1L).takeIf { it > 0 }
            val socialId = obj.optLong("targetSocialAccountId", -1L).takeIf { it > 0 }
            scripts.add(
                ScriptProjectEntity(
                    id = obj.optLong("id", 0L),
                    title = obj.optString("title", ""),
                    hook = obj.optString("hook", ""),
                    body = obj.optString("body", ""),
                    callToAction = obj.optString("callToAction", ""),
                    promptUsed = obj.optString("promptUsed", ""),
                    aiModelAccountId = aiId,
                    aiModelAccountEmail = obj.optString("aiModelAccountEmail", ""),
                    aiProvider = obj.optString("aiProvider", ""),
                    nicheId = nicheId,
                    nicheName = obj.optString("nicheName", ""),
                    targetSocialAccountId = socialId,
                    targetSocialHandle = obj.optString("targetSocialHandle", ""),
                    targetPlatform = obj.optString("targetPlatform", "TikTok"),
                    status = obj.optString("status", "SCRIPTED"),
                    tags = obj.optString("tags", ""),
                    createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                    updatedAt = obj.optLong("updatedAt", System.currentTimeMillis())
                )
            )
        }

        val aiAccounts = mutableListOf<AiModelAccountEntity>()
        val aiArr = root.optJSONArray("aiAccounts") ?: JSONArray()
        for (i in 0 until aiArr.length()) {
            val obj = aiArr.getJSONObject(i)
            aiAccounts.add(
                AiModelAccountEntity(
                    id = obj.optLong("id", 0L),
                    provider = obj.optString("provider", "ChatGPT"),
                    accountEmail = obj.optString("accountEmail", ""),
                    accountLabel = obj.optString("accountLabel", ""),
                    purposeOrPersona = obj.optString("purposeOrPersona", ""),
                    subscriptionTier = obj.optString("subscriptionTier", "Plus / Pro"),
                    notes = obj.optString("notes", ""),
                    createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                )
            )
        }

        val socialAccounts = mutableListOf<SocialAccountEntity>()
        val socialArr = root.optJSONArray("socialAccounts") ?: JSONArray()
        for (i in 0 until socialArr.length()) {
            val obj = socialArr.getJSONObject(i)
            socialAccounts.add(
                SocialAccountEntity(
                    id = obj.optLong("id", 0L),
                    platform = obj.optString("platform", "TikTok"),
                    handle = obj.optString("handle", ""),
                    displayName = obj.optString("displayName", ""),
                    targetRegion = obj.optString("targetRegion", "USA"),
                    niche = obj.optString("niche", ""),
                    notes = obj.optString("notes", ""),
                    createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                )
            )
        }

        val nicheProfiles = mutableListOf<NicheProfileEntity>()
        val nicheArr = root.optJSONArray("nicheProfiles") ?: JSONArray()
        for (i in 0 until nicheArr.length()) {
            val obj = nicheArr.getJSONObject(i)
            val ttRaw = obj.optString("tiktokRawCookies", "")
            val igRaw = obj.optString("instagramRawCookies", "")
            val fbRaw = obj.optString("facebookRawCookies", "")
            val ytRaw = obj.optString("youtubeRawCookies", "")

            // Re-encrypt cookies into this installation's hardware Android KeyStore
            nicheProfiles.add(
                NicheProfileEntity(
                    id = obj.optLong("id", 0L),
                    nicheName = obj.optString("nicheName", ""),
                    targetRegion = obj.optString("targetRegion", "USA"),
                    description = obj.optString("description", ""),
                    tiktokHandle = obj.optString("tiktokHandle", ""),
                    tiktokEncryptedSession = if (ttRaw.isNotBlank()) SecurityVault.encrypt(ttRaw) else "",
                    tiktokLastLoginTime = obj.optLong("tiktokLastLoginTime", 0L),
                    instagramHandle = obj.optString("instagramHandle", ""),
                    instagramEncryptedSession = if (igRaw.isNotBlank()) SecurityVault.encrypt(igRaw) else "",
                    instagramLastLoginTime = obj.optLong("instagramLastLoginTime", 0L),
                    facebookHandle = obj.optString("facebookHandle", ""),
                    facebookEncryptedSession = if (fbRaw.isNotBlank()) SecurityVault.encrypt(fbRaw) else "",
                    facebookLastLoginTime = obj.optLong("facebookLastLoginTime", 0L),
                    youtubeHandle = obj.optString("youtubeHandle", ""),
                    youtubeEncryptedSession = if (ytRaw.isNotBlank()) SecurityVault.encrypt(ytRaw) else "",
                    youtubeLastLoginTime = obj.optLong("youtubeLastLoginTime", 0L),
                    createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                    updatedAt = obj.optLong("updatedAt", System.currentTimeMillis())
                )
            )
        }

        return DecryptedBackupBundle(
            scripts = scripts,
            aiAccounts = aiAccounts,
            socialAccounts = socialAccounts,
            nicheProfiles = nicheProfiles,
            exportedAt = exportedAt,
            driveAccountEmail = driveAccountEmail
        )
    }

    /**
     * Automatically writes the portable AES-256-GCM encrypted vault to internal cloud-backed storage
     * (backed up to the logged-in user's Google Drive via Android Cloud Backup) AND to any linked
     * Google Drive document URI.
     */
    fun writeAutoCloudSnapshotAndUri(context: Context, uri: Uri?, encryptedJson: String): Boolean {
        var success = false
        try {
            val cloudFile = File(context.filesDir, CLOUD_SNAPSHOT_FILENAME)
            cloudFile.writeText(encryptedJson, Charsets.UTF_8)
            notifyGoogleDriveBackupAgent(context)
            success = true
        } catch (e: Exception) {
            e.printStackTrace()
        }

        if (uri != null) {
            try {
                context.contentResolver.openOutputStream(uri, "wt")?.use { out ->
                    out.write(encryptedJson.toByteArray(Charsets.UTF_8))
                    out.flush()
                }
                success = true
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        if (success) {
            setLastSyncTime(context, System.currentTimeMillis())
        }
        return success
    }

    fun readAutoCloudSnapshot(context: Context): String? {
        return try {
            val cloudFile = File(context.filesDir, CLOUD_SNAPSHOT_FILENAME)
            if (cloudFile.exists() && cloudFile.length() > 0L) {
                cloudFile.readText(Charsets.UTF_8)
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }

    fun writeBackupToUri(context: Context, uri: Uri, encryptedJson: String): Boolean {
        return writeAutoCloudSnapshotAndUri(context, uri, encryptedJson)
    }

    fun readBackupFromUri(context: Context, uri: Uri): String? {
        return try {
            context.contentResolver.openInputStream(uri)?.use { input ->
                input.bufferedReader(Charsets.UTF_8).readText()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun notifyGoogleDriveBackupAgent(context: Context) {
        try {
            BackupManager.dataChanged(context.packageName)
        } catch (_: Exception) {
        }
    }
}
