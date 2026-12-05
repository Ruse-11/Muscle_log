package com.musclelog.app.ui.body

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp

private data class BodyRegion2D(
    val muscleCode: String,
    val label: String,
    val normRect: Rect
)

private val frontRegions = listOf(
    BodyRegion2D("DELT_FRONT", "Front Delts", Rect(0.24f, 0.20f, 0.34f, 0.28f)),
    BodyRegion2D("DELT_FRONT", "Front Delts", Rect(0.66f, 0.20f, 0.76f, 0.28f)),
    BodyRegion2D("DELT_SIDE", "Side Delts", Rect(0.18f, 0.21f, 0.24f, 0.28f)),
    BodyRegion2D("DELT_SIDE", "Side Delts", Rect(0.76f, 0.21f, 0.82f, 0.28f)),
    BodyRegion2D("CHEST_UPPER", "Upper Chest", Rect(0.35f, 0.20f, 0.65f, 0.25f)),
    BodyRegion2D("CHEST_MID", "Mid Chest", Rect(0.35f, 0.25f, 0.65f, 0.30f)),
    BodyRegion2D("CHEST_LOWER", "Lower Chest", Rect(0.36f, 0.30f, 0.64f, 0.34f)),
    BodyRegion2D("BICEPS", "Biceps", Rect(0.20f, 0.29f, 0.30f, 0.42f)),
    BodyRegion2D("BICEPS", "Biceps", Rect(0.70f, 0.29f, 0.80f, 0.42f)),
    BodyRegion2D("FOREARMS", "Forearms", Rect(0.17f, 0.43f, 0.27f, 0.56f)),
    BodyRegion2D("FOREARMS", "Forearms", Rect(0.73f, 0.43f, 0.83f, 0.56f)),
    BodyRegion2D("ABS", "Abs", Rect(0.41f, 0.35f, 0.59f, 0.51f)),
    BodyRegion2D("OBLIQUES", "Obliques", Rect(0.33f, 0.36f, 0.41f, 0.50f)),
    BodyRegion2D("OBLIQUES", "Obliques", Rect(0.59f, 0.36f, 0.67f, 0.50f)),
    BodyRegion2D("ABDUCTORS", "Abductors", Rect(0.31f, 0.54f, 0.36f, 0.64f)),
    BodyRegion2D("ABDUCTORS", "Abductors", Rect(0.64f, 0.54f, 0.69f, 0.64f)),
    BodyRegion2D("ADDUCTORS", "Adductors", Rect(0.45f, 0.56f, 0.50f, 0.70f)),
    BodyRegion2D("ADDUCTORS", "Adductors", Rect(0.50f, 0.56f, 0.55f, 0.70f)),
    BodyRegion2D("QUADS", "Quads", Rect(0.34f, 0.55f, 0.46f, 0.75f)),
    BodyRegion2D("QUADS", "Quads", Rect(0.54f, 0.55f, 0.66f, 0.75f)),
    BodyRegion2D("CALVES", "Calves", Rect(0.35f, 0.77f, 0.45f, 0.93f)),
    BodyRegion2D("CALVES", "Calves", Rect(0.55f, 0.77f, 0.65f, 0.93f))
)

