package com.viznu.destiny.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.sin

/**
 * Professional Destiny App Logo:
 * A balanced, multi-tone DESTINY emblem combining a soaring flamingo in mid-takeoff pose
 * sweeping upward from a teal-and-sand horizon ring toward a glowing coral-amber destination pin.
 */
@Composable
fun DestinyBirdLogo(
    size: Dp = 38.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val deepTeal = Color(0xFF0E5E5B)
        val mintTeal = Color(0xFF8FD3CB)
        val flamingoPink = Color(0xFFE8789F)
        val softBlush = Color(0xFFFFB2CD)
        val warmAmber = Color(0xFFE9A23B)
        val coral = Color(0xFFD65A31)

        // Layered twilight-teal emblem badge with warm upper-right beacon aura
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF146260), deepTeal, Color(0xFF072527)),
                center = Offset(w * 0.44f, h * 0.44f),
                radius = w * 0.56f
            ),
            radius = w * 0.48f,
            center = Offset(w * 0.5f, h * 0.5f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(warmAmber.copy(alpha = 0.22f), Color.Transparent),
                center = Offset(w * 0.74f, h * 0.28f),
                radius = w * 0.36f
            ),
            radius = w * 0.48f,
            center = Offset(w * 0.5f, h * 0.5f)
        )

        // Crisp multi-stop emblem border
        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(
                    mintTeal.copy(alpha = 0.80f),
                    flamingoPink.copy(alpha = 0.72f),
                    warmAmber.copy(alpha = 0.75f)
                )
            ),
            radius = w * 0.48f,
            center = Offset(w * 0.5f, h * 0.5f),
            style = Stroke(width = w * 0.032f)
        )

        // Destination Pin at upper-right with subtle landing ripple
        val pinX = w * 0.75f
        val pinY = h * 0.28f
        val pinR = w * 0.10f
        val pinTipY = pinY + pinR * 1.55f

        drawOval(
            color = warmAmber.copy(alpha = 0.30f),
            topLeft = Offset(pinX - pinR * 1.15f, pinTipY - pinR * 0.28f),
            size = Size(pinR * 2.3f, pinR * 0.75f),
            style = Stroke(width = w * 0.018f)
        )

        // Dotted journey arc sweeping from origin trail up into the destination pin base
        val routeArc = Path().apply {
            moveTo(w * 0.17f, h * 0.75f)
            cubicTo(w * 0.38f, h * 0.83f, w * 0.65f, h * 0.67f, pinX, pinTipY + w * 0.01f)
        }
        drawPath(
            path = routeArc,
            brush = Brush.horizontalGradient(listOf(mintTeal, warmAmber, coral)),
            style = Stroke(
                width = w * 0.038f,
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(w * 0.055f, w * 0.05f), 0f)
            )
        )
        drawCircle(
            color = mintTeal,
            radius = w * 0.025f,
            center = Offset(w * 0.17f, h * 0.75f)
        )

        drawCircle(
            color = warmAmber.copy(alpha = 0.28f),
            radius = pinR * 1.9f,
            center = Offset(pinX, pinY)
        )
        val pinBody = Path().apply {
            moveTo(pinX, pinTipY)
            cubicTo(pinX - pinR * 1.30f, pinY + pinR * 0.35f, pinX - pinR * 1.15f, pinY - pinR * 1.10f, pinX, pinY - pinR * 1.10f)
            cubicTo(pinX + pinR * 1.15f, pinY - pinR * 1.10f, pinX + pinR * 1.30f, pinY + pinR * 0.35f, pinX, pinTipY)
            close()
        }
        drawPath(
            path = pinBody,
            brush = Brush.verticalGradient(listOf(Color(0xFFF6C25B), warmAmber, coral))
        )
        drawCircle(
            color = Color(0xFFFFFBF2),
            radius = pinR * 0.40f,
            center = Offset(pinX, pinY - pinR * 0.10f)
        )

        // Far secondary wing accent for depth
        val farWing = Path().apply {
            moveTo(w * 0.36f, h * 0.51f)
            cubicTo(w * 0.34f, h * 0.33f, w * 0.41f, h * 0.21f, w * 0.51f, h * 0.25f)
            cubicTo(w * 0.45f, h * 0.34f, w * 0.44f, h * 0.44f, w * 0.46f, h * 0.51f)
            close()
        }
        drawPath(path = farWing, color = coral.copy(alpha = 0.85f))

        // Slender tucked flamingo legs gliding cleanly above the route trail
        drawLine(
            color = mintTeal,
            start = Offset(w * 0.31f, h * 0.59f),
            end = Offset(w * 0.19f, h * 0.67f),
            strokeWidth = w * 0.021f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = softBlush,
            start = Offset(w * 0.34f, h * 0.61f),
            end = Offset(w * 0.22f, h * 0.70f),
            strokeWidth = w * 0.021f,
            cap = StrokeCap.Round
        )

        // Primary arched soaring wing (soft pink -> coral gradient + feathered edge)
        val raisedWing = Path().apply {
            moveTo(w * 0.28f, h * 0.56f)
            cubicTo(w * 0.19f, h * 0.38f, w * 0.24f, h * 0.19f, w * 0.42f, h * 0.21f)
            cubicTo(w * 0.36f, h * 0.29f, w * 0.36f, h * 0.38f, w * 0.41f, h * 0.43f)
            cubicTo(w * 0.37f, h * 0.47f, w * 0.40f, h * 0.51f, w * 0.44f, h * 0.54f)
            close()
        }
        drawPath(
            path = raisedWing,
            brush = Brush.linearGradient(listOf(softBlush, flamingoPink, coral))
        )

        // Sculpted flamingo body + graceful S-neck reaching toward the destination pin
        val bodyAndNeck = Path().apply {
            // Tail tip
            moveTo(w * 0.23f, h * 0.59f)
            cubicTo(w * 0.32f, h * 0.49f, w * 0.45f, h * 0.48f, w * 0.51f, h * 0.52f)
            // Upper curve of S-neck leading gracefully up toward the pin
            cubicTo(w * 0.56f, h * 0.45f, w * 0.46f, h * 0.33f, w * 0.54f, h * 0.26f)
            cubicTo(w * 0.58f, h * 0.22f, w * 0.63f, h * 0.24f, w * 0.64f, h * 0.28f)
            // Classic hooked flamingo beak aiming at the pin
            quadraticBezierTo(w * 0.66f, h * 0.32f, w * 0.62f, h * 0.33f)
            quadraticBezierTo(w * 0.60f, h * 0.29f, w * 0.57f, h * 0.295f)
            // Throat & chest sweeping smoothly back to belly & tail
            cubicTo(w * 0.52f, h * 0.35f, w * 0.62f, h * 0.47f, w * 0.53f, h * 0.57f)
            cubicTo(w * 0.45f, h * 0.64f, w * 0.31f, h * 0.64f, w * 0.23f, h * 0.59f)
            close()
        }
        drawPath(
            path = bodyAndNeck,
            brush = Brush.linearGradient(listOf(softBlush, flamingoPink, Color(0xFFDF5E8A)))
        )

        // Dark-tipped beak detail & expressive crisp eye
        val beakTip = Path().apply {
            moveTo(w * 0.625f, h * 0.28f)
            quadraticBezierTo(w * 0.655f, h * 0.305f, w * 0.62f, h * 0.33f)
            quadraticBezierTo(w * 0.61f, h * 0.305f, w * 0.625f, h * 0.28f)
            close()
        }
        drawPath(path = beakTip, color = Color(0xFF1F2937))
        drawCircle(
            color = Color.White,
            radius = w * 0.015f,
            center = Offset(w * 0.595f, h * 0.268f)
        )
        drawCircle(
            color = Color(0xFF0F172A),
            radius = w * 0.008f,
            center = Offset(w * 0.597f, h * 0.268f)
        )
    }
}

