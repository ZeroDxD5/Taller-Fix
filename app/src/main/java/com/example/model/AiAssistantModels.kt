package com.example.model

enum class AiEngineMode(
    val storageKey: String,
    val label: String,
    val shortLabel: String,
    val badgeText: String,
    val description: String
) {
    OFFLINE_LOCAL(
        storageKey = "OFFLINE_LOCAL",
        label = "IA Offline en la App (MediaPipe)",
        shortLabel = "IA Offline",
        badgeText = "100% Offline",
        description = "Sin internet ni límites usando un modelo .task / .bin en el celular."
    ),
    OLLAMA_LOCAL(
        storageKey = "OLLAMA_LOCAL",
        label = "Ollama Local (PC del Taller vía Wi-Fi)",
        shortLabel = "Ollama PC",
        badgeText = "Wi-Fi Local",
        description = "Conecta con tu PC del taller (http://IP:11434) y usa tus modelos locales."
    ),
    GEMINI_CLOUD(
        storageKey = "GEMINI_CLOUD",
        label = "Gemini Nube (Opcional)",
        shortLabel = "Gemini Nube",
        badgeText = "Online",
        description = "Consultas rápidas en la nube usando tu API Key gratuita de Google AI Studio."
    );

    companion object {
        fun fromStorageKey(raw: String?): AiEngineMode {
            val clean = raw?.trim().orEmpty()
            return entries.firstOrNull { it.storageKey.equals(clean, ignoreCase = true) }
                ?: OFFLINE_LOCAL
        }
    }
}

data class OfflineModelPreset(
    val id: String,
    val title: String,
    val fileName: String,
    val approxSizeLabel: String,
    val downloadUrl: String,
    val description: String
)

object OfflineModelCatalog {
    const val DEFAULT_OLLAMA_URL = "http://192.168.1.100:11434"

    val presets: List<OfflineModelPreset> = listOf(
        OfflineModelPreset(
            id = "qwen25_05b_q8",
            title = "Qwen 2.5 0.5B Instruct (Liviano)",
            fileName = "Qwen2.5-0.5B-Instruct_multi-prefill-seq_q8_ekv1280.task",
            approxSizeLabel = "~530 MB",
            downloadUrl = "https://huggingface.co/litert-community/Qwen2.5-0.5B-Instruct/resolve/main/Qwen2.5-0.5B-Instruct_multi-prefill-seq_q8_ekv1280.task",
            description = "Ideal para teléfonos con 4-6 GB de RAM; descarga rápida y respuestas ágiles."
        ),
        OfflineModelPreset(
            id = "qwen25_15b_q8",
            title = "Qwen 2.5 1.5B Instruct (Recomendado)",
            fileName = "Qwen2.5-1.5B-Instruct_multi-prefill-seq_q8_ekv1280.task",
            approxSizeLabel = "~1.5 GB",
            downloadUrl = "https://huggingface.co/litert-community/Qwen2.5-1.5B-Instruct/resolve/main/Qwen2.5-1.5B-Instruct_multi-prefill-seq_q8_ekv1280.task",
            description = "Mayor precisión técnica para diagnóstico de placa, fallas y redacción."
        )
    )

    val DEFAULT_DOWNLOAD_URL: String = presets.first().downloadUrl
    val DEFAULT_FILE_NAME: String = presets.first().fileName

    fun isSupportedModelFileName(name: String): Boolean {
        val lower = name.trim().lowercase()
        return lower.endsWith(".task") || lower.endsWith(".bin")
    }
}

data class AiEngineSettings(
    val mode: AiEngineMode = AiEngineMode.OFFLINE_LOCAL,
    val offlineModelPath: String = "",
    val offlineModelName: String = "",
    val offlineModelSizeBytes: Long = 0L,
    val offlineDownloadUrl: String = OfflineModelCatalog.DEFAULT_DOWNLOAD_URL,
    val ollamaBaseUrl: String = OfflineModelCatalog.DEFAULT_OLLAMA_URL,
    val ollamaModelName: String = "",
    val geminiApiKey: String = ""
) {
    val hasOfflineModelConfigured: Boolean
        get() = offlineModelPath.isNotBlank()

    val activeEngineSummary: String
        get() = when (mode) {
            AiEngineMode.OFFLINE_LOCAL -> if (offlineModelName.isNotBlank()) {
                "IA Offline ($offlineModelName)"
            } else {
                "IA Offline (Sin modelo descargado)"
            }
            AiEngineMode.OLLAMA_LOCAL -> if (ollamaModelName.isNotBlank()) {
                "Ollama PC ($ollamaModelName)"
            } else {
                "Ollama PC (Sin modelo elegido)"
            }
            AiEngineMode.GEMINI_CLOUD -> if (geminiApiKey.isNotBlank()) {
                "Gemini Nube (Clave configurada)"
            } else {
                "Gemini Nube (Falta API Key)"
            }
        }
}

