package com.uacspoofer.mobile.ui.shell

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.compose.currentStateAsState
import com.uacspoofer.mobile.core.ConnectionState
import com.uacspoofer.mobile.core.ConnectionStateStore
import com.uacspoofer.mobile.engine.EngineMode
import com.uacspoofer.mobile.engine.foxy.FoxyStatusStore
import com.uacspoofer.mobile.engine.pow.PowEngineStore
import com.uacspoofer.mobile.engine.pow.PowStatusStore
import com.uacspoofer.mobile.engine.tor.TorStatusStore
import com.uacspoofer.mobile.simorgh.CurrentLocation
import com.uacspoofer.mobile.simorgh.ExitIpChecker
import com.uacspoofer.mobile.simorgh.ExitPhase
import com.uacspoofer.mobile.simorgh.LocationState
import com.uacspoofer.mobile.simorgh.ProtectedTimeStore
import com.uacspoofer.mobile.simorgh.RecentLocations
import com.uacspoofer.mobile.simorgh.RecentLocation
import com.uacspoofer.mobile.simorgh.SmartLocation
import com.uacspoofer.mobile.simorgh.WgCandidate
import com.uacspoofer.mobile.simorgh.SelectionActions
import com.uacspoofer.mobile.simorgh.Target
import com.uacspoofer.mobile.simorgh.SimorghRuntime
import com.uacspoofer.mobile.simorgh.auto.AutoConnector
import com.uacspoofer.mobile.simorgh.auto.AutoEngineStore
import com.uacspoofer.mobile.simorgh.countryName
import com.uacspoofer.mobile.simorgh.engineDisplayName
import com.uacspoofer.mobile.simorgh.servers.FastestRepository
import com.uacspoofer.mobile.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/**
 * FX Vision home: a console stage instead of the old hero-and-list. Under a slim brand strip
 * sits the connection orb (the one control that matters), then a single stat slab (session,
 * engine, data), the location slab, a horizontally scrolling strip of shortcuts and a bento
 * grid of the optional cards. Every card collects only what it shows, so a ticking value (the
 * session clock, a ping) recomposes one Text, never the list.
 */
@Composable
fun HomeTab(
    state: ConnectionState,
    onPrimary: () -> Unit,
    onConnect: () -> Unit,
    onOpenLocations: () -> Unit,
    onOpenEngines: () -> Unit,
    contentPadding: PaddingValues,
    topInset: Dp = 0.dp,
) {
    val context = LocalContext.current
    val prefs by remember(context) { ShellPrefsStore.get(context) }.prefsFlow.collectAsStateWithLifecycle()
    val location by LocationState.current.collectAsStateWithLifecycle()
    val cards = remember(prefs.cards, prefs.hidden) { prefs.cards.filterNot { it in prefs.hidden } }
    val listState = rememberLazyListState()
    val gap = if (LocalSx.current.compact) 10.dp else 12.dp
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(gap),
    ) {
        item(key = "header", contentType = "header") { HomeHeader(state) }
        item(key = "orb", contentType = "orb") { OrbStage(state, location, onPrimary) }
        item(key = "stats", contentType = "stats") { StatSlab(state, location, onOpenEngines) }
        if (HomeCard.LOCATION in cards) {
            item(key = "location", contentType = "location") { LocationSlab(state, location, onOpenLocations) }
        }
        if (HomeCard.SHORTCUTS in cards) {
            item(key = "shortcuts", contentType = "shortcuts") { QuickStrip(onConnect) }
        }
        // Bento grid of the optional cards: the map is wide, the rest fall into pairs.
        val rest = cards.filterNot { it == HomeCard.LOCATION || it == HomeCard.SHORTCUTS }
        var i = 0
        while (i < rest.size) {
            val a = rest[i]
            if (a == HomeCard.MAP) {
                item(key = a.name, contentType = a.name) { BentoCard(a, state, location, listState, onConnect, onOpenLocations, onOpenEngines, Modifier) }
                i += 1
            } else if (i + 1 < rest.size && rest[i + 1] != HomeCard.MAP) {
                val b = rest[i + 1]
                item(key = "pair-${a.name}-${b.name}", contentType = "pair") {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap)) {
                        Box(Modifier.weight(1f)) { BentoCard(a, state, location, listState, onConnect, onOpenLocations, onOpenEngines, Modifier) }
                        Box(Modifier.weight(1f)) { BentoCard(b, state, location, listState, onConnect, onOpenLocations, onOpenEngines, Modifier) }
                    }
                }
                i += 2
            } else {
                item(key = a.name, contentType = a.name) { BentoCard(a, state, location, listState, onConnect, onOpenLocations, onOpenEngines, Modifier) }
                i += 1
            }
        }
    }
}

