package com.viznu.destiny.permissions

import android.Manifest
import android.app.Activity
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

enum class DestinyPermissionType {
    NOTIFICATION,
    LOCATION,
    CAMERA,
    PHOTO_LEGACY
}

enum class PermissionDenialState {
    GRANTED,
    NOT_REQUESTED,
    DENIED_ONCE,
    PERMANENTLY_DENIED
}

data class PermissionUiState(
    val notificationPermissionGranted: Boolean = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU,
    val fineLocationGranted: Boolean = false,
    val coarseLocationGranted: Boolean = false,
    val isGpsEnabled: Boolean = false,
    val cameraPermissionGranted: Boolean = false,
    val photoAccessAvailable: Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU,
    val isPrivacyCompletedForCurrentUser: Boolean = false,
    val currentUserId: String = "guest",
    val preferences: PrivacyPreferencesState = PrivacyPreferencesState()
) {
    val hasLocationPermission: Boolean
        get() = fineLocationGranted || coarseLocationGranted

    val isMapLiveLocationReady: Boolean
        get() = hasLocationPermission &&
            isGpsEnabled &&
            preferences.mapUpdatesEnabled &&
            preferences.locationToggleEnabled

    val isNotificationsActive: Boolean
        get() = notificationPermissionGranted && preferences.notificationsEnabled
}

/**
 * Centralized permission & privacy state manager for DESTINY.
 * Refreshes live OS permission and GPS states on ON_RESUME without modifying
 * existing business repositories, ViewModels, or Firebase/OSRM logic.
 */
class PermissionManager private constructor(context: Context) {

    private val appContext = context.applicationContext
    val privacyPreferences = PrivacyPreferences(appContext)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val systemSnapshot = MutableStateFlow(readSystemSnapshot())
    private val activeUserIdFlow = MutableStateFlow("guest")
    private val privacyCompletedFlow = MutableStateFlow(false)

    private val _uiState = MutableStateFlow(PermissionUiState())
    val uiState: StateFlow<PermissionUiState> = _uiState.asStateFlow()

    init {
        scope.launch {
            activeUserIdFlow.collect { uid ->
                privacyCompletedFlow.value = privacyPreferences.isPrivacyStepCompleted(uid)
            }
        }
        scope.launch {
            combine(
                systemSnapshot,
                privacyPreferences.stateFlow,
                activeUserIdFlow,
                privacyCompletedFlow
            ) { sys, prefs, uid, privacyDone ->
                PermissionUiState(
                    notificationPermissionGranted = sys.notificationGranted,
                    fineLocationGranted = sys.fineLocationGranted,
                    coarseLocationGranted = sys.coarseLocationGranted,
                    isGpsEnabled = sys.gpsEnabled,
                    cameraPermissionGranted = sys.cameraGranted,
                    photoAccessAvailable = sys.photoAccessAvailable,
                    isPrivacyCompletedForCurrentUser = privacyDone,
                    currentUserId = uid,
                    preferences = prefs
                )
            }.collect { combined ->
                _uiState.value = combined
            }
        }
    }

    private data class SystemPermissionSnapshot(
        val notificationGranted: Boolean,
        val fineLocationGranted: Boolean,
        val coarseLocationGranted: Boolean,
        val gpsEnabled: Boolean,
        val cameraGranted: Boolean,
        val photoAccessAvailable: Boolean
    )

    private fun readSystemSnapshot(): SystemPermissionSnapshot {
        val notificationGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                appContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }

        val fineGranted = ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarseGranted = ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val cameraGranted = ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED

