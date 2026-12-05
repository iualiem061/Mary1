package com.uacspoofer.mobile.ui.shell

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.animation.core.animateFloatAsState
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.uacspoofer.mobile.R
import com.uacspoofer.mobile.simorgh.PowerMode
import com.uacspoofer.mobile.ui.CountryFlagResources
import androidx.compose.ui.graphics.drawscope.Stroke

val Vazir = FontFamily(
    Font(R.font.vazirmatn_ui_fd_regular, FontWeight.Normal),
    Font(R.font.vazirmatn_ui_fd_medium, FontWeight.Medium),
    Font(R.font.vazirmatn_ui_fd_semibold, FontWeight.SemiBold),
    Font(R.font.vazirmatn_ui_fd_bold, FontWeight.Bold),
)

/** FX Vision brand accent pair: iOS blue into cyan, used for lenses and active states. */
private val FX_BLUE = Color(0xFF0A84FF)
private val FX_CYAN = Color(0xFF64D2FF)

@Immutable
data class SxColors(
    val light: Boolean,
    val bgTop: Color,
    val bgBottom: Color,
    val surface: Color,
    val surfaceHigh: Color,
    val stroke: Color,
    val text: Color,
    val textDim: Color,
    val textFaint: Color,
    val accent: Color,
    val onAccent: Color,
    val good: Color,
    val warn: Color,
    val bad: Color,
    val radius: Dp,
    val textScale: Float,
    val compact: Boolean,
    val button: ButtonStyle,
    val anim: AnimLevel,
    /** Translucent glass fill for cards and chrome. */
    val glassFill: Color = Color.White.copy(alpha = 0.07f),
    /** Brighter glass fill for pressed/raised pieces (rail, segmented, disc). */
    val glassFillHigh: Color = Color.White.copy(alpha = 0.13f),
    /** Hairline glass border (bottom of the edge light). */
    val hairline: Color = Color.White.copy(alpha = 0.16f),
    /** Top edge of the glass border, where the specular light lands. */
    val specular: Color = Color.White.copy(alpha = 0.25f),
    /** Mesh glow behind the glass; AMOLED turns it off. */
    val glow: Boolean = true,
    /** Bottom bar and other chrome. */
    val nav: Color = glassFill,
    /** Map sea / land / borders (flat map behind the glass). */
    val mapSea: Color = Color(0xFFD3E3E0),
    val mapLand: Color = Color.White,
    val mapBorder: Color = Color(0xFFD3E3E0),
    val hero: HeroStyle = HeroStyle.ARCS,
    /** User switch for map motion; the power mode still caps it (see [mapMotionFor]). */
    val mapAnim: Boolean = true,
    /** Second stop of the brand accent gradient (cyan). */
    val accent2: Color = FX_CYAN,
    /** Visibility of the orbital-mesh dots, 0..1 (light theme keeps a faint grid too). */
    val gridAlpha: Float = 0.06f,
)

val LocalSx = staticCompositionLocalOf { lightColors(ShellPrefs(), AnimLevel.FULL) }

/** Brand gradient used for lenses, active states and the orb ring. */
fun SxColors.accentGrad(vertical: Boolean = true): Brush = if (vertical) {
    Brush.verticalGradient(listOf(accent, accent2))
} else {
    Brush.horizontalGradient(listOf(accent2, accent))
}

/**
 * FX Vision dark shell: deep space ink, orbital-mesh backdrop, edge-lit thick glass, iOS-blue
 * into cyan accents. AMOLED drops the mesh glow and lowers the glass alphas.
 */
