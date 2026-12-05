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

val Vazir = FontFamily(
    Font(R.font.vazirmatn_ui_fd_regular, FontWeight.Normal),
    Font(R.font.vazirmatn_ui_fd_medium, FontWeight.Medium),
    Font(R.font.vazirmatn_ui_fd_semibold, FontWeight.SemiBold),
    Font(R.font.vazirmatn_ui_fd_bold, FontWeight.Bold),
)

/** FX Expressive brand roles: blue primary, mint secondary, violet tertiary. */
private val FX_BLUE = Color(0xFF0A84FF)
private val FX_CYAN = Color(0xFF64D2FF)
private val FX_MINT = Color(0xFF2DD6BC)
private val FX_MINT_DEEP = Color(0xFF0A8F7A)
private val FX_VIOLET = Color(0xFFB9A3FF)
private val FX_VIOLET_DEEP = Color(0xFF6B4ED6)

// ------------------------------------------------------------------ motion

/**
 * Motion rules (Material 3 Expressive applied to the stable track): springs only, tweens never.
 * Spatial specs (bouncy, ~0.6 damping) animate position/size/scale; effects specs (critically
 * damped) animate color/opacity. The animation budget switch replaces them with snap().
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
    /** Secondary role (mint): supporting hierarchy, live/positive, active nav labels. */
    val secondary: Color = FX_MINT,
    /** Tertiary role (violet): engines, extra hierarchy, the hero gradient's pull. */
    val tertiary: Color = FX_VIOLET,
    /** Highest container of the five-level ladder (dock, dialogs). */
    val surfaceHighest: Color = Color(0xFF21314F),
    /** Container fill for cards (the low level of the tonal ladder; legacy name kept). */
    val glassFill: Color = Color(0xFF141E33),
    /** Raised container fill (the mid level; legacy name kept). */
    val glassFillHigh: Color = Color(0xFF1A2742),
    /** Card outline. */
    val hairline: Color = Color(0xFF263352),
    /** Alias of the outline. */
    val specular: Color = Color(0xFF263352),
    /** Decorative glows are off; kept for API compatibility. */
    val glow: Boolean = false,
    /** Bottom dock and other chrome. */
    val nav: Color = glassFill,
    /** Map sea / land / borders. */
    val mapSea: Color = Color(0xFF0A1526),
    val mapLand: Color = Color(0xFF22334F),
    val mapBorder: Color = Color(0xFF16243C),
    val hero: HeroStyle = HeroStyle.ARCS,
    /** User switch for map motion; the power mode still caps it (see [mapMotionFor]). */
    val mapAnim: Boolean = true,
    /** Second stop of the brand accent gradient (violet pull in Expressive). */
    val accent2: Color = FX_CYAN,
    /** Dot grid visibility (kept for API compatibility; the clean backdrop draws none). */
    val gridAlpha: Float = 0f,
)

val LocalSx = staticCompositionLocalOf { lightColors(ShellPrefs(), AnimLevel.FULL) }

/** Brand gradient: the hero button, the active power state, and nothing else. */
fun SxColors.accentGrad(vertical: Boolean = true): Brush = if (vertical) {
    Brush.verticalGradient(listOf(accent, accent2))
} else {
    Brush.horizontalGradient(listOf(accent2, accent))
}

/**
 * FX Expressive dark theme: deep indigo-navy page, a five-level tonal container ladder
 * (the skill's replacement for opacity-based elevation), three real color roles — blue
 * primary, mint secondary, violet tertiary — and one hairline reserved for the chrome.
 * Containment is carried by the fills, not by borders on every card.
 */
