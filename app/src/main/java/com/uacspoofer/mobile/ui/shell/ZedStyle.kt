package com.uacspoofer.mobile.ui.shell

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ripple
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.uacspoofer.mobile.R

/*
 * FX 8.3 — the ZedSecure settings language, rebuilt on the FX palette system:
 *
 *  - SettingsHero: display title + tagline + the FX mark on a gradient blob that
 *    spins and changes shape when tapped, with the rotated decorative shape
 *    behind (ZedSecure's SettingsHero).
 *  - Groups of CONNECTED segments: rows stack into one card whose first/last
 *    corners round to 26dp with 2dp seams (ZedSecure's SegmentedColumn).
 *  - Per-row ART BADGES: each row kind carries its own soft polygon shape and a
 *    hue slot, so adjacent rows get distinct colours derived from the palette's
 *    accent (ZedSecure's SettingsArts).
 *  - Menu rows with chevrons, toggle rows with switches, a gradient banner row.
 *
 * Every colour derives from the live Material scheme, so all five palette
 * collections keep their own contrast in dark and light.
 */

// ---------------------------------------------------------------- colour math

/** Rotates the hue of [this] colour by [deg] degrees (HSV), keeping saturation/value. */
internal fun Color.hueShift(deg: Float): Color {
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(toArgb(), hsv)
    hsv[0] = (hsv[0] + deg / 360f + 1f) % 1f
    return Color(android.graphics.Color.HSVToColor(hsv))
}

/** Container/content pair for one art badge: deep + pale tones of the hue-shifted accent. */
internal data class ZedArtColors(val container: Color, val content: Color)

@Composable
internal fun zedArtColors(hue: Int): ZedArtColors {
    val sx = LocalSx.current
    return remember(sx.accent, sx.light, hue) {
        val base = sx.accent.hueShift(hue * 60f)
        if (sx.light) ZedArtColors(
            container = lerp(base, Color.White, 0.87f),
            content = lerp(base, Color.Black, 0.55f),
        ) else ZedArtColors(
            container = lerp(base, Color.Black, 0.62f),
            content = lerp(base, Color.White, 0.68f),
        )
    }
}

/**
 * Hue slots so adjacent rows get distinct badge colours (ZedSecure's art system:
 * each row kind rotates the accent hue by `hue * 60` degrees).
 */
internal const val ZED_HUE_APPEARANCE = 0
internal const val ZED_HUE_SUPPORT = 1
internal const val ZED_HUE_MODE = 2
internal const val ZED_HUE_MONITOR = 3
internal const val ZED_HUE_PER_APP = 4
internal const val ZED_HUE_ROUTING = 5
internal const val ZED_HUE_DNS = 2
internal const val ZED_HUE_VPN = 1
internal const val ZED_HUE_CORE = 3
internal const val ZED_HUE_MUX = 5
internal const val ZED_HUE_PRIVACY = 0
internal const val ZED_HUE_TOOLS = 2
internal const val ZED_HUE_ABOUT = 3
internal const val ZED_HUE_UPDATE = 5

// ---------------------------------------------------------------- shapes

/** Soft rounded polygon (ZedSecure's cookie/clover family) drawn with quadratic corners. */
internal fun zedPolygonShape(sides: Int, rotationDeg: Float, corner: Float = 0.34f): Shape =
    object : Shape {
        override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline =
            Outline.Generic(buildZedPolygon(size, sides, rotationDeg, corner))
    }

private fun buildZedPolygon(size: Size, sides: Int, rotationDeg: Float, corner: Float): Path {
    val path = Path()
    val c = Offset(size.width / 2f, size.height / 2f)
    val r = minOf(size.width, size.height) / 2f
    val pts = Array(sides) { i ->
        val a = Math.toRadians((rotationDeg + i * 360f / sides).toDouble())
        Offset(c.x + (r * Math.cos(a)).toFloat(), c.y + (r * Math.sin(a)).toFloat())
    }
    // Curves start/end at edge points pulled toward the next vertex by [corner];
    // each curve bends through the vertex: corner -> 1 is the sharp polygon.
    val starts = Array(sides) { i ->
        val a = pts[i]
        val b = pts[(i + 1) % sides]
        Offset(a.x + (b.x - a.x) * (1f - corner), a.y + (b.y - a.y) * (1f - corner))
    }
    path.moveTo(starts[sides - 1].x, starts[sides - 1].y)
    for (i in 0 until sides) {
        val v = pts[i]
        val end = starts[i]
        path.quadraticBezierTo(v.x, v.y, end.x, end.y)
    }
    path.close()
    return path
}

