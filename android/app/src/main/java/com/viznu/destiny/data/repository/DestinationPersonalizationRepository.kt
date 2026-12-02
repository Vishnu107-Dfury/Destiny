package com.viznu.destiny.data.repository

import android.content.Context
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.firestore
import com.google.firebase.functions.functions
import com.viznu.destiny.data.ai.FinzoChatService
import com.viznu.destiny.data.remote.DestinationImageService
import com.viznu.destiny.data.remote.PlaceGeocodingService
import com.viznu.destiny.domain.model.ActiveDestinationTripState
import com.viznu.destiny.domain.model.DestinationPersonalizationBundle
import com.viznu.destiny.domain.model.DestinationPlaceItem
import com.viznu.destiny.domain.model.DestinationUpdate
import com.viznu.destiny.domain.model.FoodRecommendation
import com.viznu.destiny.domain.model.IndiaDestinationsCatalog
import com.viznu.destiny.domain.model.LiveDestinationWeather
import com.viznu.destiny.domain.model.MiniItinerarySlot
import com.viznu.destiny.domain.model.PopularDestination
import com.viznu.destiny.domain.model.SavedTripBookmark
import com.viznu.destiny.domain.model.ShoppingRecommendation
import com.viznu.destiny.domain.model.SurpriseRecommendation
import com.viznu.destiny.domain.model.TravelInterest
import com.viznu.destiny.domain.model.TravelTip
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

class DestinationPersonalizationRepository(private val context: Context) {

    private val prefs = context.getSharedPreferences("destiny_personalization_prefs", Context.MODE_PRIVATE)
    private val firestore get() = Firebase.firestore
    private val auth get() = Firebase.auth
    private val functions get() = Firebase.functions

    val popularDestinations: List<PopularDestination> = listOf(
        PopularDestination("Jaipur", "Rajasthan, India", "The Pink City of Hawa Mahal, Amber Fort & gem bazaars.", "Heritage"),
        PopularDestination("Munnar", "Kerala, India", "Misty tea plantations, Eravikulam & Top Station.", "Hill Station"),
        PopularDestination("Ooty", "Tamil Nadu, India", "Queen of the Nilgiris with toy train & botanical gardens.", "Hill Station"),
        PopularDestination("Hampi", "Karnataka, India", "UNESCO Vijayanagara boulder temples & ancient ruins.", "Heritage"),
        PopularDestination("Baga Beach", "Goa, India", "Lively North Goa beaches, shacks & coastal forts.", "Beach"),
        PopularDestination("Manali", "Himachal Pradesh, India", "Himalayan valleys, Solang snow slopes & pine trails.", "Adventure")
    )

    fun loadActiveTripState(): ActiveDestinationTripState {
        val isActive = prefs.getBoolean("active_is_active", false)
        val destination = prefs.getString("active_destination", "") ?: ""
        val startDate = prefs.getString("active_start_date", "") ?: ""
        val endDate = prefs.getString("active_end_date", "") ?: ""
        val interestsRaw = prefs.getString("active_interests", "") ?: ""
        val interests = interestsRaw.split(",")
            .mapNotNull { token -> TravelInterest.entries.find { it.name == token } }

        return ActiveDestinationTripState(
            isActive = isActive && destination.isNotBlank(),
            destination = destination,
            startDate = startDate,
            endDate = endDate,
            interests = interests,
            updatedAtMillis = prefs.getLong("active_updated_at", 0L)
        )
    }

    suspend fun saveActiveTripState(state: ActiveDestinationTripState) {
        prefs.edit()
            .putBoolean("active_is_active", state.isActive)
            .putString("active_destination", state.destination)
            .putString("active_start_date", state.startDate)
            .putString("active_end_date", state.endDate)
            .putString("active_interests", state.interests.joinToString(",") { it.name })
            .putLong("active_updated_at", System.currentTimeMillis())
            .apply()

        val uid = auth.currentUser?.uid ?: return
        runCatching {
            val payload = hashMapOf(
                "isActive" to state.isActive,
                "destination" to state.destination,
                "startDate" to state.startDate,
                "endDate" to state.endDate,
                "interests" to state.interests.map { it.name },
                "updatedAt" to System.currentTimeMillis()
            )
            // Non-blocking fire-and-forget so Firestore never stalls UI personalization
            firestore.collection("users")
                .document(uid)
                .collection("activePersonalization")
                .document("current")
                .set(payload, SetOptions.merge())
        }
    }

    suspend fun syncTripStateFromCloud(): ActiveDestinationTripState? {
        val uid = auth.currentUser?.uid ?: return null
        return withTimeoutOrNull(2500L) {
            runCatching {
                val snap = firestore.collection("users")
                    .document(uid)
                    .collection("activePersonalization")
                    .document("current")
                    .get()
                    .await()
                if (!snap.exists()) return@runCatching null
                val isActive = snap.getBoolean("isActive") ?: false
                val destination = snap.getString("destination") ?: ""
                val startDate = snap.getString("startDate") ?: ""
                val endDate = snap.getString("endDate") ?: ""
                @Suppress("UNCHECKED_CAST")
                val rawInterests = (snap.get("interests") as? List<String>).orEmpty()
                val interests = rawInterests.mapNotNull { token -> TravelInterest.entries.find { it.name == token } }
                val state = ActiveDestinationTripState(
                    isActive = isActive && destination.isNotBlank(),
                    destination = destination,
                    startDate = startDate,
                    endDate = endDate,
                    interests = interests,
                    updatedAtMillis = snap.getLong("updatedAt") ?: System.currentTimeMillis()
                )
                saveActiveTripState(state)
                state
            }.getOrNull()
        }
    }

