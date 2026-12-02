package com.viznu.destiny.domain.model

/**
 * Geographically validated place from Geocoding / Places service (Part 2)
 */
data class ValidatedPlace(
    val displayName: String,
    val shortName: String,
    val state: String,
    val country: String,
    val lat: Double,
    val lon: Double,
    val city: String = ""
) {
    /**
     * Preserves city/locality context for specific landmarks/malls (e.g. "Phoenix Marketcity, Chennai")
     * so downstream personalization and weather stay locked to that exact city.
     */
    fun destinationLabel(): String {
        val cleanShort = shortName.trim()
        val cleanCity = city.trim()
        if (cleanCity.isNotBlank() && !cleanShort.contains(cleanCity, ignoreCase = true)) {
            return "$cleanShort, $cleanCity"
        }
        return cleanShort
    }
}

/**
 * Editable Checkpoint for Private Travel Only (Part 6)
 */
data class RouteCheckpoint(
    val id: String,
    val tripId: String,
    val name: String,
    val lat: Double = 0.0,
    val lon: Double = 0.0,
    val order: Int,
    val notes: String = "",
    val isCompleted: Boolean = false,
    val distanceFromStartKm: Double = 0.0,
    val etaMinutes: Int = 0
)

enum class ParticipantRole {
    ADMIN,
    MEMBER
}

enum class JoinStatus {
    APPROVED,
    PENDING,
    REJECTED
}

/**
 * Group Trip Participant with Admin & Block controls (Part 4 & 17)
 */
data class TripParticipant(
    val participantId: String,
    val tripId: String,
    val userId: String,
    val displayName: String,
    val role: ParticipantRole = ParticipantRole.MEMBER,
    val joinStatus: JoinStatus = JoinStatus.APPROVED,
    val isBlocked: Boolean = false,
    val personalInvestment: Double = 0.0,
    val suggestion: String = "",
    val joinedAt: Long = System.currentTimeMillis()
)

/**
 * Group Invitation Link & QR State (Part 4)
 */
data class GroupInvitation(
    val invitationId: String,
    val tripId: String,
    val adminUserId: String,
    val inviteCode: String,
    val inviteLink: String,
    val isRevoked: Boolean = false,
    val joinEnabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

/**
 * Deterministic 3-Tier Budget Card (Part 5)
 */
data class BudgetTierEstimate(
    val tierName: String,
    val totalCost: Double,
    val perPersonCost: Double,
    val transportCost: Double,
    val foodCost: Double,
    val accommodationCost: Double,
    val attractionCost: Double,
    val otherCost: Double
)

data class ThreeTierBudgetResult(
    val minimum: BudgetTierEstimate,
    val recommended: BudgetTierEstimate,
    val premium: BudgetTierEstimate,
    val distanceKm: Double,
    val aiExplanation: String,
    val lastCheckedDate: String,
    val isEstimate: Boolean = true
)

/**
 * Public Transport & Travel Guide Recommendation (Part 7 & 8)
 */
data class PublicServiceRecommendation(
    val providerName: String,
    val serviceType: String, // e.g., "Train", "Gov Bus", "Private Bus", "Flight", "Travel Package"
    val title: String,
    val description: String,
    val routeSummary: String,
    val scheduleOrDuration: String,
    val estimatedFare: String,
    val bookingUrl: String,
    val isVerifiedLive: Boolean = false
)

/**
 * Travel History Snapshot (Part 14)
 */
data class CompletedTripRecord(
    val historyId: String,
    val trip: Trip,
    val finalTotalSpent: Double,
    val personalSpent: Double,
    val participantCount: Int,
    val checkpointCompletedCount: Int,
    val checkpointTotalCount: Int,
    val completedAtMillis: Long,
    val coverImageUrl: String? = null
)

/**
 * Travel Achievement Summary computed from actual records (Part 14D)
 */
data class TravelJourneyStats(
    val tripsCompleted: Int,
    val destinationsExplored: Int,
    val attractionsDiscovered: Int,
    val groupAdventures: Int
)

/**
 * Real-time Group Text Message (Bottom Navbar Group Chat)
 */
data class GroupMessage(
    val id: String,
    val tripId: String,
    val senderId: String,
    val senderName: String,
    val text: String,
    val timestampMillis: Long = System.currentTimeMillis(),
    val imageUrl: String? = null
)
