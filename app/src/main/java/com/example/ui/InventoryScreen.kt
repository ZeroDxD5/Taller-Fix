package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.PriceChange
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.SparePart
import com.example.model.TarifarioItem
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
import com.example.ui.theme.SlateNeutralContainer
import com.example.ui.theme.WorkshopBackground
import com.example.ui.theme.WorkshopSurface
import com.example.util.Formatters
import kotlinx.coroutines.launch

enum class InventorySubTab {
    STOCK,
    TARIFARIO
}

@Composable
fun InventoryScreen(
    uiState: InventoryUiState,
    onSearchQueryChange: (String) -> Unit,
    onSaveSparePart: (id: Long, name: String, model: String, stock: Int, unitCost: Double) -> Unit,
    onAdjustStock: (partId: Long, delta: Int) -> Unit,
    onDeleteSparePart: (partId: Long) -> Unit,
    tarifarioItems: List<TarifarioItem> = emptyList(),
    onSaveTarifarioItem: (id: Long, name: String, category: String, price: Double) -> Unit = { _, _, _, _ -> },
    onDeleteTarifarioItem: (itemId: Long) -> Unit = {},
    onApplyTarifarioBulkPercent: (percent: Double, roundToHundreds: Boolean, onDone: (Int) -> Unit) -> Unit = { _, _, _ -> },
    onOpenUpdatesClick: () -> Unit,
    onOpenSettingsClick: () -> Unit,
    isLoggedIn: Boolean = false,
    isVipActive: Boolean = false,
    onOpenAccountVipClick: (() -> Unit)? = null,
    tourSubTab: InventorySubTab? = null,
    tourSubTabTrigger: Int = 0,
    bottomBar: @Composable () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var selectedSubTab by remember { mutableStateOf(InventorySubTab.STOCK) }
    LaunchedEffect(tourSubTab, tourSubTabTrigger) {
        if (tourSubTab != null && tourSubTabTrigger > 0) {
            selectedSubTab = tourSubTab
            listState.animateScrollToItem(0)
        }
    }
    var editingPart by remember { mutableStateOf<SparePart?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    var tarifarioSearchQuery by remember { mutableStateOf("") }
    var editingTarifarioItem by remember { mutableStateOf<TarifarioItem?>(null) }
    var showAddTarifarioDialog by remember { mutableStateOf(false) }
    var showBulkPercentDialog by remember { mutableStateOf(false) }

    if (showAddDialog || editingPart != null) {
        SparePartFormDialog(
            initialPart = editingPart,
            onDismiss = {
                showAddDialog = false
                editingPart = null
            },
            onSave = { name, model, stock, unitCost ->
                onSaveSparePart(editingPart?.id ?: 0L, name, model, stock, unitCost)
                showAddDialog = false
                editingPart = null
            }
        )
    }

    if (showAddTarifarioDialog || editingTarifarioItem != null) {
        TarifarioItemFormDialog(
            initialItem = editingTarifarioItem,
            onDismiss = {
                showAddTarifarioDialog = false
                editingTarifarioItem = null
            },
            onSave = { name, category, price ->
                onSaveTarifarioItem(editingTarifarioItem?.id ?: 0L, name, category, price)
                showAddTarifarioDialog = false
                editingTarifarioItem = null
            }
        )
    }

    if (showBulkPercentDialog) {
        TarifarioBulkPercentDialog(
            itemsCount = tarifarioItems.size,
            sampleItem = tarifarioItems.firstOrNull(),
            onDismiss = { showBulkPercentDialog = false },
            onApply = { percent, roundToHundreds ->
                showBulkPercentDialog = false
                onApplyTarifarioBulkPercent(percent, roundToHundreds) { count ->
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar("Precios actualizados en $count servicios ✓")
                    }
                }
            }
        )
    }

    val filteredTarifario = remember(tarifarioItems, tarifarioSearchQuery) {
        val q = tarifarioSearchQuery.trim().lowercase()
        if (q.isEmpty()) tarifarioItems else tarifarioItems.filter {
            it.name.lowercase().contains(q) || it.category.lowercase().contains(q)
        }
    }

    Scaffold(
        containerColor = WorkshopBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TallerFixSectionTopBar(
                title = if (selectedSubTab == InventorySubTab.STOCK) "Inventario" else "Tarifario de Precios",
                subtitle = if (selectedSubTab == InventorySubTab.STOCK) {
                    "${uiState.totalPartsCount} repuestos • ${uiState.lowStockCount} stock bajo"
                } else {
                    "${tarifarioItems.size} servicios configurados"
                },
                icon = if (selectedSubTab == InventorySubTab.STOCK) Icons.Filled.Inventory2 else Icons.Filled.PriceChange,
                onOpenUpdatesClick = onOpenUpdatesClick,
                onOpenSettingsClick = onOpenSettingsClick,
                onOpenAccountVipClick = onOpenAccountVipClick,
                isLoggedIn = isLoggedIn,
                isVipActive = isVipActive
            )
        },
        bottomBar = bottomBar,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    if (selectedSubTab == InventorySubTab.STOCK) {
                        showAddDialog = true
                    } else {
                        showAddTarifarioDialog = true
                    }
                },
                containerColor = EmeraldGreen,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp),
                icon = {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = null,
                        tint = Color.White
                    )
                },
                text = {
                    Text(
                        text = if (selectedSubTab == InventorySubTab.STOCK) {
                            "Agregar repuesto"
                        } else {
                            "Agregar servicio"
                        },
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                },
                modifier = Modifier
                    .spotlightTarget(
                        if (selectedSubTab == InventorySubTab.STOCK) {
                            com.example.model.SpotlightTargetId.INVENTORY_ADD_PART_FAB
                        } else {
                            null
                        }
                    )
                    .testTag(
                        if (selectedSubTab == InventorySubTab.STOCK) {
                            "add_spare_part_button"
                        } else {
                            "add_tarifario_service_button"
                        }
                    )
            )
        }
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
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        InventorySubTabChip(
                            label = "Stock Local (${uiState.totalPartsCount})",
                            selected = selectedSubTab == InventorySubTab.STOCK,
                            onClick = { selectedSubTab = InventorySubTab.STOCK },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("inventory_subtab_stock")
                        )
                        InventorySubTabChip(
                            label = "Tarifario (${tarifarioItems.size})",
                            selected = selectedSubTab == InventorySubTab.TARIFARIO,
                            onClick = { selectedSubTab = InventorySubTab.TARIFARIO },
                            modifier = Modifier
                                .weight(1f)
                                .spotlightTarget(com.example.model.SpotlightTargetId.INVENTORY_TARIFARIO_SUBTAB)
                                .testTag("inventory_subtab_tarifario")
                        )
                    }
                }

                if (selectedSubTab == InventorySubTab.STOCK) {
                    item {
                        WorkshopSearchBar(
                            query = uiState.searchQuery,
                            onQueryChange = onSearchQueryChange,
                            placeholder = "Buscar repuesto o modelo compatible...",
                            searchContentDescription = "Buscar repuesto",
                            modifier = Modifier.testTag("inventory_search_input")
                        )
                    }

                    if (uiState.lowStockCount > 0) {
                        item {
                            Surface(
                                color = AmberWarningContainer,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Warning,
                                        contentDescription = "Stock bajo",
                                        tint = OnAmberContainer
                                    )
                                    Text(
                                        text = "${uiState.lowStockCount} repuesto(s) con stock crítico (0 o 1 unidad).",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = OnAmberContainer
                                    )
                                }
                            }
                        }
                    }

                    if (uiState.parts.isEmpty()) {
                        item {
                            WorkshopEmptyStateCard(
                                icon = Icons.Filled.Inventory2,
                                title = if (uiState.totalPartsCount > 0) {
                                    "Sin coincidencias en inventario"
                                } else {
                                    "Tu inventario está vacío"
                                },
                                description = if (uiState.totalPartsCount > 0) {
                                    "Prueba con otro nombre de repuesto o modelo compatible."
                                } else {
                                    "Agrega pantallas, baterías o pines de carga para descontarlos automáticamente en tus órdenes."
                                },
                                actionLabel = if (uiState.totalPartsCount == 0) "+ Agregar repuesto" else null,
                                onActionClick = if (uiState.totalPartsCount == 0) ({ showAddDialog = true }) else null
                            )
                        }
                    } else {
                        items(uiState.parts, key = { it.id }) { part ->
                            SparePartCard(
                                part = part,
                                onAdjustStock = { delta -> onAdjustStock(part.id, delta) },
                                onEditClick = { editingPart = part },
                                onDeleteClick = { onDeleteSparePart(part.id) }
                            )
                        }
                    }
                } else {
                    item {
                        TarifarioHeaderControls(
                            itemsCount = tarifarioItems.size,
                            onOpenBulkAdjust = { showBulkPercentDialog = true }
                        )
                    }

                    item {
                        WorkshopSearchBar(
                            query = tarifarioSearchQuery,
                            onQueryChange = { tarifarioSearchQuery = it },
                            placeholder = "Buscar servicio o categoría en el tarifario...",
                            searchContentDescription = "Buscar servicio en tarifario",
                            modifier = Modifier.testTag("tarifario_search_input")
                        )
                    }

                    if (filteredTarifario.isEmpty()) {
                        item {
                            WorkshopEmptyStateCard(
                                icon = Icons.Filled.PriceChange,
                                title = if (tarifarioItems.isNotEmpty()) {
                                    "Sin coincidencias en el tarifario"
                                } else {
                                    "Tu tarifario está vacío"
                                },
                                description = if (tarifarioItems.isNotEmpty()) {
                                    "Prueba con otro nombre o categoría de reparación."
                                } else {
                                    "Agrega tus precios estándar para presupuestar en segundos desde cualquier orden."
                                },
                                actionLabel = if (tarifarioItems.isEmpty()) "+ Agregar servicio" else null,
                                onActionClick = if (tarifarioItems.isEmpty()) ({ showAddTarifarioDialog = true }) else null
                            )
                        }
                    } else {
                        items(filteredTarifario, key = { it.id }) { item ->
                            TarifarioServiceCard(
                                item = item,
                                onEditClick = { editingTarifarioItem = item },
                                onDeleteClick = { onDeleteTarifarioItem(item.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InventorySubTabChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (selected) CobaltPrimary else WorkshopSurface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, if (selected) CobaltPrimary else InkOutline),
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = if (selected) Color.White else InkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SparePartCard(
    part: SparePart,
    onAdjustStock: (Int) -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val (borderColor, badgeBg, badgeFg, stockLabel) = when {
        part.stockQuantity <= 0 -> Quadruple(
            CrimsonRed,
            CrimsonRed,
            Color.White,
            "Sin stock (0)"
        )
        part.stockQuantity == 1 -> Quadruple(
            AmberWarning,
            AmberWarning,
            Color.White,
            "Stock bajo (1)"
        )
        else -> Quadruple(
            InkOutline,
            EmeraldGreenContainer,
            OnEmeraldContainer,
            "Stock: ${part.stockQuantity}"
        )
    }

    val cardContainer = when {
        part.stockQuantity <= 0 -> CrimsonRedContainer.copy(alpha = 0.35f)
        part.stockQuantity == 1 -> AmberWarningContainer.copy(alpha = 0.4f)
        else -> WorkshopSurface
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = cardContainer),
        border = BorderStroke(if (part.isLowStock) 1.5.dp else 1.dp, borderColor),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("spare_part_card_${part.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = part.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Smartphone,
                            contentDescription = null,
                            tint = CobaltPrimary,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = part.compatibleModel,
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSecondary
                        )
                    }
                }

                Surface(
                    color = badgeBg,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = stockLabel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = badgeFg,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            HorizontalDivider(color = InkOutline.copy(alpha = 0.5f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Costo unitario",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkSecondary
                    )
                    Text(
                        text = Formatters.formatCurrency(part.unitCost),
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = CobaltPrimary
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = WorkshopSurface,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, InkOutline),
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(enabled = part.stockQuantity > 0) { onAdjustStock(-1) }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Remove,
                                contentDescription = "Restar 1 unidad",
                                tint = if (part.stockQuantity > 0) InkPrimary else InkSecondary.copy(alpha = 0.4f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Surface(
                        color = CobaltPrimary,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onAdjustStock(1) }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = "Sumar 1 unidad",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    IconButton(onClick = onEditClick) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = "Editar repuesto",
                            tint = CobaltPrimary
                        )
                    }
                    IconButton(onClick = onDeleteClick) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = "Eliminar repuesto",
                            tint = CrimsonRed
                        )
                    }
                }
            }
        }
    }
}