/**
 * Compact mono-color pink flying flamingo mark used at the right corner of the "Destiny" wordmark.
 */
@Composable
fun MonoPinkFlamingoMark(
    size: Dp = 20.dp,
    tint: Color = Color(0xFFE8789F),
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val cx = this.size.width * 0.5f
        val cy = this.size.height * 0.5f
        val sc = this.size.width / 52f
        rotate(degrees = 38f, pivot = Offset(cx, cy)) {
            drawLine(
                color = tint,
                start = Offset(cx - 2f * sc, cy + 7f * sc),
                end = Offset(cx - 2.4f * sc, cy + 18f * sc),
                strokeWidth = 1.6f * sc,
                cap = StrokeCap.Round
            )
            drawLine(
                color = tint,
                start = Offset(cx + 2f * sc, cy + 7f * sc),
                end = Offset(cx + 2.4f * sc, cy + 18f * sc),
                strokeWidth = 1.6f * sc,
                cap = StrokeCap.Round
            )
            val bird = Path().apply {
                moveTo(cx, cy - 20f * sc)
                quadraticBezierTo(cx + 2.2f * sc, cy - 16f * sc, cx + 1.8f * sc, cy - 13f * sc)
                lineTo(cx + 2.8f * sc, cy - 4f * sc)
                quadraticBezierTo(cx + 14f * sc, cy - 7f * sc, cx + 19f * sc, cy + 2f * sc)
                quadraticBezierTo(cx + 10f * sc, cy + 8f * sc, cx + 4f * sc, cy + 6f * sc)
                lineTo(cx, cy + 10f * sc)
                lineTo(cx - 4f * sc, cy + 6f * sc)
                quadraticBezierTo(cx - 10f * sc, cy + 8f * sc, cx - 19f * sc, cy + 2f * sc)
                quadraticBezierTo(cx - 14f * sc, cy - 7f * sc, cx - 2.8f * sc, cy - 4f * sc)
                lineTo(cx - 1.8f * sc, cy - 13f * sc)
                quadraticBezierTo(cx - 1.6f * sc, cy - 16f * sc, cx, cy - 20f * sc)
                close()
            }
            drawPath(path = bird, color = tint)
        }
    }
}

