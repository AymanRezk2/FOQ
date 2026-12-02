package com.foq.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.foq.app.ui.theme.FoqColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Slightly irregular circle — gives shapes the hand-drawn feel of the reference art. */
fun wobblyCircle(cx: Float, cy: Float, r: Float, wobble: Float = 0.03f, seed: Int = 3): Path {
    val p = Path()
    val n = 56
    for (i in 0..n) {
        val a = (i.toFloat() / n) * 2f * PI.toFloat()
        val rr = r * (1f + wobble * sin(a * seed + 0.7f) + wobble * 0.5f * cos(a * (seed + 2)))
        val x = cx + rr * cos(a)
        val y = cy + rr * sin(a)
        if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
    }
    p.close()
    return p
}

enum class DoodleKind { Star, Sparkle, Squiggle, Heart, Swirl, Dots, Clock, Confetti }

/** Small decorative doodles. Keep to 1–3 per card so screens stay calm. */
@Composable
fun Doodle(
    kind: DoodleKind,
    modifier: Modifier = Modifier.size(28.dp),
    color: Color = FoqColors.Ink,
    fill: Color = FoqColors.Sun,
    spin: Boolean = false,
) {
    val t = rememberInfiniteTransition(label = "doodle")
    val angle by t.animateFloat(
        initialValue = -8f, targetValue = 8f,
        animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing), RepeatMode.Reverse),
        label = "doodleAngle",
    )
    Canvas(modifier) {
        rotate(if (spin) angle else 0f) { drawDoodle(kind, color, fill) }
    }
}

private fun DrawScope.drawDoodle(kind: DoodleKind, ink: Color, fill: Color) {
    val w = size.width
    val h = size.height
    val sw = (w * 0.07f).coerceAtLeast(2f)
    val stroke = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
    when (kind) {
        DoodleKind.Star -> {
            val p = Path()
            val cx = w / 2; val cy = h / 2
            for (i in 0 until 10) {
                val r = if (i % 2 == 0) w * 0.46f else w * 0.2f
                val a = -PI.toFloat() / 2 + i * PI.toFloat() / 5
                val x = cx + r * cos(a); val y = cy + r * sin(a)
                if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
            }
            p.close()
            drawPath(p, fill)
            drawPath(p, ink, style = stroke)
        }
        DoodleKind.Sparkle -> {
            val cx = w / 2; val cy = h / 2
            drawLine(ink, Offset(cx, h * 0.08f), Offset(cx, h * 0.92f), sw, StrokeCap.Round)
            drawLine(ink, Offset(w * 0.08f, cy), Offset(w * 0.92f, cy), sw, StrokeCap.Round)
            drawLine(ink, Offset(w * 0.25f, h * 0.25f), Offset(w * 0.4f, h * 0.4f), sw, StrokeCap.Round)
            drawLine(ink, Offset(w * 0.75f, h * 0.75f), Offset(w * 0.6f, h * 0.6f), sw, StrokeCap.Round)
        }
        DoodleKind.Squiggle -> {
            val p = Path()
            p.moveTo(0f, h * 0.5f)
            val seg = w / 4
            for (i in 0 until 4) {
                val x0 = i * seg
                p.quadraticBezierTo(x0 + seg / 2, if (i % 2 == 0) h * 0.1f else h * 0.9f, x0 + seg, h * 0.5f)
            }
            drawPath(p, ink, style = stroke)
        }
        DoodleKind.Heart -> {
            val p = Path()
            p.moveTo(w * 0.5f, h * 0.85f)
            p.cubicTo(w * 0.05f, h * 0.55f, w * 0.1f, h * 0.1f, w * 0.5f, h * 0.32f)
            p.cubicTo(w * 0.9f, h * 0.1f, w * 0.95f, h * 0.55f, w * 0.5f, h * 0.85f)
            p.close()
            drawPath(p, fill)
            drawPath(p, ink, style = stroke)
        }
        DoodleKind.Swirl -> {
            val p = Path()
            val cx = w / 2; val cy = h / 2
            for (i in 0..60) {
                val a = i / 60f * 4f * PI.toFloat()
                val r = w * 0.05f + (w * 0.42f) * (i / 60f)
                val x = cx + r * cos(a); val y = cy + r * sin(a)
                if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
            }
            drawPath(p, ink, style = stroke)
        }
        DoodleKind.Dots -> {
            val r = w * 0.08f
            drawCircle(ink, r, Offset(w * 0.2f, h * 0.3f))
            drawCircle(ink, r * 0.7f, Offset(w * 0.6f, h * 0.2f))
            drawCircle(ink, r, Offset(w * 0.45f, h * 0.7f))
            drawCircle(ink, r * 0.6f, Offset(w * 0.85f, h * 0.6f))
        }
        DoodleKind.Clock -> {
            val c = Offset(w / 2, h / 2)
            drawPath(wobblyCircle(c.x, c.y, w * 0.42f, 0.03f), fill)
            drawPath(wobblyCircle(c.x, c.y, w * 0.42f, 0.03f), ink, style = stroke)
            drawLine(ink, c, Offset(c.x, h * 0.25f), sw, StrokeCap.Round)
            drawLine(ink, c, Offset(w * 0.68f, h * 0.6f), sw, StrokeCap.Round)
        }
        DoodleKind.Confetti -> {
            val colors = listOf(FoqColors.Coral, FoqColors.Sun, FoqColors.Lavender, FoqColors.Mint, FoqColors.Sky)
            val pts = listOf(0.15f to 0.2f, 0.5f to 0.1f, 0.85f to 0.25f, 0.3f to 0.6f, 0.7f to 0.55f, 0.5f to 0.88f, 0.1f to 0.85f, 0.9f to 0.8f)
            pts.forEachIndexed { i, (x, y) ->
                rotate(i * 37f, Offset(w * x, h * y)) {
                    drawRoundRect(
                        colors[i % colors.size],
                        topLeft = Offset(w * x - w * 0.05f, h * y - h * 0.025f),
                        size = Size(w * 0.1f, h * 0.05f),
                        cornerRadius = CornerRadius(2f),
                    )
                }
            }
        }
    }
}

