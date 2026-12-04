package com.example.ui

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.ManageSearch
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.ComparatorFilterOption
import com.example.model.ComparatorSortOption
import com.example.model.ComparedPartResult
import com.example.model.FrameVariantTag
import com.example.model.PartQualityTag
import com.example.model.SparePart
import com.example.model.SupplierProvider
import com.example.model.SupplierSearchStatus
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
import com.example.ui.theme.OnSlateNeutralContainer
import com.example.ui.theme.OnTechCyanContainer
import com.example.ui.theme.SlateNeutralContainer
import com.example.ui.theme.TechCyanContainer
import com.example.ui.theme.TechCyanSecondary
import com.example.ui.theme.WorkshopBackground
import com.example.ui.theme.WorkshopSurface
import com.example.util.Formatters
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComparatorScreen(
    uiState: ComparatorUiState,
    onQueryChange: (String) -> Unit,
    onSearchSubmit: () -> Unit,
    onSortSelect: (ComparatorSortOption) -> Unit,
    onToggleFilter: (ComparatorFilterOption) -> Unit,
    onToggleSupplierEnabled: (Long, Boolean) -> Unit,
    onAddSupplier: (name: String, url: String) -> Unit,
    onDeleteSupplier: (Long) -> Unit,
    onRestoreDefaultSuppliers: () -> Unit,
    onUseInNewOrder: (ComparedPartResult) -> Unit,
    onAddResultToInventory: (name: String, model: String, stock: Int, unitCost: Double) -> Unit,
    onOpenUpdatesClick: () -> Unit,
    onOpenSettingsClick: () -> Unit,
    bottomBar: @Composable () -> Unit
) {
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    var showManageSuppliers by remember { mutableStateOf(false) }
    var selectedResultForAction by remember { mutableStateOf<ComparedPartResult?>(null) }
    var inventoryPrefillResult by remember { mutableStateOf<ComparedPartResult?>(null) }

    val activeSuppliersCount = uiState.suppliers.count { it.isEnabled }

    if (showManageSuppliers) {
        ManageSuppliersDialog(
            suppliers = uiState.suppliers,
            onToggleEnabled = onToggleSupplierEnabled,
            onAddSupplier = onAddSupplier,
            onDeleteSupplier = onDeleteSupplier,
            onRestoreDefaults = onRestoreDefaultSuppliers,
            onDismiss = { showManageSuppliers = false }
        )
    }

    if (selectedResultForAction != null) {
        val target = selectedResultForAction!!
        UsePartDestinationDialog(
            part = target,
            onCreateNewOrder = {
                selectedResultForAction = null
                onUseInNewOrder(target)
            },
            onSaveToInventory = {
                selectedResultForAction = null
                inventoryPrefillResult = target
            },
            onDismiss = { selectedResultForAction = null }
        )
    }

    if (inventoryPrefillResult != null) {
        val item = inventoryPrefillResult!!
        SparePartFormDialog(
            initialPart = SparePart(
                id = 0L,
                name = item.title,
                compatibleModel = uiState.lastSearchedQuery.ifBlank { uiState.query }.trim(),
                stockQuantity = 1,
                unitCost = item.price ?: 0.0
            ),
            onDismiss = { inventoryPrefillResult = null },
            onSave = { name, model, stock, unitCost ->
                onAddResultToInventory(name, model, stock, unitCost)
                inventoryPrefillResult = null
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Repuesto agregado al inventario local.")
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
                    actionIconContentColor = Color.White
                ),
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            color = Color.White.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CompareArrows,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier
                                    .padding(7.dp)
                                    .size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Comparador de Repuestos",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "$activeSuppliersCount tienda(s) activa(s)",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showManageSuppliers = true },
                        modifier = Modifier.testTag("manage_suppliers_top_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Storefront,
                            contentDescription = "Gestionar proveedores",
                            tint = Color.White
                        )
                    }
                    IconButton(onClick = onOpenUpdatesClick) {
                        Icon(
                            imageVector = Icons.Filled.SystemUpdate,
                            contentDescription = "Buscar actualizaciones",
                            tint = Color.White
                        )
                    }
                    IconButton(onClick = onOpenSettingsClick) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = "Ajustes y respaldo",
                            tint = Color.White
                        )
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
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Search Box Card
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = WorkshopSurface),
                        border = BorderStroke(1.dp, InkOutline),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = uiState.query,
                                onValueChange = onQueryChange,
                                singleLine = true,
                                placeholder = {
                                    Text(
                                        text = "Ej. Modulo Samsung A20s",
                                        color = InkSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.Search,
                                        contentDescription = "Buscar repuesto",
                                        tint = CobaltPrimary
                                    )
                                },
                                trailingIcon = {
                                    if (uiState.query.isNotEmpty()) {
                                        IconButton(onClick = { onQueryChange("") }) {
                                            Icon(
                                                imageVector = Icons.Filled.Clear,
                                                contentDescription = "Limpiar",
                                                tint = InkSecondary
                                            )
                                        }
                                    }
                                },
                                keyboardOptions = KeyboardOptions(
                                    capitalization = KeyboardCapitalization.Words,
                                    imeAction = ImeAction.Search
                                ),
                                keyboardActions = KeyboardActions(
                                    onSearch = {
                                        keyboardController?.hide()
                                        onSearchSubmit()
                                    }
                                ),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = WorkshopBackground,
                                    unfocusedContainerColor = WorkshopBackground,
                                    focusedTextColor = InkPrimary,
                                    unfocusedTextColor = InkPrimary,
                                    focusedBorderColor = CobaltPrimary,
                                    unfocusedBorderColor = InkOutline
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("comparator_search_input")
                            )

                            Button(
                                onClick = {
                                    keyboardController?.hide()
                                    onSearchSubmit()
                                },
                                enabled = !uiState.isLoading && uiState.query.isNotBlank() && activeSuppliersCount > 0,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EmeraldGreen,
                                    contentColor = Color.White,
                                    disabledContainerColor = SlateNeutralContainer,
                                    disabledContentColor = InkSecondary
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("comparator_search_button")
                            ) {
                                if (uiState.isLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        color = Color.White,
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Consultando tiendas...",
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Filled.ManageSearch,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Buscar y Comparar",
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val activeNames = uiState.suppliers
                                    .filter { it.isEnabled }
                                    .joinToString(" • ") { it.name }
                                Text(
                                    text = if (activeNames.isNotBlank()) {
                                        "Tiendas: $activeNames"
                                    } else {
                                        "No hay tiendas activas"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (activeNames.isNotBlank()) InkSecondary else CrimsonRed,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                TextButton(
                                    onClick = { showManageSuppliers = true },
                                    modifier = Modifier.testTag("manage_suppliers_button")
                                ) {
                                    Text(
                                        text = "Proveedores (${uiState.suppliers.size})",
                                        fontWeight = FontWeight.Bold,
                                        color = CobaltPrimary
                                    )
                                }
                            }
                        }
                    }
                }

                // Sort & Quick Filter Chips
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Orden:",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = InkPrimary
                            )
                            ComparatorSortOption.entries.forEach { option ->
                                val selected = uiState.sortOption == option
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSortSelect(option) },
                                    label = {
                                        Text(
                                            text = option.label,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = CobaltPrimary,
                                        selectedLabelColor = Color.White,
                                        containerColor = WorkshopSurface,
                                        labelColor = InkPrimary
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = selected,
                                        borderColor = InkOutline,
                                        selectedBorderColor = CobaltPrimary
                                    )
                                )
                            }
                        }

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(ComparatorFilterOption.entries) { filter ->
                                val selected = filter in uiState.activeFilters
                                FilterChip(
                                    selected = selected,
                                    onClick = { onToggleFilter(filter) },
                                    leadingIcon = if (selected) {
                                        {
                                            Icon(
                                                imageVector = Icons.Filled.Check,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    } else {
                                        null
                                    },
                                    label = {
                                        Text(
                                            text = filter.label,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = TechCyanSecondary,
                                        selectedLabelColor = Color.White,
                                        containerColor = WorkshopSurface,
                                        labelColor = InkPrimary
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = selected,
                                        borderColor = InkOutline,
                                        selectedBorderColor = TechCyanSecondary
                                    )
                                )
                            }
                        }
                    }
                }

                // Per-supplier status badges after search
                if (uiState.supplierStatuses.isNotEmpty()) {
                    item {
                        SupplierStatusRow(statuses = uiState.supplierStatuses)
                    }
                }

                // Error banner if any global error
                if (!uiState.errorMessage.isNullOrBlank()) {
                    item {
                        Surface(
                            color = CrimsonRedContainer,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, CrimsonRed.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Warning,
                                    contentDescription = null,
                                    tint = CrimsonRed
                                )
                                Text(
                                    text = uiState.errorMessage,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = OnCrimsonContainer
                                )
                            }
                        }
                    }
                }

                if (uiState.isLoading) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = WorkshopSurface),
                            border = BorderStroke(1.dp, InkOutline),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CircularProgressIndicator(color = CobaltPrimary)
                                Text(
                                    text = "Buscando precios y stock en tiendas activas...",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = InkPrimary
                                )
                                Text(
                                    text = "Extrayendo catálogo, precios vigentes y calidades disponibles.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary
                                )
                            }
                        }
                    }
                } else if (!uiState.hasSearched) {
                    item {
                        ComparatorWelcomeCard()
                    }
                } else if (uiState.filteredResults.isEmpty()) {
                    item {
                        ComparatorEmptyResultsCard(
                            totalRawResults = uiState.rawResults.size,
                            query = uiState.lastSearchedQuery
                        )
                    }
                } else {
                    item {
                        Text(
                            text = "${uiState.filteredResults.size} resultado(s) comparado(s)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = InkSecondary
                        )
                    }

                    items(uiState.filteredResults, key = { it.id }) { item ->
                        ComparedPartCard(
                            result = item,
                            onOpenWebClick = {
                                runCatching {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(item.productUrl))
                                    context.startActivity(intent)
                                }.onFailure {
                                    Toast.makeText(
                                        context,
                                        "No se pudo abrir el enlace web.",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            },
                            onUseInRepairClick = {
                                selectedResultForAction = item
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SupplierStatusRow(statuses: List<SupplierSearchStatus>) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(statuses, key = { "${it.supplierId}_${it.supplierName}" }) { st ->
            val hasError = !st.errorMessage.isNullOrBlank()
            val bg = when {
                hasError -> AmberWarningContainer
                st.resultCount > 0 -> EmeraldGreenContainer
                else -> SlateNeutralContainer
            }
            val fg = when {
                hasError -> OnAmberContainer
                st.resultCount > 0 -> OnEmeraldContainer
                else -> OnSlateNeutralContainer
            }
            Surface(
                color = bg,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, fg.copy(alpha = 0.25f))
            ) {
                Text(
                    text = if (hasError) {
                        "${st.supplierName}: sin conexión"
                    } else {
                        "${st.supplierName}: ${st.resultCount}"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = fg,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ComparedPartCard(
    result: ComparedPartResult,
    onOpenWebClick: () -> Unit,
    onUseInRepairClick: () -> Unit
) {
    val supplierColors = when {
        result.supplierName.contains("World", ignoreCase = true) ->
            CobaltContainer to OnCobaltContainer
        result.supplierName.contains("Sara", ignoreCase = true) ->
            TechCyanContainer to OnTechCyanContainer
        result.supplierName.contains("Premium", ignoreCase = true) ->
            InfoBlueContainer to OnInfoBlueContainer
        else ->
            SlateNeutralContainer to OnSlateNeutralContainer
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = WorkshopSurface),
        border = BorderStroke(
            width = 1.dp,
            color = if (result.inStock) InkOutline else CrimsonRed.copy(alpha = 0.55f)
        ),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("comparator_result_card_${result.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = supplierColors.first,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = result.supplierName,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = supplierColors.second,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                if (result.inStock) {
                    Surface(
                        color = EmeraldGreenContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "En stock",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = OnEmeraldContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                } else {
                    Surface(
                        color = CrimsonRed,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "Sin stock",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Text(
                text = result.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = InkPrimary
            )

            if (result.qualityTags.isNotEmpty() || result.frameTag != null) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    result.qualityTags.forEach { tag ->
                        QualityTagPill(tag = tag)
                    }
                    result.frameTag?.let { frame ->
                        FrameTagPill(frame = frame)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Precio contado / web",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkSecondary
                    )
                    Text(
                        text = result.price?.let { Formatters.formatCurrency(it) }
                            ?: "Consultar precio",
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (result.price != null) EmeraldGreen else InkSecondary
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenWebClick,
                    border = BorderStroke(1.dp, CobaltPrimary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = null,
                        tint = CobaltPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Abrir web",
                        fontWeight = FontWeight.Bold,
                        color = CobaltPrimary,
                        maxLines = 1
                    )
                }

                Button(
                    onClick = onUseInRepairClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldGreen,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1.3f)
                        .heightIn(min = 48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Build,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Usar en reparación",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun QualityTagPill(tag: PartQualityTag) {
    val (bg, fg) = when (tag) {
        PartQualityTag.ORIGINAL_SVC -> EmeraldGreenContainer to OnEmeraldContainer
        PartQualityTag.SOFT_OLED -> InfoBlueContainer to OnInfoBlueContainer
        PartQualityTag.HARD_OLED -> TechCyanContainer to OnTechCyanContainer
        PartQualityTag.OLED -> CobaltContainer to OnCobaltContainer
        PartQualityTag.INCELL -> AmberWarningContainer to OnAmberContainer
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, fg.copy(alpha = 0.25f))
    ) {
        Text(
            text = tag.label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = fg,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun FrameTagPill(frame: FrameVariantTag) {
    val (bg, fg) = when (frame) {
        FrameVariantTag.CON_MARCO -> CobaltPrimary to Color.White
        FrameVariantTag.SIN_MARCO -> SlateNeutralContainer to OnSlateNeutralContainer
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(6.dp)
    ) {
        Text(
            text = frame.label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = fg,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun ComparatorWelcomeCard() {
    Card(
        colors = CardDefaults.cardColors(containerColor = WorkshopSurface),
        border = BorderStroke(1.dp, InkOutline),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(CobaltContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.CompareArrows,
                    contentDescription = null,
                    tint = CobaltPrimary,
                    modifier = Modifier.size(30.dp)
                )
            }
            Text(
                text = "Compara repuestos en tiempo real",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = InkPrimary
            )
            Text(
                text = "Escribe el modelo o repuesto (ej. Modulo Samsung A20s) para consultar World Cell, Sara Cell, Premium Cell y tus tiendas personalizadas al instante.",
                style = MaterialTheme.typography.bodyMedium,
                color = InkSecondary
            )
        }
    }
}

@Composable
private fun ComparatorEmptyResultsCard(
    totalRawResults: Int,
    query: String
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = WorkshopSurface),
        border = BorderStroke(1.dp, InkOutline),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = if (totalRawResults > 0) {
                    "Ningún resultado coincide con los filtros"
                } else {
                    "Sin resultados para \"$query\""
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = InkPrimary
            )
            Text(
                text = if (totalRawResults > 0) {
                    "Desactiva algunos filtros rápidos arriba para ver los $totalRawResults productos encontrados."
                } else {
                    "Prueba con términos más cortos (ej. \"A20s\" o \"Modulo A20s\") o verifica tu conexión e intenta nuevamente."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = InkSecondary
            )
        }
    }
}

@Composable
private fun UsePartDestinationDialog(
    part: ComparedPartResult,
    onCreateNewOrder: () -> Unit,
    onSaveToInventory: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = WorkshopSurface,
        title = {
            Text(
                text = "Usar repuesto seleccionado",
                style = MaterialTheme.typography.titleLarge,
                color = InkPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    color = CobaltContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = part.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = OnCobaltContainer
                        )
                        Text(
                            text = "${part.supplierName} • ${part.price?.let { Formatters.formatCurrency(it) } ?: "Precio no especificado"}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = OnCobaltContainer
                        )
                    }
                }

                Button(
                    onClick = onCreateNewOrder,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldGreen,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(Icons.Filled.Build, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Crear orden de reparación",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Button(
                    onClick = onSaveToInventory,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CobaltPrimary,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(Icons.Filled.Inventory2, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Guardar en Inventario",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = InkSecondary)
            }
        }
    )
}

@Composable
private fun ManageSuppliersDialog(
    suppliers: List<SupplierProvider>,
    onToggleEnabled: (Long, Boolean) -> Unit,
    onAddSupplier: (name: String, url: String) -> Unit,
    onDeleteSupplier: (Long) -> Unit,
    onRestoreDefaults: () -> Unit,
    onDismiss: () -> Unit
) {
    var newName by remember { mutableStateOf("") }
    var newUrl by remember { mutableStateOf("") }
    var validationAttempted by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = WorkshopSurface,
        title = {
            Text(
                text = "Proveedores de búsqueda",
                style = MaterialTheme.typography.titleLarge,
                color = InkPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Activa, desactiva o agrega tiendas con {QUERY} como marcador de búsqueda.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary
                )

                suppliers.forEach { supplier ->
                    Surface(
                        color = WorkshopBackground,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, InkOutline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = supplier.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = InkPrimary
                                )
                                Text(
                                    text = supplier.searchUrlTemplate,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Switch(
                                checked = supplier.isEnabled,
                                onCheckedChange = { checked ->
                                    onToggleEnabled(supplier.id, checked)
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = EmeraldGreen
                                )
                            )
                            IconButton(onClick = { onDeleteSupplier(supplier.id) }) {
                                Icon(
                                    imageVector = Icons.Filled.Delete,
                                    contentDescription = "Eliminar ${supplier.name}",
                                    tint = CrimsonRed
                                )
                            }
                        }
                    }
                }

                if (suppliers.size < 3) {
                    TextButton(onClick = onRestoreDefaults) {
                        Icon(
                            imageVector = Icons.Filled.Restore,
                            contentDescription = null,
                            tint = CobaltPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Restaurar tiendas predeterminadas",
                            fontWeight = FontWeight.Bold,
                            color = CobaltPrimary
                        )
                    }
                }

                HorizontalDivider(color = InkOutline.copy(alpha = 0.7f))

                Text(
                    text = "Agregar nuevo proveedor",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary
                )

                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    singleLine = true,
                    label = { Text("Nombre de la tienda *") },
                    placeholder = { Text("Ej. Repuestos Sur", color = InkSecondary) },
                    isError = validationAttempted && newName.isBlank(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = WorkshopSurface,
                        unfocusedContainerColor = WorkshopSurface,
                        focusedTextColor = InkPrimary,
                        unfocusedTextColor = InkPrimary,
                        focusedBorderColor = CobaltPrimary,
                        unfocusedBorderColor = InkOutline
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("supplier_name_input")
                )

                OutlinedTextField(
                    value = newUrl,
                    onValueChange = { newUrl = it },
                    singleLine = true,
                    label = { Text("URL con {QUERY} *") },
                    placeholder = {
                        Text("https://tienda.com/search/?q={QUERY}", color = InkSecondary)
                    },
                    isError = validationAttempted && newUrl.isBlank(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = WorkshopSurface,
                        unfocusedContainerColor = WorkshopSurface,
                        focusedTextColor = InkPrimary,
                        unfocusedTextColor = InkPrimary,
                        focusedBorderColor = CobaltPrimary,
                        unfocusedBorderColor = InkOutline
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("supplier_url_input")
                )

                Button(
                    onClick = {
                        validationAttempted = true
                        if (newName.isNotBlank() && newUrl.isNotBlank()) {
                            onAddSupplier(newName, newUrl)
                            newName = ""
                            newUrl = ""
                            validationAttempted = false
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
                        .testTag("add_supplier_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Agregar proveedor", color = Color.White, fontWeight = FontWeight.Bold)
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