// ---------------------------------------------------------------- header + stage

/** Slim brand strip: lens, wordmark, live state pill and the theme switch. */
@Composable
private fun HomeHeader(state: ConnectionState) {
    val sx = LocalSx.current
    val context = LocalContext.current
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Image(
            painterResource(R.drawable.brand_logo), null,
            Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).border(1.dp, sx.hairline.copy(alpha = 0.6f), RoundedCornerShape(10.dp)),
        )
        Spacer(Modifier.width(10.dp))
        SText("FX VPN", size = 16.sp, weight = FontWeight.Bold)
        Spacer(Modifier.weight(1f))
        StatePill(state)
        Spacer(Modifier.width(8.dp))
        RoundIconButtonFlat(
            Icons.Outlined.Palette,
            { ShellPrefsStore.get(context).toggleTheme() },
            size = 40.dp,
            description = "تغییر پوسته",
            iconSize = 20.dp,
        )
    }
}

@Composable
private fun StatePill(state: ConnectionState) {
    val sx = LocalSx.current
    val (dot, label) = when (state) {
        ConnectionState.CONNECTED -> sx.good to "محافظت شده"
        ConnectionState.CONNECTING -> sx.accent to "در حال اتصال"
        ConnectionState.DISCONNECTING -> sx.warn to "در حال قطع"
        ConnectionState.ERROR -> sx.bad to "خطای اتصال"
        else -> sx.bad to "محافظت نشده"
    }
    Row(
        Modifier.clip(RoundedCornerShape(50)).background(dot.copy(alpha = 0.13f)).border(1.dp, dot.copy(alpha = 0.30f), RoundedCornerShape(50)).padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(7.dp).background(dot, CircleShape))
        Spacer(Modifier.width(6.dp))
        SText(label, size = 12.sp, weight = FontWeight.SemiBold, color = dot)
    }
}

/** The connection stage: the orb with its ring, the state headline and the connecting detail. */
@Composable
private fun OrbStage(state: ConnectionState, location: CurrentLocation, onPrimary: () -> Unit) {
    val sx = LocalSx.current
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val orb = (maxWidth * 0.46f).coerceIn(150.dp, 196.dp)
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            FxOrb(state = state, diameter = orb, onClick = onPrimary)
            Spacer(Modifier.height(16.dp))
            when (state) {
                ConnectionState.CONNECTED -> Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Lock, null, tint = sx.good, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(7.dp))
                    SText("محافظت شده", size = 17.sp, weight = FontWeight.Bold)
                    SText("  ·  ", size = 17.sp, color = sx.textDim)
                    SessionClock()
                }
                ConnectionState.CONNECTING -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    SText("در حال اتصال…", size = 17.sp, weight = FontWeight.Bold)
                    Spacer(Modifier.height(3.dp))
                    ConnectStep(location)
                }
                ConnectionState.DISCONNECTING -> SText("در حال قطع اتصال…", size = 17.sp, weight = FontWeight.Bold, color = sx.textDim)
                ConnectionState.ERROR -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.LockOpen, null, tint = sx.bad, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(7.dp))
                        SText("اتصال برقرار نشد", size = 17.sp, weight = FontWeight.Bold, color = sx.bad)
                    }
                    val hint by ConnectionStateStore.errorHint.collectAsStateWithLifecycle()
                    SText(hint ?: "دوباره لمس کنید یا موتور دیگری انتخاب کنید", size = 12.sp, color = sx.textDim, maxLines = 2)
                }
                else -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    SText("محافظت نشده", size = 17.sp, weight = FontWeight.Bold, color = sx.bad)
                    SText("برای اتصال، حلقه را لمس کنید", size = 12.sp, color = sx.textDim)
                }
            }
        }
    }
}

