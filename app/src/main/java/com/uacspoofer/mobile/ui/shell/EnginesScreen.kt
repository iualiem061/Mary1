@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.uacspoofer.mobile.ui.shell


import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Autorenew
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.uacspoofer.mobile.core.ConnectionState
import com.uacspoofer.mobile.engine.EngineMode
import com.uacspoofer.mobile.engine.EngineModeStore
import com.uacspoofer.mobile.engine.pow.PowEngineStore
import com.uacspoofer.mobile.simorgh.EngineChoice
import com.uacspoofer.mobile.simorgh.LocationState
import com.uacspoofer.mobile.simorgh.auto.AutoEngineStore

private fun EngineChoice.icon(): androidx.compose.ui.graphics.vector.ImageVector = when (this) {
    EngineChoice.AUTO -> SubEngines.AUTO_ICON
    EngineChoice.WARP -> SubEngines.NUR.icon
    EngineChoice.PSIPHON -> SubEngines.ABR.icon
    EngineChoice.PSIPHON_WARP -> Icons.Outlined.Layers
    else -> mode?.icon ?: SubEngines.AUTO_ICON
}

/**
 * FX Material «موتورها»: the engine picker as the M3 radio group. The Auto
 * recommendation sits in its own tonal container; every manual engine is a radio row
 * with a tonal icon container, a settings icon button, and a live badge.
 */
