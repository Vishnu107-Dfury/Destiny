package com.viznu.destiny.feature.trips

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.LocalTaxi
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.viznu.destiny.data.ai.ThreeTierBudgetService
import com.viznu.destiny.data.auth.AuthService
import com.viznu.destiny.data.remote.PlaceGeocodingService
import com.viznu.destiny.domain.model.PrivateTransportType
import com.viznu.destiny.domain.model.RouteCheckpoint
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
 * Parts 2, 3, 4, 5, 6, 12: Private Travel Step-by-Step Planning Workflow
 */
@Composable
fun PrivateTripPlannerScreen(
    initialDestination: String = "",
    onBackClick: () -> Unit,
    onTripCreated: (Trip, List<RouteCheckpoint>) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var currentStep by remember { mutableIntStateOf(1) }
    val totalSteps = 6

    // Step 1: Locations
    var originQuery by remember { mutableStateOf("") }
    var originPlace by remember { mutableStateOf<ValidatedPlace?>(null) }
    var destQuery by remember { mutableStateOf(initialDestination) }
    var destPlace by remember { mutableStateOf<ValidatedPlace?>(null) }
    var validationError by remember { mutableStateOf<String?>(null) }
    var isValidating by remember { mutableStateOf(false) }

    // Step 2: Private Transport Only
    var selectedTransport by remember { mutableStateOf(PrivateTransportType.OWN_CAR) }

    // Step 3: Solo / Group
    var tripStyle by remember { mutableStateOf(TripStyle.SOLO) }
    var joinApprovalRequired by remember { mutableStateOf(false) }

    // Step 4: Budget & Duration & Return Journey
    var durationDaysText by remember { mutableStateOf("3") }
    var customAccomText by remember { mutableStateOf("") }
    var customFoodText by remember { mutableStateOf("") }
    var wantsReturn by remember { mutableStateOf(true) }
    var returnTime by remember { mutableStateOf("05:00 PM") }
    var budgetResult by remember { mutableStateOf<ThreeTierBudgetResult?>(null) }
    var selectedBudgetTierName by remember { mutableStateOf("Recommended") }
    var selectedBudgetAmount by remember { mutableStateOf(0.0) }

    // Step 5: Editable Checkpoints (Private Travel Only)
    val checkpoints = remember { mutableStateListOf<RouteCheckpoint>() }
    var newCheckpointName by remember { mutableStateOf("") }
    var newCheckpointNote by remember { mutableStateOf("") }
    var checkpointInputError by remember { mutableStateOf<String?>(null) }
    var isLoadingCheckpoints by remember { mutableStateOf(false) }

    val tripId = remember { "trip_${UUID.randomUUID().toString().take(8)}" }

    suspend fun refreshBudget() {
        val o = originPlace ?: return
        val d = destPlace ?: return
        val dist = PlaceGeocodingService.calculateDistanceKm(o, d)
        val days = durationDaysText.toIntOrNull()?.coerceIn(1, 60) ?: 3
        val result = ThreeTierBudgetService.calculateThreeTierBudget(
            context = context,
            origin = o.shortName,
            destination = d.shortName,
            distanceKm = dist,
            travelMode = TravelMode.PRIVATE,
            transportName = selectedTransport.displayName,
            durationDays = days,
            travellers = if (tripStyle == TripStyle.GROUP) 2 else 1,
            includeReturn = wantsReturn,
            customAccommodationPerNight = customAccomText.toDoubleOrNull(),
            customFoodPerDay = customFoodText.toDoubleOrNull()
        )
        budgetResult = result
        selectedBudgetAmount = when (selectedBudgetTierName) {
            "Minimum" -> result.minimum.totalCost
            "Premium" -> result.premium.totalCost
            else -> result.recommended.totalCost
        }
    }

    LaunchedEffect(currentStep) {
        if (currentStep == 4) {
            refreshBudget()
        } else if (currentStep == 5 && checkpoints.isEmpty()) {
            val o = originPlace
            val d = destPlace
            if (o != null && d != null) {
                isLoadingCheckpoints = true
                val fetched = PlaceGeocodingService.fetchRouteCheckpoints(o, d, tripId)
                checkpoints.clear()
                checkpoints.addAll(fetched)
                isLoadingCheckpoints = false
            }
        }
    }

    val stepTitle = when (currentStep) {
        1 -> "Destination Validation"
        2 -> "Private Transport"
        3 -> "Solo or Group"
        4 -> "AI Trip Budget"
        5 -> "Route Checkpoints"
        else -> "Review & Start"
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        topBar = {
            DestinyTopAppBar(
                title = "Private Travel Planner",
                onBackClick = {
                    if (currentStep > 1) currentStep-- else onBackClick()
                }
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
                        text = "Where Are You Going?",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    ValidatedPlaceInputField(
                        label = "Starting Location (e.g. Chennai)",
                        query = originQuery,
                        onQueryChange = {
                            originQuery = it
                            originPlace = null
                            validationError = null
                        },
                        selectedPlace = originPlace,
                        onPlaceSelected = {
                            originPlace = it
                            originQuery = it.shortName
                            validationError = null
                        }
                    )
                    ValidatedPlaceInputField(
                        label = "Destination (e.g. Ooty, Munnar, Jaipur)",
                        query = destQuery,
                        onQueryChange = {
                            destQuery = it
                            destPlace = null
                            validationError = null
                        },
                        selectedPlace = destPlace,
                        onPlaceSelected = {
                            destPlace = it
                            destQuery = it.destinationLabel()
                            validationError = null
                        }
                    )
                    if (validationError != null) {
                        Text(
                            text = validationError!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    Button(
                        onClick = {
                            scope.launch {
                                isValidating = true
                                validationError = null
                                val validatedOrigin = originPlace ?: PlaceGeocodingService.validatePlace(originQuery)
                                val validatedDest = destPlace ?: PlaceGeocodingService.validatePlace(destQuery)
                                isValidating = false

                                if (validatedOrigin == null || validatedDest == null) {
                                    validationError = "Please enter a valid destination. Check the spelling or select a suggested location."
                                } else {
                                    originPlace = validatedOrigin
                                    destPlace = validatedDest
                                    originQuery = validatedOrigin.shortName
                                    destQuery = validatedDest.destinationLabel()
                                    currentStep = 2
                                }
                            }
                        },
                        enabled = !isValidating,
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        if (isValidating) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = Color.White)
                        } else {
                            Text("Continue", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                2 -> {
                    Text(
                        text = "How Are You Travelling?",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Private transport options only (no trains, public buses, or flights).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    PrivateTransportType.entries.forEach { option ->
                        val selected = selectedTransport == option
                        val icon = when (option) {
                            PrivateTransportType.BIKE, PrivateTransportType.RENTAL_BIKE -> Icons.Default.DirectionsBike
                            PrivateTransportType.PRIVATE_CAB -> Icons.Default.LocalTaxi
                            else -> Icons.Default.DirectionsCar
                        }
                        val costPreview = when (option) {
                            PrivateTransportType.OWN_CAR -> "Fuel, Toll charges, Parking, Food, Stay"
                            PrivateTransportType.BIKE -> "Fuel, Applicable Tolls, Parking, Food, Stay"
                            PrivateTransportType.RENTAL_CAR, PrivateTransportType.RENTAL_BIKE -> "Rental charges, Fuel, Deposit, Tolls, Food, Stay"
                            PrivateTransportType.PRIVATE_CAB -> "Estimated Cab Fare, Additional charges, Food, Stay"
                            PrivateTransportType.OTHER_PRIVATE -> "Fuel / Vehicle charges, Tolls, Food, Stay"
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth().clickable { selectedTransport = option }
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(icon, contentDescription = null, tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                                Column {
                                    Text(option.displayName, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onBackground)
                                    Text("Estimates: $costPreview", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                    Button(
                        onClick = { currentStep = 3 },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Continue", fontWeight = FontWeight.Bold)
                    }
                }

                3 -> {
                    Text(
                        text = "Who Is Joining Your Adventure?",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    listOf(
                        Triple(TripStyle.SOLO, "Solo Travel", "Personal trip, personal expense tracking, editable checkpoints. No group invite."),
                        Triple(TripStyle.GROUP, "Group Travel", "Generates a unique QR code & shareable link so friends can join on their own (no manual count needed).")
                    ).forEach { (style, title, desc) ->
                        val selected = tripStyle == style
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth().clickable { tripStyle = style }
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    if (style == TripStyle.SOLO) Icons.Default.Person else Icons.Default.Group,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Column {
                                    Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onBackground)
                                    Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }

                    if (tripStyle == TripStyle.GROUP) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Require Admin Approval", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onBackground)
                                    Text("Approve or reject join requests in Group Admin.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Switch(checked = joinApprovalRequired, onCheckedChange = { joinApprovalRequired = it })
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

                4 -> {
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

                    OutlinedButton(
                        onClick = { scope.launch { refreshBudget() } },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Recalculate 3-Tier Budget")
                    }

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
                            val check = InputValidator.validatePositiveInt(durationDaysText, "Trip duration", 1, 90)
                            if (!check.isValid) {
                                validationError = check.errorMessage
                            } else {
                                validationError = null
                                currentStep = 5
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Continue to Route Checkpoints", fontWeight = FontWeight.Bold)
                    }
                }

                5 -> {
                    Text(
                        text = "Editable Route Checkpoints",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Add, rename, reorder, or remove stops along your private road route.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (isLoadingCheckpoints) {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                    }

                    checkpoints.forEachIndexed { idx, cp ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Checkpoint ${idx + 1}: ${cp.name}", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onBackground)
                                    if (cp.notes.isNotBlank()) {
                                        Text(cp.notes, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    if (cp.distanceFromStartKm > 0) {
                                        Text("~${cp.distanceFromStartKm.toInt()} km from start", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                                Row {
                                    IconButton(onClick = {
                                        if (idx > 0) {
                                            val item = checkpoints.removeAt(idx)
                                            checkpoints.add(idx - 1, item)
                                        }
                                    }) { Icon(Icons.Default.ArrowUpward, contentDescription = "Move Up", tint = MaterialTheme.colorScheme.onSurfaceVariant) }
                                    IconButton(onClick = {
                                        if (idx < checkpoints.lastIndex) {
                                            val item = checkpoints.removeAt(idx)
                                            checkpoints.add(idx + 1, item)
                                        }
                                    }) { Icon(Icons.Default.ArrowDownward, contentDescription = "Move Down", tint = MaterialTheme.colorScheme.onSurfaceVariant) }
                                    IconButton(onClick = { checkpoints.removeAt(idx) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Remove", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = newCheckpointName,
                        onValueChange = {
                            newCheckpointName = it
                            checkpointInputError = null
                        },
                        label = { Text("Add Checkpoint Name (e.g. Mahabalipuram)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = newCheckpointNote,
                        onValueChange = { newCheckpointNote = it },
                        label = { Text("Note (optional, e.g. Breakfast stop)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    if (checkpointInputError != null) {
                        Text(checkpointInputError!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }
                    OutlinedButton(
                        onClick = {
                            val check = InputValidator.validateTitleOrDescription(newCheckpointName, "Checkpoint name")
                            if (!check.isValid) {
                                checkpointInputError = check.errorMessage
                            } else {
                                checkpoints.add(
                                    RouteCheckpoint(
                                        id = "cp_${UUID.randomUUID().toString().take(8)}",
                                        tripId = tripId,
                                        name = newCheckpointName.trim(),
                                        order = checkpoints.size,
                                        notes = newCheckpointNote.trim()
                                    )
                                )
                                newCheckpointName = ""
                                newCheckpointNote = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("Add Checkpoint")
                    }

                    Button(
                        onClick = { currentStep = 6 },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Review & Finalize", fontWeight = FontWeight.Bold)
                    }
                }

                else -> {
                    val o = originPlace
                    val d = destPlace
                    val days = durationDaysText.toLongOrNull()?.coerceAtLeast(1L) ?: 3L
                    val startDate = LocalDate.now()
                    val endDate = startDate.plusDays(days)
                    val inviteCode = if (tripStyle == TripStyle.GROUP) "DST-${UUID.randomUUID().toString().take(6).uppercase()}" else ""

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Private Trip Summary", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onBackground)
                            Text("Route: ${o?.shortName ?: originQuery} → ${d?.shortName ?: destQuery}", color = MaterialTheme.colorScheme.onSurface)
                            Text("Transport: ${selectedTransport.displayName}", color = MaterialTheme.colorScheme.onSurface)
                            Text("Style: ${tripStyle.displayName}", color = MaterialTheme.colorScheme.onSurface)
                            Text("Duration: $days days ($startDate to $endDate)", color = MaterialTheme.colorScheme.onSurface)
                            Text("Budget Tier ($selectedBudgetTierName): ₹${selectedBudgetAmount.toInt()}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            Text("Checkpoints: ${checkpoints.size} stops configured", color = MaterialTheme.colorScheme.onSurface)
                            Text("Return Journey: ${if (wantsReturn) "Planned ($returnTime)" else "Not planned yet"}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    Button(
                        onClick = {
                            val dist = if (o != null && d != null) PlaceGeocodingService.calculateDistanceKm(o, d) else 0.0
                            val uid = AuthService.currentUser?.uid ?: "local_user"
                            val trip = Trip(
                                id = tripId,
                                name = "${d?.shortName ?: destQuery} ${selectedTransport.displayName} Trip",
                                destination = d?.destinationLabel() ?: destQuery,
                                origin = o?.shortName ?: originQuery,
                                startDate = startDate,
                                endDate = endDate,
                                budget = selectedBudgetAmount,
                                category = TripCategory.ROAD_TRIP,
                                inviteCode = inviteCode,
                                ownerId = uid,
                                status = TripStatus.ACTIVE,
                                memberCount = 1,
                                travelMode = TravelMode.PRIVATE,
                                transportTypeName = selectedTransport.displayName,
                                tripStyle = tripStyle,
                                hasReturnJourney = wantsReturn,
                                returnDate = if (wantsReturn) endDate else null,
                                returnTime = if (wantsReturn) returnTime else "",
                                joinApprovalRequired = joinApprovalRequired,
                                joinEnabled = true,
                                distanceKm = dist
                            )
                            val orderedCps = checkpoints.mapIndexed { i, cp -> cp.copy(tripId = trip.id, order = i) }
                            onTripCreated(trip, orderedCps)
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text("Start Private Journey", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
