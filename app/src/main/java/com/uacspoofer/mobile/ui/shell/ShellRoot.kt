package com.uacspoofer.mobile.ui.shell

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.core.view.WindowCompat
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
import androidx.compose.material3.Icon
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

private data class RailItem(val label: String, val icon: ImageVector, val selectedIcon: ImageVector)

private val RAIL = listOf(
    RailItem("اتصال", Icons.Outlined.PowerSettingsNew, Icons.Filled.PowerSettingsNew),
    RailItem("مکان‌ها", Icons.Outlined.Language, Icons.Filled.Language),
    RailItem("موتورها", Icons.Outlined.StarOutline, Icons.Filled.Star),
    RailItem("سرعت", Icons.Outlined.Speed, Icons.Filled.Speed),
    RailItem("راهنما", Icons.AutoMirrored.Outlined.HelpOutline, Icons.AutoMirrored.Filled.HelpOutline),
    RailItem("پروفایل", Icons.Outlined.Person, Icons.Filled.Person),
)

private const val TAB_HOME = 0
private const val TAB_LOCATIONS = 1
private const val TAB_ENGINES = 2

/** The leading-edge rail: its width plus margins is the inset every zone body respects. */
private val RAIL_W = 54.dp
private val RAIL_INSET = RAIL_W + 24.dp

/**
 * App shell, FX Vision layout: a detached vertical glass rail on the leading edge is the spine
 * of the app (connect, locations, engines, speed, guide, profile); no bottom bar at all. Only
 * the visible zone is composed; the others keep their state in a SaveableStateHolder. Every
 * other screen (engine settings, tools, support) opens as a full-screen page over the rail on
 * a back stack, and the rail itself fades out while a page is open.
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
        // Zones sit beside the rail; the home stage draws its header under the status bar itself.
        val content = remember(topInset, bottom) {
            PaddingValues(start = RAIL_INSET, end = 16.dp, top = topInset + 8.dp, bottom = bottom + 28.dp)
        }
        val homePadding = remember(topInset, bottom) {
            PaddingValues(start = RAIL_INSET, end = 16.dp, top = topInset + 8.dp, bottom = bottom + 28.dp)
        }
        Box(Modifier.fillMaxSize().sxBackdrop(sx)) {
            val holder = rememberSaveableStateHolder()
            val zoneDur = if (sx.anim == AnimLevel.OFF) 0 else 180
            AnimatedContent(
                targetState = tab,
                transitionSpec = { fadeIn(tween(zoneDur)) togetherWith fadeOut(tween(zoneDur / 2)) },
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
                        3 -> SpeedTab(contentPadding = content)
                        4 -> GuideTab(onOpen = open, onOpenEngines = { tab = TAB_ENGINES }, contentPadding = content)
                        else -> ProfileTab(onOpen = open, onOpenEngines = { tab = TAB_ENGINES }, contentPadding = content)
                    }
                }
            }
            // Status bar scrim so scrolled content never runs under the clock and icons.
            // Translucent so the orbital mesh keeps breathing through it.
            if (tab != TAB_HOME) {
                Box(Modifier.fillMaxWidth().height(topInset).background(sx.bgTop.copy(alpha = 0.86f)).zIndex(2f))
            }
            // The rail fades out while a full-screen page is open.
            AnimatedVisibility(
                visible = top == null,
                enter = fadeIn(tween(if (sx.anim == AnimLevel.OFF) 0 else 150)),
                exit = fadeOut(tween(if (sx.anim == AnimLevel.OFF) 0 else 150)),
                modifier = Modifier.align(Alignment.CenterStart).padding(start = 8.dp).zIndex(3f),
            ) {
                FxRail(tab, { tab = it })
            }
            val pageDur = if (sx.anim == AnimLevel.OFF) 0 else 220
            AnimatedContent(
                targetState = top,
                transitionSpec = {
                    if (forward) {
                        (slideInHorizontally(tween(pageDur)) { -it / 4 } + fadeIn(tween(pageDur))) togetherWith fadeOut(tween(pageDur / 2))
                    } else {
                        fadeIn(tween(pageDur / 2)) togetherWith (slideOutHorizontally(tween(pageDur)) { -it / 4 } + fadeOut(tween(pageDur)))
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
                enter = fadeIn(tween(150)),
                exit = fadeOut(tween(150)),
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = bottom + 24.dp).zIndex(6f),
            ) {
                Box(Modifier.clip(RoundedCornerShape(50)).background(sx.glassFillHigh).border(1.dp, sx.hairline.copy(alpha = 0.7f), RoundedCornerShape(50)).padding(horizontal = 16.dp, vertical = 10.dp)) {
                    SText("برای خروج، دوباره «بازگشت» را بزنید", size = 13.sp)
                }
            }
        }
    }
}

/**
 * The FX Vision rail: a detached vertical glass capsule hugging the leading edge. The active
 * destination is a lit lens (brand gradient at low alpha over the glass), the rest are ghost
 * icons; a micro label sits under each icon so the zones stay self-describing.
 */
@Composable
internal fun FxRail(selected: Int, onSelect: (Int) -> Unit) {
    val sx = LocalSx.current
    val railShape = RoundedCornerShape(27.dp)
    Column(
        Modifier
            .width(RAIL_W)
            .fillMaxHeight()
            .then(
                if (sx.light) Modifier.shadow(4.dp, railShape, clip = true)
                else Modifier.shadow(12.dp, railShape, ambientColor = Color(0x40000000), spotColor = Color(0x66000000))
            )
            .clip(railShape)
            .background(sx.glassFill)
            .border(1.dp, Brush.verticalGradient(listOf(sx.specular, sx.hairline)), railShape)
            .padding(vertical = 12.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        RAIL.forEachIndexed { i, item ->
            val on = i == selected
            val lens = RoundedCornerShape(16.dp)
            Column(
                Modifier
                    .padding(vertical = 3.dp)
                    .clip(lens)
                    .background(if (on) Brush.verticalGradient(listOf(sx.accent.copy(alpha = 0.22f), sx.accent2.copy(alpha = 0.10f))) else androidx.compose.ui.graphics.Brush.linearGradient(listOf(Color.Transparent, Color.Transparent)))
                    .then(if (on) Modifier.border(1.dp, sx.accent.copy(alpha = 0.30f), lens) else Modifier)
                    .clickable(interactionSource = null, indication = null) { onSelect(i) }
                    .semantics { this.selected = on }
                    .padding(horizontal = 4.dp, vertical = 5.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(
                    if (on) item.selectedIcon else item.icon,
                    item.label,
                    tint = if (on) sx.accent else sx.textFaint,
                    modifier = Modifier.size(21.dp),
                )
                Spacer(Modifier.height(2.dp))
                SText(
                    item.label,
                    size = 8.5.sp,
                    weight = if (on) FontWeight.Bold else FontWeight.Medium,
                    color = if (on) sx.text else sx.textFaint,
                    maxLines = 1,
                )
            }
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
