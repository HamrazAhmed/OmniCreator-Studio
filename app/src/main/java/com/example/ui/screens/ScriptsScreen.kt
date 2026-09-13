package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.data.entity.AiModelAccountEntity
import com.example.data.entity.NicheProfileEntity
import com.example.data.entity.ScriptProjectEntity
import com.example.ui.components.ScriptCard

@Composable
fun ScriptsScreen(
    scripts: List<ScriptProjectEntity>,
    allScriptsCount: Int,
    aiAccounts: List<AiModelAccountEntity>,
    nicheProfiles: List<NicheProfileEntity>,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    selectedAiAccountId: Long?,
    onSelectAiAccount: (Long?) -> Unit,
    selectedNicheId: Long?,
    onSelectNiche: (Long?) -> Unit,
    selectedPlatform: String?,
    onSelectPlatform: (String?) -> Unit,
    selectedStatus: String?,
    onSelectStatus: (String?) -> Unit,
    onResetFilters: () -> Unit,
    onAddScript: () -> Unit,
    onEditScript: (ScriptProjectEntity) -> Unit,
    onDeleteScript: (ScriptProjectEntity) -> Unit,
    onStatusChange: (ScriptProjectEntity, String) -> Unit,
    onLaunchInWorkspace: (ScriptProjectEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val platforms = listOf("TikTok", "Instagram", "Facebook", "YouTube")
    val statuses = listOf("IDEA", "SCRIPTED", "RECORDED", "PUBLISHED")

    var showFilters by remember {
        mutableStateOf(selectedAiAccountId != null || selectedNicheId != null || selectedPlatform != null)
    }

    val activeFilterCount = listOfNotNull(selectedAiAccountId, selectedNicheId, selectedPlatform).size

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("scripts_screen"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Search Bar + Filter Drawer Toggle
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchChange,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("search_scripts_input"),
                        placeholder = { Text("Search title, hook, Gmail, niche...") },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = "Search", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchChange("") }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear search")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp)
                    )

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (showFilters || activeFilterCount > 0) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            if (showFilters || activeFilterCount > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                        ),
                        modifier = Modifier.size(54.dp)
                    ) {
                        IconButton(
                            onClick = { showFilters = !showFilters },
                            modifier = Modifier.testTag("toggle_script_filters")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (activeFilterCount > 0) {
                                        Badge { Text(activeFilterCount.toString()) }
                                    }
                                }
                            ) {
                                Icon(
                                    Icons.Default.FilterList,
                                    contentDescription = "Toggle attribution & niche filters",
                                    tint = if (showFilters || activeFilterCount > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Pipeline Status Row (Always visible for fast workflow triage)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedStatus == null,
                        onClick = { onSelectStatus(null) },
                        label = { Text("All ($allScriptsCount)") }
                    )
                    statuses.forEach { s ->
                        FilterChip(
                            selected = selectedStatus == s,
                            onClick = {
                                if (selectedStatus == s) onSelectStatus(null)
                                else onSelectStatus(s)
                            },
                            label = { Text(s) }
                        )
                    }
                }
            }

            // Collapsible Attribution, Niche & Platform Filter Panel
            item {
                AnimatedVisibility(visible = showFilters) {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Filter by AI Login, Niche & Platform",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                if (activeFilterCount > 0 || searchQuery.isNotBlank() || selectedStatus != null) {
                                    TextButton(onClick = onResetFilters) {
                                        Text("Reset All")
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "AI Account (Gmail):",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                FilterChip(
                                    selected = selectedAiAccountId == null,
                                    onClick = { onSelectAiAccount(null) },
                                    label = { Text("All AI") },
                                    colors = FilterChipDefaults.filterChipColors()
                                )
                                aiAccounts.forEach { ai ->
                                    FilterChip(
                                        selected = selectedAiAccountId == ai.id,
                                        onClick = {
                                            if (selectedAiAccountId == ai.id) onSelectAiAccount(null)
                                            else onSelectAiAccount(ai.id)
                                        },
                                        label = { Text("${ai.provider} (${ai.accountEmail.substringBefore("@")})") }
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Target Niche:",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                FilterChip(
                                    selected = selectedNicheId == null,
                                    onClick = { onSelectNiche(null) },
                                    label = { Text("All Niches") }
                                )
                                nicheProfiles.forEach { niche ->
                                    FilterChip(
                                        selected = selectedNicheId == niche.id,
                                        onClick = {
                                            if (selectedNicheId == niche.id) onSelectNiche(null)
                                            else onSelectNiche(niche.id)
                                        },
                                        label = { Text(niche.nicheName) }
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Platform:",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                FilterChip(
                                    selected = selectedPlatform == null,
                                    onClick = { onSelectPlatform(null) },
                                    label = { Text("All Platforms") }
                                )
                                platforms.forEach { p ->
                                    FilterChip(
                                        selected = selectedPlatform == p,
                                        onClick = {
                                            if (selectedPlatform == p) onSelectPlatform(null)
                                            else onSelectPlatform(p)
                                        },
                                        label = { Text(p) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Matched count banner
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${scripts.size} Scripts",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (activeFilterCount > 0) {
                        Text(
                            text = "Clear filters",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Script items
            if (scripts.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "No scripts match the current filters.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            FilterChip(
                                selected = false,
                                onClick = onResetFilters,
                                label = { Text("Reset Filters") }
                            )
                        }
                    }
                }
            } else {
                items(scripts, key = { it.id }) { script ->
                    ScriptCard(
                        script = script,
                        onEdit = onEditScript,
                        onDelete = onDeleteScript,
                        onStatusChange = onStatusChange,
                        onLaunchInWorkspace = onLaunchInWorkspace
                    )
                }
            }
        }

        // Floating Action Button
        FloatingActionButton(
            onClick = onAddScript,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("fab_add_script")
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add new script")
        }
    }
}
