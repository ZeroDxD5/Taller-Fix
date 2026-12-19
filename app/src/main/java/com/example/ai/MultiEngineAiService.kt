package com.example.ai

import com.example.model.AiChatMessage
import com.example.model.AiChatRole
import com.example.model.AiEngineMode
import com.example.model.AiEngineSettings
import com.example.model.WhatsAppQuoteDraftInput
import com.example.model.WorkshopAiPromptBuilder
import com.example.sync.GeminiPhotoIdentifierClient
import com.example.sync.GeminiTextGenerateResult
import com.example.sync.OllamaChatMessageDto
import com.example.sync.OllamaChatResult
import com.example.sync.OllamaClient

sealed interface MultiEngineAiResult {
    data class Success(val text: String, val engineLabel: String) : MultiEngineAiResult
    data class Failure(val message: String) : MultiEngineAiResult
}

class MultiEngineAiService(
    private val offlineEngine: LocalOfflineLlmEngine? = null,
    private val ollamaClient: OllamaClient = OllamaClient(),
    private val geminiClient: GeminiPhotoIdentifierClient = GeminiPhotoIdentifierClient()
) {
    suspend fun generateDiagnosticReply(
        settings: AiEngineSettings,
        question: String,
        deviceModel: String = "",
        reportedIssue: String = "",
        history: List<AiChatMessage> = emptyList()
    ): MultiEngineAiResult {
        val cleanQuestion = question.trim()
        if (cleanQuestion.isBlank()) {
            return MultiEngineAiResult.Failure("Escribe una consulta técnica antes de enviar.")
        }

        return when (settings.mode) {
            AiEngineMode.OFFLINE_LOCAL -> {
                val engine = offlineEngine
                    ?: return MultiEngineAiResult.Failure("El motor offline no está inicializado en este entorno.")
                val prompt = WorkshopAiPromptBuilder.buildDiagnosticChatPrompt(
                    question = cleanQuestion,
                    deviceModel = deviceModel,
                    reportedIssue = reportedIssue,
                    history = history
                )
                engine.generate(settings.offlineModelPath, prompt).fold(
                    onSuccess = { text ->
                        MultiEngineAiResult.Success(
                            text = text,
                            engineLabel = "IA Offline (${settings.offlineModelName.ifBlank { "MediaPipe" }})"
                        )
                    },
                    onFailure = { err ->
                        MultiEngineAiResult.Failure(
                            err.localizedMessage ?: "No se pudo generar respuesta offline."
                        )
                    }
                )
            }

            AiEngineMode.OLLAMA_LOCAL -> {
                val messages = buildList {
                    history.takeLast(6).forEach { msg ->
                        add(
                            OllamaChatMessageDto(
                                role = if (msg.role == AiChatRole.USER) "user" else "assistant",
                                content = msg.text
                            )
                        )
                    }
                    val contextPrefix = buildString {
                        if (deviceModel.isNotBlank() || reportedIssue.isNotBlank()) {
                            append("[Equipo: ${deviceModel.ifBlank { "-" }} | Falla: ${reportedIssue.ifBlank { "-" }}]\n")
                        }
                    }
                    add(OllamaChatMessageDto(role = "user", content = contextPrefix + cleanQuestion))
                }
                when (val res = ollamaClient.generateChat(
                    baseUrl = settings.ollamaBaseUrl,
                    model = settings.ollamaModelName,
                    systemPrompt = WorkshopAiPromptBuilder.TECHNICAL_SYSTEM_PROMPT,
                    messages = messages
                )) {
                    is OllamaChatResult.Success -> MultiEngineAiResult.Success(
                        text = res.text,
                        engineLabel = "Ollama PC (${res.model})"
                    )
                    is OllamaChatResult.Failure -> MultiEngineAiResult.Failure(res.message)
                }
            }

            AiEngineMode.GEMINI_CLOUD -> {
                val prompt = WorkshopAiPromptBuilder.buildDiagnosticChatPrompt(
                    question = cleanQuestion,
                    deviceModel = deviceModel,
                    reportedIssue = reportedIssue,
                    history = history
                )
                when (val res = geminiClient.generateText(
                    apiKey = settings.geminiApiKey,
                    prompt = prompt,
                    temperature = 0.35
                )) {
                    is GeminiTextGenerateResult.Success -> MultiEngineAiResult.Success(
                        text = res.text,
                        engineLabel = "Gemini (${res.modelId})"
                    )
                    is GeminiTextGenerateResult.Failure -> MultiEngineAiResult.Failure(res.message)
                }
            }
        }
    }

    suspend fun generateWhatsAppQuote(
        settings: AiEngineSettings,
        input: WhatsAppQuoteDraftInput
    ): MultiEngineAiResult {
        val prompt = WorkshopAiPromptBuilder.buildWhatsAppQuotePrompt(input)
        return when (settings.mode) {
            AiEngineMode.OFFLINE_LOCAL -> {
                val engine = offlineEngine
                    ?: return MultiEngineAiResult.Failure("El motor offline no está inicializado.")
                engine.generate(settings.offlineModelPath, prompt).fold(
                    onSuccess = { text ->
                        MultiEngineAiResult.Success(
                            text = text,
                            engineLabel = "IA Offline (${settings.offlineModelName.ifBlank { "MediaPipe" }})"
                        )
                    },
                    onFailure = { err ->
                        MultiEngineAiResult.Failure(
                            err.localizedMessage ?: "No se pudo redactar el presupuesto offline."
                        )
                    }
                )
            }

            AiEngineMode.OLLAMA_LOCAL -> {
                when (val res = ollamaClient.generateChat(
                    baseUrl = settings.ollamaBaseUrl,
                    model = settings.ollamaModelName,
                    systemPrompt = "Eres el asistente de atención al cliente de un taller de celulares llamado TallerFix.",
                    messages = listOf(OllamaChatMessageDto(role = "user", content = prompt))
                )) {
                    is OllamaChatResult.Success -> MultiEngineAiResult.Success(
                        text = res.text,
                        engineLabel = "Ollama PC (${res.model})"
                    )
                    is OllamaChatResult.Failure -> MultiEngineAiResult.Failure(res.message)
                }
            }

            AiEngineMode.GEMINI_CLOUD -> {
                when (val res = geminiClient.generateText(
                    apiKey = settings.geminiApiKey,
                    prompt = prompt,
                    temperature = 0.45
                )) {
                    is GeminiTextGenerateResult.Success -> MultiEngineAiResult.Success(
                        text = res.text,
                        engineLabel = "Gemini (${res.modelId})"
                    )
                    is GeminiTextGenerateResult.Failure -> MultiEngineAiResult.Failure(res.message)
                }
            }
        }
    }
}
