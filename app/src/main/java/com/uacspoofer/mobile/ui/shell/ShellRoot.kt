package com.uacspoofer.mobile.ui.shell

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PowerSettingsNew
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.core.view.WindowCompat
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.uacspoofer.mobile.core.ConnectionState
import com.uacspoofer.mobile.core.PowerControl
import com.uacspoofer.mobile.core.TapDebouncer
import com.uacspoofer.mobile.simorgh.auto.AutoConnector
import kotlinx.coroutines.delay

private data class NavItem(val label: String, val icon: ImageVector, val selectedIcon: ImageVector)

private val NAV = listOf(
    NavItem("اتصال", Icons.Outlined.PowerSettingsNew, Icons.Filled.PowerSettingsNew),
    NavItem("مکان‌ها", Icons.Outlined.Language, Icons.Filled.Language),
    NavItem("موتورها", Icons.Outlined.StarOutline, Icons.Filled.Star),
    NavItem("سرعت", Icons.Outlined.Speed, Icons.Filled.Speed),
    NavItem("پروفایل", Icons.Outlined.Person, Icons.Filled.Person),
)

internal const val TAB_HOME = 0
internal const val TAB_LOCATIONS = 1
internal const val TAB_ENGINES = 2
internal const val TAB_SPEED = 3
internal const val TAB_PROFILE = 4

/** Bottom navigation height + breathing room: the inset every zone body respects. */
private val BAR_INSET = 96.dp

/**
 * App shell, FX Studio layout: the standard Material bottom navigation bar (five destinations,
 * pill indicator on the active one) carries the app; full-screen pages (engine settings, tools,
 * support) still slide in over it on a back stack and the bar hides while a page is open.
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

    SimorghShellTheme {
        val sx = LocalSx.current
        SystemBarsFor(sx.light)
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
        val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
        val bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        // Zones sit above the bottom bar; the home stage draws its header under the status bar itself.
        val anim = sx.anim != AnimLevel.OFF
        val content = remember(topInset, bottom) {
            PaddingValues(start = 16.dp, end = 16.dp, top = topInset + 8.dp, bottom = bottom + BAR_INSET)
        }
        val homePadding = content
        Box(Modifier.fillMaxSize().sxBackdrop(sx)) {
            val holder = rememberSaveableStateHolder()
            AnimatedContent(
                targetState = tab,
                transitionSpec = { fadeIn(FxMotion.effects(anim)) togetherWith fadeOut(FxMotion.effects(anim)) },
                label = "zone",
            ) { z ->
                holder.SaveableStateProvider(z) {
                    when (z) {
                        TAB_HOME -> HomeTab(
                            state = shown,
                            onPrimary = onPrimary,
                            onConnect = onConnect,
                            onOpenLocations = { tab = TAB_LOCATIONS },
                            onOpenEngines = { tab = TAB_ENGINES },
                            contentPadding = homePadding,
                            topInset = topInset,
                        )
                        TAB_LOCATIONS -> ServersTab(
                            state = shown,
                            onConnect = onConnect,
                            onOpen = open,
                            onBack = { tab = TAB_HOME },
                            contentPadding = content,
                            showBack = false,
                        )
                        TAB_ENGINES -> EnginesScreen(onBack = { tab = TAB_HOME }, onOpen = open, contentPadding = content)
                        TAB_SPEED -> SpeedTab(contentPadding = content)
                        else -> ProfileTab(onOpen = open, onOpenEngines = { tab = TAB_ENGINES }, contentPadding = content)
                    }
                }
            }
            // Status bar scrim so scrolled content never runs under the clock and icons.
            if (tab != TAB_HOME) {
                Box(Modifier.fillMaxWidth().height(topInset).background(sx.bgTop).zIndex(2f))
            }
            // The bottom bar hides while a full-screen page is open.
            AnimatedVisibility(
                visible = top == null,
                enter = fadeIn(FxMotion.effects(anim)),
                exit = fadeOut(FxMotion.effects(anim)),
                modifier = Modifier.align(Alignment.BottomCenter).zIndex(3f),
            ) {
                FxBottomBar(tab, { tab = it })
            }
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
                            topInset = topInset,
                            bottomInset = bottom,
                        )
                    }
                }
            }
            AnimatedVisibility(
                visible = backArmed,
                enter = fadeIn(FxMotion.effects(anim)),
                exit = fadeOut(FxMotion.effects(anim)),
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = bottom + 120.dp).zIndex(6f),
            ) {
                Box(Modifier.clip(RoundedCornerShape(50)).background(sx.surfaceHigh).padding(horizontal = 16.dp, vertical = 10.dp)) {
                    SText("برای خروج، دوباره «بازگشت» را بزنید", size = 13.sp)
                }
            }
        }
    }
}

/** The standard: a Material bottom navigation bar with a soft brand pill on the active item. */
@Composable
internal fun FxBottomBar(selected: Int, onSelect: (Int) -> Unit) {
    val sx = LocalSx.current
    val pill = lerp(sx.surfaceHigh, sx.accent, if (sx.light) 0.22f else 0.30f)
    NavigationBar(
        containerColor = sx.nav,
        tonalElevation = 0.dp,
        contentColor = sx.textDim,
    ) {
        NAV.forEachIndexed { i, item ->
            val on = i == selected
            NavigationBarItem(
                selected = on,
                onClick = { onSelect(i) },
                icon = {
                    androidx.compose.material3.Icon(
                        if (on) item.selectedIcon else item.icon,
                        item.label,
                        tint = if (on) sx.accent else sx.textFaint,
                        modifier = Modifier.height(24.dp),
                    )
                },
                label = { SText(item.label, size = 11.sp, weight = if (on) FontWeight.Bold else FontWeight.Medium, color = if (on) sx.accent else sx.textFaint) },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = pill,
                    selectedIconColor = sx.accent,
                    selectedTextColor = sx.accent,
                    unselectedIconColor = sx.textFaint,
                    unselectedTextColor = sx.textFaint,
                ),
            )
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
