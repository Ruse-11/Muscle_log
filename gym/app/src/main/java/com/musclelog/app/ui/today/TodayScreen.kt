package com.musclelog.app.ui.today

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.CheckCircle
import com.musclelog.app.ui.components.AppCard
import com.musclelog.app.ui.components.BigStat
import com.musclelog.app.ui.components.IconTile
import com.musclelog.app.ui.components.ProgressTrack
import com.musclelog.app.ui.components.TintChip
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
                    Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                        BigStat(WorkoutCalculations.formatDuration(summary.durationMillis), "Time", Modifier.weight(1f))
                        BigStat(summary.exerciseCount.toString(), "Exercises", Modifier.weight(1f))
                        BigStat(summary.workingSetCount.toString(), "Sets", Modifier.weight(1f))
                    }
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
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(bottom = 4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Choose your split", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(
                    "Pick the plan you're following, then the day you're training.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        items(state.splits, key = { it.id }) { split ->
            AppCard(onClick = { onSelect(split) }) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    IconTile(color = MaterialTheme.colorScheme.primary) {
                        Icon(Icons.Default.FitnessCenter, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                split.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (split.isPreset) {
                                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                                    Text(
                                        "Default",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = if (split.days.isEmpty()) "No days yet"
                            else "${split.days.size} ${if (split.days.size == 1) "day" else "days"}  ·  " +
                                split.days.joinToString(" · ") { it.name },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        item {
            OutlinedButton(
                onClick = onCreate,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 56.dp)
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
                    Text("Repeat last workout · ${formatIsoDateFriendly(prev.date)}")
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
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                "Which day are you training?",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 4.dp)
            )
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
            DayCard(index, day, state.musclesByCode, onStart = { onStart(index) }, onEdit = onEditSplit)
        }
    }
}

@Composable
private fun DayCard(
    index: Int,
    day: SplitDay,
    musclesByCode: Map<String, Muscle>,
    onStart: () -> Unit,
    onEdit: () -> Unit
) {
    val ready = day.exerciseIds.isNotEmpty()
    AppCard(onClick = { if (ready) onStart() else onEdit() }) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            IconTile(color = MaterialTheme.colorScheme.primary) {
                Text(
                    "${index + 1}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(day.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(
                    text = if (ready) "${day.exerciseIds.size} exercises" else "No exercises yet",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (day.muscleCodes.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .padding(top = 14.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                day.muscleCodes.forEach { code ->
                    TintChip(musclesByCode[code]?.name ?: code, BodyPalette.groupColor(code))
                }
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        if (ready) {
            Button(
                onClick = onStart,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.size(6.dp))
                Text("Start workout")
            }
        } else {
            OutlinedButton(
                onClick = onEdit,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
            ) { Text("Add exercises") }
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
    fun isDone(se: com.musclelog.app.domain.model.SessionExercise) = se.sets.any { !it.isWarmup }

    val dayGroups = state.splits.firstOrNull { it.id == state.activeDay?.splitId }
        ?.days?.getOrNull(state.activeDay?.dayIndex ?: -1)?.muscleCodes.orEmpty()
    // Day groups first (in the day's order), then any other group that has exercises in this workout.
    val groupCodes = (dayGroups + session.exercises.map(::groupOf)).distinct()
        .filter { code -> session.exercises.any { groupOf(it) == code } }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (state.restTimer.isRunning) {
            item {
                val m = state.restTimer.remainingSeconds / 60
                val s = state.restTimer.remainingSeconds % 60
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.Timer, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                        Text(
                            text = "Rest",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = String.format("%d:%02d", m, s),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }

        if (openGroup == null) {
            // Progress header: how far through the day's exercises you are, plus sets and reps so far.
            item {
                val doneCount = session.exercises.count(::isDone)
                val total = session.exercises.size
                AppCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Progress",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "$doneCount of $total exercises",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    ProgressTrack(fraction = if (total == 0) 0f else doneCount.toFloat() / total)
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(modifier = Modifier.fillMaxWidth()) {
                        BigStat(doneCount.toString(), "Done", Modifier.weight(1f))
                        BigStat(totalSets.toString(), "Sets", Modifier.weight(1f))
                        BigStat(totalReps.toString(), "Reps", Modifier.weight(1f))
                    }
                }
            }
            item {
                Text(
                    "Muscles",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            items(groupCodes, key = { it }) { code ->
                val inGroup = session.exercises.filter { groupOf(it) == code }
                val done = inGroup.count(::isDone)
                val color = BodyPalette.groupColor(code)
                AppCard(onClick = { onOpenGroup(code) }) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        IconTile(color = color) {
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(color)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                musclesByCode[code]?.name ?: code,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "$done of ${inGroup.size} done",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (done == inGroup.size && inGroup.isNotEmpty()) {
                            Icon(Icons.Default.CheckCircle, contentDescription = "Done", tint = MaterialTheme.colorScheme.primary)
                        }
                        Icon(
                            Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    ProgressTrack(
                        fraction = if (inGroup.isEmpty()) 0f else done.toFloat() / inGroup.size,
                        color = color
                    )
                }
            }
        } else {
            val inGroup = session.exercises.filter { groupOf(it) == openGroup }
            itemsIndexed(inGroup, key = { _, se -> se.id }) { position, se ->
                val workingSets = se.sets.count { !it.isWarmup }
                val best = WorkoutCalculations.bestWorkingSet(se.sets)
                val done = workingSets > 0
                AppCard(onClick = { onOpenExercise(se.exercise.id, sessionId) }, contentPadding = PaddingValues(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(
                                    if (done) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceVariant
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (done) {
                                Icon(
                                    Icons.Default.Check,
                                    contentDescription = "Done",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                            } else {
                                Text(
                                    "${position + 1}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = se.exercise.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (!done) "No sets yet"
                                else "$workingSets ${if (workingSets == 1) "set" else "sets"}" +
                                    (best?.let { " • best ${it.reps} × ${state.weightUnit.formatWithUnit(it.weightKg)}" } ?: ""),
                                style = MaterialTheme.typography.bodySmall,
                                color = if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
