package com.example.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.model.AiModelCandidate
import com.example.model.DeviceModelTechEntry
import com.example.model.GeminiModelIdentifyUiState
import com.example.model.GeminiModelIdentifierPrompt
import com.example.model.ModelTechnicalBrand
import com.example.model.ModelTechnicalSearchHelper
import com.example.model.SpotlightTargetId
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
import com.example.ui.theme.WorkshopBackground
import com.example.ui.theme.WorkshopSurface
import com.example.util.PhotoStorageHelper
import java.io.File

private enum class ModelIdentifierInnerTab {
    TECHNICAL_CODE,
    PHOTO_AI
}

@Composable
fun ModelIdentifierPanel(
    geminiApiKey: String,
    aiIdentifyState: GeminiModelIdentifyUiState,
    onAnalyzePhoto: (Context, Uri) -> Unit,
    onResetAiState: () -> Unit,
    onOpenSettings: (() -> Unit)? = null,
    onUseModel: (String) -> Unit,
    useModelButtonLabel: String = "Usar en Nueva Orden",
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var innerTab by remember { mutableStateOf(ModelIdentifierInnerTab.TECHNICAL_CODE) }
    var codeQuery by remember { mutableStateOf("") }
    var selectedBrand by remember { mutableStateOf<ModelTechnicalBrand?>(null) }

    var pendingCameraFile by remember { mutableStateOf<File?>(null) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    var selectedPhotoUri by remember { mutableStateOf<Uri?>(null) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val file = pendingCameraFile
        if (success && file != null && file.exists()) {
            val uri = Uri.fromFile(file)
            selectedPhotoUri = uri
            onResetAiState()
            if (geminiApiKey.isNotBlank()) {
                onAnalyzePhoto(context, uri)
            }
        } else {
            file?.delete()
        }
        pendingCameraFile = null
        pendingCameraUri = null
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedPhotoUri = uri
            onResetAiState()
            if (geminiApiKey.isNotBlank()) {
                onAnalyzePhoto(context, uri)
            }
        }
    }

    val filteredModels = remember(codeQuery, selectedBrand) {
        ModelTechnicalSearchHelper.search(codeQuery, selectedBrand)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = WorkshopSurface),
            border = BorderStroke(1.dp, CobaltPrimary.copy(alpha = 0.45f)),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .spotlightTarget(SpotlightTargetId.DIAGNOSTIC_MODEL_IDENTIFIER_SECTION)
                .testTag("model_identifier_hero_card")
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = CobaltContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.QrCodeScanner,
                                contentDescription = null,
                                tint = CobaltPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Identificador de Modelo",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary
                        )
                        Text(
                            text = "Busca por código técnico de tapa/bandeja SIM o analiza una foto trasera con Gemini IA.",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                    }
                }

                Surface(
                    color = WorkshopBackground,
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
                        val codeSelected = innerTab == ModelIdentifierInnerTab.TECHNICAL_CODE
                        Surface(
                            color = if (codeSelected) CobaltPrimary else Color.Transparent,
                            shape = RoundedCornerShape(9.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .clickable { innerTab = ModelIdentifierInnerTab.TECHNICAL_CODE }
                                .testTag("model_id_tab_code")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Search,
                                    contentDescription = null,
                                    tint = if (codeSelected) Color.White else CobaltPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Por Código",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (codeSelected) Color.White else InkPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        val photoSelected = innerTab == ModelIdentifierInnerTab.PHOTO_AI
                        Surface(
                            color = if (photoSelected) CobaltPrimary else Color.Transparent,
                            shape = RoundedCornerShape(9.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .clickable { innerTab = ModelIdentifierInnerTab.PHOTO_AI }
                                .testTag("model_id_tab_photo")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = if (photoSelected) Color.White else CobaltPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Por Foto (IA)",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (photoSelected) Color.White else InkPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        if (innerTab == ModelIdentifierInnerTab.TECHNICAL_CODE) {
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
                    OutlinedTextField(
                        value = codeQuery,
                        onValueChange = { codeQuery = it },
                        label = { Text("Código técnico o nombre") },
                        placeholder = { Text("Ej. SM-A145M, sma145, XT2343, 23129, A2633...") },
                        leadingIcon = {
                            Icon(Icons.Filled.Search, contentDescription = null, tint = CobaltPrimary)
                        },
                        trailingIcon = {
                            if (codeQuery.isNotBlank()) {
                                IconButton(onClick = { codeQuery = "" }) {
                                    Icon(Icons.Filled.Close, contentDescription = "Limpiar búsqueda", tint = InkSecondary)
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("model_id_code_search_input")
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            val allSelected = selectedBrand == null
                            FilterChip(
                                selected = allSelected,
                                onClick = { selectedBrand = null },
                                label = { Text("Todas (${ModelTechnicalSearchHelper.search(codeQuery, null).size})") },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = WorkshopBackground,
                                    selectedContainerColor = CobaltPrimary,
                                    labelColor = InkPrimary,
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                        items(ModelTechnicalBrand.entries, key = { it.name }) { brand ->
                            val selected = selectedBrand == brand
                            FilterChip(
                                selected = selected,
                                onClick = { selectedBrand = if (selected) null else brand },
                                label = { Text(brand.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = WorkshopBackground,
                                    selectedContainerColor = CobaltPrimary,
                                    labelColor = InkPrimary,
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("model_id_brand_${brand.name}")
                            )
                        }
                    }

                    Text(
                        text = "${filteredModels.size} modelo(s) en catálogo offline (sin guiones ni mayúsculas requeridas)",
                        style = MaterialTheme.typography.labelMedium,
                        color = InkSecondary
                    )
                }
            }

            if (filteredModels.isEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = WorkshopSurface),
                    border = BorderStroke(1.dp, InkOutline),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "No encontramos ese código en el catálogo offline.",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary
                        )
                        Text(
                            text = "Prueba sin sufijos finales o usa \"Por Foto (IA)\" para identificar el equipo por su tapa o módulo de cámaras.",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                        OutlinedButton(
                            onClick = { innerTab = ModelIdentifierInnerTab.PHOTO_AI },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = CobaltPrimary)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Probar Identificar por Foto (IA)", fontWeight = FontWeight.Bold, color = CobaltPrimary)
                        }
                    }
                }
            } else {
                filteredModels.forEach { entry ->
                    TechModelResultCard(
                        entry = entry,
                        buttonLabel = useModelButtonLabel,
                        onUseModel = { onUseModel(entry.commercialName) }
                    )
                }
            }
        } else {
            // PHOTO AI TAB
            if (geminiApiKey.isBlank()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = AmberWarningContainer),
                    border = BorderStroke(1.dp, AmberWarning),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("model_id_missing_key_card")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Warning,
                                contentDescription = null,
                                tint = AmberWarning,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Falta configurar tu API Key de Gemini",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = OnAmberContainer
                            )
                        }
                        Text(
                            text = "Para analizar fotos de equipos con IA (Gemini 2.5 Flash), pega tu clave gratuita de Google AI Studio en Ajustes → \"API Key Gemini (Identificador por Foto)\".",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnAmberContainer
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (onOpenSettings != null) {
                                Button(
                                    onClick = onOpenSettings,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = CobaltPrimary,
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("model_id_open_settings_btn")
                                ) {
                                    Icon(Icons.Filled.Settings, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Ir a Ajustes", fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                            OutlinedButton(
                                onClick = {
                                    runCatching {
                                        context.startActivity(
                                            Intent(
                                                Intent.ACTION_VIEW,
                                                Uri.parse(GeminiModelIdentifierPrompt.GOOGLE_AI_STUDIO_APIKEY_URL)
                                            )
                                        )
                                    }.onFailure {
                                        Toast.makeText(context, "No se pudo abrir el navegador", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                border = BorderStroke(1.dp, OnAmberContainer),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("model_id_get_key_link_btn")
                            ) {
                                Icon(Icons.Filled.OpenInBrowser, contentDescription = null, tint = OnAmberContainer, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Obtener clave", fontWeight = FontWeight.Bold, color = OnAmberContainer)
                            }
                        }
                    }
                }
            }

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
                        text = "Saca o sube una foto clara del equipo (módulo de cámaras, tapa o marco lateral)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                runCatching {
                                    val dest = PhotoStorageHelper.createCameraPhotoDestination(context)
                                    pendingCameraFile = dest.first
                                    pendingCameraUri = dest.second
                                    cameraLauncher.launch(dest.second)
                                }.onFailure { err ->
                                    Toast.makeText(
                                        context,
                                        "No se pudo abrir la cámara: ${err.localizedMessage}",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CobaltPrimary,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("model_id_camera_btn")
                        ) {
                            Icon(Icons.Filled.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Tomar foto", fontWeight = FontWeight.Bold, color = Color.White)
                        }

                        OutlinedButton(
                            onClick = {
                                galleryLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            border = BorderStroke(1.dp, CobaltPrimary),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("model_id_gallery_btn")
                        ) {
                            Icon(Icons.Filled.PhotoLibrary, contentDescription = null, tint = CobaltPrimary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Galería", fontWeight = FontWeight.Bold, color = CobaltPrimary)
                        }
                    }

                    if (selectedPhotoUri != null) {
                        Surface(
                            color = WorkshopBackground,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, InkOutline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            AsyncImage(
                                model = selectedPhotoUri,
                                contentDescription = "Foto del equipo a identificar",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(190.dp)
                            )
                        }

                        Button(
                            onClick = { onAnalyzePhoto(context, selectedPhotoUri!!) },
                            enabled = aiIdentifyState !is GeminiModelIdentifyUiState.Analyzing,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldGreen,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("model_id_analyze_btn")
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (aiIdentifyState is GeminiModelIdentifyUiState.Analyzing) {
                                    "Analizando con Gemini 2.5 Flash..."
                                } else {
                                    "Identificar modelo con IA"
                                },
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            when (aiIdentifyState) {
                is GeminiModelIdentifyUiState.Idle -> Unit
                is GeminiModelIdentifyUiState.Analyzing -> {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = InfoBlueContainer),
                        border = BorderStroke(1.dp, InfoBlue.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = InfoBlue,
                                strokeWidth = 2.5.dp
                            )
                            Text(
                                text = "Comprimiendo foto y consultando a Gemini 2.5 Flash...",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = OnInfoBlueContainer
                            )
                        }
                    }
                }
                is GeminiModelIdentifyUiState.MissingApiKey -> {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CrimsonRedContainer),
                        border = BorderStroke(1.dp, CrimsonRed.copy(alpha = 0.55f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = aiIdentifyState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = OnCrimsonContainer
                            )
                            if (onOpenSettings != null) {
                                Button(
                                    onClick = onOpenSettings,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = CobaltPrimary,
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Text("Abrir Ajustes", fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                        }
                    }
                }
                is GeminiModelIdentifyUiState.Error -> {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CrimsonRedContainer),
                        border = BorderStroke(1.dp, CrimsonRed.copy(alpha = 0.55f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = aiIdentifyState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = OnCrimsonContainer,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
                is GeminiModelIdentifyUiState.Success -> {
                    Text(
                        text = "Top ${aiIdentifyState.candidates.size} modelos probables (verifica los detalles visuales):",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary
                    )
                    aiIdentifyState.candidates.forEachIndexed { idx, candidate ->
                        AiModelCandidateCard(
                            rank = idx + 1,
                            candidate = candidate,
                            buttonLabel = useModelButtonLabel,
                            onUseModel = { onUseModel(candidate.commercialName) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TechModelResultCard(
    entry: DeviceModelTechEntry,
    buttonLabel: String,
    onUseModel: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = WorkshopSurface),
        border = BorderStroke(1.dp, InkOutline),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tech_model_card_${entry.technicalCode}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = CobaltContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = entry.brand.label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = OnCobaltContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Surface(
                    color = WorkshopBackground,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, InkOutline)
                ) {
                    Text(
                        text = entry.technicalCode,
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = CobaltPrimary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = entry.commercialName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = InkPrimary
            )

            if (entry.variantNote.isNotBlank()) {
                Text(
                    text = entry.variantNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary
                )
            }

            Button(
                onClick = onUseModel,
                colors = ButtonDefaults.buttonColors(
                    containerColor = CobaltPrimary,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("use_tech_model_${entry.technicalCode}")
            ) {
                Icon(Icons.Filled.AddCircleOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = buttonLabel, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}

@Composable
private fun AiModelCandidateCard(
    rank: Int,
    candidate: AiModelCandidate,
    buttonLabel: String,
    onUseModel: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = WorkshopSurface),
        border = BorderStroke(1.dp, if (rank == 1) EmeraldGreen else InkOutline),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ai_candidate_card_$rank")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = if (rank == 1) EmeraldGreenContainer else CobaltContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "#$rank · ${candidate.brand} (${candidate.confidence})",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (rank == 1) OnEmeraldContainer else OnCobaltContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Surface(
                    color = WorkshopBackground,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, InkOutline)
                ) {
                    Text(
                        text = candidate.technicalCode,
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = CobaltPrimary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Filled.Smartphone, contentDescription = null, tint = CobaltPrimary, modifier = Modifier.size(18.dp))
                Text(
                    text = candidate.commercialName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary
                )
            }

            Text(
                text = "Cómo confirmarlo: ${candidate.visualCues}",
                style = MaterialTheme.typography.bodySmall,
                color = InkSecondary
            )

            Button(
                onClick = onUseModel,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (rank == 1) EmeraldGreen else CobaltPrimary,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("use_ai_model_$rank")
            ) {
                Icon(Icons.Filled.AddCircleOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = buttonLabel, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}

@Composable
fun ModelIdentifierPickerDialog(
    geminiApiKey: String,
    aiIdentifyState: GeminiModelIdentifyUiState,
    onAnalyzePhoto: (Context, Uri) -> Unit,
    onResetAiState: () -> Unit,
    onOpenSettings: (() -> Unit)? = null,
    onSelectModel: (String) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = WorkshopBackground,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, InkOutline),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 20.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Surface(color = CobaltPrimary, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "¿No sabés el modelo?",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "Busca por código o identifica con foto IA",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.88f)
                            )
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("model_id_dialog_close_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Cerrar identificador",
                                tint = Color.White
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 580.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp)
                ) {
                    ModelIdentifierPanel(
                        geminiApiKey = geminiApiKey,
                        aiIdentifyState = aiIdentifyState,
                        onAnalyzePhoto = onAnalyzePhoto,
                        onResetAiState = onResetAiState,
                        onOpenSettings = onOpenSettings,
                        onUseModel = { chosenName ->
                            onSelectModel(chosenName)
                            onDismiss()
                        },
                        useModelButtonLabel = "Usar este modelo"
                    )
                }
            }
        }
    }
}
