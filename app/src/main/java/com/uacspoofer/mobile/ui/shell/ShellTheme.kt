@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.uacspoofer.mobile.ui.shell


import android.os.Build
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
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.BlurEffect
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
import kotlin.math.max

/*
 * FX PRISM 8.0 — the design core, synthesized from four references:
 *
 *  - Now in Android (Google): the token architecture — a full Material 3 role set,
 *    the M3 type scale set in Vazir, M3 shape tokens, and a gradient stage behind
 *    every screen instead of flat backgrounds.
 *  - ProtonVPN: the identity of the connection screen — the deep-navy night skin,
 *    the protected-green accent (#2CFFCC family), and the home hierarchy
 *    (status word → connect action → location → recents → quiet stats).
 *  - IVPN: the privacy-first restraint — muted labels, hairline statistics,
 *    an OLED true-black skin, and one accent doing all the talking.
 *  - ZedSecure: the glass material — every surface is a frosted pane: a blurred
 *    copy of the aurora behind it, a translucent tint, and a specular hairline
 *    edge that catches the light on its top rim.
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

/** FX Prism blue seed — the iOS-blue brand stays the primary of the default schemes. */
private val FX_BLUE = Color(0xFF0A84FF)

/** ProtonVPN's protected green, tuned for FX: the "you are safe" voice of the night skin. */
internal val PRISM_GREEN_DARK = Color(0xFF2CFFCC)
internal val PRISM_GREEN_LIGHT = Color(0xFF1C9C7C)

/**
 * Prism Night — the dark scheme from the FX seed: a deep indigo-navy shell (the
 * ProtonVPN upsell-navy depth), a bright sky-blue primary family, the NIA purple
 * tertiary, and the quiet five-step container ladder the glass panels float over.
 */
internal fun fxDarkScheme(accent: Color = FX_BLUE, amoled: Boolean = false): ColorScheme {
    val a = if (accent == FX_BLUE) accent else accent.rebalancedForDark()
    val base = darkColorScheme(
        primary = if (accent == FX_BLUE) Color(0xFF8FB8FF) else a,
        onPrimary = if (accent == FX_BLUE) Color(0xFF00294A) else a.darkPair(),
        primaryContainer = if (accent == FX_BLUE) Color(0xFF1C4B8F) else lerp(a, Color(0xFF060B16), 0.42f),
        onPrimaryContainer = if (accent == FX_BLUE) Color(0xFFD9E4FF) else a.lightPair(),
        secondary = Color(0xFFA9C0D6),
        onSecondary = Color(0xFF17323F),
        secondaryContainer = Color(0xFF2E485B),
        onSecondaryContainer = Color(0xFFC5E3F5),
        tertiary = Color(0xFFC9BDFF),
        onTertiary = Color(0xFF32205E),
        tertiaryContainer = Color(0xFF493980),
        onTertiaryContainer = Color(0xFFE5DEFF),
        error = Color(0xFFFFB4AB),
        onError = Color(0xFF690005),
        errorContainer = Color(0xFF93000A),
        onErrorContainer = Color(0xFFFFDAD6),
        background = if (amoled) Color(0xFF000000) else Color(0xFF060B16),
        onBackground = Color(0xFFE3E8EF),
        surface = if (amoled) Color(0xFF000000) else Color(0xFF060B16),
        onSurface = Color(0xFFE3E8EF),
        surfaceVariant = Color(0xFF2A3441),
        onSurfaceVariant = Color(0xFFB9C3D5),
        surfaceTint = a,
        inverseSurface = Color(0xFFE3E8EF),
        inverseOnSurface = Color(0xFF2A3441),
        inversePrimary = if (accent == FX_BLUE) Color(0xFF1C4B8F) else lerp(a, Color(0xFF060B16), 0.30f),
        outline = Color(0xFF8A93A3),
        outlineVariant = if (amoled) Color(0xFF161B22) else Color(0xFF39465C),
        scrim = Color(0xFF000000),
    )
    return base.copy(
        surfaceContainerLowest = if (amoled) Color(0xFF000000) else Color(0xFF040810),
        surfaceContainerLow = if (amoled) Color(0xFF08090C) else Color(0xFF0A1120),
        surfaceContainer = if (amoled) Color(0xFF0D0F14) else Color(0xFF0E1626),
        surfaceContainerHigh = if (amoled) Color(0xFF12151B) else Color(0xFF142034),
        surfaceContainerHighest = if (amoled) Color(0xFF181C23) else Color(0xFF1C2A44),
    )
}