private data class Quadruple<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D
)

@Composable
fun SparePartFormDialog(
    initialPart: SparePart?,
    onDismiss: () -> Unit,
    onSave: (name: String, compatibleModel: String, stock: Int, unitCost: Double) -> Unit
) {
    var name by remember { mutableStateOf(initialPart?.name ?: "") }
    var compatibleModel by remember { mutableStateOf(initialPart?.compatibleModel ?: "") }
    var stockText by remember { mutableStateOf(initialPart?.stockQuantity?.toString() ?: "1") }
    var costText by remember { mutableStateOf(initialPart?.unitCost?.toString() ?: "") }
    var validationAttempted by remember { mutableStateOf(false) }

    val parsedStock = stockText.toIntOrNull()
    val parsedCost = costText.replace(",", ".").toDoubleOrNull()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = WorkshopSurface,
        title = {
            Text(
                text = if (initialPart == null) "Agregar repuesto" else "Editar repuesto",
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
                    label = { Text("Nombre del repuesto *") },
                    placeholder = { Text("Ej. Módulo pantalla OLED", color = InkSecondary) },
                    isError = validationAttempted && name.isBlank(),
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    colors = workshopTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("part_name_input")
                )

                OutlinedTextField(
                    value = compatibleModel,
                    onValueChange = { compatibleModel = it },
                    singleLine = true,
                    label = { Text("Modelo compatible *") },
                    placeholder = { Text("Ej. iPhone 13 / Samsung A54", color = InkSecondary) },
                    isError = validationAttempted && compatibleModel.isBlank(),
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    colors = workshopTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("part_model_input")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = stockText,
                        onValueChange = { stockText = it },
                        singleLine = true,
                        label = { Text("Stock *") },
                        isError = validationAttempted && (parsedStock == null || parsedStock < 0),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = workshopTextFieldColors(),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("part_stock_input")
                    )

                    OutlinedTextField(
                        value = costText,
                        onValueChange = { costText = it },
                        singleLine = true,
                        label = { Text("Costo ($) *") },
                        placeholder = { Text("0.00", color = InkSecondary) },
                        isError = validationAttempted && (parsedCost == null || parsedCost < 0.0),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = workshopTextFieldColors(),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("part_unit_cost_input")
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    validationAttempted = true
                    if (name.isNotBlank() &&
                        compatibleModel.isNotBlank() &&
                        parsedStock != null && parsedStock >= 0 &&
                        parsedCost != null && parsedCost >= 0.0
                    ) {
                        onSave(name, compatibleModel, parsedStock, parsedCost)
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmeraldGreen,
                    contentColor = Color.White
                ),
                modifier = Modifier.testTag("save_spare_part_button")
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
fun SparePartPickerDialog(
    spareParts: List<SparePart>,
    selectedPartId: Long?,
    onSelectPart: (SparePart?) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(spareParts, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) spareParts else spareParts.filter {
            it.name.lowercase().contains(q) || it.compatibleModel.lowercase().contains(q)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = WorkshopSurface,
        title = {
            Text(
                text = "Seleccionar repuesto del inventario",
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
                    placeholder = "Filtrar por nombre o modelo..."
                )

                Surface(
                    color = SlateNeutralContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            onSelectPart(null)
                            onDismiss()
                        }
                ) {
                    Text(
                        text = "Sin repuesto vinculado (ingreso manual)",
                        style = MaterialTheme.typography.labelLarge,
                        color = InkPrimary,
                        modifier = Modifier.padding(12.dp)
                    )
                }

                if (filtered.isEmpty()) {
                    Text(
                        text = "No hay repuestos disponibles en el inventario.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 260.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filtered, key = { it.id }) { part ->
                            val isSelected = part.id == selectedPartId
                            val hasStock = part.stockQuantity > 0
                            Surface(
                                color = when {
                                    isSelected -> CobaltContainer
                                    !hasStock -> CrimsonRedContainer.copy(alpha = 0.45f)
                                    else -> WorkshopBackground
                                },
                                border = BorderStroke(
                                    1.dp,
                                    when {
                                        isSelected -> CobaltPrimary
                                        part.isLowStock -> AmberWarning
                                        else -> InkOutline
                                    }
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(enabled = hasStock) {
                                        onSelectPart(part)
                                        onDismiss()
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = part.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (hasStock) InkPrimary else InkSecondary
                                        )
                                        Text(
                                            text = "${part.compatibleModel} • Stock: ${part.stockQuantity}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (part.stockQuantity <= 0) CrimsonRed else InkSecondary
                                        )
                                    }
                                    Text(
                                        text = Formatters.formatCurrency(part.unitCost),
                                        fontFamily = JetBrainsMonoFontFamily,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = if (hasStock) OnCobaltContainer else InkSecondary
                                    )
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
