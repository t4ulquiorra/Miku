package dev.anilbeesetti.nextplayer.feature.videopicker.composables

import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Canvas as AndroidCanvas
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint as AndroidPaint
import android.graphics.Path as AndroidPath
import android.graphics.RectF
import android.graphics.Shader
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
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
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import dev.anilbeesetti.nextplayer.core.model.ApplicationPreferences
import dev.anilbeesetti.nextplayer.core.model.CrateFolderStyle
import dev.anilbeesetti.nextplayer.core.model.CrateVideoStyle
import dev.anilbeesetti.nextplayer.core.model.MediaViewMode
import dev.anilbeesetti.nextplayer.core.ui.R
import dev.anilbeesetti.nextplayer.core.ui.components.crateScaleFactor
import dev.anilbeesetti.nextplayer.core.ui.components.rememberAnimationsEnabled
import dev.anilbeesetti.nextplayer.core.ui.components.tvFocusRing
import dev.anilbeesetti.nextplayer.core.ui.theme.BricolageGrotesque
import dev.anilbeesetti.nextplayer.core.ui.theme.JetBrainsMono
import dev.anilbeesetti.nextplayer.core.ui.theme.PrototypeInkPaper
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor

private val SheetEase = CubicBezierEasing(0.2f, 0.9f, 0.25f, 1f)
private val SheetHeaderSubInk = Color(0xFF5A4E32)
private val SheetSectionAccentInk = Color(0xFF8A2A0C)
private val SheetSectionSubInk = Color(0xFF6B5F3E)
private val SheetStampRed = Color(0xFFB5330F)
private val SheetStampShadow = Color(0xFF6E1F08)
private val SheetStampInk = Color(0xFFF3E7C8)
private val SheetTabInactiveBg = Color(0x0F1A150C)
private val SheetTabBorder = Color(0xFF8A7B55)
private val SheetSelectedInk = Color(0xFFD9CBA6)
private val SheetHeroUnselectedBg = Color(0xFFE4D7B0)
private val SheetHeroUnselectedBorder = Color(0x401A150C)
private val SheetTileUnselectedBg = Color(0x73FFF6DC)
private val SheetNoteBg = Color(0x66FFF6DC)
private val SheetNoteInk = Color(0xFF4A3F26)
private val SheetDotAccent = Color(0xFFE5471B)
private val SheetHeroEmSelected = Color(0xFFE7B79F)
private val SheetChipCheckedBg = Color(0x1AB5330F)

private val FolderStyleNotes = mapOf(
    CrateFolderStyle.CRATE to "The classic stack of folders. Swipe the stack, tap a tab.",
    CrateFolderStyle.POCKET to "Paper pockets in a row. The centred one lifts and shows its photos.",
    CrateFolderStyle.INDEX to "Big names scroll past a focus line. Pictures follow the lit name.",
    CrateFolderStyle.FLIP to "Covers on a rail that tilt as you scroll.",
    CrateFolderStyle.TICKETS to "Cinema-ticket rows. Photo on the left, count on the paper stub.",
)

