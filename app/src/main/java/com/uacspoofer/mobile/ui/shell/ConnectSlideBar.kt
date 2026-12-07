package com.uacspoofer.mobile.ui.shell

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.uacspoofer.mobile.core.ConnectionState
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Mary 8.2 — the ZedSecure connect control, ported faithfully:
 * the Bento slide bar (the wave track, the knob that rides the sine, the 72%
 * drag threshold, the squash haptics, the busy dash animation, RTL-aware) plus
 * the ZedSecure button bar, selectable in personalization.
 */

/** The state word on the bar. */
internal fun connectStateWord(state: ConnectionState): String = when (state) {
    ConnectionState.CONNECTED -> "متصل"
    ConnectionState.CONNECTING -> "در حال اتصال"
    ConnectionState.DISCONNECTING -> "در حال قطع"
    ConnectionState.ERROR -> "خطا در اتصال"
    else -> "خاموش"
}

/** The action word for accessibility. */
internal fun connectActionWord(state: ConnectionState): String = when (state) {
    ConnectionState.CONNECTED -> "قطع اتصال"
    ConnectionState.CONNECTING -> "لغو تلاش"
    else -> "اتصال"
}

/** The trailing hint: what a drag does in this state. */
internal fun connectHint(state: ConnectionState): String = when (state) {
    ConnectionState.CONNECTED -> "برای قطع بکشید"
    ConnectionState.CONNECTING -> "برای لغو بزنید"
    ConnectionState.ERROR -> "برای تلاش دوباره بکشید"
    else -> "برای اتصال بکشید"
}

/** How far the knob must travel before the drag commits (ZedSecure's 72%). */
private const val THRESHOLD = 0.72f

