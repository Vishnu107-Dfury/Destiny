package com.viznu.destiny.domain.model

import com.viznu.destiny.ui.components.FinzoMood
import java.time.LocalDate

/**
 * An atomic scheduled event within a trip day
 */
data class ItineraryItem(
    val id: String,
    val tripId: String,
    val dayNumber: Int,
    val time: String, // e.g. "09:30 AM"
    val title: String,
    val description: String = "",
    val estimatedCost: Double = 0.0,
    val category: String = "Activity", // Activity, Food, Transport, Sightseeing
    val isCompleted: Boolean = false
)

/**
 * Curated local highlight for Destination Discovery
 */
enum class DiscoveryCategory(val displayName: String) {
    PLACES("Famous Places"),
    FOOD("Famous Foods"),
    SHOPPING("Famous Shopping"),
    EXPERIENCES("Local Experiences")
}

data class DestinationHighlight(
    val id: String,
    val destination: String,
    val name: String,
    val description: String,
    val whyFamous: String,
    val approxPrice: String? = null,
    val category: DiscoveryCategory,
    val imageUrl: String? = null
)

/**
 * Weather forecast driving FINZO mood & recommendations
 */
data class DailyWeather(
    val date: LocalDate,
    val dayName: String,
    val tempMax: Int,
    val tempMin: Int,
    val condition: String,
    val rainProb: Int
)

data class WeatherForecast(
    val location: String,
    val currentTemp: Int,
    val condition: String,
    val rainProbability: Int,
    val windSpeedKm: Int,
    val humidityPct: Int,
    val alert: String? = null,
    val finzoMood: FinzoMood,
    val forecastDays: List<DailyWeather>,
    val lastUpdated: String
)

/**
 * AI Budget Advisor guidance
 */
data class BudgetSuggestion(
    val title: String,
    val description: String,
    val potentialSavings: Double? = null
)

data class BudgetInsight(
    val tripId: String,
    val totalBudget: Double,
    val totalSpent: Double,
    val projectedTotalSpend: Double,
    val dailySpendLimit: Double,
    val currentDailyBurnRate: Double,
    val isOverspendingRisk: Boolean,
    val suggestions: List<BudgetSuggestion>
)
