package com.viznu.destiny.feature.settings

import android.Manifest
import android.os.Build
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.platform.LocalLifecycleOwner
import coil.compose.AsyncImage
import com.viznu.destiny.R
import com.viznu.destiny.data.auth.AuthService
import com.viznu.destiny.permissions.DestinyMediaActionRow
import com.viznu.destiny.permissions.DestinyMediaAttachments
import com.viznu.destiny.permissions.DestinyPermissionType
import com.viznu.destiny.permissions.PermissionDenialState
import com.viznu.destiny.permissions.PermissionManager
import com.viznu.destiny.permissions.PermissionUiState
import com.viznu.destiny.permissions.PermissionsViewModel
import com.viznu.destiny.permissions.rememberDestinyPhotoController
import com.viznu.destiny.ui.components.DestinyCard
import com.viznu.destiny.ui.components.DestinyTopAppBar
import com.viznu.destiny.ui.theme.DestinyRadii
import com.viznu.destiny.ui.theme.DestinyTheme
import com.viznu.destiny.ui.theme.DestinyThemeTokens
import kotlinx.coroutines.launch

/**
 * Section 4 & Section 5.7 Settings Screen with Permissions and Privacy controls,
 * notification category toggles, GPS/map controls, camera/photo settings, profile picture,
 * and preserved Sign Out / Delete Account actions.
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

    val uiState by permissionsViewModel.uiState.collectAsState()
    var profilePhotoUri by remember(uid) {
        mutableStateOf(DestinyMediaAttachments.getSinglePhoto(context, "profile_$uid"))
    }
    var showProfilePhotoControls by remember { mutableStateOf(false) }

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
        onBackClick = onBackClick,
        modifier = modifier
    )
}

@Composable
fun SettingsScreenContent(
    uiState: PermissionUiState,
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
    val stateOn = stringResource(R.string.toggle_on_state)
    val stateOff = stringResource(R.string.toggle_off_state)

    var showLocationConfirmDialog by remember { mutableStateOf(false) }
    var showMapUpdatesConfirmDialog by remember { mutableStateOf(false) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        topBar = {
            DestinyTopAppBar(
                title = stringResource(R.string.settings_title),
                onBackClick = onBackClick
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Profile + Optional Profile Photo Changer (Section 5.1)
            DestinyCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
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
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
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
                        DestinyMediaActionRow(
                            cameraPhotosEnabled = prefs.cameraPhotosEnabled,
                            photoAccessRevokedInPhone = isCameraRevoked,
                            onTakePhotoClick = onTakeProfilePhoto,
                            onChoosePhotoClick = onChooseProfilePhoto,
                            onEnableInAppSettings = onEnableCameraInApp,
                            onOpenPhoneSettings = onOpenAppPermissions
                        )
                    }
                }
            }

            // Section 4: Permissions and privacy
            Text(
                text = stringResource(R.string.settings_section_permissions_privacy),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )

            // 4.1 Notifications & Category Sub-list
            DestinyCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    val notifSwitchChecked = uiState.notificationPermissionGranted && prefs.notificationsEnabled
                    SettingsSwitchRow(
                        icon = Icons.Default.Notifications,
                        title = stringResource(R.string.settings_notifications_title),
                        subtitle = if (!uiState.notificationPermissionGranted && isNotificationRevoked) {
                            stringResource(R.string.settings_notifications_revoked)
                        } else {
                            "Trip updates, group messages, expenses, and safety alerts"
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

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    SettingsCategorySwitch(
                        title = stringResource(R.string.settings_notif_cat_trips),
                        checked = prefs.notifTripsReminders,
                        stateOn = stateOn,
                        stateOff = stateOff,
                        onCheckedChange = { onCategoryChanged(it, null, null, null, null, null) }
                    )
                    SettingsCategorySwitch(
                        title = stringResource(R.string.settings_notif_cat_journey),
                        checked = prefs.notifJourneyMap,
                        stateOn = stateOn,
                        stateOff = stateOff,
                        onCheckedChange = { onCategoryChanged(null, it, null, null, null, null) }
                    )
                    SettingsCategorySwitch(
                        title = stringResource(R.string.settings_notif_cat_chat),
                        checked = prefs.notifGroupChat,
                        stateOn = stateOn,
                        stateOff = stateOff,
                        onCheckedChange = { onCategoryChanged(null, null, it, null, null, null) }
                    )
                    SettingsCategorySwitch(
                        title = stringResource(R.string.settings_notif_cat_expenses),
                        checked = prefs.notifExpensesSettlements,
                        stateOn = stateOn,
                        stateOff = stateOff,
                        onCheckedChange = { onCategoryChanged(null, null, null, it, null, null) }
                    )

                    // Safety Alerts: SOS is always on; non-urgent alerts can be muted
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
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
                        Switch(checked = true, onCheckedChange = null, enabled = false)
                    }
                    SettingsCategorySwitch(
                        title = stringResource(R.string.settings_notif_cat_safety_mute_non_urgent),
                        checked = prefs.notifMuteNonUrgentSafety,
                        stateOn = stateOn,
                        stateOff = stateOff,
                        onCheckedChange = { onCategoryChanged(null, null, null, null, it, null) }
                    )
                    SettingsCategorySwitch(
                        title = stringResource(R.string.settings_notif_cat_tips),
                        checked = prefs.notifTravelTipsOffers,
                        stateOn = stateOn,
                        stateOff = stateOff,
                        onCheckedChange = { onCategoryChanged(null, null, null, null, null, it) }
                    )
                }
            }

            // 4.2 Location + 5.7 Map Updates + Camera & Photos
            DestinyCard {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    val locationActive = uiState.hasLocationPermission && prefs.locationToggleEnabled
                    SettingsSwitchRow(
                        icon = Icons.Default.LocationOn,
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

                    SettingsCategorySwitch(
                        title = stringResource(R.string.settings_location_sharing_title),
                        checked = prefs.shareLocationDuringJourney,
                        stateOn = stateOn,
                        stateOff = stateOff,
                        onCheckedChange = onToggleShareLocation
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    SettingsSwitchRow(
                        icon = Icons.Default.Map,
                        title = stringResource(R.string.settings_map_updates_title),
                        subtitle = "Show live location dot and tracking on the map",
                        checked = prefs.mapUpdatesEnabled,
                        stateOn = stateOn,
                        stateOff = stateOff,
                        onCheckedChange = { newVal ->
                            if (!newVal) showMapUpdatesConfirmDialog = true else onToggleMapUpdates(true)
                        }
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    SettingsSwitchRow(
                        icon = Icons.Default.CameraAlt,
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
                }
            }

            // 4.3 Privacy and security & 4.4 Manage app permissions
            DestinyCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SettingsNavigationRow(
                        icon = Icons.Default.Security,
                        title = stringResource(R.string.settings_privacy_security_row),
                        onClick = onOpenPrivacyAndSecurity
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    SettingsNavigationRow(
                        icon = Icons.Default.Settings,
                        title = stringResource(R.string.settings_manage_app_permissions_row),
                        onClick = onOpenAppPermissions
                    )
                }
            }

            // 4.5 Account Actions (Unchanged Sign Out & Delete Account logic)
            if (isSignedIn) {
                OutlinedButton(
                    onClick = onSignOut,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp),
                    shape = RoundedCornerShape(DestinyRadii.Small),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = DestinyThemeTokens.extendedColors.owedRed
                    )
                ) {
                    Text(stringResource(R.string.settings_sign_out), fontWeight = FontWeight.SemiBold)
                }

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

            Spacer(modifier = Modifier.height(24.dp))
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

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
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
            .semantics(mergeDescendants = true) {
                contentDescription = title
                stateDescription = if (checked) stateOn else stateOff
            },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp, lineHeight = 22.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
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
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SettingsNavigationRow(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Preview(name = "Settings Light", showBackground = true)
@Composable
private fun PreviewSettingsLight() {
    DestinyTheme(darkTheme = false) {
        SettingsScreenContent(
            uiState = PermissionUiState(),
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

@Preview(name = "Settings Dark", showBackground = true)
@Composable
private fun PreviewSettingsDark() {
    DestinyTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            SettingsScreenContent(
                uiState = PermissionUiState(),
                userName = "Vishnu Bharathi",
                userEmail = "vishnu@destiny.app",
                profilePhotoUri = null,
                isSignedIn = true,
                isNotificationRevoked = true,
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
