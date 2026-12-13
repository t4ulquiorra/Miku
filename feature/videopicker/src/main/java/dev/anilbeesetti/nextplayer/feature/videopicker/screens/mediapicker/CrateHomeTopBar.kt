package dev.anilbeesetti.nextplayer.feature.videopicker.screens.mediapicker

import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.BlurMaskFilter
import android.graphics.Canvas as AndroidCanvas
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint as AndroidPaint
import android.graphics.Path as AndroidPath
import android.graphics.RectF
import android.graphics.Shader
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import dev.anilbeesetti.nextplayer.core.common.Utils
import dev.anilbeesetti.nextplayer.core.model.Sort
import dev.anilbeesetti.nextplayer.core.model.Video
import dev.anilbeesetti.nextplayer.core.ui.components.crateTopBarHeightDp
import dev.anilbeesetti.nextplayer.core.ui.components.tvFocusRing
import dev.anilbeesetti.nextplayer.core.ui.theme.BricolageGrotesque
import dev.anilbeesetti.nextplayer.core.ui.theme.JetBrainsMono
import dev.anilbeesetti.nextplayer.core.ui.theme.LocalAppAccent
import dev.anilbeesetti.nextplayer.core.ui.theme.PrototypeBg
import dev.anilbeesetti.nextplayer.core.ui.theme.PrototypeInk
import dev.anilbeesetti.nextplayer.core.ui.theme.PrototypeInkMuted
import dev.anilbeesetti.nextplayer.core.ui.theme.PrototypeInkPaper
import dev.anilbeesetti.nextplayer.core.ui.theme.PrototypeStamp

private val TicketPaper = Color(0xFFD9CBA6)
private val StripSubtitleInk = Color(0xFF5A4E32)
private val StripDividerColor = Color(0x611A150C)
private val StripKeyPressBg = Color(0x141A150C)
private val StripSortLabelInk = Color(0xFF4A3E26)
private val StripSortValueInk = Color(0xFF8A2A0C)
private val StripSortBorderColor = Color(0x521A150C)
private val SegInactiveTop = Color(0xFF221E15)
private val SegInactiveBottom = Color(0xFF1B1812)
private val KeyBorder = Color(0xFF2E2819)
private val KeyShadow = Color(0xFF070605)
private val SegSelectedBorder = Color(0xFFEADFC0)
private val SegSelectedShadow = Color(0xFF8D7F58)
private val SegInactiveStroke = Color(0xFF8F8671)

enum class TopBarTicketMode {
    NONE,
    FULL,
    DISC_TIME,
}

data class CrateTopBarLayoutDecision(
    val showSubtitle: Boolean,
    val ticketMode: TopBarTicketMode,
    val isTight: Boolean = false,
)

/**
 * Pure width-fitting decision for [CrateHomeTopBar], ported from `views3.html` `fitTop()`
 * and `@container (max-width: 700px / 380px)`.
 */
fun resolveCrateTopBarLayout(
    barWidthDp: Int,
    availableWidthPx: Int,
    titleWidthPx: Int,
    subtitleWidthPx: Int,
    hasHistory: Boolean,
    measureTicketWidthPx: Int,
    discTimeMinWidthPx: Int,
    keysNormalWidthPx: Int,
    keysTightWidthPx: Int,
    insideFolder: Boolean = false,
): CrateTopBarLayoutDecision {
    val narrow380 = barWidthDp <= 380
    if (insideFolder) {
        return CrateTopBarLayoutDecision(
            showSubtitle = subtitleWidthPx > 0,
            ticketMode = TopBarTicketMode.NONE,
            isTight = narrow380,
        )
    }

    val allowSub = subtitleWidthPx > 0 && barWidthDp > 700

    if (!hasHistory) {
        val leftWithSub = if (allowSub) maxOf(titleWidthPx, subtitleWidthPx) else titleWidthPx
        val fitsNormal = leftWithSub + keysNormalWidthPx <= availableWidthPx
        return CrateTopBarLayoutDecision(
            showSubtitle = allowSub && (fitsNormal || leftWithSub + keysTightWidthPx <= availableWidthPx),
            ticketMode = TopBarTicketMode.NONE,
            isTight = narrow380 || !fitsNormal,
        )
    }

    if (allowSub) {
        val leftWithSub = maxOf(titleWidthPx, subtitleWidthPx)
        if (leftWithSub + measureTicketWidthPx + keysNormalWidthPx <= availableWidthPx) {
            return CrateTopBarLayoutDecision(
                showSubtitle = true,
                ticketMode = TopBarTicketMode.FULL,
                isTight = narrow380,
            )
        }
    }

    if (titleWidthPx + measureTicketWidthPx + keysNormalWidthPx <= availableWidthPx) {
        return CrateTopBarLayoutDecision(
            showSubtitle = false,
            ticketMode = TopBarTicketMode.FULL,
            isTight = narrow380,
        )
    }

    val tight = narrow380 || (titleWidthPx + discTimeMinWidthPx + keysNormalWidthPx > availableWidthPx)
    return CrateTopBarLayoutDecision(
        showSubtitle = false,
        ticketMode = TopBarTicketMode.DISC_TIME,
        isTight = tight,
    )
}

