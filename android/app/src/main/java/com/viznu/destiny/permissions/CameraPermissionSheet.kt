package com.viznu.destiny.permissions

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.viznu.destiny.R
import com.viznu.destiny.ui.theme.DestinyTheme

/**
 * Explanation ModalBottomSheet shown BEFORE any Camera or Gallery flow launches (Section 5.2).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CameraPermissionSheet(
    action: PendingMediaAction,
    denialState: PermissionDenialState,
    onDismiss: () -> Unit,
    onProceed: () -> Unit,
    onOpenSettings: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        CameraPermissionSheetContent(
            action = action,
            denialState = denialState,
            onDismiss = onDismiss,
            onProceed = onProceed,
            onOpenSettings = onOpenSettings
        )
    }
}

@Composable
fun CameraPermissionSheetContent(
    action: PendingMediaAction,
    denialState: PermissionDenialState,
    onDismiss: () -> Unit,
    onProceed: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isCamera = action == PendingMediaAction.CAMERA
    val title = stringResource(
        if (isCamera) R.string.sheet_camera_title else R.string.sheet_gallery_title
    )
    val body = stringResource(
        if (isCamera) R.string.sheet_camera_explanation else R.string.sheet_gallery_explanation
    )
    val isPermanentlyDenied = denialState == PermissionDenialState.PERMANENTLY_DENIED
    val isDeniedOnce = denialState == PermissionDenialState.DENIED_ONCE

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = if (isCamera) Icons.Default.CameraAlt else Icons.Default.PhotoLibrary,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Text(
            text = body,
            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp, lineHeight = 24.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (isPermanentlyDenied) {
            Text(
                text = stringResource(R.string.camera_photos_disabled_phone),
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 16.sp),
                color = MaterialTheme.colorScheme.error
            )
            Button(
                onClick = onOpenSettings,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.location_open_app_settings), fontWeight = FontWeight.SemiBold)
            }
        } else {
            val proceedLabel = when {
                isDeniedOnce -> stringResource(R.string.action_try_again)
                isCamera -> stringResource(R.string.action_continue_camera)
                else -> stringResource(R.string.action_continue_gallery)
            }
            Button(
                onClick = onProceed,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(proceedLabel, fontWeight = FontWeight.SemiBold)
            }
        }

        TextButton(
            onClick = onDismiss,
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
        ) {
            Text(stringResource(R.string.action_cancel))
        }
        Spacer(Modifier.height(8.dp))
    }
}

/**
 * Reusable accessible Take Photo / Choose Photo control strip respecting Section 5.7
 * ("Turned off in app settings." and "Turned off in phone settings").
 */
@Composable
fun DestinyMediaActionRow(
    cameraPhotosEnabled: Boolean,
    photoAccessRevokedInPhone: Boolean,
    onTakePhotoClick: () -> Unit,
    onChoosePhotoClick: () -> Unit,
    onEnableInAppSettings: () -> Unit,
    onOpenPhoneSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!cameraPhotosEnabled) {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.camera_photos_disabled_app),
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 16.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                TextButton(
                    onClick = onEnableInAppSettings,
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(stringResource(R.string.action_turn_on))
                }
            }
        }
    } else if (photoAccessRevokedInPhone) {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.25f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.camera_photos_disabled_phone),
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 16.sp),
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.weight(1f)
                )
                TextButton(
                    onClick = onOpenPhoneSettings,
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(stringResource(R.string.location_open_app_settings))
                }
            }
        }
    } else {
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onTakePhotoClick,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
                    .semantics { contentDescription = "Take Photo" }
            ) {
                Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.camera_btn_label), maxLines = 2)
            }
            OutlinedButton(
                onClick = onChoosePhotoClick,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
                    .semantics { contentDescription = "Choose Photo" }
            ) {
                Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.gallery_btn_label), maxLines = 2)
            }
        }
    }
}

@Preview(name = "Camera Sheet Light", showBackground = true)
@Composable
private fun PreviewCameraSheetLight() {
    DestinyTheme(darkTheme = false) {
        CameraPermissionSheetContent(
            action = PendingMediaAction.CAMERA,
            denialState = PermissionDenialState.NOT_REQUESTED,
            onDismiss = {},
            onProceed = {},
            onOpenSettings = {}
        )
    }
}

@Preview(name = "Gallery Sheet Dark", showBackground = true)
@Composable
private fun PreviewGallerySheetDark() {
    DestinyTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.surface) {
            CameraPermissionSheetContent(
                action = PendingMediaAction.GALLERY,
                denialState = PermissionDenialState.PERMANENTLY_DENIED,
                onDismiss = {},
                onProceed = {},
                onOpenSettings = {}
            )
        }
    }
}
