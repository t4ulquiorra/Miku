package dev.anilbeesetti.nextplayer.feature.videopicker.screens.mediapicker

import android.graphics.Bitmap
import android.graphics.BitmapShader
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
import dev.anilbeesetti.nextplayer.core.model.Video
import dev.anilbeesetti.nextplayer.core.ui.components.crateTopBarHeightDp
import dev.anilbeesetti.nextplayer.core.ui.theme.BricolageGrotesque
import dev.anilbeesetti.nextplayer.core.ui.theme.JetBrainsMono
import dev.anilbeesetti.nextplayer.core.ui.theme.LocalAppAccent
import dev.anilbeesetti.nextplayer.core.ui.theme.PrototypeBg
import dev.anilbeesetti.nextplayer.core.ui.theme.PrototypeInk
import dev.anilbeesetti.nextplayer.core.ui.theme.PrototypeInkMuted
import dev.anilbeesetti.nextplayer.core.ui.theme.PrototypeInkPaper
import dev.anilbeesetti.nextplayer.core.ui.theme.PrototypeStamp

private val TicketPaper = Color(0xFFD9CBA6)
private val TicketDiscCream = Color(0xFFF3E7C8)
private val StripSubtitleInk = Color(0xFF5A4E32)
private val KeyBg = Color(0xFF1B1812)
private val KeyBorder = Color(0xFF2E2819)
private val KeyShadow = Color(0xFF070605)
private val SegBg = Color(0xFF0F0D0A)
private val SegSelectedShadow = Color(0xFF8D7F58)
private val SegInactiveStroke = Color(0xFF8F8671)

enum class TopBarTicketMode {
    NONE,
    FULL,
    COMPACT,
    ROUND_ICON,
}

data class CrateTopBarLayoutDecision(
    val showSubtitle: Boolean,
    val ticketMode: TopBarTicketMode,
)

/**
 * Pure width-fitting decision for [CrateHomeTopBar].
 *
 * Priority:
 * 1. Below 360dp bar width ([minBarWidthForTicketPx]), fall back to [TopBarTicketMode.ROUND_ICON].
 * 2. At >= 360dp, keep [TopBarTicketMode.FULL] (with song title + ellipsis) and shrink smoothly.
 * 3. Show subtitle only if the ticket can still keep at least [minTicketTitleWidthPx] (~120dp) of title width.
 * 4. Monotonic as width grows: ROUND_ICON (no sub) -> FULL (no sub) -> FULL (with sub).
 */
fun resolveCrateTopBarLayout(
    availableWidthPx: Int,
    titleWidthPx: Int,
    subtitleWidthPx: Int,
    hasHistory: Boolean,
    ticketChromeWidthPx: Int,
    minTicketTitleWidthPx: Int,
    roundTicketWidthPx: Int,
    keysWidthPx: Int,
    gapPx: Int,
    minBarWidthForTicketPx: Int,
): CrateTopBarLayoutDecision {
    if (!hasHistory) {
        val leftWithSub = maxOf(titleWidthPx, subtitleWidthPx)
        val fitsSub = subtitleWidthPx > 0 && leftWithSub + gapPx + keysWidthPx <= availableWidthPx
        return CrateTopBarLayoutDecision(
            showSubtitle = fitsSub,
            ticketMode = TopBarTicketMode.NONE,
        )
    }

    if (availableWidthPx < minBarWidthForTicketPx) {
        return CrateTopBarLayoutDecision(
            showSubtitle = false,
            ticketMode = TopBarTicketMode.ROUND_ICON,
        )
    }

    val twoGaps = gapPx * 2
    val leftWithSub = maxOf(titleWidthPx, subtitleWidthPx)
    val ticketWidthWithSub = availableWidthPx - leftWithSub - keysWidthPx - twoGaps
    val showSub = subtitleWidthPx > 0 &&
        ticketWidthWithSub - ticketChromeWidthPx >= minTicketTitleWidthPx

    return CrateTopBarLayoutDecision(
        showSubtitle = showSub,
        ticketMode = TopBarTicketMode.FULL,
    )
}

