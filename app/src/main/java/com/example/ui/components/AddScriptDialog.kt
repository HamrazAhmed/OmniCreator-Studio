package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.entity.AiModelAccountEntity
import com.example.data.entity.NicheProfileEntity
import com.example.data.entity.ScriptProjectEntity
import com.example.data.entity.SocialAccountEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddScriptDialog(
    initialScript: ScriptProjectEntity? = null,
    aiAccounts: List<AiModelAccountEntity>,
    nicheProfiles: List<NicheProfileEntity>,
    socialAccounts: List<SocialAccountEntity>,
    onDismiss: () -> Unit,
    onSave: (
        id: Long,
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
    ) -> Unit
) {
    var title by remember { mutableStateOf(initialScript?.title ?: "") }
    var hook by remember { mutableStateOf(initialScript?.hook ?: "") }
    var body by remember { mutableStateOf(initialScript?.body ?: "") }
    var cta by remember { mutableStateOf(initialScript?.callToAction ?: "") }
    var promptUsed by remember { mutableStateOf(initialScript?.promptUsed ?: "") }
    var tags by remember { mutableStateOf(initialScript?.tags ?: "") }

    var selectedAiId by remember {
        mutableStateOf(initialScript?.aiModelAccountId ?: aiAccounts.firstOrNull()?.id)
    }
    var selectedNicheId by remember {
        mutableStateOf(initialScript?.nicheId ?: nicheProfiles.firstOrNull()?.id)
    }
    var selectedSocialId by remember {
        mutableStateOf(initialScript?.targetSocialAccountId)
    }
    var selectedPlatform by remember {
        val raw = initialScript?.targetPlatform ?: "TikTok"
        mutableStateOf(
            when {
                raw.contains("Instagram", ignoreCase = true) -> "Instagram"
                raw.contains("Facebook", ignoreCase = true) -> "Facebook"
                raw.contains("YouTube", ignoreCase = true) -> "YouTube"
                else -> "TikTok"
            }
        )
    }
    var selectedStatus by remember {
        mutableStateOf(initialScript?.status ?: "SCRIPTED")
    }

    val platforms = listOf("TikTok", "Instagram", "Facebook", "YouTube")
    val statuses = listOf("IDEA", "SCRIPTED", "RECORDED", "PUBLISHED")

    var platformExpanded by remember { mutableStateOf(false) }
    var statusExpanded by remember { mutableStateOf(false) }
    var aiExpanded by remember { mutableStateOf(false) }
    var nicheExpanded by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (initialScript == null) "New Script & Attribution" else "Edit Script",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("dialog_close_button")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close dialog")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Video / Script Title *") },
                    placeholder = { Text("e.g. Top 3 AI Video Editors") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("script_title_input"),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                // AI Model Account Selector (Key Attribution requirement)
                Text(
                    text = "1. Written By (AI Account & Gmail)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                ExposedDropdownMenuBox(
                    expanded = aiExpanded,
                    onExpandedChange = { aiExpanded = !aiExpanded }
                ) {
                    val currentAi = aiAccounts.find { it.id == selectedAiId }
                    val currentAiLabel = currentAi?.let { "${it.provider} • ${it.accountEmail}" } ?: "Select AI Account"

                    OutlinedTextField(
                        value = currentAiLabel,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("AI Model & Gmail Login") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = aiExpanded) },
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                            .testTag("ai_account_dropdown")
                    )
                    ExposedDropdownMenu(
                        expanded = aiExpanded,
                        onDismissRequest = { aiExpanded = false }
                    ) {
                        aiAccounts.forEach { ai ->
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text("${ai.provider} (${ai.accountLabel})", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                        Text(ai.accountEmail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                },
                                onClick = {
                                    selectedAiId = ai.id
                                    aiExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Niche Selector
                Text(
                    text = "2. Publish Destination (Niche & Platform)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                ExposedDropdownMenuBox(
                    expanded = nicheExpanded,
                    onExpandedChange = { nicheExpanded = !nicheExpanded }
                ) {
                    val currentNiche = nicheProfiles.find { it.id == selectedNicheId }
                    val currentNicheLabel = currentNiche?.let { "${it.nicheName} [${it.targetRegion}]" } ?: "Select Niche Workspace"

                    OutlinedTextField(
                        value = currentNicheLabel,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Target Niche") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = nicheExpanded) },
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                            .testTag("script_niche_dropdown")
                    )
                    ExposedDropdownMenu(
                        expanded = nicheExpanded,
                        onDismissRequest = { nicheExpanded = false }
                    ) {
                        nicheProfiles.forEach { niche ->
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text("${niche.nicheName} [${niche.targetRegion}]", fontWeight = FontWeight.SemiBold)
                                        Text(
                                            "TT: ${niche.tiktokHandle.ifBlank { "-" }} • IG: ${niche.instagramHandle.ifBlank { "-" }}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                },
                                onClick = {
                                    selectedNicheId = niche.id
                                    selectedSocialId = null
                                    nicheExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Platform & Status row
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(modifier = Modifier.weight(1f)) {
                        ExposedDropdownMenuBox(
                            expanded = platformExpanded,
                            onExpandedChange = { platformExpanded = !platformExpanded }
                        ) {
                            OutlinedTextField(
                                value = selectedPlatform,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Platform") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = platformExpanded) },
                                modifier = Modifier
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = platformExpanded,
                                onDismissRequest = { platformExpanded = false }
                            ) {
                                platforms.forEach { p ->
                                    DropdownMenuItem(
                                        text = { Text(p) },
                                        onClick = {
                                            selectedPlatform = p
                                            platformExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        ExposedDropdownMenuBox(
                            expanded = statusExpanded,
                            onExpandedChange = { statusExpanded = !statusExpanded }
                        ) {
                            OutlinedTextField(
                                value = selectedStatus,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Status") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = statusExpanded) },
                                modifier = Modifier
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = statusExpanded,
                                onDismissRequest = { statusExpanded = false }
                            ) {
                                statuses.forEach { s ->
                                    DropdownMenuItem(
                                        text = { Text(s) },
                                        onClick = {
                                            selectedStatus = s
                                            statusExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = hook,
                    onValueChange = { hook = it },
                    label = { Text("0-3s Hook (Opening Line)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("script_hook_input"),
                    minLines = 2,
                    maxLines = 4
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it },
                    label = { Text("Script Core / Body *") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 120.dp)
                        .testTag("script_body_input"),
                    minLines = 4
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = cta,
                    onValueChange = { cta = it },
                    label = { Text("Call to Action (CTA)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("script_cta_input"),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = promptUsed,
                    onValueChange = { promptUsed = it },
                    label = { Text("Prompt Used with GPT / Claude (Optional)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("script_prompt_input"),
                    minLines = 2,
                    maxLines = 4
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = tags,
                    onValueChange = { tags = it },
                    label = { Text("Tags (comma separated)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("cancel_script_button")
                    ) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                    Button(
                        onClick = {
                            if (title.isNotBlank() && body.isNotBlank()) {
                                onSave(
                                    initialScript?.id ?: 0L,
                                    title,
                                    hook,
                                    body,
                                    cta,
                                    promptUsed,
                                    selectedAiId,
                                    selectedNicheId,
                                    selectedSocialId,
                                    selectedPlatform,
                                    selectedStatus,
                                    tags
                                )
                            }
                        },
                        enabled = title.isNotBlank() && body.isNotBlank(),
                        modifier = Modifier.testTag("save_script_button")
                    ) {
                        Text("Save Script")
                    }
                }
            }
        }
    }
}
