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
import com.example.data.entity.SocialAccountEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddSocialAccountDialog(
    initialAccount: SocialAccountEntity? = null,
    onDismiss: () -> Unit,
    onSave: (
        id: Long,
        platform: String,
        handle: String,
        displayName: String,
        targetRegion: String,
        niche: String,
        notes: String
    ) -> Unit
) {
    var platform by remember { mutableStateOf(initialAccount?.platform ?: "TikTok") }
    var handle by remember { mutableStateOf(initialAccount?.handle ?: "") }
    var displayName by remember { mutableStateOf(initialAccount?.displayName ?: "") }
    var targetRegion by remember { mutableStateOf(initialAccount?.targetRegion ?: "USA") }
    var niche by remember { mutableStateOf(initialAccount?.niche ?: "") }
    var notes by remember { mutableStateOf(initialAccount?.notes ?: "") }

    val platforms = listOf("TikTok", "Instagram", "Facebook", "YouTube")
    val regions = listOf("USA", "UK", "Canada", "Australia", "Europe", "Global")

    var platformExpanded by remember { mutableStateOf(false) }
    var regionExpanded by remember { mutableStateOf(false) }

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
                        text = if (initialAccount == null) "Add Social Profile" else "Edit Social Profile",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("social_dialog_close")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close dialog")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Platform Dropdown
                ExposedDropdownMenuBox(
                    expanded = platformExpanded,
                    onExpandedChange = { platformExpanded = !platformExpanded }
                ) {
                    OutlinedTextField(
                        value = platform,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Platform") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = platformExpanded) },
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                            .testTag("social_platform_dropdown")
                    )
                    ExposedDropdownMenu(
                        expanded = platformExpanded,
                        onDismissRequest = { platformExpanded = false }
                    ) {
                        platforms.forEach { p ->
                            DropdownMenuItem(
                                text = { Text(p) },
                                onClick = {
                                    platform = p
                                    platformExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = handle,
                    onValueChange = { handle = it },
                    label = { Text("Username / Handle *") },
                    placeholder = { Text("e.g. @us_ai_clips") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("social_handle_input"),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = displayName,
                    onValueChange = { displayName = it },
                    label = { Text("Channel Display Name") },
                    placeholder = { Text("e.g. AI Clips Official") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("social_display_name_input"),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Target Region
                ExposedDropdownMenuBox(
                    expanded = regionExpanded,
                    onExpandedChange = { regionExpanded = !regionExpanded }
                ) {
                    OutlinedTextField(
                        value = targetRegion,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Target Audience Region (USA / UK etc.)") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = regionExpanded) },
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                            .testTag("social_region_dropdown")
                    )
                    ExposedDropdownMenu(
                        expanded = regionExpanded,
                        onDismissRequest = { regionExpanded = false }
                    ) {
                        regions.forEach { r ->
                            DropdownMenuItem(
                                text = { Text(r) },
                                onClick = {
                                    targetRegion = r
                                    regionExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = niche,
                    onValueChange = { niche = it },
                    label = { Text("Niche / Category") },
                    placeholder = { Text("e.g. AI Tools, Finance, Motivation") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("social_niche_input"),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Profile Notes") },
                    placeholder = { Text("e.g. Posting at 7 PM EST, US audience") },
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
                            if (handle.isNotBlank()) {
                                onSave(
                                    initialAccount?.id ?: 0L,
                                    platform,
                                    handle,
                                    if (displayName.isBlank()) handle else displayName,
                                    targetRegion,
                                    niche,
                                    notes
                                )
                            }
                        },
                        enabled = handle.isNotBlank(),
                        modifier = Modifier.testTag("save_social_button")
                    ) {
                        Text("Save Profile")
                    }
                }
            }
        }
    }
}
