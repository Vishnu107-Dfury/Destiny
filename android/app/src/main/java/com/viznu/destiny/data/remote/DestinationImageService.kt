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

    private val memoryCache = ConcurrentHashMap<String, String>()

    private fun cacheDocId(key: String): String {
        return key.lowercase()
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
            .take(80)
            .ifBlank { "img_${key.hashCode()}" }
    }

    private fun persistImageUrl(context: Context, key: String, url: String) {
        memoryCache[key] = url
        context.getSharedPreferences("destiny_image_cache_hd", Context.MODE_PRIVATE)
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
        val cacheKey = if (hint.isNotBlank() && !clean.contains(hint, ignoreCase = true)) "$clean | $hint" else clean

        memoryCache[cacheKey]?.let { return@withContext it }
        memoryCache[clean]?.let { return@withContext it }

        val prefs = context.getSharedPreferences("destiny_image_cache_hd", Context.MODE_PRIVATE)
        prefs.getString(cacheKey, null)?.let { cached ->
            memoryCache[cacheKey] = cached
            return@withContext cached
        }

        // Check Firestore persisted image database (bounded timeout)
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

        // 1. Batch-query Wikipedia HD PageImages API for all candidates in ONE fast HTTP call
        val baseWithCity = if (hint.isNotBlank() && !clean.contains(hint, ignoreCase = true)) "$clean $hint" else clean
        val indiaCityQuery = if (baseWithCity.contains("india", ignoreCase = true)) baseWithCity else "$baseWithCity India"
        val indiaQuery = if (clean.contains("india", ignoreCase = true)) clean else "$clean India"
        val candidates = listOf(indiaCityQuery, baseWithCity, indiaQuery, clean).distinct()
        val batchHit = queryWikipediaBatchImages(candidates)
        if (!batchHit.isNullOrBlank()) {
            persistImageUrl(context, cacheKey, batchHit)
            return@withContext batchHit
        }

        // 2. Fallback to Wikipedia article search + batch PageImages
        val searchResults = searchWikipediaTitles(indiaCityQuery, 4)
            .ifEmpty { searchWikipediaTitles(indiaQuery, 4) }
        if (searchResults.isNotEmpty()) {
            val searchBatchHit = queryWikipediaBatchImages(searchResults)
            if (!searchBatchHit.isNullOrBlank()) {
                persistImageUrl(context, cacheKey, searchBatchHit)
                return@withContext searchBatchHit
            }
        }

        // 3. Fallback to Wikimedia Commons real photo search (great for malls, streets, food, local spots)
        val commonsCandidates = listOf(baseWithCity, indiaCityQuery, indiaQuery).distinct()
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
     * Guarantees every suggestion is geographically near the pinned destination (within kilometers).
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
        titles.mapIndexed { idx, title ->
            val hdUrl = queryWikipediaHdImage(title)
            val summary = queryWikipediaSummary(title)
            val imgUrl = (hdUrl ?: summary?.first)?.takeIf { usedUrls.add(it) }
            val extract = summary?.second?.takeIf { it.isNotBlank() } ?: "Famous area & attraction in $clean"
            DestinationPlaceItem(
                id = "wiki_${idx}_${title.hashCode()}",
                name = title,
                shortDescription = extract,
                location = clean,
                category = if (idx == 0) "Famous Area" else "Attraction",
                isVerified = true,
                imageUrl = imgUrl,
                imageAttribution = if (imgUrl != null) "Wikimedia / Wikipedia HD" else null
            )
        }
    }

    private fun searchWikipediaTitles(query: String, limit: Int): List<String> {
        return runCatching {
            val encoded = URLEncoder.encode(query, "UTF-8")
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
            (0 until arr.length()).map { i -> arr.getJSONObject(i).getString("title") }
        }.getOrDefault(emptyList())
    }

    /**
     * Batch-queries Wikipedia PageImages API for multiple candidate titles in ONE fast HTTP call.
     */
    private fun queryWikipediaBatchImages(titles: List<String>): String? {
        if (titles.isEmpty()) return null
        return runCatching {
            val joined = URLEncoder.encode(titles.joinToString("|"), "UTF-8")
            val endpoint = URL(
                "https://en.wikipedia.org/w/api.php?action=query&titles=$joined&prop=pageimages&pithumbsize=900&redirects=1&format=json"
            )
            val conn = (endpoint.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                setRequestProperty("User-Agent", "DestinyTravelApp/1.0 (Android)")
                connectTimeout = 3000
                readTimeout = 3000
            }
            if (conn.responseCode !in 200..299) return@runCatching null
            val raw = conn.inputStream.bufferedReader().use { it.readText() }
            val pages = JSONObject(raw).getJSONObject("query").getJSONObject("pages")
            val keys = pages.keys()
            while (keys.hasNext()) {
                val page = pages.getJSONObject(keys.next())
                val src = page.optJSONObject("thumbnail")?.optString("source")
                if (!src.isNullOrBlank()) return@runCatching src
            }
            null
        }.getOrNull()
    }

    /**
     * Queries Wikipedia PageImages API for a 900px HD photograph.
     */
    private fun queryWikipediaHdImage(title: String): String? {
        return runCatching {
            val encoded = URLEncoder.encode(title, "UTF-8")
            val endpoint = URL(
                "https://en.wikipedia.org/w/api.php?action=query&titles=$encoded&prop=pageimages&pithumbsize=900&redirects=1&format=json"
            )
            val conn = (endpoint.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                setRequestProperty("User-Agent", "DestinyTravelApp/1.0 (Android)")
                connectTimeout = 3000
                readTimeout = 3000
            }
            if (conn.responseCode !in 200..299) return@runCatching null
            val raw = conn.inputStream.bufferedReader().use { it.readText() }
            val pages = JSONObject(raw).getJSONObject("query").getJSONObject("pages")
            val keys = pages.keys()
            while (keys.hasNext()) {
                val page = pages.getJSONObject(keys.next())
                val src = page.optJSONObject("thumbnail")?.optString("source")
                if (!src.isNullOrBlank()) return@runCatching src
            }
            null
        }.getOrNull()
    }

    /**
     * Returns Pair(imageUrl, shortDescription) from Wikipedia REST summary API.
     */
    private fun queryWikipediaSummary(title: String): Pair<String?, String?>? {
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
            val img = json.optJSONObject("originalimage")?.optString("source")
                ?: json.optJSONObject("thumbnail")?.optString("source")
            val extract = json.optString("extract", "").take(160)
            img to extract
        }.getOrNull()
    }

    /**
     * Searches Wikimedia Commons (namespace 6: File:) for real photographs (JPEG/PNG/WebP).
     */
    private fun queryWikimediaCommonsImage(query: String): String? {
        return runCatching {
            val encoded = URLEncoder.encode(query, "UTF-8")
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
