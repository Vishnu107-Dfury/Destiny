package com.viznu.destiny.feature.trips

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Train
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.viznu.destiny.data.ai.AiBudgetCalculator
import com.viznu.destiny.data.ai.BudgetTier
import com.viznu.destiny.data.ai.EstimatedTripBudget
import com.viznu.destiny.data.ai.TransportMode
import com.viznu.destiny.domain.model.IndiaDestinationsCatalog
import com.viznu.destiny.domain.model.Trip
import com.viznu.destiny.domain.model.TripCategory
import com.viznu.destiny.ui.components.DestinyCard
import com.viznu.destiny.ui.components.DestinyPrimaryButton
import com.viznu.destiny.ui.components.FinzoMascot
import com.viznu.destiny.ui.components.FinzoMood
import java.time.LocalDate

@Composable
fun CreateTripScreen(
    initialDestination: String = "",
    onTripCreated: (Trip) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var currentStep by remember { mutableIntStateOf(1) }
    val totalSteps = 4

    var tripName by remember(initialDestination) {
        mutableStateOf(if (initialDestination.isNotBlank()) "$initialDestination Expedition" else "")
    }
    var origin by remember { mutableStateOf("Chennai") }
    var destination by remember(initialDestination) { mutableStateOf(initialDestination) }
    var selectedCategory by remember { mutableStateOf(TripCategory.ROAD_TRIP) }
    var selectedTransport by remember { mutableStateOf(TransportMode.BUS) }
    var durationDays by remember { mutableIntStateOf(3) }
    var travellers by remember { mutableIntStateOf(2) }
    var selectedBudgetTier by remember { mutableStateOf(BudgetTier.BUDGET) }
    var budgetAmount by remember { mutableStateOf("15000") }
    var estimate by remember { mutableStateOf<EstimatedTripBudget?>(null) }
    var isEstimating by remember { mutableStateOf(false) }

    LaunchedEffect(currentStep, destination, origin, selectedTransport, durationDays, travellers) {
        if (currentStep == 3 && destination.isNotBlank()) {
            isEstimating = true
            val calc = AiBudgetCalculator.estimate(
                context = context,
                origin = origin.ifBlank { "Chennai" },
                destination = destination,
                transport = selectedTransport,
                durationDays = durationDays,
                travellers = travellers
            )
            estimate = calc
            budgetAmount = (calc.minPerPerson * travellers * selectedBudgetTier.multiplier).toInt().toString()
            isEstimating = false
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { if (currentStep > 1) currentStep-- else onBackClick() }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Text(
                        text = "Plan Your Trip",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "Step $currentStep of $totalSteps",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(end = 12.dp)
                    )
                }

                LinearProgressIndicator(
                    progress = { currentStep.toFloat() / totalSteps.toFloat() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (currentStep) {
                    1 -> StepBasics(
                        tripName = tripName,
                        onNameChange = { tripName = it },
                        origin = origin,
                        onOriginChange = { origin = it },
                        destination = destination,
                        onDestinationChange = {
                            destination = it
                            if (tripName.isBlank() && it.isNotBlank()) {
                                tripName = "$it Expedition"
                            }
                        }
                    )
                    2 -> StepTransportAndDuration(
                        selectedTransport = selectedTransport,
                        onTransportSelect = { selectedTransport = it },
                        durationDays = durationDays,
                        onDurationChange = { durationDays = it },
                        travellers = travellers,
                        onTravellersChange = { travellers = it },
                        selectedCategory = selectedCategory,
                        onCategorySelect = { selectedCategory = it }
                    )
                    3 -> StepBudgetCalculator(
                        budget = budgetAmount,
                        onBudgetChange = { budgetAmount = it },
                        selectedTier = selectedBudgetTier,
                        onTierSelect = { tier ->
                            selectedBudgetTier = tier
                            estimate?.let {
                                budgetAmount = (it.minPerPerson * travellers * tier.multiplier).toInt().toString()
                            }
                        },
                        travellers = travellers,
                        estimate = estimate,
                        isEstimating = isEstimating
                    )
                    4 -> StepReview(
                        name = tripName.ifBlank { "$destination Trip" },
                        origin = origin,
                        destination = destination,
                        transport = selectedTransport,
                        days = durationDays,
                        travellers = travellers,
                        budget = budgetAmount
                    )
                }
            }

            DestinyPrimaryButton(
                text = if (currentStep == totalSteps) "Launch Trip & Personalize" else "Continue",
                enabled = when (currentStep) {
                    1 -> destination.isNotBlank()
                    else -> true
                },
                onClick = {
                    if (currentStep < totalSteps) {
                        currentStep++
                    } else {
                        val finalName = tripName.ifBlank { "$destination Trip" }
                        val newTrip = Trip(
                            id = "trip_${System.currentTimeMillis()}",
                            name = finalName,
                            destination = destination.trim(),
                            origin = origin.ifBlank { "Chennai" },
                            startDate = LocalDate.now().plusDays(1),
                            endDate = LocalDate.now().plusDays(durationDays.toLong()),
                            budget = budgetAmount.toDoubleOrNull() ?: 15000.0,
                            category = selectedCategory,
                            inviteCode = "DEST${(1000..9999).random()}",
                            ownerId = "user_current",
                            memberCount = travellers
                        )
                        onTripCreated(newTrip)
                    }
                }
            )
        }
    }
}

