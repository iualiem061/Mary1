package com.uacspoofer.mobile.ui.shell

import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * FX Expressive — the shape/motion/type foundation of the Material 3 Expressive rebuild,
 * following the mobile-design-android skill:
 *
 *  - shape variety: rounded polygons (cookie, diamond) beside pills and rounded squares,
 *    instead of uniform rounded rectangles on every element;
 *  - spring motion split into spatial (bouncy) and effects (critically damped) specs,
 *    with speed matched to element size (fast / standard / slow);
 *  - rich color: primary + secondary + tertiary roles instead of a single accent;
 *  - emphasized typography for the 1–2 hero moments per screen.
 *
 * Polygon geometry is hand-rolled (vertices + quadratic-rounded corners) and shape morphs
 * are point-lerps between two arc-length-sampled outlines via the framework PathMeasure,
 * so the whole thing runs on the stable Compose track — no 1.4.0-alpha dependency needed.
 */

object FxSprings {
    /** Fast spatial spring: small components — buttons, chips, the dock pill, switches. */
    fun <T> fast(on: Boolean): SpringSpec<T> =
        if (on) spring(dampingRatio = 0.6f, stiffness = 500f) else spring(stiffness = 50_000f)

    /** Standard spatial spring: partial-screen elements — rows, tiles, the dock itself. */
    fun <T> standard(on: Boolean): SpringSpec<T> =
        if (on) spring(dampingRatio = 0.78f, stiffness = 380f) else spring(stiffness = 50_000f)

    /** Slow spatial spring: the hero button — deliberately weighty, the loud moment. */
    fun <T> slow(on: Boolean): SpringSpec<T> =
        if (on) spring(dampingRatio = 0.72f, stiffness = 180f) else spring(stiffness = 50_000f)

    /** Effects spring: color and opacity — critically damped, never overshoots. */
    fun <T> effects(on: Boolean): SpringSpec<T> =
        if (on) spring(dampingRatio = 1f, stiffness = 380f) else spring(stiffness = 50_000f)
}

// ------------------------------------------------------------------ polygon geometry

/**
 * A regular [sides]-gon with quadratic-rounded corners (0 = sharp, 0.5 = softest).
 * [rotation] in degrees; -90 puts a flat-ish vertex at the top. This is the cookie /
 * diamond family from M3 Expressive.
 */
fun roundedPolygonPath(
    sides: Int,
    radius: Float,
    corner: Float,
    rotation: Float = -90f,
    cx: Float = 0f,
    cy: Float = 0f,
    squashY: Float = 1f,
): Path {
    val path = Path()
    if (sides < 3) return path
    val c = corner.coerceIn(0f, 0.5f)
    val verts = Array(sides) { i ->
        val a = (rotation * PI / 180f) + i * 2.0 * PI / sides
        Offset(cx + (cos(a) * radius).toFloat(), cy + (sin(a) * radius * squashY).toFloat())
    }
    fun unit(from: Offset, to: Offset) =
        Offset((to.x - from.x), (to.y - from.y)).let { d ->
            val len = kotlin.math.sqrt(d.x * d.x + d.y * d.y)
            if (len < 1e-6f) Offset(0f, 0f) else Offset(d.x / len, d.y / len)
        }
    for (i in 0 until sides) {
        val prev = verts[(i - 1 + sides) % sides]
        val cur = verts[i]
        val next = verts[(i + 1) % sides]
        val half = minOf(
            kotlin.math.hypot(cur.x - prev.x, cur.y - prev.y),
            kotlin.math.hypot(next.x - cur.x, next.y - cur.y),
        ) / 2f
        val t = c * half
        val a = cur + unit(cur, prev) * t
        val b = cur + unit(cur, next) * t
        if (i == 0) path.moveTo(a.x, a.y) else path.lineTo(a.x, a.y)
        path.quadraticBezierTo(cur.x, cur.y, b.x, b.y)
    }
    path.close()
    return path
}

/**
 * Circle path — the morph partner of the polygon. Built with the SAME generator at 64
 * sides (a 64-gon with full corner rounding is a circle), starting at [rotation] degrees
 * so both outlines begin at the same angle and the morph never swirls.
 */
fun circlePath(radius: Float, rotation: Float = -90f, cx: Float = 0f, cy: Float = 0f): Path =
    roundedPolygonPath(sides = 64, radius = radius, corner = 0.5f, rotation = rotation, cx = cx, cy = cy)

/**
 * Sample a path by arc length into a flat (x, y, x, y…) array with [m] points.
 * Uses the framework PathMeasure (Compose's own PathMeasure has no getPosTan).
 * Used for shape morphs: two outlines sampled at the same count lerp cleanly.
 */
fun sampleOutline(path: Path, m: Int): FloatArray {
    val measure = android.graphics.PathMeasure(path.asAndroidPath(), false)
    val len = measure.length
    val out = FloatArray(m * 2)
    val pos = FloatArray(2)
    val tan = FloatArray(2)
    for (i in 0 until m) {
        measure.getPosTan(len * i / m, pos, tan)
        out[i * 2] = pos[0]
        out[i * 2 + 1] = pos[1]
    }
    return out
}

/** Point-lerp of two same-size sampled outlines. */
fun morphOutline(a: FloatArray, b: FloatArray, p: Float): FloatArray {
    val out = FloatArray(a.size)
    for (i in out.indices) out[i] = a[i] + (b[i] - a[i]) * p
    return out
}

/**
 * A morph outline between the cookie polygon and a circle, both of [radius], at progress
 * [p] (0 = cookie, 1 = circle). Both outlines start at the same angle (the polygon's
 * first vertex), so the morph reads as the shape "relaxing" into a disc without any
 * swirl — the M3 Expressive morph on the stable Compose track.
 */
