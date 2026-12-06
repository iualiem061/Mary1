package com.uacspoofer.mobile.ui.shell

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material3.Icon
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.uacspoofer.mobile.core.ConnectionState
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

/*
 * FX AURORA — the Portal: the level-6 hero instrument.
 *
 * A perspective ring tunnel drawn in one Canvas: nine squashed ellipses receding into
 * depth around a plasma core. Idle, the rings sit as faint hairlines. Connecting, the
 * rings energize in sequence from the rim inward while particles spiral through the
 * tunnel. Connected, the core burns as layered plasma with a slow rotating shimmer and
 * the particles stream inward continuously — the tunnel "carries data".
 *
 * The whole dial is the connect control: one press, spring-scaled, with haptics.
 */

/** Perspective tilt of the ring ellipses (ry = tilt * rx). */
private const val TILT = 0.76f
private const val RINGS = 9
private const val CORE_F = 0.34f
/** Golden angle spread: particles fall evenly around the rings without clumping. */
private const val GOLDEN = 2.3999632f

@Composable
fun Portal(state: ConnectionState, diameter: Dp, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val sx = LocalSx.current
    val view = LocalView.current
    val anim = sx.anim != AnimLevel.OFF
    val live = sx.anim == AnimLevel.FULL
    StateHaptics(state, view)

    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.955f else 1f, animationSpec = FxMotion.fast(anim), label = "portal-press")

    // One shared clock for the tunnel's motion: particles chase it around the rings.
    val phase: State<Float> = when {
        live && state == ConnectionState.CONNECTED ->
            rememberInfiniteTransition(label = "portal-flow").animateFloat(0f, 1f, infiniteRepeatable(tween(2400, easing = LinearEasing)), label = "flow")
        live && state == ConnectionState.CONNECTING ->
            rememberInfiniteTransition(label = "portal-suck").animateFloat(0f, 1f, infiniteRepeatable(tween(1300, easing = LinearEasing)), label = "suck")
        else -> remember { mutableStateOf(0.66f) }
    }
    // Ring energize sweep while connecting (outer -> inner, restarting).
    val energize: State<Float> = if (live && state == ConnectionState.CONNECTING) {
        rememberInfiniteTransition(label = "portal-energize").animateFloat(0f, 1f, infiniteRepeatable(tween(1700, easing = LinearEasing)), label = "energize")
    } else {
        remember { mutableStateOf(1f) }
    }
    // The plasma shimmer, a slow rotation only while connected.
    val shimmer: State<Float> = if (live && state == ConnectionState.CONNECTED) {
        rememberInfiniteTransition(label = "portal-shimmer").animateFloat(0f, 360f, infiniteRepeatable(tween(9000, easing = LinearEasing)), label = "shimmer")
    } else {
        remember { mutableStateOf(-90f) }
    }

    Box(
        modifier
            .size(diameter)
            .graphicsLayer { scaleX = scale; scaleY = scale }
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
            .clickable(interactionSource = interaction, indication = ripple(bounded = true)) {
                tick(view, HapticFeedbackConstants.VIRTUAL_KEY)
                onClick()
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawPortal(state, sx, phase.value, energize.value, shimmer.value)
        }
        val glyphTint = when (state) {
            ConnectionState.CONNECTED -> sx.onAccent
            ConnectionState.CONNECTING -> sx.accent
            ConnectionState.DISCONNECTING -> sx.warn
            ConnectionState.ERROR -> sx.bad
            else -> sx.text
        }
        Icon(
            if (state == ConnectionState.CONNECTED) Icons.Outlined.Lock else Icons.Rounded.PowerSettingsNew,
            if (state == ConnectionState.CONNECTED) "قطع اتصال" else "برقراری اتصال",
            tint = glyphTint,
            modifier = Modifier.size(diameter * 0.105f),
        )
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawPortal(
    state: ConnectionState,
    sx: SxColors,
    phase: Float,
    energize: Float,
    shimmer: Float,
) {
    val c = center
    val R = size.minDimension / 2f
    val coreR = R * CORE_F
    val dim = if (sx.light) 0.55f else 1f

    // 1) Ambient glow behind the whole dial, tinted by state.
    val glowColor = when (state) {
        ConnectionState.CONNECTED -> sx.accent
        ConnectionState.ERROR -> sx.bad
        ConnectionState.DISCONNECTING -> sx.warn
        else -> sx.accent
    }
    val glowA = when (state) {
        ConnectionState.CONNECTED -> 0.24f
        ConnectionState.CONNECTING -> 0.13f
        ConnectionState.ERROR -> 0.12f
        else -> 0.07f
    } * dim
    drawCircle(Brush.radialGradient(listOf(glowColor.copy(alpha = glowA), Color.Transparent), center = c, radius = R * 1.18f), radius = R * 1.18f, center = c)

    // 2) The ring tunnel: nine ellipses, radius perspective-crowded toward the core.
    val hair = sx.hairline
    for (i in 0 until RINGS) {
        val t = i / (RINGS - 1f)                                  // 0 = outer rim, 1 = core edge
        val r = coreR + (R - coreR) * (1f - t).pow(1.7f)
        val ringLit = state == ConnectionState.CONNECTING && energize * RINGS >= (i + 1)
        val base = when (state) {
            ConnectionState.CONNECTED -> lerp(hair, sx.accent, 0.35f + 0.45f * (1f - t))
            ConnectionState.CONNECTING -> if (ringLit) sx.accent else lerp(hair, sx.accent, 0.18f)
            ConnectionState.DISCONNECTING -> lerp(hair, sx.warn, 0.3f)
            ConnectionState.ERROR -> lerp(hair, sx.bad, 0.25f)
            else -> lerp(hair, sx.accent, 0.14f)
        }
        val alpha = when {
            state == ConnectionState.CONNECTED -> 0.42f + 0.48f * (1f - t)
            ringLit -> 0.85f
            state == ConnectionState.CONNECTING -> 0.30f + 0.30f * (1f - t)
            else -> 0.20f + 0.26f * (1f - t)
        } * dim
        val w = (0.85f + 0.5f * (1f - t)) * 1f
        // Glow underlay for lit rings (connected/energized), then the crisp stroke.
        if (state == ConnectionState.CONNECTED || ringLit) {
            drawOval(
                color = sx.accent.copy(alpha = 0.10f * dim),
                topLeft = Offset(c.x - r, c.y - r * TILT),
                size = Size(r * 2f, r * 2f * TILT),
                style = Stroke(4.dp.toPx()),
            )
        }
        drawOval(
            color = base.copy(alpha = alpha.coerceIn(0f, 1f)),
            topLeft = Offset(c.x - r, c.y - r * TILT),
            size = Size(r * 2f, r * 2f * TILT),
            style = Stroke(w.dp.toPx()),
        )
    }

    // 3) Particles streaming inward through the tunnel (live states only).
    if (state == ConnectionState.CONNECTED || state == ConnectionState.CONNECTING) {
        val count = if (state == ConnectionState.CONNECTED) 30 else 22
        val tint = if (state == ConnectionState.CONNECTED) sx.accent else sx.accent
        for (j in 0 until count) {
            val speed = 0.85f + 0.4f * (j * 0.377f % 1f)
            val u = (phase * speed + (j * 0.618f % 1f)) % 1f          // 0 = rim, 1 = core
            val rr = lerp(R * 1.0f, coreR * 1.12f, u * u)
            val ang = j * GOLDEN + (if (state == ConnectionState.CONNECTED) phase * 1.6f else phase * 2.4f)
            val x = c.x + rr * cos(ang)
            val y = c.y + rr * sin(ang) * TILT
            val a = sin(Math.PI.toFloat() * u).pow(1.4f) * (if (state == ConnectionState.CONNECTED) 0.55f else 0.7f) * dim
            drawCircle(lerp(tint, sx.accent2, u).copy(alpha = a.coerceIn(0f, 1f)), radius = (1.1f + 1.5f * u).dp.toPx(), center = Offset(x, y))
        }
    }

    // 4) The core.
    when (state) {
        ConnectionState.CONNECTED -> {
            drawCircle(
                Brush.radialGradient(
                    listOf(lerp(sx.accent, Color.White, 0.55f), sx.accent.copy(alpha = 0.88f), sx.accent.copy(alpha = 0.16f), Color.Transparent),
                    center = c, radius = coreR * 1.28f,
                ), radius = coreR * 1.28f, center = c,
            )
            drawCircle(sx.accent.copy(alpha = 0.85f), radius = coreR, center = c, style = Stroke(1.5.dp.toPx()))
            // Slow shimmer arc riding the plasma rim.
            rotate(shimmer, pivot = c) {
                drawArc(
                    color = lerp(sx.accent, Color.White, 0.5f).copy(alpha = 0.5f),
                    startAngle = -18f, sweepAngle = 54f, useCenter = false,
                    topLeft = Offset(c.x - coreR * 1.13f, c.y - coreR * 1.13f),
                    size = Size(coreR * 2.26f, coreR * 2.26f),
                    style = Stroke(2.dp.toPx()),
                )
            }
        }
        ConnectionState.CONNECTING -> {
            val pulse = 0.5f + 0.5f * sin(Math.PI.toFloat() * 2f * phase)
            drawCircle(sx.accent.copy(alpha = (0.16f + 0.12f * pulse) * dim), radius = coreR * (0.92f + 0.05f * pulse), center = c)
            drawCircle(sx.accent.copy(alpha = 0.6f), radius = coreR, center = c, style = Stroke(1.dp.toPx()))
        }
        ConnectionState.DISCONNECTING -> {
            drawCircle(sx.warn.copy(alpha = 0.20f * dim), radius = coreR, center = c)
            drawCircle(sx.warn.copy(alpha = 0.6f), radius = coreR, center = c, style = Stroke(1.dp.toPx()))
        }
        ConnectionState.ERROR -> {
            drawCircle(sx.bad.copy(alpha = 0.16f * dim), radius = coreR, center = c)
            drawCircle(sx.bad.copy(alpha = 0.6f), radius = coreR, center = c, style = Stroke(1.dp.toPx()))
        }
        else -> {
            drawCircle(Brush.radialGradient(listOf(sx.accent.copy(alpha = 0.08f * dim), Color.Transparent), center = c, radius = coreR), radius = coreR, center = c)
            drawCircle(sx.surface.copy(alpha = 0.6f), radius = coreR * 0.98f, center = c)
            drawCircle(hair, radius = coreR, center = c, style = Stroke(1.dp.toPx()))
        }
    }

    // 5) Soft scrim where the overlapping status headline sits: keeps the big type
    // readable as it crosses the tunnel's lower rings.
    val scrimC = Offset(c.x, c.y + R * 0.62f)
    val scrimCol = if (sx.light) lerp(sx.bgTop, Color.White, 0.45f) else sx.bgBottom
    drawCircle(Brush.radialGradient(listOf(scrimCol.copy(alpha = 0.72f), Color.Transparent), center = scrimC, radius = R * 0.56f), radius = R * 0.56f, center = scrimC)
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
