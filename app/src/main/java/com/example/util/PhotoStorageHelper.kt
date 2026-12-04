package com.example.util

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

object PhotoStorageHelper {
    private const val PHOTOS_DIR = "device_photos"

    fun createCameraPhotoDestination(context: Context): Pair<File, Uri> {
        val dir = File(context.filesDir, PHOTOS_DIR).apply { mkdirs() }
        val file = File(dir, "cam_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}.jpg")
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        return file to uri
    }

    suspend fun copyPickedPhotoToInternalStorage(
        context: Context,
        sourceUri: Uri
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.filesDir, PHOTOS_DIR).apply { mkdirs() }
            val destFile = File(
                dir,
                "gal_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}.jpg"
            )
            val inputStream = context.contentResolver.openInputStream(sourceUri)
                ?: throw IllegalStateException("No se pudo abrir la imagen seleccionada.")
            inputStream.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                    output.flush()
                }
            }
            if (destFile.length() <= 0L) {
                destFile.delete()
                throw IllegalStateException("La imagen seleccionada está vacía.")
            }
            destFile.absolutePath
        }
    }

    fun deletePhotoIfExists(path: String) {
        runCatching {
            val file = File(path)
            if (file.exists()) {
                file.delete()
            }
        }
    }
}
