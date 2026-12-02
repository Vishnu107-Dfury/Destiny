package com.viznu.destiny.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.viznu.destiny.data.ai.FinzoUpdateAction
import com.viznu.destiny.data.repository.DestinyRepositoryImpl
import com.viznu.destiny.domain.model.Expense
import com.viznu.destiny.domain.model.ExpenseCategory
import com.viznu.destiny.domain.model.ItineraryItem
import com.viznu.destiny.domain.model.SplitMode
import com.viznu.destiny.feature.auth.AuthScreen
import com.viznu.destiny.feature.auth.RegisterScreen
import com.viznu.destiny.feature.bills.BillsRecordsScreen
import com.viznu.destiny.feature.discovery.DiscoveryCarouselScreen
import com.viznu.destiny.feature.discovery.ExploreIndiaScreen
import com.viznu.destiny.feature.home.AppLaunchSplashScreen
import com.viznu.destiny.feature.home.DestinationPersonalizationViewModel
import com.viznu.destiny.feature.home.FinzoChatbotDialog
import com.viznu.destiny.feature.home.FlamingoLoadingScreen
import com.viznu.destiny.feature.home.HomeScreen
import com.viznu.destiny.ui.components.FinzoMascot
import com.viznu.destiny.ui.components.FinzoMood
import com.viznu.destiny.feature.onboarding.OnboardingScreen
import com.viznu.destiny.feature.permissions.PermissionsFlowScreen
import com.viznu.destiny.feature.planner.BudgetAdvisorScreen
import com.viznu.destiny.feature.planner.ItineraryScreen
import com.viznu.destiny.feature.settings.SettingsScreen
import com.viznu.destiny.permissions.PermissionsViewModel
import com.viznu.destiny.feature.sos.EmergencySosScreen
import com.viznu.destiny.feature.todo.TodoListScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import com.viznu.destiny.feature.trips.CheckpointsScreen
import com.viznu.destiny.feature.trips.CreateTripScreen
import com.viznu.destiny.feature.trips.GroupChatScreen
import com.viznu.destiny.feature.trips.InviteMembersScreen
import com.viznu.destiny.feature.trips.JoinTripScreen
import com.viznu.destiny.feature.trips.OneDayTripPlannerScreen
import com.viznu.destiny.feature.trips.PrivateTripPlannerScreen
import com.viznu.destiny.feature.trips.PublicTripPlannerScreen
import com.viznu.destiny.feature.trips.TravelHistoryScreen
import com.viznu.destiny.feature.trips.TravelModeSelectionScreen
import com.viznu.destiny.feature.trips.TripHubScreen
import com.viznu.destiny.feature.wallet.AddExpenseScreen
import com.viznu.destiny.feature.wallet.ExpenseDetailScreen
import com.viznu.destiny.feature.wallet.ExpenseTimelineScreen
import com.viznu.destiny.feature.wallet.MyWalletScreen
import com.viznu.destiny.feature.wallet.SettlementScreen
import com.viznu.destiny.feature.wallet.WalletScreen
import com.viznu.destiny.feature.weather.WeatherScreen
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.util.UUID

sealed class Screen(val route: String) {
    data object Launch : Screen("launch")
    data object Onboarding : Screen("onboarding")
    data object Auth : Screen("auth")
    data object Register : Screen("register")
    data object LanguageSelection : Screen("language_selection")
    data object Loading : Screen("loading/{headline}/{subtitle}?next={next}") {
        fun createRoute(headline: String, subtitle: String, next: String = "home"): String =
            "loading/${android.net.Uri.encode(headline)}/${android.net.Uri.encode(subtitle)}?next=${android.net.Uri.encode(next)}"
    }
    data object TravelModeSelection : Screen("travel_modes")
    data object PrivatePlanner : Screen("private_planner?destination={destination}") {
        fun createRoute(destination: String = ""): String =
            if (destination.isBlank()) "private_planner" else "private_planner?destination=${android.net.Uri.encode(destination)}"
    }
    data object PublicPlanner : Screen("public_planner?destination={destination}") {
        fun createRoute(destination: String = ""): String =
            if (destination.isBlank()) "public_planner" else "public_planner?destination=${android.net.Uri.encode(destination)}"
    }
    data object OneDayPlanner : Screen("one_day_planner/{style}") {
        fun createRoute(style: String): String = "one_day_planner/$style"
    }
    data object JoinTrip : Screen("join_trip")
    data object Checkpoints : Screen("checkpoints")
    data object TravelHistory : Screen("travel_history")
    data object GroupChat : Screen("group_chat")
    data object Home : Screen("home")
    data object CreateTrip : Screen("create_trip?destination={destination}") {
        fun createRoute(destination: String = ""): String =
            if (destination.isBlank()) "create_trip" else "create_trip?destination=${android.net.Uri.encode(destination)}"
    }
    data object TripHub : Screen("trip_hub")
    data object Wallet : Screen("wallet")
    data object MyWallet : Screen("my_wallet")
    data object AddExpense : Screen("add_expense")
    data object ExpenseTimeline : Screen("expense_timeline")
    data object ExpenseDetail : Screen("expense_detail/{expenseId}") {
        fun createRoute(expenseId: String) = "expense_detail/$expenseId"
    }
    data object Settlements : Screen("settlements")
    data object InviteMembers : Screen("invite_members")

    // Phase 5 screens
    data object Itinerary : Screen("itinerary")
    data object DiscoveryCarousel : Screen("discovery_carousel")
    data object Weather : Screen("weather")
    data object BudgetAdvisor : Screen("budget_advisor")

