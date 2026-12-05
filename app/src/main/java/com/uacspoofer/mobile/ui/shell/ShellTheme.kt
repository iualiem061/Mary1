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
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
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
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.uacspoofer.mobile.R
import com.uacspoofer.mobile.simorgh.PowerMode
import com.uacspoofer.mobile.ui.CountryFlagResources

/*
 * FX VISTA — the third and complete visual reboot of FX VPN.
 *
 * Design language (nothing is carried over from the previous looks):
 *  - a deep-space stage: near-black wash with two soft nebula glows and nothing else;
 *  - NO CARDS on the main tabs: content sits directly on the stage, separated by hairlines;
 *  - giant quiet typography (Medium, 30-40sp) for headlines, micro letter-spaced labels
 *    for section heads, monospace-styled digits for instruments;
 *  - canvas-drawn instruments (the Halo dial, gauges, meters) instead of tile cards;
 *  - one flat command rail at the bottom edge: hairline top edge, hairline slot dividers,
 *    accent underline on the active slot — no floating pill dock.
 */

val Vazir = FontFamily(
    Font(R.font.vazirmatn_ui_fd_regular, FontWeight.Normal),
    Font(R.font.vazirmatn_ui_fd_medium, FontWeight.Medium),
    Font(R.font.vazirmatn_ui_fd_semibold, FontWeight.SemiBold),
    Font(R.font.vazirmatn_ui_fd_bold, FontWeight.Bold),
)

/** FX brand roles: iOS-blue primary, cyan signal, mint secondary, violet tertiary. */
private val FX_BLUE = Color(0xFF0A84FF)
private val FX_CYAN = Color(0xFF64D2FF)
private val FX_MINT = Color(0xFF2DD6BC)
private val FX_MINT_DEEP = Color(0xFF0A8F7A)
private val FX_VIOLET = Color(0xFFB9A3FF)
private val FX_VIOLET_DEEP = Color(0xFF6B4ED6)

// ------------------------------------------------------------------ motion

/**
 * Motion rules: springs only, tweens never. Spatial specs (bouncy) animate
 * position/size/scale; effects specs (critically damped) animate color/opacity.
 * The animation budget switch replaces them with snap().
 */
object FxMotion {
    /** Spatial spring for small components (buttons, switches, chips). */
    fun <T> fast(on: Boolean) = if (on) spring<T>(dampingRatio = 0.62f, stiffness = 560f) else snap()

    /** Spatial spring for partial-screen elements (sheets, page slides). */
    fun <T> standard(on: Boolean) = if (on) spring<T>(dampingRatio = 0.86f, stiffness = 340f) else snap()

    /** Effects spring for color/opacity (no overshoot past the target). */
    fun <T> effects(on: Boolean) = if (on) spring<T>(dampingRatio = 1f, stiffness = 340f) else snap()
}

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
    /** Secondary role (mint): supporting hierarchy, live/positive values. */
    val secondary: Color = FX_MINT,
    /** Tertiary role (violet): engines, extra hierarchy. */
    val tertiary: Color = FX_VIOLET,
    /** Highest container level (the command rail, dialogs). */
    val surfaceHighest: Color = Color(0xFF1B2A4A),
    /** Container fill for panels (legacy name kept). */
    val glassFill: Color = Color(0xFF101A2E),
    /** Raised container fill (legacy name kept). */
    val glassFillHigh: Color = Color(0xFF15213A),
    /** Hairline separator. */
    val hairline: Color = Color(0xFF22304F),
    /** Alias of the outline. */
    val specular: Color = Color(0xFF22304F),
    /** Decorative glows are off; kept for API compatibility. */
    val glow: Boolean = false,
    /** Command rail and other chrome. */
    val nav: Color = Color(0xFF0B1322),
    /** Map sea / land / borders. */
    val mapSea: Color = Color(0xFF0A1220),
    val mapLand: Color = Color(0xFF1E2C48),
    val mapBorder: Color = Color(0xFF131F38),
    val hero: HeroStyle = HeroStyle.ARCS,
    /** User switch for map motion (kept for API compatibility). */
    val mapAnim: Boolean = true,
    /** Second stop of the signal gradient. */
    val accent2: Color = FX_CYAN,
    /** Dot grid visibility (kept for API compatibility; the stage draws none). */
    val gridAlpha: Float = 0f,
)

