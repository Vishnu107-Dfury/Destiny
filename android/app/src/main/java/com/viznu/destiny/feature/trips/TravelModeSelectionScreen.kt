package com.viznu.destiny.feature.trips

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Train
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import com.viznu.destiny.domain.model.Trip
import com.viznu.destiny.domain.model.TripStyle
import com.viznu.destiny.ui.components.DestinyCard
import com.viznu.destiny.ui.components.DestinyPrimaryButton
import com.viznu.destiny.ui.components.DestinySecondaryButton
import com.viznu.destiny.ui.components.DestinyTopAppBar
import com.viznu.destiny.ui.components.ModeOptionCard
import com.viznu.destiny.ui.theme.DestinySpacing
import com.viznu.destiny.ui.theme.DestinyTheme

/**
 * Part 1: Three Travel Modes + Join a Group Trip
 */
@Composable
fun TravelModeSelectionScreen(
    onSelectPrivateTravel: () -> Unit,
    onSelectPublicTravel: () -> Unit,
    onSelectOneDayTravel: (TripStyle) -> Unit,
    onJoinGroupClick: () -> Unit,
    onBackClick: (() -> Unit)? = null,
    activeTrip: Trip? = null,
    onArchiveCurrentTripAndPlanNew: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var oneDayStyle by remember { mutableStateOf(TripStyle.GROUP) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        topBar = {
            if (onBackClick != null) {
                DestinyTopAppBar(
                    title = "Travel Modes",
                    onBackClick = onBackClick
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = DestinySpacing.lg, vertical = DestinySpacing.md),
            verticalArrangement = Arrangement.spacedBy(DestinySpacing.lg)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(DestinySpacing.xs)) {
                Text(
                    text = "How would you like to travel?",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Choose your travel style. We'll take care of the planning.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (activeTrip != null) {
                DestinyCard(backgroundColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)) {
                    Column(verticalArrangement = Arrangement.spacedBy(DestinySpacing.sm)) {
                        Text(
                            text = "CURRENTLY ON A TRIP",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "${activeTrip.name} (${activeTrip.destination})",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Want to start a new trip? Your current trip will be saved to Travel History.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        DestinyPrimaryButton(
                            text = "Plan Another Trip",
                            onClick = onArchiveCurrentTripAndPlanNew
                        )
                    }
                }
            }

            // 1. Private Travel
            ModeOptionCard(
                badge = "ROAD TRIPS • PERSONAL & RENTED",
                title = "Private Travel",
                description = "Plan your own adventure, your own way. Personal cars, bikes, rentals, or private cabs with editable route checkpoints.",
                icon = Icons.Default.DirectionsCar,
                onClick = onSelectPrivateTravel
            ) {
                Spacer(modifier = Modifier.height(DestinySpacing.xs))
                DestinyPrimaryButton(
                    text = "Plan Private Trip",
                    onClick = onSelectPrivateTravel
                )
            }

            // 2. Public Travel
            ModeOptionCard(
                badge = "TRAINS • BUSES • FLIGHTS",
                title = "Public Travel",
                description = "Discover destinations using trains, public & private buses, or flights—with guided or package options.",
                icon = Icons.Default.Train,
                onClick = onSelectPublicTravel
            ) {
                Spacer(modifier = Modifier.height(DestinySpacing.xs))
                DestinyPrimaryButton(
                    text = "Explore Public Travel",
                    onClick = onSelectPublicTravel
                )
            }

            // 3. One-Day / Short Distance
            ModeOptionCard(
                badge = "SHORT DISTANCE • SAME-DAY RETURN",
                title = "One-Day / Short Distance",
                description = "Explore nearby places and enjoy a quick adventure within a day. Includes >220 km feasibility check.",
                icon = Icons.Default.WbSunny,
                onClick = { onSelectOneDayTravel(oneDayStyle) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(DestinySpacing.sm)
                ) {
                    listOf(
                        TripStyle.GROUP to "Group Outing",
                        TripStyle.SOLO to "Solo Outing"
                    ).forEach { (style, label) ->
                        FilterChip(
                            selected = oneDayStyle == style,
                            onClick = { oneDayStyle = style },
                            label = { Text(label) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                DestinyPrimaryButton(
                    text = "Plan a One-Day Trip",
                    onClick = { onSelectOneDayTravel(oneDayStyle) }
                )
            }

            // 4. Join a Group Trip
            ModeOptionCard(
                badge = "GROUP INVITATION",
                title = "Join a Group Trip",
                description = "Have an invitation code or QR link from a trip admin? Enter it to join the shared itinerary and wallet.",
                icon = Icons.Default.GroupAdd,
                onClick = onJoinGroupClick
            ) {
                Spacer(modifier = Modifier.height(DestinySpacing.xs))
                DestinySecondaryButton(
                    text = "Enter Invitation Code",
                    leadingIcon = Icons.Default.GroupAdd,
                    onClick = onJoinGroupClick
                )
            }

            Spacer(modifier = Modifier.height(DestinySpacing.xl))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TravelModeSelectionLightPreview() {
    DestinyTheme(darkTheme = false) {
        TravelModeSelectionScreen({}, {}, {}, {}, {})
    }
}

@Preview(showBackground = true)
@Composable
private fun TravelModeSelectionDarkPreview() {
    DestinyTheme(darkTheme = true) {
        TravelModeSelectionScreen({}, {}, {}, {}, {})
    }
}
