package com.viznu.destiny.domain.model

enum class TravelInterest(val displayName: String) {
    ADVENTURE("Adventure"),
    NATURE("Nature"),
    FOOD("Food"),
    SHOPPING("Shopping"),
    HISTORY_CULTURE("History & Culture"),
    PHOTOGRAPHY("Photography"),
    FAMILY("Family"),
    RELAXATION("Relaxation"),
    BUDGET("Budget-Friendly"),
    LUXURY("Luxury")
}

data class PopularDestination(
    val name: String,
    val countryOrRegion: String,
    val shortDescription: String,
    val highlightTag: String,
    val imageUrl: String? = null
)

data class DestinationPlaceItem(
    val id: String,
    val name: String,
    val shortDescription: String,
    val location: String,
    val category: String,
    val distance: String? = null,
    val openingHours: String? = null,
    val entryFee: String? = null,
    val bestTimeToVisit: String? = null,
    val isVerified: Boolean = false,
    val imageUrl: String? = null,
    val imageAttribution: String? = null
)

data class FoodRecommendation(
    val id: String,
    val name: String,
    val description: String,
    val location: String,
    val whyFamous: String,
    val priceRange: String? = null,
    val isVegetarian: Boolean = true,
    val isNonVeg: Boolean = false,
    val category: String = "Dish"
)

data class ShoppingRecommendation(
    val id: String,
    val itemName: String,
    val whyFamous: String,
    val markets: String,
    val priceRange: String? = null
)

data class DestinationUpdate(
    val id: String,
    val title: String,
    val summary: String,
    val date: String? = null,
    val source: String? = null
)

data class MiniItinerarySlot(
    val slot: String, // Morning, Afternoon, Evening
    val title: String,
    val description: String,
    val category: String
)

data class TravelTip(
    val category: String,
    val tip: String
)

data class SurpriseRecommendation(
    val title: String,
    val category: String,
    val description: String,
    val whySpecial: String
)

data class SavedTripBookmark(
    val id: String,
    val destination: String,
    val title: String,
    val category: String,
    val subtitle: String
)

data class HourlyWeatherSlot(
    val timeLabel: String,
    val temp: Int,
    val condition: String,
    val weatherCode: Int
)

data class DailyWeatherForecastSlot(
    val dayLabel: String,
    val dateLabel: String,
    val condition: String,
    val minTemp: Int,
    val maxTemp: Int,
    val rainProbability: Int,
    val weatherCode: Int
)

data class LiveDestinationWeather(
    val location: String,
    val currentTemp: Int,
    val condition: String,
    val rainProbability: Int,
    val windSpeedKm: Int,
    val humidityPct: Int,
    val travelSuggestion: String,
    val source: String,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val forecastSummary: List<String> = emptyList(),
    val minTemp: Int? = null,
    val maxTemp: Int? = null,
    val weatherCode: Int = 0,
    val hourlySlots: List<HourlyWeatherSlot> = emptyList(),
    val dailySlots: List<DailyWeatherForecastSlot> = emptyList()
)

data class ActiveDestinationTripState(
    val isActive: Boolean = false,
    val destination: String = "",
    val startDate: String = "",
    val endDate: String = "",
    val interests: List<TravelInterest> = emptyList(),
    val updatedAtMillis: Long = 0L
)

data class DestinationPersonalizationBundle(
    val destination: String,
    val summary: String,
    val weather: LiveDestinationWeather?,
    val carousel: List<DestinationPlaceItem>,
    val food: List<FoodRecommendation>,
    val places: List<DestinationPlaceItem>,
    val shopping: List<ShoppingRecommendation>,
    val updates: List<DestinationUpdate>,
    val miniItinerary: List<MiniItinerarySlot>,
    val travelTips: List<TravelTip>,
    val isAiLive: Boolean = true,
    val statusNotice: String? = null,
    val fetchedAtMillis: Long = System.currentTimeMillis()
)