/** The art shapes used by the badges: each row kind gets its own silhouette. */
internal data class ZedShape(val sides: Int, val rotation: Float) {
    val shape: Shape get() = zedPolygonShape(sides, rotation)
}

internal object ZedShapes {
    val BLOB = ZedShape(9, 10f)       // ZedSecure's Cookie9Sided blob
    val DIAMOND = ZedShape(4, 45f)
    val HEX = ZedShape(6, 0f)
    val PENTAGON = ZedShape(5, 90f)
    val CLOVER = ZedShape(8, 22.5f)
    val BURST = ZedShape(12, 15f)
    val HEPTA = ZedShape(7, 25.7f)
}

// ---------------------------------------------------------------- badge

/** Coloured shape + icon, ZedSecure style; spins and squashes while pressed. */
@Composable
internal fun ZedBadge(
    icon: ImageVector,
    hue: Int,
    shape: ZedShape = ZedShapes.BLOB,
    modifier: Modifier = Modifier,
    size: Dp = 42.dp,
    pressed: Boolean = false,
    spin: Float = 0f,
) {
    val colors = zedArtColors(hue)
    val spinTo = animateFloatAsState(if (pressed) 28f else spin, spring(dampingRatio = 0.55f, stiffness = 500f), label = "zed-badge-spin")
    val squash = animateFloatAsState(if (pressed) 0.88f else 1f, spring(dampingRatio = 0.55f, stiffness = 500f), label = "zed-badge-squash")
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .matchParentSize()
                .graphicsLayer { rotationZ = spinTo.value; scaleX = squash.value; scaleY = squash.value }
                .clip(shape.shape)
                .background(colors.container),
        )
        Icon(icon, null, tint = colors.content, modifier = Modifier.size(size * 0.48f))
    }
}

// ---------------------------------------------------------------- segmented group

/**
 * ZedSecure's SegmentedColumn: children are full-width segments stacked with 2dp
 * seams; the first clips its top corners to 26dp, the last its bottom corners —
 * one connected card out of separate rows.
 */
@Composable
internal fun ZedSegmentedColumn(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Layout(content, modifier) { measurables, constraints ->
        val bounded = constraints.hasBoundedWidth
        val child = if (bounded) Constraints(minWidth = constraints.maxWidth, maxWidth = constraints.maxWidth) else Constraints()
        val placeables = measurables.map { it.measure(child) }
        val width = if (bounded) constraints.maxWidth else placeables.maxOfOrNull { it.width } ?: 0
        val gap = 2.dp.roundToPx()
        val visible = placeables.count { it.height > 0 }
        val height = placeables.sumOf { it.height } + gap * (visible - 1).coerceAtLeast(0)
        layout(width, height) {
            var y = 0
            var index = 0
            val outer = 26.dp.roundToPx()
            val inner = 6.dp.roundToPx()
            placeables.forEach { p ->
                if (p.height == 0) {
                    p.place(0, y)
                } else {
                    val shape = when {
                        visible == 1 -> RoundedCornerShape(outer)
                        index == 0 -> RoundedCornerShape(topStart = outer, topEnd = outer, bottomStart = inner, bottomEnd = inner)
                        index == visible - 1 -> RoundedCornerShape(bottomStart = outer, bottomEnd = outer, topStart = inner, topEnd = inner)
                        else -> RoundedCornerShape(inner)
                    }
                    p.placeWithLayer(0, y, layerBlock = {
                        this.shape = shape
                        clip = true
                    })
                    y += p.height + gap
                    index++
                }
            }
        }
    }
}

/** Segment background colour (ZedSecure's segmentColor = surfaceContainerHigh). */
@Composable
internal fun zedSegmentColor(): Color = MaterialTheme.colorScheme.surfaceContainerHigh

/** Group: small accent label + connected segments (ZedSecure's SettingsGroup). */
@Composable
internal fun ZedGroup(
    title: String?,
    modifier: Modifier = Modifier,
    footer: String? = null,
    content: @Composable () -> Unit,
) {
    val sx = LocalSx.current
    Column(modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        if (title != null) {
            Text(
                title,
                style = TextStyle(
                    fontFamily = Vazir,
                    fontSize = 11.5.sp * sx.textScale,
                    fontWeight = FontWeight.SemiBold,
                    color = sx.accent,
                    letterSpacing = 1.5.sp,
                ),
                modifier = Modifier
                    .padding(start = 14.dp, end = 14.dp, top = 16.dp, bottom = 8.dp)
                    .semantics { heading() },
            )
        } else {
            Spacer(Modifier.height(14.dp))
        }
        ZedSegmentedColumn(Modifier.fillMaxWidth()) { content() }
        if (footer != null) {
            SText(footer, size = 12.sp, color = sx.textDim, maxLines = 4, modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 8.dp))
        }
    }
}

