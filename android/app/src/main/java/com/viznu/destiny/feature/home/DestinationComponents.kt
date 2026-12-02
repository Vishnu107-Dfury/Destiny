package com.viznu.destiny.feature.home

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.util.lerp
import kotlin.math.absoluteValue
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.runtime.LaunchedEffect
import coil.compose.AsyncImage
import com.viznu.destiny.data.remote.DestinationImageService
import com.viznu.destiny.ui.components.FinzoMascot
import com.viznu.destiny.ui.components.FinzoMood
import kotlin.math.cos
import kotlin.math.sin
import com.viznu.destiny.domain.model.ActiveDestinationTripState
import com.viznu.destiny.domain.model.DestinationPlaceItem
import com.viznu.destiny.domain.model.DestinationUpdate
import com.viznu.destiny.domain.model.FoodRecommendation
import com.viznu.destiny.domain.model.LiveDestinationWeather
import com.viznu.destiny.domain.model.MiniItinerarySlot
import com.viznu.destiny.domain.model.PopularDestination
import com.viznu.destiny.domain.model.SavedTripBookmark
import com.viznu.destiny.domain.model.ShoppingRecommendation
import com.viznu.destiny.domain.model.SurpriseRecommendation
import com.viznu.destiny.domain.model.TravelInterest
import com.viznu.destiny.domain.model.TravelTip
import com.viznu.destiny.ui.components.DestinyCard
import com.viznu.destiny.ui.components.DestinyPrimaryButton

@Composable
fun DestinationSearch(
    onSearchDestination: (String) -> Unit,
    onAskAiClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var query by remember { mutableStateOf("") }
    val quickSuggestions = listOf("Goa", "Kerala", "Ooty", "Munnar", "Jaipur")

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = {
                    Text(
                        "Search Indian city, hill station, or destination...",
                        fontSize = 13.sp,
                        color = Color(0xFF71717A)
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = Color(0xFF27272A),
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow
                )
            )

            Box(
                modifier = Modifier
                    .height(52.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primary)
                    .clickable(enabled = query.isNotBlank()) {
                        onSearchDestination(query.trim())
                    }
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Go",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color(0xFF0A0012)
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            quickSuggestions.forEach { dest ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainer)
                        .border(1.dp, Color(0xFF27272A), RoundedCornerShape(999.dp))
                        .clickable { onSearchDestination(dest) }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = dest,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color(0xFF7C3AED).copy(alpha = 0.25f))
                    .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f), RoundedCornerShape(999.dp))
                    .clickable { onAskAiClick() }
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "Ask FINZO AI",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color(0xFFEDE9FE)
                )
            }
        }
    }
}

