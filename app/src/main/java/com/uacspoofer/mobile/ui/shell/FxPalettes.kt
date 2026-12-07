package com.uacspoofer.mobile.ui.shell

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme

/**
 * Mary 8.2 — the palette system: five collections taken one-for-one from the
 * reference sheet the user picked (Minimal Black & White / Masculine / Feminine /
 * Luxury / Fusion), expressed in the ZedSecure Bento language:
 *
 *  - Every DARK ground is the standard pure black (never a blue-black), with a
 *    neutral (or, for Luxury, warm-neutral) container ladder — the palette only
 *    ever speaks through the accents, so nothing muddies.
 *  - Every LIGHT ground is clean white paper (Luxury: champagne cream).
 *  - Each palette carries two accents: the bright tone ("lime" — the idle
 *    connect material) and the deep stage tone (the connected material and the
 *    hero pane), exactly the two stops of the reference gradient cards.
 */

enum class FxPaletteCollection(val fa: String) {
    MINIMAL("مینیمال"),
    MASCULINE("مردانه"),
    FEMININE("زنانه"),
    LUXURY("لوکس"),
    FUSION("فیوژن"),
}

/**
 * A palette of the reference sheet. [swatches] are the literal colors of the
 * reference card (the picker preview: the gradient stops when [gradient], or
 * the chip sequence when not).
 */
enum class FxPalette(
    val collection: FxPaletteCollection,
    val fa: String,
    val swatches: List<Color>,
    val gradient: Boolean,
) {
    MINIMAL(
        FxPaletteCollection.MINIMAL, "سیاه‌وسفید",
        listOf(Color(0xFFFFFFFF), Color(0xFFE5E5E5), Color(0xFF888888), Color(0xFF181818)),
        gradient = false,
    ),
    TITANIUM(
        FxPaletteCollection.MASCULINE, "تیتانیوم",
        listOf(Color(0xFFF1C67D), Color(0xFF98703A)), gradient = true,
    ),
    FOREST(
        FxPaletteCollection.MASCULINE, "جنگل",
        listOf(Color(0xFF42D59A), Color(0xFF077E51)), gradient = true,
    ),
    OCEAN(
        FxPaletteCollection.MASCULINE, "اقیانوس",
        listOf(Color(0xFF42C6FE), Color(0xFF087ACD)), gradient = true,
    ),
    MINT(
        FxPaletteCollection.FEMININE, "نعناع",
        listOf(Color(0xFFCFF1E6), Color(0xFF62BAA4)), gradient = true,
    ),
    LAVENDER(
        FxPaletteCollection.FEMININE, "اسطوخودوس",
        listOf(Color(0xFFD7C5FE), Color(0xFF9874DA)), gradient = true,
    ),
    ROSE(
        FxPaletteCollection.FEMININE, "رز",
        listOf(Color(0xFFFDC1E3), Color(0xFFDB4F9C)), gradient = true,
    ),
    LUXURY(
        FxPaletteCollection.LUXURY, "طلایی",
        listOf(Color(0xFFE8D8B7), Color(0xFFC49A55), Color(0xFF34302A), Color(0xFF0D0D0D)),
        gradient = false,
    ),
    FUSION(
        FxPaletteCollection.FUSION, "چهاررنگ",
        listOf(Color(0xFF24BECB), Color(0xFFE34CA7), Color(0xFF2964E8), Color(0xFF39156C)),
        gradient = false,
    );

    /** Order inside the collection, for the picker rows. */
    val ordinalInCollection: Int get() = entries.filter { it.collection == collection }.indexOf(this)
}

/** The accent pair of a palette in one mode. */
@Immutable
data class FxTones(
    /** The bright accent (the Bento "lime"): idle connect bar, engine pill. */
    val accent: Color,
    /** Content on the accent. */
    val onAccent: Color,
    /** The deep stage tone: connected connect bar, the hero pane. */
    val deep: Color,
    /** Content on the deep stage tone. */
    val onDeep: Color,
    /** Optional colored secondary role (Fusion cyan); null = neutral. */
    val secondary: Color? = null,
    val onSecondary: Color? = null,
    /** Optional colored tertiary role (Fusion pink); null = neutral. */
    val tertiary: Color? = null,
    val onTertiary: Color? = null,
    /** Warm (cream/charcoal) neutral ladder — the Luxury look. */
    val warm: Boolean = false,
)

/** WCAG relative luminance of a color. */
private fun Color.wcagLum(): Float {
    fun ch(v: Float): Float = if (v <= 0.03928f) v / 12.92f else Math.pow(((v + 0.055f) / 1.055f).toDouble(), 2.4).toFloat()
    return 0.2126f * ch(red) + 0.7152f * ch(green) + 0.0722f * ch(blue)
}

