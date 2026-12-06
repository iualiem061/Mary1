@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.uacspoofer.mobile.ui.shell


import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.GppGood
import androidx.compose.material.icons.outlined.GppMaybe
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material.icons.outlined.Upload
import androidx.compose.material.icons.outlined.Waves
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.uacspoofer.mobile.core.ConnectionState
import com.uacspoofer.mobile.core.ConnectionStateStore
import com.uacspoofer.mobile.engine.EngineMode
import com.uacspoofer.mobile.simorgh.LocationState
import com.uacspoofer.mobile.simorgh.countryName
import com.uacspoofer.mobile.simorgh.speed.SpeedHistoryStore
import com.uacspoofer.mobile.simorgh.speed.SpeedPhase
import com.uacspoofer.mobile.simorgh.speed.SpeedProvider
import com.uacspoofer.mobile.simorgh.speed.SpeedResult
import com.uacspoofer.mobile.simorgh.speed.SpeedTestRunner
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.log10
import kotlin.math.max

private val TICKS = listOf(0, 1, 5, 10, 50, 100, 250, 500, 1000)
private val UP_TINT = Color(0xFF64D2FF)

/** Log scale 0..1000 Mbps -> 0..1, with 0 pinned to the start. */
private fun gaugeFraction(mbps: Double): Float {
    if (mbps <= 0.0) return 0f
    val v = log10(1.0 + mbps.coerceAtMost(1000.0)) / log10(1001.0)
    return v.toFloat().coerceIn(0f, 1f)
}

/**
 * FX Material «تست سرعت»: the M3 instrument page — provider segmented buttons, the
 * semicircle gauge as the hero inside a tonal container with an M3 run button, the
 * metric read-outs in tonal cells, and the history chart and rows in Material type.
 */