@Composable
fun DestinationCard(
    title: String,
    subtitle: String,
    tag: String,
    imageUrl: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .width(236.dp)
            .height(210.dp)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .clickable(onClick = onClick)
    ) {
        if (!imageUrl.isNullOrBlank()) {
            AsyncImage(
                model = imageUrl,
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primaryContainer,
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Explore,
                    contentDescription = title,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(36.dp)
                )
            }
        }

        // Bottom gradient scrim for high-contrast serif title
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color(0xFF0E1B1A).copy(alpha = 0.25f),
                            Color(0xFF0E1B1A).copy(alpha = 0.88f)
                        )
                    )
                )
        )

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp)
        ) {
            Text(
                text = tag,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.88f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun PopularDestinationCardsCarousel(
    destinations: List<PopularDestination>,
    onExploreDestination: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (destinations.isEmpty()) return
    val pagerState = rememberPagerState(pageCount = { destinations.size })

    LaunchedEffect(pagerState, destinations.size) {
        if (destinations.size > 1) {
            while (true) {
                kotlinx.coroutines.delay(3800L)
                if (!pagerState.isScrollInProgress) {
                    val nextPage = (pagerState.currentPage + 1) % destinations.size
                    pagerState.animateScrollToPage(
                        page = nextPage,
                        animationSpec = tween(durationMillis = 650)
                    )
                }
            }
        }
    }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Popular Destinations",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(end = 36.dp),
            pageSpacing = 12.dp,
            modifier = Modifier.fillMaxWidth()
        ) { page ->
            val item = destinations[page]
            val context = LocalContext.current
            var imageUrl by remember(item.name) { mutableStateOf<String?>(null) }
            LaunchedEffect(item.name) {
                imageUrl = DestinationImageService.fetchRealImageUrl(context, item.name)
            }
            val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction)

            DestinationCard(
                title = "${item.name}, ${item.countryOrRegion}",
                subtitle = item.shortDescription,
                tag = item.highlightTag,
                imageUrl = imageUrl,
                onClick = { onExploreDestination(item.name) },
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        val absOffset = pageOffset.absoluteValue.coerceIn(0f, 1f)
                        rotationY = pageOffset.coerceIn(-1f, 1f) * -16f
                        cameraDistance = 12f * density
                        scaleY = lerp(0.91f, 1f, 1f - absOffset)
                        alpha = lerp(0.75f, 1f, 1f - absOffset)
                    }
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            repeat(destinations.size) { idx ->
                val active = pagerState.currentPage == idx
                Box(
                    modifier = Modifier
                        .padding(horizontal = 3.dp)
                        .size(if (active) 8.dp else 6.dp)
                        .clip(CircleShape)
                        .background(
                            if (active) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outlineVariant
                        )
                )
            }
        }
    }
}

@Composable
fun StartYourJourneySection(
    onExploreDestination: (String) -> Unit,
    onPlanTripClick: () -> Unit,
    onAskAiClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF1A1333), MaterialTheme.colorScheme.surfaceContainerLow)
                )
            )
            .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "WHERE WOULD YOU LIKE TO GO?",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Start Your Journey",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Your next adventure begins here.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            DestinyPrimaryButton(
                text = "Plan Your Trip",
                onClick = onPlanTripClick
            )
            DestinationSearch(
                onSearchDestination = onExploreDestination,
                onAskAiClick = onAskAiClick
            )
        }
    }
}

