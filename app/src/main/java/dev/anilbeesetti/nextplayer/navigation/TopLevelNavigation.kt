package dev.anilbeesetti.nextplayer.navigation

import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Canvas as AndroidCanvas
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint as AndroidPaint
import android.graphics.Shader
import android.os.Build
import android.view.RoundedCorner
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.animateBounds
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Transition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LookaheadScope
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavEntryDecorator
import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import kotlin.math.floor
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.scene.Scene
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import dev.anilbeesetti.nextplayer.core.common.extensions.isTelevision
import dev.anilbeesetti.nextplayer.core.ui.R
import dev.anilbeesetti.nextplayer.core.ui.components.TopLevelFabKey
import dev.anilbeesetti.nextplayer.core.ui.components.TopLevelFabState
import dev.anilbeesetti.nextplayer.core.ui.components.thenIf
import dev.anilbeesetti.nextplayer.core.ui.components.tvFocusRing
import dev.anilbeesetti.nextplayer.core.ui.designsystem.NextIcons
import dev.anilbeesetti.nextplayer.core.ui.theme.BricolageGrotesque
import dev.anilbeesetti.nextplayer.core.ui.theme.JetBrainsMono
import dev.anilbeesetti.nextplayer.core.ui.theme.LocalAppAccent
import dev.anilbeesetti.nextplayer.core.ui.theme.PrototypeBorder
import dev.anilbeesetti.nextplayer.core.ui.theme.PrototypeBorderStrong
import dev.anilbeesetti.nextplayer.core.ui.theme.PrototypeInk
import dev.anilbeesetti.nextplayer.core.ui.theme.PrototypeInkDim
import dev.anilbeesetti.nextplayer.core.ui.theme.PrototypeInkMuted
import dev.anilbeesetti.nextplayer.core.ui.components.bottomNavHeightDp
import dev.anilbeesetti.nextplayer.core.ui.components.crateScaleFactor
import dev.anilbeesetti.nextplayer.core.ui.components.rememberAnimationsEnabled
import kotlinx.coroutines.launch
import dev.anilbeesetti.nextplayer.core.ui.theme.PrototypeInkPaper
import dev.anilbeesetti.nextplayer.core.ui.theme.PrototypePaper0
import dev.anilbeesetti.nextplayer.core.ui.theme.PrototypeSurface
import dev.anilbeesetti.nextplayer.feature.more.navigation.MoreRoute
import dev.anilbeesetti.nextplayer.feature.network.navigation.NetworkRoute
import dev.anilbeesetti.nextplayer.feature.playlist.navigation.PlaylistListRoute
import dev.anilbeesetti.nextplayer.feature.videopicker.navigation.MediaPickerRoute
import dev.anilbeesetti.nextplayer.settings.navigation.navigateToSettings

/**
 * Top-level destinations shown in the left rail. The first entry is the start (exit)
 * destination — pressing back from any other tab returns here before leaving the app.
 */
enum class TopLevelDestination(
    val route: NavKey,
    val icon: ImageVector,
    @StringRes val labelRes: Int,
    val fabKey: String? = null,
    val number: String,
    val railLabel: String,
) {
    MEDIA(
        MediaPickerRoute(),
        NextIcons.Home,
        R.string.home,
        fabKey = null,
        number = "01",
        railLabel = "HOME",
    ),
    PLAYLISTS(
        PlaylistListRoute,
        NextIcons.Playlist,
        R.string.playlists,
        TopLevelFabKey.PLAYLISTS,
        number = "02",
        railLabel = "LISTS",
    ),
    NETWORK(
        NetworkRoute,
        NextIcons.Network,
        R.string.network,
        TopLevelFabKey.NETWORK,
        number = "03",
        railLabel = "NET",
    ),
    MORE(
        MoreRoute,
        NextIcons.More,
        R.string.more,
        fabKey = null,
        number = "04",
        railLabel = "MORE",
    ),
}

@Composable
fun rememberTopLevelNavState(): TopLevelNavState {
    val destinations = TopLevelDestination.entries
    // Each tab keeps its own back stack; rememberNavBackStack persists it across config change and
    // process death.
    val backStacks = destinations.associate { dest ->
        val backStack = rememberNavBackStack(dest.route)
        backStack.ensureRoot(dest.route)
        dest.route to backStack
    }
    val selectedIndex = rememberSaveable { mutableIntStateOf(value = 0) }
    return remember(
        backStacks,
        selectedIndex,
    ) {
        TopLevelNavState(
            destinations = destinations,
            backStacks = backStacks,
            selectedIndexState = selectedIndex,
        )
    }
}

/** Placeholder root inside NavDisplay while the real MEDIA root stays persistently mounted underneath. */
internal data object EmptyHomeSlotKey : NavKey

/**
 * Holds the per-tab back stacks and the currently selected tab, and flattens them into the single
 * list of entries that [androidx.navigation3.ui.NavDisplay] renders.
 *
 * The start tab's root entry is kept permanently mounted underneath [androidx.navigation3.ui.NavDisplay]
 * so returning to Home never re-composes the crate or reloads thumbnails.
 */