@Composable
fun SpeedTab() {
    val context = LocalContext.current
    val scheme = MaterialTheme.colorScheme
    val sx = LocalSx.current
    val live by SpeedTestRunner.live.collectAsStateWithLifecycle()
    val history by remember(context) { SpeedHistoryStore.get(context) }.results.collectAsStateWithLifecycle()
    val connection by ConnectionStateStore.state.collectAsStateWithLifecycle()
    val location by LocationState.current.collectAsStateWithLifecycle()
    var provider by rememberSaveable { mutableStateOf(SpeedProvider.OOKLA) }
    val running = live.phase in setOf(SpeedPhase.FINDING, SpeedPhase.PING, SpeedPhase.DOWNLOAD, SpeedPhase.UPLOAD)
    val tunnel = connection == ConnectionState.CONNECTED
    val last = history.firstOrNull { it.provider == provider }

    val topInset = WindowInsets.statusBars
        .asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars
        .asPaddingValues().calculateBottomPadding()

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            start = 16.dp, end = 16.dp, top = topInset + 8.dp, bottom = bottomInset + 24.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        item(key = "title") { ScreenTitle("تست سرعت", subtitle = "اندازه‌گیری واقعی مسیر فعلی") }
        item(key = "tabs") {
            SSegmented(SpeedProvider.entries, provider, { it.titleFa }) { p ->
                if (!running) { provider = p; SpeedTestRunner.reset(p) }
            }
        }
        item(key = "server") {
            val server = live.server?.takeIf { live.provider == provider }
            Surface(shape = RoundedCornerShape(16.dp), color = Color.Transparent, modifier = Modifier.fillMaxWidth().sxCard(sx)) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconBox(Icons.Outlined.Speed, size = 36.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            server?.let { (if (provider == SpeedProvider.OOKLA) "Ookla · " else "") + it.label } ?: if (provider == SpeedProvider.OOKLA) "Ookla Speedtest" else "شاتل · speed-interior.shatel.ir",
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                        )
                        Text(
                            if (provider == SpeedProvider.OOKLA) "انتخاب خودکار نزدیک‌ترین سرور با پینگ واقعی" else "سرور سرعت‌سنج داخلی شاتل (LibreSpeed)",
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant,
                            maxLines = 2,
                        )
                    }
                    server?.latencyMs?.let { PingPill(it) }
                }
            }
        }
        item(key = "gauge") {
            Gauge(
                value = if (running) live.liveMbps else (if (live.phase == SpeedPhase.DONE && live.provider == provider) live.downMbps ?: 0.0 else 0.0),
                phase = if (live.provider == provider) live.phase else SpeedPhase.IDLE,
                onStart = {
                    if (running) SpeedTestRunner.cancel() else SpeedTestRunner.start(context, provider) { SpeedHistoryStore.get(context).add(it) }
                },
            )
        }
        item(key = "route") {
            Column(Modifier.fillMaxWidth().padding(horizontal = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(if (tunnel) Icons.Outlined.GppGood else Icons.Outlined.GppMaybe, null, tint = if (tunnel) scheme.primary else sx.warn, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        if (tunnel) "متصل از طریق ${location.engine.fa}؛ سرعت از داخل تونل اندازه‌گیری می‌شود" else "بدون تونل؛ سرعت اینترنت مستقیم شما اندازه‌گیری می‌شود",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                        maxLines = 2,
                    )
                }
                if (live.phase == SpeedPhase.FAILED && live.provider == provider) {
                    Spacer(Modifier.height(6.dp))
                    Text(live.error, style = MaterialTheme.typography.bodySmall, color = scheme.error, maxLines = 3, textAlign = TextAlign.Center)
                }
            }
        }
        item(key = "result-head") {
            Row(Modifier.fillMaxWidth().padding(top = 8.dp, start = 4.dp, end = 4.dp)) {
                Text("آخرین نتیجه", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                last?.let { Text(timeLabel(it.atMs), style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant) }
            }
        }
        item(key = "result-grid") {
            val showLive = live.provider == provider && live.phase != SpeedPhase.IDLE
            val down = if (showLive) live.downMbps else last?.downMbps
            val up = if (showLive) live.upMbps else last?.upMbps
            val ping = if (showLive) live.pingMs else last?.pingMs
            val jitter = if (showLive) live.jitterMs else last?.jitterMs
            Surface(shape = RoundedCornerShape(16.dp), color = Color.Transparent, modifier = Modifier.fillMaxWidth().sxCard(sx)) {
                Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        Metric(Icons.Outlined.Download, "دانلود", mbps(down), "Mbps", Modifier.weight(1f), scheme.primary)
                        Box(Modifier.width(1.dp).height(74.dp).background(scheme.outlineVariant))
                        Metric(Icons.Outlined.Upload, "آپلود", mbps(up), "Mbps", Modifier.weight(1f), UP_TINT)
                    }
                    DividerLine()
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        Metric(Icons.Outlined.SwapVert, "پینگ", ping?.let { String.format(Locale.US, "%.0f", it) } ?: "—", "ms", Modifier.weight(1f), scheme.onSurfaceVariant)
                        Box(Modifier.width(1.dp).height(74.dp).background(scheme.outlineVariant))
                        Metric(Icons.Outlined.Waves, "جیتر", jitter?.let { String.format(Locale.US, "%.0f", it) } ?: "—", "ms", Modifier.weight(1f), scheme.onSurfaceVariant)
                    }
                    DividerLine()
                    val serverLabel = if (showLive) live.server?.label else last?.server
                    InfoRow("سرور", serverLabel ?: "—")
                    DividerLine()
                    val routeTunnel = if (showLive) live.viaTunnel else last?.viaTunnel == true
                    val routeEngine = if (showLive) live.engine?.fa else EngineMode.entries.firstOrNull { it.id == last?.engineId }?.fa
                    InfoRow(
                        "مسیر",
                        if (routeTunnel) "ایران ← تونل ${routeEngine ?: ""} ← ${countryName(location.connectedCode).ifEmpty { "خارج" }}" else "مستقیم (بدون تونل)",
                    )
                }
            }
        }
        if (history.isNotEmpty()) {
            item(key = "hist-head") {
                Row(Modifier.fillMaxWidth().padding(top = 8.dp, start = 4.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("نتایج قبلی", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    Box(Modifier.size(8.dp).background(scheme.primary, androidx.compose.foundation.shape.CircleShape)); Spacer(Modifier.width(4.dp))
                    Text("دانلود", style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant); Spacer(Modifier.width(10.dp))
                    Box(Modifier.size(8.dp).background(UP_TINT, androidx.compose.foundation.shape.CircleShape)); Spacer(Modifier.width(4.dp))
                    Text("آپلود", style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
                }
            }
            item(key = "chart") { HistoryChart(history.take(12).reversed()) }
            item(key = "hist-list") {
                Column(Modifier.fillMaxWidth()) {
                    history.take(10).forEachIndexed { i, r ->
                        if (i > 0) DividerLine()
                        HistoryRow(r)
                    }
                }
            }
            item(key = "clear") {
                Surface(
                    onClick = { SpeedHistoryStore.get(context).clear() },
                    color = Color.Transparent,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                ) {
                    Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        Text("پاک کردن نتایج", style = MaterialTheme.typography.titleMedium, color = scheme.error)
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.Outlined.DeleteOutline, null, tint = scheme.error)
                    }
                }
            }
        }
    }
}

