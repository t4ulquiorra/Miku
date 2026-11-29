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
}