@Composable
fun CrateHomeTopBar(
    folderCount: Int?,
    recentlyPlayedVideo: Video?,
    onResumeClick: () -> Unit,
    onSearchClick: () -> Unit,
    onQuickSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
    sortBy: Sort.By = Sort.By.TITLE,
    sortOrder: Sort.Order = Sort.Order.ASCENDING,
    folderName: String? = null,
    folderPath: String? = null,
    insideCountSummary: String? = null,
    insideDurationSummary: String? = null,
    backContentDescription: String = "Navigate up",
    onBackClick: (() -> Unit)? = null,
) {
    val config = LocalConfiguration.current
    val winW = config.screenWidthDp
    val winH = config.screenHeightDp
    val compact = winH < 520
    val sc = if (compact) {
        1f
    } else {
        (1f + (minOf(winW, winH) - 412f) / 412f * 0.6f).coerceIn(1f, 1.9f)
    }
    val xtra = (22f * (if (compact) 0.8f else sc)).roundToInt()
    val barHeight = crateTopBarHeightDp(winW, winH)
    val density = LocalDensity.current
    val isInside = folderName != null

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(
                WindowInsets.statusBars
                    .union(WindowInsets.displayCutout)
                    .only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
            ),
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(barHeight)
                .drawWithCache {
                    val wPx = size.width.toInt().coerceAtLeast(1)
                    val hPx = size.height.toInt().coerceAtLeast(1)
                    val bmp = PaperStripCache.renderStrip(wPx, hPx, sc, density.density)
                    onDrawBehind {
                        drawImage(bmp)
                    }
                },
        ) {
            val barWidthDp = maxWidth.value.roundToInt()
            val isNarrow380 = barWidthDp <= 380
            val basePadStart = (if (compact) 14f else 16f * sc) + 8f
            val padStart = (if (isInside) maxOf(0f, basePadStart - 12f * sc) else basePadStart).dp
            val padEnd = (if (compact) 4f else 6f * sc).dp + 8.dp
            val scallopPad = if (compact) 6.dp else (9f * sc).dp
            val hasSubtitle = if (isInside) !folderPath.isNullOrEmpty() else (!compact && folderCount != null)
            val measureTicketWidthPx = with(density) { (134f * sc).dp.roundToPx() }
            val discTimeMinWidthPx = with(density) { (96f * sc).dp.roundToPx() }

            Column(modifier = Modifier.fillMaxSize()) {
                SubcomposeLayout(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(start = padStart, end = padEnd),
                ) { constraints ->
                    val availW = constraints.maxWidth
                    val rowH = constraints.maxHeight
                    val loose = Constraints(maxHeight = rowH)

                    val backPlaceable = if (isInside && onBackClick != null) {
                        subcompose("back") {
                            HeaderKeyButton(
                                compact = compact,
                                isTight = isNarrow380,
                                scale = sc,
                                contentDescription = backContentDescription,
                                onClick = onBackClick,
                            ) { iconSize ->
                                BackLineIcon(size = iconSize, scale = sc)
                            }
                        }.single().measure(loose)
                    } else {
                        null
                    }
                    val backW = backPlaceable?.width ?: 0

                    val keysNormalWidthPx = subcompose("keys_normal_measure") {
                        TopBarKeysRow(
                            compact = compact,
                            isTight = false,
                            scale = sc,
                            onSearchClick = onSearchClick,
                            onQuickSettingsClick = onQuickSettingsClick,
                        )
                    }.single().measure(loose).width

                    val keysTightWidthPx = subcompose("keys_tight_measure") {
                        TopBarKeysRow(
                            compact = compact,
                            isTight = true,
                            scale = sc,
                            onSearchClick = onSearchClick,
                            onQuickSettingsClick = onQuickSettingsClick,
                        )
                    }.single().measure(loose).width

                    val titleRightPad = (if (isNarrow380) 8f else 12f) * sc
                    val titleMaxW = if (isInside) {
                        (availW - backW - (if (isNarrow380) keysTightWidthPx else keysNormalWidthPx))
                            .coerceAtLeast(0)
                    } else {
                        Constraints.Infinity
                    }
                    val titleConstraints = Constraints(maxWidth = titleMaxW, maxHeight = rowH)

                    val titlePlaceable = subcompose("title") {
                        if (isInside) {
                            Text(
                                text = folderName.orEmpty(),
                                fontFamily = BricolageGrotesque,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = ((if (compact) 19f else 24f) * sc).sp,
                                lineHeight = ((if (compact) 19f else 24f) * sc).sp,
                                letterSpacing = (-0.6f * sc).sp,
                                color = PrototypeInkPaper,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(
                                    end = titleRightPad.dp,
                                    bottom = (2f * sc).dp,
                                ),
                            )
                        } else {
                            Row(
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy((3f * sc).dp),
                                modifier = Modifier.padding(end = titleRightPad.dp),
                            ) {
                                Text(
                                    text = "Miku",
                                    fontFamily = BricolageGrotesque,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = ((if (compact) 19f else 24f) * sc).sp,
                                    lineHeight = ((if (compact) 19f else 24f) * sc).sp,
                                    letterSpacing = (-0.6f * sc).sp,
                                    color = PrototypeInkPaper,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                                Box(
                                    modifier = Modifier
                                        .padding(top = (4f * sc).dp)
                                        .size((7f * sc).dp)
                                        .clip(CircleShape)
                                        .background(PrototypeStamp),
                                )
                            }
                        }
                    }.single().measure(titleConstraints)

                    val subtitlePlaceable = if (hasSubtitle) {
                        val subText = if (isInside) {
                            folderPath.orEmpty()
                        } else {
                            "LIBRARY · $folderCount ${if (folderCount == 1) "FOLDER" else "FOLDERS"}"
                        }
                        subcompose("subtitle") {
                            Text(
                                text = subText,
                                fontFamily = JetBrainsMono,
                                fontSize = ((if (compact) 8f else 9.5f) * sc).sp,
                                letterSpacing = 0.2.em,
                                color = StripSubtitleInk,
                                maxLines = 1,
                                overflow = if (isInside) TextOverflow.Ellipsis else TextOverflow.Clip,
                                softWrap = false,
                                modifier = Modifier.padding(
                                    top = ((if (compact) 3f else 5f) * sc).dp,
                                    end = titleRightPad.dp,
                                ),
                            )
                        }.single().measure(titleConstraints)
                    } else {
                        null
                    }

                    val decision = resolveCrateTopBarLayout(
                        barWidthDp = barWidthDp,
                        availableWidthPx = (availW - backW).coerceAtLeast(0),
                        titleWidthPx = titlePlaceable.width,
                        subtitleWidthPx = subtitlePlaceable?.width ?: 0,
                        hasHistory = !isInside && recentlyPlayedVideo != null,
                        measureTicketWidthPx = measureTicketWidthPx,
                        discTimeMinWidthPx = discTimeMinWidthPx,
                        keysNormalWidthPx = keysNormalWidthPx,
                        keysTightWidthPx = keysTightWidthPx,
                        insideFolder = isInside,
                    )

                    val keysPlaceable = subcompose("keys_final") {
                        TopBarKeysRow(
                            compact = compact,
                            isTight = decision.isTight,
                            scale = sc,
                            onSearchClick = onSearchClick,
                            onQuickSettingsClick = onQuickSettingsClick,
                        )
                    }.single().measure(loose)

                    val leftBlockW = if (decision.showSubtitle && subtitlePlaceable != null) {
                        maxOf(titlePlaceable.width, subtitlePlaceable.width)
                    } else {
                        titlePlaceable.width
                    }
                    val ticketAvailWidthPx = (availW - backW - leftBlockW - keysPlaceable.width).coerceAtLeast(0)

                    val chosenTicket = when (decision.ticketMode) {
                        TopBarTicketMode.FULL, TopBarTicketMode.DISC_TIME -> if (!isInside && recentlyPlayedVideo != null) {
                            subcompose("ticket_final") {
                                FlatResumeTicket(
                                    video = recentlyPlayedVideo,
                                    compact = compact,
                                    isNarrow380 = isNarrow380,
                                    scale = sc,
                                    discTimeOnly = decision.ticketMode == TopBarTicketMode.DISC_TIME,
                                    onClick = onResumeClick,
                                )
                            }.single().measure(
                                Constraints(
                                    minWidth = ticketAvailWidthPx,
                                    maxWidth = ticketAvailWidthPx,
                                    maxHeight = rowH,
                                ),
                            )
                        } else {
                            null
                        }
                        TopBarTicketMode.NONE -> null
                    }

                    layout(availW, rowH) {
                        if (backPlaceable != null) {
                            val backY = ((rowH - backPlaceable.height) / 2).coerceAtLeast(0)
                            backPlaceable.placeRelative(0, backY)
                        }

                        val leftBlockH = titlePlaceable.height +
                            if (decision.showSubtitle && subtitlePlaceable != null) subtitlePlaceable.height else 0
                        val leftTop = ((rowH - leftBlockH) / 2).coerceAtLeast(0)
                        titlePlaceable.placeRelative(backW, leftTop)
                        if (decision.showSubtitle && subtitlePlaceable != null) {
                            subtitlePlaceable.placeRelative(backW, leftTop + titlePlaceable.height)
                        }

                        val keysX = (availW - keysPlaceable.width).coerceAtLeast(0)
                        val keysY = ((rowH - keysPlaceable.height) / 2).coerceAtLeast(0)
                        keysPlaceable.placeRelative(keysX, keysY)

                        if (chosenTicket != null) {
                            val ticketY = ((rowH - chosenTicket.height) / 2).coerceAtLeast(0)
                            chosenTicket.placeRelative(backW + leftBlockW, ticketY)
                        }
                    }
                }

                if (xtra >= 14) {
                    SortInBarRow(
                        sortBy = sortBy,
                        sortOrder = sortOrder,
                        scale = sc,
                        insideCountSummary = if (isInside) insideCountSummary else null,
                        insideDurationSummary = if (isInside) insideDurationSummary else null,
                        onClick = onQuickSettingsClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                start = (14f * sc).dp,
                                end = (14f * sc).dp,
                                bottom = scallopPad,
                            )
                            .height(xtra.dp),
                    )
                } else {
                    Spacer(modifier = Modifier.height(scallopPad))
                }
            }
        }
    }
}

