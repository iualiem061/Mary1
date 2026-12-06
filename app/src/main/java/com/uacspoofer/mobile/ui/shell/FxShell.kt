@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.uacspoofer.mobile.ui.shell


import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.RocketLaunch
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.uacspoofer.mobile.core.ConnectionState
import com.uacspoofer.mobile.core.PowerControl
import com.uacspoofer.mobile.core.TapDebouncer
import com.uacspoofer.mobile.simorgh.auto.AutoConnector
import kotlinx.coroutines.delay

internal const val TAB_HOME = 0
internal const val TAB_LOCATIONS = 1
internal const val TAB_ENGINES = 2
internal const val TAB_SPEED = 3
internal const val TAB_PROFILE = 4

/** The five floating-dock destinations. */
private data class NavDestination(
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
)

private val DESTINATIONS = listOf(
    NavDestination("خانه", Icons.Outlined.Home, Icons.Filled.Home),
    NavDestination("مکان‌ها", Icons.Outlined.Public, Icons.Filled.Public),
    NavDestination("موتورها", Icons.Outlined.RocketLaunch, Icons.Filled.RocketLaunch),
    NavDestination("سرعت", Icons.Outlined.Speed, Icons.Filled.Speed),
    NavDestination("پروفایل", Icons.Outlined.Person, Icons.Filled.Person),
)

/**
 * The FX Prism app shell: the aurora stage with floating frosted-glass dock (the
 * ZedSecure tab-bar posture), the five zones as content, and the full-screen pages
 * (engine settings, tools, support) pushed over it on a back stack with spring motion.
 * Edge-to-edge: the shell colors the system bars itself.
 */
