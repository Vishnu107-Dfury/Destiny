package com.viznu.destiny.domain.repository

import com.viznu.destiny.domain.model.BudgetInsight
import com.viznu.destiny.domain.model.CompletedTripRecord
import com.viznu.destiny.domain.model.DestinationHighlight
import com.viznu.destiny.domain.model.Expense
import com.viznu.destiny.domain.model.GroupInvitation
import com.viznu.destiny.domain.model.ItineraryItem
import com.viznu.destiny.domain.model.RouteCheckpoint
import com.viznu.destiny.domain.model.TravelJourneyStats
import com.viznu.destiny.domain.model.Trip
import com.viznu.destiny.domain.model.TripParticipant
import com.viznu.destiny.domain.model.Wallet
import com.viznu.destiny.domain.model.WeatherForecast
import kotlinx.coroutines.flow.Flow

interface TripRepository {
    fun getTrips(): Flow<List<Trip>>
    fun getTripById(tripId: String): Flow<Trip?>
    suspend fun saveTrip(trip: Trip)

    fun getWallet(tripId: String): Flow<Wallet?>
    suspend fun addContribution(tripId: String, memberId: String, amount: Double)

    fun getExpenses(tripId: String): Flow<List<Expense>>
    fun getExpenseById(expenseId: String): Flow<Expense?>
    suspend fun addExpense(expense: Expense)
    suspend fun deleteExpense(expenseId: String)

    fun getTripMembers(tripId: String): Flow<Map<String, String>> // userId -> displayName

    // Phase 5: Itinerary, Discovery, Weather, and Budget
    fun getItinerary(tripId: String): Flow<List<ItineraryItem>>
    suspend fun addItineraryItem(item: ItineraryItem)
    suspend fun deleteItineraryItem(itemId: String)

    fun getDestinationHighlights(destination: String): Flow<List<DestinationHighlight>>
    fun getWeather(destination: String): Flow<WeatherForecast>
    fun getBudgetInsights(tripId: String): Flow<BudgetInsight>

    // Phase 7: Live Journey Tracking
    fun getLiveJourney(tripId: String): Flow<com.viznu.destiny.domain.model.LiveJourney?>
    suspend fun updateJourneyState(tripId: String, state: com.viznu.destiny.domain.model.JourneyState)
    suspend fun recordJourneyPoint(tripId: String, point: com.viznu.destiny.domain.model.JourneyLocationPoint)

    // Feature Enhancement 02: Editable Checkpoints (Private Travel Only)
    fun getCheckpoints(tripId: String): Flow<List<RouteCheckpoint>>
    suspend fun saveCheckpoints(tripId: String, checkpoints: List<RouteCheckpoint>)
    suspend fun addCheckpoint(tripId: String, name: String, notes: String = "")
    suspend fun updateCheckpoint(tripId: String, checkpointId: String, name: String, notes: String)
    suspend fun removeCheckpoint(tripId: String, checkpointId: String)
    suspend fun moveCheckpoint(tripId: String, checkpointId: String, moveUp: Boolean)
    suspend fun toggleCheckpointCompleted(tripId: String, checkpointId: String)

    // Feature Enhancement 02: Group Invitations & Admin Control
    fun getParticipants(tripId: String): Flow<List<TripParticipant>>
    fun getInvitation(tripId: String): Flow<GroupInvitation?>
    suspend fun createOrRotateInvitation(tripId: String): GroupInvitation
    suspend fun revokeInvitation(tripId: String)
    suspend fun setJoinEnabled(tripId: String, enabled: Boolean)
    suspend fun joinTripByCode(
        inviteCode: String,
        displayName: String,
        personalInvestment: Double = 0.0,
        suggestion: String = ""
    ): Result<Trip>
    suspend fun updateParticipantInvestment(
        tripId: String,
        userId: String,
        personalInvestment: Double,
        suggestion: String
    )
    suspend fun addManualParticipant(
        tripId: String,
        displayName: String,
        personalInvestment: Double = 0.0
    )
    suspend fun approveParticipant(tripId: String, userId: String)
    suspend fun rejectParticipant(tripId: String, userId: String)
    suspend fun removeParticipant(tripId: String, userId: String)
    suspend fun blockParticipant(tripId: String, userId: String)

    // Feature Enhancement 02: Trip Completion & Travel History
    suspend fun finishTrip(tripId: String, coverImageUrl: String? = null)
    fun getCompletedTrips(): Flow<List<CompletedTripRecord>>
    fun getTravelJourneyStats(): Flow<TravelJourneyStats>

    // Group Text Messaging
    fun getGroupMessages(tripId: String): Flow<List<com.viznu.destiny.domain.model.GroupMessage>>
    suspend fun sendGroupMessage(tripId: String, text: String, imageUrl: String? = null)
}
