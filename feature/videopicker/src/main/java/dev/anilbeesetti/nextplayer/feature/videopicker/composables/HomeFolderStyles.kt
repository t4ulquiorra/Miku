package dev.anilbeesetti.nextplayer.feature.videopicker.composables

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.exponentialDecay
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import coil3.compose.AsyncImage
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import dev.anilbeesetti.nextplayer.core.common.Utils
import dev.anilbeesetti.nextplayer.core.model.ApplicationPreferences
import dev.anilbeesetti.nextplayer.core.model.Folder
import dev.anilbeesetti.nextplayer.core.ui.components.CrateCardVideoPreview
import dev.anilbeesetti.nextplayer.core.ui.designsystem.NextIcons
import dev.anilbeesetti.nextplayer.core.ui.theme.BricolageGrotesque
import dev.anilbeesetti.nextplayer.core.ui.theme.BricolageGrotesqueCondensed
import dev.anilbeesetti.nextplayer.core.ui.theme.JetBrainsMono
import dev.anilbeesetti.nextplayer.core.ui.theme.LocalAppAccent
import dev.anilbeesetti.nextplayer.core.ui.theme.PrototypeInk
import dev.anilbeesetti.nextplayer.core.ui.theme.PrototypeInkPaper
import dev.anilbeesetti.nextplayer.feature.videopicker.state.SelectionManager
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sign
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

private val HomeFolderPapers = listOf(
    Color(0xFFD9CBA6),
    Color(0xFFD2C39A),
    Color(0xFFCBB98E),
    Color(0xFFC4B387),
)
private val HomeDarkTop = Color(0xFF201B13)
private val HomeDarkBot = Color(0xFF16130E)
private val HomePocketFrontTop = Color(0xFF26211A)
private val HomePocketFrontBot = Color(0xFF171410)
private val HomeDarkBorder = Color(0xFF3A3222)
private val HomeMutedInk = Color(0xFFA39A82)
private val HomeDimInk = Color(0xFF6B6350)
private val HomeRowFarInk = Color(0xFF4A4333)
private val HomeRowAdjInk = Color(0xFF8A7F62)
private val HomeStubDashColor = Color(0xFF4A4130)
private val HomeThumbBg = Color(0xFF14100B)
private val HomeOpenButtonShadow = Color(0xFF7A2A12)

private fun computeWindowScale(windowW: Dp, windowH: Dp): Float =
    (1f + (min(windowW.value, windowH.value) - 412f) / 412f * 0.6f).coerceIn(1f, 1.9f)

private fun formatFolderIndex(index: Int): String =
    (index + 1).toString().padStart(2, '0')

private fun formatVideoCount(count: Int): String =
    if (count == 1) "1 VIDEO" else "$count VIDEOS"

private fun formatFolderMeta(
    folder: Folder,
    showDuration: Boolean,
): String {
    val countPart = formatVideoCount(folder.videosCount)
    return if (showDuration && folder.totalDuration > 0L) {
        "$countPart · ${Utils.formatDurationMillis(folder.totalDuration)}"
    } else {
        countPart
    }
}

private fun SelectionManager.isFolderSelected(folder: Folder): Boolean =
    selectionItems.any { it.id == folder.path }

@Composable
private fun rememberRailGapStartPadding(hasRail: Boolean, sc: Float): Dp =
    if (hasRail) (16f * sc + 8f).dp else 12.dp

/** Renders a thumbnail at exact tile pixel dimensions, with a play watermark when empty. */
@Composable
private fun FolderThumbImage(
    uriString: String?,
    widthDp: Dp,
    heightDp: Dp,
    modifier: Modifier = Modifier,
    showPlayWatermark: Boolean = true,
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val widthPx = with(density) { widthDp.roundToPx().coerceAtLeast(1) }
    val heightPx = with(density) { heightDp.roundToPx().coerceAtLeast(1) }

    Box(
        modifier = modifier.background(HomeThumbBg),
        contentAlignment = Alignment.Center,
    ) {
        if (uriString != null) {
            val request = remember(uriString, widthPx, heightPx) {
                ImageRequest.Builder(context)
                    .data(uriString)
                    .size(widthPx, heightPx)
                    .memoryCachePolicy(CachePolicy.ENABLED)
                    .diskCachePolicy(CachePolicy.ENABLED)
                    .build()
            }
            AsyncImage(
                model = request,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else if (showPlayWatermark) {
            Canvas(modifier = Modifier.size(22.dp)) {
                val r = size.minDimension / 2f
                drawCircle(
                    color = HomeMutedInk.copy(alpha = 0.28f),
                    radius = r - 1.dp.toPx(),
                    style = Stroke(width = 1.4.dp.toPx()),
                )
                val tri = Path().apply {
                    val cx = size.width * 0.54f
                    val cy = size.height * 0.5f
                    val arm = r * 0.42f
                    moveTo(cx - arm * 0.65f, cy - arm)
                    lineTo(cx + arm * 0.95f, cy)
                    lineTo(cx - arm * 0.65f, cy + arm)
                    close()
                }
                drawPath(tri, color = HomeMutedInk.copy(alpha = 0.28f))
            }
        }
    }
}

@Composable
private fun NewStampBadge(
    newVideosCount: Int,
    accentColor: Color,
    modifier: Modifier = Modifier,
    rotationDeg: Float = 5f,
    fontSizeSp: Float = 9f,
) {
    if (newVideosCount <= 0) return
    Box(
        modifier = modifier
            .rotate(rotationDeg)
            .clip(RoundedCornerShape(3.dp))
            .background(accentColor)
            .padding(horizontal = 5.dp, vertical = 2.dp),
    ) {
        Text(
            text = "$newVideosCount NEW",
            color = Color.White,
            fontFamily = JetBrainsMono,
            fontWeight = FontWeight.Bold,
            fontSize = fontSizeSp.sp,
            letterSpacing = 0.06.em,
            maxLines = 1,
        )
    }
}

@Composable
private fun IndexCornerBadge(
    index: Int,
    isLastPlayed: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(3.dp))
            .background(if (isLastPlayed) accentColor else Color.Black.copy(alpha = 0.68f))
            .padding(horizontal = 5.dp, vertical = 2.dp),
    ) {
        Text(
            text = formatFolderIndex(index),
            color = Color.White,
            fontFamily = JetBrainsMono,
            fontWeight = FontWeight.Medium,
            fontSize = 9.sp,
            maxLines = 1,
        )
    }
}

@Composable
private fun SelectionCheckPill(
    isSelected: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    if (!isSelected) return
    Box(
        modifier = modifier
            .size(22.dp)
            .clip(CircleShape)
            .background(accentColor)
            .border(1.5.dp, Color.White, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = NextIcons.Check,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(14.dp),
        )
    }
}

