package com.example.ui

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.CheckItemKey
import com.example.model.CheckStatus
import com.example.model.FrequentClient
import com.example.model.FrequentClientSuggester
import com.example.model.GeminiModelIdentifyUiState
import com.example.model.OWNERSHIP_DECLARATION_CHECKBOX_LABEL
import com.example.model.OWNERSHIP_FRP_DISCLAIMER_TEXT
import com.example.model.OrderCodeGenerator
import com.example.model.OrderLabel
import com.example.model.PaymentStatus
import com.example.model.PrefilledBudgetQuote
import com.example.model.PrefilledComparatorPart
import com.example.model.SparePart
import com.example.model.TagColorOption
import com.example.model.TarifarioCalculator
import com.example.model.TarifarioItem
import com.example.model.WorkshopTag
import com.example.model.defaultReceptionCheck
import androidx.compose.material.icons.filled.PriceChange
import androidx.compose.material3.OutlinedButton
import java.util.Locale
import com.example.ui.theme.CobaltContainer
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.CrimsonRedContainer
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldGreenContainer
import com.example.ui.theme.InkOutline
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OnCobaltContainer
import com.example.ui.theme.OnCrimsonContainer
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.SlateNeutralContainer
import com.example.ui.theme.TechCyanSecondary
import com.example.ui.theme.WorkshopBackground
import com.example.ui.theme.WorkshopSurface
import com.example.util.Formatters
import com.example.util.PhotoStorageHelper
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewOrderScreen(
    spareParts: List<SparePart>,
    tarifarioItems: List<TarifarioItem> = emptyList(),
    frequentClients: List<FrequentClient> = emptyList(),
    workshopTags: List<WorkshopTag> = emptyList(),
    onCreateTag: (String, TagColorOption) -> Unit = { _, _ -> },
    onDeleteTag: (Long) -> Unit = {},
    prefilledClient: FrequentClient? = null,
    onConsumePrefilledClient: () -> Unit = {},
    prefilledPart: PrefilledComparatorPart? = null,
    onConsumePrefilledPart: () -> Unit = {},
    prefilledBudgetQuote: PrefilledBudgetQuote? = null,
    onConsumePrefilledBudgetQuote: () -> Unit = {},
    prefilledDeviceModel: String? = null,
    onConsumePrefilledDeviceModel: () -> Unit = {},
    geminiApiKey: String = "",
    aiIdentifyState: GeminiModelIdentifyUiState = GeminiModelIdentifyUiState.Idle,
    onAnalyzeModelPhoto: (Context, Uri) -> Unit = { _, _ -> },
    onResetAiModelSearch: () -> Unit = {},
    onOpenSettingsClick: (() -> Unit)? = null,
    generateUniqueCode: suspend () -> String,
    onSaveOrder: (
        orderCode: String,
        createdAtMillis: Long,
        clientName: String,
        clientPhone: String,
        deviceModel: String,
        reportedIssue: String,
        estimatedDeliveryMillis: Long,
        estimatedBudget: Double,
        internalPartCost: Double,
        receptionCheck: Map<CheckItemKey, CheckStatus>,
        unlockPinOrPassword: String,
        unlockPattern: List<Int>,
        photoPaths: List<String>,
        usedSparePartId: Long?,
        usedSparePartName: String,
        labels: List<OrderLabel>,
        paymentStatus: PaymentStatus,
        advancePaymentAmount: Double,
        ownershipDeclared: Boolean,
        clientSignatureBase64: String
    ) -> Unit,
    onBackClick: () -> Unit,
    tourFocusSignatureTrigger: Int = 0
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    LaunchedEffect(tourFocusSignatureTrigger) {
        if (tourFocusSignatureTrigger > 0) {
            kotlinx.coroutines.delay(140)
            scrollState.animateScrollTo(scrollState.maxValue)
        }
    }

    val createdAtMillis = remember { System.currentTimeMillis() }
    var orderCode by remember { mutableStateOf(OrderCodeGenerator.generate()) }

    LaunchedEffect(Unit) {
        orderCode = generateUniqueCode()
    }

    var clientName by remember { mutableStateOf(prefilledClient?.clientName.orEmpty()) }
    var clientPhone by remember { mutableStateOf(prefilledClient?.clientPhone.orEmpty()) }
    var deviceModel by remember {
        mutableStateOf(
            prefilledDeviceModel?.takeIf { it.isNotBlank() } ?: prefilledPart?.queryHint.orEmpty()
        )
    }
    var reportedIssue by remember {
        mutableStateOf(
            prefilledBudgetQuote?.let { quote ->
                buildString {
                    if (quote.descriptionNote.isNotBlank()) append(quote.descriptionNote)
                    val paymentDetail = if (quote.installments > 1) {
                        "Presupuesto (${quote.paymentMethodLabel}: ${quote.installments} cuotas de ${Formatters.formatCurrency(quote.installmentAmount)})"
                    } else {
                        "Presupuesto (${quote.paymentMethodLabel})"
                    }
                    if (isNotEmpty()) append(" • ")
                    append(paymentDetail)
                }
            } ?: prefilledPart?.description?.takeIf { it.isNotBlank() }?.let { "Repuesto: $it" }.orEmpty()
        )
    }
    var estimatedDeliveryMillis by remember {
        mutableLongStateOf(Formatters.defaultEstimatedDeliveryMillis(createdAtMillis))
    }
    var budgetText by remember {
        mutableStateOf(
            prefilledBudgetQuote?.totalToCharge?.takeIf { it > 0.0 }?.let { amount ->
                if (amount % 1.0 == 0.0) amount.toLong().toString()
                else String.format(Locale.US, "%.2f", amount)
            }.orEmpty()
        )
    }
    var internalCostText by remember {
        mutableStateOf(
            (prefilledBudgetQuote?.partCost?.takeIf { it > 0.0 } ?: prefilledPart?.cost)?.let { cost ->
                if (cost % 1.0 == 0.0) cost.toLong().toString()
                else String.format(Locale.US, "%.2f", cost)
            }.orEmpty()
        )
    }
    var comparatorPartNote by remember { mutableStateOf(prefilledPart?.description.orEmpty()) }
    var selectedSparePart by remember { mutableStateOf<SparePart?>(null) }
    var showSparePartPicker by remember { mutableStateOf(false) }
    var showTarifarioPicker by remember { mutableStateOf(false) }
    var showModelIdentifierDialog by remember { mutableStateOf(false) }

    LaunchedEffect(prefilledPart) {
        if (prefilledPart != null) {
            onConsumePrefilledPart()
        }
    }

    LaunchedEffect(prefilledDeviceModel) {
        if (!prefilledDeviceModel.isNullOrBlank()) {
            deviceModel = prefilledDeviceModel
            onConsumePrefilledDeviceModel()
        }
    }

    LaunchedEffect(prefilledBudgetQuote) {
        if (prefilledBudgetQuote != null) {
            onConsumePrefilledBudgetQuote()
        }
    }

    LaunchedEffect(prefilledClient) {
        if (prefilledClient != null) {
            clientName = prefilledClient.clientName
            clientPhone = prefilledClient.clientPhone
            onConsumePrefilledClient()
        }
    }

    val clientSuggestions = remember(frequentClients, clientName, clientPhone) {
        FrequentClientSuggester.findSuggestions(
            clients = frequentClients,
            nameQuery = clientName,
            phoneQuery = clientPhone
        )
    }

    var accessSectionExpanded by remember { mutableStateOf(false) }
    var unlockPinOrPassword by remember { mutableStateOf("") }
    var unlockPattern by remember { mutableStateOf<List<Int>>(emptyList()) }
    var photoPaths by remember { mutableStateOf<List<String>>(emptyList()) }
    var showPhotoSourceDialog by remember { mutableStateOf(false) }
    var previewPhotoPath by remember { mutableStateOf<String?>(null) }
    var pendingCameraFile by remember { mutableStateOf<File?>(null) }

    var receptionCheck by remember { mutableStateOf(defaultReceptionCheck()) }
    var selectedLabels by remember { mutableStateOf<List<OrderLabel>>(emptyList()) }
    var showManageTagsDialog by remember { mutableStateOf(false) }
    var paymentStatus by remember { mutableStateOf(PaymentStatus.PENDIENTE) }
    var advancePaymentText by remember { mutableStateOf("") }
    var ownershipDeclared by remember { mutableStateOf(true) }
    var clientSignatureBase64 by remember { mutableStateOf("") }
    var showSignaturePad by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var validationAttempted by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val file = pendingCameraFile
        pendingCameraFile = null
        if (success && file != null && file.exists() && file.length() > 0L) {
            photoPaths = photoPaths + file.absolutePath
        } else if (file != null) {
            file.delete()
        }
    }

    val pickMultipleMediaLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 5)
    ) { uris: List<Uri> ->
        if (uris.isEmpty()) return@rememberLauncherForActivityResult
        coroutineScope.launch {
            val savedPaths = mutableListOf<String>()
            uris.forEach { uri ->
                PhotoStorageHelper.copyPickedPhotoToInternalStorage(context, uri)
                    .onSuccess { savedPaths.add(it) }
            }
            if (savedPaths.isNotEmpty()) {
                photoPaths = photoPaths + savedPaths
            } else {
                Toast.makeText(
                    context,
                    "No se pudieron guardar las fotos seleccionadas.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    val parsedBudget = budgetText.replace(",", ".").toDoubleOrNull()
    val parsedPartCost = internalCostText.replace(",", ".").toDoubleOrNull() ?: 0.0

    val nameError = validationAttempted && clientName.isBlank()
    val phoneError = validationAttempted && clientPhone.isBlank()
    val modelError = validationAttempted && deviceModel.isBlank()
    val issueError = validationAttempted && reportedIssue.isBlank()
    val budgetError = validationAttempted && (parsedBudget == null || parsedBudget < 0.0)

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
                reportedIssue = item.name
                budgetText = TarifarioCalculator.formatEditablePrice(item.price)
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

    if (showSignaturePad) {
        SignaturePadDialog(
            clientName = clientName,
            onSaveSignature = { encoded ->
                clientSignatureBase64 = encoded
                showSignaturePad = false
            },
            onDismiss = { showSignaturePad = false }
        )
    }

    if (showPhotoSourceDialog) {
        AlertDialog(
            onDismissRequest = { showPhotoSourceDialog = false },
            containerColor = WorkshopSurface,
            title = {
                Text(
                    text = "Adjuntar fotos del equipo",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            showPhotoSourceDialog = false
                            val (file, uri) = PhotoStorageHelper.createCameraPhotoDestination(context)
                            pendingCameraFile = file
                            runCatching {
                                takePictureLauncher.launch(uri)
                            }.onFailure {
                                file.delete()
                                pendingCameraFile = null
                                Toast.makeText(
                                    context,
                                    "No se pudo abrir la cámara.",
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
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("photo_source_camera_button")
                    ) {
                        Icon(Icons.Filled.AddAPhoto, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Tomar foto con la cámara", color = Color.White, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            showPhotoSourceDialog = false
                            pickMultipleMediaLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TechCyanSecondary,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("photo_source_gallery_button")
                    ) {
                        Icon(Icons.Filled.PhotoLibrary, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Elegir de la galería", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showPhotoSourceDialog = false }) {
                    Text("Cancelar", color = InkSecondary)
                }
            }
        )
    }

    if (previewPhotoPath != null) {
        FullScreenPhotoDialog(
            photoPath = previewPhotoPath!!,
            onDismiss = { previewPhotoPath = null }
        )
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = Formatters.localMillisToUtcMidnight(estimatedDeliveryMillis)
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { utcMillis ->
                            estimatedDeliveryMillis = Formatters.utcMidnightToLocalNoon(utcMillis)
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Aceptar", color = CobaltPrimary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancelar", color = InkSecondary)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Scaffold(
        containerColor = WorkshopBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CobaltPrimary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                ),
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.testTag("back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = Color.White
                        )
                    }
                },
                title = {
                    Text(
                        text = "Nueva Orden (Recepción)",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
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
                Card(
                    colors = CardDefaults.cardColors(containerColor = CobaltContainer),
                    border = BorderStroke(1.dp, CobaltPrimary.copy(alpha = 0.35f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "BOLETA GENERADA",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = OnCobaltContainer
                            )
                            Text(
                                text = "Ingreso: ${Formatters.formatDateTime(createdAtMillis)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = OnCobaltContainer
                            )
                        }
                        OrderCodeChip(orderCode = orderCode)
                    }
                }

                if (comparatorPartNote.isNotBlank()) {
                    Surface(
                        color = EmeraldGreenContainer,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, EmeraldGreen.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Repuesto cotizado desde Comparador",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = OnEmeraldContainer
                            )
                            Text(
                                text = comparatorPartNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = OnEmeraldContainer
                            )
                        }
                    }
                }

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
                        Text(
                            text = "Datos del cliente y equipo",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary
                        )

                        WorkshopTextField(
                            value = clientName,
                            onValueChange = { clientName = it },
                            label = "Nombre del cliente *",
                            placeholder = "Ej. Juan Pérez",
                            leadingIcon = {
                                Icon(Icons.Filled.Person, contentDescription = null, tint = CobaltPrimary)
                            },
                            isError = nameError,
                            errorText = "Ingresa el nombre del cliente",
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                            modifier = Modifier.testTag("client_name_input")
                        )

                        WorkshopTextField(
                            value = clientPhone,
                            onValueChange = { clientPhone = it },
                            label = "Teléfono (WhatsApp) *",
                            placeholder = "Ej. +5491123456789",
                            leadingIcon = {
                                Icon(Icons.Filled.Phone, contentDescription = null, tint = CobaltPrimary)
                            },
                            isError = phoneError,
                            errorText = "Ingresa un número de WhatsApp",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier.testTag("client_phone_input")
                        )

                        if (clientSuggestions.isNotEmpty()) {
                            Surface(
                                color = CobaltContainer.copy(alpha = 0.65f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, CobaltPrimary.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("frequent_client_suggestions_card")
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "Clientes frecuentes (toca para completar)",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = OnCobaltContainer
                                    )
                                    clientSuggestions.forEachIndexed { index, suggestion ->
                                        Surface(
                                            color = WorkshopSurface,
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.dp, InkOutline),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable {
                                                    clientName = suggestion.clientName
                                                    clientPhone = suggestion.clientPhone
                                                }
                                                .testTag("client_suggestion_$index")
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = suggestion.clientName.ifBlank { "Sin nombre" },
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = InkPrimary
                                                    )
                                                    Text(
                                                        text = suggestion.clientPhone.ifBlank { "Sin teléfono" },
                                                        fontFamily = JetBrainsMonoFontFamily,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = InkSecondary
                                                    )
                                                }
                                                Surface(
                                                    color = CobaltContainer,
                                                    shape = RoundedCornerShape(8.dp)
                                                ) {
                                                    Text(
                                                        text = "${suggestion.orderCount} ${if (suggestion.orderCount == 1) "orden" else "órdenes"}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = OnCobaltContainer,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        WorkshopTextField(
                            value = deviceModel,
                            onValueChange = { deviceModel = it },
                            label = "Modelo del celular *",
                            placeholder = "Ej. Samsung Galaxy A54 / iPhone 13",
                            leadingIcon = {
                                Icon(Icons.Filled.Smartphone, contentDescription = null, tint = CobaltPrimary)
                            },
                            isError = modelError,
                            errorText = "Ingresa el modelo del celular",
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                            modifier = Modifier.testTag("device_model_input")
                        )

                        OutlinedButton(
                            onClick = { showModelIdentifierDialog = true },
                            border = BorderStroke(1.dp, CobaltPrimary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("new_order_identify_model_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.QrCodeScanner,
                                contentDescription = null,
                                tint = CobaltPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "¿No sabés el modelo? Identificar por código o foto",
                                fontWeight = FontWeight.Bold,
                                color = CobaltPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (showModelIdentifierDialog) {
                            ModelIdentifierPickerDialog(
                                geminiApiKey = geminiApiKey,
                                aiIdentifyState = aiIdentifyState,
                                onAnalyzePhoto = onAnalyzeModelPhoto,
                                onResetAiState = onResetAiModelSearch,
                                onOpenSettings = onOpenSettingsClick,
                                onSelectModel = { picked -> deviceModel = picked },
                                onDismiss = { showModelIdentifierDialog = false }
                            )
                        }

                        WorkshopTextField(
                            value = reportedIssue,
                            onValueChange = { reportedIssue = it },
                            label = "Falla reportada por el cliente *",
                            placeholder = "Describe el problema indicado al recibir el equipo...",
                            leadingIcon = {
                                Icon(Icons.Filled.ReportProblem, contentDescription = null, tint = CobaltPrimary)
                            },
                            isError = issueError,
                            errorText = "Describe la falla reportada",
                            singleLine = false,
                            minLines = 3,
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                            modifier = Modifier.testTag("reported_issue_input")
                        )

                        OutlinedButton(
                            onClick = { showTarifarioPicker = true },
                            border = BorderStroke(1.dp, CobaltPrimary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("new_order_choose_tarifario_button")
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

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Fecha estimada de entrega",
                                style = MaterialTheme.typography.labelLarge,
                                color = InkPrimary
                            )
                            Surface(
                                color = WorkshopBackground,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, InkOutline),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { showDatePicker = true }
                                    .testTag("delivery_date_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.CalendarMonth,
                                            contentDescription = "Seleccionar fecha",
                                            tint = CobaltPrimary
                                        )
                                        Text(
                                            text = Formatters.formatDate(estimatedDeliveryMillis),
                                            fontFamily = JetBrainsMonoFontFamily,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = InkPrimary
                                        )
                                    }
                                    Surface(
                                        color = CobaltPrimary,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = "Cambiar",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Optional inventory spare part selector
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Usar repuesto del inventario (opcional)",
                                style = MaterialTheme.typography.labelLarge,
                                color = InkPrimary
                            )
                            Surface(
                                color = if (selectedSparePart != null) CobaltContainer else WorkshopBackground,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (selectedSparePart != null) CobaltPrimary else InkOutline
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { showSparePartPicker = true }
                                    .testTag("select_spare_part_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Inventory2,
                                            contentDescription = null,
                                            tint = CobaltPrimary
                                        )
                                        Column {
                                            Text(
                                                text = selectedSparePart?.name ?: "Seleccionar repuesto...",
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (selectedSparePart != null) OnCobaltContainer else InkSecondary
                                            )
                                            if (selectedSparePart != null) {
                                                Text(
                                                    text = "Se descontará 1 unidad de stock al guardar",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = OnCobaltContainer
                                                )
                                            }
                                        }
                                    }
                                    Surface(
                                        color = CobaltPrimary,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = if (selectedSparePart != null) "Cambiar" else "Elegir",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }
                        }

                        WorkshopTextField(
                            value = budgetText,
                            onValueChange = { budgetText = it },
                            label = "Precio cobrado al cliente ($) *",
                            placeholder = "0.00",
                            isError = budgetError,
                            errorText = "Ingresa un monto válido",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.testTag("budget_input")
                        )

                        WorkshopTextField(
                            value = internalCostText,
                            onValueChange = { internalCostText = it },
                            label = "Costo del repuesto ($)",
                            placeholder = "0.00",
                            supportingText = "Dato interno • No visible en el comprobante del cliente",
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = "Dato interno",
                                    tint = InkSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.testTag("part_cost_input")
                        )

                        if (parsedBudget != null) {
                            val estimatedProfit = parsedBudget - parsedPartCost
                            val positive = estimatedProfit >= 0.0
                            Surface(
                                color = if (positive) EmeraldGreenContainer else CrimsonRedContainer,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Ganancia neta estimada (uso interno)",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (positive) OnEmeraldContainer else OnCrimsonContainer
                                    )
                                    Text(
                                        text = Formatters.formatCurrency(estimatedProfit),
                                        fontFamily = JetBrainsMonoFontFamily,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (positive) EmeraldGreen else CrimsonRed
                                    )
                                }
                            }
                        }
                    }
                }

                // Collapsible section: Acceso y Estado Físico
                Card(
                    colors = CardDefaults.cardColors(containerColor = WorkshopSurface),
                    border = BorderStroke(1.dp, InkOutline),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { accessSectionExpanded = !accessSectionExpanded }
                                .padding(16.dp)
                                .testTag("access_physical_section_header"),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Acceso y Estado Físico",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = InkPrimary
                                )
                                Text(
                                    text = "PIN/contraseña, patrón visual 3x3 y fotos al ingresar",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary
                                )
                            }
                            Icon(
                                imageVector = if (accessSectionExpanded) {
                                    Icons.Filled.ExpandLess
                                } else {
                                    Icons.Filled.ExpandMore
                                },
                                contentDescription = if (accessSectionExpanded) "Contraer" else "Expandir",
                                tint = CobaltPrimary
                            )
                        }

                        AnimatedVisibility(visible = accessSectionExpanded) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                HorizontalDivider(color = InkOutline.copy(alpha = 0.6f))

                                WorkshopTextField(
                                    value = unlockPinOrPassword,
                                    onValueChange = { unlockPinOrPassword = it },
                                    label = "PIN / Contraseña de desbloqueo",
                                    placeholder = "Ej. 1234 o clave alfanumérica",
                                    leadingIcon = {
                                        Icon(Icons.Filled.Pin, contentDescription = null, tint = CobaltPrimary)
                                    },
                                    modifier = Modifier.testTag("unlock_pin_input")
                                )

                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = "Patrón de desbloqueo (cuadrícula 3x3)",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = InkPrimary
                                    )
                                    PatternLockGrid(
                                        pattern = unlockPattern,
                                        isReadOnly = false,
                                        onPatternChange = { unlockPattern = it }
                                    )
                                }

                                HorizontalDivider(color = InkOutline.copy(alpha = 0.6f))

                                OutlinedButton(
                                    onClick = { showPhotoSourceDialog = true },
                                    border = BorderStroke(1.dp, CobaltPrimary),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("attach_photos_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AddAPhoto,
                                        contentDescription = null,
                                        tint = CobaltPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Adjuntar fotos del equipo (${photoPaths.size})",
                                        fontWeight = FontWeight.Bold,
                                        color = CobaltPrimary
                                    )
                                }

                                DevicePhotosRow(
                                    photoPaths = photoPaths,
                                    canRemove = true,
                                    onRemovePhoto = { pathToRemove ->
                                        photoPaths = photoPaths.filterNot { it == pathToRemove }
                                        PhotoStorageHelper.deletePhotoIfExists(pathToRemove)
                                    },
                                    onPhotoClick = { path -> previewPhotoPath = path }
                                )
                            }
                        }
                    }
                }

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
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Chequeo de funciones al recibir",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = InkPrimary
                            )
                            Text(
                                text = "Toca cada botón para alternar entre Funciona, No funciona o Sin probar.",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary
                            )
                        }
                        ReceptionCheckGrid(
                            statuses = receptionCheck,
                            isLocked = false,
                            onToggleItem = { key ->
                                val nextStatus = (receptionCheck[key] ?: CheckStatus.SIN_PROBAR).next()
                                receptionCheck = receptionCheck.toMutableMap().apply {
                                    put(key, nextStatus)
                                }
                            }
                        )
                    }
                }

                OrderLabelsSelectorCard(
                    selectedLabels = selectedLabels,
                    availableTags = workshopTags,
                    enabled = true,
                    onToggleLabel = { clickedLabel ->
                        val key = clickedLabel.name.trim().lowercase()
                        selectedLabels = if (selectedLabels.any { it.name.trim().lowercase() == key }) {
                            selectedLabels.filterNot { it.name.trim().lowercase() == key }
                        } else {
                            selectedLabels + clickedLabel
                        }
                    },
                    onOpenManageTags = { showManageTagsDialog = true }
                )

                PaymentStatusSelectorCard(
                    estimatedBudget = parsedBudget ?: 0.0,
                    paymentStatus = paymentStatus,
                    advanceAmountText = advancePaymentText,
                    enabled = true,
                    onPaymentStatusChange = { paymentStatus = it },
                    onAdvanceAmountChange = { advancePaymentText = it }
                )

                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (ownershipDeclared) EmeraldGreenContainer.copy(alpha = 0.45f) else WorkshopSurface
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (ownershipDeclared) EmeraldGreen.copy(alpha = 0.55f) else InkOutline
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { ownershipDeclared = !ownershipDeclared }
                        .testTag("ownership_declaration_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Checkbox(
                            checked = ownershipDeclared,
                            onCheckedChange = { ownershipDeclared = it },
                            colors = CheckboxDefaults.colors(
                                checkedColor = EmeraldGreen,
                                uncheckedColor = InkSecondary,
                                checkmarkColor = Color.White
                            ),
                            modifier = Modifier.testTag("ownership_declaration_checkbox")
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = OWNERSHIP_DECLARATION_CHECKBOX_LABEL,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = InkPrimary
                            )
                            Text(
                                text = OWNERSHIP_FRP_DISCLAIMER_TEXT,
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary
                            )
                        }
                    }
                }

                ClientSignatureCard(
                    signatureBase64 = clientSignatureBase64,
                    signerName = clientName,
                    onOpenSignaturePad = { showSignaturePad = true },
                    onClearSignature = { clientSignatureBase64 = "" },
                    modifier = Modifier.spotlightTarget(com.example.model.SpotlightTargetId.NEW_ORDER_SIGNATURE_CARD)
                )

                WarrantyConditionsCard()

                Button(
                    onClick = {
                        validationAttempted = true
                        val valid = clientName.isNotBlank() &&
                            clientPhone.isNotBlank() &&
                            deviceModel.isNotBlank() &&
                            reportedIssue.isNotBlank() &&
                            parsedBudget != null &&
                            parsedBudget >= 0.0
                        if (valid && !isSaving) {
                            isSaving = true
                            val advanceParsed = advancePaymentText.replace(",", ".").toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
                            onSaveOrder(
                                orderCode,
                                createdAtMillis,
                                clientName,
                                clientPhone,
                                deviceModel,
                                reportedIssue,
                                estimatedDeliveryMillis,
                                parsedBudget,
                                parsedPartCost,
                                receptionCheck,
                                unlockPinOrPassword,
                                unlockPattern,
                                photoPaths,
                                selectedSparePart?.id,
                                selectedSparePart?.name.orEmpty(),
                                selectedLabels,
                                paymentStatus,
                                advanceParsed,
                                ownershipDeclared,
                                clientSignatureBase64
                            )
                        }
                    },
                    enabled = !isSaving,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldGreen,
                        contentColor = Color.White,
                        disabledContainerColor = SlateNeutralContainer,
                        disabledContentColor = InkSecondary
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("save_order_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isSaving) "Guardando boleta..." else "Finalizar y guardar boleta",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}