enum class AiChatRole {
    USER,
    ASSISTANT
}

data class AiChatMessage(
    val id: String,
    val role: AiChatRole,
    val text: String,
    val engineLabel: String = "",
    val timestampMillis: Long = System.currentTimeMillis()
)

data class WhatsAppQuoteDraftInput(
    val clientName: String = "",
    val clientPhone: String = "",
    val deviceModel: String = "",
    val repairOrFault: String = "",
    val sparePartName: String = "",
    val priceText: String = "",
    val estimatedDelay: String = "En el día / 24 hs",
    val warrantyText: String = "30 días de garantía sobre la reparación"
)

sealed interface OfflineModelDownloadState {
    data object Idle : OfflineModelDownloadState
    data class Downloading(
        val percent: Int,
        val downloadedBytes: Long,
        val totalBytes: Long,
        val modelName: String
    ) : OfflineModelDownloadState
    data class Ready(
        val modelName: String,
        val modelPath: String,
        val sizeBytes: Long
    ) : OfflineModelDownloadState
    data class Error(val message: String) : OfflineModelDownloadState
}

sealed interface OllamaTestState {
    data object Idle : OllamaTestState
    data object Testing : OllamaTestState
    data class Success(
        val models: List<String>,
        val message: String
    ) : OllamaTestState
    data class Error(val message: String) : OllamaTestState
}

sealed interface AiAssistantReplyState {
    data object Idle : AiAssistantReplyState
    data class Generating(val engineLabel: String) : AiAssistantReplyState
    data class Success(val text: String, val engineLabel: String) : AiAssistantReplyState
    data class Error(val message: String) : AiAssistantReplyState
}

object WorkshopAiPromptBuilder {
    const val TECHNICAL_SYSTEM_PROMPT: String =
        "Eres un técnico maestro especialista en reparación de celulares (hardware, microelectrónica y software) " +
            "para talleres de servicio técnico en Argentina y Latinoamérica. " +
            "Responde siempre en español claro, directo y práctico para taller. " +
            "Cuando analices una falla: indica (1) causas más probables, (2) mediciones concretas con multímetro, " +
            "fuente de alimentación (consumos en mA/A) o tester USB-C, (3) puntos críticos de seguridad " +
            "(desconectar batería, temperatura segura, evitar borrar datos del cliente si no hace falta) y " +
            "(4) pasos de reparación ordenados."

    val QUICK_DIAGNOSTIC_PROMPTS: List<Pair<String, String>> = listOf(
        "Corto en línea VBAT" to "Tengo un celular con corto total en la línea VBAT / conector de batería. ¿Qué pasos y mediciones debo hacer con multímetro, fuente regulada y método térmico antes de levantar blindajes?",
        "Mojado sin backlight" to "Ingresó un teléfono mojado que enciende y da imagen tenue pero sin backlight (luz de pantalla). ¿Qué líneas, diodos, bobinas o IC debo revisar después de la limpieza ultrasónica?",
        "No carga (0.00A)" to "El equipo no carga y el tester USB marca 0.00A o 0.05A fijos. ¿Cómo diferencio si la falla es el pin/subplaca, el flex principal, la batería o el IC de carga (PMIC/Tristar/Hydra)?",
        "Modos EDL / Download / DFU" to "Resumen rápido para taller de cómo entrar en modo Download/Odin (Samsung), Fastboot/EDL (Xiaomi/Motorola) y Recovery/DFU (iPhone) sin perder información cuando sea posible."
    )