private val VideoStyleNotes = mapOf(
    CrateVideoStyle.POLAROID to "Photo prints in a grid.",
    CrateVideoStyle.TICKETS to "Ticket rows with duration on the stub.",
    CrateVideoStyle.INDEX to "Scrolling index, the lit title shows its frames.",
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LibraryViewSheet(
    isOpen: Boolean,
    preferences: ApplicationPreferences,
    onUpdatePreferences: (ApplicationPreferences) -> Unit,
    onDismiss: () -> Unit,
) {
    val animationsEnabled = rememberAnimationsEnabled()
    val slideAnim = remember { Animatable(0f) }
    val scrimAnim = remember { Animatable(0f) }
    var keepComposed by remember { mutableStateOf(isOpen) }

    LaunchedEffect(isOpen, animationsEnabled) {
        if (isOpen) {
            keepComposed = true
            // Let content lay out for one frame before starting the slide animation
            if (animationsEnabled) {
                withFrameNanos { }
            }
            if (animationsEnabled) {
                slideAnim.animateTo(1f, tween(340, easing = SheetEase))
            } else {
                slideAnim.snapTo(1f)
            }
        } else {
            if (animationsEnabled) {
                slideAnim.animateTo(0f, tween(340, easing = SheetEase))
            } else {
                slideAnim.snapTo(0f)
            }
            keepComposed = false
        }
    }
    LaunchedEffect(isOpen, animationsEnabled) {
        if (isOpen) {
            if (animationsEnabled) {
                withFrameNanos { }
                scrimAnim.animateTo(0.58f, tween(280))
            } else {
                scrimAnim.snapTo(0.58f)
            }
        } else {
            if (animationsEnabled) {
                scrimAnim.animateTo(0f, tween(280))
            } else {
                scrimAnim.snapTo(0f)
            }
        }
    }
    if (!isOpen && !keepComposed) return

    BackHandler(enabled = isOpen, onBack = onDismiss)

    val config = LocalConfiguration.current
    val winW = config.screenWidthDp
    val winH = config.screenHeightDp
    val sc = crateScaleFactor(winW, winH)
    val q = sc * 0.8f
    val density = LocalDensity.current
    val sheetWidthDp = maxOf(
        minOf(winW * 0.65f, 360f * (0.5f + 0.5f * sc)),
        minOf(280f, winW * 0.92f),
    ).dp
    val edgeShadowWidthDp = (26f * sc).dp

    var openInfoKey by remember(isOpen) { mutableStateOf<String?>(null) }
    val effectiveMode = if (preferences.mediaViewMode == MediaViewMode.VIDEOS) {
        MediaViewMode.VIDEOS
    } else {
        MediaViewMode.FOLDERS
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Dark scrim covering top strip, rail, and bottom bar (alpha read in layer phase only)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = scrimAnim.value }
                .background(Color(0xFF050403))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
                ),
        )

        // Right-hand punched paper sheet with static gradient shadow strip (translation-only animation)
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .width(sheetWidthDp + edgeShadowWidthDp)
                .fillMaxHeight()
                .graphicsLayer {
                    val sheetWPx = size.width - edgeShadowWidthDp.toPx()
                    translationX = sheetWPx * 1.04f * (1f - slideAnim.value)
                },
        ) {
            // Static soft dark gradient strip on left edge (no BlurMaskFilter)
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .width(edgeShadowWidthDp)
                    .fillMaxHeight()
                    .background(
                        Brush.horizontalGradient(
                            0f to Color.Transparent,
                            1f to Color.Black.copy(alpha = 0.50f),
                        ),
                    ),
            )

            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .width(sheetWidthDp)
                    .fillMaxHeight()
                    .drawWithCache {
                        val wPx = size.width.toInt().coerceAtLeast(1)
                        val hPx = size.height.toInt().coerceAtLeast(1)
                        val bmp = LibrarySheetPaperCache.renderPanel(wPx, hPx, sc, density.density)
                        onDrawBehind {
                            drawImage(image = bmp)
                        }
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    )
                    .padding(start = (14f * sc).dp),
            ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Fixed Header
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(
                            top = (34f * q).dp,
                            start = (8f * q).dp,
                            end = (16f * q).dp,
                            bottom = (8f * q).dp,
                        ),
                ) {
                    Column {
                        Text(
                            text = "LIBRARY",
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = (10f * q).sp,
                            letterSpacing = 0.20.em,
                            color = SheetHeaderSubInk,
                        )
                        Text(
                            text = "View",
                            fontFamily = BricolageGrotesque,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = (30f * q).sp,
                            lineHeight = (30f * q).sp,
                            letterSpacing = (-0.02).em,
                            color = PrototypeInkPaper,
                            modifier = Modifier.padding(top = (3f * q).dp),
                        )
                    }
                    StampCloseKey(q = q, onClick = onDismiss)
                }

                // Scrollable Body
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .navigationBarsPadding()
                        .padding(
                            start = (8f * q).dp,
                            end = (16f * q).dp,
                            bottom = (24f * q).dp,
                        ),
                ) {
                    // Section 1: VIEW
                    SheetSectionHeader(
                        title = "VIEW",
                        subtitle = "WHAT THE LIST HOLDS",
                        q = q,
                        topMargin = (8f * q).dp,
                    )
                    Column {
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy((4f * q).dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            listOf(
                                MediaViewMode.FOLDERS to "Folders",
                                MediaViewMode.VIDEOS to "Videos",
                            ).forEach { (mode, label) ->
                                val selected = effectiveMode == mode
                                ViewModeFolderTab(
                                    label = label,
                                    selected = selected,
                                    q = q,
                                    onClick = {
                                        openInfoKey = null
                                        if (preferences.mediaViewMode != mode) {
                                            onUpdatePreferences(preferences.copy(mediaViewMode = mode))
                                        }
                                    },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(2.dp)
                                .background(PrototypeInkPaper),
                        )
                    }

                    // Section 2: STYLE
                    if (effectiveMode == MediaViewMode.FOLDERS) {
                        SheetSectionHeader(
                            title = "STYLE",
                            subtitle = "FOLDERS",
                            q = q,
                        )
                        val selectedFolderStyle = preferences.folderStyle
                        StyleHeroCard(
                            title = "Crate",
                            selected = selectedFolderStyle == CrateFolderStyle.CRATE,
                            infoOpen = openInfoKey == "f_crate",
                            q = q,
                            onSelect = {
                                onUpdatePreferences(preferences.copy(folderStyle = CrateFolderStyle.CRATE))
                            },
                            onToggleInfo = {
                                openInfoKey = if (openInfoKey == "f_crate") null else "f_crate"
                            },
                        ) { tint, modifier ->
                            FolderCrateIcon(tint = tint, modifier = modifier)
                        }
                        Spacer(modifier = Modifier.height((12f * q).dp))
                        val folderGrid = listOf(
                            Triple(CrateFolderStyle.POCKET, "Pocket", "f_pocket"),
                            Triple(CrateFolderStyle.INDEX, "Index", "f_index"),
                            Triple(CrateFolderStyle.FLIP, "Flip", "f_flip"),
                            Triple(CrateFolderStyle.TICKETS, "Tickets", "f_tickets"),
                        )
                        Column(verticalArrangement = Arrangement.spacedBy((10f * q).dp)) {
                            folderGrid.chunked(2).forEach { rowItems ->
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy((10f * q).dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    rowItems.forEach { (style, name, key) ->
                                        val isOn = selectedFolderStyle == style
                                        StyleGridCard(
                                            title = name,
                                            selected = isOn,
                                            infoOpen = openInfoKey == key,
                                            q = q,
                                            onSelect = {
                                                onUpdatePreferences(preferences.copy(folderStyle = style))
                                            },
                                            onToggleInfo = {
                                                openInfoKey = if (openInfoKey == key) null else key
                                            },
                                            modifier = Modifier.weight(1f),
                                        ) { tint, iconMod ->
                                            when (style) {
                                                CrateFolderStyle.POCKET -> FolderPocketIcon(tint, isOn, iconMod)
                                                CrateFolderStyle.INDEX -> FolderIndexIcon(tint, iconMod)
                                                CrateFolderStyle.FLIP -> FolderFlipIcon(tint, isOn, iconMod)
                                                CrateFolderStyle.TICKETS -> FolderTicketsIcon(tint, isOn, iconMod)
                                                CrateFolderStyle.CRATE -> FolderCrateIcon(tint, iconMod)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        val folderNote = when (openInfoKey) {
                            "f_crate" -> FolderStyleNotes[CrateFolderStyle.CRATE]
                            "f_pocket" -> FolderStyleNotes[CrateFolderStyle.POCKET]
                            "f_index" -> FolderStyleNotes[CrateFolderStyle.INDEX]
                            "f_flip" -> FolderStyleNotes[CrateFolderStyle.FLIP]
                            "f_tickets" -> FolderStyleNotes[CrateFolderStyle.TICKETS]
                            else -> null
                        }
                        if (folderNote != null) {
                            StylePaperNote(text = folderNote, q = q)
                        }

                        // Section 3: TEXT SIZE (only when Folders + Crate style)
                        if (selectedFolderStyle == CrateFolderStyle.CRATE) {
                            SheetSectionHeader(
                                title = "TEXT SIZE",
                                subtitle = "FOLDER NAMES",
                                q = q,
                            )
                            Column {
                                Row(
                                    verticalAlignment = Alignment.Bottom,
                                    horizontalArrangement = Arrangement.spacedBy((4f * q).dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    listOf(
                                        "S" to 0.85f,
                                        "M" to 1.0f,
                                        "L" to 1.2f,
                                        "XL" to 1.4f,
                                    ).forEach { (label, scaleValue) ->
                                        val selected = abs(preferences.crateTitleTextScale - scaleValue) < 0.01f
                                        ViewModeFolderTab(
                                            label = label,
                                            selected = selected,
                                            q = q,
                                            onClick = {
                                                if (!selected) {
                                                    onUpdatePreferences(preferences.copy(crateTitleTextScale = scaleValue))
                                                }
                                            },
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(2.dp)
                                        .background(PrototypeInkPaper),
                                )
                            }
                        }

                        // Section 4: SHOWN ON FOLDER CARDS
                        SheetSectionHeader(
                            title = "SHOWN ON FOLDER CARDS",
                            subtitle = null,
                            q = q,
                        )
                        val showPath = selectedFolderStyle == CrateFolderStyle.CRATE ||
                            selectedFolderStyle == CrateFolderStyle.POCKET ||
                            selectedFolderStyle == CrateFolderStyle.TICKETS
                        val folderFields = buildList {
                            add(
                                Triple(
                                    stringResource(R.string.thumbnail),
                                    preferences.showThumbnailField,
                                ) { p: ApplicationPreferences -> p.copy(showThumbnailField = !p.showThumbnailField) },
                            )
                            add(
                                Triple(
                                    stringResource(R.string.folder_duration),
                                    preferences.showFolderDurationField,
                                ) { p: ApplicationPreferences -> p.copy(showFolderDurationField = !p.showFolderDurationField) },
                            )
                            if (showPath) {
                                add(
                                    Triple(
                                        stringResource(R.string.path),
                                        preferences.showPathField,
                                    ) { p: ApplicationPreferences -> p.copy(showPathField = !p.showPathField) },
                                )
                            }
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy((8f * q).dp),
                            verticalArrangement = Arrangement.spacedBy((8f * q).dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            folderFields.forEachIndexed { idx, (label, checked, updater) ->
                                FieldStampChip(
                                    label = label,
                                    checked = checked,
                                    tiltDeg = if (idx % 2 == 0) -0.7f else 0.7f,
                                    q = q,
                                    onClick = { onUpdatePreferences(updater(preferences)) },
                                )
                            }
                        }
                    } else {
                        SheetSectionHeader(
                            title = "STYLE",
                            subtitle = "ALSO INSIDE FOLDERS",
                            q = q,
                        )
                        val selectedVideoStyle = preferences.videoStyle
                        StyleHeroCard(
                            title = "Polaroids",
                            selected = selectedVideoStyle == CrateVideoStyle.POLAROID,
                            infoOpen = openInfoKey == "v_polaroid",
                            q = q,
                            onSelect = {
                                onUpdatePreferences(preferences.copy(videoStyle = CrateVideoStyle.POLAROID))
                            },
                            onToggleInfo = {
                                openInfoKey = if (openInfoKey == "v_polaroid") null else "v_polaroid"
                            },
                        ) { tint, modifier ->
                            VideoPolaroidIcon(tint = tint, modifier = modifier)
                        }
                        Spacer(modifier = Modifier.height((12f * q).dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy((10f * q).dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            listOf(
                                Triple(CrateVideoStyle.TICKETS, "Tickets", "v_tickets"),
                                Triple(CrateVideoStyle.INDEX, "Index", "v_index"),
                            ).forEach { (style, name, key) ->
                                val isOn = selectedVideoStyle == style
                                StyleGridCard(
                                    title = name,
                                    selected = isOn,
                                    infoOpen = openInfoKey == key,
                                    q = q,
                                    onSelect = {
                                        onUpdatePreferences(preferences.copy(videoStyle = style))
                                    },
                                    onToggleInfo = {
                                        openInfoKey = if (openInfoKey == key) null else key
                                    },
                                    modifier = Modifier.weight(1f),
                                ) { tint, iconMod ->
                                    when (style) {
                                        CrateVideoStyle.TICKETS -> VideoTicketsIcon(tint, isOn, iconMod)
                                        CrateVideoStyle.INDEX -> VideoIndexIcon(tint, iconMod)
                                        CrateVideoStyle.POLAROID -> VideoPolaroidIcon(tint, iconMod)
                                    }
                                }
                            }
                        }
                        val videoNote = when (openInfoKey) {
                            "v_polaroid" -> VideoStyleNotes[CrateVideoStyle.POLAROID]
                            "v_tickets" -> VideoStyleNotes[CrateVideoStyle.TICKETS]
                            "v_index" -> VideoStyleNotes[CrateVideoStyle.INDEX]
                            else -> null
                        }
                        if (videoNote != null) {
                            StylePaperNote(text = videoNote, q = q)
                        }

                        // Section 3: SHOWN ON VIDEO CARDS
                        SheetSectionHeader(
                            title = "SHOWN ON VIDEO CARDS",
                            subtitle = null,
                            q = q,
                        )
                        val isIndex = selectedVideoStyle == CrateVideoStyle.INDEX
                        val videoFields = buildList {
                            add(
                                Triple(
                                    stringResource(R.string.thumbnail),
                                    preferences.showThumbnailField,
                                ) { p: ApplicationPreferences -> p.copy(showThumbnailField = !p.showThumbnailField) },
                            )
                            add(
                                Triple(
                                    stringResource(R.string.duration),
                                    preferences.showDurationField,
                                ) { p: ApplicationPreferences -> p.copy(showDurationField = !p.showDurationField) },
                            )
                            if (!isIndex) {
                                add(
                                    Triple(
                                        stringResource(R.string.played_progress),
                                        preferences.showPlayedProgress,
                                    ) { p: ApplicationPreferences -> p.copy(showPlayedProgress = !p.showPlayedProgress) },
                                )
                            }
                            add(
                                Triple(
                                    stringResource(R.string.resolution),
                                    preferences.showResolutionField,
                                ) { p: ApplicationPreferences -> p.copy(showResolutionField = !p.showResolutionField) },
                            )
                            add(
                                Triple(
                                    stringResource(R.string.extension),
                                    preferences.showExtensionField,
                                ) { p: ApplicationPreferences -> p.copy(showExtensionField = !p.showExtensionField) },
                            )
                            add(
                                Triple(
                                    stringResource(R.string.size),
                                    preferences.showSizeField,
                                ) { p: ApplicationPreferences -> p.copy(showSizeField = !p.showSizeField) },
                            )
                            if (!isIndex) {
                                add(
                                    Triple(
                                        stringResource(R.string.path),
                                        preferences.showPathField,
                                    ) { p: ApplicationPreferences -> p.copy(showPathField = !p.showPathField) },
                                )
                            }
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy((8f * q).dp),
                            verticalArrangement = Arrangement.spacedBy((8f * q).dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            videoFields.forEachIndexed { idx, (label, checked, updater) ->
                                FieldStampChip(
                                    label = label,
                                    checked = checked,
                                    tiltDeg = if (idx % 2 == 0) -0.7f else 0.7f,
                                    q = q,
                                    onClick = { onUpdatePreferences(updater(preferences)) },
                                )
                            }
                        }
                    }
                }
            }
        }
        }
    }
}

@Composable
private fun StampCloseKey(q: Float, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val sizeDp = (44f * q).dp
    val cornerR = (8f * q).dp
    val shadowOff = if (isPressed) 1.dp else (3f * q).dp

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(maxOf(48.dp, sizeDp))
            .tvFocusRing(shape = RoundedCornerShape(cornerR))
            .semantics { contentDescription = "Close" }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            ),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(sizeDp)
                .graphicsLayer {
                    rotationZ = -4f
                    if (isPressed) translationY = 2.dp.toPx()
                }
                .drawBehind {
                    val r = cornerR.toPx()
                    drawRoundRect(
                        color = SheetStampShadow,
                        topLeft = Offset(0f, shadowOff.toPx()),
                        size = size,
                        cornerRadius = CornerRadius(r, r),
                    )
                    drawRoundRect(
                        color = SheetStampRed,
                        size = size,
                        cornerRadius = CornerRadius(r, r),
                    )
                    val inset = 3.dp.toPx()
                    val dash = 4.dp.toPx()
                    drawRoundRect(
                        color = SheetStampInk.copy(alpha = 0.80f),
                        topLeft = Offset(inset, inset),
                        size = Size(size.width - inset * 2f, size.height - inset * 2f),
                        cornerRadius = CornerRadius((r - inset).coerceAtLeast(2f)),
                        style = Stroke(
                            width = 1.5.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, dash), 0f),
                        ),
                    )
                },
        ) {
            Canvas(modifier = Modifier.size(sizeDp * 0.55f)) {
                val sx = size.width / 24f
                val sy = size.height / 24f
                val sw = 2.6.dp.toPx()
                drawLine(SheetStampInk, Offset(6f * sx, 6f * sy), Offset(18f * sx, 18f * sy), sw, StrokeCap.Round)
                drawLine(SheetStampInk, Offset(18f * sx, 6f * sy), Offset(6f * sx, 18f * sy), sw, StrokeCap.Round)
            }
        }
    }
}

@Composable
private fun SheetSectionHeader(
    title: String,
    subtitle: String?,
    q: Float,
    topMargin: Dp = (16f * q).dp,
) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = topMargin, bottom = (8f * q).dp),
    ) {
        Text(
            text = title,
            fontFamily = JetBrainsMono,
            fontWeight = FontWeight.SemiBold,
            fontSize = (10f * q).sp,
            letterSpacing = 0.20.em,
            color = SheetSectionAccentInk,
        )
        if (subtitle != null) {
            Text(
                text = subtitle,
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.SemiBold,
                fontSize = (10f * q).sp,
                letterSpacing = 0.12.em,
                color = SheetSectionSubInk,
            )
        }
    }
}

@Composable
private fun ViewModeFolderTab(
    label: String,
    selected: Boolean,
    q: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val h = (if (selected) 46f else 38f) * q
    val r = (10f * q).dp
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(h.dp)
            .drawBehind {
                val rPx = r.toPx()
                val path = Path().apply {
                    moveTo(0f, size.height)
                    lineTo(0f, rPx)
                    arcTo(Rect(0f, 0f, rPx * 2f, rPx * 2f), 180f, 90f, false)
                    lineTo(size.width - rPx, 0f)
                    arcTo(Rect(size.width - rPx * 2f, 0f, size.width, rPx * 2f), 270f, 90f, false)
                    lineTo(size.width, size.height)
                    close()
                }
                if (selected) {
                    translate(left = 0f, top = (-3f * q).dp.toPx()) {
                        drawPath(path, Color.Black.copy(alpha = 0.18f))
                    }
                    drawPath(path, PrototypeInkPaper)
                } else {
                    drawPath(path, SheetTabInactiveBg)
                    val borderPath = Path().apply {
                        moveTo(0.5.dp.toPx(), size.height)
                        lineTo(0.5.dp.toPx(), rPx)
                        arcTo(Rect(0.5.dp.toPx(), 0.5.dp.toPx(), rPx * 2f, rPx * 2f), 180f, 90f, false)
                        lineTo(size.width - rPx, 0.5.dp.toPx())
                        arcTo(
                            Rect(size.width - rPx * 2f, 0.5.dp.toPx(), size.width - 0.5.dp.toPx(), rPx * 2f),
                            270f,
                            90f,
                            false,
                        )
                        lineTo(size.width - 0.5.dp.toPx(), size.height)
                    }
                    val dash = 3.dp.toPx()
                    drawPath(
                        borderPath,
                        SheetTabBorder,
                        style = Stroke(
                            width = 1.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, dash), 0f),
                        ),
                    )
                }
            }
            .tvFocusRing(shape = RoundedCornerShape(topStart = r, topEnd = r))
            .clickable(onClick = onClick),
    ) {
        Text(
            text = label,
            fontFamily = BricolageGrotesque,
            fontWeight = FontWeight.Bold,
            fontSize = (13.5f * q).sp,
            color = if (selected) SheetSelectedInk else SheetHeaderSubInk,
            maxLines = 1,
            softWrap = false,
        )
    }
}

