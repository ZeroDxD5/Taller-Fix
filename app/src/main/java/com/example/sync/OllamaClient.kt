package com.example.sync

import com.example.model.OfflineModelCatalog
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

@JsonClass(generateAdapter = true)
internal data class OllamaTagModelDto(
    val name: String? = null,
    val model: String? = null,
    val size: Long? = null
)

@JsonClass(generateAdapter = true)
internal data class OllamaTagsResponseDto(
    val models: List<OllamaTagModelDto>? = null
)

@JsonClass(generateAdapter = true)
data class OllamaChatMessageDto(
    val role: String,
    val content: String
)

@JsonClass(generateAdapter = true)
internal data class OllamaChatRequestDto(
    val model: String,
    val messages: List<OllamaChatMessageDto>,
    val stream: Boolean = false
)

@JsonClass(generateAdapter = true)
internal data class OllamaGenerateRequestDto(
    val model: String,
    val prompt: String,
    val system: String? = null,
    val stream: Boolean = false
)

@JsonClass(generateAdapter = true)
internal data class OllamaChatResponseDto(
    val message: OllamaChatMessageDto? = null,
    val response: String? = null,
    val error: String? = null
)

sealed interface OllamaTagsResult {
    data class Success(val models: List<String>) : OllamaTagsResult
    data class Failure(val message: String) : OllamaTagsResult
}

sealed interface OllamaChatResult {
    data class Success(val text: String, val model: String) : OllamaChatResult
    data class Failure(val message: String) : OllamaChatResult
}