private fun timeLabel(ms: Long): String {
    val day = relativeDayFa(ms)
    return "$day " + SimpleDateFormat("HH:mm", Locale.US).format(Date(ms))
}

/**
 * The M3 gauge hero: a tonal container holding the semicircle instrument — track, value
 * arc, ticks and needle dot — the hero value in display type, and the run button as a
 * Material button below.
 */
@Composable
private fun Gauge(value: Double, phase: SpeedPhase, onStart: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val sx = LocalSx.current
    val target = gaugeFraction(value)
    val frac by androidx.compose.animation.core.animateFloatAsState(target, if (sx.anim == AnimLevel.OFF) snap() else spring(dampingRatio = 1f, stiffness = 240f), label = "gauge")
    val running = phase in setOf(SpeedPhase.FINDING, SpeedPhase.PING, SpeedPhase.DOWNLOAD, SpeedPhase.UPLOAD)
    val color = if (phase == SpeedPhase.UPLOAD) UP_TINT else scheme.primary
    Surface(shape = RoundedCornerShape(24.dp), color = Color.Transparent, modifier = Modifier.fillMaxWidth().sxCard(sx, shape = RoundedCornerShape(24.dp))) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            BoxWithConstraints(Modifier.fillMaxWidth().height(220.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    val stroke = 10.dp.toPx()
                    val r = minOf(size.width / 2.2f, size.height * 0.62f)
                    val c = Offset(size.width / 2, size.height * 0.66f)
                    val tl = Offset(c.x - r, c.y - r)
                    val arcSize = Size(r * 2, r * 2)
                    drawArc(scheme.outlineVariant, 180f, 180f, false, tl, arcSize, style = Stroke(1.5.dp.toPx(), cap = StrokeCap.Round))
                    if (frac > 0f) {
                        drawArc(
                            androidx.compose.ui.graphics.Brush.sweepGradient(listOf(color.copy(alpha = 0.65f), color), center = c),
                            180f, 180f * frac, false, tl, arcSize, style = Stroke(stroke, cap = StrokeCap.Round),
                        )
                    }
                    val a = Math.toRadians((180.0 + 180.0 * frac))
                    drawCircle(color, stroke * 0.28f, Offset(c.x + (r * kotlin.math.cos(a)).toFloat(), c.y + (r * kotlin.math.sin(a)).toFloat()))
                    for (i in 0..60) {
                        val f = i / 60f
                        val ang = Math.toRadians(180.0 + 180.0 * f)
                        val r1 = r + 8.dp.toPx()
                        val r2 = r1 + if (i % 5 == 0) 7.dp.toPx() else 4.dp.toPx()
                        drawLine(
                            scheme.outline.copy(alpha = if (i % 5 == 0) 0.6f else 0.28f),
                            Offset(c.x + (r1 * kotlin.math.cos(ang)).toFloat(), c.y + (r1 * kotlin.math.sin(ang)).toFloat()),
                            Offset(c.x + (r2 * kotlin.math.cos(ang)).toFloat(), c.y + (r2 * kotlin.math.sin(ang)).toFloat()),
                            strokeWidth = 1.2f,
                        )
                    }
                }
                // Tick labels
                val w = maxWidth
                TICKS.forEach { t ->
                    val f = gaugeFraction(t.toDouble())
                    val ang = Math.toRadians(180.0 + 180.0 * f)
                    val rr = (minOf(w.value / 2.2f, 220f * 0.62f) - 56f)
                    val x = (rr * kotlin.math.cos(ang)).toFloat()
                    val y = (220f * 0.66f - 110f) + (rr * kotlin.math.sin(ang)).toFloat()
                    Box(Modifier.align(Alignment.Center).offsetDp(x, y)) {
                        Text("$t", style = MaterialTheme.typography.labelSmall, color = scheme.outline)
                    }
                }
            }
            Text(mbps(value), style = MaterialTheme.typography.displaySmall.fxEmphasized(), color = color)
            Spacer(Modifier.height(4.dp))
            Text(
                when (phase) {
                    SpeedPhase.FINDING -> "یافتن سرور"
                    SpeedPhase.PING -> "پینگ"
                    SpeedPhase.DOWNLOAD -> "دانلود Mbps"
                    SpeedPhase.UPLOAD -> "آپلود Mbps"
                    else -> "Mbps"
                },
                style = MaterialTheme.typography.labelMedium,
                color = scheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(18.dp))
            androidx.compose.material3.Button(
                onClick = onStart,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp),
            ) {
                Text(
                    if (running) "توقف" else if (phase == SpeedPhase.DONE) "دوباره" else "شروع",
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }
}

