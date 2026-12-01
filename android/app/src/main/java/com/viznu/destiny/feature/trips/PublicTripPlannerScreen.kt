package com.viznu.destiny.feature.trips

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Train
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.viznu.destiny.data.ai.ThreeTierBudgetService
import com.viznu.destiny.data.auth.AuthService
import com.viznu.destiny.data.remote.PlaceGeocodingService
import com.viznu.destiny.data.remote.PublicTravelAdvisorService
import com.viznu.destiny.domain.model.GuidePreference
import com.viznu.destiny.domain.model.PublicServiceRecommendation
import com.viznu.destiny.domain.model.PublicTransportType
import com.viznu.destiny.domain.model.ThreeTierBudgetResult
import com.viznu.destiny.domain.model.TravelMode
import com.viznu.destiny.domain.model.Trip
import com.viznu.destiny.domain.model.TripCategory
import com.viznu.destiny.domain.model.TripStatus
import com.viznu.destiny.domain.model.TripStyle
import com.viznu.destiny.domain.model.ValidatedPlace
import com.viznu.destiny.domain.validation.InputValidator
import com.viznu.destiny.ui.components.DestinyTopAppBar
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.UUID

/**
 * Parts 7 & 8: Public Travel Planning Workflow (Train, Bus, Flight + Independent/Guided/Package)
 * Strictly excludes private vehicle options and private checkpoint editing.
 */
