package com.viznu.destiny.feature.settings

import android.Manifest
import android.content.Context
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CallMade
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import coil.compose.AsyncImage
import com.viznu.destiny.R
import com.viznu.destiny.data.auth.AuthService
import com.viznu.destiny.permissions.DestinyMediaActionRow
import com.viznu.destiny.permissions.DestinyMediaAttachments
import com.viznu.destiny.permissions.DestinyNotificationHelper
import com.viznu.destiny.permissions.DestinyPermissionType
import com.viznu.destiny.permissions.PermissionDenialState
import com.viznu.destiny.permissions.PermissionManager
import com.viznu.destiny.permissions.PermissionUiState
import com.viznu.destiny.permissions.PermissionsViewModel
import com.viznu.destiny.permissions.rememberDestinyPhotoController
import com.viznu.destiny.ui.components.DestinyBackButton
import com.viznu.destiny.ui.theme.DestinyRadii
import com.viznu.destiny.ui.theme.DestinyTheme
import com.viznu.destiny.ui.theme.DestinyThemeTokens
import kotlinx.coroutines.launch

enum class SettingsSection {
    ROOT_PREFERENCES,
    ACCOUNT_INFO,
    NOTIFICATIONS,
    MANAGE_PRIVACY
}

private enum class PreferencePickerKind {
    LANGUAGE,
    CURRENCY,
    UNITS
}

/**
 * Destiny-themed organized Settings and Preference screen:
 * Translucent glass panel over Destiny's signature aurora/flamingo backdrop,
 * unified circular back arrow matching every screen in the app, and focused sub-views
 * for Account Info, Notifications, and Manage Privacy.
 */