/** WCAG contrast ratio between two colors. */
private fun contrastRatio(a: Color, b: Color): Float {
    val la = a.wcagLum(); val lb = b.wcagLum()
    return (maxOf(la, lb) + 0.05f) / (minOf(la, lb) + 0.05f)
}

/**
 * Darkens a light-mode custom accent toward black (same hue) until it clears
 * WCAG AA (~4.65:1) on the darkest standard light container (#E4E4E4), so
 * accent-colored text stays readable whatever custom color the user picks.
 */
private fun aaOnLightContainers(c: Color): Color {
    var v = c
    var i = 0
    while (contrastRatio(v, Color(0xFFE4E4E4)) < 4.65f && i++ < 64) v = lerp(v, Color.Black, 0.06f)
    return v
}

/** The tones of a palette in dark and light mode (hand-tuned to the reference). */
internal fun fxTones(palette: FxPalette, dark: Boolean, custom: Color? = null): FxTones {
    val base = when (palette) {
    FxPalette.MINIMAL -> if (dark) FxTones(
        accent = Color(0xFFEDEDED), onAccent = Color(0xFF0A0A0A),
        deep = Color(0xFF2A2A2A), onDeep = Color(0xFFF5F5F5),
    ) else FxTones(
        accent = Color(0xFF181818), onAccent = Color(0xFFFFFFFF),
        deep = Color(0xFF1C1C1C), onDeep = Color(0xFFF5F5F5),
    )
    FxPalette.TITANIUM -> if (dark) FxTones(
        accent = Color(0xFFF1C67D), onAccent = Color(0xFF332308),
        deep = Color(0xFF54401A), onDeep = Color(0xFFF8ECD2),
    ) else FxTones(
        // Light accents sit one shade deeper than the reference card so accent-colored
        // text clears WCAG AA (~4.7:1+) on the light containers; fills keep the same hue.
        accent = Color(0xFF7F5D30), onAccent = Color(0xFFFFFFFF),
        deep = Color(0xFF7B5820), onDeep = Color(0xFFFFF3DC),
    )
    FxPalette.FOREST -> if (dark) FxTones(
        accent = Color(0xFF42D59A), onAccent = Color(0xFF04261A),
        deep = Color(0xFF0E5A38), onDeep = Color(0xFFD4F5E4),
    ) else FxTones(
        accent = Color(0xFF067048), onAccent = Color(0xFFFFFFFF),
        deep = Color(0xFF0B5E3C), onDeep = Color(0xFFD9F2E4),
    )
    FxPalette.OCEAN -> if (dark) FxTones(
        accent = Color(0xFF42C6FE), onAccent = Color(0xFF062338),
        deep = Color(0xFF12507E), onDeep = Color(0xFFD7E9FA),
    ) else FxTones(
        accent = Color(0xFF0766AB), onAccent = Color(0xFFFFFFFF),
        deep = Color(0xFF0D5C99), onDeep = Color(0xFFDCEBF8),
    )
    FxPalette.MINT -> if (dark) FxTones(
        accent = Color(0xFFCFF1E6), onAccent = Color(0xFF0A2A20),
        deep = Color(0xFF2A6353), onDeep = Color(0xFFD9F1E9),
    ) else FxTones(
        accent = Color(0xFF326B5A), onAccent = Color(0xFFFFFFFF),
        deep = Color(0xFF356E5D), onDeep = Color(0xFFD9EDE6),
    )
    FxPalette.LAVENDER -> if (dark) FxTones(
        accent = Color(0xFFD7C5FE), onAccent = Color(0xFF20124A),
        deep = Color(0xFF4B3D87), onDeep = Color(0xFFE4DBFF),
    ) else FxTones(
        accent = Color(0xFF6B4FA8), onAccent = Color(0xFFFFFFFF),
        deep = Color(0xFF5A4490), onDeep = Color(0xFFE4DBFF),
    )
    FxPalette.ROSE -> if (dark) FxTones(
        accent = Color(0xFFFDC1E3), onAccent = Color(0xFF42102E),
        deep = Color(0xFF8A2A5E), onDeep = Color(0xFFF9DCEC),
    ) else FxTones(
        accent = Color(0xFFA8366E), onAccent = Color(0xFFFFFFFF),
        deep = Color(0xFF93275C), onDeep = Color(0xFFFCD9EA),
    )
    FxPalette.LUXURY -> if (dark) FxTones(
        accent = Color(0xFFC49A55), onAccent = Color(0xFF2A1F06),
        deep = Color(0xFF46351A), onDeep = Color(0xFFF0DFC0),
        warm = true,
    ) else FxTones(
        accent = Color(0xFF735825), onAccent = Color(0xFFFFFFFF),
        deep = Color(0xFF6E5420), onDeep = Color(0xFFF6EAD0),
        warm = true,
    )
    FxPalette.FUSION -> if (dark) FxTones(
        accent = Color(0xFF6E9BFF), onAccent = Color(0xFF0A1638),
        deep = Color(0xFF3E2380), onDeep = Color(0xFFE5DBFF),
        secondary = Color(0xFF24BECB), onSecondary = Color(0xFF063030),
        tertiary = Color(0xFFF06DC2), onTertiary = Color(0xFF3D0B29),
    ) else FxTones(
        accent = Color(0xFF255BD4), onAccent = Color(0xFFFFFFFF),
        deep = Color(0xFF1E4CBE), onDeep = Color(0xFFD9E2FF),
        secondary = Color(0xFF0B6D77), onSecondary = Color(0xFFFFFFFF),
        tertiary = Color(0xFFC2185B), onTertiary = Color(0xFFFFFFFF),
    )
    }
    // A custom accent rides the standard neutral shell.
    return if (custom != null) base.copy(
        accent = if (dark) lerp(custom, Color.White, 0.34f)
        else aaOnLightContainers(lerp(custom, Color(0xFF0A0A0A), 0.18f)),
        onAccent = if (dark) lerp(custom, Color(0xFF0A0A0A), 0.66f) else Color.White,
        deep = if (dark) lerp(custom, Color.Black, 0.66f) else lerp(custom, Color(0xFF0A0A0A), 0.52f),
        onDeep = if (dark) lerp(custom, Color.White, 0.82f) else Color.White,
    ) else base
}

