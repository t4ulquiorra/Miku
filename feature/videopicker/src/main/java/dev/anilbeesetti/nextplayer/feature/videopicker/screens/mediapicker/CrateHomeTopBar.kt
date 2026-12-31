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
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.requiredHeightIn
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
import androidx.compose.ui.draw.clipToBounds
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
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import dev.anilbeesetti.nextplayer.core.common.Utils
import dev.anilbeesetti.nextplayer.core.model.Sort
import dev.anilbeesetti.nextplayer.core.model.Video
import dev.anilbeesetti.nextplayer.core.ui.components.crateTopBarHeightDp
import dev.anilbeesetti.nextplayer.core.ui.components.rememberAnimationsEnabled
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
private val ResumeRed = Color(0xFFB5330F)
private val ResumeTrack = Color(0x331A150C)
private val ResumeLabelInk = Color(0xFF6B5F3E)
private val FolderKeyFill = Color(0xFFCDBF98)
private val SortCardEasing = CubicBezierEasing(0.3f, 1.2f, 0.4f, 1f)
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
    insideVideoCount: Int? = null,
    isSortCardOpen: Boolean = false,
    onSortRowClick: () -> Unit = onQuickSettingsClick,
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
                    val bmp = PaperStripCache.renderStrip(wPx, hPx, sc, density.density, compact)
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
                            val base = folderPath.orEmpty()
                            if (insideVideoCount != null && insideVideoCount > 0) {
                                val unit = if (insideVideoCount == 1) "VIDEO" else "VIDEOS"
                                "$base · $insideVideoCount $unit"
                            } else {
                                base
                            }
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

                    val ticketWidthDp = ticketAvailWidthPx / density.density
                    val chosenTicket = when (decision.ticketMode) {
                        TopBarTicketMode.FULL, TopBarTicketMode.DISC_TIME -> if (!isInside && recentlyPlayedVideo != null) {
                            subcompose("ticket_final") {
                                FlatResumeTicket(
                                    video = recentlyPlayedVideo,
                                    compact = compact,
                                    isNarrow380 = isNarrow380,
                                    scale = sc,
                                    ticketWidthDp = ticketWidthDp,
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
                        compact = compact,
                        scale = sc,
                        isSortCardOpen = isSortCardOpen,
                        onClick = onSortRowClick,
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
private fun FlatResumeTicket(
    video: Video,
    compact: Boolean,
    isNarrow380: Boolean,
    scale: Float,
    ticketWidthDp: Float,
    discTimeOnly: Boolean,
    onClick: () -> Unit,
) {
    val rowH = maxOf(48f, (if (compact) 36f else 46f) * scale).dp
    val pos = video.playbackPosition
    val dur = video.duration
    val progress = if (pos != null && pos > 0L && dur > 0L) {
        (pos.toFloat() / dur.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    val posText = if (pos != null && pos > 0L) Utils.formatDurationMillis(pos) else "0:00"
    val remText = if (dur > 0L) {
        val rem = (dur - (pos ?: 0L)).coerceAtLeast(0L)
        "${Utils.formatDurationMillis(rem)} LEFT"
    } else {
        null
    }
    val mkSp = (if (compact) 19f else 24f) * scale
    val titleFs = minOf(mkSp * 0.82f, ((ticketWidthDp - 30f) / 19.5f)).coerceAtLeast(11f)
    val labelFs = (titleFs * 0.55f).coerceIn(8f, 10.5f * scale)
    val showContinueWords = ticketWidthDp >= 430f * scale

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
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .weight(1f)
                    .padding(
                        start = ((if (isNarrow380) 8f else 10f) * scale).dp,
                        end = (4f * scale).dp,
                    ),
            ) {
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = ResumeRed)) { append("▶ ") }
                        append(posText)
                    },
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.Bold,
                    fontSize = (13f * scale).sp,
                    letterSpacing = 0.04.em,
                    color = PrototypeInkPaper,
                    maxLines = 1,
                    softWrap = false,
                )
            }
        } else if (compact) {
            // Landscape phone: two rows (title with ▶ time + remaining on row 1, thin 3dp bar on row 2)
            Column(
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .weight(1f)
                    .padding(
                        start = (6f * scale).dp,
                        end = (8f * scale).dp,
                    ),
            ) {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = buildAnnotatedString {
                            withStyle(
                                SpanStyle(
                                    color = ResumeRed,
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = (titleFs * 0.6f).sp,
                                    letterSpacing = 0.12.em,
                                ),
                            ) {
                                append("▶ $posText   ")
                            }
                            append(video.displayName)
                        },
                        fontFamily = BricolageGrotesque,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = titleFs.sp,
                        letterSpacing = (-0.015).em,
                        color = PrototypeInkPaper,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    if (remText != null) {
                        Text(
                            text = remText,
                            fontFamily = JetBrainsMono,
                            fontSize = labelFs.sp,
                            letterSpacing = 0.14.em,
                            color = ResumeLabelInk,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 5.dp)
                        .height(3.dp)
                        .background(ResumeTrack),
                ) {
                    if (progress > 0f) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(progress)
                                .background(ResumeRed),
                        )
                    }
                }
            }
        } else {
            Column(
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .weight(1f)
                    .padding(
                        start = (6f * scale).dp,
                        end = (8f * scale).dp,
                    ),
            ) {
                Text(
                    text = video.displayName,
                    fontFamily = BricolageGrotesque,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = titleFs.sp,
                    letterSpacing = (-0.015).em,
                    color = PrototypeInkPaper,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = (5f * scale).dp, bottom = (4f * scale).dp)
                        .height((3f * scale).dp)
                        .background(ResumeTrack),
                ) {
                    if (progress > 0f) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(progress)
                                .background(ResumeRed),
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = ResumeRed)) { append("▶ ") }
                            if (showContinueWords) {
                                append("CONTINUE FROM ")
                            }
                            append(posText)
                        },
                        fontFamily = JetBrainsMono,
                        fontSize = labelFs.sp,
                        letterSpacing = 0.14.em,
                        color = ResumeLabelInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (remText != null) {
                        Spacer(modifier = Modifier.width((10f * scale).dp))
                        Text(
                            text = remText,
                            fontFamily = JetBrainsMono,
                            fontSize = labelFs.sp,
                            letterSpacing = 0.14.em,
                            color = ResumeLabelInk,
                            maxLines = 1,
                            softWrap = false,
                        )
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
    compact: Boolean,
    scale: Float,
    isSortCardOpen: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val sortName = when (sortBy) {
        Sort.By.TITLE -> "TITLE"
        Sort.By.LENGTH -> "LENGTH"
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
    val arrow = if (isSortCardOpen) "▴" else "▾"

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.End,
        modifier = modifier
            .then(
                if (!compact) {
                    Modifier.drawBehind {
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
                } else {
                    Modifier
                },
            ),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .requiredHeightIn(min = 40.dp)
                .tvFocusRing(shape = RoundedCornerShape((4f * scale).dp))
                .semantics { contentDescription = "Sort: $sortName $dirLabel" }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onClick,
                )
                .padding(horizontal = 8.dp),
        ) {
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = StripSortValueInk, fontWeight = FontWeight.ExtraBold)) {
                        append(sortName)
                    }
                    append(" ")
                    withStyle(SpanStyle(color = PrototypeInkPaper, fontWeight = FontWeight.Bold)) {
                        append(dirLabel)
                    }
                    withStyle(SpanStyle(color = StripSortValueInk, fontWeight = FontWeight.Bold)) {
                        append("  $arrow")
                    }
                },
                fontFamily = JetBrainsMono,
                fontSize = (10f * scale).sp,
                letterSpacing = 0.14.em,
                maxLines = 1,
                softWrap = false,
            )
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
    // Prototype SVG (views3.html:2405): folder with sliders
    // <path d="M2 6.5a2 2 0 0 1 2-2h5.5l2.2 2.4H24a2 2 0 0 1 2 2V19a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2z"/>
    // <path d="M7 12.6h14M7 16.6h14"/>
    // <circle cx="16.5" cy="12.6" r="1.7" style="fill:var(--kf,#D6C8A1)"/>
    // <circle cx="11" cy="16.6" r="1.7" style="fill:var(--kf,#D6C8A1)"/>
    val w = size * (27f / 21f)
    val h = w * (24f / 28f)
    Canvas(modifier = Modifier.size(width = w, height = h)) {
        val sx = this.size.width / 28f
        val sy = this.size.height / 24f
        val stroke = Stroke(
            width = (1.9f * scale).dp.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )
        val folderPath = Path().apply {
            moveTo(2f * sx, 6.5f * sy)
            arcTo(
                rect = Rect(2f * sx, 4.5f * sy, 6f * sx, 8.5f * sy),
                startAngleDegrees = 180f,
                sweepAngleDegrees = 90f,
                forceMoveTo = false,
            )
            lineTo(9.5f * sx, 4.5f * sy)
            lineTo(11.7f * sx, 6.9f * sy)
            lineTo(24f * sx, 6.9f * sy)
            arcTo(
                rect = Rect(22f * sx, 6.9f * sy, 26f * sx, 10.9f * sy),
                startAngleDegrees = 270f,
                sweepAngleDegrees = 90f,
                forceMoveTo = false,
            )
            lineTo(26f * sx, 19f * sy)
            arcTo(
                rect = Rect(22f * sx, 17f * sy, 26f * sx, 21f * sy),
                startAngleDegrees = 0f,
                sweepAngleDegrees = 90f,
                forceMoveTo = false,
            )
            lineTo(4f * sx, 21f * sy)
            arcTo(
                rect = Rect(2f * sx, 17f * sy, 6f * sx, 21f * sy),
                startAngleDegrees = 90f,
                sweepAngleDegrees = 90f,
                forceMoveTo = false,
            )
            close()
        }
        drawPath(folderPath, PrototypeInkPaper, style = stroke)
        drawLine(PrototypeInkPaper, Offset(7f * sx, 12.6f * sy), Offset(21f * sx, 12.6f * sy), stroke.width, StrokeCap.Round)
        drawLine(PrototypeInkPaper, Offset(7f * sx, 16.6f * sy), Offset(21f * sx, 16.6f * sy), stroke.width, StrokeCap.Round)
        drawCircle(FolderKeyFill, radius = 1.7f * sx, center = Offset(16.5f * sx, 12.6f * sy))
        drawCircle(PrototypeInkPaper, radius = 1.7f * sx, center = Offset(16.5f * sx, 12.6f * sy), style = stroke)
        drawCircle(FolderKeyFill, radius = 1.7f * sx, center = Offset(11f * sx, 16.6f * sy))
        drawCircle(PrototypeInkPaper, radius = 1.7f * sx, center = Offset(11f * sx, 16.6f * sy), style = stroke)
    }
}