        val photoAvailable = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            true
        } else {
            ContextCompat.checkSelfPermission(
                appContext,
                Manifest.permission.READ_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED
        }

        val lm = appContext.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        val gpsOn = if (lm != null) {
            LocationManagerCompat.isLocationEnabled(lm) ||
                runCatching { lm.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false) ||
                runCatching { lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false)
        } else {
            false
        }

        return SystemPermissionSnapshot(
            notificationGranted = notificationGranted,
            fineLocationGranted = fineGranted,
            coarseLocationGranted = coarseGranted,
            gpsEnabled = gpsOn,
            cameraGranted = cameraGranted,
            photoAccessAvailable = photoAvailable
        )
    }

    fun setCurrentUserId(userId: String?) {
        val clean = userId?.trim()?.ifBlank { "guest" } ?: "guest"
        activeUserIdFlow.value = clean
        scope.launch {
            privacyCompletedFlow.value = privacyPreferences.isPrivacyStepCompleted(clean)
        }
    }

    fun refreshPermissions(userId: String? = null) {
        if (userId != null) {
            setCurrentUserId(userId)
        }
        systemSnapshot.value = readSystemSnapshot()
        syncNotificationChannels()
    }

    fun getDenialState(
        context: Context,
        type: DestinyPermissionType
    ): PermissionDenialState {
        val state = _uiState.value
        val prefs = state.preferences
        val activity = context.findActivity()

        return when (type) {
            DestinyPermissionType.NOTIFICATION -> {
                if (state.notificationPermissionGranted) {
                    PermissionDenialState.GRANTED
                } else if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
                    PermissionDenialState.GRANTED
                } else if (!prefs.notificationPermissionRequestedBefore) {
                    PermissionDenialState.NOT_REQUESTED
                } else if (activity != null && ActivityCompat.shouldShowRequestPermissionRationale(
                        activity,
                        Manifest.permission.POST_NOTIFICATIONS
                    )
                ) {
                    PermissionDenialState.DENIED_ONCE
                } else {
                    PermissionDenialState.PERMANENTLY_DENIED
                }
            }

            DestinyPermissionType.LOCATION -> {
                if (state.hasLocationPermission) {
                    PermissionDenialState.GRANTED
                } else if (!prefs.locationPermissionRequestedBefore) {
                    PermissionDenialState.NOT_REQUESTED
                } else if (activity != null && ActivityCompat.shouldShowRequestPermissionRationale(
                        activity,
                        Manifest.permission.ACCESS_FINE_LOCATION
                    )
                ) {
                    PermissionDenialState.DENIED_ONCE
                } else {
                    PermissionDenialState.PERMANENTLY_DENIED
                }
            }

            DestinyPermissionType.CAMERA -> {
                if (state.cameraPermissionGranted) {
                    PermissionDenialState.GRANTED
                } else if (!prefs.cameraPermissionRequestedBefore) {
                    PermissionDenialState.NOT_REQUESTED
                } else if (activity != null && ActivityCompat.shouldShowRequestPermissionRationale(
                        activity,
                        Manifest.permission.CAMERA
                    )
                ) {
                    PermissionDenialState.DENIED_ONCE
                } else {
                    PermissionDenialState.PERMANENTLY_DENIED
                }
            }

            DestinyPermissionType.PHOTO_LEGACY -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU || state.photoAccessAvailable) {
                    PermissionDenialState.GRANTED
                } else if (!prefs.storagePermissionRequestedBefore) {
                    PermissionDenialState.NOT_REQUESTED
                } else if (activity != null && ActivityCompat.shouldShowRequestPermissionRationale(
                        activity,
                        Manifest.permission.READ_EXTERNAL_STORAGE
                    )
                ) {
                    PermissionDenialState.DENIED_ONCE
                } else {
                    PermissionDenialState.PERMANENTLY_DENIED
                }
            }
        }
    }

    /**
     * Registers or removes in-app notification channels matching user category preferences.
     */
    fun syncNotificationChannels() {
        val manager = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val prefs = _uiState.value.preferences
        val enabled = _uiState.value.notificationPermissionGranted && prefs.notificationsEnabled

        val channelSpecs = listOf(
            ChannelSpec("destiny_trips", "Trips and reminders", NotificationManager.IMPORTANCE_DEFAULT, enabled && prefs.notifTripsReminders),
            ChannelSpec("destiny_map", "Journey and map", NotificationManager.IMPORTANCE_LOW, enabled && prefs.notifJourneyMap),
            ChannelSpec("destiny_chat", "Group chat", NotificationManager.IMPORTANCE_HIGH, enabled && prefs.notifGroupChat),
            ChannelSpec("destiny_expenses", "Expenses and settlements", NotificationManager.IMPORTANCE_DEFAULT, enabled && prefs.notifExpensesSettlements),
            ChannelSpec("destiny_safety", "Safety alerts (SOS)", NotificationManager.IMPORTANCE_HIGH, true),
            ChannelSpec("destiny_tips", "Travel tips and offers", NotificationManager.IMPORTANCE_LOW, enabled && prefs.notifTravelTipsOffers)
        )

        channelSpecs.forEach { spec ->
            if (spec.shouldCreate) {
                val channel = NotificationChannel(spec.id, spec.name, spec.importance).apply {
                    description = spec.name
                }
                manager.createNotificationChannel(channel)
            } else {
                runCatching { manager.deleteNotificationChannel(spec.id) }
            }
        }
    }

    private data class ChannelSpec(
        val id: String,
        val name: String,
        val importance: Int,
        val shouldCreate: Boolean
    )

    companion object {
        @Volatile
        private var instance: PermissionManager? = null

        fun getInstance(context: Context): PermissionManager {
            return instance ?: synchronized(this) {
                instance ?: PermissionManager(context.applicationContext).also { instance = it }
            }
        }

        fun openAppDetailsSettings(context: Context) {
            val intent = Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.fromParts("package", context.packageName, null)
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching { context.startActivity(intent) }
        }

        fun openNotificationSettings(context: Context) {
            val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { context.startActivity(intent) }
                .onFailure { openAppDetailsSettings(context) }
        }

        fun openLocationSourceSettings(context: Context) {
            val intent = Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching { context.startActivity(intent) }
                .onFailure { openAppDetailsSettings(context) }
        }
    }
}

tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