private fun darkColors(p: ShellPrefs, amoled: Boolean, anim: AnimLevel): SxColors {
    val accent = lerp(Color(p.accent), Color.White, 0.12f)
    val bg = if (amoled) Color(0xFF000000) else Color(0xFF0B1120)
    return SxColors(
        light = false, bgTop = bg, bgBottom = if (amoled) bg else Color(0xFF04070D),
        surface = if (amoled) Color(0xFF10141C) else Color(0xFF121A2E),
        surfaceHigh = if (amoled) Color(0xFF1A1F29) else Color(0xFF1C2A4C),
        stroke = if (amoled) Color(0xFF1E2430) else Color(0xFF26375E),
        text = Color(0xFFF2F6FD), textDim = Color(0xFF9FAEC9), textFaint = Color(0xFF66738C),
        accent = accent, onAccent = Color.White,
        good = Color(0xFF30D158), warn = Color(0xFFFFB020), bad = Color(0xFFFF6961),
        radius = (p.radius + 4).dp, textScale = p.textScale, compact = p.compact, button = p.button, anim = anim,
        glassFill = Color.White.copy(alpha = if (amoled) 0.05f else 0.08f),
        glassFillHigh = Color.White.copy(alpha = if (amoled) 0.09f else 0.14f),
        hairline = Color.White.copy(alpha = if (amoled) 0.12f else 0.18f),
        specular = Color.White.copy(alpha = if (amoled) 0.18f else 0.30f),
        glow = !amoled,
        nav = Color.White.copy(alpha = if (amoled) 0.05f else 0.08f),
        mapSea = if (amoled) Color(0xFF0A1016) else Color(0xFF0C1830),
        mapLand = if (amoled) Color(0xFF2A2A30) else Color(0xFF2A3A5A),
        mapBorder = if (amoled) Color(0xFF0A1016) else Color(0xFF182742),
        accent2 = FX_CYAN,
        gridAlpha = if (amoled) 0.02f else 0.06f,
    )
}

/** FX Vision light shell: cool daylight ink with a frost grid, milk glass, same accent pair. */
private fun lightColors(p: ShellPrefs, anim: AnimLevel): SxColors {
    val accent = Color(p.accent)
    return SxColors(
        light = true, bgTop = Color(0xFFE9EFF7), bgBottom = Color(0xFFD9E3F2),
        surface = Color.White, surfaceHigh = Color(0xFFEDF1F8),
        stroke = Color(0xFFD5DEEE), text = Color(0xFF101B33), textDim = Color(0xFF53627E), textFaint = Color(0xFF8E99B0),
        accent = accent, onAccent = Color.White,
        good = Color(0xFF1F8A4C), warn = Color(0xFFC77700), bad = Color(0xFFC0504D),
        radius = (p.radius + 4).dp, textScale = p.textScale, compact = p.compact, button = p.button, anim = anim,
        glassFill = Color.White.copy(alpha = 0.72f),
        glassFillHigh = Color.White.copy(alpha = 0.90f),
        hairline = Color.Black.copy(alpha = 0.08f),
        specular = Color.White.copy(alpha = 0.95f),
        nav = Color.White.copy(alpha = 0.72f),
        accent2 = FX_CYAN,
        gridAlpha = 0.05f,
    )
}

private fun monoColors(p: ShellPrefs, anim: AnimLevel): SxColors = darkColors(p.copy(accent = 0xFFE8E8E8), true, anim).copy(
    accent = Color(0xFFEDEDED), onAccent = Color.Black, good = Color(0xFFDADADA), warn = Color(0xFFBDBDBD), bad = Color(0xFF9E9E9E),
    accent2 = Color(0xFFF3F3F3),
)

