@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.uacspoofer.mobile.ui.shell


import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.clickable
import androidx.compose.material3.ripple
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.uacspoofer.mobile.R
import com.uacspoofer.mobile.simorgh.PowerMode
import com.uacspoofer.mobile.ui.CountryFlagResources
import com.uacspoofer.mobile.ui.LocalHomePersian
import com.uacspoofer.mobile.ui.PingQuality
import com.uacspoofer.mobile.ui.pingQuality

/*
 * FX 8.1 BENTO — the design core, rebuilt on ZedSecure's Bento language:
 *
 *  - ZedSecure Bento: the material itself — solid opaque blocks on flat ground,
 *    a neutral surface ladder, one green doing the talking, generous metric gaps
 *    (16dp gutters, 8-12dp gaps), the connect bar pinned at the feet of the home.
 *  - Now in Android (Google): the token architecture — the full Material 3 role
 *    set, the M3 type scale in Vazir, the M3 shape tokens.
 *  - IVPN: the restraint — true-black night skin, hairline statistics, one accent.
 *  - ProtonVPN: only the connection hierarchy (status → action → location).
 *
 * Layer 1 (this file) defines the whole visual language; the shell, home and kit
 * are layered on top of it, and the legacy pages read it through [SxColors].
 */

val Vazir = FontFamily(
    Font(R.font.vazirmatn_ui_fd_regular, FontWeight.Normal),
    Font(R.font.vazirmatn_ui_fd_medium, FontWeight.Medium),
    Font(R.font.vazirmatn_ui_fd_semibold, FontWeight.SemiBold),
    Font(R.font.vazirmatn_ui_fd_bold, FontWeight.Bold),
)

// ------------------------------------------------------------------ motion

/**
 * Motion rules: springs only, tweens never. Spatial specs (bouncy) animate
 * position/size/scale; effects specs (critically damped) animate color/opacity.
 * The animation budget switch replaces them with snap().
 */
object FxMotion {
    /** Spatial spring for small components (buttons, switches, chips). */
    fun <T> fast(on: Boolean) = if (on) androidx.compose.animation.core.spring<T>(dampingRatio = 0.62f, stiffness = 560f) else androidx.compose.animation.core.snap()

    /** Spatial spring for partial-screen elements (sheets, page slides). */
    fun <T> standard(on: Boolean) = if (on) androidx.compose.animation.core.spring<T>(dampingRatio = 0.86f, stiffness = 340f) else androidx.compose.animation.core.snap()

    /** Effects spring for color/opacity (no overshoot past the target). */
    fun <T> effects(on: Boolean) = if (on) androidx.compose.animation.core.spring<T>(dampingRatio = 1f, stiffness = 340f) else androidx.compose.animation.core.snap()
}

// ------------------------------------------------------------------ M3 schemes

/**
 * FX 8.1 seed — the standard VPN green: protected = green, on a neutral,
 * blue-free shell. This is the default accent of every standard skin.
 */
private val FX_GREEN = Color(0xFF30D158)

/** The standard "protected" green for text/labels on black. */
internal val PRISM_GREEN_DARK = Color(0xFF3EDC84)
internal val PRISM_GREEN_LIGHT = Color(0xFF15803D)

/**
 * FX Standard Dark — true neutral black (no blue cast, no navy): pure #000000
 * ground, a neutral gray container ladder, near-white ink. The only chromatic
 * roles are the green primary, the red error, the amber warn. Standard, calm,
 * never muddy.
 */
