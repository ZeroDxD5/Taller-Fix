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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.GppBad
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DiagnosticMatcher
import com.example.model.OrderLabel
import com.example.model.OrderStatus
import com.example.model.PaymentStatus
import com.example.model.RepairOrder
import com.example.model.SparePart
import com.example.model.TagColorOption
import com.example.model.TarifarioCalculator
import com.example.model.TarifarioItem
import com.example.model.WarrantyCalculator
import com.example.model.WarrantyStatus
import com.example.model.WorkshopTag
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.PriceChange
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import com.example.model.TrackingLinkHelper
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.AmberWarningContainer
import com.example.ui.theme.CobaltContainer
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.CrimsonRedContainer
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldGreenContainer
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.InkOutline
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OnAmberContainer
import com.example.ui.theme.OnCobaltContainer
import com.example.ui.theme.OnCrimsonContainer
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.SlateNeutral
import com.example.ui.theme.SlateNeutralContainer
import com.example.ui.theme.TechCyanSecondary
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.theme.WorkshopBackground
import com.example.ui.theme.WorkshopSurface
import com.example.util.Formatters
import com.example.util.PdfReceiptGenerator
import com.example.util.WhatsAppHelper
import com.example.util.WorkshopLabelGenerator
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun OrderDetailScreen(
    order: RepairOrder?,
    spareParts: List<SparePart>,
    tarifarioItems: List<TarifarioItem> = emptyList(),
    workshopTags: List<WorkshopTag> = emptyList(),
    initialSavedMessage: String?,
    onSaveTechnicalDetails: (
        orderId: Long,
        status: OrderStatus,
        repairNotes: String,
        estimatedBudget: Double,
        internalPartCost: Double,
        newlySelectedSparePartId: Long?,
        newlySelectedSparePartName: String?,
        paymentStatus: PaymentStatus,
        advancePaymentAmount: Double,
        onComplete: () -> Unit
    ) -> Unit,
    onToggleOrderLabel: (order: RepairOrder, label: OrderLabel) -> Unit = { _, _ -> },
    onCreateTag: (String, TagColorOption) -> Unit = { _, _ -> },
    onDeleteTag: (Long) -> Unit = {},
    onSaveClientSignature: (orderId: Long, signatureBase64: String, onComplete: () -> Unit) -> Unit = { _, _, onComplete -> onComplete() },
    onDeleteOrder: (Long) -> Unit,
    onOpenDiagnosticGuide: (RepairOrder) -> Unit = {},
    onOpenAiAssistant: (RepairOrder) -> Unit = {},
    onNewOrderForClient: (RepairOrder) -> Unit = {},
    canCreateNewOrder: Boolean = true,
    onRequireVipForNewOrder: () -> Unit = {},
    onBackClick: () -> Unit,
    tourFocusTrackingTrigger: Int = 0
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    var containerTopInRoot by remember { mutableStateOf(0f) }
    var trackingCardTopInRoot by remember { mutableStateOf<Float?>(null) }

    LaunchedEffect(tourFocusTrackingTrigger, order?.id) {
        if (tourFocusTrackingTrigger > 0 && order != null) {
            kotlinx.coroutines.delay(160)
            val cardTop = trackingCardTopInRoot
            if (cardTop != null) {
                val targetScroll = (scrollState.value + (cardTop - containerTopInRoot - 160f))
                    .toInt()
                    .coerceIn(0, scrollState.maxValue)
                scrollState.animateScrollTo(targetScroll)
            }
        }
    }

    var techModeEnabled by remember { mutableStateOf(false) }
    var selectedStatus by remember { mutableStateOf(OrderStatus.RECIBIDO) }
    var repairNotes by remember { mutableStateOf("") }
    var clientPriceText by remember { mutableStateOf("") }
    var internalCostText by remember { mutableStateOf("") }
    var selectedPaymentStatus by remember { mutableStateOf(PaymentStatus.PENDIENTE) }
    var advancePaymentText by remember { mutableStateOf("") }
    var selectedSparePart by remember { mutableStateOf<SparePart?>(null) }
    var showSparePartPicker by remember { mutableStateOf(false) }
    var showTarifarioPicker by remember { mutableStateOf(false) }
    var showManageTagsDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showWorkshopLabelDialog by remember { mutableStateOf(false) }
    var previewPhotoPath by remember { mutableStateOf<String?>(null) }
    var showSignaturePad by remember { mutableStateOf(false) }
    var pendingDeliverAfterSignature by remember { mutableStateOf(false) }
    var showDeliverySignaturePrompt by remember { mutableStateOf(false) }

    LaunchedEffect(initialSavedMessage) {
        if (!initialSavedMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(initialSavedMessage)
        }
    }

    LaunchedEffect(
        order?.id,
        order?.status,
        order?.repairNotes,
        order?.estimatedBudget,
        order?.internalPartCost,
        order?.usedSparePartId,
        order?.paymentStatus,
        order?.advancePaymentAmount
    ) {
        if (order != null && !techModeEnabled) {
            selectedStatus = order.status
            repairNotes = order.repairNotes
            clientPriceText = order.estimatedBudget.toString()
            internalCostText = if (order.internalPartCost > 0.0) {
                order.internalPartCost.toString()
            } else {
                ""
            }
            selectedPaymentStatus = order.paymentStatus
            advancePaymentText = if (order.advancePaymentAmount > 0.0) {
                order.advancePaymentAmount.toString()
            } else {
                ""
            }
            selectedSparePart = order.usedSparePartId?.let { id ->
                spareParts.find { it.id == id }
            }
        }
    }

    if (showSparePartPicker) {
        SparePartPickerDialog(
            spareParts = spareParts,
            selectedPartId = selectedSparePart?.id,
            onSelectPart = { part ->
                selectedSparePart = part
                if (part != null) {
                    internalCostText = part.unitCost.toString()
                }
            },
            onDismiss = { showSparePartPicker = false }
        )
    }

    if (showTarifarioPicker) {
        TarifarioPickerDialog(
            items = tarifarioItems,
            onSelectItem = { item ->
                techModeEnabled = true
                repairNotes = item.name
                clientPriceText = TarifarioCalculator.formatEditablePrice(item.price)
            },
            onDismiss = { showTarifarioPicker = false }
        )
    }

    if (showManageTagsDialog) {
        ManageWorkshopTagsDialog(
            availableTags = workshopTags,
            onCreateTag = onCreateTag,
            onDeleteTag = onDeleteTag,
            onDismiss = { showManageTagsDialog = false }
        )
    }

    if (previewPhotoPath != null) {
        FullScreenPhotoDialog(
            photoPath = previewPhotoPath!!,
            onDismiss = { previewPhotoPath = null }
        )
    }

    if (showWorkshopLabelDialog && order != null) {
        WorkshopLabelDialog(
            order = order,
            onShareImage = {
                WorkshopLabelGenerator.shareLabelImage(context, order)
                    .onFailure { err ->
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar(
                                "Error al compartir imagen: ${err.localizedMessage ?: "Desconocido"}"
                            )
                        }
                    }
            },
            onSharePdf = {
                WorkshopLabelGenerator.shareLabelPdf(context, order)
                    .onFailure { err ->
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar(
                                "Error al compartir PDF: ${err.localizedMessage ?: "Desconocido"}"
                            )
                        }
                    }
            },
            onPrint = {
                WorkshopLabelGenerator.printLabel(context, order)
                    .onFailure { err ->
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar(
                                "Error al imprimir: ${err.localizedMessage ?: "Desconocido"}"
                            )
                        }
                    }
            },
            onDismiss = { showWorkshopLabelDialog = false }
        )
    }

    if (showDeleteConfirm && order != null) {
        WorkshopDeleteConfirmDialog(
            title = "Eliminar orden ${order.orderCode}",
            message = "Esta acción eliminará permanentemente la boleta de reparación de ${order.clientName}.",
            onConfirm = {
                showDeleteConfirm = false
                onDeleteOrder(order.id)
            },
            onDismiss = { showDeleteConfirm = false }
        )
    }

    if (showSignaturePad && order != null) {
        val currentPriceSnap = clientPriceText.replace(",", ".").toDoubleOrNull() ?: order.estimatedBudget
        val currentCostSnap = internalCostText.replace(",", ".").toDoubleOrNull() ?: order.internalPartCost
        SignaturePadDialog(
            clientName = order.clientName,
            onSaveSignature = { encodedSignature ->
                val markDelivered = pendingDeliverAfterSignature
                pendingDeliverAfterSignature = false
                showSignaturePad = false
                onSaveClientSignature(order.id, encodedSignature) {
                    if (markDelivered) {
                        selectedStatus = OrderStatus.ENTREGADO
                        val parsedAdvance = advancePaymentText.replace(",", ".").toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
                        onSaveTechnicalDetails(
                            order.id,
                            OrderStatus.ENTREGADO,
                            repairNotes,
                            currentPriceSnap,
                            currentCostSnap,
                            selectedSparePart?.id,
                            selectedSparePart?.name,
                            selectedPaymentStatus,
                            parsedAdvance
                        ) {
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("Firma guardada y equipo marcado como Entregado")
                            }
                        }
                    } else {
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("Firma del cliente guardada")
                        }
                    }
                }
            },
            onDismiss = {
                pendingDeliverAfterSignature = false
                showSignaturePad = false
            }
        )
    }

    if (showDeliverySignaturePrompt && order != null) {
        val currentPriceSnap = clientPriceText.replace(",", ".").toDoubleOrNull() ?: order.estimatedBudget
        val currentCostSnap = internalCostText.replace(",", ".").toDoubleOrNull() ?: order.internalPartCost
        AlertDialog(
            onDismissRequest = { showDeliverySignaturePrompt = false },
            containerColor = WorkshopSurface,
            title = {
                Text(
                    text = "Confirmar entrega con firma",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary
                )
            },
            text = {
                Text(
                    text = "Esta orden todavía no tiene firma del cliente. ¿Quieres capturar la firma en pantalla antes de marcarla como Entregada?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeliverySignaturePrompt = false
                        pendingDeliverAfterSignature = true
                        showSignaturePad = true
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldGreen,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.testTag("delivery_sign_now_button")
                ) {
                    Text("Firmar y entregar", fontWeight = FontWeight.Bold, color = Color.White)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDeliverySignaturePrompt = false
                        selectedStatus = OrderStatus.ENTREGADO
                        val parsedAdvance = advancePaymentText.replace(",", ".").toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
                        onSaveTechnicalDetails(
                            order.id,
                            OrderStatus.ENTREGADO,
                            repairNotes,
                            currentPriceSnap,
                            currentCostSnap,
                            selectedSparePart?.id,
                            selectedSparePart?.name,
                            selectedPaymentStatus,
                            parsedAdvance
                        ) {
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("Estado actualizado a ${OrderStatus.ENTREGADO.label}")
                            }
                        }
                    },
                    modifier = Modifier.testTag("delivery_skip_sign_button")
                ) {
                    Text("Entregar sin firma", color = InkSecondary, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }

    Scaffold(
        containerColor = WorkshopBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CobaltPrimary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                ),
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.testTag("detail_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver al dashboard",
                            tint = Color.White
                        )
                    }
                },
                title = {
                    Column {
                        Text(
                            text = order?.orderCode ?: "Detalle de orden",
                            fontFamily = if (order != null) JetBrainsMonoFontFamily else null,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        if (order != null) {
                            Text(
                                text = order.deviceModel,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                },
                actions = {
                    if (order != null) {
                        IconButton(
                            onClick = { showDeleteConfirm = true },
                            modifier = Modifier.testTag("delete_order_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Delete,
                                contentDescription = "Eliminar orden",
                                tint = Color.White
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        if (order == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = CobaltPrimary)
            }
            return@Scaffold
        }

        val currentPrice = clientPriceText.replace(",", ".").toDoubleOrNull() ?: order.estimatedBudget
        val currentCost = internalCostText.replace(",", ".").toDoubleOrNull() ?: order.internalPartCost
        val netProfit = currentPrice - currentCost
        val activeStatus = if (techModeEnabled) selectedStatus else order.status

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .onGloballyPositioned { coords ->
                    containerTopInRoot = coords.boundsInRoot().top
                },
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp)
                    .verticalScroll(scrollState)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Summary Header Card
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
                            OrderCodeChip(orderCode = order.orderCode)
                            OrderStatusBadge(status = order.status)
                        }

                        if (order.labels.isNotEmpty()) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                order.labels.forEach { label ->
                                    OrderLabelPill(label = label)
                                }
                            }
                        }

                        HorizontalDivider(color = InkOutline.copy(alpha = 0.6f))

                        DetailInfoRow(label = "Cliente", value = order.clientName)
                        DetailInfoRow(label = "WhatsApp / Teléfono", value = order.clientPhone)
                        DetailInfoRow(label = "Modelo del celular", value = order.deviceModel)
                        DetailInfoRow(
                            label = "Fecha de ingreso",
                            value = Formatters.formatDateTime(order.createdAtMillis)
                        )
                        DetailInfoRow(
                            label = "Entrega estimada",
                            value = Formatters.formatDate(order.estimatedDeliveryMillis)
                        )
                        if (!order.ownershipDeclared) {
                            Surface(
                                color = AmberWarningContainer,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "⚠️ Cliente indicó que no recuerda claves Google / iCloud o titularidad pendiente de validar.",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = OnAmberContainer,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Falla reportada por el cliente",
                                style = MaterialTheme.typography.labelMedium,
                                color = InkSecondary
                            )
                            Surface(
                                color = WorkshopBackground,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, InkOutline.copy(alpha = 0.7f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = order.reportedIssue,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkPrimary,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }

                            val detectedCategory = remember(order.reportedIssue) {
                                DiagnosticMatcher.detectCategory(order.reportedIssue)
                            }
                            Button(
                                onClick = { onOpenDiagnosticGuide(order) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CobaltPrimary,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp)
                                    .heightIn(min = 48.dp)
                                    .testTag("open_diagnostic_guide_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Lightbulb,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Guía de Diagnóstico y Solución (${detectedCategory.shortTitle})",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }

                            OutlinedButton(
                                onClick = { onOpenAiAssistant(order) },
                                border = BorderStroke(1.2.dp, CobaltPrimary),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp)
                                    .heightIn(min = 48.dp)
                                    .testTag("open_ai_assistant_for_order_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Psychology,
                                    contentDescription = null,
                                    tint = CobaltPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Asistente Técnico IA y Presupuesto WhatsApp",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = CobaltPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Surface(
                            color = EmeraldGreenContainer,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, EmeraldGreen.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Precio cobrado al cliente",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = OnEmeraldContainer
                                    )
                                    Text(
                                        text = Formatters.formatCurrency(order.estimatedBudget),
                                        fontFamily = JetBrainsMonoFontFamily,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = EmeraldGreen
                                    )
                                }
                                HorizontalDivider(color = EmeraldGreen.copy(alpha = 0.25f))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "Pago: ${order.paymentStatus.label}",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = OnEmeraldContainer
                                        )
                                        if (order.paymentStatus == PaymentStatus.SENADO) {
                                            Text(
                                                text = "Seña: ${Formatters.formatCurrency(order.normalizedAdvancePayment)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = OnEmeraldContainer
                                            )
                                        }
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "Saldo restante",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = OnEmeraldContainer
                                        )
                                        Text(
                                            text = Formatters.formatCurrency(order.remainingBalance),
                                            fontFamily = JetBrainsMonoFontFamily,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = OnEmeraldContainer
                                        )
                                    }
                                }
                            }
                        }

                        if (order.status == OrderStatus.ENTREGADO) {
                            val deliveredAt = order.deliveredAtMillis ?: order.updatedAtMillis
                            val warrantyStatus = remember(deliveredAt) {
                                WarrantyCalculator.evaluate(deliveredAt)
                            }
                            WarrantyStatusBadgeCard(warrantyStatus = warrantyStatus)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    if (canCreateNewOrder) {
                                        onNewOrderForClient(order)
                                    } else {
                                        onRequireVipForNewOrder()
                                    }
                                },
                                border = BorderStroke(1.dp, CobaltPrimary),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("new_order_for_client_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PersonAdd,
                                    contentDescription = null,
                                    tint = CobaltPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "Nueva orden",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CobaltPrimary,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (!canCreateNewOrder) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    ProBadgePill(label = "PRO")
                                }
                            }

                            OutlinedButton(
                                onClick = { showWorkshopLabelDialog = true },
                                border = BorderStroke(1.dp, TechCyanSecondary),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("workshop_label_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LocalOffer,
                                    contentDescription = null,
                                    tint = TechCyanSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "Etiqueta taller",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TechCyanSecondary,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        // Public Customer Tracking Link Card
                        val trackingUrl = remember(order.orderCode) {
                            TrackingLinkHelper.buildTrackingUrl(order.orderCode)
                        }
                        Surface(
                            color = CobaltContainer.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, CobaltPrimary.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .onGloballyPositioned { coords ->
                                    if (coords.isAttached) {
                                        trackingCardTopInRoot = coords.boundsInRoot().top
                                    }
                                }
                                .spotlightTarget(com.example.model.SpotlightTargetId.ORDER_DETAIL_PUBLIC_TRACKING)
                                .testTag("public_tracking_link_card")
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Link,
                                        contentDescription = null,
                                        tint = CobaltPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Link de seguimiento para el cliente",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = OnCobaltContainer
                                    )
                                }
                                Text(
                                    text = trackingUrl,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OnCobaltContainer,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            clipboardManager.setText(AnnotatedString(trackingUrl))
                                            coroutineScope.launch {
                                                snackbarHostState.showSnackbar("Link de seguimiento copiado")
                                            }
                                        },
                                        border = BorderStroke(1.dp, CobaltPrimary),
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 44.dp)
                                            .testTag("copy_tracking_link_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.ContentCopy,
                                            contentDescription = null,
                                            tint = CobaltPrimary,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = "Copiar link",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = CobaltPrimary,
                                            maxLines = 1
                                        )
                                    }
                                    Button(
                                        onClick = {
                                            WhatsAppHelper.openWhatsAppTrackingLink(
                                                context = context,
                                                order = order,
                                                trackingUrl = trackingUrl
                                            ).onFailure { err ->
                                                coroutineScope.launch {
                                                    snackbarHostState.showSnackbar(
                                                        err.message ?: "No se pudo abrir WhatsApp"
                                                    )
                                                }
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = WhatsAppGreen,
                                            contentColor = Color.White
                                        ),
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 44.dp)
                                            .testTag("whatsapp_tracking_link_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.Chat,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = "Enviar link",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                OrderLabelsSelectorCard(
                    selectedLabels = order.labels,
                    availableTags = workshopTags,
                    enabled = true,
                    onToggleLabel = { clickedLabel -> onToggleOrderLabel(order, clickedLabel) },
                    onOpenManageTags = { showManageTagsDialog = true }
                )

                // Technician Mode & Status / Dynamic WhatsApp Notification / Repair Notes / Net Profit
                Card(
                    colors = CardDefaults.cardColors(containerColor = WorkshopSurface),
                    border = BorderStroke(
                        width = if (techModeEnabled) 1.5.dp else 1.dp,
                        color = if (techModeEnabled) CobaltPrimary else InkOutline
                    ),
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
                                Icon(
                                    imageVector = Icons.Filled.Build,
                                    contentDescription = null,
                                    tint = CobaltPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column {
                                    Text(
                                        text = "Detalle técnico y estado",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = InkPrimary
                                    )
                                    Text(
                                        text = if (techModeEnabled) {
                                            "Modo técnico activo: puedes editar estado, pago, notas y costos"
                                        } else {
                                            "Activa \"Modo técnico\" para editar estado, pago o costos"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkSecondary
                                    )
                                }
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Switch(
                                    checked = techModeEnabled,
                                    onCheckedChange = { enabled ->
                                        techModeEnabled = enabled
                                        if (enabled) {
                                            selectedStatus = order.status
                                            repairNotes = order.repairNotes
                                            clientPriceText = order.estimatedBudget.toString()
                                            internalCostText = if (order.internalPartCost > 0.0) {
                                                order.internalPartCost.toString()
                                            } else {
                                                ""
                                            }
                                            selectedPaymentStatus = order.paymentStatus
                                            advancePaymentText = if (order.advancePaymentAmount > 0.0) {
                                                order.advancePaymentAmount.toString()
                                            } else {
                                                ""
                                            }
                                            selectedSparePart = order.usedSparePartId?.let { id ->
                                                spareParts.find { it.id == id }
                                            }
                                        }
                                    },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = CobaltPrimary,
                                        uncheckedThumbColor = Color.White,
                                        uncheckedTrackColor = SlateNeutral
                                    ),
                                    modifier = Modifier.testTag("tech_mode_switch")
                                )
                                Text(
                                    text = "Modo técnico",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (techModeEnabled) CobaltPrimary else InkSecondary
                                )
                            }
                        }

                        HorizontalDivider(color = InkOutline.copy(alpha = 0.6f))

                        Text(
                            text = "Estado de la orden",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = InkPrimary
                        )

                        // 2x3 Grid of all 6 Status Buttons
                        OrderStatus.entries.chunked(2).forEach { rowStatuses ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowStatuses.forEach { statusOption ->
                                    val isSelected = selectedStatus == statusOption
                                    val activeColor = when (statusOption) {
                                        OrderStatus.RECIBIDO -> InfoBlue
                                        OrderStatus.EN_DIAGNOSTICO -> CobaltPrimary
                                        OrderStatus.ESPERANDO_REPUESTO -> CrimsonRed
                                        OrderStatus.EN_REPARACION -> AmberWarning
                                        OrderStatus.LISTO_PARA_ENTREGAR -> EmeraldGreen
                                        OrderStatus.ENTREGADO -> SlateNeutral
                                    }
                                    val shape = RoundedCornerShape(10.dp)
                                    Surface(
                                        color = if (isSelected) activeColor else WorkshopBackground,
                                        shape = shape,
                                        border = BorderStroke(
                                            width = 1.dp,
                                            color = if (isSelected) activeColor else InkOutline
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(shape)
                                            .clickable(enabled = techModeEnabled) {
                                                if (statusOption == OrderStatus.ENTREGADO && order.clientSignatureBase64.isBlank()) {
                                                    showDeliverySignaturePrompt = true
                                                    return@clickable
                                                }
                                                selectedStatus = statusOption
                                                val parsedAdvance = advancePaymentText.replace(",", ".").toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
                                                onSaveTechnicalDetails(
                                                    order.id,
                                                    statusOption,
                                                    repairNotes,
                                                    currentPrice,
                                                    currentCost,
                                                    selectedSparePart?.id,
                                                    selectedSparePart?.name,
                                                    selectedPaymentStatus,
                                                    parsedAdvance
                                                ) {
                                                    coroutineScope.launch {
                                                        snackbarHostState.showSnackbar("Estado actualizado a ${statusOption.label}")
                                                    }
                                                }
                                            }
                                            .testTag("status_option_${statusOption.name}")
                                    ) {
                                        Text(
                                            text = statusOption.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) {
                                                Color.White
                                            } else if (techModeEnabled) {
                                                InkPrimary
                                            } else {
                                                InkSecondary
                                            },
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Dynamic Quick WhatsApp Notification by current status
                        val activePaymentStatus = if (techModeEnabled) selectedPaymentStatus else order.paymentStatus
                        val activeAdvance = if (techModeEnabled) {
                            advancePaymentText.replace(",", ".").toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
                        } else {
                            order.advancePaymentAmount
                        }
                        Surface(
                            color = EmeraldGreenContainer.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, WhatsAppGreen.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = WhatsAppHelper.buildStatusNotificationMessage(
                                        order = order,
                                        statusOverride = activeStatus,
                                        priceOverride = currentPrice,
                                        paymentStatusOverride = activePaymentStatus,
                                        advanceOverride = activeAdvance
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnEmeraldContainer
                                )
                                Button(
                                    onClick = {
                                        WhatsAppHelper.openWhatsAppStatusNotification(
                                            context = context,
                                            order = order,
                                            statusOverride = activeStatus,
                                            priceOverride = currentPrice,
                                            paymentStatusOverride = activePaymentStatus,
                                            advanceOverride = activeAdvance
                                        ).onFailure { err ->
                                            coroutineScope.launch {
                                                snackbarHostState.showSnackbar(
                                                    err.message ?: "No se pudo abrir WhatsApp"
                                                )
                                            }
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = WhatsAppGreen,
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("whatsapp_status_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Chat,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Notificar estado por WhatsApp",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = repairNotes,
                            onValueChange = { repairNotes = it },
                            enabled = techModeEnabled,
                            label = { Text("Trabajo realizado / Qué se reparó") },
                            placeholder = {
                                Text(
                                    "Detalla las piezas cambiadas, limpieza o pruebas efectuadas...",
                                    color = InkSecondary
                                )
                            },
                            minLines = 3,
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                            colors = workshopTextFieldColors(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("repair_notes_input")
                        )

                        OutlinedButton(
                            onClick = { showTarifarioPicker = true },
                            border = BorderStroke(1.dp, CobaltPrimary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("detail_choose_tarifario_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PriceChange,
                                contentDescription = null,
                                tint = CobaltPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Elegir del Tarifario (${tarifarioItems.size})",
                                fontWeight = FontWeight.Bold,
                                color = CobaltPrimary
                            )
                        }

                        // Optional inventory spare part selector in Detail
                        if (order.usedSparePartName.isNotBlank() || techModeEnabled) {
                            Surface(
                                color = if (selectedSparePart != null || order.usedSparePartName.isNotBlank()) {
                                    CobaltContainer
                                } else {
                                    WorkshopBackground
                                },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, InkOutline),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .then(
                                        if (techModeEnabled) {
                                            Modifier.clickable { showSparePartPicker = true }
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .testTag("detail_select_spare_part_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Inventory2,
                                            contentDescription = null,
                                            tint = CobaltPrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Column {
                                            Text(
                                                text = "Repuesto del inventario",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = InkSecondary
                                            )
                                            Text(
                                                text = selectedSparePart?.name
                                                    ?: order.usedSparePartName.ifBlank { "Ninguno seleccionado" },
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = InkPrimary
                                            )
                                        }
                                    }
                                    if (techModeEnabled) {
                                        Text(
                                            text = "Cambiar",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = CobaltPrimary
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = clientPriceText,
                                onValueChange = { clientPriceText = it },
                                enabled = techModeEnabled,
                                singleLine = true,
                                label = { Text("Precio cobrado ($)") },
                                placeholder = { Text("0.00", color = InkSecondary) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                colors = workshopTextFieldColors(),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("detail_price_input")
                            )

                            OutlinedTextField(
                                value = internalCostText,
                                onValueChange = { internalCostText = it },
                                enabled = techModeEnabled,
                                singleLine = true,
                                label = { Text("Costo repuesto ($)") },
                                placeholder = { Text("0.00", color = InkSecondary) },
                                supportingText = {
                                    Text("Dato interno", color = InkSecondary)
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                colors = workshopTextFieldColors(),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("detail_part_cost_input")
                            )
                        }

                        PaymentStatusSelectorCard(
                            estimatedBudget = currentPrice,
                            paymentStatus = if (techModeEnabled) selectedPaymentStatus else order.paymentStatus,
                            advanceAmountText = if (techModeEnabled) {
                                advancePaymentText
                            } else if (order.advancePaymentAmount > 0.0) {
                                order.advancePaymentAmount.toString()
                            } else {
                                ""
                            },
                            enabled = techModeEnabled,
                            onPaymentStatusChange = { selectedPaymentStatus = it },
                            onAdvanceAmountChange = { advancePaymentText = it }
                        )

                        val isProfitPositive = netProfit >= 0.0
                        Surface(
                            color = if (isProfitPositive) CobaltContainer else CrimsonRedContainer,
                            border = BorderStroke(
                                1.dp,
                                if (isProfitPositive) CobaltPrimary.copy(alpha = 0.4f) else CrimsonRed.copy(alpha = 0.4f)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("detail_net_profit_card")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Lock,
                                        contentDescription = "Dato interno",
                                        tint = if (isProfitPositive) OnCobaltContainer else OnCrimsonContainer,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Column {
                                        Text(
                                            text = "Ganancia neta: ${Formatters.formatCurrency(netProfit)}",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isProfitPositive) OnCobaltContainer else OnCrimsonContainer
                                        )
                                        Text(
                                            text = "Uso interno (no se incluye en WhatsApp ni PDF)",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isProfitPositive) OnCobaltContainer else OnCrimsonContainer
                                        )
                                    }
                                }
                            }
                        }

                        if (techModeEnabled) {
                            Button(
                                onClick = {
                                    val price = clientPriceText.replace(",", ".").toDoubleOrNull()
                                    val cost = internalCostText.replace(",", ".").toDoubleOrNull() ?: 0.0
                                    val advance = advancePaymentText.replace(",", ".").toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
                                    if (price == null || price < 0.0) {
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar("Ingresa un precio cobrado válido.")
                                        }
                                        return@Button
                                    }
                                    onSaveTechnicalDetails(
                                        order.id,
                                        selectedStatus,
                                        repairNotes,
                                        price,
                                        cost,
                                        selectedSparePart?.id,
                                        selectedSparePart?.name ?: "",
                                        selectedPaymentStatus,
                                        advance
                                    ) {
                                        techModeEnabled = false
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar("Cambios técnicos guardados")
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CobaltPrimary,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("save_tech_changes_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Save,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Guardar cambios técnicos",
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }

                // Acceso y Estado Físico (Read-only summary in OrderDetail)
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
                            Text(
                                text = "Acceso y Estado Físico",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = InkPrimary
                            )
                            Surface(
                                color = SlateNeutralContainer,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "Uso interno",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = InkPrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Pin,
                                contentDescription = null,
                                tint = CobaltPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "PIN / Contraseña: ",
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkSecondary
                            )
                            Text(
                                text = order.unlockPinOrPassword.ifBlank { "No registrado" },
                                fontFamily = if (order.unlockPinOrPassword.isNotBlank()) JetBrainsMonoFontFamily else null,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = InkPrimary
                            )
                        }

                        if (order.unlockPattern.isNotEmpty()) {
                            PatternLockGrid(
                                pattern = order.unlockPattern,
                                isReadOnly = true,
                                onPatternChange = {}
                            )
                        } else {
                            Text(
                                text = "Patrón de desbloqueo: No registrado",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary
                            )
                        }

                        if (order.photoPaths.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "Fotos al recibir (${order.photoPaths.size})",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = InkPrimary
                                )
                                DevicePhotosRow(
                                    photoPaths = order.photoPaths,
                                    canRemove = false,
                                    onRemovePhoto = {},
                                    onPhotoClick = { path -> previewPhotoPath = path }
                                )
                            }
                        } else {
                            Text(
                                text = "Fotos del equipo: Ninguna adjunta",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary
                            )
                        }
                    }
                }

                // Locked Reception Check Grid (prevents accidental edits)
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
                            Text(
                                text = "Chequeo de funciones al recibir",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = InkPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                color = SlateNeutralContainer,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Lock,
                                        contentDescription = "Bloqueado",
                                        tint = InkPrimary,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "Bloqueado",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = InkPrimary
                                    )
                                }
                            }
                        }
                        ReceptionCheckGrid(
                            statuses = order.receptionCheck,
                            isLocked = true,
                            onToggleItem = {}
                        )
                    }
                }

                ClientSignatureCard(
                    signatureBase64 = order.clientSignatureBase64,
                    signerName = order.clientName,
                    subtitle = "Captúrala al recibir el equipo o al marcar como Entregado.",
                    onOpenSignaturePad = {
                        pendingDeliverAfterSignature = false
                        showSignaturePad = true
                    },
                    onClearSignature = {
                        onSaveClientSignature(order.id, "") {
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("Firma eliminada de la orden")
                            }
                        }
                    }
                )

                WarrantyConditionsCard()

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            WhatsAppHelper.openWhatsAppReceipt(context, order)
                                .onFailure { err ->
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar(
                                            err.message ?: "No se pudo abrir WhatsApp"
                                        )
                                    }
                                }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = WhatsAppGreen,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("whatsapp_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Chat,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Enviar comprobante por WhatsApp",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Button(
                        onClick = {
                            PdfReceiptGenerator.generateAndShareReceipt(context, order)
                                .onFailure { err ->
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar(
                                            "Error al generar PDF: ${err.localizedMessage ?: "Desconocido"}"
                                        )
                                    }
                                }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CobaltPrimary,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("pdf_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PictureAsPdf,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Generar PDF / Compartir",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun DetailInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = InkSecondary,
            modifier = Modifier.weight(0.42f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = InkPrimary,
            modifier = Modifier.weight(0.58f)
        )
    }
}

@Composable
private fun WarrantyStatusBadgeCard(warrantyStatus: WarrantyStatus) {
    when (warrantyStatus) {
        is WarrantyStatus.Active -> {
            val daysText = if (warrantyStatus.remainingDays == 1) "día" else "días"
            Surface(
                color = EmeraldGreenContainer,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, EmeraldGreen.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("warranty_status_badge")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.VerifiedUser,
                        contentDescription = "Garantía vigente",
                        tint = EmeraldGreen,
                        modifier = Modifier.size(22.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Garantía vigente: quedan ${warrantyStatus.remainingDays} $daysText",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = OnEmeraldContainer
                        )
                        Text(
                            text = "Entregado: ${Formatters.formatDate(warrantyStatus.deliveredAtMillis)} • Vence: ${Formatters.formatDate(warrantyStatus.expiresAtMillis)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = OnEmeraldContainer
                        )
                    }
                }
            }
        }

        is WarrantyStatus.Expired -> {
            val isToday = warrantyStatus.daysExpired == 0
            val containerColor = if (isToday) SlateNeutralContainer else CrimsonRedContainer
            val borderColor = if (isToday) SlateNeutral else CrimsonRed
            val contentColor = if (isToday) InkPrimary else OnCrimsonContainer
            val titleText = if (isToday) {
                "Garantía vencida hoy (30 días)"
            } else {
                val daysText = if (warrantyStatus.daysExpired == 1) "día" else "días"
                "Garantía vencida hace ${warrantyStatus.daysExpired} $daysText"
            }
            Surface(
                color = containerColor,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, borderColor.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("warranty_status_badge")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.GppBad,
                        contentDescription = "Garantía vencida",
                        tint = borderColor,
                        modifier = Modifier.size(22.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = titleText,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = contentColor
                        )
                        Text(
                            text = "Entregado: ${Formatters.formatDate(warrantyStatus.deliveredAtMillis)} • Venció: ${Formatters.formatDate(warrantyStatus.expiresAtMillis)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = contentColor
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WorkshopLabelDialog(
    order: RepairOrder,
    onShareImage: () -> Unit,
    onSharePdf: () -> Unit,
    onPrint: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = WorkshopSurface,
        title = {
            Text(
                text = "Etiqueta de taller",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = InkPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    color = WorkshopSurface,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(2.dp, InkPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("workshop_label_preview_card")
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = CobaltPrimary,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "TALLERFIX",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = "ETIQUETA DE EQUIPO",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = CobaltContainer
                                )
                            }
                        }

                        Surface(
                            color = CobaltContainer,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, CobaltPrimary),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp, horizontal = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "CÓDIGO DE ORDEN",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = OnCobaltContainer
                                )
                                Text(
                                    text = order.orderCode,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = InkPrimary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        Surface(
                            color = WorkshopBackground,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, InkOutline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "MODELO DEL EQUIPO",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = InkSecondary
                                )
                                Text(
                                    text = order.deviceModel,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = InkPrimary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                HorizontalDivider(color = InkOutline.copy(alpha = 0.7f))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "CLIENTE",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = InkSecondary
                                        )
                                        Text(
                                            text = order.clientName,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = InkPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "ENTREGA EST.",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = InkSecondary
                                        )
                                        Text(
                                            text = Formatters.formatDate(order.estimatedDeliveryMillis),
                                            fontFamily = JetBrainsMonoFontFamily,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = CobaltPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onShareImage,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CobaltPrimary,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("label_share_image_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Image,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Compartir como imagen (PNG)",
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Button(
                        onClick = onSharePdf,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TechCyanSecondary,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("label_share_pdf_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PictureAsPdf,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Compartir como PDF",
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    OutlinedButton(
                        onClick = onPrint,
                        border = BorderStroke(1.dp, InkPrimary),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("label_print_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Print,
                            contentDescription = null,
                            tint = InkPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Imprimir etiqueta",
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary
                        )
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