/** Hand-drawn icon set used for navigation and small labels — one stroke weight everywhere. */
enum class DoodleIconKind { Home, Stats, Chat, Settings, Clock, Bolt, Fire, Trophy, Apps, Shield }

@Composable
fun DoodleIcon(kind: DoodleIconKind, modifier: Modifier = Modifier.size(24.dp), color: Color = FoqColors.Ink) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val sw = (w * 0.09f).coerceAtLeast(2f)
        val st = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
        when (kind) {
            DoodleIconKind.Home -> {
                val roof = Path().apply {
                    moveTo(w * 0.12f, h * 0.5f); lineTo(w * 0.5f, h * 0.16f); lineTo(w * 0.88f, h * 0.5f)
                }
                drawPath(roof, color, style = st)
                val body = Path().apply {
                    moveTo(w * 0.22f, h * 0.44f); lineTo(w * 0.22f, h * 0.86f); lineTo(w * 0.78f, h * 0.86f); lineTo(w * 0.78f, h * 0.44f)
                }
                drawPath(body, color, style = st)
                drawLine(color, Offset(w * 0.5f, h * 0.86f), Offset(w * 0.5f, h * 0.66f), sw, StrokeCap.Round)
            }
            DoodleIconKind.Stats -> {
                drawLine(color, Offset(w * 0.22f, h * 0.84f), Offset(w * 0.22f, h * 0.56f), sw * 1.3f, StrokeCap.Round)
                drawLine(color, Offset(w * 0.5f, h * 0.84f), Offset(w * 0.5f, h * 0.2f), sw * 1.3f, StrokeCap.Round)
                drawLine(color, Offset(w * 0.78f, h * 0.84f), Offset(w * 0.78f, h * 0.42f), sw * 1.3f, StrokeCap.Round)
            }
            DoodleIconKind.Chat -> {
                drawRoundRect(color, Offset(w * 0.12f, h * 0.18f), Size(w * 0.76f, h * 0.52f), CornerRadius(w * 0.18f), style = st)
                val tail = Path().apply { moveTo(w * 0.3f, h * 0.7f); lineTo(w * 0.24f, h * 0.88f); lineTo(w * 0.46f, h * 0.7f) }
                drawPath(tail, color, style = st)
                drawCircle(color, sw * 0.6f, Offset(w * 0.36f, h * 0.44f))
                drawCircle(color, sw * 0.6f, Offset(w * 0.5f, h * 0.44f))
                drawCircle(color, sw * 0.6f, Offset(w * 0.64f, h * 0.44f))
            }
            DoodleIconKind.Settings -> {
                drawLine(color, Offset(w * 0.14f, h * 0.32f), Offset(w * 0.86f, h * 0.32f), sw, StrokeCap.Round)
                drawLine(color, Offset(w * 0.14f, h * 0.68f), Offset(w * 0.86f, h * 0.68f), sw, StrokeCap.Round)
                drawCircle(FoqColors.Paper, w * 0.11f, Offset(w * 0.64f, h * 0.32f))
                drawCircle(color, w * 0.11f, Offset(w * 0.64f, h * 0.32f), style = st)
                drawCircle(FoqColors.Paper, w * 0.11f, Offset(w * 0.36f, h * 0.68f))
                drawCircle(color, w * 0.11f, Offset(w * 0.36f, h * 0.68f), style = st)
            }
            DoodleIconKind.Clock -> {
                drawCircle(color, w * 0.38f, Offset(w / 2, h / 2), style = st)
                drawLine(color, Offset(w / 2, h / 2), Offset(w / 2, h * 0.28f), sw, StrokeCap.Round)
                drawLine(color, Offset(w / 2, h / 2), Offset(w * 0.66f, h * 0.6f), sw, StrokeCap.Round)
            }
            DoodleIconKind.Bolt -> {
                val p = Path().apply {
                    moveTo(w * 0.58f, h * 0.1f); lineTo(w * 0.24f, h * 0.56f); lineTo(w * 0.5f, h * 0.56f)
                    lineTo(w * 0.42f, h * 0.9f); lineTo(w * 0.76f, h * 0.44f); lineTo(w * 0.5f, h * 0.44f); close()
                }
                drawPath(p, color, style = st)
            }
            DoodleIconKind.Fire -> {
                val p = Path().apply {
                    moveTo(w * 0.5f, h * 0.9f)
                    cubicTo(w * 0.15f, h * 0.88f, w * 0.12f, h * 0.5f, w * 0.38f, h * 0.3f)
                    cubicTo(w * 0.38f, h * 0.45f, w * 0.46f, h * 0.5f, w * 0.5f, h * 0.5f)
                    cubicTo(w * 0.45f, h * 0.3f, w * 0.55f, h * 0.15f, w * 0.62f, h * 0.1f)
                    cubicTo(w * 0.66f, h * 0.35f, w * 0.9f, h * 0.45f, w * 0.85f, h * 0.68f)
                    cubicTo(w * 0.82f, h * 0.82f, w * 0.68f, h * 0.9f, w * 0.5f, h * 0.9f)
                    close()
                }
                drawPath(p, FoqColors.Coral)
                drawPath(p, color, style = st)
            }
            DoodleIconKind.Trophy -> {
                val cup = Path().apply {
                    moveTo(w * 0.28f, h * 0.16f); lineTo(w * 0.72f, h * 0.16f)
                    cubicTo(w * 0.72f, h * 0.5f, w * 0.6f, h * 0.58f, w * 0.5f, h * 0.58f)
                    cubicTo(w * 0.4f, h * 0.58f, w * 0.28f, h * 0.5f, w * 0.28f, h * 0.16f); close()
                }
                drawPath(cup, FoqColors.Sun)
                drawPath(cup, color, style = st)
                drawLine(color, Offset(w * 0.5f, h * 0.58f), Offset(w * 0.5f, h * 0.76f), sw, StrokeCap.Round)
                drawLine(color, Offset(w * 0.32f, h * 0.84f), Offset(w * 0.68f, h * 0.84f), sw, StrokeCap.Round)
                drawArc(color, 90f, 180f, false, Offset(w * 0.14f, h * 0.2f), Size(w * 0.2f, h * 0.2f), style = st)
                drawArc(color, -90f, 180f, false, Offset(w * 0.66f, h * 0.2f), Size(w * 0.2f, h * 0.2f), style = st)
            }
            DoodleIconKind.Apps -> {
                val s = Size(w * 0.3f, h * 0.3f)
                val r = CornerRadius(w * 0.08f)
                drawRoundRect(color, Offset(w * 0.14f, h * 0.14f), s, r, style = st)
                drawRoundRect(color, Offset(w * 0.56f, h * 0.14f), s, r, style = st)
                drawRoundRect(color, Offset(w * 0.14f, h * 0.56f), s, r, style = st)
                drawRoundRect(color, Offset(w * 0.56f, h * 0.56f), s, r, style = st)
            }
            DoodleIconKind.Shield -> {
                val p = Path().apply {
                    moveTo(w * 0.5f, h * 0.1f); lineTo(w * 0.84f, h * 0.24f)
                    cubicTo(w * 0.84f, h * 0.6f, w * 0.7f, h * 0.8f, w * 0.5f, h * 0.9f)
                    cubicTo(w * 0.3f, h * 0.8f, w * 0.16f, h * 0.6f, w * 0.16f, h * 0.24f); close()
                }
                drawPath(p, color, style = st)
                val tick = Path().apply { moveTo(w * 0.36f, h * 0.5f); lineTo(w * 0.47f, h * 0.61f); lineTo(w * 0.66f, h * 0.4f) }
                drawPath(tick, color, style = st)
            }
        }
    }
}