/**
 * HH:MM:SS of the running session. The only per-second update on home, and only this Text.
 * Anchored to [ConnectionStateStore.connectedSinceMs]: the time the session first connected,
 * kept across in-session reconnects and screen changes (it is not composable state).
 */
@Composable
private fun SessionClock() {
    val start by ConnectionStateStore.connectedSinceMs.collectAsStateWithLifecycle()
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(start, lifecycle) {
        // Disconnected: nothing to count, so no per-second recomposition at all. In the
        // background (or with the screen off) the clock does not tick either; it reads the
        // real time again the moment the app is visible.
        if (start <= 0) return@LaunchedEffect
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                now = System.currentTimeMillis()
                delay(1_000L - now % 1_000L)
            }
        }
    }
    SText(sessionClockText(start, now), size = 17.sp, weight = FontWeight.SemiBold, ltr = true)
}

@Composable
private fun ConnectStep(location: CurrentLocation) {
    val sx = LocalSx.current
    val auto by AutoConnector.progress.collectAsStateWithLifecycle()
    val engine = auto.engine ?: location.engine
    val tor = TorStatusStore.status.collectAsStateWithLifecycle().value
    val pow = PowStatusStore.status.collectAsStateWithLifecycle().value
    val foxy = FoxyStatusStore.status.collectAsStateWithLifecycle().value
    val direct = com.uacspoofer.mobile.engine.direct.DirectStatusStore.status.collectAsStateWithLifecycle().value
    val wg = com.uacspoofer.mobile.engine.wireguard.WgStatusStore.status.collectAsStateWithLifecycle().value
    val geph = com.uacspoofer.mobile.engine.geph.GephStatusStore.status.collectAsStateWithLifecycle().value
    // Which step the engine is on right now, so the user sees it is still working.
    val (percent, step) = when {
        engine.isTor -> tor.bootstrapPercent to tor.detail
        engine.isPow -> pow.progressPercent to pow.detail
        engine.isFoxy -> 0 to foxy.detail
        engine.isDirect -> direct.progressPercent to direct.detail
        engine.isWireGuard -> 0 to wg.detail
        engine.isGeph -> geph.progress to geph.detail
        else -> 0 to ""
    }
    var seconds by remember { androidx.compose.runtime.mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(1_000L)
            seconds += 1
        }
    }
    val text = buildString {
        append(engineName(engine))
        if (auto.active && auto.total > 1) append(" · ${auto.index} از ${auto.total}")
        if (percent > 0) append(" · $percent٪")
        append(" · $seconds ثانیه")
    }
    SText(text, size = 12.5.sp, color = sx.textDim)
    val stepLine = step.lineSequence().firstOrNull().orEmpty().trim().take(60)
    if (stepLine.isNotEmpty()) SText(stepLine, size = 11.5.sp, color = sx.textFaint)
    if (seconds >= 5) SText("لطفاً صبر کنید؛ اتصال در ایران ممکن است تا یک دقیقه طول بکشد.", size = 11.5.sp, color = sx.textFaint)
}

/** Real engine name, with the PoW exit mode resolved (Cloudflare WARP / Psiphon / both). */
@Composable
internal fun engineName(engine: EngineMode): String {
    if (engine != EngineMode.UAC_POW) return engineDisplayName(engine)
    val context = LocalContext.current
    val pow by remember(context) { PowEngineStore.get(context) }.settings.collectAsStateWithLifecycle()
    return engineDisplayName(engine, pow.exitMode)
}

// ---------------------------------------------------------------- stat slab

