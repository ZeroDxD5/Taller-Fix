package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Percent
import androidx.compose.material.icons.filled.PriceChange
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import com.example.model.DefaultTarifarioItems
import com.example.model.TarifarioCalculator
import com.example.model.TarifarioItem
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.AmberWarningContainer
import com.example.ui.theme.CobaltContainer
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldGreenContainer
import com.example.ui.theme.InkOutline
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OnAmberContainer
import com.example.ui.theme.OnCobaltContainer
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.TechCyanSecondary
import com.example.ui.theme.WorkshopBackground
import com.example.ui.theme.WorkshopSurface
import com.example.util.Formatters

@Composable
fun TarifarioHeaderControls(
    itemsCount: Int,
    onOpenBulkAdjust: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = CobaltContainer.copy(alpha = 0.45f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, CobaltPrimary.copy(alpha = 0.35f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Lista de Precios ($itemsCount)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = OnCobaltContainer
                )
                Text(
                    text = "Toca un servicio para editar su precio en 1 toque.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = onOpenBulkAdjust,
                enabled = itemsCount > 0,
                colors = ButtonDefaults.buttonColors(
                    containerColor = CobaltPrimary,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("tarifario_bulk_adjust_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Percent,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Ajustar %",
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun TarifarioServiceCard(
    item: TarifarioItem,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = WorkshopSurface),
        border = BorderStroke(1.dp, InkOutline),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onEditClick)
            .testTag("tarifario_item_card_${item.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Surface(
                    color = CobaltContainer,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = item.category,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = OnCobaltContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Surface(
                    color = EmeraldGreenContainer,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, EmeraldGreen.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onEditClick)
                ) {
                    Text(
                        text = Formatters.formatCurrency(item.price),
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = OnEmeraldContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }

                IconButton(onClick = onEditClick) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = "Editar servicio",
                        tint = CobaltPrimary
                    )
                }

                IconButton(onClick = onDeleteClick) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = "Eliminar servicio",
                        tint = CrimsonRed
                    )
                }
            }
        }
    }
}

