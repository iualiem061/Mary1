@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.uacspoofer.mobile.ui.shell


import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Colorize
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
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
 * Mary 8.2 personalization: the five palette collections of the reference sheet —
 * Minimal Black & White (essential), Masculine, Feminine, Luxury, Fusion — plus the
 * skin, the connect style, the type scale/density and the motion budget.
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
        contentPadding = PaddingValues(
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

        // ------------------------------------------------------------ palettes
        item(key = "palette-t") { SectionTitle("پالت رنگی") { SText(p.paletteFa, size = 12.sp, color = sx.textDim) } }

        item(key = "palette-minimal") {
            PaletteSection(
                title = "مینیمال",
                badge = "ضروری",
                caption = "مینیمال، خالص، بدون افکت اضافه",
            ) {
                // The four shades of the reference strip, edge to edge.
                PaletteStripCard(
                    swatches = FxPalette.MINIMAL.swatches,
                    selected = p.resolvedPalette() == FxPalette.MINIMAL,
                ) { store.update { it.copy(palette = FxPalette.MINIMAL.name) } }
            }
        }
        item(key = "palette-masculine") {
            PaletteSection(title = "مجموعه مردانه", caption = null) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FxPalette.entries.filter { it.collection == FxPaletteCollection.MASCULINE }.forEach { pal ->
                        PaletteGradientCard(pal, p.resolvedPalette() == pal, Modifier.weight(1f)) {
                            store.update { it.copy(palette = pal.name) }
                        }
                    }
                }
            }
        }
        item(key = "palette-feminine") {
            PaletteSection(title = "مجموعه زنانه", caption = null) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FxPalette.entries.filter { it.collection == FxPaletteCollection.FEMININE }.forEach { pal ->
                        PaletteGradientCard(pal, p.resolvedPalette() == pal, Modifier.weight(1f)) {
                            store.update { it.copy(palette = pal.name) }
                        }
                    }
                }
            }
        }
        item(key = "palette-luxury") {
            PaletteSection(title = "لوکس", caption = "مشکی، طلایی، شامپاینی") {
                PaletteStripCard(
                    swatches = FxPalette.LUXURY.swatches,
                    selected = p.resolvedPalette() == FxPalette.LUXURY,
                ) { store.update { it.copy(palette = FxPalette.LUXURY.name) } }
            }
        }
        item(key = "palette-fusion") {
            PaletteSection(title = "فیوژن", caption = "فیروزه‌ای، صورتی، آبی، بنفش") {
                PaletteStripCard(
                    swatches = FxPalette.FUSION.swatches,
                    selected = p.resolvedPalette() == FxPalette.FUSION,
                ) { store.update { it.copy(palette = FxPalette.FUSION.name) } }
            }
        }
        item(key = "palette-custom") {
            // The custom color: rides the same standard shell.
            val selected = p.palette == ShellPrefs.PALETTE_CUSTOM
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 6.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .then(if (selected) Modifier.border(2.dp, sx.accent, RoundedCornerShape(16.dp)) else Modifier)
                    .sxClick { customOpen = true }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier.size(36.dp).clip(CircleShape)
                        .background(Brush.sweepGradient(listOf(Color.Red, Color.Yellow, Color.Green, Color.Cyan, Color.Blue, Color.Magenta, Color.Red))),
                    contentAlignment = Alignment.Center,
                ) { Icon(Icons.Outlined.Colorize, "رنگ دلخواه", tint = Color.White, modifier = Modifier.size(16.dp)) }
                Spacer(Modifier.width(12.dp))
                Column {
                    SText("رنگ سفارشی", size = 14.sp, weight = FontWeight.Medium)
                    SText("یک رنگ دلخواه روی پوسته استاندارد", size = 11.5.sp, color = sx.textDim)
                }
                Spacer(Modifier.weight(1f))
                if (selected) SText("انتخاب شده", size = 11.sp, color = sx.accent, weight = FontWeight.SemiBold)
            }
        }

        // ------------------------------------------------------------ connect style
        item(key = "connect-t") { SectionTitle("دکمه اتصال") }
        item(key = "connect") {
            Column(Modifier.fillMaxWidth().padding(horizontal = 4.dp)) {
                SSegmented(ConnectStyle.entries.toList(), p.connect, { it.fa }) { c ->
                    store.update { it.copy(connect = c) }
                }
                Spacer(Modifier.height(8.dp))
                SText(
                    "«کشویی» همان دکمه امضای ZedSecure است: دستگیره را بکشید تا اتصال برقرار شود؛ «دکمه‌ای» دکمه تمام‌عرض است.",
                    size = 12.sp, color = sx.textDim, maxLines = 3,
                    modifier = Modifier.padding(vertical = 6.dp),
                )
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
        store.update {
            it.copy(
                palette = ShellPrefs.PALETTE_CUSTOM,
                accent = c.toArgb().toLong() and 0xFFFFFFFFL,
            )
        }
        customOpen = false
    }
}