@Composable
internal fun EnginesScreen(onBack: () -> Unit, onOpen: (Route) -> Unit) {
    val context = LocalContext.current
    val scheme = MaterialTheme.colorScheme
    val store = remember(context) { AutoEngineStore.get(context) }
    val auto by store.settings.collectAsStateWithLifecycle()
    val mode by remember(context) { EngineModeStore.get(context) }.mode.collectAsStateWithLifecycle()
    val pow by remember(context) { PowEngineStore.get(context) }.settings.collectAsStateWithLifecycle()
    val location by LocationState.current.collectAsStateWithLifecycle()
    val selected = EngineChoice.current(auto.enabled, mode, pow.exitMode)
    val connected = location.connection == ConnectionState.CONNECTED
    var toast by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(toast) { if (toast != null) { kotlinx.coroutines.delay(2_400L); toast = null } }

    fun pick(choice: EngineChoice) {
        if (!EngineChoice.apply(context, choice)) toast = "برای تغییر موتور، اول اتصال را قطع کنید"
    }

    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                start = 16.dp, end = 16.dp, top = topInset + 8.dp, bottom = bottomInset + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            item(key = "head", contentType = "head") {
                ScreenTitle("موتورها", subtitle = "راه عبور از فیلتر؛ اگر مطمئن نیستید Auto را نگه دارید")
            }
            item(key = "auto", contentType = "auto") {
                AutoLine(
                    selected = selected == EngineChoice.AUTO,
                    chain = auto.order.filter { it in auto.included }.joinToString("  →  ") { it.fa },
                    running = connected && auto.enabled,
                    onPick = { pick(EngineChoice.AUTO) },
                    onSettings = { onOpen(Route.AUTO_SETTINGS) },
                )
            }
            item(key = "list-h", contentType = "header") { SectionTitle("انتخاب دستی") }
            item(key = "list", contentType = "list") {
                Column(Modifier.fillMaxWidth()) {
                    val manual = EngineChoice.entries.filter { it != EngineChoice.AUTO }
                    manual.forEachIndexed { i, choice ->
                        if (i > 0) DividerLine()
                        val running = connected && !auto.enabled && choice.mode != null && location.engine == choice.mode &&
                            (choice.powExit == null || choice.powExit == pow.exitMode)
                        ChoiceRow(
                            choice = choice,
                            selected = choice == selected,
                            running = running,
                            onSettings = { onOpen(settingsRouteFor(choice.mode)) },
                        ) { pick(choice) }
                    }
                }
            }
            item(key = "tools-h", contentType = "header") { SectionTitle("هوشمندی و ابزارها") }
            item(key = "tools", contentType = "tools") {
                Column(Modifier.fillMaxWidth()) {
                    SRow(Icons.Outlined.AutoAwesome, "Flux", "کشور و نسخه‌ی IP را بگویید؛ Flux بهترین کانفیگ را برای هر شبکه انتخاب می‌کند", titleLtr = true) { onOpen(Route.FLUX) }
                    RowDivider()
                    SRow(Icons.Outlined.CleaningServices, "اسکنر آی‌پی تمیز", "آی‌پی‌های سالم کلودفلر روی همین شبکه، برای کانفیگ‌های CDN") { onOpen(Route.CLEAN_IP) }
                    RowDivider()
                    SRow(Icons.Outlined.SportsEsports, "DNS بازی", "سریع‌ترین DNS؛ فقط DNS از Mary VPN می‌گذرد و پینگ بازی پایین می‌ماند") { onOpen(Route.GAME_DNS) }
                }
            }
        }
        AnimatedVisibility(toast != null, modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = bottomInset + 12.dp)) {
            Surface(shape = RoundedCornerShape(12.dp), color = scheme.inverseSurface, contentColor = scheme.inverseOnSurface, shadowElevation = 6.dp) {
                Box(Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                    Text(toast.orEmpty(), style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
private fun AutoLine(selected: Boolean, chain: String, running: Boolean, onPick: () -> Unit, onSettings: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val sx = LocalSx.current
    Column(Modifier.fillMaxWidth()) {
        Surface(
            onClick = onPick,
            shape = RoundedCornerShape(16.dp),
            color = if (selected) scheme.secondaryContainer else Color.Transparent,
            contentColor = if (selected) scheme.onSecondaryContainer else scheme.onSurface,
            modifier = Modifier.sxCard(sx, highlight = selected),
        ) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = selected, onClick = onPick)
                Spacer(Modifier.width(6.dp))
                IconBox(SubEngines.AUTO_ICON, size = 38.dp)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Auto", style = MaterialTheme.typography.titleMedium.fxEmphasized())
                        Spacer(Modifier.width(8.dp))
                        STag("پیشنهادی")
                        if (running) { Spacer(Modifier.width(6.dp)); STag("متصل", sx.good) }
                    }
                    Text(
                        "موتورها را به ترتیب امتحان می‌کند و بهترین را برای هر شبکه به خاطر می‌سپارد",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                        maxLines = 2,
                    )
                }
            }
        }
        Surface(
            onClick = onSettings,
            shape = RoundedCornerShape(16.dp),
            color = Color.Transparent,
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp).sxCard(sx),
        ) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Tune, null, tint = scheme.primary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("ترتیب و گزینه‌های Auto", style = MaterialTheme.typography.titleMedium, color = scheme.primary)
                    Text(
                        chain.ifEmpty { "هیچ موتوری در Auto نیست" },
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                        maxLines = 2,
                    )
                }
                Icon(Icons.AutoMirrored.Outlined.KeyboardArrowLeft, null, tint = scheme.outline)
            }
        }
    }
}

@Composable
private fun ChoiceRow(
    choice: EngineChoice,
    selected: Boolean,
    running: Boolean,
    onSettings: () -> Unit,
    onClick: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val sx = LocalSx.current
    Row(
        Modifier.fillMaxWidth().sxClick(onClick).padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Spacer(Modifier.width(6.dp))
        IconBox(choice.icon(), size = 38.dp)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(choice.title, style = MaterialTheme.typography.titleMedium.fxEmphasized())
                if (running) { Spacer(Modifier.width(8.dp)); STag("متصل", sx.good) }
            }
            Text(choice.subtitleFa, style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant, maxLines = 2)
        }
        IconButton(onClick = onSettings) {
            Icon(Icons.Outlined.Settings, "تنظیمات ${choice.title}", tint = scheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
        }
    }
}