private val HomeKeyCream = Color(0xFFD9CBA6)
private val HomeKeyShadow = Color(0xFF8D7F58)
private val HomeKeyHoleDark = Color(0xFF0D0C0A)
private val HomeKeyStampRed = Color(0xFFC23A12)
private val HomeRowIndexInk = Color(0xFF5E5640)

@Composable
private fun OpenKeyButton(
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    label: String = "OPEN",
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val shape = RoundedCornerShape(topStart = 4.dp, topEnd = 9.dp, bottomEnd = 9.dp, bottomStart = 4.dp)
    val startPad = if (compact) 30.dp else 32.dp
    val endPad = if (compact) 13.dp else 18.dp
    val vPad = if (compact) 9.dp else 11.dp
    val fontSize = if (compact) 12.sp else 13.sp
    val lipDp = if (pressed) 1.dp else 3.dp
    val pressOffsetY = if (pressed) 2.dp else 0.dp

    Box(
        modifier = modifier
            .graphicsLayer {
                rotationZ = -1.5f
                translationY = pressOffsetY.toPx()
            }
            .defaultMinSize(minHeight = 44.dp)
            .clip(shape)
            .background(HomeKeyShadow)
            .padding(bottom = lipDp)
            .clip(shape)
            .background(HomeKeyCream)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .drawBehind {
                val holeCenter = Offset(15.dp.toPx(), size.height / 2f)
                drawCircle(
                    color = PrototypeInkPaper.copy(alpha = 0.4f),
                    radius = 4.8.dp.toPx(),
                    center = holeCenter,
                )
                drawCircle(
                    color = HomeKeyHoleDark,
                    radius = 3.4.dp.toPx(),
                    center = holeCenter,
                )
            }
            .padding(start = startPad, end = endPad, top = vPad, bottom = vPad),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            Text(
                text = label.uppercase(),
                color = PrototypeInkPaper,
                fontFamily = BricolageGrotesque,
                fontWeight = FontWeight.ExtraBold,
                fontSize = fontSize,
                letterSpacing = 0.16.em,
                maxLines = 1,
            )
            Text(
                text = "▸",
                color = HomeKeyStampRed,
                fontSize = (fontSize.value * 1.15f).sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
        }
    }
}

private class TicketNotchedShape(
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
        val seamX = size.width - with(density) { stubWidth.toPx() }
        val notchPx = with(density) { notchRadius.toPx() }
        val base = Path().apply {
            addRoundRect(RoundRect(0f, 0f, size.width, size.height, CornerRadius(rPx, rPx)))
        }
        val notches = Path().apply {
            addOval(Rect(center = Offset(seamX, 0f), radius = notchPx))
            addOval(Rect(center = Offset(seamX, size.height), radius = notchPx))
        }
        val result = Path().apply { op(base, notches, PathOperation.Difference) }
        return Outline.Generic(result)
    }
}

/**
 * Tickets folder style (`R.tickets` in views3.html): scrolling responsive grid of horizontal ticket cards.
 */