private fun darkColors(p: ShellPrefs, amoled: Boolean, anim: AnimLevel): SxColors {
    val accent = lerp(Color(p.accent), Color.White, 0.10f)
    val bg = if (amoled) Color(0xFF000000) else Color(0xFF0B1122)
    return SxColors(
        light = false, bgTop = bg, bgBottom = if (amoled) bg else Color(0xFF070B18),
        surface = if (amoled) Color(0xFF12161F) else Color(0xFF141E33),
        surfaceHigh = if (amoled) Color(0xFF1A1F2B) else Color(0xFF1A2742),
        stroke = if (amoled) Color(0xFF232832) else Color(0xFF263352),
        text = Color(0xFFEEF2FB), textDim = Color(0xFF97A3C0), textFaint = Color(0xFF6C7799),
        accent = accent, onAccent = Color.White,
        good = Color(0xFF30D158), warn = Color(0xFFFFB020), bad = Color(0xFFFF6961),
        secondary = FX_MINT, tertiary = FX_VIOLET,
        surfaceHighest = if (amoled) Color(0xFF20262F) else Color(0xFF21314F),
        radius = (p.radius + 4).dp, textScale = p.textScale, compact = p.compact, button = p.button, anim = anim,
        glassFill = if (amoled) Color(0xFF12161F) else Color(0xFF141E33),
        glassFillHigh = if (amoled) Color(0xFF1A1F2B) else Color(0xFF1A2742),
        hairline = if (amoled) Color(0xFF232832) else Color(0xFF263352),
        specular = if (amoled) Color(0xFF232832) else Color(0xFF263352),
        nav = if (amoled) Color(0xFF10141B) else Color(0xFF16203A),
        mapSea = if (amoled) Color(0xFF0A0D14) else Color(0xFF0A1526),
        mapLand = if (amoled) Color(0xFF22262E) else Color(0xFF22334F),
        mapBorder = if (amoled) Color(0xFF0A0D14) else Color(0xFF16243C),
        accent2 = lerp(FX_CYAN, FX_VIOLET, 0.35f),
    )
}

/** FX Expressive light theme: paper surfaces on a cool blue-gray page, darker mint/violet
 * role variants that hold 4.5:1 contrast on white. */
private fun lightColors(p: ShellPrefs, anim: AnimLevel): SxColors {
    val accent = Color(p.accent)
    return SxColors(
        light = true, bgTop = Color(0xFFF2F6FD), bgBottom = Color(0xFFE9EFF8),
        surface = Color.White, surfaceHigh = Color(0xFFEEF3FA),
        stroke = Color(0xFFD9E2EF),
        text = Color(0xFF17203A), textDim = Color(0xFF55617E), textFaint = Color(0xFF8B95AC),
        accent = accent, onAccent = Color.White,
        good = Color(0xFF1F8A4C), warn = Color(0xFFC77700), bad = Color(0xFFC0504D),
        secondary = FX_MINT_DEEP, tertiary = FX_VIOLET_DEEP,
        surfaceHighest = Color(0xFFE4EBF5),
        radius = (p.radius + 4).dp, textScale = p.textScale, compact = p.compact, button = p.button, anim = anim,
        glassFill = Color.White,
        glassFillHigh = Color(0xFFEEF3FA),
        hairline = Color(0xFFD9E2EF),
        specular = Color(0xFFD9E2EF),
        nav = Color.White,
        mapSea = Color(0xFFDCE6F2), mapLand = Color(0xFFB9C8DC), mapBorder = Color(0xFFC4D2E4),
        accent2 = lerp(FX_CYAN, FX_VIOLET, 0.25f),
    )
}

private fun monoColors(p: ShellPrefs, anim: AnimLevel): SxColors = darkColors(p.copy(accent = 0xFFE8E8E8), true, anim).copy(
    accent = Color(0xFFEDEDED), onAccent = Color.Black, good = Color(0xFFDADADA), warn = Color(0xFFBDBDBD), bad = Color(0xFF9E9E9E),
    accent2 = Color(0xFFF3F3F3),
)

/** Theme for the shell: FX Studio palette (dark default), RTL, animation budget from settings + power mode. */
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

/** The full 48-role Material scheme wired to the three real brand roles — the skill's
 * "use all roles" rule: mint secondary, violet tertiary, a genuine five-level container
 * ladder, and role-tinted containers instead of primary-on-everything. */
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
 * The card — Expressive containment: the tonal fill itself carries the elevation
 * (no border on every card), on a large 26dp radius. Light theme adds a whisper of shadow.
 */
fun Modifier.sxCard(sx: SxColors, shape: Shape = RoundedCornerShape(sx.radius + 6.dp), highlight: Boolean = false): Modifier =
    this
        .then(if (sx.light) Modifier.shadow(2.dp, shape, clip = true, ambientColor = CARD_SHADOW, spotColor = CARD_SHADOW) else Modifier.clip(shape))
        .background(if (highlight) lerp(sx.surfaceHigh, sx.accent, 0.16f) else sx.surface)

/** The page backdrop: one quiet vertical wash. Nothing else — clean, flat, professional. */
fun Modifier.sxBackdrop(sx: SxColors): Modifier = this.drawWithCache {
    val bg = Brush.verticalGradient(listOf(sx.bgTop, sx.bgBottom))
    onDrawBehind { drawRect(bg) }
}

private val CARD_SHADOW = Color(0x1A000000)