    fun buildDiagnosticChatPrompt(
        question: String,
        deviceModel: String = "",
        reportedIssue: String = "",
        history: List<AiChatMessage> = emptyList()
    ): String {
        val cleanQuestion = question.trim()
        val cleanModel = deviceModel.trim()
        val cleanIssue = reportedIssue.trim()
        return buildString {
            appendLine(TECHNICAL_SYSTEM_PROMPT)
            appendLine()
            if (cleanModel.isNotBlank() || cleanIssue.isNotBlank()) {
                appendLine("Contexto del equipo en mesa de trabajo:")
                if (cleanModel.isNotBlank()) appendLine("- Modelo: $cleanModel")
                if (cleanIssue.isNotBlank()) appendLine("- Falla reportada: $cleanIssue")
                appendLine()
            }
            val recentHistory = history.takeLast(4)
            if (recentHistory.isNotEmpty()) {
                appendLine("Historial breve de la consulta:")
                recentHistory.forEach { msg ->
                    val roleTag = if (msg.role == AiChatRole.USER) "Técnico" else "Asistente"
                    appendLine("$roleTag: ${msg.text.trim()}")
                }
                appendLine()
            }
            append("Consulta actual del técnico: $cleanQuestion")
        }
    }

    fun buildWhatsAppQuotePrompt(input: WhatsAppQuoteDraftInput): String {
        val cleanClient = input.clientName.trim().ifBlank { "Cliente" }
        val cleanDevice = input.deviceModel.trim().ifBlank { "tu celular" }
        val cleanRepair = input.repairOrFault.trim().ifBlank { "reparación técnica" }
        val cleanPart = input.sparePartName.trim()
        val cleanPrice = input.priceText.trim().ifBlank { "a confirmar" }
        val cleanDelay = input.estimatedDelay.trim().ifBlank { "a confirmar" }
        val cleanWarranty = input.warrantyText.trim().ifBlank { "30 días de garantía" }

        return buildString {
            appendLine("Redacta UN único mensaje profesional, cálido, claro y listo para enviar por WhatsApp desde un taller de reparación de celulares (TallerFix).")
            appendLine("No incluyas explicaciones previas ni comentarios fuera del mensaje. Usa negritas de WhatsApp (*texto*) de forma moderada y ordenada.")
            appendLine("Datos del presupuesto:")
            appendLine("- Cliente: $cleanClient")
            appendLine("- Equipo: $cleanDevice")
            appendLine("- Trabajo / Falla: $cleanRepair")
            if (cleanPart.isNotBlank()) {
                appendLine("- Repuesto incluido: $cleanPart")
            }
            appendLine("- Precio total: $cleanPrice")
            appendLine("- Demora estimada: $cleanDelay")
            appendLine("- Garantía: $cleanWarranty")
            append("Cierra preguntando amablemente si desea confirmar el trabajo para avanzar con la reparación.")
        }
    }

    fun buildFallbackWhatsAppQuote(input: WhatsAppQuoteDraftInput): String {
        val cleanClient = input.clientName.trim()
        val greeting = if (cleanClient.isNotBlank()) "¡Hola $cleanClient!" else "¡Hola!"
        val cleanDevice = input.deviceModel.trim().ifBlank { "tu equipo" }
        val cleanRepair = input.repairOrFault.trim().ifBlank { "Revisión y reparación técnica" }
        val cleanPart = input.sparePartName.trim()
        val rawPrice = input.priceText.trim()
        val formattedPrice = if (rawPrice.isBlank()) {
            "A confirmar"
        } else if (rawPrice.startsWith("$") || rawPrice.any { it.isLetter() }) {
            rawPrice
        } else {
            "$$rawPrice"
        }
        val cleanDelay = input.estimatedDelay.trim().ifBlank { "En el día / 24 hs" }
        val cleanWarranty = input.warrantyText.trim().ifBlank { "30 días de garantía sobre el trabajo realizado" }

        return buildString {
            appendLine("$greeting Te saludamos de *TallerFix* 📱🔧")
            appendLine()
            appendLine("Te pasamos el presupuesto detallado para *$cleanDevice*:")
            appendLine("• *Trabajo a realizar:* $cleanRepair")
            if (cleanPart.isNotBlank()) {
                appendLine("• *Repuesto:* $cleanPart")
            }
            appendLine("• *Valor total:* $formattedPrice")
            appendLine("• *Demora estimada:* $cleanDelay")
            appendLine("• *Garantía:* $cleanWarranty")
            appendLine()
            append("¿Confirmamos el presupuesto para comenzar con la reparación?")
        }
    }
}
