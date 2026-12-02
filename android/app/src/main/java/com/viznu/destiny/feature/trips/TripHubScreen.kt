package com.viznu.destiny.feature.trips

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.window.Dialog
import androidx.compose.runtime.collectAsState
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.viznu.destiny.data.auth.AuthService
import com.viznu.destiny.permissions.DestinyMediaActionRow
import com.viznu.destiny.permissions.DestinyMediaAttachments
import com.viznu.destiny.permissions.PermissionManager
import com.viznu.destiny.permissions.PermissionsViewModel
import com.viznu.destiny.permissions.rememberDestinyPhotoController
import com.viznu.destiny.domain.model.Expense
import com.viznu.destiny.domain.model.JoinStatus
import com.viznu.destiny.domain.model.ParticipantRole
import com.viznu.destiny.domain.model.TravelMode
import com.viznu.destiny.domain.model.Trip
import com.viznu.destiny.domain.model.TripParticipant
import com.viznu.destiny.domain.model.TripStyle
import com.viznu.destiny.domain.model.Wallet
import com.viznu.destiny.ui.theme.DestinyThemeTokens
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
    participants: List<TripParticipant> = emptyList(),
    members: Map<String, String> = emptyMap(),
    expenses: List<Expense> = emptyList(),
    onOpenWalletClick: () -> Unit,
    onOpenTimelineClick: () -> Unit,
    onOpenItineraryClick: () -> Unit,
    onOpenDiscoveryClick: () -> Unit,
    onOpenWeatherClick: () -> Unit,
    onOpenBudgetAdvisorClick: () -> Unit,
    onInviteMembersClick: () -> Unit,
    onOpenCheckpointsClick: () -> Unit = {},
    onOpenHistoryClick: () -> Unit = {},
    onUpdateOwnInvestment: (Double, String) -> Unit = { _, _ -> },
    onAddPerson: (String, Double) -> Unit = { _, _ -> },
    onFinishTripConfirmed: () -> Unit = {},
    onBackClick: () -> Unit,
    permissionsViewModel: PermissionsViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val permUiState by permissionsViewModel.uiState.collectAsState()
    var tripPhotos by remember(trip.id) {
        mutableStateOf(DestinyMediaAttachments.getPhotos(context, "trip_${trip.id}"))
    }
    val tripPhotoController = rememberDestinyPhotoController(storageFolder = "trips") { savedUri ->
        tripPhotos = DestinyMediaAttachments.addPhoto(context, "trip_${trip.id}", savedUri)
    }
    var showFinishConfirm by remember { mutableStateOf(false) }
    var showCrewDialog by remember { mutableStateOf(false) }
    var showEditMyInvest by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Overview", "Wallet", "Plan")

    val currentUid = AuthService.currentUser?.uid ?: "local_user"
    val resolvedCrew = remember(participants, members, trip) {
        val approved = participants.filter { !it.isBlocked && it.joinStatus == JoinStatus.APPROVED }
        if (approved.isNotEmpty()) {
            val missingMembers = members
                .filterKeys { uid -> approved.none { it.userId == uid } }
                .map { (uid, name) ->
                    TripParticipant(
                        participantId = "part_$uid",
                        tripId = trip.id,
                        userId = uid,
                        displayName = name,
                        role = if (uid == trip.ownerId) ParticipantRole.ADMIN else ParticipantRole.MEMBER
                    )
                }
            approved + missingMembers
        } else {
            members.map { (uid, name) ->
                TripParticipant(
                    participantId = "part_$uid",
                    tripId = trip.id,
                    userId = uid,
                    displayName = name,
                    role = if (uid == trip.ownerId) ParticipantRole.ADMIN else ParticipantRole.MEMBER
                )
            }
        }
    }
    val activeCrewCount = resolvedCrew.size.coerceAtLeast(trip.memberCount)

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
                    value = "$activeCrewCount Active",
                    isInteractive = true,
                    onClick = { showCrewDialog = true },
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

            Spacer(modifier = Modifier.height(16.dp))

            // Trip Photos (Saved in app storage, explanation sheet shown before capture/picker)
            DestinyCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Trip Memories & Photos",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    if (tripPhotos.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            tripPhotos.forEach { uri ->
                                AsyncImage(
                                    model = uri,
                                    contentDescription = "Trip memory photo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                )
                            }
                        }
                    }
                    DestinyMediaActionRow(
                        cameraPhotosEnabled = permUiState.preferences.cameraPhotosEnabled,
                        photoAccessRevokedInPhone = tripPhotoController.isPhotoAccessRevoked(),
                        onTakePhotoClick = { tripPhotoController.requestTakePhoto() },
                        onChoosePhotoClick = { tripPhotoController.requestChooseGallery() },
                        onEnableInAppSettings = { permissionsViewModel.setCameraPhotosEnabled(true) },
                        onOpenPhoneSettings = { PermissionManager.openAppDetailsSettings(context) }
                    )
                }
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

    if (showCrewDialog) {
        val ext = DestinyThemeTokens.extendedColors
        val totalCrewInvested = resolvedCrew.sumOf { p ->
            val expPaid = expenses.filter { it.paidById == p.userId }.sumOf { it.amount }
            maxOf(p.personalInvestment, 0.0) + expPaid
        }
        val myEntry = resolvedCrew.find { it.userId == currentUid }
        var myAffordText by remember(showEditMyInvest, myEntry) {
            mutableStateOf(
                myEntry?.personalInvestment?.takeIf { it > 0.0 }?.toInt()?.toString().orEmpty()
            )
        }
        var mySuggestionText by remember(showEditMyInvest, myEntry) {
            mutableStateOf(myEntry?.suggestion.orEmpty())
        }

        Dialog(onDismissRequest = { showCrewDialog = false; showEditMyInvest = false }) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .padding(20.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Trip Crew (${resolvedCrew.size})",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Personal investments & trip suggestions",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = ext.settledGreen.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = "₹${totalCrewInvested.toInt()}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = ext.settledGreen,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    if (resolvedCrew.isEmpty()) {
                        Text(
                            text = "No crew members have joined yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        resolvedCrew.forEach { p ->
                            val isMe = p.userId == currentUid
                            val isAdmin = p.role == ParticipantRole.ADMIN
                            val expPaid = expenses.filter { it.paidById == p.userId }.sumOf { it.amount }
                            val totalPersonal = p.personalInvestment + expPaid
                            val roleLabel = buildString {
                                if (isMe) append("You")
                                if (isAdmin) {
                                    if (isNotEmpty()) append(" • ")
                                    append("Admin")
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(CircleShape)
                                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = p.displayName.take(1).uppercase(),
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column {
                                                Text(
                                                    text = p.displayName,
                                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                if (roleLabel.isNotBlank()) {
                                                    Text(
                                                        text = roleLabel,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                }
                                            }
                                        }

                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = "Invested",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = "₹${totalPersonal.toInt()}",
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = ext.settledGreen
                                            )
                                        }
                                    }

                                    if (p.personalInvestment > 0 && expPaid > 0) {
                                        Text(
                                            text = "Pledged ₹${p.personalInvestment.toInt()} + Paid ₹${expPaid.toInt()} in expenses",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    if (p.suggestion.isNotBlank()) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = "Suggestion: ${p.suggestion}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (showEditMyInvest) {
                        OutlinedTextField(
                            value = myAffordText,
                            onValueChange = { raw -> if (raw.all { it.isDigit() || it == '.' }) myAffordText = raw },
                            label = { Text("My Affordable Budget (₹)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                        OutlinedTextField(
                            value = mySuggestionText,
                            onValueChange = { mySuggestionText = it },
                            label = { Text("My Suggestion for the Trip") },
                            minLines = 2,
                            maxLines = 3,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TextButton(
                                onClick = { showEditMyInvest = false },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Cancel")
                            }
                            Button(
                                onClick = {
                                    val amt = myAffordText.trim().toDoubleOrNull() ?: 0.0
                                    onUpdateOwnInvestment(amt, mySuggestionText.trim())
                                    showEditMyInvest = false
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Save")
                            }
                        }
                    } else {
                        var showQuickAddPerson by remember { mutableStateOf(false) }
                        var quickName by remember { mutableStateOf("") }
                        var quickInvest by remember { mutableStateOf("") }
                        if (showQuickAddPerson) {
                            OutlinedTextField(
                                value = quickName,
                                onValueChange = { quickName = it },
                                label = { Text("Person's Name") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            )
                            OutlinedTextField(
                                value = quickInvest,
                                onValueChange = { raw -> if (raw.all { it.isDigit() || it == '.' }) quickInvest = raw },
                                label = { Text("Contribution ₹ (Optional)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                TextButton(
                                    onClick = { showQuickAddPerson = false; quickName = ""; quickInvest = "" },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Cancel")
                                }
                                Button(
                                    onClick = {
                                        val clean = quickName.trim()
                                        if (clean.length >= 2) {
                                            onAddPerson(clean, quickInvest.trim().toDoubleOrNull() ?: 0.0)
                                            quickName = ""
                                            quickInvest = ""
                                            showQuickAddPerson = false
                                        }
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Add")
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                TextButton(onClick = { showQuickAddPerson = true }) {
                                    Text("Add Person")
                                }
                                TextButton(onClick = { showEditMyInvest = true }) {
                                    Text("Edit Budget")
                                }
                                TextButton(onClick = { showCrewDialog = false }) {
                                    Text("Close", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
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
    isInteractive: Boolean = false,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = if (isInteractive) BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)) else null,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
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
