package com.viznu.destiny.permissions

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.platform.LocalLifecycleOwner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.UUID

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

    suspend fun encodeImageForChat(context: Context, sourceUriString: String): String? =
        withContext(Dispatchers.IO) {
            runCatching {
                val uri = Uri.parse(sourceUriString)
                val optsBounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, optsBounds)
                }
                val maxSide = maxOf(optsBounds.outWidth, optsBounds.outHeight)
                var sample = 1
                while (maxSide / sample > 960) {
                    sample *= 2
                }
                val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
                val bmp = context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, decodeOpts)
                } ?: return@withContext null

                val scale = if (maxOf(bmp.width, bmp.height) > 720) {
                    720f / maxOf(bmp.width, bmp.height).toFloat()
                } else {
                    1f
                }
                val targetW = (bmp.width * scale).toInt().coerceAtLeast(1)
                val targetH = (bmp.height * scale).toInt().coerceAtLeast(1)
                val scaled = if (scale < 1f) {
                    Bitmap.createScaledBitmap(bmp, targetW, targetH, true).also {
                        if (it !== bmp) bmp.recycle()
                    }
                } else {
                    bmp
                }

                val out = ByteArrayOutputStream()
                scaled.compress(Bitmap.CompressFormat.JPEG, 72, out)
                scaled.recycle()
                "data:image/jpeg;base64," + Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
            }.getOrNull()
        }

    fun decodeChatImageModel(imageUrl: String): Any {
        if (imageUrl.startsWith("data:image", ignoreCase = true) && imageUrl.contains("base64,")) {
            val base64Part = imageUrl.substringAfter("base64,")
            val decoded = runCatching { Base64.decode(base64Part, Base64.DEFAULT) }.getOrNull()
            if (decoded != null && decoded.isNotEmpty()) return decoded
        }
        return imageUrl
    }
}

data class BillsCollectionItem(
    val id: String,
    val imageUri: String,
    val tripName: String,
    val source: String,
    val createdAtMillis: Long
)

/**
 * Persistent store for photos captured via chat camera & stored as a removable collection on Bills & Records.
 */
object BillsCollectionStore {
    private const val PREFS_NAME = "destiny_bills_collection"
    private const val KEY_JSON = "collection_json"

