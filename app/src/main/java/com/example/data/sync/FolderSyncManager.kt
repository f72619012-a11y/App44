package com.example.data.sync

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import com.example.data.local.LookDao
import com.example.data.local.LookEntity
import com.example.data.model.LookSource
import com.example.data.storage.PhotoStorageManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class SyncResult(
    val importedCount: Int,
    val folderAccessible: Boolean,
)

class FolderSyncManager(
    private val context: Context,
    private val lookDao: LookDao,
    private val photoStorageManager: PhotoStorageManager,
) {

    fun persistReadPermission(treeUri: Uri): String {
        runCatching {
            context.contentResolver.takePersistableUriPermission(
                treeUri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION,
            )
        }
        return resolveFolderDisplayName(treeUri)
    }

    fun releasePermission(treeUriString: String?) {
        if (treeUriString.isNullOrBlank()) return
        runCatching {
            context.contentResolver.releasePersistableUriPermission(
                Uri.parse(treeUriString),
                Intent.FLAG_GRANT_READ_URI_PERMISSION,
            )
        }
    }

    fun resolveFolderDisplayName(treeUri: Uri): String {
        val docId = runCatching { DocumentsContract.getTreeDocumentId(treeUri) }.getOrNull()
        val segment = docId?.substringAfter(':', docId)?.substringAfterLast('/')
        return if (!segment.isNullOrBlank()) segment else "Camera Folder"
    }

    suspend fun syncLinkedFolder(
        treeUriString: String,
        defaultCategoryKey: String,
    ): SyncResult = withContext(Dispatchers.IO) {
        val treeUri = runCatching { Uri.parse(treeUriString) }.getOrNull()
            ?: return@withContext SyncResult(importedCount = 0, folderAccessible = false)

        val childrenUri = runCatching {
            DocumentsContract.buildChildDocumentsUriUsingTree(
                treeUri,
                DocumentsContract.getTreeDocumentId(treeUri),
            )
        }.getOrNull() ?: return@withContext SyncResult(importedCount = 0, folderAccessible = false)

        val existingSyncedUris = lookDao.getSyncedDocumentUris().toHashSet()
        val newlyImported = mutableListOf<LookEntity>()

        val projection = arrayOf(
            DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            DocumentsContract.Document.COLUMN_MIME_TYPE,
            DocumentsContract.Document.COLUMN_LAST_MODIFIED,
        )

        val queryOk = runCatching {
            context.contentResolver.query(childrenUri, projection, null, null, null)?.use { cursor ->
                val idIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
                val nameIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                val mimeIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_MIME_TYPE)
                val modIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_LAST_MODIFIED)

                while (cursor.moveToNext()) {
                    val docId = if (idIdx >= 0) cursor.getString(idIdx) else continue
                    val mime = if (mimeIdx >= 0) cursor.getString(mimeIdx) else null
                    if (mime == null || !mime.startsWith("image/")) continue

                    val docUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
                    val docUriString = docUri.toString()
                    if (docUriString in existingSyncedUris) continue

                    val displayName = if (nameIdx >= 0) cursor.getString(nameIdx).orEmpty() else ""
                    val lastModified = if (modIdx >= 0 && !cursor.isNull(modIdx)) {
                        cursor.getLong(modIdx)
                    } else {
                        System.currentTimeMillis()
                    }

                    val localPath = photoStorageManager.importFromUri(docUri) ?: continue
                    val cleanTitle = displayName
                        .substringBeforeLast('.')
                        .replace('_', ' ')
                        .replace('-', ' ')
                        .trim()
                        .take(40)
                        .ifBlank { "Studio Look" }

                    newlyImported.add(
                        LookEntity(
                            title = cleanTitle,
                            categoryKey = defaultCategoryKey,
                            notes = "",
                            localFilePath = localPath,
                            sourceDocumentUri = docUriString,
                            sourceType = LookSource.AUTO_SYNC.storageKey,
                            createdAtMillis = lastModified,
                        ),
                    )
                }
            }
        }.isSuccess

        if (!queryOk) {
            return@withContext SyncResult(importedCount = 0, folderAccessible = false)
        }

        if (newlyImported.isNotEmpty()) {
            lookDao.insertLooks(newlyImported)
        }

        SyncResult(importedCount = newlyImported.size, folderAccessible = true)
    }
}
