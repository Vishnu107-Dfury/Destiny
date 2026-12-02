package com.viznu.destiny.permissions

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Path
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.viznu.destiny.MainActivity
import com.viznu.destiny.R
import com.viznu.destiny.data.auth.AuthService
import com.viznu.destiny.data.repository.DestinyRepositoryImpl
import com.viznu.destiny.domain.model.JoinStatus
import com.viznu.destiny.domain.model.ParticipantRole
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * Posts real Android status-bar & notification-panel alerts with the Destiny monochrome small icon
 * and full-color Destiny Flamingo Compass Pin large app icon, even when the app runs behind.
 */
object DestinyNotificationHelper {

    const val EXTRA_OPEN_ROUTE = "destiny_open_route"
    private const val CHANNEL_TRIPS = "destiny_trips"
    private const val CHANNEL_CHAT = "destiny_chat"
    private const val CHANNEL_EXPENSES = "destiny_expenses"

    @Volatile
    private var cachedLargeIcon: Bitmap? = null

    fun getAppBadgeBitmap(context: Context): Bitmap? {
        cachedLargeIcon?.let { return it }
        return runCatching {
            val sizePx = 192
            val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            val clipPath = Path().apply {
                addCircle(sizePx / 2f, sizePx / 2f, sizePx / 2f, Path.Direction.CW)
            }
            canvas.clipPath(clipPath)

            ContextCompat.getDrawable(context, R.drawable.ic_launcher_background)?.let { bg ->
                bg.setBounds(0, 0, sizePx, sizePx)
                bg.draw(canvas)
            }
            ContextCompat.getDrawable(context, R.drawable.ic_launcher_foreground)?.let { fg ->
                val pad = (sizePx * -0.14f).toInt()
                fg.setBounds(pad, pad, sizePx - pad, sizePx - pad)
                fg.draw(canvas)
            }
            cachedLargeIcon = bmp
            bmp
        }.getOrNull()
    }

    private fun canPostNotifications(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return false
        }
        return true
    }

    private fun ensureChannel(
        context: Context,
        channelId: String,
        name: String,
        importance: Int
    ) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        if (manager.getNotificationChannel(channelId) == null) {
            manager.createNotificationChannel(
                NotificationChannel(channelId, name, importance).apply {
                    description = name
                }
            )
        }
    }

    private fun buildOpenAppPendingIntent(context: Context, route: String, requestCode: Int): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_ROUTE, route)
        }
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }

    @SuppressLint("MissingPermission")
    fun showTripUpdateNotification(
        context: Context,
        title: String,
        message: String,
        notificationId: Int = 2001,
        bypassPreferenceCheck: Boolean = false
    ): Boolean {
        if (!canPostNotifications(context)) return false
        val state = PermissionManager.getInstance(context).uiState.value
        if (!bypassPreferenceCheck && (!state.preferences.notificationsEnabled || !state.preferences.notifTripsReminders)) {
            return false
        }

        ensureChannel(context, CHANNEL_TRIPS, "Trips and reminders", NotificationManager.IMPORTANCE_HIGH)
        val notification = NotificationCompat.Builder(context, CHANNEL_TRIPS)
            .setSmallIcon(R.drawable.ic_notification_destiny)
            .setLargeIcon(getAppBadgeBitmap(context))
            .setColor(0xFFFE1256.toInt())
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(buildOpenAppPendingIntent(context, "home", notificationId))
            .build()

        NotificationManagerCompat.from(context).notify(notificationId, notification)
        return true
    }

    @SuppressLint("MissingPermission")
    fun showMemberJoinedNotification(
        context: Context,
        memberName: String,
        tripName: String,
        messageText: String = "$memberName has joined the journey!",
        notificationId: Int = 2051,
        bypassPreferenceCheck: Boolean = false
    ): Boolean {
        if (!canPostNotifications(context)) return false
        val state = PermissionManager.getInstance(context).uiState.value
        if (!bypassPreferenceCheck && (!state.preferences.notificationsEnabled || !state.preferences.notifTripsReminders)) {
            return false
        }

        ensureChannel(context, CHANNEL_TRIPS, "Trips and reminders", NotificationManager.IMPORTANCE_HIGH)
        val notification = NotificationCompat.Builder(context, CHANNEL_TRIPS)
            .setSmallIcon(R.drawable.ic_notification_destiny)
            .setLargeIcon(getAppBadgeBitmap(context))
            .setColor(0xFFFE1256.toInt())
            .setContentTitle("$memberName joined $tripName")
            .setContentText(messageText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(messageText))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(buildOpenAppPendingIntent(context, "home", notificationId))
            .build()

        NotificationManagerCompat.from(context).notify(notificationId, notification)
        return true
    }

    @SuppressLint("MissingPermission")
    fun showChatNotification(
        context: Context,
        senderName: String,
        tripName: String,
        messageText: String,
        notificationId: Int = 2101,
        bypassPreferenceCheck: Boolean = false
    ): Boolean {
        if (!canPostNotifications(context)) return false
        val state = PermissionManager.getInstance(context).uiState.value
        if (!bypassPreferenceCheck && (!state.preferences.notificationsEnabled || !state.preferences.notifGroupChat)) {
            return false
        }

        ensureChannel(context, CHANNEL_CHAT, "Group chat", NotificationManager.IMPORTANCE_HIGH)
        val title = "$senderName • $tripName"
        val notification = NotificationCompat.Builder(context, CHANNEL_CHAT)
            .setSmallIcon(R.drawable.ic_notification_destiny)
            .setLargeIcon(getAppBadgeBitmap(context))
            .setColor(0xFFFE1256.toInt())
            .setContentTitle(title)
            .setContentText(messageText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(messageText))
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(buildOpenAppPendingIntent(context, "group_chat", notificationId))
            .build()

        NotificationManagerCompat.from(context).notify(notificationId, notification)
        return true
    }

    @SuppressLint("MissingPermission")
    fun showExpenseUpdateNotification(
        context: Context,
        title: String,
        message: String,
        notificationId: Int = 2201
    ): Boolean {
        if (!canPostNotifications(context)) return false
        val state = PermissionManager.getInstance(context).uiState.value
        if (!state.preferences.notificationsEnabled || !state.preferences.notifExpensesSettlements) {
            return false
        }

        ensureChannel(context, CHANNEL_EXPENSES, "Expenses and settlements", NotificationManager.IMPORTANCE_DEFAULT)
        val notification = NotificationCompat.Builder(context, CHANNEL_EXPENSES)
            .setSmallIcon(R.drawable.ic_notification_destiny)
            .setLargeIcon(getAppBadgeBitmap(context))
            .setColor(0xFFFE1256.toInt())
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(buildOpenAppPendingIntent(context, "home", notificationId))
            .build()

        NotificationManagerCompat.from(context).notify(notificationId, notification)
        return true
    }
}