@Composable
private fun StyleHeroCard(
    title: String,
    selected: Boolean,
    infoOpen: Boolean,
    q: Float,
    onSelect: () -> Unit,
    onToggleInfo: () -> Unit,
    icon: @Composable (tint: Color, modifier: Modifier) -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val cornerR = (8f * q).dp
    val fg = if (selected) SheetStampInk else PrototypeInkPaper

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height((108f * q).dp)
            .graphicsLayer {
                if (pressed) translationY = 2.dp.toPx()
            }
            .drawBehind {
                val r = cornerR.toPx()
                if (selected) {
                    drawRoundRect(
                        color = Color(0x663C2A0E),
                        topLeft = Offset(0f, (5f * q).dp.toPx()),
                        size = size,
                        cornerRadius = CornerRadius(r, r),
                    )
                    drawRoundRect(
                        color = PrototypeInkPaper,
                        size = size,
                        cornerRadius = CornerRadius(r, r),
                    )
                } else {
                    drawRoundRect(
                        color = SheetHeroUnselectedBg,
                        size = size,
                        cornerRadius = CornerRadius(r, r),
                    )
                    drawRoundRect(
                        color = SheetHeroUnselectedBorder,
                        size = size,
                        cornerRadius = CornerRadius(r, r),
                        style = Stroke(width = 1.5.dp.toPx()),
                    )
                }
            }
            .tvFocusRing(shape = RoundedCornerShape(cornerR))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onSelect,
            )
            .padding(horizontal = (18f * q).dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy((16f * q).dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            icon(fg, Modifier.size(width = (96f * q).dp, height = (72f * q).dp))
            Column {
                Text(
                    text = title,
                    fontFamily = BricolageGrotesque,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = (22f * q).sp,
                    color = fg,
                    maxLines = 1,
                )
                Text(
                    text = if (selected) "IN USE" else "DEFAULT",
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = (10f * q).sp,
                    letterSpacing = 0.18.em,
                    color = if (selected) SheetHeroEmSelected else SheetSectionAccentInk,
                    modifier = Modifier.padding(top = (5f * q).dp),
                )
            }
        }
        InfoCircleBadge(
            isOpen = infoOpen,
            fg = fg,
            q = q,
            contentDescription = "About $title",
            onClick = onToggleInfo,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = (10f * q).dp, y = (7f * q).dp),
        )
    }
}

