package dev.anilbeesetti.nextplayer.core.ui.components

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

val LocalNavigationBottomPadding = compositionLocalOf { 0.dp }
val LocalNavigationRailPadding = compositionLocalOf { 0.dp }

fun crateTopBarHeightDp(winWidthDp: Int, winHeightDp: Int): Dp {
    val compact = winHeightDp < 520
    val sc = if (compact) {
        1f
    } else {
        (1f + (minOf(winWidthDp, winHeightDp) - 412f) / 412f * 0.6f).coerceIn(1f, 1.9f)
    }
    val baseH = if (compact) 50 else (71f * sc).roundToInt()
    val xtra = (22f * (if (compact) 0.8f else sc)).roundToInt()
    return (baseH + xtra).dp
}