@Composable
private fun TopBarKeysRow(
    compact: Boolean,
    isTight: Boolean,
    scale: Float,
    onSearchClick: () -> Unit,
    onQuickSettingsClick: () -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        DashedVerticalDivider(compact = compact, scale = scale)
        HeaderKeyButton(
            compact = compact,
            isTight = isTight,
            scale = scale,
            contentDescription = "Search",
            onClick = onSearchClick,
        ) { iconSize ->
            SearchLineIcon(size = iconSize, scale = scale)
        }
        DashedVerticalDivider(compact = compact, scale = scale)
        HeaderKeyButton(
            compact = compact,
            isTight = isTight,
            scale = scale,
            contentDescription = "Quick settings",
            onClick = onQuickSettingsClick,
        ) { iconSize ->
            QuickSettingsLineIcon(size = iconSize, scale = scale)
        }
    }
}

@Composable
private fun DashedVerticalDivider(compact: Boolean, scale: Float) {
    val h = ((if (compact) 30f else 42f) * scale).dp
    val w = (1.5f * scale).dp
    Canvas(
        modifier = Modifier
            .width(w)
            .height(h),
    ) {
        val dash = (3f * scale).dp.toPx()
        drawLine(
            color = StripDividerColor,
            start = Offset(size.width / 2f, 0f),
            end = Offset(size.width / 2f, size.height),
            strokeWidth = size.width,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, dash), 0f),
        )
    }
}

