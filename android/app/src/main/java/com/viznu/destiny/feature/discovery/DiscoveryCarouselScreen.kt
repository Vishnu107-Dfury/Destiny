package com.viznu.destiny.feature.discovery

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.viznu.destiny.domain.model.DestinationHighlight
import com.viznu.destiny.domain.model.DestinationPersonalizationBundle
import com.viznu.destiny.domain.model.DiscoveryCategory
import com.viznu.destiny.ui.components.DestinyCard
import com.viznu.destiny.ui.components.DestinyEmptyState
import com.viznu.destiny.ui.components.DestinyTopAppBar
import com.viznu.destiny.ui.components.FinzoMascot
import com.viznu.destiny.ui.components.FinzoMood
import com.viznu.destiny.ui.theme.DestinyTheme

/**
 * Screen 20: Destination Discovery Carousel
 * Displays curated India local culture across tabs (Places, Food, Shopping, Experiences)
 * backed by both trip highlights and live DestinationPersonalizationBundle photos & recommendations.
 */
@Composable
fun DiscoveryCarouselScreen(
    destination: String,
    highlights: List<DestinationHighlight>,
    bundle: DestinationPersonalizationBundle? = null,
    isLoading: Boolean = false,
    onRefreshDiscovery: () -> Unit = {},
    onAddToItinerary: (DestinationHighlight) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategoryIndex by remember { mutableIntStateOf(0) }
    val categories = DiscoveryCategory.entries.toTypedArray()
    val activeCategory = categories[selectedCategoryIndex]
    val addedHighlightIds = remember { mutableStateListOf<String>() }

    // Merge stored Room highlights with live India-curated DestinationPersonalizationBundle items
    val mergedHighlights = remember(highlights, bundle, destination) {
        val result = highlights.toMutableList()
        val existingNames = result.map { it.name.trim().lowercase() }.toMutableSet()

        if (bundle != null) {
            val allLivePlaces = (bundle.carousel + bundle.places).distinctBy { it.name.trim().lowercase() }
            allLivePlaces.forEach { place ->
                if (existingNames.add(place.name.trim().lowercase())) {
                    result.add(
                        DestinationHighlight(
                            id = "live_place_${place.id}",
                            destination = destination,
                            name = place.name,
                            description = place.shortDescription.ifBlank { place.location },
                            whyFamous = place.distance?.let { "$it • ${place.category}" }
                                ?: "${place.category} in $destination",
                            approxPrice = place.entryFee,
                            category = DiscoveryCategory.PLACES,
                            imageUrl = place.imageUrl
                        )
                    )
                }
            }

            val fallbackPlaceImage = allLivePlaces.firstOrNull { !it.imageUrl.isNullOrBlank() }?.imageUrl
            bundle.food.forEachIndexed { idx, dish ->
                if (existingNames.add(dish.name.trim().lowercase())) {
                    result.add(
                        DestinationHighlight(
                            id = "live_food_${dish.id}_$idx",
                            destination = destination,
                            name = dish.name,
                            description = dish.description.ifBlank { dish.location },
                            whyFamous = dish.whyFamous.ifBlank { "Local specialty in $destination" },
                            approxPrice = dish.priceRange,
                            category = DiscoveryCategory.FOOD,
                            imageUrl = fallbackPlaceImage
                        )
                    )
                }
            }

            bundle.shopping.forEachIndexed { idx, shop ->
                if (existingNames.add(shop.itemName.trim().lowercase())) {
                    result.add(
                        DestinationHighlight(
                            id = "live_shop_${shop.id}_$idx",
                            destination = destination,
                            name = shop.itemName,
                            description = "Available at ${shop.markets}",
                            whyFamous = shop.whyFamous,
                            approxPrice = shop.priceRange,
                            category = DiscoveryCategory.SHOPPING,
                            imageUrl = fallbackPlaceImage
                        )
                    )
                }
            }

            bundle.miniItinerary.forEachIndexed { idx, slot ->
                if (existingNames.add(slot.title.trim().lowercase())) {
                    val matchedPlaceImg = allLivePlaces.getOrNull(idx)?.imageUrl ?: fallbackPlaceImage
                    result.add(
                        DestinationHighlight(
                            id = "live_exp_${idx}_${slot.slot}",
                            destination = destination,
                            name = slot.title,
                            description = slot.description,
                            whyFamous = "${slot.slot} experience • ${slot.category}",
                            approxPrice = null,
                            category = DiscoveryCategory.EXPERIENCES,
                            imageUrl = matchedPlaceImg
                        )
                    )
                }
            }
        }
        result
    }

    val activeHighlights = remember(mergedHighlights, activeCategory) {
        mergedHighlights.filter { it.category == activeCategory }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            DestinyTopAppBar(
                title = "Discover $destination",
                onBackClick = onBackClick,
                actions = {
                    IconButton(onClick = onRefreshDiscovery, modifier = Modifier.size(48.dp)) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh discovery items",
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
                .verticalScroll(rememberScrollState())
        ) {
            TabRow(
                selectedTabIndex = selectedCategoryIndex,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.fillMaxWidth()
            ) {
                categories.forEachIndexed { index, cat ->
                    Tab(
                        selected = selectedCategoryIndex == index,
                        onClick = { selectedCategoryIndex = index },
                        text = {
                            Text(
                                text = cat.displayName.split(" ").lastOrNull() ?: cat.displayName,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (selectedCategoryIndex == index) FontWeight.Bold else FontWeight.Medium
                                )
                            )
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = activeCategory.displayName,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp
                        ),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Curated Indian highlights for $destination (${activeHighlights.size})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                FinzoMascot(
                    size = 46.dp,
                    mood = when (activeCategory) {
                        DiscoveryCategory.FOOD -> FinzoMood.EXCITED
                        DiscoveryCategory.PLACES -> FinzoMood.CURIOUS
                        DiscoveryCategory.SHOPPING -> FinzoMood.CELEBRATING
                        DiscoveryCategory.EXPERIENCES -> FinzoMood.SUNNY
                    }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (isLoading && activeHighlights.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        Text(
                            text = "Loading real photos & local highlights...",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else if (activeHighlights.isEmpty()) {
                Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                    DestinyEmptyState(
                        title = "No ${activeCategory.displayName.lowercase()} loaded yet",
                        description = "Tap below to fetch live curated spots and photos for $destination.",
                        buttonText = "Load Live Discovery",
                        onButtonClick = onRefreshDiscovery
                    )
                }
            } else {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(activeHighlights, key = { it.id }) { item ->
                        val isAdded = addedHighlightIds.contains(item.id)
                        DestinationCard(
                            item = item,
                            isAdded = isAdded,
                            onAddClick = {
                                if (!isAdded) {
                                    addedHighlightIds.add(item.id)
                                    onAddToItinerary(item)
                                }
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            DestinyCard(
                modifier = Modifier.padding(horizontal = 20.dp)
            ) {
                Column {
                    Text(
                        text = "Why ${activeCategory.displayName} Matter",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = when (activeCategory) {
                            DiscoveryCategory.PLACES -> "Explore iconic Indian landmarks, temples, beaches, and scenic viewpoints around $destination."
                            DiscoveryCategory.FOOD -> "Discover authentic local cuisine, street food favorites, and regional Indian specialties."
                            DiscoveryCategory.SHOPPING -> "Browse traditional crafts, local bazaars, and authentic regional souvenirs."
                            DiscoveryCategory.EXPERIENCES -> "Find memorable local tours, heritage walks, and cultural experiences."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(36.dp))
        }
    }
}

@Composable
private fun DestinationCard(
    item: DestinationHighlight,
    isAdded: Boolean,
    onAddClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 2.dp,
        modifier = Modifier
            .width(290.dp)
            .clip(RoundedCornerShape(18.dp))
    ) {
        Column {
            // Photo Header (Coil AsyncImage with category fallback)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when (item.category) {
                        DiscoveryCategory.PLACES -> Icons.Default.Place
                        DiscoveryCategory.FOOD -> Icons.Default.Fastfood
                        DiscoveryCategory.SHOPPING -> Icons.Default.ShoppingBag
                        DiscoveryCategory.EXPERIENCES -> Icons.Default.Explore
                    },
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                    modifier = Modifier.size(44.dp)
                )
                if (!item.imageUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = item.imageUrl,
                        contentDescription = item.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.55f))
                            )
                        )
                )
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color.Black.copy(alpha = 0.55f),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                ) {
                    Text(
                        text = item.category.displayName.split(" ").lastOrNull() ?: item.category.displayName,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = item.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f)
                ) {
                    Text(
                        text = "★ ${item.whyFamous}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (!item.approxPrice.isNullOrBlank()) {
                    Text(
                        text = "Approx. Price: ${item.approxPrice}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }

                Button(
                    onClick = onAddClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isAdded) Color(0xFF16A34A) else MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                ) {
                    Icon(
                        imageVector = if (isAdded) Icons.Default.Check else Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isAdded) "Added to Itinerary" else "Add to Itinerary",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DiscoveryCarouselPreview() {
    DestinyTheme {
        DiscoveryCarouselScreen(
            destination = "Chennai",
            highlights = listOf(
                DestinationHighlight(
                    id = "1",
                    destination = "Chennai",
                    name = "Marina Beach",
                    description = "Longest urban beach along the Bay of Bengal in India.",
                    whyFamous = "Famous sunrise promenade & statues",
                    category = DiscoveryCategory.PLACES
                )
            ),
            onAddToItinerary = {},
            onBackClick = {}
        )
    }
}