/**
 * Process-scoped observer that watches DestinyRepositoryImpl flows (which poll MongoDB even while
 * the app is running behind) and dispatches real Android panel notifications for new chat messages
 * and new group expenses.
 */
object DestinyNotificationMonitor {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var monitorJob: Job? = null
    private var chatJob: Job? = null
    private var expenseJob: Job? = null
    private var participantsJob: Job? = null

    private val seenMessageIds = mutableSetOf<String>()
    private val seenExpenseIds = mutableSetOf<String>()
    private var initializedChatTripId: String? = null
    private var initializedExpenseTripId: String? = null

    private const val PREFS_MONITOR = "destiny_notif_monitor"

    fun start(context: Context) {
        if (monitorJob?.isActive == true) return
        val appContext = context.applicationContext
        val repository = DestinyRepositoryImpl.Instance

        monitorJob = scope.launch {
            repository.getTrips().collectLatest { trips ->
                val activeTrip = trips.firstOrNull()
                val tripId = activeTrip?.id.orEmpty()
                chatJob?.cancel()
                expenseJob?.cancel()
                participantsJob?.cancel()
                if (activeTrip == null || tripId.isBlank()) return@collectLatest

                chatJob = scope.launch {
                    repository.getGroupMessages(tripId).collectLatest { msgs ->
                        if (initializedChatTripId != tripId) {
                            seenMessageIds.addAll(msgs.map { it.id })
                            initializedChatTripId = tripId
                            return@collectLatest
                        }
                        val myUid = AuthService.currentUser?.uid ?: "local_user"
                        msgs.filter { it.id !in seenMessageIds }.forEach { msg ->
                            seenMessageIds.add(msg.id)
                            if (msg.senderId != myUid) {
                                val previewText = msg.text.ifBlank {
                                    if (!msg.imageUrl.isNullOrBlank()) "Sent a photo" else ""
                                }
                                if (previewText.isNotBlank()) {
                                    DestinyNotificationHelper.showChatNotification(
                                        context = appContext,
                                        senderName = msg.senderName,
                                        tripName = activeTrip.name,
                                        messageText = previewText,
                                        notificationId = (2100 + (msg.id.hashCode() and 0x0FFF))
                                    )
                                }
                            }
                        }
                    }
                }

                expenseJob = scope.launch {
                    repository.getExpenses(tripId).collectLatest { expenses ->
                        if (initializedExpenseTripId != tripId) {
                            seenExpenseIds.addAll(expenses.map { it.id })
                            initializedExpenseTripId = tripId
                            return@collectLatest
                        }
                        val myUid = AuthService.currentUser?.uid ?: "local_user"
                        expenses.filter { it.id !in seenExpenseIds }.forEach { exp ->
                            seenExpenseIds.add(exp.id)
                            if (exp.paidById != myUid) {
                                DestinyNotificationHelper.showExpenseUpdateNotification(
                                    context = appContext,
                                    title = "New expense • ${activeTrip.name}",
                                    message = "${exp.paidByName} added ${exp.title} (₹${exp.amount.toInt()})",
                                    notificationId = (2200 + (exp.id.hashCode() and 0x0FFF))
                                )
                            }
                        }
                    }
                }

                participantsJob = scope.launch {
                    val prefs = appContext.getSharedPreferences(PREFS_MONITOR, Context.MODE_PRIVATE)
                    val prefKey = "seen_members_$tripId"
                    val persistedSeen = prefs.getStringSet(prefKey, emptySet())?.toMutableSet() ?: mutableSetOf()

                    repository.getParticipants(tripId).collectLatest { participants ->
                        val newlyJoined = participants.filter { p ->
                            !p.isBlocked &&
                                p.joinStatus == JoinStatus.APPROVED &&
                                p.role != ParticipantRole.ADMIN &&
                                p.userId != activeTrip.ownerId &&
                                p.userId !in persistedSeen
                        }
                        if (newlyJoined.isNotEmpty()) {
                            newlyJoined.forEach { p ->
                                persistedSeen.add(p.userId)
                                DestinyNotificationHelper.showMemberJoinedNotification(
                                    context = appContext,
                                    memberName = p.displayName,
                                    tripName = activeTrip.name,
                                    messageText = "${p.displayName} has joined the journey!",
                                    notificationId = (2300 + (p.userId.hashCode() and 0x0FFF))
                                )
                            }
                            prefs.edit().putStringSet(prefKey, persistedSeen.toSet()).apply()
                        }
                    }
                }
            }
        }
    }
}