/** Theme for the shell: FX Vision palette (dark default), RTL, animation budget from settings + power mode. */
@Composable
fun SimorghShellTheme(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val store = remember(context) { ShellPrefsStore.get(context) }
    val prefs by store.prefsFlow.collectAsStateWithLifecycle()
    val powerFlow = remember(context) { PowerMode.flow(context) }
    val initialPower = remember(context) { PowerMode.current(context) }
    val power by powerFlow.collectAsStateWithLifecycle(initialPower)
    val systemDark = isSystemInDarkTheme()
    val anim = animLevelFor(power, prefs.anim)
    val colors = remember(prefs, systemDark, anim) {
        when (prefs.skin) {
            Skin.SYSTEM -> if (systemDark) darkColors(prefs, false, anim) else lightColors(prefs, anim)
            Skin.LIGHT -> lightColors(prefs, anim)
            Skin.DARK -> darkColors(prefs, false, anim)
            Skin.AMOLED -> darkColors(prefs, true, anim)
            Skin.MONO -> monoColors(prefs, anim)
        }.copy(hero = prefs.hero, mapAnim = prefs.mapAnim)
    }
    // Every page (including the engine settings and tool pages) draws with these colours.
    remember(colors) { com.uacspoofer.mobile.ui.theme.UacThemeState.override = colors.toPagePalette(); 0 }
    val scheme = remember(colors) { colors.materialScheme() }
    val typography = remember { vazirTypography() }
    androidx.compose.material3.MaterialTheme(colorScheme = scheme, typography = typography) {
        CompositionLocalProvider(
            LocalSx provides colors,
            LocalLayoutDirection provides LayoutDirection.Rtl,
            com.uacspoofer.mobile.ui.LocalHomePersian provides true,
            content = content,
        )
    }
}

internal fun SxColors.toPagePalette() = com.uacspoofer.mobile.ui.theme.shellPalette(
    light = light, bg = bgTop, surface = surface, surfaceHigh = surfaceHigh, stroke = stroke,
    text = text, textDim = textDim, accent = accent, good = good, warn = warn, bad = bad,
)

private fun SxColors.materialScheme(): androidx.compose.material3.ColorScheme {
    val base = if (light) androidx.compose.material3.lightColorScheme() else androidx.compose.material3.darkColorScheme()
    return base.copy(
        primary = accent, onPrimary = onAccent, primaryContainer = accent.copy(alpha = 0.16f), onPrimaryContainer = text,
        secondary = accent, onSecondary = onAccent, secondaryContainer = surfaceHigh, onSecondaryContainer = text,
        tertiary = accent, onTertiary = onAccent,
        background = bgTop, onBackground = text, surface = surface, onSurface = text,
        surfaceVariant = surfaceHigh, onSurfaceVariant = textDim, surfaceTint = Color.Transparent,
        surfaceContainerLowest = surface, surfaceContainerLow = surface, surfaceContainer = surface,
        surfaceContainerHigh = surface, surfaceContainerHighest = surfaceHigh, inverseSurface = text, inverseOnSurface = surface,
        outline = stroke, outlineVariant = stroke, error = bad, onError = Color.White,
        scrim = Color.Black,
    )
}

private fun vazirTypography(): androidx.compose.material3.Typography {
    val t = androidx.compose.material3.Typography()
    fun TextStyle.v() = copy(fontFamily = Vazir)
    return t.copy(
        displayLarge = t.displayLarge.v(), displayMedium = t.displayMedium.v(), displaySmall = t.displaySmall.v(),
        headlineLarge = t.headlineLarge.v(), headlineMedium = t.headlineMedium.v(), headlineSmall = t.headlineSmall.v(),
        titleLarge = t.titleLarge.v(), titleMedium = t.titleMedium.v(), titleSmall = t.titleSmall.v(),
        bodyLarge = t.bodyLarge.v(), bodyMedium = t.bodyMedium.v(), bodySmall = t.bodySmall.v(),
        labelLarge = t.labelLarge.v(), labelMedium = t.labelMedium.v(), labelSmall = t.labelSmall.v(),
    )
}

/**
 * The three power modes drive every animation in the shell:
 * BALANCED = what the user picked, SAVER = at most REDUCED (one-shot motion, nothing infinite),
 * ULTRA = OFF (static).
 */
fun animLevelFor(power: PowerMode, chosen: AnimLevel): AnimLevel = when {
    power == PowerMode.ULTRA -> AnimLevel.OFF
    power == PowerMode.SAVER && chosen == AnimLevel.FULL -> AnimLevel.REDUCED
    else -> chosen
}

