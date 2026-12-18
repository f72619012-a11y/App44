package com.example.data.storage

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

class PhotoStorageManager(private val context: Context) {

    private val looksDir: File
        get() = File(context.filesDir, "looks").apply { mkdirs() }

    private val tempCameraDir: File
        get() = File(context.cacheDir, "camera_temp").apply { mkdirs() }

    fun createTempCameraCaptureTarget(): Pair<Uri, File> {
        val tempFile = File(tempCameraDir, "capture_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            tempFile,
        )
        return uri to tempFile
    }

    suspend fun commitCapturedPhoto(tempFile: File): String? = withContext(Dispatchers.IO) {
        if (!tempFile.exists() || tempFile.length() == 0L) {
            tempFile.delete()
            return@withContext null
        }
        val destFile = File(looksDir, "look_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}.jpg")
        tempFile.inputStream().use { input ->
            destFile.outputStream().use { output ->
                input.copyTo(output)
            }
        }
        tempFile.delete()
        saveCopyToPublicGallery(destFile)
        destFile.absolutePath
    }

    suspend fun importFromUri(sourceUri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val destFile = File(looksDir, "look_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}.jpg")
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                destFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext null

            if (destFile.length() == 0L) {
                destFile.delete()
                return@withContext null
            }
            destFile.absolutePath
        }.getOrNull()
    }

    fun createShareableUri(localFilePath: String): Uri? {
        val file = File(localFilePath)
        if (!file.exists()) return null
        return runCatching {
            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file,
            )
        }.getOrNull()
    }

    fun deleteLookFile(localFilePath: String) {
        runCatching {
            val file = File(localFilePath)
            if (file.exists()) {
                file.delete()
            }
        }
    }

    private fun saveCopyToPublicGallery(sourceFile: File) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return
        runCatching {
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, sourceFile.name)
                put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/GlamBook")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
            val resolver = context.contentResolver
            val itemUri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return
            resolver.openOutputStream(itemUri)?.use { output ->
                sourceFile.inputStream().use { input ->
                    input.copyTo(output)
                }
            }
            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)
            resolver.update(itemUri, values, null, null)
        }
    }
}