@Stable
class TopLevelNavState(
    val destinations: List<TopLevelDestination>,
    val backStacks: Map<NavKey, NavBackStack<NavKey>>,
    private val selectedIndexState: MutableIntState,
) {
    var selectedIndex by selectedIndexState
        private set

    internal var lastTabDirection: Int = 1
        private set

    internal var previousSelectedIndex: Int = 0
        private set

    val startRoute: NavKey get() = destinations.first().route

    val topLevelRoute: NavKey get() = destinations[selectedIndex].route

    /** The back stack of the currently selected tab — navigation targets are added here. */
    val currentStack: NavBackStack<NavKey> get() = backStacks.getValue(key = topLevelRoute)

    val isHomeRootActive: Boolean
        get() = selectedIndex == 0 && currentStack.size == 1

    private val mediaRootContentKey: Any = NavEntry(key = startRoute) {}.contentKey
    private val emptyHomeSlotContentKey: Any = NavEntry(key = EmptyHomeSlotKey) {}.contentKey

    /** Raw routes and Navigation 3 content keys for the top-level destinations. */
    val topLevelContentKeys: Set<Any> = (destinations.flatMap { dest ->
        listOf(
            dest.route,
            NavEntry(key = dest.route) {}.contentKey,
        )
    } + listOf(EmptyHomeSlotKey, emptyHomeSlotContentKey)).toSet()

    /** True when [contentKey] is the persistent Home root rendered outside [androidx.navigation3.ui.NavDisplay]. */
    fun isMediaRootKey(contentKey: Any?): Boolean =
        contentKey == startRoute || contentKey == mediaRootContentKey

    /** True when [contentKey] is the empty placeholder slot inside [androidx.navigation3.ui.NavDisplay]. */
    fun isEmptyHomeSlotKey(contentKey: Any?): Boolean =
        contentKey == EmptyHomeSlotKey || contentKey == emptyHomeSlotContentKey

    /**
     * Only entries actually rendered inside [androidx.navigation3.ui.NavDisplay] may read
     * `LocalNavAnimatedContentScope`. The persistent Home root is animated by its own outer
     * `graphicsLayer` in `MainActivity`, so it must skip `navigationTransitionModifier`.
     */
    fun shouldApplyNavTransition(contentKey: Any?): Boolean =
        !isMediaRootKey(contentKey) && !isEmptyHomeSlotKey(contentKey)

    fun switchTo(route: NavKey) {
        val index = destinations.indexOfFirst { it.route == route }
        if (index >= 0 && index != selectedIndex) {
            previousSelectedIndex = selectedIndex
            lastTabDirection = if (index > selectedIndex) 1 else -1
            selectedIndex = index
        }
    }

    fun goBack() {
        val stack = currentStack
        when {
            stack.size > 1 -> stack.removeLastOrNull()
            selectedIndex != 0 -> {
                previousSelectedIndex = selectedIndex
                lastTabDirection = -1
                selectedIndex = 0
            }
        }
    }

    private fun destinationIndexFor(contentKey: Any?): Int {
        if (contentKey == null) return -1
        if (isEmptyHomeSlotKey(contentKey)) {
            return 0
        }
        return destinations.indexOfFirst { dest ->
            dest.route == contentKey || NavEntry(key = dest.route) {}.contentKey == contentKey
        }
    }

    internal fun tabDirectionBetween(initial: Scene<NavKey>, target: Scene<NavKey>): Int {
        val i = destinationIndexFor(initial.entries.lastOrNull()?.contentKey)
        val t = destinationIndexFor(target.entries.lastOrNull()?.contentKey)
        return if (i >= 0 && t >= 0 && i != t) {
            if (t > i) 1 else -1
        } else {
            lastTabDirection
        }
    }

    @Composable
    fun rememberMediaDecoratedEntries(
        entryProvider: (NavKey) -> NavEntry<NavKey>,
        entryDecorator: NavEntryDecorator<NavKey>,
    ): List<NavEntry<NavKey>> = rememberDecoratedNavEntries(
        backStack = backStacks.getValue(startRoute),
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
            entryDecorator,
        ),
        entryProvider = entryProvider,
    )

    @Composable
    fun rememberOverlayEntries(
        mediaEntries: List<NavEntry<NavKey>>,
        entryProvider: (NavKey) -> NavEntry<NavKey>,
        entryDecorator: NavEntryDecorator<NavKey>,
    ): SnapshotStateList<NavEntry<NavKey>> {
        val slotEntry = remember {
            NavEntry<NavKey>(key = EmptyHomeSlotKey) {
                Box(modifier = Modifier.fillMaxSize())
            }
        }
        val activeSecondaryEntries = if (selectedIndex != 0) {
            rememberDecoratedNavEntries(
                backStack = backStacks.getValue(topLevelRoute),
                entryDecorators = listOf(
                    rememberSaveableStateHolderNavEntryDecorator(),
                    rememberViewModelStoreNavEntryDecorator(),
                    entryDecorator,
                ),
                entryProvider = entryProvider,
            )
        } else {
            emptyList()
        }
        val mediaSnapshot = mediaEntries.toList()
        val secondarySnapshot = activeSecondaryEntries.toList()
        return remember(slotEntry, selectedIndex, mediaSnapshot, secondarySnapshot) {
            if (selectedIndex == 0) {
                if (mediaSnapshot.size > 1) {
                    (listOf(slotEntry) + mediaSnapshot.drop(1)).toMutableStateList()
                } else {
                    listOf(slotEntry).toMutableStateList()
                }
            } else {
                (listOf(slotEntry) + secondarySnapshot).toMutableStateList()
            }
        }
    }
}

fun TopLevelNavState.isNavigationBetweenTopLevelDestinations(
    initialState: Scene<NavKey>,
    targetState: Scene<NavKey>,
): Boolean = topLevelContentKeys.run {
    contains(initialState.entries.lastOrNull()?.contentKey) &&
        contains(targetState.entries.lastOrNull()?.contentKey)
}

// Timings measured from the system activity transition (ColorOS 16 Settings), which apps can't
// borrow directly for in-activity navigation.
private const val PUSH_DURATION_MILLIS = 320
private const val POP_DURATION_MILLIS = 360
private val PushEasing = CubicBezierEasing(
    0.3f,
    0.7f,
    0.5f,
    1f,
)
private val PopEasing = CubicBezierEasing(
    0.3f,
    0.3f,
    0.3f,
    1f,
)
private const val PARALLAX_FRACTION = 0.3f
private const val PREDICTIVE_PARALLAX_FRACTION = 0.25f
private const val MAX_SCRIM_ALPHA = 0.5f

// Quick Back can select the pop spec while the animated scenes still describe the push.
// Keep the direction tied to those scenes so the slide can reverse smoothly.
private fun Scene<NavKey>.isPoppingTo(targetState: Scene<NavKey>): Boolean = previousEntries.any {
    it.contentKey == targetState.entries.lastOrNull()?.contentKey
}

internal const val TAB_SWAP_DURATION_MILLIS = 280
internal const val TAB_EXIT_FADE_MILLIS = 100
internal const val TAB_ENTER_FADE_DELAY_MILLIS = 90
internal const val TAB_ENTER_FADE_MILLIS = 190
internal val TabSwingEasing = CubicBezierEasing(0.2f, 0.9f, 0.3f, 1.0f)

