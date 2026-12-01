package com.viznu.destiny.domain.model

import java.time.LocalDateTime

/**
 * State of live group journey tracking.
 * Strictly adheres to Rule 2.8:
 * - Tracking is opt-in, highly visible via ongoing foreground notification
 * - State machine stops when journey ends
 */
enum class JourneyState {
    NOT_STARTED,
    ACTIVE,
    PAUSED,
    COMPLETED
}

data class JourneyLocationPoint(
    val latitude: Double,
    val longitude: Double,
    val speedKmh: Float,
    val timestamp: LocalDateTime = LocalDateTime.now()
)

data class LiveJourney(
    val tripId: String,
    val state: JourneyState = JourneyState.NOT_STARTED,
    val totalDistanceKm: Double = 0.0,
    val distanceRemainingKm: Double = 0.0,
    val etaMinutes: Int = 0,
    val currentSpeedKmh: Float = 0f,
    val origin: String,
    val destination: String,
    val activeDriverName: String = "Group Driver",
    val recentPoints: List<JourneyLocationPoint> = emptyList()
)
