package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Label
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.OrderLabel
import com.example.model.PaymentStatus
import com.example.model.TagColorOption
import com.example.model.WorkshopTag
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.AmberWarningContainer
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
import com.example.ui.theme.OnAmberContainer
import com.example.ui.theme.OnCobaltContainer
import com.example.ui.theme.OnCrimsonContainer
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.WorkshopBackground
import com.example.ui.theme.WorkshopSurface
import com.example.util.Formatters

@Composable
fun OrderLabelPill(
    label: OrderLabel,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val bgColor = Color(label.colorOption.containerHex)
    val fgColor = Color(label.colorOption.textHex)
    val borderColor = Color(label.colorOption.accentHex).copy(alpha = 0.45f)

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = if (compact) 7.dp else 9.dp,
                vertical = if (compact) 3.dp else 4.dp
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(if (compact) 6.dp else 7.dp)
                    .clip(CircleShape)
                    .background(Color(label.colorOption.accentHex))
            )
            Text(
                text = label.name,
                style = if (compact) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = fgColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun PaymentStatusBadgePill(
    paymentStatus: PaymentStatus,
    remainingBalance: Double,
    modifier: Modifier = Modifier
) {
    val (bg, fg, border, labelText) = when (paymentStatus) {
        PaymentStatus.PAGADO_TOTAL -> listOf(
            EmeraldGreenContainer,
            OnEmeraldContainer,
            EmeraldGreen,
            "Pagado"
        )
        PaymentStatus.SENADO -> listOf(
            AmberWarningContainer,
            OnAmberContainer,
            AmberWarning,
            "Señado • Resta ${Formatters.formatCurrency(remainingBalance)}"
        )
        PaymentStatus.PENDIENTE -> listOf(
            CrimsonRedContainer,
            OnCrimsonContainer,
            CrimsonRed,
            "Pendiente pago"
        )
    }
    Surface(
        color = bg as Color,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, (border as Color).copy(alpha = 0.45f)),
        modifier = modifier
    ) {
        Text(
            text = labelText as String,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = fg as Color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OrderLabelsSelectorCard(
    selectedLabels: List<OrderLabel>,
    availableTags: List<WorkshopTag>,
    enabled: Boolean = true,
    onToggleLabel: (OrderLabel) -> Unit,
    onOpenManageTags: () -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedNames = remember(selectedLabels) {
        selectedLabels.map { it.name.trim().lowercase() }.toSet()
    }
    // Include any labels already on the order even if deleted from the catalog
    val mergedLabels = remember(availableTags, selectedLabels) {
        val map = linkedMapOf<String, OrderLabel>()
        availableTags.forEach { tag ->
            map[tag.name.trim().lowercase()] = OrderLabel(tag.name, tag.colorOption)
        }
        selectedLabels.forEach { label ->
            val key = label.name.trim().lowercase()
            if (key !in map) {
                map[key] = label
            }
        }
        map.values.toList()
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = WorkshopSurface),
        border = BorderStroke(1.dp, InkOutline),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier.fillMaxWidth()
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
                    Icon(
                        imageVector = Icons.Filled.Label,
                        contentDescription = null,
                        tint = CobaltPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = "Etiquetas del equipo",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary
                        )
                        Text(
                            text = "Toca para asignar o quitar etiquetas rápidas",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                    }
                }
                Surface(
                    color = CobaltContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .heightIn(min = 40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onOpenManageTags)
                        .testTag("manage_tags_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Tune,
                            contentDescription = null,
                            tint = OnCobaltContainer,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Gestionar",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = OnCobaltContainer
                        )
                    }
                }
            }

            if (mergedLabels.isEmpty()) {
                Text(
                    text = "No hay etiquetas configuradas. Toca \"Gestionar\" para crear una.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary
                )
            } else {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    mergedLabels.forEach { label ->
                        val isSelected = label.name.trim().lowercase() in selectedNames
                        val bg = if (isSelected) Color(label.colorOption.accentHex) else Color(label.colorOption.containerHex)
                        val fg = if (isSelected) Color.White else Color(label.colorOption.textHex)
                        val borderColor = Color(label.colorOption.accentHex)

                        Surface(
                            color = bg,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, borderColor.copy(alpha = if (isSelected) 1f else 0.45f)),
                            modifier = Modifier
                                .heightIn(min = 40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(enabled = enabled) { onToggleLabel(label) }
                                .testTag("tag_chip_${label.name}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = "Seleccionada",
                                        tint = Color.White,
                                        modifier = Modifier.size(15.dp)
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(Color(label.colorOption.accentHex))
                                    )
                                }
                                Text(
                                    text = label.name,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = fg
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ManageWorkshopTagsDialog(
    availableTags: List<WorkshopTag>,
    onCreateTag: (String, TagColorOption) -> Unit,
    onDeleteTag: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    var tagName by remember { mutableStateOf("") }
    var selectedColor by remember { mutableStateOf(TagColorOption.RED) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = WorkshopSurface,
        title = {
            Text(
                text = "Gestionar etiquetas",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = InkPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                WorkshopTextField(
                    value = tagName,
                    onValueChange = { tagName = it },
                    label = "Nueva etiqueta",
                    placeholder = "Ej. Prioridad Express",
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    modifier = Modifier.testTag("new_tag_name_input")
                )

                Text(
                    text = "Color de la etiqueta",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TagColorOption.entries.forEach { option ->
                        val isSelected = selectedColor == option
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color(option.accentHex))
                                .border(
                                    width = if (isSelected) 3.dp else 1.dp,
                                    color = if (isSelected) InkPrimary else InkOutline,
                                    shape = CircleShape
                                )
                                .clickable { selectedColor = option },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = option.label,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        if (tagName.isNotBlank()) {
                            onCreateTag(tagName.trim(), selectedColor)
                            tagName = ""
                        }
                    },
                    enabled = tagName.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CobaltPrimary,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("create_tag_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Crear etiqueta", fontWeight = FontWeight.Bold, color = Color.White)
                }

                HorizontalDivider(color = InkOutline.copy(alpha = 0.6f))

                Text(
                    text = "Etiquetas disponibles (${availableTags.size})",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary
                )

                availableTags.forEach { tag ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OrderLabelPill(label = OrderLabel(tag.name, tag.colorOption))
                        IconButton(
                            onClick = { onDeleteTag(tag.id) },
                            modifier = Modifier.testTag("delete_tag_${tag.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Delete,
                                contentDescription = "Eliminar etiqueta ${tag.name}",
                                tint = CrimsonRed
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Listo", color = CobaltPrimary, fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
fun PaymentStatusSelectorCard(
    estimatedBudget: Double,
    paymentStatus: PaymentStatus,
    advanceAmountText: String,
    enabled: Boolean = true,
    onPaymentStatusChange: (PaymentStatus) -> Unit,
    onAdvanceAmountChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val advanceParsed = advanceAmountText.replace(",", ".").toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val remaining = when (paymentStatus) {
        PaymentStatus.PENDIENTE -> estimatedBudget.coerceAtLeast(0.0)
        PaymentStatus.SENADO -> (estimatedBudget - advanceParsed).coerceAtLeast(0.0)
        PaymentStatus.PAGADO_TOTAL -> 0.0
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = WorkshopSurface),
        border = BorderStroke(1.dp, InkOutline),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier.fillMaxWidth()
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
                    imageVector = Icons.Filled.Payments,
                    contentDescription = null,
                    tint = EmeraldGreen,
                    modifier = Modifier.size(20.dp)
                )
                Column {
                    Text(
                        text = "Estado de pago y seña",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary
                    )
                    Text(
                        text = "Controla si el cliente dejó adelanto o ya abonó el total",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PaymentStatus.entries.forEach { option ->
                    val isSelected = paymentStatus == option
                    val activeColor = when (option) {
                        PaymentStatus.PENDIENTE -> CrimsonRed
                        PaymentStatus.SENADO -> AmberWarning
                        PaymentStatus.PAGADO_TOTAL -> EmeraldGreen
                    }
                    Surface(
                        color = if (isSelected) activeColor else WorkshopBackground,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, if (isSelected) activeColor else InkOutline),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(enabled = enabled) { onPaymentStatusChange(option) }
                            .testTag("payment_status_${option.name}")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = when (option) {
                                    PaymentStatus.PENDIENTE -> "Pendiente"
                                    PaymentStatus.SENADO -> "Señado"
                                    PaymentStatus.PAGADO_TOTAL -> "Pagado total"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else if (enabled) InkPrimary else InkSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            if (paymentStatus == PaymentStatus.SENADO) {
                WorkshopTextField(
                    value = advanceAmountText,
                    onValueChange = onAdvanceAmountChange,
                    enabled = enabled,
                    label = "Monto adelantado / Seña ($)",
                    placeholder = "0.00",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.testTag("advance_payment_input")
                )
            }

            val balanceBg = when (paymentStatus) {
                PaymentStatus.PAGADO_TOTAL -> EmeraldGreenContainer
                PaymentStatus.SENADO -> AmberWarningContainer
                PaymentStatus.PENDIENTE -> CobaltContainer
            }
            val balanceFg = when (paymentStatus) {
                PaymentStatus.PAGADO_TOTAL -> OnEmeraldContainer
                PaymentStatus.SENADO -> OnAmberContainer
                PaymentStatus.PENDIENTE -> OnCobaltContainer
            }

            Surface(
                color = balanceBg,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, balanceFg.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("remaining_balance_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Saldo restante a cobrar",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = balanceFg
                        )
                        if (paymentStatus == PaymentStatus.SENADO) {
                            Text(
                                text = "Adelanto registrado: ${Formatters.formatCurrency(advanceParsed)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = balanceFg
                            )
                        }
                    }
                    Text(
                        text = Formatters.formatCurrency(remaining),
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = balanceFg
                    )
                }
            }
        }
    }
}
