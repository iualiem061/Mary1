package com.uacspoofer.mobile.ui.shell

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PowerSettingsNew
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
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
import com.uacspoofer.mobile.R
import com.uacspoofer.mobile.core.ConnectionState
import com.uacspoofer.mobile.core.ConnectionStateStore
import com.uacspoofer.mobile.engine.EngineMode
import com.uacspoofer.mobile.engine.pow.PowEngineStore
import com.uacspoofer.mobile.simorgh.CurrentLocation
import com.uacspoofer.mobile.simorgh.ExitIpChecker
import com.uacspoofer.mobile.simorgh.LocationState
import com.uacspoofer.mobile.simorgh.RecentLocation
import com.uacspoofer.mobile.simorgh.RecentLocations
import com.uacspoofer.mobile.simorgh.SmartLocation
import com.uacspoofer.mobile.simorgh.countryName
import com.uacspoofer.mobile.simorgh.engineDisplayName
import com.uacspoofer.mobile.simorgh.servers.FastestRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/*
 * FX VISTA HOME — a fixed instrument panel, not a scrolling feed.
 *
 * The whole screen is one composition: brand row, the Halo (a canvas dial that IS the
 * connect control), a quiet-giant status headline, the location target line and a live
 * ticker. No cards, no tiles, no list — the screen IS the instrument.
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
    val location by LocationState.current.collectAsStateWithLifecycle()

    Column(
        Modifier.fillMaxSize().padding(contentPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        HomeHeader(state)
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            HaloStage(state = state, onPrimary = onPrimary)
        }
        TargetLine(state, location, onOpenLocations)
        Ticker(state, location, onOpenEngines)
    }
}

// ---------------------------------------------------------------- header

/** Minimal instrument header: brand, wordmark, the signal LED, the skin toggle. */
@Composable
private fun HomeHeader(state: ConnectionState) {
    val sx = LocalSx.current
    val context = LocalContext.current
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        androidx.compose.foundation.Image(
            painterResource(R.drawable.brand_logo), null,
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

/** The signal lamp: a coloured dot in a hairline ring — state without a coloured pill. */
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

// ---------------------------------------------------------------- halo

/**
 * THE hero: the Halo — a canvas instrument that is itself the connect control.
 * Tick bezel + rotating sweep + glowing core; press the whole dial to act.
 */
@Composable
private fun HaloStage(state: ConnectionState, onPrimary: () -> Unit) {
    val sx = LocalSx.current
    BoxWithConstraints(Modifier.fillMaxSize()) {
        // The dial sizes to whatever room the middle band actually has.
        val d = minOf(maxWidth * 0.70f, maxHeight * 0.56f).coerceIn(190.dp, 292.dp)
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            HaloDial(state, d, onPrimary)
            Spacer(Modifier.height(22.dp))
            StatusWord(state)
        }
    }
}

@Composable
private fun HaloDial(state: ConnectionState, diameter: Dp, onPrimary: () -> Unit) {
    val sx = LocalSx.current
    val anim = sx.anim != AnimLevel.OFF
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.965f else 1f, animationSpec = FxSprings.fast(anim), label = "halo-press")

    val live = state == ConnectionState.CONNECTED || state == ConnectionState.CONNECTING
    val sweep: Float
    if (anim && state == ConnectionState.CONNECTING) {
        val t = rememberInfiniteTransition(label = "sweep")
        sweep = t.animateFloat(0f, 360f, infiniteRepeatable(tween(1500, easing = LinearEasing)), label = "sweep-a").value
    } else if (anim && state == ConnectionState.CONNECTED) {
        val t = rememberInfiniteTransition(label = "orbit")
        sweep = t.animateFloat(0f, 360f, infiniteRepeatable(tween(6000, easing = LinearEasing)), label = "orbit-a").value
    } else {
        sweep = -90f
    }

    val core = when (state) {
        ConnectionState.CONNECTED -> lerp(sx.accent, Color.White, 0.08f)
        ConnectionState.CONNECTING -> sx.accent.copy(alpha = 0.30f)
        ConnectionState.DISCONNECTING -> sx.warn.copy(alpha = 0.25f)
        else -> Color.Transparent
    }
    val iconTint = when (state) {
        ConnectionState.CONNECTED -> sx.onAccent
        ConnectionState.CONNECTING -> sx.accent
        ConnectionState.DISCONNECTING -> sx.warn
        ConnectionState.ERROR -> sx.bad
        else -> sx.textDim
    }

    Box(
        Modifier
            .size(diameter)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clickable(interactionSource = interaction, indication = androidx.compose.material3.ripple(), onClick = onPrimary),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val c = center
            val R = size.minDimension / 2f
            // 1. outer hairline ring
            drawCircle(sx.hairline.copy(alpha = 0.9f), radius = R - 1.dp.toPx(), style = Stroke(1.dp.toPx()))
            // 2. bezel ticks
            val tickR = R - 6.dp.toPx()
            val tl = if (state == ConnectionState.CONNECTED) 7.dp.toPx() else 5.dp.toPx()
            val tickColor = if (live) sx.accent.copy(alpha = 0.85f) else sx.textFaint.copy(alpha = 0.55f)
            for (i in 0 until 72) {
                rotate(i * 5f, pivot = c) {
                    drawLine(tickColor, Offset(c.x, c.y - tickR), Offset(c.x, c.y - tickR - tl), strokeWidth = 1.5.dp.toPx(), cap = StrokeCap.Round)
                }
            }
            // 3. inner hairline ring
            drawCircle(sx.hairline.copy(alpha = 0.55f), radius = R - 24.dp.toPx(), style = Stroke(1.dp.toPx()))
            // 4. the sweep — three fading segments chasing themselves around the dial
            val inset = 18.dp.toPx()
            val arcSize = Size(this.size.width - inset * 2f, this.size.height - inset * 2f)
            val arcTopLeft = Offset(inset, inset)
            if (state == ConnectionState.CONNECTING) {
                rotate(sweep, pivot = c) {
                    drawArc(sx.accent.copy(alpha = 0.9f), 0f, 55f, false, topLeft = arcTopLeft, size = arcSize, style = Stroke(4.dp.toPx(), cap = StrokeCap.Round))
                    drawArc(sx.accent.copy(alpha = 0.35f), 60f, 35f, false, topLeft = arcTopLeft, size = arcSize, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round))
                    drawArc(sx.accent.copy(alpha = 0.12f), 100f, 30f, false, topLeft = arcTopLeft, size = arcSize, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round))
                }
            }
            if (state == ConnectionState.CONNECTED) {
                rotate(sweep, pivot = c) {
                    drawArc(Brush.sweepGradient(listOf(Color.Transparent, sx.accent.copy(alpha = 0.75f), Color.Transparent, Color.Transparent)), 0f, 360f, false, topLeft = arcTopLeft, size = arcSize, style = Stroke(3.dp.toPx(), cap = StrokeCap.Butt))
                }
            }
            // 5. the core
            val coreR = (R - 24.dp.toPx()) * 0.80f
            if (core != Color.Transparent) {
                drawCircle(Brush.radialGradient(listOf(lerp(core, Color.White, 0.14f), core), center = c, radius = coreR), radius = coreR)
                drawCircle(sx.accent.copy(alpha = 0.35f), radius = coreR, style = Stroke(1.dp.toPx()))
            } else {
                drawCircle(sx.surface, radius = coreR)
                drawCircle(sx.hairline, radius = coreR, style = Stroke(1.dp.toPx()))
            }
        }
        Icon(
            if (state == ConnectionState.CONNECTED) Icons.Outlined.Lock else Icons.Outlined.PowerSettingsNew,
            if (state == ConnectionState.CONNECTED) "قطع اتصال" else "برقراری اتصال",
            tint = iconTint,
            modifier = Modifier.size(diameter * 0.14f),
        )
    }
}

