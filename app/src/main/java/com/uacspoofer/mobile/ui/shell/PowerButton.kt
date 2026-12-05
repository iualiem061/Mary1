package com.uacspoofer.mobile.ui.shell

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.uacspoofer.mobile.core.ConnectionState

/** Hero palette per theme and state: Liquid Glass rings tinted by the connection state. */
private data class HeroColors(val band: Color, val outer: Color, val middle: Color, val inner: Color)

private fun heroColors(sx: SxColors, state: ConnectionState): HeroColors = when {
    state == ConnectionState.CONNECTED -> HeroColors(Color.Transparent, sx.accent.copy(alpha = 0.08f), sx.accent.copy(alpha = 0.14f), sx.accent.copy(alpha = 0.20f))
    state == ConnectionState.CONNECTING -> HeroColors(Color.Transparent, Color.White.copy(alpha = 0.05f), Color.White.copy(alpha = 0.09f), Color.White.copy(alpha = 0.13f))
    state == ConnectionState.ERROR -> HeroColors(Color.Transparent, sx.bad.copy(alpha = 0.07f), sx.bad.copy(alpha = 0.11f), sx.bad.copy(alpha = 0.15f))
    else -> HeroColors(Color.Transparent, Color.White.copy(alpha = 0.04f), Color.White.copy(alpha = 0.07f), Color.White.copy(alpha = 0.10f))
}

/**
 * The hero: translucent glass rings over a soft accent glow; the glow breathes only while
 * connecting (full animation only), and everything is read in the draw phase from cached
 * geometry. Connected turns the glass accent-blue; errors tint it warm.
 */
@Composable
fun HeroArcs(state: ConnectionState, modifier: Modifier = Modifier) {
    val sx = LocalSx.current
    val c = heroColors(sx, state)
    val hero = sx.hero
    val outer = c.outer
    val middle = c.middle
    val inner = c.inner
    val glowColor = when (state) {
        ConnectionState.CONNECTED -> sx.accent
        ConnectionState.ERROR -> sx.bad
        else -> sx.accent
    }
    val glowAlpha = when (state) {
        ConnectionState.CONNECTED -> 0.20f
        ConnectionState.CONNECTING -> 0.12f
        ConnectionState.ERROR -> 0.12f
        else -> 0.06f
    }
    val ripple: State<Float> = if (state == ConnectionState.CONNECTING && sx.anim == AnimLevel.FULL) {
        rememberInfiniteTransition(label = "hero-ripple")
            .animateFloat(0f, 1f, infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Restart), label = "r")
    } else {
        remember { mutableStateOf(-1f) }
    }
    val rippleColor = if (sx.light) Color.White else sx.accent
    Box(
        // The arcs are circles centred below the hero; clip them to the hero only. The power
        // button is NOT a child of this layer, so it is never cut.
        modifier.clipToBounds().drawWithCache {
            val w = size.width
            val center = Offset(w / 2f, size.height * 1.109f)
            val r1 = w * 0.80f
            val r2 = w * 0.583f
            val r3 = w * 0.39f
            val thin = 2.dp.toPx()
            onDrawBehind {
                when (hero) {
                    HeroStyle.ARCS -> {
                        // Liquid glow behind the glass rings.
                        drawCircle(Brush.radialGradient(listOf(glowColor.copy(alpha = glowAlpha), Color.Transparent), center = center, radius = r1 * 1.25f))
                        drawCircle(outer, r1, center)
                        drawCircle(middle, r2, center)
                        drawCircle(inner, r3, center)
                    }
                    HeroStyle.SOLID -> drawRect(middle)
                    HeroStyle.MINIMAL -> {
                        drawCircle(inner, r1, center, style = Stroke(thin))
                        drawCircle(inner, r2, center, style = Stroke(thin))
                        drawCircle(inner, r3, center, style = Stroke(thin))
                    }
                }
                val p = ripple.value
                if (p >= 0f) {
                    drawCircle(rippleColor.copy(alpha = 0.28f * (1f - p)), r3 + (r1 - r3) * p, center, style = Stroke(width = 10.dp.toPx() * (1f - p) + 1f))
                }
            }
        },
    )
}

/**
 * Big white (dark: slate) disc with the power glyph, overlapping the hero's lower edge.
 * Connecting shows a spinner arc around the disc (static arc with animations off).
 * Haptics: a tick on tap, a confirm when the tunnel comes up, a reject on failure.
 */
