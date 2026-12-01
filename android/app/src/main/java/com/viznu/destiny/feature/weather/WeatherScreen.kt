package com.viznu.destiny.feature.weather

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.viznu.destiny.domain.model.WeatherForecast
import com.viznu.destiny.ui.components.DestinyCard
import com.viznu.destiny.ui.components.DestinyTopAppBar
import com.viznu.destiny.ui.components.FinzoMascot

/**
 * Screen 22: Weather Forecast & FINZO Reaction Screen
 * Follows Rule 7.10 & 7.12:
 * Weather drives FINZO's animated state and influences AI outdoor/indoor advice.
 */
@Composable
fun WeatherScreen(
    weather: WeatherForecast,
    onBackClick: () -> Unit,
    onRefreshClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        topBar = {
            DestinyTopAppBar(
                title = "Destination Weather",
                onBackClick = onBackClick,
                actions = {
                    IconButton(onClick = onRefreshClick) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Block 1: FINZO Weather Reaction Mascot
            FinzoMascot(
                size = 140.dp,
                mood = weather.finzoMood
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "${weather.currentTemp}°C",
                style = MaterialTheme.typography.displayMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 48.sp
                ),
                color = MaterialTheme.colorScheme.onBackground
            )

            Text(
                text = "${weather.condition} in ${weather.location}",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = "Last updated: ${weather.lastUpdated}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.outline
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Block 2: Weather Metrics Grid (3 indicators)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricCard(
                    icon = Icons.Default.WaterDrop,
                    iconTint = Color(0xFF38BDF8),
                    label = "Rain Chance",
                    value = "${weather.rainProbability}%",
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    icon = Icons.Default.Air,
                    iconTint = Color(0xFF67E8F9),
                    label = "Wind Speed",
                    value = "${weather.windSpeedKm} km/h",
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    icon = Icons.Default.WbSunny,
                    iconTint = Color(0xFFFACC15),
                    label = "Humidity",
                    value = "${weather.humidityPct}%",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Block 3: AI Weather Advisory Box
            DestinyCard(
                backgroundColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            ) {
                Column {
                    Text(
                        text = "FINZO's Weather Briefing",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = weather.alert ?: buildString {
                            append("Current conditions in ${weather.location}: ${weather.condition} (${weather.currentTemp}°C).")
                            if (weather.rainProbability >= 50) {
                                append(" High chance of rain (${weather.rainProbability}%) — plan indoor stops and carry rain gear.")
                            } else {
                                append(" Low rain chance (${weather.rainProbability}%) — good window for outdoor sightseeing.")
                            }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Block 4: 5-Day Forecast Strip
            Text(
                text = "5-Day Outlook",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            DestinyCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    weather.forecastDays.forEach { day ->
                        val lowerCond = day.condition.lowercase()
                        val (condIcon, condTint) = when {
                            lowerCond.contains("rain") || lowerCond.contains("shower") -> Icons.Default.WaterDrop to Color(0xFF38BDF8)
                            lowerCond.contains("cloud") || lowerCond.contains("mist") -> Icons.Default.Cloud to Color(0xFFCBD5E1)
                            else -> Icons.Default.WbSunny to Color(0xFFFACC15)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = day.dayName,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.weight(1f)
                            )
                            Row(
                                modifier = Modifier.weight(1.2f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(condIcon, contentDescription = day.condition, tint = condTint, modifier = Modifier.size(16.dp))
                                Text(
                                    text = day.condition,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = "${day.tempMax}° / ${day.tempMin}°",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(36.dp))
        }
    }
}

@Composable
private fun MetricCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color = MaterialTheme.colorScheme.primary,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier.clip(RoundedCornerShape(14.dp))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )
        }
    }
}
