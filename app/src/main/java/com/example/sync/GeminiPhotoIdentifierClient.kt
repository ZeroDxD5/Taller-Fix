package com.example.sync

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import com.example.model.AiModelCandidate
import com.example.model.GeminiModelDiscoveryHelper
import com.example.model.GeminiModelIdentifierPrompt
import com.example.model.GeminiModelPhotoParser
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import java.io.ByteArrayOutputStream
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

sealed interface GeminiPhotoIdentifyResult {
    data class Success(val candidates: List<AiModelCandidate>) : GeminiPhotoIdentifyResult
    data class Failure(val message: String, val isAuthOrKeyError: Boolean = false) : GeminiPhotoIdentifyResult
}

sealed interface GeminiTextGenerateResult {
    data class Success(val text: String, val modelId: String) : GeminiTextGenerateResult
    data class Failure(val message: String, val isAuthOrKeyError: Boolean = false) : GeminiTextGenerateResult
}

@JsonClass(generateAdapter = true)
internal data class GeminiInlineDataDto(
    val mime_type: String = "image/jpeg",
    val data: String = ""
)

@JsonClass(generateAdapter = true)
internal data class GeminiPartRequestDto(
    val text: String? = null,
    val inline_data: GeminiInlineDataDto? = null
)

@JsonClass(generateAdapter = true)
internal data class GeminiContentRequestDto(
    val parts: List<GeminiPartRequestDto> = emptyList()
)

@JsonClass(generateAdapter = true)
internal data class GeminiGenerationConfigDto(
    val responseMimeType: String = "application/json",
    val temperature: Double = 0.2
)

@JsonClass(generateAdapter = true)
internal data class GeminiGenerateRequestDto(
    val contents: List<GeminiContentRequestDto> = emptyList(),
    val generationConfig: GeminiGenerationConfigDto = GeminiGenerationConfigDto()
)

@JsonClass(generateAdapter = true)
internal data class GeminiPartResponseDto(
    val text: String? = null
)

@JsonClass(generateAdapter = true)
internal data class GeminiContentResponseDto(
    val parts: List<GeminiPartResponseDto>? = null
)

@JsonClass(generateAdapter = true)
internal data class GeminiResponseCandidateDto(
    val content: GeminiContentResponseDto? = null
)

@JsonClass(generateAdapter = true)
internal data class GeminiErrorDetailDto(
    val message: String? = null
)

@JsonClass(generateAdapter = true)
internal data class GeminiGenerateResponseDto(
    val candidates: List<GeminiResponseCandidateDto>? = null,
    val error: GeminiErrorDetailDto? = null
)