/**
 * Live Floating Background:
 * - Winding, curved S-path with turns and bends from bottom-left to a Mountain Peak destination at top-right.
 * - 3 larger mono-color pink flamingos viewed from above (top-down silhouette), slowly floating & gliding behind each other.
 */
@Composable
fun LiveFlyingBirdBackground(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "SlowFlamingosBg")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1.26f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 28000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "FlamingoSlowFormation"
    )
    val wingFlap by transition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "FlamingoGentleWing"
    )

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Ambient violet/pink sky glows
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF7C3AED).copy(alpha = 0.16f), Color.Transparent),
                    center = Offset(w * 0.84f, h * 0.15f),
                    radius = w * 0.65f
                ),
                center = Offset(w * 0.84f, h * 0.15f),
                radius = w * 0.65f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFF472B6).copy(alpha = 0.08f), Color.Transparent),
                    center = Offset(w * 0.12f, h * 0.85f),
                    radius = w * 0.55f
                ),
                center = Offset(w * 0.12f, h * 0.85f),
                radius = w * 0.55f
            )

            // Creative Bottom-Right Animation: Layered Rolling Hills + Pulsing Compass Rings + Drifting Fireflies
            val compassCenter = Offset(w * 0.86f, h * 0.84f)
            val pulse = (sin(progress * PI * 2.0) * 0.5 + 0.5).toFloat()
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF34D399).copy(alpha = 0.14f), Color.Transparent),
                    center = compassCenter,
                    radius = w * 0.45f
                ),
                center = compassCenter,
                radius = w * 0.45f
            )
            // Pulsing radar / compass rings at bottom-right
            listOf(28.dp.toPx(), 48.dp.toPx(), 68.dp.toPx()).forEachIndexed { i, r ->
                drawCircle(
                    color = Color(0xFFA78BFA).copy(alpha = 0.07f + 0.05f * pulse),
                    radius = r + pulse * (6f * (i + 1)),
                    center = compassCenter,
                    style = Stroke(width = 1.2.dp.toPx())
                )
            }
            // Layered rolling hill silhouettes along bottom-right
            val hillBack = Path().apply {
                moveTo(w * 0.25f, h)
                quadraticBezierTo(w * 0.58f, h * 0.89f, w, h * 0.86f)
                lineTo(w, h)
                close()
            }
            drawPath(hillBack, color = Color(0xFF1E1B4B).copy(alpha = 0.45f))
            val hillFront = Path().apply {
                moveTo(w * 0.45f, h)
                quadraticBezierTo(w * 0.74f, h * 0.92f, w, h * 0.91f)
                lineTo(w, h)
                close()
            }
            drawPath(hillFront, color = Color(0xFF312E81).copy(alpha = 0.35f))
            // Gentle drifting starlight particles in bottom-right
            for (pIdx in 0..5) {
                val px = w * (0.62f + 0.06f * pIdx) + sin(progress * PI * 2 + pIdx).toFloat() * 14f
                val py = h * (0.76f + 0.03f * (pIdx % 3)) - ((progress * 40f + pIdx * 12f) % 40f)
                drawCircle(
                    color = if (pIdx % 2 == 0) Color(0xFF34D399).copy(alpha = 0.45f) else Color(0xFFC4B5FD).copy(alpha = 0.45f),
                    radius = 2.2.dp.toPx(),
                    center = Offset(px, py)
                )
            }

            // Mountain Peak Destination at Top-Right
            val peakTip = Offset(w * 0.84f, h * 0.12f)
            val mainMountain = Path().apply {
                moveTo(w * 0.62f, h * 0.25f)
                lineTo(peakTip.x, peakTip.y)
                lineTo(w * 1.02f, h * 0.25f)
                close()
            }
            drawPath(
                path = mainMountain,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF4C1D95).copy(alpha = 0.55f), Color(0xFF1E1B4B).copy(alpha = 0.25f)),
                    startY = peakTip.y,
                    endY = h * 0.25f
                )
            )
            // Secondary ridge beside peak
            val sideMountain = Path().apply {
                moveTo(w * 0.52f, h * 0.25f)
                lineTo(w * 0.69f, h * 0.165f)
                lineTo(w * 0.85f, h * 0.25f)
                close()
            }
            drawPath(
                path = sideMountain,
                color = Color(0xFF312E81).copy(alpha = 0.42f)
            )
            // Snow/moonlit summit cap
            val snowCap = Path().apply {
                moveTo(peakTip.x - w * 0.045f, peakTip.y + h * 0.028f)
                lineTo(peakTip.x, peakTip.y)
                lineTo(peakTip.x + w * 0.038f, peakTip.y + h * 0.028f)
                lineTo(peakTip.x + w * 0.012f, peakTip.y + h * 0.020f)
                lineTo(peakTip.x - w * 0.015f, peakTip.y + h * 0.032f)
                close()
            }
            drawPath(path = snowCap, color = Color(0xFFEDE9FE).copy(alpha = 0.55f))

            // Destination beacon above summit
            drawCircle(
                color = Color(0xFF34D399).copy(alpha = 0.18f),
                radius = 16.dp.toPx(),
                center = peakTip
            )
            drawCircle(
                color = Color(0xFF34D399).copy(alpha = 0.65f),
                radius = 4.dp.toPx(),
                center = peakTip
            )

            // Winding S-curve path with turns and bends from bottom-left to mountain peak
            fun pointOnWindingPath(t: Float): Offset {
                val xBase = w * (0.04f + 0.80f * t)
                val yBase = h * (0.88f - 0.76f * t)
                // Add graceful turns and bends
                val bendX = sin(t * PI * 3.0).toFloat() * (w * 0.11f)
                val bendY = sin(t * PI * 2.0).toFloat() * (h * 0.045f)
                return Offset(xBase + bendX, yBase + bendY)
            }

            val windingPath = Path().apply {
                val steps = 48
                val start = pointOnWindingPath(0f)
                moveTo(start.x, start.y)
                for (i in 1..steps) {
                    val p = pointOnWindingPath(i / steps.toFloat())
                    lineTo(p.x, p.y)
                }
            }
            drawPath(
                path = windingPath,
                color = Color(0xFFF472B6).copy(alpha = 0.16f),
                style = Stroke(
                    width = 1.6.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 14f), 0f)
                )
            )

            // Mono-color Top-Down Flamingo Silhouette (viewed from above)
            fun drawTopDownMonoFlamingo(center: Offset, angleDeg: Float, scale: Float, alpha: Float, flap: Float) {
                val monoColor = Color(0xFFF472B6).copy(alpha = alpha)
                val wingSpan = (22f + flap * 3.5f) * scale

                rotate(degrees = angleDeg, pivot = center) {
                    // Trailing slender legs behind (negative X)
                    drawLine(
                        color = monoColor,
                        start = Offset(center.x - 10f * scale, center.y - 2f * scale),
                        end = Offset(center.x - 24f * scale, center.y - 2.5f * scale),
                        strokeWidth = 1.6f * scale,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = monoColor,
                        start = Offset(center.x - 10f * scale, center.y + 2f * scale),
                        end = Offset(center.x - 24f * scale, center.y + 2.5f * scale),
                        strokeWidth = 1.6f * scale,
                        cap = StrokeCap.Round
                    )

                    // Top-down symmetrical swept wings + teardrop body
                    val topDownBird = Path().apply {
                        // Body & outstretched neck pointing forward (+X)
                        moveTo(center.x + 24f * scale, center.y) // beak tip
                        lineTo(center.x + 17f * scale, center.y - 2.2f * scale) // head
                        lineTo(center.x + 6f * scale, center.y - 3.5f * scale) // neck to shoulder
                        // Left wing from top view
                        quadraticBezierTo(
                            center.x - 1f * scale, center.y - wingSpan,
                            center.x - 14f * scale, center.y - wingSpan * 0.72f
                        )
                        quadraticBezierTo(
                            center.x - 9f * scale, center.y - 7f * scale,
                            center.x - 12f * scale, center.y
                        )
                        // Right wing from top view
                        quadraticBezierTo(
                            center.x - 9f * scale, center.y + 7f * scale,
                            center.x - 14f * scale, center.y + wingSpan * 0.72f
                        )
                        quadraticBezierTo(
                            center.x - 1f * scale, center.y + wingSpan,
                            center.x + 6f * scale, center.y + 3.5f * scale
                        )
                        lineTo(center.x + 17f * scale, center.y + 2.2f * scale)
                        close()
                    }
                    drawPath(path = topDownBird, color = monoColor)
                }
            }

            // 3 Larger Mono-Color Flamingos flying behind each other slowly
            val formation = listOf(
                Triple(0f, 1.65f, 0.72f),
                Triple(0.085f, 1.42f, 0.56f),
                Triple(0.17f, 1.22f, 0.42f)
            )
            formation.forEachIndexed { idx, (lag, sc, alpha) ->
                val t = progress - lag
                if (t in 0f..1f) {
                    val p = pointOnWindingPath(t)
                    val pNext = pointOnWindingPath((t + 0.015f).coerceAtMost(1f))
                    val angleRad = atan2((pNext.y - p.y).toDouble(), (pNext.x - p.x).toDouble())
                    val angleDeg = Math.toDegrees(angleRad).toFloat()
                    val flap = if (idx % 2 == 0) wingFlap else -wingFlap * 0.75f
                    drawTopDownMonoFlamingo(p, angleDeg, scale = sc, alpha = alpha, flap = flap)
                }
            }
        }
    }
}