/** Shared scale ([com.uacspoofer.mobile.ui.pingQuality]): never red below 600 ms. */
fun SxColors.pingColor(ms: Long?, timedOut: Boolean = false): Color = when (com.uacspoofer.mobile.ui.pingQuality(ms, timedOut)) {
    com.uacspoofer.mobile.ui.PingQuality.GREAT -> good
    com.uacspoofer.mobile.ui.PingQuality.GOOD -> Color(0xFF2EC4B6)
    com.uacspoofer.mobile.ui.PingQuality.SLOW -> warn
    com.uacspoofer.mobile.ui.PingQuality.BAD -> bad
    com.uacspoofer.mobile.ui.PingQuality.UNKNOWN -> textFaint
}

@Composable
fun SText(
    text: String,
    modifier: Modifier = Modifier,
    size: TextUnit = 14.sp,
    weight: FontWeight = FontWeight.Normal,
    color: Color = LocalSx.current.text,
    maxLines: Int = 1,
    align: TextAlign? = null,
    ltr: Boolean = false,
    /** Latin digits (IP addresses): Vazirmatn FD always draws Persian digits. */
    latin: Boolean = false,
) {
    val sx = LocalSx.current
    Text(
        text = text,
        modifier = modifier,
        style = TextStyle(
            fontFamily = if (latin) FontFamily.Default else Vazir,
            fontSize = size * sx.textScale,
            fontWeight = weight,
            color = color,
            textDirection = if (ltr) TextDirection.Ltr else TextDirection.Content,
        ),
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        textAlign = align,
    )
}

/**
 * FX Vision slab: thick edge-lit glass. A translucent fill with a lit top edge, a soft inner
 * base shade that gives the slab its thickness, and a wider corner radius.
 */
fun Modifier.sxCard(sx: SxColors, shape: Shape = RoundedCornerShape(sx.radius), highlight: Boolean = false): Modifier =
    this
        .then(if (sx.light) Modifier.shadow(3.dp, shape, clip = true, ambientColor = CARD_SHADOW, spotColor = CARD_SHADOW) else Modifier.clip(shape))
        .background(if (highlight) lerp(sx.glassFill, sx.accent, 0.24f) else sx.glassFill)
        .drawBehind {
            // Inner base shade: the bottom of the slab reads a little darker, like real thick glass.
            val sh = if (sx.light) Color.White.copy(alpha = 0.35f) else Color.Black.copy(alpha = 0.22f)
            drawRect(Brush.verticalGradient(listOf(Color.Transparent, sh), startY = size.height * 0.55f, endY = size.height))
        }
        .border(
            1.dp,
            if (highlight) Brush.verticalGradient(listOf(sx.accent.copy(alpha = 0.55f), sx.accent.copy(alpha = 0.25f)))
            else Brush.verticalGradient(listOf(sx.specular, sx.hairline)),
            shape,
        )

/**
 * FX Vision backdrop behind every screen: a deep ink gradient, a sunrise glow over the top of
 * the screen, a faint horizon hairline and an orbital dot grid, with a cyan lens flare on the
 * lower leading edge. AMOLED skips every glow. This replaces the old aurora wash.
 */
