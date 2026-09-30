package com.example.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.CreatorRepository
import com.example.data.entity.AiModelAccountEntity
import com.example.data.entity.NicheProfileEntity
import com.example.data.entity.ScriptProjectEntity
import com.example.data.entity.SocialAccountEntity
import com.example.security.BackupVaultManager
import com.example.security.SecurityVault
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class ScriptFilters(
    val query: String = "",
    val aiAccountId: Long? = null,
    val nicheId: Long? = null,
    val platform: String? = null,
    val status: String? = null
)

class CreatorViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: CreatorRepository

    val socialAccounts: StateFlow<List<SocialAccountEntity>>
    val aiAccounts: StateFlow<List<AiModelAccountEntity>>
    val scripts: StateFlow<List<ScriptProjectEntity>>
    val nicheProfiles: StateFlow<List<NicheProfileEntity>>

    // Filter states for scripts screen
    val searchQuery = MutableStateFlow("")
    val filterAiAccountId = MutableStateFlow<Long?>(null)
    val filterNicheId = MutableStateFlow<Long?>(null)
    val filterPlatform = MutableStateFlow<String?>(null)
    val filterStatus = MutableStateFlow<String?>(null)

    // Active Niche & Platform state for Niche Hub Workspace
    val selectedNicheId = MutableStateFlow<Long?>(null)
    val activeWorkspacePlatform = MutableStateFlow<String?>(null)
    // Optional: launch an AI Web login inside the workspace
    val activeAiWebAccount = MutableStateFlow<AiModelAccountEntity?>(null)

    // Auto-Backup Vault & Logged-in Google Drive Account state
    val linkedBackupUri = MutableStateFlow<Uri?>(BackupVaultManager.getLinkedBackupUri(application))
    val lastSyncTime = MutableStateFlow(BackupVaultManager.getLastSyncTime(application))
    val vaultPassphrase = MutableStateFlow(BackupVaultManager.getVaultPassphrase(application))
    val connectedDriveEmail = MutableStateFlow(BackupVaultManager.getConnectedDriveEmail(application))
    val driveSessionActive = MutableStateFlow(BackupVaultManager.getDriveDecryptedCookies(application).isNotBlank())
    val isPinConfigured = MutableStateFlow(BackupVaultManager.isAppPinConfigured(application))
    val isStudioLocked = MutableStateFlow(BackupVaultManager.isAppPinConfigured(application))

    // Filtered scripts stream
    val filteredScripts: StateFlow<List<ScriptProjectEntity>>

    init {
        val db = AppDatabase.getInstance(application)
        repository = CreatorRepository(
            socialAccountDao = db.socialAccountDao(),
            aiModelAccountDao = db.aiModelAccountDao(),
            scriptProjectDao = db.scriptProjectDao(),
            nicheProfileDao = db.nicheProfileDao()
        )

        viewModelScope.launch {
            repository.checkAndSeedInitialData()
        }

        socialAccounts = repository.allSocialAccounts.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        aiAccounts = repository.allAiAccounts.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        scripts = repository.allScripts.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        nicheProfiles = repository.allNicheProfiles.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        val filterFlow = combine(
            searchQuery,
            filterAiAccountId,
            filterNicheId,
            filterPlatform,
            filterStatus
        ) { query, aiId, nicheId, platform, status ->
            ScriptFilters(
                query = query,
                aiAccountId = aiId,
                nicheId = nicheId,
                platform = platform,
                status = status
            )
        }

        filteredScripts = combine(scripts, filterFlow) { allScripts, filters ->
            allScripts.filter { script ->
                val matchesQuery = filters.query.isBlank() ||
                        script.title.contains(filters.query, ignoreCase = true) ||
                        script.hook.contains(filters.query, ignoreCase = true) ||
                        script.body.contains(filters.query, ignoreCase = true) ||
                        script.aiModelAccountEmail.contains(filters.query, ignoreCase = true) ||
                        script.nicheName.contains(filters.query, ignoreCase = true) ||
                        script.targetSocialHandle.contains(filters.query, ignoreCase = true)

                val matchesAi = filters.aiAccountId == null || script.aiModelAccountId == filters.aiAccountId
                val matchesNiche = filters.nicheId == null || script.nicheId == filters.nicheId
                val matchesPlatform = filters.platform == null ||
                        script.targetPlatform.contains(filters.platform, ignoreCase = true)
                val matchesStatus = filters.status == null ||
                        script.status.equals(filters.status, ignoreCase = true)

                matchesQuery && matchesAi && matchesNiche && matchesPlatform && matchesStatus
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Automatic background encrypted sync whenever data, linked URI, or connected Google Account changes
        viewModelScope.launch(Dispatchers.IO) {
            combine(
                scripts,
                aiAccounts,
                socialAccounts,
                nicheProfiles,
                linkedBackupUri
            ) { s, ai, soc, n, uri ->
                if (s.isNotEmpty() || ai.isNotEmpty() || n.isNotEmpty()) {
                    Triple(uri, s.size + ai.size + n.size + soc.size, System.currentTimeMillis())
                } else {
                    null
                }
            }.collectLatest { trigger ->
                if (trigger != null) {
                    performAutoSyncToLinkedUri()
                }
            }
        }
    }

    fun connectGoogleDriveAccount(email: String, rawCookies: String = "") {
        val app = getApplication<Application>()
        val cleanEmail = email.trim()
        if (cleanEmail.isNotBlank()) {
            BackupVaultManager.setConnectedDriveEmail(app, cleanEmail)
            connectedDriveEmail.value = cleanEmail
        }
        if (rawCookies.isNotBlank()) {
            BackupVaultManager.setDriveEncryptedCookies(app, rawCookies)
            driveSessionActive.value = true
        }
        triggerManualBackupSync()
    }

    fun disconnectGoogleDriveAccount() {
        val app = getApplication<Application>()
        BackupVaultManager.setConnectedDriveEmail(app, "")
        BackupVaultManager.setDriveEncryptedCookies(app, "")
        connectedDriveEmail.value = ""
        driveSessionActive.value = false
    }

    fun getDecryptedDriveCookies(): String {
        val app = getApplication<Application>()
        return BackupVaultManager.getDriveDecryptedCookies(app)
    }

    fun updateVaultPassphrase(newPassphrase: String) {
        val clean = newPassphrase.trim()
        if (clean.length < 8) return
        val app = getApplication<Application>()
        BackupVaultManager.setVaultPassphrase(app, clean)
        vaultPassphrase.value = BackupVaultManager.getVaultPassphrase(app)
        triggerManualBackupSync()
    }

    fun configureAppPin(pin: String) {
        val app = getApplication<Application>()
        BackupVaultManager.setAppPin(app, pin)
        isPinConfigured.value = true
        isStudioLocked.value = false
    }

    fun disableAppPin() {
        val app = getApplication<Application>()
        BackupVaultManager.clearAppPin(app)
        isPinConfigured.value = false
        isStudioLocked.value = false
    }

    fun unlockStudioWithPin(pin: String): Boolean {
        val app = getApplication<Application>()
        val ok = BackupVaultManager.verifyAppPin(app, pin)
        if (ok) {
            isStudioLocked.value = false
        }
        return ok
    }

    fun lockStudioIfConfigured() {
        if (isPinConfigured.value) {
            isStudioLocked.value = true
        }
    }

    fun linkAutoBackupFile(uri: Uri) {
        val app = getApplication<Application>()
        BackupVaultManager.setLinkedBackupUri(app, uri)
        linkedBackupUri.value = uri
        triggerManualBackupSync()
    }

    fun triggerManualBackupSync() {
        viewModelScope.launch(Dispatchers.IO) {
            performAutoSyncToLinkedUri()
        }
    }

    private fun performAutoSyncToLinkedUri() {
        val app = getApplication<Application>()
        val payload = BackupVaultManager.createEncryptedBackupPayload(
            scripts = scripts.value,
            aiAccounts = aiAccounts.value,
            socialAccounts = socialAccounts.value,
            nicheProfiles = nicheProfiles.value,
            passphrase = vaultPassphrase.value,
            driveAccountEmail = connectedDriveEmail.value
        )
        if (BackupVaultManager.writeAutoCloudSnapshotAndUri(app, linkedBackupUri.value, payload)) {
            lastSyncTime.value = BackupVaultManager.getLastSyncTime(app)
        }
    }

    fun restoreFromLoggedInDriveSnapshot(
        passphrase: String,
        onResult: (Boolean, String) -> Unit
    ) {
        val app = getApplication<Application>()
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val rawContent = BackupVaultManager.readAutoCloudSnapshot(app)
                    ?: throw IllegalArgumentException("No cloud snapshot found yet")
                val bundle = BackupVaultManager.parseEncryptedBackupPayload(rawContent, passphrase)
                repository.restoreAllFromBackup(
                    scripts = bundle.scripts,
                    aiAccounts = bundle.aiAccounts,
                    socialAccounts = bundle.socialAccounts,
                    nicheProfiles = bundle.nicheProfiles
                )
                if (bundle.driveAccountEmail.isNotBlank()) {
                    BackupVaultManager.setConnectedDriveEmail(app, bundle.driveAccountEmail)
                    connectedDriveEmail.value = bundle.driveAccountEmail
                }
                withContext(Dispatchers.Main) {
                    onResult(
                        true,
                        "Restored ${bundle.scripts.size} scripts, ${bundle.aiAccounts.size} AI logins & ${bundle.nicheProfiles.size} niches from Google Drive Cloud Snapshot!"
                    )
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    onResult(false, "Cloud snapshot restore failed: check passphrase")
                }
            }
        }
    }

    fun restoreFromBackupUri(
        uri: Uri,
        passphrase: String,
        onResult: (Boolean, String) -> Unit
    ) {
        val app = getApplication<Application>()
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val rawContent = BackupVaultManager.readBackupFromUri(app, uri)
                    ?: throw IllegalArgumentException("Could not read selected backup file")
                val bundle = BackupVaultManager.parseEncryptedBackupPayload(rawContent, passphrase)
                repository.restoreAllFromBackup(
                    scripts = bundle.scripts,
                    aiAccounts = bundle.aiAccounts,
                    socialAccounts = bundle.socialAccounts,
                    nicheProfiles = bundle.nicheProfiles
                )
                if (bundle.driveAccountEmail.isNotBlank()) {
                    BackupVaultManager.setConnectedDriveEmail(app, bundle.driveAccountEmail)
                    connectedDriveEmail.value = bundle.driveAccountEmail
                }
                withContext(Dispatchers.Main) {
                    onResult(
                        true,
                        "Restored ${bundle.scripts.size} scripts, ${bundle.aiAccounts.size} AI logins & ${bundle.nicheProfiles.size} niches!"
                    )
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    onResult(false, "Restore failed: check passphrase or backup file format")
                }
            }
        }
    }

    fun resetScriptFilters() {
        searchQuery.value = ""
        filterAiAccountId.value = null
        filterNicheId.value = null
        filterPlatform.value = null
        filterStatus.value = null
    }

    // CRUD for Scripts
    fun saveScript(
        id: Long = 0,
        title: String,
        hook: String,
        body: String,
        callToAction: String,
        promptUsed: String,
        aiAccountId: Long?,
        nicheId: Long?,
        socialAccountId: Long?,
        targetPlatform: String,
        status: String,
        tags: String
    ) {
        viewModelScope.launch {
            val selectedAi = aiAccounts.value.find { it.id == aiAccountId }
            val selectedNiche = nicheProfiles.value.find { it.id == nicheId }
            val selectedSocial = socialAccounts.value.find { it.id == socialAccountId }

            val derivedHandle = selectedSocial?.handle ?: when {
                selectedNiche == null -> ""
                targetPlatform.contains("TikTok", ignoreCase = true) -> selectedNiche.tiktokHandle
                targetPlatform.contains("Instagram", ignoreCase = true) -> selectedNiche.instagramHandle
                targetPlatform.contains("Facebook", ignoreCase = true) -> selectedNiche.facebookHandle
                targetPlatform.contains("YouTube", ignoreCase = true) -> selectedNiche.youtubeHandle
                else -> ""
            }

            val existing = if (id != 0L) scripts.value.find { it.id == id } else null
            val script = ScriptProjectEntity(
                id = id,
                title = title.trim(),
                hook = hook.trim(),
                body = body.trim(),
                callToAction = callToAction.trim(),
                promptUsed = promptUsed.trim(),
                aiModelAccountId = aiAccountId,
                aiModelAccountEmail = selectedAi?.accountEmail ?: "",
                aiProvider = selectedAi?.provider ?: "AI Assistant",
                nicheId = nicheId,
                nicheName = selectedNiche?.nicheName ?: "",
                targetSocialAccountId = socialAccountId,
                targetSocialHandle = derivedHandle,
                targetPlatform = targetPlatform,
                status = status,
                tags = tags.trim(),
                createdAt = existing?.createdAt ?: System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )

            if (id == 0L) {
                repository.addScript(script)
            } else {
                repository.updateScript(script)
            }
        }
    }

    fun deleteScript(script: ScriptProjectEntity) {
        viewModelScope.launch {
            repository.deleteScript(script)
        }
    }

    fun updateScriptStatus(script: ScriptProjectEntity, newStatus: String) {
        viewModelScope.launch {
            repository.updateScript(script.copy(status = newStatus, updatedAt = System.currentTimeMillis()))
        }
    }

    // CRUD for AI Accounts
    fun saveAiAccount(
        id: Long = 0,
        provider: String,
        accountEmail: String,
        accountLabel: String,
        purposeOrPersona: String,
        subscriptionTier: String,
        notes: String
    ) {
        viewModelScope.launch {
            val entity = AiModelAccountEntity(
                id = id,
                provider = provider.trim(),
                accountEmail = accountEmail.trim(),
                accountLabel = accountLabel.trim(),
                purposeOrPersona = purposeOrPersona.trim(),
                subscriptionTier = subscriptionTier.trim(),
                notes = notes.trim()
            )
            if (id == 0L) {
                repository.addAiAccount(entity)
            } else {
                repository.updateAiAccount(entity)
            }
        }
    }

    fun deleteAiAccount(account: AiModelAccountEntity) {
        viewModelScope.launch {
            repository.deleteAiAccount(account)
        }
    }

    // CRUD for Social Accounts
    fun saveSocialAccount(
        id: Long = 0,
        platform: String,
        handle: String,
        displayName: String,
        targetRegion: String,
        niche: String,
        notes: String
    ) {
        viewModelScope.launch {
            val entity = SocialAccountEntity(
                id = id,
                platform = platform.trim(),
                handle = if (handle.startsWith("@")) handle.trim() else "@${handle.trim()}",
                displayName = displayName.trim(),
                targetRegion = targetRegion.trim(),
                niche = niche.trim(),
                notes = notes.trim()
            )
            if (id == 0L) {
                repository.addSocialAccount(entity)
            } else {
                repository.updateSocialAccount(entity)
            }
        }
    }

    fun deleteSocialAccount(account: SocialAccountEntity) {
        viewModelScope.launch {
            repository.deleteSocialAccount(account)
        }
    }

    // Niche Profiles Management
    fun selectNiche(id: Long?) {
        selectedNicheId.value = id
    }

    fun selectWorkspacePlatform(platform: String?) {
        activeAiWebAccount.value = null
        activeWorkspacePlatform.value = platform
    }

    fun openNichePlatformWorkspace(nicheId: Long, platform: String) {
        activeAiWebAccount.value = null
        selectedNicheId.value = nicheId
        activeWorkspacePlatform.value = normalizePlatformName(platform)
    }

    fun openAiWebWorkspace(aiAccount: AiModelAccountEntity) {
        activeWorkspacePlatform.value = null
        activeAiWebAccount.value = aiAccount
    }

    fun closeAiWebWorkspace() {
        activeAiWebAccount.value = null
    }

    private fun normalizePlatformName(platform: String): String {
        return when {
            platform.contains("TikTok", ignoreCase = true) -> "TikTok"
            platform.contains("Instagram", ignoreCase = true) -> "Instagram"
            platform.contains("Facebook", ignoreCase = true) -> "Facebook"
            platform.contains("YouTube", ignoreCase = true) -> "YouTube"
            else -> platform
        }
    }

    fun saveNicheProfile(
        id: Long = 0,
        nicheName: String,
        targetRegion: String,
        description: String,
        tiktokHandle: String,
        instagramHandle: String,
        facebookHandle: String,
        youtubeHandle: String
    ) {
        viewModelScope.launch {
            val existing = if (id != 0L) repository.getNicheProfileById(id) else null
            val profile = NicheProfileEntity(
                id = id,
                nicheName = nicheName.trim(),
                targetRegion = targetRegion.trim(),
                description = description.trim(),
                tiktokHandle = formatHandle(tiktokHandle),
                tiktokEncryptedSession = existing?.tiktokEncryptedSession ?: "",
                tiktokLastLoginTime = existing?.tiktokLastLoginTime ?: 0L,
                instagramHandle = formatHandle(instagramHandle),
                instagramEncryptedSession = existing?.instagramEncryptedSession ?: "",
                instagramLastLoginTime = existing?.instagramLastLoginTime ?: 0L,
                facebookHandle = formatHandle(facebookHandle),
                facebookEncryptedSession = existing?.facebookEncryptedSession ?: "",
                facebookLastLoginTime = existing?.facebookLastLoginTime ?: 0L,
                youtubeHandle = formatHandle(youtubeHandle),
                youtubeEncryptedSession = existing?.youtubeEncryptedSession ?: "",
                youtubeLastLoginTime = existing?.youtubeLastLoginTime ?: 0L,
                updatedAt = System.currentTimeMillis()
            )

            if (id == 0L) {
                val newId = repository.addNicheProfile(profile)
                selectedNicheId.value = newId
            } else {
                repository.updateNicheProfile(profile)
            }
        }
    }

    private fun formatHandle(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return ""
        return if (trimmed.startsWith("@")) trimmed else "@$trimmed"
    }

    fun deleteNicheProfile(profile: NicheProfileEntity) {
        viewModelScope.launch {
            repository.deleteNicheProfile(profile)
            if (selectedNicheId.value == profile.id) {
                selectedNicheId.value = null
            }
        }
    }

    // Encrypted Session Persistence per Niche & Platform
    fun saveEncryptedSession(nicheId: Long, platform: String, cookies: String) {
        if (cookies.isBlank()) return
        viewModelScope.launch {
            val current = repository.getNicheProfileById(nicheId) ?: return@launch
            val encryptedCookies = SecurityVault.encrypt(cookies)
            val now = System.currentTimeMillis()

            val updated = when (platform.lowercase()) {
                "tiktok" -> current.copy(
                    tiktokEncryptedSession = encryptedCookies,
                    tiktokLastLoginTime = now,
                    updatedAt = now
                )
                "instagram" -> current.copy(
                    instagramEncryptedSession = encryptedCookies,
                    instagramLastLoginTime = now,
                    updatedAt = now
                )
                "facebook" -> current.copy(
                    facebookEncryptedSession = encryptedCookies,
                    facebookLastLoginTime = now,
                    updatedAt = now
                )
                "youtube" -> current.copy(
                    youtubeEncryptedSession = encryptedCookies,
                    youtubeLastLoginTime = now,
                    updatedAt = now
                )
                else -> current
            }
            repository.updateNicheProfile(updated)
        }
    }

    fun clearEncryptedSession(nicheId: Long, platform: String) {
        viewModelScope.launch {
            val current = repository.getNicheProfileById(nicheId) ?: return@launch
            val now = System.currentTimeMillis()
            val updated = when (platform.lowercase()) {
                "tiktok" -> current.copy(tiktokEncryptedSession = "", tiktokLastLoginTime = 0L, updatedAt = now)
                "instagram" -> current.copy(instagramEncryptedSession = "", instagramLastLoginTime = 0L, updatedAt = now)
                "facebook" -> current.copy(facebookEncryptedSession = "", facebookLastLoginTime = 0L, updatedAt = now)
                "youtube" -> current.copy(youtubeEncryptedSession = "", youtubeLastLoginTime = 0L, updatedAt = now)
                else -> current
            }
            repository.updateNicheProfile(updated)
        }
    }

    fun getDecryptedSession(profile: NicheProfileEntity, platform: String): String {
        val encrypted = when (platform.lowercase()) {
            "tiktok" -> profile.tiktokEncryptedSession
            "instagram" -> profile.instagramEncryptedSession
            "facebook" -> profile.facebookEncryptedSession
            "youtube" -> profile.youtubeEncryptedSession
            else -> ""
        }
        return if (encrypted.isNotBlank()) SecurityVault.decrypt(encrypted) else ""
    }
}
