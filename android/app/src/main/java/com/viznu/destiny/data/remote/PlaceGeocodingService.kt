package com.viznu.destiny.data.remote

import com.viznu.destiny.domain.model.IndiaDestinationsCatalog
import com.viznu.destiny.domain.model.RouteCheckpoint
import com.viznu.destiny.domain.model.ValidatedPlace
import com.viznu.destiny.domain.validation.InputValidator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Real Geocoding, Autocomplete & Route Checkpoint Service (Part 2 & 6)
 * Uses OpenStreetMap Nominatim for geographical validation and OSRM for real road route waypoints.
 */
object PlaceGeocodingService {

    private const val USER_AGENT = "DestinyTravelApp/1.0 (Android)"
    private val placeCache = ConcurrentHashMap<String, ValidatedPlace>()

    private val NON_INDIA_PLACE_KEYWORDS = listOf(
        "united states", "usa", "u.s.", "united kingdom", "england", "london", "scotland", "ireland",
        "france", "paris", "germany", "berlin", "italy", "rome", "venice", "spain", "madrid", "barcelona",
        "switzerland", "zurich", "geneva", "austria", "vienna", "netherlands", "amsterdam", "belgium",
        "dubai", "abu dhabi", "uae", "united arab emirates", "saudi arabia", "qatar", "doha", "oman",
        "singapore", "thailand", "bangkok", "phuket", "pattaya", "bali", "indonesia", "malaysia", "kuala lumpur",
        "vietnam", "hanoi", "japan", "tokyo", "kyoto", "south korea", "seoul", "china", "beijing", "hong kong",
        "australia", "sydney", "melbourne", "new zealand", "canada", "toronto", "vancouver", "mexico",
        "brazil", "egypt", "cairo", "turkey", "istanbul", "russia", "moscow", "nepal", "kathmandu",
        "bhutan", "sri lanka", "colombo", "maldives", "pakistan", "karachi", "lahore", "bangladesh", "dhaka"
    )

    fun isInsideIndiaBounds(lat: Double, lon: Double): Boolean =
        lat in 6.4..37.6 && lon in 68.0..97.5

    fun containsForeignPlaceKeyword(text: String): Boolean {
        val lower = text.trim().lowercase()
        if (lower.isBlank()) return false
        return NON_INDIA_PLACE_KEYWORDS.any { kw ->
            Regex("\\b${Regex.escape(kw)}\\b").containsMatchIn(lower)
        }
    }

    fun isIndianPlace(place: ValidatedPlace): Boolean {
        if (!isInsideIndiaBounds(place.lat, place.lon)) return false
        if (place.country.isNotBlank() &&
            !place.country.contains("india", ignoreCase = true) &&
            !place.country.equals("IN", ignoreCase = true)
        ) {
            return false
        }
        return !containsForeignPlaceKeyword(place.country)
    }

    fun cachePlace(place: ValidatedPlace) {
        if (!isIndianPlace(place)) return
        placeCache[place.shortName.trim().lowercase()] = place
        placeCache[place.destinationLabel().trim().lowercase()] = place
        placeCache[place.displayName.trim().lowercase()] = place
    }

    fun getCachedPlace(query: String): ValidatedPlace? {
        return placeCache[query.trim().lowercase()]
    }

