package com.example

import android.os.Bundle
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.outlined.ManageAccounts
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.entity.AiModelAccountEntity
import com.example.data.entity.NicheProfileEntity
import com.example.data.entity.ScriptProjectEntity
import com.example.data.entity.SocialAccountEntity
import com.example.security.WebViewSecurityPolicy
import com.example.ui.components.AddAiAccountDialog
import com.example.ui.components.AddNicheProfileDialog
import com.example.ui.components.AddScriptDialog
import com.example.ui.components.AddSocialAccountDialog
import com.example.ui.components.BackupVaultDialog
import com.example.ui.components.StudioLockScreen
import com.example.ui.components.StudioPinSettingsDialog
import com.example.ui.screens.AccountsScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.SandboxWorkspaceScreen
import com.example.ui.screens.ScriptsScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.StudioEmeraldSuccess
import com.example.viewmodel.CreatorViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )
        enableEdgeToEdge()
        setContent {
            var isDarkStudio by rememberSaveable { mutableStateOf(true) }
            MyApplicationTheme(darkTheme = isDarkStudio) {
                OmniCreatorApp(
                    isDarkStudio = isDarkStudio,
                    onToggleTheme = { isDarkStudio = !isDarkStudio }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OmniCreatorApp(
    isDarkStudio: Boolean = true,
    onToggleTheme: () -> Unit = {},
    viewModel: CreatorViewModel = viewModel()
) {
    val context = LocalContext.current
    val scripts by viewModel.scripts.collectAsStateWithLifecycle()
    val filteredScripts by viewModel.filteredScripts.collectAsStateWithLifecycle()
    val aiAccounts by viewModel.aiAccounts.collectAsStateWithLifecycle()
    val socialAccounts by viewModel.socialAccounts.collectAsStateWithLifecycle()
    val nicheProfiles by viewModel.nicheProfiles.collectAsStateWithLifecycle()

    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val filterAiAccountId by viewModel.filterAiAccountId.collectAsStateWithLifecycle()
    val filterNicheId by viewModel.filterNicheId.collectAsStateWithLifecycle()
    val filterPlatform by viewModel.filterPlatform.collectAsStateWithLifecycle()
    val filterStatus by viewModel.filterStatus.collectAsStateWithLifecycle()

    val selectedNicheId by viewModel.selectedNicheId.collectAsStateWithLifecycle()
    val activeWorkspacePlatform by viewModel.activeWorkspacePlatform.collectAsStateWithLifecycle()
    val activeAiWebAccount by viewModel.activeAiWebAccount.collectAsStateWithLifecycle()

    val linkedBackupUri by viewModel.linkedBackupUri.collectAsStateWithLifecycle()
    val lastSyncTime by viewModel.lastSyncTime.collectAsStateWithLifecycle()
    val vaultPassphrase by viewModel.vaultPassphrase.collectAsStateWithLifecycle()
    val connectedDriveEmail by viewModel.connectedDriveEmail.collectAsStateWithLifecycle()
    val driveSessionActive by viewModel.driveSessionActive.collectAsStateWithLifecycle()
    val isPinConfigured by viewModel.isPinConfigured.collectAsStateWithLifecycle()
    val isStudioLocked by viewModel.isStudioLocked.collectAsStateWithLifecycle()

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                WebViewSecurityPolicy.purgeWebViewSessionState()
                viewModel.lockStudioIfConfigured()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    if (isStudioLocked) {
        StudioLockScreen(
            onVerifyPin = { pin -> viewModel.unlockStudioWithPin(pin) }
        )
        return
    }

    var currentScreenIndex by remember { mutableIntStateOf(0) }

    // Dialog States
    var showScriptDialog by remember { mutableStateOf(false) }
    var editingScript by remember { mutableStateOf<ScriptProjectEntity?>(null) }

    var showAiAccountDialog by remember { mutableStateOf(false) }
    var editingAiAccount by remember { mutableStateOf<AiModelAccountEntity?>(null) }

    var showSocialAccountDialog by remember { mutableStateOf(false) }
    var editingSocialAccount by remember { mutableStateOf<SocialAccountEntity?>(null) }

    var showAddNicheDialog by remember { mutableStateOf(false) }
    var editingNiche by remember { mutableStateOf<NicheProfileEntity?>(null) }

    var showBackupVaultDialog by remember { mutableStateOf(false) }
    var showPinSettingsDialog by remember { mutableStateOf(false) }

    val isInsideFullWebView = currentScreenIndex == 3 &&
        (activeWorkspacePlatform != null || activeAiWebAccount != null)

    // Handle back button gracefully across web containers and tabs
    BackHandler(enabled = currentScreenIndex != 0 || activeWorkspacePlatform != null || activeAiWebAccount != null) {
        when {
            currentScreenIndex == 3 && activeAiWebAccount != null -> viewModel.closeAiWebWorkspace()
            currentScreenIndex == 3 && activeWorkspacePlatform != null -> viewModel.selectWorkspacePlatform(null)
            else -> currentScreenIndex = 0
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing),
        topBar = {
            if (!isInsideFullWebView) {
                TopAppBar(
                    title = {
                        Text(
                            text = when (currentScreenIndex) {
                                0 -> "OmniCreator Studio"
                                1 -> "Scripts & Attribution"
                                2 -> "AI & Social Logins"
                                else -> "Niche Vault Hub"
                            },
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleLarge
                        )
                    },
                    actions = {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = StudioEmeraldSuccess.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, StudioEmeraldSuccess.copy(alpha = 0.35f)),
                            onClick = { showBackupVaultDialog = true },
                            modifier = Modifier
                                .padding(end = 4.dp)
                                .testTag("open_backup_vault_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                            ) {
                                Icon(
                                    Icons.Default.Lock,
                                    contentDescription = "Encrypted Auto-Backup Vault",
                                    tint = StudioEmeraldSuccess,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = when {
                                        connectedDriveEmail.isNotBlank() -> "Drive: ${connectedDriveEmail.substringBefore("@")}"
                                        linkedBackupUri != null -> "Drive Auto-Sync"
                                        else -> "Google Drive Sync"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = StudioEmeraldSuccess
                                )
                            }
                        }

                        IconButton(
                            onClick = { showPinSettingsDialog = true },
                            modifier = Modifier.testTag("pin_lock_settings_button")
                        ) {
                            Icon(
                                imageVector = if (isPinConfigured) Icons.Default.Lock else Icons.Default.LockOpen,
                                contentDescription = if (isPinConfigured) "App Lock PIN Enabled" else "Configure App Lock PIN",
                                tint = if (isPinConfigured) StudioEmeraldSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        IconButton(
                            onClick = onToggleTheme,
                            modifier = Modifier.testTag("toggle_theme_button")
                        ) {
                            Icon(
                                imageVector = if (isDarkStudio) Icons.Default.LightMode else Icons.Default.DarkMode,
                                contentDescription = "Toggle Dark or Light Studio Theme",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier.testTag("app_top_bar")
                )
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .testTag("bottom_nav_bar")
            ) {
                NavigationBarItem(
                    selected = currentScreenIndex == 0,
                    onClick = { currentScreenIndex = 0 },
                    icon = {
                        Icon(
                            if (currentScreenIndex == 0) Icons.Filled.Dashboard else Icons.Outlined.Dashboard,
                            contentDescription = "Home"
                        )
                    },
                    label = { Text("Home") },
                    modifier = Modifier.testTag("nav_item_dashboard")
                )
                NavigationBarItem(
                    selected = currentScreenIndex == 1,
                    onClick = { currentScreenIndex = 1 },
                    icon = {
                        Icon(
                            if (currentScreenIndex == 1) Icons.Filled.Description else Icons.Outlined.Description,
                            contentDescription = "Scripts"
                        )
                    },
                    label = { Text("Scripts") },
                    modifier = Modifier.testTag("nav_item_scripts")
                )
                NavigationBarItem(
                    selected = currentScreenIndex == 2,
                    onClick = { currentScreenIndex = 2 },
                    icon = {
                        Icon(
                            if (currentScreenIndex == 2) Icons.Filled.ManageAccounts else Icons.Outlined.ManageAccounts,
                            contentDescription = "Accounts"
                        )
                    },
                    label = { Text("Accounts") },
                    modifier = Modifier.testTag("nav_item_accounts")
                )
                NavigationBarItem(
                    selected = currentScreenIndex == 3,
                    onClick = { currentScreenIndex = 3 },
                    icon = {
                        Icon(
                            if (currentScreenIndex == 3) Icons.Filled.Hub else Icons.Outlined.Hub,
                            contentDescription = "Niches"
                        )
                    },
                    label = { Text("Niches") },
                    modifier = Modifier.testTag("nav_item_workspace")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Crossfade(
                targetState = currentScreenIndex,
                label = "main_tab_crossfade"
            ) { screenIdx ->
                when (screenIdx) {
                    0 -> DashboardScreen(
                        scripts = scripts,
                        aiAccounts = aiAccounts,
                        socialAccounts = socialAccounts,
                        nicheProfiles = nicheProfiles,
                        onAddScript = {
                            editingScript = null
                            showScriptDialog = true
                        },
                        onAddAiAccount = {
                            editingAiAccount = null
                            showAiAccountDialog = true
                        },
                        onAddNiche = {
                            editingNiche = null
                            showAddNicheDialog = true
                        },
                        onNavigateScripts = { currentScreenIndex = 1 },
                        onNavigateScriptsWithStatus = { status ->
                            viewModel.resetScriptFilters()
                            viewModel.filterStatus.value = status
                            currentScreenIndex = 1
                        },
                        onNavigateAccounts = { currentScreenIndex = 2 },
                        onNavigateWorkspace = {
                            viewModel.closeAiWebWorkspace()
                            viewModel.selectWorkspacePlatform(null)
                            currentScreenIndex = 3
                        },
                        onQuickLaunchNichePlatform = { nicheId, platform ->
                            viewModel.openNichePlatformWorkspace(nicheId, platform)
                            currentScreenIndex = 3
                        },
                        onSelectNicheInHub = { nicheId ->
                            viewModel.selectNiche(nicheId)
                            viewModel.selectWorkspacePlatform(null)
                            currentScreenIndex = 3
                        },
                        onEditScript = { script ->
                            editingScript = script
                            showScriptDialog = true
                        },
                        onDeleteScript = { script ->
                            viewModel.deleteScript(script)
                        },
                        onStatusChange = { script, newStatus ->
                            viewModel.updateScriptStatus(script, newStatus)
                        },
                        onLaunchScriptInWorkspace = { script ->
                            val targetNicheId = script.nicheId ?: nicheProfiles.firstOrNull()?.id
                            if (targetNicheId != null) {
                                viewModel.openNichePlatformWorkspace(targetNicheId, script.targetPlatform)
                                currentScreenIndex = 3
                            }
                        }
                    )

                    1 -> ScriptsScreen(
                        scripts = filteredScripts,
                        allScriptsCount = scripts.size,
                        aiAccounts = aiAccounts,
                        nicheProfiles = nicheProfiles,
                        searchQuery = searchQuery,
                        onSearchChange = { viewModel.searchQuery.value = it },
                        selectedAiAccountId = filterAiAccountId,
                        onSelectAiAccount = { viewModel.filterAiAccountId.value = it },
                        selectedNicheId = filterNicheId,
                        onSelectNiche = { viewModel.filterNicheId.value = it },
                        selectedPlatform = filterPlatform,
                        onSelectPlatform = { viewModel.filterPlatform.value = it },
                        selectedStatus = filterStatus,
                        onSelectStatus = { viewModel.filterStatus.value = it },
                        onResetFilters = { viewModel.resetScriptFilters() },
                        onAddScript = {
                            editingScript = null
                            showScriptDialog = true
                        },
                        onEditScript = { script ->
                            editingScript = script
                            showScriptDialog = true
                        },
                        onDeleteScript = { script ->
                            viewModel.deleteScript(script)
                        },
                        onStatusChange = { script, newStatus ->
                            viewModel.updateScriptStatus(script, newStatus)
                        },
                        onLaunchInWorkspace = { script ->
                            val targetNicheId = script.nicheId ?: nicheProfiles.firstOrNull()?.id
                            if (targetNicheId != null) {
                                viewModel.openNichePlatformWorkspace(targetNicheId, script.targetPlatform)
                                currentScreenIndex = 3
                            }
                        }
                    )

                    2 -> AccountsScreen(
                        aiAccounts = aiAccounts,
                        socialAccounts = socialAccounts,
                        scripts = scripts,
                        onAddAiAccount = {
                            editingAiAccount = null
                            showAiAccountDialog = true
                        },
                        onEditAiAccount = { ai ->
                            editingAiAccount = ai
                            showAiAccountDialog = true
                        },
                        onDeleteAiAccount = { ai ->
                            viewModel.deleteAiAccount(ai)
                        },
                        onViewScriptsByAi = { ai ->
                            viewModel.resetScriptFilters()
                            viewModel.filterAiAccountId.value = ai.id
                            currentScreenIndex = 1
                        },
                        onOpenAiInWorkspace = { ai ->
                            viewModel.openAiWebWorkspace(ai)
                            currentScreenIndex = 3
                        },
                        onAddSocialAccount = {
                            editingSocialAccount = null
                            showSocialAccountDialog = true
                        },
                        onEditSocialAccount = { social ->
                            editingSocialAccount = social
                            showSocialAccountDialog = true
                        },
                        onDeleteSocialAccount = { social ->
                            viewModel.deleteSocialAccount(social)
                        }
                    )

                    else -> SandboxWorkspaceScreen(
                        nicheProfiles = nicheProfiles,
                        scripts = scripts,
                        selectedNicheId = selectedNicheId,
                        activePlatform = activeWorkspacePlatform,
                        activeAiWebAccount = activeAiWebAccount,
                        onSelectNiche = { viewModel.selectNiche(it) },
                        onSelectPlatform = { viewModel.selectWorkspacePlatform(it) },
                        onCloseAiWeb = { viewModel.closeAiWebWorkspace() },
                        onAddNiche = {
                            editingNiche = null
                            showAddNicheDialog = true
                        },
                        onEditNiche = { niche ->
                            editingNiche = niche
                            showAddNicheDialog = true
                        },
                        onDeleteNiche = { niche ->
                            viewModel.deleteNicheProfile(niche)
                        },
                        onViewNicheScripts = { nicheId ->
                            viewModel.resetScriptFilters()
                            viewModel.filterNicheId.value = nicheId
                            currentScreenIndex = 1
                        },
                        onMarkScriptPublished = { script ->
                            viewModel.updateScriptStatus(script, "PUBLISHED")
                        },
                        onAddScriptFromAiWeb = {
                            editingScript = null
                            showScriptDialog = true
                        },
                        onSaveEncryptedSession = { nicheId, platform, cookies ->
                            viewModel.saveEncryptedSession(nicheId, platform, cookies)
                        },
                        onClearEncryptedSession = { nicheId, platform ->
                            viewModel.clearEncryptedSession(nicheId, platform)
                        },
                        onGetDecryptedSession = { profile, platform ->
                            viewModel.getDecryptedSession(profile, platform)
                        }
                    )
                }
            }
        }
    }

    // Dialogs
    if (showScriptDialog) {
        AddScriptDialog(
            initialScript = editingScript,
            aiAccounts = aiAccounts,
            nicheProfiles = nicheProfiles,
            socialAccounts = socialAccounts,
            onDismiss = {
                showScriptDialog = false
                editingScript = null
            },
            onSave = { id, title, hook, body, cta, promptUsed, aiId, nicheId, socialId, platform, status, tags ->
                viewModel.saveScript(
                    id = id,
                    title = title,
                    hook = hook,
                    body = body,
                    callToAction = cta,
                    promptUsed = promptUsed,
                    aiAccountId = aiId,
                    nicheId = nicheId,
                    socialAccountId = socialId,
                    targetPlatform = platform,
                    status = status,
                    tags = tags
                )
                showScriptDialog = false
                editingScript = null
            }
        )
    }

    if (showAiAccountDialog) {
        AddAiAccountDialog(
            initialAccount = editingAiAccount,
            onDismiss = {
                showAiAccountDialog = false
                editingAiAccount = null
            },
            onSave = { id, provider, email, label, persona, tier, notes ->
                viewModel.saveAiAccount(
                    id = id,
                    provider = provider,
                    accountEmail = email,
                    accountLabel = label,
                    purposeOrPersona = persona,
                    subscriptionTier = tier,
                    notes = notes
                )
                showAiAccountDialog = false
                editingAiAccount = null
            }
        )
    }

    if (showSocialAccountDialog) {
        AddSocialAccountDialog(
            initialAccount = editingSocialAccount,
            onDismiss = {
                showSocialAccountDialog = false
                editingSocialAccount = null
            },
            onSave = { id, platform, handle, name, region, niche, notes ->
                viewModel.saveSocialAccount(
                    id = id,
                    platform = platform,
                    handle = handle,
                    displayName = name,
                    targetRegion = region,
                    niche = niche,
                    notes = notes
                )
                showSocialAccountDialog = false
                editingSocialAccount = null
            }
        )
    }

    if (showAddNicheDialog) {
        AddNicheProfileDialog(
            initialProfile = editingNiche,
            onDismiss = {
                showAddNicheDialog = false
                editingNiche = null
            },
            onSave = { id, name, region, desc, tt, ig, fb, yt ->
                viewModel.saveNicheProfile(
                    id = id,
                    nicheName = name,
                    targetRegion = region,
                    description = desc,
                    tiktokHandle = tt,
                    instagramHandle = ig,
                    facebookHandle = fb,
                    youtubeHandle = yt
                )
                showAddNicheDialog = false
                editingNiche = null
            }
        )
    }

    if (showBackupVaultDialog) {
        BackupVaultDialog(
            linkedBackupUri = linkedBackupUri,
            lastSyncTime = lastSyncTime,
            currentPassphrase = vaultPassphrase,
            connectedDriveEmail = connectedDriveEmail,
            driveSessionActive = driveSessionActive,
            savedGmailSuggestions = aiAccounts.map { it.accountEmail }.filter { it.isNotBlank() },
            onConnectGoogleDriveAccount = { email, rawCookies ->
                viewModel.connectGoogleDriveAccount(email, rawCookies)
            },
            onDisconnectGoogleDriveAccount = {
                viewModel.disconnectGoogleDriveAccount()
            },
            onGetDecryptedDriveCookies = {
                viewModel.getDecryptedDriveCookies()
            },
            onSavePassphrase = { newPass ->
                viewModel.updateVaultPassphrase(newPass)
            },
            onLinkAutoBackupUri = { uri ->
                viewModel.linkAutoBackupFile(uri)
            },
            onTriggerManualSync = {
                viewModel.triggerManualBackupSync()
            },
            onRestoreFromCloudSnapshot = { pass ->
                viewModel.restoreFromLoggedInDriveSnapshot(pass) { success, message ->
                    Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                    if (success) {
                        showBackupVaultDialog = false
                    }
                }
            },
            onRestoreFromUri = { uri, pass ->
                viewModel.restoreFromBackupUri(uri, pass) { success, message ->
                    Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                    if (success) {
                        showBackupVaultDialog = false
                    }
                }
            },
            onDismiss = {
                showBackupVaultDialog = false
            }
        )
    }

    if (showPinSettingsDialog) {
        StudioPinSettingsDialog(
            isPinConfigured = isPinConfigured,
            onSetPin = { pin ->
                viewModel.configureAppPin(pin)
                Toast.makeText(context, "Studio PIN lock enabled", Toast.LENGTH_SHORT).show()
            },
            onDisablePin = {
                viewModel.disableAppPin()
                Toast.makeText(context, "Studio PIN lock removed", Toast.LENGTH_SHORT).show()
            },
            onDismiss = { showPinSettingsDialog = false }
        )
    }
}
