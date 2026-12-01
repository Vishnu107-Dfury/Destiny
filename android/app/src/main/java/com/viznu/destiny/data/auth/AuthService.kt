package com.viznu.destiny.data.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.auth.api.signin.GoogleSignInStatusCodes
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.CommonStatusCodes
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Firebase
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import com.google.firebase.auth.userProfileChangeRequest
import com.viznu.destiny.data.remote.BackendHttpException
import com.viznu.destiny.data.remote.DestinyMongoApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONObject
import java.util.UUID
import kotlin.coroutines.resume

/**
 * Handles user authentication via Firebase Auth ONLY for login/registration/OAuth,
 * while all database state (profiles, registered-provider locks, single-device locks)
 * is stored in MongoDB via the Render backend (`DestinyMongoApi`).
 */
object AuthService {

    private const val TAG = "DestinyAuth"
    private val auth get() = Firebase.auth

    private val EMAIL_REGEX = Regex("^[A-Za-z0-9][A-Za-z0-9._%+-]*@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,10}$")

    val currentUser: FirebaseUser?
        get() = auth.currentUser

    /**
     * Strict email format validation: rejects random words, spaces, and invalid/missing domains.
     */
    fun isValidRealEmail(raw: String): Boolean {
        val email = raw.trim()
        if (email.length !in 6..120) return false
        if (email.contains("..") || email.contains(" ")) return false
        if (!EMAIL_REGEX.matches(email)) return false
        val localPart = email.substringBefore("@")
        val domainPart = email.substringAfter("@")
        if (localPart.none { it.isLetter() }) return false
        if (domainPart.substringBefore(".").length < 2) return false
        return true
    }

