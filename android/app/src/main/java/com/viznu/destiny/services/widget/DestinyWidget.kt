package com.viznu.destiny.services.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextDefaults
import com.viznu.destiny.MainActivity

/**
 * Jetpack Glance Home-Screen Widget for Destiny
 *
 * Shows:
 * 1. FINZO avatar with mood indicator
 * 2. Active trip name and countdown
 * 3. Wallet remaining balance bar
 * 4. Current weather badge
 *
 * Tapping the widget opens the Destiny app.
 */
class DestinyWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val prefs = context.getSharedPreferences("destiny_widget", Context.MODE_PRIVATE)
        val tripName = prefs.getString("trip_name", "No Active Trip") ?: "No Active Trip"
        val daysLeft = prefs.getInt("days_left", 0)
        val destination = prefs.getString("destination", "") ?: ""
        val budgetRemaining = prefs.getFloat("budget_remaining", 0f)
        val budgetTotal = prefs.getFloat("budget_total", 0f)
        val weatherCondition = prefs.getString("weather_condition", "☀️ Sunny") ?: "☀️ Sunny"
        val weatherTemp = prefs.getInt("weather_temp", 0)
        val finzoMood = prefs.getString("finzo_mood", "NORMAL") ?: "NORMAL"

        provideContent {
            GlanceTheme {
                DestinyWidgetContent(
                    tripName = tripName,
                    daysLeft = daysLeft,
                    destination = destination,
                    budgetRemaining = budgetRemaining,
                    budgetTotal = budgetTotal,
                    weatherCondition = weatherCondition,
                    weatherTemp = weatherTemp,
                    finzoMood = finzoMood
                )
            }
        }
    }
}

@Composable
private fun DestinyWidgetContent(
    tripName: String,
    daysLeft: Int,
    destination: String,
    budgetRemaining: Float,
    budgetTotal: Float,
    weatherCondition: String,
    weatherTemp: Int,
    finzoMood: String
) {
    val bgProvider = ColorProvider(
        day = Color.White,
        night = Color(0xFF1E293B)
    )
    val textPrimary = ColorProvider(
        day = Color(0xFF0F172A),
        night = Color.White
    )
    val textSecondary = ColorProvider(
        day = Color(0xFF64748B),
        night = Color(0xFF94A3B8)
    )
    val countdownBg = ColorProvider(
        day = Color(0xFFEFF6FF),
        night = Color(0xFF1E3A5F)
    )
    val countdownText = ColorProvider(
        day = Color(0xFF1D64EC),
        night = Color(0xFF60A5FA)
    )
    val weatherBg = ColorProvider(
        day = Color(0xFFFEF3C7),
        night = Color(0xFF451A03)
    )
    val weatherText = ColorProvider(
        day = Color(0xFF92400E),
        night = Color(0xFFFDE68A)
    )

    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(bgProvider)
            .padding(14.dp)
            .clickable(actionStartActivity<MainActivity>()),
        contentAlignment = Alignment.TopStart
    ) {
        Column(
            modifier = GlanceModifier.fillMaxSize()
        ) {
            // Row 1: FINZO Emoji + Trip Name
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = finzoMoodEmoji(finzoMood),
                    style = TextDefaults.defaultTextStyle.copy(
                        fontSize = 24.sp
                    )
                )
                Spacer(modifier = GlanceModifier.width(8.dp))
                Column(modifier = GlanceModifier.defaultWeight()) {
                    Text(
                        text = tripName,
                        maxLines = 1,
                        style = TextDefaults.defaultTextStyle.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = textPrimary
                        )
                    )
                    if (destination.isNotBlank()) {
                        Text(
                            text = destination,
                            maxLines = 1,
                            style = TextDefaults.defaultTextStyle.copy(
                                fontSize = 12.sp,
                                color = textSecondary
                            )
                        )
                    }
                }
            }

            Spacer(modifier = GlanceModifier.height(10.dp))

            // Row 2: Countdown Badge + Weather Badge
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Countdown
                Box(
                    modifier = GlanceModifier
                        .background(countdownBg)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (daysLeft > 0) "🗓 $daysLeft days left" else "🎉 Trip day!",
                        style = TextDefaults.defaultTextStyle.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = countdownText
                        )
                    )
                }

                Spacer(modifier = GlanceModifier.width(8.dp))

                // Weather badge
                Box(
                    modifier = GlanceModifier
                        .background(weatherBg)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$weatherCondition ${weatherTemp}°",
                        style = TextDefaults.defaultTextStyle.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = weatherText
                        )
                    )
                }
            }

            Spacer(modifier = GlanceModifier.height(10.dp))

            // Row 3: Budget progress
            if (budgetTotal > 0f) {
                val spent = budgetTotal - budgetRemaining
                val pct = ((spent / budgetTotal) * 100).toInt().coerceIn(0, 100)
                Text(
                    text = "₹${budgetRemaining.toInt()} left of ₹${budgetTotal.toInt()} ($pct% used)",
                    maxLines = 1,
                    style = TextDefaults.defaultTextStyle.copy(
                        fontSize = 11.sp,
                        color = textSecondary
                    )
                )
            }
        }
    }
}

private fun finzoMoodEmoji(mood: String): String = when (mood) {
    "EXCITED" -> "🦈🎉"
    "CELEBRATING" -> "🦈🥳"
    "CURIOUS" -> "🦈🤔"
    "SLEEPING" -> "🦈😴"
    "SUNNY" -> "🦈😎"
    "RAINY" -> "🦈🌧"
    "SNOWY" -> "🦈❄️"
    "WINDY" -> "🦈💨"
    "HOT" -> "🦈🥵"
    "ALERT" -> "🦈⚠️"
    "FOCUSED" -> "🦈🎯"
    else -> "🦈"
}

/**
 * BroadcastReceiver that bootstraps the Glance widget.
 * Registered in AndroidManifest.xml.
 */
class DestinyWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = DestinyWidget()
}
