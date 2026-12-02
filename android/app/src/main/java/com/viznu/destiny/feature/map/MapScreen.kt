package com.viznu.destiny.feature.map

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.location.LocationManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.viznu.destiny.permissions.DestinyPermissionType
import com.viznu.destiny.permissions.PermissionDenialState
import com.viznu.destiny.permissions.PermissionManager
import com.viznu.destiny.permissions.PermissionsViewModel
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddLocationAlt
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.LocalTaxi
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Sos
import androidx.compose.material.icons.filled.Streetview
import androidx.compose.material.icons.filled.Train
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.viznu.destiny.data.remote.DestinationImageService
import com.viznu.destiny.data.remote.PlaceGeocodingService
import com.viznu.destiny.domain.model.JourneyState
import com.viznu.destiny.domain.model.LiveJourney
import com.viznu.destiny.domain.model.RouteCheckpoint
import com.viznu.destiny.domain.model.TravelMode
import com.viznu.destiny.domain.model.Trip
import com.viznu.destiny.domain.model.TripCategory
import com.viznu.destiny.domain.model.TripStatus
import com.viznu.destiny.feature.journey.LiveJourneyContent
import com.viznu.destiny.ui.components.DestinyBirdLogo
import com.viznu.destiny.ui.components.DestinyBottomNav
import com.viznu.destiny.ui.components.DestinyCard
import com.viznu.destiny.ui.components.DestinyEmptyState
import com.viznu.destiny.ui.components.DestinyPrimaryButton
import com.viznu.destiny.ui.components.DestinySignatureWordmark
import com.viznu.destiny.ui.theme.DestinyRadii
import com.viznu.destiny.ui.theme.DestinySpacing
import com.viznu.destiny.ui.theme.DestinyTheme
import com.viznu.destiny.ui.theme.DestinyThemeTokens
import java.net.URLEncoder
import java.time.LocalDate
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.asinh
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.tan

enum class DestinyMapMode(val label: String) {
    EXPLORE("Explore"),
    JOURNEY("Journey")
}

enum class JourneyTransportMode(val title: String, val googleMode: String) {
    DRIVE("Drive", "driving"),
    BIKE("Cycle / Bike", "bicycling"),
    TRAIN("Transit / Train", "transit"),
    WALK("Walk", "walking")
}

enum class JourneyNearbyLayer(val label: String) {
    FOOD("Food"),
    PLACES("Places"),
    SHOPPING("Shopping"),
    EMERGENCY("Emergency")
}

