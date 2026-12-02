package com.viznu.destiny.permissions

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.privacyDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "destiny_privacy_prefs"
)

data class PrivacyPreferencesState(
    val hasSeenOnboarding: Boolean = false,
    val notificationOnboardingDecided: Boolean = false,
    val locationOnboardingDecided: Boolean = false,
    val notificationsEnabled: Boolean = false,
    val notifTripsReminders: Boolean = true,
    val notifJourneyMap: Boolean = true,
    val notifGroupChat: Boolean = true,
    val notifExpensesSettlements: Boolean = true,
    val notifMuteNonUrgentSafety: Boolean = false,
    val notifTravelTipsOffers: Boolean = false,
    val syncTripsToCloud: Boolean = true,
    val shareLocationDuringJourney: Boolean = false,
    val locationToggleEnabled: Boolean = true,
    val mapUpdatesEnabled: Boolean = true,
    val cameraPhotosEnabled: Boolean = true,
    val analyticsOptIn: Boolean = false,
    val travelTipsOptIn: Boolean = false,
    val cameraPermissionRequestedBefore: Boolean = false,
    val storagePermissionRequestedBefore: Boolean = false,
    val locationPermissionRequestedBefore: Boolean = false,
    val notificationPermissionRequestedBefore: Boolean = false,
    val currencyLabel: String = "Indian Rupee (₹)",
    val unitsLabel: String = "Kilometres / Metres",
    val paymentPreferenceLabel: String = "UPI & Equal Split"
)

/**
 * Isolated Jetpack DataStore for Privacy, Notifications, Location, and Camera/Photo preferences.
 * Keys privacy completion per user ID and preserves all existing app storage untouched.
 */
class PrivacyPreferences(context: Context) {

    private val appContext = context.applicationContext
    private val dataStore = appContext.privacyDataStore

    private object Keys {
        val HAS_SEEN_ONBOARDING = booleanPreferencesKey("has_seen_onboarding")
        val NOTIF_ONBOARDING_DECIDED = booleanPreferencesKey("notif_onboarding_decided")
        val LOCATION_ONBOARDING_DECIDED = booleanPreferencesKey("location_onboarding_decided")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val NOTIF_TRIPS_REMINDERS = booleanPreferencesKey("notif_cat_trips_reminders")
        val NOTIF_JOURNEY_MAP = booleanPreferencesKey("notif_cat_journey_map")
        val NOTIF_GROUP_CHAT = booleanPreferencesKey("notif_cat_group_chat")
        val NOTIF_EXPENSES = booleanPreferencesKey("notif_cat_expenses")
        val NOTIF_MUTE_NON_URGENT_SAFETY = booleanPreferencesKey("notif_cat_mute_non_urgent_safety")
        val NOTIF_TRAVEL_TIPS = booleanPreferencesKey("notif_cat_travel_tips")
        val SYNC_TRIPS_CLOUD = booleanPreferencesKey("privacy_sync_trips_cloud")
        val SHARE_LOCATION_JOURNEY = booleanPreferencesKey("privacy_share_location_journey")
        val LOCATION_TOGGLE_ENABLED = booleanPreferencesKey("location_toggle_enabled")
        val MAP_UPDATES_ENABLED = booleanPreferencesKey("map_updates_enabled")
        val CAMERA_PHOTOS_ENABLED = booleanPreferencesKey("camera_photos_enabled")
        val ANALYTICS_OPT_IN = booleanPreferencesKey("privacy_analytics_opt_in")
        val TRAVEL_TIPS_OPT_IN = booleanPreferencesKey("privacy_travel_tips_opt_in")
        val CAMERA_REQUESTED = booleanPreferencesKey("perm_requested_camera")
        val STORAGE_REQUESTED = booleanPreferencesKey("perm_requested_storage")
        val LOCATION_REQUESTED = booleanPreferencesKey("perm_requested_location")
        val NOTIFICATION_REQUESTED = booleanPreferencesKey("perm_requested_notification")
        val CURRENCY_LABEL = stringPreferencesKey("pref_currency_label")
        val UNITS_LABEL = stringPreferencesKey("pref_units_label")
        val PAYMENT_PREF_LABEL = stringPreferencesKey("pref_payment_label")
    }

