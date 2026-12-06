package com.musclelog.app.ui.today

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.musclelog.app.data.prefs.Split
import com.musclelog.app.data.prefs.SplitDay
import com.musclelog.app.domain.model.Muscle
import com.musclelog.app.domain.util.WorkoutCalculations
import com.musclelog.app.ui.body.BodyPalette
import com.musclelog.app.ui.components.StatBadge
import com.musclelog.app.ui.components.formatIsoDateFriendly

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayScreen(
    onOpenExercise: (exerciseId: Long, sessionId: Long?) -> Unit,
    onEditSplit: (splitId: String) -> Unit,
    viewModel: TodayViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    // An open workout with no exercises yet is treated as "not started": the split flow is shown instead.
    val session = state.openSession?.takeIf { it.exercises.isNotEmpty() }
    val split = state.selectedSplit
    var showCreateDialog by remember { mutableStateOf(false) }
    var pendingStart by remember { mutableStateOf<Pair<Split, Int>?>(null) }
    var openGroup by rememberSaveable { mutableStateOf<String?>(null) }
    if (session == null && openGroup != null) openGroup = null
    androidx.activity.compose.BackHandler(enabled = openGroup != null) { openGroup = null }

    val title = when {
        session != null && openGroup != null -> state.musclesByCode[openGroup]?.name ?: "Exercises"
        session != null -> state.activeDay?.let { "${it.dayName} day" } ?: "Today's workout"
        split != null -> split.name
        else -> "Workout"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    if (session != null && openGroup != null) {
                        IconButton(onClick = { openGroup = null }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to muscles")
                        }
                    } else if (session == null && split != null) {
                        IconButton(onClick = { viewModel.selectSplit(null) }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to splits")
                        }
                    }
                },
                actions = {
                    if (session != null) {
                        TextButton(onClick = viewModel::finishWorkout) {
                            Icon(Icons.Default.Check, contentDescription = null)
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("Finish")
                        }
                    } else if (split != null) {
                        TextButton(onClick = { onEditSplit(split.id) }) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("Edit")
                        }
                    }
                }
            )
        }
    ) { padding ->
        when {
            session != null -> SessionContent(state, openGroup, { openGroup = it }, session.id, onOpenExercise, Modifier.padding(padding))
            split != null -> DayList(
                split = split,
                state = state,
                onStart = { index -> pendingStart = split to index },
                onEditSplit = { onEditSplit(split.id) },
                modifier = Modifier.padding(padding)
            )
            else -> SplitList(
                state = state,
                onSelect = { viewModel.selectSplit(it.id) },
                onCreate = { showCreateDialog = true },
                onRepeatLast = viewModel::repeatLastWorkout,
                modifier = Modifier.padding(padding)
            )
        }
    }

    pendingStart?.let { (sp, index) ->
        val dayName = sp.days.getOrNull(index)?.name.orEmpty()
        AlertDialog(
            onDismissRequest = { pendingStart = null },
            title = { Text("Start $dayName day?") },
            text = { Text("This starts today's workout with the exercises you set up for $dayName.") },
            confirmButton = {
                TextButton(onClick = { pendingStart = null; viewModel.startDay(sp, index) }) { Text("Yes, start") }
            },
            dismissButton = { TextButton(onClick = { pendingStart = null }) { Text("No") } }
        )
    }

    if (showCreateDialog) {
        var name by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("New split") },
            text = {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(30) },
                    singleLine = true,
                    label = { Text("Split name") },
                    placeholder = { Text("e.g. Arnold Split") }
                )
            },
            confirmButton = {
                TextButton(
                    enabled = name.isNotBlank(),
                    onClick = {
                        showCreateDialog = false
                        viewModel.createSplit(name) { id -> onEditSplit(id) }
                    }
                ) { Text("Create") }
            },
            dismissButton = { TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") } }
        )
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
                TextButton(onClick = viewModel::dismissFinishSummary) { Text("Done") }
            }
        )
    }
}

/** Step 1: pick a split (Push / Pull / Legs by default, or one you created). */
@Composable
private fun SplitList(
    state: TodayUiState,
    onSelect: (Split) -> Unit,
    onCreate: () -> Unit,
    onRepeatLast: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Choose your split", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(
                "Pick the plan you're following, then the day you're training.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        items(state.splits, key = { it.id }) { split ->
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelect(split) }
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(split.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            if (split.isPreset) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        "Default",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = if (split.days.isEmpty()) "No days yet"
                            else split.days.joinToString("  ·  ") { it.name },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                }
            }
        }
        item {
            OutlinedButton(
                onClick = onCreate,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 52.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.size(8.dp))
                Text("Create custom split")
            }
        }
        state.lastCompletedSession?.let { prev ->
            item {
                TextButton(onClick = onRepeatLast, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(8.dp))
                    Text("Repeat last workout (${formatIsoDateFriendly(prev.date)})")
                }
            }
        }
    }
}