@Composable
private fun StyleGridCard(
    title: String,
    selected: Boolean,
    infoOpen: Boolean,
    q: Float,
    onSelect: () -> Unit,
    onToggleInfo: () -> Unit,
    modifier: Modifier = Modifier,
    icon: @Composable (tint: Color, modifier: Modifier) -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val cornerR = (8f * q).dp
    val fg = if (selected) SheetStampInk else PrototypeInkPaper

    Box(
        modifier = modifier
            .height((108f * q).dp)
            .graphicsLayer {
                if (pressed) translationY = 2.dp.toPx()
            }
            .drawBehind {
                val r = cornerR.toPx()
                if (selected) {
                    drawRoundRect(
                        color = Color(0x663C2A0E),
                        topLeft = Offset(0f, (5f * q).dp.toPx()),
                        size = size,
                        cornerRadius = CornerRadius(r, r),
                    )
                    drawRoundRect(
                        color = PrototypeInkPaper,
                        size = size,
                        cornerRadius = CornerRadius(r, r),
                    )
                } else {
                    drawRoundRect(
                        color = SheetTileUnselectedBg,
                        size = size,
                        cornerRadius = CornerRadius(r, r),
                    )
                    val dash = 4.dp.toPx()
                    drawRoundRect(
                        color = SheetTabBorder,
                        size = size,
                        cornerRadius = CornerRadius(r, r),
                        style = Stroke(
                            width = 1.5.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, dash), 0f),
                        ),
                    )
                }
            }
            .tvFocusRing(shape = RoundedCornerShape(cornerR))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onSelect,
            ),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy((7f * q).dp, Alignment.CenterVertically),
            modifier = Modifier.fillMaxSize(),
        ) {
            icon(fg, Modifier.size(width = (64f * q).dp, height = (48f * q).dp))
            Text(
                text = title,
                fontFamily = BricolageGrotesque,
                fontWeight = FontWeight.Bold,
                fontSize = (14f * q).sp,
                color = fg,
                maxLines = 1,
                textAlign = TextAlign.Center,
            )
        }
        if (selected) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(bottom = (7f * q).dp, end = (9f * q).dp)
                    .size((9f * q).dp)
                    .clip(CircleShape)
                    .background(SheetDotAccent),
            )
        }
        InfoCircleBadge(
            isOpen = infoOpen,
            fg = fg,
            q = q,
            contentDescription = "About $title",
            onClick = onToggleInfo,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = (2f * q).dp, end = (2f * q).dp),
        )
    }
}

