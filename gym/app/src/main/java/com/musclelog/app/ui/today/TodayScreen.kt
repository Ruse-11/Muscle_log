package com.musclelog.app.ui.today

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import com.musclelog.app.domain.util.WorkoutCalculations
import com.musclelog.app.ui.components.EmptyStateCard
import com.musclelog.app.ui.components.StatBadge
import com.musclelog.app.ui.components.formatIsoDateFriendly

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayScreen(
    onOpenExercise: (exerciseId: Long, sessionId: Long?) -> Unit,
    onCreateExercise: () -> Unit,
    viewModel: TodayViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val session = state.openSession

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Today's Workout") },
                actions = {
                    if (session != null) {
                        TextButton(onClick = viewModel::finishWorkout) {
                            Icon(Icons.Default.Check, contentDescription = null)
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("Finish")
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            if (session != null) {
                FloatingActionButton(onClick = viewModel::openExercisePicker) {
                    Icon(Icons.Default.Add, contentDescription = "Add exercise")
                }
            }
        }
    ) { padding ->
        if (session == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(20.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    Icons.Default.FitnessCenter,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(56.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Ready to train?",
                    style = MaterialTheme.typography.headlineSmall
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Start today's session or repeat your last workout in one tap.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = viewModel::startWorkout,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 52.dp)
                ) {
                    Text("Start workout")
                }

                state.lastCompletedSession?.let { prev ->
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = viewModel::repeatLastWorkout,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 52.dp)
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null)
                        Spacer(modifier = Modifier.size(8.dp))
                        Text("Repeat last workout (${formatIsoDateFriendly(prev.date)})")
                    }
                }
            }
        } else {
            val totalSets = session.exercises.sumOf { ex -> ex.sets.count { !it.isWarmup } }
            val totalVol = session.exercises.sumOf { ex -> WorkoutCalculations.calculateVolumeKg(ex.sets) }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatBadge(
                            label = "Exercises",
                            value = session.exercises.size.toString(),
                            modifier = Modifier.weight(1f)
                        )
                        StatBadge(
                            label = "Working sets",
                            value = totalSets.toString(),
                            modifier = Modifier.weight(1f)
                        )
                        StatBadge(
                            label = "Volume",
                            value = state.weightUnit.formatWithUnit(totalVol),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (state.restTimer.isRunning) {
                    item {
                        val m = state.restTimer.remainingSeconds / 60
                        val s = state.restTimer.remainingSeconds % 60
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = String.format("Rest timer running: %d:%02d", m, s),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }

                if (session.exercises.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = "No exercises added yet",
                            subtitle = "Tap + Add exercise to pick from your library or create a new one.",
                            actionLabel = "Add exercise",
                            onAction = viewModel::openExercisePicker
                        )
                    }
                } else {
                    items(session.exercises, key = { it.id }) { se ->
                        val workingSets = se.sets.count { !it.isWarmup }
                        val vol = WorkoutCalculations.calculateVolumeKg(se.sets)
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 64.dp)
                                .clickable { onOpenExercise(se.exercise.id, session.id) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = se.exercise.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "${se.exercise.primaryMuscle.name} • $workingSets sets • ${state.weightUnit.formatWithUnit(vol)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = { viewModel.removeExerciseFromSession(se.id) },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Remove ${se.exercise.name}",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (state.showExercisePicker) {
        ModalBottomSheet(onDismissRequest = viewModel::closeExercisePicker) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Add Exercise",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(onClick = {
                        viewModel.closeExercisePicker()
                        onCreateExercise()
                    }) {
                        Text("+ New")
                    }
                }

                OutlinedTextField(
                    value = state.pickerSearch,
                    onValueChange = viewModel::updatePickerSearch,
                    placeholder = { Text("Search exercise or muscle...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (state.pickerSearch.isNotEmpty()) {
                            IconButton(onClick = { viewModel.updatePickerSearch("") }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear")
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = state.pickerGroupId == null,
                        onClick = { viewModel.selectPickerGroup(null) },
                        label = { Text("All") }
                    )
                    state.muscleGroups.forEach { group ->
                        FilterChip(
                            selected = state.pickerGroupId == group.id,
                            onClick = { viewModel.selectPickerGroup(group.id) },
                            label = { Text(group.name) }
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(state.allExercises, key = { it.id }) { ex ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.addExerciseAndOpen(ex.id) { eid, sid ->
                                        onOpenExercise(eid, sid)
                                    }
                                }
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = ex.name,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = ex.primaryMuscle.name + (ex.equipment?.let { " • $it" } ?: ""),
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

    state.finishSummary?.let { summary ->
        AlertDialog(
            onDismissRequest = viewModel::dismissFinishSummary,
            title = { Text("Workout Complete!") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Duration: ${WorkoutCalculations.formatDuration(summary.durationMillis)}")
                    Text("Exercises: ${summary.exerciseCount}")
                    Text("Working sets: ${summary.workingSetCount}")
                    Text("Total volume: ${state.weightUnit.formatWithUnit(summary.totalVolumeKg)}")
                    if (summary.prsAchieved.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Personal Records:",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                        summary.prsAchieved.forEach { pr ->
                            Text("• $pr", color = MaterialTheme.colorScheme.tertiary)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = viewModel::dismissFinishSummary) {
                    Text("Done")
                }
            }
        )
    }
}
