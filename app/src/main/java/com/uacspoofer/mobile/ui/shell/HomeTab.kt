@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.uacspoofer.mobile.ui.shell


import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Lan
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Upload
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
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
import com.uacspoofer.mobile.vpn.ConnectionMetricsStore
import com.uacspoofer.mobile.vpn.DailyTrafficStore
import com.uacspoofer.mobile.vpn.TrafficFormat
import com.uacspoofer.mobile.vpn.TrafficStatsStore
import kotlinx.coroutines.delay

/*
 * Mary 8.1 HOME — the ZedSecure Bento layout, extracted from the reference:
 *
 *  - The scroll column is a stack of solid bento blocks with generous 12dp gaps:
 *    the hero status card (state word + location row with the real flag asset +
 *    engine/ping pills), the two speed tiles (live rates + sparkline), the two
 *    fact tiles (session clock, today's traffic), and the recent picks as full rows.
 *  - THE connect bar is pinned at the feet of the screen — the ZedSecure connect
 *    button: a 72dp block, a round 48dp power knob, the action title + state
 *    line, a squash press, a spinner while busy. Idle takes the green; the live
 *    states calm down to the neutral surface with a green knob.
 *  - Standard palette throughout: neutral surfaces, one green, red for errors —
 *    no glass, no glow, no blue cast. Nothing crammed: 20dp gutters everywhere.
 */

private const val SPARK_POINTS = 24

@Composable
fun HomeTab(
    state: ConnectionState,
    onPrimary: () -> Unit,
    onConnect: () -> Unit,
    onOpenLocations: () -> Unit,
    onOpenEngines: () -> Unit,
) {
    val location by LocationState.current.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val shell by remember(context) { ShellPrefsStore.get(context) }.prefsFlow.collectAsStateWithLifecycle()
    val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    Column(
        Modifier
            .fillMaxSize()
            .padding(top = top + 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // The bento stack — everything scrolls above the connect bar.
        Column(
            Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState()),
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                HomeTopBar()
                StatusHeroCard(state, location, onOpenLocations, onOpenEngines)
                SpeedTilesRow(state)
                FactTilesRow(state)
                RecentPicks(onConnect)
                Spacer(Modifier.height(6.dp))
            }
        }
        // THE connect control — pinned at the feet, above the dock.
        val feet = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 14.dp)
        if (shell.connect == ConnectStyle.BUTTON) {
            ConnectBar(state = state, onPrimary = onPrimary, location = location, modifier = feet)
        } else {
            ConnectSlideBar(state = state, onPrimary = onPrimary, modifier = feet)
        }
    }
}

// ---------------------------------------------------------------- top bar

/** Brand row: the logo, the wordmark, and the skin toggle. */
@Composable
private fun HomeTopBar() {
    val context = LocalContext.current
    val sx = LocalSx.current
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            androidx.compose.ui.res.painterResource(R.drawable.brand_logo), null,
            Modifier.size(34.dp).clip(RoundedCornerShape(11.dp)).background(sx.accentDeep).padding(5.dp),
        )
        Spacer(Modifier.width(10.dp))
        Text("Mary VPN", style = MaterialTheme.typography.titleLarge.fxEmphasized())
        Spacer(Modifier.weight(1f))
        IconButton(onClick = { ShellPrefsStore.get(context).toggleTheme() }) {
            Icon(Icons.Outlined.Palette, "تغییر پوسته", tint = LocalSx.current.textDim)
        }
    }
}

// ---------------------------------------------------------------- hero status card

/**
 * The one prominent pane: the state word (green when protected), the tunnel line,
 * the selected location as a full row with the real flag asset, and the engine and
 * latency pills. The location row opens the locations tab; the engine pill, engines.
 */