@Composable
fun HomeTicketsView(
    folders: List<Folder>,
    initialIndex: Int,
    preferences: ApplicationPreferences,
    lastPlayedFolderPath: String?,
    previewsForFolder: (Folder) -> List<CrateCardVideoPreview>,
    topReserved: Dp,
    bottomReserved: Dp,
    hasRail: Boolean,
    selectionManager: SelectionManager,
    onRequestPreviews: (List<String>) -> Unit,
    onSettledFolderPath: (String) -> Unit,
    onOpenFolder: (Folder) -> Unit,
    modifier: Modifier = Modifier,
) {
    val accentColor = LocalAppAccent.current.color
    val gridState = rememberLazyGridState(
        initialFirstVisibleItemIndex = initialIndex.coerceIn(0, (folders.size - 1).coerceAtLeast(0)),
    )

    LaunchedEffect(gridState, folders) {
        snapshotFlow {
            gridState.layoutInfo.visibleItemsInfo.mapNotNull { info ->
                folders.getOrNull(info.index)?.path
            }
        }
            .distinctUntilChanged()
            .collect { visiblePaths ->
                if (visiblePaths.isNotEmpty()) {
                    onRequestPreviews(visiblePaths)
                }
            }
    }

    LaunchedEffect(gridState, folders) {
        snapshotFlow { gridState.firstVisibleItemIndex }
            .distinctUntilChanged()
            .collect { idx ->
                folders.getOrNull(idx)?.let { onSettledFolderPath(it.path) }
            }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val sc = computeWindowScale(maxWidth, maxHeight)
        val narrow = maxWidth < 560.dp
        val startPad = rememberRailGapStartPadding(hasRail, sc)
        val minColWidth = if (preferences.showThumbnailField) 520.dp else 360.dp

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = minColWidth),
            state = gridState,
            contentPadding = PaddingValues(
                start = startPad,
                end = 12.dp,
                top = topReserved + 10.dp,
                bottom = bottomReserved + 16.dp,
            ),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            itemsIndexed(
                items = folders,
                key = { _, f -> f.path },
            ) { index, folder ->
                val isSelected = selectionManager.isFolderSelected(folder)
                val isLastPlayed = folder.path == lastPlayedFolderPath
                val previews = previewsForFolder(folder)
                TicketFolderCard(
                    folder = folder,
                    index = index,
                    narrow = narrow,
                    isLastPlayed = isLastPlayed,
                    isSelected = isSelected,
                    accentColor = accentColor,
                    showThumbnail = preferences.showThumbnailField,
                    showDuration = preferences.showFolderDurationField,
                    showPath = preferences.showPathField,
                    thumbUri = previews.firstOrNull()?.uriString,
                    onTap = {
                        if (selectionManager.isInSelectionMode) {
                            selectionManager.toggleFolderSelection(folder)
                        } else {
                            onSettledFolderPath(folder.path)
                            onOpenFolder(folder)
                        }
                    },
                    onLongPress = { selectionManager.toggleFolderSelection(folder) },
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TicketFolderCard(
    folder: Folder,
    index: Int,
    narrow: Boolean,
    isLastPlayed: Boolean,
    isSelected: Boolean,
    accentColor: Color,
    showThumbnail: Boolean,
    showDuration: Boolean,
    showPath: Boolean,
    thumbUri: String?,
    onTap: () -> Unit,
    onLongPress: () -> Unit,
) {
    val cardHeight = if (showThumbnail) {
        if (narrow) 92.dp else 112.dp
    } else {
        if (narrow) 64.dp else 72.dp
    }
    val thumbWidth = if (narrow) 118.dp else 186.dp
    val stubWidth = if (narrow) 68.dp else 96.dp
    val paperColor = HomeFolderPapers[index % HomeFolderPapers.size]
    val borderColor = when {
        isSelected -> accentColor
        isLastPlayed -> accentColor.copy(alpha = 0.65f)
        else -> HomeDarkBorder
    }
    val ticketShape = remember(stubWidth) {
        TicketNotchedShape(
            cornerRadius = 10.dp,
            stubWidth = stubWidth,
            notchRadius = 9.dp,
        )
    }
    val borderStrokeWidth = if (isSelected) 2.dp else 1.dp

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 5.dp, end = 4.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(cardHeight)
                .shadow(4.dp, ticketShape)
                .clip(ticketShape)
                .background(Brush.verticalGradient(listOf(HomeDarkTop, HomeDarkBot)))
                .combinedClickable(
                    onClick = onTap,
                    onLongClick = onLongPress,
                )
                .drawWithContent {
                    drawContent()
                    drawOutline(
                        outline = ticketShape.createOutline(size, layoutDirection, this),
                        color = borderColor,
                        style = Stroke(width = borderStrokeWidth.toPx()),
                    )
                },
        ) {
            if (showThumbnail) {
                Box(
                    modifier = Modifier
                        .width(thumbWidth)
                        .fillMaxHeight(),
                ) {
                    FolderThumbImage(
                        uriString = thumbUri,
                        widthDp = thumbWidth,
                        heightDp = cardHeight,
                        modifier = Modifier.fillMaxSize(),
                    )
                    IndexCornerBadge(
                        index = index,
                        isLastPlayed = isLastPlayed,
                        accentColor = accentColor,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(6.dp),
                    )
                    SelectionCheckPill(
                        isSelected = isSelected,
                        accentColor = accentColor,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(6.dp),
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(
                        horizontal = if (showThumbnail) (if (narrow) 10.dp else 14.dp) else 14.dp,
                        vertical = if (showThumbnail) (if (narrow) 9.dp else 12.dp) else (if (narrow) 6.dp else 10.dp),
                    ),
                verticalArrangement = if (showThumbnail) {
                    Arrangement.SpaceBetween
                } else {
                    Arrangement.spacedBy(4.dp, Alignment.CenterVertically)
                },
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (!showThumbnail) {
                        IndexCornerBadge(
                            index = index,
                            isLastPlayed = isLastPlayed,
                            accentColor = accentColor,
                        )
                    }
                    val titleSizeSp = if (showThumbnail) {
                        if (narrow) 15.sp else 19.sp
                    } else {
                        if (narrow) 14.5.sp else 17.sp
                    }
                    Text(
                        text = folder.name,
                        color = PrototypeInk,
                        fontFamily = BricolageGrotesque,
                        fontWeight = FontWeight.Bold,
                        fontSize = titleSizeSp,
                        lineHeight = titleSizeSp * 1.15f,
                        letterSpacing = (-0.02).em,
                        maxLines = if (showThumbnail) 2 else 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = formatFolderMeta(folder, showDuration).uppercase(),
                        color = HomeMutedInk,
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.Normal,
                        fontSize = 10.sp,
                        letterSpacing = 0.10.em,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (showPath) {
                        Text(
                            text = folder.path.uppercase(),
                            color = HomeDimInk,
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.Normal,
                            fontSize = 10.sp,
                            letterSpacing = 0.10.em,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .width(stubWidth)
                    .fillMaxHeight()
                    .background(paperColor)
                    .drawBehind {
                        val dashPx = 4.dp.toPx()
                        val gapPx = 4.dp.toPx()
                        drawLine(
                            color = HomeStubDashColor,
                            start = Offset(1.dp.toPx(), 10.dp.toPx()),
                            end = Offset(1.dp.toPx(), size.height - 10.dp.toPx()),
                            strokeWidth = 2.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(dashPx, gapPx)),
                        )
                    }
                    .padding(horizontal = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = folder.videosCount.toString(),
                        color = PrototypeInkPaper,
                        fontFamily = BricolageGrotesque,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = if (narrow) 23.sp else 30.sp,
                        lineHeight = if (narrow) 23.sp else 30.sp,
                        letterSpacing = (-0.04).em,
                        maxLines = 1,
                    )
                    Text(
                        text = if (folder.videosCount == 1) "VIDEO" else "VIDEOS",
                        color = PrototypeInkPaper.copy(alpha = 0.65f),
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.Medium,
                        fontSize = 8.5.sp,
                        letterSpacing = 0.12.em,
                        maxLines = 1,
                    )
                }
            }
        }

        NewStampBadge(
            newVideosCount = folder.newVideosCount,
            accentColor = accentColor,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 2.dp, y = (-4).dp),
        )
    }
}

/**
 * Index folder style (`R.index` in views3.html): bold index rows paired with a preview stage.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeIndexView(
    folders: List<Folder>,
    initialIndex: Int,
    preferences: ApplicationPreferences,
    lastPlayedFolderPath: String?,
    previewsForFolder: (Folder) -> List<CrateCardVideoPreview>,
    topReserved: Dp,
    bottomReserved: Dp,
    hasRail: Boolean,
    selectionManager: SelectionManager,
    onRequestPreviews: (List<String>) -> Unit,
    onSettledFolderPath: (String) -> Unit,
    onOpenFolder: (Folder) -> Unit,
    modifier: Modifier = Modifier,
) {
    val accentColor = LocalAppAccent.current.color
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val safeInitial = initialIndex.coerceIn(0, (folders.size - 1).coerceAtLeast(0))
    val scrollAnim = remember { Animatable(0f) }
    var listHeightPx by remember { mutableIntStateOf(0) }
    var lightLineYPx by remember { mutableFloatStateOf(-1f) }
    var userMoved by remember { mutableStateOf(false) }
    var isPointerDown by remember { mutableStateOf(false) }
    var flingJob by remember { mutableStateOf<Job?>(null) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .padding(top = topReserved, bottom = bottomReserved),
    ) {
        val availW = maxWidth
        val availH = maxHeight
        val sc = computeWindowScale(availW, availH)
        val compact = availH < 440.dp
        val narrow = availW < 560.dp
        val stacked = availW < 600.dp || availW <= availH || compact
        val startPad = rememberRailGapStartPadding(hasRail, sc)

        val rowHeight = if (stacked) {
            if (narrow) 40.dp else (availH / 16f).coerceIn(44.dp, 56.dp)
        } else {
            (availH / 9.2f).coerceIn(44.dp, 64.dp)
        }
        val rhPx = with(density) { rowHeight.toPx() }.coerceAtLeast(1f)
        val maxScroll = ((folders.size - 1).coerceAtLeast(0) * rhPx)
        val defaultRatio = if (stacked) 0.30f else 0.34f
        val rowFontSize = (rowHeight.value * 0.76f).sp
        val decay = remember { exponentialDecay<Float>(frictionMultiplier = 1.6f) }

        val focusedIndex by remember(folders.size, rhPx) {
            derivedStateOf {
                (scrollAnim.value / rhPx).roundToInt().coerceIn(0, (folders.size - 1).coerceAtLeast(0))
            }
        }
        val focusedFolder = folders.getOrNull(focusedIndex) ?: folders.firstOrNull() ?: return@BoxWithConstraints
        val previews = previewsForFolder(focusedFolder)

        LaunchedEffect(focusedIndex, folders) {
            val paths = (-1..2).mapNotNull { offset ->
                folders.getOrNull(focusedIndex + offset)?.path
            }
            if (paths.isNotEmpty()) onRequestPreviews(paths)
            folders.getOrNull(focusedIndex)?.let { onSettledFolderPath(it.path) }
        }

        // Keep bounds updated and place initialIndex on the light line until the user interacts
        LaunchedEffect(listHeightPx, stacked, folders.size, rhPx) {
            scrollAnim.updateBounds(lowerBound = 0f, upperBound = maxScroll)
            if (listHeightPx > 0) {
                if (!userMoved) {
                    lightLineYPx = max(rhPx / 2f, listHeightPx * defaultRatio)
                    scrollAnim.snapTo((safeInitial * rhPx).coerceIn(0f, maxScroll))
                } else {
                    val maxL = max(rhPx / 2f, listHeightPx - rhPx / 2f)
                    lightLineYPx = lightLineYPx.coerceIn(rhPx / 2f, maxL)
                    if (scrollAnim.value > maxScroll) {
                        scrollAnim.snapTo(maxScroll)
                    }
                }
            }
        }

        val rowList: @Composable (Modifier) -> Unit = { listModifier ->
            Box(
                modifier = listModifier
                    .clipToBounds()
                    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                    .drawWithContent {
                        drawContent()
                        drawRect(
                            brush = Brush.verticalGradient(
                                0.00f to Color.Transparent,
                                0.13f to Color.Black,
                                0.93f to Color.Black,
                                1.00f to Color.Transparent,
                            ),
                            blendMode = BlendMode.DstIn,
                        )
                    }
                    .onSizeChanged { listHeightPx = it.height }
                    .pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent(PointerEventPass.Initial)
                                val anyDown = event.changes.any { it.pressed }
                                if (anyDown && !isPointerDown) {
                                    isPointerDown = true
                                    flingJob?.cancel()
                                    scope.launch { scrollAnim.stop() }
                                } else if (!anyDown && isPointerDown) {
                                    isPointerDown = false
                                }
                            }
                        }
                    }
                    .draggable(
                        orientation = Orientation.Vertical,
                        state = rememberDraggableState { delta ->
                            userMoved = true
                            flingJob?.cancel()
                            val next = (scrollAnim.value - delta).coerceIn(0f, maxScroll)
                            scope.launch { scrollAnim.snapTo(next) }
                        },
                        onDragStopped = { velocity ->
                            userMoved = true
                            flingJob?.cancel()
                            flingJob = scope.launch {
                                if (abs(velocity) > 50f) {
                                    scrollAnim.animateDecay(-velocity, decay)
                                }
                                if (!isPointerDown) {
                                    val targetIdx = (scrollAnim.value / rhPx).roundToInt()
                                        .coerceIn(0, (folders.size - 1).coerceAtLeast(0))
                                    val target = targetIdx * rhPx
                                    val d = abs(target - scrollAnim.value)
                                    if (d >= 1f) {
                                        val dur = min(200, (70 + d * 1.4f).toInt()).coerceAtLeast(70)
                                        scrollAnim.animateTo(
                                            targetValue = target,
                                            animationSpec = tween(
                                                durationMillis = dur,
                                                easing = CubicBezierEasing(0.33f, 1f, 0.68f, 1f),
                                            ),
                                        )
                                    }
                                }
                            }
                        },
                    ),
            ) {
                if (listHeightPx > 0) {
                    val activeL = if (lightLineYPx > 0f) {
                        lightLineYPx
                    } else {
                        max(rhPx / 2f, listHeightPx * defaultRatio)
                    }
                    val topOffset = (activeL - rhPx / 2f) - scrollAnim.value
                    val firstVis = ((-topOffset - rhPx) / rhPx).toInt().coerceIn(0, (folders.size - 1).coerceAtLeast(0))
                    val lastVis = ((listHeightPx - topOffset + rhPx) / rhPx).toInt().coerceIn(0, (folders.size - 1).coerceAtLeast(0))

                    for (index in firstVis..lastVis) {
                        val folder = folders[index]
                        key(folder.path) {
                            val yPx = (topOffset + index * rhPx).roundToInt()
                            val isFocused = index == focusedIndex
                            val dist = abs(index - focusedIndex)
                            val isSelected = selectionManager.isFolderSelected(folder)
                            val isLastPlayed = folder.path == lastPlayedFolderPath
                            val rowColor = when {
                                isSelected -> accentColor
                                isFocused -> PrototypeInk
                                dist == 1 -> HomeRowAdjInk
                                else -> HomeRowFarInk
                            }
                            val metaColor = if (isFocused || isLastPlayed) accentColor else HomeRowIndexInk
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(rowHeight)
                                    .offset { IntOffset(0, yPx) }
                                    .combinedClickable(
                                        onClick = {
                                            if (selectionManager.isInSelectionMode) {
                                                selectionManager.toggleFolderSelection(folder)
                                            } else if (focusedIndex == index) {
                                                onOpenFolder(folder)
                                            } else {
                                                flingJob?.cancel()
                                                userMoved = true
                                                val curCenterY = activeL + (index * rhPx - scrollAnim.value)
                                                val maxL = max(rhPx / 2f, listHeightPx - rhPx / 2f)
                                                lightLineYPx = curCenterY.coerceIn(rhPx / 2f, maxL)
                                                scope.launch {
                                                    scrollAnim.snapTo((index * rhPx).coerceIn(0f, maxScroll))
                                                }
                                            }
                                        },
                                        onLongClick = { selectionManager.toggleFolderSelection(folder) },
                                    )
                                    .padding(horizontal = 4.dp),
                            ) {
                                Text(
                                    text = formatFolderIndex(index),
                                    color = metaColor,
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = if (narrow) 10.sp else 11.sp,
                                    letterSpacing = 0.08.em,
                                    modifier = Modifier.width(30.dp),
                                )
                                Text(
                                    text = folder.name.uppercase(),
                                    color = rowColor,
                                    fontFamily = BricolageGrotesqueCondensed,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = rowFontSize,
                                    lineHeight = rowHeight.value.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false),
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = folder.videosCount.toString().padStart(2, '0'),
                                    color = if (isFocused) accentColor else HomeRowIndexInk,
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = if (narrow) 10.sp else 11.sp,
                                    letterSpacing = 0.08.em,
                                    modifier = Modifier.offset(y = (-5).dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        if (stacked) {
            val stageHeight = if (compact) {
                (availH * 0.44f).coerceIn(130.dp, 210.dp)
            } else {
                (availH * 0.36f).coerceIn(180.dp, 310.dp)
            }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = startPad, end = 12.dp, top = 8.dp),
            ) {
                IndexHeroStage(
                    folder = focusedFolder,
                    index = focusedIndex,
                    previews = previews,
                    showThumbnail = preferences.showThumbnailField,
                    showDuration = preferences.showFolderDurationField,
                    isLastPlayed = focusedFolder.path == lastPlayedFolderPath,
                    isSelected = selectionManager.isFolderSelected(focusedFolder),
                    accentColor = accentColor,
                    onTap = {
                        if (selectionManager.isInSelectionMode) {
                            selectionManager.toggleFolderSelection(focusedFolder)
                        } else {
                            onOpenFolder(focusedFolder)
                        }
                    },
                    onLongPress = { selectionManager.toggleFolderSelection(focusedFolder) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(stageHeight),
                )
                Spacer(Modifier.height(8.dp))
                rowList(Modifier.weight(1f).fillMaxWidth())
            }
        } else {
            val stageWidth = (availW * 0.42f).coerceIn(290.dp, 500.dp)
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = startPad, end = 14.dp, top = 10.dp, bottom = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                rowList(Modifier.weight(1f).fillMaxHeight())
                IndexWideStage(
                    folder = focusedFolder,
                    index = focusedIndex,
                    previews = previews,
                    showThumbnail = preferences.showThumbnailField,
                    showDuration = preferences.showFolderDurationField,
                    compact = compact,
                    isLastPlayed = focusedFolder.path == lastPlayedFolderPath,
                    isSelected = selectionManager.isFolderSelected(focusedFolder),
                    accentColor = accentColor,
                    stageWidth = stageWidth,
                    onTap = {
                        if (selectionManager.isInSelectionMode) {
                            selectionManager.toggleFolderSelection(focusedFolder)
                        } else {
                            onOpenFolder(focusedFolder)
                        }
                    },
                    onLongPress = { selectionManager.toggleFolderSelection(focusedFolder) },
                    modifier = Modifier
                        .width(stageWidth)
                        .fillMaxHeight(),
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun IndexHeroStage(
    folder: Folder,
    index: Int,
    previews: List<CrateCardVideoPreview>,
    showThumbnail: Boolean,
    showDuration: Boolean,
    isLastPlayed: Boolean,
    isSelected: Boolean,
    accentColor: Color,
    onTap: () -> Unit,
    onLongPress: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(
        modifier = modifier
            .shadow(6.dp, RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .background(Brush.verticalGradient(listOf(HomeDarkTop, HomeDarkBot)))
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) accentColor else HomeDarkBorder,
                shape = RoundedCornerShape(12.dp),
            )
            .combinedClickable(onClick = onTap, onLongClick = onLongPress),
    ) {
        if (showThumbnail) {
            FolderThumbImage(
                uriString = previews.firstOrNull()?.uriString,
                widthDp = maxWidth,
                heightDp = maxHeight,
                modifier = Modifier.fillMaxSize(),
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Black.copy(alpha = 0.15f),
                        0.45f to Color.Black.copy(alpha = 0.35f),
                        1.0f to Color.Black.copy(alpha = 0.88f),
                    ),
                ),
        )
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IndexCornerBadge(index = index, isLastPlayed = isLastPlayed, accentColor = accentColor)
            NewStampBadge(newVideosCount = folder.newVideosCount, accentColor = accentColor)
            SelectionCheckPill(isSelected = isSelected, accentColor = accentColor)
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = folder.videosCount.toString().padStart(2, '0'),
                    color = HomeFolderPapers[index % HomeFolderPapers.size],
                    fontFamily = BricolageGrotesque,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 34.sp,
                    lineHeight = 29.sp,
                    letterSpacing = (-0.05).em,
                )
                Text(
                    text = folder.name,
                    color = PrototypeInk,
                    fontFamily = BricolageGrotesque,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    lineHeight = 19.2.sp,
                    letterSpacing = (-0.01).em,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = formatFolderMeta(folder, showDuration).uppercase(),
                    color = HomeMutedInk,
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.Medium,
                    fontSize = 10.5.sp,
                    letterSpacing = 0.10.em,
                    maxLines = 1,
                )
            }
            Spacer(Modifier.width(10.dp))
            OpenKeyButton(accentColor = accentColor, onClick = onTap, compact = true)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun IndexWideStage(
    folder: Folder,
    index: Int,
    previews: List<CrateCardVideoPreview>,
    showThumbnail: Boolean,
    showDuration: Boolean,
    compact: Boolean,
    isLastPlayed: Boolean,
    isSelected: Boolean,
    accentColor: Color,
    stageWidth: Dp,
    onTap: () -> Unit,
    onLongPress: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .shadow(6.dp, RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .background(Brush.verticalGradient(listOf(HomeDarkTop, HomeDarkBot)))
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) accentColor else HomeDarkBorder,
                shape = RoundedCornerShape(12.dp),
            )
            .combinedClickable(onClick = onTap, onLongClick = onLongPress)
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        if (showThumbnail) {
            val mainThumbH = (stageWidth * 0.54f).coerceIn(110.dp, 220.dp)
            val hasPieces = !compact && folder.videosCount >= 2 && previews.size >= 2
            val showLeftPrint = !compact && folder.videosCount >= 3 && previews.size >= 3
            val rightThumbUri = if (previews.size >= 3) previews[2].uriString else previews.getOrNull(1)?.uriString
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(mainThumbH + if (hasPieces) 44.dp else 0.dp),
            ) {
                FolderThumbImage(
                    uriString = previews.firstOrNull()?.uriString,
                    widthDp = stageWidth,
                    heightDp = mainThumbH,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(mainThumbH)
                        .shadow(12.dp, RoundedCornerShape(4.dp))
                        .clip(RoundedCornerShape(4.dp))
                        .border(1.dp, HomeDarkBorder, RoundedCornerShape(4.dp)),
                )
                if (showLeftPrint) {
                    val f2W = stageWidth * 0.44f
                    val f2H = f2W * 0.56f
                    val paperFrame = HomeFolderPapers[(index + 1) % HomeFolderPapers.size]
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .offset(x = (-6).dp, y = 0.dp)
                            .rotate(-3f)
                            .shadow(10.dp, RoundedCornerShape(3.dp))
                            .clip(RoundedCornerShape(3.dp))
                            .background(paperFrame)
                            .padding(start = 5.dp, end = 5.dp, top = 5.dp, bottom = 14.dp),
                    ) {
                        FolderThumbImage(
                            uriString = previews[1].uriString,
                            widthDp = f2W,
                            heightDp = f2H,
                            modifier = Modifier
                                .width(f2W)
                                .height(f2H)
                                .clip(RoundedCornerShape(2.dp)),
                        )
                    }
                }
                if (hasPieces && rightThumbUri != null) {
                    val f3W = stageWidth * 0.38f
                    val f3H = f3W * 0.56f
                    FolderThumbImage(
                        uriString = rightThumbUri,
                        widthDp = f3W,
                        heightDp = f3H,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .offset(x = (-4).dp, y = 6.dp)
                            .width(f3W)
                            .height(f3H)
                            .rotate(2f)
                            .shadow(10.dp, RoundedCornerShape(3.dp))
                            .clip(RoundedCornerShape(3.dp))
                            .border(1.dp, HomeDarkBorder, RoundedCornerShape(3.dp)),
                    )
                }
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    IndexCornerBadge(index = index, isLastPlayed = isLastPlayed, accentColor = accentColor)
                    SelectionCheckPill(isSelected = isSelected, accentColor = accentColor)
                }
                NewStampBadge(
                    newVideosCount = folder.newVideosCount,
                    accentColor = accentColor,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp),
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = folder.videosCount.toString().padStart(2, '0'),
                    color = HomeFolderPapers[index % HomeFolderPapers.size],
                    fontFamily = BricolageGrotesque,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 48.sp,
                    lineHeight = 41.sp,
                    letterSpacing = (-0.05).em,
                )
                OpenKeyButton(accentColor = accentColor, onClick = onTap)
            }
            Text(
                text = folder.name,
                color = PrototypeInk,
                fontFamily = BricolageGrotesque,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 16.sp,
                lineHeight = 19.2.sp,
                letterSpacing = (-0.01).em,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = formatFolderMeta(folder, showDuration).uppercase(),
                color = HomeMutedInk,
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.Medium,
                fontSize = 10.5.sp,
                letterSpacing = 0.10.em,
                maxLines = 1,
            )
        }
    }
}

/**
 * Pocket folder style (`R.pocket` in views3.html): horizontal snapped row of paper pockets.
 */
@Composable
fun HomePocketView(
    folders: List<Folder>,
    initialIndex: Int,
    preferences: ApplicationPreferences,
    lastPlayedFolderPath: String?,
    previewsForFolder: (Folder) -> List<CrateCardVideoPreview>,
    topReserved: Dp,
    bottomReserved: Dp,
    hasRail: Boolean,
    selectionManager: SelectionManager,
    onRequestPreviews: (List<String>) -> Unit,
    onSettledFolderPath: (String) -> Unit,
    onOpenFolder: (Folder) -> Unit,
    modifier: Modifier = Modifier,
) {
    val accentColor = LocalAppAccent.current.color
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = initialIndex.coerceIn(0, (folders.size - 1).coerceAtLeast(0)),
    )
    val snapBehavior = rememberSnapFlingBehavior(lazyListState = listState)

    val centerIndex by remember(folders) {
        derivedStateOf {
            val layout = listState.layoutInfo
            val vpCenter = (layout.viewportStartOffset + layout.viewportEndOffset) / 2
            layout.visibleItemsInfo.minByOrNull { item ->
                abs((item.offset + item.size / 2) - vpCenter)
            }?.index ?: initialIndex.coerceIn(0, (folders.size - 1).coerceAtLeast(0))
        }
    }

    LaunchedEffect(listState, folders) {
        snapshotFlow {
            val idx = centerIndex
            (-2..2).mapNotNull { offset -> folders.getOrNull(idx + offset)?.path }
        }
            .distinctUntilChanged()
            .collect { paths ->
                if (paths.isNotEmpty()) onRequestPreviews(paths)
            }
    }

    LaunchedEffect(listState, folders) {
        snapshotFlow { listState.isScrollInProgress to centerIndex }
            .distinctUntilChanged()
            .collect { (scrolling, idx) ->
                if (!scrolling) {
                    folders.getOrNull(idx)?.let { onSettledFolderPath(it.path) }
                }
            }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .padding(top = topReserved, bottom = bottomReserved),
    ) {
        val availW = maxWidth
        val availH = maxHeight
        val sc = computeWindowScale(availW, availH)
        val compact = availH < 440.dp
        val stk = availW < 600.dp || availW <= availH || compact
        val startPad = rememberRailGapStartPadding(hasRail, sc)
        val usableW = (availW - startPad - 12.dp).coerceAtLeast(200.dp)
        val u = min(
            (availH.value - 74f) / 496f,
            if (stk) usableW.value * 0.62f / 224f else 9f,
        ).coerceIn(0.32f, 1.75f)
        val cardW = (224f * u).dp
        val cardH = (470f * u).dp
        val gap = (18f * min(u, 1.2f)).dp
        val sidePad = ((usableW - cardW) / 2).coerceAtLeast(8.dp)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = startPad, end = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            LazyRow(
                state = listState,
                flingBehavior = snapBehavior,
                contentPadding = PaddingValues(horizontal = sidePad),
                horizontalArrangement = Arrangement.spacedBy(gap),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                itemsIndexed(
                    items = folders,
                    key = { _, f -> f.path },
                ) { index, folder ->
                    val layoutInfo = listState.layoutInfo
                    val vpCenter = (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2f
                    val itemInfo = layoutInfo.visibleItemsInfo.find { it.index == index }
                    val normDist = if (itemInfo != null && itemInfo.size > 0) {
                        (abs((itemInfo.offset + itemInfo.size / 2f) - vpCenter) / itemInfo.size).coerceIn(0f, 1.5f)
                    } else {
                        if (index == centerIndex) 0f else 1f
                    }
                    val activeFocus = (1f - normDist).coerceIn(0f, 1f)
                    PocketCard(
                        folder = folder,
                        index = index,
                        u = u,
                        cardW = cardW,
                        cardH = cardH,
                        activeFocus = activeFocus,
                        isLastPlayed = folder.path == lastPlayedFolderPath,
                        isSelected = selectionManager.isFolderSelected(folder),
                        accentColor = accentColor,
                        showThumbnail = preferences.showThumbnailField,
                        showDuration = preferences.showFolderDurationField,
                        showPath = preferences.showPathField,
                        previews = previewsForFolder(folder),
                        onTap = {
                            if (selectionManager.isInSelectionMode) {
                                selectionManager.toggleFolderSelection(folder)
                            } else if (index == centerIndex) {
                                onSettledFolderPath(folder.path)
                                onOpenFolder(folder)
                            } else {
                                scope.launch { listState.animateScrollToItem(index) }
                            }
                        },
                        onLongPress = { selectionManager.toggleFolderSelection(folder) },
                    )
                }
            }

            PocketProgressFooter(
                activeIndex = centerIndex,
                total = folders.size,
                accentColor = accentColor,
                modifier = Modifier.padding(bottom = 10.dp),
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PocketCard(
    folder: Folder,
    index: Int,
    u: Float,
    cardW: Dp,
    cardH: Dp,
    activeFocus: Float,
    isLastPlayed: Boolean,
    isSelected: Boolean,
    accentColor: Color,
    showThumbnail: Boolean,
    showDuration: Boolean,
    showPath: Boolean,
    previews: List<CrateCardVideoPreview>,
    onTap: () -> Unit,
    onLongPress: () -> Unit,
) {
    val paperColor = HomeFolderPapers[index % HomeFolderPapers.size]
    val liftDp = (-26f * u * activeFocus).dp
    val brightness = 0.62f + 0.38f * activeFocus
    val backH = (430f * u).dp
    val frontH = (270f * u).dp
    val tabH = (28f * u).dp
    val photoW = (cardW * 0.72f)
    val photoH = (photoW * 0.58f)

    val pocketShape = RoundedCornerShape(
        topStart = (6f * u).dp,
        topEnd = (22f * u).dp,
        bottomStart = (8f * u).dp,
        bottomEnd = (8f * u).dp,
    )

    Box(
        modifier = Modifier
            .width(cardW)
            .height(cardH)
            .graphicsLayer {
                translationY = liftDp.toPx()
                alpha = brightness
            },
        contentAlignment = Alignment.BottomCenter,
    ) {
        Box(
            modifier = Modifier
                .width(cardW)
                .height(backH)
                .align(Alignment.BottomCenter)
                .shadow((6f * u).dp, pocketShape)
                .clip(pocketShape)
                .combinedClickable(onClick = onTap, onLongClick = onLongPress),
        ) {
            // Back paper + tab
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(paperColor),
            ) {
            Box(
                modifier = Modifier
                    .padding(top = (8f * u).dp, start = (10f * u).dp)
                    .height(tabH)
                    .clip(RoundedCornerShape((5f * u).dp))
                    .background(if (isLastPlayed) accentColor else Color.Black.copy(alpha = 0.12f))
                    .padding(horizontal = (8f * u).dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = formatFolderIndex(index),
                    color = if (isLastPlayed) Color.White else PrototypeInkPaper,
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.Bold,
                    fontSize = (10f * u).coerceIn(8f, 14f).sp,
                )
            }
            SelectionCheckPill(
                isSelected = isSelected,
                accentColor = accentColor,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding((8f * u).dp),
            )
        }

        // Peeking photos rising out of pocket
        if (showThumbnail) {
            val photoRaise = (-50f * u * activeFocus).dp
            if (previews.size > 1) {
                FolderThumbImage(
                    uriString = previews[1].uriString,
                    widthDp = photoW,
                    heightDp = photoH,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .offset(x = (14f * u).dp, y = -(frontH - (28f * u).dp) + photoRaise)
                        .width(photoW)
                        .height(photoH)
                        .rotate(3.5f)
                        .border(2.dp, PrototypeInk, RoundedCornerShape(6.dp))
                        .clip(RoundedCornerShape(6.dp)),
                )
            }
            FolderThumbImage(
                uriString = previews.firstOrNull()?.uriString,
                widthDp = photoW,
                heightDp = photoH,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(x = (-10f * u).dp, y = -(frontH - (22f * u).dp) + photoRaise)
                    .width(photoW)
                    .height(photoH)
                    .rotate(-4f)
                    .border(2.dp, PrototypeInk, RoundedCornerShape(6.dp))
                    .clip(RoundedCornerShape(6.dp)),
            )
        }

        // Front dark pocket
        Column(
            modifier = Modifier
                .width(cardW)
                .height(frontH)
                .align(Alignment.BottomCenter)
                .shadow((8f * u).dp, RoundedCornerShape(8.dp))
                .clip(RoundedCornerShape(8.dp))
                .background(Brush.verticalGradient(listOf(HomePocketFrontTop, HomePocketFrontBot)))
                .border(
                    width = if (isSelected || activeFocus > 0.75f) 1.5.dp else 1.dp,
                    color = when {
                        isSelected -> accentColor
                        activeFocus > 0.75f -> accentColor.copy(alpha = 0.75f)
                        else -> HomeDarkBorder
                    },
                    shape = RoundedCornerShape(8.dp),
                )
                .padding((14f * u).coerceIn(8f, 22f).dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Text(
                    text = folder.name,
                    color = PrototypeInk,
                    fontFamily = BricolageGrotesque,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = (25f * u).coerceIn(14f, 34f).sp,
                    lineHeight = (25.5f * u).coerceIn(15f, 35f).sp,
                    letterSpacing = (-0.02).em,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                NewStampBadge(
                    newVideosCount = folder.newVideosCount,
                    accentColor = accentColor,
                    fontSizeSp = (8.5f * u).coerceIn(7f, 11f),
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy((4f * u).dp)) {
                Text(
                    text = folder.videosCount.toString(),
                    color = paperColor,
                    fontFamily = BricolageGrotesque,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = (60f * u).coerceIn(28f, 84f).sp,
                    lineHeight = (60f * u).coerceIn(28f, 84f).sp,
                    letterSpacing = (-0.04).em,
                    maxLines = 1,
                )
                Text(
                    text = formatFolderMeta(folder, showDuration).uppercase(),
                    color = HomeMutedInk,
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.Normal,
                    fontSize = (10f * u).coerceIn(8f, 13f).sp,
                    letterSpacing = 0.10.em,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (showPath) {
                    Text(
                        text = folder.path.uppercase(),
                        color = HomeDimInk,
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.Normal,
                        fontSize = (8.5f * u).coerceIn(7f, 11f).sp,
                        letterSpacing = 0.10.em,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        }
    }
}

@Composable
private fun PocketProgressFooter(
    activeIndex: Int,
    total: Int,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    val safeTotal = total.coerceAtLeast(1)
    val frac = ((activeIndex + 1).toFloat() / safeTotal.toFloat()).coerceIn(0f, 1f)
    Row(
        modifier = modifier
            .width(210.dp)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = "${formatFolderIndex(activeIndex)} / ${total.toString().padStart(2, '0')}",
            color = HomeMutedInk,
            fontFamily = JetBrainsMono,
            fontWeight = FontWeight.Normal,
            fontSize = 10.sp,
            letterSpacing = 0.14.em,
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(3.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(HomeDarkBorder),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(frac)
                    .fillMaxHeight()
                    .background(accentColor),
            )
        }
    }
}

/**
 * Flip folder style (`R.flip` in views3.html): 3D horizontal fan of folder cards.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeFlipView(
    folders: List<Folder>,
    initialIndex: Int,
    preferences: ApplicationPreferences,
    lastPlayedFolderPath: String?,
    previewsForFolder: (Folder) -> List<CrateCardVideoPreview>,
    topReserved: Dp,
    bottomReserved: Dp,
    hasRail: Boolean,
    selectionManager: SelectionManager,
    onRequestPreviews: (List<String>) -> Unit,
    onSettledFolderPath: (String) -> Unit,
    onOpenFolder: (Folder) -> Unit,
    modifier: Modifier = Modifier,
) {
    val accentColor = LocalAppAccent.current.color
    val scope = rememberCoroutineScope()
    val maxIdx = (folders.size - 1).coerceAtLeast(0)
    val posAnim = remember { Animatable(initialIndex.coerceIn(0, maxIdx).toFloat()) }
    val activeIdx by remember(folders) {
        derivedStateOf { posAnim.value.roundToInt().coerceIn(0, (folders.size - 1).coerceAtLeast(0)) }
    }

    LaunchedEffect(folders.size) {
        val clamped = posAnim.value.coerceIn(0f, maxIdx.toFloat())
        if (posAnim.value != clamped) posAnim.snapTo(clamped)
    }

    LaunchedEffect(activeIdx, folders) {
        val paths = (-3..3).mapNotNull { offset -> folders.getOrNull(activeIdx + offset)?.path }
        if (paths.isNotEmpty()) onRequestPreviews(paths)
        folders.getOrNull(activeIdx)?.let { onSettledFolderPath(it.path) }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .padding(top = topReserved, bottom = bottomReserved),
    ) {
        val availW = maxWidth
        val availH = maxHeight
        val sc = computeWindowScale(availW, availH)
        val compact = availH < 440.dp
        val stk = availW < 600.dp || availW <= availH || compact
        val startPad = rememberRailGapStartPadding(hasRail, sc)
        val usableW = (availW - startPad - 12.dp).coerceAtLeast(180.dp)

        val cardH = (availH.value * (if (stk) 0.50f else 0.56f))
            .coerceIn(if (compact) 112f else 180f, min(620f, usableW.value * 0.88f))
            .dp
        val cardW = cardH * 0.79f
        val dragStepPx = with(LocalDensity.current) { (cardW * 0.75f).toPx().coerceAtLeast(1f) }
        val cardWPx = with(LocalDensity.current) { cardW.toPx() }
        val densityVal = LocalDensity.current.density

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = startPad, end = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .draggable(
                        orientation = Orientation.Horizontal,
                        state = rememberDraggableState { delta ->
                            scope.launch {
                                val next = (posAnim.value - delta / dragStepPx)
                                    .coerceIn(-0.25f, maxIdx + 0.25f)
                                posAnim.snapTo(next)
                            }
                        },
                        onDragStopped = { velocity ->
                            val projected = posAnim.value - (velocity / dragStepPx) * 0.18f
                            val target = projected.roundToInt().coerceIn(0, maxIdx).toFloat()
                            scope.launch {
                                posAnim.animateTo(
                                    targetValue = target,
                                    animationSpec = spring(
                                        dampingRatio = 0.82f,
                                        stiffness = Spring.StiffnessMediumLow,
                                    ),
                                )
                            }
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                val curPos = posAnim.value
                val startVis = max(0, (curPos - 3.5f).toInt())
                val endVis = min(maxIdx, (curPos + 3.5f).toInt())
                for (index in startVis..endVis) {
                    val folder = folders[index]
                    val d = index - curPos
                    val a = abs(d)
                    val sg = sign(d)
                    val t = min(a, 1f)
                    val tx = sg * (cardWPx * 1.04f * t + cardWPx * 0.28f * max(0f, a - 1f))
                    val cardScale = 1f / (1f + 0.14f * a)
                    val rotY = -sg * (56f * t + 4f * max(0f, a - 1f))
                    val cardAlpha = (0.96f - 0.18f * a).coerceIn(0.32f, 1f)
                    val paperColor = HomeFolderPapers[index % HomeFolderPapers.size]
                    val isLastPlayed = folder.path == lastPlayedFolderPath
                    val isSelected = selectionManager.isFolderSelected(folder)
                    val previews = previewsForFolder(folder)

                    Column(
                        modifier = Modifier
                            .width(cardW)
                            .height(cardH)
                            .zIndex(100f - a * 10f)
                            .graphicsLayer {
                                translationX = tx
                                scaleX = cardScale
                                scaleY = cardScale
                                rotationY = rotY
                                cameraDistance = 12f * densityVal
                                alpha = cardAlpha
                            }
                            .shadow(8.dp, RoundedCornerShape(10.dp))
                            .clip(RoundedCornerShape(10.dp))
                            .background(Brush.verticalGradient(listOf(HomeDarkTop, HomeDarkBot)))
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) accentColor else HomeDarkBorder,
                                shape = RoundedCornerShape(10.dp),
                            )
                            .combinedClickable(
                                onClick = {
                                    if (selectionManager.isInSelectionMode) {
                                        selectionManager.toggleFolderSelection(folder)
                                    } else if (index == activeIdx) {
                                        onSettledFolderPath(folder.path)
                                        onOpenFolder(folder)
                                    } else {
                                        scope.launch {
                                            posAnim.animateTo(
                                                targetValue = index.toFloat(),
                                                animationSpec = spring(
                                                    dampingRatio = 0.82f,
                                                    stiffness = Spring.StiffnessMediumLow,
                                                ),
                                            )
                                        }
                                    }
                                },
                                onLongClick = { selectionManager.toggleFolderSelection(folder) },
                            ),
                    ) {
                        if (preferences.showThumbnailField) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                            ) {
                                FolderThumbImage(
                                    uriString = previews.firstOrNull()?.uriString,
                                    widthDp = cardW,
                                    heightDp = cardH * 0.68f,
                                    modifier = Modifier.fillMaxSize(),
                                )
                                IndexCornerBadge(
                                    index = index,
                                    isLastPlayed = isLastPlayed,
                                    accentColor = accentColor,
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(8.dp),
                                )
                                SelectionCheckPill(
                                    isSelected = isSelected,
                                    accentColor = accentColor,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(8.dp),
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.dp)
                                .background(paperColor),
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Text(
                                text = folder.name,
                                color = PrototypeInk,
                                fontFamily = BricolageGrotesque,
                                fontWeight = FontWeight.Bold,
                                fontSize = if (compact) 15.sp else 19.sp,
                                letterSpacing = (-0.02).em,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = formatFolderMeta(folder, preferences.showFolderDurationField).uppercase(),
                                color = HomeMutedInk,
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Normal,
                                fontSize = 10.sp,
                                letterSpacing = 0.10.em,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            // Active folder footer under the fan (.zft)
            val activeFolder = folders.getOrNull(activeIdx)
            if (activeFolder != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = if (compact) 6.dp else 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = activeFolder.name,
                                color = PrototypeInk,
                                fontFamily = BricolageGrotesque,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = if (compact) 18.sp else 24.sp,
                                letterSpacing = (-0.035).em,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false),
                            )
                            NewStampBadge(
                                newVideosCount = activeFolder.newVideosCount,
                                accentColor = accentColor,
                            )
                        }
                        Text(
                            text = "${formatFolderIndex(activeIdx)} / ${folders.size.toString().padStart(2, '0')} · ${formatFolderMeta(activeFolder, preferences.showFolderDurationField)}".uppercase(),
                            color = HomeMutedInk,
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.Medium,
                            fontSize = 10.5.sp,
                            letterSpacing = 0.10.em,
                            maxLines = 1,
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    OpenKeyButton(
                        accentColor = accentColor,
                        onClick = { onOpenFolder(activeFolder) },
                        compact = compact,
                    )
                }
            }
        }
    }
}
