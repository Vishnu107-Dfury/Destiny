package com.viznu.destiny.data.remote

import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.viznu.destiny.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class BackendHttpException(val statusCode: Int, message: String) : Exception(message)

/**
 * REST client communicating with the Render-hosted MongoDB backend (`destiny-web`).
 * Uses Firebase Auth ID Token solely for authenticating the logged-in user.
 */
object DestinyMongoApi {

    private val JSON_MEDIA = "application/json; charset=utf-8".toMediaType()

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(60, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .build()
    }

    val baseUrl: String
        get() = BuildConfig.BACKEND_BASE_URL.trimEnd('/')

    private suspend fun getIdToken(): String {
        val user = Firebase.auth.currentUser ?: error("Not signed in to Firebase Auth.")
        return user.getIdToken(false).await()?.token
            ?: error("Unable to obtain Firebase auth token.")
    }

    suspend fun get(path: String): JSONObject = withContext(Dispatchers.IO) {
        val token = getIdToken()
        val req = Request.Builder()
            .url("$baseUrl$path")
            .header("Authorization", "Bearer $token")
            .header("Accept", "application/json")
            .get()
            .build()

        executeJson(req)
    }

    suspend fun post(path: String, body: JSONObject): JSONObject =
        sendWithBody("POST", path, body)

    suspend fun put(path: String, body: JSONObject): JSONObject =
        sendWithBody("PUT", path, body)

    private suspend fun sendWithBody(method: String, path: String, body: JSONObject): JSONObject =
        withContext(Dispatchers.IO) {
            val token = getIdToken()
            val reqBody = body.toString().toRequestBody(JSON_MEDIA)
            val builder = Request.Builder()
                .url("$baseUrl$path")
                .header("Authorization", "Bearer $token")
                .header("Accept", "application/json")

            val req = when (method) {
                "PUT" -> builder.put(reqBody).build()
                else -> builder.post(reqBody).build()
            }
            executeJson(req)
        }

    private fun executeJson(req: Request): JSONObject {
        client.newCall(req).execute().use { resp ->
            val raw = resp.body?.string().orEmpty()
            val parsed = runCatching {
                if (raw.isNotBlank()) JSONObject(raw) else JSONObject()
            }.getOrElse { JSONObject() }

            if (!resp.isSuccessful) {
                val errMsg = parsed.optString("error").takeIf { it.isNotBlank() }
                    ?: "Backend error (${resp.code}) at ${req.url.encodedPath}"
                throw BackendHttpException(resp.code, errMsg)
            }
            return parsed
        }
    }
}
