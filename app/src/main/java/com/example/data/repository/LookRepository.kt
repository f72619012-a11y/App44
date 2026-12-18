package com.example.data.repository

import android.net.Uri
import com.example.data.local.LookDao
import com.example.data.local.LookEntity
import com.example.data.model.LookSource
import com.example.data.preferences.StudioPreferences
import com.example.data.preferences.StudioSettings
import com.example.data.storage.PhotoStorageManager
import com.example.data.sync.FolderSyncManager
import com.example.data.sync.SyncResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LookRepository(
    private val lookDao: LookDao,
    private val studioPreferences: StudioPreferences,
    private val photoStorageManager: PhotoStorageManager,
    private val folderSyncManager: FolderSyncManager,
) {
    val allLooks: Flow<List<LookEntity>> = lookDao.observeAllLooks()
    val studioSettings: Flow<StudioSettings> = studioPreferences.settingsFlow

    fun observeLook(id: Long): Flow<LookEntity?> = lookDao.observeLookById(id)

    fun createCameraTarget(): Pair<Uri, File> = photoStorageManager.createTempCameraCaptureTarget()

    fun getShareableUri(localFilePath: String): Uri? =
        photoStorageManager.createShareableUri(localFilePath)

    suspend fun saveCapturedLook(
        tempFile: File,
        categoryKey: String,
        defaultTitlePrefix: String,
    ): Long? {
        val localPath = photoStorageManager.commitCapturedPhoto(tempFile) ?: return null
        val timestamp = System.currentTimeMillis()
        val timeLabel = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(Date(timestamp))
        return lookDao.insertLook(
            LookEntity(
                title = "$defaultTitlePrefix • $timeLabel",
                categoryKey = categoryKey,
                localFilePath = localPath,
                sourceType = LookSource.CAMERA.storageKey,
                createdAtMillis = timestamp,
            ),
        )
    }

    suspend fun importGalleryUris(
        uris: List<Uri>,
        categoryKey: String,
        defaultTitlePrefix: String,
    ): Int {
        val timestampBase = System.currentTimeMillis()
        val importedLooks = uris.mapIndexedNotNull { index, uri ->
            val localPath = photoStorageManager.importFromUri(uri) ?: return@mapIndexedNotNull null
            val ts = timestampBase - index
            val dateLabel = SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(ts))
            LookEntity(
                title = "$defaultTitlePrefix • $dateLabel",
                categoryKey = categoryKey,
                localFilePath = localPath,
                sourceType = LookSource.GALLERY.storageKey,
                createdAtMillis = ts,
            )
        }
        if (importedLooks.isNotEmpty()) {
            lookDao.insertLooks(importedLooks)
        }
        return importedLooks.size
    }

    suspend fun linkAndSyncFolder(treeUri: Uri): SyncResult {
        val label = folderSyncManager.persistReadPermission(treeUri)
        val uriString = treeUri.toString()
        studioPreferences.setLinkedFolder(uriString, label)
        val settings = studioPreferences.settingsFlow.first()
        val result = folderSyncManager.syncLinkedFolder(uriString, settings.defaultCategoryKey)
        if (result.folderAccessible) {
            studioPreferences.setLastSyncedMillis(System.currentTimeMillis())
        }
        return result
    }

    suspend fun syncLinkedFolderIfConfigured(): SyncResult {
        val settings = studioPreferences.settingsFlow.first()
        val folderUri = settings.linkedFolderUri
            ?: return SyncResult(importedCount = 0, folderAccessible = false)
        val result = folderSyncManager.syncLinkedFolder(folderUri, settings.defaultCategoryKey)
        if (result.folderAccessible) {
            studioPreferences.setLastSyncedMillis(System.currentTimeMillis())
        }
        return result
    }

    suspend fun unlinkFolder() {
        val settings = studioPreferences.settingsFlow.first()
        folderSyncManager.releasePermission(settings.linkedFolderUri)
        studioPreferences.setLinkedFolder(null, null)
    }

    suspend fun updateLook(look: LookEntity) {
        lookDao.updateLook(look)
    }

    suspend fun setFavorite(id: Long, favorite: Boolean) {
        lookDao.setFavorite(id, favorite)
    }

    suspend fun setClientLiked(id: Long, liked: Boolean) {
        lookDao.setClientLiked(id, liked)
    }

    suspend fun deleteLook(look: LookEntity) {
        lookDao.deleteLookById(look.id)
        photoStorageManager.deleteLookFile(look.localFilePath)
    }

    suspend fun setStudioName(name: String) = studioPreferences.setStudioName(name)
    suspend fun setLanguageCode(code: String) = studioPreferences.setLanguageCode(code)
    suspend fun setAutoSyncOnOpen(enabled: Boolean) = studioPreferences.setAutoSyncOnOpen(enabled)
    suspend fun setDefaultCategory(categoryKey: String) = studioPreferences.setDefaultCategory(categoryKey)
    suspend fun setRequireShowcasePin(required: Boolean) = studioPreferences.setRequireShowcasePin(required)
    suspend fun setShowcasePin(pin: String) = studioPreferences.setShowcasePin(pin)
}
