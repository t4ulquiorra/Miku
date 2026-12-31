package dev.anilbeesetti.nextplayer.feature.videopicker.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import dev.anilbeesetti.nextplayer.core.common.Utils
import dev.anilbeesetti.nextplayer.core.model.Folder
import dev.anilbeesetti.nextplayer.core.model.Video
import dev.anilbeesetti.nextplayer.core.model.isNew
import dev.anilbeesetti.nextplayer.core.ui.theme.BricolageGrotesque
import dev.anilbeesetti.nextplayer.core.ui.theme.JetBrainsMono
import dev.anilbeesetti.nextplayer.core.ui.theme.PrototypeInk
import dev.anilbeesetti.nextplayer.core.ui.theme.PrototypeInkPaper

private val SidePaneSubInk = Color(0xFFB7A983)
private val SidePaneTicketTop = Color(0xFFD6C8A1)
private val SidePaneTicketBot = Color(0xFFCBBD95)
private val SidePaneMetaInk = Color(0xFF6B5F3E)
private val SidePaneStampRed = Color(0xFFB5330F)

/**
 * Computes the right-hand video pane width from views3.html line 1310:
 * shown when window/available width >= 720dp, or (windowHeight < 520dp && availWidth >= 560dp).
 * Returns 0f when no pane should be shown.
 */
fun computeSidePaneWidthDp(
    availWidthDp: Float,
    windowHeightDp: Float,
): Float {
    val compact = windowHeightDp < 520f
    val split = (compact && availWidthDp >= 560f) || availWidthDp >= 720f
    if (!split) return 0f
    return when {
        availWidthDp < 640f -> (availWidthDp * 0.30f).coerceIn(170f, 200f)
        availWidthDp < 900f -> (availWidthDp * 0.36f).coerceIn(236f, 330f)
        else -> (availWidthDp * 0.30f).coerceIn(280f, 400f)
    }
}

private class SidePaneTicketShape(
    private val cornerRadius: Dp,
    private val stubWidth: Dp,
    private val notchRadius: Dp,
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val rPx = with(density) { cornerRadius.toPx() }
        val seamX = with(density) { stubWidth.toPx() }
        val notchPx = with(density) { notchRadius.toPx() }
        val base = Path().apply {
            addRoundRect(RoundRect(0f, 0f, size.width, size.height, CornerRadius(rPx, rPx)))
        }
        val notches = Path().apply {
            addOval(Rect(center = Offset(seamX, 0f), radius = notchPx))
            addOval(Rect(center = Offset(seamX, size.height), radius = notchPx))
        }
        return Outline.Generic(Path().apply { op(base, notches, PathOperation.Difference) })
    }
}

private fun Video.resolutionBadge(): String? {
    val h = if (videoStream != null && videoStream!!.frameHeight > 0) videoStream!!.frameHeight else height
    return when {
        h >= 2160 -> "4K"
        h >= 1440 -> "1440p"
        h >= 1080 -> "1080p"
        h >= 720 -> "720p"
        h >= 480 -> "480p"
        else -> null
    }
}

/**
 * Right-hand video list pane shown beside the Crate stack (views3.html #vp, .vtk).
 * Displays paper ticket rows for the front folder's videos, sitting transparently over the desk.
 */