private object PaperStripCache {
    private var grainTile: Bitmap? = null

    fun renderStrip(
        widthPx: Int,
        heightPx: Int,
        scale: Float,
        density: Float,
        compact: Boolean,
    ): ImageBitmap {
        val blurPx = (6f * scale * density).coerceAtLeast(1f)
        val dyPx = 2.5f * scale * density
        val shadowPadPx = ceil(blurPx + dyPx + 2f * density).toInt().coerceAtLeast(0)
        val out = Bitmap.createBitmap(widthPx, heightPx + shadowPadPx, Bitmap.Config.ARGB_8888)
        val c = AndroidCanvas(out)
        val w = widthPx.toFloat()
        val h = heightPx.toFloat()

        // Seeded PRNG (Park-Miller LCG, seed = 5) from views3.html:2376
        var seed = 5L
        fun nextRand(): Float {
            seed = (seed * 16807L) % 2147483647L
            return (seed - 1L).toFloat() / 2147483646f
        }

        // Torn, sloped bottom edge in 1000 x 100 normalized space (views3.html:2377-2381)
        val lo = 71f
        val hi = 96.5f
        val a1 = 1.6f
        val p1 = 120f
        val a2 = 1f
        val p2 = 41f
        val j = 1.5f
        val pts = ArrayList<Pair<Float, Float>>(75)
        var xNorm = 0
        while (xNorm <= 1000) {
            val t = minOf(1f, xNorm / 560f)
            val sl = lo + (hi - lo) * t.pow(1.25f)
            val y = sl + sin(xNorm / p1) * a1 + sin(xNorm / p2 + 1.3f) * a2 + (nextRand() - 0.5f) * 2f * j
            pts.add(xNorm.toFloat() to minOf(99.5f, y))
            xNorm += 14
        }
        pts.add(1000f to pts.last().second)

        fun yAt(x: Float): Float {
            for (i in 1 until pts.size) {
                if (pts[i].first >= x) {
                    val a = pts[i - 1]
                    val b = pts[i]
                    val denom = (b.first - a.first).let { if (it == 0f) 1f else it }
                    val frac = (x - a.first) / denom
                    return a.second + (b.second - a.second) * frac
                }
            }
            return pts.last().second
        }

        val rTop = 14f * density
        val clipPath = AndroidPath().apply {
            moveTo(0f, rTop)
            arcTo(RectF(0f, 0f, rTop * 2f, rTop * 2f), 180f, 90f, false)
            lineTo(w - rTop, 0f)
            arcTo(RectF(w - rTop * 2f, 0f, w, rTop * 2f), 270f, 90f, false)
            lineTo(w, pts.last().second * h / 100f)
            for (i in pts.size - 1 downTo 0) {
                lineTo(pts[i].first * w / 1000f, pts[i].second * h / 100f)
            }
            close()
        }

        // 0. Cached torn-edge cast shadow (~6dp*s blur, ~25% black outside edge, 2.5dp*s down offset)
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

        // 5. Seeded crack marks along the torn strip (views3.html:2388-2400)
        val crackDarkPaint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
            style = AndroidPaint.Style.STROKE
            color = 0x994A331A.toInt() // #4a331a at .6
            strokeWidth = 1.1f * density
            strokeCap = AndroidPaint.Cap.ROUND
            strokeJoin = AndroidPaint.Join.ROUND
        }
        val crackLightPaint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
            style = AndroidPaint.Style.STROKE
            color = 0x80F3E7C8.toInt() // #f3e7c8 at .5
            strokeWidth = 1.0f * density
            strokeCap = AndroidPaint.Cap.ROUND
            strokeJoin = AndroidPaint.Join.ROUND
        }
        fun drawCrack(x0: Float, y0: Float, ang: Float, len: Float, n: Int, br: Boolean, drawIt: Boolean) {
            var cx = x0
            var cy = y0
            val mainPath = AndroidPath().apply { moveTo(cx * w / 1000f, cy * h / 100f) }
            val fullPath = AndroidPath().apply { moveTo(cx * w / 1000f, cy * h / 100f) }
            for (i in 1..n) {
                val a = ang + (nextRand() - 0.5f) * 0.9f
                val l = len / n
                cx += cos(a) * l * 1.25f
                cy += sin(a) * l
                val px = cx * w / 1000f
                val py = cy * h / 100f
                mainPath.lineTo(px, py)
                fullPath.lineTo(px, py)
                if (br && i % 2 == 1 && nextRand() > 0.25f) {
                    val ba = a + (if (nextRand() > 0.5f) 0.8f else -0.8f)
                    val bx = (cx + cos(ba) * l * 1.4f) * w / 1000f
                    val by = (cy + sin(ba) * l * 1.1f) * h / 100f
                    fullPath.moveTo(px, py)
                    fullPath.lineTo(bx, by)
                    fullPath.moveTo(px, py)
                }
            }
            if (drawIt) {
                c.drawPath(fullPath, crackDarkPaint)
                c.save()
                c.translate(1.3f * density, 0.7f * density)
                c.drawPath(mainPath, crackLightPaint)
                c.restore()
            }
        }
        val d90 = (PI / 2.0).toFloat()
        drawCrack(0f, 46f, 0f, 14f, 4, false, drawIt = true)
        drawCrack(330f, yAt(330f), -d90 + 0.1f, 26f, 6, true, drawIt = !compact)
        drawCrack(505f, yAt(505f), -d90 - 0.12f, 24f, 6, true, drawIt = !compact)
        drawCrack(95f, yAt(95f), -d90 + 0.2f, 9f, 3, false, drawIt = !compact)
        drawCrack(745f, yAt(745f), -d90 - 0.05f, 28f, 6, true, drawIt = !compact)
        drawCrack(1000f, 56f, PI.toFloat(), 15f, 4, false, drawIt = true)
        drawCrack(400f, yAt(400f), -d90 + 0.5f, 14f, 4, false, drawIt = !compact)
        drawCrack(840f, yAt(840f), -d90 + 0.1f, 12f, 3, false, drawIt = !compact)

        c.restore()
        return out.asImageBitmap()
    }

    fun renderSortCardBg(widthPx: Int, heightPx: Int, radiusPx: Float, scale: Float, density: Float): ImageBitmap {
        val blurPx = (7f * scale * density).coerceAtLeast(1f)
        val dyPx = 6f * scale * density
        val padX = ceil(blurPx).toInt().coerceAtLeast(0)
        val padBot = ceil(blurPx + dyPx).toInt().coerceAtLeast(0)
        val out = Bitmap.createBitmap(widthPx + padX * 2, heightPx + padBot, Bitmap.Config.ARGB_8888)
        val c = AndroidCanvas(out)
        val w = widthPx.toFloat()
        val h = heightPx.toFloat()
        val ox = padX.toFloat()

        val cardPath = AndroidPath().apply {
            addRoundRect(
                RectF(ox, 0f, ox + w, h),
                floatArrayOf(0f, 0f, 0f, 0f, radiusPx, radiusPx, radiusPx, radiusPx),
                AndroidPath.Direction.CW,
            )
        }
        val shadowPaint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
            color = 0x73000000 // rgba(0,0,0,.45)
            maskFilter = BlurMaskFilter(blurPx, BlurMaskFilter.Blur.NORMAL)
        }
        c.save()
        c.translate(0f, dyPx)
        c.drawPath(cardPath, shadowPaint)
        c.restore()

        c.save()
        c.clipPath(cardPath)
        val basePaint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                ox,
                0f,
                ox,
                h,
                intArrayOf(0xFFD6C8A1.toInt(), 0xFFCBBD95.toInt()),
                null,
                Shader.TileMode.CLAMP,
            )
        }
        c.drawRect(ox, 0f, ox + w, h, basePaint)
        val grain = getOrCreateGrainTile()
        val grainPaint = AndroidPaint(AndroidPaint.FILTER_BITMAP_FLAG).apply {
            shader = BitmapShader(grain, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT).apply {
                setLocalMatrix(Matrix().apply { setScale(density, density) })
            }
        }
        c.drawRect(ox, 0f, ox + w, h, grainPaint)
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

