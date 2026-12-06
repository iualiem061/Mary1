@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.uacspoofer.mobile.ui.shell


import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.uacspoofer.mobile.R
import com.uacspoofer.mobile.core.ConnectionState
import com.uacspoofer.mobile.core.ConnectionStateStore
import com.uacspoofer.mobile.engine.EngineMode
import com.uacspoofer.mobile.engine.pow.PowEngineStore
import com.uacspoofer.mobile.simorgh.CurrentLocation
import com.uacspoofer.mobile.simorgh.ExitIpChecker
import com.uacspoofer.mobile.simorgh.LocationState
import com.uacspoofer.mobile.simorgh.RecentLocations
import com.uacspoofer.mobile.simorgh.SelectionActions
import com.uacspoofer.mobile.simorgh.SmartLocation
import com.uacspoofer.mobile.simorgh.Target
import com.uacspoofer.mobile.simorgh.countryName
import com.uacspoofer.mobile.simorgh.engineDisplayName
import kotlinx.coroutines.delay

/*
 * FX PRISM HOME — the ProtonVPN connection screen, recast in glass.
 *
 * Structure (ProtonVPN): brand row with the live status pill; THE hero pane (the one
 * large frosted surface of the app — display-scale status word, supporting line,
 * connect progress, the full-width connect action); the location row with the real
 * flag asset; the recents rail (the horizontal ProtonVPN recents); and the quiet
 * IVPN-style telemetry strip with hairlines. The aurora stage (NIA) flows behind
 * everything; every pane is ZedSecure glass.
 */

@Composable
fun HomeTab(
    state: ConnectionState,
    onPrimary: () -> Unit,
    onConnect: () -> Unit,
    onOpenLocations: () -> Unit,
    onOpenEngines: () -> Unit,
) {
    val location by LocationState.current.collectAsStateWithLifecycle()
    val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Column(
        Modifier
            .fillMaxSize()
            .padding(top = top + 8.dp, start = 18.dp, end = 18.dp, bottom = bottom + 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        HomeHeader(state)
        Spacer(Modifier.height(12.dp))
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            HeroPane(state = state, onPrimary = onPrimary)
        }
        Spacer(Modifier.height(14.dp))
        LocationRow(state, location, onOpenLocations)
        Spacer(Modifier.height(10.dp))
        RecentsRail(onConnect)
        Spacer(Modifier.height(10.dp))
        TelemetryStrip(state, location, onOpenEngines)
    }
}

// ---------------------------------------------------------------- header

/** Brand row: logo, wordmark, the live status pill, the skin toggle. */
@Composable
private fun HomeHeader(state: ConnectionState) {
    val context = LocalContext.current
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Image(
            androidx.compose.ui.res.painterResource(R.drawable.brand_logo), null,
            Modifier.size(34.dp).clip(RoundedCornerShape(11.dp)),
        )
        Spacer(Modifier.width(10.dp))
        Text("FX VPN", style = MaterialTheme.typography.titleLarge.fxEmphasized())
        Spacer(Modifier.weight(1f))
        StatusPill(state)
        Spacer(Modifier.width(4.dp))
        IconButton(onClick = { ShellPrefsStore.get(context).toggleTheme() }) {
            Icon(Icons.Outlined.Palette, "تغییر پوسته", tint = LocalSx.current.textDim)
        }
    }
}

