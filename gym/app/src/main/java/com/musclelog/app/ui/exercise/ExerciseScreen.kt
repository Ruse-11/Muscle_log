package com.musclelog.app.ui.exercise

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.musclelog.app.domain.model.ProgressRange
import com.musclelog.app.domain.model.SetEntry
import com.musclelog.app.domain.model.WeightUnit
import com.musclelog.app.domain.util.WorkoutCalculations
import androidx.compose.foundation.shape.CircleShape
import com.musclelog.app.ui.components.AppCard
import com.musclelog.app.ui.components.IconTile
import com.musclelog.app.ui.components.EmptyStateCard
import com.musclelog.app.ui.components.NumericStepperField
import com.musclelog.app.ui.components.StatBadge
import com.musclelog.app.ui.components.formatIsoDateFriendly
import com.musclelog.app.ui.theme.AmberPr
import com.patrykandpatrick.vico.compose.axis.horizontal.rememberBottomAxis
import com.patrykandpatrick.vico.compose.axis.vertical.rememberStartAxis
import com.patrykandpatrick.vico.compose.chart.Chart
import com.patrykandpatrick.vico.compose.chart.line.lineChart
import com.patrykandpatrick.vico.compose.m3.style.m3ChartStyle
import com.patrykandpatrick.vico.compose.style.ProvideChartStyle
import com.patrykandpatrick.vico.core.axis.formatter.AxisValueFormatter
import com.patrykandpatrick.vico.core.entry.ChartEntryModelProducer
import com.patrykandpatrick.vico.core.entry.FloatEntry
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseScreen(
    onBack: () -> Unit,
    onEditExercise: (Long) -> Unit,
    viewModel: ExerciseViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedTab by remember { mutableIntStateOf(viewModel.initialTab) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = state.exercise?.name ?: "Exercise",
                            maxLines = 1
                        )
                        state.exercise?.let { ex ->
                            Text(
                                text = ex.primaryMuscle.name +
                                    (ex.equipment?.let { " • $it" } ?: ""),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    state.exercise?.let { ex ->
                        IconButton(onClick = { onEditExercise(ex.id) }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit exercise")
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
        ) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Log") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("History") }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Progress") }
                )
            }

            when (selectedTab) {
                0 -> LogTab(
                    state = state,
                    viewModel = viewModel,
                    onSetAdded = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    },
                    onDeleteSet = { setId ->
                        viewModel.deleteSet(setId) {
                            scope.launch {
                                val res = snackbarHostState.showSnackbar(
                                    message = "Set deleted",
                                    actionLabel = "Undo",
                                    duration = SnackbarDuration.Short
                                )
                                if (res == SnackbarResult.ActionPerformed) {
                                    viewModel.undoDeleteSet()
                                }
                            }
                        }
                    }
                )
                1 -> HistoryTab(state = state)
                2 -> ProgressTab(
                    state = state,
                    onSelectRange = viewModel::setProgressRange,
                    onSelectMetric = viewModel::setProgressMetric
                )
            }
        }
    }

    state.editingSet?.let { setToEdit ->
        EditSetDialog(
            set = setToEdit,
            unit = state.weightUnit,
            onDismiss = viewModel::dismissEditSet,
            onSave = { reps, displayWeight, isWarmup ->
                viewModel.saveEditedSet(reps, displayWeight, isWarmup)
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LogTab(
    state: ExerciseUiState,
    viewModel: ExerciseViewModel,
    onSetAdded: () -> Unit,
    onDeleteSet: (Long) -> Unit
) {
    val todaySets = state.todaySessionExercise?.sets.orEmpty()

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        state.exercise?.let { ex ->
            item { com.musclelog.app.ui.components.ExerciseMedia(ex.name) }
        }

        // Rest timer bar
        item {
            RestTimerBanner(
                state = state,
                onStart = viewModel::startRestTimer,
                onStop = viewModel::stopRestTimer,
                onAdd15s = { viewModel.addRestSeconds(15) }
            )
        }

        // Previous session reference card (F8)
        state.previousSessionExercise?.let { prev ->
            if (prev.sets.isNotEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Previous session",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            val setsText = prev.sets.joinToString("  •  ") { set ->
                                val tag = if (set.isWarmup) " (W)" else ""
                                "${set.reps} × ${state.weightUnit.formatWithUnit(set.weightKg)}$tag"
                            }
                            Text(
                                text = setsText,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
        }

        // Fast 1-tap logging card (pre-filled from previous set)
        item {
            AppCard(contentPadding = PaddingValues(18.dp)) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Stacked (not side by side): two stepper rows in one line left the number box too narrow.
                    NumericStepperField(
                        label = "Reps",
                        valueText = state.repsInput,
                        onValueTextChange = viewModel::updateRepsInput,
                        onDecrement = { viewModel.stepReps(-1) },
                        onIncrement = { viewModel.stepReps(1) },
                        isDecimal = false,
                        modifier = Modifier.fillMaxWidth()
                    )
                    NumericStepperField(
                        label = "Weight",
                        suffix = state.weightUnit.label,
                        valueText = state.weightInput,
                        onValueTextChange = viewModel::updateWeightInput,
                        onDecrement = { viewModel.stepWeight(-1) },
                        onIncrement = { viewModel.stepWeight(1) },
                        isDecimal = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    FilterChip(
                        selected = state.isWarmupInput,
                        onClick = viewModel::toggleWarmup,
                        label = { Text("Warm-up set") }
                    )
                    Button(
                        onClick = { viewModel.addSet(onSetAdded) },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 56.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.size(8.dp))
                        Text("Add set", style = MaterialTheme.typography.titleMedium)
                    }

                    state.errorMessage?.let { err ->
                        Text(
                            text = err,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }

        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 4.dp)
            ) {
                Text(
                    text = "Today's sets",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant) {
                    Text(
                        text = todaySets.size.toString(),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
                    )
                }
            }
        }

        if (todaySets.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "No sets logged today",
                    subtitle = "Adjust reps and weight above, then tap Add set."
                )
            }
        } else {
            items(todaySets, key = { it.id }) { set ->
                val dismissState = rememberSwipeToDismissBoxState(
                    confirmValueChange = { value ->
                        if (value == SwipeToDismissBoxValue.EndToStart) {
                            onDeleteSet(set.id)
                            true
                        } else {
                            false
                        }
                    }
                )
                SwipeToDismissBox(
                    state = dismissState,
                    enableDismissFromStartToEnd = false,
                    backgroundContent = {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 20.dp),
                            contentAlignment = Alignment.CenterEnd
                        ) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Delete set",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                ) {
                    AppCard(
                        onClick = { viewModel.openEditSet(set) },
                        contentPadding = PaddingValues(start = 14.dp, end = 4.dp, top = 6.dp, bottom = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            val accent = if (set.isWarmup) MaterialTheme.colorScheme.onSurfaceVariant
                            else MaterialTheme.colorScheme.primary
                            IconTile(color = accent, size = 36) {
                                Text(
                                    text = if (set.isWarmup) "W" else "${set.setNumber}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = accent
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${set.reps} reps × ${state.weightUnit.formatWithUnit(set.weightKg)}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                if (set.isWarmup) {
                                    Text(
                                        text = "Warm-up",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            IconButton(
                                onClick = { onDeleteSet(set.id) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "Delete set ${set.setNumber}",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Optional notes for today's exercise
        item {
            OutlinedTextField(
                value = state.notesInput,
                onValueChange = viewModel::updateNotes,
                label = { Text("Session note (optional)") },
                placeholder = { Text("How did it feel? Tempo, RPE, grip...") },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun RestTimerBanner(
    state: ExerciseUiState,
    onStart: () -> Unit,
    onStop: () -> Unit,
    onAdd15s: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (state.restTimer.isRunning) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
        },
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Timer, contentDescription = null)
                if (state.restTimer.isRunning) {
                    val m = state.restTimer.remainingSeconds / 60
                    val s = state.restTimer.remainingSeconds % 60
                    Text(
                        text = String.format("Rest: %d:%02d", m, s),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    Text(
                        text = "Rest timer (${state.defaultRestSeconds}s)",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            if (state.restTimer.isRunning) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    AssistChip(onClick = onAdd15s, label = { Text("+15s") })
                    IconButton(onClick = onStop) {
                        Icon(Icons.Default.Close, contentDescription = "Stop rest timer")
                    }
                }
            } else {
                TextButton(onClick = onStart) {
                    Text("Start")
                }
            }
        }
    }
}

@Composable
private fun HistoryTab(state: ExerciseUiState) {
    if (state.history.isEmpty()) {
        EmptyStateCard(
            title = "No history yet",
            subtitle = "Logged sessions for this exercise will appear here.",
            modifier = Modifier.padding(16.dp)
        )
        return
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(state.history, key = { it.sessionId }) { item ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = formatIsoDateFriendly(item.date),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (item.hasWeightPr) {
                                PrBadge("Weight PR")
                            }
                            if (item.hasVolumePr) {
                                PrBadge("Volume PR")
                            }
                        }
                    }

                    item.sets.forEach { set ->
                        val prefix = if (set.isWarmup) "Warm-up" else "Set ${set.setNumber}"
                        Text(
                            text = "$prefix: ${set.reps} × ${state.weightUnit.formatWithUnit(set.weightKg)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (set.isWarmup) {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                    }

                    Text(
                        text = "Volume: ${state.weightUnit.formatWithUnit(item.totalVolumeKg)} • Est. 1RM: ${state.weightUnit.formatWithUnit(item.estimated1RmKg)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (!item.notes.isNullOrBlank()) {
                        Text(
                            text = "Note: ${item.notes}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PrBadge(label: String) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = AmberPr.copy(alpha = 0.2f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                Icons.Default.EmojiEvents,
                contentDescription = null,
                tint = AmberPr,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = AmberPr
            )
        }
    }
}

@Composable
private fun ProgressTab(
    state: ExerciseUiState,
    onSelectRange: (ProgressRange) -> Unit,
    onSelectMetric: (ProgressMetric) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // PR Summary Row (F17)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val weightPrText = state.prs.heaviestWeightKg?.let { kg ->
                    val reps = state.prs.heaviestWeightReps ?: 0
                    "${state.weightUnit.formatWithUnit(kg)} × $reps"
                } ?: "—"
                val volPrText = state.prs.bestSessionVolumeKg?.let { kg ->
                    state.weightUnit.formatWithUnit(kg)
                } ?: "—"

                StatBadge(
                    label = "Heaviest Weight PR",
                    value = weightPrText,
                    modifier = Modifier.weight(1f)
                )
                StatBadge(
                    label = "Best Volume PR",
                    value = volPrText,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Metric selector
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ProgressMetric.entries.forEach { metric ->
                    FilterChip(
                        selected = state.progressMetric == metric,
                        onClick = { onSelectMetric(metric) },
                        label = { Text(metric.label) }
                    )
                }
            }
        }

        // Range selector
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ProgressRange.entries.forEach { range ->
                    FilterChip(
                        selected = state.progressRange == range,
                        onClick = { onSelectRange(range) },
                        label = { Text(range.label) }
                    )
                }
            }
        }

        // Chart (F16)
        item {
            if (state.progressPoints.isEmpty()) {
                EmptyStateCard(
                    title = "Not enough data yet",
                    subtitle = "Log working sets across sessions to see your progress chart."
                )
            } else {
                val producer = remember { ChartEntryModelProducer() }
                val values = state.progressPoints.mapIndexed { idx, pt ->
                    val kg = when (state.progressMetric) {
                        ProgressMetric.MAX_WEIGHT -> pt.maxWeightKg
                        ProgressMetric.EST_1RM -> pt.estimated1RmKg
                        ProgressMetric.VOLUME -> pt.totalVolumeKg
                    }
                    FloatEntry(idx.toFloat(), state.weightUnit.fromKg(kg).toFloat())
                }
                LaunchedEffect(values) {
                    producer.setEntries(values)
                }

                val dateLabels = state.progressPoints.map { pt ->
                    if (pt.date.length >= 10) pt.date.substring(5) else pt.date
                }
                val bottomFormatter = AxisValueFormatter<com.patrykandpatrick.vico.core.axis.AxisPosition.Horizontal.Bottom> { value, _ ->
                    dateLabels.getOrElse(value.toInt()) { "" }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "${state.progressMetric.label} (${state.weightUnit.label})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        ProvideChartStyle(m3ChartStyle()) {
                            Chart(
                                chart = lineChart(),
                                chartModelProducer = producer,
                                startAxis = rememberStartAxis(),
                                bottomAxis = rememberBottomAxis(valueFormatter = bottomFormatter),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(220.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EditSetDialog(
    set: SetEntry,
    unit: WeightUnit,
    onDismiss: () -> Unit,
    onSave: (reps: Int, displayWeight: Double, isWarmup: Boolean) -> Unit
) {
    var repsText by remember(set) { mutableStateOf(set.reps.toString()) }
    var weightText by remember(set) { mutableStateOf(unit.formatValue(set.weightKg)) }
    var isWarmup by remember(set) { mutableStateOf(set.isWarmup) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Set #${set.setNumber}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = repsText,
                    onValueChange = { if (it.isEmpty() || it.all(Char::isDigit)) repsText = it.take(3) },
                    label = { Text("Reps") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = weightText,
                    onValueChange = {
                        if (it.isEmpty() || it.matches(Regex("^\\d{0,4}(\\.\\d{0,2})?$"))) {
                            weightText = it
                        }
                    },
                    label = { Text("Weight (${unit.label})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { isWarmup = !isWarmup }
                ) {
                    Checkbox(checked = isWarmup, onCheckedChange = { isWarmup = it })
                    Text("Warm-up set (excluded from volume & PRs)")
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val r = repsText.toIntOrNull() ?: return@TextButton
                    val w = weightText.toDoubleOrNull() ?: return@TextButton
                    if (WorkoutCalculations.isValidReps(r) && w >= 0.0) {
                        onSave(r, w, isWarmup)
                    }
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