@Composable
private fun StatusHeroCard(
    state: ConnectionState,
    location: CurrentLocation,
    onOpenLocations: () -> Unit,
    onOpenEngines: () -> Unit,
) {
    val sx = LocalSx.current
    // The ZedSecure stage pane: the deep palette tone as the hero block, with the leaf corner.
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(30.dp, 30.dp, 30.dp, 12.dp))
            .background(sx.accentDeep)
            .padding(horizontal = 20.dp, vertical = 18.dp),
    ) {
        val (head, sub) = statusCopy(state)
        val statusTint = when (state) {
            ConnectionState.CONNECTED -> sx.good
            ConnectionState.CONNECTING -> sx.accent
            ConnectionState.ERROR -> sx.bad
            else -> sx.onAccentDeep
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(statusTint),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                head,
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 24.sp, fontWeight = FontWeight.Bold),
                color = statusTint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
        }
        if (sub != null) {
            Spacer(Modifier.height(6.dp))
            Text(
                sub,
                style = MaterialTheme.typography.bodyMedium,
                color = sx.onAccentDeep.copy(alpha = 0.92f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.height(16.dp))
        LocationRow(state, location, onOpenLocations)
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            EnginePill(state, location, onOpenEngines)
            PingPillLive()
        }
    }
}

private fun statusCopy(state: ConnectionState): Pair<String, String?> = when (state) {
    ConnectionState.CONNECTED -> "محافظت فعال" to "تونل برقرار است؛ داده‌های شما رمزنگاری می‌شود"
    ConnectionState.CONNECTING -> "در حال برقراری" to "در حال آمدن از داخل تونل…"
    ConnectionState.DISCONNECTING -> "در حال قطع" to null
    ConnectionState.ERROR -> "اتصال برقرار نشد" to "دوباره لمس کنید یا موتور دیگری را امتحان کنید"
    else -> "محافظت خاموش" to "دکمه پایین را لمس کنید تا تونل بالا بیاید"
}

// ---------------------------------------------------------------- location row

private fun placeLabel(code: String, city: String?): String {
    val country = countryName(code)
    return if (!city.isNullOrBlank() && country.isNotEmpty()) "$country - $city" else country
}

/** The selected location as a full row — real flag asset, labels, chevron. */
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
            .clip(RoundedCornerShape(16.dp))
            .sxClick(onClick = onOpenLocations)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (smart) {
            Box(
                Modifier.size(44.dp).clip(CircleShape).background(sx.chipOnStage),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Outlined.Public, null, tint = sx.onAccentDeep, modifier = Modifier.size(21.dp))
            }
        } else {
            FlagBox(code, 26.dp)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = sx.onAccentDeep,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                subtitle,
                style = MaterialTheme.typography.labelMedium,
                color = sx.onAccentDeep.copy(alpha = 0.88f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Icon(
            Icons.AutoMirrored.Outlined.KeyboardArrowLeft, null,
            tint = sx.onAccentDeep.copy(alpha = 0.8f), modifier = Modifier.size(24.dp),
        )
    }
}

/** The engine as a green pill — one tap opens the engines tab. */
@Composable
private fun EnginePill(state: ConnectionState, location: CurrentLocation, onOpenEngines: () -> Unit) {
    val sx = LocalSx.current
    val context = LocalContext.current
    val auto by remember(context) { com.uacspoofer.mobile.simorgh.auto.AutoEngineStore.get(context) }.settings.collectAsStateWithLifecycle()
    val live = state == ConnectionState.CONNECTED || state == ConnectionState.CONNECTING
    val label = if (auto.enabled && !live) "موتور: خودکار" else "موتور: ${engineName(location.engine)}"
    Row(
        Modifier
            .clip(RoundedCornerShape(50))
            .background(sx.accent)
            .sxClick(onClick = onOpenEngines)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold),
            color = sx.onAccent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** The live measured tunnel latency — a dot and the number, on a hairline pill. */
@Composable
private fun PingPillLive() {
    val sx = LocalSx.current
    val metrics by ConnectionMetricsStore.metrics.collectAsStateWithLifecycle()
    val ms = metrics.latencyMs
    val color = sx.pingColor(ms)
    Row(
        Modifier
            .clip(RoundedCornerShape(50))
            .background(sx.chipOnStage)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(7.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(6.dp))
        val label = when {
            metrics.isMeasuringLatency -> "…"
            ms != null -> TrafficFormat.faDigits("$ms ms")
            else -> "پینگ —"
        }
        Text(
            label,
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold),
            color = sx.onAccentDeep,
            maxLines = 1,
        )
    }
}