@Composable
private fun StepBasics(
    tripName: String,
    onNameChange: (String) -> Unit,
    origin: String,
    onOriginChange: (String) -> Unit,
    destination: String,
    onDestinationChange: (String) -> Unit
) {
    val suggestions = remember(destination) {
        IndiaDestinationsCatalog.searchDestinations(destination, limit = 6)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Where are you travelling?",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "Search any city, hill station, beach, or state across India.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        OutlinedTextField(
            value = destination,
            onValueChange = onDestinationChange,
            label = { Text("Destination (e.g. Ooty, Jaipur, Munnar)") },
            leadingIcon = { Icon(Icons.Default.Place, contentDescription = null) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            suggestions.forEach { dest ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color(0xFF18181F))
                        .border(1.dp, Color(0xFF27272A), RoundedCornerShape(999.dp))
                        .clickable { onDestinationChange(dest.name) }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "${dest.name}, ${dest.state}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFC4B5FD)
                    )
                }
            }
        }

        OutlinedTextField(
            value = origin,
            onValueChange = onOriginChange,
            label = { Text("Starting Location (e.g. Chennai)") },
            leadingIcon = { Icon(Icons.Default.FlightTakeoff, contentDescription = null) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )

        OutlinedTextField(
            value = tripName,
            onValueChange = onNameChange,
            label = { Text("Trip Name (Optional)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )
    }
}

@Composable
private fun StepTransportAndDuration(
    selectedTransport: TransportMode,
    onTransportSelect: (TransportMode) -> Unit,
    durationDays: Int,
    onDurationChange: (Int) -> Unit,
    travellers: Int,
    onTravellersChange: (Int) -> Unit,
    selectedCategory: TripCategory,
    onCategorySelect: (TripCategory) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "How would you like to travel?",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground
        )

        val transportIcons = mapOf(
            TransportMode.CAR to Icons.Default.DirectionsCar,
            TransportMode.BIKE to Icons.Default.TwoWheeler,
            TransportMode.BUS to Icons.Default.DirectionsBus,
            TransportMode.TRAIN to Icons.Default.Train,
            TransportMode.FLIGHT to Icons.Default.Flight,
            TransportMode.OTHER to Icons.Default.MoreHoriz
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(155.dp)
        ) {
            items(TransportMode.entries) { mode ->
                val isSelected = mode == selectedTransport
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) Color(0xFFA78BFA).copy(alpha = 0.2f) else Color(0xFF121217),
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .border(
                            1.5.dp,
                            if (isSelected) Color(0xFFA78BFA) else Color(0xFF27272A),
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { onTransportSelect(mode) }
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = transportIcons[mode] ?: Icons.Default.DirectionsBus,
                            contentDescription = mode.label,
                            tint = if (isSelected) Color(0xFFEDE9FE) else Color(0xFFA1A1AA),
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = mode.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) Color(0xFFEDE9FE) else Color(0xFFA1A1AA)
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CounterCard(
                label = "Duration (Days)",
                value = durationDays,
                onDec = { if (durationDays > 1) onDurationChange(durationDays - 1) },
                onInc = { if (durationDays < 30) onDurationChange(durationDays + 1) },
                modifier = Modifier.weight(1f)
            )
            CounterCard(
                label = "Travellers",
                value = travellers,
                onDec = { if (travellers > 1) onTravellersChange(travellers - 1) },
                onInc = { if (travellers < 20) onTravellersChange(travellers + 1) },
                modifier = Modifier.weight(1f)
            )
        }

        Text(
            text = "Trip Category",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TripCategory.entries.forEach { cat ->
                val isSelected = cat == selectedCategory
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (isSelected) Color(0xFFA78BFA).copy(alpha = 0.22f) else Color(0xFF121217))
                        .border(1.dp, if (isSelected) Color(0xFFA78BFA) else Color(0xFF27272A), RoundedCornerShape(999.dp))
                        .clickable { onCategorySelect(cat) }
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = cat.displayName,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) Color(0xFFEDE9FE) else Color(0xFFA1A1AA)
                    )
                }
            }
        }
    }
}

