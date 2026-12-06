package com.musclelog.app.ui.body

import androidx.compose.ui.graphics.Color
import com.musclelog.app.domain.model.Muscle

/**
 * Colors for the 3D body. Every muscle group gets its own hue so the model reads as
 * distinct regions instead of one red blob. Parts inside a group get slightly different
 * shades so neighbouring muscles can be told apart.
 */
object BodyPalette {
    val Decorative = Color(0xFF4B4547)      // context muscles: visible, but clearly "not tappable"
    val Neutral = Color(0xFF9AA3B0)         // tappable muscles when nothing is highlighted
    val Highlight = Color(0xFFFBBF24)       // tapped muscle
    val RecentlyTrained = Color(0xFF4ADE80) // trained within 48h

    private val groupColors = mapOf(
        "CHEST" to Color(0xFFEF6F6C),
        "SHOULDERS" to Color(0xFFF2A65A),
        "BICEPS" to Color(0xFF5DA9E9),
        "TRICEPS" to Color(0xFFB083E8),
        "LEGS" to Color(0xFF6C7BD9),
        "BACK" to Color(0xFF4FA3A5),
        "CORE" to Color(0xFFC9A66B),
        "FOREARMS" to Color(0xFFE0A0C8)
    )
    private val fallback = Color(0xFFB0B0B0)
    private val shades = floatArrayOf(1.0f, 0.82f, 1.14f)

    fun groupColor(groupCode: String?): Color = groupColors[groupCode] ?: fallback

    /** Color for one muscle code: its group's hue, shaded by position among its siblings. */
    fun muscleColor(groupCode: String?, muscleCode: String): Color {
        val base = groupColor(groupCode)
        val shade = shades[Math.floorMod(muscleCode.hashCode(), shades.size)]
        return Color(
            red = (base.red * shade).coerceIn(0f, 1f),
            green = (base.green * shade).coerceIn(0f, 1f),
            blue = (base.blue * shade).coerceIn(0f, 1f),
            alpha = 1f
        )
    }

    /** Walks parentId up to the root group and returns that group's code. */
    fun groupCodeOf(code: String, musclesByCode: Map<String, Muscle>): String? {
        val byId = musclesByCode.values.associateBy { it.id }
        var cursor: Muscle? = musclesByCode[code]
        var guard = 0
        while (cursor?.parentId != null && guard++ < 8) {
            cursor = byId[cursor.parentId]
        }
        return cursor?.code
    }
}