/**
 * Creative editorial Flamingo Lagoon & Flight background design (static, rich layered composition).
 */
@Composable
fun StaticFlamingoBackground(
    tint: Color = Color(0xFFE8789F),
    accentTint: Color = Color(0xFFD65A31),
    oceanTint: Color = Color(0xFF1E5F8A),
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // 1. Soft layered sunset & lagoon organic waves filling lower & mid canvas
        val backWave = Path().apply {
            moveTo(0f, h * 0.56f)
            cubicTo(w * 0.28f, h * 0.48f, w * 0.65f, h * 0.66f, w, h * 0.52f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(path = backWave, color = accentTint.copy(alpha = 0.055f))

        val midWave = Path().apply {
            moveTo(0f, h * 0.72f)
            cubicTo(w * 0.35f, h * 0.80f, w * 0.68f, h * 0.62f, w, h * 0.74f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(path = midWave, color = oceanTint.copy(alpha = 0.055f))

        val frontWave = Path().apply {
            moveTo(0f, h * 0.86f)
            cubicTo(w * 0.40f, h * 0.81f, w * 0.72f, h * 0.92f, w, h * 0.84f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(path = frontWave, color = tint.copy(alpha = 0.06f))

        // 2. Decorative compass & sun halo in upper-right sky
        val sunCenter = Offset(w * 0.86f, h * 0.24f)
        drawCircle(color = accentTint.copy(alpha = 0.06f), radius = 64.dp.toPx(), center = sunCenter)
        drawCircle(
            color = accentTint.copy(alpha = 0.10f),
            radius = 86.dp.toPx(),
            center = sunCenter,
            style = Stroke(width = 1.2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 10f), 0f))
        )

        // 3. Delicate curved flight trail across the canvas
        val flightTrail = Path().apply {
            moveTo(w * 0.06f, h * 0.50f)
            cubicTo(w * 0.32f, h * 0.36f, w * 0.62f, h * 0.44f, w * 0.90f, h * 0.22f)
        }
        drawPath(
            path = flightTrail,
            color = tint.copy(alpha = 0.13f),
            style = Stroke(
                width = 1.5.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 12f), 0f)
            )
        )

        // 4. Stylized standing flamingo silhouette in lower-left lagoon
        val standX = w * 0.16f
        val standY = h * 0.82f
        val standColor = tint.copy(alpha = 0.14f)
        // Slender standing legs
        drawLine(standColor, Offset(standX, standY), Offset(standX - 3f, standY + 46f), strokeWidth = 2.2.dp.toPx(), cap = StrokeCap.Round)
        drawLine(standColor, Offset(standX + 5f, standY + 2f), Offset(standX + 14f, standY + 22f), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
        drawLine(standColor, Offset(standX + 14f, standY + 22f), Offset(standX + 2f, standY + 34f), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
        // Body + graceful S-neck
        drawOval(
            color = standColor,
            topLeft = Offset(standX - 22f, standY - 14f),
            size = androidx.compose.ui.geometry.Size(42f, 24f)
        )
        val neckPath = Path().apply {
            moveTo(standX + 14f, standY - 6f)
            cubicTo(standX + 28f, standY - 24f, standX + 10f, standY - 52f, standX + 22f, standY - 64f)
            lineTo(standX + 30f, standY - 58f)
            cubicTo(standX + 18f, standY - 46f, standX + 34f, standY - 22f, standX + 20f, standY - 2f)
            close()
        }
        drawPath(path = neckPath, color = standColor)

        // 5. Tropical reed leaves on bottom-right & bottom-left
        listOf(w * 0.05f, w * 0.09f, w * 0.91f, w * 0.95f).forEachIndexed { idx, rx ->
            val hLeaf = if (idx % 2 == 0) 68f else 48f
            val lean = if (rx < w * 0.5f) 14f else -14f
            val leaf = Path().apply {
                moveTo(rx, h)
                quadraticBezierTo(rx + lean, h - hLeaf * 0.6f, rx + lean * 1.4f, h - hLeaf)
                quadraticBezierTo(rx + lean * 0.3f, h - hLeaf * 0.5f, rx + 5f, h)
                close()
            }
            drawPath(path = leaf, color = oceanTint.copy(alpha = 0.09f))
        }

        // 6. Flying mono-color flamingo silhouettes
        fun drawFlyingFlamingo(center: Offset, angleDeg: Float, scale: Float, alpha: Float) {
            val mono = tint.copy(alpha = alpha)
            val wingSpan = 22f * scale
            rotate(degrees = angleDeg, pivot = center) {
                drawLine(mono, Offset(center.x - 10f * scale, center.y - 2f * scale), Offset(center.x - 23f * scale, center.y - 2.5f * scale), strokeWidth = 1.5f * scale, cap = StrokeCap.Round)
                drawLine(mono, Offset(center.x - 10f * scale, center.y + 2f * scale), Offset(center.x - 23f * scale, center.y + 2.5f * scale), strokeWidth = 1.5f * scale, cap = StrokeCap.Round)
                val bird = Path().apply {
                    moveTo(center.x + 23f * scale, center.y)
                    lineTo(center.x + 16f * scale, center.y - 2.2f * scale)
                    lineTo(center.x + 6f * scale, center.y - 3.4f * scale)
                    quadraticBezierTo(center.x - 1f * scale, center.y - wingSpan, center.x - 14f * scale, center.y - wingSpan * 0.72f)
                    quadraticBezierTo(center.x - 9f * scale, center.y - 7f * scale, center.x - 12f * scale, center.y)
                    quadraticBezierTo(center.x - 9f * scale, center.y + 7f * scale, center.x - 14f * scale, center.y + wingSpan * 0.72f)
                    quadraticBezierTo(center.x - 1f * scale, center.y + wingSpan, center.x + 6f * scale, center.y + 3.4f * scale)
                    lineTo(center.x + 16f * scale, center.y + 2.2f * scale)
                    close()
                }
                drawPath(path = bird, color = mono)
            }
        }

        drawFlyingFlamingo(Offset(w * 0.76f, h * 0.30f), -26f, 1.55f, 0.14f)
        drawFlyingFlamingo(Offset(w * 0.62f, h * 0.40f), -20f, 1.32f, 0.11f)
        drawFlyingFlamingo(Offset(w * 0.46f, h * 0.43f), -12f, 1.12f, 0.09f)
        drawFlyingFlamingo(Offset(w * 0.84f, h * 0.64f), -28f, 1.25f, 0.10f)
    }
}