private val backRegions = listOf(
    BodyRegion2D("TRAPS", "Traps", Rect(0.39f, 0.17f, 0.61f, 0.24f)),
    BodyRegion2D("DELT_REAR", "Rear Delts", Rect(0.22f, 0.21f, 0.33f, 0.28f)),
    BodyRegion2D("DELT_REAR", "Rear Delts", Rect(0.67f, 0.21f, 0.78f, 0.28f)),
    BodyRegion2D("RHOMBOIDS", "Rhomboids", Rect(0.40f, 0.24f, 0.60f, 0.34f)),
    BodyRegion2D("LATS", "Lats", Rect(0.33f, 0.28f, 0.41f, 0.43f)),
    BodyRegion2D("LATS", "Lats", Rect(0.59f, 0.28f, 0.67f, 0.43f)),
    BodyRegion2D("LOWER_BACK", "Lower Back", Rect(0.40f, 0.38f, 0.60f, 0.49f)),
    BodyRegion2D("TRICEPS", "Triceps", Rect(0.20f, 0.29f, 0.30f, 0.42f)),
    BodyRegion2D("TRICEPS", "Triceps", Rect(0.70f, 0.29f, 0.80f, 0.42f)),
    BodyRegion2D("FOREARMS", "Forearms", Rect(0.17f, 0.43f, 0.27f, 0.56f)),
    BodyRegion2D("FOREARMS", "Forearms", Rect(0.73f, 0.43f, 0.83f, 0.56f)),
    BodyRegion2D("GLUTES", "Glutes", Rect(0.34f, 0.49f, 0.49f, 0.60f)),
    BodyRegion2D("GLUTES", "Glutes", Rect(0.51f, 0.49f, 0.66f, 0.60f)),
    BodyRegion2D("HAMSTRINGS", "Hamstrings", Rect(0.35f, 0.60f, 0.47f, 0.75f)),
    BodyRegion2D("HAMSTRINGS", "Hamstrings", Rect(0.53f, 0.60f, 0.65f, 0.75f)),
    BodyRegion2D("CALVES", "Calves", Rect(0.35f, 0.77f, 0.45f, 0.93f)),
    BodyRegion2D("CALVES", "Calves", Rect(0.55f, 0.77f, 0.65f, 0.93f))
)

@Composable
fun Body2DFallback(
    side: BodySide,
    recentlyTrainedCodes: Set<String>,
    highlightedCode: String?,
    onMuscleTapped: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val regions = if (side == BodySide.FRONT) frontRegions else backRegions
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }

    val primaryColor = MaterialTheme.colorScheme.primary
    val highlightColor = MaterialTheme.colorScheme.tertiary
    val defaultMuscleColor = Color(0xFFB93848)
    val frameColor = MaterialTheme.colorScheme.surfaceVariant
    val outlineColor = MaterialTheme.colorScheme.outline

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { canvasSize = it }
                .pointerInput(side, canvasSize) {
                    detectTapGestures { offset ->
                        if (canvasSize.width <= 0 || canvasSize.height <= 0) return@detectTapGestures
                        val nx = offset.x / canvasSize.width.toFloat()
                        val ny = offset.y / canvasSize.height.toFloat()
                        val hit = regions.lastOrNull { it.normRect.contains(Offset(nx, ny)) }
                        if (hit != null) {
                            onMuscleTapped(hit.muscleCode)
                        }
                    }
                }
        ) {
            val w = size.width
            val h = size.height

            // Draw head + torso silhouette
            drawOval(
                color = frameColor,
                topLeft = Offset(w * 0.43f, h * 0.05f),
                size = Size(w * 0.14f, h * 0.10f)
            )
            drawRoundRect(
                color = frameColor.copy(alpha = 0.5f),
                topLeft = Offset(w * 0.32f, h * 0.18f),
                size = Size(w * 0.36f, h * 0.34f),
                cornerRadius = CornerRadius(24f, 24f)
            )

            regions.forEach { region ->
                val left = region.normRect.left * w
                val top = region.normRect.top * h
                val rw = region.normRect.width * w
                val rh = region.normRect.height * h

                val fill = when {
                    region.muscleCode == highlightedCode -> highlightColor
                    region.muscleCode in recentlyTrainedCodes -> primaryColor
                    else -> defaultMuscleColor.copy(alpha = 0.85f)
                }

                drawRoundRect(
                    color = fill,
                    topLeft = Offset(left, top),
                    size = Size(rw, rh),
                    cornerRadius = CornerRadius(14f, 14f)
                )
                drawRoundRect(
                    color = outlineColor.copy(alpha = 0.6f),
                    topLeft = Offset(left, top),
                    size = Size(rw, rh),
                    cornerRadius = CornerRadius(14f, 14f),
                    style = Stroke(width = 2f)
                )
            }
        }

        Text(
            text = "Tap any muscle region (${if (side == BodySide.FRONT) "Front" else "Back"})",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp)
        )
    }
}