    /**
     * Resolves origin & destination names and fetches the OSRM driving route polyline coordinates + distance in km.
     */
    suspend fun fetchOsrmRouteWithDistance(
        originQuery: String,
        destQuery: String
    ): Pair<List<Pair<Double, Double>>, Double> = withContext(Dispatchers.IO) {
        suspend fun resolveEndpoint(raw: String): ValidatedPlace? {
            val clean = raw.trim()
            if (clean.isBlank()) return null
            getCachedPlace(clean)?.let { return it }
            validatePlace(clean)?.let { return it }
            val short = clean.substringBefore(",").trim()
            if (short != clean) validatePlace(short)?.let { return it }
            val cat = IndiaDestinationsCatalog.findByNameOrAlias(clean)
                ?: IndiaDestinationsCatalog.findByNameOrAlias(short)
            if (cat != null) {
                return ValidatedPlace(
                    displayName = "${cat.name}, ${cat.state}, India",
                    shortName = cat.name,
                    state = cat.state,
                    country = "India",
                    lat = cat.latitude,
                    lon = cat.longitude,
                    city = cat.name
                )
            }
            return null
        }

        val o = resolveEndpoint(originQuery) ?: return@withContext emptyList<Pair<Double, Double>>() to 0.0
        val d = resolveEndpoint(destQuery) ?: return@withContext emptyList<Pair<Double, Double>>() to 0.0
        val (pts, osrmDistKm) = fetchOsrmWaypoints(o, d)
        val finalPts = if (pts.size >= 2) pts else listOf(o.lat to o.lon, d.lat to d.lon)
        val finalKm = if (osrmDistKm > 0.1) osrmDistKm else calculateDistanceKm(o, d)
        finalPts to finalKm
    }

    suspend fun fetchOsrmRouteCoords(
        originQuery: String,
        destQuery: String
    ): List<Pair<Double, Double>> = fetchOsrmRouteWithDistance(originQuery, destQuery).first

    data class NearbyMapPoi(
        val name: String,
        val layer: String,
        val lat: Double,
        val lon: Double,
        val distanceLabel: String
    )

    /**
     * Queries OpenStreetMap Overpass API for real nearby stops & POIs around (lat, lon)
     * for Trains, Buses, Cabs, Food, Places, Shopping, and Emergency layers.
     */
    /**
     * Resolves a destination string into coordinates using cache, Nominatim, or local catalog.
     */
    suspend fun resolveDestinationCoords(destinationQuery: String): Pair<Double, Double>? = withContext(Dispatchers.IO) {
        val clean = destinationQuery.trim()
        if (clean.isBlank()) return@withContext null
        getCachedPlace(clean)?.let { return@withContext it.lat to it.lon }
        validatePlace(clean)?.let { return@withContext it.lat to it.lon }
        val short = clean.substringBefore(",").trim()
        if (short != clean) {
            getCachedPlace(short)?.let { return@withContext it.lat to it.lon }
            validatePlace(short)?.let { return@withContext it.lat to it.lon }
        }
        val cat = IndiaDestinationsCatalog.findByNameOrAlias(clean)
            ?: IndiaDestinationsCatalog.findByNameOrAlias(short)
        cat?.let { it.latitude to it.longitude }
    }