@Composable
fun ActiveTripHeader(
    state: ActiveDestinationTripState,
    onEditDestination: (String) -> Unit,
    onCancelTripConfirmed: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showCancelDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var editedDest by remember(state.destination) { mutableStateOf(state.destination) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF1E1438), MaterialTheme.colorScheme.surfaceContainerLow)
                )
            )
            .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "YOUR NEXT ADVENTURE",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                    color = MaterialTheme.colorScheme.primary
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color(0xFF065F46).copy(alpha = 0.45f))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "ACTIVE PERSONALIZATION",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = Color(0xFF34D399)
                    )
                }
            }

            Text(
                text = "Destination: ${state.destination}",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )

            if (state.startDate.isNotBlank() || state.endDate.isNotBlank()) {
                Text(
                    text = "Dates: ${state.startDate} – ${state.endDate}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainer)
                        .border(1.dp, Color(0xFF3F3F46), RoundedCornerShape(10.dp))
                        .clickable { showEditDialog = true }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Edit Trip",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF3B1111).copy(alpha = 0.6f))
                        .border(1.dp, Color(0xFFEF4444).copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                        .clickable { showCancelDialog = true }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "Cancel Trip",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFFCA5A5)
                    )
                }
            }
        }
    }

    if (showCancelDialog) {
        AlertDialog(
            onDismissRequest = { showCancelDialog = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            title = { Text("Cancel Trip", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Are you sure you want to cancel this trip? Your saved trip history will be kept.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showCancelDialog = false
                        onCancelTripConfirmed()
                    }
                ) {
                    Text("Cancel Trip", color = Color(0xFFEF4444), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCancelDialog = false }) {
                    Text("Keep Trip", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showEditDialog) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            title = { Text("Change Destination", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = editedDest,
                    onValueChange = { editedDest = it },
                    label = { Text("Destination") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = Color(0xFF27272A),
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (editedDest.isNotBlank()) {
                            showEditDialog = false
                            onEditDestination(editedDest.trim())
                        }
                    }
                ) {
                    Text("Update", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("Close", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }
}

@Composable
fun DestinationCarousel(
    destination: String,
    items: List<DestinationPlaceItem>,
    onSelectItem: (DestinationPlaceItem) -> Unit,
    topOverlayClearance: Dp = 68.dp,
    modifier: Modifier = Modifier
) {
    if (items.isEmpty()) return
    val pagerState = rememberPagerState(pageCount = { items.size })
    val pagerContext = LocalContext.current

    // Live auto-advance movement for the Hero Carousel (pauses whenever the user is dragging/swiping)
    LaunchedEffect(pagerState, items.size) {
        if (items.size > 1) {
            while (true) {
                kotlinx.coroutines.delay(3500L)
                if (!pagerState.isScrollInProgress) {
                    val nextPage = (pagerState.currentPage + 1) % items.size
                    pagerState.animateScrollToPage(
                        page = nextPage,
                        animationSpec = tween(durationMillis = 650)
                    )
                }
            }
        }
    }

    // Eagerly preload all carousel images into Coil disk/memory cache for instant swiping
    LaunchedEffect(items, destination) {
        val loader = coil.ImageLoader(pagerContext)
        items.forEach { item ->
            val url = item.imageUrl
            if (!url.isNullOrBlank()) {
                loader.enqueue(
                    coil.request.ImageRequest.Builder(pagerContext)
                        .data(url)
                        .build()
                )
            }
        }
    }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 16.dp),
            pageSpacing = 14.dp,
            modifier = Modifier.fillMaxWidth()
        ) { page ->
            val place = items[page]
            val context = LocalContext.current
            var resolvedImageUrl by remember(place.name, place.imageUrl, destination) {
                mutableStateOf(place.imageUrl)
            }
            LaunchedEffect(place.name, place.imageUrl, destination) {
                if (resolvedImageUrl.isNullOrBlank()) {
                    resolvedImageUrl = DestinationImageService.fetchRealImageUrl(context, place.name, destination)
                }
            }
            val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction)
            val absOffset = pageOffset.absoluteValue.coerceIn(0f, 1f)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp)
                    .graphicsLayer {
                        rotationY = pageOffset.coerceIn(-1f, 1f) * -22f
                        cameraDistance = 16f * density
                        val scale = lerp(0.88f, 1f, 1f - absOffset)
                        scaleX = scale
                        scaleY = scale
                        alpha = lerp(0.68f, 1f, 1f - absOffset)
                    }
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    .clickable { onSelectItem(place) }
            ) {
                if (!resolvedImageUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = resolvedImageUrl,
                        contentDescription = place.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                // Subtle parallax shift on image while turning page
                                translationX = pageOffset * -32f
                                scaleX = 1.08f
                                scaleY = 1.08f
                            }
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.primaryContainer,
                                        MaterialTheme.colorScheme.secondaryContainer
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Explore,
                            contentDescription = place.name,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(48.dp)
                        )
                    }
                }

                // Top + Bottom editorial gradient scrims
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFF0E1B1A).copy(alpha = 0.42f),
                                    Color.Transparent,
                                    Color(0xFF0E1B1A).copy(alpha = 0.35f),
                                    Color(0xFF0E1B1A).copy(alpha = 0.92f)
                                )
                            )
                        )
                )

                // Category badge + Counter positioned cleanly BELOW the floating pills
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = topOverlayClearance, start = 16.dp, end = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
                    ) {
                        Text(
                            text = "${place.category.uppercase()} • $destination",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color.Black.copy(alpha = 0.48f)
                    ) {
                        Text(
                            text = "${page + 1} / ${items.size}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                // Bottom hero title & description
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = place.name,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = place.shortDescription,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.9f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Animated width page indicator pills
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(items.size) { idx ->
                val active = pagerState.currentPage == idx
                Box(
                    modifier = Modifier
                        .padding(horizontal = 3.dp)
                        .width(if (active) 20.dp else 6.dp)
                        .height(6.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            if (active) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outlineVariant
                        )
                )
            }
        }
    }
}

