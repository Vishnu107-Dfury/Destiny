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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.viznu.destiny.permissions.DestinyMediaActionRow
import com.viznu.destiny.permissions.DestinyMediaAttachments
import com.viznu.destiny.permissions.PermissionManager
import com.viznu.destiny.permissions.PermissionsViewModel
import com.viznu.destiny.permissions.rememberDestinyPhotoController
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.viznu.destiny.data.remote.DestinationImageService
import com.viznu.destiny.domain.model.CompletedTripRecord
import com.viznu.destiny.domain.model.TravelJourneyStats
import com.viznu.destiny.ui.components.DestinyTopAppBar

/**
 * Part 14: Travel History, Trips Discovered Stats & Completed Trip Summary
 */
@Composable
fun TravelHistoryScreen(
    completedTrips: List<CompletedTripRecord>,
    stats: TravelJourneyStats,
    onPlanNextAdventure: () -> Unit,
    onBackClick: () -> Unit,
    permissionsViewModel: PermissionsViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val permUiState by permissionsViewModel.uiState.collectAsState()
    var selectedRecord by remember { mutableStateOf<CompletedTripRecord?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        topBar = {
            DestinyTopAppBar(
                title = if (selectedRecord == null) "Travel History" else "Completed Trip Details",
                onBackClick = {
                    if (selectedRecord != null) selectedRecord = null else onBackClick()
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            val detail = selectedRecord
            if (detail != null) {
                // Read-only Completed Trip Details & Final Expense Summary
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(detail.trip.name, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onBackground)
                        Text("Route: ${detail.trip.origin} → ${detail.trip.destination}", color = MaterialTheme.colorScheme.onSurface)
                        Text("Travel Mode: ${detail.trip.travelMode.displayName} (${detail.trip.transportTypeName})", color = MaterialTheme.colorScheme.primary)
                        Text("Dates: ${detail.trip.startDate} to ${detail.trip.endDate} (${detail.trip.durationDays} days)", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Participants: ${detail.participantCount}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (detail.checkpointTotalCount > 0) {
                            Text("Checkpoints Completed: ${detail.checkpointCompletedCount}/${detail.checkpointTotalCount}", color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Final Expense Summary (Read-Only)", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onBackground)
                        Text("Total Trip Expenditure: ₹${detail.finalTotalSpent.toInt()}", color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.Bold)
                        Text("Your Personal Expenditure: ₹${detail.personalSpent.toInt()}", color = MaterialTheme.colorScheme.onBackground)
                        val perPerson = detail.finalTotalSpent / detail.participantCount.coerceAtLeast(1)
                        Text("Per-Person Average Cost: ₹${perPerson.toInt()}", color = Color(0xFF38BDF8))
                    }
                }

                var memoryPhotos by remember(detail.trip.id) {
                    mutableStateOf(DestinyMediaAttachments.getPhotos(context, "history_${detail.trip.id}"))
                }
                val historyPhotoController = rememberDestinyPhotoController(storageFolder = "history") { savedUri ->
                    memoryPhotos = DestinyMediaAttachments.addPhoto(context, "history_${detail.trip.id}", savedUri)
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Trip Photos",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        if (memoryPhotos.isNotEmpty()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                memoryPhotos.forEach { uri ->
                                    AsyncImage(
                                        model = uri,
                                        contentDescription = "Completed trip photo",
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
                            photoAccessRevokedInPhone = historyPhotoController.isPhotoAccessRevoked(),
                            onTakePhotoClick = { historyPhotoController.requestTakePhoto() },
                            onChoosePhotoClick = { historyPhotoController.requestChooseGallery() },
                            onEnableInAppSettings = { permissionsViewModel.setCameraPhotosEnabled(true) },
                            onOpenPhoneSettings = { PermissionManager.openAppDetailsSettings(context) }
                        )
                    }
                }
            } else {
                // Your Travel Journey (Real computed stats)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Your Travel Journey", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onBackground)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            JourneyStatBox("Trips", "${stats.tripsCompleted}")
                            JourneyStatBox("Destinations", "${stats.destinationsExplored}")
                            JourneyStatBox("Stops", "${stats.attractionsDiscovered}")
                            JourneyStatBox("Group", "${stats.groupAdventures}")
                        }
                    }
                }

                if (completedTrips.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "No completed trips yet. Finish an active trip from Trip Hub to preserve its expenses, checkpoints, and memories here.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                } else {
                    completedTrips.forEach { record ->
                        val ctx = LocalContext.current
                        var cardImg by remember(record.trip.id) { mutableStateOf<String?>(null) }
                        LaunchedEffect(record.trip.id) {
                            cardImg = DestinationImageService.fetchRealImageUrl(ctx, record.trip.destination)
                        }
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth().clickable { selectedRecord = record }
                        ) {
                            Column {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(136.dp)
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (!cardImg.isNullOrBlank()) {
                                        AsyncImage(
                                            model = cardImg,
                                            contentDescription = record.trip.destination,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Icon(Icons.Default.Explore, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(36.dp))
                                    }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.78f))))
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        modifier = Modifier.align(Alignment.TopEnd).padding(10.dp)
                                    ) {
                                        Text(
                                            text = "COMPLETED",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                    Column(
                                        modifier = Modifier.align(Alignment.BottomStart).padding(14.dp)
                                    ) {
                                        Text(record.trip.name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
                                        Text("${record.trip.origin} → ${record.trip.destination}", style = MaterialTheme.typography.bodySmall, color = Color(0xFFA7F3D0))
                                    }
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text("DATES & MODE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("${record.trip.startDate} • ${record.trip.durationDays}d", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurface)
                                        Text(record.trip.travelMode.displayName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                    }
                                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text("TOTAL SPENT", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("₹${record.finalTotalSpent.toInt()}", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
                                        Text("${record.participantCount} travellers", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Button(
                    onClick = onPlanNextAdventure,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("Plan Your Next Adventure", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.background)
                }
            }
        }
    }
}

@Composable
private fun JourneyStatBox(label: String, value: String) {
    Column {
        Text(value, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold), color = MaterialTheme.colorScheme.primary)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