class GeminiPhotoIdentifierClient(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(40, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build(),
    private val moshi: Moshi = Moshi.Builder().build()
) {
    private val requestAdapter = moshi.adapter(GeminiGenerateRequestDto::class.java)
    private val responseAdapter = moshi.adapter(GeminiGenerateResponseDto::class.java)

    suspend fun identifyFromUri(
        context: Context,
        imageUri: Uri,
        apiKey: String
    ): GeminiPhotoIdentifyResult = withContext(Dispatchers.IO) {
        val cleanKey = apiKey.trim()
        if (cleanKey.isBlank()) {
            return@withContext GeminiPhotoIdentifyResult.Failure(
                message = "Falta configurar tu API Key de Gemini en Ajustes.",
                isAuthOrKeyError = true
            )
        }

        val base64Jpeg = compressUriToJpegBase64(context, imageUri)
            ?: return@withContext GeminiPhotoIdentifyResult.Failure(
                message = "No se pudo leer o comprimir la imagen seleccionada."
            )

        identifyFromBase64Jpeg(base64Jpeg = base64Jpeg, apiKey = cleanKey)
    }

    private sealed interface DiscoveryOutcome {
        data class Models(val orderedModelIds: List<String>) : DiscoveryOutcome
        data class ImmediateFailure(val failure: GeminiPhotoIdentifyResult.Failure) : DiscoveryOutcome
    }

    private fun discoverActiveVisionModels(
        cleanKey: String,
        listModelsEndpointOverride: String? = null
    ): DiscoveryOutcome {
        val listUrl = listModelsEndpointOverride ?: GeminiModelDiscoveryHelper.buildListModelsUrl(cleanKey)
        val request = Request.Builder().url(listUrl).get().build()
        return runCatching {
            client.newCall(request).execute().use { response ->
                val rawBody = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val parsedErr = runCatching { responseAdapter.fromJson(rawBody) }.getOrNull()
                    val apiErr = parsedErr?.error?.message?.takeIf { it.isNotBlank() }
                        ?: "Error HTTP ${response.code}"
                    if (response.code == 400 || response.code == 401 || response.code == 403) {
                        return@use DiscoveryOutcome.ImmediateFailure(
                            GeminiPhotoIdentifyResult.Failure(
                                message = "API Key de Gemini inválida o sin permisos ($apiErr). Verifícala en Ajustes.",
                                isAuthOrKeyError = true
                            )
                        )
                    }
                    if (response.code == 429) {
                        return@use DiscoveryOutcome.ImmediateFailure(
                            GeminiPhotoIdentifyResult.Failure(
                                message = "Se alcanzó el límite temporal gratuito de Gemini. Intenta nuevamente en unos segundos."
                            )
                        )
                    }
                    return@use DiscoveryOutcome.Models(GeminiModelDiscoveryHelper.FALLBACK_DEFAULT_MODELS)
                }

                val discovered = GeminiModelDiscoveryHelper.selectOrderedVisionModels(rawBody)
                if (discovered.isNotEmpty()) {
                    DiscoveryOutcome.Models(discovered)
                } else {
                    DiscoveryOutcome.Models(GeminiModelDiscoveryHelper.FALLBACK_DEFAULT_MODELS)
                }
            }
        }.getOrElse {
            DiscoveryOutcome.Models(GeminiModelDiscoveryHelper.FALLBACK_DEFAULT_MODELS)
        }
    }

    suspend fun identifyFromBase64Jpeg(
        base64Jpeg: String,
        apiKey: String,
        endpointOverride: String? = null,
        fallbackEndpointOverride: String? = null,
        listModelsEndpointOverride: String? = null
    ): GeminiPhotoIdentifyResult = withContext(Dispatchers.IO) {
        val cleanKey = apiKey.trim()
        if (cleanKey.isBlank()) {
            return@withContext GeminiPhotoIdentifyResult.Failure(
                message = "Falta configurar tu API Key de Gemini en Ajustes.",
                isAuthOrKeyError = true
            )
        }

        val endpointsToTry: List<String> = if (endpointOverride != null) {
            listOfNotNull(endpointOverride, fallbackEndpointOverride)
        } else {
            when (val discovery = discoverActiveVisionModels(cleanKey, listModelsEndpointOverride)) {
                is DiscoveryOutcome.ImmediateFailure -> return@withContext discovery.failure
                is DiscoveryOutcome.Models -> discovery.orderedModelIds.map { modelId ->
                    GeminiModelIdentifierPrompt.buildGenerateContentUrl(
                        modelId = modelId,
                        apiKey = cleanKey
                    )
                }
            }
        }

        val payload = GeminiGenerateRequestDto(
            contents = listOf(
                GeminiContentRequestDto(
                    parts = listOf(
                        GeminiPartRequestDto(text = GeminiModelIdentifierPrompt.SPECIALIZED_PROMPT),
                        GeminiPartRequestDto(
                            inline_data = GeminiInlineDataDto(
                                mime_type = "image/jpeg",
                                data = base64Jpeg
                            )
                        )
                    )
                )
            ),
            generationConfig = GeminiGenerationConfigDto(
                responseMimeType = "application/json",
                temperature = 0.2
            )
        )

        val bodyJson = requestAdapter.toJson(payload)

        for ((index, url) in endpointsToTry.withIndex()) {
            val request = Request.Builder()
                .url(url)
                .post(bodyJson.toRequestBody("application/json; charset=utf-8".toMediaType()))
                .build()

            val attemptResult: GeminiPhotoIdentifyResult? = runCatching {
                client.newCall(request).execute().use { response ->
                    val rawBody = response.body?.string().orEmpty()
                    val parsed = runCatching { responseAdapter.fromJson(rawBody) }.getOrNull()
                    if (!response.isSuccessful) {
                        if (response.code == 404 && index < endpointsToTry.lastIndex) {
                            return@use null
                        }
                        val apiErr = parsed?.error?.message?.takeIf { it.isNotBlank() }
                            ?: "Error HTTP ${response.code}"
                        val isKeyErr = response.code == 400 || response.code == 401 || response.code == 403
                        val friendly = when (response.code) {
                            400, 401, 403 -> "API Key de Gemini inválida o sin permisos ($apiErr). Verifícala en Ajustes."
                            429 -> "Se alcanzó el límite temporal gratuito de Gemini. Intenta nuevamente en unos segundos."
                            else -> "No se pudo consultar Gemini ($apiErr)."
                        }
                        return@use GeminiPhotoIdentifyResult.Failure(
                            message = friendly,
                            isAuthOrKeyError = isKeyErr
                        )
                    }

                    val candidateText = parsed?.candidates
                        ?.firstOrNull()
                        ?.content
                        ?.parts
                        ?.firstOrNull { !it.text.isNullOrBlank() }
                        ?.text
                        .orEmpty()

                    val models = GeminiModelPhotoParser.parseCandidatesJson(candidateText)
                    if (models.isEmpty()) {
                        GeminiPhotoIdentifyResult.Failure(
                            message = "Gemini no devolvió modelos reconocibles para esta foto. Intenta con más luz o mostrando el módulo de cámaras."
                        )
                    } else {
                        GeminiPhotoIdentifyResult.Success(models)
                    }
                }
            }.getOrElse { err ->
                GeminiPhotoIdentifyResult.Failure(
                    message = "Error de conexión al analizar la foto: ${err.localizedMessage ?: "verifica tu internet"}"
                )
            }

            if (attemptResult != null) {
                return@withContext attemptResult
            }
        }

        GeminiPhotoIdentifyResult.Failure(
            message = "No se encontró un modelo de Gemini con soporte de visión activo para esta clave (Error 404)."
        )
    }

    suspend fun generateText(
        apiKey: String,
        prompt: String,
        temperature: Double = 0.4,
        endpointOverride: String? = null,
        listModelsEndpointOverride: String? = null
    ): GeminiTextGenerateResult = withContext(Dispatchers.IO) {
        val cleanKey = apiKey.trim()
        if (cleanKey.isBlank()) {
            return@withContext GeminiTextGenerateResult.Failure(
                message = "Falta configurar tu API Key de Gemini en Ajustes > Inteligencia Artificial.",
                isAuthOrKeyError = true
            )
        }
        val cleanPrompt = prompt.trim()
        if (cleanPrompt.isBlank()) {
            return@withContext GeminiTextGenerateResult.Failure("La consulta está vacía.")
        }

        val candidates: List<Pair<String, String>> = if (endpointOverride != null) {
            listOf("gemini-custom" to endpointOverride)
        } else {
            when (val discovery = discoverActiveVisionModels(cleanKey, listModelsEndpointOverride)) {
                is DiscoveryOutcome.ImmediateFailure -> {
                    return@withContext GeminiTextGenerateResult.Failure(
                        message = discovery.failure.message,
                        isAuthOrKeyError = discovery.failure.isAuthOrKeyError
                    )
                }
                is DiscoveryOutcome.Models -> discovery.orderedModelIds.map { modelId ->
                    modelId to GeminiModelIdentifierPrompt.buildGenerateContentUrl(
                        modelId = modelId,
                        apiKey = cleanKey
                    )
                }
            }
        }

        val payload = GeminiGenerateRequestDto(
            contents = listOf(
                GeminiContentRequestDto(
                    parts = listOf(GeminiPartRequestDto(text = cleanPrompt))
                )
            ),
            generationConfig = GeminiGenerationConfigDto(
                responseMimeType = "text/plain",
                temperature = temperature
            )
        )
        val bodyJson = requestAdapter.toJson(payload)

        for ((index, pair) in candidates.withIndex()) {
            val (modelId, url) = pair
            val request = Request.Builder()
                .url(url)
                .post(bodyJson.toRequestBody("application/json; charset=utf-8".toMediaType()))
                .build()

            val attemptResult: GeminiTextGenerateResult? = runCatching {
                client.newCall(request).execute().use { response ->
                    val rawBody = response.body?.string().orEmpty()
                    val parsed = runCatching { responseAdapter.fromJson(rawBody) }.getOrNull()
                    if (!response.isSuccessful) {
                        if (response.code == 404 && index < candidates.lastIndex) {
                            return@use null
                        }
                        val apiErr = parsed?.error?.message?.takeIf { it.isNotBlank() }
                            ?: "Error HTTP ${response.code}"
                        val isKeyErr = response.code == 400 || response.code == 401 || response.code == 403
                        val friendly = when (response.code) {
                            400, 401, 403 -> "API Key de Gemini inválida o sin permisos ($apiErr)."
                            429 -> "Límite temporal gratuito de Gemini alcanzado. Intenta nuevamente en unos segundos."
                            else -> "No se pudo consultar Gemini ($apiErr)."
                        }
                        return@use GeminiTextGenerateResult.Failure(
                            message = friendly,
                            isAuthOrKeyError = isKeyErr
                        )
                    }

                    val text = parsed?.candidates
                        ?.firstOrNull()
                        ?.content
                        ?.parts
                        ?.joinToString(separator = "\n") { it.text.orEmpty() }
                        ?.trim()
                        .orEmpty()

                    if (text.isBlank()) {
                        GeminiTextGenerateResult.Failure("Gemini devolvió una respuesta vacía.")
                    } else {
                        GeminiTextGenerateResult.Success(text = text, modelId = modelId)
                    }
                }
            }.getOrElse { err ->
                GeminiTextGenerateResult.Failure(
                    message = "Error de conexión con Gemini: ${err.localizedMessage ?: "verifica tu internet"}"
                )
            }

            if (attemptResult != null) {
                return@withContext attemptResult
            }
        }

        GeminiTextGenerateResult.Failure(
            message = "No se encontró un modelo de Gemini disponible para esta clave (Error 404)."
        )
    }

    private fun compressUriToJpegBase64(context: Context, uri: Uri): String? {
        return runCatching {
            val resolver = context.contentResolver
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@runCatching null

            val maxDim = 1024
            var sampleSize = 1
            while (bounds.outWidth / sampleSize > maxDim * 2 || bounds.outHeight / sampleSize > maxDim * 2) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: return@runCatching null

            val scaled = scaleBitmapIfNeeded(decoded, maxDim)
            val baos = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, 78, baos)
            if (scaled !== decoded) {
                scaled.recycle()
            }
            decoded.recycle()
            Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
        }.getOrNull()
    }

    private fun scaleBitmapIfNeeded(source: Bitmap, maxDim: Int): Bitmap {
        val w = source.width
        val h = source.height
        if (w <= maxDim && h <= maxDim) return source
        val ratio = minOf(maxDim.toFloat() / w, maxDim.toFloat() / h)
        val newW = (w * ratio).toInt().coerceAtLeast(1)
        val newH = (h * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(source, newW, newH, true)
    }
}