@Composable
fun WeatherCard(
    weather: LiveDestinationWeather?,
    reduceMotion: Boolean = false,
    modifier: Modifier = Modifier
) {
    if (weather == null) return
    var expanded by remember { mutableStateOf(false) }

    val transition = rememberInfiniteTransition(label = "WeatherAnim")
    val animPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "WeatherPhase"
    )

    DestinyCard(
        onClick = { expanded = !expanded },
        modifier = modifier,
        backgroundColor = MaterialTheme.colorScheme.surfaceContainerLow,
        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = if (expanded) 0.45f else 0.25f)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Compact animated weather icon
                    WeatherConditionCanvas(
                        condition = weather.condition,
                        phase = if (reduceMotion) 0.25f else animPhase,
                        modifier = Modifier.size(34.dp)
                    )
                    Column {
                        Text(
                            text = "${weather.location} • ${weather.currentTemp}°C",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${weather.condition} • Tap for forecast",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = "Expand Weather",
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Humidity: ${weather.humidityPct}%  •  Wind: ${weather.windSpeedKm} km/h  •  Rain: ${weather.rainProbability}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (weather.forecastSummary.isNotEmpty()) {
                        Text(
                            text = weather.forecastSummary.joinToString("\n"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = weather.travelSuggestion,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF34D399)
                    )
                    Text(
                        text = "Source: ${weather.source}",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = Color(0xFF71717A)
                    )
                }
            }
        }
    }
}

@Composable
private fun WeatherConditionCanvas(
    condition: String,
    phase: Float,
    modifier: Modifier = Modifier
) {
    val lower = condition.lowercase()
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.5f

        when {
            lower.contains("rain") || lower.contains("shower") || lower.contains("storm") -> {
                // Cloud + falling raindrops
                drawCircle(Color(0xFF94A3B8), radius = w * 0.22f, center = Offset(cx - w * 0.1f, cy - h * 0.1f))
                drawCircle(Color(0xFFCBD5E1), radius = w * 0.24f, center = Offset(cx + w * 0.12f, cy - h * 0.12f))
                for (i in 0..2) {
                    val dropY = ((phase + i * 0.33f) % 1f) * (h * 0.45f) + h * 0.45f
                    val dropX = cx - w * 0.16f + i * (w * 0.16f)
                    drawLine(
                        color = Color(0xFF38BDF8),
                        start = Offset(dropX, dropY),
                        end = Offset(dropX - 2f, dropY + h * 0.14f),
                        strokeWidth = 2.5f,
                        cap = StrokeCap.Round
                    )
                }
            }
            lower.contains("cloud") || lower.contains("mist") || lower.contains("fog") -> {
                val shift = (sin(phase * 2 * Math.PI) * w * 0.08).toFloat()
                drawCircle(Color(0xFF94A3B8), radius = w * 0.22f, center = Offset(cx - w * 0.1f + shift, cy))
                drawCircle(Color(0xFFE2E8F0), radius = w * 0.24f, center = Offset(cx + w * 0.12f + shift, cy - h * 0.04f))
            }
            else -> {
                // Sunny animated rays
                drawCircle(Color(0xFFFBBF24), radius = w * 0.22f, center = Offset(cx, cy))
                for (i in 0 until 8) {
                    val angle = (i * 45.0 + phase * 360.0) * Math.PI / 180.0
                    val sx = cx + (cos(angle) * w * 0.29f).toFloat()
                    val sy = cy + (sin(angle) * h * 0.29f).toFloat()
                    val ex = cx + (cos(angle) * w * 0.42f).toFloat()
                    val ey = cy + (sin(angle) * h * 0.42f).toFloat()
                    drawLine(Color(0xFFFDE047), Offset(sx, sy), Offset(ex, ey), strokeWidth = 2.2f, cap = StrokeCap.Round)
                }
            }
        }
    }
}