internal fun fxDarkScheme(accent: Color = FX_GREEN, amoled: Boolean = false): ColorScheme {
    val green = accent == FX_GREEN
    val a = if (green) PRISM_GREEN_DARK else accent.rebalancedForDark()
    val base = darkColorScheme(
        primary = a,
        onPrimary = if (green) Color(0xFF03230F) else a.darkPair(),
        primaryContainer = if (green) Color(0xFF10522B) else lerp(a, Color(0xFF0A0A0A), 0.46f),
        onPrimaryContainer = if (green) Color(0xFFB5F5CB) else a.lightPair(),
        secondary = Color(0xFFABABAB),
        onSecondary = Color(0xFF171717),
        secondaryContainer = Color(0xFF262626),
        onSecondaryContainer = Color(0xFFD6D6D6),
        tertiary = Color(0xFFCFCFCF),
        onTertiary = Color(0xFF1C1C1C),
        tertiaryContainer = Color(0xFF2E2E2E),
        onTertiaryContainer = Color(0xFFE6E6E6),
        error = Color(0xFFFFB4AB),
        onError = Color(0xFF690005),
        errorContainer = Color(0xFF93000A),
        onErrorContainer = Color(0xFFFFDAD6),
        background = Color(0xFF000000),
        onBackground = Color(0xFFEDEDED),
        surface = Color(0xFF000000),
        onSurface = Color(0xFFEDEDED),
        surfaceVariant = Color(0xFF262626),
        onSurfaceVariant = Color(0xFFB3B3B3),
        surfaceTint = a,
        inverseSurface = Color(0xFFEDEDED),
        inverseOnSurface = Color(0xFF1F1F1F),
        inversePrimary = if (green) Color(0xFF10522B) else lerp(a, Color(0xFF0A0A0A), 0.30f),
        outline = Color(0xFF8A8A8A),
        outlineVariant = if (amoled) Color(0xFF1C1C1C) else Color(0xFF2A2A2A),
        scrim = Color(0xFF000000),
    )
    return base.copy(
        surfaceContainerLowest = Color(0xFF000000),
        surfaceContainerLow = if (amoled) Color(0xFF080808) else Color(0xFF0C0C0C),
        surfaceContainer = if (amoled) Color(0xFF0F0F0F) else Color(0xFF141414),
        surfaceContainerHigh = if (amoled) Color(0xFF161616) else Color(0xFF1C1C1C),
        surfaceContainerHighest = if (amoled) Color(0xFF1E1E1E) else Color(0xFF262626),
    )
}

/** FX Standard Light — white paper, neutral gray containers, the deep green primary. */
internal fun fxLightScheme(accent: Color = FX_GREEN): ColorScheme {
    val green = accent == FX_GREEN
    val a = if (green) PRISM_GREEN_LIGHT else accent.rebalancedForLight()
    return lightColorScheme(
        primary = a,
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = if (green) Color(0xFFC4EFD0) else lerp(a, Color(0xFFFFFFFF), 0.78f),
        onPrimaryContainer = if (green) Color(0xFF07270F) else a.darkPair(),
        secondary = Color(0xFF5E5E5E),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFE8E8E8),
        onSecondaryContainer = Color(0xFF1F1F1F),
        tertiary = Color(0xFF545454),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFE4E4E4),
        onTertiaryContainer = Color(0xFF1A1A1A),
        error = Color(0xFFBA1A1A),
        onError = Color(0xFFFFFFFF),
        errorContainer = Color(0xFFFFDAD6),
        onErrorContainer = Color(0xFF690005),
        background = Color(0xFFFFFFFF),
        onBackground = Color(0xFF1A1A1A),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF1A1A1A),
        surfaceVariant = Color(0xFFE4E4E4),
        onSurfaceVariant = Color(0xFF555555),
        surfaceTint = a,
        inverseSurface = Color(0xFF2B2B2B),
        inverseOnSurface = Color(0xFFF4F4F4),
        inversePrimary = PRISM_GREEN_DARK,
        outline = Color(0xFF737373),
        outlineVariant = Color(0xFFD4D4D4),
        scrim = Color(0xFF000000),
    ).copy(
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF6F6F6),
        surfaceContainer = Color(0xFFF0F0F0),
        surfaceContainerHigh = Color(0xFFEAEAEA),
        surfaceContainerHighest = Color(0xFFE4E4E4),
    )
}

/** Custom accents need a dark-mode primary that still clears the black ground. */
private fun Color.rebalancedForDark(): Color = lerp(this, Color(0xFFFFFFFF), 0.42f)

/** Custom accents in light mode need a primary deep enough for white text. */
private fun Color.rebalancedForLight(): Color = lerp(this, Color(0xFF0A0A0A), 0.30f)

/** Deep pair (on-primary) for a custom accent. */
private fun Color.darkPair(): Color = lerp(this, Color(0xFF0A0A0A), 0.62f)

/** Bright pair (on-primary-container) for a custom accent. */
private fun Color.lightPair(): Color = lerp(this, Color(0xFFFFFFFF), 0.78f)

