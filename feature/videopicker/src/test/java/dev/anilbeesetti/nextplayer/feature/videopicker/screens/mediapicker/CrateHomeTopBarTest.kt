package dev.anilbeesetti.nextplayer.feature.videopicker.screens.mediapicker

import kotlin.math.roundToInt
import org.junit.Assert.assertEquals
import org.junit.Test

class CrateHomeTopBarTest {

    private fun decideForBar(
        barWidthDp: Int,
        fontScale: Float,
        hasHistory: Boolean,
    ): CrateTopBarLayoutDecision {
        val avail = barWidthDp - 36 // 18dp start + 18dp end padding
        val titleW = (68f * fontScale).roundToInt()
        val subtitleW = (165f * fontScale).roundToInt()
        val keysW = 186 // Search(42) + QuickSettings(42) + Switch(78) + 2*12 gap
        val gap = 12
        val prefMode = when {
            !hasHistory -> TopBarTicketMode.NONE
            barWidthDp >= 620 -> TopBarTicketMode.FULL
            else -> TopBarTicketMode.COMPACT
        }
        val prefW = when (prefMode) {
            TopBarTicketMode.FULL -> 330
            TopBarTicketMode.COMPACT -> (44f + 88f * fontScale).roundToInt()
            else -> 0
        }
        return resolveCrateTopBarLayout(
            availableWidthPx = avail,
            titleWidthPx = titleW,
            subtitleWidthPx = subtitleW,
            preferredTicketMode = prefMode,
            preferredTicketWidthPx = prefW,
            roundTicketWidthPx = 42,
            keysWidthPx = keysW,
            gapPx = gap,
        )
    }

    @Test
    fun layoutFallbacksHoldAcrossBarWidthsAndFontScales() {
        val expected1x = mapOf(
            360 to CrateTopBarLayoutDecision(showSubtitle = false, ticketMode = TopBarTicketMode.ROUND_ICON),
            420 to CrateTopBarLayoutDecision(showSubtitle = false, ticketMode = TopBarTicketMode.ROUND_ICON),
            480 to CrateTopBarLayoutDecision(showSubtitle = false, ticketMode = TopBarTicketMode.COMPACT),
            540 to CrateTopBarLayoutDecision(showSubtitle = false, ticketMode = TopBarTicketMode.COMPACT),
            633 to CrateTopBarLayoutDecision(showSubtitle = false, ticketMode = TopBarTicketMode.ROUND_ICON),
            740 to CrateTopBarLayoutDecision(showSubtitle = false, ticketMode = TopBarTicketMode.FULL),
            846 to CrateTopBarLayoutDecision(showSubtitle = true, ticketMode = TopBarTicketMode.FULL),
            1000 to CrateTopBarLayoutDecision(showSubtitle = true, ticketMode = TopBarTicketMode.FULL),
            1280 to CrateTopBarLayoutDecision(showSubtitle = true, ticketMode = TopBarTicketMode.FULL),
        )
        for ((w, exp) in expected1x) {
            assertEquals("1.0x @ ${w}dp", exp, decideForBar(w, fontScale = 1.0f, hasHistory = true))
        }

        val expected13x = mapOf(
            360 to CrateTopBarLayoutDecision(showSubtitle = false, ticketMode = TopBarTicketMode.ROUND_ICON),
            420 to CrateTopBarLayoutDecision(showSubtitle = false, ticketMode = TopBarTicketMode.ROUND_ICON),
            480 to CrateTopBarLayoutDecision(showSubtitle = false, ticketMode = TopBarTicketMode.ROUND_ICON),
            540 to CrateTopBarLayoutDecision(showSubtitle = false, ticketMode = TopBarTicketMode.COMPACT),
            633 to CrateTopBarLayoutDecision(showSubtitle = false, ticketMode = TopBarTicketMode.ROUND_ICON),
            740 to CrateTopBarLayoutDecision(showSubtitle = false, ticketMode = TopBarTicketMode.FULL),
            846 to CrateTopBarLayoutDecision(showSubtitle = true, ticketMode = TopBarTicketMode.FULL),
            1000 to CrateTopBarLayoutDecision(showSubtitle = true, ticketMode = TopBarTicketMode.FULL),
            1280 to CrateTopBarLayoutDecision(showSubtitle = true, ticketMode = TopBarTicketMode.FULL),
        )
        for ((w, exp) in expected13x) {
            assertEquals("1.3x @ ${w}dp", exp, decideForBar(w, fontScale = 1.3f, hasHistory = true))
        }

        val expectedNoHistory = mapOf(
            360 to CrateTopBarLayoutDecision(showSubtitle = false, ticketMode = TopBarTicketMode.NONE),
            420 to CrateTopBarLayoutDecision(showSubtitle = true, ticketMode = TopBarTicketMode.NONE),
            480 to CrateTopBarLayoutDecision(showSubtitle = true, ticketMode = TopBarTicketMode.NONE),
            540 to CrateTopBarLayoutDecision(showSubtitle = true, ticketMode = TopBarTicketMode.NONE),
            633 to CrateTopBarLayoutDecision(showSubtitle = true, ticketMode = TopBarTicketMode.NONE),
            740 to CrateTopBarLayoutDecision(showSubtitle = true, ticketMode = TopBarTicketMode.NONE),
            846 to CrateTopBarLayoutDecision(showSubtitle = true, ticketMode = TopBarTicketMode.NONE),
            1000 to CrateTopBarLayoutDecision(showSubtitle = true, ticketMode = TopBarTicketMode.NONE),
            1280 to CrateTopBarLayoutDecision(showSubtitle = true, ticketMode = TopBarTicketMode.NONE),
        )
        for ((w, exp) in expectedNoHistory) {
            assertEquals("no-history @ ${w}dp", exp, decideForBar(w, fontScale = 1.0f, hasHistory = false))
        }
    }
}