class OllamaClient(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .build(),
    private val moshi: Moshi = Moshi.Builder().build()
) {
    private val tagsAdapter = moshi.adapter(OllamaTagsResponseDto::class.java)
    private val chatRequestAdapter = moshi.adapter(OllamaChatRequestDto::class.java)
    private val generateRequestAdapter = moshi.adapter(OllamaGenerateRequestDto::class.java)
    private val chatResponseAdapter = moshi.adapter(OllamaChatResponseDto::class.java)

    companion object {
        fun normalizeBaseUrl(rawUrl: String): String {
            val trimmed = rawUrl.trim().trimEnd('/')
            if (trimmed.isBlank()) return OfflineModelCatalog.DEFAULT_OLLAMA_URL
            return if (trimmed.startsWith("http://", ignoreCase = true) ||
                trimmed.startsWith("https://", ignoreCase = true)
            ) {
                trimmed
            } else {
                "http://$trimmed"
            }
        }

        fun buildTagsUrl(baseUrl: String): String = "${normalizeBaseUrl(baseUrl)}/api/tags"
        fun buildChatUrl(baseUrl: String): String = "${normalizeBaseUrl(baseUrl)}/api/chat"
        fun buildGenerateUrl(baseUrl: String): String = "${normalizeBaseUrl(baseUrl)}/api/generate"
    }

    fun parseTagsJson(rawJson: String): List<String> {
        val parsed = runCatching { tagsAdapter.fromJson(rawJson) }.getOrNull() ?: return emptyList()
        return parsed.models.orEmpty()
            .mapNotNull { dto ->
                dto.name?.trim()?.takeIf { it.isNotBlank() }
                    ?: dto.model?.trim()?.takeIf { it.isNotBlank() }
            }
            .distinct()
    }

    fun buildChatRequestBodyJson(
        model: String,
        messages: List<OllamaChatMessageDto>
    ): String = chatRequestAdapter.toJson(
        OllamaChatRequestDto(
            model = model.trim(),
            messages = messages,
            stream = false
        )
    )

    suspend fun fetchInstalledModels(baseUrl: String): OllamaTagsResult = withContext(Dispatchers.IO) {
        val url = buildTagsUrl(baseUrl)
        val request = Request.Builder().url(url).get().build()
        runCatching {
            client.newCall(request).execute().use { response ->
                val rawBody = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val err = runCatching { chatResponseAdapter.fromJson(rawBody)?.error }.getOrNull()
                    return@use OllamaTagsResult.Failure(
                        err?.takeIf { it.isNotBlank() }
                            ?: "Ollama respondió HTTP ${response.code}. Verifica OLLAMA_HOST=0.0.0.0 en tu PC."
                    )
                }
                val models = parseTagsJson(rawBody)
                if (models.isEmpty()) {
                    OllamaTagsResult.Failure(
                        "Conectado a Ollama, pero no hay modelos instalados. Ejecuta 'ollama pull qwen2.5:3b' o 'ollama pull llama3.2' en tu PC."
                    )
                } else {
                    OllamaTagsResult.Success(models)
                }
            }
        }.getOrElse { err ->
            OllamaTagsResult.Failure(
                "No se pudo conectar a ${normalizeBaseUrl(baseUrl)} (${err.localizedMessage ?: "sin respuesta"}). " +
                    "Verifica que la PC y el celular estén en el mismo Wi-Fi y que Ollama escuche en 0.0.0.0:11434."
            )
        }
    }

    suspend fun generateChat(
        baseUrl: String,
        model: String,
        systemPrompt: String,
        messages: List<OllamaChatMessageDto>
    ): OllamaChatResult = withContext(Dispatchers.IO) {
        val cleanModel = model.trim()
        if (cleanModel.isBlank()) {
            return@withContext OllamaChatResult.Failure(
                "Elige un modelo de Ollama en Ajustes > Inteligencia Artificial."
            )
        }

        val fullMessages = buildList {
            if (systemPrompt.isNotBlank()) {
                add(OllamaChatMessageDto(role = "system", content = systemPrompt.trim()))
            }
            addAll(messages)
        }
        val chatJson = buildChatRequestBodyJson(cleanModel, fullMessages)
        val chatRequest = Request.Builder()
            .url(buildChatUrl(baseUrl))
            .post(chatJson.toRequestBody("application/json; charset=utf-8".toMediaType()))
            .build()

        val primaryResult: OllamaChatResult? = runCatching {
            client.newCall(chatRequest).execute().use { response ->
                val rawBody = response.body?.string().orEmpty()
                if (response.code == 404) {
                    return@use null
                }
                val parsed = runCatching { chatResponseAdapter.fromJson(rawBody) }.getOrNull()
                if (!response.isSuccessful) {
                    val apiErr = parsed?.error?.takeIf { it.isNotBlank() } ?: "Error HTTP ${response.code}"
                    return@use OllamaChatResult.Failure("Ollama error: $apiErr")
                }
                val content = parsed?.message?.content?.trim().orEmpty()
                    .ifBlank { parsed?.response?.trim().orEmpty() }
                if (content.isBlank()) {
                    OllamaChatResult.Failure("Ollama devolvió una respuesta vacía.")
                } else {
                    OllamaChatResult.Success(text = content, model = cleanModel)
                }
            }
        }.getOrElse { err ->
            OllamaChatResult.Failure(
                "Error de red con Ollama (${normalizeBaseUrl(baseUrl)}): ${err.localizedMessage ?: "sin respuesta"}"
            )
        }

        if (primaryResult != null) {
            return@withContext primaryResult
        }

        // Fallback to /api/generate if /api/chat returned 404
        val lastUserText = messages.lastOrNull { it.role == "user" }?.content.orEmpty()
        val genJson = generateRequestAdapter.toJson(
            OllamaGenerateRequestDto(
                model = cleanModel,
                prompt = lastUserText,
                system = systemPrompt.takeIf { it.isNotBlank() },
                stream = false
            )
        )
        val genRequest = Request.Builder()
            .url(buildGenerateUrl(baseUrl))
            .post(genJson.toRequestBody("application/json; charset=utf-8".toMediaType()))
            .build()

        runCatching {
            client.newCall(genRequest).execute().use { response ->
                val rawBody = response.body?.string().orEmpty()
                val parsed = runCatching { chatResponseAdapter.fromJson(rawBody) }.getOrNull()
                if (!response.isSuccessful) {
                    val apiErr = parsed?.error?.takeIf { it.isNotBlank() } ?: "Error HTTP ${response.code}"
                    return@use OllamaChatResult.Failure("Ollama error: $apiErr")
                }
                val content = parsed?.response?.trim().orEmpty()
                    .ifBlank { parsed?.message?.content?.trim().orEmpty() }
                if (content.isBlank()) {
                    OllamaChatResult.Failure("Ollama devolvió una respuesta vacía.")
                } else {
                    OllamaChatResult.Success(text = content, model = cleanModel)
                }
            }
        }.getOrElse { err ->
            OllamaChatResult.Failure(
                "Error de red con Ollama (${normalizeBaseUrl(baseUrl)}): ${err.localizedMessage ?: "sin respuesta"}"
            )
        }
    }
}
