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
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import com.uacspoofer.mobile.simorgh.SmartLocation
import com.uacspoofer.mobile.simorgh.countryName
import com.uacspoofer.mobile.simorgh.engineDisplayName
import kotlinx.coroutines.delay

/*
 * FX MATERIAL HOME — the Material 3 hero screen.
 *
 * Structure: brand header with the live status chip; the hero status surface (the one
 * large container of the app — display-scale status word, supporting line, connect
 * progress); the location surface; and the three-cell telemetry band. Every element is
 * an M3 component: surfaces on container levels, buttons with the scheme's roles,
 * emphasis typography for the status word, spring motion on the connect control.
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
            .padding(top = top + 6.dp, start = 16.dp, end = 16.dp, bottom = bottom + 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        HomeHeader(state)
        Spacer(Modifier.height(18.dp))
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            HeroStatus(state = state, onPrimary = onPrimary)
        }
        Spacer(Modifier.height(14.dp))
        LocationBand(state, location, onOpenLocations)
        Spacer(Modifier.height(12.dp))
        TelemetryRow(state, location, onOpenEngines)
    }
}

// ---------------------------------------------------------------- header

/** Brand row: logo, wordmark, the live status chip, the skin toggle. */
@Composable
private fun HomeHeader(state: ConnectionState) {
    val context = LocalContext.current
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Image(
            androidx.compose.ui.res.painterResource(R.drawable.brand_logo), null,
            Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)),
        )
        Spacer(Modifier.width(12.dp))
        Text("FX VPN", style = MaterialTheme.typography.titleLarge.fxEmphasized())
        Spacer(Modifier.weight(1f))
        StatusChip(state)
        Spacer(Modifier.width(6.dp))
        IconButton(onClick = { ShellPrefsStore.get(context).toggleTheme() }) {
            Icon(Icons.Outlined.Palette, "تغییر پوسته")
        }
    }
}