val LocalSx = staticCompositionLocalOf { lightColors(ShellPrefs(), AnimLevel.FULL) }

/** Signal gradient: accent -> cyan, the one gradient the Vista language allows. */
fun SxColors.accentGrad(vertical: Boolean = true): Brush = if (vertical) {
    Brush.verticalGradient(listOf(accent, accent2))
} else {
    Brush.horizontalGradient(listOf(accent2, accent))
}

/** Vista dark theme: deep-space stage, flat panels separated by hairlines. */
private fun darkColors(p: ShellPrefs, amoled: Boolean, anim: AnimLevel): SxColors {
    val accent = lerp(Color(p.accent), Color.White, 0.10f)
    val bg = if (amoled) Color(0xFF000000) else Color(0xFF070B16)
    return SxColors(
        light = false, bgTop = bg, bgBottom = if (amoled) bg else Color(0xFF03060E),
        surface = if (amoled) Color(0xFF10141E) else Color(0xFF0E1626),
        surfaceHigh = if (amoled) Color(0xFF161B26) else Color(0xFF14203A),
        stroke = if (amoled) Color(0xFF212630) else Color(0xFF22304F),
        text = Color(0xFFE9EFF9), textDim = Color(0xFF94A1BF), textFaint = Color(0xFF5F6C8C),
        accent = accent, onAccent = Color.White,
        good = Color(0xFF30D158), warn = Color(0xFFFFB020), bad = Color(0xFFFF6961),
        secondary = FX_MINT, tertiary = FX_VIOLET,
        surfaceHighest = if (amoled) Color(0xFF1D222D) else Color(0xFF1B2A4A),
        radius = 16.dp, textScale = p.textScale, compact = p.compact, button = p.button, anim = anim,
        glassFill = if (amoled) Color(0xFF10141E) else Color(0xFF101A2E),
        glassFillHigh = if (amoled) Color(0xFF161B26) else Color(0xFF15213A),
        hairline = if (amoled) Color(0xFF212630) else Color(0xFF22304F),
        specular = if (amoled) Color(0xFF212630) else Color(0xFF22304F),
        nav = if (amoled) Color(0xFF0A0E15) else Color(0xFF0B1322),
        mapSea = if (amoled) Color(0xFF080B12) else Color(0xFF0A1220),
        mapLand = if (amoled) Color(0xFF20242C) else Color(0xFF1E2C48),
        mapBorder = if (amoled) Color(0xFF080B12) else Color(0xFF131F38),
        accent2 = FX_CYAN,
    )
}

/** Vista light theme: paper stage, ink text, hairline graphite lines. */
private fun lightColors(p: ShellPrefs, anim: AnimLevel): SxColors {
    val accent = Color(p.accent)
    return SxColors(
        light = true, bgTop = Color(0xFFF5F8FC), bgBottom = Color(0xFFEDF2F8),
        surface = Color.White, surfaceHigh = Color(0xFFF0F4FA),
        stroke = Color(0xFFD9E2EE),
        text = Color(0xFF131C31), textDim = Color(0xFF55617E), textFaint = Color(0xFF8B95AC),
        accent = accent, onAccent = Color.White,
        good = Color(0xFF1F8A4C), warn = Color(0xFFC77700), bad = Color(0xFFC0504D),
        secondary = FX_MINT_DEEP, tertiary = FX_VIOLET_DEEP,
        surfaceHighest = Color(0xFFE6EBF4),
        radius = 16.dp, textScale = p.textScale, compact = p.compact, button = p.button, anim = anim,
        glassFill = Color.White,
        glassFillHigh = Color(0xFFF0F4FA),
        hairline = Color(0xFFDDE5EF),
        specular = Color(0xFFDDE5EF),
        nav = Color(0xFFFAFCFE),
        mapSea = Color(0xFFDCE6F2), mapLand = Color(0xFFB9C8DC), mapBorder = Color(0xFFC4D2E4),
        accent2 = lerp(FX_CYAN, FX_VIOLET, 0.25f),
    )
}

