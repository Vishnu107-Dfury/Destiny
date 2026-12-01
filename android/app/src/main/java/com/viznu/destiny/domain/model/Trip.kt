package com.viznu.destiny.domain.model

import java.time.LocalDate

/**
 * Top-level Travel Modes (Part 1)
 */
enum class TravelMode(val displayName: String, val tagline: String) {
    PRIVATE("Private Travel", "Plan your own adventure, your own way."),
    PUBLIC("Public Travel", "Discover destinations using public transportation."),
    ONE_DAY("One-Day Trip", "Explore nearby places and enjoy a quick adventure within a day.")
}

/**
 * Private Transport Options (Part 3)
 */
enum class PrivateTransportType(val displayName: String) {
    OWN_CAR("Own Car"),
    BIKE("Bike"),
    RENTAL_CAR("Rental Car"),
    RENTAL_BIKE("Rental Bike"),
    PRIVATE_CAB("Private Cab"),
    OTHER_PRIVATE("Other Private Vehicle")
}

/**
 * Public Transport Options (Part 7)
 */
enum class PublicTransportType(val displayName: String) {
    TRAIN("Train"),
    BUS("Bus"),
    FLIGHT("Flight")
}

/**
 * Solo vs Group Travel (Part 4)
 */
enum class TripStyle(val displayName: String) {
    SOLO("Solo Travel"),
    GROUP("Group Travel")
}

/**
 * Independent vs Guided vs Travel Package (Part 8)
 */
enum class GuidePreference(val displayName: String) {
    INDEPENDENT("Independent Travel"),
    GUIDED("Guided Travel"),
    PACKAGE("Travel Package")
}

/**
 * Supported Trip Categories
 */
enum class TripCategory(val displayName: String) {
    FRIENDS("Friends"),
    FAMILY("Family"),
    COLLEGE("College"),
    OFFICE("Office"),
    ROAD_TRIP("Road Trip"),
    ADVENTURE("Adventure"),
    VACATION("Vacation"),
    PILGRIMAGE("Pilgrimage")
}

/**
 * Trip Lifecycle Status
 */
enum class TripStatus {
    PLANNING,
    ACTIVE,
    COMPLETED,
    ARCHIVED
}

/**
 * Core Trip Entity
 */
data class Trip(
    val id: String,
    val name: String,
    val destination: String,
    val origin: String,
    val startDate: LocalDate,
    val endDate: LocalDate,
    val budget: Double,
    val currency: String = "INR",
    val category: TripCategory = TripCategory.ROAD_TRIP,
    val coverUrl: String? = null,
    val inviteCode: String = "",
    val ownerId: String,
    val status: TripStatus = TripStatus.PLANNING,
    val memberCount: Int = 1,
    val travelMode: TravelMode = TravelMode.PRIVATE,
    val transportTypeName: String = PrivateTransportType.OWN_CAR.displayName,
    val tripStyle: TripStyle = TripStyle.SOLO,
    val guidePreference: GuidePreference = GuidePreference.INDEPENDENT,
    val hasReturnJourney: Boolean = false,
    val returnDate: LocalDate? = null,
    val returnTime: String = "",
    val completedAtMillis: Long? = null,
    val invitationId: String = "",
    val joinApprovalRequired: Boolean = false,
    val joinEnabled: Boolean = true,
    val distanceKm: Double = 0.0
) {
    val durationDays: Long
        get() = java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate).coerceAtLeast(1)
}