fun Modifier.sxBackdrop(sx: SxColors): Modifier = this.drawWithCache {
    val w = size.width
    val h = size.height
    val dots = ArrayList<Offset>(256)
    if (sx.gridAlpha > 0f && w > 0f && h > 0f) {
        val step = 30.dp.toPx()
        var y = step
        while (y < h) {
            var x = step
            while (x < w) {
                dots.add(Offset(x, y))
                x += step
            }
            y += step
        }
    }
    val horizonY = h * 0.42f
    val horizon = Brush.verticalGradient(
        listOf(Color.Transparent, sx.hairline.copy(alpha = 0.3f), Color.Transparent),
        startY = horizonY - 2f, endY = horizonY + 2f,
    )
    val sunrise = Brush.radialGradient(
        listOf(sx.accent.copy(alpha = if (sx.light) 0.10f else 0.20f), Color.Transparent),
        center = Offset(w * 0.5f, -h * 0.10f), radius = h * 0.85f,
    )
    val flare = Brush.radialGradient(
        listOf(FX_CYAN.copy(alpha = if (sx.light) 0.07f else 0.10f), Color.Transparent),
        center = Offset(w * 0.10f, h * 0.72f), radius = h * 0.5f,
    )
    val dotColor = (if (sx.light) Color(0xFF7E8AA6) else Color(0xFF9FB4E6)).copy(alpha = sx.gridAlpha)
    onDrawBehind {
        drawRect(Brush.verticalGradient(listOf(sx.bgTop, sx.bgBottom)))
        if (w <= 0f || h <= 0f) return@onDrawBehind
        if (sx.glow) {
            drawRect(sunrise)
            drawRect(flare)
            drawRect(horizon)
        }
        if (dots.isNotEmpty()) drawPoints(dots, PointMode.Points, dotColor, strokeWidth = 1.6f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
    }
}

private val CARD_SHADOW = Color(0x33000000)

@Composable
fun Modifier.sxClick(onClick: () -> Unit): Modifier {
    val source = remember { MutableInteractionSource() }
    return this.clickable(interactionSource = source, indication = ripple(), onClick = onClick)
}

@Composable
fun FlagBox(code: String?, size: Dp = 28.dp, modifier: Modifier = Modifier) {
    val sx = LocalSx.current
    val res = remember(code) { CountryFlagResources.drawableFor(code) }
    val shape = RoundedCornerShape(size * 0.28f)
    Box(
        modifier.size(width = size * 1.3f, height = size).clip(shape).background(sx.glassFillHigh).border(1.dp, sx.hairline.copy(alpha = 0.6f), shape),
        contentAlignment = Alignment.Center,
    ) {
        if (res != null) {
            Image(painterResource(res), null, contentScale = ContentScale.Crop, modifier = Modifier.matchParentSize())
        } else {
            Icon(Icons.Outlined.Public, null, tint = sx.textDim, modifier = Modifier.size(size * 0.7f))
        }
    }
}

/** Icon tile: a small rounded-square glass chip that carries the row's icon. */
@Composable
fun IconBox(icon: ImageVector, modifier: Modifier = Modifier, size: Dp = 44.dp, tint: Color = LocalSx.current.accent, filled: Boolean = false) {
    val sx = LocalSx.current
    val shape = RoundedCornerShape(size * 0.34f)
    Box(
        modifier.size(size).clip(shape)
            .background(if (filled) tint else tint.copy(alpha = 0.14f))
            .border(1.dp, if (filled) tint.copy(alpha = 0.45f) else sx.hairline.copy(alpha = 0.55f), shape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, null, tint = if (filled) sx.onAccent else tint, modifier = Modifier.size(size * 0.5f))
    }
}

@Composable
fun PingPill(ms: Long?, modifier: Modifier = Modifier, measuring: Boolean = false, failed: Boolean = false) {
    val sx = LocalSx.current
    val color = sx.pingColor(ms, timedOut = failed && ms == null)
    Row(
        modifier.clip(RoundedCornerShape(50)).background(color.copy(alpha = 0.14f)).border(1.dp, color.copy(alpha = 0.35f), RoundedCornerShape(50)).padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(7.dp).background(color, CircleShape))
        Spacer(Modifier.width(6.dp))
        val label = when {
            ms != null -> "$ms ms"
            measuring -> "…"
            failed -> "ناموفق"
            else -> "—"
        }
        SText(label, size = 13.sp, weight = FontWeight.SemiBold, color = color, ltr = ms != null)
    }
}

@Composable
fun SChip(text: String, modifier: Modifier = Modifier, selected: Boolean = false, icon: ImageVector? = null, color: Color? = null, onClick: (() -> Unit)? = null) {
    val sx = LocalSx.current
    val tint = color ?: if (selected) sx.accent else sx.textDim
    val shape = RoundedCornerShape(50)
    Row(
        modifier
            .clip(shape)
            .background(if (selected) sx.accent.copy(alpha = 0.18f) else (color?.copy(alpha = 0.12f) ?: sx.glassFillHigh))
            .border(1.dp, if (selected) sx.accent.copy(alpha = 0.35f) else sx.hairline.copy(alpha = 0.7f), shape)
            .then(if (onClick != null) Modifier.sxClick(onClick) else Modifier)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(5.dp))
        }
        SText(text, size = 12.5.sp, weight = if (selected) FontWeight.SemiBold else FontWeight.Medium, color = tint)
    }
}