/** Prism Day — the light scheme: cool paper neutrals, ink text, tonal primary family. */
internal fun fxLightScheme(accent: Color = FX_BLUE): ColorScheme {
    val a = if (accent == FX_BLUE) Color(0xFF0B57D0) else accent.rebalancedForLight()
    return lightColorScheme(
        primary = a,
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = if (accent == FX_BLUE) Color(0xFFD7E3FF) else lerp(a, Color(0xFFFFFFFF), 0.78f),
        onPrimaryContainer = if (accent == FX_BLUE) Color(0xFF002A62) else a.darkPair(),
        secondary = Color(0xFF545F71),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFD9E2F1),
        onSecondaryContainer = Color(0xFF101C26),
        tertiary = Color(0xFF6D56BC),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFE7DEFF),
        onTertiaryContainer = Color(0xFF251453),
        error = Color(0xFFBA1A1A),
        onError = Color(0xFFFFFFFF),
        errorContainer = Color(0xFFFFDAD6),
        onErrorContainer = Color(0xFF690005),
        background = Color(0xFFF6F8FD),
        onBackground = Color(0xFF191C20),
        surface = Color(0xFFF6F8FD),
        onSurface = Color(0xFF191C20),
        surfaceVariant = Color(0xFFDDE3EE),
        onSurfaceVariant = Color(0xFF43474F),
        surfaceTint = a,
        inverseSurface = Color(0xFF2E3136),
        inverseOnSurface = Color(0xFFF0F1F5),
        inversePrimary = Color(0xFF8FB8FF),
        outline = Color(0xFF74777F),
        outlineVariant = Color(0xFFC9CDD8),
        scrim = Color(0xFF000000),
    ).copy(
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF0F3FA),
        surfaceContainer = Color(0xFFEAEEF6),
        surfaceContainerHigh = Color(0xFFE4E9F2),
        surfaceContainerHighest = Color(0xFFDEE4EE),
    )
}

/** Custom accents need a dark-mode primary that still clears the dark background. */
private fun Color.rebalancedForDark(): Color = lerp(this, Color(0xFFFFFFFF), 0.42f)

/** Custom accents in light mode need a primary deep enough for white text. */
private fun Color.rebalancedForLight(): Color = lerp(this, Color(0xFF000814), 0.30f)

/** Deep pair (on-primary) for a custom accent. */
private fun Color.darkPair(): Color = lerp(this, Color(0xFF000814), 0.62f)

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
    /** Frosted fill of a glass pane (dark: smoke over aurora; light: milk over ivory). */
    val glassTint: Color = Color.White.copy(alpha = 0.075f),
    /** Frosted fill of a raised pane. */
    val glassTintHigh: Color = Color.White.copy(alpha = 0.11f),
    /** Specular edge, top rim (the pane catching the light). */
    val glassEdgeTop: Color = Color.White.copy(alpha = 0.30f),
    /** Specular edge, bottom rim. */
    val glassEdgeLow: Color = Color.White.copy(alpha = 0.05f),
    /** Strength of the aurora glows behind the glass (0 = flat, OLED-quiet). */
    val prism: Float = 1f,
) {
    /** Signal gradient: accent -> cyan (the one gradient the language allows). */
    fun accentGrad(vertical: Boolean = true): Brush = if (vertical) {
        Brush.verticalGradient(listOf(accent, accent2))
    } else {
        Brush.horizontalGradient(listOf(accent2, accent))
    }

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

/** True when the frosted pane should run the real blur (S+ devices, enabled skins). */
internal fun SxColors.canFrost(): Boolean =
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && prism > 0.55f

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
        accent2 = if (lightBg) s.tertiary else lerp(s.primary, Color(0xFF64D2FF), 0.5f),
        glassTint = if (lightBg) Color(0xFFFFFFFF).copy(alpha = 0.66f) else Color(0xFFFFFFFF).copy(alpha = 0.075f),
        glassTintHigh = if (lightBg) Color(0xFFFFFFFF).copy(alpha = 0.78f) else Color(0xFFFFFFFF).copy(alpha = 0.11f),
        glassEdgeTop = if (lightBg) Color(0xFFFFFFFF).copy(alpha = 0.95f) else Color(0xFFFFFFFF).copy(alpha = 0.30f),
        glassEdgeLow = if (lightBg) Color(0xFFFFFFFF).copy(alpha = 0.40f) else Color(0xFFFFFFFF).copy(alpha = 0.05f),
        prism = when {
            lightBg -> 1.06f // Day aurora pushed higher so the panes read on light
            amoledish -> 0.38f // OLED keeps a whisper of aurora; the panes go near-flat
            else -> 1f
        },
    )
}