    fun loadBookmarks(): List<SavedTripBookmark> {
        val raw = prefs.getString("saved_bookmarks_json", "[]") ?: "[]"
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                SavedTripBookmark(
                    id = o.optString("id"),
                    destination = o.optString("destination"),
                    title = o.optString("title"),
                    category = o.optString("category"),
                    subtitle = o.optString("subtitle")
                )
            }
        }.getOrDefault(emptyList())
    }

    suspend fun saveBookmarks(bookmarks: List<SavedTripBookmark>) {
        val arr = JSONArray()
        bookmarks.forEach { b ->
            arr.put(
                JSONObject()
                    .put("id", b.id)
                    .put("destination", b.destination)
                    .put("title", b.title)
                    .put("category", b.category)
                    .put("subtitle", b.subtitle)
            )
        }
        prefs.edit().putString("saved_bookmarks_json", arr.toString()).apply()

        val uid = auth.currentUser?.uid ?: return
        runCatching {
            firestore.collection("users")
                .document(uid)
                .collection("activePersonalization")
                .document("bookmarks")
                .set(hashMapOf("items" to bookmarks.map {
                    mapOf(
                        "id" to it.id,
                        "destination" to it.destination,
                        "title" to it.title,
                        "category" to it.category,
                        "subtitle" to it.subtitle
                    )
                }))
                .await()
        }
    }

    /**
     * Fetches dynamic personalization for any destination within India.
     * Pipeline:
     * 1. Check short-lived local cache (unless forceRefresh)
     * 2. Fetch live weather from Open-Meteo (real-world API)
     * 3. Try Firebase Cloud Function `personalizeDestination` (Gemini)
     * 4. Fallback to OpenAI ChatGPT if configured in-app/local.properties
     * 5. Graceful structured state if no AI key is configured yet
     */
    suspend fun fetchDestinationBundle(
        destination: String,
        interests: List<TravelInterest>,
        forceRefresh: Boolean = false
    ): DestinationPersonalizationBundle = withContext(Dispatchers.IO) {
        val cleanDest = destination.trim()
        val cacheKey = "cache_in_v3_${cleanDest.lowercase()}_${interests.joinToString("_") { it.name }}"
        if (!forceRefresh) {
            loadCachedBundle(cacheKey)?.let { cached ->
                if (System.currentTimeMillis() - cached.fetchedAtMillis < 30 * 60 * 1000L) {
                    return@withContext cached
                }
            }
        }

        val resolvedPlace = PlaceGeocodingService.getCachedPlace(cleanDest)?.takeIf { PlaceGeocodingService.isIndianPlace(it) }
            ?: withTimeoutOrNull(2500L) { PlaceGeocodingService.validatePlace(cleanDest) }
        val catalogFallback = IndiaDestinationsCatalog.findByNameOrAlias(cleanDest)
        if (resolvedPlace == null && catalogFallback == null && PlaceGeocodingService.containsForeignPlaceKeyword(cleanDest)) {
            return@withContext DestinationPersonalizationBundle(
                destination = cleanDest,
                summary = "DESTINY focuses exclusively on travel destinations inside India.",
                weather = null,
                carousel = emptyList(),
                food = emptyList(),
                places = emptyList(),
                shopping = emptyList(),
                updates = emptyList(),
                miniItinerary = emptyList(),
                travelTips = listOf(
                    TravelTip("India Only", "Please search or pick a destination within India such as Jaipur, Munnar, Goa, Ooty, or Ladakh.")
                ),
                isAiLive = false,
                statusNotice = "\"$cleanDest\" is outside India. Select a destination inside India to view places, photos, and weather."
            )
        }
        val cityHint = resolvedPlace?.city?.takeIf { it.isNotBlank() }
            ?: cleanDest.substringAfter(",", "").trim().takeIf { it.isNotBlank() }
            ?: ""

        // Real live weather from Open-Meteo (bounded timeout)
        val liveWeather = withTimeoutOrNull(4500L) { fetchOpenMeteoWeather(cleanDest, resolvedPlace) }

        // Fetch real nearby famous places within 12 km of the exact pinned coordinates
        val nearbyGeoPlaces = if (resolvedPlace != null) {
            withTimeoutOrNull(4500L) {
                DestinationImageService.fetchNearbyFamousPlaces(
                    context = context,
                    lat = resolvedPlace.lat,
                    lon = resolvedPlace.lon,
                    destinationLabel = cleanDest,
                    city = cityHint,
                    radiusMeters = 12000,
                    limit = 7
                )
            }.orEmpty()
        } else emptyList()

        // 1. Try Gemini AI directly first (fast, low-latency) if Gemini key is configured
        val apiKey = FinzoChatService.getApiKey(context)
        if (apiKey.isNotBlank() && !apiKey.startsWith("sk-")) {
            val geminiBundle = withTimeoutOrNull(8500L) {
                tryGeminiPersonalization(apiKey, cleanDest, cityHint, resolvedPlace, interests, liveWeather)
            }
            if (geminiBundle != null) {
                val enriched = enrichWithRealImages(geminiBundle, cityHint, nearbyGeoPlaces)
                saveCachedBundle(cacheKey, enriched)
                return@withContext enriched
            }
        } else {
            // 2. Try Firebase Cloud Function only if no direct key
            val cloudBundle = withTimeoutOrNull(4000L) {
                tryCloudFunction(cleanDest, interests, liveWeather)
            }
            if (cloudBundle != null) {
                val enriched = enrichWithRealImages(cloudBundle, cityHint, nearbyGeoPlaces)
                saveCachedBundle(cacheKey, enriched)
                return@withContext enriched
            }
        }

        // 3. Try OpenAI ChatGPT directly if sk- key is configured
        if (apiKey.startsWith("sk-")) {
            val openAiBundle = withTimeoutOrNull(8500L) {
                tryOpenAiPersonalization(apiKey, cleanDest, cityHint, resolvedPlace, interests, liveWeather)
            }
            if (openAiBundle != null) {
                val enriched = enrichWithRealImages(openAiBundle, cityHint, nearbyGeoPlaces)
                saveCachedBundle(cacheKey, enriched)
                return@withContext enriched
            }
        }

        // 4. Fast Parallel Catalog + Geo-Scoped Nearby Places + Wikimedia/Wikipedia Search fallback
        val catalogEntry = IndiaDestinationsCatalog.findByNameOrAlias(cleanDest)
        val exactMatch = catalogEntry != null && (
            catalogEntry.name.equals(cleanDest, ignoreCase = true) ||
                catalogEntry.searchAliases.any { it.equals(cleanDest, ignoreCase = true) }
            )

        val fallbackAttractions = if (exactMatch && catalogEntry != null) {
            coroutineScope {
                catalogEntry.famousAttractions.take(5).mapIndexed { idx, attractionName ->
                    async {
                        val imgUrl = withTimeoutOrNull(4500L) {
                            DestinationImageService.fetchRealImageUrl(context, attractionName, catalogEntry.name)
                        }
                        DestinationPlaceItem(
                            id = "cat_${idx}_${attractionName.hashCode()}",
                            name = attractionName,
                            shortDescription = catalogEntry.description,
                            location = "${catalogEntry.name}, ${catalogEntry.state}",
                            category = catalogEntry.category,
                            isVerified = true,
                            imageUrl = imgUrl,
                            imageAttribution = if (imgUrl != null) "Wikimedia / Wikipedia HD" else null
                        )
                    }
                }.awaitAll()
            }
        } else if (nearbyGeoPlaces.isNotEmpty()) {
            val exactImg = withTimeoutOrNull(3500L) {
                DestinationImageService.fetchRealImageUrl(context, cleanDest, cityHint)
            }
            val pinnedCard = DestinationPlaceItem(
                id = "pinned_${cleanDest.hashCode()}",
                name = resolvedPlace?.shortName ?: cleanDest,
                shortDescription = resolvedPlace?.displayName ?: "Pinned destination in $cityHint",
                location = cityHint.ifBlank { cleanDest },
                category = "Pinned Place",
                distance = "0.0 km away",
                isVerified = true,
                imageUrl = exactImg,
                imageAttribution = if (exactImg != null) "Wikimedia / Wikipedia HD" else null
            )
            (listOf(pinnedCard) + nearbyGeoPlaces).distinctBy { it.name.lowercase() }.take(7)
        } else {
            val wikiItems = withTimeoutOrNull(6000L) {
                DestinationImageService.fetchUniquePlaceHighlights(context, cleanDest, limit = 5)
            }.orEmpty()
            wikiItems.ifEmpty {
                listOf(
                    DestinationPlaceItem(
                        id = "uniq_${cleanDest.hashCode()}",
                        name = cleanDest,
                        shortDescription = "Explore landmarks, local food, and markets in $cleanDest.",
                        location = cleanDest,
                        category = "Destination",
                        isVerified = false
                    )
                )
            }
        }

        val regionalDefaults = buildIndianRegionalDiscovery(
            destination = cleanDest,
            cityHint = cityHint,
            stateHint = catalogEntry?.state.orEmpty(),
            places = fallbackAttractions
        )

        DestinationPersonalizationBundle(
            destination = cleanDest,
            summary = if (exactMatch) catalogEntry?.description ?: "" else "Personalized highlights for $cleanDest.",
            weather = liveWeather,
            carousel = fallbackAttractions,
            food = regionalDefaults.first,
            places = fallbackAttractions,
            shopping = regionalDefaults.second,
            updates = emptyList(),
            miniItinerary = regionalDefaults.third,
            travelTips = listOf(
                TravelTip("Weather", liveWeather?.travelSuggestion ?: "Check local weather before heading out in $cleanDest."),
                TravelTip("Local Explore", "Tap Open on Map on any attraction in $cleanDest to view exact directions.")
            ),
            isAiLive = false,
            statusNotice = "Showing $cleanDest-specific highlights & live weather. Add your ChatGPT/Gemini key in FINZO for full AI food & shopping guides."
        )
    }

    private val majorIndianCities = listOf(
        "chennai", "bengaluru", "bangalore", "mumbai", "delhi", "new delhi",
        "hyderabad", "kolkata", "pune", "jaipur", "kochi", "ahmedabad",
        "lucknow", "chandigarh", "surat", "indore", "nagpur", "coimbatore"
    )

    private fun isCompatibleWithCity(itemName: String, itemLocation: String, cityHint: String): Boolean {
        if (PlaceGeocodingService.containsForeignPlaceKeyword("$itemName $itemLocation")) {
            return false
        }
        if (cityHint.isBlank()) return true
        val cityLower = cityHint.lowercase()
        val combined = "$itemName $itemLocation".lowercase()
        for (otherCity in majorIndianCities) {
            if (!cityLower.contains(otherCity) && combined.contains(otherCity)) {
                return false
            }
        }
        return true
    }

    private suspend fun enrichWithRealImages(
        bundle: DestinationPersonalizationBundle,
        cityHint: String = "",
        nearbyGeoPlaces: List<DestinationPlaceItem> = emptyList()
    ): DestinationPersonalizationBundle {
        val effectiveCity = cityHint.ifBlank { bundle.destination }
        val filteredAiPlaces = bundle.places.filter { isCompatibleWithCity(it.name, it.location, cityHint) }
        val filteredAiCarousel = bundle.carousel.filter { isCompatibleWithCity(it.name, it.location, cityHint) }

        val mergedPlaces = (filteredAiPlaces + nearbyGeoPlaces)
            .distinctBy { it.name.lowercase() }
            .take(8)

        val catalogEntry = IndiaDestinationsCatalog.findByNameOrAlias(bundle.destination)
        val baseCarousel = if (filteredAiCarousel.size >= 5) {
            filteredAiCarousel
        } else {
            val extraNames = catalogEntry?.famousAttractions.orEmpty()
                .filter { name -> filteredAiCarousel.none { it.name.equals(name, ignoreCase = true) } }
            val extras = extraNames.take(5 - filteredAiCarousel.size).mapIndexed { idx, name ->
                DestinationPlaceItem(
                    id = "ext_${idx}_${name.hashCode()}",
                    name = name,
                    shortDescription = "Iconic attraction in ${bundle.destination}",
                    location = catalogEntry?.let { "${it.name}, ${it.state}" } ?: effectiveCity,
                    category = catalogEntry?.category ?: "Landmark",
                    isVerified = true
                )
            }
            (filteredAiCarousel + extras + nearbyGeoPlaces).distinctBy { it.name.lowercase() }
        }

        val foodHighlights = bundle.food.take(2).mapIndexed { idx, f ->
            DestinationPlaceItem(
                id = "food_car_${idx}_${f.name.hashCode()}",
                name = f.name,
                shortDescription = f.whyFamous.ifBlank { f.description },
                location = effectiveCity,
                category = "Famous Food",
                isVerified = true
            )
        }
        val combinedCarousel = (baseCarousel + foodHighlights)
            .distinctBy { it.name.lowercase() }
            .take(7)

        val enrichedCarousel = withTimeoutOrNull(6500L) {
            coroutineScope {
                combinedCarousel.map { item ->
                    async {
                        val fetched = item.imageUrl?.takeIf { it.isNotBlank() }
                            ?: DestinationImageService.fetchRealImageUrl(context, item.name, effectiveCity)
                        item.copy(
                            imageUrl = fetched,
                            imageAttribution = if (fetched != null) "Wikimedia / Wikipedia HD" else null
                        )
                    }
                }.awaitAll()
            }
        } ?: combinedCarousel

        val enrichedPlaces = withTimeoutOrNull(6500L) {
            coroutineScope {
                mergedPlaces.map { item ->
                    async {
                        val fetched = item.imageUrl?.takeIf { it.isNotBlank() }
                            ?: DestinationImageService.fetchRealImageUrl(context, item.name, effectiveCity)
                        item.copy(
                            imageUrl = fetched,
                            imageAttribution = if (fetched != null) "Wikimedia / Wikipedia HD" else null
                        )
                    }
                }.awaitAll()
            }
        } ?: mergedPlaces

        val regionalFallback = buildIndianRegionalDiscovery(
            destination = bundle.destination,
            cityHint = effectiveCity,
            stateHint = catalogEntry?.state.orEmpty(),
            places = enrichedPlaces
        )

        return bundle.copy(
            carousel = enrichedCarousel,
            places = enrichedPlaces,
            food = bundle.food.ifEmpty { regionalFallback.first },
            shopping = bundle.shopping.ifEmpty { regionalFallback.second },
            miniItinerary = bundle.miniItinerary.ifEmpty { regionalFallback.third }
        )
    }

    suspend fun fetchSurprise(
        destination: String,
        interests: List<TravelInterest>
    ): SurpriseRecommendation? = withContext(Dispatchers.IO) {
        // Try Cloud Function first
        runCatching {
            val res = functions.getHttpsCallable("surpriseMeDestination")
                .call(mapOf("destination" to destination, "interests" to interests.map { it.displayName }))
                .await()
            @Suppress("UNCHECKED_CAST")
            val data = res.getData() as? Map<String, Any?>
            @Suppress("UNCHECKED_CAST")
            val s = data?.get("surprise") as? Map<String, Any?>
            if (s != null) {
                return@withContext SurpriseRecommendation(
                    title = s["title"]?.toString() ?: "Local Discovery",
                    category = s["category"]?.toString() ?: "Experience",
                    description = s["description"]?.toString() ?: "",
                    whySpecial = s["whySpecial"]?.toString() ?: ""
                )
            }
        }

        // Fallback to OpenAI ChatGPT
        val apiKey = FinzoChatService.getApiKey(context)
        if (apiKey.startsWith("sk-")) {
            val jsonStr = callOpenAiJson(
                apiKey = apiKey,
                prompt = """Pick one surprising, underrated real attraction, local dish, or cultural gem in "$destination, India" (strictly inside India; interests: ${interests.joinToString { it.displayName }}). Return ONLY JSON: {"title":"","category":"","description":"","whySpecial":""}"""
            )
            if (jsonStr != null) {
                return@withContext runCatching {
                    val o = JSONObject(jsonStr)
                    SurpriseRecommendation(
                        title = o.optString("title", "Hidden Gem"),
                        category = o.optString("category", "Discovery"),
                        description = o.optString("description", ""),
                        whySpecial = o.optString("whySpecial", "")
                    )
                }.getOrNull()
            }
        }
        null
    }

    private suspend fun tryCloudFunction(
        destination: String,
        interests: List<TravelInterest>,
        fallbackWeather: LiveDestinationWeather?
    ): DestinationPersonalizationBundle? {
        return runCatching {
            val res = functions.getHttpsCallable("personalizeDestination")
                .call(
                    mapOf(
                        "destination" to destination,
                        "interests" to interests.map { it.displayName },
                        "durationDays" to 3
                    )
                )
                .await()
            @Suppress("UNCHECKED_CAST")
            val root = res.getData() as? Map<String, Any?> ?: return null
            if (root["aiGenerated"] != true) return null
            @Suppress("UNCHECKED_CAST")
            val dataMap = root["data"] as? Map<String, Any?> ?: return null
            val json = JSONObject(dataMap)
            parseBundleFromJson(destination, json, fallbackWeather, isAiLive = true)
        }.getOrNull()
    }

    private fun tryGeminiPersonalization(
        apiKey: String,
        destination: String,
        cityHint: String,
        resolvedPlace: com.viznu.destiny.domain.model.ValidatedPlace?,
        interests: List<TravelInterest>,
        weather: LiveDestinationWeather?
    ): DestinationPersonalizationBundle? {
        val interestsText = if (interests.isEmpty()) "sightseeing, local food, shopping, culture" else interests.joinToString { it.displayName }
        val locationLock = buildString {
            append("\"$destination\"")
            if (cityHint.isNotBlank() && !destination.contains(cityHint, ignoreCase = true)) {
                append(" in $cityHint")
            }
            if (resolvedPlace != null) {
                append(" (${resolvedPlace.state}, India; coordinates ${resolvedPlace.lat}, ${resolvedPlace.lon})")
            } else {
                append(", India")
            }
        }
        val prompt = """
            DESTINY is strictly an India-only travel companion.
            Curate a factual travel guide for $locationLock.
            Interests: $interestsText.
            ${weather?.let { "Live weather: ${it.currentTemp}°C, ${it.condition}, rain ${it.rainProbability}%." } ?: ""}
            CRITICAL LOCATION RULES:
            - ONLY include places, landmarks, markets, and food spots located in/near $locationLock (within 15 km).
            - NEVER include places from other Indian cities (e.g. if the destination is in Chennai, NEVER suggest Bangalore, Mumbai, Delhi, or branches of a mall/brand in other cities).
            - Never invent fake prices, opening hours, or fake current events. Use null if unknown.
            Include AT LEAST 5 nearby famous areas/landmarks in "places" and AT LEAST 5 local dishes in "food", plus 5+ mixed highlights in "carousel".
            Return ONLY valid JSON:
            {
              "summary": "short 1-sentence welcome",
              "carousel": [{"name":"","shortDescription":"","location":"","category":"","bestTimeToVisit":null}],
              "food": [{"name":"","description":"","location":"","whyFamous":"","priceRange":null,"isVegetarian":true,"isNonVeg":false,"category":"Famous Food"}],
              "places": [{"name":"","description":"","category":"Famous Area","distance":null,"openingHours":null,"entryFee":null,"bestTimeToVisit":null,"isVerified":true}],
              "shopping": [{"itemName":"","whyFamous":"","markets":"","priceRange":null}],
              "updates": [{"title":"","summary":"","date":null,"source":null}],
              "miniItinerary": [{"slot":"Morning","title":"","description":"","category":""},{"slot":"Afternoon","title":"","description":"","category":""},{"slot":"Evening","title":"","description":"","category":""}],
              "travelTips": [{"category":"Customs","tip":""},{"category":"Transport","tip":""}]
            }
        """.trimIndent()

        val jsonStr = callGeminiJson(apiKey, prompt) ?: return null
        return runCatching {
            val cleaned = jsonStr.removePrefix("```json").removePrefix("```").removeSuffix("```").trim()
            parseBundleFromJson(destination, JSONObject(cleaned), weather, isAiLive = true)
        }.getOrNull()
    }

    private fun callGeminiJson(apiKey: String, prompt: String): String? {
        val models = listOf("gemini-flash-lite-latest", "gemini-2.5-flash")
        for (model in models) {
            val result = runCatching {
                val body = JSONObject()
                    .put(
                        "contents",
                        JSONArray().put(
                            JSONObject()
                                .put("role", "user")
                                .put("parts", JSONArray().put(JSONObject().put("text", prompt)))
                        )
                    )
                    .put(
                        "generationConfig",
                        JSONObject()
                            .put("temperature", 0.4)
                            .put("maxOutputTokens", 1800)
                            .put("responseMimeType", "application/json")
                    )

                val url = URL("https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent?key=$apiKey")
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    setRequestProperty("Content-Type", "application/json")
                    connectTimeout = 7000
                    readTimeout = 10000
                    doOutput = true
                }
                OutputStreamWriter(conn.outputStream).use { it.write(body.toString()) }
                if (conn.responseCode !in 200..299) return@runCatching null
                val raw = BufferedReader(InputStreamReader(conn.inputStream)).use { it.readText() }
                JSONObject(raw)
                    .getJSONArray("candidates")
                    .getJSONObject(0)
                    .getJSONObject("content")
                    .getJSONArray("parts")
                    .getJSONObject(0)
                    .getString("text")
            }.getOrNull()
            if (!result.isNullOrBlank()) return result
        }
        return null
    }

    private fun tryOpenAiPersonalization(
        apiKey: String,
        destination: String,
        cityHint: String,
        resolvedPlace: com.viznu.destiny.domain.model.ValidatedPlace?,
        interests: List<TravelInterest>,
        weather: LiveDestinationWeather?
    ): DestinationPersonalizationBundle? {
        val interestsText = if (interests.isEmpty()) "sightseeing, local food, shopping, culture" else interests.joinToString { it.displayName }
        val locationLock = buildString {
            append("\"$destination\"")
            if (cityHint.isNotBlank() && !destination.contains(cityHint, ignoreCase = true)) {
                append(" in $cityHint")
            }
            if (resolvedPlace != null) {
                append(" (${resolvedPlace.state}, India; coordinates ${resolvedPlace.lat}, ${resolvedPlace.lon})")
            } else {
                append(", India")
            }
        }
        val prompt = """
            DESTINY is strictly an India-only travel companion.
            Curate a factual travel guide for $locationLock.
            Interests: $interestsText.
            ${weather?.let { "Live weather: ${it.currentTemp}°C, ${it.condition}, rain ${it.rainProbability}%." } ?: ""}
            CRITICAL LOCATION RULES:
            - ONLY include places, landmarks, markets, and food spots located in/near $locationLock (within 15 km).
            - NEVER include places from other Indian cities or branches in other cities.
            - Never invent fake prices, opening hours, or fake current events. Use null if unknown. For updates, return [] if no verified current event is known.
            Return ONLY valid JSON:
            {
              "summary": "short 1-sentence welcome",
              "carousel": [{"name":"","shortDescription":"","location":"","category":"","bestTimeToVisit":null}],
              "food": [{"name":"","description":"","location":"","whyFamous":"","priceRange":null,"isVegetarian":true,"isNonVeg":false,"category":"Dish"}],
              "places": [{"name":"","description":"","category":"Attraction","distance":null,"openingHours":null,"entryFee":null,"bestTimeToVisit":null,"isVerified":true}],
              "shopping": [{"itemName":"","whyFamous":"","markets":"","priceRange":null}],
              "updates": [{"title":"","summary":"","date":null,"source":null}],
              "miniItinerary": [{"slot":"Morning","title":"","description":"","category":""},{"slot":"Afternoon","title":"","description":"","category":""},{"slot":"Evening","title":"","description":"","category":""}],
              "travelTips": [{"category":"Customs","tip":""},{"category":"Transport","tip":""}]
            }
        """.trimIndent()

        val jsonStr = callOpenAiJson(apiKey, prompt) ?: return null
        return runCatching {
            parseBundleFromJson(destination, JSONObject(jsonStr), weather, isAiLive = true)
        }.getOrNull()
    }

    private fun callOpenAiJson(apiKey: String, prompt: String): String? {
        return runCatching {
            val body = JSONObject()
                .put("model", "gpt-4o-mini")
                .put("response_format", JSONObject().put("type", "json_object"))
                .put(
                    "messages",
                    JSONArray().put(JSONObject().put("role", "user").put("content", prompt))
                )
                .put("temperature", 0.5)
                .put("max_tokens", 1400)

            val conn = (URL("https://api.openai.com/v1/chat/completions").openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Authorization", "Bearer $apiKey")
                connectTimeout = 15000
                readTimeout = 25000
                doOutput = true
            }
            OutputStreamWriter(conn.outputStream).use { it.write(body.toString()) }
            if (conn.responseCode !in 200..299) return@runCatching null
            val raw = BufferedReader(InputStreamReader(conn.inputStream)).use { it.readText() }
            JSONObject(raw)
                .getJSONArray("choices")
                .getJSONObject(0)
                .getJSONObject("message")
                .getString("content")
        }.getOrNull()
    }

    private fun parseBundleFromJson(
        destination: String,
        json: JSONObject,
        weather: LiveDestinationWeather?,
        isAiLive: Boolean
    ): DestinationPersonalizationBundle {
        fun optNullable(obj: JSONObject, key: String): String? {
            if (!obj.has(key) || obj.isNull(key)) return null
            val v = obj.optString(key, "")
            return v.takeIf { it.isNotBlank() && it != "null" }
        }

        val carouselArr = json.optJSONArray("carousel") ?: JSONArray()
        val carousel = (0 until carouselArr.length()).map { i ->
            val o = carouselArr.getJSONObject(i)
            DestinationPlaceItem(
                id = "car_${i}_${o.optString("name").hashCode()}",
                name = o.optString("name"),
                shortDescription = o.optString("shortDescription"),
                location = o.optString("location", destination),
                category = o.optString("category", "Highlight"),
                bestTimeToVisit = optNullable(o, "bestTimeToVisit"),
                isVerified = true,
                imageUrl = optNullable(o, "imageUrl"),
                imageAttribution = optNullable(o, "imageAttribution")
            )
        }

        val foodArr = json.optJSONArray("food") ?: JSONArray()
        val food = (0 until foodArr.length()).map { i ->
            val o = foodArr.getJSONObject(i)
            FoodRecommendation(
                id = "food_${i}_${o.optString("name").hashCode()}",
                name = o.optString("name"),
                description = o.optString("description"),
                location = o.optString("location", destination),
                whyFamous = o.optString("whyFamous"),
                priceRange = optNullable(o, "priceRange"),
                isVegetarian = o.optBoolean("isVegetarian", true),
                isNonVeg = o.optBoolean("isNonVeg", false),
                category = o.optString("category", "Dish")
            )
        }

        val placesArr = json.optJSONArray("places") ?: JSONArray()
        val places = (0 until placesArr.length()).map { i ->
            val o = placesArr.getJSONObject(i)
            DestinationPlaceItem(
                id = "place_${i}_${o.optString("name").hashCode()}",
                name = o.optString("name"),
                shortDescription = o.optString("description"),
                location = destination,
                category = o.optString("category", "Attraction"),
                distance = optNullable(o, "distance"),
                openingHours = optNullable(o, "openingHours"),
                entryFee = optNullable(o, "entryFee"),
                bestTimeToVisit = optNullable(o, "bestTimeToVisit"),
                isVerified = o.optBoolean("isVerified", false),
                imageUrl = optNullable(o, "imageUrl"),
                imageAttribution = optNullable(o, "imageAttribution")
            )
        }

        val shopArr = json.optJSONArray("shopping") ?: JSONArray()
        val shopping = (0 until shopArr.length()).map { i ->
            val o = shopArr.getJSONObject(i)
            ShoppingRecommendation(
                id = "shop_${i}_${o.optString("itemName").hashCode()}",
                itemName = o.optString("itemName"),
                whyFamous = o.optString("whyFamous"),
                markets = o.optString("markets"),
                priceRange = optNullable(o, "priceRange")
            )
        }

        val updArr = json.optJSONArray("updates") ?: JSONArray()
        val updates = (0 until updArr.length()).map { i ->
            val o = updArr.getJSONObject(i)
            DestinationUpdate(
                id = "upd_$i",
                title = o.optString("title"),
                summary = o.optString("summary"),
                date = optNullable(o, "date"),
                source = optNullable(o, "source")
            )
        }

        val itinArr = json.optJSONArray("miniItinerary") ?: JSONArray()
        val miniItinerary = (0 until itinArr.length()).map { i ->
            val o = itinArr.getJSONObject(i)
            MiniItinerarySlot(
                slot = o.optString("slot", "Day"),
                title = o.optString("title"),
                description = o.optString("description"),
                category = o.optString("category", "Explore")
            )
        }

        val tipsArr = json.optJSONArray("travelTips") ?: JSONArray()
        val travelTips = (0 until tipsArr.length()).map { i ->
            val o = tipsArr.getJSONObject(i)
            TravelTip(
                category = o.optString("category", "Tip"),
                tip = o.optString("tip")
            )
        }

        return DestinationPersonalizationBundle(
            destination = destination,
            summary = json.optString("summary", "Personalized guide for $destination"),
            weather = weather,
            carousel = carousel,
            food = food,
            places = places,
            shopping = shopping,
            updates = updates,
            miniItinerary = miniItinerary,
            travelTips = travelTips,
            isAiLive = isAiLive
        )
    }

    suspend fun fetchLiveWeather(destination: String): LiveDestinationWeather? =
        withContext(Dispatchers.IO) {
            fetchOpenMeteoWeather(destination.ifBlank { "New Delhi" })
        }

    private fun fetchOpenMeteoWeather(
        destination: String,
        resolvedPlace: com.viznu.destiny.domain.model.ValidatedPlace? = null
    ): LiveDestinationWeather? {
        return runCatching {
            val lat: Double
            val lon: Double
            val name: String
            val country: String
            if (resolvedPlace != null) {
                lat = resolvedPlace.lat
                lon = resolvedPlace.lon
                name = resolvedPlace.city.ifBlank { resolvedPlace.shortName }
                country = resolvedPlace.country.ifBlank { "India" }
            } else {
                val encoded = URLEncoder.encode(destination, "UTF-8")
                val geoUrl = URL("https://geocoding-api.open-meteo.com/v1/search?name=$encoded&count=5&language=en&format=json")
                val geoRaw = geoUrl.openStream().bufferedReader().use { it.readText() }
                val results = JSONObject(geoRaw).optJSONArray("results")
                val indiaLoc = if (results != null) {
                    (0 until results.length())
                        .map { results.getJSONObject(it) }
                        .firstOrNull {
                            it.optString("country_code").equals("IN", ignoreCase = true) ||
                                it.optString("country").equals("India", ignoreCase = true)
                        }
                } else null

                val catalogEntry = IndiaDestinationsCatalog.findByNameOrAlias(destination)
                if (indiaLoc != null) {
                    lat = indiaLoc.getDouble("latitude")
                    lon = indiaLoc.getDouble("longitude")
                    name = indiaLoc.optString("name", destination)
                    country = indiaLoc.optString("country", "India")
                } else if (catalogEntry != null) {
                    lat = catalogEntry.latitude
                    lon = catalogEntry.longitude
                    name = catalogEntry.name
                    country = "India"
                } else {
                    return null
                }
            }

            val forecastUrl = URL(
                "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon&current=temperature_2m,relative_humidity_2m,wind_speed_10m,weather_code&hourly=temperature_2m,weather_code&daily=weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max&timezone=auto&forecast_days=4"
            )
            val fRaw = forecastUrl.openStream().bufferedReader().use { it.readText() }
            val fJson = JSONObject(fRaw)
            val curr = fJson.getJSONObject("current")
            val daily = fJson.getJSONObject("daily")
            val code = curr.optInt("weather_code", 0)
            val (condition, isRainy) = decodeWeatherCode(code)
            val rainProb = daily.optJSONArray("precipitation_probability_max")?.optInt(0, 0) ?: 0
            val temp = curr.optDouble("temperature_2m", 22.0).toInt()

            val suggestion = if (isRainy || rainProb >= 50) {
                "Rain is likely in $name. Favor indoor museums, covered markets, and cozy cafes."
            } else {
                "Great weather in $name for outdoor landmarks, beaches, and evening walks."
            }

            val dates = daily.optJSONArray("time")
            val maxArr = daily.optJSONArray("temperature_2m_max")
            val minArr = daily.optJSONArray("temperature_2m_min")
            val dailyCodeArr = daily.optJSONArray("weather_code")
            val dailyRainArr = daily.optJSONArray("precipitation_probability_max")

            val todayMin = minArr?.optDouble(0)?.toInt()
            val todayMax = maxArr?.optDouble(0)?.toInt()

            val forecastSummary = if (dates != null && maxArr != null && minArr != null) {
                (0 until minOf(dates.length(), 4)).map { i ->
                    "${dates.getString(i)}: ${minArr.getDouble(i).toInt()}°–${maxArr.getDouble(i).toInt()}°C"
                }
            } else emptyList()

            val dateFormatter = java.time.format.DateTimeFormatter.ofPattern("d MMM", java.util.Locale.ENGLISH)
            val dayNameFormatter = java.time.format.DateTimeFormatter.ofPattern("EEE", java.util.Locale.ENGLISH)
            val dailySlots = if (dates != null && maxArr != null && minArr != null) {
                (0 until minOf(dates.length(), 4)).map { i ->
                    val isoDate = dates.optString(i)
                    val parsedDate = runCatching { java.time.LocalDate.parse(isoDate) }.getOrNull()
                    val dayLabel = when (i) {
                        0 -> "Today"
                        1 -> "Tomorrow"
                        else -> parsedDate?.format(dayNameFormatter) ?: "Day ${i + 1}"
                    }
                    val dLabel = parsedDate?.format(dateFormatter) ?: isoDate
                    val dCode = dailyCodeArr?.optInt(i, code) ?: code
                    val (dCond, _) = decodeWeatherCode(dCode)
                    val dRain = dailyRainArr?.optInt(i, 0) ?: 0
                    com.viznu.destiny.domain.model.DailyWeatherForecastSlot(
                        dayLabel = dayLabel,
                        dateLabel = dLabel,
                        condition = dCond,
                        minTemp = minArr.optDouble(i, temp.toDouble()).toInt(),
                        maxTemp = maxArr.optDouble(i, temp.toDouble()).toInt(),
                        rainProbability = dRain,
                        weatherCode = dCode
                    )
                }
            } else emptyList()

            val hourlyObj = fJson.optJSONObject("hourly")
            val hourlyTimes = hourlyObj?.optJSONArray("time")
            val hourlyTemps = hourlyObj?.optJSONArray("temperature_2m")
            val hourlyCodes = hourlyObj?.optJSONArray("weather_code")
            val currentHourPrefix = curr.optString("time", "").take(13) // YYYY-MM-DDTHH
            val startHourIdx = if (hourlyTimes != null && currentHourPrefix.isNotBlank()) {
                val found = (0 until hourlyTimes.length()).indexOfFirst { idx ->
                    hourlyTimes.optString(idx).startsWith(currentHourPrefix)
                }
                if (found >= 0) found else 0
            } else 0
            val hourlySlots = if (hourlyTimes != null && hourlyTemps != null) {
                (startHourIdx until minOf(hourlyTimes.length(), startHourIdx + 6)).mapIndexed { offset, idx ->
                    val rawTime = hourlyTimes.optString(idx)
                    val hhmm = if (rawTime.length >= 16) rawTime.substring(11, 16) else "${(idx % 24).toString().padStart(2, '0')}:00"
                    val hCode = hourlyCodes?.optInt(idx, code) ?: code
                    val (hCond, _) = decodeWeatherCode(hCode)
                    com.viznu.destiny.domain.model.HourlyWeatherSlot(
                        timeLabel = if (offset == 0) "Now" else hhmm,
                        temp = hourlyTemps.optDouble(idx, temp.toDouble()).toInt(),
                        condition = hCond,
                        weatherCode = hCode
                    )
                }
            } else emptyList()

            LiveDestinationWeather(
                location = if (country.isNotBlank()) "$name, $country" else name,
                currentTemp = temp,
                condition = condition,
                rainProbability = rainProb,
                windSpeedKm = curr.optDouble("wind_speed_10m", 10.0).toInt(),
                humidityPct = curr.optInt("relative_humidity_2m", 60),
                travelSuggestion = suggestion,
                source = "Open-Meteo Live API",
                latitude = lat,
                longitude = lon,
                forecastSummary = forecastSummary,
                minTemp = todayMin,
                maxTemp = todayMax,
                weatherCode = code,
                hourlySlots = hourlySlots,
                dailySlots = dailySlots
            )
        }.getOrNull()
    }

    private fun decodeWeatherCode(code: Int): Pair<String, Boolean> = when {
        code == 0 -> "Clear Sky" to false
        code <= 3 -> "Partly Cloudy" to false
        code <= 48 -> "Misty / Foggy" to false
        code <= 67 -> "Rainy" to true
        code <= 77 -> "Snowy" to false
        code <= 82 -> "Rain Showers" to true
        else -> "Thunderstorms" to true
    }

    private fun buildIndianRegionalDiscovery(
        destination: String,
        cityHint: String,
        stateHint: String,
        places: List<DestinationPlaceItem>
    ): Triple<List<FoodRecommendation>, List<ShoppingRecommendation>, List<MiniItinerarySlot>> {
        val key = "$destination $cityHint $stateHint".lowercase()
        val areaLabel = cityHint.ifBlank { destination }

        val foods = when {
            key.contains("chennai") || key.contains("tamil") || key.contains("madurai") || key.contains("ooty") || key.contains("pondicherry") -> listOf(
                FoodRecommendation("f_1", "Madras Filter Coffee", "Rich brass-davara decoction coffee served frothy at iconic local sabhas & tiffin centres.", areaLabel, "Authentic South Indian morning ritual in $areaLabel", "₹40–₹90", isVegetarian = true, category = "Beverage"),
                FoodRecommendation("f_2", "Ghee Roast Dosa & Sambar", "Crisp golden fermented crepe served with spiced lentil sambar and three chutneys.", areaLabel, "Signature $areaLabel breakfast favorite", "₹90–₹180", isVegetarian = true, category = "Tiffin"),
                FoodRecommendation("f_3", "Chettinad Masala & Parotta", "Flaky layered parotta paired with aromatic star-anise spiced Chettinad gravy.", areaLabel, "Famous Tamil Nadu regional specialty", "₹180–₹350", isVegetarian = false, isNonVeg = true, category = "Main Course"),
                FoodRecommendation("f_4", "Jigarthanda", "Chilled almond-gum, sarsaparilla syrup, and thickened milk dessert.", areaLabel, "Beloved South Indian street cooler", "₹80–₹140", isVegetarian = true, category = "Dessert")
            )
            key.contains("kerala") || key.contains("munnar") || key.contains("kochi") || key.contains("alleppey") -> listOf(
                FoodRecommendation("f_1", "Malabar Parotta & Vegetable Stew", "Flaky flatbread simmered with mild coconut milk, curry leaves, and whole spices.", areaLabel, "Classic Kerala comfort pairing", "₹150–₹280", isVegetarian = true),
                FoodRecommendation("f_2", "Appam with Coconut Stew", "Lacy fermented rice hoppers with soft centers and fragrant stew.", areaLabel, "Iconic coastal breakfast in $areaLabel", "₹120–₹240", isVegetarian = true),
                FoodRecommendation("f_3", "Banana Chips & Unniyappam", "Crisp Nendran banana chips fried in pure coconut oil.", areaLabel, "Fresh artisan market snack", "₹100–₹220", isVegetarian = true)
            )
            key.contains("jaipur") || key.contains("udaipur") || key.contains("rajasthan") || key.contains("jodhpur") -> listOf(
                FoodRecommendation("f_1", "Dal Baati Churma", "Baked wheat baatis dipped in ghee, spicy five-lentil dal, and sweet churma.", areaLabel, "Royal Rajasthani feast of $areaLabel", "₹220–₹420", isVegetarian = true),
                FoodRecommendation("f_2", "Pyaaz Kachori", "Flaky pastry stuffed with caramelized spiced onions and tamarind chutney.", areaLabel, "Famous Rajasthani street snack", "₹40–₹80", isVegetarian = true),
                FoodRecommendation("f_3", "Mawa Ghewar", "Crisp honeycomb sweet soaked in saffron syrup and topped with rabri.", areaLabel, "Traditional heritage dessert", "₹120–₹300", isVegetarian = true)
            )
            key.contains("goa") -> listOf(
                FoodRecommendation("f_1", "Goan Fish Curry & Rice", "Tangy coconut-tamarind masala simmered with fresh coastal catch.", areaLabel, "Soul food of Goa", "₹250–₹480", isVegetarian = false, isNonVeg = true),
                FoodRecommendation("f_2", "Goan Bebinca", "Layered spiced coconut-milk baked pudding topped with nutmeg.", areaLabel, "Classic Goan dessert", "₹150–₹250", isVegetarian = true)
            )
            key.contains("delhi") || key.contains("agra") -> listOf(
                FoodRecommendation("f_1", "Chandni Chowk Chole Bhature", "Puffy golden bhature served alongside slow-cooked spiced chickpeas & pickle.", areaLabel, "Iconic Old Delhi breakfast", "₹100–₹200", isVegetarian = true),
                FoodRecommendation("f_2", "Dilli Aloo Chaat", "Crisp fried potato cubes tossed in tangy tamarind, mint, and roasted cumin.", areaLabel, "Classic North Indian street food", "₹60–₹130", isVegetarian = true),
                FoodRecommendation("f_3", "Kulhad Chai & Jalebi", "Warm saffron-cardamom jalebis paired with clay-cup masala chai.", areaLabel, "Evening bazaar staple", "₹70–₹150", isVegetarian = true)
            )
            key.contains("mumbai") || key.contains("pune") -> listOf(
                FoodRecommendation("f_1", "Mumbai Vada Pav", "Spiced potato fritter inside soft ladi pav with garlic peanut chutney.", areaLabel, "Signature street bite of Maharashtra", "₹25–₹60", isVegetarian = true),
                FoodRecommendation("f_2", "Butter Pav Bhaji", "Slow-mashed spiced vegetable medley served with toasted buttered pav.", areaLabel, "Late-evening promenade favorite", "₹120–₹220", isVegetarian = true)
            )
            else -> listOf(
                FoodRecommendation("f_1", "Local Masala Dosa & Filter Chai", "Crisp golden south/central Indian tiffin favorite paired with brewed spices.", areaLabel, "Popular morning specialty near $areaLabel", "₹80–₹180", isVegetarian = true),
                FoodRecommendation("f_2", "Regional Thali Platter", "Complete balanced platter featuring seasonal curries, breads, rice, and sweet.", areaLabel, "Best way to sample authentic $areaLabel flavors", "₹180–₹360", isVegetarian = true),
                FoodRecommendation("f_3", "Indian Street Chaat & Lassi", "Tangy, crunchy street chaat followed by thick earthen-pot sweet lassi.", areaLabel, "Classic evening walk treat", "₹70–₹150", isVegetarian = true)
            )
        }

        val shops = when {
            key.contains("chennai") || key.contains("tamil") -> listOf(
                ShoppingRecommendation("s_1", "Kanchipuram & Cotton Sarees", "Pure mulberry silk and breathable handloom cottons woven by Tamil artisans.", "T. Nagar & Mylapore Bazaars", "₹1,200–₹12,000"),
                ShoppingRecommendation("s_2", "Brass Kuthuvilakku & Temple Crafts", "Hand-cast bronze lamps and Poompuhar handicraft decor.", "Poompuhar Emporium & Luz Corner", "₹450–₹3,500"),
                ShoppingRecommendation("s_3", "Roasted Filter Coffee & Spices", "Freshly ground Peaberry-chicory blends and Nilgiri aromatic oils.", "Mylapore Tank Market", "₹250–₹800")
            )
            key.contains("jaipur") || key.contains("rajasthan") -> listOf(
                ShoppingRecommendation("s_1", "Block-Print Textiles & Mojari", "Hand-stamped indigo/crimson cotton prints and embroidered leather jutis.", "Johari & Bapu Bazaar", "₹400–₹2,500"),
                ShoppingRecommendation("s_2", "Jaipur Blue Pottery", "Kiln-fired quartz craft painted with floral turquoise motifs.", "Amer Road & Mirza Ismail Rd", "₹300–₹2,000")
            )
            key.contains("kerala") -> listOf(
                ShoppingRecommendation("s_1", "Malabar Black Pepper & Cardamom", "Estate-fresh aromatic spice packs direct from Kerala hills.", "Local Spice Bazaars", "₹200–₹900"),
                ShoppingRecommendation("s_2", "Kasavu Handloom Cotton", "Iconic gold-bordered off-white Kerala handloom weaves.", "City Handloom Emporium", "₹650–₹3,000")
            )
            else -> listOf(
                ShoppingRecommendation("s_1", "Handloom Textiles & Craft", "Authentic regional weaves, shawls, and artisanal souvenirs from $areaLabel.", "$areaLabel Main Market", "₹350–₹2,500"),
                ShoppingRecommendation("s_2", "Indian Spices & Herbal Tea", "Freshly packed regional masala blends, Darjeeling/Nilgiri tea & snacks.", "$areaLabel Heritage Bazaar", "₹200–₹800"),
                ShoppingRecommendation("s_3", "Brass & Wood Handicrafts", "Traditional handmade decor pieces crafted by local Indian artisans.", "Government Craft Emporium", "₹400–₹2,200")
            )
        }

        val firstPlace = places.getOrNull(0)?.name ?: destination
        val secondPlace = places.getOrNull(1)?.name ?: "Old Town & Heritage Quarter"
        val experiences = listOf(
            MiniItinerarySlot("Morning", "Sunrise Walk at $firstPlace", "Start early to beat crowds, capture golden morning light, and explore local architecture in $areaLabel.", "Heritage & Views"),
            MiniItinerarySlot("Afternoon", "Local Culinary & Market Trail", "Sample authentic dishes like ${foods.firstOrNull()?.name ?: "regional specialties"} and browse artisan shops nearby.", "Food & Culture"),
            MiniItinerarySlot("Evening", "Golden Hour at $secondPlace", "Unwind during twilight around $secondPlace with street snacks, music, and evening photography.", "Local Vibe")
        )

        return Triple(foods, shops, experiences)
    }

    private fun saveCachedBundle(key: String, bundle: DestinationPersonalizationBundle) {
        val o = JSONObject()
            .put("destination", bundle.destination)
            .put("summary", bundle.summary)
            .put("isAiLive", bundle.isAiLive)
            .put("fetchedAtMillis", bundle.fetchedAtMillis)
            .put("carousel", JSONArray().apply {
                bundle.carousel.forEach {
                    put(JSONObject().put("name", it.name).put("shortDescription", it.shortDescription)
                        .put("location", it.location).put("category", it.category)
                        .put("bestTimeToVisit", it.bestTimeToVisit)
                        .put("imageUrl", it.imageUrl)
                        .put("imageAttribution", it.imageAttribution))
                }
            })
            .put("food", JSONArray().apply {
                bundle.food.forEach {
                    put(JSONObject().put("name", it.name).put("description", it.description)
                        .put("location", it.location).put("whyFamous", it.whyFamous)
                        .put("priceRange", it.priceRange).put("isVegetarian", it.isVegetarian)
                        .put("isNonVeg", it.isNonVeg).put("category", it.category))
                }
            })
            .put("places", JSONArray().apply {
                bundle.places.forEach {
                    put(JSONObject().put("name", it.name).put("description", it.shortDescription)
                        .put("category", it.category).put("distance", it.distance)
                        .put("openingHours", it.openingHours).put("entryFee", it.entryFee)
                        .put("bestTimeToVisit", it.bestTimeToVisit).put("isVerified", it.isVerified)
                        .put("imageUrl", it.imageUrl)
                        .put("imageAttribution", it.imageAttribution))
                }
            })
            .put("shopping", JSONArray().apply {
                bundle.shopping.forEach {
                    put(JSONObject().put("itemName", it.itemName).put("whyFamous", it.whyFamous)
                        .put("markets", it.markets).put("priceRange", it.priceRange))
                }
            })
            .put("updates", JSONArray().apply {
                bundle.updates.forEach {
                    put(JSONObject().put("title", it.title).put("summary", it.summary)
                        .put("date", it.date).put("source", it.source))
                }
            })
            .put("miniItinerary", JSONArray().apply {
                bundle.miniItinerary.forEach {
                    put(JSONObject().put("slot", it.slot).put("title", it.title)
                        .put("description", it.description).put("category", it.category))
                }
            })
            .put("travelTips", JSONArray().apply {
                bundle.travelTips.forEach {
                    put(JSONObject().put("category", it.category).put("tip", it.tip))
                }
            })
        prefs.edit().putString(key, o.toString()).apply()
    }

    private fun loadCachedBundle(key: String): DestinationPersonalizationBundle? {
        val raw = prefs.getString(key, null) ?: return null
        return runCatching {
            val o = JSONObject(raw)
            val parsed = parseBundleFromJson(
                destination = o.getString("destination"),
                json = o,
                weather = null,
                isAiLive = o.optBoolean("isAiLive", true)
            )
            parsed.copy(fetchedAtMillis = o.optLong("fetchedAtMillis", 0L))
        }.getOrNull()
    }
}
