package dev.anilbeesetti.nextplayer.feature.videopicker.screens.mediapicker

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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import dev.anilbeesetti.nextplayer.core.common.Utils
import dev.anilbeesetti.nextplayer.core.model.Video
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
private val KeyBg = Color(0xFF1B1812)
private val KeyBorder = Color(0xFF2E2819)
private val KeyShadow = Color(0xFF070605)
private val SegBg = Color(0xFF0F0D0A)
private val SegSelectedShadow = Color(0xFF8D7F58)
private val SegInactiveStroke = Color(0xFF8F8671)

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
    val compact = LocalConfiguration.current.screenHeightDp < 520
    val barHeight = if (compact) 50.dp else 71.dp
    val accent = LocalAppAccent.current

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .background(PrototypeBg)
            .windowInsetsPadding(
                WindowInsets.statusBars
                    .union(WindowInsets.displayCutout)
                    .only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
            )
            .height(barHeight)
            .padding(
                start = 18.dp,
                end = if (compact) 14.dp else 18.dp,
            ),
    ) {
        val barWidth = maxWidth
        val gap = if (compact) 8.dp else 12.dp

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(gap),
            modifier = Modifier.fillMaxSize(),
        ) {
            // Left: "Miku" + 7dp accent dot + "LIBRARY · N FOLDERS" (takes remaining space)
            Column(
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.weight(1f),
            ) {
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        text = "Miku",
                        fontFamily = BricolageGrotesque,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (compact) 19.sp else 24.sp,
                        lineHeight = if (compact) 20.sp else 25.sp,
                        letterSpacing = (-0.4).sp,
                        color = PrototypeInk,
                        maxLines = 1,
                        softWrap = false,
                    )
                    Box(
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(accent.color),
                    )
                }
                if (!compact && folderCount != null) {
                    Text(
                        text = "LIBRARY · $folderCount ${if (folderCount == 1) "FOLDER" else "FOLDERS"}",
                        fontFamily = JetBrainsMono,
                        fontSize = 9.5.sp,
                        letterSpacing = 0.16.em,
                        color = PrototypeInkMuted,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(top = 3.dp),
                    )
                }
            }

            // Resume ticket (hidden if nothing has been played; keeps natural width up to 330dp)
            if (recentlyPlayedVideo != null) {
                ResumeTicket(
                    video = recentlyPlayedVideo,
                    compact = compact,
                    barWidth = barWidth,
                    onClick = onResumeClick,
                    modifier = if (barWidth >= 620.dp) {
                        Modifier.widthIn(max = if (compact) 270.dp else 330.dp)
                    } else {
                        Modifier
                    },
                )
            }

            // Search key
            HeaderKeyButton(
                compact = compact,
                contentDescription = "Search",
                onClick = onSearchClick,
            ) { iconSize ->
                SearchLineIcon(size = iconSize)
            }

            // Quick-settings key
            HeaderKeyButton(
                compact = compact,
                contentDescription = "Quick settings",
                onClick = onQuickSettingsClick,
            ) { iconSize ->
                QuickSettingsLineIcon(size = iconSize)
            }

            // Crate / List segmented switch (Folders mode only)
            if (showViewSwitch) {
                CrateListSegmentedSwitch(
                    isCrateView = isCrateView,
                    compact = compact,
                    onSelectCrateView = onSelectCrateView,
                )
            }
        }
    }
}

@Composable
private fun ResumeTicket(
    video: Video,
    compact: Boolean,
    barWidth: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val showTime = barWidth >= 340.dp
    val showFullDetails = barWidth >= 620.dp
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
                // Dashed tear line after the disc (full width mode only)
                if (showFullDetails) {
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
            .semantics { contentDescription = "Resume" }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .padding(
                start = if (showTime) 8.dp else 6.dp,
                end = when {
                    showFullDetails -> 14.dp
                    showTime -> 10.dp
                    else -> 6.dp
                },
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

        if (showTime) {
            Column(
                verticalArrangement = Arrangement.spacedBy(2.dp),
                modifier = if (showFullDetails) {
                    Modifier
                        .weight(1f)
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