/** The status pill: a frosted capsule with a state dot and label. */
@Composable
private fun StatusPill(state: ConnectionState) {
    val sx = LocalSx.current
    val (color, label) = statusColor(state)
    Row(
        Modifier
            .clip(RoundedCornerShape(50))
            .sxCard(sx, shape = RoundedCornerShape(50))
            .padding(start = 11.dp, end = 13.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(7.5.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(7.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = sx.textDim)
    }
}

@Composable
private fun statusColor(state: ConnectionState): Pair<Color, String> = when (state) {
    ConnectionState.CONNECTED -> LocalSx.current.good to "امن"
    ConnectionState.CONNECTING -> LocalSx.current.accent to "در حال اتصال"
    ConnectionState.DISCONNECTING -> LocalSx.current.warn to "در حال قطع"
    ConnectionState.ERROR -> LocalSx.current.bad to "خطا"
    else -> LocalSx.current.textFaint to "خاموش"
}

// ---------------------------------------------------------------- hero

/**
 * THE hero pane: the one large frosted surface of the app. The status word is
 * display-scale emphasized type (ProtonVPN's "You are protected" moment); the
 * connect control is the full-width action that morphs by state.
 */
@Composable
private fun HeroPane(state: ConnectionState, onPrimary: () -> Unit) {
    val sx = LocalSx.current
    val statusTint = when (state) {
        ConnectionState.CONNECTED -> sx.good
        ConnectionState.CONNECTING -> sx.accent
        ConnectionState.ERROR -> sx.bad
        else -> sx.text
    }
    FxGlass(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        blur = 32.dp,
    ) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 26.dp, vertical = 30.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val (head, sub) = statusCopy(state)
            Text(
                head,
                style = MaterialTheme.typography.displaySmall.fxEmphasized(),
                color = statusTint,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            if (sub != null) {
                Spacer(Modifier.height(8.dp))
                Text(
                    sub,
                    style = MaterialTheme.typography.bodyMedium,
                    color = sx.textDim,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (state == ConnectionState.CONNECTING) {
                Spacer(Modifier.height(14.dp))
                ConnectProgress()
            }
            Spacer(Modifier.height(26.dp))
            ConnectControl(state, onPrimary)
        }
    }
}

/**
 * The connect action — full width, the screen's one gesture. Connected state takes
 * the protected green (ProtonVPN's vpnGreen) with ink on it; connecting is a
 * frosted progress seat; error retries; off is the accent.
 */
@Composable
private fun ConnectControl(state: ConnectionState, onPrimary: () -> Unit) {
    val sx = LocalSx.current
    val anim = LocalSx.current.anim != AnimLevel.OFF
    AnimatedContent(
        targetState = state,
        transitionSpec = {
            (scaleIn(FxMotion.fast(anim)) + fadeIn(FxMotion.effects(anim))) togetherWith fadeOut(FxMotion.effects(anim))
        },
        label = "connect-control",
    ) { s ->
        val shape = RoundedCornerShape(18.dp)
        when (s) {
            ConnectionState.CONNECTED -> Button(
                onClick = onPrimary,
                modifier = Modifier.fillMaxWidth().height(58.dp),
                shape = shape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = sx.good,
                    contentColor = if (sx.light) Color.White else Color(0xFF04241A),
                ),
            ) {
                Icon(Icons.Filled.StopCircle, null, Modifier.size(23.dp))
                Spacer(Modifier.width(10.dp))
                Text("قطع اتصال", style = MaterialTheme.typography.titleMedium.fxEmphasized())
            }
            ConnectionState.CONNECTING -> Box(
                Modifier.fillMaxWidth().height(58.dp)
                    .clip(shape)
                    .sxCard(sx, shape = shape, highlight = true)
                    .clickable(enabled = false) {},
                contentAlignment = Alignment.Center,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.5.dp, color = sx.accent)
                    Spacer(Modifier.width(12.dp))
                    Text(
                        "در حال اتصال…",
                        style = MaterialTheme.typography.titleMedium,
                        color = sx.textDim,
                    )
                }
            }
            ConnectionState.ERROR -> Button(
                onClick = onPrimary,
                modifier = Modifier.fillMaxWidth().height(58.dp),
                shape = shape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = sx.bad,
                    contentColor = sx.onAccent,
                ),
            ) {
                Icon(Icons.Outlined.Replay, null, Modifier.size(23.dp))
                Spacer(Modifier.width(10.dp))
                Text("تلاش دوباره", style = MaterialTheme.typography.titleMedium.fxEmphasized())
            }
            else -> Button(
                onClick = onPrimary,
                modifier = Modifier.fillMaxWidth().height(58.dp),
                shape = shape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = sx.accent,
                    contentColor = sx.onAccent,
                ),
            ) {
                Icon(Icons.Filled.PowerSettingsNew, null, Modifier.size(23.dp))
                Spacer(Modifier.width(10.dp))
                Text("اتصال", style = MaterialTheme.typography.titleMedium.fxEmphasized())
            }
        }
    }
}