// ---------------------------------------------------------------- rows

/** Chevron pointing into the content (RTL aware). */
@Composable
internal fun ZedChevron(tint: Color = LocalSx.current.textDim) {
    Icon(Icons.AutoMirrored.Outlined.KeyboardArrowLeft, null, tint = tint, modifier = Modifier.size(22.dp))
}

/**
 * Menu (navigation) row on one segment: badge + title + subtitle + chevron,
 * ZedSecure proportions (60dp minimum, 16/12 padding, badge spins while pressed).
 */
@Composable
internal fun ZedMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String?,
    hue: Int,
    shape: ZedShape = ZedShapes.BLOB,
    onClick: () -> Unit,
    trailing: (@Composable () -> Unit)? = null,
) {
    val sx = LocalSx.current
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    Row(
        Modifier
            .fillMaxWidth()
            .background(zedSegmentColor())
            .clickable(source, ripple(), role = Role.Button, onClick = onClick)
            .heightIn(min = 60.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ZedBadge(icon, hue, shape, pressed = pressed)
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            SText(title, size = 15.5.sp, weight = FontWeight.SemiBold, maxLines = 2)
            if (!subtitle.isNullOrEmpty()) {
                Spacer(Modifier.height(2.dp))
                SText(subtitle, size = 12.5.sp, color = sx.textDim, maxLines = 3)
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(12.dp))
            trailing()
        } else {
            Spacer(Modifier.width(8.dp))
            ZedChevron()
        }
    }
}

/**
 * Toggle row: badge + title + status subtitle + switch; the whole segment
 * toggles. [expandedContent] shows inside the same segment when expanded
 * (help text, chips, fields) — ZedSecure's expand-in-place pattern.
 */
@Composable
internal fun ZedToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    hue: Int,
    shape: ZedShape = ZedShapes.BLOB,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
    enabled: Boolean = true,
    showSwitch: Boolean = true,
    subtitleColor: Color? = null,
    expandable: Boolean = true,
    initiallyExpanded: Boolean = false,
    expandedContent: (@Composable () -> Unit)? = null,
) {
    val sx = LocalSx.current
    var expanded by rememberSaveable(title) { mutableStateOf(initiallyExpanded) }
    val status = subtitleColor ?: (if (checked) sx.good else sx.textDim)
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    Column(Modifier.fillMaxWidth().background(zedSegmentColor()).animateContentSize()) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 60.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                Modifier
                    .weight(1f)
                    .heightIn(min = 60.dp)
                    .then(
                        if (expandable && expandedContent != null) Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(
                                role = Role.Button,
                                onClickLabel = if (expanded) "بستن توضیحات" else "نمایش توضیحات",
                            ) { expanded = !expanded }
                        else Modifier,
                    )
                    .padding(start = 16.dp, top = 12.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ZedBadge(icon, hue, shape, pressed = pressed)
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    SText(title, size = 15.5.sp, weight = FontWeight.SemiBold, maxLines = 2)
                    Spacer(Modifier.height(2.dp))
                    SText(subtitle, size = 12.5.sp, color = status, maxLines = 3)
                }
                if (expandable && expandedContent != null) {
                    Icon(
                        if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                        null, tint = sx.textFaint, modifier = Modifier.size(20.dp),
                    )
                }
            }
            if (showSwitch) {
                Spacer(Modifier.width(12.dp))
                SToggle(checked, onChange, enabled)
            }
            Spacer(Modifier.width(16.dp))
        }
        if (expandable && expanded && expandedContent != null) {
            Column(
                Modifier.fillMaxWidth().padding(start = 58.dp, end = 16.dp, bottom = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                expandedContent()
            }
        }
    }
}

// ---------------------------------------------------------------- banner + hero + footer

/** Gradient banner row at the top of the settings list (ZedSecure's SettingsBannerRow). */
@Composable
internal fun ZedBannerRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    hue: Int,
    shape: ZedShape = ZedShapes.PENTAGON,
    onClick: () -> Unit,
) {
    val sx = LocalSx.current
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val a = sx.accent
    val b = sx.accent.hueShift(60f)
    val brush = if (sx.light) {
        Brush.linearGradient(listOf(lerp(a, Color.White, 0.86f), lerp(b, Color.White, 0.74f)))
    } else {
        Brush.linearGradient(listOf(lerp(a, Color.Black, 0.64f), lerp(b, Color.Black, 0.72f)))
    }
    Row(
        Modifier
            .fillMaxWidth()
            .drawBehind { drawRect(brush) }
            .clickable(source, ripple(), role = Role.Button, onClick = onClick)
            .heightIn(min = 60.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ZedBadge(icon, hue, shape, pressed = pressed, size = 48.dp)
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            SText(title, size = 15.5.sp, weight = FontWeight.SemiBold, maxLines = 2)
            Spacer(Modifier.height(2.dp))
            SText(subtitle, size = 12.5.sp, color = sx.textDim, maxLines = 3)
        }
        Spacer(Modifier.width(8.dp))
        ZedChevron()
    }
}