@Composable
private fun StampedPlayDisc(compact: Boolean, scale: Float) {
    val discSize = ((if (compact) 24f else 30f) * scale).dp
    val triSize = ((if (compact) 12f else 15f) * scale).dp
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(discSize)
            .graphicsLayer { rotationZ = -5f }
            .drawBehind {
                val r = (5f * scale).dp.toPx()
                val sw = (2f * scale).dp.toPx()
                drawRoundRect(
                    color = PrototypeStamp,
                    topLeft = Offset(sw / 2f, sw / 2f),
                    size = Size(size.width - sw, size.height - sw),
                    cornerRadius = CornerRadius(r, r),
                    style = Stroke(width = sw),
                )
                val inset = (2f * scale).dp.toPx() + sw / 2f
                val innerR = (2f * scale).dp.toPx()
                val dash = (2.5f * scale).dp.toPx()
                drawRoundRect(
                    color = PrototypeStamp.copy(alpha = 0.60f),
                    topLeft = Offset(inset, inset),
                    size = Size(size.width - inset * 2f, size.height - inset * 2f),
                    cornerRadius = CornerRadius(innerR, innerR),
                    style = Stroke(
                        width = (1f * scale).dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, dash), 0f),
                    ),
                )
            },
    ) {
        Canvas(
            modifier = Modifier
                .padding(start = (1f * scale).dp)
                .size(triSize),
        ) {
            val tri = Path().apply {
                moveTo(size.width * 0.22f, size.height * 0.14f)
                lineTo(size.width * 0.88f, size.height * 0.50f)
                lineTo(size.width * 0.22f, size.height * 0.86f)
                close()
            }
            drawPath(tri, PrototypeStamp)
        }
    }
}

@Composable
private fun RulerProgressBar(progress: Float, scale: Float) {
    val clamped = progress.coerceIn(0f, 1f)
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height((8f * scale).dp),
    ) {
        val w = size.width
        val h = size.height
        val tickW = (1f * scale).dp.toPx()
        val step = (4f * scale).dp.toPx()
        val tickH = (4f * scale).dp.toPx()
        val lineH = (1f * scale).dp.toPx()
        val playedW = w * clamped
        val bgTickColor = PrototypeInkPaper.copy(alpha = 0.45f)
        val bgLineColor = PrototypeInkPaper.copy(alpha = 0.50f)

        drawRect(
            color = bgLineColor,
            topLeft = Offset(0f, h - lineH),
            size = Size(w, lineH),
        )

        var x = 0f
        while (x < w) {
            val isPlayed = x <= playedW
            drawRect(
                color = if (isPlayed) PrototypeStamp else bgTickColor,
                topLeft = Offset(x, h - tickH),
                size = Size(tickW, tickH),
            )
            x += step
        }

        if (playedW > 0f) {
            drawRect(
                color = PrototypeStamp,
                topLeft = Offset(0f, h - lineH),
                size = Size(playedW, lineH),
            )
            val headW = (2f * scale).dp.toPx()
            drawRect(
                color = PrototypeStamp,
                topLeft = Offset((playedW - headW).coerceAtLeast(0f), 0f),
                size = Size(headW, h),
            )
        }
    }
}

