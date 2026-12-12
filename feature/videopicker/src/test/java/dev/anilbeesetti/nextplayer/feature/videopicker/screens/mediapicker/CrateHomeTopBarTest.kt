package dev.anilbeesetti.nextplayer.feature.videopicker.screens.mediapicker

import kotlin.math.roundToInt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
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
        return resolveCrateTopBarLayout(
            availableWidthPx = avail,
            titleWidthPx = titleW,
            subtitleWidthPx = subtitleW,
            hasHistory = hasHistory,
            ticketChromeWidthPx = 76,
            minTicketTitleWidthPx = 120,
            roundTicketWidthPx = 42,
            keysWidthPx = keysW,
            gapPx = gap,
            minBarWidthForTicketPx = 324, // 360dp - 36dp horizontal padding
        )
    }

    private fun layoutRank(decision: CrateTopBarLayoutDecision): Int {
        val modeRank = when (decision.ticketMode) {
            TopBarTicketMode.NONE -> 0
            TopBarTicketMode.ROUND_ICON -> 1
            TopBarTicketMode.COMPACT -> 2
            TopBarTicketMode.FULL -> 3
        }
        return modeRank * 2 + if (decision.showSubtitle) 1 else 0
    }

    @Test
    fun layoutPrioritizesSongTitleAndNeverGoesBackwards() {
        val expected1x = mapOf(
            320 to CrateTopBarLayoutDecision(showSubtitle = false, ticketMode = TopBarTicketMode.ROUND_ICON),
            360 to CrateTopBarLayoutDecision(showSubtitle = false, ticketMode = TopBarTicketMode.FULL),
            420 to CrateTopBarLayoutDecision(showSubtitle = false, ticketMode = TopBarTicketMode.FULL),
            540 to CrateTopBarLayoutDecision(showSubtitle = false, ticketMode = TopBarTicketMode.FULL),
            633 to CrateTopBarLayoutDecision(showSubtitle = true, ticketMode = TopBarTicketMode.FULL),
            740 to CrateTopBarLayoutDecision(showSubtitle = true, ticketMode = TopBarTicketMode.FULL),
            846 to CrateTopBarLayoutDecision(showSubtitle = true, ticketMode = TopBarTicketMode.FULL),
            1280 to CrateTopBarLayoutDecision(showSubtitle = true, ticketMode = TopBarTicketMode.FULL),
        )
        for ((w, exp) in expected1x) {
            assertEquals("1.0x @ ${w}dp", exp, decideForBar(w, fontScale = 1.0f, hasHistory = true))
        }

        val expected13x = mapOf(
            320 to CrateTopBarLayoutDecision(showSubtitle = false, ticketMode = TopBarTicketMode.ROUND_ICON),
            360 to CrateTopBarLayoutDecision(showSubtitle = false, ticketMode = TopBarTicketMode.FULL),
            420 to CrateTopBarLayoutDecision(showSubtitle = false, ticketMode = TopBarTicketMode.FULL),
            540 to CrateTopBarLayoutDecision(showSubtitle = false, ticketMode = TopBarTicketMode.FULL),
            633 to CrateTopBarLayoutDecision(showSubtitle = false, ticketMode = TopBarTicketMode.FULL),
            740 to CrateTopBarLayoutDecision(showSubtitle = true, ticketMode = TopBarTicketMode.FULL),
            846 to CrateTopBarLayoutDecision(showSubtitle = true, ticketMode = TopBarTicketMode.FULL),
            1280 to CrateTopBarLayoutDecision(showSubtitle = true, ticketMode = TopBarTicketMode.FULL),
        )
        for ((w, exp) in expected13x) {
            assertEquals("1.3x @ ${w}dp", exp, decideForBar(w, fontScale = 1.3f, hasHistory = true))
        }

        val expectedNoHistory = mapOf(
            360 to CrateTopBarLayoutDecision(showSubtitle = false, ticketMode = TopBarTicketMode.NONE),
            420 to CrateTopBarLayoutDecision(showSubtitle = true, ticketMode = TopBarTicketMode.NONE),
            540 to CrateTopBarLayoutDecision(showSubtitle = true, ticketMode = TopBarTicketMode.NONE),
            633 to CrateTopBarLayoutDecision(showSubtitle = true, ticketMode = TopBarTicketMode.NONE),
            740 to CrateTopBarLayoutDecision(showSubtitle = true, ticketMode = TopBarTicketMode.NONE),
            846 to CrateTopBarLayoutDecision(showSubtitle = true, ticketMode = TopBarTicketMode.NONE),
            1280 to CrateTopBarLayoutDecision(showSubtitle = true, ticketMode = TopBarTicketMode.NONE),
        )
        for ((w, exp) in expectedNoHistory) {
            assertEquals("no-history @ ${w}dp", exp, decideForBar(w, fontScale = 1.0f, hasHistory = false))
        }

        // Monotonicity: layout must never go backwards as width grows
        for (fontScale in listOf(1.0f, 1.3f)) {
            var prevRank = -1
            for (w in 280..1280) {
                val decision = decideForBar(w, fontScale = fontScale, hasHistory = true)
                val rank = layoutRank(decision)
                assertTrue(
                    "Layout went backwards at ${w}dp (fontScale=$fontScale): prev=$prevRank, now=$rank ($decision)",
                    rank >= prevRank,
                )
                prevRank = rank
            }
        }
    }
}
