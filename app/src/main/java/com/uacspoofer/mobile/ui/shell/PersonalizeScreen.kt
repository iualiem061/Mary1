@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.uacspoofer.mobile.ui.shell


import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Colorize
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * FX Vista personalization: the look of the instrument deck — skin, accent, type scale,
 * density and the motion budget. (The old card/hero toggles are gone with the cards.)
 */
@Composable
fun PersonalizeScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val sx = LocalSx.current
    val store = remember(context) { ShellPrefsStore.get(context) }
    val p by store.prefsFlow.collectAsStateWithLifecycle()
    var customOpen by remember { mutableStateOf(false) }

    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            start = 16.dp, end = 16.dp, top = topInset + 8.dp, bottom = bottomInset + 24.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        item(key = "head") {
            Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundIconButtonFlat(Icons.AutoMirrored.Outlined.ArrowBack, onBack, description = "بازگشت")
                Spacer(Modifier.width(12.dp))
                androidx.compose.material3.Text(
                    "شخصی‌سازی",
                    style = androidx.compose.material3.MaterialTheme.typography.headlineSmall.fxEmphasized(),
                    modifier = Modifier.weight(1f),
                )
                SChip("بازنشانی", icon = Icons.Outlined.Restore, selected = true) { store.reset() }
            }
        }
        item(key = "skin-t") { SectionTitle("پوسته") }
        item(key = "skin") {
            Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Skin.entries.forEach { s ->
                    Column(Modifier.weight(1f).sxClick { store.update { it.copy(skin = s) } }, horizontalAlignment = Alignment.CenterHorizontally) {
                        SkinSwatch(s, s == p.skin)
                        Spacer(Modifier.height(6.dp))
                        SText(s.fa, size = 11.5.sp, color = if (s == p.skin) sx.accent else sx.textDim, weight = if (s == p.skin) FontWeight.SemiBold else FontWeight.Normal)
                    }
                }
            }
        }
        item(key = "accent-t") {
            SectionTitle("رنگ اصلی") { SText(ACCENT_NAMES[ShellPrefs.ACCENTS.indexOf(p.accent)] ?: "سفارشی", size = 12.sp, color = sx.textDim) }
        }
        item(key = "accent") {
            Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                ShellPrefs.ACCENTS.forEach { a ->
                    val on = a == p.accent
                    Box(
                        Modifier.size(32.dp).clip(CircleShape).background(Color(a))
                            .then(if (on) Modifier.border(3.dp, Color.White.copy(alpha = 0.85f), CircleShape) else Modifier)
                            .sxClick { store.update { it.copy(accent = a) } },
                        contentAlignment = Alignment.Center,
                    ) { if (on) Icon(Icons.Outlined.Check, null, tint = Color.White, modifier = Modifier.size(18.dp)) }
                }
                Box(
                    Modifier.size(32.dp).clip(CircleShape)
                        .background(Brush.sweepGradient(listOf(Color.Red, Color.Yellow, Color.Green, Color.Cyan, Color.Blue, Color.Magenta, Color.Red)))
                        .sxClick { customOpen = true },
                    contentAlignment = Alignment.Center,
                ) { Icon(Icons.Outlined.Colorize, "رنگ دلخواه", tint = Color.White, modifier = Modifier.size(16.dp)) }
            }
        }
        item(key = "type-t") { SectionTitle("اندازه‌ی متن و تراکم") }
        item(key = "type") {
            Column(Modifier.fillMaxWidth().padding(horizontal = 4.dp)) {
                Row(Modifier.fillMaxWidth()) {
                    listOf("کوچک", "عادی", "بزرگ", "خیلی بزرگ").forEachIndexed { i, label ->
                        val on = p.textStep == i
                        Column(
                            Modifier.weight(1f).sxClick { store.update { it.copy(textStep = i) } }.padding(vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            SText("آ", size = (14 + i * 3).sp, color = if (on) sx.accent else sx.textDim, weight = FontWeight.SemiBold)
                            SText(label, size = 11.sp, color = if (on) sx.accent else sx.textDim)
                        }
                    }
                }
                DividerLine()
                Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        SText("حالت فشرده", size = 15.sp, weight = FontWeight.Medium)
                        SText("فاصله‌های کمتر برای صفحه‌های کوچک", size = 12.sp, color = sx.textDim)
                    }
                    SToggle(p.compact, { v -> store.update { it.copy(compact = v) } })
                }
            }
        }
        item(key = "anim-t") { SectionTitle("انیمیشن‌ها") }
        item(key = "anim") {
            Column(Modifier.fillMaxWidth().padding(horizontal = 4.dp)) {
                SSegmented(AnimLevel.entries.toList(), p.anim, { it.fa }) { a -> store.update { it.copy(anim = a) } }
                Spacer(Modifier.height(10.dp))
                SText(
                    "در گوشی‌های ضعیف‌تر «کم» یا «خاموش» برنامه را روان‌تر می‌کند و باتری کمتری مصرف می‌شود. در حالت‌های کم‌مصرف باتری، انیمیشن‌ها خودکار کم یا خاموش می‌شوند.",
                    size = 12.sp, color = sx.textDim, maxLines = 4,
                    modifier = Modifier.padding(vertical = 6.dp),
                )
            }
        }
    }
    if (customOpen) CustomColorDialog(Color(p.accent), onDismiss = { customOpen = false }) { c ->
        store.update { it.copy(accent = c.toArgb().toLong() and 0xFFFFFFFFL) }
        customOpen = false
    }
}

