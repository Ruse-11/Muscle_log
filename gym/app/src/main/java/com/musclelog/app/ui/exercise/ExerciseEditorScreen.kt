package com.musclelog.app.ui.exercise

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseEditorScreen(
    onBack: () -> Unit,
    onSaved: (Long) -> Unit,
    onDeleted: () -> Unit,
    viewModel: ExerciseEditorViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (state.isEditing) "Edit Exercise" else "Add Exercise") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (state.isEditing) {
                        IconButton(onClick = viewModel::openDeleteDialog) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Delete exercise",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = state.name,
                onValueChange = viewModel::updateName,
                label = { Text("Exercise name *") },
                placeholder = { Text("e.g. Incline Dumbbell Curl") },
                singleLine = true,
                isError = state.errorMessage != null,
                supportingText = state.errorMessage?.let { msg -> { Text(msg) } },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = state.equipment,
                onValueChange = viewModel::updateEquipment,
                label = { Text("Equipment (optional)") },
                placeholder = { Text("Barbell, Dumbbell, Cable, Machine...") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Expandable Primary Muscle Tree Picker (supports group, muscle, or sub-part)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Primary muscle *",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (state.primaryBreadcrumb.isNotEmpty()) {
                        Text(
                            text = "Selected: ${state.primaryBreadcrumb.joinToString(" > ") { it.name }}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    state.muscleTree.forEach { node ->
                        PrimaryMuscleTreeNode(
                            node = node,
                            indentLevel = 0,
                            selectedId = state.primaryMuscleId,
                            expandedIds = state.expandedPrimaryIds,
                            onSelect = viewModel::selectPrimaryMuscle,
                            onToggleExpand = viewModel::togglePrimaryExpand
                        )
                    }
                }
            }

            // Expandable Secondary Muscle Multi-Select Tree
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Secondary muscles (optional)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    state.muscleTree.forEach { node ->
                        SecondaryMuscleTreeNode(
                            node = node,
                            indentLevel = 0,
                            primaryId = state.primaryMuscleId,
                            selectedIds = state.secondaryMuscleIds,
                            expandedIds = state.expandedSecondaryIds,
                            onToggleSelect = viewModel::toggleSecondaryMuscle,
                            onToggleExpand = viewModel::toggleSecondaryExpand
                        )
                    }
                }
            }

            OutlinedTextField(
                value = state.notes,
                onValueChange = viewModel::updateNotes,
                label = { Text("Notes (optional)") },
                placeholder = { Text("Cue, bench angle, grip width...") },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = { viewModel.save(onSaved) },
                enabled = !state.isSaving && !state.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 52.dp)
            ) {
                Text(if (state.isEditing) "Save changes" else "Create exercise")
            }
        }
    }

    if (state.showDeleteDialog) {
        AlertDialog(
            onDismissRequest = viewModel::dismissDeleteDialog,
            title = { Text("Remove ${state.name}?") },
            text = {
                if (state.historyCount > 0) {
                    Text(
                        "This exercise has ${state.historyCount} logged session(s). " +
                            "Archive it to hide from active lists while keeping history, or delete it permanently."
                    )
                } else {
                    Text("This exercise has no logged history. Delete it permanently?")
                }
            },
            confirmButton = {
                if (state.historyCount > 0) {
                    TextButton(onClick = { viewModel.archiveExercise(onDeleted) }) {
                        Text("Archive (keep history)")
                    }
                } else {
                    TextButton(onClick = { viewModel.deleteExerciseWithHistory(onDeleted) }) {
                        Text("Delete", color = MaterialTheme.colorScheme.error)
                    }
                }
            },
            dismissButton = {
                if (state.historyCount > 0) {
                    TextButton(onClick = { viewModel.deleteExerciseWithHistory(onDeleted) }) {
                        Text("Delete with history", color = MaterialTheme.colorScheme.error)
                    }
                }
                TextButton(onClick = viewModel::dismissDeleteDialog) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun PrimaryMuscleTreeNode(
    node: PickerMuscleNode,
    indentLevel: Int,
    selectedId: Long?,
    expandedIds: Set<Long>,
    onSelect: (Long) -> Unit,
    onToggleExpand: (Long) -> Unit
) {
    val isExpanded = node.muscle.id in expandedIds
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 44.dp)
            .clickable { onSelect(node.muscle.id) }
            .padding(start = (indentLevel * 18).dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (node.children.isNotEmpty()) {
            IconButton(
                onClick = { onToggleExpand(node.muscle.id) },
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (isExpanded) "Collapse ${node.muscle.name}" else "Expand ${node.muscle.name}"
                )
            }
        } else {
            Spacer(modifier = Modifier.size(36.dp))
        }
        RadioButton(
            selected = node.muscle.id == selectedId,
            onClick = { onSelect(node.muscle.id) }
        )
        Text(
            text = node.muscle.name,
            style = if (indentLevel == 0) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.bodyMedium,
            fontWeight = if (node.muscle.id == selectedId) FontWeight.Bold else FontWeight.Normal
        )
    }

    if (isExpanded) {
        node.children.forEach { child ->
            PrimaryMuscleTreeNode(
                node = child,
                indentLevel = indentLevel + 1,
                selectedId = selectedId,
                expandedIds = expandedIds,
                onSelect = onSelect,
                onToggleExpand = onToggleExpand
            )
        }
    }
}

@Composable
private fun SecondaryMuscleTreeNode(
    node: PickerMuscleNode,
    indentLevel: Int,
    primaryId: Long?,
    selectedIds: Set<Long>,
    expandedIds: Set<Long>,
    onToggleSelect: (Long) -> Unit,
    onToggleExpand: (Long) -> Unit
) {
    val isExpanded = node.muscle.id in expandedIds
    val isPrimary = node.muscle.id == primaryId

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 44.dp)
            .clickable(enabled = !isPrimary) { onToggleSelect(node.muscle.id) }
            .padding(start = (indentLevel * 18).dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (node.children.isNotEmpty()) {
            IconButton(
                onClick = { onToggleExpand(node.muscle.id) },
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (isExpanded) "Collapse ${node.muscle.name}" else "Expand ${node.muscle.name}"
                )
            }
        } else {
            Spacer(modifier = Modifier.size(36.dp))
        }
        Checkbox(
            checked = node.muscle.id in selectedIds,
            enabled = !isPrimary,
            onCheckedChange = { onToggleSelect(node.muscle.id) }
        )
        Text(
            text = if (isPrimary) "${node.muscle.name} (Primary)" else node.muscle.name,
            style = if (indentLevel == 0) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.bodyMedium,
            color = if (isPrimary) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
        )
    }

    if (isExpanded) {
        node.children.forEach { child ->
            SecondaryMuscleTreeNode(
                node = child,
                indentLevel = indentLevel + 1,
                primaryId = primaryId,
                selectedIds = selectedIds,
                expandedIds = expandedIds,
                onToggleSelect = onToggleSelect,
                onToggleExpand = onToggleExpand
            )
        }
    }
}
