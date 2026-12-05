package com.uacspoofer.mobile.ui.shell

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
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
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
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
import com.uacspoofer.mobile.core.ConnectionState
import kotlin.math.min

/**
 * PowerCore — THE hero moment of FX Expressive, built on the mobile-design-android skill's
 * "compound expressiveness" rule: one element gets everything at once, everything else
 * on the screen stays quiet.
 *
 *  - shape morph: a 9-sided cookie that *morphs* into a circle as the tunnel comes up
 *    (true point-lerp morph on a slow spatial spring — weighty, physical, interruptible);
 *  - spring motion: press shrink = fast spatial spring; state colour = effects spring;
 *  - rich colour: the connected fill is the one loud brand gradient in the app;
 *  - while connecting, the cookie slowly rotates and a sweep runs the outline;
 *  - emphasized typography lives around it (the status headline).
 */
@Composable
fun PowerCore(state: ConnectionState, diameter: Dp, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val sx = LocalSx.current
    val view = LocalView.current
    val anim = sx.anim != AnimLevel.OFF
    val full = sx.anim == AnimLevel.FULL
    val busy = state == ConnectionState.CONNECTING || state == ConnectionState.DISCONNECTING
    PowerCoreHaptics(state, view)
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()

    // Spatial springs: press shrink (fast — small component), morph (slow — the loud moment).
    val scale by animateFloatAsState(if (pressed) 0.93f else 1f, animationSpec = FxSprings.fast(anim), label = "core-press")
    val morph by animateFloatAsState(
        if (state == ConnectionState.CONNECTED) 1f else 0f,
        animationSpec = FxSprings.slow(anim),
        label = "core-morph",
    )
    // Effects springs (critically damped — colour/opacity never overshoot): halo level.
    val glow by animateFloatAsState(
        if (state == ConnectionState.CONNECTED) 1f else 0f,
        animationSpec = FxSprings.effects(anim),
        label = "core-glow",
    )
    val sweep: State<Float> = if (busy && full) {
        rememberInfiniteTransition(label = "core-sweep").animateFloat(
            0f, 1f, infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Restart), label = "s",
        )
    } else {
        remember { mutableStateOf(0f) }
    }
    // While connecting the cookie slowly rotates — alive without noise.
    val rotation: State<Float> = if (state == ConnectionState.CONNECTING && full) {
        rememberInfiniteTransition(label = "core-rot").animateFloat(
            0f, 1f, infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart), label = "r",
        )
    } else {
        remember { mutableStateOf(0f) }
    }

    val glyph = when (state) {
        ConnectionState.CONNECTED -> sx.onAccent
        ConnectionState.ERROR -> sx.bad
        ConnectionState.CONNECTING, ConnectionState.DISCONNECTING -> sx.accent
        else -> sx.textDim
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
        Canvas(
            Modifier
                .size(diameter)
                .graphicsLayer { scaleX = scale; scaleY = scale },
        ) {
            val c = Offset(size.width / 2f, size.height / 2f)
            val r = min(size.width, size.height) / 2f
            val err = state == ConnectionState.ERROR
            val connected = state == ConnectionState.CONNECTED

            // Halo — the soft brand bloom that eases in with the tunnel.
            if (glow > 0.02f) {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(sx.accent.copy(alpha = 0.26f * glow), sx.accent.copy(alpha = 0.05f * glow), Color.Transparent),
                        center = c,
                        radius = r + 14.dp.toPx(),
                    ),
                    radius = r + 14.dp.toPx(),
                    center = c,
                )
            }

            // The morphing body: cookie (9 sides) relaxing into a disc.
            val rot = if (state == ConnectionState.CONNECTING) rotation.value * 40f else 0f
            val outline = cookieToCircleOutline(r - 4.dp.toPx(), morph, sides = 9, corner = 0.5f, rotation = -90f + rot)
            val body = outlinePath(outline, cx = c.x, cy = c.y)
            val fill: Brush = when {
                connected -> Brush.verticalGradient(
                    listOf(lerp(sx.accent, Color.White, 0.10f), sx.accent, lerp(sx.accent, sx.accent2, 0.5f)),
                    startY = c.y - r,
                    endY = c.y + r,
                )
                err -> Brush.radialGradient(
                    listOf(sx.bad.copy(alpha = 0.22f), sx.bad.copy(alpha = 0.10f)), center = c, radius = r,
                )
                else -> Brush.verticalGradient(listOf(lerp(sx.surfaceHigh, sx.accent, 0.05f), sx.surfaceHigh))
            }
            drawPath(path = body, brush = fill)
            drawPath(
                path = body,
                color = when {
                    connected -> Color.Transparent
                    err -> sx.bad
                    else -> lerp(sx.hairline, sx.accent, 0.34f)
                },
                style = Stroke(width = 2.dp.toPx()),
            )

            // Busy: a sweeping arc riding the morph outline's circumscribed ring.
            if (busy) {
                val strokeW = 5.dp.toPx()
                val ringR = r - strokeW / 2f - 2.dp.toPx()
                val color = if (state == ConnectionState.DISCONNECTING) sx.warn else sx.accent
                drawArc(
                    color = color,
                    startAngle = sweep.value * 360f,
                    sweepAngle = 95f,
                    useCenter = false,
                    topLeft = Offset(c.x - ringR, c.y - ringR),
                    size = androidx.compose.ui.geometry.Size(ringR * 2f, ringR * 2f),
                    style = Stroke(strokeW, cap = StrokeCap.Round),
                )
            }
        }
        Icon(
            Icons.Rounded.PowerSettingsNew, null,
            tint = glyph,
            modifier = Modifier.size(diameter * 0.30f),
        )
    }
}

@Composable
private fun PowerCoreHaptics(state: ConnectionState, view: View) {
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
