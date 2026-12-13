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
        val avail = barWidthDp - 38 // padStart(24) + padEnd(14) at SC=1
        val titleRightPad = if (barWidthDp <= 380) 8f else 12f
        val titleW = ((68f + titleRightPad) * fontScale).roundToInt()
        val subtitleW = ((165f + titleRightPad) * fontScale).roundToInt()
        return resolveCrateTopBarLayout(
            barWidthDp = barWidthDp,
            availableWidthPx = avail,
            titleWidthPx = titleW,
            subtitleWidthPx = subtitleW,
            hasHistory = hasHistory,
            measureTicketWidthPx = 134,
            discTimeMinWidthPx = 96,
            keysNormalWidthPx = 180,
            keysTightWidthPx = 155,
        )
    }

    @Test
    fun prototypeTopBarStatesMatchAtAllTargetWidthsAndFontScales() {
        val expected1x = mapOf(
            360 to CrateTopBarLayoutDecision(showSubtitle = false, ticketMode = TopBarTicketMode.DISC_TIME, isTight = true),
            420 to CrateTopBarLayoutDecision(showSubtitle = false, ticketMode = TopBarTicketMode.DISC_TIME, isTight = false),
            540 to CrateTopBarLayoutDecision(showSubtitle = false, ticketMode = TopBarTicketMode.FULL, isTight = false),
            633 to CrateTopBarLayoutDecision(showSubtitle = false, ticketMode = TopBarTicketMode.FULL, isTight = false),
            740 to CrateTopBarLayoutDecision(showSubtitle = true, ticketMode = TopBarTicketMode.FULL, isTight = false),
            846 to CrateTopBarLayoutDecision(showSubtitle = true, ticketMode = TopBarTicketMode.FULL, isTight = false),
            1280 to CrateTopBarLayoutDecision(showSubtitle = true, ticketMode = TopBarTicketMode.FULL, isTight = false),
        )
        for ((w, exp) in expected1x) {
            assertEquals("1.0x @ ${w}dp", exp, decideForBar(w, fontScale = 1.0f, hasHistory = true))
        }

        val expected13x = mapOf(
            360 to CrateTopBarLayoutDecision(showSubtitle = false, ticketMode = TopBarTicketMode.DISC_TIME, isTight = true),
            420 to CrateTopBarLayoutDecision(showSubtitle = false, ticketMode = TopBarTicketMode.DISC_TIME, isTight = false),
            540 to CrateTopBarLayoutDecision(showSubtitle = false, ticketMode = TopBarTicketMode.FULL, isTight = false),
            633 to CrateTopBarLayoutDecision(showSubtitle = false, ticketMode = TopBarTicketMode.FULL, isTight = false),
            740 to CrateTopBarLayoutDecision(showSubtitle = true, ticketMode = TopBarTicketMode.FULL, isTight = false),
            846 to CrateTopBarLayoutDecision(showSubtitle = true, ticketMode = TopBarTicketMode.FULL, isTight = false),
            1280 to CrateTopBarLayoutDecision(showSubtitle = true, ticketMode = TopBarTicketMode.FULL, isTight = false),
        )
        for ((w, exp) in expected13x) {
            assertEquals("1.3x @ ${w}dp", exp, decideForBar(w, fontScale = 1.3f, hasHistory = true))
        }

        val expectedNoHistory = mapOf(
            360 to CrateTopBarLayoutDecision(showSubtitle = false, ticketMode = TopBarTicketMode.NONE, isTight = true),
            420 to CrateTopBarLayoutDecision(showSubtitle = false, ticketMode = TopBarTicketMode.NONE, isTight = false),
            540 to CrateTopBarLayoutDecision(showSubtitle = false, ticketMode = TopBarTicketMode.NONE, isTight = false),
            633 to CrateTopBarLayoutDecision(showSubtitle = false, ticketMode = TopBarTicketMode.NONE, isTight = false),
            740 to CrateTopBarLayoutDecision(showSubtitle = true, ticketMode = TopBarTicketMode.NONE, isTight = false),
            846 to CrateTopBarLayoutDecision(showSubtitle = true, ticketMode = TopBarTicketMode.NONE, isTight = false),
            1280 to CrateTopBarLayoutDecision(showSubtitle = true, ticketMode = TopBarTicketMode.NONE, isTight = false),
        )
        for ((w, exp) in expectedNoHistory) {
            assertEquals("no-history @ ${w}dp", exp, decideForBar(w, fontScale = 1.0f, hasHistory = false))
        }
    }
}
