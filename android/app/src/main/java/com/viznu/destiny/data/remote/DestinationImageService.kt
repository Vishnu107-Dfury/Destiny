package com.viznu.destiny.data.remote

import android.content.Context
import com.google.firebase.Firebase
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.firestore
import com.viznu.destiny.domain.model.DestinationPlaceItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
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
 * Fetches HD destination, nearby landmark, & food photographs and summaries
 * via Wikipedia PageImages (900px HD), Wikimedia Commons File Search, & Wikipedia GeoSearch,
 * persisting resolved image URLs in both local cache and Firestore (`destinationImages`).
 */
object DestinationImageService {

    private const val PREFS_IMAGE_CACHE = "destiny_image_cache_hd_in_v2"
    private val memoryCache = ConcurrentHashMap<String, String>()

    private fun isInsideIndia(lat: Double, lon: Double): Boolean =
        PlaceGeocodingService.isInsideIndiaBounds(lat, lon)

    private fun isIndiaRelevantWikiPage(
        title: String,
        extract: String,
        pLat: Double?,
        pLon: Double?,
        expectedHint: String
    ): Boolean {
        if (pLat != null && pLon != null) {
            return isInsideIndia(pLat, pLon)
        }
        val combined = "$title $extract".lowercase()
        if (PlaceGeocodingService.containsForeignPlaceKeyword(combined) &&
            !combined.contains("india")
        ) {
            return false
        }
        val cleanHint = expectedHint.trim().lowercase()
        return combined.contains("india") ||
            (cleanHint.length >= 3 && combined.contains(cleanHint))
    }

    private fun cacheDocId(key: String): String {
        val normalized = key.lowercase()
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
            .take(72)
            .ifBlank { "img_${key.hashCode()}" }
        return "in_v2_$normalized"
    }

    private fun persistImageUrl(context: Context, key: String, url: String) {
        memoryCache[key] = url
        context.getSharedPreferences(PREFS_IMAGE_CACHE, Context.MODE_PRIVATE)
            .edit()
            .putString(key, url)
            .apply()
        runCatching {
            Firebase.firestore.collection("destinationImages")
                .document(cacheDocId(key))
                .set(
                    mapOf(
                        "query" to key,
                        "imageUrl" to url,
                        "country" to "India",
                        "updatedAt" to System.currentTimeMillis()
                    ),
                    SetOptions.merge()
                )
        }
    }

    suspend fun fetchRealImageUrl(
        context: Context,
        query: String,
        cityHint: String? = null
    ): String? = withContext(Dispatchers.IO) {
        val clean = query.trim()
        if (clean.isEmpty()) return@withContext null
        val hint = cityHint?.trim().orEmpty()
        if (PlaceGeocodingService.containsForeignPlaceKeyword(clean) &&
            !clean.contains("india", ignoreCase = true) &&
            hint.isBlank()
        ) {
            return@withContext null
        }
        val cacheKey = if (hint.isNotBlank() && !clean.contains(hint, ignoreCase = true)) "$clean | $hint" else clean

        memoryCache[cacheKey]?.let { return@withContext it }
        memoryCache[clean]?.let { return@withContext it }

        val prefs = context.getSharedPreferences(PREFS_IMAGE_CACHE, Context.MODE_PRIVATE)
        prefs.getString(cacheKey, null)?.let { cached ->
            memoryCache[cacheKey] = cached
            return@withContext cached
        }

        // Check Firestore persisted image database (India-verified cache prefix, bounded timeout)
        val cloudUrl = withTimeoutOrNull(1200L) {
            runCatching {
                Firebase.firestore.collection("destinationImages")
                    .document(cacheDocId(cacheKey))
                    .get()
                    .await()
                    .getString("imageUrl")
                    ?.takeIf { it.isNotBlank() }
            }.getOrNull()
        }
        if (!cloudUrl.isNullOrBlank()) {
            memoryCache[cacheKey] = cloudUrl
            prefs.edit().putString(cacheKey, cloudUrl).apply()
            return@withContext cloudUrl
        }

        // 1. Batch-query Wikipedia HD PageImages + coordinates + extract, verifying strictly India-located subjects
        val baseWithCity = if (hint.isNotBlank() && !clean.contains(hint, ignoreCase = true)) "$clean $hint" else clean
        val indiaCityQuery = if (baseWithCity.contains("india", ignoreCase = true)) baseWithCity else "$baseWithCity India"
        val indiaQuery = if (clean.contains("india", ignoreCase = true)) clean else "$clean India"
        val candidates = listOf(indiaCityQuery, indiaQuery, baseWithCity).distinct()
        val batchHit = queryWikipediaBatchImages(candidates, hint.ifBlank { "India" })
        if (!batchHit.isNullOrBlank()) {
            persistImageUrl(context, cacheKey, batchHit)
            return@withContext batchHit
        }

        // 2. Fallback to Wikipedia India-scoped article search + coordinate/extract verification
        val searchResults = searchWikipediaTitles(indiaCityQuery, 5)
            .ifEmpty { searchWikipediaTitles(indiaQuery, 5) }
        if (searchResults.isNotEmpty()) {
            val searchBatchHit = queryWikipediaBatchImages(searchResults, hint.ifBlank { "India" })
            if (!searchBatchHit.isNullOrBlank()) {
                persistImageUrl(context, cacheKey, searchBatchHit)
                return@withContext searchBatchHit
            }
        }

        // 3. Fallback to Wikimedia Commons real photo search strictly qualified with India
        val commonsCandidates = listOf(indiaCityQuery, indiaQuery).distinct()
        for (cq in commonsCandidates) {
            val commonsUrl = queryWikimediaCommonsImage(cq)
            if (!commonsUrl.isNullOrBlank()) {
                persistImageUrl(context, cacheKey, commonsUrl)
                return@withContext commonsUrl
            }
        }
        null
    }