@Composable
fun SettingsScreen(
    permissionsViewModel: PermissionsViewModel,
    onOpenPrivacyAndSecurity: () -> Unit,
    onSignedOut: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val currentUser = AuthService.currentUser
    val uid = currentUser?.uid ?: "guest"
    val displayName = currentUser?.displayName?.takeIf { it.isNotBlank() }
        ?: currentUser?.email?.substringBefore("@")?.takeIf { it.isNotBlank() }
        ?: "Traveler"

    val langPrefs = remember { context.getSharedPreferences("destiny_prefs", Context.MODE_PRIVATE) }
    var selectedLanguage by remember {
        mutableStateOf(langPrefs.getString("selected_india_language", "English") ?: "English")
    }

    val uiState by permissionsViewModel.uiState.collectAsState()
    var profilePhotoUri by remember(uid) {
        mutableStateOf(DestinyMediaAttachments.getSinglePhoto(context, "profile_$uid"))
    }
    var showProfilePhotoControls by remember { mutableStateOf(false) }
    var currentSection by remember { mutableStateOf(SettingsSection.ROOT_PREFERENCES) }
    var activePicker by remember { mutableStateOf<PreferencePickerKind?>(null) }

    BackHandler(enabled = currentSection != SettingsSection.ROOT_PREFERENCES) {
        currentSection = SettingsSection.ROOT_PREFERENCES
    }

    val photoController = rememberDestinyPhotoController(storageFolder = "profile") { savedUri ->
        DestinyMediaAttachments.setSinglePhoto(context, "profile_$uid", savedUri)
        profilePhotoUri = savedUri
        showProfilePhotoControls = false
    }

    val notifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        permissionsViewModel.markPermissionRequested(DestinyPermissionType.NOTIFICATION)
        permissionsViewModel.setNotificationsEnabled(granted)
    }

    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        permissionsViewModel.markPermissionRequested(DestinyPermissionType.LOCATION)
        val granted = results[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            results[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        permissionsViewModel.setLocationToggleEnabled(granted)
        if (granted && !permissionsViewModel.uiState.value.isGpsEnabled) {
            PermissionManager.openLocationSourceSettings(context)
        }
    }

    DisposableEffect(lifecycleOwner, uid) {
        permissionsViewModel.refresh(uid)
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                permissionsViewModel.refresh(uid)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    var deleteError by remember { mutableStateOf<String?>(null) }

    SettingsScreenContent(
        uiState = uiState,
        currentSection = currentSection,
        onSectionChange = { currentSection = it },
        selectedLanguage = selectedLanguage,
        onOpenPicker = { activePicker = it },
        userName = displayName,
        userEmail = currentUser?.email,
        profilePhotoUri = profilePhotoUri,
        isSignedIn = currentUser != null,
        isNotificationRevoked = !uiState.notificationPermissionGranted &&
            permissionsViewModel.getDenialState(context, DestinyPermissionType.NOTIFICATION) == PermissionDenialState.PERMANENTLY_DENIED,
        isCameraRevoked = !uiState.photoAccessAvailable &&
            permissionsViewModel.getDenialState(context, DestinyPermissionType.PHOTO_LEGACY) == PermissionDenialState.PERMANENTLY_DENIED,
        showProfilePhotoControls = showProfilePhotoControls,
        onToggleProfilePhotoControls = { showProfilePhotoControls = !showProfilePhotoControls },
        onTakeProfilePhoto = { photoController.requestTakePhoto() },
        onChooseProfilePhoto = { photoController.requestChooseGallery() },
        onEnableCameraInApp = { permissionsViewModel.setCameraPhotosEnabled(true) },
        onToggleNotifications = { enable ->
            if (!enable) {
                permissionsViewModel.setNotificationsEnabled(false)
            } else if (uiState.notificationPermissionGranted || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
                permissionsViewModel.setNotificationsEnabled(true)
            } else {
                notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        },
        onOpenNotificationSettings = { PermissionManager.openNotificationSettings(context) },
        onSendTestTripNotification = {
            DestinyNotificationHelper.showTripUpdateNotification(
                context = context,
                title = "Destiny Trip Update",
                message = "Your trip reminders and live destination alerts are active!",
                bypassPreferenceCheck = true
            )
        },
        onSendTestChatNotification = {
            DestinyNotificationHelper.showChatNotification(
                context = context,
                senderName = "Trip Crew",
                tripName = "Destiny Group Chat",
                messageText = "Hey! Meet at the main viewpoint in 15 mins.",
                bypassPreferenceCheck = true
            )
        },
        onCategoryChanged = { trips, journey, chat, expenses, muteSafety, tips ->
            permissionsViewModel.setNotificationCategory(
                tripsReminders = trips,
                journeyMap = journey,
                groupChat = chat,
                expensesSettlements = expenses,
                muteNonUrgentSafety = muteSafety,
                travelTipsOffers = tips
            )
        },
        onToggleLocation = { enable ->
            if (!enable) {
                permissionsViewModel.setLocationToggleEnabled(false)
            } else if (uiState.hasLocationPermission) {
                permissionsViewModel.setLocationToggleEnabled(true)
                if (!uiState.isGpsEnabled) {
                    PermissionManager.openLocationSourceSettings(context)
                }
            } else {
                val denial = permissionsViewModel.getDenialState(context, DestinyPermissionType.LOCATION)
                if (denial == PermissionDenialState.PERMANENTLY_DENIED) {
                    PermissionManager.openAppDetailsSettings(context)
                } else {
                    locationLauncher.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                    )
                }
            }
        },
        onToggleShareLocation = { permissionsViewModel.setShareLocationDuringJourney(it) },
        onToggleMapUpdates = { enable ->
            permissionsViewModel.setMapUpdatesEnabled(enable)
            if (enable && !uiState.hasLocationPermission) {
                locationLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }
        },
        onToggleCameraPhotos = { permissionsViewModel.setCameraPhotosEnabled(it) },
        onOpenPrivacyAndSecurity = onOpenPrivacyAndSecurity,
        onOpenAppPermissions = { PermissionManager.openAppDetailsSettings(context) },
        onSignOut = {
            scope.launch {
                AuthService.signOut(context)
                onSignedOut()
            }
        },
        deleteAccountError = deleteError,
        onDeleteAccountConfirmed = {
            scope.launch {
                AuthService.deleteAccount(context)
                    .onSuccess { onSignedOut() }
                    .onFailure { deleteError = it.localizedMessage ?: "Failed to delete account." }
            }
        },
        onBackClick = {
            if (currentSection == SettingsSection.ROOT_PREFERENCES) {
                onBackClick()
            } else {
                currentSection = SettingsSection.ROOT_PREFERENCES
            }
        },
        modifier = modifier
    )

    activePicker?.let { picker ->
        PreferenceOptionSheet(
            picker = picker,
            selectedLanguage = selectedLanguage,
            selectedCurrency = uiState.preferences.currencyLabel,
            selectedUnits = uiState.preferences.unitsLabel,
            onSelect = { chosen ->
                when (picker) {
                    PreferencePickerKind.LANGUAGE -> {
                        selectedLanguage = chosen
                        langPrefs.edit().putString("selected_india_language", chosen).apply()
                    }
                    PreferencePickerKind.CURRENCY -> permissionsViewModel.setCurrencyLabel(chosen)
                    PreferencePickerKind.UNITS -> permissionsViewModel.setUnitsLabel(chosen)
                }
                activePicker = null
            },
            onDismiss = { activePicker = null }
        )
    }
}

@Composable
private fun SettingsScreenContent(
    uiState: PermissionUiState,
    currentSection: SettingsSection,
    onSectionChange: (SettingsSection) -> Unit,
    selectedLanguage: String,
    onOpenPicker: (PreferencePickerKind) -> Unit,
    userName: String,
    userEmail: String?,
    profilePhotoUri: String?,
    isSignedIn: Boolean,
    isNotificationRevoked: Boolean,
    isCameraRevoked: Boolean,
    showProfilePhotoControls: Boolean = false,
    onToggleProfilePhotoControls: () -> Unit = {},
    onTakeProfilePhoto: () -> Unit = {},
    onChooseProfilePhoto: () -> Unit = {},
    onEnableCameraInApp: () -> Unit = {},
    onToggleNotifications: (Boolean) -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onSendTestTripNotification: () -> Unit = {},
    onSendTestChatNotification: () -> Unit = {},
    onCategoryChanged: (
        tripsReminders: Boolean?,
        journeyMap: Boolean?,
        groupChat: Boolean?,
        expensesSettlements: Boolean?,
        muteNonUrgentSafety: Boolean?,
        travelTipsOffers: Boolean?
    ) -> Unit,
    onToggleLocation: (Boolean) -> Unit,
    onToggleShareLocation: (Boolean) -> Unit,
    onToggleMapUpdates: (Boolean) -> Unit,
    onToggleCameraPhotos: (Boolean) -> Unit,
    onOpenPrivacyAndSecurity: () -> Unit,
    onOpenAppPermissions: () -> Unit,
    onSignOut: () -> Unit,
    deleteAccountError: String? = null,
    onDeleteAccountConfirmed: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val prefs = uiState.preferences
    val ext = DestinyThemeTokens.extendedColors
    val stateOn = stringResource(R.string.toggle_on_state)
    val stateOff = stringResource(R.string.toggle_off_state)

    var showLocationConfirmDialog by remember { mutableStateOf(false) }
    var showMapUpdatesConfirmDialog by remember { mutableStateOf(false) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }

    val pageTitle = when (currentSection) {
        SettingsSection.ROOT_PREFERENCES -> stringResource(R.string.settings_title)
        SettingsSection.ACCOUNT_INFO -> stringResource(R.string.pref_account_info)
        SettingsSection.NOTIFICATIONS -> stringResource(R.string.pref_notifications)
        SettingsSection.MANAGE_PRIVACY -> stringResource(R.string.pref_manage_privacy)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // Unified back arrow matching every screen in Destiny
            DestinyBackButton(onClick = onBackClick)

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = pageTitle,
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontSize = 30.sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Destiny signature gradient accent bar
            Box(
                modifier = Modifier
                    .width(72.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primary,
                                ext.finzoDecorationPink,
                                ext.oceanAccent
                            )
                        )
                    )
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Translucent Destiny themed panel container
            Surface(
                shape = RoundedCornerShape(DestinyRadii.Card),
                color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.88f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 6.dp)
                ) {
                    when (currentSection) {
                        SettingsSection.ROOT_PREFERENCES -> {
                            PreferenceRow(
                                icon = Icons.Default.Person,
                                iconTint = MaterialTheme.colorScheme.primary,
                                label = stringResource(R.string.pref_account_info),
                                value = null,
                                trailingIcon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                onClick = { onSectionChange(SettingsSection.ACCOUNT_INFO) }
                            )
                            PreferenceDivider()
                            PreferenceRow(
                                icon = Icons.Default.Language,
                                iconTint = ext.oceanAccent,
                                label = stringResource(R.string.pref_language),
                                value = selectedLanguage,
                                trailingIcon = Icons.AutoMirrored.Filled.CallMade,
                                onClick = { onOpenPicker(PreferencePickerKind.LANGUAGE) }
                            )
                            PreferenceDivider()
                            PreferenceRow(
                                icon = Icons.Default.CurrencyRupee,
                                iconTint = ext.settledGreen,
                                label = stringResource(R.string.pref_currency),
                                value = prefs.currencyLabel,
                                trailingIcon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                onClick = { onOpenPicker(PreferencePickerKind.CURRENCY) }
                            )
                            PreferenceDivider()
                            PreferenceRow(
                                icon = Icons.Default.Straighten,
                                iconTint = ext.ratingAmber,
                                label = stringResource(R.string.pref_units),
                                value = prefs.unitsLabel,
                                trailingIcon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                onClick = { onOpenPicker(PreferencePickerKind.UNITS) }
                            )
                            PreferenceDivider()
                            PreferenceRow(
                                icon = Icons.Default.Notifications,
                                iconTint = MaterialTheme.colorScheme.primary,
                                label = stringResource(R.string.pref_notifications),
                                value = if (uiState.notificationPermissionGranted && prefs.notificationsEnabled) stateOn else stateOff,
                                trailingIcon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                onClick = { onSectionChange(SettingsSection.NOTIFICATIONS) }
                            )
                            PreferenceDivider()
                            PreferenceRow(
                                icon = Icons.Default.Security,
                                iconTint = ext.oceanAccent,
                                label = stringResource(R.string.pref_manage_privacy),
                                value = null,
                                trailingIcon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                onClick = { onSectionChange(SettingsSection.MANAGE_PRIVACY) }
                            )
                        }

                        SettingsSection.ACCOUNT_INFO -> {
                            Column(modifier = Modifier.padding(vertical = 14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (!profilePhotoUri.isNullOrBlank()) {
                                            AsyncImage(
                                                model = profilePhotoUri,
                                                contentDescription = userName,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.Default.Person,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.size(30.dp)
                                            )
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = userName,
                                            style = MaterialTheme.typography.titleLarge,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = userEmail ?: "Not signed in",
                                            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(18.dp))

                                OutlinedButton(
                                    onClick = onToggleProfilePhotoControls,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 48.dp),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(stringResource(R.string.settings_profile_photo_action))
                                }

                                if (showProfilePhotoControls) {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    DestinyMediaActionRow(
                                        cameraPhotosEnabled = prefs.cameraPhotosEnabled,
                                        photoAccessRevokedInPhone = isCameraRevoked,
                                        onTakePhotoClick = onTakeProfilePhoto,
                                        onChoosePhotoClick = onChooseProfilePhoto,
                                        onEnableInAppSettings = onEnableCameraInApp,
                                        onOpenPhoneSettings = onOpenAppPermissions
                                    )
                                }

                                if (isSignedIn) {
                                    Spacer(modifier = Modifier.height(20.dp))
                                    PreferenceDivider()
                                    Spacer(modifier = Modifier.height(16.dp))

                                    OutlinedButton(
                                        onClick = onSignOut,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .defaultMinSize(minHeight = 48.dp),
                                        shape = RoundedCornerShape(DestinyRadii.Small),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            contentColor = ext.owedRed
                                        )
                                    ) {
                                        Text(stringResource(R.string.settings_sign_out), fontWeight = FontWeight.SemiBold)
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    TextButton(
                                        onClick = { showDeleteConfirmDialog = true },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .defaultMinSize(minHeight = 48.dp)
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = stringResource(R.string.settings_delete_account),
                                            color = MaterialTheme.colorScheme.error,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }

                        SettingsSection.NOTIFICATIONS -> {
                            val notifSwitchChecked = uiState.notificationPermissionGranted && prefs.notificationsEnabled
                            SettingsSwitchRow(
                                title = stringResource(R.string.settings_notifications_title),
                                subtitle = if (!uiState.notificationPermissionGranted && isNotificationRevoked) {
                                    stringResource(R.string.settings_notifications_revoked)
                                } else {
                                    "Trip reminders, group messages, expenses, and safety alerts"
                                },
                                checked = notifSwitchChecked,
                                stateOn = stateOn,
                                stateOff = stateOff,
                                onCheckedChange = onToggleNotifications
                            )
                            if (!uiState.notificationPermissionGranted) {
                                TextButton(
                                    onClick = onOpenNotificationSettings,
                                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                ) {
                                    Text(stringResource(R.string.settings_open_notification_settings))
                                }
                            }
                            PreferenceDivider()
                            SettingsCategorySwitch(
                                title = stringResource(R.string.settings_notif_cat_trips),
                                checked = prefs.notifTripsReminders,
                                stateOn = stateOn,
                                stateOff = stateOff,
                                onCheckedChange = { onCategoryChanged(it, null, null, null, null, null) }
                            )
                            PreferenceDivider()
                            SettingsCategorySwitch(
                                title = stringResource(R.string.settings_notif_cat_journey),
                                checked = prefs.notifJourneyMap,
                                stateOn = stateOn,
                                stateOff = stateOff,
                                onCheckedChange = { onCategoryChanged(null, it, null, null, null, null) }
                            )
                            PreferenceDivider()
                            SettingsCategorySwitch(
                                title = stringResource(R.string.settings_notif_cat_chat),
                                checked = prefs.notifGroupChat,
                                stateOn = stateOn,
                                stateOff = stateOff,
                                onCheckedChange = { onCategoryChanged(null, null, it, null, null, null) }
                            )
                            PreferenceDivider()
                            SettingsCategorySwitch(
                                title = stringResource(R.string.settings_notif_cat_expenses),
                                checked = prefs.notifExpensesSettlements,
                                stateOn = stateOn,
                                stateOff = stateOff,
                                onCheckedChange = { onCategoryChanged(null, null, null, it, null, null) }
                            )
                            PreferenceDivider()
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 60.dp)
                                    .semantics(mergeDescendants = true) {
                                        contentDescription = "Safety alerts SOS always on"
                                        stateDescription = stateOn
                                    },
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = stringResource(R.string.settings_notif_cat_safety),
                                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp, fontWeight = FontWeight.Medium),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                Switch(
                                    checked = true,
                                    onCheckedChange = null,
                                    enabled = false
                                )
                            }
                            PreferenceDivider()
                            SettingsCategorySwitch(
                                title = stringResource(R.string.settings_notif_cat_safety_mute_non_urgent),
                                checked = prefs.notifMuteNonUrgentSafety,
                                stateOn = stateOn,
                                stateOff = stateOff,
                                onCheckedChange = { onCategoryChanged(null, null, null, null, it, null) }
                            )
                            PreferenceDivider()
                            SettingsCategorySwitch(
                                title = stringResource(R.string.settings_notif_cat_tips),
                                checked = prefs.notifTravelTipsOffers,
                                stateOn = stateOn,
                                stateOff = stateOff,
                                onCheckedChange = { onCategoryChanged(null, null, null, null, null, it) }
                            )
                            PreferenceDivider()
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = onSendTestTripNotification,
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 48.dp),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Test Trip Alert", fontSize = 13.sp, maxLines = 1)
                                }
                                OutlinedButton(
                                    onClick = onSendTestChatNotification,
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 48.dp),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Test Chat Alert", fontSize = 13.sp, maxLines = 1)
                                }
                            }
                        }

                        SettingsSection.MANAGE_PRIVACY -> {
                            val locationActive = uiState.hasLocationPermission && prefs.locationToggleEnabled
                            SettingsSwitchRow(
                                title = stringResource(R.string.settings_location_title),
                                subtitle = if (!uiState.hasLocationPermission) {
                                    "Permission needed for Locate me and live checkpoints"
                                } else if (!uiState.isGpsEnabled) {
                                    stringResource(R.string.location_gps_off_title)
                                } else {
                                    "Only while using the app"
                                },
                                checked = locationActive,
                                stateOn = stateOn,
                                stateOff = stateOff,
                                onCheckedChange = { newVal ->
                                    if (!newVal) showLocationConfirmDialog = true else onToggleLocation(true)
                                }
                            )
                            PreferenceDivider()
                            SettingsCategorySwitch(
                                title = stringResource(R.string.settings_location_sharing_title),
                                checked = prefs.shareLocationDuringJourney,
                                stateOn = stateOn,
                                stateOff = stateOff,
                                onCheckedChange = onToggleShareLocation
                            )
                            PreferenceDivider()
                            SettingsSwitchRow(
                                title = stringResource(R.string.settings_map_updates_title),
                                subtitle = "Show live location dot and tracking on the map",
                                checked = prefs.mapUpdatesEnabled,
                                stateOn = stateOn,
                                stateOff = stateOff,
                                onCheckedChange = { newVal ->
                                    if (!newVal) showMapUpdatesConfirmDialog = true else onToggleMapUpdates(true)
                                }
                            )
                            PreferenceDivider()
                            SettingsSwitchRow(
                                title = stringResource(R.string.settings_camera_photos_title),
                                subtitle = if (isCameraRevoked) {
                                    stringResource(R.string.settings_camera_photos_revoked)
                                } else {
                                    "Attach receipts, trip photos, and chat pictures"
                                },
                                checked = prefs.cameraPhotosEnabled,
                                stateOn = stateOn,
                                stateOff = stateOff,
                                onCheckedChange = onToggleCameraPhotos
                            )
                            if (isCameraRevoked) {
                                TextButton(
                                    onClick = onOpenAppPermissions,
                                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                ) {
                                    Text(stringResource(R.string.location_open_app_settings))
                                }
                            }
                            PreferenceDivider()
                            PreferenceRow(
                                icon = Icons.Default.Security,
                                iconTint = MaterialTheme.colorScheme.primary,
                                label = stringResource(R.string.settings_privacy_security_row),
                                value = null,
                                trailingIcon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                onClick = onOpenPrivacyAndSecurity
                            )
                            PreferenceDivider()
                            PreferenceRow(
                                icon = Icons.Default.Notifications,
                                iconTint = ext.oceanAccent,
                                label = stringResource(R.string.settings_manage_app_permissions_row),
                                value = null,
                                trailingIcon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                onClick = onOpenAppPermissions
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }

    if (showLocationConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showLocationConfirmDialog = false },
            title = { Text(stringResource(R.string.settings_location_disable_title)) },
            text = {
                Text(
                    stringResource(R.string.settings_location_disable_body),
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp)
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLocationConfirmDialog = false
                        onToggleLocation(false)
                    }
                ) { Text(stringResource(R.string.action_confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { showLocationConfirmDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }

    if (showMapUpdatesConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showMapUpdatesConfirmDialog = false },
            title = { Text(stringResource(R.string.settings_map_updates_disable_title)) },
            text = {
                Text(
                    stringResource(R.string.settings_map_updates_disable_body),
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp)
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showMapUpdatesConfirmDialog = false
                        onToggleMapUpdates(false)
                    }
                ) { Text(stringResource(R.string.action_confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { showMapUpdatesConfirmDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }

    if (showDeleteConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            title = { Text("Delete Account?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("This will permanently remove your DESTINY account and sign you out.")
                    if (deleteAccountError != null) {
                        Text(deleteAccountError, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirmDialog = false
                        onDeleteAccountConfirmed()
                    }
                ) {
                    Text("Delete Permanently", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PreferenceOptionSheet(
    picker: PreferencePickerKind,
    selectedLanguage: String,
    selectedCurrency: String,
    selectedUnits: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val (title, options, current) = when (picker) {
        PreferencePickerKind.LANGUAGE -> Triple(
            stringResource(R.string.pref_language),
            listOf("English", "हिन्दी", "தமிழ்", "తెలుగు", "ಕನ್ನಡ", "മലയാളം", "বাংলা", "मराठी", "ગુજરાતી", "ਪੰਜਾਬੀ"),
            selectedLanguage
        )
        PreferencePickerKind.CURRENCY -> Triple(
            stringResource(R.string.pref_currency),
            listOf("Indian Rupee (₹)", "US Dollar ($)", "British Pound (£)", "Euro (€)"),
            selectedCurrency
        )
        PreferencePickerKind.UNITS -> Triple(
            stringResource(R.string.pref_units),
            listOf("Kilometres / Metres", "Miles / Feet"),
            selectedUnits
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(12.dp))
            options.forEach { option ->
                val isSelected = option == current
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 54.dp)
                        .clickable { onSelect(option) }
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = option,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = 16.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        ),
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                    )
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Selected",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                PreferenceDivider()
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun PreferenceRow(
    icon: ImageVector,
    iconTint: Color,
    label: String,
    value: String?,
    trailingIcon: ImageVector,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 66.dp)
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(iconTint.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(19.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            ),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        if (!value.isNullOrBlank()) {
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp),
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.End
            )
        }
        Icon(
            imageVector = trailingIcon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun PreferenceDivider() {
    HorizontalDivider(
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
        thickness = 1.dp
    )
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    stateOn: String,
    stateOff: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 66.dp)
            .padding(vertical = 12.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = title
                stateDescription = if (checked) stateOn else stateOff
            },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp, fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp, lineHeight = 22.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                checkedTrackColor = MaterialTheme.colorScheme.primary
            )
        )
    }
}

@Composable
private fun SettingsCategorySwitch(
    title: String,
    checked: Boolean,
    stateOn: String,
    stateOff: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 58.dp)
            .padding(vertical = 10.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = title
                stateDescription = if (checked) stateOn else stateOff
            },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                checkedTrackColor = MaterialTheme.colorScheme.primary
            )
        )
    }
}

@Preview(name = "Settings and Preference Light", showBackground = true)
@Composable
private fun PreviewSettingsLight() {
    DestinyTheme(darkTheme = false) {
        SettingsScreenContent(
            uiState = PermissionUiState(),
            currentSection = SettingsSection.ROOT_PREFERENCES,
            onSectionChange = {},
            selectedLanguage = "English",
            onOpenPicker = {},
            userName = "Vishnu Bharathi",
            userEmail = "vishnu@destiny.app",
            profilePhotoUri = null,
            isSignedIn = true,
            isNotificationRevoked = false,
            isCameraRevoked = false,
            onToggleNotifications = {},
            onOpenNotificationSettings = {},
            onCategoryChanged = { _, _, _, _, _, _ -> },
            onToggleLocation = {},
            onToggleShareLocation = {},
            onToggleMapUpdates = {},
            onToggleCameraPhotos = {},
            onOpenPrivacyAndSecurity = {},
            onOpenAppPermissions = {},
            onSignOut = {},
            onDeleteAccountConfirmed = {},
            onBackClick = {}
        )
    }
}

@Preview(name = "Settings and Preference Dark", showBackground = true)
@Composable
private fun PreviewSettingsDark() {
    DestinyTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            SettingsScreenContent(
                uiState = PermissionUiState(),
                currentSection = SettingsSection.ROOT_PREFERENCES,
                onSectionChange = {},
                selectedLanguage = "English",
                onOpenPicker = {},
                userName = "Vishnu Bharathi",
                userEmail = "vishnu@destiny.app",
                profilePhotoUri = null,
                isSignedIn = true,
                isNotificationRevoked = false,
                isCameraRevoked = false,
                onToggleNotifications = {},
                onOpenNotificationSettings = {},
                onCategoryChanged = { _, _, _, _, _, _ -> },
                onToggleLocation = {},
                onToggleShareLocation = {},
                onToggleMapUpdates = {},
                onToggleCameraPhotos = {},
                onOpenPrivacyAndSecurity = {},
                onOpenAppPermissions = {},
                onSignOut = {},
                onDeleteAccountConfirmed = {},
                onBackClick = {}
            )
        }
    }
}
