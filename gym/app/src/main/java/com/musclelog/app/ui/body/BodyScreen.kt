package com.musclelog.app.ui.body

import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.android.filament.gltfio.FilamentInstance
import com.google.android.filament.utils.Manipulator
import io.github.sceneview.Scene
import io.github.sceneview.math.Position
import io.github.sceneview.node.ModelNode
import io.github.sceneview.node.Node
import io.github.sceneview.rememberCameraManipulator
import io.github.sceneview.rememberCameraNode
import io.github.sceneview.rememberEngine
import io.github.sceneview.rememberMaterialLoader
import io.github.sceneview.rememberModelLoader
import io.github.sceneview.rememberNodes
import io.github.sceneview.rememberOnGestureListener
import io.github.sceneview.rememberView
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
                        recentlyTrainedCodes = state.recentlyTrainedCodes,
                        highlightedCode = state.highlightedMuscleCode,
                        onModelLoadFailed = { reason -> viewModel.enable2DFallback(reason) },
                        onMeshTapped = { meshName ->
                            val code = state.meshToMuscleCode[meshName] ?: return@Body3DViewport
                            val muscle = state.musclesByCode[code]
                            val muscleId = viewModel.resolveMuscleIdForMesh(meshName) ?: return@Body3DViewport
                            scope.launch {
                                tappedMuscleLabel = muscle?.name ?: code
                                viewModel.setHighlightedMuscleCode(code)
                                delay(160L)
                                viewModel.setHighlightedMuscleCode(null)
                                tappedMuscleLabel = null
                                onOpenMuscle(muscleId)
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

@Composable
private fun Body3DViewport(
    modelAssetName: String,
    side: BodySide,
    resetTrigger: Int,
    meshToMuscleCode: Map<String, String>,
    recentlyTrainedCodes: Set<String>,
    highlightedCode: String?,
    onModelLoadFailed: (String) -> Unit,
    onMeshTapped: (String) -> Unit
) {
    val engine = rememberEngine()
    val filamentView = rememberView(engine)
    val modelLoader = rememberModelLoader(engine)
    val materialLoader = rememberMaterialLoader(engine)
    val mainHandler = remember { Handler(Looper.getMainLooper()) }

    var modelInstance by remember { mutableStateOf<FilamentInstance?>(null) }
    var isModelLoading by remember { mutableStateOf(true) }
    var viewportComposeSize by remember { mutableStateOf(IntSize.Zero) }

    LaunchedEffect(modelAssetName, modelLoader) {
        isModelLoading = true
        val result = runCatching {
            modelLoader.loadModelInstance(modelAssetName)
        }
        isModelLoading = false
        val loaded = result.getOrNull()
        if (loaded == null) {
            val reason = result.exceptionOrNull()?.let { "${it::class.simpleName}: ${it.message}" }
                ?: "AssetLoader returned null for $modelAssetName"
            onModelLoadFailed(reason)
        } else {
            modelInstance = loaded
        }
    }

    if (isModelLoading || modelInstance == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CircularProgressIndicator()
                Text(
                    text = "Loading 3D anatomy...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        return
    }

    val instance = modelInstance ?: return
    val modelNode = remember(instance) {
        ModelNode(
            modelInstance = instance,
            scaleToUnits = 1.65f,
            centerOrigin = Position(0f, 0f, 0f)
        )
    }

    val entityToMeshName = remember(modelNode) {
        modelNode.renderableNodes.mapNotNull { rNode ->
            rNode.name?.let { name -> rNode.entity to name }
        }.toMap()
    }

    val originalMaterials = remember(modelNode) {
        modelNode.renderableNodes.mapNotNull { rNode ->
            val name = rNode.name
            if (name != null) name to rNode.materialInstance else null
        }.toMap()
    }
    val decorativeMaterial = remember(materialLoader) {
        materialLoader.createColorInstance(
            color = Color(0xFF7D3430),
            metallic = 0.04f,
            roughness = 0.72f
        )
    }
    val recentMaterial = remember(materialLoader) {
        materialLoader.createColorInstance(
            color = Color(0xFF4ADE80),
            metallic = 0.05f,
            roughness = 0.50f
        )
    }
    val highlightMaterial = remember(materialLoader) {
        materialLoader.createColorInstance(
            color = Color(0xFFFBBF24),
            metallic = 0.08f,
            roughness = 0.40f
        )
    }

    val cameraNode = rememberCameraNode(engine) {
        position = Position(0f, 0f, 2.35f)
        lookAt(Position(0f, 0f, 0f))
    }

    val cameraManipulator = rememberCameraManipulator(
        orbitHomePosition = Position(0f, 0f, 2.35f),
        targetPosition = Position(0f, 0f, 0f)
    )

    val frontBookmark = remember(cameraManipulator) {
        cameraManipulator.homeBookmark
    }
    val backBookmark = remember {
        Manipulator.Builder()
            .orbitHomePosition(0f, 0f, -2.35f)
            .targetPosition(0f, 0f, 0f)
            .upVector(0f, 1f, 0f)
            .build(Manipulator.Mode.ORBIT)
            .homeBookmark
    }

    // Snap camera cleanly via Manipulator bookmarks for Front / Back or reset
    LaunchedEffect(side, resetTrigger) {
        val targetBookmark = if (side == BodySide.FRONT) frontBookmark else backBookmark
        cameraManipulator.jumpToBookmark(targetBookmark)
    }

    // Apply per-node highlight, 48h recency tint, and muted decorative tint
    LaunchedEffect(recentlyTrainedCodes, highlightedCode, modelNode, meshToMuscleCode) {
        for (rNode in modelNode.renderableNodes) {
            val nodeName = rNode.name ?: continue
            val muscleCode = meshToMuscleCode[nodeName]
            val targetMaterial = when {
                muscleCode == null -> decorativeMaterial
                muscleCode == highlightedCode -> highlightMaterial
                muscleCode in recentlyTrainedCodes -> recentMaterial
                else -> originalMaterials[nodeName]
            }
            if (targetMaterial != null && rNode.materialInstance != targetMaterial) {
                rNode.materialInstance = targetMaterial
            }
        }
    }

    val childNodes = rememberNodes {
        add(modelNode)
    }

    Scene(
        modifier = Modifier
            .fillMaxSize()
            .onSizeChanged { viewportComposeSize = it },
        engine = engine,
        view = filamentView,
        isOpaque = false,
        modelLoader = modelLoader,
        cameraNode = cameraNode,
        cameraManipulator = cameraManipulator,
        childNodes = childNodes,
        onGestureListener = rememberOnGestureListener(
            onSingleTapConfirmed = { motionEvent, hitNode ->
                val vp = filamentView.viewport
                val w = viewportComposeSize.width.coerceAtLeast(1)
                val h = viewportComposeSize.height.coerceAtLeast(1)
                if (vp.width > 0 && vp.height > 0) {
                    val px = ((motionEvent.x / w.toFloat()) * vp.width).toInt().coerceIn(0, vp.width - 1)
                    val py = (vp.height - 1 - ((motionEvent.y / h.toFloat()) * vp.height).toInt())
                        .coerceIn(0, vp.height - 1)
                    filamentView.pick(px, py, mainHandler) { pickResult ->
                        val pickedName = entityToMeshName[pickResult.renderable]
                        if (pickedName != null && meshToMuscleCode.containsKey(pickedName)) {
                            onMeshTapped(pickedName)
                        } else {
                            // Ignore empty space or decorative (null) meshes
                            val fallbackName = findMappedNodeName(hitNode, meshToMuscleCode)
                            if (fallbackName != null && pickResult.renderable == 0) {
                                onMeshTapped(fallbackName)
                            }
                        }
                    }
                } else {
                    val hitName = findMappedNodeName(hitNode, meshToMuscleCode)
                    if (hitName != null) {
                        onMeshTapped(hitName)
                    }
                }
            },
            onDoubleTap = { _, _ ->
                val targetBookmark = if (side == BodySide.FRONT) frontBookmark else backBookmark
                cameraManipulator.jumpToBookmark(targetBookmark)
            }
        )
    )
}

private fun findMappedNodeName(node: Node?, meshMap: Map<String, String>): String? {
    var cursor: Node? = node
    while (cursor != null) {
        val name = cursor.name
        if (name != null && meshMap.containsKey(name)) {
            return name
        }
        cursor = cursor.parent
    }
    return null
}