/** One slab, three cells: the running session, the engine in use, today's data. */
@Composable
private fun StatSlab(state: ConnectionState, location: CurrentLocation, onOpenEngines: () -> Unit) {
    val context = LocalContext.current
    val sx = LocalSx.current
    val usage by remember(context) { com.uacspoofer.mobile.vpn.DailyTrafficStore.get(context) }.usage.collectAsStateWithLifecycle()
    val today by remember { derivedStateOf { usage.firstOrNull { it.epochDay == com.uacspoofer.mobile.vpn.DailyTrafficStore.today() }?.totalBytes ?: 0L } }
    val (v, u) = formatBytesFa(today)
    val auto by remember(context) { AutoEngineStore.get(context) }.settings.collectAsStateWithLifecycle()
    val live = state == ConnectionState.CONNECTED || state == ConnectionState.CONNECTING
    val engine = location.engine
    val base = if (auto.enabled && !live) "Auto" else engineName(engine)
    Row(Modifier.fillMaxWidth().sxCard(sx), verticalAlignment = Alignment.CenterVertically) {
        StatCell(label = "جلسه", weight = Modifier.weight(1f)) { SessionClock() }
        Box(Modifier.width(1.dp).height(34.dp).background(sx.hairline))
        StatCell(label = "موتور", weight = Modifier.weight(1.15f), onClick = onOpenEngines) {
            SText(base, size = 14.sp, weight = FontWeight.Bold, ltr = true, maxLines = 1)
        }
        Box(Modifier.width(1.dp).height(34.dp).background(sx.hairline))
        StatCell(label = "مصرف امروز", weight = Modifier.weight(1f)) {
            SText("$v $u", size = 14.sp, weight = FontWeight.Bold, maxLines = 1)
        }
    }
}

