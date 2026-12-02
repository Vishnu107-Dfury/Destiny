package com.viznu.destiny.data.ai

import android.content.Context
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.firestore
import com.viznu.destiny.BuildConfig
import com.viznu.destiny.domain.model.Expense
import com.viznu.destiny.domain.model.Trip
import com.viznu.destiny.domain.model.Wallet
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

enum class FinzoChatMode(val label: String) {
    CHAT("Ask & Chat"),
    UPDATE("Update Details")
}

data class FinzoChatMessage(
    val isUser: Boolean,
    val text: String
)

sealed class FinzoUpdateAction {
    data class UpdateTrip(
        val name: String? = null,
        val destination: String? = null,
        val budget: Double? = null
    ) : FinzoUpdateAction()

    data class AddExpense(
        val title: String,
        val amount: Double
    ) : FinzoUpdateAction()
}

data class FinzoReply(
    val message: String,
    val action: FinzoUpdateAction? = null,
    val suggestedDestination: String? = null
)

object FinzoChatService {

    private const val PREFS_NAME = "finzo_prefs"
    private const val KEY_GEMINI = "gemini_api_key"
    private val GEMINI_MODELS = listOf(
        "gemini-flash-lite-latest",
        "gemini-2.5-flash",
        "gemini-3.8-flash"
    )

    fun getApiKey(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val saved = prefs.getString(KEY_GEMINI, "")?.trim().orEmpty()
        return saved.ifEmpty { BuildConfig.GEMINI_API_KEY.trim() }
    }

