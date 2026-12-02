package com.viznu.destiny.feature.home


import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import com.viznu.destiny.ui.components.StaticFlamingoBackground
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import com.viznu.destiny.ui.theme.DestinyTaglineFontFamily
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
import com.viznu.destiny.permissions.DestinyMediaAttachments
import com.viznu.destiny.permissions.PermissionsViewModel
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
    participants: List<com.viznu.destiny.domain.model.TripParticipant> = emptyList(),
    onCreateTripClick: (String) -> Unit,
    onAddExpenseClick: () -> Unit,
    onPlanTripClick: () -> Unit = {},
    onStartJourneyClick: () -> Unit,
    onTripClick: (String) -> Unit,
    onSeeAllActivityClick: () -> Unit,
    onOpenSharedExpenses: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onOpenExploreIndia: () -> Unit = {},
    onOpenDiscovery: () -> Unit = {},
    onOpenTravelHistory: () -> Unit = {},
    onOpenTodoList: () -> Unit = {},
    onOpenBillsRecords: () -> Unit = {},
    onOpenEmergencySos: () -> Unit = {},
    onOpenAiChat: () -> Unit = {},
    onOpenGroupChat: () -> Unit = {},
    onLogoutClick: () -> Unit = {},
    onApplyFinzoUpdate: suspend (FinzoUpdateAction) -> Unit = {},
    personalizationViewModel: DestinationPersonalizationViewModel = viewModel(),
    permissionsViewModel: PermissionsViewModel = viewModel(),
    checkpoints: List<RouteCheckpoint> = emptyList(),
    onOpenCheckpointsClick: () -> Unit = {},
    onOpenSettingsClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val listState = rememberLazyListState()
    val pState by personalizationViewModel.uiState.collectAsState()
    val permissionsUiState by permissionsViewModel.uiState.collectAsState()

    var showWeatherDialog by remember { mutableStateOf(false) }
    var showProfileDialog by remember { mutableStateOf(false) }
    var showNotificationsSheet by remember { mutableStateOf(false) }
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

    LaunchedEffect(activeDestLabel, liveWeather == null, liveWeather?.hourlySlots?.isEmpty()) {
        if (liveWeather == null || liveWeather.hourlySlots.isEmpty()) {
            personalizationViewModel.refreshWeather(activeDestLabel)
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
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = DestinyTaglineFontFamily,
                                fontStyle = FontStyle.Italic,
                                fontWeight = FontWeight.Medium,
                                letterSpacing = 0.6.sp
                            ),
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
                            val drawerPhotoUri = DestinyMediaAttachments.getSinglePhoto(context, "profile_${currentUser?.uid ?: "guest"}")
                            if (!drawerPhotoUri.isNullOrBlank()) {
                                coil.compose.AsyncImage(
                                    model = drawerPhotoUri,
                                    contentDescription = resolvedName,
                                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = "Profile",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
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
                    Triple("Settings and Preference", Icons.Default.Settings) { onOpenSettingsClick() },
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
                    onNotificationsClick = { showNotificationsSheet = true },
                    showNotificationBadge = activeTrip != null ||
                        expenses.isNotEmpty() ||
                        participants.any {
                            !it.isBlocked &&
                                it.joinStatus == com.viznu.destiny.domain.model.JoinStatus.APPROVED &&
                                it.role != com.viznu.destiny.domain.model.ParticipantRole.ADMIN &&
                                it.userId != activeTrip?.ownerId
                        },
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
                    // 1. BIG HERO CAROUSEL WITH FLOATING PILLS OVERLAID ON THE IMAGE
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
                                        modifier = Modifier.padding(top = 64.dp, start = 24.dp, end = 24.dp)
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
                                // Single clean hero card with the ONLY "Plan a Trip" button on Home
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = DestinySpacing.lg),
                                    shape = RoundedCornerShape(24.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(
                                                Brush.linearGradient(
                                                    colors = listOf(
                                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                                                        Color.Transparent
                                                    )
                                                )
                                            )
                                            .padding(top = 74.dp, start = 20.dp, end = 20.dp, bottom = 20.dp),
                                        verticalArrangement = Arrangement.spacedBy(DestinySpacing.md)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.CardTravel,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = "INDIA TRIP PLANNER",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    letterSpacing = 1.sp
                                                ),
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        Text(
                                            text = "Plan Your Journey",
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Pick a destination to unlock HD place & food guides, live route maps, and shared trip expenses.",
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

                            // Floating pills overlaid inside the top edge of the carousel above the image
                            DestinyQuickActionPills(
                                onPlanTripClick = { onCreateTripClick("") },
                                onSharedExpensesClick = onOpenSharedExpenses,
                                onExploreClick = onOpenExploreIndia,
                                onDiscoveryClick = onOpenDiscovery,
                                onTodoClick = onOpenTodoList,
                                onTravelAssistanceClick = onOpenAiChat,
                                weatherLabel = liveWeather?.let { "${it.currentTemp}°C" } ?: "Weather",
                                weatherTemp = liveWeather?.currentTemp,
                                weatherCondition = liveWeather?.condition.orEmpty(),
                                rainProbability = liveWeather?.rainProbability ?: 0,
                                windSpeedKm = liveWeather?.windSpeedKm ?: 0,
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
                            verticalArrangement = Arrangement.spacedBy(DestinySpacing.sm)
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

                // 3. Trip Hub / Customized Home Companion Card below intro quote
                if (activeTrip == null) {
                    item {
                        DestinyCard(modifier = Modifier.padding(horizontal = DestinySpacing.lg)) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(DestinySpacing.md)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(DestinySpacing.md)
                                ) {
                                    FinzoMascot(size = 76.dp, mood = FinzoMood.CURIOUS)
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = "No Active Trips Yet",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Choose Private, Public, or One-Day travel in Plan a Trip above, or discover places with FINZO.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(DestinySpacing.sm)
                                ) {
                                    OutlinedButton(
                                        onClick = onOpenExploreIndia,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Explore,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Explore India")
                                    }
                                    OutlinedButton(
                                        onClick = onOpenAiChat,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AutoAwesome,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Ask AI")
                                    }
                                }
                            }
                        }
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
                                Column(verticalArrangement = Arrangement.spacedBy(DestinySpacing.md)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${activeTrip.travelMode.displayName} • ${activeTrip.transportTypeName}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(modifier = Modifier.width(DestinySpacing.sm))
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

                // 5. Recent Activity (Live Weather & Shared Expenses live in the top floating pills)
                if (activeTrip != null) {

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
            if (liveWeather == null || liveWeather.hourlySlots.isEmpty()) {
                personalizationViewModel.refreshWeather(activeDestLabel)
            }
        }
        val weatherTransition = rememberInfiniteTransition(label = "WeatherAnim")
        val dropOffset by weatherTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing), RepeatMode.Restart),
            label = "RainDrop"
        )
        val cloudDrift by weatherTransition.animateFloat(
            initialValue = -8f,
            targetValue = 8f,
            animationSpec = infiniteRepeatable(tween(3200, easing = LinearEasing), RepeatMode.Reverse),
            label = "CloudDrift"
        )

        Dialog(
            onDismissRequest = { showWeatherDialog = false },
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = Color(0xFF0E1730),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 24.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            androidx.compose.ui.graphics.Brush.verticalGradient(
                                listOf(Color(0xFF0A132C), Color(0xFF15254D), Color(0xFF111C38))
                            )
                        )
                ) {
                    // Atmospheric sky stars, moon/sun & clouds backdrop
                    Canvas(modifier = Modifier.fillMaxWidth().height(230.dp)) {
                        val w = size.width
                        val h = size.height
                        val condLower = (liveWeather?.condition ?: "Clear").lowercase()
                        val isRainy = condLower.contains("rain") || condLower.contains("shower") || (liveWeather?.rainProbability ?: 0) >= 40
                        // Subtle stars
                        listOf(0.14f to 0.18f, 0.34f to 0.12f, 0.72f to 0.16f, 0.86f to 0.25f, 0.61f to 0.10f).forEach { (rx, ry) ->
                            drawCircle(Color.White.copy(alpha = 0.45f), radius = 1.6.dp.toPx(), center = Offset(w * rx, h * ry))
                        }
                        // Glowing orb (Moon / Sun glow)
                        val orbColor = if (condLower.contains("clear")) Color(0xFFFACC15) else Color(0xFFE2E8F0)
                        drawCircle(
                            color = orbColor.copy(alpha = 0.18f),
                            radius = 36.dp.toPx(),
                            center = Offset(w * 0.22f, h * 0.36f)
                        )
                        drawCircle(
                            color = orbColor,
                            radius = 18.dp.toPx(),
                            center = Offset(w * 0.22f, h * 0.36f)
                        )
                        // Volumetric cloud bank
                        drawCircle(Color(0xFF94A3B8).copy(alpha = 0.30f), radius = 48.dp.toPx(), center = Offset(w * 0.56f + cloudDrift, h * 0.42f))
                        drawCircle(Color(0xFFCBD5E1).copy(alpha = 0.28f), radius = 40.dp.toPx(), center = Offset(w * 0.72f + cloudDrift, h * 0.46f))
                        drawCircle(Color(0xFF94A3B8).copy(alpha = 0.24f), radius = 36.dp.toPx(), center = Offset(w * 0.38f - cloudDrift * 0.5f, h * 0.48f))
                        if (isRainy) {
                            for (i in 0..8) {
                                val rx = w * (0.25f + i * 0.065f)
                                val ry = h * (0.52f + ((dropOffset + i * 0.17f) % 1f) * 0.36f)
                                drawLine(
                                    color = Color(0xFF38BDF8).copy(alpha = 0.75f),
                                    start = Offset(rx, ry),
                                    end = Offset(rx - 4f, ry + 14f),
                                    strokeWidth = 2.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Top bar: Location name + Refresh + Close
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = liveWeather?.location ?: activeDestLabel,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                modifier = Modifier.weight(1f)
                            )
                            Row {
                                IconButton(
                                    onClick = { personalizationViewModel.refreshWeather(activeDestLabel) },
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Icon(Icons.Default.Refresh, contentDescription = "Refresh live weather", tint = Color.White)
                                }
                                IconButton(onClick = { showWeatherDialog = false }, modifier = Modifier.size(44.dp)) {
                                    Icon(Icons.Default.Close, contentDescription = "Close weather popup", tint = Color(0xFFCBD5E1))
                                }
                            }
                        }

                        // Hero Temperature ("26°") + Min/Max + Condition
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = liveWeather?.let { "${it.currentTemp}°" } ?: "--°",
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontSize = 68.sp,
                                    fontWeight = FontWeight.Light
                                ),
                                color = Color.White
                            )
                            val minT = liveWeather?.minTemp ?: liveWeather?.currentTemp?.minus(2)
                            val maxT = liveWeather?.maxTemp ?: liveWeather?.currentTemp?.plus(3)
                            val summaryText = if (liveWeather != null) {
                                "${liveWeather.condition}  ${minT}° / ${maxT}°  •  Wind: ${liveWeather.windSpeedKm} km/h"
                            } else {
                                "Fetching live Open-Meteo forecast..."
                            }
                            Text(
                                text = summaryText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFE2E8F0)
                            )
                        }

                        if (liveWeather != null) {
                            // Comfort / Wind / Rain / Humidity Card
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = Color(0xFF172546).copy(alpha = 0.85f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceEvenly
                                    ) {
                                        WeatherStatBadge(Icons.Default.WaterDrop, Color(0xFF38BDF8), "${liveWeather.rainProbability}%", "Rain")
                                        WeatherStatBadge(Icons.Default.Air, Color(0xFF67E8F9), "${liveWeather.windSpeedKm} km/h", "Wind")
                                        WeatherStatBadge(Icons.Default.WbSunny, Color(0xFFFACC15), "${liveWeather.humidityPct}%", "Humidity")
                                    }
                                    Text(
                                        text = liveWeather.travelSuggestion,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFFCBD5E1)
                                    )
                                }
                            }

                            // Hourly Forecast Strip ("Now | 00:00 | 01:00 ...")
                            if (liveWeather.hourlySlots.isNotEmpty()) {
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = Color(0xFF172546).copy(alpha = 0.85f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState())
                                            .padding(horizontal = 12.dp, vertical = 14.dp),
                                        horizontalArrangement = Arrangement.spacedBy(18.dp)
                                    ) {
                                        liveWeather.hourlySlots.forEach { slot ->
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = slot.timeLabel,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color(0xFFCBD5E1)
                                                )
                                                WeatherMiniGlyph(condition = slot.condition, sizeDp = 24.dp)
                                                Text(
                                                    text = "${slot.temp}°",
                                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = Color.White
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // 4-Day Multi-Day Forecast Card
                            if (liveWeather.dailySlots.isNotEmpty()) {
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = Color(0xFF172546).copy(alpha = 0.85f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text(
                                            text = "Multi-day forecast",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color(0xFF94A3B8)
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            liveWeather.dailySlots.forEach { day ->
                                                Column(
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Text(
                                                        text = day.dayLabel,
                                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                                        color = Color.White,
                                                        maxLines = 1
                                                    )
                                                    Text(
                                                        text = day.dateLabel,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = Color(0xFF94A3B8)
                                                    )
                                                    Text(
                                                        text = day.condition.split(" ").firstOrNull() ?: day.condition,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = Color(0xFFE2E8F0),
                                                        maxLines = 1
                                                    )
                                                    Spacer(modifier = Modifier.height(2.dp))
                                                    WeatherMiniGlyph(condition = day.condition, sizeDp = 26.dp)
                                                    Text(
                                                        text = if (day.rainProbability > 0) "${day.rainProbability}%" else " ",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = Color(0xFF38BDF8)
                                                    )
                                                    Text(
                                                        text = "${day.maxTemp}° / ${day.minTemp}°",
                                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                        color = Color.White
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNotificationsSheet) {
        NotificationsUpdatesSheet(
            activeTrip = activeTrip,
            expenses = expenses,
            participants = participants,
            notificationsEnabled = permissionsUiState.isNotificationsActive,
            onOpenSettingsClick = onOpenSettingsClick,
            onDismiss = { showNotificationsSheet = false }
        )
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
                    val profileUid = currentUser?.uid ?: "guest"
                    var dialogPhotoUri by remember(profileUid) {
                        mutableStateOf(DestinyMediaAttachments.getSinglePhoto(context, "profile_$profileUid"))
                    }
                    val profilePhotoController = com.viznu.destiny.permissions.rememberDestinyPhotoController("profile") { savedUri ->
                        DestinyMediaAttachments.setSinglePhoto(context, "profile_$profileUid", savedUri)
                        dialogPhotoUri = savedUri
                    }
                    Text(resolvedName, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    Text(currentUser?.email ?: "Not signed in to Firebase yet", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    com.viznu.destiny.permissions.DestinyMediaActionRow(
                        cameraPhotosEnabled = permissionsUiState.preferences.cameraPhotosEnabled,
                        photoAccessRevokedInPhone = profilePhotoController.isPhotoAccessRevoked(),
                        onTakePhotoClick = { profilePhotoController.requestTakePhoto() },
                        onChoosePhotoClick = { profilePhotoController.requestChooseGallery() },
                        onEnableInAppSettings = { permissionsViewModel.setCameraPhotosEnabled(true) },
                        onOpenPhoneSettings = { com.viznu.destiny.permissions.PermissionManager.openAppDetailsSettings(context) }
                    )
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

@Composable
private fun WeatherStatBadge(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    value: String,
    label: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Icon(imageVector = icon, contentDescription = label, tint = tint, modifier = Modifier.size(20.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = Color.White
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF94A3B8)
        )
    }
}

@Composable
private fun WeatherMiniGlyph(
    condition: String,
    sizeDp: androidx.compose.ui.unit.Dp
) {
    val condLower = condition.lowercase()
    val isRain = condLower.contains("rain") || condLower.contains("shower") || condLower.contains("thunder")
    val isCloud = isRain || condLower.contains("cloud") || condLower.contains("mist") || condLower.contains("fog") || condLower.contains("overcast")
    Canvas(modifier = Modifier.size(sizeDp)) {
        val w = size.width
        val h = size.height
        if (!isRain) {
            drawCircle(
                color = Color(0xFFFACC15),
                radius = w * 0.24f,
                center = Offset(if (isCloud) w * 0.66f else w * 0.50f, if (isCloud) h * 0.34f else h * 0.50f)
            )
        }
        if (isCloud) {
            drawCircle(Color(0xFFCBD5E1), radius = w * 0.21f, center = Offset(w * 0.36f, h * 0.52f))
            drawCircle(Color(0xFFF8FAFC), radius = w * 0.24f, center = Offset(w * 0.56f, h * 0.48f))
            drawRoundRect(
                color = Color(0xFFE2E8F0),
                topLeft = Offset(w * 0.20f, h * 0.48f),
                size = androidx.compose.ui.geometry.Size(w * 0.58f, h * 0.24f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.12f)
            )
        }
        if (isRain) {
            drawLine(Color(0xFF38BDF8), Offset(w * 0.34f, h * 0.76f), Offset(w * 0.29f, h * 0.92f), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
            drawLine(Color(0xFF38BDF8), Offset(w * 0.52f, h * 0.76f), Offset(w * 0.47f, h * 0.92f), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
            drawLine(Color(0xFF38BDF8), Offset(w * 0.70f, h * 0.76f), Offset(w * 0.65f, h * 0.92f), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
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