@Composable
private fun RowScope.StatCell(label: String, weight: Modifier, onClick: (() -> Unit)? = null, value: @Composable () -> Unit) {
    val sx = LocalSx.current
    Column(
        weight.then(if (onClick != null) Modifier.clip(RoundedCornerShape(12.dp)).sxClick(onClick) else Modifier).padding(horizontal = 12.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        SText(label, size = 10.5.sp, color = sx.textFaint, weight = FontWeight.Medium)
        Spacer(Modifier.height(4.dp))
        value()
    }
}

// ---------------------------------------------------------------- location + shortcuts

private fun placeLabel(code: String, city: String?): String {
    val country = countryName(code)
    return if (!city.isNullOrBlank() && country.isNotEmpty()) "$country - $city" else country
}

/** The location slab: the big selector. Accent-framed while a session runs. */
@Composable
private fun LocationSlab(state: ConnectionState, location: CurrentLocation, onOpenLocations: () -> Unit) {
    val sx = LocalSx.current
    val code = location.stickyCode
    val mismatch = location.exitMismatchCode
    val city = location.exit.city.takeIf { location.exitVerified && it.isNotBlank() && mismatch.isEmpty() }
    val context = LocalContext.current
    val pow by remember(context) { PowEngineStore.get(context) }.settings.collectAsStateWithLifecycle()
    val home by ExitIpChecker.home.collectAsStateWithLifecycle()
    val warp = state == ConnectionState.CONNECTED &&
        SmartLocation.isWarpHomeExit(location.engine, pow.exitMode, location.displayCode, home.countryCode)
    val smart = code.isEmpty() || warp
    val title: String
    val subtitle: String
    when {
        warp -> { title = SmartLocation.WARP_LABEL; subtitle = "مکان فعلی · خروجی Cloudflare" }
        location.selection.countryless && smart -> { title = "مستقیم (بدون سرور)"; subtitle = engineName(location.engine) }
        smart && location.selection.engine.isXray && location.selection.profileName.isNotBlank() && !location.selection.autoEngine -> {
            title = location.selection.profileName; subtitle = "کانفیگ انتخاب‌شده"
        }
        smart -> { title = "سریع‌ترین مکان"; subtitle = "مکان هوشمند" }
        mismatch.isNotEmpty() -> { title = placeLabel(code, null); subtitle = "مکان انتخاب‌شده · خروجی واقعی: ${countryName(mismatch)}" }
        else -> { title = placeLabel(code, city); subtitle = if (state == ConnectionState.CONNECTED && !location.showingSelection) "مکان فعلی" else "مکان انتخاب‌شده" }
    }
    Row(
        Modifier.fillMaxWidth().sxCard(sx, highlight = state == ConnectionState.CONNECTED).sxClick(onOpenLocations).padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (smart) {
            Box(Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(sx.accent.copy(alpha = 0.13f)).border(1.dp, sx.accent.copy(alpha = 0.30f), RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                Icon(Icons.Outlined.Public, null, tint = sx.accent, modifier = Modifier.size(22.dp))
            }
        } else {
            FlagBox(code, 30.dp)
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            SText(subtitle, size = 11.5.sp, color = sx.textDim)
            SText(title, size = 18.sp, weight = FontWeight.Bold, maxLines = 1)
        }
        Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null, tint = sx.accent, modifier = Modifier.size(26.dp))
    }
}

/**
 * What «مکان اخیر» shows: the place used BEFORE the current connection. While connected the
 * newest entry is the current session, so it is skipped; disconnected, the newest entry is the
 * previous connection. Never empty when there was one: an exit in the user's own country (WARP,
 * Direct) is named by its engine instead of the home country.
 */
internal data class RecentPlace(val code: String, val title: String, val entry: RecentLocation)

internal fun recentPlace(
    items: List<RecentLocation>,
    homeCode: String,
    connected: Boolean = false,
    engineLabel: (EngineMode) -> String = { engineDisplayName(it) },
): RecentPlace? {
    val home = homeCode.uppercase()
    val previous = if (connected) items.drop(1) else items
    val r = previous.firstOrNull() ?: return null
    val exit = r.countryCode.uppercase().takeIf { it.length == 2 && it != home }
    val picked = r.selectedCode.uppercase().takeIf { it.length == 2 && it != home }
    val code = if (r.engine == EngineMode.UAC_DIRECT) null else exit ?: picked
    return when {
        code != null -> RecentPlace(code, countryName(code).ifEmpty { code }, r)
        r.profileName.isNotBlank() -> RecentPlace("", r.profileName, r)
        r.engine == EngineMode.UAC_DIRECT -> RecentPlace("", "مستقیم (بدون سرور)", r)
        else -> RecentPlace("", engineLabel(r.engine), r)
    }
}

/** The shortcut strip: smart and recent side by side, as compact wide tiles that scroll. */
@Composable
private fun QuickStrip(onConnect: () -> Unit) {
    val context = LocalContext.current
    val sx = LocalSx.current
    val fastest by FastestRepository.state.collectAsStateWithLifecycle()
    val recent by remember(context) { RecentLocations.get(context) }.items.collectAsStateWithLifecycle()
    val home by ExitIpChecker.home.collectAsStateWithLifecycle()
    val location by LocationState.current.collectAsStateWithLifecycle()
    val pow by remember(context) { PowEngineStore.get(context) }.settings.collectAsStateWithLifecycle()
    val wgLib by remember(context) { com.uacspoofer.mobile.engine.wireguard.WgTunnelStore.get(context) }.library.collectAsStateWithLifecycle()
    val engine = location.engine
    val autoEngine = location.selection.autoEngine && !location.live
    val smart = remember(fastest, engine, autoEngine, wgLib, pow.exitMode, home.countryCode) {
        SmartLocation.pick(
            engine = engine,
            autoEngine = autoEngine,
            rows = fastest.rows,
            wgTunnels = wgLib.tunnels.map { t -> WgCandidate(t.id, t.countryCode.orEmpty(), t.name, wgLib.results[t.id]?.takeIf { it.ok }?.latencyMs) },
            powExit = pow.exitMode,
            homeCode = home.countryCode,
            countryLabel = { countryName(it) },
        )
    }
    val connected = ConnectionStateStore.state.collectAsStateWithLifecycle().value == ConnectionState.CONNECTED
    val last = remember(recent, home.countryCode, connected) { recentPlace(recent, home.countryCode, connected) }
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        StripTile(
            icon = Icons.Outlined.Bolt,
            title = "مکان هوشمند",
            value = smart?.title ?: "یافتن سریع‌ترین",
            code = smart?.code,
            accent = smart != null,
        ) {
            if (smart != null) SelectionActions.apply(context, smart.target, onConnect) else FastestRepository.pingAll(context)
        }
        StripTile(
            icon = Icons.Outlined.Schedule,
            title = "مکان اخیر",
            value = last?.title ?: "هنوز اتصالی نیست",
            code = last?.code,
            accent = last != null,
        ) {
            last?.entry?.let { SelectionActions.apply(context, Target(it.engine, it.selectedCode, it.profileId), onConnect) }
        }
    }
}