/** «ترتیب و گزینه‌های Auto»: which engines Auto may try, in what order, and its two options. */
@Composable
internal fun AutoSettingsPage(onBack: () -> Unit) {
    val context = LocalContext.current
    val store = remember(context) { AutoEngineStore.get(context) }
    val auto by store.settings.collectAsStateWithLifecycle()
    SubPage("تنظیمات Auto", onBack, subtitle = "ترتیب امتحان موتورها و رفتار هنگام قطعی") {
        item(key = "on") {
            SGroup {
                SToggleRow(SubEngines.AUTO_ICON, "Auto روشن باشد", "با هر اتصال، بهترین موتور به‌صورت خودکار انتخاب می‌شود", auto.enabled) { on ->
                    if (on) EngineChoice.apply(context, EngineChoice.AUTO) else store.update { it.copy(enabled = false) }
                }
            }
        }
        item(key = "order") {
            SGroup("ترتیب امتحان", footer = "موتورهای خاموش در Auto امتحان نمی‌شوند. با فلش‌ها ترتیب را عوض کنید.") {
                auto.order.forEachIndexed { index, m ->
                    if (index > 0) RowDivider(16.dp)
                    ChainRow(
                        mode = m,
                        index = index,
                        last = index == auto.order.lastIndex,
                        included = m in auto.included,
                        onInclude = { on -> store.update { s -> s.copy(included = if (on) s.included + m else s.included - m) } },
                        onMove = { delta ->
                            store.update { s ->
                                val list = s.order.toMutableList()
                                val i = list.indexOf(m)
                                val j = (i + delta).coerceIn(0, list.lastIndex)
                                if (i != j) { list.removeAt(i); list.add(j, m) }
                                s.copy(order = list)
                            }
                        },
                    )
                }
            }
        }
        item(key = "opts") {
            SGroup("گزینه‌ها") {
                SToggleRow(Icons.Outlined.Wifi, "حافظه‌ی موتور برای هر شبکه", "موتوری که روی هر وای‌فای یا شبکه‌ی موبایل وصل شده، اول امتحان می‌شود", auto.networkMemory) { on -> store.update { it.copy(networkMemory = on) } }
                RowDivider()
                SToggleRow(Icons.Outlined.Autorenew, "اتصال مجدد خودکار", "اگر تست واقعی تونل چند بار پشت‌سرهم شکست بخورد، دوباره وصل می‌شود", auto.autoReconnect) { on -> store.update { it.copy(autoReconnect = on) } }
            }
        }
    }
}

@Composable
private fun ChainRow(mode: EngineMode, index: Int, last: Boolean, included: Boolean, onInclude: (Boolean) -> Unit, onMove: (Int) -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            IconButton(onClick = { if (index > 0) onMove(-1) }, modifier = Modifier.size(30.dp)) {
                Icon(Icons.Outlined.KeyboardArrowUp, "بالا", tint = if (index == 0) scheme.outline.copy(alpha = 0.3f) else scheme.onSurfaceVariant)
            }
            IconButton(onClick = { if (!last) onMove(1) }, modifier = Modifier.size(30.dp)) {
                Icon(Icons.Outlined.KeyboardArrowDown, "پایین", tint = if (last) scheme.outline.copy(alpha = 0.3f) else scheme.onSurfaceVariant)
            }
        }
        Spacer(Modifier.width(8.dp))
        Surface(shape = androidx.compose.foundation.shape.CircleShape, color = if (included) scheme.secondaryContainer else scheme.surfaceContainerHigh, modifier = Modifier.size(26.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    "${index + 1}",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (included) scheme.onSecondaryContainer else scheme.outline,
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Icon(mode.icon, null, tint = if (included) scheme.onSurface else scheme.outline, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(mode.fa, style = MaterialTheme.typography.titleMedium, color = if (included) scheme.onSurface else scheme.outline, modifier = Modifier.weight(1f))
        SToggle(included, onInclude)
    }
}
