package com.foq.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.dp
import com.foq.app.ui.theme.FoqColors

enum class MascotMood { Happy, Worried, Celebrate, Sleepy, Cheeky }

/**
 * "Foqi" — a little alarm-clock buddy drawn in the same ink-outline style as the doodles.
 * Used on Home, Stats, Onboarding and the Warning overlay.
 */
@Composable
fun Mascot(mood: MascotMood, modifier: Modifier = Modifier.size(96.dp), animate: Boolean = true) {
    val t = rememberInfiniteTransition(label = "mascot")
    val bob by t.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(if (mood == MascotMood.Celebrate) 500 else 1500, easing = FastOutSlowInEasing),
            RepeatMode.Reverse,
        ),
        label = "bob",
    )
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val sw = w * 0.032f
        val st = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val ink = FoqColors.Ink
        val face = FoqColors.OnAccent
        val dy = if (animate) -h * 0.035f * bob else 0f

        translate(top = dy) {
            // legs
            drawLine(ink, Offset(w * 0.40f, h * 0.80f), Offset(w * 0.36f, h * 0.93f), sw, StrokeCap.Round)
            drawLine(ink, Offset(w * 0.60f, h * 0.80f), Offset(w * 0.64f, h * 0.93f), sw, StrokeCap.Round)
            drawLine(ink, Offset(w * 0.30f, h * 0.93f), Offset(w * 0.38f, h * 0.93f), sw, StrokeCap.Round)
            drawLine(ink, Offset(w * 0.62f, h * 0.93f), Offset(w * 0.70f, h * 0.93f), sw, StrokeCap.Round)

            // arms
            if (mood == MascotMood.Celebrate) {
                drawLine(ink, Offset(w * 0.18f, h * 0.52f), Offset(w * 0.06f, h * 0.30f), sw, StrokeCap.Round)
                drawLine(ink, Offset(w * 0.82f, h * 0.52f), Offset(w * 0.94f, h * 0.30f), sw, StrokeCap.Round)
            } else {
                drawLine(ink, Offset(w * 0.17f, h * 0.58f), Offset(w * 0.08f, h * 0.70f), sw, StrokeCap.Round)
                drawLine(ink, Offset(w * 0.83f, h * 0.58f), Offset(w * 0.92f, h * 0.70f), sw, StrokeCap.Round)
            }

            // alarm bells
            drawCircle(FoqColors.Coral, w * 0.10f, Offset(w * 0.27f, h * 0.20f))
            drawCircle(ink, w * 0.10f, Offset(w * 0.27f, h * 0.20f), style = st)
            drawCircle(FoqColors.Coral, w * 0.10f, Offset(w * 0.73f, h * 0.20f))
            drawCircle(ink, w * 0.10f, Offset(w * 0.73f, h * 0.20f), style = st)

            // body
            val body = wobblyCircle(w * 0.5f, h * 0.52f, w * 0.34f, 0.022f, 3)
            drawPath(body, FoqColors.Sun)
            drawPath(body, face, style = st)

            // tick marks
            drawLine(face, Offset(w * 0.5f, h * 0.22f), Offset(w * 0.5f, h * 0.27f), sw * 0.8f, StrokeCap.Round)
            drawLine(face, Offset(w * 0.2f, h * 0.52f), Offset(w * 0.25f, h * 0.52f), sw * 0.8f, StrokeCap.Round)
            drawLine(face, Offset(w * 0.8f, h * 0.52f), Offset(w * 0.75f, h * 0.52f), sw * 0.8f, StrokeCap.Round)

            val eyeL = Offset(w * 0.41f, h * 0.47f)
            val eyeR = Offset(w * 0.59f, h * 0.47f)
            val eyeSize = Size(w * 0.055f, h * 0.075f)

            fun ovalEye(c: Offset) = drawOval(face, Offset(c.x - eyeSize.width / 2, c.y - eyeSize.height / 2), eyeSize)
            fun closedEye(c: Offset, up: Boolean) = drawArc(
                face, if (up) 180f else 0f, 180f, false,
                Offset(c.x - w * 0.045f, c.y - h * 0.03f), Size(w * 0.09f, h * 0.06f), style = st,
            )

            // cheeks
            drawOval(FoqColors.Coral.copy(alpha = 0.55f), Offset(w * 0.30f, h * 0.56f), Size(w * 0.07f, h * 0.04f))
            drawOval(FoqColors.Coral.copy(alpha = 0.55f), Offset(w * 0.63f, h * 0.56f), Size(w * 0.07f, h * 0.04f))

            when (mood) {
                MascotMood.Happy -> {
                    ovalEye(eyeL); ovalEye(eyeR)
                    drawArc(face, 20f, 140f, false, Offset(w * 0.42f, h * 0.52f), Size(w * 0.16f, h * 0.10f), style = st)
                }
                MascotMood.Celebrate -> {
                    closedEye(eyeL, true); closedEye(eyeR, true)
                    val mouth = Path().apply {
                        moveTo(w * 0.42f, h * 0.57f)
                        quadraticBezierTo(w * 0.5f, h * 0.70f, w * 0.58f, h * 0.57f)
                        close()
                    }
                    drawPath(mouth, FoqColors.Coral)
                    drawPath(mouth, face, style = st)
                }
                MascotMood.Worried -> {
                    ovalEye(eyeL); ovalEye(eyeR)
                    drawLine(face, Offset(w * 0.36f, h * 0.38f), Offset(w * 0.45f, h * 0.41f), sw, StrokeCap.Round)
                    drawLine(face, Offset(w * 0.64f, h * 0.38f), Offset(w * 0.55f, h * 0.41f), sw, StrokeCap.Round)
                    drawOval(face, Offset(w * 0.47f, h * 0.58f), Size(w * 0.06f, h * 0.05f), style = st)
                    // sweat drop
                    val drop = Path().apply {
                        moveTo(w * 0.76f, h * 0.36f)
                        quadraticBezierTo(w * 0.72f, h * 0.44f, w * 0.76f, h * 0.45f)
                        quadraticBezierTo(w * 0.80f, h * 0.44f, w * 0.76f, h * 0.36f)
                    }
                    drawPath(drop, FoqColors.Sky)
                    drawPath(drop, face, style = Stroke(sw * 0.7f))
                }
                MascotMood.Sleepy -> {
                    closedEye(eyeL, false); closedEye(eyeR, false)
                    drawLine(face, Offset(w * 0.46f, h * 0.60f), Offset(w * 0.54f, h * 0.60f), sw, StrokeCap.Round)
                }
                MascotMood.Cheeky -> {
                    ovalEye(eyeL)
                    drawLine(face, Offset(eyeR.x - w * 0.04f, eyeR.y), Offset(eyeR.x + w * 0.04f, eyeR.y), sw, StrokeCap.Round)
                    drawArc(face, 10f, 160f, false, Offset(w * 0.42f, h * 0.53f), Size(w * 0.16f, h * 0.08f), style = st)
                    drawOval(FoqColors.Coral, Offset(w * 0.49f, h * 0.59f), Size(w * 0.06f, h * 0.05f))
                }
            }
        }
    }
}
