package com.uacspoofer.mobile.ui.shell

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Public
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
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
import com.uacspoofer.mobile.simorgh.RecentLocation
import com.uacspoofer.mobile.simorgh.SmartLocation
import com.uacspoofer.mobile.simorgh.countryName
import com.uacspoofer.mobile.simorgh.engineDisplayName
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/*
 * FX AURORA HOME — the level-6 mission deck.
 *
 * The screen is one composition over a drifting aurora stage: the brand row, the Portal
 * (a perspective ring tunnel that IS the connect control) with the giant status word
 * overlapping its lower rings, the frosted flight strip (the selected location) and the
 * three-cell telemetry read-out. No cards, no feed — the atmosphere is the surface.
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
    val sx = LocalSx.current
    val location by LocationState.current.collectAsStateWithLifecycle()

    Column(
        Modifier.fillMaxSize().auroraDrift(sx).padding(contentPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        HomeHeader(state)
        Box(Modifier.weight(1f).fillMaxWidth()) {
            BoxWithConstraints(Modifier.fillMaxSize()) {
                // The tunnel sizes to the room the stage has, and shrinks a little while
                // connecting so the live connect steps below the headline always clear
                // the flight strip. The cluster anchors low: the instrument sits over
                // its data, and the slack stays at the top as aurora sky.
                val scale = if (state == ConnectionState.CONNECTING) 0.86f else 1f
                val d = minOf(maxWidth * 0.94f, maxHeight * 0.66f).coerceIn(250.dp, 376.dp) * scale
                val density = LocalDensity.current
                Box(Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp).size(d)) {
                    Portal(state = state, diameter = d, onClick = onPrimary)
                    // The giant status word sits ON the tunnel's lower rings —
                    // editorial depth: type over instrument, scrimmed for contrast.
                    Column(
                        Modifier
                            .align(Alignment.Center)
                            .offset { IntOffset(0, (with(density) { d.toPx() } * 0.30f).roundToInt()) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        StatusHeadline(state)
                    }
                }
            }
        }
        FlightStrip(state, location, onOpenLocations)
        Spacer(Modifier.height(12.dp))
        TelemetryRow(state, location, onOpenEngines)
    }
}

// ---------------------------------------------------------------- header

/** Cockpit brand row: wordmark, the signal LED, the skin toggle. */
@Composable
private fun HomeHeader(state: ConnectionState) {
    val sx = LocalSx.current
    val context = LocalContext.current
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        androidx.compose.foundation.Image(
            androidx.compose.ui.res.painterResource(R.drawable.brand_logo), null,
            Modifier.size(34.dp).clip(RoundedCornerShape(8.dp)),
        )
        Spacer(Modifier.width(10.dp))
        SText("FX VPN", size = 17.sp, weight = FontWeight.SemiBold)
        Spacer(Modifier.weight(1f))
        SignalLed(state)
        Spacer(Modifier.width(10.dp))
        RoundIconButtonFlat(
            Icons.Outlined.Palette,
            { ShellPrefsStore.get(context).toggleTheme() },
            size = 36.dp,
            description = "تغییر پوسته",
            iconSize = 18.dp,
        )
    }
}

/** The signal lamp: a coloured dot in a hairline ring with a micro-caps caption. */
@Composable
private fun SignalLed(state: ConnectionState) {
    val sx = LocalSx.current
    val (color, label) = when (state) {
        ConnectionState.CONNECTED -> sx.good to "امن"
        ConnectionState.CONNECTING -> sx.accent to "در حال اتصال"
        ConnectionState.DISCONNECTING -> sx.warn to "در حال قطع"
        ConnectionState.ERROR -> sx.bad to "خطا"
        else -> sx.bad to "خاموش"
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(14.dp).clip(CircleShape).border(1.dp, sx.hairline, CircleShape), contentAlignment = Alignment.Center) {
            Box(Modifier.size(6.dp).background(color, CircleShape))
        }
        Spacer(Modifier.width(7.dp))
        SText(label, size = 11.5.sp, weight = FontWeight.SemiBold, color = color)
    }
}

// ---------------------------------------------------------------- status word

/** The giant status word: 40sp Medium over the tunnel — the screen's voice. */
@Composable
private fun StatusHeadline(state: ConnectionState) {
    val sx = LocalSx.current
    val (head, sub) = when (state) {
        ConnectionState.CONNECTED -> "متصل و امن" to "تونل فعال است؛ داده‌های شما رمزنگاری می‌شود"
        ConnectionState.CONNECTING -> "در حال برقراری" to "در حال آمدن از داخل تونل…"
        ConnectionState.DISCONNECTING -> "در حال قطع" to null
        ConnectionState.ERROR -> "اتصال برقرار نشد" to "دوباره لمس کنید یا موتور دیگری را امتحان کنید"
        else -> "محافظت خاموش" to "دایره را لمس کنید تا تونل بالا بیاید"
    }
    androidx.compose.material3.Text(
        head,
        style = TextStyle(
            fontFamily = Vazir,
            fontSize = 40.sp * sx.textScale,
            fontWeight = FontWeight.Medium,
            color = if (state == ConnectionState.CONNECTED) lerp(sx.text, sx.accent, 0.28f) else sx.text,
            textAlign = TextAlign.Center,
        ),
        modifier = Modifier.fillMaxWidth(),
    )
    if (sub != null) SText(sub, size = 12.5.sp, color = lerp(sx.textDim, sx.text, 0.55f), align = TextAlign.Center, maxLines = 2)
    if (state == ConnectionState.CONNECTING) ConnectStep(locationState())
}

