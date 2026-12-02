package com.viznu.destiny.permissions

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel dedicated strictly to Permissions, Privacy, and Settings controls.
 * Does not modify any existing trip, auth, wallet, or AI ViewModels.
 */
class PermissionsViewModel(application: Application) : AndroidViewModel(application) {

    val permissionManager: PermissionManager = PermissionManager.getInstance(application)
    private val prefs: PrivacyPreferences = permissionManager.privacyPreferences

    val uiState: StateFlow<PermissionUiState> = permissionManager.uiState

    fun refresh(userId: String? = null) {
        permissionManager.refreshPermissions(userId)
    }

    fun getDenialState(context: Context, type: DestinyPermissionType): PermissionDenialState {
        return permissionManager.getDenialState(context, type)
    }

    fun markPermissionRequested(type: DestinyPermissionType) {
        viewModelScope.launch {
            prefs.markPermissionRequested(type)
            permissionManager.refreshPermissions()
        }
    }

    fun markOnboardingSeen() {
        viewModelScope.launch {
            prefs.setHasSeenOnboarding(true)
        }
    }

    fun savePrivacyChoices(
        userId: String,
        syncTripsToCloud: Boolean,
        shareLocationDuringJourney: Boolean,
        analyticsOptIn: Boolean,
        travelTipsOptIn: Boolean
    ) {
        viewModelScope.launch {
            prefs.setPrivacyStepChoices(
                userId = userId,
                syncTripsToCloud = syncTripsToCloud,
                shareLocationDuringJourney = shareLocationDuringJourney,
                analyticsOptIn = analyticsOptIn,
                travelTipsOptIn = travelTipsOptIn
            )
            permissionManager.refreshPermissions(userId)
        }
    }

    fun completeNotificationOnboarding(enabled: Boolean) {
        viewModelScope.launch {
            prefs.setNotificationOnboardingDecided(decided = true, enabled = enabled)
            permissionManager.refreshPermissions()
        }
    }

    fun completeLocationOnboarding(enabled: Boolean) {
        viewModelScope.launch {
            prefs.setLocationOnboardingDecided(decided = true, enabled = enabled)
            permissionManager.refreshPermissions()
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefs.setNotificationsEnabled(enabled)
            permissionManager.refreshPermissions()
        }
    }

    fun setNotificationCategory(
        tripsReminders: Boolean? = null,
        journeyMap: Boolean? = null,
        groupChat: Boolean? = null,
        expensesSettlements: Boolean? = null,
        muteNonUrgentSafety: Boolean? = null,
        travelTipsOffers: Boolean? = null
    ) {
        viewModelScope.launch {
            prefs.setNotificationCategory(
                tripsReminders = tripsReminders,
                journeyMap = journeyMap,
                groupChat = groupChat,
                expensesSettlements = expensesSettlements,
                muteNonUrgentSafety = muteNonUrgentSafety,
                travelTipsOffers = travelTipsOffers
            )
            permissionManager.syncNotificationChannels()
        }
    }

    fun setLocationToggleEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefs.setLocationToggleEnabled(enabled)
        }
    }

    fun setShareLocationDuringJourney(enabled: Boolean) {
        viewModelScope.launch {
            prefs.setShareLocationDuringJourney(enabled)
        }
    }

    fun setMapUpdatesEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefs.setMapUpdatesEnabled(enabled)
        }
    }

    fun setCameraPhotosEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefs.setCameraPhotosEnabled(enabled)
        }
    }

    fun clearedChatTimestampFlow(tripId: String): Flow<Long> =
        prefs.getClearedChatTimestampFlow(tripId)

    fun clearChatHistory(tripId: String) {
        viewModelScope.launch {
            prefs.setClearedChatTimestamp(tripId, System.currentTimeMillis())
        }
    }

    fun setCurrencyLabel(label: String) {
        viewModelScope.launch { prefs.setCurrencyLabel(label) }
    }

    fun setUnitsLabel(label: String) {
        viewModelScope.launch { prefs.setUnitsLabel(label) }
    }

    fun setPaymentPreferenceLabel(label: String) {
        viewModelScope.launch { prefs.setPaymentPreferenceLabel(label) }
    }
}
