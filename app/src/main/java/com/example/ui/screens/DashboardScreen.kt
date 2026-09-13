package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.PostAdd
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.entity.AiModelAccountEntity
import com.example.data.entity.NicheProfileEntity
import com.example.data.entity.ScriptProjectEntity
import com.example.data.entity.SocialAccountEntity
import com.example.ui.components.DashboardStatGrid
import com.example.ui.components.PlatformEmblemIcon
import com.example.ui.components.ScriptCard
import com.example.ui.theme.BrandFacebook
import com.example.ui.theme.BrandInstagram
import com.example.ui.theme.BrandTikTok
import com.example.ui.theme.BrandYouTube
import com.example.ui.theme.StudioAmberWarning
import com.example.ui.theme.StudioCyanAccent
import com.example.ui.theme.StudioEmeraldSuccess
import com.example.ui.theme.StudioIndigoPrimary

@Composable
fun DashboardScreen(
    scripts: List<ScriptProjectEntity>,
    aiAccounts: List<AiModelAccountEntity>,
    socialAccounts: List<SocialAccountEntity>,
    nicheProfiles: List<NicheProfileEntity>,
    onAddScript: () -> Unit,
    onAddAiAccount: () -> Unit,
    onAddNiche: () -> Unit,
    onNavigateScripts: () -> Unit,
    onNavigateScriptsWithStatus: (String) -> Unit,
    onNavigateAccounts: () -> Unit,
    onNavigateWorkspace: () -> Unit,
    onQuickLaunchNichePlatform: (nicheId: Long, platform: String) -> Unit,
    onSelectNicheInHub: (nicheId: Long) -> Unit,
    onEditScript: (ScriptProjectEntity) -> Unit,
    onDeleteScript: (ScriptProjectEntity) -> Unit,
    onStatusChange: (ScriptProjectEntity, String) -> Unit,
    onLaunchScriptInWorkspace: (ScriptProjectEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val publishedCount = scripts.count { it.status == "PUBLISHED" }
    val scriptedCount = scripts.count { it.status == "SCRIPTED" }
    val recordedCount = scripts.count { it.status == "RECORDED" }
    val ideaCount = scripts.count { it.status == "IDEA" }
    val totalCount = scripts.size.coerceAtLeast(1)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("dashboard_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Command Banner with custom artwork
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF090D16)),
                border = BorderStroke(1.dp, StudioIndigoPrimary.copy(alpha = 0.45f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_studio_hero_1794771540182),
                        contentDescription = "Creator Studio backdrop",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )
                    // Scrim gradient for sharp text legibility
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xFF090D16).copy(alpha = 0.95f),
                                        Color(0xFF090D16).copy(alpha = 0.78f),
                                        Color(0xFF090D16).copy(alpha = 0.4f)
                                    )
                                )
                            )
                    )

                    Column(modifier = Modifier.padding(20.dp)) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = StudioEmeraldSuccess.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, StudioEmeraldSuccess.copy(alpha = 0.4f))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = StudioEmeraldSuccess,
                                    modifier = Modifier.size(7.dp)
                                ) {}
                                Text(
                                    text = "AES-256 HARDWARE VAULT ACTIVE",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = StudioEmeraldSuccess
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "Write. Attribute. Publish.",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "Map every AI Gmail script to its source model and launch isolated USA & UK social sessions in one tap.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFCBD5E1)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onAddScript,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = StudioIndigoPrimary,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("dashboard_add_script_button")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("New Script", fontWeight = FontWeight.Bold)
                            }

                            FilledTonalButton(
                                onClick = onNavigateWorkspace,
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = Color.White.copy(alpha = 0.14f),
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("dashboard_open_workspace_button")
                            ) {
                                Icon(Icons.Default.Hub, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Niche Vault", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Guided 3-Step Flow Strip
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    WorkflowStepChip("1. AI Login", onClick = onAddAiAccount)
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    WorkflowStepChip("2. Script", onClick = onAddScript)
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    WorkflowStepChip("3. Post in Niche", onClick = onNavigateWorkspace)
                }
            }
        }

        // Quick-Launch Niche Cards (Direct 1-Tap Access to Tech / Finance 4-Platform Containers)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Quick-Launch Niches",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Tap any emblem to launch its isolated login container",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = StudioIndigoPrimary.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, StudioIndigoPrimary.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onAddNiche() }
                    ) {
                        Text(
                            text = "+ New Niche",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                if (nicheProfiles.isEmpty()) {
                    OutlinedButton(
                        onClick = onAddNiche,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Create Your First Niche (e.g. Tech or Finance)")
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        nicheProfiles.forEach { niche ->
                            val nicheScriptCount = scripts.count { it.nicheId == niche.id }
                            QuickNicheLaunchCard(
                                niche = niche,
                                scriptCount = nicheScriptCount,
                                onOpenHub = { onSelectNicheInHub(niche.id) },
                                onLaunchPlatform = { platform ->
                                    onQuickLaunchNichePlatform(niche.id, platform)
                                }
                            )
                        }
                    }
                }
            }
        }

        // Stats Overview Grid
        item {
            DashboardStatGrid(
                scriptsCount = scripts.size,
                aiCount = aiAccounts.size,
                socialCount = nicheProfiles.size * 4 + socialAccounts.size,
                publishedCount = publishedCount,
                onNavigateScripts = onNavigateScripts,
                onNavigateAccounts = onNavigateAccounts
            )
        }

        // Interactive Production Pipeline Progress Card
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Production Pipeline",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Tap stage to filter",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Segmented visual progress bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        if (ideaCount > 0) {
                            Box(
                                modifier = Modifier
                                    .weight(ideaCount.toFloat() / totalCount)
                                    .fillMaxHeight()
                                    .background(MaterialTheme.colorScheme.outline)
                            )
                        }
                        if (scriptedCount > 0) {
                            Box(
                                modifier = Modifier
                                    .weight(scriptedCount.toFloat() / totalCount)
                                    .fillMaxHeight()
                                    .background(StudioAmberWarning)
                            )
                        }
                        if (recordedCount > 0) {
                            Box(
                                modifier = Modifier
                                    .weight(recordedCount.toFloat() / totalCount)
                                    .fillMaxHeight()
                                    .background(StudioIndigoPrimary)
                            )
                        }
                        if (publishedCount > 0) {
                            Box(
                                modifier = Modifier
                                    .weight(publishedCount.toFloat() / totalCount)
                                    .fillMaxHeight()
                                    .background(StudioEmeraldSuccess)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PipelineStepBadge(
                            label = "Ideas",
                            count = ideaCount.toString(),
                            color = MaterialTheme.colorScheme.outline,
                            onClick = { onNavigateScriptsWithStatus("IDEA") },
                            modifier = Modifier.weight(1f)
                        )
                        PipelineStepBadge(
                            label = "Scripted",
                            count = scriptedCount.toString(),
                            color = StudioAmberWarning,
                            onClick = { onNavigateScriptsWithStatus("SCRIPTED") },
                            modifier = Modifier.weight(1f)
                        )
                        PipelineStepBadge(
                            label = "Recorded",
                            count = recordedCount.toString(),
                            color = StudioIndigoPrimary,
                            onClick = { onNavigateScriptsWithStatus("RECORDED") },
                            modifier = Modifier.weight(1f)
                        )
                        PipelineStepBadge(
                            label = "Live",
                            count = publishedCount.toString(),
                            color = StudioEmeraldSuccess,
                            onClick = { onNavigateScriptsWithStatus("PUBLISHED") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Recent Scripts Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent Scripts & Attribution",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "See All (${scripts.size})",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { onNavigateScripts() }
                        .padding(4.dp)
                )
            }
        }

        // Recent scripts list
        if (scripts.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.PostAdd, contentDescription = null, modifier = Modifier.size(36.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No scripts yet. Tap 'New Script' to record your first AI-attributed video script!", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        } else {
            items(scripts.take(3), key = { it.id }) { script ->
                ScriptCard(
                    script = script,
                    onEdit = onEditScript,
                    onDelete = onDeleteScript,
                    onStatusChange = onStatusChange,
                    onLaunchInWorkspace = onLaunchScriptInWorkspace
                )
            }
        }
    }
}

