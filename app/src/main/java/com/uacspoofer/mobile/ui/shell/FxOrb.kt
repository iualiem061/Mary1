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
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.uacspoofer.mobile.core.ConnectionState

/**
 * The FX Vision connection orb: one circular lens, read at a glance from its ring.
 * Disconnected: ghost glass ring and a dim glyph. Connecting: a comet arc sweeps the ring
 * while the disc stays neutral. Connected: the ring is the full brand gradient and the disc
 * fills with the accent glow. Errors tint the ring warm. The whole orb is the tap target.
 */
@Composable
fun FxOrb(state: ConnectionState, diameter: Dp, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val sx = LocalSx.current
    val view = LocalView.current
    val busy = state == ConnectionState.CONNECTING || state == ConnectionState.DISCONNECTING
    FxStateHaptics(state, view)
    val ringPad = 7.dp
    val source = remember { MutableInteractionSource() }
    val glyph = when (state) {
        ConnectionState.CONNECTED -> sx.onAccent
        ConnectionState.ERROR -> sx.bad
        else -> sx.textDim
    }
    val sweep: State<Float> = if (busy && sx.anim == AnimLevel.FULL) {
        rememberInfiniteTransition(label = "orb-sweep").animateFloat(
            0f, 1f, infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Restart), label = "s",
        )
    } else {
        remember { mutableStateOf(0.25f) }
    }
    Box(
        modifier
            .size(diameter)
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
                runCatching { view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY) }
                onClick()
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(diameter).orbDisc(sx, state, ringPad))
        if (busy) {
            Canvas(Modifier.size(diameter)) {
                val strokeW = 5.dp.toPx()
                val ringR = size.minDimension / 2f - strokeW / 2f - ringPad.toPx()
                val color = if (state == ConnectionState.DISCONNECTING) sx.warn else sx.accent
                drawArc(
                    brush = Brush.sweepGradient(0f to color.copy(alpha = 0.95f), 70f to Color.Transparent, 360f to Color.Transparent),
                    startAngle = sweep.value * 360f, sweepAngle = 70f, useCenter = false,
                    topLeft = Offset(size.width / 2f - ringR, size.height / 2f - ringR),
                    size = Size(ringR * 2f, ringR * 2f),
                    style = Stroke(strokeW, cap = StrokeCap.Round),
                )
            }
        }
        Box(Modifier.size(diameter).indication(source, ripple(bounded = true)), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.PowerSettingsNew, null, tint = glyph, modifier = Modifier.size(diameter * 0.34f))
        }
    }
}

/** The static body of the orb: status ring + glass disc + glow, all drawn in the draw phase. */
private fun Modifier.orbDisc(sx: SxColors, state: ConnectionState, ringPad: Dp): Modifier = drawWithCache {
    val strokeW = 5.dp.toPx()
    val ringR = size.minDimension / 2f - strokeW / 2f - ringPad.toPx()
    val discR = ringR - strokeW / 2f - 6.dp.toPx()
    val center = Offset(size.width / 2f, size.height / 2f)
    val connected = state == ConnectionState.CONNECTED
    val err = state == ConnectionState.ERROR
    val busy = state == ConnectionState.CONNECTING || state == ConnectionState.DISCONNECTING
    val ringBrush: Brush = when {
        connected -> Brush.sweepGradient(listOf(sx.accent, sx.accent2, sx.accent))
        err -> Brush.sweepGradient(listOf(sx.bad, lerp(sx.bad, sx.warn, 0.6f), sx.bad))
        else -> Brush.sweepGradient(listOf(sx.hairline, sx.hairline.copy(alpha = 0.55f), sx.hairline))
    }
    val discGlow: Brush = when {
        connected -> Brush.radialGradient(listOf(sx.accent.copy(alpha = 0.55f), sx.accent.copy(alpha = 0.12f)), center = center, radius = discR)
        err -> Brush.radialGradient(listOf(sx.bad.copy(alpha = 0.35f), Color.Transparent), center = center, radius = discR)
        busy -> Brush.radialGradient(listOf(Color.White.copy(alpha = 0.10f), Color.Transparent), center = center, radius = discR)
        else -> Brush.radialGradient(listOf(Color.White.copy(alpha = 0.08f), Color.Transparent), center = center, radius = discR)
    }
    onDrawBehind {
        drawCircle(brush = ringBrush, radius = ringR, center = center, style = Stroke(strokeW, cap = StrokeCap.Round))
        drawCircle(brush = discGlow, radius = discR, center = center)
        drawCircle(color = if (sx.light) Color.White else sx.glassFillHigh, radius = discR, center = center)
        drawCircle(
            brush = Brush.verticalGradient(listOf(sx.specular, sx.hairline)),
            radius = discR, center = center, style = Stroke(1.2.dp.toPx()),
        )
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