// ------------------------------------------------------------------ schemes

/**
 * The full Material scheme of a palette: standard pure-black night (neutral —
 * never blue) or clean white paper, with the palette speaking only through the
 * accent roles. [custom] recolors the accents when the palette id is CUSTOM.
 */
internal fun fxPaletteScheme(palette: FxPalette, dark: Boolean, amoled: Boolean = false, custom: Color? = null): ColorScheme {
    val t = fxTones(palette, dark, custom)
    return if (dark) fxDarkScheme(t, amoled) else fxLightScheme(t)
}

/** FX Standard Dark — pure #000000 ground, neutral gray ladder (warm for Luxury), palette accents. */
private fun fxDarkScheme(t: FxTones, amoled: Boolean): ColorScheme {
    val warm = t.warm
    val containerLow = when {
        warm -> if (amoled) Color(0xFF0D0C08) else Color(0xFF12100A)
        else -> if (amoled) Color(0xFF080808) else Color(0xFF0C0C0C)
    }
    val container = when {
        warm -> if (amoled) Color(0xFF131109) else Color(0xFF18150E)
        else -> if (amoled) Color(0xFF0F0F0F) else Color(0xFF141414)
    }
    val containerHigh = when {
        warm -> if (amoled) Color(0xFF1A170F) else Color(0xFF1F1B12)
        else -> if (amoled) Color(0xFF161616) else Color(0xFF1C1C1C)
    }
    val containerHighest = when {
        warm -> Color(0xFF262013)
        else -> if (amoled) Color(0xFF1E1E1E) else Color(0xFF262626)
    }
    val surfaceVariant = if (warm) Color(0xFF241F14) else Color(0xFF262626)
    val outlineVariant = if (warm) Color(0xFF3B3320) else if (amoled) Color(0xFF1C1C1C) else Color(0xFF2A2A2A)
    val outline = if (warm) Color(0xFF8C7F5C) else Color(0xFF8A8A8A)
    val ink = if (warm) Color(0xFFF4EFE2) else Color(0xFFEDEDED)
    val inkDim = if (warm) Color(0xFFB5AC94) else Color(0xFFB3B3B3)
    val secondary = t.secondary ?: Color(0xFFABABAB)
    val onSecondary = t.onSecondary ?: Color(0xFF171717)
    val tertiary = t.tertiary ?: Color(0xFFCFCFCF)
    val onTertiary = t.onTertiary ?: Color(0xFF1C1C1C)
    return darkColorScheme(
        primary = t.accent,
        onPrimary = t.onAccent,
        primaryContainer = lerp(t.accent, Color(0xFF0A0A0A), 0.78f),
        onPrimaryContainer = lerp(t.accent, Color(0xFFFFFFFF), 0.72f),
        secondary = secondary,
        onSecondary = onSecondary,
        secondaryContainer = lerp(secondary, Color(0xFF0A0A0A), 0.72f),
        onSecondaryContainer = lerp(secondary, Color(0xFFFFFFFF), 0.70f),
        tertiary = tertiary,
        onTertiary = onTertiary,
        tertiaryContainer = lerp(tertiary, Color(0xFF0A0A0A), 0.72f),
        onTertiaryContainer = lerp(tertiary, Color(0xFFFFFFFF), 0.70f),
        error = Color(0xFFFFB4AB),
        onError = Color(0xFF690005),
        errorContainer = Color(0xFF93000A),
        onErrorContainer = Color(0xFFFFDAD6),
        background = Color(0xFF000000),
        onBackground = ink,
        surface = Color(0xFF000000),
        onSurface = ink,
        surfaceVariant = surfaceVariant,
        onSurfaceVariant = inkDim,
        surfaceTint = t.accent,
        inverseSurface = ink,
        inverseOnSurface = Color(0xFF1F1F1F),
        inversePrimary = t.deep,
        outline = outline,
        outlineVariant = outlineVariant,
        scrim = Color(0xFF000000),
    ).copy(
        surfaceContainerLowest = Color(0xFF000000),
        surfaceContainerLow = containerLow,
        surfaceContainer = container,
        surfaceContainerHigh = containerHigh,
        surfaceContainerHighest = containerHighest,
    )
}