@Composable
fun PowerButton(state: ConnectionState, diameter: Dp, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val sx = LocalSx.current
    val view = LocalView.current
    val busy = state == ConnectionState.CONNECTING || state == ConnectionState.DISCONNECTING
    val iconTarget = when (state) {
        ConnectionState.CONNECTED -> sx.accent
        ConnectionState.ERROR -> sx.bad
        ConnectionState.CONNECTING, ConnectionState.DISCONNECTING -> sx.textDim
        ConnectionState.DISCONNECTED -> if (sx.light) Color(0xFF9AA19F) else Color(0xFFC3CCCF)
    }
    val iconColor = iconTarget // instant: the icon must match the state the moment it changes
    StateHaptics(state, view)
    val style = sx.button
    val connected = state == ConnectionState.CONNECTED
    // SOFT: Liquid Glass disc with a lit top edge. FILLED: accent gradient once connected.
    // RING: hollow glass with a state-coloured ring. PLAIN: flat glass, no shadow.
    val disc = when {
        style == ButtonStyle.RING -> Color.Transparent
        else -> if (sx.light) Color.White else sx.glassFillHigh
    }
    val glyph = if (style == ButtonStyle.FILLED && connected) sx.onAccent else iconColor
    val ring = diameter + 14.dp
    val source = remember { MutableInteractionSource() }
    // The whole circle (disc + spinner ring) is the touch target and carries the semantics.
    Box(
        modifier
            .size(ring)
            .clip(CircleShape)
            .semantics {
                role = Role.Button
                contentDescription = when (state) {
                    ConnectionState.CONNECTED -> "قطع اتصال"
                    ConnectionState.CONNECTING -> "لغو اتصال"
                    ConnectionState.DISCONNECTING -> "در حال قطع"
                    else -> "اتصال"
                }
                stateDescription = when (state) {
                    ConnectionState.CONNECTED -> "محافظت شده"
                    ConnectionState.CONNECTING -> "در حال اتصال"
                    ConnectionState.ERROR -> "اتصال برقرار نشد"
                    else -> "محافظت نشده"
                }
            }
            .clickable(interactionSource = source, indication = null) {
                tick(view, HapticFeedbackConstants.VIRTUAL_KEY)
                onClick()
            },
        contentAlignment = Alignment.Center,
    ) {
        if (busy) BusyRing(ring, if (state == ConnectionState.DISCONNECTING) sx.warn else sx.accent, sx.anim)
        val elevation = when {
            style == ButtonStyle.PLAIN || style == ButtonStyle.RING -> 0.dp
            style == ButtonStyle.FILLED && connected -> 14.dp
            else -> 8.dp
        }
        val filledGlow = style == ButtonStyle.FILLED && connected
        Box(
            Modifier
                .size(diameter)
                .shadow(
                    elevation, CircleShape, clip = true,
                    ambientColor = if (filledGlow) sx.accent.copy(alpha = 0.38f) else Color(0x42000000),
                    spotColor = if (filledGlow) sx.accent.copy(alpha = 0.48f) else Color(0x59000000),
                )
                .then(
                    if (filledGlow) Modifier.background(Brush.verticalGradient(listOf(sx.accent, lerp(sx.accent, Color.Black, 0.20f))))
                    else Modifier.background(disc)
                )
                .then(
                    if (style == ButtonStyle.RING) Modifier.border(3.dp, iconColor, CircleShape)
                    else Modifier.border(1.dp, Brush.verticalGradient(listOf(sx.specular, sx.hairline)), CircleShape)
                )
                .indication(source, androidx.compose.material3.ripple(bounded = true)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.PowerSettingsNew, null, tint = glyph, modifier = Modifier.size(diameter * 0.46f))
        }
    }
}

@Composable
private fun StateHaptics(state: ConnectionState, view: View) {
    val previous = remember { arrayOf(state) }
    LaunchedEffect(state) {
        val was = previous[0]
        previous[0] = state
        if (was == state) return@LaunchedEffect
        when {
            state == ConnectionState.CONNECTED && was != ConnectionState.CONNECTED ->
                tick(view, if (Build.VERSION.SDK_INT >= 30) HapticFeedbackConstants.CONFIRM else HapticFeedbackConstants.LONG_PRESS)
            state == ConnectionState.ERROR && was == ConnectionState.CONNECTING ->
                tick(view, if (Build.VERSION.SDK_INT >= 30) HapticFeedbackConstants.REJECT else HapticFeedbackConstants.LONG_PRESS)
        }
    }
}

private fun tick(view: View, constant: Int) {
    runCatching { view.performHapticFeedback(constant) }
}

@Composable
private fun BusyRing(size: Dp, color: Color, anim: AnimLevel) {
    // OFF: a still, clearly partial ring. Otherwise one rotating layer (no recomposition).
    val rotation: State<Float> = if (anim == AnimLevel.OFF) {
        remember { mutableStateOf(0f) }
    } else {
        rememberInfiniteTransition(label = "power-busy").animateFloat(
            0f, 360f, infiniteRepeatable(tween(if (anim == AnimLevel.REDUCED) 2200 else 1200, easing = LinearEasing)), label = "spin",
        )
    }
    Canvas(Modifier.size(size).graphicsLayer { rotationZ = rotation.value }) {
        val stroke = 3.dp.toPx()
        drawArc(
            color = color,
            startAngle = -90f, sweepAngle = 110f, useCenter = false,
            topLeft = Offset(stroke / 2, stroke / 2), size = Size(this.size.width - stroke, this.size.height - stroke),
            style = Stroke(stroke, cap = StrokeCap.Round),
        )
    }
}