    fun getItems(context: Context): List<BillsCollectionItem> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_JSON, "[]") ?: "[]"
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { idx ->
                val obj = arr.optJSONObject(idx) ?: return@mapNotNull null
                val id = obj.optString("id")
                val imageUri = obj.optString("imageUri")
                if (id.isBlank() || imageUri.isBlank()) return@mapNotNull null
                BillsCollectionItem(
                    id = id,
                    imageUri = imageUri,
                    tripName = obj.optString("tripName").ifBlank { "Destiny Trip" },
                    source = obj.optString("source").ifBlank { "Chat Camera" },
                    createdAtMillis = obj.optLong("createdAtMillis", 0L)
                )
            }
        }.getOrDefault(emptyList())
    }

    suspend fun saveCameraCaptureToCollection(
        context: Context,
        sourceUriString: String,
        tripName: String,
        source: String = "Chat Camera"
    ): BillsCollectionItem? {
        val copiedUri = GalleryPicker.saveUriToAppStorage(
            context = context,
            sourceUri = Uri.parse(sourceUriString),
            folderName = "bills_collection"
        ) ?: sourceUriString
        val item = BillsCollectionItem(
            id = "col_${UUID.randomUUID().toString().take(8)}",
            imageUri = copiedUri,
            tripName = tripName.ifBlank { "Destiny Trip" },
            source = source,
            createdAtMillis = System.currentTimeMillis()
        )
        val updated = listOf(item) + getItems(context)
        persistItems(context, updated)
        return item
    }

    fun removeItem(context: Context, itemId: String): List<BillsCollectionItem> {
        val current = getItems(context)
        val removed = current.find { it.id == itemId }
        val updated = current.filter { it.id != itemId }
        persistItems(context, updated)
        if (removed != null && removed.imageUri.startsWith("file://")) {
            val path = Uri.parse(removed.imageUri).path
            if (!path.isNullOrBlank() && path.contains("bills_collection")) {
                runCatching { File(path).delete() }
            }
        }
        return updated
    }

    private fun persistItems(context: Context, items: List<BillsCollectionItem>) {
        val arr = JSONArray()
        items.forEach { item ->
            arr.put(
                JSONObject()
                    .put("id", item.id)
                    .put("imageUri", item.imageUri)
                    .put("tripName", item.tripName)
                    .put("source", item.source)
                    .put("createdAtMillis", item.createdAtMillis)
            )
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_JSON, arr.toString())
            .apply()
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
    val requestTakePhotoDirect: () -> Unit = requestTakePhoto,
    val requestChooseGalleryDirect: () -> Unit = requestChooseGallery,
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
    onCameraPhotoSaved: ((String) -> Unit)? = null,
    onPhotoSaved: (String) -> Unit
): DestinyPhotoPickerState {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current
    val permissionManager = remember(context) { PermissionManager.getInstance(context) }

    val latestOnPhotoSaved by rememberUpdatedState(onPhotoSaved)
    val latestOnCameraPhotoSaved by rememberUpdatedState(onCameraPhotoSaved)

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
                    latestOnCameraPhotoSaved?.invoke(stored) ?: latestOnPhotoSaved(stored)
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
                    latestOnPhotoSaved(stored)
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
        runCatching {
            val (file, uri) = GalleryPicker.createTempCameraFile(context)
            tempCameraFile = file
            tempCameraUri = uri
            takePictureLauncher.launch(uri)
        }.onFailure {
            GalleryPicker.deleteTempFile(tempCameraFile)
            tempCameraFile = null
            tempCameraUri = null
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        scope.launch {
            permissionManager.privacyPreferences.markPermissionRequested(DestinyPermissionType.CAMERA)
            permissionManager.refreshPermissions()
            currentPrefs = permissionManager.uiState.value
            if (granted) {
                activeSheetAction = null
                launchSystemCamera()
            } else {
                denialStateForSheet = permissionManager.getDenialState(
                    context,
                    DestinyPermissionType.CAMERA
                )
                activeSheetAction = PendingMediaAction.CAMERA
            }
        }
    }

    fun hasCameraPermission(): Boolean =
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED

    fun ensureCameraThenLaunch() {
        if (hasCameraPermission()) {
            activeSheetAction = null
            launchSystemCamera()
        } else {
            val state = permissionManager.getDenialState(context, DestinyPermissionType.CAMERA)
            if (state == PermissionDenialState.PERMANENTLY_DENIED) {
                denialStateForSheet = state
                activeSheetAction = PendingMediaAction.CAMERA
            } else {
                activeSheetAction = null
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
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
                    ensureCameraThenLaunch()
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
                    if (hasCameraPermission()) {
                        launchSystemCamera()
                    } else {
                        denialStateForSheet = permissionManager.getDenialState(
                            context,
                            DestinyPermissionType.CAMERA
                        )
                        activeSheetAction = PendingMediaAction.CAMERA
                    }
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
            requestTakePhotoDirect = {
                permissionManager.refreshPermissions()
                val latest = permissionManager.uiState.value
                if (latest.preferences.cameraPhotosEnabled) {
                    ensureCameraThenLaunch()
                }
            },
            requestChooseGalleryDirect = {
                permissionManager.refreshPermissions()
                val latest = permissionManager.uiState.value
                if (latest.preferences.cameraPhotosEnabled) {
                    if (!GalleryPicker.requiresLegacyStoragePermission() || latest.photoAccessAvailable) {
                        pickVisualMediaLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    } else {
                        denialStateForSheet = permissionManager.getDenialState(context, DestinyPermissionType.PHOTO_LEGACY)
                        activeSheetAction = PendingMediaAction.GALLERY
                    }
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