@Composable
private fun CounterCard(
    label: String,
    value: Int,
    onDec: () -> Unit,
    onInc: () -> Unit,
    modifier: Modifier = Modifier
) {
    DestinyCard(modifier = modifier, backgroundColor = Color(0xFF121217), borderColor = Color(0xFF27272A)) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = Color(0xFFA1A1AA))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "−",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color(0xFFA78BFA),
                    modifier = Modifier.clickable { onDec() }.padding(horizontal = 6.dp)
                )
                Text(
                    text = "$value",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color(0xFFFAFAFA)
                )
                Text(
                    text = "+",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color(0xFFA78BFA),
                    modifier = Modifier.clickable { onInc() }.padding(horizontal = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun StepBudgetCalculator(
    budget: String,
    onBudgetChange: (String) -> Unit,
    selectedTier: BudgetTier,
    onTierSelect: (BudgetTier) -> Unit,
    travellers: Int,
    estimate: EstimatedTripBudget?,
    isEstimating: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "What is your estimated budget?",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground
        )

        if (isEstimating) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color(0xFFA78BFA), strokeWidth = 2.dp)
                Text("Calculating AI minimum cost breakdown...", style = MaterialTheme.typography.bodySmall, color = Color(0xFFC4B5FD))
            }
        }

        if (estimate != null) {
            DestinyCard(backgroundColor = Color(0xFF161224), borderColor = Color(0xFFA78BFA).copy(alpha = 0.4f)) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "ESTIMATED MINIMUM BUDGET PER PERSON",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = Color(0xFFC4B5FD)
                    )
                    Text(
                        text = "₹${estimate.minPerPerson} / person  (Group: ₹${estimate.totalGroupMin})",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF34D399)
                    )
                    Text(
                        text = "Comfortable: ₹${estimate.comfortablePerPerson}/person • Premium: ₹${estimate.premiumPerPerson}/person",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFFAFAFA)
                    )
                    Text(
                        text = "Breakdown/person: Transport ₹${estimate.breakdown.transportation} • Stay ₹${estimate.breakdown.accommodation} • Food ₹${estimate.breakdown.food} • Local ₹${estimate.breakdown.localTransport} • Entry ₹${estimate.breakdown.attractionFees} • Other ₹${estimate.breakdown.other}",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = Color(0xFFA1A1AA)
                    )
                    Text(
                        text = "${if (estimate.isAiGenerated) "AI Estimate" else "Formula Estimate"}: ${estimate.assumptions}",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                        color = Color(0xFF71717A)
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BudgetTier.entries.forEach { tier ->
                val isSelected = tier == selectedTier
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (isSelected) Color(0xFFA78BFA).copy(alpha = 0.22f) else Color(0xFF121217))
                        .border(1.dp, if (isSelected) Color(0xFFA78BFA) else Color(0xFF27272A), RoundedCornerShape(999.dp))
                        .clickable { onTierSelect(tier) }
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = tier.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) Color(0xFFEDE9FE) else Color(0xFFA1A1AA)
                    )
                }
            }
        }

        OutlinedTextField(
            value = budget,
            onValueChange = onBudgetChange,
            label = { Text("Total Group Budget for $travellers Traveller(s) (INR ₹)") },
            prefix = { Text("₹ ") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )
    }
}

@Composable
private fun StepReview(
    name: String,
    origin: String,
    destination: String,
    transport: TransportMode,
    days: Int,
    travellers: Int,
    budget: String
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        FinzoMascot(size = 110.dp, mood = FinzoMood.CELEBRATING)
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = "Trip Ready to Launch!",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))
        DestinyCard {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ReviewRow("Trip Name", name)
                ReviewRow("Route", "$origin → $destination")
                ReviewRow("Transport", transport.label)
                ReviewRow("Duration", "$days Day(s) • $travellers Traveller(s)")
                ReviewRow("Total Budget", "₹ $budget")
            }
        }
    }
}

@Composable
private fun ReviewRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onBackground)
    }
}