@Composable
fun MapScreen(
    initialMode: DestinyMapMode = DestinyMapMode.JOURNEY,
    weatherText: String = "26°C",
    activeTrip: Trip? = null,
    liveJourney: LiveJourney? = null,
    checkpoints: List<RouteCheckpoint> = emptyList(),
    onHomeClick: () -> Unit = {},
    onGroupChatClick: () -> Unit = {},
    onAddExpensesClick: () -> Unit = {},
    onPlanTripClick: (String) -> Unit = {},
    onWeatherClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onBackToTripHubClick: () -> Unit = {},
    permissionsViewModel: PermissionsViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val permissionUiState by permissionsViewModel.uiState.collectAsState()

    DisposableEffect(lifecycleOwner) {
        permissionsViewModel.refresh()
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                permissionsViewModel.refresh()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val mapLocationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        permissionsViewModel.markPermissionRequested(DestinyPermissionType.LOCATION)
        permissionsViewModel.refresh()
    }

    val userLocationPoint = remember(
        permissionUiState.isMapLiveLocationReady,
        permissionUiState.hasLocationPermission,
        permissionUiState.isGpsEnabled
    ) {
        if (permissionUiState.isMapLiveLocationReady && permissionUiState.hasLocationPermission) {
            readLastKnownLocationSafe(context)
        } else {
            null
        }
    }

    var centerLat by remember { mutableDoubleStateOf(13.0827) }
    var centerLon by remember { mutableDoubleStateOf(80.2707) }
    var mapZoom by remember { mutableIntStateOf(12) }
    var routePoints by remember { mutableStateOf<List<Pair<Double, Double>>>(emptyList()) }
    var routeDistanceKm by remember { mutableDoubleStateOf(0.0) }
    var selectedTransport by remember { mutableStateOf(JourneyTransportMode.DRIVE) }
    var activeLayer by remember { mutableStateOf(JourneyNearbyLayer.PLACES) }
    var isLoadingLayer by remember { mutableStateOf(false) }
    var nearbyPois by remember { mutableStateOf<List<PlaceGeocodingService.NearbyMapPoi>>(emptyList()) }
    var poiImages by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var focusedPoi by remember { mutableStateOf<PlaceGeocodingService.NearbyMapPoi?>(null) }

    LaunchedEffect(activeTrip?.id, activeTrip?.destination, activeLayer, routePoints) {
        val destName = activeTrip?.destination?.trim().orEmpty()
        if (activeTrip != null && destName.isNotBlank()) {
            isLoadingLayer = true
            val resolvedCoords = routePoints.lastOrNull()
                ?: PlaceGeocodingService.resolveDestinationCoords(destName)
                ?: (centerLat to centerLon)
            val targetLat = resolvedCoords.first
            val targetLon = resolvedCoords.second
            val destCity = destName.substringAfter(",", destName).trim()
                .ifBlank { destName.substringBefore(",").trim() }

            val overpassPois = PlaceGeocodingService.fetchNearbyOverpassPois(
                lat = targetLat,
                lon = targetLon,
                layers = setOf(activeLayer.label),
                radiusMeters = 8500
            )
            val nominatimPois = if (overpassPois.size < 4) {
                PlaceGeocodingService.searchNominatimPois(
                    layer = activeLayer.label,
                    lat = targetLat,
                    lon = targetLon,
                    destinationLabel = destName,
                    limit = 8
                )
            } else {
                emptyList()
            }
            val famousPois = if (activeLayer == JourneyNearbyLayer.PLACES && (overpassPois.size + nominatimPois.size) < 6) {
                val geoFamous = DestinationImageService.fetchNearbyFamousPlaces(
                    context = context,
                    lat = targetLat,
                    lon = targetLon,
                    destinationLabel = destName,
                    city = destCity,
                    radiusMeters = 9500,
                    limit = 6
                ).map { item ->
                    PlaceGeocodingService.NearbyMapPoi(
                        name = item.name,
                        layer = "Places",
                        lat = targetLat,
                        lon = targetLon,
                        distanceLabel = item.distance ?: "Nearby"
                    ) to item.imageUrl
                }
                val imgMap = geoFamous.mapNotNull { (p, url) -> if (!url.isNullOrBlank()) p.name to url else null }.toMap()
                if (imgMap.isNotEmpty()) poiImages = poiImages + imgMap
                geoFamous.map { it.first }
            } else {
                emptyList()
            }

            var merged = (overpassPois + nominatimPois + famousPois)
                .distinctBy { it.name.lowercase() }

            if (merged.isEmpty() && activeLayer != JourneyNearbyLayer.EMERGENCY) {
                val fallbackNames = when (activeLayer) {
                    JourneyNearbyLayer.FOOD -> listOf(
                        "Popular Restaurants • $destCity",
                        "Local Street Food • $destCity",
                        "Cafes & Bakeries • $destCity"
                    )
                    JourneyNearbyLayer.SHOPPING -> listOf(
                        "Local Market • $destCity",
                        "Shopping Mall • $destCity",
                        "Souvenir Bazaar • $destCity"
                    )
                    JourneyNearbyLayer.PLACES -> listOf(
                        "$destCity Heritage & Landmarks",
                        "$destCity Viewpoints & Parks",
                        "Explore $destCity"
                    )
                    JourneyNearbyLayer.EMERGENCY -> emptyList()
                }
                merged = fallbackNames.mapIndexed { idx, title ->
                    PlaceGeocodingService.NearbyMapPoi(
                        name = title,
                        layer = activeLayer.label,
                        lat = targetLat,
                        lon = targetLon,
                        distanceLabel = "${idx + 1}.5 km"
                    )
                }
            }

            nearbyPois = merged
            isLoadingLayer = false
        } else {
            nearbyPois = emptyList()
        }
    }

    LaunchedEffect(activeTrip?.origin, activeTrip?.destination) {
        val origin = activeTrip?.origin?.trim().orEmpty()
        val dest = activeTrip?.destination?.trim().orEmpty()
        if (origin.isNotBlank() && dest.isNotBlank()) {
            val (pts, distKm) = PlaceGeocodingService.fetchOsrmRouteWithDistance(origin, dest)
            routePoints = pts
            routeDistanceKm = distKm
            if (pts.isNotEmpty()) {
                val minLat = pts.minOf { it.first }
                val maxLat = pts.maxOf { it.first }
                val minLon = pts.minOf { it.second }
                val maxLon = pts.maxOf { it.second }
                centerLat = (minLat + maxLat) / 2.0
                centerLon = (minLon + maxLon) / 2.0
                val span = maxOf(abs(maxLat - minLat), abs(maxLon - minLon))
                mapZoom = when {
                    span < 0.04 -> 14
                    span < 0.14 -> 12
                    span < 0.45 -> 10
                    span < 1.5 -> 8
                    span < 4.0 -> 7
                    else -> 5
                }
            }
        } else {
            routePoints = emptyList()
            routeDistanceKm = 0.0
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = DestinySpacing.lg, vertical = DestinySpacing.sm),
                verticalArrangement = Arrangement.spacedBy(DestinySpacing.xs)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(DestinySpacing.sm)
                    ) {
                        DestinyBirdLogo(size = 32.dp)
                        DestinySignatureWordmark()
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(DestinySpacing.xs)
                    ) {
                        Surface(
                            onClick = onWeatherClick,
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.semantics { contentDescription = "Live weather" }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.WbSunny,
                                    contentDescription = null,
                                    tint = DestinyThemeTokens.extendedColors.ratingAmber,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = weatherText,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Route,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (activeTrip != null) "Live Journey Map • ${activeTrip.origin} → ${activeTrip.destination}" else "Journey Map",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding())
        ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = DestinySpacing.lg,
                end = DestinySpacing.lg,
                top = DestinySpacing.sm,
                bottom = 112.dp
            ),
            verticalArrangement = Arrangement.spacedBy(DestinySpacing.md)
        ) {
            if (activeTrip == null) {
                item {
                    MapLocationCard(
                        hasLocationPermission = permissionUiState.hasLocationPermission,
                        isGpsEnabled = permissionUiState.isGpsEnabled,
                        mapUpdatesEnabled = permissionUiState.preferences.mapUpdatesEnabled,
                        isPermanentlyDenied = permissionsViewModel.getDenialState(
                            context,
                            DestinyPermissionType.LOCATION
                        ) == PermissionDenialState.PERMANENTLY_DENIED,
                        onAllowLocationClick = {
                            mapLocationLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        },
                        onOpenAppSettingsClick = { PermissionManager.openAppDetailsSettings(context) },
                        onTurnOnGpsClick = { PermissionManager.openLocationSourceSettings(context) },
                        onTurnOnMapUpdatesClick = {
                            permissionsViewModel.setMapUpdatesEnabled(true)
                            permissionsViewModel.refresh()
                        }
                    )
                }
                item {
                    DestinyEmptyState(
                        title = "Plan a trip to start your journey",
                        description = "Explore India destinations below or create a Private, Public, or One-Day trip to view your driving route, Street View, and checkpoints.",
                        buttonText = "Plan a Trip",
                        onButtonClick = { onPlanTripClick("") }
                    )
                }
            } else {
                item {
                    MapLocationCard(
                        hasLocationPermission = permissionUiState.hasLocationPermission,
                        isGpsEnabled = permissionUiState.isGpsEnabled,
                        mapUpdatesEnabled = permissionUiState.preferences.mapUpdatesEnabled,
                        isPermanentlyDenied = permissionsViewModel.getDenialState(
                            context,
                            DestinyPermissionType.LOCATION
                        ) == PermissionDenialState.PERMANENTLY_DENIED,
                        onAllowLocationClick = {
                            mapLocationLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        },
                        onOpenAppSettingsClick = { PermissionManager.openAppDetailsSettings(context) },
                        onTurnOnGpsClick = { PermissionManager.openLocationSourceSettings(context) },
                        onTurnOnMapUpdatesClick = {
                            permissionsViewModel.setMapUpdatesEnabled(true)
                            permissionsViewModel.refresh()
                        }
                    )
                }
                item {
                    DestinyStreetRouteMapCard(
                        origin = activeTrip.origin,
                        destination = activeTrip.destination,
                        centerLat = focusedPoi?.lat ?: centerLat,
                        centerLon = focusedPoi?.lon ?: centerLon,
                        initialZoom = if (focusedPoi != null) 15 else mapZoom,
                        routePoints = routePoints,
                        distanceKm = routeDistanceKm,
                        selectedTransport = selectedTransport,
                        onSelectTransport = { selectedTransport = it },
                        nearbyPois = nearbyPois,
                        checkpoints = if (activeTrip.travelMode == TravelMode.PRIVATE) checkpoints else emptyList(),
                        isLiveLocationReady = permissionUiState.isMapLiveLocationReady,
                        userLocation = userLocationPoint
                    )
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        JourneyNearbyLayer.entries.forEach { layer ->
                            val active = activeLayer == layer
                            val layerIcon = when (layer) {
                                JourneyNearbyLayer.FOOD -> Icons.Default.Restaurant
                                JourneyNearbyLayer.PLACES -> Icons.Default.Place
                                JourneyNearbyLayer.SHOPPING -> Icons.Default.ShoppingBag
                                JourneyNearbyLayer.EMERGENCY -> Icons.Default.Sos
                            }
                            FilterChip(
                                selected = active,
                                onClick = {
                                    focusedPoi = null
                                    activeLayer = layer
                                },
                                leadingIcon = {
                                    Icon(layerIcon, contentDescription = null, modifier = Modifier.size(16.dp))
                                },
                                label = { Text(layer.label) }
                            )
                        }
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        val sectionTitle = when (activeLayer) {
                            JourneyNearbyLayer.FOOD -> "Restaurants & Famous Food near ${activeTrip.destination}"
                            JourneyNearbyLayer.PLACES -> "Famous Places near ${activeTrip.destination}"
                            JourneyNearbyLayer.SHOPPING -> "Shopping & Markets near ${activeTrip.destination}"
                            JourneyNearbyLayer.EMERGENCY -> "Emergency Hospitals & Police near ${activeTrip.destination}"
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = sectionTitle,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.weight(1f)
                            )
                            if (isLoadingLayer) {
                                androidx.compose.material3.CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        if (!isLoadingLayer && nearbyPois.isEmpty()) {
                            Text(
                                text = "No ${activeLayer.label.lowercase()} stops found nearby right now. Try tapping another category.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else if (nearbyPois.isNotEmpty()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                nearbyPois.forEach { poi ->
                                    val isFocused = focusedPoi == poi
                                    var cardImgUrl by remember(poi.name, activeLayer.label, activeTrip.destination) {
                                        mutableStateOf(poiImages[poi.name])
                                    }
                                    LaunchedEffect(poi.name, activeLayer.label, activeTrip.destination) {
                                        if (cardImgUrl.isNullOrBlank() && activeLayer != JourneyNearbyLayer.EMERGENCY) {
                                            val direct = DestinationImageService.fetchRealImageUrl(
                                                context,
                                                poi.name.substringBefore("•").trim(),
                                                activeTrip.destination
                                            )
                                            if (!direct.isNullOrBlank()) {
                                                cardImgUrl = direct
                                            } else {
                                                val destCity = activeTrip.destination.substringAfter(",", activeTrip.destination).trim()
                                                    .ifBlank { activeTrip.destination.substringBefore(",").trim() }
                                                val fallbacks = when (activeLayer) {
                                                    JourneyNearbyLayer.FOOD -> listOf(
                                                        "$destCity cuisine",
                                                        "Indian restaurant",
                                                        "Masala dosa",
                                                        "Hyderabadi biryani",
                                                        "Indian street food"
                                                    )
                                                    JourneyNearbyLayer.SHOPPING -> listOf(
                                                        "$destCity market",
                                                        "Shopping mall India",
                                                        "Bazaar India",
                                                        "Handicraft market"
                                                    )
                                                    else -> listOf(
                                                        destCity,
                                                        activeTrip.destination,
                                                        "Tourist attraction India"
                                                    )
                                                }
                                                val idx = kotlin.math.abs(poi.name.hashCode()) % fallbacks.size
                                                val ordered = listOf(fallbacks[idx]) + fallbacks.filterIndexed { i, _ -> i != idx }
                                                for (queryCandidate in ordered) {
                                                    val hit = DestinationImageService.fetchRealImageUrl(context, queryCandidate, destCity)
                                                    if (!hit.isNullOrBlank()) {
                                                        cardImgUrl = hit
                                                        break
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    Surface(
                                        onClick = { focusedPoi = poi },
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (isFocused) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                                        border = BorderStroke(
                                            1.dp,
                                            if (isFocused) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                        ),
                                        modifier = Modifier.width(168.dp)
                                    ) {
                                        Column {
                                            if (activeLayer != JourneyNearbyLayer.EMERGENCY) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(92.dp)
                                                        .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    if (!cardImgUrl.isNullOrBlank()) {
                                                        AsyncImage(
                                                            model = cardImgUrl,
                                                            contentDescription = poi.name,
                                                            contentScale = ContentScale.Crop,
                                                            modifier = Modifier.fillMaxSize()
                                                        )
                                                    } else {
                                                        Icon(
                                                            imageVector = when (activeLayer) {
                                                                JourneyNearbyLayer.FOOD -> Icons.Default.Restaurant
                                                                JourneyNearbyLayer.SHOPPING -> Icons.Default.ShoppingBag
                                                                else -> Icons.Default.Place
                                                            },
                                                            contentDescription = null,
                                                            tint = MaterialTheme.colorScheme.primary,
                                                            modifier = Modifier.size(28.dp)
                                                        )
                                                    }
                                                }
                                            }

                                            Column(
                                                modifier = Modifier.padding(10.dp),
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(
                                                    text = "${poi.layer.uppercase()} • ${poi.distanceLabel}",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Text(
                                                    text = poi.name,
                                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 2
                                                )
                                                Text(
                                                    text = "Open in Maps →",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.clickable {
                                                        val uri = Uri.parse("geo:${poi.lat},${poi.lon}?q=${URLEncoder.encode(poi.name, "UTF-8")}")
                                                        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, uri)) }
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (activeTrip.travelMode == TravelMode.PRIVATE && checkpoints.isNotEmpty()) {
                    item {
                        DestinyCard(backgroundColor = MaterialTheme.colorScheme.surfaceContainerLow) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "Private Route Checkpoints (${checkpoints.count { it.isCompleted }}/${checkpoints.size})",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                checkpoints.take(5).forEachIndexed { idx, cp ->
                                    Text(
                                        text = "${idx + 1}. ${cp.name}${if (cp.isCompleted) " ✓" else ""}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (cp.isCompleted) DestinyThemeTokens.extendedColors.settledGreen else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                if (liveJourney != null) {
                    item {
                        LiveJourneyContent(
                            journey = liveJourney,
                            onReturnClick = onBackToTripHubClick
                        )
                    }
                }
            }
            }

            DestinyBottomNav(
                selectedIndex = 3,
                onHomeClick = onHomeClick,
                onGroupChatClick = onGroupChatClick,
                onAddExpensesClick = onAddExpensesClick,
                onStartJourneyClick = {},
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

/**
 * Full-color Street Map (OpenStreetMap Slippy Tiles) with OSRM Route Polyline,
 * duration badge, Street View preview thumbnail, and Drive/Bike/Train/Walk summary sheet
 * styled after the Google Maps route preview reference.
 */
@Composable
private fun DestinyStreetRouteMapCard(
    origin: String,
    destination: String,
    centerLat: Double,
    centerLon: Double,
    initialZoom: Int,
    routePoints: List<Pair<Double, Double>>,
    distanceKm: Double,
    selectedTransport: JourneyTransportMode,
    onSelectTransport: (JourneyTransportMode) -> Unit,
    nearbyPois: List<PlaceGeocodingService.NearbyMapPoi>,
    checkpoints: List<RouteCheckpoint>,
    isLiveLocationReady: Boolean = false,
    userLocation: Pair<Double, Double>? = null
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val density = LocalDensity.current

    var zoom by remember(initialZoom) { mutableIntStateOf(initialZoom.coerceIn(5, 17)) }
    var panX by remember(centerLat, centerLon, initialZoom) { mutableFloatStateOf(0f) }
    var panY by remember(centerLat, centerLon, initialZoom) { mutableFloatStateOf(0f) }
    var streetThumbUrl by remember(destination) { mutableStateOf<String?>(null) }

    LaunchedEffect(destination) {
        streetThumbUrl = DestinationImageService.fetchRealImageUrl(context, destination)
    }

    val safeKm = distanceKm.takeIf { it > 0.5 } ?: 11.0
    val driveMin = ((safeKm / 26.0) * 60.0).roundToInt().coerceAtLeast(5)
    val bikeMin = ((safeKm / 30.0) * 60.0).roundToInt().coerceAtLeast(4)
    val trainMin = ((safeKm / 38.0) * 60.0).roundToInt().coerceAtLeast(5)
    val walkHours = (safeKm / 4.8)
    val walkLabel = if (walkHours >= 1.0) "${walkHours.toInt()} hr ${(((walkHours - walkHours.toInt()) * 60).roundToInt())} min" else "${(walkHours * 60).roundToInt()} min"
    val activeDurationText = when (selectedTransport) {
        JourneyTransportMode.DRIVE -> "$driveMin min"
        JourneyTransportMode.BIKE -> "$bikeMin min"
        JourneyTransportMode.TRAIN -> "$trainMin min"
        JourneyTransportMode.WALK -> walkLabel
    }

    val routeIndigo = Color(0xFF3730A3)
    val routeBlue = Color(0xFF4F46E5)
    val destRedPin = Color(0xFFDC2626)
    val originPink = Color(0xFFEC4899)
    val amberColor = DestinyThemeTokens.extendedColors.ratingAmber

    fun lonToTileX(lon: Double, z: Int): Double = ((lon + 180.0) / 360.0) * (1 shl z)
    fun latToTileY(lat: Double, z: Int): Double {
        val rad = Math.toRadians(lat.coerceIn(-85.0, 85.0))
        return (1.0 - asinh(tan(rad)) / PI) / 2.0 * (1 shl z)
    }

    fun openStreetView() {
        val targetLat = routePoints.lastOrNull()?.first ?: centerLat
        val targetLon = routePoints.lastOrNull()?.second ?: centerLon
        val streetUri = Uri.parse("google.streetview:cbll=$targetLat,$targetLon")
        val intent = Intent(Intent.ACTION_VIEW, streetUri).apply {
            setPackage("com.google.android.apps.maps")
        }
        runCatching { context.startActivity(intent) }.onFailure {
            val webPano = Uri.parse("https://www.google.com/maps/@?api=1&map_action=pano&viewpoint=$targetLat,$targetLon")
            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, webPano)) }
        }
    }

    fun openGoogleMapsDirections() {
        val oEnc = URLEncoder.encode("$origin, India", "UTF-8")
        val dEnc = URLEncoder.encode("$destination, India", "UTF-8")
        val uri = Uri.parse("https://www.google.com/maps/dir/?api=1&origin=$oEnc&destination=$dEnc&travelmode=${selectedTransport.googleMode}")
        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, uri)) }
    }

    Surface(
        shape = RoundedCornerShape(DestinyRadii.Card),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            // Top Street Map Canvas (full-color OSM street tiles + route polyline + Street View thumb)
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(310.dp)
                    .background(Color(0xFFE8ECEF))
                    .clipToBounds()
                    .pointerInput(zoom) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            panX = (panX + dragAmount.x).coerceIn(-600f, 600f)
                            panY = (panY + dragAmount.y).coerceIn(-600f, 600f)
                        }
                    }
            ) {
                val widthPx = with(density) { maxWidth.toPx() }
                val heightPx = with(density) { maxHeight.toPx() }
                val tileSizePx = with(density) { 256.dp.toPx() }

                val cTileX = lonToTileX(centerLon, zoom)
                val cTileY = latToTileY(centerLat, zoom)
                val baseTileX = floor(cTileX).toInt()
                val baseTileY = floor(cTileY).toInt()
                val fracX = (cTileX - baseTileX).toFloat()
                val fracY = (cTileY - baseTileY).toFloat()
                val maxTile = (1 shl zoom) - 1

                if (isPreview) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Default.Route, contentDescription = null, tint = routeBlue, modifier = Modifier.size(40.dp))
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Street Route Map Preview", style = MaterialTheme.typography.titleMedium, color = Color(0xFF1E293B))
                    }
                } else {
                    for (dx in -1..1) {
                        for (dy in -1..1) {
                            val tx = ((baseTileX + dx) % (maxTile + 1) + (maxTile + 1)) % (maxTile + 1)
                            val ty = (baseTileY + dy).coerceIn(0, maxTile)
                            val offsetX = (widthPx / 2f) - (fracX * tileSizePx) + (dx * tileSizePx) + panX
                            val offsetY = (heightPx / 2f) - (fracY * tileSizePx) + (dy * tileSizePx) + panY
                            val tileUrl = "https://tile.openstreetmap.org/$zoom/$tx/$ty.png"

                            AsyncImage(
                                model = ImageRequest.Builder(context)
                                    .data(tileUrl)
                                    .addHeader("User-Agent", "DestinyTravelApp/1.0 (Android)")
                                    .crossfade(false)
                                    .build(),
                                contentDescription = null,
                                contentScale = ContentScale.FillBounds,
                                modifier = Modifier
                                    .size(256.dp)
                                    .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
                            )
                        }
                    }
                }

                // Route Polyline & Pins Overlay
                Canvas(modifier = Modifier.fillMaxSize()) {
                    fun toScreen(lat: Double, lon: Double): Offset {
                        val tx = lonToTileX(lon, zoom)
                        val ty = latToTileY(lat, zoom)
                        val sx = (widthPx / 2f) + ((tx - cTileX).toFloat() * tileSizePx) + panX
                        val sy = (heightPx / 2f) + ((ty - cTileY).toFloat() * tileSizePx) + panY
                        return Offset(sx, sy)
                    }

                    if (routePoints.size >= 2) {
                        val routePath = Path().apply {
                            routePoints.forEachIndexed { idx, (rLat, rLon) ->
                                val p = toScreen(rLat, rLon)
                                if (idx == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y)
                            }
                        }
                        val activeRouteColor = when (selectedTransport) {
                            JourneyTransportMode.DRIVE -> routeIndigo
                            JourneyTransportMode.BIKE -> Color(0xFF0E7490)
                            JourneyTransportMode.TRAIN -> Color(0xFF047857)
                            JourneyTransportMode.WALK -> Color(0xFFD97706)
                        }
                        val routePathEffect = when (selectedTransport) {
                            JourneyTransportMode.TRAIN -> PathEffect.dashPathEffect(floatArrayOf(18f, 12f), 0f)
                            JourneyTransportMode.WALK -> PathEffect.dashPathEffect(floatArrayOf(6f, 10f), 0f)
                            else -> null
                        }
                        // Outer white casing + bold active-mode route
                        drawPath(
                            path = routePath,
                            color = Color.White.copy(alpha = 0.9f),
                            style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                        drawPath(
                            path = routePath,
                            color = activeRouteColor,
                            style = Stroke(
                                width = 6.5.dp.toPx(),
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round,
                                pathEffect = routePathEffect
                            )
                        )

                        // Origin pink dot & Destination red map pin
                        val startPt = toScreen(routePoints.first().first, routePoints.first().second)
                        val endPt = toScreen(routePoints.last().first, routePoints.last().second)
                        drawCircle(color = originPink, radius = 9.dp.toPx(), center = startPt)
                        drawCircle(color = Color.White, radius = 4.dp.toPx(), center = startPt)

                        drawCircle(color = destRedPin.copy(alpha = 0.25f), radius = 16.dp.toPx(), center = endPt)
                        drawCircle(color = destRedPin, radius = 9.5.dp.toPx(), center = endPt)
                        drawCircle(color = Color.White, radius = 3.8.dp.toPx(), center = endPt)
                    }

                    checkpoints.filter { it.lat != 0.0 && it.lon != 0.0 }.forEach { cp ->
                        val p = toScreen(cp.lat, cp.lon)
                        drawCircle(color = Color.White, radius = 7.dp.toPx(), center = p)
                        drawCircle(color = amberColor, radius = 5.dp.toPx(), center = p)
                    }

                    // Draw live nearby POIs from selected layer pills (Trains, Buses, Cabs, Food, Places, Shopping, Emergency)
                    nearbyPois.forEach { poi ->
                        val p = toScreen(poi.lat, poi.lon)
                        val pinColor = when (poi.layer) {
                            "Trains" -> Color(0xFF0284C7)
                            "Buses" -> Color(0xFF0D9488)
                            "Cabs" -> Color(0xFFD97706)
                            "Food" -> Color(0xFFEA580C)
                            "Places" -> Color(0xFF7C3AED)
                            "Shopping" -> Color(0xFF2563EB)
                            else -> Color(0xFFDC2626)
                        }
                        drawCircle(color = Color.White, radius = 7.5.dp.toPx(), center = p)
                        drawCircle(color = pinColor, radius = 5.5.dp.toPx(), center = p)
                    }

                    // Live user location blue dot only when Permission + GPS + Map Updates are all active
                    if (isLiveLocationReady && userLocation != null) {
                        val mePt = toScreen(userLocation.first, userLocation.second)
                        drawCircle(color = Color(0xFF2563EB).copy(alpha = 0.24f), radius = 16.dp.toPx(), center = mePt)
                        drawCircle(color = Color.White, radius = 8.5.dp.toPx(), center = mePt)
                        drawCircle(color = Color(0xFF2563EB), radius = 6.dp.toPx(), center = mePt)
                    }
                }

                // Floating Route Duration Pill (updates with selected transport mode)
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = routeIndigo,
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                ) {
                    Text(
                        text = activeDurationText,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }

                // Zoom + / - / Reset Controls at Top-Right
                Column(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        onClick = { zoom = (zoom + 1).coerceAtMost(17) },
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.94f),
                        shadowElevation = 3.dp,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Add, contentDescription = "Zoom in", tint = Color(0xFF1E293B), modifier = Modifier.size(18.dp))
                        }
                    }
                    Surface(
                        onClick = { zoom = (zoom - 1).coerceAtLeast(5) },
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.94f),
                        shadowElevation = 3.dp,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Remove, contentDescription = "Zoom out", tint = Color(0xFF1E293B), modifier = Modifier.size(18.dp))
                        }
                    }
                    if (isLiveLocationReady) {
                        Surface(
                            onClick = {
                                panX = 0f
                                panY = 0f
                                zoom = initialZoom.coerceIn(5, 17)
                            },
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.94f),
                            shadowElevation = 3.dp,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.MyLocation, contentDescription = "Locate me", tint = routeBlue, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                // Bottom-Left Street View Thumbnail Preview (like reference image!)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF1E293B),
                    border = BorderStroke(2.dp, Color.White),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 10.dp, bottom = 26.dp)
                        .width(92.dp)
                        .height(58.dp)
                        .clickable { openStreetView() }
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        if (!streetThumbUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = streetThumbUrl,
                                contentDescription = "Street View",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.55f),
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(4.dp)
                                .size(22.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Streetview, contentDescription = "Open Street View", tint = Color.White, modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                }

                // OSM Attribution
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(6.dp)
                ) {
                    Text(
                        text = "© OpenStreetMap contributors",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF1E293B),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            // Bottom Route Summary Sheet (matching reference: Drive / Bike / Train / Walk + Preview / Google Maps / Street View)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = selectedTransport.title,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "$activeDurationText (${safeKm.roundToInt()} km)",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = DestinyThemeTokens.extendedColors.ratingAmber
                    )
                }

                // Interactive Mode ETA Tabs (Car • Cycle/Bike • Train • Walk)
                val modeOptions = listOf(
                    Triple(JourneyTransportMode.DRIVE, Icons.Default.DirectionsCar, "$driveMin min"),
                    Triple(JourneyTransportMode.BIKE, Icons.Default.DirectionsBike, "$bikeMin min"),
                    Triple(JourneyTransportMode.TRAIN, Icons.Default.Train, "$trainMin min"),
                    Triple(JourneyTransportMode.WALK, Icons.Default.DirectionsWalk, walkLabel)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    modeOptions.forEach { (mode, icon, label) ->
                        val isSelected = selectedTransport == mode
                        Surface(
                            onClick = { onSelectTransport(mode) },
                            shape = RoundedCornerShape(999.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                            border = if (isSelected) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = mode.title,
                                    tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Action Pills (Google Maps Preview + Street View)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        DestinyPrimaryButton(
                            text = "Preview",
                            leadingIcon = Icons.Default.Navigation,
                            onClick = { openGoogleMapsDirections() }
                        )
                    }
                    OutlinedButton(
                        onClick = { openStreetView() },
                        shape = RoundedCornerShape(DestinyRadii.Small),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(Icons.Default.Streetview, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Street View", maxLines = 1)
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MapScreenJourneyPreview() {
    DestinyTheme(darkTheme = true) {
        val sampleTrip = Trip(
            id = "prev_1",
            name = "Marina Beach Day Outing",
            destination = "Marina Beach, Chennai",
            origin = "Chennai",
            startDate = LocalDate.now(),
            endDate = LocalDate.now(),
            budget = 3000.0,
            category = TripCategory.FRIENDS,
            inviteCode = "DST-CHN",
            ownerId = "u1",
            status = TripStatus.ACTIVE,
            memberCount = 2,
            travelMode = TravelMode.ONE_DAY,
            transportTypeName = "Bike"
        )
        val sampleJourney = LiveJourney(
            tripId = "prev_1",
            origin = "Chennai",
            destination = "Marina Beach, Chennai",
            state = JourneyState.ACTIVE,
            totalDistanceKm = 11.0,
            distanceRemainingKm = 5.0,
            etaMinutes = 35,
            currentSpeedKmh = 35f,
            activeDriverName = "Vishnu"
        )
        MapScreen(
            initialMode = DestinyMapMode.JOURNEY,
            activeTrip = sampleTrip,
            liveJourney = sampleJourney
        )
    }
}

@SuppressLint("MissingPermission")
private fun readLastKnownLocationSafe(context: Context): Pair<Double, Double>? {
    return runCatching {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
        val gpsLoc = runCatching { lm.getLastKnownLocation(LocationManager.GPS_PROVIDER) }.getOrNull()
        val netLoc = runCatching { lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER) }.getOrNull()
        val best = when {
            gpsLoc != null && netLoc != null -> if (gpsLoc.time >= netLoc.time) gpsLoc else netLoc
            else -> gpsLoc ?: netLoc
        }
        best?.let { it.latitude to it.longitude }
    }.getOrNull()
}
