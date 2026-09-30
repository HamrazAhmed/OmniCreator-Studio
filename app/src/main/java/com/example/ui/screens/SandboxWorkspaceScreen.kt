package com.example.ui.screens

import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebStorage
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.entity.AiModelAccountEntity
import com.example.data.entity.NicheProfileEntity
import com.example.data.entity.ScriptProjectEntity
import com.example.security.WebViewSecurityPolicy
import com.example.ui.components.PlatformEmblemIcon
import com.example.ui.theme.BrandChatGPT
import com.example.ui.theme.BrandClaude
import com.example.ui.theme.BrandFacebook
import com.example.ui.theme.BrandGemini
import com.example.ui.theme.BrandInstagram
import com.example.ui.theme.BrandTikTok
import com.example.ui.theme.BrandYouTube
import com.example.ui.theme.StudioAmberWarning
import com.example.ui.theme.StudioCyanAccent
import com.example.ui.theme.StudioEmeraldSuccess
import com.example.ui.theme.StudioIndigoPrimary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine

@Composable
fun SandboxWorkspaceScreen(
    nicheProfiles: List<NicheProfileEntity>,
    scripts: List<ScriptProjectEntity>,
    selectedNicheId: Long?,
    activePlatform: String?,
    activeAiWebAccount: AiModelAccountEntity?,
    onSelectNiche: (Long?) -> Unit,
    onSelectPlatform: (String?) -> Unit,
    onCloseAiWeb: () -> Unit,
    onAddNiche: () -> Unit,
    onEditNiche: (NicheProfileEntity) -> Unit,
    onDeleteNiche: (NicheProfileEntity) -> Unit,
    onViewNicheScripts: (Long) -> Unit,
    onMarkScriptPublished: (ScriptProjectEntity) -> Unit,
    onAddScriptFromAiWeb: () -> Unit,
    onSaveEncryptedSession: (nicheId: Long, platform: String, cookies: String) -> Unit,
    onClearEncryptedSession: (nicheId: Long, platform: String) -> Unit,
    onGetDecryptedSession: (profile: NicheProfileEntity, platform: String) -> String,
    modifier: Modifier = Modifier
) {
    val activeNiche = nicheProfiles.find { it.id == selectedNicheId } ?: nicheProfiles.firstOrNull()

    when {
        activeAiWebAccount != null -> {
            ActiveAiWebContainer(
                aiAccount = activeAiWebAccount,
                onBack = onCloseAiWeb,
                onAddScript = onAddScriptFromAiWeb,
                modifier = modifier
            )
        }
        activePlatform != null && activeNiche != null -> {
            ActivePlatformWebViewContainer(
                niche = activeNiche,
                platform = activePlatform,
                scripts = scripts,
                onBack = { onSelectPlatform(null) },
                onSwitchPlatform = { nextPlatform -> onSelectPlatform(nextPlatform) },
                onMarkScriptPublished = onMarkScriptPublished,
                onSaveEncryptedSession = onSaveEncryptedSession,
                onClearEncryptedSession = onClearEncryptedSession,
                onGetDecryptedSession = onGetDecryptedSession,
                modifier = modifier
            )
        }
        else -> {
            NicheDashboardView(
                nicheProfiles = nicheProfiles,
                scripts = scripts,
                activeNiche = activeNiche,
                onSelectNiche = onSelectNiche,
                onOpenPlatform = onSelectPlatform,
                onAddNiche = onAddNiche,
                onEditNiche = onEditNiche,
                onDeleteNiche = onDeleteNiche,
                onViewNicheScripts = onViewNicheScripts,
                modifier = modifier
            )
        }
    }
}