@Composable
private fun FlatResumeTicket(
    video: Video,
    compact: Boolean,
    isNarrow380: Boolean,
    scale: Float,
    discTimeOnly: Boolean,
    onClick: () -> Unit,
) {
    val rowH = maxOf(48f, (if (compact) 36f else 46f) * scale).dp
    val pos = video.playbackPosition
    val dur = video.duration
    val progress = if (pos != null && pos > 0L && dur > 0L) {
        (pos.toFloat() / dur.toFloat()).coerceIn(0f, 1f)
    } else {
        null
    }
    val timeText = if (pos != null && pos > 0L) Utils.formatDurationMillis(pos) else "0:00"
    val resumeLabel = if (pos != null && pos > 0L) "RESUME · $timeText" else "RESUME"

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .height(rowH)
            .semantics { contentDescription = "Resume" }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
    ) {
        DashedVerticalDivider(compact = compact, scale = scale)
        if (discTimeOnly) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy((10f * scale).dp, Alignment.CenterHorizontally),
                modifier = Modifier
                    .weight(1f)
                    .padding(
                        start = ((if (isNarrow380) 8f else 10f) * scale).dp,
                        end = (4f * scale).dp,
                    ),
            ) {
                StampedPlayDisc(compact = compact, scale = scale)
                Text(
                    text = timeText,
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.Bold,
                    fontSize = (13f * scale).sp,
                    letterSpacing = 0.04.em,
                    color = PrototypeInkPaper,
                    maxLines = 1,
                    softWrap = false,
                )
            }
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy((10f * scale).dp),
                modifier = Modifier
                    .weight(1f)
                    .padding(
                        start = ((if (isNarrow380) 8f else 12f) * scale).dp,
                        end = (8f * scale).dp,
                    ),
            ) {
                StampedPlayDisc(compact = compact, scale = scale)
                Column(
                    verticalArrangement = Arrangement.spacedBy((2f * scale).dp),
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = (8f * scale).dp),
                ) {
                    Text(
                        text = resumeLabel,
                        fontFamily = JetBrainsMono,
                        fontSize = (8.5f * scale).sp,
                        letterSpacing = 0.18.em,
                        color = PrototypeInkPaper.copy(alpha = 0.68f),
                        maxLines = 1,
                        softWrap = false,
                    )
                    Text(
                        text = video.displayName,
                        fontFamily = BricolageGrotesque,
                        fontWeight = FontWeight.Bold,
                        fontSize = ((if (compact) 11f else 12.5f) * scale).sp,
                        color = PrototypeInkPaper,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (progress != null) {
                        RulerProgressBar(progress = progress, scale = scale)
                    }
                }
            }
        }
    }
}