private fun monoColors(p: ShellPrefs, anim: AnimLevel): SxColors = darkColors(p.copy(accent = 0xFFE8E8E8), true, anim).copy(
    accent = Color(0xFFEDEDED), onAccent = Color.Black, good = Color(0xFFDADADA), warn = Color(0xFFBDBDBD), bad = Color(0xFF9E9E9E),
    accent2 = Color(0xFFF3F3F3),
)

/** Theme for the shell: Vista palette (dark default), RTL, animation budget from settings + power mode. */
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

/** Material scheme wired to the brand roles, for Material components on pushed pages. */
private fun SxColors.materialScheme(): androidx.compose.material3.ColorScheme {
    val base = if (light) androidx.compose.material3.lightColorScheme() else androidx.compose.material3.darkColorScheme()
    val primaryContainer = lerp(surface, accent, if (light) 0.14f else 0.22f)
    val secondaryContainer = lerp(surface, secondary, if (light) 0.16f else 0.20f)
    val tertiaryContainer = lerp(surface, tertiary, if (light) 0.14f else 0.18f)
    return base.copy(
        primary = accent, onPrimary = onAccent, primaryContainer = primaryContainer, onPrimaryContainer = text,
        secondary = secondary, onSecondary = Color.White, secondaryContainer = secondaryContainer, onSecondaryContainer = text,
        tertiary = tertiary, onTertiary = Color.Black, tertiaryContainer = tertiaryContainer, onTertiaryContainer = text,
        background = bgTop, onBackground = text, surface = surface, onSurface = text,
        surfaceVariant = surfaceHigh, onSurfaceVariant = textDim, surfaceTint = Color.Transparent,
        surfaceContainerLowest = lerp(surface, bgTop, 0.5f), surfaceContainerLow = surface, surfaceContainer = surfaceHigh,
        surfaceContainerHigh = lerp(surfaceHigh, surfaceHighest, 0.5f), surfaceContainerHighest = surfaceHighest,
        inverseSurface = text, inverseOnSurface = surface,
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
 * BALANCED = what the user picked, SAVER = at most REDUCED, ULTRA = OFF (static).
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

// ------------------------------------------------------------------ text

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
 * The Vista panel: a flat surface one hairline thick — containment by the line,
 * not by shadow or tonal weight. Light theme adds the faintest lift.
 */
fun Modifier.sxCard(sx: SxColors, shape: Shape = RoundedCornerShape(sx.radius), highlight: Boolean = false): Modifier {
    val fill = if (highlight) lerp(sx.surface, sx.accent, if (sx.light) 0.10f else 0.14f) else sx.surface
    return this
        .background(fill, shape)
        .border(1.dp, sx.hairline, shape)
        .clip(shape)
}

/**
 * The Vista stage: a deep vertical wash with two soft nebula glows (accent upper-start,
 * cyan lower-end). Static by design — the calm backdrop every zone floats on.
 */
fun Modifier.sxBackdrop(sx: SxColors): Modifier = this.drawWithCache {
    val wash = Brush.verticalGradient(listOf(sx.bgTop, sx.bgBottom))
    val glow = sx.accent.copy(alpha = if (sx.light) 0.05f else 0.09f)
    val glow2 = sx.accent2.copy(alpha = if (sx.light) 0.04f else 0.07f)
    val g1 = Brush.radialGradient(listOf(glow, Color.Transparent), center = Offset(size.width * 0.82f, size.height * 0.16f), radius = size.width * 0.9f)
    val g2 = Brush.radialGradient(listOf(glow2, Color.Transparent), center = Offset(size.width * 0.12f, size.height * 0.86f), radius = size.width * 0.8f)
    onDrawBehind {
        drawRect(wash)
        drawRect(g1)
        drawRect(g2)
    }
}

@Composable
fun Modifier.sxClick(onClick: () -> Unit): Modifier {
    val source = remember { MutableInteractionSource() }
    return this.clickable(interactionSource = source, indication = ripple(), onClick = onClick)
}

/** Hairline rule used as the visual separator everywhere (the Vista structural line). */
@Composable
fun DividerLine(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().height(1.dp).background(LocalSx.current.hairline))
}

/**
 * The naked flag: no tile, no frame — just the flag itself with a 6dp rounding.
 * Containment comes from the row's hairlines, not a box.
 */
@Composable
fun FlagBox(code: String?, size: Dp = 28.dp, modifier: Modifier = Modifier) {
    val sx = LocalSx.current
    val res = remember(code) { CountryFlagResources.drawableFor(code) }
    Box(
        modifier.size(width = size * 1.24f, height = size).clip(RoundedCornerShape(6.dp)),
        contentAlignment = Alignment.Center,
    ) {
        if (res != null) {
            Image(painterResource(res), null, contentScale = ContentScale.Crop, modifier = Modifier.matchParentSize())
        } else {
            Box(Modifier.fillMaxWidth().height(size).background(sx.surfaceHigh), contentAlignment = Alignment.Center) {
                Icon(Icons.Outlined.Public, null, tint = sx.textDim, modifier = Modifier.size(size * 0.6f))
            }
        }
    }
}

/** Ghost icon: line-weight circle holding an outline glyph — the Vista icon container. */
@Composable
fun IconBox(icon: ImageVector, modifier: Modifier = Modifier, size: Dp = 40.dp, tint: Color = LocalSx.current.accent, filled: Boolean = false) {
    Box(
        modifier.size(size).clip(CircleShape)
            .background(if (filled) tint else Color.Transparent)
            .border(1.dp, if (filled) Color.Transparent else LocalSx.current.hairline, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, null, tint = if (filled) Color.White else tint, modifier = Modifier.size(size * 0.46f))
    }
}

/**
 * Latency read-out: a colour dot and the number — a capsule drawn as hairline, not a tinted pill.
 */
@Composable
fun PingPill(ms: Long?, modifier: Modifier = Modifier, measuring: Boolean = false, failed: Boolean = false) {
    val sx = LocalSx.current
    val color = sx.pingColor(ms, timedOut = failed && ms == null)
    Row(
        modifier.clip(RoundedCornerShape(50)).border(1.dp, sx.hairline, RoundedCornerShape(50)).padding(horizontal = 10.dp, vertical = 5.dp),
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
    Row(
        modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected && color == null) sx.accent.copy(alpha = if (sx.light) 0.10f else 0.15f) else Color.Transparent)
            .border(1.dp, if (selected && color == null) sx.accent.copy(alpha = 0.55f) else sx.hairline, RoundedCornerShape(50))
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

/** The switch: hairline capsule track with a solid knob; accent when on. */
@Composable
fun SToggle(checked: Boolean, onChange: (Boolean) -> Unit, enabled: Boolean = true) {
    val sx = LocalSx.current
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val animate = sx.anim != AnimLevel.OFF
    val p by animateFloatAsState(if (checked) 1f else 0f, animationSpec = FxMotion.fast(animate), label = "switch")
    val onTrack = if (sx.light) Color(0xFFD6DEEB) else sx.surfaceHigh
    val track: Brush = if (checked) Brush.horizontalGradient(listOf(sx.accent, lerp(sx.accent, sx.accent2, 0.35f))) else Brush.horizontalGradient(listOf(onTrack, onTrack))
    val knobD = 32.dp - 8.dp
    Canvas(
        Modifier
            .width(52.dp).height(32.dp)
            .toggleable(value = checked, onValueChange = onChange, enabled = enabled, role = Role.Switch)
    ) {
        val trackR = CornerRadius(size.height / 2f)
        drawRoundRect(brush = track, cornerRadius = trackR)
        drawRoundRect(color = if (checked) Color.Transparent else sx.hairline, cornerRadius = trackR, style = Stroke(1.dp.toPx()))
        val pad = 4.dp.toPx()
        val x0 = pad
        val x1 = size.width - knobD.toPx() - pad
        val knobX = if (rtl) x1 + (x0 - x1) * p else x0 + (x1 - x0) * p
        drawCircle(Color.White, radius = knobD.toPx() / 2f, center = Offset(knobX + knobD.toPx() / 2f, size.height / 2f))
    }
}

/**
 * Section label of the Vista language: a tiny accent tick and a letter-spaced caption —
 * quiet, instrumental, never a big bold bar.
 */
@Composable
fun SectionTitle(title: String, modifier: Modifier = Modifier, trailing: @Composable RowScope.() -> Unit = {}) {
    val sx = LocalSx.current
    Row(
        modifier.fillMaxWidth().padding(top = 20.dp, bottom = 8.dp, start = 2.dp, end = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(width = 14.dp, height = 2.dp).background(sx.accent))
        Spacer(Modifier.width(8.dp))
        Text(
            title,
            style = TextStyle(
                fontFamily = Vazir,
                fontSize = 11.5.sp * sx.textScale,
                fontWeight = FontWeight.SemiBold,
                color = sx.textDim,
                textDirection = TextDirection.Content,
                letterSpacing = 1.5.sp,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        trailing()
    }
}

@Composable
fun RoundIconButton(icon: ImageVector, onClick: () -> Unit, modifier: Modifier = Modifier, size: Dp = 48.dp, tint: Color = LocalSx.current.text) {
    val sx = LocalSx.current
    Box(
        modifier.size(size).clip(CircleShape).border(1.dp, sx.hairline, CircleShape).sxClick(onClick),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, null, tint = tint, modifier = Modifier.size(22.dp)) }
}

/** Zone headline: the quiet-giant title (30sp Medium) with an optional caption below. */
@Composable
fun ScreenTitle(title: String, modifier: Modifier = Modifier, subtitle: String? = null, actions: @Composable RowScope.() -> Unit = {}) {
    val sx = LocalSx.current
    Column(modifier.fillMaxWidth().padding(top = 4.dp, bottom = 14.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            SText(title, size = 30.sp, weight = FontWeight.Medium, modifier = Modifier.weight(1f))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), content = actions)
        }
        if (!subtitle.isNullOrBlank()) SText(subtitle, size = 12.5.sp, color = LocalSx.current.textDim)
    }
}

@Composable
fun LabeledColumn(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier) {
        SText(label, size = 11.5.sp, color = LocalSx.current.textDim)
        SText(value, size = 15.sp, weight = FontWeight.SemiBold)
    }
}

/**
 * Flat icon button (moved from the old home header): hairline circle, transparent fill —
 * used across the shell for back rows and compact tool buttons.
 */
@Composable
internal fun RoundIconButtonFlat(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: androidx.compose.ui.graphics.Color = LocalSx.current.text,
    iconSize: androidx.compose.ui.unit.Dp = 26.dp,
    size: androidx.compose.ui.unit.Dp = 48.dp,
) {
    val sx = LocalSx.current
    Box(
        modifier.size(size).clip(CircleShape)
            .border(1.dp, sx.hairline, CircleShape)
            .sxClick(onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, description, tint = tint, modifier = Modifier.size(iconSize))
    }
}