// ------------------------------------------------------------------ M3 type + shapes

/** The M3 scale set in Vazir. Persian reads one grade quieter, so weights bump one step. */
private fun fxTypography(): Typography {
    val t = Typography()
    fun TextStyle.v(weight: FontWeight) = copy(fontFamily = Vazir, fontWeight = weight)
    return t.copy(
        displayLarge = t.displayLarge.v(FontWeight.SemiBold),
        displayMedium = t.displayMedium.v(FontWeight.SemiBold),
        displaySmall = t.displaySmall.v(FontWeight.SemiBold),
        headlineLarge = t.headlineLarge.v(FontWeight.SemiBold),
        headlineMedium = t.headlineMedium.v(FontWeight.Medium),
        headlineSmall = t.headlineSmall.v(FontWeight.Medium),
        titleLarge = t.titleLarge.v(FontWeight.Medium),
        titleMedium = t.titleMedium.v(FontWeight.Medium),
        titleSmall = t.titleSmall.v(FontWeight.Medium),
        bodyLarge = t.bodyLarge.v(FontWeight.Normal),
        bodyMedium = t.bodyMedium.v(FontWeight.Normal),
        bodySmall = t.bodySmall.v(FontWeight.Normal),
        labelLarge = t.labelLarge.v(FontWeight.Medium),
        labelMedium = t.labelMedium.v(FontWeight.Normal),
        labelSmall = t.labelSmall.v(FontWeight.Normal),
    )
}

/** The M3 shape tokens with deliberate contrast: chips and filters stay pills inline. */
private fun fxShapes(): Shapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

/** The emphasized variant of a scale style: one weight up, tracking one notch tighter. */
internal fun TextStyle.fxEmphasized(): TextStyle = copy(
    fontWeight = when (fontWeight) {
        FontWeight.Normal -> FontWeight.Medium
        FontWeight.Medium -> FontWeight.SemiBold
        FontWeight.SemiBold -> FontWeight.Bold
        else -> FontWeight.Bold
    },
    letterSpacing = ((letterSpacing ?: 0.sp).value - 0.2f).sp,
)

// ------------------------------------------------------------------ bridge palette

/**
 * The shell bridge: every field reads off the M3 scheme, so the legacy pages (which draw
 * through [SxColors]) sit on the same system as the Material components on screen.
 * The Prism fields describe the glass material itself.
 */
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
    /** Secondary role: supporting hierarchy, live/positive values. */
    val secondary: Color,
    /** Tertiary role: engines, extra hierarchy. */
    val tertiary: Color,
    /** Highest container level (the nav bar, dialogs). */
    val surfaceHighest: Color,
    /** Container fill for panels (legacy name kept). */
    val glassFill: Color,
    /** Raised container fill (legacy name kept). */
    val glassFillHigh: Color,
    /** Hairline separator. */
    val hairline: Color,
    /** Alias of the outline. */
    val specular: Color,
    /** Decorative glows are off; kept for API compatibility. */
    val glow: Boolean = false,
    /** Command rail and other chrome. */
    val nav: Color,
    /** Map sea / land / borders. */
    val mapSea: Color,
    val mapLand: Color,
    val mapBorder: Color,
    val hero: HeroStyle = HeroStyle.ARCS,
    /** User switch for map motion (kept for API compatibility). */
    val mapAnim: Boolean = true,
    /** Second stop of the signal gradient. */
    val accent2: Color,
    /** Dot grid visibility (kept for API compatibility; Prism stage draws none). */
    val gridAlpha: Float = 0f,
    /** Frosted fill of a glass pane — FX 8.1: a solid opaque surface fill. */
    val glassTint: Color = Color(0xFF141414),
    /** Solid opaque fill of a raised pane. */
    val glassTintHigh: Color = Color(0xFF1C1C1C),
    /** Retained for compatibility; the standard pane draws the plain hairline. */
    val glassEdgeTop: Color = Color(0xFF2A2A2A),
    /** Retained for compatibility; the standard pane draws the plain hairline. */
    val glassEdgeLow: Color = Color(0xFF2A2A2A),
    /** Aurora strength — always 0 on FX 8.1 (flat standard stage, no glows). */
    val prism: Float = 0f,
) {
    /** Signal gradient — FX 8.1 keeps it flat: the accent itself, no second hue. */
    fun accentGrad(vertical: Boolean = true): Brush = Brush.verticalGradient(listOf(accent, accent))

    /** Ping quality -> status color. */
    fun pingColor(ms: Long?, timedOut: Boolean = false): Color = when (pingQuality(ms, timedOut)) {
        PingQuality.GREAT -> good
        PingQuality.GOOD -> Color(0xFF38B2A3)
        PingQuality.SLOW -> warn
        PingQuality.BAD -> bad
        PingQuality.UNKNOWN -> textFaint
    }
}