@Composable
fun CrateHomeTopBar(
    folderCount: Int?,
    recentlyPlayedVideo: Video?,
    isCrateView: Boolean,
    showViewSwitch: Boolean,
    onResumeClick: () -> Unit,
    onSearchClick: () -> Unit,
    onQuickSettingsClick: () -> Unit,
    onSelectCrateView: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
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
    val baseH = if (compact) 50 else (71f * sc).roundToInt()
    val xtra = (22f * (if (compact) 0.8f else sc)).roundToInt()
    val barHeight = crateTopBarHeightDp(winW, winH)
    val density = LocalDensity.current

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
            val isNarrowBar = maxWidth <= 380.dp
            val padStart = (if (compact) 14f else 16f * sc).dp + 8.dp
            val padEnd = (if (compact) 4f else 6f * sc).dp + 8.dp
            val padBottom = if (compact) (6 + xtra).dp else (9f * sc + xtra).dp
            val gap = if (compact) 8.dp else 12.dp
            val gapPx = with(density) { gap.roundToPx() }
            val maxTicketWidthPx = with(density) { (if (compact) 270.dp else 330.dp).roundToPx() }
            val ticketChromeWidthPx = with(density) { (if (compact) 66.dp else 76.dp).roundToPx() }
            val minTicketTitleWidthPx = with(density) { 120.dp.roundToPx() }
            val minBarWidthForTicketPx = with(density) { (360.dp - (padStart + padEnd)).roundToPx() }
            val hasSubtitle = !compact && folderCount != null

            SubcomposeLayout(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = padStart, end = padEnd, bottom = padBottom),
            ) { constraints ->
                val availW = constraints.maxWidth
                val barH = constraints.maxHeight
                val loose = Constraints(maxHeight = barH)

                val titleRightPad = if (isNarrowBar) 8.dp else 12.dp
                val titlePlaceable = subcompose("title") {
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier.padding(end = titleRightPad),
                    ) {
                        Text(
                            text = "Miku",
                            fontFamily = BricolageGrotesque,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = if (compact) 19.sp else 24.sp,
                            lineHeight = if (compact) 20.sp else 25.sp,
                            letterSpacing = (-0.6).sp,
                            color = PrototypeInkPaper,
                            maxLines = 1,
                            softWrap = false,
                        )
                        Box(
                            modifier = Modifier
                                .padding(top = 4.dp)
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(PrototypeStamp),
                        )
                    }
                }.single().measure(loose)

                val subtitlePlaceable = if (hasSubtitle) {
                    subcompose("subtitle") {
                        Text(
                            text = "LIBRARY · $folderCount ${if (folderCount == 1) "FOLDER" else "FOLDERS"}",
                            fontFamily = JetBrainsMono,
                            fontSize = if (compact) 8.sp else 9.5.sp,
                            letterSpacing = 0.2.em,
                            color = StripSubtitleInk,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(
                                top = if (compact) 3.dp else 5.dp,
                                end = titleRightPad,
                            ),
                        )
                    }.single().measure(loose)
                } else {
                    null
                }

            val keysPlaceable = subcompose("keys") {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(gap),
                ) {
                    HeaderKeyButton(
                        compact = compact,
                        contentDescription = "Search",
                        onClick = onSearchClick,
                    ) { iconSize ->
                        SearchLineIcon(size = iconSize)
                    }
                    HeaderKeyButton(
                        compact = compact,
                        contentDescription = "Quick settings",
                        onClick = onQuickSettingsClick,
                    ) { iconSize ->
                        QuickSettingsLineIcon(size = iconSize)
                    }
                    if (showViewSwitch) {
                        CrateListSegmentedSwitch(
                            isCrateView = isCrateView,
                            compact = compact,
                            onSelectCrateView = onSelectCrateView,
                        )
                    }
                }
            }.single().measure(loose)

            val roundTicketWidthPx = with(density) { (if (compact) 34.dp else 42.dp).roundToPx() }

            val decision = resolveCrateTopBarLayout(
                availableWidthPx = availW,
                titleWidthPx = titlePlaceable.width,
                subtitleWidthPx = subtitlePlaceable?.width ?: 0,
                hasHistory = recentlyPlayedVideo != null,
                ticketChromeWidthPx = ticketChromeWidthPx,
                minTicketTitleWidthPx = minTicketTitleWidthPx,
                roundTicketWidthPx = roundTicketWidthPx,
                keysWidthPx = keysPlaceable.width,
                gapPx = gapPx,
                minBarWidthForTicketPx = minBarWidthForTicketPx,
            )

            val leftBlockW = if (decision.showSubtitle && subtitlePlaceable != null) {
                maxOf(titlePlaceable.width, subtitlePlaceable.width)
            } else {
                titlePlaceable.width
            }
            val ticketAvailWidthPx = (availW - leftBlockW - keysPlaceable.width - gapPx * 2)
                .coerceIn(0, maxTicketWidthPx)

            val chosenTicket = when (decision.ticketMode) {
                TopBarTicketMode.FULL, TopBarTicketMode.COMPACT -> if (recentlyPlayedVideo != null) {
                    subcompose("ticket_final") {
                        ResumeTicket(
                            video = recentlyPlayedVideo,
                            compact = compact,
                            showFullDetails = decision.ticketMode == TopBarTicketMode.FULL,
                            onClick = onResumeClick,
                            withSemantics = true,
                        )
                    }.single().measure(
                        if (decision.ticketMode == TopBarTicketMode.FULL) {
                            Constraints(maxWidth = ticketAvailWidthPx, maxHeight = barH)
                        } else {
                            loose
                        },
                    )
                } else {
                    null
                }
                TopBarTicketMode.ROUND_ICON -> if (recentlyPlayedVideo != null) {
                    subcompose("ticket_final") {
                        ResumeRoundButton(
                            compact = compact,
                            onClick = onResumeClick,
                        )
                    }.single().measure(loose)
                } else {
                    null
                }
                TopBarTicketMode.NONE -> null
            }

            layout(availW, barH) {
                // Left block: title + optional subtitle
                val leftBlockH = titlePlaceable.height +
                    if (decision.showSubtitle && subtitlePlaceable != null) subtitlePlaceable.height else 0
                val leftTop = ((barH - leftBlockH) / 2).coerceAtLeast(0)
                titlePlaceable.placeRelative(0, leftTop)
                if (decision.showSubtitle && subtitlePlaceable != null) {
                    subtitlePlaceable.placeRelative(0, leftTop + titlePlaceable.height)
                }

                // Right group: keys flush at right edge, ticket immediately to their left
                val keysX = (availW - keysPlaceable.width).coerceAtLeast(0)
                val keysY = ((barH - keysPlaceable.height) / 2).coerceAtLeast(0)
                keysPlaceable.placeRelative(keysX, keysY)

                if (chosenTicket != null) {
                    val ticketX = (keysX - gapPx - chosenTicket.width).coerceAtLeast(titlePlaceable.width + gapPx)
                    val ticketY = ((barH - chosenTicket.height) / 2).coerceAtLeast(0)
                    chosenTicket.placeRelative(ticketX, ticketY)
                }
            }
        }
        }
    }
}

