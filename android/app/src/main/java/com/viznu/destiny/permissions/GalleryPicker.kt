package com.viznu.destiny.permissions

import android.Manifest
import android.content.Context
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.platform.LocalLifecycleOwner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.File

/**
 * Storage and gallery/camera picker helper adhering to Section 1 & Section 5:
 * - Android 13+: Uses system Photo Picker (PickVisualMedia) with zero permissions.
 * - Android 12 and below: Requests READ_EXTERNAL_STORAGE first, then launches Photo Picker.
 * - Camera capture uses TakePicture (no CAMERA permission required for system camera),
 *   saves photos cleanly to internal app storage, and deletes temporary camera files after use.
 */
object GalleryPicker {

    fun requiresLegacyStoragePermission(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU

    fun createTempCameraFile(context: Context): Pair<File, Uri> {
        val dir = File(context.cacheDir, "temp_camera").apply { mkdirs() }
        val file = File(dir, "tmp_capture_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        return file to uri
    }

    suspend fun saveUriToAppStorage(
        context: Context,
        sourceUri: Uri,
        folderName: String
    ): String? = withContext(Dispatchers.IO) {
        runCatching {
            val destDir = File(context.filesDir, "destiny_media/$folderName").apply { mkdirs() }
            val destFile = File(destDir, "photo_${System.currentTimeMillis()}.jpg")
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                destFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext null
            Uri.fromFile(destFile).toString()
        }.getOrNull()
    }

    fun deleteTempFile(file: File?) {
        runCatching {
            if (file != null && file.exists()) {
                file.delete()
            }
        }
    }
}

/**
 * Isolated local photo attachment storage per feature key (expenses, trips, history, profile, chat)
 * so existing repositories and math remain completely unmodified.
 */
object DestinyMediaAttachments {
    private const val PREFS_NAME = "destiny_feature_media"

    fun getPhotos(context: Context, featureKey: String): List<String> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString("photos_$featureKey", null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                arr.optString(i).takeIf { it.isNotBlank() }
            }
        }.getOrDefault(emptyList())
    }

    fun addPhoto(context: Context, featureKey: String, uriString: String): List<String> {
        val updated = (listOf(uriString) + getPhotos(context, featureKey)).distinct().take(20)
        val arr = JSONArray().apply { updated.forEach { put(it) } }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString("photos_$featureKey", arr.toString())
            .apply()
        return updated
    }

    fun getSinglePhoto(context: Context, key: String): String? =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString("single_$key", null)?.takeIf { it.isNotBlank() }

    fun setSinglePhoto(context: Context, key: String, uriString: String?) {
        val editor = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
        if (uriString.isNullOrBlank()) editor.remove("single_$key") else editor.putString("single_$key", uriString)
        editor.apply()
    }
}

enum class PendingMediaAction {
    CAMERA,
    GALLERY
}

class DestinyPhotoPickerState(
    val permissionManager: PermissionManager,
    val requestTakePhoto: () -> Unit,
    val requestChooseGallery: () -> Unit,
    val isCameraPhotosEnabled: () -> Boolean,
    val isPhotoAccessRevoked: () -> Boolean,
    val enableCameraPhotosInApp: () -> Unit
)

/**
 * Stateful Compose controller wiring ModalBottomSheet explanations -> system Photo Picker or
 * TakePicture -> permanent app-storage save -> temp file cleanup -> ON_RESUME permission refresh.
 */
