package dev.anilbeesetti.nextplayer.feature.videopicker.screens.mediapicker

import kotlin.math.roundToInt
import org.junit.Assert.assertEquals
import org.junit.Test

class CrateHomeTopBarTest {

    private fun decideForBar(
        barWidthDp: Int,
        fontScale: Float,
        hasHistory: Boolean,
        sc: Float = 1.0f,
    ): CrateTopBarLayoutDecision {
        val padStart = 16f * sc + 8f
        val padEnd = 6f * sc + 8f
        val avail = (barWidthDp - (padStart + padEnd)).roundToInt()
        val titleRightPad = if (barWidthDp <= 380) 8f else 12f
        val titleW = ((68f + titleRightPad) * sc * fontScale).roundToInt()
        val subtitleW = ((165f + titleRightPad) * sc * fontScale).roundToInt()
        val keysNormalW = (95f * sc).roundToInt() // 2*(1.5 divider + 46 key)
        val keysTightW = (83f * sc).roundToInt() // 2*(1.5 divider + 40 key)
        return resolveCrateTopBarLayout(
            barWidthDp = barWidthDp,
            availableWidthPx = avail,
            titleWidthPx = titleW,
            subtitleWidthPx = subtitleW,
            hasHistory = hasHistory,
            measureTicketWidthPx = (134f * sc).roundToInt(),
            discTimeMinWidthPx = (96f * sc).roundToInt(),
            keysNormalWidthPx = keysNormalW,
            keysTightWidthPx = keysTightW,
        )
    }

    @Test
    fun prototypeTopBarStatesMatchAtAllTargetWidthsAndFontScales() {
        val expected1x = mapOf(
            360 to CrateTopBarLayoutDecision(showSubtitle = false, ticketMode = TopBarTicketMode.FULL, isTight = true),
            420 to CrateTopBarLayoutDecision(showSubtitle = false, ticketMode = TopBarTicketMode.FULL, isTight = false),
            540 to CrateTopBarLayoutDecision(showSubtitle = false, ticketMode = TopBarTicketMode.FULL, isTight = false),
            633 to CrateTopBarLayoutDecision(showSubtitle = false, ticketMode = TopBarTicketMode.FULL, isTight = false),
            740 to CrateTopBarLayoutDecision(showSubtitle = true, ticketMode = TopBarTicketMode.FULL, isTight = false),
            846 to CrateTopBarLayoutDecision(showSubtitle = true, ticketMode = TopBarTicketMode.FULL, isTight = false),
            1280 to CrateTopBarLayoutDecision(showSubtitle = true, ticketMode = TopBarTicketMode.FULL, isTight = false),
        )
        for ((w, exp) in expected1x) {
            val sc = if (w >= 1280) 1.565f else if (w >= 740) 1.3f else 1.0f
            assertEquals("1.0x @ ${w}dp (sc=$sc)", exp, decideForBar(w, fontScale = 1.0f, hasHistory = true, sc = sc))
        }

        val expected13x = mapOf(
            360 to CrateTopBarLayoutDecision(showSubtitle = false, ticketMode = TopBarTicketMode.DISC_TIME, isTight = true),
            420 to CrateTopBarLayoutDecision(showSubtitle = false, ticketMode = TopBarTicketMode.FULL, isTight = false),
            540 to CrateTopBarLayoutDecision(showSubtitle = false, ticketMode = TopBarTicketMode.FULL, isTight = false),
            633 to CrateTopBarLayoutDecision(showSubtitle = false, ticketMode = TopBarTicketMode.FULL, isTight = false),
            740 to CrateTopBarLayoutDecision(showSubtitle = true, ticketMode = TopBarTicketMode.FULL, isTight = false),
            846 to CrateTopBarLayoutDecision(showSubtitle = true, ticketMode = TopBarTicketMode.FULL, isTight = false),
            1280 to CrateTopBarLayoutDecision(showSubtitle = true, ticketMode = TopBarTicketMode.FULL, isTight = false),
        )
        for ((w, exp) in expected13x) {
            val sc = if (w >= 1280) 1.565f else if (w >= 740) 1.3f else 1.0f
            assertEquals("1.3x @ ${w}dp (sc=$sc)", exp, decideForBar(w, fontScale = 1.3f, hasHistory = true, sc = sc))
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
            val sc = if (w >= 1280) 1.565f else if (w >= 740) 1.3f else 1.0f
            assertEquals("no-history @ ${w}dp (sc=$sc)", exp, decideForBar(w, fontScale = 1.0f, hasHistory = false, sc = sc))
        }
    }

    @Test
    fun insideFolderKeepsPathSubtitleAndHidesTicketAtAllWidths() {
        val widths = listOf(360, 420, 540, 633, 740, 846, 1280)
        for (w in widths) {
            val sc = if (w >= 1280) 1.565f else if (w >= 740) 1.3f else 1.0f
            val decision = resolveCrateTopBarLayout(
                barWidthDp = w,
                availableWidthPx = w,
                titleWidthPx = 120,
                subtitleWidthPx = 220,
                hasHistory = true,
                measureTicketWidthPx = (134f * sc).roundToInt(),
                discTimeMinWidthPx = (96f * sc).roundToInt(),
                keysNormalWidthPx = (95f * sc).roundToInt(),
                keysTightWidthPx = (83f * sc).roundToInt(),
                insideFolder = true,
            )
            assertEquals(
                "inside-folder @ ${w}dp",
                CrateTopBarLayoutDecision(
                    showSubtitle = true,
                    ticketMode = TopBarTicketMode.NONE,
                    isTight = w <= 380,
                ),
                decision,
            )
        }
    }
}