    /**
     * Fetches real famous places within [radiusMeters] of ([lat], [lon]) using Wikipedia GeoSearch.
     * Strictly locked to coordinates inside India.
     */
    suspend fun fetchNearbyFamousPlaces(
        context: Context,
        lat: Double,
        lon: Double,
        destinationLabel: String,
        city: String = "",
        radiusMeters: Int = 9500,
        limit: Int = 7
    ): List<DestinationPlaceItem> = withContext(Dispatchers.IO) {
        if (!isInsideIndia(lat, lon)) return@withContext emptyList()
        val clampedRadius = radiusMeters.coerceIn(500, 10000)
        val rawResults = runCatching {
            val endpoint = URL(
                "https://en.wikipedia.org/w/api.php?action=query&generator=geosearch&ggscoord=$lat|$lon&ggsradius=$clampedRadius&ggslimit=16&prop=pageimages|extracts|coordinates&pithumbsize=900&exintro=1&explaintext=1&exsentences=2&format=json"
            )
            val conn = (endpoint.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                setRequestProperty("User-Agent", "DestinyTravelApp/1.0 (Android)")
                connectTimeout = 5000
                readTimeout = 5000
            }
            if (conn.responseCode !in 200..299) return@runCatching emptyList()
            val raw = conn.inputStream.bufferedReader().use { it.readText() }
            val pages = JSONObject(raw).optJSONObject("query")?.optJSONObject("pages") ?: return@runCatching emptyList()
            val items = mutableListOf<Pair<Double, DestinationPlaceItem>>()
            val keys = pages.keys()
            while (keys.hasNext()) {
                val page = pages.getJSONObject(keys.next())
                val title = page.optString("title").trim()
                if (title.isBlank() ||
                    title.startsWith("List of", ignoreCase = true) ||
                    title.startsWith("20", ignoreCase = true) ||
                    title.startsWith("19", ignoreCase = true) ||
                    title.contains("constituency", ignoreCase = true) ||
                    title.contains("district", ignoreCase = true)
                ) continue

                val thumb = page.optJSONObject("thumbnail")?.optString("source")?.takeIf { it.isNotBlank() }
                val extract = page.optString("extract").trim()
                val coordsArr = page.optJSONArray("coordinates")
                val pLat = coordsArr?.optJSONObject(0)?.optDouble("lat") ?: lat
                val pLon = coordsArr?.optJSONObject(0)?.optDouble("lon") ?: lon
                if (!isInsideIndia(pLat, pLon)) continue
                val distKm = haversineKm(lat, lon, pLat, pLon)
                val distLabel = if (distKm < 1.0) "${(distKm * 1000).roundToInt()} m away" else String.format("%.1f km away", distKm)

                if (!thumb.isNullOrBlank()) {
                    persistImageUrl(context, if (city.isNotBlank()) "$title | $city" else title, thumb)
                }

                items.add(
                    distKm to DestinationPlaceItem(
                        id = "geo_${title.hashCode()}",
                        name = title,
                        shortDescription = extract.ifBlank { "Famous nearby spot $distLabel from $destinationLabel." },
                        location = city.ifBlank { destinationLabel },
                        category = "Nearby Famous Place",
                        distance = distLabel,
                        isVerified = true,
                        imageUrl = thumb,
                        imageAttribution = if (thumb != null) "Wikimedia / Wikipedia HD" else null
                    )
                )
            }
            items.sortedBy { it.first }.map { it.second }.take(limit)
        }.getOrDefault(emptyList())

        rawResults
    }