@Composable
private fun ResumeRoundButton(
    compact: Boolean,
    onClick: () -> Unit,
) {
    val size = if (compact) 34.dp else 42.dp
    val discSize = size
    val triSize = if (compact) 14.dp else 17.dp
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    Box(
        modifier = Modifier
            .padding(bottom = 3.dp)
            .size(discSize),
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = 3.dp)
                .clip(CircleShape)
                .background(KeyShadow),
        )
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .matchParentSize()
                .offset(y = if (pressed) 2.dp else 0.dp)
                .clip(CircleShape)
                .background(PrototypeStamp)
                .semantics { contentDescription = "Resume" }
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick,
                ),
        ) {
            Canvas(
                modifier = Modifier
                    .padding(start = 2.dp)
                    .size(triSize),
            ) {
                val tri = Path().apply {
                    moveTo(this@Canvas.size.width * 0.2f, this@Canvas.size.height * 0.12f)
                    lineTo(this@Canvas.size.width * 0.9f, this@Canvas.size.height * 0.5f)
                    lineTo(this@Canvas.size.width * 0.2f, this@Canvas.size.height * 0.88f)
                    close()
                }
                drawPath(tri, TicketDiscCream)
            }
        }
    }
}

@Composable
private fun ResumeTicket(
    video: Video,
    compact: Boolean,
    showFullDetails: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    withSemantics: Boolean = true,
) {
    val ticketH = if (compact) 36.dp else 46.dp
    val discSize = if (compact) 24.dp else 30.dp
    val triSize = if (compact) 12.dp else 15.dp
    val pos = video.playbackPosition
    val dur = video.duration
    val progress = if (pos != null && pos > 0L && dur > 0L) {
        (pos.toFloat() / dur.toFloat()).coerceIn(0f, 1f)
    } else {
        null
    }
    val resumeLabel = if (pos != null && pos > 0L) {
        "RESUME · ${Utils.formatDurationMillis(pos)}"
    } else {
        "RESUME"
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (showFullDetails) 10.dp else 6.dp),
        modifier = modifier
            .height(ticketH)
            .graphicsLayer { rotationZ = -1.2f }
            .drawBehind {
                val r = 6.dp.toPx()
                val w = size.width
                val h = size.height
                val cy = h / 2f
                fun buildTicketPath(yOffset: Float): Path = Path().apply {
                    moveTo(0f, yOffset)
                    lineTo(w, yOffset)
                    lineTo(w, yOffset + cy - r)
                    arcTo(
                        rect = Rect(w - r, yOffset + cy - r, w + r, yOffset + cy + r),
                        startAngleDegrees = 270f,
                        sweepAngleDegrees = -180f,
                        forceMoveTo = false,
                    )
                    lineTo(w, yOffset + h)
                    lineTo(0f, yOffset + h)
                    lineTo(0f, yOffset + cy + r)
                    arcTo(
                        rect = Rect(-r, yOffset + cy - r, r, yOffset + cy + r),
                        startAngleDegrees = 90f,
                        sweepAngleDegrees = -180f,
                        forceMoveTo = false,
                    )
                    close()
                }
                // Hard 3dp bottom shadow
                drawPath(buildTicketPath(3.dp.toPx()), KeyShadow)
                // Ticket paper
                drawPath(buildTicketPath(0f), TicketPaper)
                // Dashed tear line after the disc (full width mode when wide enough)
                if (showFullDetails && w >= 140.dp.toPx()) {
                    val tearX = 46.dp.toPx()
                    drawLine(
                        color = PrototypeInkPaper.copy(alpha = 0.35f),
                        start = Offset(tearX, 7.dp.toPx()),
                        end = Offset(tearX, h - 7.dp.toPx()),
                        strokeWidth = 1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(3.dp.toPx(), 3.dp.toPx())),
                    )
                }
            }
            .then(
                if (withSemantics) {
                    Modifier.semantics { contentDescription = "Resume" }
                } else {
                    Modifier
                },
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .padding(
                start = 8.dp,
                end = if (showFullDetails) 14.dp else 10.dp,
            ),
    ) {
        // Stamp-coloured play disc
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .padding(start = if (showFullDetails) 6.dp else 0.dp)
                .size(discSize)
                .clip(CircleShape)
                .background(PrototypeStamp),
        ) {
            Canvas(
                modifier = Modifier
                    .padding(start = 2.dp)
                    .size(triSize),
            ) {
                val tri = Path().apply {
                    moveTo(size.width * 0.2f, size.height * 0.12f)
                    lineTo(size.width * 0.9f, size.height * 0.5f)
                    lineTo(size.width * 0.2f, size.height * 0.88f)
                    close()
                }
                drawPath(tri, TicketDiscCream)
            }
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(2.dp),
            modifier = if (showFullDetails) {
                Modifier
                    .weight(1f, fill = false)
                    .padding(start = 8.dp)
            } else {
                Modifier.padding(start = 2.dp)
            },
        ) {
            Text(
                text = resumeLabel,
                fontFamily = JetBrainsMono,
                fontSize = 8.5.sp,
                letterSpacing = 0.18.em,
                color = PrototypeInkPaper.copy(alpha = 0.60f),
                maxLines = 1,
                softWrap = false,
            )
            if (showFullDetails) {
                Text(
                    text = video.displayName,
                    fontFamily = BricolageGrotesque,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (compact) 11.sp else 12.5.sp,
                    color = PrototypeInkPaper,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (progress != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp)
                            .clip(RoundedCornerShape(1.dp))
                            .background(PrototypeInkPaper.copy(alpha = 0.18f)),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(progress)
                                .clip(RoundedCornerShape(1.dp))
                                .background(PrototypeStamp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeaderKeyButton(
    compact: Boolean,
    contentDescription: String,
    onClick: () -> Unit,
    content: @Composable (iconSize: Dp) -> Unit,
) {
    val size = if (compact) 34.dp else 42.dp
    val radius = if (compact) 11.dp else 13.dp
    val iconSize = if (compact) 17.dp else 21.dp
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val shape = RoundedCornerShape(radius)

    Box(
        modifier = Modifier
            .padding(bottom = 3.dp)
            .size(size),
    ) {
        // Hard 3dp bottom edge
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = 3.dp)
                .clip(shape)
                .background(KeyShadow),
        )
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .matchParentSize()
                .offset(y = if (pressed) 2.dp else 0.dp)
                .clip(shape)
                .background(KeyBg)
                .border(1.dp, KeyBorder, shape)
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
}

@Composable
private fun CrateListSegmentedSwitch(
    isCrateView: Boolean,
    compact: Boolean,
    onSelectCrateView: (Boolean) -> Unit,
) {
    val btnW = if (compact) 30.dp else 36.dp
    val btnH = if (compact) 28.dp else 34.dp
    val iconSize = if (compact) 16.dp else 19.dp
    val outerShape = RoundedCornerShape(14.dp)
    val btnShape = RoundedCornerShape(11.dp)

    Box(modifier = Modifier.padding(bottom = 3.dp)) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = 3.dp)
                .clip(outerShape)
                .background(KeyShadow),
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(outerShape)
                .background(SegBg)
                .border(1.dp, KeyBorder, outerShape)
                .padding(3.dp),
        ) {
            SegmentButton(
                selected = isCrateView,
                width = btnW,
                height = btnH,
                shape = btnShape,
                contentDescription = "Crate view",
                onClick = { onSelectCrateView(true) },
            ) { strokeColor ->
                CrateLineIcon(size = iconSize, strokeColor = strokeColor)
            }
            SegmentButton(
                selected = !isCrateView,
                width = btnW,
                height = btnH,
                shape = btnShape,
                contentDescription = "List view",
                onClick = { onSelectCrateView(false) },
            ) { strokeColor ->
                ListLineIcon(size = iconSize, strokeColor = strokeColor)
            }
        }
    }
}