// ------------------------------------------------------------------ the Prism stage

/**
 * The Prism stage (the NIA gradient background, deepened): a full-bleed aurora —
 * a primary glow falling from the top rim, a violet glow low on the leading edge,
 * a cyan glow low on the trailing edge, over the deepening base. One draw pass,
 * deterministic, no state; [boost] raises the glow when a pane refracts it.
 */
internal fun DrawScope.drawPrism(sx: SxColors, size: Size, boost: Float = 1f) {
    val w = size.width
    val h = size.height
    val reach = max(w, h)
    drawRect(sx.bgTop)
    val p = sx.prism * boost
    if (p <= 0.01f) return
    fun glow(c: Color, alpha: Float, cx: Float, cy: Float, radius: Float) {
        drawCircle(
            brush = Brush.radialGradient(
                colorStops = arrayOf(0f to c.copy(alpha = alpha * p), 1f to c.copy(alpha = 0f)),
                center = Offset(cx, cy),
                radius = radius,
            ),
            radius = radius,
            center = Offset(cx, cy),
        )
    }
    // The primary falls from the top rim, slightly leading of center.
    glow(sx.accent, if (sx.light) 0.34f else 0.26f, w * 0.42f, -h * 0.16f, reach * 0.78f)
    // Violet pools low on the leading side.
    glow(sx.tertiary, if (sx.light) 0.22f else 0.15f, w * 0.08f, h * 1.05f, reach * 0.55f)
    // Cyan glimmers low on the trailing side.
    glow(sx.accent2, if (sx.light) 0.17f else 0.12f, w * 0.95f, h * 1.02f, reach * 0.48f)
    // The base deepens toward the feet — the NIA top-to-bottom gradient.
    drawRect(
        Brush.verticalGradient(
            0f to sx.bgTop.copy(alpha = 0f),
            1f to sx.bgBottom.copy(alpha = 0.9f * if (sx.light) 0.7f else 1f),
            startY = 0f,
            endY = h,
        )
    )
}

/** The stage behind a whole page: the Prism aurora, edge to edge. */
fun Modifier.sxBackdrop(sx: SxColors): Modifier = this.drawBehind { drawPrism(sx, size) }

/**
 * A frosted pane (the ZedSecure material, dependency-free): a copy of the Prism
 * aurora drawn inside the pane and blurred by a real RenderEffect on S+, a
 * translucent tint over it, and a specular hairline rim that brightens on top.
 * Below S (or when the skin is OLED-quiet) the pane falls back to tint + rim only.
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
    val fill = tint ?: if (raised) sx.glassTintHigh else sx.glassTint
    Box(modifier.clip(shape)) {
        if (sx.canFrost()) {
            // The pane refracts the aurora behind it: a copy, blurred on its own layer.
            Box(
                Modifier
                    .matchParentSize()
                    .graphicsLayer { renderEffect = BlurEffect(blur.toPx(), blur.toPx(), TileMode.Clamp) }
                    .drawBehind { drawPrism(sx, size, boost = 1.3f) }
            )
        }
        Box(
            Modifier
                .matchParentSize()
                .drawBehind {
                    drawRect(fill)
                    val rim = 1.dp.toPx()
                    drawRect(
                        brush = Brush.verticalGradient(
                            listOf(sx.glassEdgeTop, sx.glassEdgeLow),
                            startY = 0f,
                            endY = size.height,
                        ),
                        style = Stroke(width = rim),
                    )
                }
        )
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
 * The flat glass pane (the legacy card modifier, now part of the material):
 * a frosted fill plus the specular rim, no layer blur — for rows and dense groups.
 */
fun Modifier.sxCard(sx: SxColors, shape: Shape = RoundedCornerShape(16.dp), highlight: Boolean = false): Modifier {
    val fill = if (highlight) lerp(sx.glassTint, sx.accent, if (sx.light) 0.22f else 0.30f) else sx.glassTint
    val rimTop = if (highlight) lerp(sx.glassEdgeTop, sx.accent, 0.40f) else sx.glassEdgeTop
    return this
        .clip(shape)
        .drawBehind {
            drawRect(fill)
            drawRect(
                brush = Brush.verticalGradient(listOf(rimTop, sx.glassEdgeLow), startY = 0f, endY = size.height),
                style = Stroke(width = 1.dp.toPx()),
            )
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