@Composable
internal fun SimorghShell(
    state: ConnectionState,
    onConnect: () -> Unit,
    onDisconnect: () -> Unit,
    onSwitchProfile: () -> Unit,
    onMinimize: () -> Unit,
    onCloseApp: () -> Unit,
    initialTab: Int = TAB_HOME,
) {
    var tab by rememberSaveable { mutableIntStateOf(initialTab) }
    var stackRaw by rememberSaveable { mutableStateOf("") }
    val stack = remember(stackRaw) { decodeStack(stackRaw) }
    UpdateCheckOnStart()

    val auto by AutoConnector.progress.collectAsStateWithLifecycle()
    val shown = shownState(state, auto.active)
    // One clear action per state, and one action per tap: double taps and taps that land
    // while the previous one is still being handled are dropped.
    val gate = remember { TapDebouncer() }
    val latestShown by rememberUpdatedState(shown)
    val latestConnect by rememberUpdatedState(onConnect)
    val latestDisconnect by rememberUpdatedState(onDisconnect)
    val onPrimary: () -> Unit = remember {
        { PowerControl.dispatchTap(latestShown, gate, { latestConnect() }, { latestDisconnect() }); Unit }
    }
    var forward by remember { mutableStateOf(true) }
    val open: (Route) -> Unit = remember {
        { r -> val cur = decodeStack(stackRaw); if (cur.lastOrNull() != r) { forward = true; stackRaw = encodeStack(cur + r) } }
    }
    val back: () -> Unit = remember { { forward = false; stackRaw = encodeStack(decodeStack(stackRaw).dropLast(1)) } }
    val top = stack.lastOrNull()
    val anim = LocalSx.current.anim != AnimLevel.OFF

    SimorghShellTheme {
        SystemBarsFor(LocalSx.current.light)
        var backArmed by remember { mutableStateOf(false) }
        BackHandler(enabled = top != null) { back() }
        BackHandler(enabled = top == null && tab != TAB_HOME) { tab = TAB_HOME }
        BackHandler(enabled = top == null && tab == TAB_HOME) {
            if (state == ConnectionState.CONNECTED) {
                onMinimize()
            } else if (backArmed) {
                onCloseApp()
            } else {
                backArmed = true
            }
        }
        LaunchedEffect(backArmed) {
            if (backArmed) {
                delay(2_000L)
                backArmed = false
            }
        }

        val holder = rememberSaveableStateHolder()
        val sx = LocalSx.current
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            // Transparent over the window: the aurora stage (drawn as the first child
            // of the content, and behind the dock) IS the app's background.
            containerColor = Color.Transparent,
            // The aurora stage draws under the system bars itself; the dock inset
            // becomes the bottom padding of the whole scaffold.
            contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
            bottomBar = {
                // The dock floats clear of the screen edges and hides while a
                // full-screen page is pushed over the shell.
                AnimatedVisibility(
                    visible = top == null,
                    enter = fadeIn(FxMotion.effects(anim)),
                    exit = fadeOut(FxMotion.effects(anim)),
                ) {
                    // The aurora keeps flowing behind the floating dock, edge to edge.
                    Box(Modifier.fillMaxWidth().sxBackdrop(sx)) {
                        FxGlassDock(selected = tab, onSelect = { tab = it })
                    }
                }
            },
        ) { padding ->
            Box(Modifier.fillMaxSize()) {
                // The Prism stage: the aurora behind every zone, under the status bar,
                // continuing into the dock's own strip.
                Box(Modifier.fillMaxSize().sxBackdrop(sx))
                Box(Modifier.fillMaxSize().padding(bottom = padding.calculateBottomPadding())) {
                // The home stage draws under the status bar itself; the dock's own inset
                // padding already covers the rest of the zones.
                AnimatedContent(
                    targetState = tab,
                    transitionSpec = { fadeIn(FxMotion.effects(anim)) togetherWith fadeOut(FxMotion.effects(anim)) },
                    label = "zone",
                ) { zone ->
                    holder.SaveableStateProvider(zone) {
                        when (zone) {
                            TAB_HOME -> HomeTab(
                                state = shown,
                                onPrimary = onPrimary,
                                onConnect = onConnect,
                                onOpenLocations = { tab = TAB_LOCATIONS },
                                onOpenEngines = { tab = TAB_ENGINES },
                            )
                            TAB_LOCATIONS -> ServersTab(
                                state = shown,
                                onConnect = onConnect,
                                onOpen = open,
                                onBack = { tab = TAB_HOME },
                                showBack = false,
                            )
                            TAB_ENGINES -> EnginesScreen(onBack = { tab = TAB_HOME }, onOpen = open)
                            TAB_SPEED -> SpeedTab()
                            else -> ProfileTab(onOpen = open, onOpenEngines = { tab = TAB_ENGINES })
                        }
                    }
                }
                // Full-screen pages slide in over the shell on the route back stack.
                AnimatedContent(
                    targetState = top,
                    transitionSpec = {
                        if (forward) {
                            (slideInHorizontally(FxMotion.standard(anim)) { -it / 4 } + fadeIn(FxMotion.effects(anim))) togetherWith fadeOut(FxMotion.effects(anim))
                        } else {
                            fadeIn(FxMotion.effects(anim)) togetherWith (slideOutHorizontally(FxMotion.standard(anim)) { -it / 4 } + fadeOut(FxMotion.effects(anim)))
                        }
                    },
                    modifier = Modifier.zIndex(5f),
                    label = "page",
                ) { route ->
                    if (route != null) {
                        holder.SaveableStateProvider("page:" + route.name) {
                            RouteHost(
                                route = route,
                                state = shown,
                                onBack = back,
                                onOpen = open,
                                onConnect = onConnect,
                                onSwitchProfile = onSwitchProfile,
                            )
                        }
                    }
                }
                // Double-back-to-exit toast, floating above the glass dock.
                AnimatedVisibility(
                    visible = backArmed,
                    enter = fadeIn(FxMotion.effects(anim)),
                    exit = fadeOut(FxMotion.effects(anim)),
                    modifier = Modifier.align(androidx.compose.ui.Alignment.BottomCenter)
                        .padding(bottom = 12.dp),
                ) {
                    FxToast("برای خروج، دوباره «بازگشت» را بزنید")
                }
            }
            }
        }
    }
}

