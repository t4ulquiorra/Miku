package dev.anilbeesetti.nextplayer.core.ui.components

import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CrateStackSolverTest {

    private fun assertApprox(expected: Float, actual: Float, tol: Float = 0.2f, label: String) {
        assertTrue(
            "$label: expected $expected ± $tol but was $actual",
            abs(expected - actual) <= tol,
        )
    }

    @Test
    fun solverMatchesPrototypeSizes() {
        val cases = listOf(
            // aw, ah, expectedW, expectedH, expectedBehind
            Triple(420f to 632f, 350.7f to 224.8f, 7),
            Triple(420f to 560f, 350.7f to 224.8f, 5),
            Triple(420f to 500f, 350.7f to 224.8f, 4),
            Triple(539f to 700f, 450.1f to 288.5f, 5),
            Triple(1184f to 686f, 820.0f to 410.0f, 4),
            Triple(412f to 700f, 344.0f to 220.5f, 10),
            Triple(360f to 520f, 300.6f to 192.7f, 6),
        )

        for ((area, expectedSize, expectedBehind) in cases) {
            val (aw, ah) = area
            val (expW, expH) = expectedSize
            val result = solveCrateLayout(aw, ah, folderCount = 18)
            assertApprox(expW, result.cardWidthDp, label = "${aw}x${ah} width")
            assertApprox(expH, result.cardHeightDp, label = "${aw}x${ah} height")
            assertEquals("${aw}x${ah} behindCount", expectedBehind, result.behindCount)
        }
    }

    @Test
    fun landscapeTabletCapsChromeAndUsesLargerNonWideCard() {
        val sc = crateScaleFactor(1440, 900)
        assertApprox(1.35f, sc, tol = 0.001f, label = "1440x900 landscape scale cap")
        assertEquals(108f, railWidthDp(1440, 900).value, 0.1f)
        // Portrait remains uncapped up to 1.9
        assertTrue(crateScaleFactor(900, 1440) > 1.35f)
        // Compact phone landscape stays unchanged
        assertEquals(1f, crateScaleFactor(892, 412), 0.001f)
        assertEquals(72f, railWidthDp(892, 412).value, 0.1f)
        assertEquals(58f, railWidthDp(640, 360).value, 0.1f)

        // Prototype with SB=26 + INSET=17: 1440 - 108 rail = 1332 aw -> 400 side pane -> 932 aw2 (>= 900), 900 - 126 tb - 26 sb - 17 inset = 731 ah
        val protoResult = solveCrateLayout(932f, 731f, folderCount = 18)
        assertApprox(590.4f, protoResult.cardWidthDp, tol = 1.0f, label = "1440x900 proto card width")
        assertTrue("expected at least 3 behind", protoResult.behindCount >= 3)

        // Without simulated status bar/inset (774 ah): fits larger 619.2dp card with 3 behind
        val result = solveCrateLayout(932f, 774f, folderCount = 18)
        assertApprox(619.2f, result.cardWidthDp, tol = 1.0f, label = "1440x900 card width")
        assertTrue("expected at least 3 behind", result.behindCount >= 3)
    }
}