    // Phase 7: Map (Journey section) & Legacy LiveJourney redirect
    data object Map : Screen("map?mode={mode}") {
        fun createRoute(mode: String = "journey"): String = "map?mode=${android.net.Uri.encode(mode)}"
    }
    data object LiveJourney : Screen("live_journey")

    // Hamburger Menu Destinations
    data object TodoList : Screen("todo_list")
    data object EmergencySos : Screen("emergency_sos")
    data object BillsRecords : Screen("bills_records")
    data object ExploreIndia : Screen("explore_india")

    // Permissions, Privacy, and Settings
    data object PermissionsRoute : Screen("permissions?step={step}") {
        fun createRoute(step: String = "flow"): String =
            "permissions?step=${android.net.Uri.encode(step)}"
    }
    data object Settings : Screen("settings")
}

@Composable
fun DestinyNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val repository = remember { DestinyRepositoryImpl.Instance }
    val scope = rememberCoroutineScope()
    val personalizationViewModel: DestinationPersonalizationViewModel = viewModel()
    val permissionsViewModel: PermissionsViewModel = viewModel()
    val permissionsUiState by permissionsViewModel.uiState.collectAsState()

    val trips by repository.getTrips().collectAsState(initial = emptyList())
    val activeTrip = trips.firstOrNull()
    val activeTripId = activeTrip?.id ?: ""
    val destination = activeTrip?.destination ?: ""

    val wallet by repository.getWallet(activeTripId).collectAsState(initial = null)
    val expenses by repository.getExpenses(activeTripId).collectAsState(initial = emptyList())
    val members by repository.getTripMembers(activeTripId).collectAsState(initial = emptyMap())

    // Phase 5 data flows
    val itineraryItems by repository.getItinerary(activeTripId).collectAsState(initial = emptyList())
    val highlights by repository.getDestinationHighlights(destination).collectAsState(initial = emptyList())
    val weather by repository.getWeather(destination).collectAsState(
        initial = null
    )
    val budgetInsight by repository.getBudgetInsights(activeTripId).collectAsState(initial = null)
    val liveJourney by repository.getLiveJourney(activeTripId).collectAsState(initial = null)
    val checkpoints by repository.getCheckpoints(activeTripId).collectAsState(initial = emptyList())
    val participants by repository.getParticipants(activeTripId).collectAsState(initial = emptyList())
    val invitation by repository.getInvitation(activeTripId).collectAsState(initial = null)
    val completedTrips by repository.getCompletedTrips().collectAsState(initial = emptyList())
    val groupMessages by repository.getGroupMessages(activeTripId).collectAsState(initial = emptyList())
    val journeyStats by repository.getTravelJourneyStats().collectAsState(
        initial = com.viznu.destiny.domain.model.TravelJourneyStats(0, 0, 0, 0)
    )

    val pState by personalizationViewModel.uiState.collectAsState()
    var showGlobalAiChat by remember { mutableStateOf(false) }
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    suspend fun handleFinzoUpdate(action: FinzoUpdateAction) {
        when (action) {
            is FinzoUpdateAction.UpdateTrip -> {
                activeTrip?.let { current ->
                    repository.saveTrip(
                        current.copy(
                            name = action.name ?: current.name,
                            destination = action.destination ?: current.destination,
                            budget = action.budget ?: current.budget
                        )
                    )
                }
            }
            is FinzoUpdateAction.AddExpense -> {
                if (activeTripId.isBlank()) return
                val currentUid = com.viznu.destiny.data.auth.AuthService.currentUser?.uid ?: "local_user"
                val currentName = com.viznu.destiny.data.auth.AuthService.currentUser?.displayName?.takeIf { it.isNotBlank() }
                    ?: com.viznu.destiny.data.auth.AuthService.currentUser?.email?.substringBefore("@")
                    ?: "Traveler"
                val participantIds = members.keys.toList().ifEmpty { listOf(currentUid) }
                val share = action.amount / participantIds.size
                repository.addExpense(
                    Expense(
                        id = "exp_${UUID.randomUUID().toString().take(8)}",
                        tripId = activeTripId,
                        title = action.title,
                        amount = action.amount,
                        category = ExpenseCategory.OTHER,
                        paidById = participantIds.first(),
                        paidByName = members[participantIds.first()] ?: currentName,
                        date = LocalDateTime.now(),
                        splitMode = SplitMode.EQUAL,
                        participantIds = participantIds,
                        shares = participantIds.associateWith { share }
                    )
                )
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(androidx.compose.material3.MaterialTheme.colorScheme.background)
    ) {
        com.viznu.destiny.ui.components.StaticFlamingoBackground(
            tint = com.viznu.destiny.ui.theme.DestinyThemeTokens.extendedColors.finzoDecorationPink,
            accentTint = androidx.compose.material3.MaterialTheme.colorScheme.primary,
            oceanTint = com.viznu.destiny.ui.theme.DestinyThemeTokens.extendedColors.oceanAccent,
            modifier = Modifier.fillMaxSize()
        )
        NavHost(
            navController = navController,
            startDestination = Screen.Launch.route,
            modifier = Modifier.fillMaxSize()
        ) {
        composable(Screen.Launch.route) {
            val currentUid = com.viznu.destiny.data.auth.AuthService.currentUser?.uid
            val loggedIn = remember { currentUid != null }
            androidx.compose.runtime.LaunchedEffect(currentUid) {
                permissionsViewModel.refresh(currentUid)
            }
            AppLaunchSplashScreen(
                isLoggedIn = loggedIn,
                onFinished = { signedIn ->
                    val target = when {
                        !signedIn && !permissionsUiState.preferences.hasSeenOnboarding -> Screen.Onboarding.route
                        !signedIn -> Screen.Auth.route
                        !permissionsUiState.isPrivacyCompletedForCurrentUser ||
                            (!permissionsUiState.notificationPermissionGranted && !permissionsUiState.preferences.notificationOnboardingDecided) ||
                            (!permissionsUiState.hasLocationPermission && !permissionsUiState.preferences.locationOnboardingDecided) ->
                            Screen.PermissionsRoute.createRoute("flow")
                        else -> Screen.Home.route
                    }
                    navController.navigate(target) {
                        popUpTo(Screen.Launch.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Onboarding.route) {
            OnboardingScreen(
                onFinish = {
                    permissionsViewModel.markOnboardingSeen()
                    navController.navigate(Screen.Auth.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Auth.route) { backStackEntry ->
            val registeredEmail = backStackEntry.savedStateHandle.get<String>("registered_email").orEmpty()
            val statusMsg = if (registeredEmail.isNotBlank()) {
                "Account saved in Firebase! Sign in with your email and password."
            } else {
                null
            }
            AuthScreen(
                onAuthSuccess = {
                    personalizationViewModel.clearPersonalization()
                    permissionsViewModel.refresh(com.viznu.destiny.data.auth.AuthService.currentUser?.uid)
                    navController.navigate(Screen.PermissionsRoute.createRoute("flow")) {
                        popUpTo(Screen.Auth.route) { inclusive = true }
                    }
                },
                onRegisterClick = {
                    navController.navigate(Screen.Register.route)
                },
                prefillEmail = registeredEmail,
                initialStatusMessage = statusMsg
            )
        }

        composable(
            route = Screen.PermissionsRoute.route,
            arguments = listOf(
                navArgument("step") {
                    type = NavType.StringType
                    defaultValue = "flow"
                }
            )
        ) { backStackEntry ->
            val stepArg = backStackEntry.arguments?.getString("step") ?: "flow"
            val permCtx = androidx.compose.ui.platform.LocalContext.current
            PermissionsFlowScreen(
                permissionsViewModel = permissionsViewModel,
                initialStep = stepArg,
                onFinished = {
                    if (stepArg.equals("privacy", ignoreCase = true)) {
                        navController.popBackStack()
                    } else {
                        val hasLang = permCtx.getSharedPreferences("destiny_prefs", android.content.Context.MODE_PRIVATE)
                            .getBoolean("has_selected_language", false)
                        val nextDest = if (hasLang) Screen.Home.route else Screen.LanguageSelection.route
                        navController.navigate(nextDest) {
                            popUpTo(Screen.PermissionsRoute.route) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                permissionsViewModel = permissionsViewModel,
                onOpenPrivacyAndSecurity = {
                    navController.navigate(Screen.PermissionsRoute.createRoute("privacy"))
                },
                onSignedOut = {
                    personalizationViewModel.clearPersonalization()
                    navController.navigate(Screen.Auth.route) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                onBackToSignIn = { registeredEmail ->
                    if (!registeredEmail.isNullOrBlank()) {
                        navController.previousBackStackEntry
                            ?.savedStateHandle
                            ?.set("registered_email", registeredEmail)
                    }
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.LanguageSelection.route) {
            com.viznu.destiny.feature.onboarding.LanguageSelectionScreen(
                onLanguageConfirmed = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.LanguageSelection.route) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Screen.Loading.route,
            arguments = listOf(
                navArgument("headline") { type = NavType.StringType },
                navArgument("subtitle") { type = NavType.StringType },
                navArgument("next") {
                    type = NavType.StringType
                    defaultValue = Screen.Home.route
                }
            )
        ) { backStackEntry ->
            val headline = backStackEntry.arguments?.getString("headline") ?: "Loading..."
            val subtitle = backStackEntry.arguments?.getString("subtitle") ?: "Flying to your destination..."
            val nextRoute = backStackEntry.arguments?.getString("next") ?: Screen.Home.route
            FlamingoLoadingScreen(
                headline = headline,
                subtitle = subtitle,
                onFinished = {
                    navController.navigate(nextRoute) {
                        popUpTo(Screen.Loading.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.TravelModeSelection.route) {
            TravelModeSelectionScreen(
                onSelectPrivateTravel = { navController.navigate(Screen.PrivatePlanner.createRoute()) },
                onSelectPublicTravel = { navController.navigate(Screen.PublicPlanner.createRoute()) },
                onSelectOneDayTravel = { style -> navController.navigate(Screen.OneDayPlanner.createRoute(style.name)) },
                onJoinGroupClick = { navController.navigate(Screen.JoinTrip.route) },
                activeTrip = activeTrip,
                onArchiveCurrentTripAndPlanNew = {
                    scope.launch {
                        activeTrip?.let { repository.finishTrip(it.id) }
                        personalizationViewModel.clearPersonalization()
                    }
                },
                onBackClick = {
                    if (!navController.popBackStack()) {
                        navController.navigate(Screen.Home.route)
                    }
                }
            )
        }

        composable(
            route = Screen.PrivatePlanner.route,
            arguments = listOf(
                navArgument("destination") {
                    type = NavType.StringType
                    defaultValue = ""
                }
            )
        ) { backStackEntry ->
            val prefill = backStackEntry.arguments?.getString("destination").orEmpty()
            PrivateTripPlannerScreen(
                initialDestination = prefill,
                onBackClick = { navController.popBackStack() },
                onTripCreated = { createdTrip, cps ->
                    scope.launch {
                        repository.saveTrip(createdTrip)
                        repository.saveCheckpoints(createdTrip.id, cps)
                        personalizationViewModel.activateDestination(
                            destination = createdTrip.destination,
                            startDate = createdTrip.startDate.toString(),
                            endDate = createdTrip.endDate.toString()
                        )
                        navController.navigate(
                            Screen.Loading.createRoute(
                                headline = "Loading ${createdTrip.destination}",
                                subtitle = "Preparing your private route, checkpoints & budget...",
                                next = Screen.Home.route
                            )
                        ) {
                            popUpTo(Screen.PrivatePlanner.route) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(
            route = Screen.PublicPlanner.route,
            arguments = listOf(
                navArgument("destination") {
                    type = NavType.StringType
                    defaultValue = ""
                }
            )
        ) { backStackEntry ->
            val prefill = backStackEntry.arguments?.getString("destination").orEmpty()
            PublicTripPlannerScreen(
                initialDestination = prefill,
                onBackClick = { navController.popBackStack() },
                onTripCreated = { createdTrip ->
                    scope.launch {
                        repository.saveTrip(createdTrip)
                        personalizationViewModel.activateDestination(
                            destination = createdTrip.destination,
                            startDate = createdTrip.startDate.toString(),
                            endDate = createdTrip.endDate.toString()
                        )
                        navController.navigate(
                            Screen.Loading.createRoute(
                                headline = "Loading ${createdTrip.destination}",
                                subtitle = "Preparing your ${createdTrip.transportTypeName} journey...",
                                next = Screen.Home.route
                            )
                        ) {
                            popUpTo(Screen.PublicPlanner.route) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(
            route = Screen.OneDayPlanner.route,
            arguments = listOf(navArgument("style") { type = NavType.StringType })
        ) { backStackEntry ->
            val styleName = backStackEntry.arguments?.getString("style") ?: com.viznu.destiny.domain.model.TripStyle.GROUP.name
            val style = com.viznu.destiny.domain.model.TripStyle.entries.find { it.name == styleName }
                ?: com.viznu.destiny.domain.model.TripStyle.GROUP
            OneDayTripPlannerScreen(
                initialStyle = style,
                onBackClick = { navController.popBackStack() },
                onSwitchToMultiDay = { dest ->
                    navController.navigate(Screen.PrivatePlanner.createRoute(dest)) {
                        popUpTo(Screen.OneDayPlanner.route) { inclusive = true }
                    }
                },
                onTripCreated = { createdTrip ->
                    scope.launch {
                        repository.saveTrip(createdTrip)
                        personalizationViewModel.activateDestination(
                            destination = createdTrip.destination,
                            startDate = createdTrip.startDate.toString(),
                            endDate = createdTrip.endDate.toString()
                        )
                        navController.navigate(
                            Screen.Loading.createRoute(
                                headline = "Loading ${createdTrip.destination}",
                                subtitle = "Preparing your one-day outing...",
                                next = Screen.Home.route
                            )
                        ) {
                            popUpTo(Screen.OneDayPlanner.route) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(Screen.JoinTrip.route) {
            JoinTripScreen(
                onJoinSubmit = { code, name, affordAmount, suggestion ->
                    repository.joinTripByCode(code, name, affordAmount, suggestion).map { }
                },
                onJoinedSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.JoinTrip.route) { inclusive = true }
                    }
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.Checkpoints.route) {
            CheckpointsScreen(
                tripName = activeTrip?.name ?: "Private Trip",
                checkpoints = checkpoints,
                onAddCheckpoint = { name, notes -> scope.launch { repository.addCheckpoint(activeTripId, name, notes) } },
                onUpdateCheckpoint = { id, name, notes -> scope.launch { repository.updateCheckpoint(activeTripId, id, name, notes) } },
                onRemoveCheckpoint = { id -> scope.launch { repository.removeCheckpoint(activeTripId, id) } },
                onMoveCheckpoint = { id, up -> scope.launch { repository.moveCheckpoint(activeTripId, id, up) } },
                onToggleCompleted = { id -> scope.launch { repository.toggleCheckpointCompleted(activeTripId, id) } },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.TravelHistory.route) {
            TravelHistoryScreen(
                completedTrips = completedTrips,
                stats = journeyStats,
                onPlanNextAdventure = { navController.navigate(Screen.TravelModeSelection.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.GroupChat.route) {
            GroupChatScreen(
                activeTrip = activeTrip,
                messages = groupMessages,
                memberCount = members.size.coerceAtLeast(activeTrip?.memberCount ?: 1),
                onSendMessage = { text, imageUrl -> scope.launch { repository.sendGroupMessage(activeTripId, text, imageUrl) } },
                onPlanGroupTripClick = { navController.navigate(Screen.TravelModeSelection.route) },
                onJoinGroupClick = { navController.navigate(Screen.JoinTrip.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                activeTrip = activeTrip,
                wallet = wallet,
                expenses = expenses,
                participants = participants,
                onCreateTripClick = { prefillDest ->
                    if (prefillDest.isBlank()) {
                        navController.navigate(Screen.TravelModeSelection.route)
                    } else {
                        navController.navigate(Screen.PrivatePlanner.createRoute(prefillDest))
                    }
                },
                onAddExpenseClick = { navController.navigate(Screen.MyWallet.route) },
                onPlanTripClick = {
                    if (activeTrip != null) {
                        navController.navigate(Screen.TripHub.route)
                    } else {
                        navController.navigate(Screen.TravelModeSelection.route)
                    }
                },
                onStartJourneyClick = { navController.navigate(Screen.Map.createRoute("journey")) },
                onTripClick = { navController.navigate(Screen.TripHub.route) },
                onSeeAllActivityClick = { navController.navigate(Screen.ExpenseTimeline.route) },
                onOpenSharedExpenses = { navController.navigate(Screen.Wallet.route) },
                onProfileClick = { navController.navigate(Screen.Auth.route) },
                onLogoutClick = {
                    personalizationViewModel.clearPersonalization()
                    navController.navigate(Screen.Auth.route) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onOpenExploreIndia = { navController.navigate(Screen.ExploreIndia.route) },
                onOpenDiscovery = { navController.navigate(Screen.DiscoveryCarousel.route) },
                onOpenTravelHistory = { navController.navigate(Screen.TravelHistory.route) },
                onOpenTodoList = { navController.navigate(Screen.TodoList.route) },
                onOpenBillsRecords = { navController.navigate(Screen.BillsRecords.route) },
                onOpenEmergencySos = { navController.navigate(Screen.EmergencySos.route) },
                onOpenAiChat = { showGlobalAiChat = true },
                onOpenGroupChat = { navController.navigate(Screen.GroupChat.route) },
                checkpoints = checkpoints,
                onOpenCheckpointsClick = { navController.navigate(Screen.Checkpoints.route) },
                onOpenSettingsClick = { navController.navigate(Screen.Settings.route) },
                personalizationViewModel = personalizationViewModel,
                permissionsViewModel = permissionsViewModel,
                onApplyFinzoUpdate = { action -> handleFinzoUpdate(action) }
            )
        }

        composable(
            route = Screen.CreateTrip.route,
            arguments = listOf(
                navArgument("destination") {
                    type = NavType.StringType
                    defaultValue = ""
                }
            )
        ) { backStackEntry ->
            val prefill = backStackEntry.arguments?.getString("destination").orEmpty()
            CreateTripScreen(
                initialDestination = prefill,
                onTripCreated = { createdTrip ->
                    scope.launch {
                        repository.saveTrip(createdTrip)
                        personalizationViewModel.activateDestination(
                            destination = createdTrip.destination,
                            startDate = createdTrip.startDate.toString(),
                            endDate = createdTrip.endDate.toString()
                        )
                        navController.navigate(
                            Screen.Loading.createRoute(
                                headline = "Loading ${createdTrip.destination}",
                                subtitle = "Personalizing attractions, food, shopping & live weather..."
                            )
                        ) {
                            popUpTo(Screen.CreateTrip.route) { inclusive = true }
                        }
                    }
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.TripHub.route) {
            if (activeTrip != null) {
                val currentUid = com.viznu.destiny.data.auth.AuthService.currentUser?.uid ?: "local_user"
                TripHubScreen(
                    trip = activeTrip,
                    wallet = wallet,
                    participants = participants,
                    members = members,
                    expenses = expenses,
                    onOpenWalletClick = { navController.navigate(Screen.Wallet.route) },
                    onOpenTimelineClick = { navController.navigate(Screen.ExpenseTimeline.route) },
                    onOpenItineraryClick = { navController.navigate(Screen.Itinerary.route) },
                    onOpenDiscoveryClick = { navController.navigate(Screen.DiscoveryCarousel.route) },
                    onOpenWeatherClick = { navController.navigate(Screen.Weather.route) },
                    onOpenBudgetAdvisorClick = { navController.navigate(Screen.BudgetAdvisor.route) },
                    onInviteMembersClick = { navController.navigate(Screen.InviteMembers.route) },
                    onOpenCheckpointsClick = { navController.navigate(Screen.Checkpoints.route) },
                    onOpenHistoryClick = { navController.navigate(Screen.TravelHistory.route) },
                    onUpdateOwnInvestment = { invest, suggestion ->
                        scope.launch {
                            repository.updateParticipantInvestment(activeTripId, currentUid, invest, suggestion)
                        }
                    },
                    onAddPerson = { name, invest ->
                        scope.launch {
                            repository.addManualParticipant(activeTripId, name, invest)
                        }
                    },
                    onFinishTripConfirmed = {
                        scope.launch {
                            repository.finishTrip(activeTripId)
                            navController.navigate(Screen.TravelHistory.route) {
                                popUpTo(Screen.TripHub.route) { inclusive = true }
                            }
                        }
                    },
                    onBackClick = { navController.popBackStack() }
                )
            } else {
                NavFallbackEmptyScreen(
                    title = "Trip Hub",
                    emptyTitle = "No active trip selected",
                    emptyDescription = "Plan a new trip or join a friend's trip to unlock Trip Hub.",
                    buttonText = "Plan a Trip",
                    onAction = { navController.navigate(Screen.TravelModeSelection.route) },
                    onBackClick = { navController.popBackStack() }
                )
            }
        }

        composable(Screen.Wallet.route) {
            WalletScreen(
                wallet = wallet,
                members = members,
                participants = participants,
                expenses = expenses,
                tripOwnerId = activeTrip?.ownerId.orEmpty(),
                onBackClick = { navController.popBackStack() },
                onAddContribution = { memberId: String, amount: Double ->
                    scope.launch {
                        repository.addContribution(activeTripId, memberId, amount)
                    }
                },
                onAddExpense = { newExpense ->
                    scope.launch {
                        repository.addExpense(newExpense)
                    }
                },
                onExpenseClick = { expenseId ->
                    navController.navigate(Screen.ExpenseDetail.createRoute(expenseId))
                },
                onViewSettlementsClick = { navController.navigate(Screen.Settlements.route) },
                onPlanTripClick = { navController.navigate(Screen.TravelModeSelection.route) }
            )
        }

        composable(Screen.MyWallet.route) {
            MyWalletScreen(
                wallet = wallet,
                members = members,
                participants = participants,
                expenses = expenses,
                onBackClick = { navController.popBackStack() },
                onOpenSharedExpensesClick = { navController.navigate(Screen.Wallet.route) }
            )
        }

        composable(Screen.AddExpense.route) {
            AddExpenseScreen(
                tripId = activeTripId,
                members = members,
                onBackClick = { navController.popBackStack() },
                onExpenseSaved = { newExpense ->
                    scope.launch {
                        repository.addExpense(newExpense)
                        navController.popBackStack()
                    }
                }
            )
        }

        composable(Screen.ExpenseTimeline.route) {
            ExpenseTimelineScreen(
                expenses = expenses,
                onExpenseClick = { expenseId ->
                    navController.navigate(Screen.ExpenseDetail.createRoute(expenseId))
                },
                onAddExpenseClick = { navController.navigate(Screen.AddExpense.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.ExpenseDetail.route,
            arguments = listOf(navArgument("expenseId") { type = NavType.StringType })
        ) { backStackEntry ->
            val expenseId = backStackEntry.arguments?.getString("expenseId") ?: ""
            val expense = expenses.find { it.id == expenseId }
            if (expense != null) {
                ExpenseDetailScreen(
                    expense = expense,
                    memberNames = members,
                    onDeleteExpense = { id ->
                        scope.launch {
                            repository.deleteExpense(id)
                            navController.popBackStack()
                        }
                    },
                    onBackClick = { navController.popBackStack() }
                )
            } else {
                NavFallbackEmptyScreen(
                    title = "Expense Details",
                    emptyTitle = "Expense not found",
                    emptyDescription = "This expense may have been deleted or belongs to another trip.",
                    buttonText = "Back",
                    onAction = { navController.popBackStack() },
                    onBackClick = { navController.popBackStack() }
                )
            }
        }

        composable(Screen.Settlements.route) {
            SettlementScreen(
                members = members,
                expenses = expenses,
                wallet = wallet,
                participants = participants,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.InviteMembers.route) {
            if (activeTrip != null) {
                val currentUid = com.viznu.destiny.data.auth.AuthService.currentUser?.uid ?: "local_user"
                InviteMembersScreen(
                    tripName = activeTrip.name,
                    inviteCode = activeTrip.inviteCode,
                    invitation = invitation,
                    participants = participants,
                    isAdmin = activeTrip.ownerId == currentUid || activeTrip.ownerId.isBlank(),
                    onRotateInvitation = { scope.launch { repository.createOrRotateInvitation(activeTripId) } },
                    onRevokeInvitation = { scope.launch { repository.revokeInvitation(activeTripId) } },
                    onToggleJoinEnabled = { enabled -> scope.launch { repository.setJoinEnabled(activeTripId, enabled) } },
                    onApproveParticipant = { uid -> scope.launch { repository.approveParticipant(activeTripId, uid) } },
                    onRejectParticipant = { uid -> scope.launch { repository.rejectParticipant(activeTripId, uid) } },
                    onRemoveParticipant = { uid -> scope.launch { repository.removeParticipant(activeTripId, uid) } },
                    onBlockParticipant = { uid -> scope.launch { repository.blockParticipant(activeTripId, uid) } },
                    onAddPerson = { name, invest -> scope.launch { repository.addManualParticipant(activeTripId, name, invest) } },
                    onBackClick = { navController.popBackStack() }
                )
            } else {
                NavFallbackEmptyScreen(
                    title = "Group Invite",
                    emptyTitle = "No active trip",
                    emptyDescription = "Create or join a trip first before inviting travel companions.",
                    buttonText = "Plan a Trip",
                    onAction = { navController.navigate(Screen.TravelModeSelection.route) },
                    onBackClick = { navController.popBackStack() }
                )
            }
        }

        // ── Phase 5: AI Travel Intelligence Screens ──────────────

        composable(Screen.Itinerary.route) {
            if (activeTrip != null) {
                val pState by personalizationViewModel.uiState.collectAsState()
                ItineraryScreen(
                    tripId = activeTripId,
                    tripName = activeTrip.name,
                    destination = destination,
                    itineraryItems = itineraryItems,
                    onAddActivity = { item ->
                        scope.launch { repository.addItineraryItem(item) }
                    },
                    onDeleteActivity = { itemId ->
                        scope.launch { repository.deleteItineraryItem(itemId) }
                    },
                    onGenerateAiPlan = {
                        scope.launch {
                            val slots = pState.bundle?.miniItinerary.orEmpty()
                            if (slots.isNotEmpty()) {
                                slots.forEachIndexed { idx, slot ->
                                    val timeStr = when (slot.slot.lowercase()) {
                                        "morning" -> "08:30 AM"
                                        "afternoon" -> "01:30 PM"
                                        else -> "06:00 PM"
                                    }
                                    repository.addItineraryItem(
                                        ItineraryItem(
                                            id = "itin_ai_${System.currentTimeMillis()}_$idx",
                                            tripId = activeTripId,
                                            dayNumber = 1,
                                            time = timeStr,
                                            title = slot.title,
                                            description = slot.description,
                                            estimatedCost = 0.0,
                                            category = slot.category
                                        )
                                    )
                                }
                            } else {
                                personalizationViewModel.activateDestination(destination = destination.ifBlank { activeTrip.destination })
                            }
                        }
                    },
                    onBackClick = { navController.popBackStack() }
                )
            } else {
                NavFallbackEmptyScreen(
                    title = "Itinerary",
                    emptyTitle = "No active trip",
                    emptyDescription = "Plan a trip to start building your day-by-day schedule.",
                    buttonText = "Plan a Trip",
                    onAction = { navController.navigate(Screen.TravelModeSelection.route) },
                    onBackClick = { navController.popBackStack() }
                )
            }
        }

        composable(Screen.DiscoveryCarousel.route) {
            val pState by personalizationViewModel.uiState.collectAsState()
            val discDest = destination.ifBlank {
                pState.activeTripState.destination.ifBlank { "Chennai" }
            }
            androidx.compose.runtime.LaunchedEffect(discDest) {
                if (pState.bundle == null && !pState.isLoading) {
                    personalizationViewModel.activateDestination(destination = discDest)
                }
            }
            DiscoveryCarouselScreen(
                destination = discDest,
                highlights = highlights,
                bundle = pState.bundle,
                isLoading = pState.isLoading,
                onRefreshDiscovery = { personalizationViewModel.refreshPersonalization() },
                onAddToItinerary = { highlight ->
                    scope.launch {
                        repository.addItineraryItem(
                            ItineraryItem(
                                id = "itin_disc_${System.currentTimeMillis()}",
                                tripId = activeTripId,
                                dayNumber = 1,
                                time = "TBD",
                                title = highlight.name,
                                description = highlight.description,
                                estimatedCost = 0.0,
                                category = "Sightseeing"
                            )
                        )
                    }
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.Weather.route) {
            val pState by personalizationViewModel.uiState.collectAsState()
            val liveW = pState.bundle?.weather ?: pState.standaloneWeather
            val targetLoc = destination.ifBlank { pState.activeTripState.destination.ifBlank { "Chennai, India" } }
            androidx.compose.runtime.LaunchedEffect(targetLoc, liveW == null) {
                if (liveW == null && weather == null) {
                    personalizationViewModel.refreshWeather(targetLoc)
                }
            }
            val currentWeather = weather ?: if (liveW != null) {
                com.viznu.destiny.domain.model.WeatherForecast(
                    location = liveW.location,
                    currentTemp = liveW.currentTemp,
                    condition = liveW.condition,
                    rainProbability = liveW.rainProbability,
                    windSpeedKm = liveW.windSpeedKm,
                    humidityPct = liveW.humidityPct,
                    alert = if (liveW.rainProbability >= 50) liveW.travelSuggestion else null,
                    finzoMood = if (liveW.rainProbability >= 50) com.viznu.destiny.ui.components.FinzoMood.RAINY else com.viznu.destiny.ui.components.FinzoMood.SUNNY,
                    forecastDays = liveW.dailySlots.mapIndexed { idx, slot ->
                        com.viznu.destiny.domain.model.DailyWeather(
                            date = java.time.LocalDate.now().plusDays(idx.toLong()),
                            dayName = slot.dayLabel,
                            tempMax = slot.maxTemp,
                            tempMin = slot.minTemp,
                            condition = slot.condition,
                            rainProb = slot.rainProbability
                        )
                    },
                    lastUpdated = "Live Open-Meteo"
                )
            } else {
                com.viznu.destiny.domain.model.WeatherForecast(
                    location = targetLoc,
                    currentTemp = 27,
                    condition = "Partly Cloudy",
                    rainProbability = 15,
                    windSpeedKm = 12,
                    humidityPct = 65,
                    alert = null,
                    finzoMood = com.viznu.destiny.ui.components.FinzoMood.SUNNY,
                    forecastDays = listOf(
                        com.viznu.destiny.domain.model.DailyWeather(
                            date = java.time.LocalDate.now(),
                            dayName = "Today",
                            tempMax = 30,
                            tempMin = 24,
                            condition = "Partly Cloudy",
                            rainProb = 15
                        )
                    ),
                    lastUpdated = "Updating..."
                )
            }
            WeatherScreen(
                weather = currentWeather,
                onBackClick = { navController.popBackStack() },
                onRefreshClick = { personalizationViewModel.refreshWeather(targetLoc) }
            )
        }

        composable(Screen.BudgetAdvisor.route) {
            val totalBudget = activeTrip?.budget ?: wallet?.totalContributed ?: 5000.0
            val totalSpent = expenses.sumOf { it.amount }
            val days = (activeTrip?.durationDays ?: 1L).coerceAtLeast(1L).toDouble()
            val dailyLimit = totalBudget / days
            val burnRate = totalSpent / 1.0
            val isOverspend = burnRate > dailyLimit || totalSpent > totalBudget * 0.85
            val currentInsight = budgetInsight ?: com.viznu.destiny.domain.model.BudgetInsight(
                tripId = activeTripId,
                totalBudget = totalBudget,
                totalSpent = totalSpent,
                projectedTotalSpend = maxOf(totalSpent, burnRate * days),
                dailySpendLimit = dailyLimit,
                currentDailyBurnRate = burnRate,
                isOverspendingRisk = isOverspend,
                suggestions = listOf(
                    com.viznu.destiny.domain.model.BudgetSuggestion(
                        title = "Track Cash In & Cash Out Live",
                        description = "Record shared food and transport bills inside Shared Expenses so everyone stays within the ₹${dailyLimit.toInt()}/day target.",
                        potentialSavings = (totalBudget * 0.10).coerceAtLeast(200.0)
                    ),
                    com.viznu.destiny.domain.model.BudgetSuggestion(
                        title = "Keep Own Expenses Separate",
                        description = "Use the Own Expense option inside Cash Out for personal purchases so group averages remain fair.",
                        potentialSavings = null
                    )
                )
            )
            BudgetAdvisorScreen(
                insight = currentInsight,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.Map.route,
            arguments = listOf(
                navArgument("mode") {
                    type = NavType.StringType
                    defaultValue = "journey"
                }
            )
        ) { backStackEntry ->
            val modeArg = backStackEntry.arguments?.getString("mode").orEmpty()
            val initialMode = if (modeArg.equals("explore", ignoreCase = true)) {
                com.viznu.destiny.feature.map.DestinyMapMode.EXPLORE
            } else {
                com.viznu.destiny.feature.map.DestinyMapMode.JOURNEY
            }
            val mapWeather = pState.bundle?.weather ?: pState.standaloneWeather
            com.viznu.destiny.feature.map.MapScreen(
                initialMode = initialMode,
                weatherText = mapWeather?.let { "${it.currentTemp}°C" } ?: "26°C",
                activeTrip = activeTrip,
                liveJourney = liveJourney,
                checkpoints = checkpoints,
                onHomeClick = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) { inclusive = false }
                        launchSingleTop = true
                    }
                },
                onGroupChatClick = { navController.navigate(Screen.GroupChat.route) },
                onAddExpensesClick = { navController.navigate(Screen.MyWallet.route) },
                onPlanTripClick = { chosenDest ->
                    navController.navigate(
                        if (chosenDest.isBlank()) Screen.TravelModeSelection.route
                        else Screen.CreateTrip.createRoute(chosenDest)
                    )
                },
                onWeatherClick = { navController.navigate(Screen.Weather.route) },
                onProfileClick = { navController.navigate(Screen.Auth.route) },
                onBackToTripHubClick = { navController.navigate(Screen.TripHub.route) }
            )
        }

        // Redirect legacy Start Journey route to MapRoute with Journey mode preselected
        composable(Screen.LiveJourney.route) {
            androidx.compose.runtime.LaunchedEffect(Unit) {
                navController.navigate(Screen.Map.createRoute("journey")) {
                    popUpTo(Screen.LiveJourney.route) { inclusive = true }
                }
            }
        }

        composable(Screen.TodoList.route) {
            TodoListScreen(
                activeTripName = activeTrip?.name ?: "My India Trip",
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.EmergencySos.route) {
            EmergencySosScreen(
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.BillsRecords.route) {
            BillsRecordsScreen(
                activeTripName = activeTrip?.name ?: "My India Trip",
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.ExploreIndia.route) {
            ExploreIndiaScreen(
                onPlanTripToDestination = { chosenDest ->
                    navController.navigate(Screen.CreateTrip.createRoute(chosenDest))
                },
                onBackClick = { navController.popBackStack() }
            )
        }
        }

        // Global Draggable Floating FINZO AI Chat Widget across all sections
        if (currentRoute != Screen.Launch.route &&
            currentRoute != Screen.Onboarding.route &&
            currentRoute != Screen.Auth.route &&
            currentRoute != Screen.PermissionsRoute.route &&
            currentRoute != Screen.Settings.route &&
            currentRoute != Screen.LanguageSelection.route &&
            currentRoute != Screen.Loading.route &&
            currentRoute != Screen.GroupChat.route
        ) {
            var containerSize by remember { mutableStateOf(IntSize.Zero) }
            var fabOffsetX by remember { mutableFloatStateOf(0f) }
            var fabOffsetY by remember { mutableFloatStateOf(0f) }
            val density = LocalDensity.current
            val fabSizePx = with(density) { 64.dp.toPx() }
            val edgePadPx = with(density) { 16.dp.toPx() }
            val bottomBasePx = with(density) { (if (currentRoute == Screen.Home.route) 88.dp else 18.dp).toPx() }
            val topSafePx = with(density) { 72.dp.toPx() }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .onSizeChanged { containerSize = it }
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .navigationBarsPadding()
                        .padding(
                            end = 16.dp,
                            bottom = if (currentRoute == Screen.Home.route) 88.dp else 18.dp
                        )
                        .offset { IntOffset(fabOffsetX.roundToInt(), fabOffsetY.roundToInt()) }
                        .pointerInput(containerSize, currentRoute) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                val minX = -(containerSize.width - fabSizePx - edgePadPx * 2f).coerceAtLeast(0f)
                                val minY = -(containerSize.height - fabSizePx - bottomBasePx - topSafePx).coerceAtLeast(0f)
                                val maxY = (bottomBasePx - edgePadPx).coerceAtLeast(0f)
                                fabOffsetX = (fabOffsetX + dragAmount.x).coerceIn(minX, 0f)
                                fabOffsetY = (fabOffsetY + dragAmount.y).coerceIn(minY, maxY)
                            }
                        }
                ) {
                    com.viznu.destiny.ui.components.FinzoFab(
                        onClick = { showGlobalAiChat = true }
                    )
                }
            }
        }

        if (showGlobalAiChat) {
            FinzoChatbotDialog(
                activeTrip = activeTrip,
                wallet = wallet,
                activeDestination = pState.activeTripState.destination.takeIf { pState.activeTripState.isActive },
                interests = pState.activeTripState.interests.map { it.displayName },
                expenses = expenses,
                onSelectDestination = { dest -> personalizationViewModel.activateDestination(dest) },
                onApplyUpdate = { action -> scope.launch { handleFinzoUpdate(action) } },
                onDismiss = { showGlobalAiChat = false }
            )
        }
    }
}

@Composable
private fun NavFallbackEmptyScreen(
    title: String,
    emptyTitle: String,
    emptyDescription: String,
    buttonText: String,
    onAction: () -> Unit,
    onBackClick: () -> Unit
) {
    androidx.compose.material3.Scaffold(
        topBar = {
            com.viznu.destiny.ui.components.DestinyTopAppBar(
                title = title,
                onBackClick = onBackClick
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            com.viznu.destiny.ui.components.DestinyEmptyState(
                title = emptyTitle,
                description = emptyDescription,
                buttonText = buttonText,
                onButtonClick = onAction
            )
        }
    }
}