@Composable
private fun InfoCircleBadge(
    isOpen: Boolean,
    fg: Color,
    q: Float,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val badgeSize = (19f * q).dp
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(maxOf(32.dp, badgeSize + 10.dp))
            .semantics { this.contentDescription = contentDescription }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(badgeSize)
                .clip(CircleShape)
                .background(if (isOpen) SheetStampRed else Color.Transparent)
                .drawBehind {
                    drawCircle(
                        color = if (isOpen) SheetStampRed else fg.copy(alpha = 0.60f),
                        style = Stroke(width = 1.5.dp.toPx()),
                    )
                },
        ) {
            Text(
                text = "i",
                fontWeight = FontWeight.Bold,
                fontStyle = FontStyle.Italic,
                fontSize = (12f * q).sp,
                lineHeight = (12f * q).sp,
                color = if (isOpen) SheetStampInk else fg.copy(alpha = 0.60f),
            )
        }
    }
}

@Composable
private fun StylePaperNote(text: String, q: Float) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = (10f * q).dp)
            .background(SheetNoteBg)
            .drawBehind {
                drawRect(
                    color = SheetStampRed,
                    size = Size(3.dp.toPx(), size.height),
                )
            }
            .padding(
                vertical = (9f * q).dp,
                horizontal = (12f * q).dp,
            ),
    ) {
        Text(
            text = text,
            fontFamily = JetBrainsMono,
            fontWeight = FontWeight.Medium,
            fontSize = (11f * q).sp,
            lineHeight = (15.4f * q).sp,
            color = SheetNoteInk,
        )
    }
}

