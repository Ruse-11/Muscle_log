package com.musclelog.app.ui.split

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.musclelog.app.domain.model.Muscle
import com.musclelog.app.ui.body.BodyPalette

/**
 * One day of a split: its name, target muscle groups, and the exercises chosen for it.
 * "Add exercise" opens a picker that only offers this day's muscle groups, one group at a time.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DayEditorScreen(
    onBack: () -> Unit,
    onNewExercise: (primaryMuscleId: Long) -> Unit,
    viewModel: SplitViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val split = state.split
    var showPicker by rememberSaveable { mutableStateOf(false) }
    var pendingRemoveGroup by remember { mutableStateOf<Muscle?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Edit day") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        val day = split?.days?.getOrNull(viewModel.dayIndexValue)
        if (split == null || day == null) {
            if (state.loaded) Text("This day no longer exists.", modifier = Modifier.padding(padding).padding(16.dp))
            return@Scaffold
        }

        val dayGroups = state.groups.filter { it.code in day.muscleCodes }
        val dayExercises = day.exerciseIds.mapNotNull { id -> state.exercises.firstOrNull { it.id == id } }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                // Local text state: saving every keystroke and re-reading it made the cursor jump.
                var name by rememberSaveable(split.id, viewModel.dayIndexValue) { mutableStateOf(day.name) }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(24); viewModel.renameDay(name) },
                    singleLine = true,
                    label = { Text("Day name") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                Text("Target muscles", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    state.groups.forEach { group ->
                        FilterChip(
                            selected = group.code in day.muscleCodes,
                            onClick = {
                                val selected = group.code in day.muscleCodes
                                val count = dayExercises.count { it.primaryMuscle.path.startsWith(group.path) }
                                // Removing a muscle also removes its exercises, so ask first.
                                if (selected && count > 0) pendingRemoveGroup = group else viewModel.toggleMuscle(group)
                            },
                            label = { Text(group.name) },
                            leadingIcon = { Dot(group.code) }
                        )
                    }
                }
            }
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Exercises",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    Button(onClick = { showPicker = true }, enabled = dayGroups.isNotEmpty()) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("Add exercise")
                    }
                }
                if (dayGroups.isEmpty()) {
                    Text(
                        "Choose target muscles first.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            dayGroups.forEach { group ->
                val inGroup = dayExercises.filter { it.primaryMuscle.path.startsWith(group.path) }
                item(key = "header-${group.code}") {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Dot(group.code)
                        Text(group.name, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                if (inGroup.isEmpty()) {
                    item(key = "empty-${group.code}") {
                        Text(
                            "Nothing added yet",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                items(inGroup, key = { "ex-${group.code}-${it.id}" }) { ex ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 14.dp, top = 4.dp, bottom = 4.dp, end = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(ex.name, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                            IconButton(onClick = {
                                viewModel.toggleExercise(ex.id)
                                scope.launch {
                                    snackbarHostState.currentSnackbarData?.dismiss()
                                    val result = snackbarHostState.showSnackbar(
                                        message = "Removed ${ex.name}",
                                        actionLabel = "Undo",
                                        duration = SnackbarDuration.Short
                                    )
                                    if (result == SnackbarResult.ActionPerformed) viewModel.toggleExercise(ex.id)
                                }
                            }) {
                                Icon(Icons.Default.Close, contentDescription = "Remove ${ex.name}")
                            }
                        }
                    }
                }
            }
        }

        pendingRemoveGroup?.let { group ->
            val count = dayExercises.count { it.primaryMuscle.path.startsWith(group.path) }
            AlertDialog(
                onDismissRequest = { pendingRemoveGroup = null },
                title = { Text("Remove ${group.name}?") },
                text = { Text("This also removes its $count ${if (count == 1) "exercise" else "exercises"} from ${day.name}.") },
                confirmButton = {
                    TextButton(onClick = { pendingRemoveGroup = null; viewModel.toggleMuscle(group) }) { Text("Remove") }
                },
                dismissButton = { TextButton(onClick = { pendingRemoveGroup = null }) { Text("Keep") } }
            )
        }

        if (showPicker && dayGroups.isNotEmpty()) {
            ExercisePickerSheet(
                groups = dayGroups,
                state = state,
                selectedIds = day.exerciseIds.toSet(),
                onToggle = viewModel::toggleExercise,
                onNewExercise = { group -> showPicker = false; onNewExercise(group.id) },
                onDismiss = { showPicker = false }
            )
        }
    }
}

@Composable
private fun Dot(groupCode: String) {
    Box(
        modifier = Modifier
            .size(10.dp)
            .clip(CircleShape)
            .background(BodyPalette.groupColor(groupCode))
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExercisePickerSheet(
    groups: List<Muscle>,
    state: SplitUiState,
    selectedIds: Set<Long>,
    onToggle: (Long) -> Unit,
    onNewExercise: (Muscle) -> Unit,
    onDismiss: () -> Unit
) {
    var groupCode by rememberSaveable { mutableStateOf(groups.first().code) }
    val group = groups.firstOrNull { it.code == groupCode } ?: groups.first()
    val exercises = state.exercises.filter { it.primaryMuscle.path.startsWith(group.path) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Add exercise", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                TextButton(onClick = { onNewExercise(group) }) { Text("+ New") }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                groups.forEach { g ->
                    FilterChip(
                        selected = g.code == group.code,
                        onClick = { groupCode = g.code },
                        label = { Text(g.name) },
                        leadingIcon = { Dot(g.code) }
                    )
                }
            }
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(360.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(exercises, key = { it.id }) { ex ->
                    val picked = ex.id in selectedIds
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (picked) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggle(ex.id) }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(ex.name, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = ex.primaryMuscle.name + (ex.equipment?.let { " • $it" } ?: ""),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (picked) Icon(Icons.Default.Check, contentDescription = "Added")
                        }
                    }
                }
            }
        }
    }
}