private fun statusCopy(state: ConnectionState): Pair<String, String?> = when (state) {
    ConnectionState.CONNECTED -> "محافظت فعال" to "تونل برقرار است؛ داده‌های شما رمزنگاری می‌شود"
    ConnectionState.CONNECTING -> "در حال برقراری" to "در حال آمدن از داخل تونل…"
    ConnectionState.DISCONNECTING -> "در حال قطع" to null
    ConnectionState.ERROR -> "اتصال برقرار نشد" to "دوباره لمس کنید یا موتور دیگری را امتحان کنید"
    else -> "محافظت خاموش" to "دکمه را لمس کنید تا تونل بالا بیاید"
}

// ---------------------------------------------------------------- connect progress

/** Live connect progress: engine, step counter, seconds. */
@Composable
private fun ConnectProgress() {
    val sx = LocalSx.current
    val location by LocationState.current.collectAsStateWithLifecycle()
    val auto by com.uacspoofer.mobile.simorgh.auto.AutoConnector.progress.collectAsStateWithLifecycle()
    val engine = auto.engine ?: location.engine
    val tor by com.uacspoofer.mobile.engine.tor.TorStatusStore.status.collectAsStateWithLifecycle()
    val pow by com.uacspoofer.mobile.engine.pow.PowStatusStore.status.collectAsStateWithLifecycle()
    val foxy by com.uacspoofer.mobile.engine.foxy.FoxyStatusStore.status.collectAsStateWithLifecycle()
    val direct by com.uacspoofer.mobile.engine.direct.DirectStatusStore.status.collectAsStateWithLifecycle()
    val wg by com.uacspoofer.mobile.engine.wireguard.WgStatusStore.status.collectAsStateWithLifecycle()
    val geph by com.uacspoofer.mobile.engine.geph.GephStatusStore.status.collectAsStateWithLifecycle()
    val (percent, step) = when {
        engine.isTor -> tor.bootstrapPercent to tor.detail
        engine.isPow -> pow.progressPercent to pow.detail
        engine.isFoxy -> 0 to foxy.detail
        engine.isDirect -> direct.progressPercent to direct.detail
        engine.isWireGuard -> 0 to wg.detail
        engine.isGeph -> geph.progress to geph.detail
        else -> 0 to ""
    }
    var seconds by remember { mutableIntStateOf(0) }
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
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text,
            style = MaterialTheme.typography.labelMedium,
            color = sx.textDim,
            textAlign = TextAlign.Center,
        )
        val stepLine = step.lineSequence().firstOrNull().orEmpty().trim().take(60)
        if (stepLine.isNotEmpty()) {
            Spacer(Modifier.height(3.dp))
            Text(
                stepLine,
                style = MaterialTheme.typography.bodySmall,
                color = sx.textFaint,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
        }
        if (seconds >= 5) {
            Spacer(Modifier.height(3.dp))
            Text(
                "لطفاً صبر کنید؛ اتصال در ایران ممکن است تا یک دقیقه طول بکشد.",
                style = MaterialTheme.typography.bodySmall,
                color = sx.textFaint,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
        }
    }
}

/** Real engine name, with the PoW exit mode resolved. */
@Composable
internal fun engineName(engine: EngineMode): String {
    if (engine != EngineMode.UAC_POW) return engineDisplayName(engine)
    val context = LocalContext.current
    val pow by remember(context) { PowEngineStore.get(context) }.settings.collectAsStateWithLifecycle()
    return engineDisplayName(engine, pow.exitMode)
}

// ---------------------------------------------------------------- location row

private fun placeLabel(code: String, city: String?): String {
    val country = countryName(code)
    return if (!city.isNullOrBlank() && country.isNotEmpty()) "$country - $city" else country
}