internal fun TopLevelNavState.navigationTransition(
    initialState: Scene<NavKey>,
    targetState: Scene<NavKey>,
    isPredictive: Boolean = false,
): ContentTransform {
    if (isNavigationBetweenTopLevelDestinations(
            initialState = initialState,
            targetState = targetState,
        )
    ) {
        // Timing shell only; actual paper-sheet swing runs via graphicsLayer in navigationTransitionModifier
        // so there is zero layout work per frame and no messy crossfade overlap.
        return ContentTransform(
            targetContentEnter = fadeIn(
                animationSpec = tween(durationMillis = 1, delayMillis = TAB_ENTER_FADE_DELAY_MILLIS),
            ),
            initialContentExit = fadeOut(
                animationSpec = tween(durationMillis = TAB_EXIT_FADE_MILLIS, easing = FastOutSlowInEasing),
            ),
            targetContentZIndex = 1f,
        )
    }

    val isPop = initialState.isPoppingTo(targetState)
    // Predictive back seeks this transition with the gesture progress, so keep it linear to track
    // the finger.
    val animationSpec = when {
        isPredictive -> tween<IntOffset>(
            durationMillis = POP_DURATION_MILLIS,
            easing = LinearEasing,
        )

        isPop -> tween(
            durationMillis = POP_DURATION_MILLIS,
            easing = PopEasing,
        )

        else -> tween(
            durationMillis = PUSH_DURATION_MILLIS,
            easing = PushEasing,
        )
    }
    val parallax = if (isPredictive) PREDICTIVE_PARALLAX_FRACTION else PARALLAX_FRACTION
    return ContentTransform(
        targetContentEnter = slideInHorizontally(
            initialOffsetX = { if (isPop) -(it * parallax).toInt() else it },
            animationSpec = animationSpec,
        ),
        initialContentExit = slideOutHorizontally(
            targetOffsetX = { if (isPop) it else -(it * parallax).toInt() },
            animationSpec = animationSpec,
        ),
        targetContentZIndex = if (isPop) -1f else 1f,
    )
}

/**
 * Matches the system activity transition: dims the screen underneath a push or pop and clips the
 * screen on top to the display's rounded corners, when the system reports them.
 */
@Composable
internal fun TopLevelNavState.navigationTransitionModifier(entry: NavEntry<NavKey>): Modifier {
    val visibility = LocalNavAnimatedContentScope.current.transition

    @Suppress("UNCHECKED_CAST")
    val scenes = visibility.parentTransition as? Transition<Scene<NavKey>> ?: return Modifier
    val initialState = scenes.currentState
    val targetState = scenes.targetState
    val isPop = initialState.isPoppingTo(targetState)
    val scrimAlpha = visibility.animateFloat(
        transitionSpec = {
            tween(
                durationMillis = if (isPop) POP_DURATION_MILLIS else PUSH_DURATION_MILLIS,
                easing = LinearEasing,
            )
        },
        label = "navigation_scrim",
    ) { if (it == EnterExitState.Visible) 0f else MAX_SCRIM_ALPHA }
    val cornerShape = rememberDisplayCornerShape()

    if (initialState == targetState) {
        return Modifier
    }
    if (isNavigationBetweenTopLevelDestinations(initialState, targetState)) {
        val dir = tabDirectionBetween(initialState, targetState)
        if (isEmptyHomeSlotKey(entry.contentKey)) return Modifier

        val enterExitProgress = visibility.animateFloat(
            transitionSpec = {
                tween(durationMillis = TAB_SWAP_DURATION_MILLIS, easing = TabSwingEasing)
            },
            label = "tab_swing_progress",
        ) { state -> if (state == EnterExitState.Visible) 1f else 0f }

        val sheetAlpha = visibility.animateFloat(
            transitionSpec = {
                if (this.targetState == EnterExitState.Visible) {
                    tween(
                        durationMillis = TAB_ENTER_FADE_MILLIS,
                        delayMillis = TAB_ENTER_FADE_DELAY_MILLIS,
                        easing = TabSwingEasing,
                    )
                } else {
                    tween(
                        durationMillis = TAB_EXIT_FADE_MILLIS,
                        easing = FastOutSlowInEasing,
                    )
                }
            },
            label = "tab_swing_alpha",
        ) { state -> if (state == EnterExitState.Visible) 1f else 0f }

        val isEntering = visibility.targetState == EnterExitState.Visible
        return Modifier.graphicsLayer {
            val p = enterExitProgress.value
            val offFrac = if (isEntering) dir * 0.28f * (1f - p) else -dir * 0.22f * (1f - p)
            translationX = size.width * offFrac
            val s = lerp(0.96f, 1f, p)
            scaleX = s
            scaleY = s
            rotationZ = if (isEntering) dir * 1.2f * (1f - p) else -dir * 1.0f * (1f - p)
            alpha = sheetAlpha.value
        }
    }
    val bottomScene = if (isPop) targetState else initialState
    return if (entry.contentKey == bottomScene.entries.lastOrNull()?.contentKey) {
        Modifier.drawWithContent {
            drawContent()
            drawRect(
                color = Color.Black,
                alpha = scrimAlpha.value,
            )
        }
    } else {
        Modifier.thenIf(cornerShape != null) { clip(cornerShape!!) }
    }
}

@Composable
private fun rememberDisplayCornerShape(): Shape? {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return null
    val insets = LocalView.current.rootWindowInsets ?: return null
    return remember(insets) {
        fun radius(position: Int) = insets.getRoundedCorner(position)?.radius?.toFloat() ?: 0f
        val topLeft = radius(RoundedCorner.POSITION_TOP_LEFT)
        val topRight = radius(RoundedCorner.POSITION_TOP_RIGHT)
        val bottomRight = radius(RoundedCorner.POSITION_BOTTOM_RIGHT)
        val bottomLeft = radius(RoundedCorner.POSITION_BOTTOM_LEFT)
        if (topLeft + topRight + bottomRight + bottomLeft == 0f) {
            null
        } else {
            AbsoluteRoundedCornerShape(
                topLeft = topLeft,
                topRight = topRight,
                bottomRight = bottomRight,
                bottomLeft = bottomLeft,
            )
        }
    }
}

