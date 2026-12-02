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
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.viznu.destiny.data.remote.DestinationImageService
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
                            imageUrl = null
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
                            imageUrl = null
                        )
                    )
                }
            }

            bundle.miniItinerary.forEachIndexed { idx, slot ->
                if (existingNames.add(slot.title.trim().lowercase())) {
                    result.add(
                        DestinationHighlight(
                            id = "live_exp_${idx}_${slot.slot}",
                            destination = destination,
                            name = slot.title,
                            description = slot.description,
                            whyFamous = "${slot.slot} experience • ${slot.category}",
                            approxPrice = null,
                            category = DiscoveryCategory.EXPERIENCES,
                            imageUrl = null
                        )
                    )
                }
            }
        }

        // Guarantee Food, Shopping, and Experiences tabs always show destination-relevant content
        if (result.none { it.category == DiscoveryCategory.FOOD }) {
            val fallbackFoods = buildFallbackFoodCards(destination)
            fallbackFoods.forEach { if (existingNames.add(it.name.lowercase())) result.add(it) }
        }
        if (result.none { it.category == DiscoveryCategory.SHOPPING }) {
            val fallbackShops = buildFallbackShoppingCards(destination)
            fallbackShops.forEach { if (existingNames.add(it.name.lowercase())) result.add(it) }
        }
        if (result.none { it.category == DiscoveryCategory.EXPERIENCES }) {
            val firstPlaceImg = result.firstOrNull { it.category == DiscoveryCategory.PLACES && !it.imageUrl.isNullOrBlank() }?.imageUrl
            val fallbackExps = buildFallbackExperienceCards(destination, firstPlaceImg)
            fallbackExps.forEach { if (existingNames.add(it.name.lowercase())) result.add(it) }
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
                        text = when (activeCategory) {
                            DiscoveryCategory.PLACES -> "About Famous Places"
                            DiscoveryCategory.FOOD -> "About Local Cuisine"
                            DiscoveryCategory.SHOPPING -> "Local Shopping Guide"
                            DiscoveryCategory.EXPERIENCES -> "About Local Experiences"
                        },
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
    val context = LocalContext.current
    val resolvedImageUrl by produceState<String?>(initialValue = item.imageUrl, key1 = item.id, key2 = item.name) {
        if (value.isNullOrBlank()) {
            val queries = when (item.category) {
                DiscoveryCategory.FOOD -> listOf(
                    item.name,
                    item.name.split("&").first().trim(),
                    "Masala dosa",
                    "Indian thali"
                )
                DiscoveryCategory.SHOPPING -> {
                    val lower = item.name.lowercase()
                    when {
                        lower.contains("silk") || lower.contains("saree") -> listOf("Kanchipuram silk sari", "Sari", "Indian silk")
                        lower.contains("brass") || lower.contains("lamp") -> listOf("Diya oil lamp", "Brass lamp India")
                        lower.contains("coffee") || lower.contains("spice") -> listOf("Indian spices", "Filter coffee", "Cardamom India")
                        lower.contains("pottery") -> listOf("Blue pottery Jaipur", "Indian pottery")
                        else -> listOf(item.name, "Indian handicraft", "Handloom textile")
                    }
                }
                DiscoveryCategory.EXPERIENCES -> {
                    val city = item.destination.substringAfter(",", item.destination).trim()
                        .ifBlank { item.destination }
                    val lower = item.name.lowercase()
                    when {
                        lower.contains("food") || lower.contains("market") -> listOf("$city market", "Indian street food", "Bazaar India")
                        lower.contains("sunrise") || lower.contains("walk") -> listOf("Kapaleeshwarar Temple Chennai", "Marina Beach Chennai", "$city India landmark")
                        else -> listOf("Marina Beach Chennai", "India heritage temple", "$city India")
                    }
                }
                DiscoveryCategory.PLACES -> listOf(item.name, item.destination)
            }
            for (q in queries.distinct()) {
                val hit = DestinationImageService.fetchRealImageUrl(context, q, "")
                if (!hit.isNullOrBlank()) {
                    value = hit
                    break
                }
            }
        }
    }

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
            // Photo Header (Coil AsyncImage with live Wikimedia resolution)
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
                if (!resolvedImageUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = resolvedImageUrl,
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

private fun buildFallbackFoodCards(destination: String): List<DestinationHighlight> {
    val key = destination.lowercase()
    return when {
        key.contains("chennai") || key.contains("tamil") || key.contains("madurai") -> listOf(
            DestinationHighlight("fb_f1", destination, "Filter Coffee", "Aromatic South Indian brass-davara decoction coffee served piping hot.", "Signature morning ritual in $destination", "₹40–₹90", DiscoveryCategory.FOOD),
            DestinationHighlight("fb_f2", destination, "Masala Dosa", "Crisp golden fermented crepe served with lentil sambar & chutneys.", "Beloved tiffin classic", "₹90–₹180", DiscoveryCategory.FOOD),
            DestinationHighlight("fb_f3", destination, "Jigarthanda", "Chilled almond gum, sarsaparilla, and creamy reduced-milk dessert.", "Iconic Tamil cooler", "₹80–₹140", DiscoveryCategory.FOOD)
        )
        key.contains("jaipur") || key.contains("rajasthan") -> listOf(
            DestinationHighlight("fb_f1", destination, "Dal Baati Churma", "Traditional baked wheat balls with spiced lentil dal & sweet churma.", "Royal feast of Rajasthan", "₹220–₹420", DiscoveryCategory.FOOD),
            DestinationHighlight("fb_f2", destination, "Pyaaz Kachori", "Crispy pastry filled with caramelized spiced onions.", "Iconic bazaar snack", "₹40–₹80", DiscoveryCategory.FOOD)
        )
        else -> listOf(
            DestinationHighlight("fb_f1", destination, "Masala Dosa", "Crisp golden crepe served with hot sambar and coconut chutney.", "All-time favorite across $destination", "₹80–₹180", DiscoveryCategory.FOOD),
            DestinationHighlight("fb_f2", destination, "Indian Thali", "Balanced traditional platter with seasonal curries, breads, rice & sweet.", "Sample authentic local flavors", "₹180–₹350", DiscoveryCategory.FOOD),
            DestinationHighlight("fb_f3", destination, "Masala Chai", "Slow-simmered cardamom & ginger spiced tea in clay cups.", "Evening travel essential", "₹25–₹60", DiscoveryCategory.FOOD)
        )
    }
}

private fun buildFallbackShoppingCards(destination: String): List<DestinationHighlight> {
    val key = destination.lowercase()
    return when {
        key.contains("chennai") || key.contains("tamil") -> listOf(
            DestinationHighlight("fb_s1", destination, "Kanchipuram Silk", "Handwoven pure mulberry silk sarees & ethnic weaves from T. Nagar.", "Famous heritage textile of Tamil Nadu", "₹1,500–₹12,000", DiscoveryCategory.SHOPPING),
            DestinationHighlight("fb_s2", destination, "Brass Oil Lamps", "Hand-cast bronze lamps and temple crafts at Poompuhar & Mylapore.", "Timeless artisanal home decor", "₹450–₹3,500", DiscoveryCategory.SHOPPING),
            DestinationHighlight("fb_s3", destination, "Nilgiri Spices & Coffee", "Estate-roasted Peaberry coffee blends and aromatic spice packs.", "Local foodie souvenir", "₹250–₹800", DiscoveryCategory.SHOPPING)
        )
        else -> listOf(
            DestinationHighlight("fb_s1", destination, "Handloom Textiles", "Regional cotton and silk fabrics crafted by local Indian weavers.", "Authentic craft at $destination Bazaars", "₹400–₹3,000", DiscoveryCategory.SHOPPING),
            DestinationHighlight("fb_s2", destination, "Indian Spices", "Fragrant cardamom, pepper, and regional masala packs.", "Take home local flavors", "₹200–₹800", DiscoveryCategory.SHOPPING)
        )
    }
}

private fun buildFallbackExperienceCards(destination: String, fallbackImg: String?): List<DestinationHighlight> = listOf(
    DestinationHighlight("fb_e1", destination, "Morning Heritage Walk", "Explore historic temples, monuments, and bustling morning markets around $destination.", "Morning Experience • Best light", null, DiscoveryCategory.EXPERIENCES, fallbackImg),
    DestinationHighlight("fb_e2", destination, "Local Food & Bazaar Trail", "Taste street-side snacks, filter chai, and shop handcrafted regional souvenirs.", "Afternoon Experience • Culinary", "₹300–₹600", DiscoveryCategory.EXPERIENCES, fallbackImg),
    DestinationHighlight("fb_e3", destination, "Golden Hour Sightseeing", "Unwind along scenic waterfronts, viewpoints, or cultural precincts at sunset.", "Evening Experience • Scenic", null, DiscoveryCategory.EXPERIENCES, fallbackImg)
)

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