@Composable
private fun FieldStampChip(
    label: String,
    checked: Boolean,
    tiltDeg: Float,
    q: Float,
    onClick: () -> Unit,
) {
    val h = maxOf(36.dp, (36f * q).dp)
    val boxSize = (13f * q).dp
    val cornerR = (5f * q).dp

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy((7f * q).dp),
        modifier = Modifier
            .heightIn(min = h)
            .graphicsLayer { rotationZ = tiltDeg }
            .drawBehind {
                val r = cornerR.toPx()
                if (checked) {
                    drawRoundRect(
                        color = SheetChipCheckedBg,
                        size = size,
                        cornerRadius = CornerRadius(r, r),
                    )
                    drawRoundRect(
                        color = SheetStampRed,
                        size = size,
                        cornerRadius = CornerRadius(r, r),
                        style = Stroke(width = 1.5.dp.toPx()),
                    )
                } else {
                    val dash = 4.dp.toPx()
                    drawRoundRect(
                        color = SheetTabBorder,
                        size = size,
                        cornerRadius = CornerRadius(r, r),
                        style = Stroke(
                            width = 1.5.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, dash), 0f),
                        ),
                    )
                }
            }
            .tvFocusRing(shape = RoundedCornerShape(cornerR))
            .clickable(onClick = onClick)
            .padding(start = (9f * q).dp, end = (11f * q).dp, top = (6f * q).dp, bottom = (6f * q).dp),
    ) {
        Canvas(modifier = Modifier.size(boxSize)) {
            val r = 2.dp.toPx()
            if (checked) {
                drawRoundRect(
                    color = SheetStampRed,
                    size = size,
                    cornerRadius = CornerRadius(r, r),
                )
                val check = Path().apply {
                    moveTo(size.width * 0.22f, size.height * 0.52f)
                    lineTo(size.width * 0.44f, size.height * 0.74f)
                    lineTo(size.width * 0.80f, size.height * 0.28f)
                }
                drawPath(
                    check,
                    color = SheetStampInk,
                    style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                )
            } else {
                drawRoundRect(
                    color = SheetTabBorder,
                    size = size,
                    cornerRadius = CornerRadius(r, r),
                    style = Stroke(width = 1.4.dp.toPx()),
                )
            }
        }
        Text(
            text = label,
            fontFamily = JetBrainsMono,
            fontWeight = FontWeight.SemiBold,
            fontSize = (11f * q).sp,
            letterSpacing = 0.08.em,
            color = if (checked) SheetSectionAccentInk else SheetHeaderSubInk,
            maxLines = 1,
            softWrap = false,
        )
    }
}

// ===== Exact style icons from views3.html QNF / QNV (line 1907) =====

@Composable
private fun FolderCrateIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val sx = size.width / 64f
        val sy = size.height / 48f
        rotate(-6f, pivot = Offset(32f * sx, 22f * sy)) {
            val back = Path().apply {
                moveTo(12f * sx, 6f * sy)
                lineTo(26f * sx, 6f * sy)
                lineTo(29f * sx, 10f * sy)
                lineTo(52f * sx, 10f * sy)
                arcTo(Rect(50f * sx, 10f * sy, 54f * sx, 14f * sy), 270f, 90f, false)
                lineTo(54f * sx, 30f * sy)
                lineTo(12f * sx, 30f * sy)
                close()
            }
            drawPath(back, tint.copy(alpha = 0.35f))
        }
        rotate(3f, pivot = Offset(32f * sx, 24f * sy)) {
            val mid = Path().apply {
                moveTo(10f * sx, 10f * sy)
                lineTo(24f * sx, 10f * sy)
                lineTo(27f * sx, 14f * sy)
                lineTo(52f * sx, 14f * sy)
                arcTo(Rect(50f * sx, 14f * sy, 54f * sx, 18f * sy), 270f, 90f, false)
                lineTo(54f * sx, 36f * sy)
                lineTo(10f * sx, 36f * sy)
                close()
            }
            drawPath(mid, tint.copy(alpha = 0.60f))
        }
        val front = Path().apply {
            moveTo(8f * sx, 17f * sy)
            lineTo(24f * sx, 17f * sy)
            lineTo(27f * sx, 21f * sy)
            lineTo(54f * sx, 21f * sy)
            arcTo(Rect(52f * sx, 21f * sy, 56f * sx, 25f * sy), 270f, 90f, false)
            lineTo(56f * sx, 42f * sy)
            arcTo(Rect(52f * sx, 40f * sy, 56f * sx, 44f * sy), 0f, 90f, false)
            lineTo(10f * sx, 44f * sy)
            arcTo(Rect(8f * sx, 40f * sy, 12f * sx, 44f * sy), 90f, 90f, false)
            close()
        }
        drawPath(front, tint)
    }
}

