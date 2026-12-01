package com.viznu.destiny.feature.journey

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.viznu.destiny.domain.model.JourneyState
import com.viznu.destiny.domain.model.LiveJourney
import com.viznu.destiny.services.location.JourneyLocationService
import com.viznu.destiny.ui.components.DestinyCard
import com.viznu.destiny.ui.components.DestinyPrimaryButton
import com.viznu.destiny.ui.components.DestinySecondaryButton
import com.viznu.destiny.ui.components.DestinyTopAppBar
import com.viznu.destiny.ui.components.FinzoMascot
import com.viznu.destiny.ui.components.FinzoMood

/**
 * Screen 23 & 24: Live Journey Hub & Real-time Location Controls
 * Strictly adheres to UI Rule 4.1:
 * - One primary purpose (track ongoing transit and provide safe driving controls)
 * - Max 4 blocks above fold
 * - Opt-in tracking banner with clear termination button
 */
@Composable
fun LiveJourneyScreen(
    journey: LiveJourney,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        topBar = {
            DestinyTopAppBar(
                title = "Live Journey",
                onBackClick = onBackClick
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))
            LiveJourneyContent(
                journey = journey,
                onReturnClick = onBackClick
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

/**
 * Reusable Live Journey telemetry, companion card, and start/pause/resume/stop controls,
 * hosted inside MapScreen's Journey mode as well as LiveJourneyScreen.
 */
@Composable
fun LiveJourneyContent(
    journey: LiveJourney,
    onReturnClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        hasLocationPermission = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (hasLocationPermission) {
            JourneyLocationService.start(context, journey.tripId)
        }
    }

    val progress = if (journey.totalDistanceKm > 0) {
        ((journey.totalDistanceKm - journey.distanceRemainingKm) / journey.totalDistanceKm).toFloat().coerceIn(0f, 1f)
    } else 0f

    val finzoMood = when (journey.state) {
        JourneyState.ACTIVE -> FinzoMood.FOCUSED
        JourneyState.PAUSED -> FinzoMood.SLEEPING
        JourneyState.COMPLETED -> FinzoMood.CELEBRATING
        JourneyState.NOT_STARTED -> FinzoMood.CURIOUS
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

            // Block 1: Route & Status Hero Card
            DestinyCard(
                backgroundColor = when (journey.state) {
                    JourneyState.ACTIVE -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                    JourneyState.PAUSED -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.4f)
                    JourneyState.COMPLETED -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)
                    JourneyState.NOT_STARTED -> MaterialTheme.colorScheme.surface
                }
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = when (journey.state) {
                                JourneyState.ACTIVE -> MaterialTheme.colorScheme.primary
                                JourneyState.PAUSED -> MaterialTheme.colorScheme.tertiary
                                JourneyState.COMPLETED -> MaterialTheme.colorScheme.secondary
                                JourneyState.NOT_STARTED -> MaterialTheme.colorScheme.outline
                            }
                        ) {
                            Text(
                                text = journey.state.name,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                ),
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }

                        Text(
                            text = "Driver: ${journey.activeDriverName}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "${journey.origin} → ${journey.destination}",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${(progress * 100).toInt()}% completed",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${journey.distanceRemainingKm.toInt()} km remaining",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Block 2: Live Metrics Strip (ETA, Speed, Remaining)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                JourneyMetricCard(
                    label = "ETA",
                    value = "${journey.etaMinutes / 60}h ${journey.etaMinutes % 60}m",
                    icon = Icons.Default.Timer,
                    modifier = Modifier.weight(1f)
                )
                JourneyMetricCard(
                    label = "Speed",
                    value = "${journey.currentSpeedKmh.toInt()} km/h",
                    icon = Icons.Default.Speed,
                    modifier = Modifier.weight(1f)
                )
                JourneyMetricCard(
                    label = "Total Dist",
                    value = "${journey.totalDistanceKm.toInt()} km",
                    icon = Icons.Default.Route,
                    modifier = Modifier.weight(1f)
                )
            }

            // Block 3: Mascot Navigation Companion Card
            DestinyCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FinzoMascot(size = 48.dp, mood = finzoMood)
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when (journey.state) {
                                JourneyState.ACTIVE -> "FINZO is Navigating With You!"
                                JourneyState.PAUSED -> "Journey Paused"
                                JourneyState.COMPLETED -> "Destination Reached!"
                                JourneyState.NOT_STARTED -> "Ready to Roll?"
                            },
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = when (journey.state) {
                                JourneyState.ACTIVE -> "Location broadcast is live and shared with all trip crew members."
                                JourneyState.PAUSED -> "GPS updates paused to save battery during your pitstop."
                                JourneyState.COMPLETED -> "Great road trip! All trip members safely arrived."
                                JourneyState.NOT_STARTED -> "Start journey to activate live GPS telemetry and background speed alerts."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Block 4: Journey Control Actions
            when (journey.state) {
                JourneyState.NOT_STARTED -> {
                    DestinyPrimaryButton(
                        text = "Start Live Journey",
                        leadingIcon = Icons.Default.Navigation,
                        onClick = {
                            if (hasLocationPermission) {
                                JourneyLocationService.start(context, journey.tripId)
                            } else {
                                permissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            }
                        }
                    )
                }
                JourneyState.ACTIVE -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            DestinySecondaryButton(
                                text = "Pause Tracking",
                                leadingIcon = Icons.Default.Pause,
                                onClick = { JourneyLocationService.pause(context) }
                            )
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            DestinyPrimaryButton(
                                text = "End Journey",
                                leadingIcon = Icons.Default.Stop,
                                onClick = { JourneyLocationService.stop(context) }
                            )
                        }
                    }
                }
                JourneyState.PAUSED -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            DestinyPrimaryButton(
                                text = "Resume Tracking",
                                leadingIcon = Icons.Default.PlayArrow,
                                onClick = { JourneyLocationService.resume(context) }
                            )
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            DestinySecondaryButton(
                                text = "End Journey",
                                leadingIcon = Icons.Default.Stop,
                                onClick = { JourneyLocationService.stop(context) }
                            )
                        }
                    }
                }
                JourneyState.COMPLETED -> {
                    DestinySecondaryButton(
                        text = "Return to Trip Hub",
                        onClick = onReturnClick
                    )
                }
            }
        }
}

@Composable
private fun JourneyMetricCard(
    label: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )
        }
    }
}
