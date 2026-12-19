package com.example.ui

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AiAssistantReplyState
import com.example.model.AiChatMessage
import com.example.model.AiChatRole
import com.example.model.AiEngineMode
import com.example.model.AiEngineSettings
import com.example.model.OfflineModelCatalog
import com.example.model.OfflineModelDownloadState
import com.example.model.OllamaTestState
import com.example.model.SpotlightTargetId
import com.example.model.WhatsAppQuoteDraftInput
import com.example.model.WorkshopAiPromptBuilder
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.AmberWarningContainer
import com.example.ui.theme.CobaltContainer
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.CrimsonRedContainer
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldGreenContainer
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.InfoBlueContainer
import com.example.ui.theme.InkOutline
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OnAmberContainer
import com.example.ui.theme.OnCobaltContainer
import com.example.ui.theme.OnCrimsonContainer
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.OnInfoBlueContainer
import com.example.ui.theme.SlateNeutralContainer
import com.example.ui.theme.TechCyanSecondary
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.theme.WorkshopBackground
import com.example.ui.theme.WorkshopSurface
import com.example.util.WhatsAppHelper
import java.util.Locale

private enum class AiAssistantSubMode {
    DIAGNOSTIC_CHAT,
    WHATSAPP_QUOTE
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiEngineSettingsSection(
    settings: AiEngineSettings,
    offlineDownloadState: OfflineModelDownloadState,
    ollamaTestState: OllamaTestState,
    ollamaInstalledModels: List<String>,
    geminiApiKeyInput: String,
    onGeminiApiKeyInputChange: (String) -> Unit,
    geminiKeySavedFeedback: String?,
    onSelectMode: (AiEngineMode) -> Unit,
    onSaveOfflineUrl: (String) -> Unit,
    onStartOfflineDownload: (url: String, fileName: String) -> Unit,
    onCancelOfflineDownload: () -> Unit,
    onPickOfflineModelFile: () -> Unit,
    onDeleteOfflineModel: () -> Unit,
    onTestOllamaConnection: (String) -> Unit,
    onSelectOllamaModel: (baseUrl: String, modelName: String) -> Unit,
    onSaveGeminiKey: () -> Unit,
    onOpenGoogleAiStudio: () -> Unit
) {
    var offlineUrlInput by remember(settings.offlineDownloadUrl) {
        mutableStateOf(settings.offlineDownloadUrl.ifBlank { OfflineModelCatalog.DEFAULT_DOWNLOAD_URL })
    }
    var selectedPresetFileName by remember {
        mutableStateOf(OfflineModelCatalog.DEFAULT_FILE_NAME)
    }
    var ollamaUrlInput by remember(settings.ollamaBaseUrl) {
        mutableStateOf(settings.ollamaBaseUrl.ifBlank { OfflineModelCatalog.DEFAULT_OLLAMA_URL })
    }

    Surface(
        color = SlateNeutralContainer,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, InkOutline.copy(alpha = 0.6f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("settings_gemini_api_card")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Psychology,
                    contentDescription = null,
                    tint = CobaltPrimary,
                    modifier = Modifier.size(22.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Inteligencia Artificial (Multi-Motor)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary
                    )
                    Text(
                        text = "Elige entre IA Offline en el celular, Ollama en tu PC o Gemini Nube.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )
                }
                Surface(
                    color = CobaltContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = settings.mode.badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = OnCobaltContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // 3 Mode Selector Cards
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                AiEngineMode.entries.forEach { mode ->
                    val isSelected = settings.mode == mode
                    val tag = when (mode) {
                        AiEngineMode.OFFLINE_LOCAL -> "settings_ai_mode_offline"
                        AiEngineMode.OLLAMA_LOCAL -> "settings_ai_mode_ollama"
                        AiEngineMode.GEMINI_CLOUD -> "settings_ai_mode_gemini"
                    }
                    val icon = when (mode) {
                        AiEngineMode.OFFLINE_LOCAL -> Icons.Filled.Memory
                        AiEngineMode.OLLAMA_LOCAL -> Icons.Filled.Computer
                        AiEngineMode.GEMINI_CLOUD -> Icons.Filled.AutoAwesome
                    }
                    Surface(
                        color = if (isSelected) CobaltContainer else WorkshopSurface,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) CobaltPrimary else InkOutline.copy(alpha = 0.7f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelectMode(mode) }
                            .testTag(tag)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (isSelected) CobaltPrimary else InkSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) OnCobaltContainer else InkPrimary
                                )
                                Text(
                                    text = mode.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isSelected) OnCobaltContainer else InkSecondary
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = "Activo",
                                    tint = CobaltPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = InkOutline.copy(alpha = 0.5f))

            when (settings.mode) {
                AiEngineMode.OFFLINE_LOCAL -> {
                    if (settings.hasOfflineModelConfigured) {
                        Surface(
                            color = EmeraldGreenContainer,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, EmeraldGreen.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = EmeraldGreen,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Modelo offline listo ✓",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = OnEmeraldContainer
                                    )
                                    Text(
                                        text = "${settings.offlineModelName} • ${formatMegabytes(settings.offlineModelSizeBytes)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = OnEmeraldContainer,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(
                                    onClick = onDeleteOfflineModel,
                                    modifier = Modifier.testTag("settings_ai_offline_delete_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Delete,
                                        contentDescription = "Eliminar modelo offline",
                                        tint = CrimsonRed
                                    )
                                }
                            }
                        }
                    } else {
                        Surface(
                            color = AmberWarningContainer,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Descarga un modelo MediaPipe (.task / .bin) abajo o importa uno desde tu almacenamiento para usar la IA sin internet ni límites.",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = OnAmberContainer,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    Text(
                        text = "Modelos recomendados (LiteRT / MediaPipe GenAI):",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OfflineModelCatalog.presets.forEach { preset ->
                            val selectedPreset = offlineUrlInput.trim() == preset.downloadUrl
                            FilterChip(
                                selected = selectedPreset,
                                onClick = {
                                    offlineUrlInput = preset.downloadUrl
                                    selectedPresetFileName = preset.fileName
                                    onSaveOfflineUrl(preset.downloadUrl)
                                },
                                label = {
                                    Text(
                                        text = "${preset.title.substringBefore(" Instruct")} (${preset.approxSizeLabel})",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = WorkshopSurface,
                                    selectedContainerColor = CobaltPrimary,
                                    labelColor = InkPrimary,
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier.testTag("settings_ai_preset_${preset.id}")
                            )
                        }
                    }

                    OutlinedTextField(
                        value = offlineUrlInput,
                        onValueChange = { offlineUrlInput = it },
                        label = { Text("URL directa del modelo (.task / .bin)") },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_ai_offline_url_input")
                    )

                    when (offlineDownloadState) {
                        is OfflineModelDownloadState.Downloading -> {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                LinearProgressIndicator(
                                    progress = { (offlineDownloadState.percent.coerceIn(0, 100)) / 100f },
                                    color = CobaltPrimary,
                                    trackColor = InkOutline.copy(alpha = 0.35f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val sizeLabel = if (offlineDownloadState.totalBytes > 0L) {
                                        "${formatMegabytes(offlineDownloadState.downloadedBytes)} / ${formatMegabytes(offlineDownloadState.totalBytes)} (${offlineDownloadState.percent}%)"
                                    } else {
                                        "${formatMegabytes(offlineDownloadState.downloadedBytes)} descargados..."
                                    }
                                    Text(
                                        text = sizeLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = CobaltPrimary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    TextButton(
                                        onClick = onCancelOfflineDownload,
                                        modifier = Modifier.testTag("settings_ai_offline_cancel_btn")
                                    ) {
                                        Text("Cancelar", color = CrimsonRed, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        is OfflineModelDownloadState.Error -> {
                            Surface(
                                color = CrimsonRedContainer,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = offlineDownloadState.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnCrimsonContainer,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        is OfflineModelDownloadState.Ready -> {
                            Text(
                                text = "Modelo instalado: ${offlineDownloadState.modelName} ✓",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldGreen
                            )
                        }

                        OfflineModelDownloadState.Idle -> Unit
                    }

                    if (offlineDownloadState !is OfflineModelDownloadState.Downloading) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    val matchedPreset = OfflineModelCatalog.presets.firstOrNull {
                                        it.downloadUrl == offlineUrlInput.trim()
                                    }
                                    val fileName = matchedPreset?.fileName ?: selectedPresetFileName
                                    onStartOfflineDownload(offlineUrlInput.trim(), fileName)
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CobaltPrimary,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("settings_ai_offline_download_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CloudDownload,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Descargar modelo en la app", fontWeight = FontWeight.Bold, color = Color.White)
                            }

                            OutlinedButton(
                                onClick = onPickOfflineModelFile,
                                border = BorderStroke(1.dp, CobaltPrimary),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("settings_ai_offline_pick_file_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.FolderOpen,
                                    contentDescription = null,
                                    tint = CobaltPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Elegir archivo .task / .bin del celular", fontWeight = FontWeight.Bold, color = CobaltPrimary)
                            }
                        }
                    }
                }

                AiEngineMode.OLLAMA_LOCAL -> {
                    OutlinedTextField(
                        value = ollamaUrlInput,
                        onValueChange = { ollamaUrlInput = it },
                        label = { Text("URL de Ollama en tu PC (Wi-Fi)") },
                        placeholder = { Text(OfflineModelCatalog.DEFAULT_OLLAMA_URL) },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_ai_ollama_url_input")
                    )

                    Text(
                        text = "Tip taller: en tu PC abre Ollama con OLLAMA_HOST=0.0.0.0 para conectar desde el celular por Wi-Fi sin límites.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )

                    Button(
                        onClick = { onTestOllamaConnection(ollamaUrlInput) },
                        enabled = ollamaTestState !is OllamaTestState.Testing,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CobaltPrimary,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("settings_ai_ollama_test_btn")
                    ) {
                        if (ollamaTestState is OllamaTestState.Testing) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Probando conexión...", fontWeight = FontWeight.Bold, color = Color.White)
                        } else {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Probar Ollama y listar modelos", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }

                    when (ollamaTestState) {
                        is OllamaTestState.Success -> {
                            Surface(
                                color = EmeraldGreenContainer,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = ollamaTestState.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = OnEmeraldContainer,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                        is OllamaTestState.Error -> {
                            Surface(
                                color = CrimsonRedContainer,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = ollamaTestState.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnCrimsonContainer,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                        else -> Unit
                    }

                    val displayedModels = (ollamaInstalledModels + listOfNotNull(settings.ollamaModelName.takeIf { it.isNotBlank() }))
                        .distinct()
                    if (displayedModels.isNotEmpty()) {
                        Text(
                            text = "Selecciona el modelo instalado en tu PC:",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            displayedModels.forEach { modelName ->
                                val selected = settings.ollamaModelName == modelName
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectOllamaModel(ollamaUrlInput, modelName) },
                                    label = {
                                        Text(
                                            text = modelName,
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = WorkshopSurface,
                                        selectedContainerColor = EmeraldGreen,
                                        labelColor = InkPrimary,
                                        selectedLabelColor = Color.White
                                    ),
                                    modifier = Modifier.testTag("settings_ai_ollama_model_chip_$modelName")
                                )
                            }
                        }
                    }
                }

                AiEngineMode.GEMINI_CLOUD -> {
                    Text(
                        text = "Usa tu API Key gratuita de Google AI Studio para el Asistente Técnico en la nube y el Identificador de Modelo por Foto.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )

                    OutlinedTextField(
                        value = geminiApiKeyInput,
                        onValueChange = onGeminiApiKeyInputChange,
                        label = { Text("API Key Gemini (Google AI Studio)") },
                        placeholder = { Text("AIzaSy...") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_gemini_api_key_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onSaveGeminiKey,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CobaltPrimary,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("settings_save_gemini_key_btn")
                        ) {
                            Text("Guardar clave", fontWeight = FontWeight.Bold, color = Color.White)
                        }

                        OutlinedButton(
                            onClick = onOpenGoogleAiStudio,
                            border = BorderStroke(1.dp, CobaltPrimary),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("settings_open_aistudio_link_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.OpenInBrowser,
                                contentDescription = null,
                                tint = CobaltPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Google AI Studio", fontWeight = FontWeight.Bold, color = CobaltPrimary)
                        }
                    }

                    if (!geminiKeySavedFeedback.isNullOrBlank()) {
                        Text(
                            text = geminiKeySavedFeedback,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldGreen
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiAssistantSection(
    aiEngineSettings: AiEngineSettings,
    chatMessages: List<AiChatMessage>,
    chatReplyState: AiAssistantReplyState,
    quoteState: AiAssistantReplyState,
    quoteDraftText: String,
    initialClientName: String = "",
    initialClientPhone: String = "",
    initialDeviceModel: String = "",
    initialReportedIssue: String = "",
    initialSparePartName: String = "",
    initialEstimatedBudget: Double = 0.0,
    onOpenSettings: (() -> Unit)? = null,
    onSendDiagnosticQuestion: (Context, question: String, deviceModel: String, reportedIssue: String) -> Unit,
    onClearChat: () -> Unit,
    onGenerateWhatsAppQuote: (Context, WhatsAppQuoteDraftInput) -> Unit,
    onApplyInstantQuoteTemplate: (WhatsAppQuoteDraftInput) -> Unit,
    onUpdateQuoteDraftText: (String) -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    var subMode by remember { mutableStateOf(AiAssistantSubMode.DIAGNOSTIC_CHAT) }

    var chatDeviceInput by remember(initialDeviceModel) { mutableStateOf(initialDeviceModel) }
    var chatIssueInput by remember(initialReportedIssue) { mutableStateOf(initialReportedIssue) }
    var chatQuestionInput by remember { mutableStateOf("") }

    var quoteClientInput by remember(initialClientName) { mutableStateOf(initialClientName) }
    var quotePhoneInput by remember(initialClientPhone) { mutableStateOf(initialClientPhone) }
    var quoteDeviceInput by remember(initialDeviceModel) { mutableStateOf(initialDeviceModel) }
    var quoteRepairInput by remember(initialReportedIssue) { mutableStateOf(initialReportedIssue) }
    var quotePartInput by remember(initialSparePartName) { mutableStateOf(initialSparePartName) }
    var quotePriceInput by remember(initialEstimatedBudget) {
        mutableStateOf(
            if (initialEstimatedBudget > 0.0) {
                initialEstimatedBudget.toLong().takeIf { it.toDouble() == initialEstimatedBudget }?.toString()
                    ?: initialEstimatedBudget.toString()
            } else {
                ""
            }
        )
    }
    var quoteDelayInput by remember { mutableStateOf("En el día / 24 hs") }
    var quoteWarrantyInput by remember { mutableStateOf("30 días de garantía sobre la reparación") }

    val needsSetup = when (aiEngineSettings.mode) {
        AiEngineMode.OFFLINE_LOCAL -> !aiEngineSettings.hasOfflineModelConfigured
        AiEngineMode.OLLAMA_LOCAL -> aiEngineSettings.ollamaModelName.isBlank()
        AiEngineMode.GEMINI_CLOUD -> aiEngineSettings.geminiApiKey.isBlank()
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .spotlightTarget(SpotlightTargetId.DIAGNOSTIC_AI_ASSISTANT_SECTION)
            .testTag("ai_assistant_section"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Active Engine Card
        Card(
            colors = CardDefaults.cardColors(
                containerColor = if (needsSetup) AmberWarningContainer else CobaltContainer.copy(alpha = 0.65f)
            ),
            border = BorderStroke(
                1.dp,
                if (needsSetup) AmberWarning.copy(alpha = 0.6f) else CobaltPrimary.copy(alpha = 0.4f)
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Psychology,
                    contentDescription = null,
                    tint = if (needsSetup) AmberWarning else CobaltPrimary,
                    modifier = Modifier.size(24.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Asistente Técnico IA • ${aiEngineSettings.mode.badgeText}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (needsSetup) OnAmberContainer else OnCobaltContainer
                    )
                    Text(
                        text = aiEngineSettings.activeEngineSummary,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (needsSetup) OnAmberContainer else OnCobaltContainer,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (onOpenSettings != null) {
                    OutlinedButton(
                        onClick = onOpenSettings,
                        border = BorderStroke(1.dp, CobaltPrimary),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier
                            .heightIn(min = 44.dp)
                            .testTag("ai_assistant_open_settings_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = null,
                            tint = CobaltPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Motor IA", fontWeight = FontWeight.Bold, color = CobaltPrimary, fontSize = 12.sp)
                    }
                }
            }
        }

        // Inner Mode Switcher (Diagnostic Chat vs WhatsApp Quote Writer)
        Surface(
            color = WorkshopSurface,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, InkOutline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val chatSelected = subMode == AiAssistantSubMode.DIAGNOSTIC_CHAT
                Surface(
                    color = if (chatSelected) CobaltPrimary else Color.Transparent,
                    shape = RoundedCornerShape(9.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .clickable { subMode = AiAssistantSubMode.DIAGNOSTIC_CHAT }
                        .testTag("ai_subtab_chat")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Build,
                            contentDescription = null,
                            tint = if (chatSelected) Color.White else CobaltPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Diagnóstico IA",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (chatSelected) Color.White else InkPrimary
                        )
                    }
                }

                val quoteSelected = subMode == AiAssistantSubMode.WHATSAPP_QUOTE
                Surface(
                    color = if (quoteSelected) WhatsAppGreen else Color.Transparent,
                    shape = RoundedCornerShape(9.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .clickable { subMode = AiAssistantSubMode.WHATSAPP_QUOTE }
                        .testTag("ai_subtab_whatsapp")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Chat,
                            contentDescription = null,
                            tint = if (quoteSelected) Color.White else WhatsAppGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Presupuesto WA",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (quoteSelected) Color.White else InkPrimary
                        )
                    }
                }
            }
        }

        if (subMode == AiAssistantSubMode.DIAGNOSTIC_CHAT) {
            Card(
                colors = CardDefaults.cardColors(containerColor = WorkshopSurface),
                border = BorderStroke(1.dp, InkOutline),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Guía de Diagnóstico de Fallas (Hardware y Software)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = chatDeviceInput,
                            onValueChange = { chatDeviceInput = it },
                            label = { Text("Equipo (ej. A54 / Moto G52)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("ai_chat_device_input")
                        )
                        OutlinedTextField(
                            value = chatIssueInput,
                            onValueChange = { chatIssueInput = it },
                            label = { Text("Falla breve") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("ai_chat_issue_input")
                        )
                    }

                    Text(
                        text = "Consultas rápidas de taller:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = InkSecondary
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        WorkshopAiPromptBuilder.QUICK_DIAGNOSTIC_PROMPTS.forEachIndexed { idx, (label, prompt) ->
                            FilterChip(
                                selected = false,
                                onClick = {
                                    onSendDiagnosticQuestion(context, prompt, chatDeviceInput, chatIssueInput)
                                },
                                label = {
                                    Text(
                                        text = label,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = CobaltContainer.copy(alpha = 0.6f),
                                    labelColor = OnCobaltContainer
                                ),
                                modifier = Modifier.testTag("ai_quick_prompt_$idx")
                            )
                        }
                    }

                    if (chatMessages.isNotEmpty()) {
                        HorizontalDivider(color = InkOutline.copy(alpha = 0.6f))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            chatMessages.forEach { msg ->
                                val isUser = msg.role == AiChatRole.USER
                                Surface(
                                    color = if (isUser) CobaltPrimary else WorkshopBackground,
                                    shape = RoundedCornerShape(12.dp),
                                    border = if (isUser) null else BorderStroke(1.dp, InkOutline),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = if (isUser) "Técnico" else "TallerFix IA • ${msg.engineLabel}",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isUser) Color.White.copy(alpha = 0.85f) else CobaltPrimary
                                            )
                                            if (!isUser) {
                                                IconButton(
                                                    onClick = {
                                                        clipboardManager.setText(AnnotatedString(msg.text))
                                                        Toast.makeText(context, "Respuesta copiada", Toast.LENGTH_SHORT).show()
                                                    },
                                                    modifier = Modifier.size(32.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Filled.ContentCopy,
                                                        contentDescription = "Copiar respuesta",
                                                        tint = CobaltPrimary,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = msg.text,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = if (isUser) Color.White else InkPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (chatReplyState is AiAssistantReplyState.Generating) {
                        Surface(
                            color = InfoBlueContainer,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(
                                    color = InfoBlue,
                                    strokeWidth = 2.5.dp,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Analizando con ${chatReplyState.engineLabel}...",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = OnInfoBlueContainer
                                )
                            }
                        }
                    } else if (chatReplyState is AiAssistantReplyState.Error) {
                        Surface(
                            color = CrimsonRedContainer,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, CrimsonRed.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Warning,
                                        contentDescription = null,
                                        tint = CrimsonRed,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = chatReplyState.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = OnCrimsonContainer
                                    )
                                }
                                if (onOpenSettings != null) {
                                    TextButton(onClick = onOpenSettings) {
                                        Text("Ir a Ajustes > Motor IA", color = CrimsonRed, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = chatQuestionInput,
                        onValueChange = { chatQuestionInput = it },
                        label = { Text("Describe el síntoma, consumo en fuente o duda técnica...") },
                        minLines = 2,
                        maxLines = 4,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_chat_question_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val question = chatQuestionInput.trim()
                                if (question.isNotBlank()) {
                                    chatQuestionInput = ""
                                    onSendDiagnosticQuestion(context, question, chatDeviceInput, chatIssueInput)
                                }
                            },
                            enabled = chatQuestionInput.isNotBlank() && chatReplyState !is AiAssistantReplyState.Generating,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CobaltPrimary,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("ai_chat_send_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Consultar IA", fontWeight = FontWeight.Bold, color = Color.White)
                        }

                        if (chatMessages.isNotEmpty()) {
                            OutlinedButton(
                                onClick = onClearChat,
                                border = BorderStroke(1.dp, InkOutline),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("ai_chat_clear_btn")
                            ) {
                                Text("Limpiar", fontWeight = FontWeight.SemiBold, color = InkSecondary)
                            }
                        }
                    }
                }
            }
        } else {
            // WhatsApp Quote Writer Tab
            Card(
                colors = CardDefaults.cardColors(containerColor = WorkshopSurface),
                border = BorderStroke(1.dp, InkOutline),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Redactor Profesional de Presupuestos para WhatsApp",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = quoteClientInput,
                            onValueChange = { quoteClientInput = it },
                            label = { Text("Cliente") },
                            singleLine = true,
                            keyboardOptions = KeyboardCapitalization.Words.let {
                                KeyboardOptions(capitalization = it)
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("ai_wa_client_input")
                        )
                        OutlinedTextField(
                            value = quotePhoneInput,
                            onValueChange = { quotePhoneInput = it },
                            label = { Text("WhatsApp") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("ai_wa_phone_input")
                        )
                    }

                    OutlinedTextField(
                        value = quoteDeviceInput,
                        onValueChange = { quoteDeviceInput = it },
                        label = { Text("Equipo (ej. Samsung Galaxy A54 5G)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_wa_device_input")
                    )

                    OutlinedTextField(
                        value = quoteRepairInput,
                        onValueChange = { quoteRepairInput = it },
                        label = { Text("Falla / Trabajo a realizar") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_wa_repair_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = quotePartInput,
                            onValueChange = { quotePartInput = it },
                            label = { Text("Repuesto (opcional)") },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("ai_wa_part_input")
                        )
                        OutlinedTextField(
                            value = quotePriceInput,
                            onValueChange = { quotePriceInput = it },
                            label = { Text("Precio total") },
                            placeholder = { Text("85000") },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("ai_wa_price_input")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = quoteDelayInput,
                            onValueChange = { quoteDelayInput = it },
                            label = { Text("Demora") },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("ai_wa_delay_input")
                        )
                        OutlinedTextField(
                            value = quoteWarrantyInput,
                            onValueChange = { quoteWarrantyInput = it },
                            label = { Text("Garantía") },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("ai_wa_warranty_input")
                        )
                    }

                    val quoteInput = WhatsAppQuoteDraftInput(
                        clientName = quoteClientInput,
                        clientPhone = quotePhoneInput,
                        deviceModel = quoteDeviceInput,
                        repairOrFault = quoteRepairInput,
                        sparePartName = quotePartInput,
                        priceText = quotePriceInput,
                        estimatedDelay = quoteDelayInput,
                        warrantyText = quoteWarrantyInput
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onGenerateWhatsAppQuote(context, quoteInput) },
                            enabled = quoteState !is AiAssistantReplyState.Generating,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CobaltPrimary,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("ai_wa_generate_btn")
                        ) {
                            if (quoteState is AiAssistantReplyState.Generating) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Redactando...", fontWeight = FontWeight.Bold, color = Color.White)
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Redactar con IA", fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1)
                            }
                        }

                        OutlinedButton(
                            onClick = { onApplyInstantQuoteTemplate(quoteInput) },
                            border = BorderStroke(1.dp, CobaltPrimary),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("ai_wa_template_btn")
                        ) {
                            Text("Plantilla rápida", fontWeight = FontWeight.Bold, color = CobaltPrimary, maxLines = 1)
                        }
                    }

                    if (quoteState is AiAssistantReplyState.Error) {
                        Surface(
                            color = CrimsonRedContainer,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = quoteState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = OnCrimsonContainer,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    } else if (quoteState is AiAssistantReplyState.Success) {
                        Text(
                            text = "Generado con: ${quoteState.engineLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldGreen
                        )
                    }

                    OutlinedTextField(
                        value = quoteDraftText,
                        onValueChange = onUpdateQuoteDraftText,
                        label = { Text("Mensaje listo para WhatsApp (editable)") },
                        minLines = 5,
                        maxLines = 12,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_wa_draft_output")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                if (quoteDraftText.isNotBlank()) {
                                    clipboardManager.setText(AnnotatedString(quoteDraftText))
                                    Toast.makeText(context, "Presupuesto copiado", Toast.LENGTH_SHORT).show()
                                }
                            },
                            enabled = quoteDraftText.isNotBlank(),
                            border = BorderStroke(1.dp, CobaltPrimary),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("ai_wa_copy_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ContentCopy,
                                contentDescription = null,
                                tint = CobaltPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Copiar", fontWeight = FontWeight.Bold, color = CobaltPrimary)
                        }

                        Button(
                            onClick = {
                                WhatsAppHelper.openWhatsAppBudgetQuote(
                                    context = context,
                                    message = quoteDraftText,
                                    rawPhone = quotePhoneInput
                                ).onFailure { err ->
                                    Toast.makeText(
                                        context,
                                        err.localizedMessage ?: "No se pudo abrir WhatsApp",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            },
                            enabled = quoteDraftText.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = WhatsAppGreen,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("ai_wa_send_whatsapp_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Chat,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Enviar WhatsApp", fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

private fun formatMegabytes(bytes: Long): String {
    if (bytes <= 0L) return "0 MB"
    val mb = bytes / (1024.0 * 1024.0)
    return if (mb >= 1024.0) {
        String.format(Locale.US, "%.2f GB", mb / 1024.0)
    } else {
        String.format(Locale.US, "%.1f MB", mb)
    }
}
