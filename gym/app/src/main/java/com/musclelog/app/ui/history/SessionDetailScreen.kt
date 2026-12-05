package com.musclelog.app.ui.history

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
fun SessionDetailScreen(
    onBack: () -> Unit,
    onOpenExercise: (Long) -> Unit,
    onCopiedToToday: () -> Unit,
    viewModel: SessionDetailViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(state.session?.let { formatIsoDateFriendly(it.date) } ?: "Session")
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (state.session != null) {
                        IconButton(onClick = { viewModel.copyToToday(onCopiedToToday) }) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy to today")
                        }
                        IconButton(onClick = { showDeleteConfirm = true }) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Delete session",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        val session = state.session
        if (session == null && !state.isLoading) {
            EmptyStateCard(
                title = "Session not found",
                subtitle = "This workout session may have been deleted.",
                modifier = Modifier
                    .padding(padding)
                    .padding(16.dp)
            )
            return@Scaffold
        }
        if (session == null) return@Scaffold

        val totalSets = session.exercises.sumOf { ex -> ex.sets.count { !it.isWarmup } }
        val totalVol = session.exercises.sumOf { ex -> WorkoutCalculations.calculateVolumeKg(ex.sets) }
        val durationText = session.endedAt?.let { end ->
            WorkoutCalculations.formatDuration(end - session.startedAt)
        } ?: "Active"

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatBadge(label = "Duration", value = durationText, modifier = Modifier.weight(1f))
                    StatBadge(label = "Sets", value = totalSets.toString(), modifier = Modifier.weight(1f))
                    StatBadge(
                        label = "Volume",
                        value = state.weightUnit.formatWithUnit(totalVol),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            items(session.exercises, key = { it.id }) { se ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenExercise(se.exercise.id) }
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = se.exercise.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = se.exercise.primaryMuscle.name,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        se.sets.forEach { set ->
                            val prefix = if (set.isWarmup) "Warm-up" else "Set ${set.setNumber}"
                            Text(
                                text = "$prefix: ${set.reps} × ${state.weightUnit.formatWithUnit(set.weightKg)}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        if (!se.notes.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Note: ${se.notes}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete workout session?") },
            text = { Text("This will permanently remove all sets logged in this session.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        viewModel.deleteSession(onBack)
                    }
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