@Composable
private fun SortInBarRow(
    sortBy: Sort.By,
    sortOrder: Sort.Order,
    scale: Float,
    insideCountSummary: String?,
    insideDurationSummary: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val sortName = when (sortBy) {
        Sort.By.TITLE -> "TITLE"
        Sort.By.LENGTH -> "DURATION"
        Sort.By.DATE -> "DATE"
        Sort.By.SIZE -> "SIZE"
        Sort.By.PATH -> "LOCATION"
    }
    val dirLabel = when (sortBy) {
        Sort.By.TITLE, Sort.By.PATH -> if (sortOrder == Sort.Order.ASCENDING) "A–Z" else "Z–A"
        Sort.By.LENGTH -> if (sortOrder == Sort.Order.ASCENDING) "SHORT → LONG" else "LONG → SHORT"
        Sort.By.DATE -> if (sortOrder == Sort.Order.ASCENDING) "OLD → NEW" else "NEW → OLD"
        Sort.By.SIZE -> if (sortOrder == Sort.Order.ASCENDING) "SMALL → LARGE" else "LARGE → SMALL"
    }

    val rowModifier = modifier
        .drawBehind {
            val dot = (1.5f * scale).dp.toPx()
            val gap = (2.5f * scale).dp.toPx()
            val sw = (1.5f * scale).dp.toPx()
            drawLine(
                color = StripSortBorderColor,
                start = Offset(0f, sw / 2f),
                end = Offset(size.width, sw / 2f),
                strokeWidth = sw,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(dot, gap), 0f),
            )
        }
        .tvFocusRing(shape = RoundedCornerShape((4f * scale).dp))
        .semantics { contentDescription = "Sort: $sortName $dirLabel" }
        .clickable(onClick = onClick)

    if (insideCountSummary == null) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = rowModifier,
        ) {
            Text(
                text = "SORT",
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.SemiBold,
                fontSize = (9.5f * scale).sp,
                letterSpacing = 0.16.em,
                color = StripSortLabelInk,
                maxLines = 1,
                softWrap = false,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy((5f * scale).dp),
            ) {
                Text(
                    text = sortName,
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = (10f * scale).sp,
                    letterSpacing = 0.14.em,
                    color = StripSortValueInk,
                    maxLines = 1,
                    softWrap = false,
                )
                Text(
                    text = dirLabel,
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.Bold,
                    fontSize = (10f * scale).sp,
                    letterSpacing = 0.14.em,
                    color = PrototypeInkPaper,
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
        return
    }

    val fullLeft = if (insideDurationSummary != null) {
        "$insideCountSummary · $insideDurationSummary"
    } else {
        insideCountSummary
    }
    val shortLeft = insideCountSummary

    SubcomposeLayout(modifier = rowModifier) { constraints ->
        val maxW = constraints.maxWidth
        val rowH = constraints.maxHeight
        val loose = Constraints(maxHeight = rowH)

        val rightPlaceable = subcompose("sort_right") {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy((5f * scale).dp),
            ) {
                Text(
                    text = "SORT",
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = (9.5f * scale).sp,
                    letterSpacing = 0.16.em,
                    color = StripSortLabelInk,
                    maxLines = 1,
                    softWrap = false,
                )
                Text(
                    text = sortName,
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = (10f * scale).sp,
                    letterSpacing = 0.14.em,
                    color = StripSortValueInk,
                    maxLines = 1,
                    softWrap = false,
                )
                Text(
                    text = dirLabel,
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.Bold,
                    fontSize = (10f * scale).sp,
                    letterSpacing = 0.14.em,
                    color = PrototypeInkPaper,
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }.single().measure(loose)

        val gapPx = (8f * scale).dp.roundToPx()
        val availLeftW = (maxW - rightPlaceable.width - gapPx).coerceAtLeast(0)

        fun measureLeft(key: String, text: String, trackingEm: Float, maxWidth: Int = Constraints.Infinity) =
            subcompose(key) {
                Text(
                    text = text,
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = (9.5f * scale).sp,
                    letterSpacing = trackingEm.em,
                    color = StripSortLabelInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }.single().measure(Constraints(maxWidth = maxWidth, maxHeight = rowH))

        var chosenLeft = measureLeft("left_full", fullLeft, 0.16f)
        if (chosenLeft.width > availLeftW && insideDurationSummary != null) {
            chosenLeft = measureLeft("left_nodur", shortLeft, 0.16f)
        }
        if (chosenLeft.width > availLeftW) {
            chosenLeft = measureLeft("left_tight_06", shortLeft, 0.06f)
        }
        if (chosenLeft.width > availLeftW) {
            chosenLeft = measureLeft("left_tight_02", shortLeft, 0.02f)
        }
        if (chosenLeft.width > availLeftW) {
            chosenLeft = measureLeft("left_ellip", shortLeft, 0.02f, maxWidth = availLeftW)
        }

        layout(maxW, rowH) {
            val leftY = ((rowH - chosenLeft.height) / 2).coerceAtLeast(0)
            chosenLeft.placeRelative(0, leftY)

            val rightX = (maxW - rightPlaceable.width).coerceAtLeast(0)
            val rightY = ((rowH - rightPlaceable.height) / 2).coerceAtLeast(0)
            rightPlaceable.placeRelative(rightX, rightY)
        }
    }
}

@Composable
private fun HeaderKeyButton(
    compact: Boolean,
    isTight: Boolean,
    scale: Float,
    contentDescription: String,
    onClick: () -> Unit,
    content: @Composable (iconSize: Dp) -> Unit,
) {
    val width = when {
        compact || isTight -> (40f * scale).dp
        else -> (46f * scale).dp
    }
    val height = maxOf(48f, (if (compact) 36f else 44f) * scale).dp
    val iconSize = ((if (compact) 17f else 21f) * scale).dp
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(width = width, height = height)
            .background(if (pressed) StripKeyPressBg else Color.Transparent)
            .tvFocusRing(shape = RoundedCornerShape((6f * scale).dp))
            .semantics { this.contentDescription = contentDescription }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            ),
    ) {
        content(iconSize)
    }
}

@Composable
private fun BackLineIcon(size: Dp, scale: Float) {
    // Prototype SVG (views3.html:1000): <path d="M19 12H5M11 6l-6 6 6 6"/>
    Canvas(modifier = Modifier.size(size)) {
        val sx = this.size.width / 24f
        val sy = this.size.height / 24f
        val stroke = Stroke(
            width = (1.8f * scale).dp.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )
        drawLine(
            color = PrototypeInkPaper,
            start = Offset(19f * sx, 12f * sy),
            end = Offset(5f * sx, 12f * sy),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round,
        )
        val chevron = Path().apply {
            moveTo(11f * sx, 6f * sy)
            lineTo(5f * sx, 12f * sy)
            lineTo(11f * sx, 18f * sy)
        }
        drawPath(path = chevron, color = PrototypeInkPaper, style = stroke)
    }
}

@Composable
private fun SearchLineIcon(size: Dp, scale: Float) {
    // Prototype SVG (views3.html:1002): <circle cx="10.5" cy="10.5" r="6"/><path d="M15 15l5 5"/>
    Canvas(modifier = Modifier.size(size)) {
        val sx = this.size.width / 24f
        val sy = this.size.height / 24f
        val stroke = Stroke(
            width = (1.8f * scale).dp.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )
        drawCircle(
            color = PrototypeInkPaper,
            radius = 6f * sx,
            center = Offset(10.5f * sx, 10.5f * sy),
            style = stroke,
        )
        drawLine(
            color = PrototypeInkPaper,
            start = Offset(15f * sx, 15f * sy),
            end = Offset(20f * sx, 20f * sy),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
private fun QuickSettingsLineIcon(size: Dp, scale: Float) {
    // Prototype SVG (views3.html:1003):
    // <path d="M10 3.5h4a1 1 0 0 1 1 1V9H9V4.5a1 1 0 0 1 1-1z"/>
    // <path d="M5 9h14v5H5zM4 17.5h16"/><path d="M7 21h2M11 21h2M15 21h2"/>
    Canvas(modifier = Modifier.size(size)) {
        val sx = this.size.width / 24f
        val sy = this.size.height / 24f
        val stroke = Stroke(
            width = (1.8f * scale).dp.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )
        val tabPath = Path().apply {
            moveTo(9f * sx, 9f * sy)
            lineTo(9f * sx, 4.5f * sy)
            arcTo(
                rect = Rect(9f * sx, 3.5f * sy, 11f * sx, 5.5f * sy),
                startAngleDegrees = 180f,
                sweepAngleDegrees = 90f,
                forceMoveTo = false,
            )
            lineTo(14f * sx, 3.5f * sy)
            arcTo(
                rect = Rect(13f * sx, 3.5f * sy, 15f * sx, 5.5f * sy),
                startAngleDegrees = 270f,
                sweepAngleDegrees = 90f,
                forceMoveTo = false,
            )
            lineTo(15f * sx, 9f * sy)
        }
        drawPath(tabPath, PrototypeInkPaper, style = stroke)
        drawRect(
            color = PrototypeInkPaper,
            topLeft = Offset(5f * sx, 9f * sy),
            size = Size(14f * sx, 5f * sy),
            style = stroke,
        )
        drawLine(PrototypeInkPaper, Offset(4f * sx, 17.5f * sy), Offset(20f * sx, 17.5f * sy), stroke.width, StrokeCap.Round)
        drawLine(PrototypeInkPaper, Offset(7f * sx, 21f * sy), Offset(9f * sx, 21f * sy), stroke.width, StrokeCap.Round)
        drawLine(PrototypeInkPaper, Offset(11f * sx, 21f * sy), Offset(13f * sx, 21f * sy), stroke.width, StrokeCap.Round)
        drawLine(PrototypeInkPaper, Offset(15f * sx, 21f * sy), Offset(17f * sx, 21f * sy), stroke.width, StrokeCap.Round)
    }
}

private object PaperStripCache {
    private var grainTile: Bitmap? = null

    fun renderStrip(widthPx: Int, heightPx: Int, scale: Float, density: Float): ImageBitmap {
        val blurPx = (6f * scale * density).coerceAtLeast(1f)
        val dyPx = 2.5f * scale * density
        val shadowPadPx = ceil(blurPx + dyPx + 2f * density).toInt().coerceAtLeast(0)
        val out = Bitmap.createBitmap(widthPx, heightPx + shadowPadPx, Bitmap.Config.ARGB_8888)
        val c = AndroidCanvas(out)
        val w = widthPx.toFloat()
        val h = heightPx.toFloat()

        // Build top-rounded (14dp) + scalloped-bottom clip path
        val rTop = 14f * density
        val cellW = 20f * scale * density
        val cellMid = 10f * scale * density
        val scallopR = 5.5f * scale * density
        val clipPath = AndroidPath().apply {
            moveTo(0f, rTop)
            arcTo(RectF(0f, 0f, rTop * 2f, rTop * 2f), 180f, 90f, false)
            lineTo(w - rTop, 0f)
            arcTo(RectF(w - rTop * 2f, 0f, w, rTop * 2f), 270f, 90f, false)
            lineTo(w, h)
            val count = ceil(w / cellW).toInt()
            for (i in count - 1 downTo 0) {
                val cx = i * cellW + cellMid
                if (cx - scallopR < w && cx + scallopR > 0f) {
                    lineTo((cx + scallopR).coerceAtMost(w), h)
                    arcTo(
                        RectF(cx - scallopR, h - scallopR, cx + scallopR, h + scallopR),
                        0f,
                        -180f,
                        false,
                    )
                }
            }
            lineTo(0f, h)
            close()
        }

        // 0. Cached scalloped cast shadow (~6dp*s blur, ~25% black outside scallop, 2.5dp*s down offset) under the strip
        val shadowPaint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
            color = 0x66000000
            maskFilter = BlurMaskFilter(blurPx, BlurMaskFilter.Blur.NORMAL)
        }
        c.save()
        c.translate(0f, dyPx)
        c.drawPath(clipPath, shadowPaint)
        c.restore()

        c.save()
        c.clipPath(clipPath)

        // 1. Base vertical paper gradient: #D6C8A1 0%, #CBBD95 60%, #BFB18A 100%
        val basePaint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f,
                0f,
                0f,
                h,
                intArrayOf(0xFFD6C8A1.toInt(), 0xFFCBBD95.toInt(), 0xFFBFB18A.toInt()),
                floatArrayOf(0f, 0.60f, 1f),
                Shader.TileMode.CLAMP,
            )
        }
        c.drawRect(0f, 0f, w, h, basePaint)

        // 2. Paper grain tile (var(--pg)): 160x160 turbulence, baseFrequency .8, numOctaves 2, seed 3, alpha .14
        val grain = getOrCreateGrainTile()
        val grainPaint = AndroidPaint(AndroidPaint.FILTER_BITMAP_FLAG).apply {
            shader = BitmapShader(grain, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT).apply {
                setLocalMatrix(Matrix().apply { setScale(density, density) })
            }
        }
        c.drawRect(0f, 0f, w, h, grainPaint)

        // 3. Light overlay (var(--pl)): rgba(255,247,220,.30) 0%, 0 at 42%, rgba(90,66,24,.13) 100%
        val lightPaint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f,
                0f,
                0f,
                h,
                intArrayOf(0x4DFFF7DC, 0x00FFF7DC, 0x215A4218),
                floatArrayOf(0f, 0.42f, 1f),
                Shader.TileMode.CLAMP,
            )
        }
        c.drawRect(0f, 0f, w, h, lightPaint)

        // 4. Inset top highlight (1.5dp*s, rgba(255,247,220,.60)) and bottom bevels (line 774)
        val bevelPaint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG)
        bevelPaint.color = 0x99FFF7DC.toInt() // 0.60 * 255 = 153 (0x99)
        c.drawRect(0f, 0f, w, 1.5f * scale * density, bevelPaint)

        val shadeH = 14f * scale * density
        val shadePaint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f,
                h - shadeH,
                0f,
                h,
                intArrayOf(0x003C2A0E, 0x4D3C2A0E), // rgba(60,42,14,.30)
                null,
                Shader.TileMode.CLAMP,
            )
        }
        c.drawRect(0f, h - shadeH, w, h, shadePaint)

        bevelPaint.color = 0x473C2A0E // rgba(60,42,14,.28)
        c.drawRect(0f, h - 2f * scale * density, w, h, bevelPaint)

        c.restore()
        return out.asImageBitmap()
    }

    @Synchronized
    private fun getOrCreateGrainTile(): Bitmap {
        grainTile?.let { return it }
        val size = 160
        val pixels = IntArray(size * size)
        // baseFrequency = 0.8, numOctaves = 2, seed = 3, RGB = (0.3, 0.24, 0.12), alpha = 0.14
        val rByte = (0.30f * 255f).toInt()
        val gByte = (0.24f * 255f).toInt()
        val bByte = (0.12f * 255f).toInt()
        for (y in 0 until size) {
            for (x in 0 until size) {
                val n = fbmTileable(x, y, size, freq = 0.8f, octaves = 2, seed = 3)
                val a = (n * 0.14f * 255f).toInt().coerceIn(0, 255)
                pixels[y * size + x] = (a shl 24) or (rByte shl 16) or (gByte shl 8) or bByte
            }
        }
        return Bitmap.createBitmap(pixels, size, size, Bitmap.Config.ARGB_8888).also { grainTile = it }
    }

    private fun fbmTileable(px: Int, py: Int, period: Int, freq: Float, octaves: Int, seed: Int): Float {
        var sum = 0f
        var amp = 0.5f
        var norm = 0f
        var f = freq
        for (o in 0 until octaves) {
            val p = (period * f).toInt().coerceAtLeast(1)
            val x = px * f
            val y = py * f
            val x0 = floor(x).toInt()
            val y0 = floor(y).toInt()
            val tx = x - x0
            val ty = y - y0
            val sx = tx * tx * (3f - 2f * tx)
            val sy = ty * ty * (3f - 2f * ty)
            val ix0 = ((x0 % p) + p) % p
            val ix1 = (ix0 + 1) % p
            val iy0 = ((y0 % p) + p) % p
            val iy1 = (iy0 + 1) % p
            val n00 = hash2(ix0, iy0, seed + o * 131)
            val n10 = hash2(ix1, iy0, seed + o * 131)
            val n01 = hash2(ix0, iy1, seed + o * 131)
            val n11 = hash2(ix1, iy1, seed + o * 131)
            val nx0 = n00 + (n10 - n00) * sx
            val nx1 = n01 + (n11 - n01) * sx
            sum += (nx0 + (nx1 - nx0) * sy) * amp
            norm += amp
            amp *= 0.5f
            f *= 2f
        }
        return if (norm > 0f) (sum / norm).coerceIn(0f, 1f) else 0f
    }

    private fun hash2(x: Int, y: Int, seed: Int): Float {
        var h = x * 374761393 + y * 668265263 + seed * 1442695041
        h = (h xor (h ushr 13)) * 1274126177
        h = h xor (h ushr 16)
        return (h and 0x7FFFFFFF).toFloat() / 0x7FFFFFFF.toFloat()
    }
}