/**
 * The floating glass dock: a single frosted pane (real blur on S+) held clear of the
 * screen edges, five destinations inside it, the active one under a tinted capsule
 * with its glyph lifted. Persian labels sit under the glyphs — the dock reads first
 * as a pane, second as five instruments.
 */
@Composable
private fun FxGlassDock(selected: Int, onSelect: (Int) -> Unit) {
    val sx = LocalSx.current
    val anim = sx.anim != AnimLevel.OFF
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    FxGlass(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 18.dp, end = 18.dp, top = 10.dp, bottom = navBottom + 10.dp),
        shape = RoundedCornerShape(30.dp),
        blur = 26.dp,
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DESTINATIONS.forEachIndexed { index, dest ->
                val active = index == selected
                DockItem(dest, active, anim, Modifier.weight(1f)) { onSelect(index) }
            }
        }
    }
}

@Composable
private fun DockItem(dest: NavDestination, active: Boolean, anim: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val sx = LocalSx.current
    val tint by animateColorAsState(
        if (active) sx.accent else sx.textFaint,
        animationSpec = FxMotion.effects(anim),
        label = "dock-tint",
    )
    val lift by animateFloatAsState(
        if (active) 1f else 0f,
        animationSpec = FxMotion.fast(anim),
        label = "dock-lift",
    )
    val pill = lerp(sx.glassTint, sx.accent, if (sx.light) 0.20f else 0.26f)
    Column(
        modifier
            .clip(RoundedCornerShape(18.dp))
            .sxClick(onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Capsule seat: the tinted pill rises with the lift; the glyph rides it.
        Box(
            Modifier
                .height(34.dp)
                .width(56.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(pill.copy(alpha = pill.alpha * lift)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                if (active) dest.selectedIcon else dest.icon,
                contentDescription = dest.label,
                tint = tint,
                modifier = Modifier
                    .size(22.dp)
                    .graphicsLayer { scaleX = 0.9f + lift * 0.14f; scaleY = 0.9f + lift * 0.14f },
            )
        }
        Spacer(Modifier.height(3.dp))
        Text(
            dest.label,
            style = MaterialTheme.typography.labelSmall,
            color = if (active) tint else sx.textDim,
            maxLines = 1,
        )
    }
}

/** Frosted toast capsule. */
@Composable
internal fun FxToast(text: String) {
    androidx.compose.material3.Surface(
        shape = androidx.compose.foundation.shape.RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.inverseSurface,
        contentColor = MaterialTheme.colorScheme.inverseOnSurface,
        shadowElevation = 6.dp,
        modifier = Modifier.padding(horizontal = 24.dp),
    ) {
        androidx.compose.foundation.layout.Box(
            androidx.compose.ui.Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
        ) {
            Text(text, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

/** While Auto walks its list the service is briefly stopped between engines: keep showing CONNECTING. */
internal fun shownState(state: ConnectionState, autoActive: Boolean): ConnectionState = PowerControl.shownState(state, autoActive)

/** Dark status/nav bar icons on the light theme, light icons on dark. */
@Composable
private fun SystemBarsFor(light: Boolean) {
    val view = LocalView.current
    if (view.isInEditMode) return
    SideEffect {
        val window = (view.context as? android.app.Activity)?.window ?: return@SideEffect
        val controller = WindowCompat.getInsetsController(window, view)
        controller.isAppearanceLightStatusBars = light
        controller.isAppearanceLightNavigationBars = light
    }
}

/** Same update check as before (the checker itself is unchanged); the result is shared with Support. */
@Composable
private fun UpdateCheckOnStart() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    LaunchedEffect(Unit) { UpdateUi.check(context, scope, showDialog = true) }
    if (UpdateUi.dialogVisible) {
        AppUpdateDialog(state = UpdateUi.state, onUpdate = { UpdateUi.download(context, scope, it) }, onDismiss = { UpdateUi.dialogVisible = false })
    }
}