@Composable
fun NicheDashboardView(
    nicheProfiles: List<NicheProfileEntity>,
    scripts: List<ScriptProjectEntity>,
    activeNiche: NicheProfileEntity?,
    onSelectNiche: (Long?) -> Unit,
    onOpenPlatform: (String) -> Unit,
    onAddNiche: () -> Unit,
    onEditNiche: (NicheProfileEntity) -> Unit,
    onDeleteNiche: (NicheProfileEntity) -> Unit,
    onViewNicheScripts: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("niche_dashboard_view"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Security Vault Status Pill + New Niche CTA
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = StudioEmeraldSuccess.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, StudioEmeraldSuccess.copy(alpha = 0.35f))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            Icons.Default.Lock,
                            contentDescription = "AES-256 Vault",
                            tint = StudioEmeraldSuccess,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "AES-256 Hardware Keystore Vault",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = StudioEmeraldSuccess
                        )
                    }
                }

                FilledTonalButton(
                    onClick = onAddNiche,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    modifier = Modifier
                        .height(36.dp)
                        .testTag("add_niche_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("New Niche", style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        // Niche Cards Selector
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "1. Pick a Niche Account Group",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                if (nicheProfiles.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        nicheProfiles.forEach { profile ->
                            val isSelected = activeNiche?.id == profile.id
                            val savedCount = listOf(
                                profile.instagramEncryptedSession,
                                profile.facebookEncryptedSession,
                                profile.tiktokEncryptedSession,
                                profile.youtubeEncryptedSession
                            ).count { it.isNotBlank() }

                            NicheSelectorCard(
                                profile = profile,
                                isSelected = isSelected,
                                savedSessionsCount = savedCount,
                                onClick = { onSelectNiche(profile.id) }
                            )
                        }
                    }
                }
            }
        }

        // Active Niche 4-Platform Bento Container
        if (activeNiche == null) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "No niche workspaces yet. Create your first niche (e.g. Tech or Finance) to group Instagram, Facebook, TikTok, and YouTube logins.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(onClick = onAddNiche) {
                            Text("Create Niche Workspace")
                        }
                    }
                }
            }
        } else {
            val nicheScriptCount = scripts.count { it.nicheId == activeNiche.id }

            item {
                ElevatedCard(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        // Niche Header
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = activeNiche.nicheName,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = StudioCyanAccent.copy(alpha = 0.15f),
                                        border = BorderStroke(1.dp, StudioCyanAccent.copy(alpha = 0.4f))
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Icon(Icons.Default.Public, contentDescription = null, modifier = Modifier.size(12.dp), tint = StudioCyanAccent)
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Text(
                                                text = activeNiche.targetRegion,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = StudioCyanAccent
                                            )
                                        }
                                    }
                                }
                                if (activeNiche.description.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = activeNiche.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Row {
                                IconButton(
                                    onClick = { onEditNiche(activeNiche) },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit Niche", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                                }
                                IconButton(
                                    onClick = { onDeleteNiche(activeNiche) },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete Niche", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "2. Tap any channel to open its isolated login:",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            AssistChip(
                                onClick = { onViewNicheScripts(activeNiche.id) },
                                leadingIcon = {
                                    Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(14.dp))
                                },
                                label = { Text("$nicheScriptCount Scripts", style = MaterialTheme.typography.labelSmall) }
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // 2x2 Bento Grid of 4 Platforms inside this Niche
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                PlatformBentoTile(
                                    platformName = "Instagram",
                                    handle = activeNiche.instagramHandle,
                                    hasEncryptedSession = activeNiche.instagramEncryptedSession.isNotBlank(),
                                    lastLogin = activeNiche.instagramLastLoginTime,
                                    brandColor = BrandInstagram,
                                    testTag = "open_instagram_${activeNiche.id}",
                                    onOpen = { onOpenPlatform("Instagram") },
                                    modifier = Modifier.weight(1f)
                                )
                                PlatformBentoTile(
                                    platformName = "Facebook",
                                    handle = activeNiche.facebookHandle,
                                    hasEncryptedSession = activeNiche.facebookEncryptedSession.isNotBlank(),
                                    lastLogin = activeNiche.facebookLastLoginTime,
                                    brandColor = BrandFacebook,
                                    testTag = "open_facebook_${activeNiche.id}",
                                    onOpen = { onOpenPlatform("Facebook") },
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                PlatformBentoTile(
                                    platformName = "TikTok",
                                    handle = activeNiche.tiktokHandle,
                                    hasEncryptedSession = activeNiche.tiktokEncryptedSession.isNotBlank(),
                                    lastLogin = activeNiche.tiktokLastLoginTime,
                                    brandColor = BrandTikTok,
                                    testTag = "open_tiktok_${activeNiche.id}",
                                    onOpen = { onOpenPlatform("TikTok") },
                                    modifier = Modifier.weight(1f)
                                )
                                PlatformBentoTile(
                                    platformName = "YouTube",
                                    handle = activeNiche.youtubeHandle,
                                    hasEncryptedSession = activeNiche.youtubeEncryptedSession.isNotBlank(),
                                    lastLogin = activeNiche.youtubeLastLoginTime,
                                    brandColor = BrandYouTube,
                                    testTag = "open_youtube_${activeNiche.id}",
                                    onOpen = { onOpenPlatform("YouTube") },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NicheSelectorCard(
    profile: NicheProfileEntity,
    isSelected: Boolean,
    savedSessionsCount: Int,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) StudioIndigoPrimary.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) StudioIndigoPrimary else MaterialTheme.colorScheme.surfaceVariant
        ),
        modifier = Modifier
            .width(184.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .testTag("niche_chip_${profile.id}")
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = StudioCyanAccent.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = profile.targetRegion,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = StudioCyanAccent,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Text(
                    text = "$savedSessionsCount/4 locked",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (savedSessionsCount > 0) StudioEmeraldSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = profile.nicheName,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun PlatformBentoTile(
    platformName: String,
    handle: String,
    hasEncryptedSession: Boolean,
    lastLogin: Long,
    brandColor: Color,
    testTag: String,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
        border = BorderStroke(
            1.dp,
            if (hasEncryptedSession) StudioEmeraldSuccess.copy(alpha = 0.7f) else brandColor.copy(alpha = 0.35f)
        ),
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable { onOpen() }
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(brandColor.copy(alpha = 0.18f), Color.Transparent),
                            center = Offset(size.width * 0.9f, size.height * 0.15f),
                            radius = size.width * 0.65f
                        )
                    )
                }
                .padding(14.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PlatformEmblemIcon(
                        platform = platformName,
                        size = 40.dp
                    )

                    if (hasEncryptedSession) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = StudioEmeraldSuccess.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, StudioEmeraldSuccess.copy(alpha = 0.45f))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            ) {
                                Icon(
                                    Icons.Default.CheckCircle,
                                    contentDescription = "Session saved",
                                    tint = StudioEmeraldSuccess,
                                    modifier = Modifier.size(11.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "Saved",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = StudioEmeraldSuccess
                                )
                            }
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)
                        ) {
                            Icon(
                                Icons.Default.Lock,
                                contentDescription = "Tap to login",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .padding(6.dp)
                                    .size(14.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = platformName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = handle.ifBlank { "Tap to configure" },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (handle.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(6.dp))

                val subLabel = if (hasEncryptedSession && lastLogin > 0) {
                    "Locked ${SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date(lastLogin))}"
                } else {
                    "Launch Container →"
                }
                Text(
                    text = subLabel,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Medium,
                    color = if (hasEncryptedSession) StudioEmeraldSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private suspend fun resetAndRestoreIsolatedCookies(
    targetUrl: String,
    decryptedCookies: String
) {
    val cookieManager = CookieManager.getInstance()
    cookieManager.setAcceptCookie(true)
    suspendCancellableCoroutine<Unit> { cont ->
        cookieManager.removeAllCookies {
            if (cont.isActive) cont.resume(Unit)
        }
    }
    try {
        WebStorage.getInstance().deleteAllData()
    } catch (_: Exception) {
    }

    if (decryptedCookies.isNotBlank()) {
        decryptedCookies.split(";").forEach { cookiePart ->
            val trimmed = cookiePart.trim()
            if (trimmed.isNotEmpty()) {
                cookieManager.setCookie(targetUrl, trimmed)
            }
        }
    }
    cookieManager.flush()
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun ActivePlatformWebViewContainer(
    niche: NicheProfileEntity,
    platform: String,
    scripts: List<ScriptProjectEntity>,
    onBack: () -> Unit,
    onSwitchPlatform: (String) -> Unit,
    onMarkScriptPublished: (ScriptProjectEntity) -> Unit,
    onSaveEncryptedSession: (nicheId: Long, platform: String, cookies: String) -> Unit,
    onClearEncryptedSession: (nicheId: Long, platform: String) -> Unit,
    onGetDecryptedSession: (profile: NicheProfileEntity, platform: String) -> String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val url = when (platform.lowercase()) {
        "tiktok" -> "https://www.tiktok.com"
        "instagram" -> "https://www.instagram.com"
        "facebook" -> "https://business.facebook.com/creatorstudio"
        "youtube" -> "https://studio.youtube.com"
        else -> "https://www.google.com"
    }

    var webViewInstance by remember { mutableStateOf<WebView?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var isSessionReady by remember { mutableStateOf(false) }
    var progress by remember { mutableIntStateOf(0) }
    var currentUrl by remember { mutableStateOf(url) }
    var showTeleprompter by remember { mutableStateOf(false) }

    LaunchedEffect(niche.id, platform) {
        isSessionReady = false
        currentUrl = url
        val decrypted = onGetDecryptedSession(niche, platform)
        resetAndRestoreIsolatedCookies(url, decrypted)
        isSessionReady = true
        webViewInstance?.loadUrl(url)
    }

    DisposableEffect(niche.id, platform) {
        onDispose {
            WebViewSecurityPolicy.purgeWebViewSessionState()
        }
    }

    val matchingScript = remember(scripts, niche.id, platform) {
        scripts.firstOrNull {
            it.nicheId == niche.id &&
                it.targetPlatform.contains(platform, ignoreCase = true) &&
                it.status != "PUBLISHED"
        } ?: scripts.firstOrNull {
            it.nicheId == niche.id && it.targetPlatform.contains(platform, ignoreCase = true)
        } ?: scripts.firstOrNull {
            it.targetPlatform.contains(platform, ignoreCase = true)
        } ?: scripts.firstOrNull()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("active_platform_container")
    ) {
        // Platform Header + Quick Switcher
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 3.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("back_to_niche_hub")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Niche Hub")
                        }

                        PlatformEmblemIcon(platform = platform, size = 32.dp)
                        Spacer(modifier = Modifier.width(8.dp))

                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "${niche.nicheName} • $platform",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    Icons.Default.Lock,
                                    contentDescription = "Encrypted Session",
                                    tint = StudioEmeraldSuccess,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Text(
                                text = "Isolated AES-256 Vault",
                                style = MaterialTheme.typography.labelSmall,
                                color = StudioEmeraldSuccess
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                val cookies = CookieManager.getInstance().getCookie(currentUrl) ?: ""
                                if (cookies.isNotBlank()) {
                                    onSaveEncryptedSession(niche.id, platform, cookies)
                                    Toast.makeText(context, "Session encrypted & locked for ${niche.nicheName} ($platform)", Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(context, "Login first so session cookies exist to save", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.testTag("save_session_button")
                        ) {
                            Icon(Icons.Default.Save, contentDescription = "Save & Encrypt Session", tint = StudioEmeraldSuccess)
                        }

                        IconButton(
                            onClick = {
                                CookieManager.getInstance().removeAllCookies(null)
                                CookieManager.getInstance().flush()
                                webViewInstance?.clearCache(true)
                                onClearEncryptedSession(niche.id, platform)
                                webViewInstance?.loadUrl(url)
                                Toast.makeText(context, "Cleared $platform session for ${niche.nicheName}", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.testTag("clear_session_button")
                        ) {
                            Icon(Icons.Default.DeleteSweep, contentDescription = "Reset Session", tint = StudioAmberWarning)
                        }

                        IconButton(
                            onClick = {
                                val parsed = Uri.parse(currentUrl)
                                if (WebViewSecurityPolicy.isAllowedHttpsUrl(parsed, WebViewSecurityPolicy.SOCIAL_PLATFORM_DOMAINS)) {
                                    try {
                                        val intent = Intent(Intent.ACTION_VIEW, parsed)
                                        context.startActivity(intent)
                                    } catch (_: Exception) {
                                        Toast.makeText(context, "Could not open external browser", Toast.LENGTH_SHORT).show()
                                    }
                                } else {
                                    Toast.makeText(context, "Blocked unsafe URL scheme", Toast.LENGTH_SHORT).show()
                                }
                            }
                        ) {
                            Icon(Icons.Default.OpenInBrowser, contentDescription = "Open in external browser", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }

                // Quick 1-Tap Switcher between the 4 platforms inside the same Niche
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("Instagram", "Facebook", "TikTok", "YouTube").forEach { p ->
                        val isCurrent = p.equals(platform, ignoreCase = true)
                        FilterChip(
                            selected = isCurrent,
                            onClick = {
                                if (!isCurrent) onSwitchPlatform(p)
                            },
                            label = { Text(p, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = StudioIndigoPrimary.copy(alpha = 0.2f)
                            )
                        )
                    }
                }
            }
        }

        if (isLoading) {
            LinearProgressIndicator(
                progress = { progress / 100f },
                modifier = Modifier.fillMaxWidth(),
                color = StudioIndigoPrimary
            )
        }

        // WebView Container
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
        ) {
            if (!isSessionReady) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = StudioIndigoPrimary)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Unlocking ${niche.nicheName} • $platform vault...",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                AndroidView(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("niche_webview"),
                    factory = { ctx ->
                        WebView(ctx).apply {
                            webViewInstance = this
                            WebViewSecurityPolicy.configureHardenedWebView(this)

                            webViewClient = object : WebViewClient() {
                                override fun onPageStarted(view: WebView?, pageUrl: String?, favicon: Bitmap?) {
                                    isLoading = true
                                    pageUrl?.let { currentUrl = it }
                                }

                                override fun onPageFinished(view: WebView?, pageUrl: String?) {
                                    isLoading = false
                                    pageUrl?.let {
                                        val parsed = Uri.parse(it)
                                        if (WebViewSecurityPolicy.isAllowedHttpsUrl(parsed, WebViewSecurityPolicy.SOCIAL_PLATFORM_DOMAINS)) {
                                            val cookies = CookieManager.getInstance().getCookie(it) ?: ""
                                            if (cookies.isNotBlank()) {
                                                onSaveEncryptedSession(niche.id, platform, cookies)
                                            }
                                        }
                                    }
                                }

                                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                                    val allowed = WebViewSecurityPolicy.isAllowedHttpsUrl(
                                        request?.url,
                                        WebViewSecurityPolicy.SOCIAL_PLATFORM_DOMAINS
                                    )
                                    if (!allowed) {
                                        Toast.makeText(ctx, "Blocked navigation outside trusted platform domains", Toast.LENGTH_SHORT).show()
                                    }
                                    return !allowed
                                }
                            }

                            webChromeClient = object : WebChromeClient() {
                                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                    progress = newProgress
                                    if (newProgress >= 100) isLoading = false
                                }
                            }

                            loadUrl(url)
                        }
                    },
                    update = { webView ->
                        webViewInstance = webView
                    }
                )
            }
        }

        // Expandable In-Workspace Script Teleprompter / Paste Drawer
        if (matchingScript != null) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    AnimatedVisibility(visible = showTeleprompter) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${matchingScript.aiProvider} • ${matchingScript.aiModelAccountEmail}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = matchingScript.status,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = StudioAmberWarning
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            if (matchingScript.hook.isNotBlank()) {
                                Text(
                                    text = "HOOK: ${matchingScript.hook}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                            }
                            Text(
                                text = matchingScript.body,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (matchingScript.callToAction.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "CTA: ${matchingScript.callToAction}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        val fullText = "${matchingScript.hook}\n\n${matchingScript.body}\n\n${matchingScript.callToAction}"
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        clipboard.setPrimaryClip(ClipData.newPlainText("Script", fullText.trim()))
                                        Toast.makeText(context, "Script copied!", Toast.LENGTH_SHORT).show()
                                    },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                                    modifier = Modifier.height(32.dp)
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Copy Script", style = MaterialTheme.typography.labelSmall)
                                }
                                if (matchingScript.status != "PUBLISHED") {
                                    Button(
                                        onClick = {
                                            onMarkScriptPublished(matchingScript)
                                            Toast.makeText(context, "Marked as PUBLISHED!", Toast.LENGTH_SHORT).show()
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = StudioEmeraldSuccess),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                                        modifier = Modifier.height(32.dp)
                                    ) {
                                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Mark Published", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                }
            }
        }

        // Bottom Web Navigation + Quick Script Toggle
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            if (webViewInstance?.canGoBack() == true) webViewInstance?.goBack()
                        }
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    IconButton(
                        onClick = { webViewInstance?.reload() }
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Reload")
                    }
                }

                if (matchingScript != null) {
                    AssistChip(
                        onClick = { showTeleprompter = !showTeleprompter },
                        leadingIcon = {
                            Icon(
                                if (showTeleprompter) Icons.Default.ExpandMore else Icons.Default.ExpandLess,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = {
                            Text(
                                text = "Script: ${matchingScript.title.take(18)}...",
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1
                            )
                        }
                    )
                } else {
                    Text(
                        text = "Encrypted Vault Active",
                        style = MaterialTheme.typography.labelSmall,
                        color = StudioEmeraldSuccess,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun ActiveAiWebContainer(
    aiAccount: AiModelAccountEntity,
    onBack: () -> Unit,
    onAddScript: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val aiUrl = when {
        aiAccount.provider.contains("Claude", ignoreCase = true) -> "https://claude.ai"
        aiAccount.provider.contains("Gemini", ignoreCase = true) -> "https://gemini.google.com"
        aiAccount.provider.contains("Perplexity", ignoreCase = true) -> "https://www.perplexity.ai"
        else -> "https://chatgpt.com"
    }
    val aiColor = when {
        aiAccount.provider.contains("Claude", ignoreCase = true) -> BrandClaude
        aiAccount.provider.contains("Gemini", ignoreCase = true) -> BrandGemini
        else -> BrandChatGPT
    }

    var webViewInstance by remember { mutableStateOf<WebView?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var progress by remember { mutableIntStateOf(0) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("active_ai_web_container")
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 3.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.SmartToy, contentDescription = null, tint = aiColor, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = aiAccount.provider,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = aiAccount.accountEmail,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("Gmail", aiAccount.accountEmail))
                            Toast.makeText(context, "Copied ${aiAccount.accountEmail}", Toast.LENGTH_SHORT).show()
                        }
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy Email", tint = MaterialTheme.colorScheme.primary)
                    }
                    FilledTonalButton(
                        onClick = onAddScript,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Save Script", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        if (isLoading) {
            LinearProgressIndicator(
                progress = { progress / 100f },
                modifier = Modifier.fillMaxWidth(),
                color = aiColor
            )
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    WebView(ctx).apply {
                        webViewInstance = this
                        WebViewSecurityPolicy.configureHardenedWebView(this)
                        webViewClient = object : WebViewClient() {
                            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                isLoading = true
                            }
                            override fun onPageFinished(view: WebView?, url: String?) {
                                isLoading = false
                            }
                            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                                val allowed = WebViewSecurityPolicy.isAllowedHttpsUrl(
                                    request?.url,
                                    WebViewSecurityPolicy.AI_PORTAL_DOMAINS
                                )
                                if (!allowed) {
                                    Toast.makeText(ctx, "Blocked untrusted external redirect", Toast.LENGTH_SHORT).show()
                                }
                                return !allowed
                            }
                        }
                        webChromeClient = object : WebChromeClient() {
                            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                progress = newProgress
                                if (newProgress >= 100) isLoading = false
                            }
                        }
                        loadUrl(aiUrl)
                    }
                }
            )
        }
    }
}