private val SortCardRowBorder = Color(0x381A150C)
private val SortCardRowActiveBg = Color(0x121A150C)

/**
 * Hanging paper sort card (#sc from views3.html:1059-1066, 2420-2439).
 * Renders above content and below the torn paper strip.
 */
@Composable
fun CrateSortCard(
    isOpen: Boolean,
    sortBy: Sort.By,
    sortOrder: Sort.Order,
    topReserved: Dp,
    onSelectSort: (Sort.By, Sort.Order) -> Unit,
    onDismiss: () -> Unit,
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
    val animationsEnabled = rememberAnimationsEnabled()
    val slideProgress by animateFloatAsState(
        targetValue = if (isOpen) 1f else 0f,
        animationSpec = if (animationsEnabled) tween(380, easing = SortCardEasing) else snap(),
        label = "sort_card_slide",
    )
    if (!isOpen && slideProgress <= 0.001f) return

    val density = LocalDensity.current
    val cardScale = sc.coerceAtMost(1.1f)
    val cardW = minOf((250f * cardScale).roundToInt(), (winW * 0.70f).roundToInt()).dp
    val padEnd = (14f * sc).roundToInt().dp
    val hangOffset = (14f * sc).roundToInt().dp
    val topAnchor = (topReserved - hangOffset).coerceAtLeast(0.dp)
    val cornerR = (8f * cardScale).dp

    val rows = remember {
        listOf(
            Sort.By.TITLE to "TITLE",
            Sort.By.LENGTH to "LENGTH",
            Sort.By.DATE to "DATE",
            Sort.By.SIZE to "SIZE",
            Sort.By.PATH to "LOCATION",
        )
    }

    Box(modifier = modifier.fillMaxSize()) {
        if (isOpen) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss,
                    ),
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = topAnchor, end = padEnd)
                .width(cardW)
                .graphicsLayer {
                    translationY = -(size.height * 1.02f) * (1f - slideProgress)
                }
                .drawWithCache {
                    val rPx = cornerR.toPx()
                    val wPx = size.width.toInt().coerceAtLeast(1)
                    val hPx = size.height.toInt().coerceAtLeast(1)
                    val blurPadPx = ceil((7f * cardScale * density.density)).toInt().coerceAtLeast(0)
                    val bgBmp = PaperStripCache.renderSortCardBg(wPx, hPx, rPx, cardScale, density.density)
                    onDrawBehind {
                        drawImage(
                            image = bgBmp,
                            topLeft = Offset(-blurPadPx.toFloat(), 0f),
                        )
                    }
                }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                )
                .padding(
                    top = (20f * cardScale).dp,
                    start = (8f * cardScale).dp,
                    end = (8f * cardScale).dp,
                    bottom = (8f * cardScale).dp,
                ),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "SORT BY",
                    fontFamily = JetBrainsMono,
                    fontSize = (9f * cardScale).coerceAtLeast(10f).sp,
                    letterSpacing = 0.20.em,
                    color = ResumeLabelInk,
                    modifier = Modifier.padding(
                        start = (8f * cardScale).dp,
                        end = (8f * cardScale).dp,
                        bottom = (6f * cardScale).dp,
                    ),
                )
                rows.forEach { (rowSortBy, rowLabel) ->
                    val isSelected = sortBy == rowSortBy
                    val dirBadge = if (isSelected) {
                        val arrow = if (sortOrder == Sort.Order.ASCENDING) "↑" else "↓"
                        val text = when (rowSortBy) {
                            Sort.By.TITLE, Sort.By.PATH -> if (sortOrder == Sort.Order.ASCENDING) "A-Z" else "Z-A"
                            Sort.By.LENGTH -> if (sortOrder == Sort.Order.ASCENDING) "SHORTEST" else "LONGEST"
                            Sort.By.DATE -> if (sortOrder == Sort.Order.ASCENDING) "OLDEST" else "NEWEST"
                            Sort.By.SIZE -> if (sortOrder == Sort.Order.ASCENDING) "SMALLEST" else "LARGEST"
                        }
                        "$text $arrow"
                    } else {
                        null
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy((8f * cardScale).dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (isSelected) SortCardRowActiveBg else Color.Transparent)
                            .drawBehind {
                                drawLine(
                                    color = SortCardRowBorder,
                                    start = Offset.Zero,
                                    end = Offset(size.width, 0f),
                                    strokeWidth = 1.dp.toPx(),
                                )
                            }
                            .tvFocusRing(shape = RoundedCornerShape((4f * cardScale).dp))
                            .clickable {
                                if (isSelected) {
                                    val nextOrder = if (sortOrder == Sort.Order.ASCENDING) {
                                        Sort.Order.DESCENDING
                                    } else {
                                        Sort.Order.ASCENDING
                                    }
                                    onSelectSort(rowSortBy, nextOrder)
                                } else {
                                    onSelectSort(rowSortBy, Sort.Order.ASCENDING)
                                }
                            }
                            .padding(
                                vertical = (9f * cardScale).dp,
                                horizontal = (8f * cardScale).dp,
                            ),
                    ) {
                        Text(
                            text = if (isSelected) "▸" else "",
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.Bold,
                            fontSize = (11.5f * cardScale).sp,
                            color = ResumeRed,
                            modifier = Modifier.width((10f * cardScale).dp),
                        )
                        Text(
                            text = rowLabel,
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.Bold,
                            fontSize = (11.5f * cardScale).sp,
                            letterSpacing = 0.14.em,
                            color = PrototypeInkPaper,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            softWrap = false,
                        )
                        if (dirBadge != null) {
                            Text(
                                text = dirBadge,
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Bold,
                                fontSize = (10f * cardScale).sp,
                                letterSpacing = 0.10.em,
                                color = ResumeRed,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier
                                    .border(
                                        width = 1.5.dp,
                                        color = ResumeRed,
                                        shape = RoundedCornerShape((3f * cardScale).dp),
                                    )
                                    .padding(
                                        horizontal = (6f * cardScale).dp,
                                        vertical = (3f * cardScale).dp,
                                    ),
                            )
                        }
                    }
                }
            }
        }
    }
}
