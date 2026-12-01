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

    fun cachePlace(place: ValidatedPlace) {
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
    suspend fun fetchNearbyOverpassPois(
        lat: Double,
        lon: Double,
        layers: Set<String>,
        radiusMeters: Int = 3500
    ): List<NearbyMapPoi> = withContext(Dispatchers.IO) {
        if (layers.isEmpty()) return@withContext emptyList()
        val clauses = buildList {
            if ("Trains" in layers) add("node[\"railway\"~\"station|halt|subway_entrance\"](around:$radiusMeters,$lat,$lon);")
            if ("Buses" in layers) add("node[\"highway\"=\"bus_stop\"](around:$radiusMeters,$lat,$lon);")
            if ("Cabs" in layers) add("node[\"amenity\"=\"taxi\"](around:$radiusMeters,$lat,$lon);")
            if ("Food" in layers) add("node[\"amenity\"~\"restaurant|cafe|fast_food\"](around:$radiusMeters,$lat,$lon);")
            if ("Places" in layers) add("node[\"tourism\"~\"attraction|viewpoint|museum|monument\"](around:$radiusMeters,$lat,$lon);")
            if ("Shopping" in layers) add("node[\"shop\"~\"mall|department_store|supermarket|gift\"](around:$radiusMeters,$lat,$lon);")
            if ("Emergency" in layers) add("node[\"amenity\"~\"hospital|clinic|police\"](around:$radiusMeters,$lat,$lon);")
        }
        if (clauses.isEmpty()) return@withContext emptyList()

        val query = "[out:json][timeout:8];(${clauses.joinToString("")});out body 35;"
        runCatching {
            val encoded = URLEncoder.encode(query, "UTF-8")
            val url = URL("https://overpass-api.de/api/interpreter?data=$encoded")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                setRequestProperty("User-Agent", USER_AGENT)
                connectTimeout = 5000
                readTimeout = 6000
            }
            if (conn.responseCode !in 200..299) return@runCatching emptyList()
            val raw = conn.inputStream.bufferedReader().use { it.readText() }
            val elements = JSONObject(raw).optJSONArray("elements") ?: return@runCatching emptyList()
            (0 until elements.length()).mapNotNull { i ->
                val el = elements.getJSONObject(i)
                val tags = el.optJSONObject("tags") ?: return@mapNotNull null
                val name = tags.optString("name").trim()
                if (name.isBlank()) return@mapNotNull null
                val pLat = el.optDouble("lat")
                val pLon = el.optDouble("lon")
                val layer = when {
                    tags.has("railway") -> "Trains"
                    tags.optString("highway") == "bus_stop" -> "Buses"
                    tags.optString("amenity") == "taxi" -> "Cabs"
                    tags.optString("amenity") in listOf("restaurant", "cafe", "fast_food") -> "Food"
                    tags.has("tourism") -> "Places"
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
    }

    suspend fun searchPlaces(query: String): List<ValidatedPlace> = withContext(Dispatchers.IO) {
        val clean = query.trim()
        if (!InputValidator.isPlausibleDestinationQuery(clean)) return@withContext emptyList()

        val remote = queryNominatim(clean, limit = 6)
        if (remote.isNotEmpty()) return@withContext remote

        // Offline fallback ONLY for known real destinations in IndiaDestinationsCatalog
        IndiaDestinationsCatalog.allDestinations
            .filter {
                it.name.contains(clean, ignoreCase = true) ||
                    it.state.contains(clean, ignoreCase = true)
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
     * Strictly validates a place. Random alphabets or unrecognized words return null.
     */
    suspend fun validatePlace(query: String): ValidatedPlace? = withContext(Dispatchers.IO) {
        val clean = query.trim()
        if (!InputValidator.isPlausibleDestinationQuery(clean)) return@withContext null

        val results = queryNominatim(clean, limit = 3)
            .filter { it.country.isBlank() || it.country.contains("india", ignoreCase = true) }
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