    private fun privacyCompletedKey(userId: String) =
        booleanPreferencesKey("privacy_completed_${userId.trim().ifBlank { "guest" }}")

    private fun clearedChatKey(tripId: String) =
        longPreferencesKey("group_chat_cleared_at_${tripId.trim().ifBlank { "default" }}")

    val stateFlow: Flow<PrivacyPreferencesState> = dataStore.data.map { prefs ->
        PrivacyPreferencesState(
            hasSeenOnboarding = prefs[Keys.HAS_SEEN_ONBOARDING] ?: false,
            notificationOnboardingDecided = prefs[Keys.NOTIF_ONBOARDING_DECIDED] ?: false,
            locationOnboardingDecided = prefs[Keys.LOCATION_ONBOARDING_DECIDED] ?: false,
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: false,
            notifTripsReminders = prefs[Keys.NOTIF_TRIPS_REMINDERS] ?: true,
            notifJourneyMap = prefs[Keys.NOTIF_JOURNEY_MAP] ?: true,
            notifGroupChat = prefs[Keys.NOTIF_GROUP_CHAT] ?: true,
            notifExpensesSettlements = prefs[Keys.NOTIF_EXPENSES] ?: true,
            notifMuteNonUrgentSafety = prefs[Keys.NOTIF_MUTE_NON_URGENT_SAFETY] ?: false,
            notifTravelTipsOffers = prefs[Keys.NOTIF_TRAVEL_TIPS] ?: false,
            syncTripsToCloud = prefs[Keys.SYNC_TRIPS_CLOUD] ?: true,
            shareLocationDuringJourney = prefs[Keys.SHARE_LOCATION_JOURNEY] ?: false,
            locationToggleEnabled = prefs[Keys.LOCATION_TOGGLE_ENABLED] ?: true,
            mapUpdatesEnabled = prefs[Keys.MAP_UPDATES_ENABLED] ?: true,
            cameraPhotosEnabled = prefs[Keys.CAMERA_PHOTOS_ENABLED] ?: true,
            analyticsOptIn = prefs[Keys.ANALYTICS_OPT_IN] ?: false,
            travelTipsOptIn = prefs[Keys.TRAVEL_TIPS_OPT_IN] ?: false,
            cameraPermissionRequestedBefore = prefs[Keys.CAMERA_REQUESTED] ?: false,
            storagePermissionRequestedBefore = prefs[Keys.STORAGE_REQUESTED] ?: false,
            locationPermissionRequestedBefore = prefs[Keys.LOCATION_REQUESTED] ?: false,
            notificationPermissionRequestedBefore = prefs[Keys.NOTIFICATION_REQUESTED] ?: false,
            currencyLabel = prefs[Keys.CURRENCY_LABEL] ?: "Indian Rupee (₹)",
            unitsLabel = prefs[Keys.UNITS_LABEL] ?: "Kilometres / Metres",
            paymentPreferenceLabel = prefs[Keys.PAYMENT_PREF_LABEL] ?: "UPI & Equal Split"
        )
    }

    fun isPrivacyStepCompletedFlow(userId: String): Flow<Boolean> =
        dataStore.data.map { prefs -> prefs[privacyCompletedKey(userId)] ?: false }

    suspend fun isPrivacyStepCompleted(userId: String): Boolean =
        isPrivacyStepCompletedFlow(userId).first()

    suspend fun setHasSeenOnboarding(seen: Boolean) {
        dataStore.edit { it[Keys.HAS_SEEN_ONBOARDING] = seen }
    }