fun cookieToCircleOutline(
    radius: Float,
    p: Float,
    sides: Int = 9,
    corner: Float = 0.5f,
    rotation: Float = -90f,
    m: Int = 96,
): FloatArray {
    val poly = sampleOutline(roundedPolygonPath(sides, radius, corner, rotation), m)
    val disc = sampleOutline(circlePath(radius, rotation), m)
    return morphOutline(poly, disc, p.coerceIn(0f, 1f))
}

/** Smooth closed Path built from a sampled outline (quadratic through edge midpoints). */
fun outlinePath(pts: FloatArray, cx: Float = 0f, cy: Float = 0f, smooth: Boolean = true): Path {
    val n = pts.size / 2
    val path = Path()
    if (n < 3) return path
    // [cx]/[cy] translate the origin-centred outline into the canvas — without them
    // the shape draws in the top-left corner instead of where the component is.
    fun mid(i: Int, j: Int) = Offset(cx + (pts[i * 2] + pts[j * 2]) / 2f, cy + (pts[i * 2 + 1] + pts[j * 2 + 1]) / 2f)
    val start = mid(n - 1, 0)
    path.moveTo(start.x, start.y)
    for (i in 0 until n) {
        val v = Offset(cx + pts[i * 2], cy + pts[i * 2 + 1])
        val m = mid(i, (i + 1) % n)
        if (smooth) path.quadraticBezierTo(v.x, v.y, m.x, m.y) else path.lineTo(m.x, m.y)
    }
    path.close()
    return path
}

/** Outline (x, y) pairs of a cookie polygon fitted into [size] (centered). */
fun cookieOutlineIn(size: androidx.compose.ui.geometry.Size, sides: Int, corner: Float, rotation: Float = -90f, m: Int = 96): FloatArray {
    val r = minOf(size.width, size.height) / 2f
    val path = roundedPolygonPath(sides, r, corner, rotation, size.width / 2f, size.height / 2f)
    return sampleOutline(path, m)
}

// ------------------------------------------------------------------ shapes

/** Cookie-shaped Shape — the M3 Expressive mascot form for badges and tiles. */
class FxPolygonShape(
    private val sides: Int,
    private val corner: Float,
    private val rotation: Float = -90f,
) : Shape {
    override fun createOutline(size: androidx.compose.ui.geometry.Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val path = roundedPolygonPath(sides, minOf(size.width, size.height) / 2f, corner, rotation, size.width / 2f, size.height / 2f)
        return Outline.Generic(path)
    }
}

/** The expressive shape kit: every shape family in the app, mixed deliberately. */
object FxSh {
    /** Cookie 9-sided — badges, hero glyph tiles, the connect button's resting form. */
    fun cookie(rotation: Float = -90f) = FxPolygonShape(9, 0.5f, rotation)

    /** A softer 12-sided cookie — closer to a squircle, for larger tiles. */
    fun cookie12(rotation: Float = -90f) = FxPolygonShape(12, 0.5f, rotation)

    /** Diamond — the sharp angular counterpoint (section bullets, compact badges). */
    fun diamond() = FxPolygonShape(4, 0.28f, -90f)

    /** Rounded square — the M3 Expressive FAB form, for icon tiles and icon buttons. */
    fun tile(fraction: Float = 0.30f) = RoundedCornerShape((fraction * 100).toInt().coerceIn(4, 50))

    /** Pill — chips, the segmented thumb, primary buttons, ping badges. */
    fun pill() = RoundedCornerShape(50)

    /** Card: the large 26dp radius — soft M3E container. */
    fun card() = RoundedCornerShape(26.dp)

    /** Compact tile radius. */
    fun tileR() = RoundedCornerShape(18.dp)

    /** Sheet / dialog surface. */
    fun sheet() = RoundedCornerShape(32.dp)
}

// ------------------------------------------------------------------ brand roles

/** The three brand roles of FX Expressive: blue primary, mint secondary, violet tertiary. */
object FxRoles {
    val primary = Color(0xFF0A84FF)
    val primaryDeep = Color(0xFF0060DF)
    val secondary = Color(0xFF2DD6BC) // mint — supporting hierarchy, live/positive
    val secondaryDeep = Color(0xFF14B8A6)
    val tertiary = Color(0xFFB9A3FF) // violet — engines, extra hierarchy
    val tertiaryDeep = Color(0xFF8E6CFF)
    val cyan = Color(0xFF64D2FF)
    val amber = Color(0xFFFFB020)
    val red = Color(0xFFFF6961)
    val green = Color(0xFF30D158)

    /** Hero fill: blue with a violet pull — the one loud gradient in the app. */
    fun heroBrush(primary: Color, tertiary: Color): Brush = Brush.linearGradient(
        0f to androidx.compose.ui.graphics.lerp(primary, Color.White, 0.10f),
        0.52f to primary,
        1f to androidx.compose.ui.graphics.lerp(primary, tertiary, 0.55f),
    )
}

// ------------------------------------------------------------------ emphasized type

/**
 * Emphasized typography (the M3 Expressive editorial lever): Vazirmatn's heavier weights
 * and a size step up, reserved for hero moments — the status headline, big values, the
 * dock's active label. Everything else stays on baseline weights.
 */
object FxType {
    const val HEADLINE_EMPHASIZED = 26f // sp, Bold — the home status headline
    const val TITLE_EMPHASIZED = 19f    // sp, SemiBold — card titles (location slab)
    const val LABEL_EMPHASIZED = 12f    // sp, SemiBold — chip and section labels
    const val BODY = 14f                // sp, Normal — baseline body
}
