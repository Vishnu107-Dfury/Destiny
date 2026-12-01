package com.viznu.destiny.feature.trips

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
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Route
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.TextButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import com.viznu.destiny.domain.model.TravelMode
import com.viznu.destiny.domain.model.Trip
import com.viznu.destiny.domain.model.TripStyle
import com.viznu.destiny.domain.model.Wallet
import com.viznu.destiny.ui.components.DestinyCard
import com.viznu.destiny.ui.components.DestinyPrimaryButton
import com.viznu.destiny.ui.components.DestinySecondaryButton
import com.viznu.destiny.ui.components.DestinyTopAppBar
import com.viznu.destiny.ui.components.FinzoMascot
import com.viznu.destiny.ui.components.FinzoMood

/**
 * Screen 12: Trip Overview Hub
 * Central coordination workspace for the trip.
 */
@Composable
fun TripHubScreen(
    trip: Trip,
    wallet: Wallet?,
    onOpenWalletClick: () -> Unit,
    onOpenTimelineClick: () -> Unit,
    onOpenItineraryClick: () -> Unit,
    onOpenDiscoveryClick: () -> Unit,
    onOpenWeatherClick: () -> Unit,
    onOpenBudgetAdvisorClick: () -> Unit,
    onInviteMembersClick: () -> Unit,
    onOpenCheckpointsClick: () -> Unit = {},
    onOpenHistoryClick: () -> Unit = {},
    onFinishTripConfirmed: () -> Unit = {},
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showFinishConfirm by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Overview", "Wallet", "Plan")

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        topBar = {
            DestinyTopAppBar(
                title = trip.name,
                onBackClick = onBackClick,
                actions = {
                    IconButton(onClick = onInviteMembersClick) {
                        Icon(
                            imageVector = Icons.Default.PersonAdd,
                            contentDescription = "Invite",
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
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            // Block 1: Trip Hero Banner
            DestinyCard(
                backgroundColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primary
                        ) {
                            Text(
                                text = trip.category.displayName.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                ),
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }

                        Text(
                            text = "${trip.durationDays} Days Duration",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = trip.destination,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Text(
                        text = "Origin: ${trip.origin} • ${trip.memberCount} Travel Companions",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Block 2: Quick Stats Strip (3 metrics)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatPill(
                    icon = Icons.Default.CalendarMonth,
                    label = "Dates",
                    value = "${trip.startDate.dayOfMonth}-${trip.endDate.dayOfMonth} ${trip.startDate.month.name.take(3)}",
                    modifier = Modifier.weight(1f)
                )
                StatPill(
                    icon = Icons.Default.AccountBalanceWallet,
                    label = "Budget",
                    value = "₹ ${trip.budget.toInt()}",
                    modifier = Modifier.weight(1f)
                )
                StatPill(
                    icon = Icons.Default.Group,
                    label = "Crew",
                    value = "${trip.memberCount} Active",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Block 3: 2-Column Action Grid
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(modifier = Modifier.weight(1f)) {
                    DestinySecondaryButton(text = "Wallet", leadingIcon = Icons.Default.AccountBalanceWallet, onClick = onOpenWalletClick)
                }
                Box(modifier = Modifier.weight(1f)) {
                    DestinySecondaryButton(text = "Timeline", leadingIcon = Icons.Default.ReceiptLong, onClick = onOpenTimelineClick)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(modifier = Modifier.weight(1f)) {
                    DestinySecondaryButton(text = "Itinerary", leadingIcon = Icons.Default.Schedule, onClick = onOpenItineraryClick)
                }
                Box(modifier = Modifier.weight(1f)) {
                    DestinySecondaryButton(text = "Discovery", leadingIcon = Icons.Default.Explore, onClick = onOpenDiscoveryClick)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(modifier = Modifier.weight(1f)) {
                    DestinySecondaryButton(text = "Weather", leadingIcon = Icons.Default.Cloud, onClick = onOpenWeatherClick)
                }
                Box(modifier = Modifier.weight(1f)) {
                    DestinySecondaryButton(text = "Budget AI", leadingIcon = Icons.Default.Savings, onClick = onOpenBudgetAdvisorClick)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(modifier = Modifier.weight(1f)) {
                    DestinySecondaryButton(text = "Group Invite", leadingIcon = Icons.Default.Group, onClick = onInviteMembersClick)
                }
                Box(modifier = Modifier.weight(1f)) {
                    DestinySecondaryButton(text = "Travel History", leadingIcon = Icons.Default.History, onClick = onOpenHistoryClick)
                }
            }

            if (trip.travelMode == TravelMode.PRIVATE) {
                Spacer(modifier = Modifier.height(10.dp))
                DestinySecondaryButton(
                    text = "Route Checkpoints",
                    leadingIcon = Icons.Default.Route,
                    onClick = onOpenCheckpointsClick
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = { showFinishConfirm = true },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Icon(Icons.Default.Flag, contentDescription = "Finish Trip", tint = MaterialTheme.colorScheme.onPrimary)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Finish Trip", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Block 4: Mascot Trip Companion Note
            DestinyCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FinzoMascot(size = 50.dp, mood = FinzoMood.SUNNY)
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "FINZO's Travel Tip",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Sunny conditions expected in ${trip.destination}! Remember to pack sunscreen and record shared tolls in the wallet.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }

    if (showFinishConfirm) {
        AlertDialog(
            onDismissRequest = { showFinishConfirm = false },
            title = { Text("Have you completed your journey?") },
            text = {
                Text("Finishing this trip will finalize the expense ledger, stop active journey tracking, preserve all bills, checkpoints, and participants, and move the trip to Travel History.")
            },
            confirmButton = {
                TextButton(onClick = {
                    showFinishConfirm = false
                    onFinishTripConfirmed()
                }) {
                    Text("Yes, Finish Trip", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showFinishConfirm = false }) {
                    Text("Not Yet")
                }
            }
        )
    }
}

@Composable
private fun StatPill(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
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
