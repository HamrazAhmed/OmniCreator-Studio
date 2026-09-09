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
import androidx.compose.material.icons.filled.Lock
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
import com.example.data.entity.NicheProfileEntity
import com.example.ui.theme.StudioEmeraldSuccess

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddNicheProfileDialog(
    initialProfile: NicheProfileEntity? = null,
    onDismiss: () -> Unit,
    onSave: (
        id: Long,
        nicheName: String,
        targetRegion: String,
        description: String,
        tiktokHandle: String,
        instagramHandle: String,
        facebookHandle: String,
        youtubeHandle: String
    ) -> Unit
) {
    var nicheName by remember { mutableStateOf(initialProfile?.nicheName ?: "") }
    var targetRegion by remember { mutableStateOf(initialProfile?.targetRegion ?: "USA") }
    var description by remember { mutableStateOf(initialProfile?.description ?: "") }
    var tiktokHandle by remember { mutableStateOf(initialProfile?.tiktokHandle ?: "") }
    var instagramHandle by remember { mutableStateOf(initialProfile?.instagramHandle ?: "") }
    var facebookHandle by remember { mutableStateOf(initialProfile?.facebookHandle ?: "") }
    var youtubeHandle by remember { mutableStateOf(initialProfile?.youtubeHandle ?: "") }

    val regions = listOf("USA", "UK", "Canada", "Australia", "Europe", "Global")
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
                    Column {
                        Text(
                            text = if (initialProfile == null) "New Niche Profile" else "Edit Niche Profile",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = StudioEmeraldSuccess, modifier = Modifier.padding(end = 4.dp))
                            Text(
                                text = "AES-256 Encrypted Session Vault",
                                style = MaterialTheme.typography.labelSmall,
                                color = StudioEmeraldSuccess
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("niche_dialog_close")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close dialog")
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = nicheName,
                    onValueChange = { nicheName = it },
                    label = { Text("Niche Profile Name *") },
                    placeholder = { Text("e.g. Tech, Finance, Gaming, Fitness") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("niche_name_input"),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Region selector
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
                            .testTag("niche_region_dropdown")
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
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Niche Description / Focus") },
                    placeholder = { Text("e.g. AI tools, productivity apps, review clips") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "4 Platform Channels Under This Niche:",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = tiktokHandle,
                    onValueChange = { tiktokHandle = it },
                    label = { Text("TikTok Handle") },
                    placeholder = { Text("@niche_tiktok_us") },
                    modifier = Modifier.fillMaxWidth().testTag("niche_tiktok_input"),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = instagramHandle,
                    onValueChange = { instagramHandle = it },
                    label = { Text("Instagram Handle") },
                    placeholder = { Text("@niche_insta_official") },
                    modifier = Modifier.fillMaxWidth().testTag("niche_insta_input"),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = facebookHandle,
                    onValueChange = { facebookHandle = it },
                    label = { Text("Facebook Page / Handle") },
                    placeholder = { Text("@niche_facebook_hub") },
                    modifier = Modifier.fillMaxWidth().testTag("niche_fb_input"),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = youtubeHandle,
                    onValueChange = { youtubeHandle = it },
                    label = { Text("YouTube Channel") },
                    placeholder = { Text("@niche_shorts_channel") },
                    modifier = Modifier.fillMaxWidth().testTag("niche_yt_input"),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(18.dp))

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
                            if (nicheName.isNotBlank()) {
                                onSave(
                                    initialProfile?.id ?: 0L,
                                    nicheName,
                                    targetRegion,
                                    description,
                                    tiktokHandle,
                                    instagramHandle,
                                    facebookHandle,
                                    youtubeHandle
                                )
                            }
                        },
                        enabled = nicheName.isNotBlank(),
                        modifier = Modifier.testTag("save_niche_button")
                    ) {
                        Text("Save Niche Profile")
                    }
                }
            }
        }
    }
}
