package com.jarvis.assistant.ui.orb

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlin.math.*

enum class OrbState { STANDBY, LISTENING, THINKING, SPEAKING }

private data class Frame(
    val angle: Float = 0f, val time: Float = 0f, val speed: Float = 0.12f,
    val dot: Float = 1f, val spread: Float = 0f, val alpha: Float = 0.42f
)

// 700 evenly spaced points on a unit sphere.
private val points = List(700) { i ->
    val y = 1f - 2f * (i + 0.5f) / 700f
    val r = sqrt(1f - y * y)
    val t = (PI * (3.0 - sqrt(5.0)) * i).toFloat()
    Triple(cos(t) * r, y, sin(t) * r)
}

@Composable
fun Orb(state: OrbState, audioLevel: Float, modifier: Modifier = Modifier) {
    val current by rememberUpdatedState(state)
    val level by rememberUpdatedState(audioLevel)
    var frame by remember { mutableStateOf(Frame()) }

    LaunchedEffect(Unit) {
        var last = 0L
        while (true) withFrameNanos { now ->
            val dt = if (last == 0L) 0f else (now - last) / 1e9f
            last = now
            val k = (dt * 6f).coerceAtMost(1f)
            val f = frame
            fun ease(from: Float, to: Float) = from + (to - from) * k
            val speed = when (current) {
                OrbState.STANDBY -> 0.12f
                OrbState.LISTENING -> 0.35f
                OrbState.THINKING -> 1.65f
                OrbState.SPEAKING -> 0.5f
            }
            val spread = when (current) {
                OrbState.LISTENING, OrbState.SPEAKING -> level * 0.28f
                else -> 0f
            }
            frame = Frame(
                angle = f.angle + f.speed * dt,
                time = f.time + dt,
                speed = ease(f.speed, speed),
                dot = ease(f.dot, if (current == OrbState.THINKING) 0.72f else 1f),
                spread = ease(f.spread, spread),
                alpha = ease(f.alpha, if (current == OrbState.STANDBY) 0.42f else 1f)
            )
        }
    }

    Canvas(modifier) {
        val f = frame
        val base = size.minDimension * 0.33f
        val breathe = 1f + 0.025f * sin(f.time * 1.6f)
        val speaking = current == OrbState.SPEAKING
        val pulse = if (speaking) 0.5f + 0.5f * sin(f.time * 9f) else 1f
        val ca = cos(f.angle)
        val sa = sin(f.angle)
        points.forEachIndexed { i, (x, y, z) ->
            val x1 = x * ca + z * sa
            val z1 = z * ca - x * sa
            val y2 = y * 0.94f - z1 * 0.34f
            val z2 = y * 0.34f + z1 * 0.94f
            val perspective = 2.8f / (2.8f - z2 * 0.6f)
            val depth = (z2 + 1f) / 2f
            val scatter = if (current == OrbState.LISTENING) (i % 7) / 6f else pulse
            val radius = base * (breathe + f.spread * scatter) * perspective
            val grow = if (speaking) 1f + f.spread * pulse * 2f else 1f
            drawCircle(
                color = Color.White.copy(alpha = f.alpha * (0.25f + 0.75f * depth)),
                radius = 1.dp.toPx() * (0.6f + depth) * f.dot * grow,
                center = center + Offset(x1 * radius, y2 * radius)
            )
        }
    }
}
