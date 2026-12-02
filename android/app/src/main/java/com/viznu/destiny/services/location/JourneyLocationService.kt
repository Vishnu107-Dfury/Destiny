package com.viznu.destiny.services.location

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import com.viznu.destiny.MainActivity
import com.viznu.destiny.R
import com.viznu.destiny.data.repository.DestinyRepositoryImpl
import com.viznu.destiny.domain.model.JourneyLocationPoint
import com.viznu.destiny.domain.model.JourneyState
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Android Foreground Service for opt-in live journey tracking.
 * Strictly implements:
 * 1. Rule 2.8: Visible notification, stops when journey ends.
 * 2. Android 14+ FOREGROUND_SERVICE_TYPE_LOCATION conformance.
 * 3. Notification actions: Pause, Resume, End Journey.
 */
class JourneyLocationService : Service() {

    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var locationCallback: LocationCallback

    private var tripId: String = ""
    private var currentState: JourneyState = JourneyState.NOT_STARTED

    override fun onCreate() {
        super.onCreate()
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        createNotificationChannel()

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                if (currentState != JourneyState.ACTIVE) return

                val location = result.lastLocation ?: return
                val speedKmh = (location.speed * 3.6f).coerceAtLeast(0f)

                val point = JourneyLocationPoint(
                    latitude = location.latitude,
                    longitude = location.longitude,
                    speedKmh = speedKmh
                )

                serviceScope.launch {
                    DestinyRepositoryImpl.Instance.recordJourneyPoint(tripId, point)
                }

                updateNotification("Travelling to destination • ${speedKmh.toInt()} km/h")
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action ?: ACTION_START
        val inputTripId = intent?.getStringExtra(EXTRA_TRIP_ID)
        if (!inputTripId.isNullOrBlank()) {
            tripId = inputTripId
        }

        when (action) {
            ACTION_START -> startJourneyTracking()
            ACTION_PAUSE -> pauseJourneyTracking()
            ACTION_RESUME -> resumeJourneyTracking()
            ACTION_STOP -> stopJourneyTracking()
        }

        return START_NOT_STICKY
    }

    private fun startJourneyTracking() {
        currentState = JourneyState.ACTIVE
        val notification = buildNotification("Journey active • Opt-in tracking enabled")

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }

        startLocationUpdates()
        serviceScope.launch {
            DestinyRepositoryImpl.Instance.updateJourneyState(tripId, JourneyState.ACTIVE)
        }
    }

    private fun pauseJourneyTracking() {
        currentState = JourneyState.PAUSED
        updateNotification("Journey paused • Tracking temporarily suspended")
        serviceScope.launch {
            DestinyRepositoryImpl.Instance.updateJourneyState(tripId, JourneyState.PAUSED)
        }
    }

    private fun resumeJourneyTracking() {
        currentState = JourneyState.ACTIVE
        updateNotification("Journey resumed • Live tracking active")
        serviceScope.launch {
            DestinyRepositoryImpl.Instance.updateJourneyState(tripId, JourneyState.ACTIVE)
        }
    }

    private fun stopJourneyTracking() {
        currentState = JourneyState.COMPLETED
        fusedLocationClient.removeLocationUpdates(locationCallback)
        serviceScope.launch {
            DestinyRepositoryImpl.Instance.updateJourneyState(tripId, JourneyState.COMPLETED)
        }
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun startLocationUpdates() {
        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 5000L)
            .setMinUpdateIntervalMillis(3000L)
            .setMinUpdateDistanceMeters(10f)
            .build()

        try {
            fusedLocationClient.requestLocationUpdates(
                request,
                locationCallback,
                Looper.getMainLooper()
            )
        } catch (_: SecurityException) {
            // Permission missing
        }
    }

    private fun buildNotification(statusText: String): Notification {
        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val openPendingIntent = PendingIntent.getActivity(
            this,
            0,
            openAppIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val pauseIntent = Intent(this, JourneyLocationService::class.java).apply { action = ACTION_PAUSE }
        val pausePendingIntent = PendingIntent.getService(this, 1, pauseIntent, PendingIntent.FLAG_IMMUTABLE)

        val resumeIntent = Intent(this, JourneyLocationService::class.java).apply { action = ACTION_RESUME }
        val resumePendingIntent = PendingIntent.getService(this, 2, resumeIntent, PendingIntent.FLAG_IMMUTABLE)

        val stopIntent = Intent(this, JourneyLocationService::class.java).apply { action = ACTION_STOP }
        val stopPendingIntent = PendingIntent.getService(this, 3, stopIntent, PendingIntent.FLAG_IMMUTABLE)

        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Destiny Live Journey")
            .setContentText(statusText)
            .setSmallIcon(R.drawable.ic_notification_destiny)
            .setLargeIcon(com.viznu.destiny.permissions.DestinyNotificationHelper.getAppBadgeBitmap(this))
            .setColor(0xFFFE1256.toInt())
            .setContentIntent(openPendingIntent)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)

        if (currentState == JourneyState.ACTIVE) {
            builder.addAction(0, "Pause", pausePendingIntent)
        } else if (currentState == JourneyState.PAUSED) {
            builder.addAction(0, "Resume", resumePendingIntent)
        }
        builder.addAction(0, "End Journey", stopPendingIntent)

        return builder.build()
    }

    private fun updateNotification(statusText: String) {
        val notification = buildNotification(statusText)
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(NOTIFICATION_ID, notification)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Live Journey Tracking",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Shows live journey progress and ongoing trip tracking notification."
            }
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        fusedLocationClient.removeLocationUpdates(locationCallback)
        serviceScope.cancel()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val CHANNEL_ID = "destiny_journey_tracking_channel"
        const val NOTIFICATION_ID = 1001

        const val ACTION_START = "com.viznu.destiny.action.START_JOURNEY"
        const val ACTION_PAUSE = "com.viznu.destiny.action.PAUSE_JOURNEY"
        const val ACTION_RESUME = "com.viznu.destiny.action.RESUME_JOURNEY"
        const val ACTION_STOP = "com.viznu.destiny.action.STOP_JOURNEY"

        const val EXTRA_TRIP_ID = "extra_trip_id"

        fun start(context: Context, tripId: String) {
            val intent = Intent(context, JourneyLocationService::class.java).apply {
                action = ACTION_START
                putExtra(EXTRA_TRIP_ID, tripId)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun pause(context: Context) {
            val intent = Intent(context, JourneyLocationService::class.java).apply {
                action = ACTION_PAUSE
            }
            context.startService(intent)
        }

        fun resume(context: Context) {
            val intent = Intent(context, JourneyLocationService::class.java).apply {
                action = ACTION_RESUME
            }
            context.startService(intent)
        }

        fun stop(context: Context) {
            val intent = Intent(context, JourneyLocationService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }
    }
}
