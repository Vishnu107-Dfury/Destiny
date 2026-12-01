package com.viznu.destiny.feature.trips

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.viznu.destiny.data.ai.ThreeTierBudgetService
import com.viznu.destiny.data.auth.AuthService
import com.viznu.destiny.data.remote.PlaceGeocodingService
import com.viznu.destiny.domain.model.PrivateTransportType
import com.viznu.destiny.domain.model.ThreeTierBudgetResult
import com.viznu.destiny.domain.model.TravelMode
import com.viznu.destiny.domain.model.Trip
import com.viznu.destiny.domain.model.TripCategory
import com.viznu.destiny.domain.model.TripStatus
import com.viznu.destiny.domain.model.TripStyle
import com.viznu.destiny.domain.model.ValidatedPlace
import com.viznu.destiny.ui.components.DestinyTopAppBar
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.UUID

/**
 * Part 15: Lightweight One-Day / Short-Distance Travel Experience
 */
@Composable
fun OneDayTripPlannerScreen(
    initialStyle: TripStyle = TripStyle.GROUP,
    onBackClick: () -> Unit,
    onSwitchToMultiDay: (String) -> Unit,
    onTripCreated: (Trip) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var currentStep by remember { mutableIntStateOf(1) }
    val totalSteps = 3

    var originQuery by remember { mutableStateOf("") }
    var originPlace by remember { mutableStateOf<ValidatedPlace?>(null) }
    var destQuery by remember { mutableStateOf("") }
    var destPlace by remember { mutableStateOf<ValidatedPlace?>(null) }
    var validationError by remember { mutableStateOf<String?>(null) }
    var isValidating by remember { mutableStateOf(false) }

    var distanceKm by remember { mutableStateOf(0.0) }
    var isTooFarForOneDay by remember { mutableStateOf(false) }

    var tripStyle by remember { mutableStateOf(initialStyle) }
    var selectedTransport by remember { mutableStateOf(PrivateTransportType.OWN_CAR) }
    var departureTime by remember { mutableStateOf("07:00 AM") }
    var returnTime by remember { mutableStateOf("07:30 PM") }
    var budgetResult by remember { mutableStateOf<ThreeTierBudgetResult?>(null) }
    var selectedBudgetTierName by remember { mutableStateOf("Recommended") }
    var selectedBudgetAmount by remember { mutableStateOf(0.0) }

    LaunchedEffect(currentStep) {
        if (currentStep == 3) {
            val o = originPlace ?: return@LaunchedEffect
            val d = destPlace ?: return@LaunchedEffect
            val res = ThreeTierBudgetService.calculateThreeTierBudget(
                context = context,
                origin = o.shortName,
                destination = d.shortName,
                distanceKm = distanceKm,
                travelMode = TravelMode.ONE_DAY,
                transportName = selectedTransport.displayName,
                durationDays = 1,
                travellers = if (tripStyle == TripStyle.GROUP) 2 else 1,
                includeReturn = true
            )
            budgetResult = res
            selectedBudgetAmount = res.recommended.totalCost
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        topBar = {
            DestinyTopAppBar(
                title = "One-Day Outing Planner",
                onBackClick = { if (currentStep > 1) currentStep-- else onBackClick() }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            StepProgressHeader(
                currentStep = currentStep,
                totalSteps = totalSteps,
                stepTitle = when (currentStep) {
                    1 -> "Nearby Destination"
                    2 -> "Outing Style & Timing"
                    else -> "One-Day Budget & Review"
                }
            )

            when (currentStep) {
                1 -> {
                    Text(
                        text = "Pick a Nearby Place for Today",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    ValidatedPlaceInputField(
                        label = "Starting Location",
                        query = originQuery,
                        onQueryChange = { originQuery = it; originPlace = null; validationError = null },
                        selectedPlace = originPlace,
                        onPlaceSelected = { originPlace = it; originQuery = it.shortName; validationError = null }
                    )
                    ValidatedPlaceInputField(
                        label = "Nearby Destination (Park, Beach, Town)",
                        query = destQuery,
                        onQueryChange = { destQuery = it; destPlace = null; validationError = null; isTooFarForOneDay = false },
                        selectedPlace = destPlace,
                        onPlaceSelected = { destPlace = it; destQuery = it.destinationLabel(); validationError = null; isTooFarForOneDay = false }
                    )

                    if (isTooFarForOneDay) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFF451A03),
                            border = BorderStroke(1.dp, Color(0xFFF59E0B)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFFFBBF24))
                                    Text("Too Far for a One-Day Return (~${distanceKm.toInt()} km each way)", fontWeight = FontWeight.Bold, color = Color(0xFFFDE68A))
                                }
                                Text(
                                    "Round-trip travel exceeds comfortable same-day limits. We recommend switching to a multi-day Private or Public trip.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFFEF3C7)
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(onClick = { onSwitchToMultiDay(destPlace?.shortName ?: destQuery) }) {
                                        Text("Plan Longer Trip", color = Color(0xFFFDE68A))
                                    }
                                    Button(onClick = { currentStep = 2 }) {
                                        Text("Continue Anyway")
                                    }
                                }
                            }
                        }
                    }

                    if (validationError != null) {
                        Text(validationError!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }

                    Button(
                        onClick = {
                            scope.launch {
                                isValidating = true
                                val o = originPlace ?: PlaceGeocodingService.validatePlace(originQuery)
                                val d = destPlace ?: PlaceGeocodingService.validatePlace(destQuery)
                                isValidating = false
                                if (o == null || d == null) {
                                    validationError = "Please enter a valid destination. Check the spelling or select a suggested location."
                                } else {
                                    originPlace = o
                                    destPlace = d
                                    originQuery = o.shortName
                                    destQuery = d.destinationLabel()
                                    distanceKm = PlaceGeocodingService.calculateDistanceKm(o, d)
                                    if (distanceKm > 220.0) {
                                        isTooFarForOneDay = true
                                    } else {
                                        isTooFarForOneDay = false
                                        currentStep = 2
                                    }
                                }
                            }
                        },
                        enabled = !isValidating,
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        if (isValidating) CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = Color.White)
                        else Text("Check Distance & Continue", fontWeight = FontWeight.Bold)
                    }
                }

                2 -> {
                    Text(
                        text = "One-Day Outing Details",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TripStyle.entries.forEach { style ->
                            val selected = tripStyle == style
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.weight(1f).clickable { tripStyle = style }
                            ) {
                                Text(style.displayName, modifier = Modifier.padding(12.dp), color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(PrivateTransportType.OWN_CAR, PrivateTransportType.BIKE, PrivateTransportType.PRIVATE_CAB).forEach { t ->
                            val selected = selectedTransport == t
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.weight(1f).clickable { selectedTransport = t }
                            ) {
                                Text(t.displayName, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(10.dp), color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = departureTime,
                            onValueChange = { departureTime = it },
                            label = { Text("Departure Time") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        OutlinedTextField(
                            value = returnTime,
                            onValueChange = { returnTime = it },
                            label = { Text("Est. Return Time") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    Button(
                        onClick = { currentStep = 3 },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("View One-Day Budget", fontWeight = FontWeight.Bold)
                    }
                }

                else -> {
                    val estDriveHours = (distanceKm / 45.0).coerceAtLeast(0.5)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Same-Day Schedule", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text("Travel Duration: ~${String.format("%.1f", estDriveHours)} hrs each way (${distanceKm.toInt()} km)", color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.bodySmall)
                            Text("Depart: $departureTime • Return: $returnTime", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                        }
                    }

                    budgetResult?.let { res ->
                        ThreeTierBudgetSection(
                            budgetResult = res,
                            selectedTierName = selectedBudgetTierName,
                            onSelectTier = {
                                selectedBudgetTierName = it.tierName
                                selectedBudgetAmount = it.totalCost
                            },
                            customAccom = "",
                            onCustomAccomChange = {},
                            customFood = "",
                            onCustomFoodChange = {}
                        )
                    }

                    Button(
                        onClick = {
                            val today = LocalDate.now()
                            val uid = AuthService.currentUser?.uid ?: "local_user"
                            val trip = Trip(
                                id = "trip_${UUID.randomUUID().toString().take(8)}",
                                name = "${destPlace?.shortName ?: destQuery} Day Outing",
                                destination = destPlace?.destinationLabel() ?: destQuery,
                                origin = originPlace?.shortName ?: originQuery,
                                startDate = today,
                                endDate = today,
                                budget = selectedBudgetAmount,
                                category = TripCategory.FRIENDS,
                                inviteCode = if (tripStyle == TripStyle.GROUP) "DST-${UUID.randomUUID().toString().take(6).uppercase()}" else "",
                                ownerId = uid,
                                status = TripStatus.ACTIVE,
                                memberCount = 1,
                                travelMode = TravelMode.ONE_DAY,
                                transportTypeName = selectedTransport.displayName,
                                tripStyle = tripStyle,
                                hasReturnJourney = true,
                                returnDate = today,
                                returnTime = returnTime,
                                distanceKm = distanceKm
                            )
                            onTripCreated(trip)
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text("Start One-Day Outing", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
