package com.musclelog.app.ui.body

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.FlipCameraAndroid
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.musclelog.app.domain.model.Muscle
import com.musclelog.app.domain.model.MuscleStatus
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BodyScreen(
    onOpenMuscle: (Long) -> Unit,
    onOpenMuscleList: () -> Unit,
    onOpenToday: () -> Unit,
    viewModel: BodyViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val selected = state.highlightedMuscleCode?.let {
        BodyViewModel.resolveCodeWithFallback(it, state.musclesByCode)
    }
    val scope = rememberCoroutineScope()
    var cameraResetTrigger by remember { mutableIntStateOf(0) }
    var tappedMuscleLabel by remember { mutableStateOf<String?>(null) }
    var hintVisibleToken by remember { mutableIntStateOf(0) }
    var retryKey by remember { mutableIntStateOf(0) }
    var loadError by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("MuscleLog") },
                actions = {
                    TextButton(onClick = onOpenMuscleList) {
                        Icon(
                            Icons.AutoMirrored.Filled.List,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(4.dp))
                        Text("Muscles")
                    }
                }
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                state.groups.forEach { group ->
                    AssistChip(
                        onClick = { onOpenMuscle(group.id) },
                        label = { Text(group.name) },
                        leadingIcon = {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(BodyPalette.groupColor(group.code))
                            )
                        },
                        colors = if (group.code in state.recentlyTrainedCodes) {
                            AssistChipDefaults.assistChipColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                labelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        } else {
                            AssistChipDefaults.assistChipColors()
                        }
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
                    .background(MaterialTheme.colorScheme.background)
            ) {
                if (loadError != null) {
                    Column(
                        modifier = Modifier.align(Alignment.Center).padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Couldn't load the 3D body", style = MaterialTheme.typography.titleMedium)
                        Text(
                            loadError.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(onClick = { loadError = null; retryKey++ }) { Text("Retry") }
                    }
                } else androidx.compose.runtime.key(retryKey) {
                    Body3DViewport(
                        modelAssetName = state.modelAssetName,
                        side = state.selectedSide,
                        resetTrigger = cameraResetTrigger,
                        meshToMuscleCode = state.meshToMuscleCode,
                        musclesByCode = state.musclesByCode,
                        recentlyTrainedCodes = state.recentlyTrainedCodes,
                        highlightedCode = state.highlightedMuscleCode,
                        onSideChanged = viewModel::setSide,
                        onModelLoadFailed = { reason -> loadError = reason ?: "Unknown error" },
                        onMeshTapped = { meshName ->
                            val code = state.meshToMuscleCode[meshName] ?: return@Body3DViewport
                            viewModel.setHighlightedMuscleCode(code)
                        },
                        onNonMuscleTapped = {
                            if (state.highlightedMuscleCode != null) {
                                // Tapping away from a selected muscle just deselects it.
                                viewModel.setHighlightedMuscleCode(null)
                            } else {
                                scope.launch {
                                    val token = ++hintVisibleToken
                                    tappedMuscleLabel = "Tap a colored muscle"
                                    delay(1400L)
                                    if (token == hintVisibleToken) tappedMuscleLabel = null
                                }
                            }
                        }
                    )
                }

                tappedMuscleLabel?.let { label ->
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                    ) {
                        TextButton(onClick = viewModel::toggleSide) {
                            Icon(
                                Icons.Default.FlipCameraAndroid,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.size(4.dp))
                            Text(if (state.selectedSide == BodySide.FRONT) "Front" else "Back")
                        }
                    }

                    FilledTonalIconButton(onClick = { cameraResetTrigger++ }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Reset view")
                    }
                }
            }

            // Outside the 3D area on purpose: the 3D surface is drawn above Compose content.
            if (selected == null) {
                Button(
                    onClick = onOpenToday,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Default.FitnessCenter, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(if (state.hasOpenSession) "Resume workout" else "Start workout")
                }
            } else {
                MuscleSelectionCard(
                    muscle = selected,
                    musclesByCode = state.musclesByCode,
                    status = state.statusByCode[selected.code],
                    onViewExercises = { onOpenMuscle(selected.id) },
                    onDismiss = { viewModel.setHighlightedMuscleCode(null) },
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }
    }
}

/** Shown after a muscle is tapped: names the muscle, then lets the user choose to open its exercises. */
@Composable
private fun MuscleSelectionCard(
    muscle: Muscle,
    musclesByCode: Map<String, Muscle>,
    status: MuscleStatus?,
    onViewExercises: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val byId = remember(musclesByCode) { musclesByCode.values.associateBy { it.id } }
    val path = remember(muscle, byId) {
        buildList {
            var cursor: Muscle? = muscle
            var guard = 0
            while (cursor != null && guard++ < 8) {
                add(0, cursor)
                cursor = cursor.parentId?.let { byId[it] }
            }
        }
    }
    val groupCode = path.firstOrNull()?.code
    val breadcrumb = path.dropLast(1).joinToString(" > ") { it.name }
    val exerciseCount = status?.exerciseCount ?: 0

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceVariant,
        tonalElevation = 6.dp
    ) {
        Row(
            modifier = Modifier.padding(start = 14.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(BodyPalette.groupColor(groupCode))
            )
            Spacer(modifier = Modifier.size(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = muscle.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = breadcrumb.ifEmpty { "Muscle group" },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.size(8.dp))
            Button(onClick = onViewExercises, contentPadding = PaddingValues(horizontal = 14.dp)) {
                Text(
                    when (exerciseCount) {
                        0 -> "Add exercise"
                        1 -> "1 exercise"
                        else -> "$exerciseCount exercises"
                    }
                )
                Spacer(modifier = Modifier.size(4.dp))
                Icon(
                    Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
            IconButton(onClick = onDismiss) {
                Icon(Icons.Default.Close, contentDescription = "Dismiss")
            }
        }
    }
}