private val ZedHeroShapes = listOf(ZedShapes.BLOB, ZedShapes.CLOVER, ZedShapes.BURST, ZedShapes.HEX)

/**
 * Settings hero (ZedSecure's SettingsHero): display title + tagline, the back
 * button, and the FX mark on a gradient blob that spins and changes shape when
 * tapped — with the rotated decorative shape ghosted behind (8% alpha).
 */
@Composable
internal fun ZedHero(
    title: String,
    tagline: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    markHue: Int = ZED_HUE_SUPPORT,
) {
    val sx = LocalSx.current
    var shapeIndex by rememberSaveable { mutableIntStateOf(0) }
    var spinExtra by remember { mutableIntStateOf(0) }
    val haptics = LocalHapticFeedback.current
    val spin by animateFloatAsState(spinExtra * 72f, spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessLow), label = "zed-hero-spin")
    val mark = ZedHeroShapes[shapeIndex % ZedHeroShapes.size]
    Box(modifier.fillMaxWidth()) {
        // Decorative rotated shape behind the hero (ZedSecure: 8% alpha accent).
        Box(
            Modifier
                .align(Alignment.TopStart)
                .size(190.dp)
                .graphicsLayer { rotationZ = 16f; alpha = 0.08f }
                .clip(ZedShapes.BLOB.shape)
                .background(sx.accent),
        )
        Row(
            Modifier
                .fillMaxWidth()
                .padding(start = 2.dp, end = 16.dp, top = 12.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RoundIconButtonFlat(Icons.AutoMirrored.Outlined.ArrowBack, onBack, description = "بازگشت")
            Column(Modifier.weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.headlineLarge.fxEmphasized(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(bottom = 4.dp).semantics { heading() },
                )
                SText(tagline, size = 13.5.sp, color = sx.textDim, maxLines = 2)
            }
            Spacer(Modifier.width(12.dp))
            // The FX mark: tap to spin and change the shape.
            Box(
                Modifier
                    .size(96.dp)
                    .pointerInput(Unit) {
                        detectTapGestures {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            spinExtra += 1
                            shapeIndex += 1
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    Modifier
                        .size(96.dp)
                        .graphicsLayer { rotationZ = spin }
                        .clip(mark.shape)
                        .background(Brush.linearGradient(listOf(sx.accent, sx.accent.hueShift(52f)))),
                )
                // The emblem art is white-on-transparent: the deep tone disc keeps it
                // visible inside the (possibly light) gradient blob in every mode.
                Box(
                    Modifier
                        .size(52.dp)
                        .clip(ZedShapes.PENTAGON.shape)
                        .background(sx.accentDeep),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(painterResource(R.drawable.brand_logo), null, Modifier.size(30.dp))
                }
            }
        }
    }
}

/** Small footer row with the version (keeps the secret diagnostics tap). */
@Composable
internal fun ZedVersionRow(version: String, onSecret: () -> Unit) {
    val sx = LocalSx.current
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .pointerInput(Unit) { detectTapGestures { onSecret() } }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SText(version, size = 12.5.sp, color = sx.textDim)
    }
}

/**
 * The settings page frame (ZedSecure's RootPage): the hero pinned on top, the
 * groups scrolling under it. Draws its own status-bar top and nav-bar bottom
 * padding, RTL body, and the shell typography defaults.
 */
@Composable
internal fun ZedPage(
    heroTitle: String,
    tagline: String,
    onBack: () -> Unit,
    topInset: androidx.compose.ui.unit.Dp,
    bottomInset: androidx.compose.ui.unit.Dp,
    listState: androidx.compose.foundation.lazy.LazyListState = androidx.compose.foundation.lazy.rememberLazyListState(),
    verticalSpacing: Dp = 2.dp,
    content: androidx.compose.foundation.lazy.LazyListScope.() -> Unit,
) {
    androidx.compose.foundation.layout.Column(Modifier.fillMaxSize()) {
        ZedHero(heroTitle, tagline, onBack, Modifier.padding(top = topInset))
        androidx.compose.foundation.lazy.LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                start = 0.dp, end = 0.dp, top = 4.dp, bottom = bottomInset + 28.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(verticalSpacing),
            content = content,
        )
    }
}