@Composable
fun FlamingoJourneyExperienceCard(
    destination: String,
    origin: String = "Start",
    reduceMotion: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("destiny_checkpoints_prefs", android.content.Context.MODE_PRIVATE) }
    val storageKey = remember(destination) { "cp_${destination.lowercase().replace(" ", "_")}" }

    val defaultCheckpoints = remember(origin, destination) {
        listOf(origin.ifBlank { "Start" }, "Highway Stop", "Scenic Point", "Local Market", destination)
    }

    var checkpoints by remember(destination) {
        val saved = prefs.getString(storageKey, null)
        val initial = if (!saved.isNullOrBlank()) {
            saved.split("|").takeIf { it.size == 5 } ?: defaultCheckpoints
        } else {
            defaultCheckpoints
        }
        mutableStateOf(initial)
    }

    var activeCheckpoint by remember { mutableIntStateOf(1) }
    var showEditDialog by remember { mutableStateOf(false) }

    DestinyCard(
        modifier = modifier,
        backgroundColor = Color(0xFF141124),
        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FinzoMascot(
                        size = 46.dp,
                        mood = if (activeCheckpoint >= checkpoints.lastIndex) FinzoMood.CELEBRATING else if (reduceMotion) FinzoMood.NORMAL else FinzoMood.FOCUSED
                    )
                    Column {
                        Text(
                            text = "Flamingo Journey Checkpoints",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (activeCheckpoint >= checkpoints.lastIndex) {
                                "Arrived at ${checkpoints.last()}!"
                            } else {
                                "Next: ${checkpoints[(activeCheckpoint + 1).coerceAtMost(checkpoints.lastIndex)]}"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF34D399)
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { showEditDialog = true }, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Edit, contentDescription = "Customize Checkpoints", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                    }
                    TextButton(
                        onClick = {
                            activeCheckpoint = (activeCheckpoint + 1) % checkpoints.size
                        }
                    ) {
                        Text("Advance →", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                    }
                }
            }

            // Checkpoint progression track (tap any checkpoint to jump or customize)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                checkpoints.forEachIndexed { index, label ->
                    val reached = index <= activeCheckpoint
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { activeCheckpoint = index }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(if (index == activeCheckpoint) 14.dp else 10.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        index == activeCheckpoint -> Color(0xFFF472B6)
                                        reached -> Color(0xFF34D399)
                                        else -> Color(0xFF27272A)
                                    }
                                )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = if (reached) MaterialTheme.colorScheme.onSurface else Color(0xFF71717A),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }

    if (showEditDialog) {
        var cp0 by remember { mutableStateOf(checkpoints[0]) }
        var cp1 by remember { mutableStateOf(checkpoints[1]) }
        var cp2 by remember { mutableStateOf(checkpoints[2]) }
        var cp3 by remember { mutableStateOf(checkpoints[3]) }
        var cp4 by remember { mutableStateOf(checkpoints[4]) }

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            title = { Text("Customize Checkpoints", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = cp0, onValueChange = { cp0 = it }, label = { Text("Start Point") }, singleLine = true)
                    OutlinedTextField(value = cp1, onValueChange = { cp1 = it }, label = { Text("Checkpoint 1") }, singleLine = true)
                    OutlinedTextField(value = cp2, onValueChange = { cp2 = it }, label = { Text("Checkpoint 2") }, singleLine = true)
                    OutlinedTextField(value = cp3, onValueChange = { cp3 = it }, label = { Text("Checkpoint 3") }, singleLine = true)
                    OutlinedTextField(value = cp4, onValueChange = { cp4 = it }, label = { Text("Final Destination") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val updated = listOf(
                            cp0.ifBlank { defaultCheckpoints[0] },
                            cp1.ifBlank { defaultCheckpoints[1] },
                            cp2.ifBlank { defaultCheckpoints[2] },
                            cp3.ifBlank { defaultCheckpoints[3] },
                            cp4.ifBlank { defaultCheckpoints[4] }
                        )
                        checkpoints = updated
                        prefs.edit().putString(storageKey, updated.joinToString("|")).apply()
                        showEditDialog = false
                    }
                ) { Text("Save", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) { Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant) }
            }
        )
    }
}

