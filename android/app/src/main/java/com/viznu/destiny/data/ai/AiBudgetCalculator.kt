package com.viznu.destiny.data.ai

import android.content.Context
import com.viznu.destiny.domain.model.IndiaDestinationsCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

enum class TransportMode(val label: String, val ratePerKmInr: Double) {
    CAR("Car", 7.5),
    BIKE("Bike", 3.2),
    BUS("Bus", 2.2),
    TRAIN("Train", 1.8),
    FLIGHT("Flight", 6.8),
    OTHER("Other", 3.0)
}

enum class BudgetTier(val label: String, val multiplier: Double) {
    BUDGET("Budget-Friendly", 1.0),
    MODERATE("Moderate", 1.5),
    PREMIUM("Premium", 2.3),
    LUXURY("Luxury", 3.6)
}

data class BudgetBreakdown(
    val transportation: Int,
    val accommodation: Int,
    val food: Int,
    val localTransport: Int,
    val attractionFees: Int,
    val other: Int
)

data class EstimatedTripBudget(
    val minPerPerson: Int,
    val comfortablePerPerson: Int,
    val premiumPerPerson: Int,
    val totalGroupMin: Int,
    val breakdown: BudgetBreakdown,
    val assumptions: String,
    val isAiGenerated: Boolean
)

object AiBudgetCalculator {

    suspend fun estimate(
        context: Context,
        origin: String,
        destination: String,
        transport: TransportMode,
        durationDays: Int,
        travellers: Int
    ): EstimatedTripBudget = withContext(Dispatchers.IO) {
        val apiKey = FinzoChatService.getApiKey(context)
        if (apiKey.startsWith("sk-")) {
            val aiResult = tryOpenAiBudget(apiKey, origin, destination, transport, durationDays, travellers)
            if (aiResult != null) return@withContext aiResult
        }
        distanceBasedEstimate(origin, destination, transport, durationDays, travellers)
    }

    private fun tryOpenAiBudget(
        apiKey: String,
        origin: String,
        destination: String,
        transport: TransportMode,
        durationDays: Int,
        travellers: Int
    ): EstimatedTripBudget? {
        return runCatching {
            val prompt = """
                Estimate realistic Indian travel costs in INR for $travellers traveller(s), $durationDays day(s) from "$origin" to "$destination" via ${transport.label}.
                Return ONLY JSON:
                {
                  "minPerPerson": 4500,
                  "comfortablePerPerson": 7500,
                  "premiumPerPerson": 13500,
                  "breakdown": {"transportation":1200,"accommodation":1500,"food":900,"localTransport":400,"attractionFees":300,"other":200},
                  "assumptions": "short 1-sentence assumption note"
                }
            """.trimIndent()

            val body = JSONObject()
                .put("model", "gpt-4o-mini")
                .put("response_format", JSONObject().put("type", "json_object"))
                .put("messages", JSONArray().put(JSONObject().put("role", "user").put("content", prompt)))
                .put("temperature", 0.3)
                .put("max_tokens", 350)

            val conn = (URL("https://api.openai.com/v1/chat/completions").openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Authorization", "Bearer $apiKey")
                connectTimeout = 10000
                readTimeout = 15000
                doOutput = true
            }
            OutputStreamWriter(conn.outputStream).use { it.write(body.toString()) }
            if (conn.responseCode !in 200..299) return@runCatching null
            val raw = BufferedReader(InputStreamReader(conn.inputStream)).use { it.readText() }
            val content = JSONObject(raw).getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content")
            val json = JSONObject(content)
            val bd = json.getJSONObject("breakdown")
            val minPer = json.getInt("minPerPerson")
            EstimatedTripBudget(
                minPerPerson = minPer,
                comfortablePerPerson = json.getInt("comfortablePerPerson"),
                premiumPerPerson = json.getInt("premiumPerPerson"),
                totalGroupMin = minPer * travellers.coerceAtLeast(1),
                breakdown = BudgetBreakdown(
                    transportation = bd.optInt("transportation", 1000),
                    accommodation = bd.optInt("accommodation", 1500),
                    food = bd.optInt("food", 900),
                    localTransport = bd.optInt("localTransport", 400),
                    attractionFees = bd.optInt("attractionFees", 300),
                    other = bd.optInt("other", 200)
                ),
                assumptions = json.optString("assumptions", "AI estimate based on typical Indian fares and stays."),
                isAiGenerated = true
            )
        }.getOrNull()
    }

    private fun distanceBasedEstimate(
        origin: String,
        destination: String,
        transport: TransportMode,
        durationDays: Int,
        travellers: Int
    ): EstimatedTripBudget {
        val orig = IndiaDestinationsCatalog.findByNameOrAlias(origin)
        val dest = IndiaDestinationsCatalog.findByNameOrAlias(destination)
        val oneWayKm = if (orig != null && dest != null && orig.id != dest.id) {
            haversineKm(orig.latitude, orig.longitude, dest.latitude, dest.longitude).coerceIn(60.0, 2600.0)
        } else {
            320.0
        }

        val roundTripKm = oneWayKm * 2.0
        val transportCost = when (transport) {
            TransportMode.CAR -> ((roundTripKm * transport.ratePerKmInr) / travellers.coerceAtLeast(1)).toInt()
            TransportMode.FLIGHT -> (oneWayKm * 4.5 + 3200).toInt()
            else -> (roundTripKm * transport.ratePerKmInr).toInt()
        }.coerceAtLeast(450)

        val nights = (durationDays - 1).coerceAtLeast(1)
        val accommodation = nights * 950
        val food = durationDays * 550
        val localTransport = durationDays * 250
        val attractionFees = durationDays * 200
        val other = durationDays * 150

        val minPerPerson = transportCost + accommodation + food + localTransport + attractionFees + other
        val comfortable = (minPerPerson * 1.55).toInt()
        val premium = (minPerPerson * 2.45).toInt()

        return EstimatedTripBudget(
            minPerPerson = minPerPerson,
            comfortablePerPerson = comfortable,
            premiumPerPerson = premium,
            totalGroupMin = minPerPerson * travellers.coerceAtLeast(1),
            breakdown = BudgetBreakdown(
                transportation = transportCost,
                accommodation = accommodation,
                food = food,
                localTransport = localTransport,
                attractionFees = attractionFees,
                other = other
            ),
            assumptions = "Estimate based on ~${oneWayKm.toInt()} km (${transport.label}), $nights night(s) budget stay & local Indian meal averages. Not a guaranteed price.",
            isAiGenerated = false
        )
    }

    private fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) + cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
        return 2 * r * atan2(sqrt(a), sqrt(1 - a))
    }
}
