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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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
import androidx.compose.animation.core.animateFloatAsState
import com.uacspoofer.mobile.core.ConnectionState

/**
 * The connect button: one big circular control, the hero of the home screen.
 * Off: a quiet tonal disc with an outlined ring. Connecting: the ring becomes an animated
 * blue sweep. Connected: the disc fills with the brand gradient and the ring turns solid —
 * the single loud moment on the screen. Pressing scales the whole button on a fast spatial
 * spring; the state colour rides a critically damped effects spring (never overshoots).
 */
@Composable
fun FxOrb(state: ConnectionState, diameter: Dp, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val sx = LocalSx.current
    val view = LocalView.current
    val anim = sx.anim != AnimLevel.OFF
    val busy = state == ConnectionState.CONNECTING || state == ConnectionState.DISCONNECTING
    FxStateHaptics(state, view)
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.95f else 1f, animationSpec = FxMotion.fast(anim), label = "orb-press")
    val glow by animateFloatAsState(
        if (state == ConnectionState.CONNECTED) 1f else 0f,
        animationSpec = FxMotion.effects(anim), label = "orb-glow",
    )
    val glyph = when (state) {
        ConnectionState.CONNECTED -> sx.onAccent
        ConnectionState.ERROR -> sx.bad
        ConnectionState.CONNECTING, ConnectionState.DISCONNECTING -> sx.accent
        else -> sx.textDim
    }
    val sweep: State<Float> = if (busy && sx.anim == AnimLevel.FULL) {
        rememberInfiniteTransition(label = "orb-sweep").animateFloat(
            0f, 1f, infiniteRepeatable(tween(1300, easing = LinearEasing), RepeatMode.Restart), label = "s",
        )
    } else {
        remember { mutableStateOf(0f) }
    }
    Box(
        modifier
            .size(diameter)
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
                runCatching { view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY) }
                onClick()
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .size(diameter)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .orbDisc(sx, state, glow, ringPad = 6.dp)
        )
        if (busy) {
            Canvas(Modifier.size(diameter)) {
                val strokeW = 5.dp.toPx()
                val ringR = size.minDimension / 2f - strokeW / 2f - 6.dp.toPx()
                val color = if (state == ConnectionState.DISCONNECTING) sx.warn else sx.accent
                drawArc(
                    color = color,
                    startAngle = sweep.value * 360f, sweepAngle = 90f, useCenter = false,
                    topLeft = Offset(size.width / 2f - ringR, size.height / 2f - ringR),
                    size = androidx.compose.ui.geometry.Size(ringR * 2f, ringR * 2f),
                    style = Stroke(strokeW, cap = StrokeCap.Round),
                )
            }
        }
        Box(Modifier.size(diameter), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.PowerSettingsNew, null, tint = glyph, modifier = Modifier.size(diameter * 0.32f))
        }
    }
}

/** Static body of the button: ring + disc + (when protected) the halo, drawn in the draw phase. */
private fun Modifier.orbDisc(sx: SxColors, state: ConnectionState, glow: Float, ringPad: Dp): Modifier = drawWithCache {
    val strokeW = 5.dp.toPx()
    val ringR = size.minDimension / 2f - strokeW / 2f - ringPad.toPx()
    val discR = ringR - strokeW / 2f - 8.dp.toPx()
    val center = Offset(size.width / 2f, size.height / 2f)
    val connected = state == ConnectionState.CONNECTED
    val err = state == ConnectionState.ERROR
    val haloR = discR + 12.dp.toPx()
    onDrawBehind {
        // Halo: the soft brand bloom that fades in when the tunnel is up.
        if (glow > 0.02f) {
            drawCircle(
                brush = Brush.radialGradient(listOf(sx.accent.copy(alpha = 0.28f * glow), sx.accent.copy(alpha = 0.06f * glow), Color.Transparent), center = center, radius = haloR),
                radius = haloR, center = center,
            )
        }
        // Ring.
        val ringColor = when {
            connected -> sx.accent
            err -> sx.bad
            else -> sx.hairline
        }
        drawCircle(color = ringColor, radius = ringR, center = center, style = Stroke(strokeW, cap = StrokeCap.Round))
        // Disc.
        val discBrush = when {
            connected -> Brush.verticalGradient(listOf(lerp(sx.accent, Color.White, 0.10f), sx.accent), startY = center.y - discR, endY = center.y + discR)
            err -> Brush.radialGradient(listOf(sx.bad.copy(alpha = 0.22f), sx.bad.copy(alpha = 0.10f)), center = center, radius = discR)
            else -> Brush.verticalGradient(listOf(sx.surfaceHigh, sx.surface))
        }
        drawCircle(brush = discBrush, radius = discR, center = center)
        if (!connected) drawCircle(color = sx.hairline, radius = discR, center = center, style = Stroke(1.dp.toPx()))
    }
}

@Composable
private fun FxStateHaptics(state: ConnectionState, view: View) {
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
