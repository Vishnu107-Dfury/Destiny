package com.viznu.destiny.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

/**
 * FINZO Mascot Moods & Reactions
 */
enum class FinzoMood {
    NORMAL,
    EXCITED,
    CELEBRATING,
    CURIOUS,
    SLEEPING,
    SUNNY,
    RAINY,
    SNOWY,
    WINDY,
    HOT,
    ALERT,
    FOCUSED
}

/**
 * Animated Pink Flamingo Mascot (FINZO)
 * Cute friendly pink flamingo wearing a stylish small cap with a flower attached.
 * Supports Idle, Walking, Flying, Greeting, Excited, and Destination Discovery animations.
 */
@Composable
fun FinzoMascot(
    size: Dp = 100.dp,
    mood: FinzoMood = FinzoMood.NORMAL,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "FlamingoAnim")
    val bobDuration = when (mood) {
        FinzoMood.EXCITED, FinzoMood.CELEBRATING -> 650
        FinzoMood.FOCUSED -> 850
        FinzoMood.SLEEPING -> 2600
        else -> 1600
    }
    val bobOffset by transition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = bobDuration, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "FlamingoBob"
    )
    val wingFlap by transition.animateFloat(
        initialValue = -6f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (mood == FinzoMood.EXCITED || mood == FinzoMood.CELEBRATING) 420 else 1200,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "FlamingoWing"
    )

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val bob = bobOffset * (h / 100f)

            // Soft aura behind flamingo
            drawCircle(
                color = Color(0xFFF472B6).copy(alpha = 0.16f),
                radius = w * 0.44f,
                center = Offset(w * 0.5f, h * 0.52f)
            )

            // Slender legs (classic flamingo stance)
            val legColor = Color(0xFFFB7185)
            drawLine(
                color = legColor,
                start = Offset(w * 0.48f, h * 0.72f + bob * 0.4f),
                end = Offset(w * 0.48f, h * 0.92f),
                strokeWidth = w * 0.032f,
                cap = StrokeCap.Round
            )
            // Raised bent leg for playful flamingo pose
            val bentLeg = Path().apply {
                moveTo(w * 0.56f, h * 0.72f + bob * 0.4f)
                lineTo(w * 0.65f, h * 0.80f + bob * 0.3f)
                lineTo(w * 0.53f, h * 0.84f + bob * 0.3f)
            }
            drawPath(
                path = bentLeg,
                color = legColor,
                style = Stroke(width = w * 0.03f, cap = StrokeCap.Round)
            )

            // Plump pink body
            drawOval(
                color = Color(0xFFF472B6),
                topLeft = Offset(w * 0.28f, h * 0.49f + bob),
                size = Size(w * 0.46f, h * 0.27f)
            )

            // Animated wing
            rotate(degrees = wingFlap, pivot = Offset(w * 0.45f, h * 0.58f + bob)) {
                drawOval(
                    color = Color(0xFFEC4899),
                    topLeft = Offset(w * 0.31f, h * 0.53f + bob),
                    size = Size(w * 0.30f, h * 0.16f)
                )
            }

            // Graceful curved S-neck
            val neckPath = Path().apply {
                moveTo(w * 0.62f, h * 0.56f + bob)
                cubicTo(
                    w * 0.74f, h * 0.44f + bob,
                    w * 0.50f, h * 0.34f + bob,
                    w * 0.58f, h * 0.24f + bob
                )
            }
            drawPath(
                path = neckPath,
                color = Color(0xFFF472B6),
                style = Stroke(width = w * 0.095f, cap = StrokeCap.Round)
            )

            // Flamingo Head
            val headCenter = Offset(w * 0.60f, h * 0.22f + bob)
            drawCircle(
                color = Color(0xFFF9A8D4),
                radius = w * 0.115f,
                center = headCenter
            )

            // Iconic curved flamingo beak (white base + dark tip)
            val beakPath = Path().apply {
                moveTo(headCenter.x + w * 0.09f, headCenter.y - h * 0.02f)
                quadraticBezierTo(
                    headCenter.x + w * 0.22f, headCenter.y,
                    headCenter.x + w * 0.18f, headCenter.y + h * 0.09f
                )
                lineTo(headCenter.x + w * 0.09f, headCenter.y + h * 0.04f)
                close()
            }
            drawPath(path = beakPath, color = Color(0xFF1E1B4B))
            drawCircle(
                color = Color(0xFFFAFAFA),
                radius = w * 0.032f,
                center = Offset(headCenter.x + w * 0.11f, headCenter.y + h * 0.01f)
            )

            // Friendly eye & rosy cheek
            if (mood == FinzoMood.SLEEPING) {
                drawLine(
                    color = Color(0xFF18181B),
                    start = Offset(headCenter.x + w * 0.01f, headCenter.y - h * 0.01f),
                    end = Offset(headCenter.x + w * 0.06f, headCenter.y - h * 0.01f),
                    strokeWidth = w * 0.02f,
                    cap = StrokeCap.Round
                )
            } else {
                drawCircle(
                    color = Color(0xFF18181B),
                    radius = w * 0.024f,
                    center = Offset(headCenter.x + w * 0.03f, headCenter.y - h * 0.015f)
                )
                drawCircle(
                    color = Color.White,
                    radius = w * 0.009f,
                    center = Offset(headCenter.x + w * 0.036f, headCenter.y - h * 0.022f)
                )
            }

            // Stylish small cap on top of head
            val capCenter = Offset(headCenter.x - w * 0.01f, headCenter.y - h * 0.105f)
            drawArc(
                color = Color(0xFF7C3AED),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(capCenter.x - w * 0.10f, capCenter.y - h * 0.055f),
                size = Size(w * 0.20f, h * 0.11f)
            )
            // Cap brim
            drawLine(
                color = Color(0xFFA78BFA),
                start = Offset(capCenter.x - w * 0.08f, capCenter.y),
                end = Offset(capCenter.x + w * 0.15f, capCenter.y + h * 0.01f),
                strokeWidth = w * 0.028f,
                cap = StrokeCap.Round
            )

            // Beautiful flower attached to the cap!
            val flowerCenter = Offset(capCenter.x - w * 0.07f, capCenter.y - h * 0.025f)
            val petalRadius = w * 0.026f
            for (i in 0 until 5) {
                val angle = (i * 72.0) * Math.PI / 180.0
                val px = flowerCenter.x + (cos(angle) * petalRadius * 1.15f).toFloat()
                val py = flowerCenter.y + (sin(angle) * petalRadius * 1.15f).toFloat()
                drawCircle(
                    color = Color(0xFF34D399),
                    radius = petalRadius * 0.72f,
                    center = Offset(px, py)
                )
            }
            drawCircle(
                color = Color(0xFFFBBF24),
                radius = petalRadius * 0.65f,
                center = flowerCenter
            )
        }
    }
}