private val ACCENT_NAMES: Map<Int, String> = mapOf(0 to "سبز", 1 to "فیروزه‌ای", 2 to "بنفش", 3 to "صورتی", 4 to "نارنجی", 5 to "زرد", 6 to "آسمانی", 7 to "خاکستری")

@Composable
private fun SkinSwatch(skin: Skin, selected: Boolean) {
    val sx = LocalSx.current
    val (bg, fg) = when (skin) {
        Skin.SYSTEM -> Color(0xFF2A3346) to Color(0xFFE9EEF5)
        Skin.LIGHT -> Color(0xFFF1F4F8) to Color(0xFFC9D3E0)
        Skin.DARK -> Color(0xFF0E1626) to Color(0xFF22304F)
        Skin.AMOLED -> Color.Black to Color(0xFF2A2A2A)
        Skin.MONO -> Color.White to Color(0xFF444444)
    }
    Box(
        Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(14.dp)).background(bg)
            .then(if (selected) Modifier.border(2.dp, sx.accent, RoundedCornerShape(14.dp)) else Modifier.border(1.dp, sx.hairline, RoundedCornerShape(14.dp)))
            .padding(10.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.align(Alignment.Center)) {
            Box(Modifier.fillMaxWidth(0.55f).height(6.dp).clip(RoundedCornerShape(3.dp)).background(if (skin == Skin.MONO) Color.Black else sx.accent))
            Box(Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)).background(fg))
            Box(Modifier.fillMaxWidth(0.8f).height(6.dp).clip(RoundedCornerShape(3.dp)).background(fg))
        }
    }
}

@Composable
private fun CustomColorDialog(initial: Color, onDismiss: () -> Unit, onPick: (Color) -> Unit) {
    val hsv = remember { FloatArray(3).also { android.graphics.Color.colorToHSV(initial.toArgb(), it) } }
    var hue by remember { mutableFloatStateOf(hsv[0]) }
    var sat by remember { mutableFloatStateOf(hsv[1].coerceIn(0.35f, 1f)) }
    val color = Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, sat, 0.85f)))
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = { onPick(color) }) { SText("انتخاب", color = color, weight = FontWeight.SemiBold) } },
        dismissButton = { TextButton(onClick = onDismiss) { SText("لغو") } },
        title = { SText("رنگ دلخواه", size = 18.sp, weight = FontWeight.Medium) },
        text = {
            Column {
                Box(Modifier.fillMaxWidth().height(48.dp).clip(RoundedCornerShape(12.dp)).background(color))
                Spacer(Modifier.height(12.dp))
                SText("رنگ", size = 13.sp)
                Canvas(Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp))) {
                    drawRect(Brush.horizontalGradient((0..6).map { Color(android.graphics.Color.HSVToColor(floatArrayOf(it * 60f, 0.8f, 0.9f))) }))
                }
                Slider(value = hue, onValueChange = { hue = it }, valueRange = 0f..360f)
                SText("اشباع", size = 13.sp)
                Slider(value = sat, onValueChange = { sat = it }, valueRange = 0.35f..1f)
            }
        },
    )
}