@Composable
fun TarifarioItemFormDialog(
    initialItem: TarifarioItem?,
    onDismiss: () -> Unit,
    onSave: (name: String, category: String, price: Double) -> Unit
) {
    var name by remember(initialItem?.id) { mutableStateOf(initialItem?.name ?: "") }
    var category by remember(initialItem?.id) { mutableStateOf(initialItem?.category ?: "Pantallas") }
    var priceText by remember(initialItem?.id) {
        mutableStateOf(initialItem?.let { TarifarioCalculator.formatEditablePrice(it.price) } ?: "")
    }
    var validationAttempted by remember { mutableStateOf(false) }

    val parsedPrice = priceText.replace(",", ".").toDoubleOrNull()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = WorkshopSurface,
        icon = {
            Icon(
                imageVector = Icons.Filled.PriceChange,
                contentDescription = null,
                tint = CobaltPrimary,
                modifier = Modifier.size(28.dp)
            )
        },
        title = {
            Text(
                text = if (initialItem == null) "Agregar servicio al tarifario" else "Editar servicio",
                style = MaterialTheme.typography.titleLarge,
                color = InkPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    singleLine = true,
                    label = { Text("Nombre del servicio *") },
                    placeholder = { Text("Ej. Cambio de módulo / pantalla", color = InkSecondary) },
                    isError = validationAttempted && name.isBlank(),
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    colors = workshopTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tarifario_name_input")
                )

                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    singleLine = true,
                    label = { Text("Categoría *") },
                    placeholder = { Text("Ej. Pantallas, Energía y Carga...", color = InkSecondary) },
                    isError = validationAttempted && category.isBlank(),
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    colors = workshopTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tarifario_category_input")
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DefaultTarifarioItems.suggestedCategories.forEach { cat ->
                        val selected = category.equals(cat, ignoreCase = true)
                        FilterChip(
                            selected = selected,
                            onClick = { category = cat },
                            label = { Text(cat, maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CobaltContainer,
                                selectedLabelColor = OnCobaltContainer
                            )
                        )
                    }
                }

                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it },
                    singleLine = true,
                    label = { Text("Precio estándar ($) *") },
                    placeholder = { Text("0.00", color = InkSecondary) },
                    isError = validationAttempted && (parsedPrice == null || parsedPrice < 0.0),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = workshopTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tarifario_price_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    validationAttempted = true
                    if (name.isNotBlank() &&
                        category.isNotBlank() &&
                        parsedPrice != null &&
                        parsedPrice >= 0.0
                    ) {
                        onSave(name.trim(), category.trim(), parsedPrice)
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmeraldGreen,
                    contentColor = Color.White
                ),
                modifier = Modifier.testTag("tarifario_save_button")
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
fun TarifarioBulkPercentDialog(
    itemsCount: Int,
    sampleItem: TarifarioItem?,
    onDismiss: () -> Unit,
    onApply: (percent: Double, roundToHundreds: Boolean) -> Unit
) {
    var percentText by remember { mutableStateOf("10") }
    var roundToHundreds by remember { mutableStateOf(true) }
    var errorText by remember { mutableStateOf<String?>(null) }

    val parsedPercent = percentText.replace(",", ".").replace("+", "").trim().toDoubleOrNull()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = WorkshopSurface,
        icon = {
            Icon(
                imageVector = Icons.Filled.Percent,
                contentDescription = null,
                tint = CobaltPrimary,
                modifier = Modifier.size(28.dp)
            )
        },
        title = {
            Text(
                text = "Ajustar precios por %",
                style = MaterialTheme.typography.titleLarge,
                color = InkPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Aplica un aumento o descuento masivo a tus $itemsCount servicios. Usa signo negativo para descuentos (ej. -5).",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("+5", "+10", "+15", "+20", "-5", "-10").forEach { preset ->
                        FilterChip(
                            selected = percentText.trim() == preset || percentText.trim() == preset.removePrefix("+"),
                            onClick = {
                                percentText = preset.removePrefix("+")
                                errorText = null
                            },
                            label = { Text("$preset%", fontWeight = FontWeight.Bold) }
                        )
                    }
                }

                OutlinedTextField(
                    value = percentText,
                    onValueChange = {
                        percentText = it
                        errorText = null
                    },
                    singleLine = true,
                    label = { Text("Porcentaje de ajuste (%)") },
                    placeholder = { Text("Ej. 10 o -5", color = InkSecondary) },
                    isError = errorText != null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = workshopTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tarifario_bulk_percent_input")
                )

                if (errorText != null) {
                    Text(
                        text = errorText.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = CrimsonRed,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Redondear a centenas",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary
                        )
                        Text(
                            text = "Ej. \$12.340 → \$12.300",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                    }
                    Switch(
                        checked = roundToHundreds,
                        onCheckedChange = { roundToHundreds = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = CobaltPrimary
                        ),
                        modifier = Modifier.testTag("tarifario_round_hundreds_switch")
                    )
                }

                if (sampleItem != null && parsedPercent != null) {
                    val previewPrice = TarifarioCalculator.applyPercentageAdjustment(
                        price = sampleItem.price,
                        percent = parsedPercent,
                        roundToHundreds = roundToHundreds
                    )
                    Surface(
                        color = AmberWarningContainer.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Vista previa (${sampleItem.name}):",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = OnAmberContainer
                            )
                            Text(
                                text = "${Formatters.formatCurrency(sampleItem.price)} → ${Formatters.formatCurrency(previewPrice)}",
                                fontFamily = JetBrainsMonoFontFamily,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = OnAmberContainer
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val pct = parsedPercent
                    if (pct == null || pct < -99.0 || pct > 1000.0) {
                        errorText = "Ingresa un porcentaje válido (entre -99 y 1000)."
                    } else {
                        onApply(pct, roundToHundreds)
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = CobaltPrimary,
                    contentColor = Color.White
                ),
                modifier = Modifier.testTag("tarifario_bulk_apply_button")
            ) {
                Text("Aplicar ajuste", color = Color.White, fontWeight = FontWeight.Bold)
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
fun TarifarioPickerDialog(
    items: List<TarifarioItem>,
    onSelectItem: (TarifarioItem) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(items, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) items else items.filter {
            it.name.lowercase().contains(q) || it.category.lowercase().contains(q)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = WorkshopSurface,
        icon = {
            Icon(
                imageVector = Icons.Filled.Build,
                contentDescription = null,
                tint = CobaltPrimary,
                modifier = Modifier.size(26.dp)
            )
        },
        title = {
            Text(
                text = "Elegir del Tarifario",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = InkPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                WorkshopSearchBar(
                    query = query,
                    onQueryChange = { query = it },
                    placeholder = "Buscar servicio o categoría..."
                )

                if (filtered.isEmpty()) {
                    Text(
                        text = if (items.isEmpty()) {
                            "Aún no tienes servicios en tu Tarifario."
                        } else {
                            "Sin coincidencias en el Tarifario."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 280.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filtered, key = { it.id }) { item ->
                            Surface(
                                color = WorkshopBackground,
                                border = BorderStroke(1.dp, InkOutline),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        onSelectItem(item)
                                        onDismiss()
                                    }
                                    .testTag("tarifario_picker_item_${item.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = InkPrimary
                                        )
                                        Text(
                                            text = item.category,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = InkSecondary
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Surface(
                                        color = EmeraldGreenContainer,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = Formatters.formatCurrency(item.price),
                                            fontFamily = JetBrainsMonoFontFamily,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = OnEmeraldContainer,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar", color = InkSecondary)
            }
        }
    )
}
