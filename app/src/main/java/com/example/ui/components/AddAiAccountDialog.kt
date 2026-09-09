package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.entity.AiModelAccountEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddAiAccountDialog(
    initialAccount: AiModelAccountEntity? = null,
    onDismiss: () -> Unit,
    onSave: (
        id: Long,
        provider: String,
        accountEmail: String,
        accountLabel: String,
        purposeOrPersona: String,
        subscriptionTier: String,
        notes: String
    ) -> Unit
) {
    var provider by remember { mutableStateOf(initialAccount?.provider ?: "ChatGPT") }
    var accountEmail by remember { mutableStateOf(initialAccount?.accountEmail ?: "") }
    var accountLabel by remember { mutableStateOf(initialAccount?.accountLabel ?: "") }
    var purposeOrPersona by remember { mutableStateOf(initialAccount?.purposeOrPersona ?: "") }
    var subscriptionTier by remember { mutableStateOf(initialAccount?.subscriptionTier ?: "Plus / Pro") }
    var notes by remember { mutableStateOf(initialAccount?.notes ?: "") }

    val providers = listOf("ChatGPT", "Claude", "Gemini", "Perplexity", "DeepSeek", "Other")
    val tiers = listOf("Free", "Plus / Pro", "Team / Enterprise", "API Pay-as-you-go")

    var providerExpanded by remember { mutableStateOf(false) }
    var tierExpanded by remember { mutableStateOf(false) }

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
                        text = if (initialAccount == null) "Register AI Account" else "Edit AI Account",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("ai_dialog_close")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close dialog")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Provider dropdown
                ExposedDropdownMenuBox(
                    expanded = providerExpanded,
                    onExpandedChange = { providerExpanded = !providerExpanded }
                ) {
                    OutlinedTextField(
                        value = provider,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("AI Platform / Provider") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = providerExpanded) },
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                            .testTag("ai_provider_dropdown")
                    )
                    ExposedDropdownMenu(
                        expanded = providerExpanded,
                        onDismissRequest = { providerExpanded = false }
                    ) {
                        providers.forEach { p ->
                            DropdownMenuItem(
                                text = { Text(p) },
                                onClick = {
                                    provider = p
                                    providerExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = accountEmail,
                    onValueChange = { accountEmail = it },
                    label = { Text("Account Login Email *") },
                    placeholder = { Text("e.g. creator.gpt01@example.com") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ai_account_email_input"),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = accountLabel,
                    onValueChange = { accountLabel = it },
                    label = { Text("Account Nickname / Label *") },
                    placeholder = { Text("e.g. Claude 3.5 Sonnet (Shorts Lead)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ai_account_label_input"),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Tier Dropdown
                ExposedDropdownMenuBox(
                    expanded = tierExpanded,
                    onExpandedChange = { tierExpanded = !tierExpanded }
                ) {
                    OutlinedTextField(
                        value = subscriptionTier,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Plan / Tier") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = tierExpanded) },
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = tierExpanded,
                        onDismissRequest = { tierExpanded = false }
                    ) {
                        tiers.forEach { t ->
                            DropdownMenuItem(
                                text = { Text(t) },
                                onClick = {
                                    subscriptionTier = t
                                    tierExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = purposeOrPersona,
                    onValueChange = { purposeOrPersona = it },
                    label = { Text("Custom Instructions / Persona / Niche") },
                    placeholder = { Text("e.g. Aggressive 3-second viral hooks") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ai_account_persona_input"),
                    minLines = 2,
                    maxLines = 3
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes (API quota, reset times, etc.)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                    Button(
                        onClick = {
                            if (accountEmail.isNotBlank()) {
                                onSave(
                                    initialAccount?.id ?: 0L,
                                    provider,
                                    accountEmail,
                                    if (accountLabel.isBlank()) "$provider ($accountEmail)" else accountLabel,
                                    purposeOrPersona,
                                    subscriptionTier,
                                    notes
                                )
                            }
                        },
                        enabled = accountEmail.isNotBlank(),
                        modifier = Modifier.testTag("save_ai_account_button")
                    ) {
                        Text("Save Account")
                    }
                }
            }
        }
    }
}
