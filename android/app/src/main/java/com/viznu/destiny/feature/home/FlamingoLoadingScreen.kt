package com.viznu.destiny.feature.home

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.viznu.destiny.ui.components.DestinyBirdLogo
import com.viznu.destiny.ui.components.FinzoMascot
import com.viznu.destiny.ui.components.FinzoMood
import com.viznu.destiny.ui.theme.DestinySignatureFontFamily
import com.viznu.destiny.ui.theme.DestinyTaglineFontFamily
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun FlamingoLoadingScreen(
    headline: String,
    subtitle: String,
    onFinished: () -> Unit,
    durationMs: Long = 2200L
) {
    var started by remember { mutableStateOf(false) }
    val progress by animateFloatAsState(
        targetValue = if (started) 1f else 0f,
        animationSpec = tween(durationMillis = durationMs.toInt(), easing = LinearEasing),
        label = "FlamingoLoadProgress"
    )

    LaunchedEffect(Unit) {
        started = true
        delay(durationMs)
        onFinished()
    }

    val primaryColor = MaterialTheme.colorScheme.primary
    val primaryContainerColor = MaterialTheme.colorScheme.primaryContainer
    val bgColor = MaterialTheme.colorScheme.background

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(primaryContainerColor.copy(alpha = 0.45f), bgColor, bgColor)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Animated flying flamingos from left to right toward mountain destination
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            val destPeak = Offset(w * 0.86f, h * 0.36f)
            // Mountain peak on right
            val mountain = Path().apply {
                moveTo(w * 0.68f, h * 0.48f)
                lineTo(destPeak.x, destPeak.y)
                lineTo(w * 1.02f, h * 0.48f)
                close()
            }
            drawPath(
                path = mountain,
                brush = Brush.verticalGradient(
                    colors = listOf(primaryColor.copy(alpha = 0.45f), primaryContainerColor.copy(alpha = 0.15f)),
                    startY = destPeak.y,
                    endY = h * 0.48f
                )
            )
            drawCircle(
                color = primaryColor.copy(alpha = 0.25f),
                radius = 16.dp.toPx(),
                center = destPeak
            )
            drawCircle(
                color = primaryColor,
                radius = 4.dp.toPx(),
                center = destPeak
            )

            // Curved dotted flight path left -> right
            val route = Path().apply {
                moveTo(w * 0.08f, h * 0.46f)
                quadraticBezierTo(w * 0.45f, h * 0.32f, destPeak.x, destPeak.y)
            }
            drawPath(
                path = route,
                color = Color(0xFFF472B6).copy(alpha = 0.35f),
                style = Stroke(
                    width = 2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 12f), 0f)
                )
            )

            // 3 mono-color flamingos flying left -> right behind each other
            val lags = listOf(0f, 0.12f, 0.24f)
            lags.forEachIndexed { idx, lag ->
                val t = ((progress - lag) / 0.82f).coerceIn(0f, 1f)
                if (progress >= lag) {
                    val fx = w * (0.08f + 0.78f * t)
                    val fy = h * (0.46f - 0.10f * t) - sin(t * PI).toFloat() * (h * 0.065f)
                    val scale = 1.4f - idx * 0.2f
                    val alpha = 0.9f - idx * 0.2f
                    val bird = Path().apply {
                        moveTo(fx + 18f * scale, fy)
                        lineTo(fx + 5f * scale, fy - 3f * scale)
                        quadraticBezierTo(fx - 2f * scale, fy - 16f * scale, fx - 12f * scale, fy - 11f * scale)
                        lineTo(fx - 9f * scale, fy)
                        lineTo(fx - 12f * scale, fy + 11f * scale)
                        quadraticBezierTo(fx - 2f * scale, fy + 16f * scale, fx + 5f * scale, fy + 3f * scale)
                        close()
                    }
                    drawPath(path = bird, color = Color(0xFFF472B6).copy(alpha = alpha))
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp)
                .padding(top = 180.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FinzoMascot(size = 92.dp, mood = FinzoMood.EXCITED)
            Text(
                text = headline,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth(0.75f)
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = Color(0xFFF472B6),
                trackColor = MaterialTheme.colorScheme.outlineVariant
            )
            Text(
                text = "DESTINY • Smart India Travel Companion",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = DestinyTaglineFontFamily,
                    fontStyle = FontStyle.Italic,
                    letterSpacing = 0.8.sp
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * 3-Stage Creative App Launch Screen (Cloud-Free Aurora & Compass Orbit):
 * - Stage 1 (0s–3.0s): ONLY the redesigned Destiny logo centered & prominent with a soft breathing aura.
 * - Stage 2 (3.0s–4.8s): The flamingo launches from the logo into a BIG top-down flamingo soaring across
 *   expanding teal-and-amber compass rings, orbital arcs, & shimmering stardust ribbons while "Destiny" reveals.
 * - Stage 3 (4.8s–5.8s): The big flamingo swoops & settles into the top-right corner of "Destiny" with its dotted trail.
 */
@Composable
fun AppLaunchSplashScreen(
    isLoggedIn: Boolean,
    onFinished: (Boolean) -> Unit
) {
    var timelineSec by remember { mutableStateOf(0f) }

    val infiniteTransition = rememberInfiniteTransition(label = "LaunchWingAndOrbit")
    val wingFlap by infiniteTransition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 660, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "LaunchWingFlap"
    )
    val shimmerPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "LaunchShimmer"
    )

    LaunchedEffect(Unit) {
        val startNanos = System.nanoTime()
        val totalSec = 5.8f
        while (timelineSec < totalSec) {
            timelineSec = ((System.nanoTime() - startNanos) / 1_000_000_000f).coerceAtMost(totalSec)
            kotlinx.coroutines.delay(16L)
        }
        onFinished(isLoggedIn)
    }

    val monoPink = Color(0xFFE8789F)
    val coralAccent = Color(0xFFD65A31)
    val mintTeal = Color(0xFF8FD3CB)
    val warmAmber = Color(0xFFE9A23B)

    // Stage 1: Centered logo only (0.0s -> 3.0s, fades out 2.85s -> 3.25s)
    val stage1LogoAlpha = when {
        timelineSec < 0.4f -> (timelineSec / 0.4f)
        timelineSec < 2.85f -> 1f
        timelineSec < 3.25f -> 1f - ((timelineSec - 2.85f) / 0.4f)
        else -> 0f
    }.coerceIn(0f, 1f)
    val stage1Pulse = 1f + 0.04f * sin(timelineSec * 3.0).toFloat()

    // Stage 2: Compass Aurora & Flight progress (3.0s -> 4.8s)
    val flightT = ((timelineSec - 3.0f) / 1.8f).coerceIn(0f, 1f)
    val flightEased = FastOutSlowInEasing.transform(flightT)
    val auroraAlpha = when {
        timelineSec < 2.95f -> 0f
        timelineSec < 3.45f -> (timelineSec - 2.95f) / 0.5f
        timelineSec < 5.3f -> 1f
        else -> 1f - ((timelineSec - 5.3f) / 0.5f)
    }.coerceIn(0f, 1f)

    // "Destiny" styled wordmark reveal (3.85s -> 4.55s)
    val wordmarkAlpha = ((timelineSec - 3.85f) / 0.7f).coerceIn(0f, 1f)

    // Stage 3: Flamingo swoops & shrinks into top-right corner of "Destiny" (4.8s -> 5.55s)
    val dockT = ((timelineSec - 4.8f) / 0.75f).coerceIn(0f, 1f)
    val dockEased = FastOutSlowInEasing.transform(dockT)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0A1417),
                        Color(0xFF0E2225),
                        Color(0xFF142A2E),
                        Color(0xFF1C1C24)
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val centerPt = Offset(w * 0.5f, h * 0.5f)

            // Ambient radial glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(monoPink.copy(alpha = 0.16f), mintTeal.copy(alpha = 0.06f), Color.Transparent),
                    center = centerPt,
                    radius = w * 0.78f
                ),
                center = centerPt,
                radius = w * 0.78f
            )

            // Creative Stage 2 Backdrop (Cloud-Free): Expanding Compass Rings, Orbital Arcs & Stardust
            if (auroraAlpha > 0f) {
                listOf(0.28f, 0.44f, 0.62f, 0.82f).forEachIndexed { idx, baseFrac ->
                    val expand = ((flightEased * 0.18f) + shimmerPhase * 0.08f)
                    val radius = w * (baseFrac + expand)
                    drawCircle(
                        color = (if (idx % 2 == 0) mintTeal else warmAmber).copy(alpha = (0.14f - idx * 0.025f) * auroraAlpha),
                        radius = radius,
                        center = centerPt,
                        style = Stroke(
                            width = 1.3.dp.toPx(),
                            pathEffect = if (idx % 2 == 1) PathEffect.dashPathEffect(floatArrayOf(10f, 14f), shimmerPhase * 60f) else null
                        )
                    )
                }

                // Shimmering stardust motes rising gently around the flight corridor
                val motes = listOf(
                    Offset(0.22f, 0.72f), Offset(0.78f, 0.68f), Offset(0.30f, 0.42f),
                    Offset(0.72f, 0.38f), Offset(0.16f, 0.28f), Offset(0.84f, 0.26f),
                    Offset(0.40f, 0.62f), Offset(0.60f, 0.58f), Offset(0.45f, 0.22f),
                    Offset(0.56f, 0.78f)
                )
                motes.forEachIndexed { idx, pt ->
                    val yDrift = ((pt.y - flightEased * 0.18f + 1f) % 1f)
                    val twinkle = (0.3f + 0.7f * (0.5f + 0.5f * sin((shimmerPhase * 2 * PI + idx).toDouble()).toFloat())) * auroraAlpha
                    drawCircle(
                        color = (if (idx % 2 == 0) warmAmber else monoPink).copy(alpha = twinkle * 0.7f),
                        radius = if (idx % 3 == 0) 2.8.dp.toPx() else 1.8.dp.toPx(),
                        center = Offset(w * pt.x, h * yDrift)
                    )
                }
            }

            // Big Top-Down Mono-Pink Flamingo emerging at 3.0s, soaring upward, then docking at Destiny corner
            if (timelineSec >= 2.95f) {
                val soarX = w * 0.50f + sin(flightEased * PI * 1.25).toFloat() * (w * 0.11f)
                val soarY = h * (0.58f - 0.36f * flightEased)

                val wordmarkCenterY = h * 0.34f
                val dockTargetX = w * 0.50f + 86.dp.toPx()
                val dockTargetY = wordmarkCenterY - 12.dp.toPx()

                val fx = soarX + (dockTargetX - soarX) * dockEased
                val fy = soarY + (dockTargetY - soarY) * dockEased

                val baseScale = 3.40f * (density / 2.6f).coerceIn(0.85f, 1.35f)
                val endScale = 0.52f * (density / 2.6f).coerceIn(0.85f, 1.35f)
                val curScale = baseScale + (endScale - baseScale) * dockEased

                val bankAngle = if (dockT > 0f) 38f * dockEased else cos(flightEased * PI * 1.25).toFloat() * 10f

                // Dual luminous wingtip slipstream ribbons
                val ribbonAlpha = (1f - dockEased) * 0.52f
                if (ribbonAlpha > 0.02f) {
                    val trailL = Path().apply {
                        moveTo(fx - 44.dp.toPx(), fy + 16.dp.toPx())
                        quadraticBezierTo(fx - 64.dp.toPx(), fy + 95.dp.toPx(), fx - 26.dp.toPx(), fy + 185.dp.toPx())
                    }
                    val trailR = Path().apply {
                        moveTo(fx + 44.dp.toPx(), fy + 16.dp.toPx())
                        quadraticBezierTo(fx + 64.dp.toPx(), fy + 95.dp.toPx(), fx + 26.dp.toPx(), fy + 185.dp.toPx())
                    }
                    drawPath(
                        trailL,
                        Brush.verticalGradient(listOf(monoPink.copy(alpha = ribbonAlpha), Color.Transparent)),
                        style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawPath(
                        trailR,
                        Brush.verticalGradient(listOf(warmAmber.copy(alpha = ribbonAlpha), Color.Transparent)),
                        style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                // Dotted trail left behind as the flamingo settles at the right corner of "Destiny"
                if (dockEased > 0.35f) {
                    val dockTrailAlpha = ((dockEased - 0.35f) / 0.65f).coerceIn(0f, 1f) * 0.85f
                    val cornerTrail = Path().apply {
                        moveTo(fx - 26.dp.toPx(), fy + 10.dp.toPx())
                        quadraticBezierTo(fx - 14.dp.toPx(), fy - 4.dp.toPx(), fx - 5.dp.toPx(), fy + 2.dp.toPx())
                    }
                    drawPath(
                        path = cornerTrail,
                        color = monoPink.copy(alpha = dockTrailAlpha),
                        style = Stroke(
                            width = 2.dp.toPx(),
                            cap = StrokeCap.Round,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 6f), 0f)
                        )
                    )
                }

                drawTopDownUpwardFlamingo(
                    center = Offset(fx, fy),
                    scale = curScale,
                    bankDeg = bankAngle,
                    wingFlap = wingFlap * (1f - dockEased * 0.7f),
                    color = monoPink
                )
            }
        }

        // STAGE 1: ONLY the redesigned Destiny Logo centered & big (0s–3s)
        if (stage1LogoAlpha > 0.01f) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .alpha(stage1LogoAlpha)
                    .scale(stage1Pulse)
            ) {
                DestinyBirdLogo(size = 136.dp)
            }
        }

        // STAGE 2 & 3: Signature "Destiny" styled wordmark revealed above the clouds (flamingo docks at its top-right corner!)
        if (wordmarkAlpha > 0.01f) {
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 240.dp)
                    .alpha(wordmarkAlpha),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Destiny",
                    fontFamily = DestinySignatureFontFamily,
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Box(
                    modifier = Modifier
                        .width(120.dp)
                        .height(3.5.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(Brush.horizontalGradient(listOf(monoPink, coralAccent)))
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Smart India Travel Companion",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = DestinyTaglineFontFamily,
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp,
                        letterSpacing = 0.9.sp
                    ),
                    color = Color(0xFFA7F3D0)
                )
            }
        }

        // Sleek pink loading line sweeping left-to-right at the bottom after the logo stage
        if (timelineSec >= 2.8f) {
            val lineProgress = ((timelineSec - 2.8f) / 3.0f).coerceIn(0f, 1f)
            val lineAlpha = ((timelineSec - 2.8f) / 0.35f).coerceIn(0f, 1f)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 42.dp, start = 40.dp, end = 40.dp)
                    .fillMaxWidth()
                    .height(4.dp)
                    .alpha(lineAlpha)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color.White.copy(alpha = 0.14f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(lineProgress.coerceAtLeast(0.03f))
                        .height(4.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xFFF472B6),
                                    monoPink,
                                    Color(0xFFFFA8C8)
                                )
                            )
                        )
                )
            }
        }
    }
}

