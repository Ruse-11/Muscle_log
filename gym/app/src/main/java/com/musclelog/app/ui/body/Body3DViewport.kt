package com.musclelog.app.ui.body

import android.os.Handler
import android.os.Looper
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.google.android.filament.MaterialInstance
import com.google.android.filament.gltfio.FilamentInstance
import com.musclelog.app.domain.model.Muscle
import io.github.sceneview.Scene
import io.github.sceneview.math.Position
import io.github.sceneview.math.Rotation
import io.github.sceneview.node.ModelNode
import io.github.sceneview.rememberCameraNode
import io.github.sceneview.rememberEngine
import io.github.sceneview.rememberMaterialLoader
import io.github.sceneview.rememberModelLoader
import io.github.sceneview.rememberNodes
import io.github.sceneview.rememberView
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/** The model is scaled to this height (world units); the camera is framed around it. */
private const val BODY_HEIGHT = 1.65f
private const val BODY_WIDTH = 0.70f // arms included, in the same units
private const val MIN_ZOOM_FRACTION = 0.40f // closest the camera may get, as a fraction of the fit distance
private const val MAX_ZOOM_FRACTION = 1.15f
private const val DEGREES_PER_PIXEL = 0.30f
private const val FIT_MARGIN = 1.18f // body height vs visible height at the default zoom
private const val TARGET_Y_OFFSET = -0.07f // look slightly below centre so the feet clear the floating button
private const val FALLBACK_FOCAL = 2.4f // 1 / tan(fov / 2) for roughly a 45 degree lens

/**
 * Interactive 3D body.
 *
 * Gestures are handled here, not by SceneView's camera manipulator, so the behaviour is
 * predictable:
 *  - drag sideways: spin the body around its vertical axis (it never tips over or flips)
 *  - pinch: zoom, clamped so the camera can't enter the model or drift away
 *  - drag up/down while zoomed in: move along the body
 *  - tap: pick the muscle under the finger (with a small tolerance so fingers don't miss)
 */