@Composable
fun CrateSideVideoPane(
    folder: Folder,
    videos: List<Video>,
    paneWidth: Dp,
    showDuration: Boolean,
    newVideoThresholdDays: Int,
    topReserved: Dp,
    bottomReserved: Dp,
    onVideoClick: (Video) -> Unit,
    modifier: Modifier = Modifier,
) {
    val vpf = (paneWidth.value / 23f).coerceIn(10.5f, 15f)
    val showNewBadge = paneWidth > 210.dp
    val showResolution = paneWidth > 260.dp

    val countText = "${folder.videosCount} ${if (folder.videosCount == 1) "VIDEO" else "VIDEOS"}"
    val headerMeta = if (showDuration && folder.totalDuration > 0L) {
        "$countText · ${Utils.formatDurationMillis(folder.totalDuration)}"
    } else {
        countText
    }
    val moreCount = (folder.videosCount - videos.size).coerceAtLeast(0)

    val stubWidth = (vpf * 2.9f).dp
    val ticketShape = remember(stubWidth, vpf) {
        SidePaneTicketShape(
            cornerRadius = (vpf * 0.25f).dp,
            stubWidth = stubWidth,
            notchRadius = (vpf * 0.38f).dp,
        )
    }

    Column(
        modifier = modifier
            .width(paneWidth)
            .fillMaxHeight()
            .padding(top = topReserved),
    ) {
        // Header (.vh)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = (vpf * 1.1f).dp,
                    end = (vpf * 1.1f).dp,
                    top = (vpf * 0.9f).dp,
                    bottom = (vpf * 0.5f).dp,
                ),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = folder.name,
                color = PrototypeInk,
                fontFamily = BricolageGrotesque,
                fontWeight = FontWeight.ExtraBold,
                fontSize = (vpf * 1.5f).coerceAtLeast(14f).sp,
                lineHeight = (vpf * 1.6f).coerceAtLeast(16f).sp,
                letterSpacing = (-0.01).em,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = headerMeta,
                color = SidePaneSubInk,
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.Medium,
                fontSize = (vpf * 0.72f).coerceAtLeast(10f).sp,
                letterSpacing = 0.14.em,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        // Scrollable ticket rows (.vs)
        LazyColumn(
            contentPadding = PaddingValues(
                start = (vpf * 0.7f).dp,
                end = (vpf * 0.8f).dp,
                top = (vpf * 0.4f).dp,
                bottom = bottomReserved + (vpf * 1.2f).dp,
            ),
            verticalArrangement = Arrangement.spacedBy((vpf * 0.6f).dp),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            itemsIndexed(
                items = videos,
                key = { _, v -> v.uriString },
            ) { index, video ->
                val isNew = remember(video.uriString, video.dateAdded, video.lastPlayedAt, newVideoThresholdDays) {
                    video.isNew(thresholdDays = newVideoThresholdDays)
                }
                val durText = if (video.duration > 0L) Utils.formatDurationMillis(video.duration) else "--:--"
                val resText = if (showResolution) video.resolutionBadge() else null
                val metaLine = if (resText != null) "$durText · $resText" else durText

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min)
                        .heightIn(min = maxOf(44.dp, (vpf * 3.5f).dp))
                        .shadow(2.dp, ticketShape)
                        .clip(ticketShape)
                        .background(Brush.verticalGradient(listOf(SidePaneTicketTop, SidePaneTicketBot)))
                        .clickable { onVideoClick(video) },
                ) {
                    // Number stub (.vn)
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .width(stubWidth)
                            .fillMaxHeight()
                            .drawBehind {
                                val dash = 3.dp.toPx()
                                drawLine(
                                    color = PrototypeInkPaper.copy(alpha = 0.4f),
                                    start = Offset(size.width, 6.dp.toPx()),
                                    end = Offset(size.width, size.height - 6.dp.toPx()),
                                    strokeWidth = maxOf(1.dp.toPx(), (vpf * 0.12f).dp.toPx()),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, dash)),
                                )
                            },
                    ) {
                        Text(
                            text = (index + 1).toString().padStart(2, '0'),
                            color = if (isNew) SidePaneStampRed else PrototypeInkPaper,
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.Bold,
                            fontSize = (vpf * 0.92f).coerceAtLeast(10f).sp,
                            maxLines = 1,
                        )
                    }

                    // Title + duration/res (.vx)
                    Column(
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = (vpf * 0.7f).dp, vertical = (vpf * 0.45f).dp),
                    ) {
                        Text(
                            text = video.displayName,
                            color = PrototypeInkPaper,
                            fontFamily = BricolageGrotesque,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = vpf.coerceAtLeast(11f).sp,
                            lineHeight = (vpf * 1.2f).coerceAtLeast(13f).sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = metaLine,
                            color = SidePaneMetaInk,
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = (vpf * 0.75f).coerceAtLeast(10f).sp,
                            lineHeight = (vpf * 0.98f).coerceAtLeast(12f).sp,
                            letterSpacing = 0.08.em,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    // Optional tilted NEW stamp (.vw)
                    if (isNew && showNewBadge) {
                        Box(
                            modifier = Modifier
                                .padding(end = (vpf * 0.7f).dp)
                                .rotate(-3f)
                                .border(
                                    width = 1.2.dp,
                                    color = SidePaneStampRed,
                                    shape = RoundedCornerShape(2.dp),
                                )
                                .padding(horizontal = 5.dp, vertical = 2.dp),
                        ) {
                            Text(
                                text = "NEW",
                                color = SidePaneStampRed,
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                letterSpacing = 0.14.em,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            if (moreCount > 0 && videos.isNotEmpty()) {
                item(key = "vmore") {
                    Text(
                        text = "+ $moreCount MORE",
                        color = SidePaneSubInk,
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = (vpf * 0.75f).coerceAtLeast(10f).sp,
                        letterSpacing = 0.14.em,
                        modifier = Modifier.padding(horizontal = (vpf * 0.4f).dp, vertical = (vpf * 0.5f).dp),
                    )
                }
            }
        }
    }
}