/** FX Vision capsule switch: brand-gradient track when on, white knob that mirrors in RTL. */
@Composable
fun SToggle(checked: Boolean, onChange: (Boolean) -> Unit, enabled: Boolean = true) {
    val sx = LocalSx.current
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val p by animateFloatAsState(if (checked) 1f else 0f, label = "switch")
    val offTrack = if (sx.light) Color(0xFFCBD5E6) else sx.glassFillHigh
    val track: Brush = if (checked) Brush.horizontalGradient(listOf(sx.accent, sx.accent2)) else Brush.horizontalGradient(listOf(offTrack, offTrack))
    val knobD = 32.dp - 8.dp
    Canvas(
        Modifier
            .width(52.dp).height(32.dp)
            .toggleable(value = checked, onValueChange = onChange, enabled = enabled, role = Role.Switch)
    ) {
        val trackR = CornerRadius(size.height / 2f)
        drawRoundRect(brush = track, cornerRadius = trackR)
        if (!checked) drawRoundRect(color = sx.hairline, cornerRadius = trackR, style = Stroke(1.dp.toPx()))
        val pad = 4.dp.toPx()
        val x0 = pad
        val x1 = size.width - knobD.toPx() - pad
        val knobX = if (rtl) x1 + (x0 - x1) * p else x0 + (x1 - x0) * p
        drawCircle(Color.White, radius = knobD.toPx() / 2f, center = Offset(knobX + knobD.toPx() / 2f, size.height / 2f))
        if (checked) drawCircle(sx.accent.copy(alpha = 0.30f), radius = knobD.toPx() / 2f + 2.dp.toPx(), center = Offset(knobX + knobD.toPx() / 2f, size.height / 2f))
    }
}

/** Section label: an accent square bullet, a small mid-weight caption; replaces the old big bold row. */
@Composable
fun SectionTitle(title: String, modifier: Modifier = Modifier, trailing: @Composable RowScope.() -> Unit = {}) {
    val sx = LocalSx.current
    Row(
        modifier.fillMaxWidth().padding(top = 22.dp, bottom = 10.dp, start = 6.dp, end = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(7.dp).clip(RoundedCornerShape(2.dp)).background(Brush.linearGradient(listOf(sx.accent, sx.accent2))))
        Spacer(Modifier.width(8.dp))
        SText(title, size = 13.sp, weight = FontWeight.Bold, color = sx.textDim, modifier = Modifier.weight(1f))
        trailing()
    }
}

@Composable
fun RoundIconButton(icon: ImageVector, onClick: () -> Unit, modifier: Modifier = Modifier, size: Dp = 48.dp, tint: Color = LocalSx.current.text) {
    val sx = LocalSx.current
    Box(
        modifier.size(size).sxCard(sx, CircleShape).sxClick(onClick),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, null, tint = tint, modifier = Modifier.size(22.dp)) }
}

/** Zone title: the display headline of a top-level zone (30sp bold, optional caption below). */
@Composable
fun ScreenTitle(title: String, modifier: Modifier = Modifier, subtitle: String? = null, actions: @Composable RowScope.() -> Unit = {}) {
    Column(modifier.fillMaxWidth().padding(top = 6.dp, bottom = 14.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            SText(title, size = 30.sp, weight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), content = actions)
        }
        if (!subtitle.isNullOrBlank()) SText(subtitle, size = 13.sp, color = LocalSx.current.textDim)
    }
}

@Composable
fun DividerLine(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().height(1.dp).background(LocalSx.current.hairline))
}

@Composable
fun LabeledColumn(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier) {
        SText(label, size = 12.sp, color = LocalSx.current.textDim)
        SText(value, size = 15.sp, weight = FontWeight.SemiBold)
    }
}
