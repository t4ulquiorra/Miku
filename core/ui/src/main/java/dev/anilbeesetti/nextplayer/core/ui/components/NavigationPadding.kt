package dev.anilbeesetti.nextplayer.core.ui.components

import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

val LocalNavigationBottomPadding = compositionLocalOf { 0.dp }
val LocalNavigationRailPadding = compositionLocalOf { 0.dp }
val LocalHasTopLevelOverlay = staticCompositionLocalOf { false }
val LocalTopLevelOverlaySetter = staticCompositionLocalOf<(((@Composable () -> Unit)?) -> Unit)> { {} }
val LocalIsMediaTabActive = staticCompositionLocalOf { true }

fun crateScaleFactor(winWidthDp: Int, winHeightDp: Int): Float {
    if (winHeightDp < 520) return 1f
    val maxScale = if (winWidthDp > winHeightDp) 1.35f else 1.9f
    return (1f + (minOf(winWidthDp, winHeightDp) - 412f) / 412f * 0.6f).coerceIn(1f, maxScale)
}

fun crateTopBarHeightDp(winWidthDp: Int, winHeightDp: Int): Dp {
    val compact = winHeightDp < 520
    val sc = crateScaleFactor(winWidthDp, winHeightDp)
    val baseH = if (compact) 50 else (71f * sc).roundToInt()
    val xtra = (22f * (if (compact) 0.8f else sc)).roundToInt()
    return (baseH + xtra).dp
}

fun railWidthDp(winWidthDp: Int, winHeightDp: Int): Dp {
    val compact = winHeightDp < 520
    if (compact) {
        return if (winWidthDp < 720) 58.dp else 72.dp
    }
    val sc = crateScaleFactor(winWidthDp, winHeightDp)
    val baseRail = if (winWidthDp > winHeightDp) 80f else 106f
    return (baseRail * sc).roundToInt().dp
}

fun bottomNavHeightDp(winWidthDp: Int, winHeightDp: Int): Dp {
    val sc = crateScaleFactor(winWidthDp, winHeightDp)
    return (76f * sc).roundToInt().dp
}

/**
 * Prototype's INSET (17dp / 12dp) only simulated a phone gesture bar; the app uses the real
 * system navigation-bar inset inside each bottom tab instead.
 */
@Suppress("UNUSED_PARAMETER")
fun bottomNavInsetDp(winHeightDp: Int): Dp = 0.dp

@Composable
fun rememberAnimationsEnabled(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        val scale = runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f,
            )
        }.getOrDefault(1f)
        scale > 0f
    }
}