// ---------------------------------------------------------------- speed tiles

/**
 * The two live speed tiles (the ZedSecure SpeedTile): the current rate at display
 * scale, the unit, and a 24-point sparkline of the session's history.
 */
@Composable
private fun SpeedTilesRow(state: ConnectionState) {
    val live = state == ConnectionState.CONNECTED
    var downHistory by remember { mutableStateOf(emptyList<Float>()) }
    var upHistory by remember { mutableStateOf(emptyList<Float>()) }
    LaunchedEffect(live) {
        if (!live) return@LaunchedEffect
        while (true) {
            delay(1_000L)
            val s = TrafficStatsStore.stats.value
            downHistory = (downHistory + s.downloadBytesPerSecond.toFloat()).takeLast(SPARK_POINTS)
            upHistory = (upHistory + s.uploadBytesPerSecond.toFloat()).takeLast(SPARK_POINTS)
        }
    }
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SpeedTile(
            label = "دانلود",
            icon = Icons.Outlined.Download,
            bps = if (live) TrafficStatsStore.stats.value.downloadBytesPerSecond else 0L,
            history = downHistory,
            live = live,
            modifier = Modifier.weight(1f),
        )
        SpeedTile(
            label = "بارگذاری",
            icon = Icons.Outlined.Upload,
            bps = if (live) TrafficStatsStore.stats.value.uploadBytesPerSecond else 0L,
            history = upHistory,
            live = live,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun SpeedTile(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    bps: Long,
    history: List<Float>,
    live: Boolean,
    modifier: Modifier = Modifier,
) {
    val sx = LocalSx.current
    val (v, u) = TrafficFormat.bytesFa(bps)
    Column(
        modifier
            .height(122.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(sx.glassFillHigh)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(icon, null, tint = sx.textDim, modifier = Modifier.size(16.dp))
            Text(
                label,
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp, fontWeight = FontWeight.SemiBold),
                color = sx.textDim,
                maxLines = 1,
            )
        }
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Text(
                v,
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 27.sp, fontWeight = FontWeight.Bold),
                color = if (live) sx.text else sx.textFaint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                "$u/ثانیه",
                style = MaterialTheme.typography.labelMedium,
                color = sx.textDim,
                maxLines = 1,
                modifier = Modifier.padding(bottom = 4.dp),
            )
        }
        Sparkline(history, sx.accent, Modifier.fillMaxWidth().height(22.dp))
    }
}