@Composable
private fun WorkflowStepChip(label: String, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = StudioIndigoPrimary.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, StudioIndigoPrimary.copy(alpha = 0.3f)),
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable { onClick() }
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun QuickNicheLaunchCard(
    niche: NicheProfileEntity,
    scriptCount: Int,
    onOpenHub: () -> Unit,
    onLaunchPlatform: (String) -> Unit
) {
    val savedCount = listOf(
        niche.instagramEncryptedSession,
        niche.facebookEncryptedSession,
        niche.tiktokEncryptedSession,
        niche.youtubeEncryptedSession
    ).count { it.isNotBlank() }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, StudioIndigoPrimary.copy(alpha = 0.3f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .width(268.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable { onOpenHub() }
            .testTag("quick_niche_card_${niche.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(StudioIndigoPrimary.copy(alpha = 0.14f), Color.Transparent),
                            center = Offset(size.width * 0.85f, size.height * 0.15f),
                            radius = size.width * 0.6f
                        )
                    )
                }
                .padding(14.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = niche.nicheName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = StudioCyanAccent.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, StudioCyanAccent.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = niche.targetRegion,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = StudioCyanAccent,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "$scriptCount scripts • $savedCount/4 vaults locked",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MiniPlatformPill(
                        platform = "Instagram",
                        code = "IG",
                        saved = niche.instagramEncryptedSession.isNotBlank(),
                        color = BrandInstagram,
                        onClick = { onLaunchPlatform("Instagram") },
                        modifier = Modifier.weight(1f)
                    )
                    MiniPlatformPill(
                        platform = "Facebook",
                        code = "FB",
                        saved = niche.facebookEncryptedSession.isNotBlank(),
                        color = BrandFacebook,
                        onClick = { onLaunchPlatform("Facebook") },
                        modifier = Modifier.weight(1f)
                    )
                    MiniPlatformPill(
                        platform = "TikTok",
                        code = "TT",
                        saved = niche.tiktokEncryptedSession.isNotBlank(),
                        color = BrandTikTok,
                        onClick = { onLaunchPlatform("TikTok") },
                        modifier = Modifier.weight(1f)
                    )
                    MiniPlatformPill(
                        platform = "YouTube",
                        code = "YT",
                        saved = niche.youtubeEncryptedSession.isNotBlank(),
                        color = BrandYouTube,
                        onClick = { onLaunchPlatform("YouTube") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniPlatformPill(
    platform: String,
    code: String,
    saved: Boolean,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        border = BorderStroke(
            1.dp,
            if (saved) StudioEmeraldSuccess else color.copy(alpha = 0.35f)
        ),
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable { onClick() }
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(vertical = 6.dp)
        ) {
            PlatformEmblemIcon(platform = platform, size = 24.dp)
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = code,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (saved) {
                    Spacer(modifier = Modifier.width(2.dp))
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = "Saved session",
                        tint = StudioEmeraldSuccess,
                        modifier = Modifier.size(10.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PipelineStepBadge(
    label: String,
    count: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.4f)),
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = count,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = color
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