/** Step 2: pick the day to train. Starting it loads that day's exercises into today's workout. */
@Composable
private fun DayList(
    split: Split,
    state: TodayUiState,
    onStart: (Int) -> Unit,
    onEditSplit: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Which day are you training?", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        if (split.days.isEmpty()) {
            item {
                Text(
                    "This split has no days yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = onEditSplit) { Text("Add days") }
            }
        }
        itemsIndexed(split.days) { index, day ->
            DayCard(day, state.musclesByCode, onStart = { onStart(index) }, onEdit = onEditSplit)
        }
    }
}

@Composable
private fun DayCard(
    day: SplitDay,
    musclesByCode: Map<String, Muscle>,
    onStart: () -> Unit,
    onEdit: () -> Unit
) {
    val ready = day.exerciseIds.isNotEmpty()
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { if (ready) onStart() else onEdit() }
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(day.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                day.muscleCodes.forEach { code ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(BodyPalette.groupColor(code))
                        )
                        Text(
                            musclesByCode[code]?.name ?: code,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (ready) "${day.exerciseIds.size} exercises" else "No exercises yet",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                if (ready) {
                    Button(onClick = onStart) { Text("Start") }
                } else {
                    OutlinedButton(onClick = onEdit) { Text("Add exercises") }
                }
            }
        }
    }
}

/**
 * The open workout, in two levels: first the muscle groups of the chosen day (Chest, Shoulders,
 * Triceps for Push); tapping a group shows only that group's exercises.
 */
@Composable
private fun SessionContent(
    state: TodayUiState,
    openGroup: String?,
    onOpenGroup: (String?) -> Unit,
    sessionId: Long,
    onOpenExercise: (exerciseId: Long, sessionId: Long?) -> Unit,
    modifier: Modifier = Modifier
) {
    val session = state.openSession ?: return
    val musclesByCode = state.musclesByCode
    val totalSets = session.exercises.sumOf { ex -> ex.sets.count { !it.isWarmup } }
    val totalReps = session.exercises.sumOf { ex -> ex.sets.filter { !it.isWarmup }.sumOf { it.reps } }

    fun groupOf(se: com.musclelog.app.domain.model.SessionExercise): String =
        BodyPalette.groupCodeOf(se.exercise.primaryMuscle.code, musclesByCode) ?: se.exercise.primaryMuscle.code

    val dayGroups = state.splits.firstOrNull { it.id == state.activeDay?.splitId }
        ?.days?.getOrNull(state.activeDay?.dayIndex ?: -1)?.muscleCodes.orEmpty()
    // Day groups first (in the day's order), then any other group that has exercises in this workout.
    val groupCodes = (dayGroups + session.exercises.map(::groupOf)).distinct()
        .filter { code -> session.exercises.any { groupOf(it) == code } }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (openGroup == null) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatBadge("Exercises", session.exercises.size.toString(), Modifier.weight(1f))
                    StatBadge("Working sets", totalSets.toString(), Modifier.weight(1f))
                    StatBadge("Total reps", totalReps.toString(), Modifier.weight(1f))
                }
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

        if (openGroup == null) {
            item {
                Text("Choose a muscle", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
            items(groupCodes, key = { it }) { code ->
                val inGroup = session.exercises.filter { groupOf(it) == code }
                val sets = inGroup.sumOf { ex -> ex.sets.count { !it.isWarmup } }
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenGroup(code) }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(BodyPalette.groupColor(code))
                        )
                        Spacer(modifier = Modifier.size(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                musclesByCode[code]?.name ?: code,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${inGroup.size} exercises" + if (sets > 0) " · $sets sets done" else "",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                    }
                }
            }
        } else {
            items(session.exercises.filter { groupOf(it) == openGroup }, key = { it.id }) { se ->
                val workingSets = se.sets.count { !it.isWarmup }
                val best = WorkoutCalculations.bestWorkingSet(se.sets)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 64.dp)
                        .clickable { onOpenExercise(se.exercise.id, sessionId) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = se.exercise.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (workingSets == 0) "No sets yet"
                                else "$workingSets ${if (workingSets == 1) "set" else "sets"}" +
                                    (best?.let { " • best ${it.reps} × ${state.weightUnit.formatWithUnit(it.weightKg)}" } ?: ""),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                    }
                }
            }
        }
    }
}