@Composable
private fun FolderPocketIcon(tint: Color, selected: Boolean, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val sx = size.width / 64f
        val sy = size.height / 48f
        val r = CornerRadius(2f * sx, 2f * sy)
        drawRoundRect(tint.copy(alpha = 0.55f), Offset(7f * sx, 9f * sy), Size(14f * sx, 26f * sy), r)
        drawRoundRect(tint, Offset(25f * sx, 4f * sy), Size(14f * sx, 31f * sy), r)
        drawRoundRect(tint.copy(alpha = 0.55f), Offset(43f * sx, 9f * sy), Size(14f * sx, 26f * sy), r)
        val pocket = Path().apply {
            moveTo(4f * sx, 27f * sy)
            lineTo(60f * sx, 27f * sy)
            lineTo(60f * sx, 43f * sy)
            arcTo(Rect(56f * sx, 41f * sy, 60f * sx, 45f * sy), 0f, 90f, false)
            lineTo(6f * sx, 45f * sy)
            arcTo(Rect(4f * sx, 41f * sy, 8f * sx, 45f * sy), 90f, 90f, false)
            close()
        }
        drawPath(pocket, tint)
        val detColor = if (selected) PrototypeInkPaper else Color.White.copy(alpha = 0.35f)
        drawLine(detColor, Offset(12f * sx, 36f * sy), Offset(26f * sx, 36f * sy), 2.2f * sx, StrokeCap.Round)
    }
}

@Composable
private fun FolderIndexIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val sx = size.width / 64f
        val sy = size.height / 48f
        val r = CornerRadius(2f * sx, 2f * sy)
        drawRoundRect(tint.copy(alpha = 0.40f), Offset(6f * sx, 4f * sy), Size(52f * sx, 11f * sy), r)
        drawRoundRect(tint, Offset(6f * sx, 18f * sy), Size(52f * sx, 13f * sy), r)
        drawRoundRect(tint.copy(alpha = 0.40f), Offset(6f * sx, 34f * sy), Size(52f * sx, 11f * sy), r)
        drawRoundRect(tint.copy(alpha = 0.40f), Offset(50f * sx, 4f * sy), Size(8f * sx, 11f * sy), r)
        drawRoundRect(SheetDotAccent, Offset(49f * sx, 18f * sy), Size(9f * sx, 13f * sy), r)
    }
}

@Composable
private fun FolderFlipIcon(tint: Color, selected: Boolean, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val sx = size.width / 64f
        val sy = size.height / 48f
        val r = CornerRadius(2.5f * sx, 2.5f * sy)
        rotate(-12f, pivot = Offset(16f * sx, 26f * sy)) {
            drawRoundRect(tint.copy(alpha = 0.50f), Offset(6f * sx, 12f * sy), Size(20f * sx, 28f * sy), r)
        }
        rotate(12f, pivot = Offset(48f * sx, 26f * sy)) {
            drawRoundRect(tint.copy(alpha = 0.50f), Offset(38f * sx, 12f * sy), Size(20f * sx, 28f * sy), r)
        }
        drawRoundRect(tint, Offset(21f * sx, 6f * sy), Size(22f * sx, 34f * sy), r)
        val detColor = if (selected) PrototypeInkPaper else Color.White.copy(alpha = 0.50f)
        val arrow = Path().apply {
            moveTo(27f * sx, 23f * sy)
            cubicTo(29f * sx, 18f * sy, 34f * sx, 18f * sy, 36f * sx, 21f * sy)
            lineTo(36f * sx, 17f * sy)
            moveTo(36f * sx, 21f * sy)
            lineTo(32f * sx, 21f * sy)
        }
        drawPath(arrow, detColor, style = Stroke(2f * sx, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
private fun FolderTicketsIcon(tint: Color, selected: Boolean, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val sx = size.width / 64f
        val sy = size.height / 48f
        val top = Path().apply {
            moveTo(6f * sx, 6f * sy)
            lineTo(58f * sx, 6f * sy)
            lineTo(58f * sx, 15f * sy)
            arcTo(Rect(54f * sx, 15f * sy, 62f * sx, 23f * sy), 270f, -180f, false)
            lineTo(6f * sx, 23f * sy)
            arcTo(Rect(2f * sx, 15f * sy, 10f * sx, 23f * sy), 90f, -180f, false)
            close()
        }
        drawPath(top, tint.copy(alpha = 0.50f))
        val bot = Path().apply {
            moveTo(6f * sx, 21f * sy)
            lineTo(58f * sx, 21f * sy)
            lineTo(58f * sx, 28f * sy)
            arcTo(Rect(54f * sx, 28f * sy, 62f * sx, 36f * sy), 270f, -180f, false)
            lineTo(58f * sx, 43f * sy)
            lineTo(6f * sx, 43f * sy)
            lineTo(6f * sx, 36f * sy)
            arcTo(Rect(2f * sx, 28f * sy, 10f * sx, 36f * sy), 90f, -180f, false)
            close()
        }
        drawPath(bot, tint)
        val detColor = if (selected) PrototypeInkPaper else Color.White.copy(alpha = 0.50f)
        drawLine(
            detColor,
            Offset(44f * sx, 24f * sy),
            Offset(44f * sx, 42f * sy),
            2f * sx,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(2.5f * sx, 3f * sx), 0f),
        )
    }
}

@Composable
private fun VideoPolaroidIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val sx = size.width / 64f
        val sy = size.height / 48f
        fun drawFrame(tx: Float, ty: Float, deg: Float, alpha: Float) {
            translate(tx * sx, ty * sy) {
                rotate(deg, pivot = Offset(10f * sx, 13f * sy)) {
                    val frame = Path().apply {
                        fillType = androidx.compose.ui.graphics.PathFillType.EvenOdd
                        addRect(Rect(0f, 0f, 20f * sx, 26f * sy))
                        addRect(Rect(2.5f * sx, 2.5f * sy, 17.5f * sx, 17.5f * sy))
                    }
                    drawPath(frame, tint.copy(alpha = alpha))
                }
            }
        }
        drawFrame(8f, 8f, -8f, 0.55f)
        drawFrame(30f, 7f, 7f, 1f)
    }
}