    suspend fun setPrivacyStepChoices(
        userId: String,
        syncTripsToCloud: Boolean,
        shareLocationDuringJourney: Boolean,
        analyticsOptIn: Boolean,
        travelTipsOptIn: Boolean
    ) {
        dataStore.edit { prefs ->
            prefs[Keys.SYNC_TRIPS_CLOUD] = syncTripsToCloud
            prefs[Keys.SHARE_LOCATION_JOURNEY] = shareLocationDuringJourney
            prefs[Keys.ANALYTICS_OPT_IN] = analyticsOptIn
            prefs[Keys.TRAVEL_TIPS_OPT_IN] = travelTipsOptIn
            prefs[Keys.NOTIF_TRAVEL_TIPS] = travelTipsOptIn
            prefs[privacyCompletedKey(userId)] = true
        }
    }

    suspend fun setNotificationOnboardingDecided(decided: Boolean, enabled: Boolean) {
        dataStore.edit {
            it[Keys.NOTIF_ONBOARDING_DECIDED] = decided
            it[Keys.NOTIFICATIONS_ENABLED] = enabled
        }
    }

    suspend fun setLocationOnboardingDecided(decided: Boolean, enabled: Boolean) {
        dataStore.edit {
            it[Keys.LOCATION_ONBOARDING_DECIDED] = decided
            it[Keys.LOCATION_TOGGLE_ENABLED] = enabled
        }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun setNotificationCategory(
        tripsReminders: Boolean? = null,
        journeyMap: Boolean? = null,
        groupChat: Boolean? = null,
        expensesSettlements: Boolean? = null,
        muteNonUrgentSafety: Boolean? = null,
        travelTipsOffers: Boolean? = null
    ) {
        dataStore.edit { prefs ->
            tripsReminders?.let { prefs[Keys.NOTIF_TRIPS_REMINDERS] = it }
            journeyMap?.let { prefs[Keys.NOTIF_JOURNEY_MAP] = it }
            groupChat?.let { prefs[Keys.NOTIF_GROUP_CHAT] = it }
            expensesSettlements?.let { prefs[Keys.NOTIF_EXPENSES] = it }
            muteNonUrgentSafety?.let { prefs[Keys.NOTIF_MUTE_NON_URGENT_SAFETY] = it }
            travelTipsOffers?.let {
                prefs[Keys.NOTIF_TRAVEL_TIPS] = it
                prefs[Keys.TRAVEL_TIPS_OPT_IN] = it
            }
        }
    }

    suspend fun setLocationToggleEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.LOCATION_TOGGLE_ENABLED] = enabled }
    }

    suspend fun setShareLocationDuringJourney(enabled: Boolean) {
        dataStore.edit { it[Keys.SHARE_LOCATION_JOURNEY] = enabled }
    }

    suspend fun setMapUpdatesEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.MAP_UPDATES_ENABLED] = enabled }
    }

    suspend fun setCameraPhotosEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.CAMERA_PHOTOS_ENABLED] = enabled }
    }

    suspend fun markPermissionRequested(permissionType: DestinyPermissionType) {
        dataStore.edit { prefs ->
            when (permissionType) {
                DestinyPermissionType.NOTIFICATION -> prefs[Keys.NOTIFICATION_REQUESTED] = true
                DestinyPermissionType.LOCATION -> prefs[Keys.LOCATION_REQUESTED] = true
                DestinyPermissionType.CAMERA -> prefs[Keys.CAMERA_REQUESTED] = true
                DestinyPermissionType.PHOTO_LEGACY -> prefs[Keys.STORAGE_REQUESTED] = true
            }
        }
    }

    fun getClearedChatTimestampFlow(tripId: String): Flow<Long> =
        dataStore.data.map { prefs -> prefs[clearedChatKey(tripId)] ?: 0L }

    suspend fun setClearedChatTimestamp(tripId: String, timestampMillis: Long) {
        dataStore.edit { it[clearedChatKey(tripId)] = timestampMillis }
    }

    suspend fun setCurrencyLabel(label: String) {
        dataStore.edit { it[Keys.CURRENCY_LABEL] = label }
    }

    suspend fun setUnitsLabel(label: String) {
        dataStore.edit { it[Keys.UNITS_LABEL] = label }
    }

    suspend fun setPaymentPreferenceLabel(label: String) {
        dataStore.edit { it[Keys.PAYMENT_PREF_LABEL] = label }
    }
}
