package com.example.ui

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint as AndroidPaint
import android.graphics.Path as AndroidPath
import android.util.Base64
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.model.BudgetCalculator
import com.example.model.BudgetFeePreferences
import com.example.model.PaymentMethodPreset
import com.example.model.PrefilledBudgetQuote
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.AmberWarningContainer
import com.example.ui.theme.CobaltContainer
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldGreenContainer
import com.example.ui.theme.InkOutline
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OnAmberContainer
import com.example.ui.theme.OnCobaltContainer
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.theme.WorkshopBackground
import com.example.ui.theme.WorkshopSurface
import com.example.util.Formatters
import com.example.util.WhatsAppHelper
import java.io.ByteArrayOutputStream
import java.util.Locale

@Composable
fun ClientSignatureCard(
    signatureBase64: String,
    signerName: String,
    subtitle: String = "Firma táctil en pantalla incluida automáticamente en el comprobante PDF.",
    onOpenSignaturePad: () -> Unit,
    onClearSignature: () -> Unit,
    modifier: Modifier = Modifier
) {
    val previewBitmap = remember(signatureBase64) { decodeSignatureImageBitmap(signatureBase64) }
    val hasSignature = previewBitmap != null

    Card(
        colors = CardDefaults.cardColors(containerColor = WorkshopSurface),
        border = BorderStroke(1.dp, if (hasSignature) EmeraldGreen.copy(alpha = 0.55f) else InkOutline),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("client_signature_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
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
                        color = if (hasSignature) EmeraldGreenContainer else CobaltContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Draw,
                            contentDescription = null,
                            tint = if (hasSignature) OnEmeraldContainer else OnCobaltContainer,
                            modifier = Modifier
                                .padding(6.dp)
                                .size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Firma del Cliente",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                    }
                }
                if (hasSignature) {
                    Surface(
                        color = EmeraldGreenContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "Firmado ✓",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = OnEmeraldContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            if (previewBitmap != null) {
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, InkOutline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            bitmap = previewBitmap,
                            contentDescription = "Firma digital del cliente",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(8.dp)
                        )
                        if (signerName.isNotBlank()) {
                            Text(
                                text = "Firmó: ${signerName.trim()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkSecondary,
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenSignaturePad,
                    border = BorderStroke(1.dp, CobaltPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("capture_signature_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Draw,
                        contentDescription = null,
                        tint = CobaltPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (hasSignature) "Volver a firmar" else "Firma del Cliente",
                        fontWeight = FontWeight.Bold,
                        color = CobaltPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (hasSignature) {
                    OutlinedButton(
                        onClick = onClearSignature,
                        border = BorderStroke(1.dp, InkOutline),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("clear_saved_signature_button")
                    ) {
                        Text(
                            text = "Quitar",
                            fontWeight = FontWeight.SemiBold,
                            color = InkSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SignaturePadDialog(
    clientName: String,
    onSaveSignature: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val strokes = remember { mutableStateListOf<List<Offset>>() }
    var currentStroke by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var canvasSize by remember { mutableStateOf(IntSize(600, 260)) }
    val hasInk = strokes.isNotEmpty() || currentStroke.isNotEmpty()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = WorkshopSurface,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Firma del Cliente",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary
                )
                Text(
                    text = if (clientName.isNotBlank()) {
                        "Conformidad de ${clientName.trim()} en pantalla"
                    } else {
                        "Dibuja la firma con el dedo dentro del recuadro"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.5.dp, CobaltPrimary.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(RoundedCornerShape(14.dp))
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        if (!hasInk) {
                            Text(
                                text = "Firma aquí con el dedo",
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkSecondary.copy(alpha = 0.6f),
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }
                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .clipToBounds()
                                .onSizeChanged { canvasSize = it }
                                .pointerInput(Unit) {
                                    detectDragGestures(
                                        onDragStart = { startOffset ->
                                            currentStroke = listOf(startOffset)
                                        },
                                        onDrag = { change, _ ->
                                            change.consume()
                                            val clamped = Offset(
                                                x = change.position.x.coerceIn(0f, canvasSize.width.toFloat()),
                                                y = change.position.y.coerceIn(0f, canvasSize.height.toFloat())
                                            )
                                            currentStroke = currentStroke + clamped
                                        },
                                        onDragEnd = {
                                            if (currentStroke.isNotEmpty()) {
                                                strokes.add(currentStroke)
                                            }
                                            currentStroke = emptyList()
                                        },
                                        onDragCancel = {
                                            currentStroke = emptyList()
                                        }
                                    )
                                }
                                .testTag("signature_pad_canvas")
                        ) {
                            val allStrokes = if (currentStroke.isNotEmpty()) {
                                strokes + listOf(currentStroke)
                            } else {
                                strokes.toList()
                            }
                            allStrokes.forEach { pts ->
                                if (pts.size == 1) {
                                    drawCircle(
                                        color = Color(0xFF0F172A),
                                        radius = 3.2f,
                                        center = pts.first()
                                    )
                                } else if (pts.size > 1) {
                                    val path = Path().apply {
                                        moveTo(pts.first().x, pts.first().y)
                                        for (i in 1 until pts.size) {
                                            lineTo(pts[i].x, pts[i].y)
                                        }
                                    }
                                    drawPath(
                                        path = path,
                                        color = Color(0xFF0F172A),
                                        style = Stroke(
                                            width = 6f,
                                            cap = StrokeCap.Round,
                                            join = StrokeJoin.Round
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                OutlinedButton(
                    onClick = {
                        strokes.clear()
                        currentStroke = emptyList()
                    },
                    border = BorderStroke(1.dp, InkOutline),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 44.dp)
                        .testTag("signature_clear_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.CleaningServices,
                        contentDescription = null,
                        tint = InkSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Limpiar", fontWeight = FontWeight.SemiBold, color = InkSecondary)
                }
            }
        },
        confirmButton = {
            Button(
                enabled = hasInk,
                onClick = {
                    val encoded = renderStrokesToPngBase64(
                        strokes = strokes.toList(),
                        sourceSize = canvasSize
                    )
                    if (encoded.isNotBlank()) {
                        onSaveSignature(encoded)
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmeraldGreen,
                    contentColor = Color.White
                ),
                modifier = Modifier.testTag("signature_save_button")
            ) {
                Text("Guardar firma", fontWeight = FontWeight.Bold, color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = InkSecondary)
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BudgetCalculatorDialog(
    onCreateOrderFromQuote: (PrefilledBudgetQuote) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val feePrefs = remember(context) { BudgetFeePreferences(context) }

    var presets by remember { mutableStateOf(feePrefs.loadPresets()) }
    var selectedMethodId by remember { mutableStateOf(presets.first().id) }
    var partCostText by remember { mutableStateOf("") }
    var laborCostText by remember { mutableStateOf("") }
    var noteHint by remember { mutableStateOf("") }
    var editingSelectedFee by remember { mutableStateOf(false) }

    val selectedPreset = remember(presets, selectedMethodId) {
        presets.find { it.id == selectedMethodId } ?: presets.first()
    }
    var customPercentText by remember(selectedPreset.id, selectedPreset.feePercent) {
        mutableStateOf(
            if (selectedPreset.feePercent % 1.0 == 0.0) {
                selectedPreset.feePercent.toInt().toString()
            } else {
                String.format(Locale.US, "%.1f", selectedPreset.feePercent)
            }
        )
    }

    val partCost = partCostText.replace(",", ".").toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val laborCost = laborCostText.replace(",", ".").toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val calculation = remember(partCost, laborCost, selectedPreset) {
        BudgetCalculator.calculate(
            partCost = partCost,
            laborCost = laborCost,
            method = selectedPreset
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = WorkshopSurface,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = CobaltContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Calculate,
                        contentDescription = null,
                        tint = CobaltPrimary,
                        modifier = Modifier
                            .padding(6.dp)
                            .size(20.dp)
                    )
                }
                Column {
                    Text(
                        text = "Calculadora de Presupuestos",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary
                    )
                    Text(
                        text = "Cuotas, comisiones MP/tarjetas y ganancia neta",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = partCostText,
                        onValueChange = { partCostText = it },
                        singleLine = true,
                        label = { Text("Repuesto ($)") },
                        placeholder = { Text("0") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = workshopTextFieldColors(),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("budget_calc_part_cost_input")
                    )
                    OutlinedTextField(
                        value = laborCostText,
                        onValueChange = { laborCostText = it },
                        singleLine = true,
                        label = { Text("Mano de obra ($)") },
                        placeholder = { Text("0") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = workshopTextFieldColors(),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("budget_calc_labor_cost_input")
                    )
                }

                OutlinedTextField(
                    value = noteHint,
                    onValueChange = { noteHint = it },
                    singleLine = true,
                    label = { Text("Equipo o reparación (opcional)") },
                    placeholder = { Text("Ej. Cambio módulo A54") },
                    colors = workshopTextFieldColors(),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("budget_calc_note_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Medio de pago y comisión",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary
                    )
                    TextButton(
                        onClick = { editingSelectedFee = !editingSelectedFee },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier.testTag("budget_calc_edit_fee_toggle")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = null,
                            tint = CobaltPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (editingSelectedFee) "Listo" else "Editar %",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = CobaltPrimary
                        )
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    presets.forEach { method ->
                        val selected = method.id == selectedPreset.id
                        val pctLabel = if (method.feePercent % 1.0 == 0.0) {
                            "${method.feePercent.toInt()}%"
                        } else {
                            "${method.feePercent}%"
                        }
                        Surface(
                            color = if (selected) CobaltPrimary else WorkshopBackground,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (selected) CobaltPrimary else InkOutline),
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { selectedMethodId = method.id }
                                .testTag("budget_calc_method_${method.id}")
                        ) {
                            Text(
                                text = "${method.label} ($pctLabel)",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                                color = if (selected) Color.White else InkPrimary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                if (editingSelectedFee) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = customPercentText,
                            onValueChange = { customPercentText = it },
                            singleLine = true,
                            label = { Text("% comisión (${selectedPreset.label})") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            colors = workshopTextFieldColors(),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("budget_calc_fee_percent_input")
                        )
                        Button(
                            onClick = {
                                val parsed = customPercentText.replace(",", ".").toDoubleOrNull()
                                if (parsed != null && parsed in 0.0..85.0) {
                                    feePrefs.saveCustomPercent(selectedPreset.id, parsed)
                                    presets = feePrefs.loadPresets()
                                    editingSelectedFee = false
                                } else {
                                    Toast.makeText(
                                        context,
                                        "Ingresa un % válido entre 0 y 85",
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
                                .heightIn(min = 48.dp)
                                .testTag("budget_calc_save_fee_button")
                        ) {
                            Text("Guardar %", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }

                // Results card
                Surface(
                    color = EmeraldGreenContainer.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, EmeraldGreen.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("budget_calc_results_card")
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
                            Text(
                                text = "Total Final a cobrar",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = OnEmeraldContainer
                            )
                            Text(
                                text = Formatters.formatCurrency(calculation.totalToCharge),
                                fontFamily = JetBrainsMonoFontFamily,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = EmeraldGreen
                            )
                        }

                        if (calculation.installments > 1) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${calculation.installments} cuotas de",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = OnEmeraldContainer
                                )
                                Text(
                                    text = Formatters.formatCurrency(calculation.installmentAmount),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = CobaltPrimary
                                )
                            }
                        }

                        HorizontalDivider(color = EmeraldGreen.copy(alpha = 0.25f))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Comisión financiera estimada",
                                style = MaterialTheme.typography.labelMedium,
                                color = OnEmeraldContainer
                            )
                            Text(
                                text = Formatters.formatCurrency(calculation.estimatedFeeAmount),
                                fontFamily = JetBrainsMonoFontFamily,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = InkPrimary
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Ganancia neta limpia del taller",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = OnEmeraldContainer
                            )
                            Text(
                                text = Formatters.formatCurrency(calculation.netWorkshopProfit),
                                fontFamily = JetBrainsMonoFontFamily,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = EmeraldGreen
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        enabled = calculation.totalToCharge > 0.0,
                        onClick = {
                            val message = WhatsAppHelper.buildBudgetQuoteWhatsAppMessage(
                                calculation = calculation,
                                descriptionHint = noteHint
                            )
                            WhatsAppHelper.openWhatsAppBudgetQuote(
                                context = context,
                                message = message
                            ).onFailure { err ->
                                Toast.makeText(
                                    context,
                                    err.message ?: "No se pudo abrir WhatsApp",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = WhatsAppGreen,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("budget_calc_whatsapp_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Chat,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Enviar presupuesto por WhatsApp",
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Button(
                        enabled = calculation.totalToCharge > 0.0,
                        onClick = {
                            onCreateOrderFromQuote(
                                PrefilledBudgetQuote(
                                    totalToCharge = calculation.totalToCharge,
                                    partCost = partCost,
                                    laborCost = laborCost,
                                    paymentMethodLabel = calculation.method.label,
                                    installments = calculation.installments,
                                    installmentAmount = calculation.installmentAmount,
                                    descriptionNote = noteHint.trim()
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CobaltPrimary,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("budget_calc_create_order_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AddCircleOutline,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Crear Orden con este monto",
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar", color = InkSecondary, fontWeight = FontWeight.Bold)
            }
        }
    )
}

fun decodeSignatureImageBitmap(signatureBase64: String): ImageBitmap? {
    val trimmed = signatureBase64.trim()
    if (trimmed.isEmpty()) return null
    val cleanPayload = trimmed.substringAfter("base64,", trimmed)
    return runCatching {
        val bytes = Base64.decode(cleanPayload, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
    }.getOrNull()
}

private fun renderStrokesToPngBase64(
    strokes: List<List<Offset>>,
    sourceSize: IntSize
): String {
    if (strokes.isEmpty()) return ""
    val outWidth = 600
    val outHeight = 240
    val srcW = sourceSize.width.coerceAtLeast(1).toFloat()
    val srcH = sourceSize.height.coerceAtLeast(1).toFloat()
    val scaleX = outWidth / srcW
    val scaleY = outHeight / srcH

    val bitmap = Bitmap.createBitmap(outWidth, outHeight, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bitmap)
    canvas.drawColor(AndroidColor.WHITE)

    val paint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#0F172A")
        style = AndroidPaint.Style.STROKE
        strokeWidth = 5f
        strokeCap = AndroidPaint.Cap.ROUND
        strokeJoin = AndroidPaint.Join.ROUND
    }

    strokes.forEach { pts ->
        if (pts.size == 1) {
            val pt = pts.first()
            canvas.drawCircle(pt.x * scaleX, pt.y * scaleY, 3f, paint)
        } else if (pts.size > 1) {
            val path = AndroidPath().apply {
                moveTo(pts.first().x * scaleX, pts.first().y * scaleY)
                for (i in 1 until pts.size) {
                    lineTo(pts[i].x * scaleX, pts[i].y * scaleY)
                }
            }
            canvas.drawPath(path, paint)
        }
    }

    val output = ByteArrayOutputStream()
    bitmap.compress(Bitmap.CompressFormat.PNG, 90, output)
    bitmap.recycle()
    return Base64.encodeToString(output.toByteArray(), Base64.NO_WRAP)
}