@Composable
fun rememberDestinyPhotoController(
    storageFolder: String,
    onPhotoSaved: (String) -> Unit
): DestinyPhotoPickerState {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current
    val permissionManager = remember(context) { PermissionManager.getInstance(context) }

    var activeSheetAction by remember { mutableStateOf<PendingMediaAction?>(null) }
    var denialStateForSheet by remember { mutableStateOf(PermissionDenialState.GRANTED) }
    var tempCameraFile by remember { mutableStateOf<File?>(null) }
    var tempCameraUri by remember { mutableStateOf<Uri?>(null) }
    var currentPrefs by remember { mutableStateOf(permissionManager.uiState.value) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                permissionManager.refreshPermissions()
                currentPrefs = permissionManager.uiState.value
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val takePictureLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        val fileToDelete = tempCameraFile
        val captured = tempCameraUri
        if (success && captured != null) {
            scope.launch {
                val stored = GalleryPicker.saveUriToAppStorage(context, captured, storageFolder)
                GalleryPicker.deleteTempFile(fileToDelete)
                tempCameraFile = null
                tempCameraUri = null
                if (!stored.isNullOrBlank()) {
                    onPhotoSaved(stored)
                }
            }
        } else {
            GalleryPicker.deleteTempFile(fileToDelete)
            tempCameraFile = null
            tempCameraUri = null
        }
    }

    val pickVisualMediaLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val stored = GalleryPicker.saveUriToAppStorage(context, uri, storageFolder)
                if (!stored.isNullOrBlank()) {
                    onPhotoSaved(stored)
                }
            }
        }
    }

    val legacyStoragePermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        scope.launch {
            permissionManager.privacyPreferences.markPermissionRequested(DestinyPermissionType.PHOTO_LEGACY)
            permissionManager.refreshPermissions()
            currentPrefs = permissionManager.uiState.value
            if (granted) {
                activeSheetAction = null
                pickVisualMediaLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            } else {
                denialStateForSheet = permissionManager.getDenialState(
                    context,
                    DestinyPermissionType.PHOTO_LEGACY
                )
                activeSheetAction = PendingMediaAction.GALLERY
            }
        }
    }

    fun launchSystemCamera() {
        val (file, uri) = GalleryPicker.createTempCameraFile(context)
        tempCameraFile = file
        tempCameraUri = uri
        takePictureLauncher.launch(uri)
    }

    fun launchGalleryAfterExplanation() {
        if (!GalleryPicker.requiresLegacyStoragePermission() ||
            permissionManager.uiState.value.photoAccessAvailable
        ) {
            activeSheetAction = null
            pickVisualMediaLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        } else {
            val state = permissionManager.getDenialState(context, DestinyPermissionType.PHOTO_LEGACY)
            if (state == PermissionDenialState.PERMANENTLY_DENIED) {
                denialStateForSheet = state
            } else {
                legacyStoragePermissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
            }
        }
    }

    activeSheetAction?.let { pending ->
        CameraPermissionSheet(
            action = pending,
            denialState = denialStateForSheet,
            onDismiss = { activeSheetAction = null },
            onProceed = {
                if (pending == PendingMediaAction.CAMERA) {
                    activeSheetAction = null
                    launchSystemCamera()
                } else {
                    launchGalleryAfterExplanation()
                }
            },
            onOpenSettings = {
                activeSheetAction = null
                PermissionManager.openAppDetailsSettings(context)
            }
        )
    }

    return remember(permissionManager) {
        DestinyPhotoPickerState(
            permissionManager = permissionManager,
            requestTakePhoto = {
                permissionManager.refreshPermissions()
                val latest = permissionManager.uiState.value
                if (latest.preferences.cameraPhotosEnabled) {
                    denialStateForSheet = PermissionDenialState.NOT_REQUESTED
                    activeSheetAction = PendingMediaAction.CAMERA
                }
            },
            requestChooseGallery = {
                permissionManager.refreshPermissions()
                val latest = permissionManager.uiState.value
                if (latest.preferences.cameraPhotosEnabled) {
                    denialStateForSheet = if (GalleryPicker.requiresLegacyStoragePermission()) {
                        permissionManager.getDenialState(context, DestinyPermissionType.PHOTO_LEGACY)
                    } else {
                        PermissionDenialState.GRANTED
                    }
                    activeSheetAction = PendingMediaAction.GALLERY
                }
            },
            isCameraPhotosEnabled = { permissionManager.uiState.value.preferences.cameraPhotosEnabled },
            isPhotoAccessRevoked = {
                GalleryPicker.requiresLegacyStoragePermission() &&
                    permissionManager.getDenialState(context, DestinyPermissionType.PHOTO_LEGACY) ==
                    PermissionDenialState.PERMANENTLY_DENIED
            },
            enableCameraPhotosInApp = {
                scope.launch {
                    permissionManager.privacyPreferences.setCameraPhotosEnabled(true)
                    permissionManager.refreshPermissions()
                }
            }
        )
    }
}
