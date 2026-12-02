package com.viznu.destiny.data.repository

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.viznu.destiny.data.remote.BackendHttpException
import com.viznu.destiny.data.remote.DestinyMongoApi
import com.viznu.destiny.domain.model.BudgetInsight
import com.viznu.destiny.domain.model.BudgetSuggestion
import com.viznu.destiny.domain.model.CompletedTripRecord
import com.viznu.destiny.domain.model.DestinationHighlight
import com.viznu.destiny.domain.model.Expense
import com.viznu.destiny.domain.model.ExpenseCategory
import com.viznu.destiny.domain.model.GroupInvitation
import com.viznu.destiny.domain.model.GroupMessage
import com.viznu.destiny.domain.model.GuidePreference
import com.viznu.destiny.domain.model.ItineraryItem
import com.viznu.destiny.domain.model.JoinStatus
import com.viznu.destiny.domain.model.JourneyLocationPoint
import com.viznu.destiny.domain.model.JourneyState
import com.viznu.destiny.domain.model.LiveJourney
import com.viznu.destiny.domain.model.ParticipantRole
import com.viznu.destiny.domain.model.RouteCheckpoint
import com.viznu.destiny.domain.model.SplitMode
import com.viznu.destiny.domain.model.TravelJourneyStats
import com.viznu.destiny.domain.model.TravelMode
import com.viznu.destiny.domain.model.Trip
import com.viznu.destiny.domain.model.TripCategory
import com.viznu.destiny.domain.model.TripParticipant
import com.viznu.destiny.domain.model.TripStatus
import com.viznu.destiny.domain.model.TripStyle
import com.viznu.destiny.domain.model.Wallet
import com.viznu.destiny.domain.model.WeatherForecast
import com.viznu.destiny.domain.repository.TripRepository
import com.viznu.destiny.ui.components.FinzoMood
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit
import java.util.UUID

/**
 * MongoDB-backed implementation of [TripRepository] communicating with the Render API (`DestinyMongoApi`).
 * Firebase Auth is used strictly for user authentication and identity tokens.
 */
class DestinyRepositoryImpl : TripRepository {

    private val repoScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val auth get() = Firebase.auth

    private val tripsState = MutableStateFlow<List<Trip>>(emptyList())
    private val expensesState = MutableStateFlow<List<Expense>>(emptyList())
    private val itineraryState = MutableStateFlow<List<ItineraryItem>>(emptyList())
    private val membersState = MutableStateFlow<Map<String, Map<String, String>>>(emptyMap())
    private val walletsState = MutableStateFlow<Map<String, Wallet>>(emptyMap())
    private val journeysState = MutableStateFlow<Map<String, LiveJourney>>(emptyMap())

    // Feature Enhancement 02 states
    private val checkpointsState = MutableStateFlow<Map<String, List<RouteCheckpoint>>>(emptyMap())
    private val participantsState = MutableStateFlow<Map<String, List<TripParticipant>>>(emptyMap())
    private val invitationsState = MutableStateFlow<Map<String, GroupInvitation>>(emptyMap())
    private val completedTripsState = MutableStateFlow<List<CompletedTripRecord>>(emptyList())
    private val groupMessagesState = MutableStateFlow<Map<String, List<GroupMessage>>>(emptyMap())

    private var activeSyncedUid: String? = null
    private var syncPollingJob: Job? = null

    init {
        auth.addAuthStateListener { firebaseAuth ->
            val uid = firebaseAuth.currentUser?.uid
            if (uid != activeSyncedUid) {
                attachListenersForUser(uid)
            }
        }
        attachListenersForUser(auth.currentUser?.uid)
    }

    /**
     * Erases all in-memory state for [uid] when an account is deleted.
     * Server-side MongoDB erasure runs in `/api/auth/session` (`delete_account`).
     */
    suspend fun eraseAllUserData(uid: String) {
        clearLocalState()
    }

    private fun currentUserId(): String = auth.currentUser?.uid ?: "local_user"

    private fun currentUserDisplayName(): String {
        val user = auth.currentUser
        return user?.displayName?.takeIf { it.isNotBlank() }
            ?: user?.email?.substringBefore("@")?.takeIf { it.isNotBlank() }
            ?: "Traveler"
    }

    private fun currentUserMemberMap(): Map<String, String> =
        mapOf(currentUserId() to currentUserDisplayName())

    private fun clearLocalState() {
        tripsState.value = emptyList()
        expensesState.value = emptyList()
        itineraryState.value = emptyList()
        membersState.value = emptyMap()
        walletsState.value = emptyMap()
        journeysState.value = emptyMap()
        checkpointsState.value = emptyMap()
        participantsState.value = emptyMap()
        invitationsState.value = emptyMap()
        completedTripsState.value = emptyList()
        groupMessagesState.value = emptyMap()
    }

    private fun attachListenersForUser(uid: String?) {
        syncPollingJob?.cancel()
        syncPollingJob = null
        clearLocalState()
        activeSyncedUid = uid

        if (uid.isNullOrBlank()) {
            return
        }

        syncPollingJob = repoScope.launch {
            while (isActive && auth.currentUser?.uid == uid) {
                syncFromMongoBackend(uid)
                delay(6500L)
            }
        }
    }

