package com.example.ui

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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Handyman
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Nfc
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PowerOff
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import android.content.Context
import android.net.Uri
import androidx.compose.ui.unit.dp
import com.example.model.AiAssistantReplyState
import com.example.model.AiChatMessage
import com.example.model.AiEngineSettings
import com.example.model.DiagnosticCategory
import com.example.model.FrequentClient
import com.example.model.GeminiModelIdentifyUiState
import com.example.model.RepairOrder
import com.example.model.TechnicianTip
import com.example.model.WhatsAppQuoteDraftInput
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.QrCodeScanner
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
import com.example.util.Formatters

enum class DiagnosticSubTab {
    GUIDES,
    FRP,
    CODES_IMEI,
    MODEL_IDENTIFIER,
    AI_ASSISTANT
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DiagnosticScreen(
    uiState: DiagnosticUiState,
    isOrderContext: Boolean,
    onSelectCategory: (DiagnosticCategory) -> Unit,
    onToggleStep: (stepIndex: Int, completed: Boolean) -> Unit,
    onResetChecklist: () -> Unit,
    onSaveTip: (id: Long, category: DiagnosticCategory, title: String, content: String) -> Unit,
    onDeleteTip: (Long) -> Unit,
    frequentClients: List<FrequentClient> = emptyList(),
    orders: List<RepairOrder> = emptyList(),
    orderClientPhone: String = "",
    orderClientName: String = "",
    orderSparePartName: String = "",
    orderEstimatedBudget: Double = 0.0,
    onBackClick: (() -> Unit)? = null,
    onOpenUpdatesClick: (() -> Unit)? = null,
    onOpenSettingsClick: (() -> Unit)? = null,
    isLoggedIn: Boolean = false,
    isVipActive: Boolean = false,
    onOpenAccountVipClick: (() -> Unit)? = null,
    geminiApiKey: String = "",
    aiIdentifyState: GeminiModelIdentifyUiState = GeminiModelIdentifyUiState.Idle,
    onAnalyzeModelPhoto: (Context, Uri) -> Unit = { _, _ -> },
    onResetAiModelSearch: () -> Unit = {},
    onUseModelInNewOrder: (String) -> Unit = {},
    aiEngineSettings: AiEngineSettings = AiEngineSettings(),
    aiChatMessages: List<AiChatMessage> = emptyList(),
    aiChatReplyState: AiAssistantReplyState = AiAssistantReplyState.Idle,
    aiQuoteState: AiAssistantReplyState = AiAssistantReplyState.Idle,
    aiQuoteDraftText: String = "",
    onSendAiDiagnosticQuestion: (Context, String, String, String) -> Unit = { _, _, _, _ -> },
    onClearAiChat: () -> Unit = {},
    onGenerateAiWhatsAppQuote: (Context, WhatsAppQuoteDraftInput) -> Unit = { _, _ -> },
    onApplyInstantWhatsAppQuoteTemplate: (WhatsAppQuoteDraftInput) -> Unit = {},
    onUpdateAiQuoteDraftText: (String) -> Unit = {},
    initialSubTab: DiagnosticSubTab = DiagnosticSubTab.GUIDES,
    tourFocusHardwareTrigger: Int = 0,
    tourSubTab: DiagnosticSubTab? = null,
    tourSubTabTrigger: Int = 0,
    bottomBar: @Composable () -> Unit = {}
) {
    var activeSubTab by remember(uiState.orderContextCode, initialSubTab) { mutableStateOf(initialSubTab) }
    var editingTip by remember { mutableStateOf<TechnicianTip?>(null) }
    var showTipDialog by remember { mutableStateOf(false) }
    var pendingDeleteTip by remember { mutableStateOf<TechnicianTip?>(null) }
    var showAllCategoriesDialog by remember { mutableStateOf(false) }
    var showHardwareTestHub by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()
    LaunchedEffect(tourFocusHardwareTrigger) {
        if (tourFocusHardwareTrigger > 0) {
            showHardwareTestHub = false
            activeSubTab = DiagnosticSubTab.GUIDES
            listState.animateScrollToItem(0)
        }
    }
    LaunchedEffect(tourSubTabTrigger, tourSubTab) {
        if (tourSubTabTrigger > 0 && tourSubTab != null) {
            showHardwareTestHub = false
            activeSubTab = tourSubTab
            listState.animateScrollToItem(0)
        }
    }

    val categoryRowState = rememberLazyListState()
    LaunchedEffect(uiState.selectedCategory) {
        val index = DiagnosticCategory.entries.indexOf(uiState.selectedCategory)
        if (index >= 0) {
            categoryRowState.animateScrollToItem(index)
        }
    }

    if (showAllCategoriesDialog) {
        AllCategoriesDialog(
            selectedCategory = uiState.selectedCategory,
            onSelect = { category ->
                showAllCategoriesDialog = false
                onSelectCategory(category)
            },
            onDismiss = { showAllCategoriesDialog = false }
        )
    }

    if (showTipDialog) {
        TechnicianTipDialog(
            category = uiState.selectedCategory,
            existingTip = editingTip,
            onSave = { id, title, content ->
                onSaveTip(id, uiState.selectedCategory, title, content)
                showTipDialog = false
                editingTip = null
            },
            onDismiss = {
                showTipDialog = false
                editingTip = null
            }
        )
    }

    if (pendingDeleteTip != null) {
        val target = pendingDeleteTip!!
        WorkshopDeleteConfirmDialog(
            title = "Eliminar consejo propio",
            message = "Se eliminará la nota \"${target.title}\" de ${uiState.selectedCategory.title}.",
            onConfirm = {
                onDeleteTip(target.id)
                pendingDeleteTip = null
            },
            onDismiss = { pendingDeleteTip = null }
        )
    }

    if (showHardwareTestHub) {
        HardwareTestHubDialog(
            onDismiss = { showHardwareTestHub = false }
        )
    }

    val totalSteps = uiState.guide.safeStepByStep.size
    val completedCount = uiState.completedStepIndices.count { it in 0 until totalSteps }
    val completionProgress = if (totalSteps > 0) completedCount.toFloat() / totalSteps else 0f

    Scaffold(
        containerColor = WorkshopBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CobaltPrimary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                ),
                navigationIcon = {
                    if (isOrderContext && onBackClick != null) {
                        IconButton(
                            onClick = onBackClick,
                            modifier = Modifier.testTag("diagnostic_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Volver al detalle",
                                tint = Color.White
                            )
                        }
                    }
                },
                title = {
                    Column {
                        Text(
                            text = if (isOrderContext) "Asistente Técnico" else "Guía de Diagnóstico",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = if (isOrderContext && !uiState.orderContextCode.isNullOrBlank()) {
                                "${uiState.orderContextCode} • ${uiState.orderDeviceModel.orEmpty()}"
                            } else {
                                "Base técnica 100% offline"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                    }
                },
                actions = {
                    if (!isOrderContext) {
                        if (onOpenAccountVipClick != null) {
                            AccountVipTopBarPill(
                                isLoggedIn = isLoggedIn,
                                isVipActive = isVipActive,
                                onClick = onOpenAccountVipClick
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                        if (onOpenUpdatesClick != null) {
                            IconButton(
                                onClick = onOpenUpdatesClick,
                                modifier = Modifier.testTag("diagnostic_updates_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.SystemUpdate,
                                    contentDescription = "Buscar actualizaciones",
                                    tint = Color.White
                                )
                            }
                        }
                        if (onOpenSettingsClick != null) {
                            IconButton(
                                onClick = onOpenSettingsClick,
                                modifier = Modifier.testTag("diagnostic_settings_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Settings,
                                    contentDescription = "Ajustes",
                                    tint = Color.White
                                )
                            }
                        }
                    }
                }
            )
        },
        bottomBar = bottomBar
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (isOrderContext && !uiState.orderReportedIssue.isNullOrBlank()) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CobaltContainer),
                            border = BorderStroke(1.dp, CobaltPrimary.copy(alpha = 0.45f)),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("diagnostic_order_context_banner")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Lightbulb,
                                        contentDescription = null,
                                        tint = CobaltPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Diagnóstico inteligente de la orden ${uiState.orderContextCode.orEmpty()}",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = OnCobaltContainer
                                    )
                                }
                                Text(
                                    text = "Falla reportada: \"${uiState.orderReportedIssue}\"",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = OnCobaltContainer
                                )
                                if (uiState.autoDetectedCategory != null) {
                                    Surface(
                                        color = CobaltPrimary,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = "Categoría sugerida: ${uiState.autoDetectedCategory.title}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Segmented Sub-Tab Switcher (2x2 grid for clean readability on all screens)
                item {
                    Surface(
                        color = WorkshopSurface,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, InkOutline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                val guidesSelected = activeSubTab == DiagnosticSubTab.GUIDES
                                Surface(
                                    color = if (guidesSelected) CobaltPrimary else Color.Transparent,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { activeSubTab = DiagnosticSubTab.GUIDES }
                                        .testTag("diag_tab_guides")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Lightbulb,
                                            contentDescription = null,
                                            tint = if (guidesSelected) Color.White else InkSecondary,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = "Guías (${DiagnosticCategory.entries.size})",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (guidesSelected) Color.White else InkSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                val frpSelected = activeSubTab == DiagnosticSubTab.FRP
                                Surface(
                                    color = if (frpSelected) CobaltPrimary else Color.Transparent,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { activeSubTab = DiagnosticSubTab.FRP }
                                        .testTag("diag_tab_frp_recovery")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Security,
                                            contentDescription = null,
                                            tint = if (frpSelected) Color.White else CobaltPrimary,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = "Recup. FRP",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (frpSelected) Color.White else InkPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                val codesSelected = activeSubTab == DiagnosticSubTab.CODES_IMEI
                                Surface(
                                    color = if (codesSelected) CobaltPrimary else Color.Transparent,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { activeSubTab = DiagnosticSubTab.CODES_IMEI }
                                        .testTag("diag_tab_codes_imei")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Dialpad,
                                            contentDescription = null,
                                            tint = if (codesSelected) Color.White else CobaltPrimary,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = "Códigos/IMEI",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (codesSelected) Color.White else InkPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                val modelIdSelected = activeSubTab == DiagnosticSubTab.MODEL_IDENTIFIER
                                Surface(
                                    color = if (modelIdSelected) CobaltPrimary else Color.Transparent,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { activeSubTab = DiagnosticSubTab.MODEL_IDENTIFIER }
                                        .testTag("diag_tab_model_identifier")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.QrCodeScanner,
                                            contentDescription = null,
                                            tint = if (modelIdSelected) Color.White else CobaltPrimary,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = "Identificar Modelo",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (modelIdSelected) Color.White else InkPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }

                            val aiSelected = activeSubTab == DiagnosticSubTab.AI_ASSISTANT
                            Surface(
                                color = if (aiSelected) CobaltPrimary else CobaltContainer.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { activeSubTab = DiagnosticSubTab.AI_ASSISTANT }
                                    .testTag("diag_tab_ai_assistant")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Psychology,
                                        contentDescription = null,
                                        tint = if (aiSelected) Color.White else CobaltPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "✨ Asistente Técnico IA (${aiEngineSettings.mode.shortLabel})",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = if (aiSelected) Color.White else OnCobaltContainer,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = WorkshopSurface),
                        border = BorderStroke(1.dp, CobaltPrimary.copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .spotlightTarget(com.example.model.SpotlightTargetId.DIAGNOSTIC_HARDWARE_TEST_CARD)
                            .testTag("diag_hardware_test_card")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                color = CobaltContainer,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.PhoneAndroid,
                                        contentDescription = null,
                                        tint = CobaltPrimary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "Test de Hardware",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = InkPrimary
                                )
                                Text(
                                    text = "Pantalla, táctil, vibración, parlantes y micrófono sin apps externas.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary
                                )
                            }
                            Button(
                                onClick = { showHardwareTestHub = true },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CobaltPrimary,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("diag_open_hardware_test_button")
                            ) {
                                Text(
                                    text = "Probar",
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }

                when (activeSubTab) {
                    DiagnosticSubTab.FRP -> {
                        item {
                            FrpRecoveryAssistantSection(
                                initialPhone = orderClientPhone,
                                initialClientName = orderClientName,
                                initialDeviceModel = uiState.orderDeviceModel.orEmpty(),
                                frequentClients = frequentClients
                            )
                        }
                    }
                    DiagnosticSubTab.CODES_IMEI -> {
                        item {
                            SecretCodesAndImeiSection(orders = orders)
                        }
                    }
                    DiagnosticSubTab.MODEL_IDENTIFIER -> {
                        item {
                            ModelIdentifierPanel(
                                geminiApiKey = geminiApiKey,
                                aiIdentifyState = aiIdentifyState,
                                onAnalyzePhoto = onAnalyzeModelPhoto,
                                onResetAiState = onResetAiModelSearch,
                                onOpenSettings = onOpenSettingsClick,
                                onUseModel = onUseModelInNewOrder
                            )
                        }
                    }
                    DiagnosticSubTab.AI_ASSISTANT -> {
                        item {
                            AiAssistantSection(
                                aiEngineSettings = aiEngineSettings,
                                chatMessages = aiChatMessages,
                                chatReplyState = aiChatReplyState,
                                quoteState = aiQuoteState,
                                quoteDraftText = aiQuoteDraftText,
                                initialClientName = orderClientName,
                                initialClientPhone = orderClientPhone,
                                initialDeviceModel = uiState.orderDeviceModel.orEmpty(),
                                initialReportedIssue = uiState.orderReportedIssue.orEmpty(),
                                initialSparePartName = orderSparePartName,
                                initialEstimatedBudget = orderEstimatedBudget,
                                onOpenSettings = onOpenSettingsClick,
                                onSendDiagnosticQuestion = onSendAiDiagnosticQuestion,
                                onClearChat = onClearAiChat,
                                onGenerateWhatsAppQuote = onGenerateAiWhatsAppQuote,
                                onApplyInstantQuoteTemplate = onApplyInstantWhatsAppQuoteTemplate,
                                onUpdateQuoteDraftText = onUpdateAiQuoteDraftText
                            )
                        }
                    }
                    DiagnosticSubTab.GUIDES -> {
                // Category Selector Pills
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Categoría de falla (${DiagnosticCategory.entries.size})",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = InkPrimary
                            )
                            TextButton(
                                onClick = { showAllCategoriesDialog = true },
                                modifier = Modifier.testTag("show_all_categories_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.GridView,
                                    contentDescription = null,
                                    tint = CobaltPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Ver todas",
                                    color = CobaltPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        LazyRow(
                            state = categoryRowState,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(DiagnosticCategory.entries, key = { it.name }) { category ->
                                val selected = uiState.selectedCategory == category
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectCategory(category) },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = categoryIcon(category),
                                            contentDescription = null,
                                            tint = if (selected) Color.White else CobaltPrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = category.shortTitle,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) Color.White else InkPrimary
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = WorkshopSurface,
                                        selectedContainerColor = CobaltPrimary,
                                        labelColor = InkPrimary,
                                        selectedLabelColor = Color.White
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = selected,
                                        borderColor = InkOutline,
                                        selectedBorderColor = CobaltPrimary
                                    ),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("diag_category_${category.name}")
                                )
                            }
                        }

                        // Active category header card
                        Card(
                            colors = CardDefaults.cardColors(containerColor = WorkshopSurface),
                            border = BorderStroke(1.dp, InkOutline),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    color = CobaltContainer,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.size(46.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = categoryIcon(uiState.selectedCategory),
                                            contentDescription = null,
                                            tint = CobaltPrimary,
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = uiState.selectedCategory.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = InkPrimary
                                    )
                                    Text(
                                        text = uiState.selectedCategory.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkSecondary
                                    )
                                }
                            }
                        }

                        if (uiState.selectedCategory == DiagnosticCategory.SOFTWARE_FLASH) {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = CobaltContainer),
                                border = BorderStroke(1.dp, CobaltPrimary.copy(alpha = 0.5f)),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("software_frp_quick_card")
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
                                            imageVector = Icons.Filled.Security,
                                            contentDescription = null,
                                            tint = CobaltPrimary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = "Recuperación de Cuenta Google / iCloud (FRP)",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = OnCobaltContainer
                                        )
                                    }
                                    Text(
                                        text = "Guía interactiva de 4 pasos legítimos (PIN anterior, recuperación por SMS, alerta 24h y soporte oficial de marca).",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = OnCobaltContainer
                                    )
                                    Button(
                                        onClick = { activeSubTab = DiagnosticSubTab.FRP },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = CobaltPrimary,
                                            contentColor = Color.White
                                        ),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .testTag("open_frp_assistant_from_software_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Security,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Abrir Asistente de Recuperación (4 pasos)",
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Urgent Warning Banner
                val warningText = uiState.guide.urgentWarning
                if (!warningText.isNullOrBlank()) {
                    item {
                        val isCritical = uiState.selectedCategory == DiagnosticCategory.WATER_DAMAGE ||
                            uiState.selectedCategory == DiagnosticCategory.NO_POWER ||
                            uiState.selectedCategory == DiagnosticCategory.MICROSOLDERING ||
                            uiState.selectedCategory == DiagnosticCategory.DATA_RECOVERY ||
                            uiState.selectedCategory == DiagnosticCategory.IDLE_DRAIN_HEAT
                        Surface(
                            color = if (isCritical) CrimsonRedContainer else AmberWarningContainer,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                1.5.dp,
                                if (isCritical) CrimsonRed.copy(alpha = 0.5f) else AmberWarning.copy(alpha = 0.5f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Warning,
                                    contentDescription = "Precaución importante",
                                    tint = if (isCritical) CrimsonRed else AmberWarning,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = warningText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isCritical) OnCrimsonContainer else OnAmberContainer
                                )
                            }
                        }
                    }
                }

                // (A) Posibles causas
                item {
                    DiagnosticSectionCard(
                        badge = "A",
                        title = "Posibles causas",
                        icon = Icons.Filled.ReportProblem,
                        accentColor = CobaltPrimary,
                        containerColor = CobaltContainer,
                        onContainerColor = OnCobaltContainer
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            uiState.guide.possibleCauses.forEach { cause ->
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Text(
                                        text = "•",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = CobaltPrimary
                                    )
                                    Text(
                                        text = cause,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = InkPrimary
                                    )
                                }
                            }
                        }
                    }
                }

                // (B) Qué medir y cómo diagnosticar
                item {
                    DiagnosticSectionCard(
                        badge = "B",
                        title = "Qué medir y cómo diagnosticar",
                        icon = Icons.Filled.Speed,
                        accentColor = InfoBlue,
                        containerColor = InfoBlueContainer,
                        onContainerColor = OnInfoBlueContainer
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            uiState.guide.measurementAndDiagnosis.forEachIndexed { index, step ->
                                Surface(
                                    color = WorkshopBackground,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, InkOutline.copy(alpha = 0.7f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Surface(
                                            color = InfoBlue,
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = "M${index + 1}",
                                                fontFamily = JetBrainsMonoFontFamily,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                            )
                                        }
                                        Text(
                                            text = step,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = InkPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // (C) Herramientas necesarias
                item {
                    DiagnosticSectionCard(
                        badge = "C",
                        title = "Herramientas necesarias",
                        icon = Icons.Filled.Handyman,
                        accentColor = AmberWarning,
                        containerColor = AmberWarningContainer,
                        onContainerColor = OnAmberContainer
                    ) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            uiState.guide.requiredTools.forEach { tool ->
                                Surface(
                                    color = WorkshopBackground,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, InkOutline)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Build,
                                            contentDescription = null,
                                            tint = AmberWarning,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = tool,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = InkPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // (D) Paso a paso seguro y precauciones (Checklist interactiva)
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = WorkshopSurface),
                        border = BorderStroke(1.dp, InkOutline),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Surface(
                                        color = EmeraldGreen,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = "D",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = "Paso a paso seguro y precauciones",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = InkPrimary
                                        )
                                        Text(
                                            text = "$completedCount de $totalSteps pasos completados",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (completedCount == totalSteps && totalSteps > 0) {
                                                EmeraldGreen
                                            } else {
                                                InkSecondary
                                            },
                                            fontWeight = if (completedCount == totalSteps && totalSteps > 0) {
                                                FontWeight.Bold
                                            } else {
                                                FontWeight.Normal
                                            }
                                        )
                                    }
                                }

                                if (completedCount > 0) {
                                    TextButton(
                                        onClick = onResetChecklist,
                                        modifier = Modifier.testTag("reset_checklist_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Refresh,
                                            contentDescription = null,
                                            tint = CobaltPrimary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Reiniciar",
                                            color = CobaltPrimary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }

                            LinearProgressIndicator(
                                progress = { completionProgress },
                                color = EmeraldGreen,
                                trackColor = WorkshopBackground,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            )

                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                uiState.guide.safeStepByStep.forEachIndexed { index, stepText ->
                                    val isChecked = index in uiState.completedStepIndices
                                    val shape = RoundedCornerShape(12.dp)
                                    Surface(
                                        color = if (isChecked) {
                                            EmeraldGreenContainer.copy(alpha = 0.75f)
                                        } else {
                                            WorkshopBackground
                                        },
                                        shape = shape,
                                        border = BorderStroke(
                                            width = 1.dp,
                                            color = if (isChecked) {
                                                EmeraldGreen.copy(alpha = 0.6f)
                                            } else {
                                                InkOutline
                                            }
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 52.dp)
                                            .clip(shape)
                                            .clickable {
                                                onToggleStep(index, !isChecked)
                                            }
                                            .testTag("diag_step_checkbox_$index")
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 10.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.Top,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Checkbox(
                                                checked = isChecked,
                                                onCheckedChange = { checked ->
                                                    onToggleStep(index, checked)
                                                },
                                                colors = CheckboxDefaults.colors(
                                                    checkedColor = EmeraldGreen,
                                                    uncheckedColor = InkSecondary,
                                                    checkmarkColor = Color.White
                                                ),
                                                modifier = Modifier.size(24.dp)
                                            )
                                            Column(
                                                modifier = Modifier.weight(1f),
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Row(
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = "Paso ${index + 1}",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (isChecked) OnEmeraldContainer else CobaltPrimary
                                                    )
                                                    if (isChecked) {
                                                        Surface(
                                                            color = EmeraldGreen,
                                                            shape = RoundedCornerShape(6.dp)
                                                        ) {
                                                            Row(
                                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                                verticalAlignment = Alignment.CenterVertically,
                                                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                                                            ) {
                                                                Icon(
                                                                    imageVector = Icons.Filled.Check,
                                                                    contentDescription = null,
                                                                    tint = Color.White,
                                                                    modifier = Modifier.size(11.dp)
                                                                )
                                                                Text(
                                                                    text = "Completado",
                                                                    style = MaterialTheme.typography.labelSmall,
                                                                    fontWeight = FontWeight.Bold,
                                                                    color = Color.White
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                                Text(
                                                    text = stepText,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = if (isChecked) OnEmeraldContainer else InkPrimary,
                                                    textDecoration = if (isChecked) {
                                                        TextDecoration.LineThrough
                                                    } else {
                                                        TextDecoration.None
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Technician Custom Tips & Solutions Section
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = WorkshopSurface),
                        border = BorderStroke(1.dp, InkOutline),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Lightbulb,
                                    contentDescription = null,
                                    tint = CobaltPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Notas y soluciones propias del técnico",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = InkPrimary
                                    )
                                    Text(
                                        text = "Guarda trucos, temperaturas o puentes para ${uiState.selectedCategory.shortTitle}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkSecondary
                                    )
                                }
                            }

                            Button(
                                onClick = {
                                    editingTip = null
                                    showTipDialog = true
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CobaltPrimary,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("add_custom_tip_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "+ Agregar consejo o solución propia",
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }

                            if (uiState.customTips.isEmpty()) {
                                Surface(
                                    color = WorkshopBackground,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, InkOutline.copy(alpha = 0.7f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Aún no tienes notas guardadas para esta categoría. Agrega consejos de reparación propios para consultarlos offline cuando vuelvas a ver una falla similar.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkSecondary,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    uiState.customTips.forEach { tip ->
                                        Surface(
                                            color = WorkshopBackground,
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, InkOutline),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("custom_tip_card_${tip.id}")
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(12.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Filled.CheckCircle,
                                                            contentDescription = null,
                                                            tint = EmeraldGreen,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                        Text(
                                                            text = tip.title,
                                                            style = MaterialTheme.typography.titleSmall,
                                                            fontWeight = FontWeight.Bold,
                                                            color = InkPrimary
                                                        )
                                                    }
                                                    Row {
                                                        IconButton(
                                                            onClick = {
                                                                editingTip = tip
                                                                showTipDialog = true
                                                            }
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Filled.Edit,
                                                                contentDescription = "Editar consejo",
                                                                tint = CobaltPrimary,
                                                                modifier = Modifier.size(18.dp)
                                                            )
                                                        }
                                                        IconButton(
                                                            onClick = { pendingDeleteTip = tip }
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Filled.Delete,
                                                                contentDescription = "Eliminar consejo",
                                                                tint = CrimsonRed,
                                                                modifier = Modifier.size(18.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                                Text(
                                                    text = tip.content,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = InkPrimary
                                                )
                                                Text(
                                                    text = "Actualizado: ${Formatters.formatDate(tip.updatedAtMillis)}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = InkSecondary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                } // end GUIDES branch
                } // end when activeSubTab

                item {
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun DiagnosticSectionCard(
    badge: String,
    title: String,
    icon: ImageVector,
    accentColor: Color,
    containerColor: Color,
    onContainerColor: Color,
    content: @Composable () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = WorkshopSurface),
        border = BorderStroke(1.dp, InkOutline),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = accentColor,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
                Surface(
                    color = containerColor,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.size(30.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = onContainerColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary
                )
            }
            HorizontalDivider(color = InkOutline.copy(alpha = 0.6f))
            content()
        }
    }
}

@Composable
private fun TechnicianTipDialog(
    category: DiagnosticCategory,
    existingTip: TechnicianTip?,
    onSave: (id: Long, title: String, content: String) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember(existingTip?.id) { mutableStateOf(existingTip?.title.orEmpty()) }
    var content by remember(existingTip?.id) { mutableStateOf(existingTip?.content.orEmpty()) }
    var validationError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = WorkshopSurface,
        title = {
            Column {
                Text(
                    text = if (existingTip == null) {
                        "Nuevo consejo propio"
                    } else {
                        "Editar consejo propio"
                    },
                    color = InkPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = category.title,
                    style = MaterialTheme.typography.labelMedium,
                    color = CobaltPrimary
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        validationError = null
                    },
                    singleLine = true,
                    label = { Text("Título o falla específica") },
                    placeholder = {
                        Text(
                            "Ej. Temperatura segura Samsung serie A",
                            color = InkSecondary
                        )
                    },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    colors = workshopTextFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tip_title_input")
                )

                OutlinedTextField(
                    value = content,
                    onValueChange = {
                        content = it
                        validationError = null
                    },
                    minLines = 3,
                    maxLines = 6,
                    label = { Text("Solución, valor medido o truco") },
                    placeholder = {
                        Text(
                            "Ej. Verificar línea D+ con 0.65V en diodo antes de cambiar el IC...",
                            color = InkSecondary
                        )
                    },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    colors = workshopTextFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tip_content_input")
                )

                if (validationError != null) {
                    Text(
                        text = validationError!!,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = CrimsonRed
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isBlank()) {
                        validationError = "Ingresa un título para el consejo."
                        return@Button
                    }
                    if (content.isBlank()) {
                        validationError = "Describe la solución o nota técnica."
                        return@Button
                    }
                    onSave(existingTip?.id ?: 0L, title, content)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = CobaltPrimary,
                    contentColor = Color.White
                ),
                modifier = Modifier.testTag("save_tip_dialog_button")
            ) {
                Text("Guardar", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = InkSecondary)
            }
        }
    )
}

@Composable
private fun AllCategoriesDialog(
    selectedCategory: DiagnosticCategory,
    onSelect: (DiagnosticCategory) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = WorkshopSurface,
        title = {
            Text(
                text = "Todas las categorías (${DiagnosticCategory.entries.size})",
                color = InkPrimary,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DiagnosticCategory.entries.forEachIndexed { index, category ->
                    val isSelected = category == selectedCategory
                    val shape = RoundedCornerShape(12.dp)
                    Surface(
                        color = if (isSelected) CobaltContainer else WorkshopBackground,
                        shape = shape,
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) CobaltPrimary else InkOutline
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(shape)
                            .clickable { onSelect(category) }
                            .testTag("all_categories_item_${category.name}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                color = if (isSelected) CobaltPrimary else WorkshopSurface,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = categoryIcon(category),
                                        contentDescription = null,
                                        tint = if (isSelected) Color.White else CobaltPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${index + 1}. ${category.title}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) OnCobaltContainer else InkPrimary
                                )
                                Text(
                                    text = category.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isSelected) OnCobaltContainer else InkSecondary
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar", color = CobaltPrimary, fontWeight = FontWeight.Bold)
            }
        }
    )
}

private fun categoryIcon(category: DiagnosticCategory): ImageVector {
    return when (category) {
        DiagnosticCategory.BATTERY -> Icons.Filled.BatteryChargingFull
        DiagnosticCategory.CHARGING_PORT -> Icons.Filled.ElectricBolt
        DiagnosticCategory.NO_POWER -> Icons.Filled.PowerOff
        DiagnosticCategory.SCREEN_MODULE -> Icons.Filled.PhoneAndroid
        DiagnosticCategory.WATER_DAMAGE -> Icons.Filled.WaterDrop
        DiagnosticCategory.AUDIO -> Icons.AutoMirrored.Filled.VolumeUp
        DiagnosticCategory.GLASS_OCA -> Icons.Filled.Layers
        DiagnosticCategory.SOFTWARE_FLASH -> Icons.Filled.SystemUpdate
        DiagnosticCategory.SIGNAL_WIFI -> Icons.Filled.SignalCellularAlt
        DiagnosticCategory.CAMERAS_SENSORS -> Icons.Filled.CameraAlt
        DiagnosticCategory.BUTTONS_FINGERPRINT -> Icons.Filled.Fingerprint
        DiagnosticCategory.MICROSOLDERING -> Icons.Filled.Memory
        DiagnosticCategory.DATA_RECOVERY -> Icons.Filled.Storage
        DiagnosticCategory.IDLE_DRAIN_HEAT -> Icons.Filled.Whatshot
        DiagnosticCategory.WIRELESS_NFC_SENSORS -> Icons.Filled.Nfc
        DiagnosticCategory.PREVENTIVE_MAINTENANCE -> Icons.Filled.CleaningServices
    }
}