@Composable
fun PublicTripPlannerScreen(
    initialDestination: String = "",
    onBackClick: () -> Unit,
    onTripCreated: (Trip) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var currentStep by remember { mutableIntStateOf(1) }
    val totalSteps = 4

    var originQuery by remember { mutableStateOf("") }
    var originPlace by remember { mutableStateOf<ValidatedPlace?>(null) }
    var destQuery by remember { mutableStateOf(initialDestination) }
    var destPlace by remember { mutableStateOf<ValidatedPlace?>(null) }
    var validationError by remember { mutableStateOf<String?>(null) }
    var isValidating by remember { mutableStateOf(false) }

    var distanceKm by remember { mutableStateOf(200.0) }
    var availableModes by remember { mutableStateOf(listOf(PublicTransportType.TRAIN, PublicTransportType.BUS)) }
    var selectedTransport by remember { mutableStateOf(PublicTransportType.TRAIN) }
    var guidePreference by remember { mutableStateOf(GuidePreference.INDEPENDENT) }
    var tripStyle by remember { mutableStateOf(TripStyle.SOLO) }
    var recommendations by remember { mutableStateOf<List<PublicServiceRecommendation>>(emptyList()) }

    var durationDaysText by remember { mutableStateOf("3") }
    var customAccomText by remember { mutableStateOf("") }
    var customFoodText by remember { mutableStateOf("") }
    var wantsReturn by remember { mutableStateOf(true) }
    var returnTime by remember { mutableStateOf("08:00 PM") }
    var budgetResult by remember { mutableStateOf<ThreeTierBudgetResult?>(null) }
    var selectedBudgetTierName by remember { mutableStateOf("Recommended") }
    var selectedBudgetAmount by remember { mutableStateOf(0.0) }

    fun refreshServices() {
        val o = originPlace?.shortName ?: originQuery
        val d = destPlace?.shortName ?: destQuery
        recommendations = PublicTravelAdvisorService.getRecommendations(
            origin = o,
            destination = d,
            transportType = selectedTransport,
            distanceKm = distanceKm,
            guidePreference = guidePreference
        )
    }

    LaunchedEffect(currentStep, selectedTransport, guidePreference) {
        if (currentStep == 2 || currentStep == 3) refreshServices()
    }

    LaunchedEffect(currentStep) {
        if (currentStep == 4) {
            val o = originPlace ?: return@LaunchedEffect
            val d = destPlace ?: return@LaunchedEffect
            val days = durationDaysText.toIntOrNull()?.coerceIn(1, 60) ?: 3
            val res = ThreeTierBudgetService.calculateThreeTierBudget(
                context = context,
                origin = o.shortName,
                destination = d.shortName,
                distanceKm = distanceKm,
                travelMode = TravelMode.PUBLIC,
                transportName = selectedTransport.displayName,
                durationDays = days,
                travellers = if (tripStyle == TripStyle.GROUP) 2 else 1,
                includeReturn = wantsReturn,
                customAccommodationPerNight = customAccomText.toDoubleOrNull(),
                customFoodPerDay = customFoodText.toDoubleOrNull()
            )
            budgetResult = res
            selectedBudgetAmount = res.recommended.totalCost
        }
    }

    val stepTitle = when (currentStep) {
        1 -> "Destination Validation"
        2 -> "Public Transport & Guide"
        3 -> "Available Services & Booking"
        else -> "AI Budget & Start"
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        topBar = {
            DestinyTopAppBar(
                title = "Public Travel Planner",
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
            StepProgressHeader(currentStep = currentStep, totalSteps = totalSteps, stepTitle = stepTitle)

            when (currentStep) {
                1 -> {
                    Text(
                        text = "Where Would You Like to Go?",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    ValidatedPlaceInputField(
                        label = "Starting City / Station",
                        query = originQuery,
                        onQueryChange = { originQuery = it; originPlace = null; validationError = null },
                        selectedPlace = originPlace,
                        onPlaceSelected = { originPlace = it; originQuery = it.shortName; validationError = null }
                    )
                    ValidatedPlaceInputField(
                        label = "Destination City / Hub",
                        query = destQuery,
                        onQueryChange = { destQuery = it; destPlace = null; validationError = null },
                        selectedPlace = destPlace,
                        onPlaceSelected = { destPlace = it; destQuery = it.destinationLabel(); validationError = null }
                    )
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
                                    availableModes = PublicTravelAdvisorService.availablePublicModes(distanceKm)
                                    if (selectedTransport !in availableModes) selectedTransport = availableModes.first()
                                    currentStep = 2
                                }
                            }
                        },
                        enabled = !isValidating,
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        if (isValidating) CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = Color.White)
                        else Text("Continue", fontWeight = FontWeight.Bold)
                    }
                }

                2 -> {
                    Text(
                        text = "How Would You Like to Reach Your Destination?",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Route distance ~${distanceKm.toInt()} km. Showing relevant public transport modes.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    availableModes.forEach { mode ->
                        val selected = selectedTransport == mode
                        val icon = when (mode) {
                            PublicTransportType.TRAIN -> Icons.Default.Train
                            PublicTransportType.BUS -> Icons.Default.DirectionsBus
                            PublicTransportType.FLIGHT -> Icons.Default.Flight
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth().clickable { selectedTransport = mode }
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(icon, contentDescription = null, tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                                Column {
                                    Text(mode.displayName, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onBackground)
                                    Text(
                                        when (mode) {
                                            PublicTransportType.TRAIN -> "IRCTC rail corridor, stations, scheduled halts & eCatering"
                                            PublicTransportType.BUS -> "Official State RTC (TNSTC/KSRTC) & redBus options"
                                            PublicTransportType.FLIGHT -> "Airport connectivity check & airline booking links"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = "Would you prefer to explore independently or travel with a guide?",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GuidePreference.entries.forEach { pref ->
                            val selected = guidePreference == pref
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.weight(1f).clickable { guidePreference = pref }
                            ) {
                                Text(
                                    text = pref.displayName,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp)
                                )
                            }
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TripStyle.entries.forEach { style ->
                            val selected = tripStyle == style
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.weight(1f).clickable { tripStyle = style }
                            ) {
                                Text(
                                    text = style.displayName,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }

                    Button(
                        onClick = { currentStep = 3 },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("View Available Services", fontWeight = FontWeight.Bold)
                    }
                }

                3 -> {
                    Text(
                        text = "${selectedTransport.displayName} Experience & Booking",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Recommendations are scheduled estimates; live seat availability is verified on the external provider.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    recommendations.forEach { rec ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(rec.serviceType.uppercase(), style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
                                    Text(rec.estimatedFare, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
                                }
                                Text(rec.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onBackground)
                                Text(rec.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                                Text("${rec.routeSummary} • ${rec.scheduleOrDuration}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                OutlinedButton(
                                    onClick = {
                                        runCatching {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(rec.bookingUrl)))
                                        }
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.size(6.dp))
                                    Text("Open ${rec.providerName} (External)")
                                }
                            }
                        }
                    }

                    Button(
                        onClick = { currentStep = 4 },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Continue to AI Budget", fontWeight = FontWeight.Bold)
                    }
                }

                else -> {
                    OutlinedTextField(
                        value = durationDaysText,
                        onValueChange = { durationDaysText = InputValidator.sanitizeIntegerInput(it) },
                        label = { Text("Trip Duration (Days)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    )
                    ReturnJourneyPromptSection(
                        wantsReturn = wantsReturn,
                        onWantsReturnChange = { wantsReturn = it },
                        returnTime = returnTime,
                        onReturnTimeChange = { returnTime = it }
                    )
                    budgetResult?.let { res ->
                        ThreeTierBudgetSection(
                            budgetResult = res,
                            selectedTierName = selectedBudgetTierName,
                            onSelectTier = {
                                selectedBudgetTierName = it.tierName
                                selectedBudgetAmount = it.totalCost
                            },
                            customAccom = customAccomText,
                            onCustomAccomChange = { customAccomText = it },
                            customFood = customFoodText,
                            onCustomFoodChange = { customFoodText = it }
                        )
                    }
                    Button(
                        onClick = {
                            val days = durationDaysText.toLongOrNull()?.coerceAtLeast(1L) ?: 3L
                            val startDate = LocalDate.now()
                            val endDate = startDate.plusDays(days)
                            val uid = AuthService.currentUser?.uid ?: "local_user"
                            val trip = Trip(
                                id = "trip_${UUID.randomUUID().toString().take(8)}",
                                name = "${destPlace?.shortName ?: destQuery} by ${selectedTransport.displayName}",
                                destination = destPlace?.destinationLabel() ?: destQuery,
                                origin = originPlace?.shortName ?: originQuery,
                                startDate = startDate,
                                endDate = endDate,
                                budget = selectedBudgetAmount,
                                category = TripCategory.VACATION,
                                inviteCode = if (tripStyle == TripStyle.GROUP) "DST-${UUID.randomUUID().toString().take(6).uppercase()}" else "",
                                ownerId = uid,
                                status = TripStatus.ACTIVE,
                                memberCount = 1,
                                travelMode = TravelMode.PUBLIC,
                                transportTypeName = selectedTransport.displayName,
                                tripStyle = tripStyle,
                                guidePreference = guidePreference,
                                hasReturnJourney = wantsReturn,
                                returnDate = if (wantsReturn) endDate else null,
                                returnTime = if (wantsReturn) returnTime else "",
                                distanceKm = distanceKm
                            )
                            onTripCreated(trip)
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text("Confirm Public Trip", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