/** The selected location as a frosted row — real flag asset, labels, chevron. */
@Composable
private fun LocationRow(state: ConnectionState, location: CurrentLocation, onOpenLocations: () -> Unit) {
    val sx = LocalSx.current
    val context = LocalContext.current
    val code = location.stickyCode
    val mismatch = location.exitMismatchCode
    val city = location.exit.city.takeIf { location.exitVerified && it.isNotBlank() && mismatch.isEmpty() }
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
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .sxCard(sx, shape = RoundedCornerShape(20.dp))
            .sxClick(onClick = onOpenLocations)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (smart) {
            Box(
                Modifier.size(38.dp).clip(CircleShape).background(sx.glassTintHigh),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Outlined.Public, null, tint = sx.accent, modifier = Modifier.size(19.dp))
            }
        } else {
            FlagBox(code, 26.dp)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = sx.textFaint, maxLines = 1)
            Text(title, style = MaterialTheme.typography.titleMedium.fxEmphasized(), maxLines = 1)
        }
        Icon(
            Icons.AutoMirrored.Outlined.KeyboardArrowLeft, null,
            tint = sx.accent, modifier = Modifier.size(24.dp),
        )
    }
}

// ---------------------------------------------------------------- recents rail

/**
 * The ProtonVPN recents rail: the latest places as frosted chips — real flag assets,
 * Persian country names — one tap selects the place (engine + country + profile)
 * and connects through it.
 */
@Composable
private fun RecentsRail(onConnect: () -> Unit) {
    val context = LocalContext.current
    val sx = LocalSx.current
    val recents by remember(context) { RecentLocations.get(context) }.items.collectAsStateWithLifecycle()
    val gate = remember { com.uacspoofer.mobile.core.TapDebouncer() }
    val latestConnect by androidx.compose.runtime.rememberUpdatedState(onConnect)
    if (recents.isEmpty()) return
    Column(Modifier.fillMaxWidth()) {
        Text(
            "مکان‌های اخیر",
            style = MaterialTheme.typography.labelSmall,
            color = sx.textFaint,
            letterSpacing = 1.5.sp,
            modifier = Modifier.padding(start = 14.dp, bottom = 6.dp),
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(recents.size) { i ->
                val r = recents[i]
                val exitCode = r.countryCode.takeIf { it.length == 2 } ?: r.selectedCode.takeIf { it.length == 2 }
                val code = if (r.engine == EngineMode.UAC_DIRECT) null else exitCode
                val label = when {
                    code != null -> countryName(code).ifEmpty { code }
                    r.profileName.isNotBlank() -> r.profileName
                    r.engine == EngineMode.UAC_DIRECT -> "مستقیم"
                    else -> engineDisplayName(r.engine)
                }
                RecentChip(code, label) {
                    if (gate.accept()) {
                        SelectionActions.apply(
                            context,
                            Target(r.engine, code.orEmpty().uppercase(), r.profileId),
                        ) { latestConnect() }
                    }
                }
            }
        }
    }
}