@Composable
private fun SegmentButton(
    selected: Boolean,
    width: Dp,
    height: Dp,
    shape: RoundedCornerShape,
    contentDescription: String,
    onClick: () -> Unit,
    icon: @Composable (Color) -> Unit,
) {
    Box(
        modifier = Modifier
            .size(width, height)
            .drawBehind {
                if (selected) {
                    val r = 11.dp.toPx()
                    drawRoundRect(
                        color = SegSelectedShadow,
                        topLeft = Offset(0f, 2.dp.toPx()),
                        size = Size(size.width, size.height),
                        cornerRadius = CornerRadius(r, r),
                    )
                }
            }
            .clip(shape)
            .background(if (selected) TicketPaper else Color.Transparent)
            .semantics { this.contentDescription = contentDescription }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        icon(if (selected) PrototypeInkPaper else SegInactiveStroke)
    }
}

@Composable
private fun SearchLineIcon(size: Dp) {
    // Prototype SVG: <circle cx="10.5" cy="10.5" r="6"/><path d="M15 15l5 5"/>
    Canvas(modifier = Modifier.size(size)) {
        val sx = this.size.width / 24f
        val sy = this.size.height / 24f
        val stroke = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawCircle(
            color = TicketPaper,
            radius = 6f * sx,
            center = Offset(10.5f * sx, 10.5f * sy),
            style = stroke,
        )
        drawLine(
            color = TicketPaper,
            start = Offset(15f * sx, 15f * sy),
            end = Offset(20f * sx, 20f * sy),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
private fun QuickSettingsLineIcon(size: Dp) {
    // 2x2 grid key matching the quick-settings action in stroke 1.8 round caps
    Canvas(modifier = Modifier.size(size)) {
        val sx = this.size.width / 24f
        val sy = this.size.height / 24f
        val stroke = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val r = CornerRadius(1.5f * sx, 1.5f * sy)
        val box = Size(6.5f * sx, 6.5f * sy)
        drawRoundRect(color = TicketPaper, topLeft = Offset(4f * sx, 4f * sy), size = box, cornerRadius = r, style = stroke)
        drawRoundRect(color = TicketPaper, topLeft = Offset(13.5f * sx, 4f * sy), size = box, cornerRadius = r, style = stroke)
        drawRoundRect(color = TicketPaper, topLeft = Offset(4f * sx, 13.5f * sy), size = box, cornerRadius = r, style = stroke)
        drawRoundRect(color = TicketPaper, topLeft = Offset(13.5f * sx, 13.5f * sy), size = box, cornerRadius = r, style = stroke)
    }
}

@Composable
private fun CrateLineIcon(size: Dp, strokeColor: Color) {
    // Prototype SVG: <rect x="5" y="9" width="14" height="11" rx="2"/><path d="M7 6h10M9 3h6"/>
    Canvas(modifier = Modifier.size(size)) {
        val sx = this.size.width / 24f
        val sy = this.size.height / 24f
        val stroke = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawRoundRect(
            color = strokeColor,
            topLeft = Offset(5f * sx, 9f * sy),
            size = Size(14f * sx, 11f * sy),
            cornerRadius = CornerRadius(2f * sx, 2f * sy),
            style = stroke,
        )
        drawLine(
            color = strokeColor,
            start = Offset(7f * sx, 6f * sy),
            end = Offset(17f * sx, 6f * sy),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = strokeColor,
            start = Offset(9f * sx, 3f * sy),
            end = Offset(15f * sx, 3f * sy),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
private fun ListLineIcon(size: Dp, strokeColor: Color) {
    // Prototype SVG: <path d="M5 7h14M5 12h14M5 17h14"/>
    Canvas(modifier = Modifier.size(size)) {
        val sx = this.size.width / 24f
        val sy = this.size.height / 24f
        val sw = 1.8.dp.toPx()
        for (y in floatArrayOf(7f, 12f, 17f)) {
            drawLine(
                color = strokeColor,
                start = Offset(5f * sx, y * sy),
                end = Offset(19f * sx, y * sy),
                strokeWidth = sw,
                cap = StrokeCap.Round,
            )
        }
    }
}

private object PaperStripCache {
    private var grainTile: Bitmap? = null

    fun renderStrip(widthPx: Int, heightPx: Int, scale: Float, density: Float): ImageBitmap {
        val out = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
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
