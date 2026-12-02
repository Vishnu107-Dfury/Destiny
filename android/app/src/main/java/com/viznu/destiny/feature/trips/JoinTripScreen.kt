package com.viznu.destiny.feature.trips

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.viznu.destiny.R
import com.viznu.destiny.data.auth.AuthService
import com.viznu.destiny.domain.validation.InputValidator
import com.viznu.destiny.permissions.DestinyPermissionType
import com.viznu.destiny.permissions.PermissionDenialState
import com.viznu.destiny.permissions.PermissionManager
import com.viznu.destiny.ui.components.DestinyTopAppBar
import kotlinx.coroutines.launch

/**
 * Join the DESTINY Trip via Invitation Code / Link / QR Scanner, capturing personal trip budget & suggestion.
 */
@Composable
fun JoinTripScreen(
    initialCode: String = "",
    onJoinSubmit: suspend (code: String, displayName: String, personalInvestment: Double, suggestion: String) -> Result<Unit>,
    onJoinedSuccess: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val permissionManager = remember(context) { PermissionManager.getInstance(context) }
    val defaultName = AuthService.currentUser?.displayName?.takeIf { it.isNotBlank() } ?: ""

    var inviteCode by remember { mutableStateOf(initialCode) }
    var displayName by remember { mutableStateOf(defaultName) }
    var affordAmountText by remember { mutableStateOf("") }
    var suggestionText by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }
    var scanNotice by remember { mutableStateOf<String?>(null) }
    var isJoining by remember { mutableStateOf(false) }
    var showQrScanner by remember { mutableStateOf(false) }
    var showCameraExplainDialog by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                permissionManager.refreshPermissions()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val cameraPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        scope.launch {
            permissionManager.privacyPreferences.markPermissionRequested(DestinyPermissionType.CAMERA)
            permissionManager.refreshPermissions()
            if (granted) {
                showCameraExplainDialog = false
                showQrScanner = true
            }
        }
    }

    val galleryQrFallbackLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val decoded = decodeQrFromUri(context, uri)
                if (!decoded.isNullOrBlank()) {
                    val clean = extractDestinyInviteCode(decoded)
                    inviteCode = clean
                    scanNotice = "Scanned code: $clean"
                    errorText = null
                    showCameraExplainDialog = false
                } else {
                    errorText = "No valid DESTINY QR code found in the selected image."
                    showCameraExplainDialog = false
                }
            }
        }
    }

    fun openQrScannerFlow() {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            showQrScanner = true
        } else {
            permissionManager.refreshPermissions()
            showCameraExplainDialog = true
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        topBar = {
            DestinyTopAppBar(
                title = "Join Group Trip",
                onBackClick = onBackClick
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Join the DESTINY Trip",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Enter the invitation code or scan the trip QR code, then add your name, budget, and trip suggestion.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = inviteCode,
                onValueChange = {
                    inviteCode = extractDestinyInviteCode(it)
                    scanNotice = null
                    errorText = null
                },
                label = { Text("Invitation Code (e.g. DST-AB12CD)") },
                singleLine = true,
                trailingIcon = {
                    IconButton(onClick = { openQrScannerFlow() }) {
                        Icon(
                            imageVector = Icons.Default.QrCodeScanner,
                            contentDescription = stringResource(R.string.join_scan_qr),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )

            OutlinedButton(
                onClick = { openQrScannerFlow() },
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.QrCodeScanner,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.join_scan_qr), fontWeight = FontWeight.SemiBold)
            }

            if (scanNotice != null) {
                Text(
                    text = scanNotice!!,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            OutlinedTextField(
                value = displayName,
                onValueChange = { displayName = it; errorText = null },
                label = { Text("Your Display Name") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )

            OutlinedTextField(
                value = affordAmountText,
                onValueChange = { raw ->
                    if (raw.all { it.isDigit() || it == '.' }) {
                        affordAmountText = raw
                        errorText = null
                    }
                },
                label = { Text("How much can you afford for the trip? (₹)") },
                placeholder = { Text("e.g. 5000") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )

            OutlinedTextField(
                value = suggestionText,
                onValueChange = { suggestionText = it; errorText = null },
                label = { Text("Your Suggestion for the Trip") },
                placeholder = { Text("Food spots, places to visit, stay or timing ideas...") },
                minLines = 2,
                maxLines = 4,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )

            if (errorText != null) {
                Text(errorText!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }

            Spacer(modifier = Modifier.height(6.dp))

            Button(
                onClick = {
                    if (isJoining) return@Button
                    val nameCheck = InputValidator.validatePersonName(displayName)
                    if (inviteCode.trim().length < 4) {
                        errorText = "Please enter a valid invitation code or scan the trip QR code."
                        return@Button
                    }
                    if (!nameCheck.isValid) {
                        errorText = nameCheck.errorMessage
                        return@Button
                    }
                    val parsedAfford = affordAmountText.trim().toDoubleOrNull()
                    if (parsedAfford == null || parsedAfford <= 0.0) {
                        errorText = "Please enter how much you can afford for this trip (greater than ₹0)."
                        return@Button
                    }
                    scope.launch {
                        isJoining = true
                        val res = onJoinSubmit(
                            inviteCode.trim(),
                            displayName.trim(),
                            parsedAfford,
                            suggestionText.trim()
                        )
                        isJoining = false
                        if (res.isSuccess) {
                            onJoinedSuccess()
                        } else {
                            errorText = res.exceptionOrNull()?.message ?: "Unable to join trip."
                        }
                    }
                },
                enabled = !isJoining,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(if (isJoining) "Joining Trip..." else "Confirm & Join Trip", fontWeight = FontWeight.Bold)
            }
        }
    }

    if (showCameraExplainDialog) {
        val denial = permissionManager.getDenialState(context, DestinyPermissionType.CAMERA)
        val isPermDenied = denial == PermissionDenialState.PERMANENTLY_DENIED
        AlertDialog(
            onDismissRequest = { showCameraExplainDialog = false },
            title = { Text(stringResource(R.string.qr_scanner_perm_title), fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(stringResource(R.string.qr_scanner_perm_body))
                    OutlinedButton(
                        onClick = {
                            galleryQrFallbackLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.qr_scanner_from_gallery))
                    }
                }
            },
            confirmButton = {
                if (isPermDenied) {
                    TextButton(
                        onClick = {
                            showCameraExplainDialog = false
                            PermissionManager.openAppDetailsSettings(context)
                        }
                    ) {
                        Icon(Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(stringResource(R.string.location_open_app_settings))
                    }
                } else {
                    TextButton(
                        onClick = { cameraPermLauncher.launch(Manifest.permission.CAMERA) }
                    ) {
                        Text("Allow Camera", fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showCameraExplainDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }

    if (showQrScanner) {
        QrScannerDialog(
            onQrCodeScanned = { raw ->
                val clean = extractDestinyInviteCode(raw)
                inviteCode = clean
                scanNotice = "Scanned invite code: $clean"
                errorText = null
                showQrScanner = false
            },
            onDismiss = { showQrScanner = false }
        )
    }
}