/** FX Standard Light — white paper (champagne cream for Luxury), neutral containers, deep accents. */
private fun fxLightScheme(t: FxTones): ColorScheme {
    val warm = t.warm
    val ground = if (warm) Color(0xFFF8F4EA) else Color(0xFFFFFFFF)
    val ink = if (warm) Color(0xFF201B10) else Color(0xFF1A1A1A)
    val inkDim = if (warm) Color(0xFF5C5340) else Color(0xFF555555)
    val outline = if (warm) Color(0xFFA08D66) else Color(0xFF737373)
    val outlineVariant = if (warm) Color(0xFFD9CFB4) else Color(0xFFD4D4D4)
    val surfaceVariant = if (warm) Color(0xFFE9E2D0) else Color(0xFFE4E4E4)
    val secondary = t.secondary ?: Color(0xFF5E5E5E)
    val onSecondary = t.onSecondary ?: Color(0xFFFFFFFF)
    val secondaryContainer = if (warm) Color(0xFFE7DFC8) else Color(0xFFE8E8E8)
    val onSecondaryContainer = if (warm) Color(0xFF221C0E) else Color(0xFF1F1F1F)
    val tertiary = t.tertiary ?: Color(0xFF545454)
    val onTertiary = t.onTertiary ?: Color(0xFFFFFFFF)
    val tertiaryContainer = if (warm) Color(0xFFE9E0CD) else Color(0xFFE4E4E4)
    val onTertiaryContainer = if (warm) Color(0xFF241D0E) else Color(0xFF1A1A1A)
    return lightColorScheme(
        primary = t.accent,
        onPrimary = t.onAccent,
        primaryContainer = lerp(t.accent, Color(0xFFFFFFFF), 0.80f),
        onPrimaryContainer = lerp(t.accent, Color(0xFF0A0A0A), 0.68f),
        secondary = secondary,
        onSecondary = onSecondary,
        secondaryContainer = secondaryContainer,
        onSecondaryContainer = onSecondaryContainer,
        tertiary = tertiary,
        onTertiary = onTertiary,
        tertiaryContainer = tertiaryContainer,
        onTertiaryContainer = onTertiaryContainer,
        error = Color(0xFFBA1A1A),
        onError = Color(0xFFFFFFFF),
        errorContainer = Color(0xFFFFDAD6),
        onErrorContainer = Color(0xFF690005),
        background = ground,
        onBackground = ink,
        surface = ground,
        onSurface = ink,
        surfaceVariant = surfaceVariant,
        onSurfaceVariant = inkDim,
        surfaceTint = t.accent,
        inverseSurface = if (warm) Color(0xFF2B261A) else Color(0xFF2B2B2B),
        inverseOnSurface = if (warm) Color(0xFFF7F2E5) else Color(0xFFF4F4F4),
        inversePrimary = t.accent,
        outline = outline,
        outlineVariant = outlineVariant,
        scrim = Color(0xFF000000),
    ).copy(
        surfaceContainerLowest = ground,
        surfaceContainerLow = if (warm) Color(0xFFF3EEE0) else Color(0xFFF6F6F6),
        surfaceContainer = if (warm) Color(0xFFEEE7D5) else Color(0xFFF0F0F0),
        surfaceContainerHigh = if (warm) Color(0xFFE8E0CB) else Color(0xFFEAEAEA),
        surfaceContainerHighest = if (warm) Color(0xFFE2D9C0) else Color(0xFFE4E4E4),
    )
}