private fun DrawScope.drawSoftCloud(
    center: Offset,
    width: Float,
    alpha: Float
) {
    val cloudColor = Color(0xFFF6F1E7).copy(alpha = alpha)
    val rMain = width * 0.22f
    drawCircle(color = cloudColor, radius = rMain * 1.15f, center = Offset(center.x, center.y - rMain * 0.18f))
    drawCircle(color = cloudColor, radius = rMain * 0.95f, center = Offset(center.x - width * 0.22f, center.y))
    drawCircle(color = cloudColor, radius = rMain * 0.90f, center = Offset(center.x + width * 0.22f, center.y + rMain * 0.05f))
    drawCircle(color = cloudColor, radius = rMain * 0.70f, center = Offset(center.x - width * 0.38f, center.y + rMain * 0.14f))
    drawCircle(color = cloudColor, radius = rMain * 0.68f, center = Offset(center.x + width * 0.38f, center.y + rMain * 0.16f))
}

private fun DrawScope.drawTopDownUpwardFlamingo(
    center: Offset,
    scale: Float,
    bankDeg: Float,
    wingFlap: Float,
    color: Color
) {
    val wingSpread = (26f + wingFlap * 5.5f) * scale
    val wingTipDrop = (12f - wingFlap * 4.5f) * scale

    rotate(degrees = bankDeg, pivot = center) {
        // Outstretched trailing legs behind tail (pointing down)
        drawLine(
            color = color.copy(alpha = 0.9f),
            start = Offset(center.x - 2.6f * scale, center.y + 11f * scale),
            end = Offset(center.x - 3.2f * scale, center.y + 29f * scale),
            strokeWidth = 1.7f * scale,
            cap = StrokeCap.Round
        )
        drawLine(
            color = color.copy(alpha = 0.9f),
            start = Offset(center.x + 2.6f * scale, center.y + 11f * scale),
            end = Offset(center.x + 3.2f * scale, center.y + 29f * scale),
            strokeWidth = 1.7f * scale,
            cap = StrokeCap.Round
        )

        // Top-down mono-pink flamingo body, long neck + curved bill (pointing UP), & sweeping wings
        val bodyAndWings = Path().apply {
            // Tip of flamingo bill (top)
            moveTo(center.x, center.y - 30f * scale)
            // Curved upper bill & head
            quadraticBezierTo(center.x + 2.8f * scale, center.y - 25f * scale, center.x + 2.4f * scale, center.y - 20f * scale)
            // Slender outstretched neck -> right shoulder
            lineTo(center.x + 3.8f * scale, center.y - 7f * scale)
            // Right wing leading edge
            quadraticBezierTo(
                center.x + wingSpread * 0.72f,
                center.y - 10f * scale,
                center.x + wingSpread,
                center.y + wingTipDrop * 0.35f
            )
            // Right wing trailing feathers
            quadraticBezierTo(
                center.x + wingSpread * 0.58f,
                center.y + 12f * scale,
                center.x + 5.5f * scale,
                center.y + 10f * scale
            )
            // Tail
            lineTo(center.x, center.y + 15f * scale)
            lineTo(center.x - 5.5f * scale, center.y + 10f * scale)
            // Left wing trailing feathers
            quadraticBezierTo(
                center.x - wingSpread * 0.58f,
                center.y + 12f * scale,
                center.x - wingSpread,
                center.y + wingTipDrop * 0.35f
            )
            // Left wing leading edge
            quadraticBezierTo(
                center.x - wingSpread * 0.72f,
                center.y - 10f * scale,
                center.x - 3.8f * scale,
                center.y - 7f * scale
            )
            // Left neck & head back to bill tip
            lineTo(center.x - 2.4f * scale, center.y - 20f * scale)
            quadraticBezierTo(center.x - 2.0f * scale, center.y - 25f * scale, center.x, center.y - 30f * scale)
            close()
        }
        drawPath(path = bodyAndWings, color = color)
    }
}