@Composable
fun Body3DViewport(
    modelAssetName: String,
    side: BodySide,
    resetTrigger: Int,
    meshToMuscleCode: Map<String, String>,
    musclesByCode: Map<String, Muscle>,
    recentlyTrainedCodes: Set<String>,
    highlightedCode: String?,
    onSideChanged: (BodySide) -> Unit,
    onModelLoadFailed: (String) -> Unit,
    onMeshTapped: (String) -> Unit,
    onNonMuscleTapped: () -> Unit
) {
    val engine = rememberEngine()
    val filamentView = rememberView(engine)
    val modelLoader = rememberModelLoader(engine)
    val materialLoader = rememberMaterialLoader(engine)
    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    var modelInstance by remember { mutableStateOf<FilamentInstance?>(null) }
    var isModelLoading by remember { mutableStateOf(true) }
    var viewportSize by remember { mutableStateOf(IntSize.Zero) }

    LaunchedEffect(modelAssetName, modelLoader) {
        isModelLoading = true
        val result = runCatching { modelLoader.loadModelInstance(modelAssetName) }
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

    val instance = modelInstance
    if (isModelLoading || instance == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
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

    val modelNode = remember(instance) {
        ModelNode(
            modelInstance = instance,
            scaleToUnits = BODY_HEIGHT
        )
    }
    val childNodes = rememberNodes { add(modelNode) }

    val entityToMeshName = remember(modelNode) {
        modelNode.renderableNodes.mapNotNull { r -> r.name?.let { r.entity to it } }.toMap()
    }

    // ---- Materials: one shared instance per color --------------------------------------
    val materialCache = remember(materialLoader) { mutableMapOf<Color, MaterialInstance>() }
    fun materialFor(color: Color): MaterialInstance = materialCache.getOrPut(color) {
        materialLoader.createColorInstance(color = color, metallic = 0.02f, roughness = 0.62f)
    }
    val groupByCode = remember(musclesByCode, meshToMuscleCode) {
        meshToMuscleCode.values.distinct().associateWith { BodyPalette.groupCodeOf(it, musclesByCode) }
    }

    LaunchedEffect(modelNode, meshToMuscleCode, groupByCode, recentlyTrainedCodes, highlightedCode) {
        for (r in modelNode.renderableNodes) {
            val name = r.name ?: continue
            val code = meshToMuscleCode[name]
            val color = when {
                code == null -> BodyPalette.Decorative
                code == highlightedCode -> BodyPalette.Highlight
                code in recentlyTrainedCodes -> BodyPalette.RecentlyTrained
                else -> BodyPalette.muscleColor(groupByCode[code], code)
            }
            val material = materialFor(color)
            if (r.materialInstance != material) r.materialInstance = material
        }
    }

    // ---- Camera state -----------------------------------------------------------------
    val cameraNode = rememberCameraNode(engine) {
        position = Position(0f, 0f, 3f)
        lookAt(Position(0f, 0f, 0f))
    }
    val yaw = remember { Animatable(0f) }          // degrees, 0 = front, 180 = back
    var distance by remember { mutableFloatStateOf(3f) }
    var fitDistance by remember { mutableFloatStateOf(3f) }
    var panY by remember { mutableFloatStateOf(0f) }

    // Work out how far back the camera must be to show the whole body, whatever the lens is.
    LaunchedEffect(viewportSize, cameraNode) {
        if (viewportSize.width == 0 || viewportSize.height == 0) return@LaunchedEffect
        kotlinx.coroutines.delay(60) // let the first frame set the projection
        val m = DoubleArray(16)
        val ok = runCatching { cameraNode.camera.getProjectionMatrix(m) }.isSuccess
        val fy = if (ok && m[5] > 0.5) m[5].toFloat() else FALLBACK_FOCAL // 1/tan(fovY/2)
        val fx = if (ok && m[0] > 0.3) m[0].toFloat() else fy * viewportSize.height / viewportSize.width
        val heightFit = BODY_HEIGHT * FIT_MARGIN / 2f * fy
        val widthFit = BODY_WIDTH * 1.12f / 2f * fx
        val fit = maxOf(heightFit, widthFit) + 0.15f
        val wasAtFit = abs(distance - fitDistance) < 0.01f
        fitDistance = fit
        if (wasAtFit) distance = fit
    }

    fun visibleHalfHeight(): Float {
        val f = (fitDistance / (BODY_HEIGHT * FIT_MARGIN / 2f)).coerceAtLeast(0.5f) // ~ fy
        return distance / f
    }

    fun clampPan(value: Float): Float {
        val maxPan = (BODY_HEIGHT / 2f - visibleHalfHeight()).coerceAtLeast(0f) + 0.05f
        return value.coerceIn(-maxPan, maxPan)
    }

    // Apply state to the scene.
    LaunchedEffect(modelNode, cameraNode) {
        snapshotFlow { Triple(yaw.value, distance, panY) }.collect { (yawDeg, dist, pan) ->
            // Put the middle of the body at the origin. ModelNode's own centerOrigin left the
            // model standing on the origin (feet at 0), which pointed the camera at the ankles.
            val s = modelNode.scale.y
            modelNode.position = Position(0f, -modelNode.center.y * s, 0f)
            modelNode.rotation = Rotation(y = yawDeg)
            val targetY = pan + TARGET_Y_OFFSET
            cameraNode.position = Position(0f, targetY, dist)
            cameraNode.lookAt(Position(0f, targetY, 0f))
        }
    }

    // Keep the Front/Back label in sync with what the user is actually looking at.
    val currentOnSideChanged by rememberUpdatedState(onSideChanged)
    LaunchedEffect(Unit) {
        snapshotFlow { cos(yaw.value * PI / 180.0) < 0.0 }.collect { isBack ->
            currentOnSideChanged(if (isBack) BodySide.BACK else BodySide.FRONT)
        }
    }

    fun nearestYawFor(target: BodySide): Float {
        val base = if (target == BodySide.FRONT) 0f else 180f
        val turns = ((yaw.value - base) / 360f).roundToInt()
        return base + turns * 360f
    }

    // Front/Back button and Reset button: glide there instead of jumping.
    LaunchedEffect(side) {
        val isBackNow = cos(yaw.value * PI / 180.0) < 0.0
        val wantsBack = side == BodySide.BACK
        if (isBackNow != wantsBack) {
            yaw.animateTo(nearestYawFor(side), tween(450, easing = FastOutSlowInEasing))
        }
    }
    LaunchedEffect(resetTrigger) {
        if (resetTrigger == 0) return@LaunchedEffect
        // Reset always returns to the front view at the default zoom.
        launch { yaw.animateTo(nearestYawFor(BodySide.FRONT), tween(400, easing = FastOutSlowInEasing)) }
        distance = fitDistance
        panY = 0f
    }

    // ---- Tap picking ------------------------------------------------------------------
    val currentMeshMap by rememberUpdatedState(meshToMuscleCode)
    val currentOnMeshTapped by rememberUpdatedState(onMeshTapped)
    val currentOnNonMuscle by rememberUpdatedState(onNonMuscleTapped)

    fun handleTap(x: Float, y: Float) {
        val vp = filamentView.viewport
        val w = viewportSize.width.coerceAtLeast(1)
        val h = viewportSize.height.coerceAtLeast(1)
        if (vp.width <= 0 || vp.height <= 0) return
        val sx = vp.width / w.toFloat()
        val sy = vp.height / h.toFloat()
        val cx = (x * sx).toInt().coerceIn(0, vp.width - 1)
        val cy = (vp.height - 1 - (y * sy).toInt()).coerceIn(0, vp.height - 1)
        val radius = with(density) { 20.dp.toPx() } * sx

        // Probe the touch point plus a ring around it; fingers are bigger than muscles.
        val offsets = buildList {
            add(0f to 0f)
            for (i in 0 until 8) {
                val a = i * PI / 4
                add((cos(a) * radius).toFloat() to (sin(a) * radius).toFloat())
            }
        }
        val names = arrayOfNulls<String>(offsets.size)
        var pending = offsets.size
        offsets.forEachIndexed { index, (dx, dy) ->
            val px = (cx + dx).toInt().coerceIn(0, vp.width - 1)
            val py = (cy + dy).toInt().coerceIn(0, vp.height - 1)
            filamentView.pick(px, py, mainHandler) { result ->
                val name = entityToMeshName[result.renderable]
                names[index] = if (name != null && currentMeshMap.containsKey(name)) name else null
                if (--pending == 0) {
                    val hit = names[0] ?: names.filterNotNull()
                        .groupingBy { it }.eachCount().maxByOrNull { it.value }?.key
                    if (hit != null) currentOnMeshTapped(hit) else currentOnNonMuscle()
                }
            }
        }
    }
    val currentHandleTap by rememberUpdatedState(::handleTap)

    // ---- Scene + gesture layer --------------------------------------------------------
    Box(
        modifier = Modifier
            .fillMaxSize()
            .onSizeChanged { viewportSize = it }
    ) {
        Scene(
            modifier = Modifier.fillMaxSize(),
            engine = engine,
            view = filamentView,
            isOpaque = false,
            modelLoader = modelLoader,
            cameraNode = cameraNode,
            cameraManipulator = null,
            childNodes = childNodes,
            onGestureListener = null
        )

        // Transparent layer on top: it owns every touch, so rotate/zoom/tap never fight each other.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures(onTap = { offset -> currentHandleTap(offset.x, offset.y) })
                }
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        scope.launch {
                            yaw.snapTo(yaw.value + pan.x * DEGREES_PER_PIXEL)
                        }
                        if (zoom != 1f) {
                            distance = (distance / zoom).coerceIn(
                                fitDistance * MIN_ZOOM_FRACTION,
                                fitDistance * MAX_ZOOM_FRACTION
                            )
                        }
                        val viewH = viewportSize.height.coerceAtLeast(1)
                        val worldPerPx = (visibleHalfHeight() * 2f) / viewH
                        panY = clampPan(panY + pan.y * worldPerPx)
                    }
                }
        )
    }
}