    private tailrec fun Context.findActivity(): Activity? = when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }

    private fun getOrCreateDeviceId(context: Context): String {
        val androidId = runCatching {
            Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
        }.getOrNull()?.trim().orEmpty()
        if (androidId.isNotBlank() && androidId != "9774d56d682e549c") {
            return "android_$androidId"
        }
        val prefs = context.getSharedPreferences("destiny_device_prefs", Context.MODE_PRIVATE)
        val existing = prefs.getString("device_session_id", null)
        if (!existing.isNullOrBlank()) return existing
        val created = UUID.randomUUID().toString()
        prefs.edit().putString("device_session_id", created).apply()
        return created
    }

    private fun getDeviceLabel(): String {
        val manufacturer = Build.MANUFACTURER.orEmpty().trim()
        val model = Build.MODEL.orEmpty().trim()
        return if (model.startsWith(manufacturer, ignoreCase = true)) {
            model.ifBlank { "another device" }
        } else {
            "$manufacturer $model".trim().ifBlank { "another device" }
        }
    }

    /**
     * Enforces single active login per email across phones using MongoDB `/api/auth/session`.
     */
    private suspend fun verifyAndAcquireSingleDeviceLock(
        context: Context,
        user: FirebaseUser,
        email: String,
        provider: String
    ) {
        val normalized = email.trim().lowercase()
        val myDeviceId = getOrCreateDeviceId(context)
        val myDeviceName = getDeviceLabel()
        val displayName = user.displayName?.takeIf { it.isNotBlank() }
            ?: normalized.substringBefore("@").ifBlank { "Traveler" }

        try {
            withTimeoutOrNull(60000L) {
                DestinyMongoApi.post(
                    "/api/auth/session",
                    JSONObject().apply {
                        put("action", "acquire_lock")
                        put("email", normalized)
                        put("displayName", displayName)
                        put("photoUrl", user.photoUrl?.toString() ?: "")
                        put("provider", provider)
                        put("deviceId", myDeviceId)
                        put("deviceName", myDeviceName)
                    }
                )
            }
        } catch (conflict: BackendHttpException) {
            if (conflict.statusCode == 409) {
                auth.signOut()
                error(conflict.message ?: "This email is already logged in on another phone.")
            }
            Log.w(TAG, "MongoDB acquire_lock warning (${conflict.statusCode}): ${conflict.message}")
        } catch (e: Exception) {
            Log.w(TAG, "MongoDB acquire_lock skipped (network/server unavailable): ${e.message}")
        }
    }

    /**
     * Checks whether [email] was already registered via Email/Password in Firebase Auth or MongoDB.
     */
    private suspend fun isEmailRegisteredWithPassword(email: String): Boolean {
        val normalized = email.trim().lowercase()
        val user = auth.currentUser
        if (user != null && user.providerData.any { it.providerId == "password" }) {
            return true
        }

        val methods = withTimeoutOrNull(2500L) {
            runCatching {
                @Suppress("DEPRECATION")
                auth.fetchSignInMethodsForEmail(normalized).await().signInMethods.orEmpty()
            }.getOrNull()
        }.orEmpty()
        if (methods.any { it.equals("password", ignoreCase = true) }) {
            return true
        }

        if (user != null) {
            val mongoCheck = withTimeoutOrNull(15000L) {
                runCatching {
                    DestinyMongoApi.post(
                        "/api/auth/session",
                        JSONObject().apply {
                            put("action", "check_google")
                            put("email", normalized)
                        }
                    )
                }.getOrNull()
            }
            if (mongoCheck?.optBoolean("alreadyRegisteredWithPassword") == true) {
                return true
            }
        }
        return false
    }

    /**
     * Releases the MongoDB single-device session lock BEFORE calling `auth.signOut()`.
     */
    suspend fun signOut(context: Context) {
        val user = auth.currentUser
        val email = user?.email?.trim()?.lowercase().orEmpty()
        val myDeviceId = getOrCreateDeviceId(context)
        if (user != null) {
            withTimeoutOrNull(10000L) {
                runCatching {
                    DestinyMongoApi.post(
                        "/api/auth/session",
                        JSONObject().apply {
                            put("action", "release_lock")
                            put("email", email)
                            put("deviceId", myDeviceId)
                        }
                    )
                }
            }
        }
        auth.signOut()
    }

    suspend fun deleteAccount(context: Context): Result<Unit> = runCatching {
        val user = auth.currentUser
        val uid = user?.uid
        if (user != null) {
            withTimeoutOrNull(12000L) {
                runCatching {
                    DestinyMongoApi.post(
                        "/api/auth/session",
                        JSONObject().apply {
                            put("action", "delete_account")
                        }
                    )
                }
            }
        }
        if (!uid.isNullOrBlank()) {
            com.viznu.destiny.data.repository.DestinyRepositoryImpl.Instance.eraseAllUserData(uid)
        }
        if (user != null) {
            withTimeoutOrNull(5000L) {
                runCatching { user.delete().await() }
            }
        }
        listOf("destiny_prefs", "destiny_auth_prefs", "destiny_personalization_prefs", "finzo_prefs")
            .forEach { prefName ->
                context.getSharedPreferences(prefName, Context.MODE_PRIVATE).edit().clear().apply()
            }
        auth.signOut()
    }

    /**
     * Registers a brand-new user with Name, Email, and Password in Firebase Auth
     * and persists the profile/provider record in MongoDB via Render API, then signs out.
     */
    suspend fun registerWithEmail(
        context: Context,
        name: String,
        email: String,
        password: String
    ): Result<String> = runCatching {
        val cleanName = name.trim()
        val cleanEmail = email.trim()
        require(cleanName.length >= 2) {
            "Please enter your full name (at least 2 characters)."
        }
        require(isValidRealEmail(cleanEmail)) {
            "Please enter a valid email address (no random words or invalid domains)."
        }
        require(password.length >= 6) {
            "Password must be at least 6 characters."
        }

        val normalized = cleanEmail.lowercase()
        val createResult = withTimeoutOrNull(15000L) {
            try {
                auth.createUserWithEmailAndPassword(cleanEmail, password).await()
            } catch (_: FirebaseAuthUserCollisionException) {
                error("This email ($cleanEmail) is already registered. Please sign in instead.")
            }
        } ?: error("Registration timed out. Please check your internet connection.")

        val user = createResult.user ?: error("Registration failed: user is null.")
        withTimeoutOrNull(4000L) {
            runCatching {
                user.updateProfile(userProfileChangeRequest { displayName = cleanName }).await()
            }
        }

        withTimeoutOrNull(25000L) {
            runCatching {
                DestinyMongoApi.post(
                    "/api/auth/session",
                    JSONObject().apply {
                        put("action", "register")
                        put("email", normalized)
                        put("displayName", cleanName)
                        put("photoUrl", "")
                    }
                )
            }
        }

        auth.signOut()
        cleanEmail
    }

    suspend fun signInWithEmail(context: Context, email: String, password: String): Result<FirebaseUser> = runCatching {
        val cleanEmail = email.trim()
        require(isValidRealEmail(cleanEmail)) {
            "Please enter a valid email address (no random words or invalid domains)."
        }
        require(password.length >= 6) {
            "Password must be at least 6 characters."
        }

        val result = withTimeoutOrNull(15000L) {
            try {
                auth.signInWithEmailAndPassword(cleanEmail, password).await()
            } catch (_: FirebaseAuthInvalidUserException) {
                error("No account found for $cleanEmail. Tap Register first to create your account.")
            } catch (_: FirebaseAuthInvalidCredentialsException) {
                error("Invalid email or password. Please check your credentials and try again.")
            }
        } ?: error("Sign in timed out. Please check your internet connection.")

        val user = result.user ?: error("Sign in failed: user is null.")
        verifyAndAcquireSingleDeviceLock(context, user, cleanEmail, provider = "password")
        user
    }

    suspend fun sendPasswordReset(email: String): Result<Unit> = runCatching {
        auth.sendPasswordResetEmail(email.trim()).await()
    }

    suspend fun signInWithGoogle(context: Context): Result<FirebaseUser> = runCatching {
        val webClientIdRes = context.resources.getIdentifier(
            "default_web_client_id",
            "string",
            context.packageName
        )
        require(webClientIdRes != 0) {
            "Google Sign-In requires SHA-1 added in Firebase Console and an updated google-services.json."
        }

        val webClientId = context.getString(webClientIdRes)
        val activity = context.findActivity()

        // Never launch Firebase's browser Custom Tab OAuth redirect (`startActivityForSignInWithProvider`),
        // because modern Android Chrome/Custom Tabs partition sessionStorage and fail with
        // "Unable to process request due to missing initial state".
        // Use native Google Play Services Sign-In first, with native Credential Manager fallback.
        val authResult: AuthResult = if (activity is ComponentActivity) {
            val playServicesAttempt = runCatching {
                signInViaPlayServices(activity, webClientId)
            }
            playServicesAttempt.getOrElse { playErr ->
                Log.w(TAG, "Play Services Google Sign-In error: ${playErr.message}", playErr)
                if (playErr is UserCancelledGoogleSignInException) {
                    error("Google Sign-In was cancelled.")
                }
                if (playErr is AlreadyPasswordRegisteredException) {
                    error(playErr.message ?: "This email is already registered. Please sign in with your email and password.")
                }
                signInViaCredentialManager(activity, webClientId)
            }
        } else {
            signInViaCredentialManager(activity ?: context, webClientId)
        }

        val user = authResult.user ?: error("Google sign-in failed: user is null.")
        val googleEmail = user.email?.trim().orEmpty()
        if (!isValidRealEmail(googleEmail)) {
            auth.signOut()
            error("Invalid Google email address.")
        }

        if (isEmailRegisteredWithPassword(googleEmail)) {
            if (authResult.additionalUserInfo?.isNewUser == true) {
                runCatching { user.delete().await() }
            }
            auth.signOut()
            error("This email ($googleEmail) is already registered. Please sign in with your email and password.")
        }

        verifyAndAcquireSingleDeviceLock(context, user, googleEmail, provider = "google.com")
        user
    }

    private class UserCancelledGoogleSignInException : Exception("Google Sign-In was cancelled.")
    private class AlreadyPasswordRegisteredException(message: String) : Exception(message)

    @Suppress("DEPRECATION")
    private suspend fun signInViaPlayServices(
        activity: ComponentActivity,
        webClientId: String
    ): AuthResult {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(webClientId)
            .requestEmail()
            .build()
        val client = GoogleSignIn.getClient(activity, gso)
        runCatching { client.signOut().await() }

        val result = launchIntentForResult(activity, client.signInIntent)
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        val account = try {
            task.getResult(ApiException::class.java)
        } catch (apiEx: ApiException) {
            val code = apiEx.statusCode
            Log.w(TAG, "GoogleSignIn ApiException statusCode=$code", apiEx)
            if (code == GoogleSignInStatusCodes.SIGN_IN_CANCELLED || code == CommonStatusCodes.CANCELED) {
                throw UserCancelledGoogleSignInException()
            }
            throw IllegalStateException("Google Play Services sign-in failed (code $code).")
        }

        val pickedEmail = account.email?.trim().orEmpty()
        if (pickedEmail.isNotBlank() && isValidRealEmail(pickedEmail)) {
            if (isEmailRegisteredWithPassword(pickedEmail)) {
                runCatching { client.signOut().await() }
                throw AlreadyPasswordRegisteredException(
                    "This email ($pickedEmail) is already registered. Please sign in with your email and password."
                )
            }
        }

        val idToken = account.idToken?.takeIf { it.isNotBlank() }
            ?: error("Google did not return an ID token for $pickedEmail.")
        val firebaseCredential = GoogleAuthProvider.getCredential(idToken, null)
        return withTimeoutOrNull(15000L) {
            try {
                auth.signInWithCredential(firebaseCredential).await()
            } catch (_: FirebaseAuthUserCollisionException) {
                throw AlreadyPasswordRegisteredException(
                    "This email ($pickedEmail) is already registered. Please sign in with your email and password."
                )
            }
        } ?: error("Google sign-in timed out. Please check your internet connection.")
    }

    private suspend fun launchIntentForResult(
        activity: ComponentActivity,
        intent: Intent
    ): ActivityResult = withContext(Dispatchers.Main) {
        suspendCancellableCoroutine { cont ->
            val key = "destiny_google_signin_${System.nanoTime()}"
            var launcher: ActivityResultLauncher<Intent>? = null
            launcher = activity.activityResultRegistry.register(
                key,
                ActivityResultContracts.StartActivityForResult()
            ) { result ->
                launcher?.unregister()
                if (cont.isActive) cont.resume(result)
            }
            cont.invokeOnCancellation { launcher?.unregister() }
            launcher.launch(intent)
        }
    }

    private suspend fun signInViaCredentialManager(
        credContext: Context,
        webClientId: String
    ): AuthResult {
        val credentialManager = CredentialManager.create(credContext)
        var googleIdCredential: GoogleIdTokenCredential? = null
        var lastError: GetCredentialException? = null

        val options = listOf(
            GetSignInWithGoogleOption.Builder(webClientId).build(),
            GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setAutoSelectEnabled(false)
                .setServerClientId(webClientId)
                .build()
        )
        for (option in options) {
            if (googleIdCredential != null) break
            try {
                val req = GetCredentialRequest.Builder().addCredentialOption(option).build()
                val resp = credentialManager.getCredential(request = req, context = credContext)
                val cred = resp.credential
                if (cred is CustomCredential && cred.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    googleIdCredential = GoogleIdTokenCredential.createFrom(cred.data)
                }
            } catch (cancel: GetCredentialCancellationException) {
                throw CancellationException("Google Sign-In was cancelled.")
            } catch (e: GetCredentialException) {
                lastError = e
                Log.w(TAG, "CredentialManager option failed (${e.type}): ${e.errorMessage}")
            }
        }

        val idCred = googleIdCredential ?: error(
            lastError?.errorMessage?.toString()?.takeIf { it.isNotBlank() }
                ?: "No Google credential returned from device."
        )
        val pickedEmail = idCred.id.trim()
        if (pickedEmail.isNotBlank() && isValidRealEmail(pickedEmail)) {
            if (isEmailRegisteredWithPassword(pickedEmail)) {
                error("This email ($pickedEmail) is already registered. Please sign in with your email and password.")
            }
        }
        val firebaseCredential = GoogleAuthProvider.getCredential(idCred.idToken, null)
        return withTimeoutOrNull(15000L) {
            try {
                auth.signInWithCredential(firebaseCredential).await()
            } catch (_: FirebaseAuthUserCollisionException) {
                error("This email ($pickedEmail) is already registered. Please sign in with your email and password.")
            }
        } ?: error("Google sign-in timed out. Please check your internet connection.")
    }
}