@Composable
private fun VideoTicketsIcon(tint: Color, selected: Boolean, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val sx = size.width / 64f
        val sy = size.height / 48f
        val top = Path().apply {
            moveTo(6f * sx, 5f * sy)
            lineTo(58f * sx, 5f * sy)
            lineTo(58f * sx, 12f * sy)
            arcTo(Rect(54.5f * sx, 12f * sy, 61.5f * sx, 19f * sy), 270f, -180f, false)
            lineTo(6f * sx, 19f * sy)
            arcTo(Rect(2.5f * sx, 12f * sy, 9.5f * sx, 19f * sy), 90f, -180f, false)
            close()
        }
        drawPath(top, tint.copy(alpha = 0.55f))
        val bot = Path().apply {
            fillType = androidx.compose.ui.graphics.PathFillType.EvenOdd
            moveTo(6f * sx, 22f * sy)
            lineTo(58f * sx, 22f * sy)
            lineTo(58f * sx, 29f * sy)
            arcTo(Rect(54.5f * sx, 29f * sy, 61.5f * sx, 36f * sy), 270f, -180f, false)
            lineTo(58f * sx, 42f * sy)
            lineTo(6f * sx, 42f * sy)
            lineTo(6f * sx, 36f * sy)
            arcTo(Rect(2.5f * sx, 29f * sy, 9.5f * sx, 36f * sy), 90f, -180f, false)
            close()
            addRect(Rect(11f * sx, 27f * sy, 25f * sx, 39f * sy))
        }
        drawPath(bot, tint)
        val detColor = if (selected) PrototypeInkPaper else Color.White.copy(alpha = 0.45f)
        drawLine(
            detColor,
            Offset(46f * sx, 24f * sy),
            Offset(46f * sx, 42f * sy),
            2f * sx,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(2.5f * sx, 3f * sx), 0f),
        )
    }
}

@Composable
private fun VideoIndexIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val sx = size.width / 64f
        val sy = size.height / 48f
        val r = CornerRadius(1.5f * sx, 1.5f * sy)
        drawRoundRect(tint.copy(alpha = 0.50f), Offset(6f * sx, 5f * sy), Size(12f * sx, 9f * sy), r)
        drawRoundRect(tint.copy(alpha = 0.50f), Offset(22f * sx, 7f * sy), Size(36f * sx, 5f * sy), r)
        drawRoundRect(tint, Offset(6f * sx, 19f * sy), Size(12f * sx, 9f * sy), r)
        drawRoundRect(tint, Offset(22f * sx, 21f * sy), Size(36f * sx, 5f * sy), r)
        drawRoundRect(tint.copy(alpha = 0.50f), Offset(6f * sx, 33f * sy), Size(12f * sx, 9f * sy), r)
        drawRoundRect(tint.copy(alpha = 0.50f), Offset(22f * sx, 35f * sy), Size(26f * sx, 5f * sy), r)
    }
}

private object LibrarySheetPaperCache {
    private var grainTile: Bitmap? = null

    fun renderPanel(widthPx: Int, heightPx: Int, scale: Float, density: Float): ImageBitmap {
        val out = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val c = AndroidCanvas(out)
        val w = widthPx.toFloat()
        val h = heightPx.toFloat()
        val ox = 0f

        // Punched-hole left edge mask: circle (5.5*s) at x=0, y=10*s repeated every 20*s
        val cellH = 20f * scale * density
        val cellMid = 10f * scale * density
        val holeR = 5.5f * scale * density
        val panelPath = AndroidPath().apply {
            moveTo(ox, 0f)
            lineTo(ox + w, 0f)
            lineTo(ox + w, h)
            lineTo(ox, h)
            val count = ceil(h / cellH).toInt()
            for (i in count - 1 downTo 0) {
                val cy = i * cellH + cellMid
                if (cy - holeR < h && cy + holeR > 0f) {
                    lineTo(ox, (cy + holeR).coerceAtMost(h))
                    arcTo(
                        RectF(ox - holeR, cy - holeR, ox + holeR, cy + holeR),
                        90f,
                        -180f,
                        false,
                    )
                }
            }
            close()
        }

        c.save()
        c.clipPath(panelPath)

        // Base gradient: #CFC09A 0% -> #C4B58D 100%
        val basePaint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                ox,
                0f,
                ox,
                h,
                intArrayOf(0xFFCFC09A.toInt(), 0xFFC4B58D.toInt()),
                null,
                Shader.TileMode.CLAMP,
            )
        }
        c.drawRect(ox, 0f, ox + w, h, basePaint)

        // Paper grain var(--pg)
        val grain = getOrCreateGrainTile()
        val grainPaint = AndroidPaint(AndroidPaint.FILTER_BITMAP_FLAG).apply {
            shader = BitmapShader(grain, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT).apply {
                setLocalMatrix(Matrix().apply { setScale(density, density) })
            }
        }
        c.drawRect(ox, 0f, ox + w, h, grainPaint)

        // Light overlay var(--pl)
        val lightPaint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                ox,
                0f,
                ox,
                h,
                intArrayOf(0x4DFFF7DC, 0x00FFF7DC, 0x215A4218),
                floatArrayOf(0f, 0.42f, 1f),
                Shader.TileMode.CLAMP,
            )
        }
        c.drawRect(ox, 0f, ox + w, h, lightPaint)
        c.restore()
        return out.asImageBitmap()
    }

    @Synchronized
    private fun getOrCreateGrainTile(): Bitmap {
        grainTile?.let { return it }
        val size = 160
        val pixels = IntArray(size * size)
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