/** The status assist chip: a tonal capsule with a state dot and label. */
@Composable
private fun StatusChip(state: ConnectionState) {
    val scheme = MaterialTheme.colorScheme
    val (color, label) = statusColor(state)
    Surface(
        shape = RoundedCornerShape(50),
        color = when (state) {
            ConnectionState.CONNECTED -> scheme.secondaryContainer
            ConnectionState.ERROR -> scheme.errorContainer
            else -> scheme.surfaceContainerHigh
        },
        contentColor = when (state) {
            ConnectionState.CONNECTED -> scheme.onSecondaryContainer
            ConnectionState.ERROR -> scheme.onErrorContainer
            else -> scheme.onSurfaceVariant
        },
    ) {
        Row(
            Modifier.padding(start = 12.dp, end = 14.dp, top = 7.dp, bottom = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(color))
            Spacer(Modifier.width(7.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun statusColor(state: ConnectionState): Pair<Color, String> = when (state) {
    ConnectionState.CONNECTED -> Color(0xFF57D97A) to "امن"
    ConnectionState.CONNECTING -> MaterialTheme.colorScheme.primary to "در حال اتصال"
    ConnectionState.DISCONNECTING -> Color(0xFFFFB74D) to "در حال قطع"
    ConnectionState.ERROR -> MaterialTheme.colorScheme.error to "خطا"
    else -> Color(0xFF8A93A3) to "خاموش"
}

// ---------------------------------------------------------------- hero

/**
 * The hero surface: the one large container of the app. The status word is display-scale
 * emphasized type; the connect control is a full M3 button that morphs by state.
 */
@Composable
private fun HeroStatus(state: ConnectionState, onPrimary: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val accent = when (state) {
        ConnectionState.CONNECTED -> scheme.primary
        ConnectionState.ERROR -> scheme.error
        ConnectionState.CONNECTING -> scheme.primary
        else -> scheme.onSurface
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = scheme.surfaceContainerLow,
        contentColor = scheme.onSurface,
        tonalElevation = 0.dp,
    ) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val (head, sub) = statusCopy(state)
            Text(
                head,
                style = MaterialTheme.typography.displaySmall.fxEmphasized(),
                color = accent,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            if (sub != null) {
                Spacer(Modifier.height(8.dp))
                Text(
                    sub,
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (state == ConnectionState.CONNECTING) {
                Spacer(Modifier.height(12.dp))
                ConnectProgress()
            }
            Spacer(Modifier.height(24.dp))
            ConnectControl(state, onPrimary)
        }
    }
}

/** The M3 connect control — the screen's action, morphing by state with spring motion. */
@Composable
private fun ConnectControl(state: ConnectionState, onPrimary: () -> Unit) {
    val anim = LocalSx.current.anim != AnimLevel.OFF
    AnimatedContent(
        targetState = state,
        transitionSpec = {
            (scaleIn(FxMotion.fast(anim)) + fadeIn(FxMotion.effects(anim))) togetherWith fadeOut(FxMotion.effects(anim))
        },
        label = "connect-control",
    ) { s ->
        val shape = RoundedCornerShape(16.dp)
        when (s) {
            ConnectionState.CONNECTED -> FilledTonalButton(
                onClick = onPrimary,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = shape,
                colors = androidx.compose.material3.ButtonDefaults.filledTonalButtonColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                ),
            ) {
                Icon(Icons.Filled.StopCircle, null, Modifier.size(22.dp))
                Spacer(Modifier.width(10.dp))
                Text("قطع اتصال", style = MaterialTheme.typography.titleMedium)
            }
            ConnectionState.CONNECTING -> Surface(
                shape = shape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth().height(56.dp),
            ) {
                Row(
                    Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.5.dp)
                    Spacer(Modifier.width(12.dp))
                    Text(
                        "در حال اتصال…",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            ConnectionState.ERROR -> Button(
                onClick = onPrimary,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = shape,
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                ),
            ) {
                Icon(Icons.Outlined.Replay, null, Modifier.size(22.dp))
                Spacer(Modifier.width(10.dp))
                Text("تلاش دوباره", style = MaterialTheme.typography.titleMedium)
            }
            else -> Button(
                onClick = onPrimary,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = shape,
            ) {
                Icon(Icons.Filled.PowerSettingsNew, null, Modifier.size(22.dp))
                Spacer(Modifier.width(10.dp))
                Text("اتصال", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

private fun statusCopy(state: ConnectionState): Pair<String, String?> = when (state) {
    ConnectionState.CONNECTED -> "متصل و امن" to "تونل فعال است؛ داده‌های شما رمزنگاری می‌شود"
    ConnectionState.CONNECTING -> "در حال برقراری" to "در حال آمدن از داخل تونل…"
    ConnectionState.DISCONNECTING -> "در حال قطع" to null
    ConnectionState.ERROR -> "اتصال برقرار نشد" to "دوباره لمس کنید یا موتور دیگری را امتحان کنید"
    else -> "محافظت خاموش" to "دکمه را لمس کنید تا تونل بالا بیاید"
}

// ---------------------------------------------------------------- connect progress

/** Live connect progress: engine, step counter, seconds. */
@Composable
private fun ConnectProgress() {
    val scheme = MaterialTheme.colorScheme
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
            color = scheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        val stepLine = step.lineSequence().firstOrNull().orEmpty().trim().take(60)
        if (stepLine.isNotEmpty()) {
            Spacer(Modifier.height(3.dp))
            Text(
                stepLine,
                style = MaterialTheme.typography.bodySmall,
                color = scheme.outline,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
        }
        if (seconds >= 5) {
            Spacer(Modifier.height(3.dp))
            Text(
                "لطفاً صبر کنید؛ اتصال در ایران ممکن است تا یک دقیقه طول بکشد.",
                style = MaterialTheme.typography.bodySmall,
                color = scheme.outline,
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

// ---------------------------------------------------------------- location band

private fun placeLabel(code: String, city: String?): String {
    val country = countryName(code)
    return if (!city.isNullOrBlank() && country.isNotEmpty()) "$country - $city" else country
}

/** The selected location as a tonal band — flag, labels, chevron. */
@Composable
private fun LocationBand(state: ConnectionState, location: CurrentLocation, onOpenLocations: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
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
    Surface(
        onClick = onOpenLocations,
        shape = RoundedCornerShape(16.dp),
        color = scheme.surfaceContainerHigh,
        contentColor = scheme.onSurface,
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (smart) {
                Surface(shape = CircleShape, color = scheme.secondaryContainer, modifier = Modifier.size(40.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.Public, null, tint = scheme.onSecondaryContainer, modifier = Modifier.size(20.dp))
                    }
                }
            } else {
                FlagBox(code, 26.dp)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant, maxLines = 1)
                Text(title, style = MaterialTheme.typography.titleMedium.fxEmphasized(), maxLines = 1)
            }
            Icon(
                Icons.AutoMirrored.Outlined.KeyboardArrowLeft, null,
                tint = scheme.primary, modifier = Modifier.size(24.dp),
            )
        }
    }
}

// ---------------------------------------------------------------- telemetry

/**
 * The live telemetry band: session clock, today's traffic, the engine — three cells
 * on a tonal surface, divided by hairlines.
 */
@Composable
private fun TelemetryRow(state: ConnectionState, location: CurrentLocation, onOpenEngines: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val context = LocalContext.current
    val usage by remember(context) { com.uacspoofer.mobile.vpn.DailyTrafficStore.get(context) }.usage.collectAsStateWithLifecycle()
    val today by remember { androidx.compose.runtime.derivedStateOf { usage.firstOrNull { it.epochDay == com.uacspoofer.mobile.vpn.DailyTrafficStore.today() }?.totalBytes ?: 0L } }
    val (v, u) = formatBytesFa(today)
    val auto by remember(context) { com.uacspoofer.mobile.simorgh.auto.AutoEngineStore.get(context) }.settings.collectAsStateWithLifecycle()
    val live = state == ConnectionState.CONNECTED || state == ConnectionState.CONNECTING
    val engineLabel = if (auto.enabled && !live) "Auto" else engineName(location.engine)

    Surface(shape = RoundedCornerShape(16.dp), color = scheme.surfaceContainerLow) {
        Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            TelemetryCell("جلسه", Modifier.weight(1f)) { SessionClock() }
            Box(Modifier.width(1.dp).height(34.dp).background(scheme.outlineVariant))
            TelemetryCell("موتور", Modifier.weight(1.2f).clickable(onClick = onOpenEngines)) {
                Text(engineLabel, style = MaterialTheme.typography.titleMedium, maxLines = 1)
            }
            Box(Modifier.width(1.dp).height(34.dp).background(scheme.outlineVariant))
            TelemetryCell("مصرف امروز", Modifier.weight(1f)) {
                Text("$v $u", style = MaterialTheme.typography.titleMedium, maxLines = 1)
            }
        }
    }
}

@Composable
private fun TelemetryCell(label: String, modifier: Modifier, value: @Composable () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Column(modifier.padding(vertical = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            label,
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.5.sp),
            color = scheme.outline,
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