@Composable
fun Modifier.sxClick(onClick: () -> Unit): Modifier {
    val source = remember { MutableInteractionSource() }
    return this.clickable(interactionSource = source, indication = ripple(), onClick = onClick)
}

@Composable
fun FlagBox(code: String?, size: Dp = 28.dp, modifier: Modifier = Modifier) {
    val sx = LocalSx.current
    val res = remember(code) { CountryFlagResources.drawableFor(code) }
    // Rounded-square tile (Expressive FAB form) instead of the old pill flag frame.
    val shape = RoundedCornerShape(size * 0.24f)
    Box(
        modifier.size(width = size * 1.3f, height = size).clip(shape).background(sx.glassFillHigh),
        contentAlignment = Alignment.Center,
    ) {
        if (res != null) {
            Image(painterResource(res), null, contentScale = ContentScale.Crop, modifier = Modifier.matchParentSize())
        } else {
            Icon(Icons.Outlined.Public, null, tint = sx.textDim, modifier = Modifier.size(size * 0.7f))
        }
    }
}

/** Icon tile: the Expressive rounded square (FAB form) that carries the row's icon.
 * Containment is the tonal fill — no border. */
@Composable
fun IconBox(icon: ImageVector, modifier: Modifier = Modifier, size: Dp = 44.dp, tint: Color = LocalSx.current.accent, filled: Boolean = false) {
    val shape = RoundedCornerShape(size * 0.30f)
    Box(
        modifier.size(size).clip(shape)
            .background(if (filled) tint else tint.copy(alpha = 0.13f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, null, tint = if (filled) Color.White else tint, modifier = Modifier.size(size * 0.5f))
    }
}

@Composable
fun PingPill(ms: Long?, modifier: Modifier = Modifier, measuring: Boolean = false, failed: Boolean = false) {
    val sx = LocalSx.current
    val color = sx.pingColor(ms, timedOut = failed && ms == null)
    Row(
        modifier.clip(RoundedCornerShape(50)).background(color.copy(alpha = if (sx.light) 0.10f else 0.16f)).padding(horizontal = 10.dp, vertical = 5.dp),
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
            .background(
                when {
                    selected && color == null -> sx.accent.copy(alpha = if (sx.light) 0.12f else 0.18f)
                    color != null -> color.copy(alpha = 0.12f)
                    else -> sx.glassFillHigh
                }
            )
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

/** The switch: a solid capsule track (accent on, tonal off) with a spring-sliding knob. */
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
        if (!checked) drawRoundRect(color = sx.hairline, cornerRadius = trackR, style = Stroke(1.dp.toPx()))
        val pad = 4.dp.toPx()
        val x0 = pad
        val x1 = size.width - knobD.toPx() - pad
        val knobX = if (rtl) x1 + (x0 - x1) * p else x0 + (x1 - x0) * p
        drawCircle(Color.White, radius = knobD.toPx() / 2f, center = Offset(knobX + knobD.toPx() / 2f, size.height / 2f))
    }
}

/** Section label: a small accent diamond (shape variety — the sharp counterpoint)
 * and a bold caption. */
@Composable
fun SectionTitle(title: String, modifier: Modifier = Modifier, trailing: @Composable RowScope.() -> Unit = {}) {
    val sx = LocalSx.current
    Row(
        modifier.fillMaxWidth().padding(top = 22.dp, bottom = 10.dp, start = 6.dp, end = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(9.dp).clip(FxSh.diamond()).background(sx.accent))
        Spacer(Modifier.width(9.dp))
        SText(title, size = 13.5.sp, weight = FontWeight.Bold, color = sx.textDim, modifier = Modifier.weight(1f))
        trailing()
    }
}

@Composable
fun RoundIconButton(icon: ImageVector, onClick: () -> Unit, modifier: Modifier = Modifier, size: Dp = 48.dp, tint: Color = LocalSx.current.text) {
    val sx = LocalSx.current
    // Rounded square (the Expressive FAB form) — never the plain circle the skill bans.
    Box(
        modifier.size(size).sxCard(sx, RoundedCornerShape(size * 0.30f)).sxClick(onClick),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, null, tint = tint, modifier = Modifier.size(22.dp)) }
}

/** Zone title: the display headline of a top-level zone (28sp bold, optional caption below). */
@Composable
fun ScreenTitle(title: String, modifier: Modifier = Modifier, subtitle: String? = null, actions: @Composable RowScope.() -> Unit = {}) {
    Column(modifier.fillMaxWidth().padding(top = 6.dp, bottom = 14.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            SText(title, size = 28.sp, weight = FontWeight.Bold, modifier = Modifier.weight(1f))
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
