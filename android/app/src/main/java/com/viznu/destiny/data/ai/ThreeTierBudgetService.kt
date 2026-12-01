package com.viznu.destiny.data.ai

import android.content.Context
import com.viznu.destiny.domain.model.BudgetTierEstimate
import com.viznu.destiny.domain.model.PrivateTransportType
import com.viznu.destiny.domain.model.PublicTransportType
import com.viznu.destiny.domain.model.ThreeTierBudgetResult
import com.viznu.destiny.domain.model.TravelMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

/**
 * Deterministic 3-Tier Budget Calculator + Gemini AI Explanation (Part 5)
 * All monetary totals are computed deterministically on-device; AI provides explanation & tips only.
 */
object ThreeTierBudgetService {

    suspend fun calculateThreeTierBudget(
        context: Context,
        origin: String,
        destination: String,
        distanceKm: Double,
        travelMode: TravelMode,
        transportName: String,
        durationDays: Int,
        travellers: Int,
        includeReturn: Boolean,
        customAccommodationPerNight: Double? = null,
        customFoodPerDay: Double? = null
    ): ThreeTierBudgetResult = withContext(Dispatchers.IO) {
        val safeDays = durationDays.coerceAtLeast(1)
        val safeTravellers = travellers.coerceAtLeast(1)
        val roundTripFactor = if (includeReturn) 2.0 else 1.0
        val effectiveDistance = distanceKm.coerceAtLeast(5.0) * roundTripFactor

        val baseTransportCost = computeTransportCost(
            travelMode = travelMode,
            transportName = transportName,
            effectiveDistanceKm = effectiveDistance,
            days = safeDays,
            travellers = safeTravellers
        )

        val nights = if (travelMode == TravelMode.ONE_DAY) 0 else (safeDays - 1).coerceAtLeast(1)
        val minAccom = (customAccommodationPerNight ?: 650.0) * nights * ((safeTravellers + 1) / 2)
        val recAccom = (customAccommodationPerNight ?: 1400.0) * nights * ((safeTravellers + 1) / 2)
        val premAccom = (customAccommodationPerNight ?: 3200.0) * nights * ((safeTravellers + 1) / 2)

        val minFood = (customFoodPerDay ?: 350.0) * safeDays * safeTravellers
        val recFood = (customFoodPerDay ?: 650.0) * safeDays * safeTravellers
        val premFood = (customFoodPerDay ?: 1300.0) * safeDays * safeTravellers

        val minAttr = 150.0 * safeDays * safeTravellers
        val recAttr = 300.0 * safeDays * safeTravellers
        val premAttr = 700.0 * safeDays * safeTravellers

        val minOther = 100.0 * safeDays * safeTravellers
        val recOther = 200.0 * safeDays * safeTravellers
        val premOther = 450.0 * safeDays * safeTravellers

        fun buildTier(
            name: String,
            transport: Double,
            food: Double,
            accom: Double,
            attr: Double,
            other: Double
        ): BudgetTierEstimate {
            val t = transport.roundToInt().toDouble()
            val f = food.roundToInt().toDouble()
            val a = accom.roundToInt().toDouble()
            val at = attr.roundToInt().toDouble()
            val o = other.roundToInt().toDouble()
            val total = t + f + a + at + o
            val perPerson = (total / safeTravellers).roundToInt().toDouble()
            return BudgetTierEstimate(
                tierName = name,
                totalCost = total,
                perPersonCost = perPerson,
                transportCost = t,
                foodCost = f,
                accommodationCost = a,
                attractionCost = at,
                otherCost = o
            )
        }

        val minTier = buildTier("Minimum", baseTransportCost * 0.85, minFood, minAccom, minAttr, minOther)
        val recTier = buildTier("Recommended", baseTransportCost, recFood, recAccom, recAttr, recOther)
        val premTier = buildTier("Premium", baseTransportCost * 1.35, premFood, premAccom, premAttr, premOther)

        val explanation = fetchGeminiExplanation(
            context = context,
            origin = origin,
            destination = destination,
            transportName = transportName,
            distanceKm = effectiveDistance,
            travellers = safeTravellers,
            recTier = recTier
        ) ?: defaultDeterministicExplanation(transportName, safeTravellers, recTier)

        ThreeTierBudgetResult(
            minimum = minTier,
            recommended = recTier,
            premium = premTier,
            distanceKm = effectiveDistance,
            aiExplanation = explanation,
            lastCheckedDate = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE),
            isEstimate = true
        )
    }

    private fun computeTransportCost(
        travelMode: TravelMode,
        transportName: String,
        effectiveDistanceKm: Double,
        days: Int,
        travellers: Int
    ): Double {
        if (travelMode == TravelMode.PUBLIC) {
            return when {
                transportName.equals(PublicTransportType.FLIGHT.displayName, ignoreCase = true) ->
                    (3200.0 + effectiveDistanceKm * 2.4) * travellers
                transportName.equals(PublicTransportType.TRAIN.displayName, ignoreCase = true) ->
                    (220.0 + effectiveDistanceKm * 1.1) * travellers
                else -> // Bus
                    (160.0 + effectiveDistanceKm * 1.3) * travellers
            }
        }

        // Private & One-Day transport (accurate Indian fuel + tolls + parking / rental / cab)
        return when {
            transportName.equals(PrivateTransportType.BIKE.displayName, ignoreCase = true) ->
                (effectiveDistanceKm * 2.2) + (days * 40.0)
            transportName.equals(PrivateTransportType.RENTAL_BIKE.displayName, ignoreCase = true) ->
                (days * 450.0) + (effectiveDistanceKm * 2.2) + (days * 40.0)
            transportName.equals(PrivateTransportType.RENTAL_CAR.displayName, ignoreCase = true) ->
                (days * 1400.0) + (effectiveDistanceKm * 6.5) + (effectiveDistanceKm * 0.8)
            transportName.equals(PrivateTransportType.PRIVATE_CAB.displayName, ignoreCase = true) ->
                (effectiveDistanceKm * 13.0).coerceAtLeast(days * 1200.0) + (days * 150.0)
            else -> // Own Car or Other Private Vehicle: fuel (~₹6.5/km) + tolls/parking
                (effectiveDistanceKm * 6.5) + (days * 80.0)
        }
    }

    private fun defaultDeterministicExplanation(
        transportName: String,
        travellers: Int,
        rec: BudgetTierEstimate
    ): String {
        val largest = listOf(
            "transport" to rec.transportCost,
            "accommodation" to rec.accommodationCost,
            "food" to rec.foodCost
        ).maxByOrNull { it.second }?.first ?: "transport"
        val groupTip = if (travellers > 1) {
            " Sharing transport & stay across $travellers travellers keeps per-person cost at ₹${rec.perPersonCost.toInt()}."
        } else {
            " Travelling solo gives full flexibility; booking stays early can save 15–20%."
        }
        return "For $transportName, $largest is your largest estimated expense (estimate only).$groupTip"
    }

    private fun fetchGeminiExplanation(
        context: Context,
        origin: String,
        destination: String,
        transportName: String,
        distanceKm: Double,
        travellers: Int,
        recTier: BudgetTierEstimate
    ): String? {
        val apiKey = FinzoChatService.getApiKey(context)
        if (apiKey.isBlank()) return null

        return runCatching {
            val prompt = """
                Briefly explain in 2-3 concise sentences why a recommended estimate of ₹${recTier.totalCost.toInt()} total (₹${recTier.perPersonCost.toInt()} per person) makes sense for $travellers traveller(s) from $origin to $destination (~${distanceKm.toInt()} km) by $transportName. Mention the top cost driver (Transport ₹${recTier.transportCost.toInt()}, Stay ₹${recTier.accommodationCost.toInt()}, Food ₹${recTier.foodCost.toInt()}) and 1 practical way to save money. Do not invent new totals.
            """.trimIndent()

            val body = JSONObject()
                .put(
                    "contents",
                    JSONArray().put(
                        JSONObject()
                            .put("role", "user")
                            .put("parts", JSONArray().put(JSONObject().put("text", prompt)))
                    )
                )
                .put("generationConfig", JSONObject().put("temperature", 0.4).put("maxOutputTokens", 160))

            val url = URL("https://generativelanguage.googleapis.com/v1beta/models/gemini-flash-lite-latest:generateContent?key=$apiKey")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                setRequestProperty("Content-Type", "application/json")
                connectTimeout = 5000
                readTimeout = 7000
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
                .trim()
        }.getOrNull()
    }
}
