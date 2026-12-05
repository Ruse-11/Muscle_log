package com.musclelog.app.ui.body

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.FlipCameraAndroid
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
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
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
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
    val scope = rememberCoroutineScope()
    var cameraResetTrigger by remember { mutableIntStateOf(0) }
    var tappedMuscleLabel by remember { mutableStateOf<String?>(null) }
    var hintVisibleToken by remember { mutableIntStateOf(0) }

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
                    IconButton(onClick = viewModel::toggle2DFallback) {
                        Icon(
                            Icons.Default.ViewInAr,
                            contentDescription = if (state.force2DFallback) "Switch to 3D" else "Switch to 2D"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onOpenToday,
                icon = { Icon(Icons.Default.FitnessCenter, contentDescription = null) },
                text = { Text(if (state.hasOpenSession) "Resume workout" else "Start workout") }
            )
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
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                state.groups.forEach { group ->
                    val status = state.statusByCode[group.code]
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
                        colors = if (status?.trainedWithin48h == true) {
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

            state.modelLoadError?.let { err ->
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    shape = MaterialTheme.shapes.small
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "3D fallback: $err",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = viewModel::toggle2DFallback) {
                            Text("Retry 3D")
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
                    .background(MaterialTheme.colorScheme.background)
            ) {
                if (state.force2DFallback) {
                    Body2DFallback(
                        side = state.selectedSide,
                        recentlyTrainedCodes = state.recentlyTrainedCodes,
                        highlightedCode = state.highlightedMuscleCode,
                        onMuscleTapped = { code ->
                            val muscleId = viewModel.resolveMuscleIdForCode(code) ?: return@Body2DFallback
                            scope.launch {
                                viewModel.setHighlightedMuscleCode(code)
                                delay(120L)
                                viewModel.setHighlightedMuscleCode(null)
                                onOpenMuscle(muscleId)
                            }
                        }
                    )
                } else {
                    Body3DViewport(
                        modelAssetName = state.modelAssetName,
                        side = state.selectedSide,
                        resetTrigger = cameraResetTrigger,
                        meshToMuscleCode = state.meshToMuscleCode,
                        musclesByCode = state.musclesByCode,
                        recentlyTrainedCodes = state.recentlyTrainedCodes,
                        highlightedCode = state.highlightedMuscleCode,
                        onSideChanged = viewModel::setSide,
                        onModelLoadFailed = { reason -> viewModel.enable2DFallback(reason) },
                        onMeshTapped = { meshName ->
                            val code = state.meshToMuscleCode[meshName] ?: return@Body3DViewport
                            val muscle = state.musclesByCode[code]
                            val muscleId = viewModel.resolveMuscleIdForMesh(meshName) ?: return@Body3DViewport
                            scope.launch {
                                tappedMuscleLabel = muscle?.name ?: code
                                viewModel.setHighlightedMuscleCode(code)
                                delay(260L)
                                viewModel.setHighlightedMuscleCode(null)
                                tappedMuscleLabel = null
                                onOpenMuscle(muscleId)
                            }
                        },
                        onNonMuscleTapped = {
                            scope.launch {
                                val token = ++hintVisibleToken
                                tappedMuscleLabel = "Tap a colored muscle"
                                delay(1400L)
                                if (token == hintVisibleToken) tappedMuscleLabel = null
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

                    if (!state.force2DFallback) {
                        FilledTonalIconButton(onClick = { cameraResetTrigger++ }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Reset view")
                        }
                    }
                }
            }
        }
    }
}
