package com.viznu.destiny.services.worker

import android.content.Context
import androidx.glance.appwidget.updateAll
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.viznu.destiny.data.repository.DestinyRepositoryImpl
import com.viznu.destiny.services.widget.DestinyWidget
import kotlinx.coroutines.flow.firstOrNull
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.util.concurrent.TimeUnit

/**
 * WorkManager CoroutineWorker that periodically (every 30 minutes) refreshes
 * the Destiny home-screen Glance widget data.
 *
 * Data flow:
 * 1. Reads active trip, wallet, and weather from the repository.
 * 2. Writes snapshot values to SharedPreferences ("destiny_widget").
 * 3. Calls DestinyWidget().updateAll() to push new content to every widget instance.
 */
class WidgetRefreshWorker(
    private val context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            val repository = DestinyRepositoryImpl.Instance

            // Fetch active trip
            val trips = repository.getTrips().firstOrNull() ?: emptyList()
            val activeTrip = trips.firstOrNull()

            // Fetch wallet
            val tripId = activeTrip?.id ?: ""
            val wallet = if (tripId.isNotBlank()) repository.getWallet(tripId).firstOrNull() else null

            // Fetch weather
            val destination = activeTrip?.destination ?: ""
            val weather = if (destination.isNotBlank()) repository.getWeather(destination).firstOrNull() else null

            // Calculate days left
            val daysLeft = if (activeTrip != null) {
                ChronoUnit.DAYS.between(LocalDate.now(), activeTrip.startDate).toInt().coerceAtLeast(0)
            } else 0

            // Write to SharedPreferences for the Glance widget
            val prefs = context.getSharedPreferences("destiny_widget", Context.MODE_PRIVATE)
            prefs.edit().apply {
                putString("trip_name", activeTrip?.name ?: "No Active Trip")
                putString("destination", activeTrip?.destination ?: "")
                putInt("days_left", daysLeft)
                putFloat("budget_total", wallet?.totalContributed?.toFloat() ?: 0f)
                putFloat("budget_remaining", ((wallet?.totalContributed ?: 0.0) - (wallet?.totalSpent ?: 0.0)).toFloat())
                putString("weather_condition", weather?.condition ?: "☀️ Sunny")
                putInt("weather_temp", weather?.currentTemp ?: 0)
                putString("finzo_mood", weather?.finzoMood?.name ?: "NORMAL")
                apply()
            }

            // Trigger Glance widget update
            DestinyWidget().updateAll(context)

            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }

    companion object {
        private const val WORK_NAME = "destiny_widget_refresh"

        /**
         * Enqueues a periodic 30-minute background refresh.
         * Safe to call multiple times — KEEP policy ensures only one active schedule.
         */
        fun enqueue(context: Context) {
            val request = PeriodicWorkRequestBuilder<WidgetRefreshWorker>(
                repeatInterval = 30,
                repeatIntervalTimeUnit = TimeUnit.MINUTES
            ).build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}