// ------------------------------------------------------------------ palette picker parts

/** A labeled block of the palette sheet: the collection title, a badge, the caption. */
@Composable
private fun PaletteSection(
    title: String,
    badge: String? = null,
    caption: String? = null,
    content: @Composable () -> Unit,
) {
    val sx = LocalSx.current
    Column(Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.sp, fontWeight = FontWeight.SemiBold),
                color = sx.text,
                maxLines = 1,
            )
            if (badge != null) {
                Box(
                    Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(sx.accent)
                        .padding(horizontal = 7.dp, vertical = 2.dp),
                ) {
                    Text(
                        badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = sx.onAccent,
                        maxLines = 1,
                    )
                }
            }
        }
        if (caption != null) {
            Spacer(Modifier.height(2.dp))
            SText(caption, size = 11.5.sp, color = sx.textDim)
        }
        Spacer(Modifier.height(10.dp))
        content()
    }
}

/** The wide strip card (Minimal's four shades, Luxury's and Fusion's chips). */
@Composable
private fun PaletteStripCard(swatches: List<Color>, selected: Boolean, onClick: () -> Unit) {
    val sx = LocalSx.current
    Box(Modifier.fillMaxWidth().height(64.dp)) {
        Row(
            Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(16.dp))
                .then(if (selected) Modifier.border(2.dp, sx.accent, RoundedCornerShape(16.dp)) else Modifier)
                .sxClick(onClick = onClick),
        ) {
            swatches.forEach { c ->
                Box(Modifier.weight(1f).fillMaxHeight().background(c))
            }
        }
        if (selected) {
            Box(
                Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(sx.accent),
                contentAlignment = Alignment.Center,
            ) { Icon(Icons.Outlined.Check, null, tint = sx.onAccent, modifier = Modifier.size(15.dp)) }
        }
    }
}

/** A gradient card of the reference: light stop -> deep stop, with the name under it. */
@Composable
private fun PaletteGradientCard(pal: FxPalette, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val sx = LocalSx.current
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.fillMaxWidth().height(64.dp)) {
            Box(
                Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(16.dp))
                    .then(if (selected) Modifier.border(2.dp, sx.accent, RoundedCornerShape(16.dp)) else Modifier)
                    .background(Brush.verticalGradient(pal.swatches))
                    .sxClick(onClick = onClick),
            )
            if (selected) {
                Box(
                    Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(sx.accent),
                    contentAlignment = Alignment.Center,
                ) { Icon(Icons.Outlined.Check, null, tint = sx.onAccent, modifier = Modifier.size(13.dp)) }
            }
        }
        Spacer(Modifier.height(6.dp))
        SText(
            pal.fa,
            size = 11.5.sp,
            color = if (selected) sx.accent else sx.textDim,
            weight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
        )
    }
}

// ------------------------------------------------------------------ skins + custom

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
                androidx.compose.foundation.Canvas(Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp))) {
                    drawRect(Brush.horizontalGradient((0..6).map { Color(android.graphics.Color.HSVToColor(floatArrayOf(it * 60f, 0.8f, 0.9f))) }))
                }
                Slider(value = hue, onValueChange = { hue = it }, valueRange = 0f..360f)
                SText("اشباع", size = 13.sp)
                Slider(value = sat, onValueChange = { sat = it }, valueRange = 0.35f..1f)
            }
        },
    )
}
