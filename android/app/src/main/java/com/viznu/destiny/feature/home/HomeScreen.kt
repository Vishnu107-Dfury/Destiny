package com.viznu.destiny.feature.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import com.viznu.destiny.ui.components.StaticFlamingoBackground
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CardTravel
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Sos
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedButton
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.viznu.destiny.data.ai.FinzoUpdateAction
import com.viznu.destiny.data.auth.AuthService
import com.viznu.destiny.domain.model.DestinationPlaceItem
import com.viznu.destiny.domain.model.Expense
import com.viznu.destiny.domain.model.RouteCheckpoint
import com.viznu.destiny.domain.model.TravelMode
import com.viznu.destiny.domain.model.Trip
import com.viznu.destiny.domain.model.Wallet
import com.viznu.destiny.ui.components.CheckpointProgressCard
import com.viznu.destiny.ui.components.DestinyBirdLogo
import com.viznu.destiny.ui.components.DestinyBottomNav
import com.viznu.destiny.ui.components.DestinyCard
import com.viznu.destiny.ui.components.DestinyEmptyState
import com.viznu.destiny.ui.components.DestinyPrimaryButton
import com.viznu.destiny.ui.components.DestinyQuickActionPills
import com.viznu.destiny.ui.components.DestinyTopBar
import com.viznu.destiny.ui.components.FinzoMascot
import com.viznu.destiny.ui.components.FinzoMood
import com.viznu.destiny.ui.theme.DestinyRadii
import com.viznu.destiny.ui.theme.DestinySpacing
import com.viznu.destiny.ui.theme.DestinyTheme
import com.viznu.destiny.ui.theme.DestinyThemeTokens
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    userName: String = "Traveler",
    activeTrip: Trip?,
    wallet: Wallet?,
    expenses: List<Expense> = emptyList(),
    onCreateTripClick: (String) -> Unit,
    onAddExpenseClick: () -> Unit,
    onPlanTripClick: () -> Unit,
    onStartJourneyClick: () -> Unit,
    onTripClick: (String) -> Unit,
    onSeeAllActivityClick: () -> Unit,
    onOpenSharedExpenses: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onOpenExploreIndia: () -> Unit = {},
    onOpenTravelHistory: () -> Unit = {},
    onOpenTodoList: () -> Unit = {},
    onOpenBillsRecords: () -> Unit = {},
    onOpenEmergencySos: () -> Unit = {},
    onOpenAiChat: () -> Unit = {},
    onOpenGroupChat: () -> Unit = {},
    onLogoutClick: () -> Unit = {},
    onApplyFinzoUpdate: suspend (FinzoUpdateAction) -> Unit = {},
    personalizationViewModel: DestinationPersonalizationViewModel = viewModel(),
    checkpoints: List<RouteCheckpoint> = emptyList(),
    onOpenCheckpointsClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val listState = rememberLazyListState()
    val pState by personalizationViewModel.uiState.collectAsState()

    var showWeatherDialog by remember { mutableStateOf(false) }
    var showProfileDialog by remember { mutableStateOf(false) }
    var showFinzoChatbot by remember { mutableStateOf(false) }
    var showSavedDialog by remember { mutableStateOf(false) }
    var showHistoryDialog by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var showDeleteAccountConfirm by remember { mutableStateOf(false) }
    var deleteAccountError by remember { mutableStateOf<String?>(null) }
    var reduceMotion by remember { mutableStateOf(false) }
    var selectedPlaceDetail by remember { mutableStateOf<DestinationPlaceItem?>(null) }
    val context = LocalContext.current
    val langPrefs = remember { context.getSharedPreferences("destiny_prefs", android.content.Context.MODE_PRIVATE) }
    var selectedLanguage by remember {
        mutableStateOf(langPrefs.getString("selected_india_language", "English") ?: "English")
    }

    val currentUser = AuthService.currentUser
    val resolvedName = currentUser?.displayName?.takeIf { it.isNotBlank() }
        ?: currentUser?.email?.substringBefore("@")?.takeIf { it.isNotBlank() }
        ?: userName
    val liveWeather = pState.bundle?.weather ?: pState.standaloneWeather
    val topBarTemp = liveWeather?.let { "${it.currentTemp}°C" } ?: "--°C"
    val activeDestLabel = if (pState.activeTripState.isActive) {
        pState.activeTripState.destination
    } else {
        pState.bundle?.destination ?: (activeTrip?.destination ?: "India")
    }
    val bookmarkedTitles = remember(pState.bookmarks) {
        pState.bookmarks.map { it.title }.toSet()
    }

    LaunchedEffect(activeTrip?.destination) {
        val tripDest = activeTrip?.destination?.trim().orEmpty()
        if (tripDest.isNotBlank() &&
            (!pState.activeTripState.isActive || !pState.activeTripState.destination.equals(tripDest, ignoreCase = true))
        ) {
            personalizationViewModel.activateDestination(
                destination = tripDest,
                startDate = activeTrip?.startDate?.toString().orEmpty(),
                endDate = activeTrip?.endDate?.toString().orEmpty()
            )
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = MaterialTheme.colorScheme.surface,
                drawerContentColor = MaterialTheme.colorScheme.onSurface
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = DestinySpacing.lg, vertical = DestinySpacing.lg),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(DestinySpacing.md)
                ) {
                    DestinyBirdLogo(size = 38.dp)
                    Column {
                        com.viznu.destiny.ui.components.DestinySignatureWordmark()
                        Text(
                            text = "Smart India Travel Companion",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(modifier = Modifier.height(DestinySpacing.sm))

                // Profile Card inside the Burger Menu
                Surface(
                    shape = RoundedCornerShape(DestinyRadii.Card),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = DestinySpacing.md, vertical = DestinySpacing.sm)
                        .clip(RoundedCornerShape(DestinyRadii.Card))
                        .clickable {
                            scope.launch { drawerState.close() }
                            showProfileDialog = true
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(DestinySpacing.md),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(DestinySpacing.md)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "Profile",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(resolvedName, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                            Text(
                                text = currentUser?.email ?: "Tap to sign in or manage account",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }

                // Remaining Hamburger Menu Items (Plan Trip, Explore, To-Do, Travel Assistance are in top floating pills)
                val drawerItems = listOf(
                    Triple("Saved Places", Icons.Default.Bookmark) { showSavedDialog = true },
                    Triple("Bills & Records", Icons.AutoMirrored.Filled.ReceiptLong) { onOpenBillsRecords() },
                    Triple("Emergency SOS", Icons.Default.Sos) { onOpenEmergencySos() },
                    Triple("Travel History", Icons.Default.History) { onOpenTravelHistory() },
                    Triple("Settings", Icons.Default.Settings) { showProfileDialog = true },
                    Triple("Help & Support", Icons.AutoMirrored.Filled.HelpOutline) { showHelpDialog = true }
                )

                drawerItems.forEach { (label, icon, action) ->
                    NavigationDrawerItem(
                        label = { Text(label, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)) },
                        selected = false,
                        icon = {
                            Icon(
                                imageVector = icon,
                                contentDescription = label,
                                tint = if (label == "Emergency SOS") MaterialTheme.colorScheme.error
                                else MaterialTheme.colorScheme.primary
                            )
                        },
                        onClick = {
                            scope.launch { drawerState.close() }
                            action()
                        },
                        colors = NavigationDrawerItemDefaults.colors(
                            unselectedContainerColor = Color.Transparent,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier.padding(horizontal = DestinySpacing.md, vertical = 2.dp)
                    )
                }
            }
        }
    ) {
        Scaffold(
            modifier = modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            topBar = {
                DestinyTopBar(
                    temperatureText = topBarTemp,
                    onMenuClick = { scope.launch { drawerState.open() } },
                    onWeatherClick = { showWeatherDialog = true },
                    onProfileClick = { showProfileDialog = true },
                    isMenuOpen = drawerState.isOpen
                )
            }
        ) { innerPadding ->
            val bundle = pState.bundle

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = innerPadding.calculateTopPadding())
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        top = DestinySpacing.xs,
                        bottom = 116.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(DestinySpacing.xl)
                ) {
                    // 1. BIG HERO CAROUSEL BELOW TOP NAVBAR WITH FLOATING PILLS ABOVE IT
                    item {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            val hasSelectedDest = activeTrip != null || pState.activeTripState.isActive
                            if (bundle != null && bundle.carousel.isNotEmpty()) {
                                DestinationCarousel(
                                    destination = bundle.destination,
                                    items = bundle.carousel,
                                    onSelectItem = { selectedPlaceDetail = it },
                                    topOverlayClearance = 72.dp
                                )
                            } else if (hasSelectedDest) {
                                // Strict destination-only loading hero (never shows other places)
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = DestinySpacing.lg)
                                        .height(340.dp)
                                        .clip(RoundedCornerShape(24.dp))
                                        .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(DestinySpacing.md),
                                        modifier = Modifier.padding(top = 56.dp, start = 24.dp, end = 24.dp)
                                    ) {
                                        if (pState.isLoading) {
                                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                                            Text(
                                                text = "Curating HD places & food for $activeDestLabel...",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        } else {
                                            Text(
                                                text = "Ready to load $activeDestLabel",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            DestinyPrimaryButton(
                                                text = "Load $activeDestLabel Highlights",
                                                onClick = { personalizationViewModel.activateDestination(activeDestLabel) }
                                            )
                                        }
                                    }
                                }
                            } else {
                                // No destination selected yet: clean hero prompt (Explore India holds other places)
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = DestinySpacing.lg)
                                        .height(300.dp)
                                        .clip(RoundedCornerShape(24.dp))
                                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                                        .padding(top = 74.dp, start = 20.dp, end = 20.dp, bottom = 20.dp),
                                    contentAlignment = Alignment.BottomStart
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(DestinySpacing.sm)) {
                                        Text(
                                            text = "Plan Your Next Journey",
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Pick a destination to unlock HD place & food guides, live weather, and route checkpoints.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        DestinyPrimaryButton(
                                            text = "Plan a Trip",
                                            onClick = { onCreateTripClick("") }
                                        )
                                    }
                                }
                            }

                            // Floating horizontally scrollable pills overlaid ABOVE the hero carousel
                            DestinyQuickActionPills(
                                onPlanTripClick = { onCreateTripClick("") },
                                onSharedExpensesClick = onOpenSharedExpenses,
                                onExploreClick = onOpenExploreIndia,
                                onTodoClick = onOpenTodoList,
                                onTravelAssistanceClick = onOpenAiChat,
                                weatherLabel = liveWeather?.let { "${it.currentTemp}°C • ${it.condition}" } ?: "Weather",
                                onWeatherClick = { showWeatherDialog = true },
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .padding(top = 8.dp)
                            )
                        }
                    }

                    // 2. Indian Language Greeting & Unique Travel Quote
                    item {
                        val (greetingLine, uniqueQuote) = remember(selectedLanguage, resolvedName, activeDestLabel) {
                            when (selectedLanguage) {
                                "हिन्दी" -> "सुस्वागतम्, $resolvedName" to "भारत का हर रास्ता एक नई कहानी और यादगार सफ़र बुनता है।"
                                "தமிழ்" -> "வணக்கம், $resolvedName" to "இந்தியாவின் ஒவ்வொரு பயணமும் புதிய நினைவுகளையும் அனுபவங்களையும் தரும்."
                                "తెలుగు" -> "స్వాగతం, $resolvedName" to "భారతదేశంలో ప్రతి ప్రయాణం ఒక మధురమైన కథను రాస్తుంది."
                                "ಕನ್ನಡ" -> "ಸುಸ್ವಾಗತ, $resolvedName" to "ಭಾರತದ ಪ್ರತಿಯೊಂದು ದಾರಿಯೂ ಹೊಸ ಅನುಭವ ಮತ್ತು ನೆನಪುಗಳನ್ನು ನೀಡುತ್ತದೆ."
                                "മലയാളം" -> "സ്വാഗതം, $resolvedName" to "ഇന്ത്യയിലെ ഓരോ യാത്രയും മനോഹരമായ പുതിയ കഥകൾ സമ്മാനിക്കുന്നു."
                                "বাংলা" -> "সুস্বাগতম, $resolvedName" to "ভারতের প্রতিটি পথ নতুন অভিজ্ঞতা ও রঙিন স্মৃতির গল্প বলে।"
                                "मराठी" -> "सुस्वागतम्, $resolvedName" to "भारतातील प्रत्येक प्रवास एक अविस्मरणीय अनुभव देऊन जातो."
                                "ગુજરાતી" -> "સુસ્વાગતમ્, $resolvedName" to "ભારતની દરેક સફર નવી સંસ્કૃતિ અને યાદગાર પળોની ભેટ આપે છે."
                                "ਪੰਜਾਬੀ" -> "ਜੀ ਆਇਆਂ ਨੂੰ, $resolvedName" to "ਭਾਰਤ ਦਾ ਹਰ ਸਫ਼ਰ ਨਵੀਆਂ ਯਾਦਾਂ ਤੇ ਖੁਸ਼ੀਆਂ ਲੈ ਕੇ ਆਉਂਦਾ ਹੈ।"
                                else -> "Explore Beyond, $resolvedName" to "Every mile across India unveils a timeless story waiting to be lived."
                            }
                        }
                        Column(
                            modifier = Modifier.padding(horizontal = DestinySpacing.lg),
                            verticalArrangement = Arrangement.spacedBy(DestinySpacing.xs)
                        ) {
                            Text(
                                text = greetingLine,
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = if (pState.activeTripState.isActive) "$uniqueQuote • Curated for $activeDestLabel"
                                else uniqueQuote,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                // Loading indicator for personalization
                if (pState.isLoading) {
                    item {
                        DestinyCard(backgroundColor = MaterialTheme.colorScheme.surfaceContainerLow) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(DestinySpacing.md)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = MaterialTheme.colorScheme.primary,
                                    strokeWidth = 2.dp
                                )
                                Text(
                                    text = "Personalizing $activeDestLabel...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                // 3. Sections in exact required order:
                //    Famous Attractions -> Shopping & Souvenirs -> Local Food -> Live Weather summary
                if (bundle != null) {
                    item {
                        FamousPlacesSection(
                            destination = bundle.destination,
                            items = bundle.places,
                            bookmarkedTitles = bookmarkedTitles,
                            onToggleBookmark = { place ->
                                personalizationViewModel.toggleBookmark(place.name, place.category, place.shortDescription)
                            },
                            onSelectItem = { selectedPlaceDetail = it },
                            modifier = Modifier.padding(horizontal = DestinySpacing.lg)
                        )
                    }

                    item {
                        ShoppingRecommendationSection(
                            items = bundle.shopping,
                            bookmarkedTitles = bookmarkedTitles,
                            onToggleBookmark = { shop ->
                                personalizationViewModel.toggleBookmark(shop.itemName, "Shopping", shop.markets)
                            },
                            modifier = Modifier.padding(horizontal = DestinySpacing.lg)
                        )
                    }

                    item {
                        FoodRecommendationSection(
                            items = bundle.food,
                            bookmarkedTitles = bookmarkedTitles,
                            onToggleBookmark = { food ->
                                personalizationViewModel.toggleBookmark(food.name, "Food", food.whyFamous)
                            },
                            modifier = Modifier.padding(horizontal = DestinySpacing.lg)
                        )
                    }

                    item {
                        WeatherCard(
                            weather = bundle.weather,
                            reduceMotion = reduceMotion,
                            modifier = Modifier.padding(horizontal = DestinySpacing.lg)
                        )
                    }
                }

                // 4. Private Journey Checkpoints progress card (ONLY for private trips)
                if (activeTrip != null && activeTrip.travelMode == TravelMode.PRIVATE) {
                    item {
                        CheckpointProgressCard(
                            destination = activeTrip.destination,
                            completedCount = checkpoints.count { it.isCompleted },
                            totalCount = checkpoints.size,
                            onClick = onOpenCheckpointsClick,
                            modifier = Modifier.padding(horizontal = DestinySpacing.lg)
                        )
                    }
                }

                // 5. "Surprise Me" & Smart Travel Tips
                if (bundle != null) {
                    item {
                        SurpriseMeCard(
                            destination = bundle.destination,
                            surprise = pState.surprise,
                            isLoading = pState.isSurpriseLoading,
                            onSurpriseClick = { onOpenAiChat() },
                            modifier = Modifier.padding(horizontal = DestinySpacing.lg)
                        )
                    }
                    item {
                        SmartTravelTipsSection(
                            tips = bundle.travelTips,
                            modifier = Modifier.padding(horizontal = DestinySpacing.lg)
                        )
                    }
                }

                // 6. Active Trip Hub, Shared Expenses Summary, Recent Activity
                if (activeTrip == null) {
                    item {
                        DestinyEmptyState(
                            title = "No Active Trips Yet",
                            description = "Choose Private, Public, or One-Day travel to plan your journey and track expenses.",
                            buttonText = "Plan a Trip",
                            onButtonClick = { onCreateTripClick("") },
                            mood = FinzoMood.CURIOUS,
                            modifier = Modifier.padding(horizontal = DestinySpacing.lg)
                        )
                    }
                } else {
                    item {
                        Column(
                            modifier = Modifier.padding(horizontal = DestinySpacing.lg),
                            verticalArrangement = Arrangement.spacedBy(DestinySpacing.sm)
                        ) {
                            Text(
                                text = "Active Trip Hub",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            DestinyCard(onClick = { onTripClick(activeTrip.id) }) {
                                Column(verticalArrangement = Arrangement.spacedBy(DestinySpacing.sm)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "${activeTrip.travelMode.displayName} • ${activeTrip.transportTypeName}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = "${activeTrip.durationDays} Days",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = activeTrip.name,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    DestinyPrimaryButton(
                                        text = "Open Trip Hub",
                                        onClick = { onTripClick(activeTrip.id) }
                                    )
                                }
                            }
                        }
                    }

                    if (wallet != null) {
                        item {
                            DestinyCard(
                                onClick = onOpenSharedExpenses,
                                modifier = Modifier.padding(horizontal = DestinySpacing.lg)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(DestinySpacing.sm)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Shared Expenses",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = "${wallet.currency} ${wallet.remainingBalance.toInt()} left",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = DestinyThemeTokens.extendedColors.settledGreen
                                        )
                                    }
                                    LinearProgressIndicator(
                                        progress = { (wallet.spendPercentage / 100f).coerceIn(0f, 1f) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(8.dp)
                                            .clip(RoundedCornerShape(4.dp)),
                                        color = MaterialTheme.colorScheme.primary,
                                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "Spent: ${wallet.currency} ${wallet.totalSpent.toInt()}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = "Kitty: ${wallet.currency} ${wallet.totalContributed.toInt()}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = DestinyThemeTokens.extendedColors.settledGreen
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = DestinySpacing.lg),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Recent Activity",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            TextButton(onClick = onSeeAllActivityClick) {
                                Text("See all", color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }

                    if (expenses.isEmpty()) {
                        item {
                            DestinyCard(modifier = Modifier.padding(horizontal = DestinySpacing.lg)) {
                                Text(
                                    text = "No expenses recorded yet for ${activeTrip.name}.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        items(expenses.take(3), key = { it.id }) { exp ->
                            Box(modifier = Modifier.padding(horizontal = DestinySpacing.lg)) {
                                ActivityRowItem(
                                    title = exp.title,
                                    subtitle = "Paid by ${exp.paidByName} • ${exp.category.displayName}",
                                    amount = "₹ ${exp.amount.toInt()}"
                                )
                            }
                        }
                    }
                }
            }

            DestinyBottomNav(
                selectedIndex = 0,
                onHomeClick = { scope.launch { listState.animateScrollToItem(0) } },
                onGroupChatClick = onOpenGroupChat,
                onAddExpensesClick = onAddExpenseClick,
                onStartJourneyClick = onStartJourneyClick,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
            }
        }
    }

    if (showWeatherDialog) {
        LaunchedEffect(showWeatherDialog, activeDestLabel) {
            personalizationViewModel.refreshWeather(activeDestLabel)
        }
        val weatherTransition = rememberInfiniteTransition(label = "WeatherAnim")
        val sunRotate by weatherTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
            label = "SunSpin"
        )
        val cloudDrift by weatherTransition.animateFloat(
            initialValue = -6f,
            targetValue = 6f,
            animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Reverse),
            label = "CloudDrift"
        )

        Dialog(onDismissRequest = { showWeatherDialog = false }) {
            Surface(
                shape = RoundedCornerShape(DestinyRadii.Panel),
                color = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                Column(modifier = Modifier.padding(DestinySpacing.lg), verticalArrangement = Arrangement.spacedBy(DestinySpacing.md)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            // Animated Weather Scene
                            val condLower = (liveWeather?.condition ?: "Clear").lowercase()
                            val sunColor = DestinyThemeTokens.extendedColors.ratingAmber
                            val rainColor = DestinyThemeTokens.extendedColors.oceanAccent
                            Canvas(modifier = Modifier.size(50.dp)) {
                                val c = Offset(size.width / 2f, size.height / 2f)
                                if (condLower.contains("rain") || condLower.contains("shower")) {
                                    drawCircle(color = rainColor.copy(alpha = 0.25f), radius = 16.dp.toPx(), center = c + Offset(cloudDrift, -4f))
                                    for (i in -1..1) {
                                        val dx = i * 9.dp.toPx()
                                        val dy = ((sunRotate / 360f) * 14f)
                                        drawLine(
                                            color = rainColor,
                                            start = Offset(c.x + dx, c.y + 4f + dy),
                                            end = Offset(c.x + dx - 3f, c.y + 12f + dy),
                                            strokeWidth = 2.5.dp.toPx(),
                                            cap = StrokeCap.Round
                                        )
                                    }
                                } else {
                                    drawCircle(color = sunColor.copy(alpha = 0.25f), radius = 18.dp.toPx(), center = c)
                                    drawCircle(color = sunColor, radius = 9.dp.toPx(), center = c)
                                    rotate(degrees = sunRotate, pivot = c) {
                                        for (k in 0 until 8) {
                                            rotate(degrees = k * 45f, pivot = c) {
                                                drawLine(
                                                    color = sunColor,
                                                    start = Offset(c.x, c.y - 13.dp.toPx()),
                                                    end = Offset(c.x, c.y - 18.dp.toPx()),
                                                    strokeWidth = 2.2.dp.toPx(),
                                                    cap = StrokeCap.Round
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            Column {
                                Text(liveWeather?.location ?: activeDestLabel, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                                Text(
                                    liveWeather?.let { "${it.currentTemp}°C • ${it.condition}" } ?: "Fetching live Open-Meteo weather...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Row {
                            IconButton(
                                onClick = { personalizationViewModel.refreshWeather(activeDestLabel) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = "Refresh live weather", tint = MaterialTheme.colorScheme.primary)
                            }
                            IconButton(onClick = { showWeatherDialog = false }, modifier = Modifier.size(48.dp)) {
                                Icon(Icons.Default.Close, contentDescription = "Close weather popup", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                    if (liveWeather != null) {
                        Text(
                            "Humidity: ${liveWeather.humidityPct}% • Wind: ${liveWeather.windSpeedKm} km/h • Rain: ${liveWeather.rainProbability}%",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            liveWeather.travelSuggestion,
                            style = MaterialTheme.typography.bodyMedium,
                            color = DestinyThemeTokens.extendedColors.settledGreen
                        )
                    }
                }
            }
        }
    }

    if (showProfileDialog) {
        Dialog(onDismissRequest = { showProfileDialog = false }) {
            Surface(
                shape = RoundedCornerShape(DestinyRadii.Panel),
                color = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                Column(modifier = Modifier.padding(DestinySpacing.lg), verticalArrangement = Arrangement.spacedBy(DestinySpacing.md)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Profile & Settings", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                        IconButton(onClick = { showProfileDialog = false }, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Close profile", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Text(resolvedName, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    Text(currentUser?.email ?: "Not signed in to Firebase yet", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Reduce Motion (Accessibility)", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                        Switch(checked = reduceMotion, onCheckedChange = { reduceMotion = it })
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "App Language (India)",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        val indianLanguages = listOf(
                            "English", "हिन्दी", "தமிழ்", "తెలుగు", "ಕನ್ನಡ",
                            "മലയാളം", "বাংলা", "मराठी", "ગુજરાતી", "ਪੰਜਾਬੀ"
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            indianLanguages.forEach { lang ->
                                FilterChip(
                                    selected = selectedLanguage == lang,
                                    onClick = {
                                        selectedLanguage = lang
                                        langPrefs.edit().putString("selected_india_language", lang).apply()
                                    },
                                    label = { Text(lang) }
                                )
                            }
                        }
                    }
                    DestinyPrimaryButton(
                        text = if (currentUser == null) "Sign In" else "Switch Account",
                        onClick = {
                            showProfileDialog = false
                            if (currentUser != null) {
                                scope.launch {
                                    AuthService.signOut(context)
                                    onProfileClick()
                                }
                            } else {
                                onProfileClick()
                            }
                        }
                    )
                    if (currentUser != null) {
                        OutlinedButton(
                            onClick = {
                                showProfileDialog = false
                                scope.launch {
                                    AuthService.signOut(context)
                                    onLogoutClick()
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(DestinyRadii.Small),
                            colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                                contentColor = DestinyThemeTokens.extendedColors.owedRed
                            )
                        ) {
                            Text("Log Out", fontWeight = FontWeight.SemiBold)
                        }
                        TextButton(
                            onClick = {
                                showProfileDialog = false
                                deleteAccountError = null
                                showDeleteAccountConfirm = true
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Delete Account",
                                color = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDeleteAccountConfirm) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showDeleteAccountConfirm = false },
            title = { Text("Delete Account?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("This will permanently remove your DESTINY account and sign you out.")
                    if (deleteAccountError != null) {
                        Text(deleteAccountError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch {
                            AuthService.deleteAccount(context)
                                .onSuccess {
                                    showDeleteAccountConfirm = false
                                    onLogoutClick()
                                }
                                .onFailure { err ->
                                    deleteAccountError = err.localizedMessage ?: "Please sign in again before deleting your account."
                                }
                        }
                    }
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAccountConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showSavedDialog) {
        Dialog(onDismissRequest = { showSavedDialog = false }) {
            Surface(shape = RoundedCornerShape(DestinyRadii.Panel), color = MaterialTheme.colorScheme.surfaceContainerLow) {
                Column(modifier = Modifier.padding(DestinySpacing.lg), verticalArrangement = Arrangement.spacedBy(DestinySpacing.sm)) {
                    Text("Saved Places (${pState.bookmarks.size})", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                    if (pState.bookmarks.isEmpty()) {
                        Text("Bookmark any attraction, restaurant, or shopping item to save it here.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        pState.bookmarks.take(10).forEach { b ->
                            Text("• ${b.title} (${b.destination})", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                    DestinyPrimaryButton(text = "Close", onClick = { showSavedDialog = false })
                }
            }
        }
    }

    if (showHistoryDialog) {
        Dialog(onDismissRequest = { showHistoryDialog = false }) {
            Surface(shape = RoundedCornerShape(DestinyRadii.Panel), color = MaterialTheme.colorScheme.surfaceContainerLow) {
                Column(modifier = Modifier.padding(DestinySpacing.lg), verticalArrangement = Arrangement.spacedBy(DestinySpacing.sm)) {
                    Text("Travel History", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                    Text(
                        text = activeTrip?.let { "• ${it.name} (${it.destination}) — ${it.status}" } ?: "Your completed trips are preserved in Travel History.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    DestinyPrimaryButton(text = "Close", onClick = { showHistoryDialog = false })
                }
            }
        }
    }

    if (showHelpDialog) {
        Dialog(onDismissRequest = { showHelpDialog = false }) {
            Surface(shape = RoundedCornerShape(DestinyRadii.Panel), color = MaterialTheme.colorScheme.surfaceContainerLow) {
                Column(modifier = Modifier.padding(DestinySpacing.lg), verticalArrangement = Arrangement.spacedBy(DestinySpacing.sm)) {
                    Text("Help & Support", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                    Text(
                        text = "Explore 100+ Indian destinations, plan Private, Public, or One-Day trips, manage your To-Do List & Bills, or tap FINZO anytime for Gemini AI assistance.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    DestinyPrimaryButton(text = "Got it", onClick = { showHelpDialog = false })
                }
            }
        }
    }

    if (selectedPlaceDetail != null) {
        PlaceDetailDialog(
            place = selectedPlaceDetail!!,
            destination = activeDestLabel,
            onDismiss = { selectedPlaceDetail = null }
        )
    }

    if (showFinzoChatbot) {
        FinzoChatbotDialog(
            activeTrip = activeTrip,
            wallet = wallet,
            activeDestination = pState.activeTripState.destination.takeIf { pState.activeTripState.isActive },
            interests = pState.activeTripState.interests.map { it.displayName },
            expenses = expenses,
            onSelectDestination = { dest -> personalizationViewModel.activateDestination(dest) },
            onApplyUpdate = { action -> scope.launch { onApplyFinzoUpdate(action) } },
            onDismiss = { showFinzoChatbot = false }
        )
    }
}

@Composable
private fun ActivityRowItem(
    title: String,
    subtitle: String,
    amount: String
) {
    DestinyCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.height(2.dp))
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(amount, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeActivityLightPreview() {
    DestinyTheme(darkTheme = false) {
        Box(modifier = Modifier.background(MaterialTheme.colorScheme.background).padding(16.dp)) {
            ActivityRowItem("Group Dinner", "Paid by Arun • Food", "₹ 1200")
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeActivityDarkPreview() {
    DestinyTheme(darkTheme = true) {
        Box(modifier = Modifier.background(MaterialTheme.colorScheme.background).padding(16.dp)) {
            ActivityRowItem("Group Dinner", "Paid by Arun • Food", "₹ 1200")
        }
    }
}
