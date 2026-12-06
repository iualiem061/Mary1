@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.uacspoofer.mobile.ui.shell


import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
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
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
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

/** The five M3 navigation-bar destinations. */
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
 * The FX Material app shell: a Material 3 Scaffold with the NavigationBar as the
 * navigation anchor (pill active indicator, Persian labels), the five zones as content,
 * and the full-screen pages (engine settings, tools, support) pushed over it on a back
 * stack with spring motion. Edge-to-edge: the scaffold colors the system bars itself.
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
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            // Zones handle their own status-bar inset; the bar inset comes from bottomBar.
            contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
            bottomBar = {
                // The rail hides while a full-screen page is pushed over the shell.
                AnimatedVisibility(
                    visible = top == null,
                    enter = fadeIn(FxMotion.effects(anim)),
                    exit = fadeOut(FxMotion.effects(anim)),
                ) {
                    FxNavigationBar(tab) { tab = it }
                }
            },
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(bottom = padding.calculateBottomPadding())) {
                // The home stage draws under the status bar itself; the bar's own inset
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
                // Double-back-to-exit toast, floating above the navigation bar.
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

/** The Material 3 NavigationBar: pill active indicator, five destinations, Persian labels. */
@Composable
private fun FxNavigationBar(selected: Int, onSelect: (Int) -> Unit) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        DESTINATIONS.forEachIndexed { index, dest ->
            NavigationBarItem(
                selected = index == selected,
                onClick = { onSelect(index) },
                icon = {
                    Icon(
                        if (index == selected) dest.selectedIcon else dest.icon,
                        contentDescription = dest.label,
                    )
                },
                label = {
                    Text(
                        dest.label,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                ),
            )
        }
    }
}

/** M3 tonal toast capsule. */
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
