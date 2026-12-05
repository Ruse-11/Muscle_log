package com.musclelog.app.ui.muscle

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.musclelog.app.domain.model.Exercise
import com.musclelog.app.ui.components.EmptyStateCard
import com.musclelog.app.ui.components.StatBadge
import com.musclelog.app.ui.components.formatDaysAgoLabel
import com.musclelog.app.ui.components.formatIsoDateFriendly

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun MuscleDetailScreen(
    onBack: () -> Unit,
    onOpenMuscle: (Long) -> Unit,
    onOpenExercise: (Long) -> Unit,
    onAddExercise: (defaultPrimaryMuscleId: Long?) -> Unit,
    onEditExercise: (Long) -> Unit,
    onOpenSession: (Long) -> Unit,
    viewModel: MuscleDetailViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedTab by remember { mutableIntStateOf(0) }

    val targetPrimaryForNew = remember(state.muscle, state.selectedChildFilterId) {
        state.selectedChildFilterId ?: state.muscle?.id
    }
    val activeNodeName = state.activeFilterMuscle?.name ?: state.muscle?.name ?: "this muscle"

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(state.muscle?.name ?: "Muscle")
                        if (state.breadcrumb.size > 1) {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                state.breadcrumb.forEachIndexed { idx, crumb ->
                                    if (idx > 0) {
                                        Text(
                                            text = ">",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    val isCurrent = crumb.id == state.muscle?.id
                                    Text(
                                        text = crumb.name,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isCurrent) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        modifier = if (!isCurrent) {
                                            Modifier.clickable { onOpenMuscle(crumb.id) }
                                        } else {
                                            Modifier
                                        }
                                    )
                                }
                            }
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            if (selectedTab == 0) {
                FloatingActionButton(
                    onClick = { onAddExercise(targetPrimaryForNew) }
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add exercise")
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatBadge(
                    label = "Last trained",
                    value = formatDaysAgoLabel(state.lastTrainedDaysAgo),
                    modifier = Modifier.weight(1.1f)
                )
                StatBadge(
                    label = "Exercises",
                    value = state.exerciseCount.toString(),
                    modifier = Modifier.weight(0.8f)
                )
                StatBadge(
                    label = "Volume",
                    value = state.weightUnit.formatWithUnit(state.totalVolumeKg),
                    modifier = Modifier.weight(1.1f)
                )
            }

            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Exercises (${state.exercises.size})") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("History (${state.sessions.size})") }
                )
            }

            if (selectedTab == 0) {
                if (state.childChips.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilterChip(
                            selected = state.selectedChildFilterId == null,
                            onClick = { viewModel.selectChildFilter(null) },
                            label = {
                                val rootCount = state.muscle?.let {
                                    if (state.selectedChildFilterId == null) state.exerciseCount else null
                                }
                                Text(if (rootCount != null) "All ($rootCount)" else "All")
                            }
                        )
                        state.childChips.forEach { chip ->
                            FilterChip(
                                selected = state.selectedChildFilterId == chip.muscle.id,
                                onClick = { viewModel.selectChildFilter(chip.muscle.id) },
                                label = { Text("${chip.muscle.name} (${chip.exerciseCount})") }
                            )
                        }
                        if (state.selectedChildHasChildren && state.selectedChildFilterId != null) {
                            AssistChip(
                                onClick = { onOpenMuscle(state.selectedChildFilterId!!) },
                                label = { Text("Open ${state.activeFilterMuscle?.name} →") }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = viewModel::updateSearchQuery,
                    placeholder = { Text("Search exercises...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (state.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                )

                if (state.exercises.isEmpty() && !state.isLoading) {
                    EmptyStateCard(
                        title = "No exercises yet. Add one for $activeNodeName",
                        subtitle = if (state.searchQuery.isBlank()) {
                            "Exercises tagged to $activeNodeName roll up automatically to parent groups."
                        } else {
                            "Try a different search or add a new exercise for $activeNodeName."
                        },
                        actionLabel = "Add exercise",
                        onAction = { onAddExercise(targetPrimaryForNew) },
                        modifier = Modifier.padding(16.dp)
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 88.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(state.exercises, key = { it.exercise.id }) { item ->
                            var menuExpanded by remember { mutableStateOf(false) }
                            val filterNode = state.activeFilterMuscle
                            val isSecondaryMatch = remember(item.exercise, filterNode) {
                                if (filterNode == null || filterNode.path.isEmpty()) false
                                else !item.exercise.primaryMuscle.path.startsWith(filterNode.path)
                            }
                            val showTagChip = remember(item.exercise, filterNode, isSecondaryMatch) {
                                filterNode != null && (item.exercise.primaryMuscle.id != filterNode.id || isSecondaryMatch)
                            }

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(
                                    alpha = if (isSecondaryMatch) 0.28f else 0.55f
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 64.dp)
                                    .combinedClickable(
                                        onClick = { onOpenExercise(item.exercise.id) },
                                        onLongClick = { menuExpanded = true }
                                    )
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = item.exercise.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (showTagChip) {
                                            val tagLabel = if (isSecondaryMatch) {
                                                "Secondary • ${item.exercise.primaryMuscle.name}"
                                            } else {
                                                item.exercise.primaryMuscle.name
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = if (isSecondaryMatch) {
                                                    MaterialTheme.colorScheme.surface
                                                } else {
                                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                                                }
                                            ) {
                                                Text(
                                                    text = tagLabel,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (isSecondaryMatch) {
                                                        MaterialTheme.colorScheme.onSurfaceVariant
                                                    } else {
                                                        MaterialTheme.colorScheme.onPrimaryContainer
                                                    },
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                )
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    val subtitle = buildString {
                                        if (!item.exercise.equipment.isNullOrBlank()) {
                                            append(item.exercise.equipment)
                                            append(" • ")
                                        }
                                        if (item.lastPerformedDate != null) {
                                            append("Last: ")
                                            append(item.lastPerformedDate)
                                            item.lastBestSet?.let { best ->
                                                append(" (")
                                                append(best.reps)
                                                append(" × ")
                                                append(state.weightUnit.formatWithUnit(best.weightKg))
                                                append(")")
                                            }
                                        } else {
                                            append("Not performed yet")
                                        }
                                    }
                                    Text(
                                        text = subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    DropdownMenu(
                                        expanded = menuExpanded,
                                        onDismissRequest = { menuExpanded = false }
                                    ) {
                                        DropdownMenuItem(
                                            text = { Text("Edit exercise") },
                                            onClick = {
                                                menuExpanded = false
                                                onEditExercise(item.exercise.id)
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Delete / Archive") },
                                            onClick = {
                                                menuExpanded = false
                                                viewModel.requestDeleteExercise(item.exercise)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                if (state.sessions.isEmpty()) {
                    EmptyStateCard(
                        title = "No muscle history yet",
                        subtitle = "Sessions training $activeNodeName will appear here.",
                        modifier = Modifier.padding(16.dp)
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(state.sessions, key = { it.sessionId }) { session ->
                            Surface(
                                onClick = { onOpenSession(session.sessionId) },
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(
                                    alpha = if (session.isPrimary) 0.55f else 0.25f
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = formatIsoDateFriendly(session.date),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = if (session.isPrimary) "Primary" else "Secondary",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (session.isPrimary) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            }
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = session.exerciseNames.joinToString(", "),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "${session.workingSetCount} working sets • Volume ${state.weightUnit.formatWithUnit(session.totalVolumeKg)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val promptEx: Exercise? = state.deletePromptExercise
    if (promptEx != null) {
        AlertDialog(
            onDismissRequest = viewModel::dismissDeletePrompt,
            title = { Text("Remove ${promptEx.name}?") },
            text = {
                if (state.deletePromptHistoryCount > 0) {
                    Text(
                        "This exercise has ${state.deletePromptHistoryCount} logged session(s). " +
                            "Archive it to hide it from lists while preserving history, or delete it permanently."
                    )
                } else {
                    Text("This exercise has no workout history yet. Delete it permanently?")
                }
            },
            confirmButton = {
                if (state.deletePromptHistoryCount > 0) {
                    TextButton(onClick = { viewModel.archiveExercise(promptEx.id) }) {
                        Text("Archive (keep history)")
                    }
                } else {
                    TextButton(onClick = { viewModel.deleteExerciseWithHistory(promptEx.id) }) {
                        Text("Delete", color = MaterialTheme.colorScheme.error)
                    }
                }
            },
            dismissButton = {
                Row {
                    if (state.deletePromptHistoryCount > 0) {
                        TextButton(onClick = { viewModel.deleteExerciseWithHistory(promptEx.id) }) {
                            Text("Delete with history", color = MaterialTheme.colorScheme.error)
                        }
                    }
                    TextButton(onClick = viewModel::dismissDeletePrompt) {
                        Text("Cancel")
                    }
                }
            }
        )
    }
}