/** The ZedSecure sparkline: a soft fill under the rate's 24-point history. */
@Composable
private fun Sparkline(values: List<Float>, color: Color, modifier: Modifier = Modifier) {
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val path = remember { Path() }
    val fill = remember { Path() }
    Canvas(modifier) {
        if (values.size < 2) return@Canvas
        val max = values.max()
        val min = values.min()
        val span = (max - min).takeIf { it > 0f } ?: 1f
        val stepX = size.width / (values.size - 1)
        val pad = 3.dp.toPx()
        path.reset()
        fill.reset()
        values.forEachIndexed { i, v ->
            val x = i * stepX
            val y = if (max <= 0f) size.height - pad else size.height - pad - (v - min) / span * (size.height - pad * 2)
            if (i == 0) {
                path.moveTo(x, y)
                fill.moveTo(x, size.height)
                fill.lineTo(x, y)
            } else {
                path.lineTo(x, y)
                fill.lineTo(x, y)
            }
        }
        fill.lineTo(size.width, size.height)
        fill.close()
        scale(if (rtl) -1f else 1f, 1f, pivot = Offset(size.width / 2f, size.height / 2f)) {
            drawPath(fill, Brush.verticalGradient(listOf(color.copy(alpha = 0.16f), color.copy(alpha = 0f))))
            drawPath(path, color.copy(alpha = 0.6f), style = Stroke(2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}

// ---------------------------------------------------------------- fact tiles

/** The two fact tiles (the ZedSecure FactTile): session clock and today's traffic. */
@Composable
private fun FactTilesRow(state: ConnectionState) {
    val live = state == ConnectionState.CONNECTED
    val context = LocalContext.current
    val usage by remember(context) { DailyTrafficStore.get(context) }.usage.collectAsStateWithLifecycle()
    val today by androidx.compose.runtime.derivedStateOf {
        usage.firstOrNull { it.epochDay == DailyTrafficStore.today() }?.totalBytes ?: 0L
    }
    val (v, u) = TrafficFormat.bytesFa(today)
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        FactTile(
            label = if (live) "جلسه" else "آخرین جلسه",
            value = null,
            modifier = Modifier.weight(1f),
        ) {
            if (live) {
                SessionClock(27.sp)
            } else {
                Text("—", style = MaterialTheme.typography.titleMedium, color = LocalSx.current.textDim, maxLines = 1)
            }
        }
        FactTile(
            label = "مصرف امروز",
            value = "$v $u",
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun FactTile(label: String, value: String?, modifier: Modifier = Modifier, valueContent: @Composable () -> Unit = {}) {
    val sx = LocalSx.current
    Column(
        modifier
            .height(70.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(sx.glassFill)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.5.sp),
            color = sx.textDim,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (value != null) {
            Text(
                value,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        } else {
            valueContent()
        }
    }
}

/**
 * HH:MM:SS of the running session — the only per-second Text on the screen.
 */
@Composable
private fun SessionClock(size: androidx.compose.ui.unit.TextUnit) {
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
        style = MaterialTheme.typography.titleMedium.copy(fontSize = size, fontWeight = FontWeight.Bold),
        color = LocalSx.current.text,
        maxLines = 1,
    )
}

// ---------------------------------------------------------------- recent picks

/**
 * The recent picks (the ZedSecure PickRow): the latest places as full rows with
 * the real flag asset — one tap selects the place (engine + country + profile)
 * and connects through it.
 */
@Composable
private fun RecentPicks(onConnect: () -> Unit) {
    val context = LocalContext.current
    val sx = LocalSx.current
    val recents by remember(context) { RecentLocations.get(context) }.items.collectAsStateWithLifecycle()
    val gate = remember { com.uacspoofer.mobile.core.TapDebouncer() }
    val latestConnect by androidx.compose.runtime.rememberUpdatedState(onConnect)
    if (recents.isEmpty()) return
    Column(Modifier.fillMaxWidth()) {
        Text(
            "مکان‌های اخیر",
            style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.5.sp),
            color = sx.textDim,
            maxLines = 1,
            modifier = Modifier.padding(start = 4.dp, bottom = 2.dp),
        )
        Spacer(Modifier.height(6.dp))
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            val picks = recents.take(3)
            picks.forEachIndexed { i, r ->
                RecentRow(r, i, picks.size) {
                    if (gate.accept()) {
                        val exitCode = r.countryCode.takeIf { it.length == 2 } ?: r.selectedCode.takeIf { it.length == 2 }
                        val code = if (r.engine == EngineMode.UAC_DIRECT) null else exitCode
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

/** One recent row: the flag, the name, and the engine detail — taps connect through it. */
@Composable
private fun RecentRow(
    r: com.uacspoofer.mobile.simorgh.RecentLocation,
    index: Int,
    count: Int,
    onClick: () -> Unit,
) {
    val sx = LocalSx.current
    // The ZedSecure connected-column corners: the stack reads as one carved block.
    val shape = when {
        count <= 1 -> RoundedCornerShape(22.dp)
        index == 0 -> RoundedCornerShape(22.dp, 22.dp, 8.dp, 8.dp)
        index == count - 1 -> RoundedCornerShape(8.dp, 8.dp, 22.dp, 22.dp)
        else -> RoundedCornerShape(8.dp)
    }
    val exitCode = r.countryCode.takeIf { it.length == 2 } ?: r.selectedCode.takeIf { it.length == 2 }
    val code = if (r.engine == EngineMode.UAC_DIRECT) null else exitCode
    val title = when {
        code != null -> countryName(code).ifEmpty { code }
        r.profileName.isNotBlank() -> r.profileName
        r.engine == EngineMode.UAC_DIRECT -> "مستقیم"
        else -> engineDisplayName(r.engine)
    }
    val detail = when {
        code != null -> "موتور: ${engineDisplayName(r.engine)}"
        r.engine == EngineMode.UAC_DIRECT -> "بدون سرور"
        else -> r.profileName.takeIf { it.isNotBlank() } ?: ""
    }
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 58.dp)
            .clip(shape)
            .background(sx.glassFill)
            .sxClick(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (code != null) {
            FlagBox(code, 22.dp)
        } else {
            Box(
                Modifier.size(28.dp).clip(CircleShape).background(sx.surfaceHigh),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Outlined.Lan,
                    null,
                    tint = sx.textDim,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (detail.isNotEmpty()) {
                Spacer(Modifier.height(1.dp))
                Text(
                    detail,
                    style = MaterialTheme.typography.labelMedium,
                    color = sx.textDim,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Icon(
            Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
            null,
            tint = sx.textFaint,
            modifier = Modifier.size(20.dp),
        )
    }
}

// ---------------------------------------------------------------- THE connect bar

/**
 * The ZedSecure connect button, adapted to FX: a full-width 72dp block with a
 * round 48dp power knob, the action title, the state line, a squash press and a
 * spinner while busy. Idle takes the lime with a dark knob; connected calms to
 * the deep stage with a lime knob; error takes the standard error pair.
 */
@Composable
private fun ConnectBar(
    state: ConnectionState,
    onPrimary: () -> Unit,
    location: CurrentLocation,
    modifier: Modifier = Modifier,
) {
    val sx = LocalSx.current
    val scheme = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val connected = state == ConnectionState.CONNECTED
    val busy = state == ConnectionState.CONNECTING
    val locked = state == ConnectionState.DISCONNECTING
    val failed = state == ConnectionState.ERROR

    val bg by animateColorAsState(
        when {
            connected -> sx.accentDeep
            failed -> scheme.errorContainer
            else -> sx.accent
        },
        label = "connect-bg",
    )
    val fg by animateColorAsState(
        when {
            connected -> sx.onAccentDeep
            failed -> scheme.onErrorContainer
            else -> sx.onAccent
        },
        label = "connect-fg",
    )
    val knobBg by animateColorAsState(
        when {
            connected -> sx.accent
            else -> fg
        },
        label = "connect-knob",
    )
    val knobGlyph by animateColorAsState(
        when {
            connected -> sx.onAccent
            failed -> scheme.errorContainer
            else -> sx.accent
        },
        label = "connect-knob-glyph",
    )

    val title = when {
        connected -> "قطع اتصال"
        busy -> "در حال اتصال…"
        locked -> "در حال قطع…"
        failed -> "تلاش دوباره"
        else -> "اتصال"
    }
    val stateText = stateDescriptionText(state)

    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val squash by animateFloatAsState(
        if (pressed) 0.97f else 1f,
        spring(dampingRatio = 0.6f),
        label = "connect-squash",
    )

    Row(
        modifier
            .fillMaxWidth()
            .height(72.dp)
            .graphicsLayer {
                scaleX = squash
                scaleY = squash
            }
            .clip(RoundedCornerShape(26.dp))
            .background(bg)
            .semantics {
                role = Role.Button
                stateDescription = stateText
            }
            .clickable(
                interactionSource = source,
                indication = ripple(color = fg),
                enabled = !locked,
                role = Role.Button,
            ) {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onPrimary()
            }
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // The round power knob — green when the tunnel is live, dark on the green seat when idle.
        Box(
            Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(knobBg),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.Filled.PowerSettingsNew,
                null,
                tint = knobGlyph,
                modifier = Modifier.size(24.dp),
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp, fontWeight = FontWeight.Bold),
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            ConnectStateLine(state, location, fg)
        }
        if (busy) {
            CircularProgressIndicator(
                Modifier.size(22.dp),
                color = fg,
                strokeWidth = 2.5.dp,
            )
        }
    }
}

/** The second line of the connect bar: server, session clock, or connect progress. */
@Composable
private fun ConnectStateLine(state: ConnectionState, location: CurrentLocation, fg: Color) {
    val sx = LocalSx.current
    val text: String = when (state) {
        ConnectionState.CONNECTED -> ""
        ConnectionState.CONNECTING -> connectProgressText()
        ConnectionState.DISCONNECTING -> "کمی صبر کنید…"
        else -> connectIdleLine(location)
    }
    if (state == ConnectionState.CONNECTED) {
        SessionClock(19.sp)
        return
    }
    Text(
        text,
        style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.5.sp),
        color = fg.copy(alpha = 0.75f),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

private fun stateDescriptionText(state: ConnectionState): String = when (state) {
    ConnectionState.CONNECTED -> "متصل"
    ConnectionState.CONNECTING -> "در حال اتصال"
    ConnectionState.DISCONNECTING -> "در حال قطع"
    ConnectionState.ERROR -> "خطا"
    else -> "خاموش"
}

/** Idle sub-line: where the next connection will go. */
@Composable
private fun connectIdleLine(location: CurrentLocation): String {
    val code = location.stickyCode
    val smart = code.isEmpty()
    return when {
        smart -> "سریع‌ترین مکان · مکان هوشمند"
        else -> "مکان انتخاب‌شده · ${placeLabel(code, null)}"
    }
}

/** Live connect progress line: engine, walk index, percent, seconds. */
@Composable
private fun connectProgressText(): String {
    val location by LocationState.current.collectAsStateWithLifecycle()
    val auto by com.uacspoofer.mobile.simorgh.auto.AutoConnector.progress.collectAsStateWithLifecycle()
    val engine = auto.engine ?: location.engine
    val tor by com.uacspoofer.mobile.engine.tor.TorStatusStore.status.collectAsStateWithLifecycle()
    val pow by com.uacspoofer.mobile.engine.pow.PowStatusStore.status.collectAsStateWithLifecycle()
    val direct by com.uacspoofer.mobile.engine.direct.DirectStatusStore.status.collectAsStateWithLifecycle()
    val percent = when {
        engine.isTor -> tor.bootstrapPercent
        engine.isPow -> pow.progressPercent
        engine.isDirect -> direct.progressPercent
        else -> 0
    }
    return buildString {
        append(engineName(engine))
        if (auto.active && auto.total > 1) append(" · ${auto.index} از ${auto.total}")
        if (percent > 0) append(" · $percent٪")
    }
}

// ---------------------------------------------------------------- legacy helpers (pure logic, covered by unit tests)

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

/** Real engine name, with the PoW exit mode resolved. */
@Composable
internal fun engineName(engine: EngineMode): String {
    if (engine != EngineMode.UAC_POW) return engineDisplayName(engine)
    val context = LocalContext.current
    val pow by remember(context) { PowEngineStore.get(context) }.settings.collectAsStateWithLifecycle()
    return engineDisplayName(engine, pow.exitMode)
}