@Composable
private fun StripTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    value: String,
    code: String?,
    accent: Boolean,
    onClick: () -> Unit,
) {
    val sx = LocalSx.current
    Row(
        Modifier
            .width(238.dp)
            .clip(RoundedCornerShape(sx.radius))
            .background(sx.glassFill)
            .border(1.dp, if (accent) Brush.horizontalGradient(listOf(sx.accent.copy(alpha = 0.35f), sx.accent.copy(alpha = 0.18f))) else Brush.verticalGradient(listOf(sx.specular, sx.hairline)), RoundedCornerShape(sx.radius))
            .sxClick(onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(38.dp).clip(CircleShape).background(sx.accent.copy(alpha = 0.13f)), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = sx.accent, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            SText(title, size = 11.sp, color = sx.textDim, weight = FontWeight.Medium)
            Spacer(Modifier.height(3.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (!code.isNullOrEmpty()) {
                    FlagBox(code, 18.dp)
                    Spacer(Modifier.width(7.dp))
                }
                SText(value, size = 14.5.sp, weight = FontWeight.Bold, color = if (accent) sx.text else sx.textDim, maxLines = 1)
            }
        }
    }
}

// ---------------------------------------------------------------- bento cards

/** Grid cell dispatch. Each bento tile is a label line plus one big readable value. */
@Composable
private fun BentoCard(
    card: HomeCard,
    state: ConnectionState,
    location: CurrentLocation,
    listState: LazyListState,
    onConnect: () -> Unit,
    onOpenLocations: () -> Unit,
    onOpenEngines: () -> Unit,
    modifier: Modifier,
) {
    when (card) {
        HomeCard.MAP -> MapCard(location, listState, modifier)
        HomeCard.TIME -> TimeTile(modifier)
        HomeCard.ENGINE -> EngineTile(state, location, onOpenEngines, modifier)
        HomeCard.USAGE -> UsageTile(modifier)
        HomeCard.AUTOCONNECT -> AutoConnectTile(modifier)
        HomeCard.LOCATION, HomeCard.SHORTCUTS -> {}
    }
}

@Composable
private fun MapCard(location: CurrentLocation, listState: LazyListState, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val sx = LocalSx.current
    val home by ExitIpChecker.home.collectAsStateWithLifecycle()
    val connected = location.connection == ConnectionState.CONNECTED
    val focus = if (connected) location.displayCode.ifEmpty { home.countryCode } else home.countryCode.ifEmpty { location.displayCode }
    val view = remember(focus, home.countryCode, connected) { MapView(focus = focus.uppercase(), home = home.countryCode.uppercase(), connected = connected) }
    // The country shown in the tooltip lights up: accent while protected, a muted warning tint while not.
    val highlight = remember(sx, connected) {
        if (connected) lerp(sx.mapLand, sx.accent, if (sx.light) 0.42f else 0.55f)
        else lerp(sx.mapLand, sx.bad, if (sx.light) 0.22f else 0.35f)
    }
    // Animate only while it can be seen: resumed (screen on, app in front) and not scrolling.
    val lifecycle by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    val scrolling by remember(listState) { derivedStateOf { listState.isScrollInProgress } }
    val active = lifecycle.isAtLeast(Lifecycle.State.RESUMED) && !scrolling
    Box(modifier.fillMaxWidth().height(if (sx.compact) 150.dp else 166.dp).sxCard(sx).background(sx.mapSea)) {
        WorldMapCanvas(view, mapMotionFor(sx.anim, sx.mapAnim), active, Modifier.fillMaxSize(), dotColor = sx.accent, highlight = highlight)
        MapTooltip(location, home.ip, home.countryCode, home.city, Modifier.align(Alignment.Center).padding(start = 40.dp)) {
            SimorghRuntime.recheckExit(context)
        }
    }
}

@Composable
private fun MapTooltip(location: CurrentLocation, homeIp: String, homeCode: String, homeCity: String, modifier: Modifier, onRefresh: () -> Unit) {
    val sx = LocalSx.current
    val exit = location.exit
    val connected = location.connection == ConnectionState.CONNECTED
    val code = if (connected) location.displayCode else homeCode
    val context = LocalContext.current
    val pow by remember(context) { PowEngineStore.get(context) }.settings.collectAsStateWithLifecycle()
    val warp = connected && SmartLocation.isWarpHomeExit(location.engine, pow.exitMode, code, homeCode)
    val city = if (connected) exit.city.takeIf { location.exitVerified && it.isNotBlank() } else homeCity.takeIf { it.isNotBlank() }
    val ip = when {
        exit.phase == ExitPhase.CHECKING -> "…"
        connected && location.exitVerified -> exit.ip
        !connected && homeIp.isNotBlank() -> homeIp
        !connected && exit.known && !exit.viaTunnel -> exit.ip
        else -> "—"
    }
    Column(
        modifier
            .widthIn(min = 150.dp, max = 230.dp)
            .sxCard(sx, RoundedCornerShape(10.dp))
            .then(if (sx.light) Modifier else Modifier.background(sx.surfaceHigh))
            .sxClick(onRefresh)
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        SText(if (warp) SmartLocation.WARP_LABEL else placeLabel(code, city).ifEmpty { if (connected) "سریع‌ترین مکان" else "مکان شما" }, size = 13.sp, weight = FontWeight.SemiBold)
        Spacer(Modifier.height(2.dp))
        SText(if (connected) "IP شما" else "IP فعلی · محافظت نشده", size = 11.sp, color = sx.textDim, ltr = !connected)
        SText(ip, size = 14.sp, weight = FontWeight.Bold, color = if (connected) sx.accent else sx.bad, ltr = true, latin = true)
    }
}

@Immutable
private data class Bars(val values: List<Float>)

@Composable
private fun WeekBars(bars: Bars, modifier: Modifier = Modifier) {
    val sx = LocalSx.current
    val on = sx.accent
    val off = sx.stroke
    Box(
        modifier.width(64.dp).height(30.dp).drawWithCache {
            val n = bars.values.size.coerceAtLeast(1)
            val gap = 3.dp.toPx()
            val bw = (size.width - gap * (n - 1)) / n
            val radius = CornerRadius(2.dp.toPx())
            val minH = 6.dp.toPx()
            onDrawBehind {
                // Oldest on the left, today on the right (numbers read LTR, like the mockup).
                bars.values.forEachIndexed { i, v ->
                    val h = if (v <= 0f) size.height else (v.coerceIn(0f, 1f) * size.height).coerceAtLeast(minH)
                    drawRoundRect(if (v > 0f) on else off, Offset(i * (bw + gap), size.height - h), Size(bw, h), radius)
                }
            }
        },
    )
}

/** Bento tile: label on top, the week bars and the total below. */
@Composable
private fun TimeTile(modifier: Modifier) {
    val context = LocalContext.current
    val sx = LocalSx.current
    val data by remember(context) { ProtectedTimeStore.get(context) }.days.collectAsStateWithLifecycle()
    // Recomputed once a minute while a session runs; nothing else ticks here.
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(data.sessionStartMs) {
        now = System.currentTimeMillis()
        while (data.sessionStartMs > 0) {
            delay(60_000L)
            now = System.currentTimeMillis()
        }
    }
    val days = remember(data, now / 60_000L) { data.lastDays(now) }
    val max = remember(days) { days.maxOf { it.second }.coerceAtLeast(60L) }
    val week = remember(days) { days.sumOf { it.second } }
    Column(modifier.fillMaxWidth().height(116.dp).sxCard(sx).padding(horizontal = 14.dp, vertical = 12.dp)) {
        SText("زمان محافظت", size = 11.sp, color = sx.textDim, weight = FontWeight.Medium)
        Spacer(Modifier.weight(1f))
        SText(formatDurationShortFa(week), size = 17.sp, weight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            SText("این هفته", size = 10.sp, color = sx.textFaint, modifier = Modifier.weight(1f))
            WeekBars(remember(days, max) { Bars(days.map { it.second.toFloat() / max }) })
        }
    }
}

/** Bento tile: the live engine, tappable into the engines zone. */
@Composable
private fun EngineTile(state: ConnectionState, location: CurrentLocation, onOpenEngines: () -> Unit, modifier: Modifier) {
    val context = LocalContext.current
    val sx = LocalSx.current
    val auto by remember(context) { AutoEngineStore.get(context) }.settings.collectAsStateWithLifecycle()
    val live = state == ConnectionState.CONNECTED || state == ConnectionState.CONNECTING
    val engine = location.engine
    val base = if (auto.enabled && !live) "Auto" else engineName(engine)
    val protocol by androidx.compose.runtime.produceState("", engine, location.selection.profileId, live) {
        value = if (!engine.isXray || location.selection.profileId.isEmpty()) {
            ""
        } else {
            withContext(Dispatchers.IO) {
                runCatching {
                    com.uacspoofer.mobile.profiles.ProfileStore(context).snapshot().allProfiles.firstOrNull { it.id == location.selection.profileId }?.protocol?.wireName?.uppercase()
                }.getOrNull().orEmpty()
            }
        }
    }
    Column(modifier.fillMaxWidth().height(116.dp).sxCard(sx).sxClick(onOpenEngines).padding(horizontal = 14.dp, vertical = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Star, null, tint = sx.accent, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            SText("موتور اتصال", size = 11.sp, color = sx.textDim, weight = FontWeight.Medium, modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.weight(1f))
        SText(if (protocol.isNotEmpty()) "$base · $protocol" else base, size = 14.sp, weight = FontWeight.Bold, ltr = true, maxLines = 2)
        SText(if (state == ConnectionState.CONNECTED) "متصل" else if (auto.enabled) "انتخاب خودکار" else "انتخاب دستی", size = 10.sp, color = sx.textFaint)
    }
}

/** Bento tile: today's data usage (hidden by default). */
@Composable
private fun UsageTile(modifier: Modifier) {
    val context = LocalContext.current
    val sx = LocalSx.current
    val usage by remember(context) { com.uacspoofer.mobile.vpn.DailyTrafficStore.get(context) }.usage.collectAsStateWithLifecycle()
    // DailyTrafficStore ticks with traffic; only the derived total is shown, so recomposition
    // stops at this tile and only when today's total really changes.
    val today by remember { derivedStateOf { usage.firstOrNull { it.epochDay == com.uacspoofer.mobile.vpn.DailyTrafficStore.today() }?.totalBytes ?: 0L } }
    val (v, u) = formatBytesFa(today)
    Column(modifier.fillMaxWidth().height(116.dp).sxCard(sx).padding(horizontal = 14.dp, vertical = 12.dp)) {
        SText("مصرف داده", size = 11.sp, color = sx.textDim, weight = FontWeight.Medium)
        Spacer(Modifier.weight(1f))
        SText("$v $u", size = 17.sp, weight = FontWeight.Bold)
        SText("امروز", size = 10.sp, color = sx.textFaint)
    }
}

/** Bento tile: the auto-connect switch (hidden by default). */
@Composable
private fun AutoConnectTile(modifier: Modifier) {
    val context = LocalContext.current
    val sx = LocalSx.current
    val guard = remember(context) { com.uacspoofer.mobile.settings.NetworkGuardStore.get(context) }
    val g by guard.settings.collectAsStateWithLifecycle()
    Row(modifier.fillMaxWidth().height(116.dp).sxCard(sx).padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            SText("اتصال خودکار", size = 11.sp, color = sx.textDim, weight = FontWeight.Medium)
            SText(if (g.autoConnect) "روشن" else "خاموش", size = 15.sp, weight = FontWeight.Bold)
        }
        SToggle(g.autoConnect, { runCatching { guard.setAutoConnect(it) } })
    }
}

/** "18 ساعت" / "45 دقیقه" for the week total. */
internal fun formatDurationShortFa(seconds: Long): String {
    val s = seconds.coerceAtLeast(0L)
    val h = s / 3600
    val m = (s % 3600) / 60
    return when {
        h > 0 -> "$h ساعت"
        m > 0 -> "$m دقیقه"
        else -> "۰ دقیقه"
    }
}

@Composable
internal fun RoundIconButtonFlat(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: androidx.compose.ui.graphics.Color = LocalSx.current.text,
    iconSize: androidx.compose.ui.unit.Dp = 26.dp,
    size: androidx.compose.ui.unit.Dp = 48.dp,
) {
    val sx = LocalSx.current
    Box(
        modifier.size(size).clip(RoundedCornerShape(size * 0.35f))
            .background(sx.glassFillHigh)
            .border(1.dp, sx.hairline.copy(alpha = 0.7f), RoundedCornerShape(size * 0.35f))
            .sxClick(onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, description, tint = tint, modifier = Modifier.size(iconSize))
    }
}