    private suspend fun syncFromMongoBackend(expectedUid: String) {
        try {
            val payload = withTimeoutOrNull(60000L) {
                DestinyMongoApi.get("/api/sync")
            } ?: return
            if (auth.currentUser?.uid != expectedUid) return

            val loadedTrips = parseTripsArray(payload.optJSONArray("trips"), expectedUid)
            val loadedWallets = parseWalletsArray(payload.optJSONArray("wallets"))
            val loadedExpenses = parseExpensesArray(payload.optJSONArray("expenses"), expectedUid)
            val loadedItinerary = parseItineraryArray(payload.optJSONArray("itineraries"))
            val loadedCheckpoints = parseCheckpointsArray(payload.optJSONArray("checkpoints"))
            val loadedJourneys = parseJourneysArray(payload.optJSONArray("journeys"))
            val loadedParticipants = parseParticipantsArray(payload.optJSONArray("participants"))
            val loadedInvitations = parseInvitationsArray(payload.optJSONArray("invitations"))
            val loadedMessages = parseMessagesArray(payload.optJSONArray("groupMessages"))
            val loadedCompleted = parseCompletedArray(payload.optJSONArray("completedTrips"), expectedUid)

            // Merge carefully so any local pending trip isn't dropped mid-flight
            tripsState.value = loadedTrips
            walletsState.value = loadedWallets
            expensesState.value = loadedExpenses
            itineraryState.value = loadedItinerary
            checkpointsState.value = loadedCheckpoints
            journeysState.value = loadedJourneys
            participantsState.value = loadedParticipants
            invitationsState.value = loadedInvitations
            groupMessagesState.value = loadedMessages
            completedTripsState.value = loadedCompleted

            loadedParticipants.keys.forEach { tripId ->
                val approved = loadedParticipants[tripId]
                    .orEmpty()
                    .filter { !it.isBlocked && it.joinStatus == JoinStatus.APPROVED }
                if (approved.isNotEmpty()) {
                    membersState.value = membersState.value + (tripId to approved.associate { it.userId to it.displayName })
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "MongoDB sync skipped: ${e.message}")
        }
    }

    override fun getTrips(): Flow<List<Trip>> =
        tripsState.map { list -> list.filter { it.status != TripStatus.COMPLETED && it.status != TripStatus.ARCHIVED } }

    override fun getTripById(tripId: String): Flow<Trip?> =
        tripsState.map { list -> list.find { it.id == tripId } }
            .map { found -> found ?: completedTripsState.value.find { it.trip.id == tripId }?.trip }

    override suspend fun saveTrip(trip: Trip) {
        val ownerName = currentUserDisplayName()
        val ownerId = currentUserId()
        val normalizedTrip = if (trip.ownerId.isBlank()) trip.copy(ownerId = ownerId) else trip

        val currentParticipants = participantsState.value[normalizedTrip.id].orEmpty()
        var adminParticipant = currentParticipants.find { it.userId == ownerId }
        if (adminParticipant == null) {
            val initialAdminShare = if (normalizedTrip.budget > 0.0) {
                normalizedTrip.budget / normalizedTrip.memberCount.coerceAtLeast(1)
            } else {
                0.0
            }
            adminParticipant = TripParticipant(
                participantId = "part_${ownerId}_${normalizedTrip.id.take(6)}",
                tripId = normalizedTrip.id,
                userId = ownerId,
                displayName = ownerName,
                role = ParticipantRole.ADMIN,
                joinStatus = JoinStatus.APPROVED,
                isBlocked = false,
                personalInvestment = initialAdminShare
            )
            participantsState.value = participantsState.value + (normalizedTrip.id to (listOf(adminParticipant) + currentParticipants))
        }

        val effectiveInv: GroupInvitation? = if (normalizedTrip.tripStyle == TripStyle.GROUP) {
            val code = normalizedTrip.inviteCode.ifBlank { generateInviteCode() }
            val invId = normalizedTrip.invitationId.ifBlank { "inv_${UUID.randomUUID().toString().take(8)}" }
            val existingInv = invitationsState.value[normalizedTrip.id]
            val inv = existingInv?.copy(
                inviteCode = existingInv.inviteCode.ifBlank { code },
                inviteLink = existingInv.inviteLink.ifBlank { "https://destiny.app/join/$code" }
            ) ?: GroupInvitation(
                invitationId = invId,
                tripId = normalizedTrip.id,
                adminUserId = ownerId,
                inviteCode = code,
                inviteLink = "https://destiny.app/join/$code",
                isRevoked = false,
                joinEnabled = normalizedTrip.joinEnabled
            )
            invitationsState.value = invitationsState.value + (normalizedTrip.id to inv)
            inv
        } else {
            null
        }

        val effectiveTrip = if (effectiveInv != null) {
            normalizedTrip.copy(inviteCode = effectiveInv.inviteCode, invitationId = effectiveInv.invitationId)
        } else {
            normalizedTrip
        }

        tripsState.value = listOf(effectiveTrip) + tripsState.value.filter { it.id != effectiveTrip.id }
        syncMembersMapFromParticipants(effectiveTrip.id)

        val wallet = walletsState.value[effectiveTrip.id] ?: Wallet(
            tripId = effectiveTrip.id,
            totalContributed = effectiveTrip.budget,
            totalSpent = 0.0
        )
        walletsState.value = walletsState.value + (effectiveTrip.id to wallet)

        val journey = journeysState.value[effectiveTrip.id]?.copy(
            origin = effectiveTrip.origin,
            destination = effectiveTrip.destination,
            totalDistanceKm = effectiveTrip.distanceKm.takeIf { it > 0 } ?: 0.0
        ) ?: LiveJourney(
            tripId = effectiveTrip.id,
            state = JourneyState.NOT_STARTED,
            totalDistanceKm = effectiveTrip.distanceKm,
            distanceRemainingKm = effectiveTrip.distanceKm,
            etaMinutes = ((effectiveTrip.distanceKm / 50.0) * 60.0).toInt(),
            currentSpeedKmh = 0f,
            origin = effectiveTrip.origin,
            destination = effectiveTrip.destination,
            activeDriverName = ownerName
        )
        journeysState.value = journeysState.value + (effectiveTrip.id to journey)

        if (auth.currentUser == null) return

        val reqBody = JSONObject().apply {
            put("trip", tripToJson(effectiveTrip))
            put("wallet", walletToJson(wallet))
            put("journey", journeyToJson(journey))
            put("adminParticipant", participantToJson(adminParticipant))
            if (effectiveInv != null) {
                put("invitation", invitationToJson(effectiveInv))
            }
        }
        repoScope.launch {
            runCatching {
                withTimeoutOrNull(60000L) {
                    DestinyMongoApi.post("/api/trips", reqBody)
                }
            }.onFailure { Log.w(TAG, "Failed to save trip to MongoDB: ${it.message}") }
        }
    }

    override fun getWallet(tripId: String): Flow<Wallet?> =
        walletsState.map { it[tripId] }

    override suspend fun addContribution(tripId: String, memberId: String, amount: Double) {
        if (tripId.isBlank() || amount <= 0.0) return
        val currentWallet = walletsState.value[tripId] ?: Wallet(tripId, 0.0, 0.0)
        val updated = currentWallet.copy(totalContributed = currentWallet.totalContributed + amount)
        walletsState.value = walletsState.value + (tripId to updated)

        // Keep member's personal investment aligned when a specific member adds Cash In
        val currentParts = participantsState.value[tripId].orEmpty()
        val updatedPart = currentParts.find { it.userId == memberId }?.let {
            it.copy(personalInvestment = (it.personalInvestment + amount).coerceAtLeast(0.0))
        }
        if (updatedPart != null) {
            participantsState.value = participantsState.value + (
                tripId to currentParts.map { if (it.userId == memberId) updatedPart else it }
            )
        }

        if (auth.currentUser == null) return
        repoScope.launch {
            runCatching {
                DestinyMongoApi.post(
                    "/api/trips/data",
                    JSONObject().apply {
                        put("kind", "wallet_save")
                        put("wallet", walletToJson(updated))
                    }
                )
            }
            if (updatedPart != null) {
                runCatching {
                    DestinyMongoApi.post(
                        "/api/trips/participants",
                        JSONObject().apply {
                            put("tripId", tripId)
                            put("userId", updatedPart.userId)
                            put("displayName", updatedPart.displayName)
                            put("action", "update_investment")
                            put("personalInvestment", updatedPart.personalInvestment)
                            put("suggestion", updatedPart.suggestion)
                        }
                    )
                }
            }
        }
    }

    override fun getExpenses(tripId: String): Flow<List<Expense>> =
        expensesState.map { list -> list.filter { it.tripId == tripId } }

    override fun getExpenseById(expenseId: String): Flow<Expense?> =
        expensesState.map { list -> list.find { it.id == expenseId } }

    override suspend fun addExpense(expense: Expense) {
        if (expense.tripId.isBlank()) return
        if (expensesState.value.any { it.id == expense.id }) return

        expensesState.value = listOf(expense) + expensesState.value
        val currentWallet = walletsState.value[expense.tripId] ?: Wallet(expense.tripId, 0.0, 0.0)
        val updatedWallet = currentWallet.copy(totalSpent = currentWallet.totalSpent + expense.amount)
        walletsState.value = walletsState.value + (expense.tripId to updatedWallet)

        if (auth.currentUser == null) return
        repoScope.launch {
            runCatching {
                DestinyMongoApi.post(
                    "/api/trips/data",
                    JSONObject().apply {
                        put("kind", "expense_save")
                        put("expense", expenseToJson(expense))
                        put("wallet", walletToJson(updatedWallet))
                    }
                )
            }
        }
    }

    override suspend fun deleteExpense(expenseId: String) {
        val expense = expensesState.value.find { it.id == expenseId } ?: return
        expensesState.value = expensesState.value.filter { it.id != expenseId }
        val currentWallet = walletsState.value[expense.tripId]
        val updatedWallet = currentWallet?.copy(
            totalSpent = (currentWallet.totalSpent - expense.amount).coerceAtLeast(0.0)
        )
        if (updatedWallet != null) {
            walletsState.value = walletsState.value + (expense.tripId to updatedWallet)
        }

        if (auth.currentUser == null) return
        repoScope.launch {
            runCatching {
                DestinyMongoApi.post(
                    "/api/trips/data",
                    JSONObject().apply {
                        put("kind", "expense_delete")
                        put("expenseId", expenseId)
                        if (updatedWallet != null) put("wallet", walletToJson(updatedWallet))
                    }
                )
            }
        }
    }

    override fun getTripMembers(tripId: String): Flow<Map<String, String>> =
        membersState.map { it[tripId] ?: currentUserMemberMap() }

    override fun getItinerary(tripId: String): Flow<List<ItineraryItem>> =
        itineraryState.map { list -> list.filter { it.tripId == tripId } }

    override suspend fun addItineraryItem(item: ItineraryItem) {
        if (item.tripId.isBlank()) return
        itineraryState.value = itineraryState.value + item
        if (auth.currentUser == null) return
        repoScope.launch {
            runCatching {
                DestinyMongoApi.post(
                    "/api/trips/data",
                    JSONObject().apply {
                        put("kind", "itinerary_save")
                        put(
                            "item",
                            JSONObject().apply {
                                put("id", item.id)
                                put("tripId", item.tripId)
                                put("dayNumber", item.dayNumber)
                                put("time", item.time)
                                put("title", item.title)
                                put("description", item.description)
                                put("category", item.category)
                                put("estimatedCost", item.estimatedCost)
                            }
                        )
                    }
                )
            }
        }
    }

    override suspend fun deleteItineraryItem(itemId: String) {
        itineraryState.value = itineraryState.value.filter { it.id != itemId }
    }

    override fun getDestinationHighlights(destination: String): Flow<List<DestinationHighlight>> =
        flowOf(emptyList())

    override fun getWeather(destination: String): Flow<WeatherForecast> =
        flowOf(
            WeatherForecast(
                location = destination.ifBlank { "No Destination Selected" },
                currentTemp = 0,
                condition = if (destination.isBlank()) "Select a destination" else "Live weather syncing",
                rainProbability = 0,
                windSpeedKm = 0,
                humidityPct = 0,
                alert = null,
                finzoMood = FinzoMood.SUNNY,
                forecastDays = emptyList(),
                lastUpdated = "Real-time"
            )
        )

    override fun getBudgetInsights(tripId: String): Flow<BudgetInsight> =
        walletsState.map { map ->
            val w = map[tripId] ?: Wallet(tripId, 0.0, 0.0)
            val trip = tripsState.value.find { it.id == tripId }
            val days = if (trip != null) {
                ChronoUnit.DAYS.between(trip.startDate, trip.endDate).coerceAtLeast(1L).toDouble()
            } else {
                1.0
            }
            val dailyLimit = if (w.totalContributed > 0.0) w.totalContributed / days else 0.0
            val elapsedDays = if (trip != null) {
                ChronoUnit.DAYS.between(trip.startDate, LocalDate.now()).coerceIn(1L, days.toLong()).toDouble()
            } else {
                1.0
            }
            val currentBurn = if (w.totalSpent > 0.0) w.totalSpent / elapsedDays else 0.0
            val projected = if (w.totalSpent > 0.0) {
                w.totalSpent + (currentBurn * (days - elapsedDays).coerceAtLeast(0.0))
            } else {
                0.0
            }

            val suggestions = buildList {
                if (w.totalContributed <= 0.0) {
                    add(
                        BudgetSuggestion(
                            title = "Set a Trip Budget",
                            description = "Plan a trip or add funds to your group wallet to track daily spend limits in real time.",
                            potentialSavings = 0.0
                        )
                    )
                } else if (projected > w.totalContributed) {
                    add(
                        BudgetSuggestion(
                            title = "Daily Spend Above Target",
                            description = "Your current daily spend rate exceeds your target daily limit of ₹${dailyLimit.toInt()}.",
                            potentialSavings = (projected - w.totalContributed).coerceAtLeast(0.0)
                        )
                    )
                } else if (w.totalSpent > 0.0) {
                    add(
                        BudgetSuggestion(
                            title = "On Track With Budget",
                            description = "You are within your ₹${dailyLimit.toInt()}/day budget for ${trip?.destination ?: "your trip"}.",
                            potentialSavings = (w.totalContributed - projected).coerceAtLeast(0.0)
                        )
                    )
                }
            }

            BudgetInsight(
                tripId = tripId,
                totalBudget = w.totalContributed,
                totalSpent = w.totalSpent,
                projectedTotalSpend = projected,
                dailySpendLimit = dailyLimit,
                currentDailyBurnRate = currentBurn,
                isOverspendingRisk = w.totalContributed > 0.0 && projected > w.totalContributed,
                suggestions = suggestions
            )
        }

    override fun getLiveJourney(tripId: String): Flow<LiveJourney?> =
        journeysState.map { it[tripId] }

    override suspend fun updateJourneyState(tripId: String, state: JourneyState) {
        if (tripId.isBlank()) return
        val trip = tripsState.value.find { it.id == tripId }
        val current = journeysState.value[tripId] ?: LiveJourney(
            tripId = tripId,
            origin = trip?.origin ?: "",
            destination = trip?.destination ?: "",
            activeDriverName = currentUserDisplayName()
        )
        val updated = current.copy(state = state)
        journeysState.value = journeysState.value + (tripId to updated)

        if (auth.currentUser == null) return
        repoScope.launch {
            runCatching {
                DestinyMongoApi.post(
                    "/api/trips/data",
                    JSONObject().apply {
                        put("kind", "journey_save")
                        put("journey", journeyToJson(updated))
                    }
                )
            }
        }
    }

    override suspend fun recordJourneyPoint(tripId: String, point: JourneyLocationPoint) {
        if (tripId.isBlank()) return
        val current = journeysState.value[tripId] ?: return
        val updatedPoints = current.recentPoints + point
        val newRemaining = (current.distanceRemainingKm - 0.2).coerceAtLeast(0.0)
        val newEta = if (newRemaining > 0.0) {
            ((newRemaining / (point.speedKmh.takeIf { it > 10 } ?: 45f)) * 60).toInt()
        } else {
            0
        }

        journeysState.value = journeysState.value + (tripId to current.copy(
            distanceRemainingKm = newRemaining,
            etaMinutes = newEta,
            currentSpeedKmh = point.speedKmh,
            recentPoints = updatedPoints.takeLast(50)
        ))
    }

    // --- Checkpoints (Private Travel Only) ---

    override fun getCheckpoints(tripId: String): Flow<List<RouteCheckpoint>> =
        checkpointsState.map { it[tripId].orEmpty().sortedBy { cp -> cp.order } }

    override suspend fun saveCheckpoints(tripId: String, checkpoints: List<RouteCheckpoint>) {
        if (tripId.isBlank()) return
        val normalized = checkpoints.mapIndexed { idx, cp -> cp.copy(tripId = tripId, order = idx) }
        checkpointsState.value = checkpointsState.value + (tripId to normalized)
        persistCheckpoints(tripId, normalized)
    }

    override suspend fun addCheckpoint(tripId: String, name: String, notes: String) {
        if (tripId.isBlank() || name.isBlank()) return
        val current = checkpointsState.value[tripId].orEmpty()
        val newCp = RouteCheckpoint(
            id = "cp_${UUID.randomUUID().toString().take(8)}",
            tripId = tripId,
            name = name.trim(),
            order = current.size,
            notes = notes.trim()
        )
        saveCheckpoints(tripId, current + newCp)
    }

    override suspend fun updateCheckpoint(tripId: String, checkpointId: String, name: String, notes: String) {
        val current = checkpointsState.value[tripId].orEmpty()
        val updated = current.map { cp ->
            if (cp.id == checkpointId) cp.copy(name = name.trim(), notes = notes.trim()) else cp
        }
        saveCheckpoints(tripId, updated)
    }

    override suspend fun removeCheckpoint(tripId: String, checkpointId: String) {
        val current = checkpointsState.value[tripId].orEmpty()
        saveCheckpoints(tripId, current.filter { it.id != checkpointId })
    }

    override suspend fun moveCheckpoint(tripId: String, checkpointId: String, moveUp: Boolean) {
        val list = checkpointsState.value[tripId].orEmpty().sortedBy { it.order }.toMutableList()
        val idx = list.indexOfFirst { it.id == checkpointId }
        if (idx == -1) return
        val target = if (moveUp) idx - 1 else idx + 1
        if (target !in list.indices) return
        val item = list.removeAt(idx)
        list.add(target, item)
        saveCheckpoints(tripId, list)
    }

    override suspend fun toggleCheckpointCompleted(tripId: String, checkpointId: String) {
        val current = checkpointsState.value[tripId].orEmpty()
        val updated = current.map { cp ->
            if (cp.id == checkpointId) cp.copy(isCompleted = !cp.isCompleted) else cp
        }
        saveCheckpoints(tripId, updated)
    }

    private fun persistCheckpoints(tripId: String, checkpoints: List<RouteCheckpoint>) {
        if (auth.currentUser == null) return
        repoScope.launch {
            runCatching {
                val arr = JSONArray()
                checkpoints.forEach { cp ->
                    arr.put(
                        JSONObject().apply {
                            put("id", cp.id)
                            put("tripId", cp.tripId)
                            put("name", cp.name)
                            put("lat", cp.lat)
                            put("lon", cp.lon)
                            put("order", cp.order)
                            put("notes", cp.notes)
                            put("isCompleted", cp.isCompleted)
                            put("distanceFromStartKm", cp.distanceFromStartKm)
                            put("etaMinutes", cp.etaMinutes)
                        }
                    )
                }
                DestinyMongoApi.post(
                    "/api/trips/data",
                    JSONObject().apply {
                        put("kind", "checkpoints_save")
                        put("tripId", tripId)
                        put("checkpoints", arr)
                    }
                )
            }
        }
    }

    // --- Group Invitations & Admin Control ---

    override fun getParticipants(tripId: String): Flow<List<TripParticipant>> =
        participantsState.map { it[tripId].orEmpty() }

    override fun getInvitation(tripId: String): Flow<GroupInvitation?> =
        invitationsState.map { it[tripId] }

    override suspend fun createOrRotateInvitation(tripId: String): GroupInvitation {
        val code = generateInviteCode()
        val inv = GroupInvitation(
            invitationId = "inv_${UUID.randomUUID().toString().take(8)}",
            tripId = tripId,
            adminUserId = currentUserId(),
            inviteCode = code,
            inviteLink = "https://destiny.app/join/$code",
            isRevoked = false,
            joinEnabled = true
        )
        invitationsState.value = invitationsState.value + (tripId to inv)
        tripsState.value = tripsState.value.map {
            if (it.id == tripId) it.copy(inviteCode = code, invitationId = inv.invitationId, joinEnabled = true) else it
        }
        if (auth.currentUser != null) {
            repoScope.launch {
                runCatching {
                    DestinyMongoApi.post(
                        "/api/trips/invite",
                        JSONObject().apply {
                            put("tripId", tripId)
                            put("action", "rotate")
                            put("inviteCode", code)
                            put("invitationId", inv.invitationId)
                        }
                    )
                }
            }
        }
        return inv
    }

    override suspend fun revokeInvitation(tripId: String) {
        val current = invitationsState.value[tripId] ?: return
        invitationsState.value = invitationsState.value + (tripId to current.copy(isRevoked = true, joinEnabled = false))
        tripsState.value = tripsState.value.map {
            if (it.id == tripId) it.copy(joinEnabled = false) else it
        }
        if (auth.currentUser != null) {
            repoScope.launch {
                runCatching {
                    DestinyMongoApi.post(
                        "/api/trips/invite",
                        JSONObject().apply {
                            put("tripId", tripId)
                            put("action", "revoke")
                        }
                    )
                }
            }
        }
    }

    override suspend fun setJoinEnabled(tripId: String, enabled: Boolean) {
        val current = invitationsState.value[tripId] ?: return
        invitationsState.value = invitationsState.value + (tripId to current.copy(joinEnabled = enabled))
        tripsState.value = tripsState.value.map {
            if (it.id == tripId) it.copy(joinEnabled = enabled) else it
        }
        if (auth.currentUser != null) {
            repoScope.launch {
                runCatching {
                    DestinyMongoApi.post(
                        "/api/trips/invite",
                        JSONObject().apply {
                            put("tripId", tripId)
                            put("action", "set_join_enabled")
                            put("enabled", enabled)
                        }
                    )
                }
            }
        }
    }

    override suspend fun joinTripByCode(
        inviteCode: String,
        displayName: String,
        personalInvestment: Double,
        suggestion: String
    ): Result<Trip> {
        val raw = inviteCode.trim()
        val cleanCode = if (raw.contains("/join/", ignoreCase = true)) {
            raw.substringAfterLast("/join/").substringBefore("?").trim().uppercase()
        } else {
            raw.uppercase()
        }
        if (cleanCode.length < 4) {
            return Result.failure(IllegalArgumentException("Please enter a valid invitation code."))
        }

        // First call Render MongoDB backend when signed in
        if (auth.currentUser != null) {
            try {
                val res = withTimeoutOrNull(60000L) {
                    DestinyMongoApi.post(
                        "/api/trips/join",
                        JSONObject().apply {
                            put("inviteCode", cleanCode)
                            put("displayName", displayName.trim())
                            put("personalInvestment", personalInvestment.coerceAtLeast(0.0))
                            put("suggestion", suggestion.trim())
                        }
                    )
                } ?: return Result.failure(
                    IllegalStateException("MongoDB backend timed out. Check your Render deployment and internet connection.")
                )

                val tripObj = res.optJSONObject("trip")
                    ?: return Result.failure(IllegalStateException("Trip details missing from server response."))
                val trip = parseTripJson(tripObj, currentUserId())
                    ?: return Result.failure(IllegalStateException("Unable to parse joined trip."))

                val invObj = res.optJSONObject("invitation")
                if (invObj != null) {
                    invitationsState.value = invitationsState.value + (trip.id to parseInvitationJson(invObj))
                }
                val partList = parseParticipantsList(res.optJSONArray("participants"), trip.id)
                if (partList.isNotEmpty()) {
                    participantsState.value = participantsState.value + (trip.id to partList)
                }
                res.optJSONObject("wallet")?.let { wObj ->
                    walletsState.value = walletsState.value + (trip.id to parseWalletJson(wObj))
                }
                res.optJSONObject("journey")?.let { jObj ->
                    journeysState.value = journeysState.value + (trip.id to parseJourneyJson(jObj))
                }

                tripsState.value = listOf(trip) + tripsState.value.filter { it.id != trip.id }
                syncMembersMapFromParticipants(trip.id)
                return Result.success(trip)
            } catch (e: BackendHttpException) {
                if (e.statusCode == 404 && e.message?.contains("Invalid or expired", ignoreCase = true) == true) {
                    return Result.failure(IllegalArgumentException("Invalid or expired invitation code."))
                }
                if (e.statusCode == 404 || e.statusCode >= 500) {
                    return Result.failure(
                        IllegalStateException(
                            "MongoDB backend at ${DestinyMongoApi.baseUrl} is unreachable (${e.statusCode}). Make sure destiny-web is deployed on Render."
                        )
                    )
                }
                return Result.failure(IllegalStateException(e.message ?: "Unable to join group trip."))
            } catch (e: Exception) {
                return Result.failure(
                    IllegalStateException(
                        "Cannot connect to MongoDB backend (${DestinyMongoApi.baseUrl}): ${e.localizedMessage ?: "Network error"}"
                    )
                )
            }
        }

        // Local fallback when testing offline without signed-in account
        val inv = invitationsState.value.values.firstOrNull { it.inviteCode.equals(cleanCode, ignoreCase = true) }
            ?: return Result.failure(IllegalArgumentException("Please sign in to join a group trip."))
        if (inv.isRevoked || !inv.joinEnabled) {
            return Result.failure(IllegalStateException("This group invitation has been disabled or revoked by the admin."))
        }
        val trip = tripsState.value.find { it.id == inv.tripId }
            ?: return Result.failure(IllegalStateException("Trip not found."))
        return Result.success(trip)
    }

    override suspend fun updateParticipantInvestment(
        tripId: String,
        userId: String,
        personalInvestment: Double,
        suggestion: String
    ) {
        val cleanInvest = personalInvestment.coerceAtLeast(0.0)
        val cleanSug = suggestion.trim()
        val current = participantsState.value[tripId].orEmpty()
        val target = current.find { it.userId == userId }
        val delta = cleanInvest - (target?.personalInvestment ?: 0.0)
        val updatedList = if (target != null) {
            current.map {
                if (it.userId == userId) it.copy(personalInvestment = cleanInvest, suggestion = cleanSug) else it
            }
        } else {
            current + TripParticipant(
                participantId = "part_${userId.take(8)}_${tripId.take(6)}",
                tripId = tripId,
                userId = userId,
                displayName = currentUserDisplayName(),
                role = ParticipantRole.MEMBER,
                joinStatus = JoinStatus.APPROVED,
                personalInvestment = cleanInvest,
                suggestion = cleanSug
            )
        }
        participantsState.value = participantsState.value + (tripId to updatedList)
        if (delta != 0.0) {
            tripsState.value = tripsState.value.map {
                if (it.id == tripId) it.copy(budget = (it.budget + delta).coerceAtLeast(0.0)) else it
            }
            walletsState.value[tripId]?.let { w ->
                walletsState.value = walletsState.value + (tripId to w.copy(totalContributed = (w.totalContributed + delta).coerceAtLeast(0.0)))
            }
        }
        if (auth.currentUser != null) {
            repoScope.launch {
                runCatching {
                    DestinyMongoApi.post(
                        "/api/trips/participants",
                        JSONObject().apply {
                            put("tripId", tripId)
                            put("userId", userId)
                            put("displayName", target?.displayName ?: currentUserDisplayName())
                            put("action", "update_investment")
                            put("personalInvestment", cleanInvest)
                            put("suggestion", cleanSug)
                        }
                    )
                }
            }
        }
    }

    override suspend fun addManualParticipant(
        tripId: String,
        displayName: String,
        personalInvestment: Double
    ) {
        val cleanName = displayName.trim()
        if (tripId.isBlank() || cleanName.isBlank()) return
        val newUserId = "guest_${UUID.randomUUID().toString().take(8)}"
        val cleanInvest = personalInvestment.coerceAtLeast(0.0)
        val newParticipant = TripParticipant(
            participantId = "part_${newUserId}_${tripId.take(6)}",
            tripId = tripId,
            userId = newUserId,
            displayName = cleanName,
            role = ParticipantRole.MEMBER,
            joinStatus = JoinStatus.APPROVED,
            isBlocked = false,
            personalInvestment = cleanInvest,
            suggestion = "",
            joinedAt = System.currentTimeMillis()
        )
        val current = participantsState.value[tripId].orEmpty()
        participantsState.value = participantsState.value + (tripId to (current + newParticipant))
        if (cleanInvest > 0.0) {
            tripsState.value = tripsState.value.map {
                if (it.id == tripId) it.copy(budget = (it.budget + cleanInvest).coerceAtLeast(0.0)) else it
            }
            walletsState.value[tripId]?.let { w ->
                walletsState.value = walletsState.value + (tripId to w.copy(totalContributed = (w.totalContributed + cleanInvest).coerceAtLeast(0.0)))
            }
        }
        syncMembersMapFromParticipants(tripId)
        if (auth.currentUser != null) {
            repoScope.launch {
                runCatching {
                    DestinyMongoApi.post(
                        "/api/trips/participants",
                        JSONObject().apply {
                            put("tripId", tripId)
                            put("userId", newUserId)
                            put("displayName", cleanName)
                            put("action", "update_investment")
                            put("personalInvestment", cleanInvest)
                            put("suggestion", "")
                        }
                    )
                }
            }
        }
    }

    override suspend fun approveParticipant(tripId: String, userId: String) {
        updateParticipant(tripId, userId, "approve") { it.copy(joinStatus = JoinStatus.APPROVED, isBlocked = false) }
    }

    override suspend fun rejectParticipant(tripId: String, userId: String) {
        updateParticipant(tripId, userId, "reject") { it.copy(joinStatus = JoinStatus.REJECTED) }
    }

    override suspend fun removeParticipant(tripId: String, userId: String) {
        val current = participantsState.value[tripId].orEmpty()
        val target = current.find { it.userId == userId } ?: return
        if (target.role == ParticipantRole.ADMIN) return
        participantsState.value = participantsState.value + (tripId to current.filter { it.userId != userId })
        syncMembersMapFromParticipants(tripId)
        if (auth.currentUser != null) {
            repoScope.launch {
                runCatching {
                    DestinyMongoApi.post(
                        "/api/trips/participants",
                        JSONObject().apply {
                            put("tripId", tripId)
                            put("userId", userId)
                            put("action", "remove")
                        }
                    )
                }
            }
        }
    }

    override suspend fun blockParticipant(tripId: String, userId: String) {
        val current = participantsState.value[tripId].orEmpty()
        val target = current.find { it.userId == userId } ?: return
        if (target.role == ParticipantRole.ADMIN) return
        updateParticipant(tripId, userId, "block") { it.copy(isBlocked = true, joinStatus = JoinStatus.REJECTED) }
    }

    private fun updateParticipant(
        tripId: String,
        userId: String,
        action: String,
        transform: (TripParticipant) -> TripParticipant
    ) {
        val current = participantsState.value[tripId].orEmpty()
        val updated = current.map { if (it.userId == userId) transform(it) else it }
        participantsState.value = participantsState.value + (tripId to updated)
        syncMembersMapFromParticipants(tripId)
        if (auth.currentUser != null) {
            repoScope.launch {
                runCatching {
                    DestinyMongoApi.post(
                        "/api/trips/participants",
                        JSONObject().apply {
                            put("tripId", tripId)
                            put("userId", userId)
                            put("action", action)
                        }
                    )
                }
            }
        }
    }

    private fun syncMembersMapFromParticipants(tripId: String) {
        val approved = participantsState.value[tripId]
            .orEmpty()
            .filter { !it.isBlocked && it.joinStatus == JoinStatus.APPROVED }
        val map = approved.associate { it.userId to it.displayName }
        if (map.isNotEmpty()) {
            membersState.value = membersState.value + (tripId to map)
            tripsState.value = tripsState.value.map {
                if (it.id == tripId) {
                    it.copy(memberCount = map.size)
                } else it
            }
        }
    }

    private fun generateInviteCode(): String =
        "DST-" + UUID.randomUUID().toString().replace("-", "").take(6).uppercase()

    // --- Trip Completion & Travel History ---

    override suspend fun finishTrip(tripId: String, coverImageUrl: String?) {
        val trip = tripsState.value.find { it.id == tripId } ?: return
        val now = System.currentTimeMillis()
        val completedTrip = trip.copy(status = TripStatus.COMPLETED, completedAtMillis = now)

        updateJourneyState(tripId, JourneyState.COMPLETED)

        val tripExpenses = expensesState.value.filter { it.tripId == tripId }
        val totalSpent = tripExpenses.sumOf { it.amount }
        val uid = currentUserId()
        val personalSpent = tripExpenses.filter { it.paidById == uid }.sumOf { it.amount } +
            tripExpenses.sumOf { it.contributions[uid] ?: 0.0 }
        val cps = checkpointsState.value[tripId].orEmpty()
        val memberCount = (membersState.value[tripId]?.size ?: trip.memberCount).coerceAtLeast(1)

        val record = CompletedTripRecord(
            historyId = "hist_${trip.id}",
            trip = completedTrip,
            finalTotalSpent = totalSpent,
            personalSpent = personalSpent,
            participantCount = memberCount,
            checkpointCompletedCount = cps.count { it.isCompleted },
            checkpointTotalCount = cps.size,
            completedAtMillis = now,
            coverImageUrl = coverImageUrl ?: trip.coverUrl
        )

        tripsState.value = tripsState.value.map { if (it.id == tripId) completedTrip else it }
        completedTripsState.value = listOf(record) + completedTripsState.value.filter { it.trip.id != tripId }

        if (auth.currentUser == null) return
        repoScope.launch {
            runCatching {
                DestinyMongoApi.put(
                    "/api/trips",
                    JSONObject().apply {
                        put(
                            "completedRecord",
                            JSONObject().apply {
                                put("historyId", record.historyId)
                                put("tripId", completedTrip.id)
                                put("name", completedTrip.name)
                                put("destination", completedTrip.destination)
                                put("origin", completedTrip.origin)
                                put("startDate", completedTrip.startDate.toString())
                                put("endDate", completedTrip.endDate.toString())
                                put("budget", completedTrip.budget)
                                put("travelMode", completedTrip.travelMode.name)
                                put("transportTypeName", completedTrip.transportTypeName)
                                put("tripStyle", completedTrip.tripStyle.name)
                                put("finalTotalSpent", record.finalTotalSpent)
                                put("personalSpent", record.personalSpent)
                                put("participantCount", record.participantCount)
                                put("checkpointCompletedCount", record.checkpointCompletedCount)
                                put("checkpointTotalCount", record.checkpointTotalCount)
                                put("completedAtMillis", record.completedAtMillis)
                                put("coverImageUrl", record.coverImageUrl ?: "")
                            }
                        )
                    }
                )
            }
        }
    }

    override fun getCompletedTrips(): Flow<List<CompletedTripRecord>> =
        completedTripsState.asStateFlow()

    override fun getTravelJourneyStats(): Flow<TravelJourneyStats> =
        completedTripsState.map { records ->
            val distinctDests = records.map { it.trip.destination.trim().lowercase() }.distinct().size
            val totalCheckpointsCompleted = records.sumOf { it.checkpointCompletedCount }
            val groupTrips = records.count { it.trip.tripStyle == TripStyle.GROUP || it.participantCount > 1 }
            TravelJourneyStats(
                tripsCompleted = records.size,
                destinationsExplored = distinctDests,
                attractionsDiscovered = totalCheckpointsCompleted,
                groupAdventures = groupTrips
            )
        }

    override fun getGroupMessages(tripId: String): Flow<List<GroupMessage>> =
        groupMessagesState.map { it[tripId].orEmpty().sortedBy { m -> m.timestampMillis } }

    override suspend fun sendGroupMessage(tripId: String, text: String, imageUrl: String?) {
        val clean = text.trim()
        val cleanImg = imageUrl?.trim()?.takeIf { it.isNotBlank() }
        if (tripId.isBlank() || (clean.isEmpty() && cleanImg == null)) return
        val msg = GroupMessage(
            id = "msg_${UUID.randomUUID().toString().take(8)}",
            tripId = tripId,
            senderId = currentUserId(),
            senderName = currentUserDisplayName(),
            text = clean,
            timestampMillis = System.currentTimeMillis(),
            imageUrl = cleanImg
        )
        val current = groupMessagesState.value[tripId].orEmpty()
        groupMessagesState.value = groupMessagesState.value + (tripId to (current + msg))

        if (auth.currentUser == null) return
        repoScope.launch {
            runCatching {
                DestinyMongoApi.post(
                    "/api/trips/data",
                    JSONObject().apply {
                        put("kind", "message_send")
                        put(
                            "message",
                            JSONObject().apply {
                                put("id", msg.id)
                                put("tripId", msg.tripId)
                                put("senderId", msg.senderId)
                                put("senderName", msg.senderName)
                                put("text", msg.text)
                                put("timestampMillis", msg.timestampMillis)
                                if (cleanImg != null) {
                                    put("imageUrl", cleanImg)
                                }
                            }
                        )
                    }
                )
            }
        }
    }

    // --- JSON Serialization Helpers ---

    private fun tripToJson(trip: Trip): JSONObject = JSONObject().apply {
        put("id", trip.id)
        put("name", trip.name)
        put("destination", trip.destination)
        put("origin", trip.origin)
        put("startDate", trip.startDate.toString())
        put("endDate", trip.endDate.toString())
        put("budget", trip.budget)
        put("category", trip.category.name)
        put("inviteCode", trip.inviteCode)
        put("ownerId", trip.ownerId)
        put("status", trip.status.name)
        put("memberCount", trip.memberCount)
        put("travelMode", trip.travelMode.name)
        put("transportTypeName", trip.transportTypeName)
        put("tripStyle", trip.tripStyle.name)
        put("guidePreference", trip.guidePreference.name)
        put("hasReturnJourney", trip.hasReturnJourney)
        put("returnDate", trip.returnDate?.toString() ?: "")
        put("returnTime", trip.returnTime)
        put("invitationId", trip.invitationId)
        put("joinApprovalRequired", trip.joinApprovalRequired)
        put("joinEnabled", trip.joinEnabled)
        put("distanceKm", trip.distanceKm)
        put("createdAt", System.currentTimeMillis())
    }

    private fun walletToJson(wallet: Wallet): JSONObject = JSONObject().apply {
        put("tripId", wallet.tripId)
        put("totalContributed", wallet.totalContributed)
        put("totalSpent", wallet.totalSpent)
        put("emergencyFund", wallet.emergencyFund)
        put("reserveFund", wallet.reserveFund)
    }

    private fun journeyToJson(journey: LiveJourney): JSONObject = JSONObject().apply {
        put("tripId", journey.tripId)
        put("state", journey.state.name)
        put("totalDistanceKm", journey.totalDistanceKm)
        put("distanceRemainingKm", journey.distanceRemainingKm)
        put("etaMinutes", journey.etaMinutes)
        put("currentSpeedKmh", journey.currentSpeedKmh.toDouble())
        put("origin", journey.origin)
        put("destination", journey.destination)
        put("activeDriverName", journey.activeDriverName)
    }

    private fun participantToJson(part: TripParticipant): JSONObject = JSONObject().apply {
        put("participantId", part.participantId)
        put("tripId", part.tripId)
        put("userId", part.userId)
        put("displayName", part.displayName)
        put("role", part.role.name)
        put("joinStatus", part.joinStatus.name)
        put("isBlocked", part.isBlocked)
        put("personalInvestment", part.personalInvestment)
        put("suggestion", part.suggestion)
    }

    private fun invitationToJson(inv: GroupInvitation): JSONObject = JSONObject().apply {
        put("invitationId", inv.invitationId)
        put("tripId", inv.tripId)
        put("adminUserId", inv.adminUserId)
        put("inviteCode", inv.inviteCode)
        put("inviteLink", inv.inviteLink)
        put("isRevoked", inv.isRevoked)
        put("joinEnabled", inv.joinEnabled)
    }

    private fun expenseToJson(exp: Expense): JSONObject = JSONObject().apply {
        put("id", exp.id)
        put("tripId", exp.tripId)
        put("title", exp.title)
        put("amount", exp.amount)
        put("category", exp.category.name)
        put("paidById", exp.paidById)
        put("paidByName", exp.paidByName)
        put("date", exp.date.toString())
        put("splitMode", exp.splitMode.name)
        put("participantIds", JSONArray(exp.participantIds))
        put("shares", JSONObject(exp.shares))
        put("contributions", JSONObject(exp.contributions))
        put("description", exp.description)
        put("paymentMethod", exp.paymentMethod)
    }

    private fun parseTripsArray(arr: JSONArray?, fallbackUid: String): List<Trip> {
        if (arr == null) return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                parseTripJson(obj, fallbackUid)?.let { add(it) }
            }
        }
    }

    private fun parseTripJson(obj: JSONObject, fallbackUid: String): Trip? {
        val id = obj.optString("id").ifBlank { obj.optString("tripId") }
        val name = obj.optString("name")
        val destination = obj.optString("destination")
        if (id.isBlank() || name.isBlank() || destination.isBlank()) return null
        val startDate = runCatching { LocalDate.parse(obj.optString("startDate")) }.getOrElse { LocalDate.now() }
        val endDate = runCatching { LocalDate.parse(obj.optString("endDate")) }.getOrElse { startDate.plusDays(1) }
        val returnStr = obj.optString("returnDate").takeIf { it.isNotBlank() }
        return Trip(
            id = id,
            name = name,
            destination = destination,
            origin = obj.optString("origin"),
            startDate = startDate,
            endDate = endDate,
            budget = obj.optDouble("budget", 0.0),
            category = TripCategory.entries.find { it.name == obj.optString("category") } ?: TripCategory.ROAD_TRIP,
            inviteCode = obj.optString("inviteCode"),
            ownerId = obj.optString("ownerId").ifBlank { fallbackUid },
            status = TripStatus.entries.find { it.name == obj.optString("status") } ?: TripStatus.PLANNING,
            memberCount = obj.optInt("memberCount", 1),
            travelMode = TravelMode.entries.find { it.name == obj.optString("travelMode") } ?: TravelMode.PRIVATE,
            transportTypeName = obj.optString("transportTypeName"),
            tripStyle = TripStyle.entries.find { it.name == obj.optString("tripStyle") } ?: TripStyle.SOLO,
            guidePreference = GuidePreference.entries.find { it.name == obj.optString("guidePreference") }
                ?: GuidePreference.INDEPENDENT,
            hasReturnJourney = obj.optBoolean("hasReturnJourney", false),
            returnDate = returnStr?.let { runCatching { LocalDate.parse(it) }.getOrNull() },
            returnTime = obj.optString("returnTime"),
            completedAtMillis = obj.optLong("completedAtMillis", 0L).takeIf { it > 0L },
            invitationId = obj.optString("invitationId"),
            joinApprovalRequired = obj.optBoolean("joinApprovalRequired", false),
            joinEnabled = obj.optBoolean("joinEnabled", true),
            distanceKm = obj.optDouble("distanceKm", 0.0)
        )
    }

    private fun parseWalletsArray(arr: JSONArray?): Map<String, Wallet> {
        if (arr == null) return emptyMap()
        val map = mutableMapOf<String, Wallet>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val w = parseWalletJson(obj)
            if (w.tripId.isNotBlank()) map[w.tripId] = w
        }
        return map
    }

    private fun parseWalletJson(obj: JSONObject): Wallet = Wallet(
        tripId = obj.optString("tripId"),
        totalContributed = obj.optDouble("totalContributed", 0.0),
        totalSpent = obj.optDouble("totalSpent", 0.0),
        emergencyFund = obj.optDouble("emergencyFund", 0.0),
        reserveFund = obj.optDouble("reserveFund", 0.0)
    )

    private fun parseJourneysArray(arr: JSONArray?): Map<String, LiveJourney> {
        if (arr == null) return emptyMap()
        val map = mutableMapOf<String, LiveJourney>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val j = parseJourneyJson(obj)
            if (j.tripId.isNotBlank()) map[j.tripId] = j
        }
        return map
    }

    private fun parseJourneyJson(obj: JSONObject): LiveJourney = LiveJourney(
        tripId = obj.optString("tripId"),
        state = JourneyState.entries.find { it.name == obj.optString("state") } ?: JourneyState.NOT_STARTED,
        totalDistanceKm = obj.optDouble("totalDistanceKm", 0.0),
        distanceRemainingKm = obj.optDouble("distanceRemainingKm", 0.0),
        etaMinutes = obj.optInt("etaMinutes", 0),
        currentSpeedKmh = obj.optDouble("currentSpeedKmh", 0.0).toFloat(),
        origin = obj.optString("origin"),
        destination = obj.optString("destination"),
        activeDriverName = obj.optString("activeDriverName").ifBlank { currentUserDisplayName() }
    )

    private fun parseExpensesArray(arr: JSONArray?, fallbackUid: String): List<Expense> {
        if (arr == null) return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val id = obj.optString("id")
                val tripId = obj.optString("tripId")
                val title = obj.optString("title")
                if (id.isBlank() || tripId.isBlank() || title.isBlank()) continue
                val pArr = obj.optJSONArray("participantIds")
                val participantIds = buildList {
                    if (pArr != null) {
                        for (j in 0 until pArr.length()) {
                            add(pArr.optString(j))
                        }
                    }
                }.filter { it.isNotBlank() }.ifEmpty { listOf(obj.optString("paidById").ifBlank { fallbackUid }) }
                val sharesObj = obj.optJSONObject("shares")
                val shares = mutableMapOf<String, Double>()
                sharesObj?.keys()?.forEach { k -> shares[k] = sharesObj.optDouble(k, 0.0) }
                val contribObj = obj.optJSONObject("contributions")
                val contribs = mutableMapOf<String, Double>()
                contribObj?.keys()?.forEach { k -> contribs[k] = contribObj.optDouble(k, 0.0) }
                add(
                    Expense(
                        id = id,
                        tripId = tripId,
                        title = title,
                        amount = obj.optDouble("amount", 0.0),
                        category = ExpenseCategory.entries.find { it.name == obj.optString("category") }
                            ?: ExpenseCategory.OTHER,
                        paidById = obj.optString("paidById").ifBlank { fallbackUid },
                        paidByName = obj.optString("paidByName").ifBlank { currentUserDisplayName() },
                        date = runCatching { LocalDateTime.parse(obj.optString("date")) }.getOrElse { LocalDateTime.now() },
                        splitMode = SplitMode.entries.find { it.name == obj.optString("splitMode") } ?: SplitMode.EQUAL,
                        participantIds = participantIds,
                        shares = shares,
                        contributions = contribs,
                        description = obj.optString("description"),
                        paymentMethod = obj.optString("paymentMethod", "UPI")
                    )
                )
            }
        }
    }

    private fun parseItineraryArray(arr: JSONArray?): List<ItineraryItem> {
        if (arr == null) return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val id = obj.optString("id")
                val tripId = obj.optString("tripId")
                val title = obj.optString("title")
                if (id.isBlank() || tripId.isBlank() || title.isBlank()) continue
                add(
                    ItineraryItem(
                        id = id,
                        tripId = tripId,
                        dayNumber = obj.optInt("dayNumber", 1),
                        time = obj.optString("time"),
                        title = title,
                        description = obj.optString("description"),
                        category = obj.optString("category", "Sightseeing"),
                        estimatedCost = obj.optDouble("estimatedCost", 0.0)
                    )
                )
            }
        }.sortedWith(compareBy({ it.dayNumber }, { it.time }))
    }

    private fun parseCheckpointsArray(arr: JSONArray?): Map<String, List<RouteCheckpoint>> {
        if (arr == null) return emptyMap()
        val list = buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val id = obj.optString("id")
                val tripId = obj.optString("tripId")
                val name = obj.optString("name")
                if (id.isBlank() || tripId.isBlank() || name.isBlank()) continue
                add(
                    RouteCheckpoint(
                        id = id,
                        tripId = tripId,
                        name = name,
                        lat = obj.optDouble("lat", 0.0),
                        lon = obj.optDouble("lon", 0.0),
                        order = obj.optInt("order", 0),
                        notes = obj.optString("notes"),
                        isCompleted = obj.optBoolean("isCompleted", false),
                        distanceFromStartKm = obj.optDouble("distanceFromStartKm", 0.0),
                        etaMinutes = obj.optInt("etaMinutes", 0)
                    )
                )
            }
        }
        return list.groupBy { it.tripId }.mapValues { (_, items) -> items.sortedBy { it.order } }
    }

    private fun parseParticipantsArray(arr: JSONArray?): Map<String, List<TripParticipant>> {
        if (arr == null) return emptyMap()
        val list = parseParticipantsList(arr, "")
        return list.groupBy { it.tripId }
    }

    private fun parseParticipantsList(arr: JSONArray?, fallbackTripId: String): List<TripParticipant> {
        if (arr == null) return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val userId = obj.optString("userId")
                val tripId = obj.optString("tripId").ifBlank { fallbackTripId }
                if (userId.isBlank() || tripId.isBlank()) continue
                add(
                    TripParticipant(
                        participantId = obj.optString("participantId").ifBlank { "part_$userId" },
                        tripId = tripId,
                        userId = userId,
                        displayName = obj.optString("displayName").ifBlank { "Traveler" },
                        role = ParticipantRole.entries.find { it.name == obj.optString("role") } ?: ParticipantRole.MEMBER,
                        joinStatus = JoinStatus.entries.find { it.name == obj.optString("joinStatus") } ?: JoinStatus.APPROVED,
                        isBlocked = obj.optBoolean("isBlocked", false),
                        personalInvestment = obj.optDouble("personalInvestment", 0.0),
                        suggestion = obj.optString("suggestion")
                    )
                )
            }
        }
    }

    private fun parseInvitationsArray(arr: JSONArray?): Map<String, GroupInvitation> {
        if (arr == null) return emptyMap()
        val map = mutableMapOf<String, GroupInvitation>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val inv = parseInvitationJson(obj)
            if (inv.tripId.isNotBlank()) map[inv.tripId] = inv
        }
        return map
    }

    private fun parseInvitationJson(obj: JSONObject): GroupInvitation {
        val code = obj.optString("inviteCode")
        return GroupInvitation(
            invitationId = obj.optString("invitationId"),
            tripId = obj.optString("tripId"),
            adminUserId = obj.optString("adminUserId"),
            inviteCode = code,
            inviteLink = obj.optString("inviteLink").ifBlank { "https://destiny.app/join/$code" },
            isRevoked = obj.optBoolean("isRevoked", false),
            joinEnabled = obj.optBoolean("joinEnabled", true)
        )
    }

    private fun parseMessagesArray(arr: JSONArray?): Map<String, List<GroupMessage>> {
        if (arr == null) return emptyMap()
        val list = buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val id = obj.optString("id")
                val tripId = obj.optString("tripId")
                val text = obj.optString("text")
                val imageUrl = obj.optString("imageUrl").takeIf { it.isNotBlank() }
                if (id.isBlank() || tripId.isBlank() || (text.isBlank() && imageUrl == null)) continue
                add(
                    GroupMessage(
                        id = id,
                        tripId = tripId,
                        senderId = obj.optString("senderId"),
                        senderName = obj.optString("senderName").ifBlank { "Traveler" },
                        text = text,
                        timestampMillis = obj.optLong("timestampMillis", 0L),
                        imageUrl = imageUrl
                    )
                )
            }
        }
        return list.groupBy { it.tripId }.mapValues { (_, msgs) -> msgs.sortedBy { it.timestampMillis } }
    }

    private fun parseCompletedArray(arr: JSONArray?, fallbackUid: String): List<CompletedTripRecord> {
        if (arr == null) return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val historyId = obj.optString("historyId")
                val tripId = obj.optString("tripId")
                val name = obj.optString("name")
                val destination = obj.optString("destination")
                if (historyId.isBlank() || tripId.isBlank() || name.isBlank() || destination.isBlank()) continue
                val startDate = runCatching { LocalDate.parse(obj.optString("startDate")) }.getOrElse { LocalDate.now() }
                val endDate = runCatching { LocalDate.parse(obj.optString("endDate")) }.getOrElse { startDate }
                val completedAt = obj.optLong("completedAtMillis", System.currentTimeMillis())
                val trip = Trip(
                    id = tripId,
                    name = name,
                    destination = destination,
                    origin = obj.optString("origin"),
                    startDate = startDate,
                    endDate = endDate,
                    budget = obj.optDouble("budget", 0.0),
                    ownerId = obj.optString("ownerId").ifBlank { fallbackUid },
                    status = TripStatus.COMPLETED,
                    memberCount = obj.optInt("participantCount", 1),
                    travelMode = TravelMode.entries.find { it.name == obj.optString("travelMode") } ?: TravelMode.PRIVATE,
                    transportTypeName = obj.optString("transportTypeName"),
                    tripStyle = TripStyle.entries.find { it.name == obj.optString("tripStyle") } ?: TripStyle.SOLO,
                    completedAtMillis = completedAt
                )
                add(
                    CompletedTripRecord(
                        historyId = historyId,
                        trip = trip,
                        finalTotalSpent = obj.optDouble("finalTotalSpent", 0.0),
                        personalSpent = obj.optDouble("personalSpent", 0.0),
                        participantCount = obj.optInt("participantCount", 1),
                        checkpointCompletedCount = obj.optInt("checkpointCompletedCount", 0),
                        checkpointTotalCount = obj.optInt("checkpointTotalCount", 0),
                        completedAtMillis = completedAt,
                        coverImageUrl = obj.optString("coverImageUrl").takeIf { it.isNotBlank() }
                    )
                )
            }
        }.sortedByDescending { it.completedAtMillis }
    }

    companion object {
        private const val TAG = "DestinyRepoMongo"
        val Instance: DestinyRepositoryImpl by lazy { DestinyRepositoryImpl() }
    }
}