private fun Modifier.offsetDp(x: Float, y: Float): Modifier = this.absoluteOffset(x.dp, y.dp)

@Composable
private fun Metric(icon: ImageVector, label: String, value: String, unit: String, modifier: Modifier, tint: Color) {
    val scheme = MaterialTheme.colorScheme
    Column(modifier.padding(vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = scheme.onSurfaceVariant)
            Spacer(Modifier.width(6.dp))
            Icon(icon, null, tint = tint, modifier = Modifier.size(15.dp))
        }
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(value, style = MaterialTheme.typography.headlineSmall.fxEmphasized())
            Spacer(Modifier.width(5.dp))
            Text(unit, style = MaterialTheme.typography.labelMedium, color = scheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    val scheme = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant, modifier = Modifier.width(56.dp))
        Text(value, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f), maxLines = 2)
    }
}

@Composable
private fun HistoryChart(points: List<SpeedResult>) {
    val scheme = MaterialTheme.colorScheme
    Box(Modifier.fillMaxWidth().height(150.dp).padding(4.dp)) {
        Canvas(Modifier.fillMaxSize()) {
            if (points.isEmpty()) return@Canvas
            val maxV = max(points.maxOf { max(it.downMbps, it.upMbps) }, 1.0)
            val n = points.size
            fun x(i: Int) = if (n == 1) size.width / 2 else size.width - i * size.width / (n - 1) // RTL: newest on the left
            fun y(v: Double) = (size.height - (v / maxV * size.height * 0.9)).toFloat()
            for (g in 1..3) drawLine(scheme.outlineVariant.copy(alpha = 0.5f), Offset(0f, size.height * g / 4f), Offset(size.width, size.height * g / 4f), 1f)
            for ((series, color) in listOf(points.map { it.downMbps } to scheme.primary, points.map { it.upMbps } to UP_TINT)) {
                val path = Path()
                series.forEachIndexed { i, v -> if (i == 0) path.moveTo(x(i), y(v)) else path.lineTo(x(i), y(v)) }
                drawPath(path, color, style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round))
                drawCircle(color, 4.dp.toPx(), Offset(x(n - 1), y(series.last())))
            }
        }
    }
}

@Composable
private fun HistoryRow(r: SpeedResult) {
    val scheme = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        IconBox(Icons.Outlined.Speed, size = 36.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                (if (r.provider == SpeedProvider.OOKLA) "Ookla · " else "") + r.server,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
            )
            val route = if (r.viaTunnel) EngineMode.entries.firstOrNull { it.id == r.engineId }?.fa ?: "تونل" else "بدون تونل"
            Text("${timeLabel(r.atMs)} · $route", style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text("↓ ${mbps(r.downMbps)}", style = MaterialTheme.typography.titleMedium, color = scheme.primary)
            Text("↑ ${mbps(r.upMbps)} Mbps", style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
        }
    }
}
