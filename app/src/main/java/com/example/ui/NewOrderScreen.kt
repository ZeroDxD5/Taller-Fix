package com.example.ui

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
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.model.CheckItemKey
import com.example.model.CheckStatus
import com.example.model.OrderCodeGenerator
import com.example.model.defaultReceptionCheck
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
import com.example.ui.theme.WorkshopBackground
import com.example.ui.theme.WorkshopSurface
import com.example.util.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewOrderScreen(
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
        receptionCheck: Map<CheckItemKey, CheckStatus>
    ) -> Unit,
    onBackClick: () -> Unit
) {
    val createdAtMillis = remember { System.currentTimeMillis() }
    var orderCode by remember { mutableStateOf(OrderCodeGenerator.generate()) }

    LaunchedEffect(Unit) {
        orderCode = generateUniqueCode()
    }

    var clientName by remember { mutableStateOf("") }
    var clientPhone by remember { mutableStateOf("") }
    var deviceModel by remember { mutableStateOf("") }
    var reportedIssue by remember { mutableStateOf("") }
    var estimatedDeliveryMillis by remember {
        mutableLongStateOf(Formatters.defaultEstimatedDeliveryMillis(createdAtMillis))
    }
    var budgetText by remember { mutableStateOf("") }
    var internalCostText by remember { mutableStateOf("") }
    var receptionCheck by remember { mutableStateOf(defaultReceptionCheck()) }

    var showDatePicker by remember { mutableStateOf(false) }
    var validationAttempted by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }

    val parsedBudget = budgetText.replace(",", ".").toDoubleOrNull()
    val parsedPartCost = internalCostText.replace(",", ".").toDoubleOrNull() ?: 0.0

    val nameError = validationAttempted && clientName.isBlank()
    val phoneError = validationAttempted && clientPhone.isBlank()
    val modelError = validationAttempted && deviceModel.isBlank()
    val issueError = validationAttempted && reportedIssue.isBlank()
    val budgetError = validationAttempted && (parsedBudget == null || parsedBudget < 0.0)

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
                    .verticalScroll(rememberScrollState())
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

                        // Customer price & Internal spare part cost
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
                                receptionCheck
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

@Composable
private fun WorkshopTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    modifier: Modifier = Modifier,
    leadingIcon: @Composable (() -> Unit)? = null,
    isError: Boolean = false,
    errorText: String? = null,
    supportingText: String? = null,
    singleLine: Boolean = true,
    minLines: Int = 1,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = { Text(placeholder, color = InkSecondary) },
        leadingIcon = leadingIcon,
        singleLine = singleLine,
        minLines = minLines,
        isError = isError,
        supportingText = when {
            isError && errorText != null -> {
                { Text(errorText, color = CrimsonRed) }
            }
            supportingText != null -> {
                { Text(supportingText, color = InkSecondary) }
            }
            else -> null
        },
        keyboardOptions = keyboardOptions,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = WorkshopSurface,
            unfocusedContainerColor = WorkshopSurface,
            focusedTextColor = InkPrimary,
            unfocusedTextColor = InkPrimary,
            focusedBorderColor = CobaltPrimary,
            unfocusedBorderColor = InkOutline,
            focusedLabelColor = CobaltPrimary,
            unfocusedLabelColor = InkSecondary,
            errorBorderColor = CrimsonRed,
            errorLabelColor = CrimsonRed
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.fillMaxWidth()
    )
}