/** Quiet-giant status word under the dial — Medium weight, 34sp, letter-spaced. */
@Composable
private fun StatusWord(state: ConnectionState) {
    val sx = LocalSx.current
    val (head, sub) = when (state) {
        ConnectionState.CONNECTED -> "امن و متصل" to "تونل فعال است؛ داده‌های شما رمز می‌شود"
        ConnectionState.CONNECTING -> "در حال برقراری" to null
        ConnectionState.DISCONNECTING -> "در حال قطع" to null
        ConnectionState.ERROR -> "اتصال برقرار نشد" to "دوباره لمس کنید یا موتور دیگری را امتحان کنید"
        else -> "محافظت خاموش" to "دایره را لمس کنید تا تونل بالا بیاید"
    }
    androidx.compose.material3.Text(
        head,
        style = androidx.compose.ui.text.TextStyle(
            fontFamily = Vazir,
            fontSize = 34.sp * sx.textScale,
            fontWeight = FontWeight.Medium,
            color = if (state == ConnectionState.ERROR || state == ConnectionState.DISCONNECTED) sx.text else sx.text,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        ),
        modifier = Modifier.fillMaxWidth(),
    )
    if (sub != null) SText(sub, size = 12.5.sp, color = sx.textDim, align = androidx.compose.ui.text.style.TextAlign.Center, maxLines = 2)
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

/** Real engine name, with the PoW exit mode resolved. */
@Composable
internal fun engineName(engine: EngineMode): String {
    if (engine != EngineMode.UAC_POW) return engineDisplayName(engine)
    val context = LocalContext.current
    val pow by remember(context) { PowEngineStore.get(context) }.settings.collectAsStateWithLifecycle()
    return engineDisplayName(engine, pow.exitMode)
}

// ---------------------------------------------------------------- target line

private fun placeLabel(code: String, city: String?): String {
    val country = countryName(code)
    return if (!city.isNullOrBlank() && country.isNotEmpty()) "$country - $city" else country
}

/** The location target: a full-width hairline line — flag, title, latency, chevron. */
@Composable
private fun TargetLine(state: ConnectionState, location: CurrentLocation, onOpenLocations: () -> Unit) {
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
    Column(Modifier.fillMaxWidth()) {
        DividerLine()
        Row(
            Modifier.fillMaxWidth().sxClick(onOpenLocations).padding(horizontal = 2.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (smart) {
                Icon(Icons.Outlined.Public, null, tint = sx.accent, modifier = Modifier.size(24.dp))
            } else {
                FlagBox(code, 24.dp)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                SText(subtitle, size = 11.sp, color = sx.textDim)
                SText(title, size = 18.sp, weight = FontWeight.SemiBold, maxLines = 1)
            }
            Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null, tint = sx.accent, modifier = Modifier.size(24.dp))
        }
        DividerLine()
    }
}

// ---------------------------------------------------------------- ticker

/**
 * The live ticker: session clock, today's traffic, the engine — three instrument
 * read-outs on one hairline, divided by thin vertical rules.
 */
@Composable
private fun Ticker(state: ConnectionState, location: CurrentLocation, onOpenEngines: () -> Unit) {
    val sx = LocalSx.current
    val context = LocalContext.current
    val usage by remember(context) { com.uacspoofer.mobile.vpn.DailyTrafficStore.get(context) }.usage.collectAsStateWithLifecycle()
    val today by remember { androidx.compose.runtime.derivedStateOf { usage.firstOrNull { it.epochDay == com.uacspoofer.mobile.vpn.DailyTrafficStore.today() }?.totalBytes ?: 0L } }
    val (v, u) = formatBytesFa(today)
    val auto by remember(context) { com.uacspoofer.mobile.simorgh.auto.AutoEngineStore.get(context) }.settings.collectAsStateWithLifecycle()
    val live = state == ConnectionState.CONNECTED || state == ConnectionState.CONNECTING
    val engineLabel = if (auto.enabled && !live) "Auto" else engineName(location.engine)

    Row(Modifier.fillMaxWidth().padding(top = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        TickerCell("جلسه", Modifier.weight(1f)) { SessionClock() }
        TickerSep()
        TickerCell("موتور", Modifier.weight(1.2f).sxClick(onOpenEngines)) {
            SText(engineLabel, size = 14.sp, weight = FontWeight.SemiBold, ltr = true, maxLines = 1)
        }
        TickerSep()
        TickerCell("مصرف امروز", Modifier.weight(1f)) {
            SText("$v $u", size = 14.sp, weight = FontWeight.SemiBold, maxLines = 1)
        }
    }
}

@Composable
private fun TickerCell(label: String, modifier: Modifier, value: @Composable () -> Unit) {
    val sx = LocalSx.current
    Column(modifier.padding(vertical = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        SText(label, size = 9.5.sp, color = sx.textFaint, weight = FontWeight.Medium, maxLines = 1)
        Spacer(Modifier.height(4.dp))
        value()
    }
}

@Composable
private fun TickerSep() {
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
    SText(sessionClockText(start, now), size = 14.sp, weight = FontWeight.SemiBold, ltr = true)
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