@Composable
fun CustomizeInterestsBar(
    selected: List<TravelInterest>,
    onToggleInterest: (TravelInterest) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Customize My Experience",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(TravelInterest.entries) { interest ->
                val isSelected = interest in selected
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceContainerLow
                        )
                        .border(
                            1.dp,
                            if (isSelected) MaterialTheme.colorScheme.primary else Color(0xFF27272A),
                            RoundedCornerShape(999.dp)
                        )
                        .clickable { onToggleInterest(interest) }
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = interest.displayName,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) Color(0xFFEDE9FE) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun FoodRecommendationSection(
    items: List<FoodRecommendation>,
    bookmarkedTitles: Set<String>,
    onToggleBookmark: (FoodRecommendation) -> Unit,
    modifier: Modifier = Modifier
) {
    if (items.isEmpty()) return
    var vegOnly by remember { mutableStateOf(false) }
    var expanded by remember { mutableStateOf(false) }
    val filtered = if (vegOnly) items.filter { it.isVegetarian } else items
    val shown = if (expanded) filtered else filtered.take(4)

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Taste the Destination",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (vegOnly) Color(0xFF065F46).copy(alpha = 0.45f) else MaterialTheme.colorScheme.surfaceContainer)
                    .border(
                        1.dp,
                        if (vegOnly) Color(0xFF34D399) else Color(0xFF27272A),
                        RoundedCornerShape(999.dp)
                    )
                    .clickable { vegOnly = !vegOnly }
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Text(
                    text = if (vegOnly) "Veg Only ✓" else "All Food",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (vegOnly) Color(0xFF34D399) else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(shown, key = { it.id }) { food ->
                val isSaved = food.name in bookmarkedTitles
                Column(
                    modifier = Modifier
                        .width(220.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                        .border(1.dp, Color(0xFF27272A), RoundedCornerShape(14.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Restaurant,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = food.category.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(
                            onClick = { onToggleBookmark(food) },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = "Save",
                                tint = if (isSaved) Color(0xFF34D399) else Color(0xFF71717A),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    val foodContext = LocalContext.current
                    var foodImgUrl by remember(food.name) { mutableStateOf<String?>(null) }
                    LaunchedEffect(food.name) {
                        foodImgUrl = DestinationImageService.fetchRealImageUrl(foodContext, food.name)
                            ?: DestinationImageService.fetchRealImageUrl(foodContext, "${food.name} ${food.location}")
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(92.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainer)
                    ) {
                        if (!foodImgUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = foodImgUrl,
                                contentDescription = food.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Restaurant,
                                contentDescription = food.name,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(26.dp).align(Alignment.Center)
                            )
                        }
                    }

                    Text(
                        text = food.name,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = food.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Why famous: ${food.whyFamous}",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = food.location,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = Color(0xFF71717A),
                            maxLines = 1
                        )
                        if (!food.priceRange.isNullOrBlank()) {
                            Text(
                                text = food.priceRange,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = Color(0xFF34D399)
                            )
                        }
                    }
                }
            }
        }

        if (filtered.size > 4) {
            TextButton(onClick = { expanded = !expanded }) {
                Text(
                    text = if (expanded) "Show Less" else "Explore More Food →",
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun FamousPlacesSection(
    destination: String,
    items: List<DestinationPlaceItem>,
    bookmarkedTitles: Set<String>,
    onToggleBookmark: (DestinationPlaceItem) -> Unit,
    onSelectItem: (DestinationPlaceItem) -> Unit,
    modifier: Modifier = Modifier
) {
    if (items.isEmpty()) return
    val context = LocalContext.current
    var expanded by remember { mutableStateOf(false) }
    val shown = if (expanded) items else items.take(4)

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Places You Shouldn't Miss",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )

        shown.forEach { place ->
            val isSaved = place.name in bookmarkedTitles
            DestinyCard(
                onClick = { onSelectItem(place) },
                backgroundColor = MaterialTheme.colorScheme.surfaceContainerLow,
                borderColor = Color(0xFF27272A)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = place.category.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (place.isVerified) {
                                Icon(
                                    imageVector = Icons.Default.Verified,
                                    contentDescription = "Verified",
                                    tint = Color(0xFF34D399),
                                    modifier = Modifier.size(13.dp)
                                )
                            } else {
                                Text(
                                    text = "• AI-Suggested",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                    color = Color(0xFF71717A)
                                )
                            }
                        }

                        IconButton(
                            onClick = { onToggleBookmark(place) },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = "Save",
                                tint = if (isSaved) Color(0xFF34D399) else Color(0xFF71717A),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Text(
                        text = place.name,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = place.shortDescription,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    val meta = listOfNotNull(
                        place.distance?.let { "Dist: $it" },
                        place.openingHours?.let { "Hours: $it" },
                        place.entryFee?.let { "Fee: $it" },
                        place.bestTimeToVisit?.let { "Best: $it" }
                    )
                    if (meta.isNotEmpty()) {
                        Text(
                            text = meta.joinToString(" • "),
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainer)
                                .border(1.dp, Color(0xFF27272A), RoundedCornerShape(8.dp))
                                .clickable {
                                    val encodedQuery = Uri.encode("${place.name}, $destination")
                                    val geoUri = Uri.parse("geo:0,0?q=$encodedQuery")
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, geoUri))
                                    }.onFailure {
                                        val webUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=$encodedQuery")
                                        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, webUri)) }
                                    }
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = Color(0xFF34D399),
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Open on Map",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Text(
                            text = "Explore →",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        if (items.size > 4) {
            TextButton(onClick = { expanded = !expanded }) {
                Text(
                    text = if (expanded) "Show Less" else "Explore More Places →",
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun ShoppingRecommendationSection(
    items: List<ShoppingRecommendation>,
    bookmarkedTitles: Set<String>,
    onToggleBookmark: (ShoppingRecommendation) -> Unit,
    modifier: Modifier = Modifier
) {
    if (items.isEmpty()) return
    var expanded by remember { mutableStateOf(false) }
    val shown = if (expanded) items else items.take(4)

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Shopping & Souvenirs",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(shown, key = { it.id }) { shop ->
                val isSaved = shop.itemName in bookmarkedTitles
                Column(
                    modifier = Modifier
                        .width(215.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                        .border(1.dp, Color(0xFF27272A), RoundedCornerShape(14.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.ShoppingBag,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        IconButton(
                            onClick = { onToggleBookmark(shop) },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = "Save",
                                tint = if (isSaved) Color(0xFF34D399) else Color(0xFF71717A),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Text(
                        text = shop.itemName,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = shop.whyFamous,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Where: ${shop.markets}",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 2
                    )
                    if (!shop.priceRange.isNullOrBlank()) {
                        Text(
                            text = shop.priceRange,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF34D399)
                        )
                    }
                }
            }
        }

        if (items.size > 4) {
            TextButton(onClick = { expanded = !expanded }) {
                Text(
                    text = if (expanded) "Show Less" else "Explore More Shopping →",
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun DestinationUpdatesSection(
    destination: String,
    updates: List<DestinationUpdate>,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "What's Happening Around You?",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
        if (updates.isEmpty()) {
            DestinyCard(backgroundColor = MaterialTheme.colorScheme.surfaceContainerLow, borderColor = Color(0xFF27272A)) {
                Text(
                    text = "No verified live events or advisories are currently reported for $destination.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            updates.forEach { upd ->
                DestinyCard(backgroundColor = MaterialTheme.colorScheme.surfaceContainerLow, borderColor = Color(0xFF27272A)) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = upd.title,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = upd.summary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        val meta = listOfNotNull(upd.date, upd.source)
                        if (meta.isNotEmpty()) {
                            Text(
                                text = meta.joinToString(" • "),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = Color(0xFF34D399)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MiniItinerarySection(
    slots: List<MiniItinerarySlot>,
    onRegenerate: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (slots.isEmpty()) return
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Your Day, Your Adventure",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            IconButton(onClick = onRegenerate) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Regenerate",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        slots.forEach { slot ->
            DestinyCard(backgroundColor = MaterialTheme.colorScheme.surfaceContainerLow, borderColor = Color(0xFF27272A)) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "${slot.slot.uppercase()} • ${slot.category.uppercase()}",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = slot.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = slot.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun SurpriseMeCard(
    destination: String,
    surprise: SurpriseRecommendation?,
    isLoading: Boolean,
    onSurpriseClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF1B1233), MaterialTheme.colorScheme.surfaceContainerLow)
                )
            )
            .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Surprise Me!",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Discover a hidden gem or unique experience in $destination",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primary)
                        .clickable(enabled = !isLoading) { onSurpriseClick() }
                        .padding(horizontal = 12.dp, vertical = 9.dp)
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = Color(0xFF0A0012),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = Color(0xFF0A0012),
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Surprise",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFF0A0012)
                            )
                        }
                    }
                }
            }

            if (surprise != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainer)
                        .border(1.dp, Color(0xFF27272A), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = surprise.category.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = Color(0xFF34D399)
                        )
                        Text(
                            text = surprise.title,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = surprise.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (surprise.whySpecial.isNotBlank()) {
                            Text(
                                text = surprise.whySpecial,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SmartTravelTipsSection(
    tips: List<TravelTip>,
    modifier: Modifier = Modifier
) {
    if (tips.isEmpty()) return
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Smart Travel Tips",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
        tips.forEach { t ->
            DestinyCard(backgroundColor = MaterialTheme.colorScheme.surfaceContainerLow, borderColor = Color(0xFF27272A)) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = t.category.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = t.tip,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
fun SavedBookmarksSection(
    bookmarks: List<SavedTripBookmark>,
    destination: String,
    modifier: Modifier = Modifier
) {
    val relevant = bookmarks.filter { it.destination.equals(destination, ignoreCase = true) }
    if (relevant.isEmpty()) return
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Saved to My Trip (${relevant.size})",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(relevant, key = { it.id }) { item ->
                Column(
                    modifier = Modifier
                        .width(175.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                        .border(1.dp, Color(0xFF34D399).copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = item.category.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = Color(0xFF34D399)
                    )
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = item.subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun PlaceDetailDialog(
    place: DestinationPlaceItem,
    destination: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = place.category.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Text(
                    text = place.name,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = place.shortDescription,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                listOfNotNull(
                    place.distance?.let { "Distance: $it" },
                    place.openingHours?.let { "Opening Hours: $it" },
                    place.entryFee?.let { "Entry Fee: $it" },
                    place.bestTimeToVisit?.let { "Best Time: $it" }
                ).forEach { detail ->
                    Text(text = detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }
                Spacer(modifier = Modifier.height(4.dp))
                DestinyPrimaryButton(
                    text = "Open on Interactive Map",
                    onClick = {
                        val encodedQuery = Uri.encode("${place.name}, $destination")
                        val geoUri = Uri.parse("geo:0,0?q=$encodedQuery")
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, geoUri))
                        }.onFailure {
                            val webUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=$encodedQuery")
                            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, webUri)) }
                        }
                    }
                )
            }
        }
    }
}