@Composable
fun NextNavigationBar(
    state: TopLevelNavState,
    fabState: TopLevelFabState?,
    contentFocusRequester: FocusRequester,
    fabFocusRequester: FocusRequester,
    showFabOnly: Boolean = false,
) {
    val isTv = LocalContext.current.isTelevision
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .thenIf(condition = !showFabOnly) {
                background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            MaterialTheme.colorScheme.background,
                        ),
                    ),
                )
            }
            .navigationBarsPadding()
            .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
            .padding(bottom = 12.dp)
            .padding(horizontal = 16.dp)
            .thenIf(condition = !showFabOnly) { pointerInput(key1 = Unit) {} },
        contentAlignment = Alignment.BottomCenter,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (!showFabOnly) {
                NavigationView(
                    destinations = state.destinations,
                    isSelected = { it.route == state.topLevelRoute },
                    onDestinationClick = { state.switchTo(it.route) },
                )
            } else {
                Spacer(Modifier.weight(weight = 1f))
            }

            fabState?.let { fab ->
                FloatingActionButton(
                    onClick = fab.onClick,
                    modifier = Modifier
                        .testTag(tag = "top_level_fab")
                        .focusRequester(focusRequester = fabFocusRequester)
                        .tvFocusRing(shape = MaterialTheme.shapes.large)
                        .focusProperties {
                            if (isTv) {
                                up =
                                    fab.upFocusRequester.takeUnless { it == FocusRequester.Default }
                                        ?: contentFocusRequester
                            }
                        },
                    shape = MaterialTheme.shapes.large,
                ) {
                    AnimatedContent(
                        targetState = fab,
                        transitionSpec = {
                            fadeIn(
                                animationSpec = tween(
                                    durationMillis = 250,
                                    easing = FastOutSlowInEasing,
                                ),
                            ) +
                                scaleIn(
                                    animationSpec = tween(
                                        durationMillis = 250,
                                        easing = FastOutSlowInEasing,
                                    ),
                                    initialScale = 0.25f,
                                ) togetherWith
                                fadeOut(
                                    animationSpec = tween(
                                        durationMillis = 250,
                                        easing = FastOutSlowInEasing,
                                    ),
                                ) +
                                scaleOut(
                                    animationSpec = tween(
                                        durationMillis = 250,
                                        easing = FastOutSlowInEasing,
                                    ),
                                    targetScale = 0.25f,
                                )
                        },
                        label = "fab_icon_swap",
                    ) { fab ->
                        Icon(
                            imageVector = fab.icon,
                            contentDescription = null,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NavigationView(
    modifier: Modifier = Modifier,
    destinations: List<TopLevelDestination>,
    isSelected: (TopLevelDestination) -> Boolean,
    onDestinationClick: (TopLevelDestination) -> Unit,
) {
    val animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec<Rect>()
    val boundsTransform = remember { BoundsTransform { _, _ -> animationSpec } }

    Box(
        modifier = modifier
            .graphicsLayer(
                shadowElevation = with(LocalDensity.current) { 6.dp.toPx() },
                shape = CircleShape,
            )
            .clip(shape = CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(4.dp),
    ) {
        LookaheadScope {
            val pill = remember {
                movableContentOf<BoxScope> { scope ->
                    with(receiver = scope) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .animateBounds(
                                    lookaheadScope = this@LookaheadScope,
                                    boundsTransform = boundsTransform,
                                )
                                .clip(shape = CircleShape)
                                .background(MaterialTheme.colorScheme.secondaryContainer),
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                destinations.forEach { destination ->
                    val isSelected = isSelected(destination)
                    Box(
                        modifier = Modifier.zIndex(zIndex = if (isSelected) 0f else 1f),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (isSelected) {
                            pill(this)
                        }
                        Column(
                            Modifier
                                .tvFocusRing(shape = RoundedCornerShape(99.dp))
                                .clip(shape = CircleShape)
                                .selectable(
                                    selected = isSelected,
                                    onClick = { onDestinationClick(destination) },
                                    role = Role.Tab,
                                    indication = null,
                                    interactionSource = null,
                                )
                                .padding(
                                    horizontal = 16.dp,
                                    vertical = 12.dp,
                                ),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            CompositionLocalProvider(
                                value = LocalContentColor provides if (isSelected) {
                                    MaterialTheme.colorScheme.onSecondaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            ) {
                                Icon(
                                    imageVector = destination.icon,
                                    contentDescription = stringResource(destination.labelRes),
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

val RailMarkerSpring = spring<Dp>(
    dampingRatio = 0.75f,
    stiffness = Spring.StiffnessMediumLow,
)

@Composable
internal fun rememberSoftHaptic(): () -> Unit {
    val view = LocalView.current
    return remember(view) {
        {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                view.performHapticFeedback(HapticFeedbackConstants.SEGMENT_TICK)
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
            } else {
                view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
            }
        }
    }
}

private val TabSpringEasing = CubicBezierEasing(0.3f, 1.9f, 0.5f, 1f)
private val TabPopEasing = CubicBezierEasing(0.3f, 1.6f, 0.5f, 1f)

private val RailInactiveBg = Color(0xFF2B2518)
private val RailInactiveInk = Color(0xFFA39A82)
private val RailInactiveHighlight = Color(0x24D9CBA6) // rgba(217,203,166,.14)
private val RailInactiveEdgeShadow = Color(0xFF120F09)
private val RailActiveEdgeShadow = Color(0xFF8D7F58)

@Composable
fun NextNavigationRail(
    state: TopLevelNavState,
    modifier: Modifier = Modifier,
    railWidth: Dp = 106.dp,
    topBarHeight: Dp = 0.dp,
    onSettingsClick: () -> Unit = { state.currentStack.navigateToSettings() },
) {
    val config = LocalConfiguration.current
    val compact = config.screenHeightDp < 520
    val sc = crateScaleFactor(config.screenWidthDp, config.screenHeightDp)
    val animationsEnabled = rememberAnimationsEnabled()
    val performSoftHaptic = rememberSoftHaptic()
    val density = LocalDensity.current

    val destinations = state.destinations
    val selectedIndex = state.selectedIndex.coerceIn(0, destinations.lastIndex)

    val railPadV = if (compact) 8.dp else 14.dp
    val tabsMarginV = if (compact) 4.dp else 8.dp
    val stickOut = if (compact) 10.dp else (16f * sc).dp
    val cornerR = (14f * sc).dp
    val iconSize = (19f * sc).dp
    val iconStroke = (1.7f * sc).dp
    val labelSize = ((if (compact) 9.5f else 11f) * sc).sp

    Box(
        modifier = modifier
            .width(railWidth)
            .fillMaxHeight()
            .windowInsetsPadding(
                WindowInsets.displayCutout.only(WindowInsetsSides.Start + WindowInsetsSides.Top),
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(top = topBarHeight)
                .navigationBarsPadding()
                .padding(vertical = railPadV),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(vertical = tabsMarginV),
            ) {
                val totalH = maxHeight
                val count = destinations.size.coerceAtLeast(1)
                val tabsGap = if (compact) {
                    4.dp
                } else {
                    (totalH * 0.016f).coerceIn(4.dp, 12.dp)
                }
                val availPerTab = ((totalH - tabsGap * (count - 1)) / count)
                    .coerceIn(0.dp, 112.dp)

                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(tabsGap, Alignment.CenterVertically),
                    horizontalAlignment = Alignment.Start,
                ) {
                    destinations.forEachIndexed { index, destination ->
                        val isSelected = index == selectedIndex
                        val fullTabWidth = (railWidth + stickOut).coerceAtLeast(48.dp)
                        val fullTabWidthPx = with(density) { fullTabWidth.roundToPx() }
                        val railWidthPx = with(density) { railWidth.roundToPx() }
                        val stickOutPx = with(density) { stickOut.toPx() }
                        val tabShape = RoundedCornerShape(topEnd = cornerR, bottomEnd = cornerR)
                        val interactionSource = remember { MutableInteractionSource() }
                        val isPressed by interactionSource.collectIsPressedAsState()
                        val tabContentDesc = stringResource(destination.labelRes)

                        val activeProgress = animateFloatAsState(
                            targetValue = if (isSelected) 1f else 0f,
                            animationSpec = if (animationsEnabled) tween(550, easing = TabSpringEasing) else snap(),
                            label = "rail_tab_spring",
                        )
                        val colorProgress = animateFloatAsState(
                            targetValue = if (isSelected) 1f else 0f,
                            animationSpec = if (animationsEnabled) tween(180) else snap(),
                            label = "rail_tab_color",
                        )
                        val shadowProgress = animateFloatAsState(
                            targetValue = if (isSelected) 1f else 0f,
                            animationSpec = if (animationsEnabled) tween(350) else snap(),
                            label = "rail_tab_shadow",
                        )
                        val pressProgress = animateFloatAsState(
                            targetValue = if (isPressed) 1f else 0f,
                            animationSpec = if (animationsEnabled) tween(180) else snap(),
                            label = "rail_tab_press",
                        )
                        val popY = remember { Animatable(0f) }
                        val popScale = remember { Animatable(1f) }
                        var prevSelected by remember { mutableStateOf(isSelected) }
                        LaunchedEffect(isSelected, animationsEnabled) {
                            if (isSelected && !prevSelected && animationsEnabled) {
                                launch {
                                    popY.snapTo(8f)
                                    popY.animateTo(
                                        targetValue = 0f,
                                        animationSpec = keyframes {
                                            durationMillis = 550
                                            8f at 0 using TabPopEasing
                                            -3f at 330 using TabPopEasing
                                            0f at 550
                                        },
                                    )
                                }
                                launch {
                                    popScale.snapTo(0.7f)
                                    popScale.animateTo(
                                        targetValue = 1f,
                                        animationSpec = keyframes {
                                            durationMillis = 550
                                            0.7f at 0 using TabPopEasing
                                            1.18f at 330 using TabPopEasing
                                            1f at 550
                                        },
                                    )
                                }
                            } else if (!isSelected || !animationsEnabled) {
                                popY.snapTo(0f)
                                popScale.snapTo(1f)
                            }
                            prevSelected = isSelected
                        }

                        Box(
                            modifier = Modifier
                                .height(availPerTab)
                                .widthIn(min = 48.dp)
                                .zIndex(if (isSelected) 2f else 1f)
                                .layout { measurable, constraints ->
                                    val placeable = measurable.measure(
                                        constraints.copy(minWidth = fullTabWidthPx, maxWidth = fullTabWidthPx),
                                    )
                                    layout(railWidthPx, placeable.height) {
                                        placeable.placeRelative(0, 0)
                                    }
                                }
                                .graphicsLayer {
                                    val stickShift = stickOutPx * (1f - activeProgress.value)
                                    val pressShift = -3.dp.toPx() * pressProgress.value
                                    translationX = -stickShift + pressShift
                                    val ps = lerp(1f, 0.97f, pressProgress.value)
                                    scaleX = ps
                                    scaleY = ps
                                }
                                .drawWithContent {
                                    val clipLeft = (stickOutPx * (1f - activeProgress.value)).coerceAtLeast(0f)
                                    clipRect(
                                        left = clipLeft,
                                        top = -1000f,
                                        right = size.width + 1000f,
                                        bottom = size.height + 1000f,
                                    ) {
                                        this@drawWithContent.drawContent()
                                    }
                                }
                                .drawWithCache {
                                    val rPx = cornerR.toPx()
                                    val w = size.width
                                    val h = size.height
                                    val edgePx = (3f * sc).dp.toPx()
                                    val activeBmp = RailPaperCache.renderActiveTab(
                                        widthPx = w.toInt().coerceAtLeast(1),
                                        heightPx = h.toInt().coerceAtLeast(1),
                                        radiusPx = rPx,
                                        density = density.density,
                                    )
                                    val tabPath = Path().apply {
                                        addRoundRect(
                                            RoundRect(
                                                left = 0f,
                                                top = 0f,
                                                right = w,
                                                bottom = h,
                                                topRightCornerRadius = CornerRadius(rPx, rPx),
                                                bottomRightCornerRadius = CornerRadius(rPx, rPx),
                                            ),
                                        )
                                    }
                                    onDrawBehind {
                                        val sp = shadowProgress.value.coerceIn(0f, 1f)
                                        val cp = colorProgress.value.coerceIn(0f, 1f)
                                        // Soft drop shadow using the same rounded tabPath
                                        val shadowOffX = lerp(5.dp.toPx(), 6.dp.toPx(), sp)
                                        val shadowOffY = lerp(6.dp.toPx(), 4.dp.toPx(), sp)
                                        val shadowAlpha = lerp(0.25f, 0.28f, sp)
                                        translate(left = shadowOffX, top = shadowOffY) {
                                            drawPath(
                                                path = tabPath,
                                                color = Color.Black.copy(alpha = shadowAlpha),
                                            )
                                        }
                                        // 3dp * sc right edge shadow (#120F09 -> #8D7F58), same rounded shape
                                        translate(left = edgePx, top = 0f) {
                                            drawPath(
                                                path = tabPath,
                                                color = lerp(RailInactiveEdgeShadow, RailActiveEdgeShadow, sp),
                                            )
                                        }
                                        if (cp < 1f) {
                                            drawPath(path = tabPath, color = RailInactiveBg)
                                            clipPath(tabPath) {
                                                drawRect(
                                                    color = RailInactiveHighlight,
                                                    topLeft = Offset.Zero,
                                                    size = Size(w, 1.dp.toPx()),
                                                )
                                            }
                                        }
                                        if (cp > 0f) {
                                            drawImage(activeBmp, alpha = cp)
                                        }
                                    }
                                }
                                .semantics { contentDescription = tabContentDesc }
                                .selectable(
                                    selected = isSelected,
                                    onClick = {
                                        performSoftHaptic()
                                        state.switchTo(destination.route)
                                    },
                                    role = Role.Tab,
                                    indication = null,
                                    interactionSource = interactionSource,
                                )
                                .tvFocusRing(shape = tabShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            val cp = colorProgress.value.coerceIn(0f, 1f)
                            val fg = lerp(RailInactiveInk, PrototypeInkPaper, cp)
                            val iconAlpha = lerp(0.70f, 1f, cp)
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy((8f * sc).dp, Alignment.CenterVertically),
                            ) {
                                if (!compact) {
                                    Box(
                                        modifier = Modifier.graphicsLayer {
                                            translationY = popY.value.dp.toPx()
                                            scaleX = popScale.value
                                            scaleY = popScale.value
                                        },
                                    ) {
                                        RailTabIcon(
                                            destination = destination,
                                            tint = fg.copy(alpha = iconAlpha),
                                            size = iconSize,
                                            strokeWidth = iconStroke,
                                        )
                                    }
                                }
                                Text(
                                    text = destination.railLabel,
                                    style = TextStyle(
                                        fontFamily = BricolageGrotesque,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = labelSize,
                                        letterSpacing = if (compact && railWidth <= 58.dp) 0.08.em else 0.24.em,
                                    ),
                                    color = fg,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }
                        }
                    }
                }
            }

            if (!compact) {
                val gearInteraction = remember { MutableInteractionSource() }
                val gearPressed by gearInteraction.collectIsPressedAsState()
                val settingsDesc = stringResource(R.string.settings)
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .graphicsLayer {
                            if (gearPressed) {
                                translationX = -3.dp.toPx()
                                scaleX = 0.97f
                                scaleY = 0.97f
                            }
                        }
                        .semantics { contentDescription = settingsDesc }
                        .clickable(
                            interactionSource = gearInteraction,
                            indication = null,
                            onClick = {
                                performSoftHaptic()
                                onSettingsClick()
                            },
                        )
                        .tvFocusRing(shape = CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    RailGearIcon(
                        size = iconSize,
                        strokeWidth = (1.8f * sc).dp,
                        tint = PrototypePaper0,
                    )
                }
            }
        }
    }
}

@Composable
private fun RailTabIcon(
    destination: TopLevelDestination,
    tint: Color,
    size: Dp,
    strokeWidth: Dp,
) {
    Canvas(modifier = Modifier.size(size)) {
        val sx = this.size.width / 24f
        val sy = this.size.height / 24f
        val stroke = Stroke(
            width = strokeWidth.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )
        when (destination) {
            TopLevelDestination.MEDIA -> {
                // <path d="M4 11l8-6.5 8 6.5"/><path d="M6.5 9.5v10h11v-10"/><path d="M10 19.5v-5h4v5"/>
                val roof = Path().apply {
                    moveTo(4f * sx, 11f * sy)
                    lineTo(12f * sx, 4.5f * sy)
                    lineTo(20f * sx, 11f * sy)
                }
                val body = Path().apply {
                    moveTo(6.5f * sx, 9.5f * sy)
                    lineTo(6.5f * sx, 19.5f * sy)
                    lineTo(17.5f * sx, 19.5f * sy)
                    lineTo(17.5f * sx, 9.5f * sy)
                }
                val door = Path().apply {
                    moveTo(10f * sx, 19.5f * sy)
                    lineTo(10f * sx, 14.5f * sy)
                    lineTo(14f * sx, 14.5f * sy)
                    lineTo(14f * sx, 19.5f * sy)
                }
                drawPath(roof, tint, style = stroke)
                drawPath(body, tint, style = stroke)
                drawPath(door, tint, style = stroke)
            }

            TopLevelDestination.PLAYLISTS -> {
                // <path d="M4 7h10M4 12h9M4 17h6"/><path d="M16.5 11.5v7l4.5-3.5z"/>
                drawLine(tint, Offset(4f * sx, 7f * sy), Offset(14f * sx, 7f * sy), stroke.width, StrokeCap.Round)
                drawLine(tint, Offset(4f * sx, 12f * sy), Offset(13f * sx, 12f * sy), stroke.width, StrokeCap.Round)
                drawLine(tint, Offset(4f * sx, 17f * sy), Offset(10f * sx, 17f * sy), stroke.width, StrokeCap.Round)
                val play = Path().apply {
                    moveTo(16.5f * sx, 11.5f * sy)
                    lineTo(16.5f * sx, 18.5f * sy)
                    lineTo(21f * sx, 15f * sy)
                    close()
                }
                drawPath(play, tint, style = stroke)
            }

            TopLevelDestination.NETWORK -> {
                // <circle cx="12" cy="12" r="8"/><path d="M4 12h16M12 4c2.5 2.4 3.4 5.2 3.4 8S14.5 17.6 12 20M12 4c-2.5 2.4-3.4 5.2-3.4 8s.9 5.6 3.4 8"/>
                drawCircle(tint, radius = 8f * sx, center = Offset(12f * sx, 12f * sy), style = stroke)
                drawLine(tint, Offset(4f * sx, 12f * sy), Offset(20f * sx, 12f * sy), stroke.width, StrokeCap.Round)
                val meridians = Path().apply {
                    moveTo(12f * sx, 4f * sy)
                    cubicTo(14.5f * sx, 6.4f * sy, 15.4f * sx, 9.2f * sy, 15.4f * sx, 12f * sy)
                    cubicTo(15.4f * sx, 14.8f * sy, 14.5f * sx, 17.6f * sy, 12f * sx, 20f * sy)
                    moveTo(12f * sx, 4f * sy)
                    cubicTo(9.5f * sx, 6.4f * sy, 8.6f * sx, 9.2f * sy, 8.6f * sx, 12f * sy)
                    cubicTo(8.6f * sx, 14.8f * sy, 9.5f * sx, 17.6f * sy, 12f * sx, 20f * sy)
                }
                drawPath(meridians, tint, style = stroke)
            }

            TopLevelDestination.MORE -> {
                // 3 filled circles r=1.5 at (6,12), (12,12), (18,12)
                for (cx in floatArrayOf(6f, 12f, 18f)) {
                    drawCircle(tint, radius = 1.5f * sx, center = Offset(cx * sx, 12f * sy))
                }
            }
        }
    }
}

@Composable
private fun RailGearIcon(
    size: Dp,
    strokeWidth: Dp,
    tint: Color,
) {
    Canvas(modifier = Modifier.size(size)) {
        val sx = this.size.width / 24f
        val sy = this.size.height / 24f
        val stroke = Stroke(
            width = strokeWidth.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )
        drawCircle(tint, radius = 3f * sx, center = Offset(12f * sx, 12f * sy), style = stroke)
        val rays = arrayOf(
            floatArrayOf(12f, 3f, 12f, 6f),
            floatArrayOf(12f, 18f, 12f, 21f),
            floatArrayOf(3f, 12f, 6f, 12f),
            floatArrayOf(18f, 12f, 21f, 12f),
            floatArrayOf(5.6f, 5.6f, 7.7f, 7.7f),
            floatArrayOf(16.3f, 16.3f, 18.4f, 18.4f),
            floatArrayOf(18.4f, 5.6f, 16.3f, 7.7f),
            floatArrayOf(7.7f, 16.3f, 5.6f, 18.4f),
        )
        for (r in rays) {
            drawLine(
                tint,
                Offset(r[0] * sx, r[1] * sy),
                Offset(r[2] * sx, r[3] * sy),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round,
            )
        }
    }
}

private object RailPaperCache {
    private var grainTile: Bitmap? = null

    fun renderActiveTab(
        widthPx: Int,
        heightPx: Int,
        radiusPx: Float,
        density: Float,
        topCornersOnly: Boolean = false,
    ): ImageBitmap {
        val out = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val c = AndroidCanvas(out)
        val w = widthPx.toFloat()
        val h = heightPx.toFloat()
        val radii = if (topCornersOnly) {
            floatArrayOf(radiusPx, radiusPx, radiusPx, radiusPx, 0f, 0f, 0f, 0f)
        } else {
            floatArrayOf(0f, 0f, radiusPx, radiusPx, radiusPx, radiusPx, 0f, 0f)
        }
        val clipPath = android.graphics.Path().apply {
            addRoundRect(
                android.graphics.RectF(0f, 0f, w, h),
                radii,
                android.graphics.Path.Direction.CW,
            )
        }
        c.save()
        c.clipPath(clipPath)

        // Base #D3C59E (views3.html:798)
        c.drawColor(0xFFD3C59E.toInt())

        // Paper grain var(--pg)
        val grain = getOrCreateGrainTile()
        val grainPaint = AndroidPaint(AndroidPaint.FILTER_BITMAP_FLAG).apply {
            shader = BitmapShader(grain, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT).apply {
                setLocalMatrix(Matrix().apply { setScale(density, density) })
            }
        }
        c.drawRect(0f, 0f, w, h, grainPaint)

        // Light overlay var(--pl): rgba(255,247,220,.30) 0%, 0 at 42%, rgba(90,66,24,.13) 100%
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

/**
 * Standing paper folder tabs bottom navigation bar (views3.html #bnav).
 *
 * Tabs sit flush against the window bottom edge with the real system navigation-bar inset
 * applied as bottom padding inside each tab, height [bottomNavHeightDp] (round(76 * sc)) +
 * system nav-bar inset, 10 * sc horizontal padding, 6 * sc gap, inactive 50 * sc dark tabs
 * (#2B2518) and active 64 * sc paper tab (#D3C59E + grain/light) rising 14 * sc above the others.
 */
@Composable
fun NextBottomRail(
    state: TopLevelNavState,
    modifier: Modifier = Modifier,
) {
    val config = LocalConfiguration.current
    val sc = crateScaleFactor(config.screenWidthDp, config.screenHeightDp)
    val navH = bottomNavHeightDp(config.screenWidthDp, config.screenHeightDp)
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val animationsEnabled = rememberAnimationsEnabled()
    val destinations = state.destinations
    val selectedIndex = state.selectedIndex.coerceIn(0, destinations.lastIndex)
    val performSoftHaptic = rememberSoftHaptic()
    val density = LocalDensity.current

    val hPad = (10f * sc).dp
    val tabGap = (6f * sc).dp
    val inactiveH = (50f * sc).dp
    val activeH = (64f * sc).dp
    val riseDp = activeH - inactiveH
    val risePx = with(density) { riseDp.toPx() }
    val cornerR = (12f * sc).dp
    val iconSize = (19f * sc).dp
    val iconStroke = (1.7f * sc).dp
    val iconGap = (5f * sc).dp
    val labelSize = (10.5f * sc).sp

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = hPad, end = hPad)
            .height(navH + navBarBottom),
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(tabGap),
            verticalAlignment = Alignment.Bottom,
        ) {
            destinations.forEachIndexed { index, destination ->
                val isSelected = index == selectedIndex
                val activeTabH = activeH.coerceAtLeast(48.dp) + navBarBottom
                val overshootPad = riseDp * 0.25f
                val totalTabH = activeTabH + overshootPad
                val activeTabHPx = with(density) { activeTabH.roundToPx() }
                val totalTabHPx = with(density) { totalTabH.roundToPx() }
                val tabShape = RoundedCornerShape(topStart = cornerR, topEnd = cornerR)
                val interactionSource = remember { MutableInteractionSource() }
                val isPressed by interactionSource.collectIsPressedAsState()
                val tabContentDesc = stringResource(destination.labelRes)

                val activeProgress = animateFloatAsState(
                    targetValue = if (isSelected) 1f else 0f,
                    animationSpec = if (animationsEnabled) tween(550, easing = TabSpringEasing) else snap(),
                    label = "bnav_tab_spring",
                )
                val colorProgress = animateFloatAsState(
                    targetValue = if (isSelected) 1f else 0f,
                    animationSpec = if (animationsEnabled) tween(180) else snap(),
                    label = "bnav_tab_color",
                )
                val shadowProgress = animateFloatAsState(
                    targetValue = if (isSelected) 1f else 0f,
                    animationSpec = if (animationsEnabled) tween(350) else snap(),
                    label = "bnav_tab_shadow",
                )
                val pressProgress = animateFloatAsState(
                    targetValue = if (isPressed) 1f else 0f,
                    animationSpec = if (animationsEnabled) tween(180) else snap(),
                    label = "bnav_tab_press",
                )
                val popY = remember { Animatable(0f) }
                val popScale = remember { Animatable(1f) }
                var prevSelected by remember { mutableStateOf(isSelected) }
                LaunchedEffect(isSelected, animationsEnabled) {
                    if (isSelected && !prevSelected && animationsEnabled) {
                        launch {
                            popY.snapTo(8f)
                            popY.animateTo(
                                targetValue = 0f,
                                animationSpec = keyframes {
                                    durationMillis = 550
                                    8f at 0 using TabPopEasing
                                    -3f at 330 using TabPopEasing
                                    0f at 550
                                },
                            )
                        }
                        launch {
                            popScale.snapTo(0.7f)
                            popScale.animateTo(
                                targetValue = 1f,
                                animationSpec = keyframes {
                                    durationMillis = 550
                                    0.7f at 0 using TabPopEasing
                                    1.18f at 330 using TabPopEasing
                                    1f at 550
                                },
                            )
                        }
                    } else if (!isSelected || !animationsEnabled) {
                        popY.snapTo(0f)
                        popScale.snapTo(1f)
                    }
                    prevSelected = isSelected
                }

                val cp = colorProgress.value.coerceIn(0f, 1f)
                val fg = lerp(RailInactiveInk, PrototypeInkPaper, cp)

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(activeTabH)
                        .heightIn(min = 48.dp + navBarBottom)
                        .zIndex(if (isSelected) 2f else 1f)
                        .layout { measurable, constraints ->
                            val placeable = measurable.measure(
                                constraints.copy(minHeight = totalTabHPx, maxHeight = totalTabHPx),
                            )
                            layout(placeable.width, activeTabHPx) {
                                placeable.placeRelative(0, 0)
                            }
                        }
                        .graphicsLayer {
                            val riseShift = risePx * (1f - activeProgress.value)
                            val pressShift = 3.dp.toPx() * pressProgress.value
                            translationY = riseShift + pressShift
                            val ps = lerp(1f, 0.96f, pressProgress.value)
                            scaleX = ps
                            scaleY = ps
                        }
                        .drawWithContent {
                            val riseShift = risePx * (1f - activeProgress.value)
                            val clipBottom = (activeTabHPx.toFloat() - riseShift).coerceIn(0f, size.height)
                            clipRect(
                                left = -1000f,
                                top = -1000f,
                                right = size.width + 1000f,
                                bottom = clipBottom,
                            ) {
                                this@drawWithContent.drawContent()
                            }
                        }
                        .drawWithCache {
                            val rPx = cornerR.toPx()
                            val w = size.width
                            val h = size.height
                            val activeEdgePx = (3f * sc).dp.toPx()
                            val inactiveEdgePx = (2f * sc).dp.toPx()
                            val tabPath = Path().apply {
                                addRoundRect(
                                    RoundRect(
                                        left = 0f,
                                        top = 0f,
                                        right = w,
                                        bottom = h,
                                        topLeftCornerRadius = CornerRadius(rPx, rPx),
                                        topRightCornerRadius = CornerRadius(rPx, rPx),
                                    ),
                                )
                            }
                            val activeBmp = RailPaperCache.renderActiveTab(
                                widthPx = w.toInt().coerceAtLeast(1),
                                heightPx = h.toInt().coerceAtLeast(1),
                                radiusPx = rPx,
                                density = density.density,
                                topCornersOnly = true,
                            )
                            onDrawBehind {
                                val sp = shadowProgress.value.coerceIn(0f, 1f)
                                val cProg = colorProgress.value.coerceIn(0f, 1f)
                                // Upward drop shadow interpolated between inactive (0 -5 10 .4) and active (0 -6 14 .45)
                                translate(left = 0f, top = lerp(-5.dp.toPx(), -6.dp.toPx(), sp)) {
                                    drawPath(path = tabPath, color = Color.Black.copy(alpha = lerp(0.14f, 0.16f, sp)))
                                }
                                translate(left = 0f, top = lerp(-3.dp.toPx(), -4.dp.toPx(), sp)) {
                                    drawPath(path = tabPath, color = Color.Black.copy(alpha = lerp(0.20f, 0.22f, sp)))
                                }
                                // Top edge shadow: 0 -2px*sc 0 #120F09 -> 0 -3px*sc 0 #8D7F58 (same rounded shape)
                                translate(left = 0f, top = lerp(-inactiveEdgePx, -activeEdgePx, sp)) {
                                    drawPath(path = tabPath, color = lerp(RailInactiveEdgeShadow, RailActiveEdgeShadow, sp))
                                }
                                if (cProg < 1f) {
                                    drawPath(path = tabPath, color = RailInactiveBg)
                                    clipPath(tabPath) {
                                        drawRoundRect(
                                            color = RailInactiveHighlight,
                                            topLeft = Offset(-1.dp.toPx(), 0.5.dp.toPx()),
                                            size = Size(w + 2.dp.toPx(), h + rPx),
                                            cornerRadius = CornerRadius(rPx, rPx),
                                            style = Stroke(width = 1.dp.toPx()),
                                        )
                                    }
                                }
                                if (cProg > 0f) {
                                    drawImage(activeBmp, alpha = cProg)
                                }
                            }
                        }
                        .selectable(
                            selected = isSelected,
                            onClick = {
                                performSoftHaptic()
                                state.switchTo(destination.route)
                            },
                            role = Role.Tab,
                            indication = null,
                            interactionSource = interactionSource,
                        )
                        .semantics {
                            contentDescription = tabContentDesc
                        }
                        .tvFocusRing(shape = tabShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        modifier = Modifier
                            .padding(bottom = navBarBottom + overshootPad)
                            .graphicsLayer {
                                translationY = -(risePx * 0.5f) * (1f - activeProgress.value)
                            },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(iconGap, Alignment.CenterVertically),
                    ) {
                        Box(
                            modifier = Modifier.graphicsLayer {
                                translationY = popY.value.dp.toPx()
                                scaleX = popScale.value
                                scaleY = popScale.value
                            },
                        ) {
                            RailTabIcon(
                                destination = destination,
                                tint = fg,
                                size = iconSize,
                                strokeWidth = iconStroke,
                            )
                        }
                        Text(
                            text = destination.railLabel,
                            style = TextStyle(
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Normal,
                                fontSize = labelSize,
                                letterSpacing = 0.20.em,
                            ),
                            color = fg,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }
        }
    }
}