    suspend fun fetchNearbyOverpassPois(
        lat: Double,
        lon: Double,
        layers: Set<String>,
        radiusMeters: Int = 8000
    ): List<NearbyMapPoi> = withContext(Dispatchers.IO) {
        if (layers.isEmpty()) return@withContext emptyList()
        val clauses = buildList {
            if ("Trains" in layers) add("nwr[\"railway\"~\"station|halt|subway_entrance\"](around:$radiusMeters,$lat,$lon);")
            if ("Buses" in layers) add("nwr[\"highway\"=\"bus_stop\"](around:$radiusMeters,$lat,$lon);")
            if ("Cabs" in layers) add("nwr[\"amenity\"=\"taxi\"](around:$radiusMeters,$lat,$lon);")
            if ("Food" in layers) add("nwr[\"amenity\"~\"restaurant|cafe|fast_food|food_court|bakery\"](around:$radiusMeters,$lat,$lon);")
            if ("Places" in layers) {
                add("nwr[\"tourism\"~\"attraction|viewpoint|museum|monument|gallery|zoo|theme_park\"](around:$radiusMeters,$lat,$lon);")
                add("nwr[\"leisure\"~\"park|garden\"](around:$radiusMeters,$lat,$lon);")
                add("nwr[\"historic\"](around:$radiusMeters,$lat,$lon);")
            }
            if ("Shopping" in layers) add("nwr[\"shop\"~\"mall|department_store|supermarket|gift|clothes|marketplace\"](around:$radiusMeters,$lat,$lon);")
            if ("Emergency" in layers) add("nwr[\"amenity\"~\"hospital|clinic|police|pharmacy\"](around:$radiusMeters,$lat,$lon);")
        }
        if (clauses.isEmpty()) return@withContext emptyList()

        val query = "[out:json][timeout:10];(${clauses.joinToString("")});out center 40;"
        val encoded = URLEncoder.encode(query, "UTF-8")
        val mirrors = listOf(
            "https://overpass-api.de/api/interpreter?data=$encoded",
            "https://overpass.kumi.systems/api/interpreter?data=$encoded",
            "https://maps.mail.ru/osm/tools/overpass/api/interpreter?data=$encoded"
        )

        for (endpoint in mirrors) {
            val found = runCatching {
                val url = URL(endpoint)
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    setRequestProperty("User-Agent", USER_AGENT)
                    connectTimeout = 5500
                    readTimeout = 7500
                }
                if (conn.responseCode !in 200..299) return@runCatching emptyList()
                val raw = conn.inputStream.bufferedReader().use { it.readText() }
                val elements = JSONObject(raw).optJSONArray("elements") ?: return@runCatching emptyList()
                (0 until elements.length()).mapNotNull { i ->
                    val el = elements.getJSONObject(i)
                    val tags = el.optJSONObject("tags") ?: return@mapNotNull null
                    val name = tags.optString("name").trim()
                    if (name.isBlank()) return@mapNotNull null
                    val centerObj = el.optJSONObject("center")
                    val pLat = el.optDouble("lat").takeIf { !it.isNaN() } ?: centerObj?.optDouble("lat")?.takeIf { !it.isNaN() } ?: return@mapNotNull null
                    val pLon = el.optDouble("lon").takeIf { !it.isNaN() } ?: centerObj?.optDouble("lon")?.takeIf { !it.isNaN() } ?: return@mapNotNull null
                    val layer = when {
                        tags.has("railway") -> "Trains"
                        tags.optString("highway") == "bus_stop" -> "Buses"
                        tags.optString("amenity") == "taxi" -> "Cabs"
                        tags.optString("amenity") in listOf("restaurant", "cafe", "fast_food", "food_court", "bakery") -> "Food"
                        tags.has("tourism") || tags.has("historic") || tags.optString("leisure") in listOf("park", "garden") -> "Places"
                        tags.has("shop") -> "Shopping"
                        else -> "Emergency"
                    }
                    val distKm = calculateDistanceKm(
                        ValidatedPlace("", "", "", "India", lat, lon),
                        ValidatedPlace("", "", "", "India", pLat, pLon)
                    ) / 1.25
                    val distText = if (distKm < 1.0) "${(distKm * 1000).roundToInt()} m" else String.format("%.1f km", distKm)
                    NearbyMapPoi(name = name, layer = layer, lat = pLat, lon = pLon, distanceLabel = distText)
                }.distinctBy { "${it.layer}:${it.name.lowercase()}" }.take(24)
            }.getOrDefault(emptyList())

            if (found.isNotEmpty()) return@withContext found
        }
        emptyList()
    }

    /**
     * Nominatim bounded/city category search fallback so Food, Places, Shopping & Emergency
     * consistently surface real nearby venues even if Overpass is empty or throttled.
     */
    suspend fun searchNominatimPois(
        layer: String,
        lat: Double,
        lon: Double,
        destinationLabel: String,
        limit: Int = 8
    ): List<NearbyMapPoi> = withContext(Dispatchers.IO) {
        val keywords = when (layer) {
            "Food" -> listOf("restaurant", "cafe", "bakery")
            "Shopping" -> listOf("shopping mall", "market", "supermarket")
            "Places" -> listOf("tourist attraction", "park", "temple")
            "Emergency" -> listOf("hospital", "police")
            else -> listOf(layer)
        }
        val cityHint = destinationLabel.substringAfter(",", destinationLabel).trim()
            .ifBlank { destinationLabel.substringBefore(",").trim() }
        val delta = 0.14
        val left = lon - delta
        val right = lon + delta
        val top = lat + delta
        val bottom = lat - delta

        val collected = mutableListOf<NearbyMapPoi>()
        for (kw in keywords) {
            if (collected.size >= limit) break
            val qBounded = URLEncoder.encode(kw, "UTF-8")
            val boundedUrl = "https://nominatim.openstreetmap.org/search?format=json&addressdetails=1&countrycodes=in&limit=10&bounded=1&viewbox=$left,$top,$right,$bottom&q=$qBounded"
            val cityUrl = if (cityHint.isNotBlank()) {
                val qCity = URLEncoder.encode("$kw in $cityHint", "UTF-8")
                "https://nominatim.openstreetmap.org/search?format=json&addressdetails=1&countrycodes=in&limit=10&q=$qCity"
            } else {
                null
            }
            for (urlStr in listOfNotNull(boundedUrl, cityUrl)) {
                if (collected.size >= limit) break
                runCatching {
                    val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                        requestMethod = "GET"
                        setRequestProperty("User-Agent", USER_AGENT)
                        connectTimeout = 5000
                        readTimeout = 5500
                    }
                    if (conn.responseCode !in 200..299) return@runCatching
                    val raw = conn.inputStream.bufferedReader().use { it.readText() }
                    val arr = JSONArray(raw)
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        val pLat = obj.optString("lat").toDoubleOrNull() ?: continue
                        val pLon = obj.optString("lon").toDoubleOrNull() ?: continue
                        val displayName = obj.optString("display_name")
                        val venueName = obj.optString("name").trim()
                            .ifBlank { displayName.substringBefore(",").trim() }
                        if (venueName.isBlank()) continue
                        val distKm = calculateDistanceKm(
                            ValidatedPlace("", "", "", "India", lat, lon),
                            ValidatedPlace("", "", "", "India", pLat, pLon)
                        ) / 1.25
                        val distText = if (distKm < 1.0) "${(distKm * 1000).roundToInt()} m" else String.format("%.1f km", distKm)
                        collected.add(
                            NearbyMapPoi(
                                name = venueName,
                                layer = layer,
                                lat = pLat,
                                lon = pLon,
                                distanceLabel = distText
                            )
                        )
                    }
                }
            }
        }
        collected.distinctBy { it.name.lowercase() }.take(limit)
    }

    suspend fun searchPlaces(query: String): List<ValidatedPlace> = withContext(Dispatchers.IO) {
        val clean = query.trim()
        if (!InputValidator.isPlausibleDestinationQuery(clean)) return@withContext emptyList()
        if (containsForeignPlaceKeyword(clean) && IndiaDestinationsCatalog.findByNameOrAlias(clean) == null) {
            return@withContext emptyList()
        }

        val remote = queryNominatim(clean, limit = 6).filter { isIndianPlace(it) }
        if (remote.isNotEmpty()) return@withContext remote

        // Offline fallback ONLY for known real destinations inside IndiaDestinationsCatalog
        IndiaDestinationsCatalog.allDestinations
            .filter {
                it.country.equals("India", ignoreCase = true) &&
                    (it.name.contains(clean, ignoreCase = true) ||
                        it.state.contains(clean, ignoreCase = true))
            }
            .take(5)
            .map {
                ValidatedPlace(
                    displayName = "${it.name}, ${it.state}, India",
                    shortName = it.name,
                    state = it.state,
                    country = "India",
                    lat = it.latitude,
                    lon = it.longitude
                )
            }
    }

    /**
     * Strictly validates an India-only place. Foreign locations or unrecognized words return null.
     */
    suspend fun validatePlace(query: String): ValidatedPlace? = withContext(Dispatchers.IO) {
        val clean = query.trim()
        if (!InputValidator.isPlausibleDestinationQuery(clean)) return@withContext null
        if (containsForeignPlaceKeyword(clean) && IndiaDestinationsCatalog.findByNameOrAlias(clean) == null) {
            return@withContext null
        }

        val results = queryNominatim(clean, limit = 5)
            .filter { isIndianPlace(it) }
        val best = results.firstOrNull { place ->
            val shortLower = place.shortName.lowercase()
            val dispLower = place.displayName.lowercase()
            val qLower = clean.lowercase()
            shortLower.contains(qLower) || qLower.contains(shortLower) || dispLower.contains(qLower)
        } ?: results.firstOrNull()

        if (best != null) {
            cachePlace(best)
            return@withContext best
        }

        // Offline exact/catalog match only (never accepts random words)
        val catalogHit = IndiaDestinationsCatalog.allDestinations.firstOrNull {
            it.name.equals(clean, ignoreCase = true) ||
                clean.equals("${it.name}, ${it.state}", ignoreCase = true)
        } ?: return@withContext null

        val hit = ValidatedPlace(
            displayName = "${catalogHit.name}, ${catalogHit.state}, India",
            shortName = catalogHit.name,
            state = catalogHit.state,
            country = "India",
            lat = catalogHit.latitude,
            lon = catalogHit.longitude,
            city = catalogHit.name
        )
        cachePlace(hit)
        hit
    }

    fun calculateDistanceKm(a: ValidatedPlace, b: ValidatedPlace): Double {
        val r = 6371.0
        val dLat = Math.toRadians(b.lat - a.lat)
        val dLon = Math.toRadians(b.lon - a.lon)
        val sinLat = sin(dLat / 2).pow(2)
        val sinLon = sin(dLon / 2).pow(2)
        val c = 2 * atan2(
            sqrt(sinLat + cos(Math.toRadians(a.lat)) * cos(Math.toRadians(b.lat)) * sinLon),
            sqrt(1 - (sinLat + cos(Math.toRadians(a.lat)) * cos(Math.toRadians(b.lat)) * sinLon))
        )
        return (r * c * 1.25).coerceAtLeast(5.0) // 1.25x road curvature factor
    }

    /**
     * Fetches real intermediate checkpoints along the OSRM driving route between origin & destination.
     */
    suspend fun fetchRouteCheckpoints(
        origin: ValidatedPlace,
        destination: ValidatedPlace,
        tripId: String
    ): List<RouteCheckpoint> = withContext(Dispatchers.IO) {
        val checkpoints = mutableListOf<RouteCheckpoint>()
        checkpoints.add(
            RouteCheckpoint(
                id = "cp_start_${System.currentTimeMillis()}",
                tripId = tripId,
                name = origin.shortName,
                lat = origin.lat,
                lon = origin.lon,
                order = 0,
                notes = "Starting point",
                isCompleted = false,
                distanceFromStartKm = 0.0,
                etaMinutes = 0
            )
        )

        val osrmCoords = fetchOsrmWaypoints(origin, destination)
        val totalKm = osrmCoords.second.takeIf { it > 0 } ?: calculateDistanceKm(origin, destination)
        val points = osrmCoords.first

        if (points.size >= 4) {
            val sampleIndices = listOf(points.size / 3, (points.size * 2) / 3).distinct()
            sampleIndices.forEachIndexed { idx, ptIndex ->
                val (lat, lon) = points[ptIndex]
                val placeName = reverseGeocodeName(lat, lon) ?: "Highway Stop ${idx + 1}"
                val frac = (ptIndex.toDouble() / points.size.toDouble())
                val km = (totalKm * frac).roundToInt().toDouble()
                val eta = ((km / 50.0) * 60.0).roundToInt()
                if (!placeName.equals(origin.shortName, ignoreCase = true) &&
                    !placeName.equals(destination.shortName, ignoreCase = true)
                ) {
                    checkpoints.add(
                        RouteCheckpoint(
                            id = "cp_mid_${idx}_${System.currentTimeMillis()}",
                            tripId = tripId,
                            name = placeName,
                            lat = lat,
                            lon = lon,
                            order = checkpoints.size,
                            notes = "Suggested route stop",
                            isCompleted = false,
                            distanceFromStartKm = km,
                            etaMinutes = eta
                        )
                    )
                }
            }
        }

        checkpoints.add(
            RouteCheckpoint(
                id = "cp_end_${System.currentTimeMillis()}",
                tripId = tripId,
                name = destination.shortName,
                lat = destination.lat,
                lon = destination.lon,
                order = checkpoints.size,
                notes = "Final destination",
                isCompleted = false,
                distanceFromStartKm = totalKm.roundToInt().toDouble(),
                etaMinutes = ((totalKm / 50.0) * 60.0).roundToInt()
            )
        )
        checkpoints
    }

    private fun queryNominatim(query: String, limit: Int): List<ValidatedPlace> {
        return runCatching {
            val encoded = URLEncoder.encode(query, "UTF-8")
            val url = URL("https://nominatim.openstreetmap.org/search?format=json&addressdetails=1&countrycodes=in&limit=$limit&q=$encoded")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                setRequestProperty("User-Agent", USER_AGENT)
                connectTimeout = 6000
                readTimeout = 6000
            }
            if (conn.responseCode !in 200..299) return@runCatching emptyList()
            val raw = conn.inputStream.bufferedReader().use { it.readText() }
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val obj = arr.getJSONObject(i)
                val displayName = obj.optString("display_name")
                val lat = obj.optString("lat").toDoubleOrNull() ?: return@mapNotNull null
                val lon = obj.optString("lon").toDoubleOrNull() ?: return@mapNotNull null
                val addr = obj.optJSONObject("address")
                val shortName = obj.optString("name").ifBlank {
                    addr?.optString("city")?.takeIf { it.isNotBlank() }
                        ?: addr?.optString("town")?.takeIf { it.isNotBlank() }
                        ?: addr?.optString("village")?.takeIf { it.isNotBlank() }
                        ?: displayName.substringBefore(",").trim()
                }
                val city = addr?.optString("city")?.takeIf { it.isNotBlank() }
                    ?: addr?.optString("town")?.takeIf { it.isNotBlank() }
                    ?: addr?.optString("state_district")?.takeIf { it.isNotBlank() }
                    ?: addr?.optString("county")?.takeIf { it.isNotBlank() }
                    .orEmpty()
                val state = addr?.optString("state").orEmpty()
                val country = addr?.optString("country").orEmpty()
                ValidatedPlace(
                    displayName = displayName,
                    shortName = shortName,
                    state = state,
                    country = country,
                    lat = lat,
                    lon = lon,
                    city = city
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun fetchOsrmWaypoints(
        origin: ValidatedPlace,
        destination: ValidatedPlace
    ): Pair<List<Pair<Double, Double>>, Double> {
        return runCatching {
            val url = URL(
                "https://router.project-osrm.org/route/v1/driving/${origin.lon},${origin.lat};${destination.lon},${destination.lat}?overview=simplified&geometries=geojson"
            )
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                setRequestProperty("User-Agent", USER_AGENT)
                connectTimeout = 6000
                readTimeout = 6000
            }
            if (conn.responseCode !in 200..299) return@runCatching emptyList<Pair<Double, Double>>() to 0.0
            val json = JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
            val routes = json.optJSONArray("routes") ?: return@runCatching emptyList<Pair<Double, Double>>() to 0.0
            if (routes.length() == 0) return@runCatching emptyList<Pair<Double, Double>>() to 0.0
            val route0 = routes.getJSONObject(0)
            val distanceKm = route0.optDouble("distance", 0.0) / 1000.0
            val coords = route0.getJSONObject("geometry").getJSONArray("coordinates")
            val pts = (0 until coords.length()).map { i ->
                val pair = coords.getJSONArray(i)
                pair.getDouble(1) to pair.getDouble(0) // lat, lon
            }
            pts to distanceKm
        }.getOrDefault(emptyList<Pair<Double, Double>>() to 0.0)
    }

    private fun reverseGeocodeName(lat: Double, lon: Double): String? {
        return runCatching {
            val url = URL("https://nominatim.openstreetmap.org/reverse?format=json&lat=$lat&lon=$lon&zoom=10")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                setRequestProperty("User-Agent", USER_AGENT)
                connectTimeout = 5000
                readTimeout = 5000
            }
            if (conn.responseCode !in 200..299) return@runCatching null
            val obj = JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
            val addr = obj.optJSONObject("address")
            addr?.optString("city")?.takeIf { it.isNotBlank() }
                ?: addr?.optString("town")?.takeIf { it.isNotBlank() }
                ?: addr?.optString("county")?.takeIf { it.isNotBlank() }
                ?: obj.optString("name").takeIf { it.isNotBlank() }
        }.getOrNull()
    }
}
