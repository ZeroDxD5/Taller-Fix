package com.example.ai

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.example.model.OfflineModelCatalog
import com.google.mediapipe.tasks.genai.llminference.LlmInference
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

data class LocalModelFileInfo(
    val fileName: String,
    val absolutePath: String,
    val sizeBytes: Long
)

interface LocalOfflineLlmEngine {
    suspend fun generate(modelPath: String, prompt: String): Result<String>
    fun close()
}

class MediaPipeOfflineLlmClient(
    context: Context,
    private val downloadHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()
) : LocalOfflineLlmEngine {

    private val appContext = context.applicationContext
    private val inferenceMutex = Mutex()
    private var loadedModelPath: String? = null
    private var llmInference: LlmInference? = null

    private fun modelsDir(): File {
        val dir = File(appContext.filesDir, "ai_models")
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }

    override suspend fun generate(modelPath: String, prompt: String): Result<String> =
        withContext(Dispatchers.IO) {
            val cleanPath = modelPath.trim()
            if (cleanPath.isBlank()) {
                return@withContext Result.failure(
                    IllegalStateException("No hay ningún modelo offline .task / .bin configurado. Descárgalo o selecciónalo en Ajustes > Inteligencia Artificial.")
                )
            }
            val modelFile = File(cleanPath)
            if (!modelFile.exists() || !modelFile.isFile || modelFile.length() <= 0L) {
                return@withContext Result.failure(
                    IllegalStateException("El archivo del modelo offline no existe o está vacío. Vuelve a descargarlo o seleccionarlo en Ajustes.")
                )
            }

            inferenceMutex.withLock {
                runCatching {
                    if (llmInference == null || loadedModelPath != cleanPath) {
                        runCatching { llmInference?.close() }
                        llmInference = null
                        loadedModelPath = null

                        val options = LlmInference.LlmInferenceOptions.builder()
                            .setModelPath(cleanPath)
                            .setMaxTokens(1024)
                            .build()
                        llmInference = LlmInference.createFromOptions(appContext, options)
                        loadedModelPath = cleanPath
                    }

                    val engine = llmInference
                        ?: throw IllegalStateException("No se pudo inicializar el motor MediaPipe GenAI.")
                    val response = engine.generateResponse(prompt).orEmpty().trim()
                    if (response.isBlank()) {
                        throw IllegalStateException("El modelo offline no generó texto para esta consulta.")
                    }
                    response
                }
            }
        }

    override fun close() {
        runCatching { llmInference?.close() }
        llmInference = null
        loadedModelPath = null
    }

    suspend fun importModelFromUri(uri: Uri): Result<LocalModelFileInfo> =
        withContext(Dispatchers.IO) {
            runCatching {
                val rawName = resolveDisplayName(uri) ?: "modelo_tallerfix.task"
                if (!OfflineModelCatalog.isSupportedModelFileName(rawName)) {
                    throw IllegalArgumentException("El archivo debe tener extensión .task o .bin compatible con MediaPipe GenAI.")
                }
                val safeName = sanitizeFileName(rawName)
                val destFile = File(modelsDir(), safeName)
                val tempFile = File(modelsDir(), "$safeName.importing")
                if (tempFile.exists()) tempFile.delete()

                appContext.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(tempFile).use { output ->
                        val buffer = ByteArray(64 * 1024)
                        while (true) {
                            val read = input.read(buffer)
                            if (read <= 0) break
                            output.write(buffer, 0, read)
                        }
                        output.flush()
                    }
                } ?: throw IllegalStateException("No se pudo abrir el archivo seleccionado.")

                if (tempFile.length() <= 0L) {
                    tempFile.delete()
                    throw IllegalStateException("El archivo seleccionado está vacío.")
                }

                if (destFile.exists()) {
                    if (loadedModelPath == destFile.absolutePath) {
                        close()
                    }
                    destFile.delete()
                }
                if (!tempFile.renameTo(destFile)) {
                    tempFile.copyTo(destFile, overwrite = true)
                    tempFile.delete()
                }

                LocalModelFileInfo(
                    fileName = destFile.name,
                    absolutePath = destFile.absolutePath,
                    sizeBytes = destFile.length()
                )
            }
        }

    suspend fun downloadModel(
        downloadUrl: String,
        preferredFileName: String,
        onProgress: (percent: Int, downloadedBytes: Long, totalBytes: Long) -> Unit
    ): Result<LocalModelFileInfo> = withContext(Dispatchers.IO) {
        val cleanUrl = downloadUrl.trim()
        if (!cleanUrl.startsWith("http://", ignoreCase = true) &&
            !cleanUrl.startsWith("https://", ignoreCase = true)
        ) {
            return@withContext Result.failure(
                IllegalArgumentException("Ingresa una URL válida (https://...) del archivo .task o .bin.")
            )
        }

        val urlFileName = Uri.parse(cleanUrl).lastPathSegment?.takeIf { it.isNotBlank() }
        val resolvedName = sanitizeFileName(
            when {
                OfflineModelCatalog.isSupportedModelFileName(preferredFileName) -> preferredFileName
                urlFileName != null && OfflineModelCatalog.isSupportedModelFileName(urlFileName) -> urlFileName
                else -> OfflineModelCatalog.DEFAULT_FILE_NAME
            }
        )

        val destFile = File(modelsDir(), resolvedName)
        val tempFile = File(modelsDir(), "$resolvedName.part")
        if (tempFile.exists()) tempFile.delete()

        try {
            val request = Request.Builder().url(cleanUrl).get().build()
            downloadHttpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IllegalStateException(
                        "Error HTTP ${response.code} al descargar el modelo. Verifica la URL o tu conexión."
                    )
                }
                val body = response.body
                    ?: throw IllegalStateException("El servidor devolvió una respuesta vacía.")
                val totalBytes = body.contentLength()
                var downloadedBytes = 0L
                var lastReportedPercent = -1

                body.byteStream().use { input ->
                    FileOutputStream(tempFile).use { output ->
                        val buffer = ByteArray(64 * 1024)
                        while (true) {
                            val read = input.read(buffer)
                            if (read <= 0) break
                            output.write(buffer, 0, read)
                            downloadedBytes += read
                            val percent = if (totalBytes > 0L) {
                                ((downloadedBytes * 100L) / totalBytes).toInt().coerceIn(0, 100)
                            } else {
                                -1
                            }
                            if (percent != lastReportedPercent || downloadedBytes % (1024L * 1024L) < 64L * 1024L) {
                                lastReportedPercent = percent
                                onProgress(percent.coerceAtLeast(0), downloadedBytes, totalBytes)
                            }
                        }
                        output.flush()
                    }
                }

                if (tempFile.length() <= 1024L) {
                    tempFile.delete()
                    throw IllegalStateException("El archivo descargado es inválido o demasiado pequeño.")
                }

                if (destFile.exists()) {
                    if (loadedModelPath == destFile.absolutePath) {
                        close()
                    }
                    destFile.delete()
                }
                if (!tempFile.renameTo(destFile)) {
                    tempFile.copyTo(destFile, overwrite = true)
                    tempFile.delete()
                }

                Result.success(
                    LocalModelFileInfo(
                        fileName = destFile.name,
                        absolutePath = destFile.absolutePath,
                        sizeBytes = destFile.length()
                    )
                )
            }
        } catch (ce: CancellationException) {
            tempFile.delete()
            throw ce
        } catch (t: Throwable) {
            tempFile.delete()
            Result.failure(t)
        }
    }

    fun deleteModelFile(modelPath: String): Boolean {
        val cleanPath = modelPath.trim()
        if (cleanPath.isBlank()) return false
        if (loadedModelPath == cleanPath) {
            close()
        }
        val file = File(cleanPath)
        return if (file.exists()) file.delete() else false
    }

    private fun resolveDisplayName(uri: Uri): String? {
        runCatching {
            appContext.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) {
                        val name = cursor.getString(idx)
                        if (!name.isNullOrBlank()) return name
                    }
                }
            }
        }
        return uri.lastPathSegment
    }

    private fun sanitizeFileName(raw: String): String {
        val clean = raw.trim().replace(Regex("[^A-Za-z0-9._-]"), "_")
        return clean.ifBlank { OfflineModelCatalog.DEFAULT_FILE_NAME }
    }
}