/** One frosted recent chip: flag asset + name; taps connect through that place. */
@Composable
private fun RecentChip(code: String?, label: String, onClick: () -> Unit) {
    val sx = LocalSx.current
    Row(
        Modifier
            .clip(RoundedCornerShape(50))
            .sxCard(sx, shape = RoundedCornerShape(50))
            .sxClick(onClick = onClick)
            .padding(start = 12.dp, end = 14.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (code != null) FlagBox(code, 18.dp) else Box(Modifier.size(22.dp))
        Spacer(Modifier.width(8.dp))
        Text(label, style = MaterialTheme.typography.labelLarge, color = sx.textDim, maxLines = 1)
    }
}

// ---------------------------------------------------------------- telemetry

/**
 * The quiet telemetry strip (IVPN restraint): session clock, today's traffic, the
 * engine — three cells on one frosted strip, divided by hairlines.
 */
@Composable
private fun TelemetryStrip(state: ConnectionState, location: CurrentLocation, onOpenEngines: () -> Unit) {
    val sx = LocalSx.current
    val context = LocalContext.current
    val usage by remember(context) { com.uacspoofer.mobile.vpn.DailyTrafficStore.get(context) }.usage.collectAsStateWithLifecycle()
    val today by androidx.compose.runtime.derivedStateOf { usage.firstOrNull { it.epochDay == com.uacspoofer.mobile.vpn.DailyTrafficStore.today() }?.totalBytes ?: 0L }
    val (v, u) = formatBytesFa(today)
    val auto by remember(context) { com.uacspoofer.mobile.simorgh.auto.AutoEngineStore.get(context) }.settings.collectAsStateWithLifecycle()
    val live = state == ConnectionState.CONNECTED || state == ConnectionState.CONNECTING
    val engineLabel = if (auto.enabled && !live) "Auto" else engineName(location.engine)

    FxGlass(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        blur = 24.dp,
    ) {
        Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            TelemetryCell("جلسه", Modifier.weight(1f)) { SessionClock() }
            Box(Modifier.width(1.dp).height(32.dp).background(sx.hairline))
            TelemetryCell("موتور", Modifier.weight(1.2f).clickable(onClick = onOpenEngines)) {
                Text(engineLabel, style = MaterialTheme.typography.titleMedium, maxLines = 1)
            }
            Box(Modifier.width(1.dp).height(32.dp).background(sx.hairline))
            TelemetryCell("مصرف امروز", Modifier.weight(1f)) {
                Text("$v $u", style = MaterialTheme.typography.titleMedium, maxLines = 1)
            }
        }
    }
}

@Composable
private fun TelemetryCell(label: String, modifier: Modifier, value: @Composable () -> Unit) {
    val sx = LocalSx.current
    Column(modifier.padding(vertical = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            label,
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.5.sp),
            color = sx.textFaint,
            textAlign = TextAlign.Center,
            maxLines = 1,
        )
        Spacer(Modifier.height(4.dp))
        value()
    }
}

/**
 * HH:MM:SS of the running session — the only per-second Text on the screen.
 */
@Composable
private fun SessionClock() {
    val start by ConnectionStateStore.connectedSinceMs.collectAsStateWithLifecycle()
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(start, lifecycle) {
        if (start <= 0) return@LaunchedEffect
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                now = System.currentTimeMillis()
                delay(1_000L - now % 1_000L)
            }
        }
    }
    Text(
        sessionClockText(start, now),
        style = MaterialTheme.typography.titleMedium,
        maxLines = 1,
    )
}

// ---------------------------------------------------------------- legacy helpers (kept for compatibility)

/** What «مکان اخیر» shows: the place used BEFORE the current connection. */
internal data class RecentPlace(val code: String, val title: String, val entry: com.uacspoofer.mobile.simorgh.RecentLocation)

internal fun recentPlace(
    items: List<com.uacspoofer.mobile.simorgh.RecentLocation>,
    homeCode: String,
    connected: Boolean = false,
    engineLabel: (EngineMode) -> String = { com.uacspoofer.mobile.simorgh.engineDisplayName(it) },
): RecentPlace? {
    val home = homeCode.uppercase()
    val previous = if (connected) items.drop(1) else items
    val r = previous.firstOrNull() ?: return null
    val exit = r.countryCode.uppercase().takeIf { it.length == 2 && it != home }
    val picked = r.selectedCode.uppercase().takeIf { it.length == 2 && it != home }
    val code = if (r.engine == EngineMode.UAC_DIRECT) null else exit ?: picked
    return when {
        code != null -> RecentPlace(code, com.uacspoofer.mobile.simorgh.countryName(code).ifEmpty { code }, r)
        r.profileName.isNotBlank() -> RecentPlace("", r.profileName, r)
        r.engine == EngineMode.UAC_DIRECT -> RecentPlace("", "مستقیم (بدون سرور)", r)
        else -> RecentPlace("", engineLabel(r.engine), r)
    }
}

/** "18 ساعت" / "45 دقیقه" for totals. */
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