    private fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) + cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
        return 2 * r * atan2(sqrt(a), sqrt(1 - a))
    }

    /**
     * Searches Wikipedia for real attractions/landmarks specifically belonging to a destination.
     */
    suspend fun fetchUniquePlaceHighlights(
        context: Context,
        destination: String,
        limit: Int = 5
    ): List<DestinationPlaceItem> = withContext(Dispatchers.IO) {
        val clean = destination.trim()
        if (clean.isEmpty()) return@withContext emptyList()

        val titles = mutableListOf<String>()
        val queries = listOf("$clean India tourist attractions", "$clean India landmarks", "$clean India")
        for (q in queries) {
            if (titles.size >= limit) break
            val found = searchWikipediaTitles(q, limit)
            found.forEach { t ->
                if (titles.none { it.equals(t, ignoreCase = true) } && titles.size < limit) {
                    titles.add(t)
                }
            }
        }

        val usedUrls = mutableSetOf<String>()
        titles.mapNotNull { title ->
            val summary = queryWikipediaSummary(title, clean)
            if (summary == null) return@mapNotNull null
            val hdUrl = queryWikipediaHdImage(title, clean)
            val imgUrl = (hdUrl ?: summary.first)?.takeIf { usedUrls.add(it) }
            val extract = summary.second?.takeIf { it.isNotBlank() } ?: "Famous area & attraction in $clean, India"
            DestinationPlaceItem(
                id = "wiki_${usedUrls.size}_${title.hashCode()}",
                name = title,
                shortDescription = extract,
                location = "$clean, India",
                category = if (usedUrls.size <= 1) "Famous Area" else "Attraction",
                isVerified = true,
                imageUrl = imgUrl,
                imageAttribution = if (imgUrl != null) "Wikimedia / Wikipedia HD" else null
            )
        }
    }

    private fun searchWikipediaTitles(query: String, limit: Int): List<String> {
        return runCatching {
            val indiaScoped = if (query.contains("india", ignoreCase = true)) query else "$query India"
            val encoded = URLEncoder.encode(indiaScoped, "UTF-8")
            val endpoint = URL(
                "https://en.wikipedia.org/w/api.php?action=query&list=search&srsearch=$encoded&srlimit=$limit&format=json"
            )
            val conn = (endpoint.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                setRequestProperty("User-Agent", "DestinyTravelApp/1.0 (Android)")
                connectTimeout = 5000
                readTimeout = 5000
            }
            if (conn.responseCode !in 200..299) return@runCatching emptyList()
            val raw = conn.inputStream.bufferedReader().use { it.readText() }
            val arr = JSONObject(raw).getJSONObject("query").getJSONArray("search")
            (0 until arr.length()).mapNotNull { i ->
                val obj = arr.getJSONObject(i)
                val title = obj.getString("title")
                val snippet = obj.optString("snippet", "")
                if (PlaceGeocodingService.containsForeignPlaceKeyword("$title $snippet") &&
                    !"$title $snippet".contains("india", ignoreCase = true)
                ) {
                    null
                } else {
                    title
                }
            }
        }.getOrDefault(emptyList())
    }

    /**
     * Batch-queries Wikipedia PageImages + Coordinates + Extract API in ONE fast HTTP call,
     * rejecting any article whose coordinates or summary lie outside India.
     */
    private fun queryWikipediaBatchImages(titles: List<String>, expectedHint: String = "India"): String? {
        if (titles.isEmpty()) return null
        return runCatching {
            val joined = URLEncoder.encode(titles.joinToString("|"), "UTF-8")
            val endpoint = URL(
                "https://en.wikipedia.org/w/api.php?action=query&titles=$joined&prop=pageimages|coordinates|extracts&pithumbsize=900&exintro=1&explaintext=1&exsentences=2&redirects=1&format=json"
            )
            val conn = (endpoint.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                setRequestProperty("User-Agent", "DestinyTravelApp/1.0 (Android)")
                connectTimeout = 3500
                readTimeout = 3500
            }
            if (conn.responseCode !in 200..299) return@runCatching null
            val raw = conn.inputStream.bufferedReader().use { it.readText() }
            val pages = JSONObject(raw).getJSONObject("query").getJSONObject("pages")
            val keys = pages.keys()
            while (keys.hasNext()) {
                val page = pages.getJSONObject(keys.next())
                val src = page.optJSONObject("thumbnail")?.optString("source")?.takeIf { it.isNotBlank() } ?: continue
                val title = page.optString("title")
                val extract = page.optString("extract")
                val coordsArr = page.optJSONArray("coordinates")
                val pLat = coordsArr?.optJSONObject(0)?.optDouble("lat")?.takeIf { !it.isNaN() }
                val pLon = coordsArr?.optJSONObject(0)?.optDouble("lon")?.takeIf { !it.isNaN() }
                if (isIndiaRelevantWikiPage(title, extract, pLat, pLon, expectedHint)) {
                    return@runCatching src
                }
            }
            null
        }.getOrNull()
    }

    /**
     * Queries Wikipedia PageImages API for a 900px HD photograph strictly verified inside India.
     */
    private fun queryWikipediaHdImage(title: String, expectedHint: String = "India"): String? {
        return queryWikipediaBatchImages(listOf(title), expectedHint)
    }

    /**
     * Returns Pair(imageUrl, shortDescription) from Wikipedia REST summary API if located in India.
     */
    private fun queryWikipediaSummary(title: String, expectedHint: String = "India"): Pair<String?, String?>? {
        return runCatching {
            val encoded = URLEncoder.encode(title.replace(" ", "_"), "UTF-8").replace("+", "%20")
            val endpoint = URL("https://en.wikipedia.org/api/rest_v1/page/summary/$encoded")
            val conn = (endpoint.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                setRequestProperty("User-Agent", "DestinyTravelApp/1.0 (Android)")
                connectTimeout = 5000
                readTimeout = 5000
            }
            if (conn.responseCode !in 200..299) return@runCatching null
            val raw = conn.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(raw)
            val coords = json.optJSONObject("coordinates")
            val pLat = coords?.optDouble("lat")?.takeIf { !it.isNaN() }
            val pLon = coords?.optDouble("lon")?.takeIf { !it.isNaN() }
            val extract = json.optString("extract", "").take(160)
            if (!isIndiaRelevantWikiPage(title, extract, pLat, pLon, expectedHint)) {
                return@runCatching null
            }
            val img = json.optJSONObject("originalimage")?.optString("source")
                ?: json.optJSONObject("thumbnail")?.optString("source")
            img to extract
        }.getOrNull()
    }

    /**
     * Searches Wikimedia Commons (namespace 6: File:) strictly scoped to India for real photographs.
     */
    private fun queryWikimediaCommonsImage(query: String): String? {
        return runCatching {
            val indiaScoped = if (query.contains("india", ignoreCase = true)) query else "$query India"
            val encoded = URLEncoder.encode(indiaScoped, "UTF-8")
            val endpoint = URL(
                "https://commons.wikimedia.org/w/api.php?action=query&generator=search&gsrnamespace=6&gsrsearch=$encoded&gsrlimit=6&prop=imageinfo&iiprop=url|mime&iiurlwidth=900&format=json"
            )
            val conn = (endpoint.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                setRequestProperty("User-Agent", "DestinyTravelApp/1.0 (Android)")
                connectTimeout = 5000
                readTimeout = 5000
            }
            if (conn.responseCode !in 200..299) return@runCatching null
            val raw = conn.inputStream.bufferedReader().use { it.readText() }
            val pages = JSONObject(raw).optJSONObject("query")?.optJSONObject("pages") ?: return@runCatching null
            val keys = pages.keys()
            while (keys.hasNext()) {
                val page = pages.getJSONObject(keys.next())
                val title = page.optString("title").lowercase()
                if (title.contains("logo") || title.contains("icon") || title.contains("map") || title.endsWith(".svg")) {
                    continue
                }
                if (PlaceGeocodingService.containsForeignPlaceKeyword(title) && !title.contains("india")) {
                    continue
                }
                val info = page.optJSONArray("imageinfo")?.optJSONObject(0) ?: continue
                val mime = info.optString("mime").lowercase()
                if (mime == "image/jpeg" || mime == "image/png" || mime == "image/webp") {
                    val thumb = info.optString("thumburl").takeIf { it.isNotBlank() }
                        ?: info.optString("url").takeIf { it.isNotBlank() }
                    if (!thumb.isNullOrBlank()) return@runCatching thumb
                }
            }
            null
        }.getOrNull()
    }
}