@Composable
private fun locationState(): CurrentLocation = LocationState.current.collectAsStateWithLifecycle().value

/** Live connect progress: engine, step counter, seconds. One dim line, no chrome. */
@Composable
private fun ConnectStep(location: CurrentLocation) {
    val sx = LocalSx.current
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
    SText(text, size = 12.5.sp, color = sx.textDim)
    val stepLine = step.lineSequence().firstOrNull().orEmpty().trim().take(60)
    if (stepLine.isNotEmpty()) SText(stepLine, size = 11.5.sp, color = sx.textFaint)
    if (seconds >= 5) SText("لطفاً صبر کنید؛ اتصال در ایران ممکن است تا یک دقیقه طول بکشد.", size = 11.5.sp, color = sx.textFaint)
}

/** Real engine name, with the PoW exit mode resolved. */
@Composable
internal fun engineName(engine: EngineMode): String {
    if (engine != EngineMode.UAC_POW) return engineDisplayName(engine)
    val context = LocalContext.current
    val pow by remember(context) { PowEngineStore.get(context) }.settings.collectAsStateWithLifecycle()
    return engineDisplayName(engine, pow.exitMode)
}

// ---------------------------------------------------------------- flight strip

private fun placeLabel(code: String, city: String?): String {
    val country = countryName(code)
    return if (!city.isNullOrBlank() && country.isNotEmpty()) "$country - $city" else country
}

/** The selected location as a frosted flight strip — one capsule, the only raised piece. */
@Composable
private fun FlightStrip(state: ConnectionState, location: CurrentLocation, onOpenLocations: () -> Unit) {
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
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(
                        sx.surface.copy(alpha = if (sx.light) 0.78f else 0.62f),
                        sx.surfaceHigh.copy(alpha = if (sx.light) 0.62f else 0.42f),
                    ),
                ),
                RoundedCornerShape(18.dp),
            )
            .border(1.dp, sx.hairline, RoundedCornerShape(18.dp))
            .sxClick(onOpenLocations)
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (smart) {
            Box(
                Modifier.size(40.dp).clip(CircleShape).border(1.dp, sx.hairline, CircleShape),
                contentAlignment = Alignment.Center,
            ) { androidx.compose.material3.Icon(Icons.Outlined.Public, null, tint = sx.accent, modifier = Modifier.size(20.dp)) }
        } else {
            FlagBox(code, 26.dp)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            SText(subtitle, size = 11.sp, color = sx.textDim)
            SText(title, size = 16.5.sp, weight = FontWeight.SemiBold, maxLines = 1)
        }
        androidx.compose.material3.Icon(
            Icons.AutoMirrored.Outlined.KeyboardArrowLeft, null,
            tint = sx.accent, modifier = Modifier.size(24.dp),
        )
    }
}

// ---------------------------------------------------------------- telemetry

/**
 * The live telemetry read-out: session clock, today's traffic, the engine — three
 * instrument cells on one line, divided by thin vertical rules.
 */
@Composable
private fun TelemetryRow(state: ConnectionState, location: CurrentLocation, onOpenEngines: () -> Unit) {
    val sx = LocalSx.current
    val context = LocalContext.current
    val usage by remember(context) { com.uacspoofer.mobile.vpn.DailyTrafficStore.get(context) }.usage.collectAsStateWithLifecycle()
    val today by remember { androidx.compose.runtime.derivedStateOf { usage.firstOrNull { it.epochDay == com.uacspoofer.mobile.vpn.DailyTrafficStore.today() }?.totalBytes ?: 0L } }
    val (v, u) = formatBytesFa(today)
    val auto by remember(context) { com.uacspoofer.mobile.simorgh.auto.AutoEngineStore.get(context) }.settings.collectAsStateWithLifecycle()
    val live = state == ConnectionState.CONNECTED || state == ConnectionState.CONNECTING
    val engineLabel = if (auto.enabled && !live) "Auto" else engineName(location.engine)

    Row(Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        TelemetryCell("جلسه", Modifier.weight(1f)) { SessionClock() }
        TelemetrySep()
        TelemetryCell("موتور", Modifier.weight(1.2f).sxClick(onOpenEngines)) {
            SText(engineLabel, size = 14.5.sp, weight = FontWeight.SemiBold, ltr = true, maxLines = 1)
        }
        TelemetrySep()
        TelemetryCell("مصرف امروز", Modifier.weight(1f)) {
            SText("$v $u", size = 14.5.sp, weight = FontWeight.SemiBold, maxLines = 1)
        }
    }
}

@Composable
private fun TelemetryCell(label: String, modifier: Modifier, value: @Composable () -> Unit) {
    val sx = LocalSx.current
    Column(modifier.padding(vertical = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        androidx.compose.material3.Text(
            label,
            style = TextStyle(
                fontFamily = Vazir,
                fontSize = 9.5.sp * sx.textScale,
                fontWeight = FontWeight.SemiBold,
                color = sx.textFaint,
                textAlign = TextAlign.Center,
                letterSpacing = 1.5.sp,
            ),
            maxLines = 1,
        )
        Spacer(Modifier.height(4.dp))
        value()
    }
}

@Composable
private fun TelemetrySep() {
    Box(Modifier.width(1.dp).height(30.dp).background(LocalSx.current.hairline))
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
    SText(sessionClockText(start, now), size = 14.5.sp, weight = FontWeight.SemiBold, ltr = true)
}

// ---------------------------------------------------------------- legacy helpers (kept for compatibility)

/**
 * What «مکان اخیر» shows: the place used BEFORE the current connection.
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