    fun saveApiKey(context: Context, key: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_GEMINI, key.trim())
            .apply()
    }

    private fun historyKey(): String {
        val uid = runCatching { Firebase.auth.currentUser?.uid }.getOrNull() ?: "guest"
        return "finzo_history_$uid"
    }

    fun loadHistory(context: Context): List<FinzoChatMessage> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(historyKey(), null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val obj = arr.getJSONObject(i)
                FinzoChatMessage(
                    isUser = obj.optBoolean("isUser", false),
                    text = obj.optString("text", "")
                )
            }.filter { it.text.isNotBlank() }
        }.getOrDefault(emptyList())
    }

    fun saveHistory(context: Context, messages: List<FinzoChatMessage>) {
        val trimmed = messages.takeLast(40)
        val arr = JSONArray().apply {
            trimmed.forEach { msg ->
                put(JSONObject().put("isUser", msg.isUser).put("text", msg.text))
            }
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(historyKey(), arr.toString())
            .apply()

        val uid = runCatching { Firebase.auth.currentUser?.uid }.getOrNull() ?: return
        runCatching {
            val serialized = trimmed.map { mapOf("isUser" to it.isUser, "text" to it.text) }
            Firebase.firestore.collection("users").document(uid)
                .collection("finzoHistory").document("latest")
                .set(mapOf("messages" to serialized, "updatedAt" to System.currentTimeMillis()), SetOptions.merge())
        }
    }

    fun clearHistory(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .remove(historyKey())
            .apply()
    }

    suspend fun sendMessage(
        context: Context,
        mode: FinzoChatMode,
        history: List<FinzoChatMessage>,
        userInput: String,
        activeTrip: Trip?,
        wallet: Wallet?,
        activeDestination: String? = null,
        interests: List<String> = emptyList(),
        expenses: List<Expense> = emptyList()
    ): FinzoReply = withContext(Dispatchers.IO) {
        val detectedDest = detectDestinationIntent(userInput)
        val apiKey = getApiKey(context)
        if (apiKey.isNotEmpty()) {
            val geminiResult = callGemini(
                apiKey, mode, history, userInput, activeTrip, wallet, activeDestination, interests, expenses
            )
            if (geminiResult != null) {
                return@withContext geminiResult.copy(
                    suggestedDestination = geminiResult.suggestedDestination ?: detectedDest
                )
            }
        }

        // Smart local fallback when Gemini API key is not configured yet
        localFallback(mode, userInput, activeTrip, wallet, activeDestination, detectedDest)
    }

    private fun detectDestinationIntent(input: String): String? {
        val patterns = listOf(
            Regex("(?:visit|go to|travel to|explore|trip to|plan for)\\s+([A-Z][a-zA-Z]+(?:\\s+[A-Z][a-zA-Z]+)?)", RegexOption.IGNORE_CASE)
        )
        for (p in patterns) {
            val match = p.find(input) ?: continue
            val candidate = match.groupValues[1]
                .replace(Regex("\\s+(for|in|with|next|this)\\b.*$", RegexOption.IGNORE_CASE), "")
                .trim()
            if (candidate.length in 3..40) {
                if (com.viznu.destiny.data.remote.PlaceGeocodingService.containsForeignPlaceKeyword(candidate) &&
                    com.viznu.destiny.domain.model.IndiaDestinationsCatalog.findByNameOrAlias(candidate) == null
                ) {
                    return null
                }
                return candidate.replaceFirstChar { it.uppercase() }
            }
        }
        return null
    }

    private fun callGemini(
        apiKey: String,
        mode: FinzoChatMode,
        history: List<FinzoChatMessage>,
        userInput: String,
        activeTrip: Trip?,
        wallet: Wallet?,
        activeDestination: String?,
        interests: List<String>,
        expenses: List<Expense>
    ): FinzoReply? {
        return try {
            val tripContext = buildString {
                if (!activeDestination.isNullOrBlank()) {
                    append("Active Personalized Destination: $activeDestination. ")
                }
                if (interests.isNotEmpty()) {
                    append("User Interests: ${interests.joinToString(", ")}. ")
                }
                if (activeTrip != null) {
                    append("Active Trip: ${activeTrip.name}, Travel Mode: ${activeTrip.travelMode.displayName} (${activeTrip.transportTypeName}), Destination: ${activeTrip.destination}, ")
                    append("Budget: ₹${activeTrip.budget.toInt()}, Members: ${activeTrip.memberCount}, ")
                    append("Days: ${activeTrip.durationDays}. ")
                }
                if (wallet != null) {
                    append("Wallet: Spent ${wallet.currency} ${wallet.totalSpent.toInt()}, ")
                    append("Remaining ${wallet.currency} ${wallet.remainingBalance.toInt()}. ")
                }
                if (expenses.isNotEmpty()) {
                    val recent = expenses.take(6).joinToString("; ") { "${it.title}: ₹${it.amount.toInt()} paid by ${it.paidByName}" }
                    append("Recent Expenses: $recent.")
                }
            }

            val systemPrompt = if (mode == FinzoChatMode.UPDATE) {
                """
                You are FINZO, the dedicated India-only Travel and Expense Assistant inside DESTINY.
                SCOPE: Only assist with journey planning within India, Indian destinations, travel budgets in INR, expense parsing, group settlements, return journeys, and trip management. Politely decline unrelated non-travel requests, and if asked about destinations outside India, remind the user that DESTINY is strictly for travel inside India.
                PERMISSIONS: Only reference the authorized trip context below. Never invent arithmetic totals or silently alter records without user confirmation.
                BUDGET ACCURACY RULE: Whenever estimating or updating a trip budget, ALWAYS calculate per-person cost first and scale accurately to the active trip's Travel Mode & Transport Type (Bike ~₹2.2/km + modest food/stay; Bus/Train ~₹1.1–1.3/km; Own/Rental Car ~₹6.5/km; Private Cab ~₹13/km; Flight ~₹3,200 + ₹2.4/km) and duration. NEVER suggest an inflated one-size-fits-all figure.
                Context: $tripContext
                If the user describes an expense (e.g. "Add ₹500 for fuel" or "I paid 1000 for dinner, Rahul paid 200"):
                - Ask for missing payer/participant details if unclear.
                - Otherwise propose the entry for confirmation and append ONE JSON line at the end:
                  {"action":"add_expense","title":"...","amount":500}
                For trip updates:
                  {"action":"update_trip","name":"...","destination":"...","budget":4500}
                """.trimIndent()
            } else {
                """
                You are FINZO, a friendly pink flamingo travel companion (wearing a small flower-adorned cap) in DESTINY, a dedicated India-only Travel and Expense Assistant.
                SCOPE: Focus strictly on journey planning within India, India-only travel recommendations (Indian states, cities, hill stations, beaches, heritage sites, and local food), destination history/info, travel budgets in INR, expense explanations, group settlements, return journeys, and trip management. If the user asks about destinations outside India, politely remind them that DESTINY is designed exclusively for travel inside India and suggest comparable Indian destinations instead. If asked unrelated general-purpose questions (e.g. coding, politics, homework), politely remind the user you are DESTINY's dedicated India Travel & Expense Assistant.
                Context: $tripContext
                Capabilities:
                - Explain budgets, who owes whom, and return journey planning ("Would you like to plan your return journey too?").
                - When asked about a place's history or info, provide historical background, cultural significance, unique specialities, and practical visiting info without inventing opening hours or prices.
                """.trimIndent()
            }

            val contentsArray = JSONArray().apply {
                history.takeLast(8).forEach { msg ->
                    put(
                        JSONObject()
                            .put("role", if (msg.isUser) "user" else "model")
                            .put("parts", JSONArray().put(JSONObject().put("text", msg.text)))
                    )
                }
                put(
                    JSONObject()
                        .put("role", "user")
                        .put("parts", JSONArray().put(JSONObject().put("text", userInput)))
                )
            }

            val body = JSONObject()
                .put("system_instruction", JSONObject().put("parts", JSONArray().put(JSONObject().put("text", systemPrompt))))
                .put("contents", contentsArray)
                .put(
                    "generationConfig",
                    JSONObject()
                        .put("temperature", 0.6)
                        .put("maxOutputTokens", 450)
                )

            val bodyStr = body.toString()
            for (model in GEMINI_MODELS) {
                val url = "https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent?key=$apiKey"
                val reply = runCatching {
                    val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                        requestMethod = "POST"
                        setRequestProperty("Content-Type", "application/json")
                        connectTimeout = 7000
                        readTimeout = 9000
                        doOutput = true
                    }

                    OutputStreamWriter(conn.outputStream).use { it.write(bodyStr) }

                    val code = conn.responseCode
                    val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                    val rawResponse = stream?.let { BufferedReader(InputStreamReader(it)).use { r -> r.readText() } } ?: ""
                    if (code !in 200..299) {
                        null
                    } else {
                        val json = JSONObject(rawResponse)
                        val content = json
                            .getJSONArray("candidates")
                            .getJSONObject(0)
                            .getJSONObject("content")
                            .getJSONArray("parts")
                            .getJSONObject(0)
                            .getString("text")
                            .trim()
                        parseActionFromReply(content)
                    }
                }.getOrNull()

                if (reply != null) return reply
            }
            null
        } catch (_: Exception) {
            null
        }
    }

    private fun parseActionFromReply(content: String): FinzoReply {
        val jsonMatch = Regex("\\{[^{}]*\"action\"[^{}]*\\}").find(content)
        if (jsonMatch == null) {
            return FinzoReply(message = content)
        }

        val cleanText = content.replace(jsonMatch.value, "").trim()
            .ifEmpty { "Updated your details!" }

        return try {
            val obj = JSONObject(jsonMatch.value)
            val action = when (obj.optString("action")) {
                "update_trip" -> FinzoUpdateAction.UpdateTrip(
                    name = obj.optString("name").takeIf { it.isNotBlank() },
                    destination = obj.optString("destination").takeIf { it.isNotBlank() },
                    budget = if (obj.has("budget") && !obj.isNull("budget")) obj.optDouble("budget") else null
                )
                "add_expense" -> {
                    val title = obj.optString("title").ifBlank { "New Expense" }
                    val amount = obj.optDouble("amount", 0.0)
                    if (amount > 0) FinzoUpdateAction.AddExpense(title, amount) else null
                }
                else -> null
            }
            FinzoReply(message = cleanText, action = action)
        } catch (_: Exception) {
            FinzoReply(message = content)
        }
    }

    private fun localFallback(
        mode: FinzoChatMode,
        input: String,
        activeTrip: Trip?,
        wallet: Wallet?,
        activeDestination: String?,
        detectedDest: String?
    ): FinzoReply {
        val lower = input.lowercase().trim()
        val targetDest = activeDestination?.takeIf { it.isNotBlank() } ?: activeTrip?.destination ?: "your destination"

        if (detectedDest != null && mode == FinzoChatMode.CHAT) {
            return FinzoReply(
                message = "Amazing! Let's explore $detectedDest. Tap the button below to personalize your home screen with $detectedDest's famous places, local food, shopping & live weather!",
                suggestedDestination = detectedDest
            )
        }

        if (mode == FinzoChatMode.UPDATE) {
            // Budget update: e.g. "update budget to 30000" or "budget 30000"
            val budgetMatch = Regex("budget\\s*(?:to|as|=)?\\s*₹?\\s*(\\d+(?:\\.\\d+)?)").find(lower)
            if (budgetMatch != null) {
                val newBudget = budgetMatch.groupValues[1].toDoubleOrNull()
                if (newBudget != null && newBudget > 0) {
                    return FinzoReply(
                        message = "Updated trip budget to ₹${newBudget.toInt()}.",
                        action = FinzoUpdateAction.UpdateTrip(budget = newBudget)
                    )
                }
            }

            // Destination update: e.g. "change destination to Munnar"
            val destMatch = Regex("destination\\s*(?:to|as|=)?\\s+([a-zA-Z0-9 ,.-]+)").find(input.trim())
            if (destMatch != null) {
                val newDest = destMatch.groupValues[1].trim()
                if (newDest.isNotBlank()) {
                    return FinzoReply(
                        message = "Updated destination to $newDest.",
                        action = FinzoUpdateAction.UpdateTrip(destination = newDest)
                    )
                }
            }

            // Trip name update: e.g. "rename trip to Goa Escape"
            val nameMatch = Regex("(?:trip name|rename trip)\\s*(?:to|as|=)?\\s+([a-zA-Z0-9 ,.-]+)").find(input.trim())
            if (nameMatch != null) {
                val newName = nameMatch.groupValues[1].trim()
                if (newName.isNotBlank()) {
                    return FinzoReply(
                        message = "Renamed trip to \"$newName\".",
                        action = FinzoUpdateAction.UpdateTrip(name = newName)
                    )
                }
            }

            // Add expense: e.g. "add expense Dinner 850"
            val expMatch = Regex("(?:add expense|expense)\\s+([a-zA-Z0-9 &'_-]+?)\\s+₹?(\\d+(?:\\.\\d+)?)").find(input.trim())
            if (expMatch != null) {
                val title = expMatch.groupValues[1].trim()
                val amount = expMatch.groupValues[2].toDoubleOrNull()
                if (title.isNotBlank() && amount != null && amount > 0) {
                    return FinzoReply(
                        message = "Added expense \"$title\" for ₹${amount.toInt()}.",
                        action = FinzoUpdateAction.AddExpense(title = title, amount = amount)
                    )
                }
            }

            return FinzoReply(
                message = "Try commands like:\n• \"Update budget to 30000\"\n• \"Change destination to Munnar\"\n• \"Add expense Dinner 850\"\n\nTap the gear icon above to link your ChatGPT API key for full natural-language updates."
            )
        }

        // Chat / Ask Doubts fallback
        return when {
            lower.contains("surprise") -> {
                val catalogMatch = com.viznu.destiny.domain.model.IndiaDestinationsCatalog.findByNameOrAlias(targetDest)
                val spot = catalogMatch?.famousAttractions?.lastOrNull() ?: "a quiet heritage lane & sunrise viewpoint"
                val stateLabel = catalogMatch?.state ?: "India"
                FinzoReply(
                    "✨ Hidden Gem Surprise for $targetDest ($stateLabel): Skip the main crowd and explore $spot, then ask a local vendor for the area's signature regional street snack & filter coffee/chai!"
                )
            }
            lower.contains("weather") || lower.contains("rain") -> FinzoReply(
                "Current forecast for $targetDest is available in the Weather card and top-right Weather icon!"
            )
            lower.contains("budget") || lower.contains("spent") || lower.contains("expense") -> FinzoReply(
                if (wallet != null) {
                    "You've spent ${wallet.currency} ${wallet.totalSpent.toInt()} out of ${wallet.currency} ${wallet.totalContributed.toInt()} (${wallet.currency} ${wallet.remainingBalance.toInt()} remaining)."
                } else {
                    "Open the Shared Expenses card to view your group kitty and split balances."
                }
            )
            else -> FinzoReply(
                "Hey! I'm FINZO, your pink flamingo travel guide — currently tuned to $targetDest. Ask me about places, history (e.g. \"Tell me about Hampi\"), vegetarian food, shopping, or say \"I want to visit Munnar for 5 days\"!"
            )
        }
    }
}