val LocalSx = staticCompositionLocalOf { fxSxFor(fxDarkScheme(), ShellPrefs(), AnimLevel.FULL) }

/** WCAG relative luminance, computed locally: the reliable skin test. */
private fun Color.lum(): Float {
    fun ch(v: Float): Float = if (v <= 0.03928f) v / 12.92f else Math.pow(((v + 0.055f) / 1.055f).toDouble(), 2.4).toFloat()
    return 0.2126f * ch(red) + 0.7152f * ch(green) + 0.0722f * ch(blue)
}

/** Derives the whole bridge (Material roles + Prism material) from a Material scheme. */
private fun fxSxFor(s: ColorScheme, prefs: ShellPrefs, anim: AnimLevel): SxColors {
    val lightBg = s.background.lum() > 0.5f
    val amoledish = !lightBg && s.background.lum() < 0.02f
    return SxColors(
        light = lightBg,
        bgTop = s.background,
        bgBottom = s.surfaceContainerLowest,
        surface = s.surfaceContainerLow,
        surfaceHigh = s.surfaceContainerHigh,
        stroke = s.outlineVariant,
        text = s.onSurface,
        textDim = s.onSurfaceVariant,
        textFaint = s.outline,
        accent = s.primary,
        onAccent = s.onPrimary,
        good = if (lightBg) PRISM_GREEN_LIGHT else PRISM_GREEN_DARK,
        warn = if (lightBg) Color(0xFFC77700) else Color(0xFFFFB74D),
        bad = s.error,
        radius = 16.dp,
        textScale = prefs.textScale,
        compact = prefs.compact,
        button = prefs.button,
        anim = anim,
        secondary = s.secondary,
        tertiary = s.tertiary,
        surfaceHighest = s.surfaceContainerHighest,
        glassFill = s.surfaceContainer,
        glassFillHigh = s.surfaceContainerHigh,
        hairline = s.outlineVariant,
        specular = s.outlineVariant,
        nav = s.surfaceContainer,
        mapSea = s.surfaceContainerLowest,
        mapLand = s.surfaceContainerHigh,
        mapBorder = s.surfaceContainerLow,
        accent2 = s.primary,
        glassTint = if (lightBg) Color(0xFFF0F0F0) else Color(0xFF0C0C0C),
        glassTintHigh = if (lightBg) Color(0xFFEAEAEA) else Color(0xFF1C1C1C),
        glassEdgeTop = s.outlineVariant,
        glassEdgeLow = s.outlineVariant,
        prism = 0f,
    )
}

// ------------------------------------------------------------------ the stage

/**
 * The FX 8.1 stage: one flat, standard surface — solid ground, no aurora, no
 * glows, no gradient. Calm black; the panes sit on it as solid blocks.
 */
internal fun DrawScope.drawPrism(sx: SxColors, size: Size, boost: Float = 1f) {
    drawRect(sx.bgTop)
}

/** The stage behind a whole page: the flat standard ground, edge to edge. */
fun Modifier.sxBackdrop(sx: SxColors): Modifier = this.drawBehind { drawPrism(sx, size) }

/**
 * A standard pane (the ZedSecure Bento block, dependency-free): a solid opaque
 * surface fill with a 1dp hairline outline — no blur, no translucency, no glow.
 * Every screen in the app sits on this one material.
 */
