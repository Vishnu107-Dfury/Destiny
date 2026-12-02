package com.viznu.destiny.feature.permissions

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.platform.LocalLifecycleOwner
import com.viznu.destiny.data.auth.AuthService
import com.viznu.destiny.permissions.DestinyPermissionType
import com.viznu.destiny.permissions.PermissionDenialState
import com.viznu.destiny.permissions.PermissionsViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class PermissionsFlowStep {
    PRIVACY,
    NOTIFICATION,
    LOCATION,
    COMPLETE
}

/**
 * Host composable for PermissionsRoute:
 * Orders Privacy -> Notification -> Location sequentially with a short pause between
 * permission requests, and automatically skips any step already completed/decided.
 */
@Composable
fun PermissionsFlowScreen(
    permissionsViewModel: PermissionsViewModel,
    initialStep: String = "flow",
    onFinished: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val uiState by permissionsViewModel.uiState.collectAsState()
    val uid = AuthService.currentUser?.uid ?: "guest"

    LaunchedEffect(uid) {
        permissionsViewModel.refresh(uid)
    }

    DisposableEffect(lifecycleOwner, uid) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                permissionsViewModel.refresh(uid)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val privacyOnlyMode = initialStep.equals("privacy", ignoreCase = true)

    fun nextNeededStep(after: PermissionsFlowStep? = null): PermissionsFlowStep {
        val latest = permissionsViewModel.uiState.value
        val prefs = latest.preferences

        if (privacyOnlyMode) {
            return if (after == PermissionsFlowStep.PRIVACY) PermissionsFlowStep.COMPLETE else PermissionsFlowStep.PRIVACY
        }

        val showPrivacy = after == null && !latest.isPrivacyCompletedForCurrentUser
        if (showPrivacy) return PermissionsFlowStep.PRIVACY

        val showNotification = (after == null || after == PermissionsFlowStep.PRIVACY) &&
            !latest.notificationPermissionGranted &&
            !prefs.notificationOnboardingDecided
        if (showNotification) return PermissionsFlowStep.NOTIFICATION

        val showLocation = !latest.hasLocationPermission && !prefs.locationOnboardingDecided
        if (showLocation) return PermissionsFlowStep.LOCATION

        return PermissionsFlowStep.COMPLETE
    }

    var currentStep by remember(initialStep, uid) {
        mutableStateOf(
            if (privacyOnlyMode) PermissionsFlowStep.PRIVACY else nextNeededStep(null)
        )
    }

    LaunchedEffect(currentStep) {
        if (currentStep == PermissionsFlowStep.COMPLETE) {
            onFinished()
        }
    }

    when (currentStep) {
        PermissionsFlowStep.PRIVACY -> {
            PrivacySecurityScreen(
                initialSyncTrips = uiState.preferences.syncTripsToCloud,
                initialShareLocationDuringJourney = uiState.preferences.shareLocationDuringJourney,
                initialAnalyticsOptIn = uiState.preferences.analyticsOptIn,
                initialTravelTipsOptIn = uiState.preferences.travelTipsOptIn,
                showBackButton = privacyOnlyMode,
                onBackClick = onFinished,
                onAcceptAndContinue = { syncTrips, shareLoc, analytics, tips ->
                    permissionsViewModel.savePrivacyChoices(
                        userId = uid,
                        syncTripsToCloud = syncTrips,
                        shareLocationDuringJourney = shareLoc,
                        analyticsOptIn = analytics,
                        travelTipsOptIn = tips
                    )
                    scope.launch {
                        delay(300L)
                        currentStep = nextNeededStep(PermissionsFlowStep.PRIVACY)
                    }
                }
            )
        }

        PermissionsFlowStep.NOTIFICATION -> {
            val notifDenial = permissionsViewModel.getDenialState(context, DestinyPermissionType.NOTIFICATION)
            NotificationPermissionScreen(
                isPermanentlyDenied = notifDenial == PermissionDenialState.PERMANENTLY_DENIED,
                onPermissionRequested = {
                    permissionsViewModel.markPermissionRequested(DestinyPermissionType.NOTIFICATION)
                },
                onContinueDecision = { enabled ->
                    permissionsViewModel.completeNotificationOnboarding(enabled)
                    scope.launch {
                        // Required brief pause so two system permission dialogs never overlap
                        delay(400L)
                        currentStep = nextNeededStep(PermissionsFlowStep.NOTIFICATION)
                    }
                },
                onRefreshOnResume = { permissionsViewModel.refresh(uid) }
            )
        }

        PermissionsFlowStep.LOCATION -> {
            val locDenial = permissionsViewModel.getDenialState(context, DestinyPermissionType.LOCATION)
            LocationPermissionScreen(
                hasLocationPermission = uiState.hasLocationPermission,
                isGpsEnabled = uiState.isGpsEnabled,
                isPermanentlyDenied = locDenial == PermissionDenialState.PERMANENTLY_DENIED,
                onPermissionRequested = {
                    permissionsViewModel.markPermissionRequested(DestinyPermissionType.LOCATION)
                },
                onRefreshOnResume = { permissionsViewModel.refresh(uid) },
                onContinueDecision = { enabled ->
                    permissionsViewModel.completeLocationOnboarding(enabled)
                    currentStep = PermissionsFlowStep.COMPLETE
                }
            )
        }

        PermissionsFlowStep.COMPLETE -> Unit
    }
}