/** The slide bar — the ZedSecure signature connect control. */
@Composable
fun ConnectSlideBar(
    state: ConnectionState,
    onPrimary: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val sx = LocalSx.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val busy = state == ConnectionState.CONNECTING
    val engaged = busy || state == ConnectionState.CONNECTED
    val locked = state == ConnectionState.DISCONNECTING
    val rest = if (engaged) 1f else 0f
    val animate = sx.anim == AnimLevel.FULL

    var position by remember { mutableFloatStateOf(rest) }
    var dragging by remember { mutableStateOf(false) }
    var settle by remember { mutableStateOf<Job?>(null) }

    fun settleTo(target: Float) {
        settle?.cancel()
        settle = scope.launch {
            animate(position, target, animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow)) { v, _ ->
                position = v
            }
        }
    }

    LaunchedEffect(rest) { if (!dragging) settleTo(rest) }

    val label = connectStateWord(state)
    val action = connectActionWord(state)
    val hint = connectHint(state)
    val dot by animateColorAsState(
        when (state) {
            ConnectionState.CONNECTED -> sx.accentDeep
            ConnectionState.ERROR -> sx.bad
            ConnectionState.CONNECTING -> sx.accentDeep.copy(alpha = 0.65f)
            else -> sx.onAccent.copy(alpha = 0.4f)
        },
        label = "connect-dot",
    )

    Column(
        modifier
            .fillMaxWidth()
            .height(84.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(sx.accent)
            .semantics(mergeDescendants = true) {
                role = Role.Button
                stateDescription = label
                onClick(action) {
                    if (!locked) onPrimary()
                    true
                }
            }
            .padding(start = 14.dp, end = 14.dp, top = 9.dp, bottom = 8.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(9.dp).clip(CircleShape).background(dot))
            Spacer(Modifier.width(8.dp))
            Text(
                label,
                style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold),
                color = sx.onAccent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Text(
                hint,
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
                color = sx.onAccent.copy(alpha = 0.92f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        BoxWithConstraints(Modifier.fillMaxWidth().height(44.dp)) {
            val density = LocalDensity.current
            val knob = 40.dp
            val range = with(density) { (maxWidth - knob).toPx().coerceAtLeast(1f) }
            val amp = with(density) { WAVE_AMP.toPx() }
            val wavelength = with(density) { waveLength(range, WAVE_LENGTH.toPx()) }
            val draggableState = rememberDraggableState { delta ->
                if (!busy && !locked) position = (position + delta / range).coerceIn(0f, 1f)
            }
            val phase = if (busy && animate) wavePhase() else null
            val tap = rememberUpdatedState {
                when {
                    locked -> Unit
                    busy -> {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onPrimary()
                    }
                    else -> {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        val nudge = if (engaged) rest - 0.14f else rest + 0.14f
                        settle?.cancel()
                        settle = scope.launch {
                            animate(position, nudge, animationSpec = tween(140)) { v, _ -> position = v }
                            animate(position, rest, animationSpec = spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMediumLow)) { v, _ -> position = v }
                        }
                    }
                }
            }
            Box(
                Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) { detectTapGestures(onTap = { tap.value() }) }
                    .draggable(
                        state = draggableState,
                        orientation = Orientation.Horizontal,
                        enabled = !busy && !locked,
                        reverseDirection = rtl,
                        onDragStarted = {
                            settle?.cancel()
                            dragging = true
                        },
                        onDragStopped = {
                            dragging = false
                            val crossed = if (engaged) position < 1f - THRESHOLD else position > THRESHOLD
                            if (crossed) {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                settleTo(1f - rest)
                                onPrimary()
                            } else {
                                settleTo(rest)
                            }
                        },
                    ),
            ) {
                WaveTrack(
                    progress = { position },
                    color = sx.onAccent,
                    knob = with(density) { knob.toPx() },
                    amp = amp,
                    wavelength = wavelength,
                    rtl = rtl,
                    phase = phase,
                    connected = state == ConnectionState.CONNECTED,
                )
                Box(
                    Modifier
                        .align(Alignment.CenterStart)
                        .offset { IntOffset((position * range).roundToInt(), 0) }
                        .graphicsLayer { translationY = waveOffset(position * range, amp, wavelength) }
                        .size(knob)
                        .clip(CircleShape)
                        .background(sx.onAccent),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Filled.PowerSettingsNew, contentDescription = null, tint = sx.accent, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

private val WAVE_AMP = 4.5.dp
private val WAVE_LENGTH = 32.dp

/** Whole wave halves that fit the track, so the sine never tears at the ends. */
internal fun waveLength(range: Float, preferred: Float): Float {
    val halves = (range / (preferred / 2f)).roundToInt().coerceAtLeast(1)
    return 2f * range / halves
}

internal fun waveOffset(distance: Float, amp: Float, wavelength: Float): Float =
    amp * sin(2f * PI.toFloat() * distance / wavelength)

@Composable
private fun wavePhase(): State<Float> {
    val transition = rememberInfiniteTransition(label = "connect-wave")
    return transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Restart),
        label = "connect-wave-phase",
    )
}

/** The sine track: traversed part solid, the remainder a (live-dashed) ghost. */
@Composable
private fun WaveTrack(
    progress: () -> Float,
    color: Color,
    knob: Float,
    amp: Float,
    wavelength: Float,
    rtl: Boolean,
    phase: State<Float>?,
    connected: Boolean,
) {
    val path = remember { Path() }
    Canvas(Modifier.fillMaxSize()) {
        val p = progress()
        val width = size.width
        val mid = size.height / 2f
        val stroke = 4.5.dp.toPx()
        val start = knob / 2f
        val end = width - knob / 2f
        val knobCenter = start + p * (width - knob)
        fun build(from: Float, to: Float) {
            path.reset()
            var x = from
            path.moveTo(x, mid + waveOffset(x - start, amp, wavelength))
            while (x < to) {
                x = (x + 2f).coerceAtMost(to)
                path.lineTo(x, mid + waveOffset(x - start, amp, wavelength))
            }
        }
        scale(if (rtl) -1f else 1f, 1f, pivot = Offset(width / 2f, mid)) {
            if (knobCenter < end - 1f) {
                build(knobCenter, end)
                val dash = phase?.value
                drawPath(
                    path,
                    color.copy(alpha = if (dash != null) 0.9f else 0.3f),
                    style = Stroke(
                        width = stroke,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                        pathEffect = dash?.let { PathEffect.dashPathEffect(floatArrayOf(10.dp.toPx(), 9.dp.toPx()), -it * 19.dp.toPx()) },
                    ),
                )
            }
            if (knobCenter > start + 1f) {
                build(start, knobCenter)
                drawPath(
                    path,
                    color.copy(alpha = if (connected) 1f else 0.85f),
                    style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round),
                )
            }
        }
    }
}