@Composable
fun FxGlass(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    raised: Boolean = false,
    tint: Color? = null,
    blur: Dp = 22.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    val sx = LocalSx.current
    val fill = tint ?: if (raised) sx.glassFillHigh else sx.glassFill
    Box(modifier.clip(shape).drawBehind {
        drawRect(fill)
        drawRect(color = sx.hairline, style = Stroke(width = 1.dp.toPx()))
    }) {
        content()
    }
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
 * The standard pane (every card, row and pill in the app): a solid opaque fill
 * from the neutral surface ladder, with a 1dp hairline outline. The highlight
 * variant tints the fill toward the accent for selected/active states.
 */
fun Modifier.sxCard(sx: SxColors, shape: Shape = RoundedCornerShape(16.dp), highlight: Boolean = false): Modifier {
    val fill = if (highlight) lerp(sx.glassFill, sx.accent, if (sx.light) 0.14f else 0.18f) else sx.glassFill
    val edge = if (highlight) lerp(sx.hairline, sx.accent, 0.40f) else sx.hairline
    return this
        .clip(shape)
        .drawBehind {
            drawRect(fill)
            drawRect(color = edge, style = Stroke(width = 1.dp.toPx()))
        }
}

@Composable
fun Modifier.sxClick(onClick: () -> Unit): Modifier {
    val source = remember { MutableInteractionSource() }
    return this.clickable(interactionSource = source, indication = ripple(), onClick = onClick)
}

/** Hairline rule used as the visual separator everywhere. */
@Composable
fun DividerLine(modifier: Modifier = Modifier) {
    HorizontalDivider(modifier = modifier.fillMaxWidth(), thickness = 1.dp, color = LocalSx.current.hairline)
}

/**
 * The flag in a Prism rounded-square container — the real flag asset, never an emoji.
 */
@Composable
fun FlagBox(code: String?, size: Dp = 28.dp, modifier: Modifier = Modifier) {
    val sx = LocalSx.current
    val res = remember(code) { CountryFlagResources.drawableFor(code) }
    Box(
        modifier.size(width = size * 1.24f, height = size).clip(RoundedCornerShape(8.dp)),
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

/** M3 tonal icon container: secondary-container circle holding the glyph. */
@Composable
fun IconBox(icon: ImageVector, modifier: Modifier = Modifier, size: Dp = 40.dp, tint: Color = LocalSx.current.accent, filled: Boolean = false) {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier.size(size).clip(CircleShape)
            .background(if (filled) tint else scheme.secondaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, null, tint = if (filled) Color.White else scheme.onSecondaryContainer, modifier = Modifier.size(size * 0.5f))
    }
}

/**
 * Latency read-out: a color dot and the number in a frosted capsule.
 */
@Composable
fun PingPill(ms: Long?, modifier: Modifier = Modifier, measuring: Boolean = false, failed: Boolean = false) {
    val sx = LocalSx.current
    val color = sx.pingColor(ms, timedOut = failed && ms == null)
    Row(
        modifier.clip(RoundedCornerShape(50)).sxCard(sx, shape = RoundedCornerShape(50)).padding(horizontal = 10.dp, vertical = 5.dp),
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

/** Prism chip: frosted fill when selected, hairline otherwise; pill shape. */
@Composable
fun SChip(text: String, modifier: Modifier = Modifier, selected: Boolean = false, icon: ImageVector? = null, color: Color? = null, onClick: (() -> Unit)? = null) {
    val scheme = MaterialTheme.colorScheme
    val sx = LocalSx.current
    val tint = color ?: if (selected) scheme.primary else scheme.onSurfaceVariant
    Row(
        modifier
            .clip(RoundedCornerShape(50))
            .sxCard(sx, shape = RoundedCornerShape(50), highlight = selected)
            .then(if (onClick != null) Modifier.sxClick(onClick) else Modifier)
            .padding(horizontal = 14.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
        }
        SText(text, size = 12.5.sp, weight = if (selected) FontWeight.SemiBold else FontWeight.Medium, color = tint)
    }
}

/** Section label of the M3 language: a tonal caption with letter-spacing, never a bold bar. */
@Composable
fun SectionTitle(title: String, modifier: Modifier = Modifier, trailing: @Composable RowScope.() -> Unit = {}) {
    val sx = LocalSx.current
    Row(
        modifier.fillMaxWidth().padding(top = 20.dp, bottom = 8.dp, start = 2.dp, end = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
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

/** M3 icon button: the standard 48dp target with the scheme's onSurfaceVariant glyph. */
@Composable
fun RoundIconButton(icon: ImageVector, onClick: () -> Unit, modifier: Modifier = Modifier, size: Dp = 48.dp, tint: Color = LocalSx.current.text) {
    androidx.compose.material3.IconButton(onClick = onClick, modifier = modifier.size(size)) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(22.dp))
    }
}

/** Zone headline: the M3 headline (32sp, emphasized) with an optional caption below. */
@Composable
fun ScreenTitle(title: String, modifier: Modifier = Modifier, subtitle: String? = null, actions: @Composable RowScope.() -> Unit = {}) {
    Column(modifier.fillMaxWidth().padding(top = 4.dp, bottom = 14.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                title,
                style = MaterialTheme.typography.headlineMedium.fxEmphasized(),
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(6.dp), content = actions)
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

/** M3 icon button, flat variant: no container, used for back rows and compact tool buttons. */
@Composable
internal fun RoundIconButtonFlat(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: androidx.compose.ui.graphics.Color = LocalSx.current.text,
    iconSize: androidx.compose.ui.unit.Dp = 24.dp,
    size: androidx.compose.ui.unit.Dp = 48.dp,
) {
    androidx.compose.material3.IconButton(onClick = onClick, modifier = modifier.size(size)) {
        Icon(icon, description, tint = tint, modifier = Modifier.size(iconSize))
    }
}

/** The M3 switch: the standard Material component with the scheme's roles. */
@Composable
fun SToggle(checked: Boolean, onChange: (Boolean) -> Unit, enabled: Boolean = true) {
    androidx.compose.material3.Switch(
        checked = checked,
        onCheckedChange = if (enabled) onChange else null,
    )
}

// ------------------------------------------------------------------ shell theme

/** Dark default: Prism Night palette, RTL, animation budget from settings + power mode. */
@Composable
fun SimorghShellTheme(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val store = remember(context) { ShellPrefsStore.get(context) }
    val prefs by store.prefsFlow.collectAsStateWithLifecycle()
    val powerFlow = remember(context) { PowerMode.flow(context) }
    val initialPower = remember(context) { PowerMode.current(context) }
    val power by powerFlow.collectAsStateWithLifecycle(initialPower)
    val systemDark = androidx.compose.foundation.isSystemInDarkTheme()
    val anim = animLevelFor(power, prefs.anim)
    val accent = Color(prefs.accent)
    val scheme = remember(prefs, systemDark, anim) {
        when (prefs.skin) {
            Skin.SYSTEM -> if (systemDark) fxDarkScheme(accent) else fxLightScheme(accent)
            Skin.LIGHT -> fxLightScheme(accent)
            Skin.DARK -> fxDarkScheme(accent)
            Skin.AMOLED -> fxDarkScheme(accent, amoled = true)
            Skin.MONO -> fxDarkScheme(Color(0xFFE8E8E8), amoled = true)
        }
    }
    val colors = remember(scheme, prefs, anim) { fxSxFor(scheme, prefs, anim) }
    // Every page (including the engine settings and tool pages) draws with these colours.
    remember(colors) { com.uacspoofer.mobile.ui.theme.UacThemeState.override = colors.toPagePalette(); 0 }
    val typography = remember { fxTypography() }
    val shapes = remember { fxShapes() }
    MaterialTheme(colorScheme = scheme, typography = typography, shapes = shapes) {
        CompositionLocalProvider(
            LocalSx provides colors,
            LocalLayoutDirection provides LayoutDirection.Rtl,
            LocalHomePersian provides true,
            content = content,
        )
    }
}

internal fun SxColors.toPagePalette() = com.uacspoofer.mobile.ui.theme.shellPalette(
    light = light, bg = bgTop, surface = surface, surfaceHigh = surfaceHigh, stroke = stroke,
    text = text, textDim = textDim, accent = accent, good = good, warn = warn, bad = bad,
)

/**
 * The three power modes drive every animation in the shell:
 * BALANCED = what the user picked, SAVER = at most REDUCED, ULTRA = OFF (static).
 */
fun animLevelFor(power: PowerMode, chosen: AnimLevel): AnimLevel = when {
    power == PowerMode.ULTRA -> AnimLevel.OFF
    power == PowerMode.SAVER && chosen == AnimLevel.FULL -> AnimLevel.REDUCED
    else -> chosen
}
