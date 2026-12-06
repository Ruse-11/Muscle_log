package com.musclelog.app.ui.components

import android.os.Build
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder

private val MEDIA_EXTENSIONS = listOf("gif", "webp", "png", "jpg", "jpeg")

/** "Barbell Bench Press" -> "barbell_bench_press" */
fun exerciseMediaSlug(name: String): String =
    name.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')

/**
 * Shows the animation for an exercise if a file named after it exists in assets/exercise_media.
 * Renders nothing when there is none, so exercises without media look unchanged.
 */
@Composable
fun ExerciseMedia(exerciseName: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val file = remember(exerciseName) {
        val slug = exerciseMediaSlug(exerciseName)
        val available = runCatching { context.assets.list("exercise_media")?.toSet() }.getOrNull().orEmpty()
        MEDIA_EXTENSIONS.map { "$slug.$it" }.firstOrNull { it in available }
    } ?: return
    val loader = remember {
        ImageLoader.Builder(context)
            .components {
                if (Build.VERSION.SDK_INT >= 28) add(ImageDecoderDecoder.Factory()) else add(GifDecoder.Factory())
            }
            .build()
    }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        modifier = modifier.fillMaxWidth()
    ) {
        AsyncImage(
            model = "file:///android_asset/exercise_media/$file",
            imageLoader = loader,
            contentDescription = "$exerciseName demonstration",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 260.dp)
                .clip(RoundedCornerShape(16.dp))
        )
    }
}
