package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.model.DashboardFilter
import com.example.model.OrderStatus
import com.example.model.RepairOrder
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.AmberWarningContainer
import com.example.ui.theme.CobaltContainer
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CrimsonRed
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
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.OnInfoBlueContainer
import com.example.ui.theme.SlateNeutralContainer
import com.example.ui.theme.WorkshopBackground
import com.example.ui.theme.WorkshopSurface
import com.example.util.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    uiState: DashboardUiState,
    onSearchQueryChange: (String) -> Unit,
    onFilterSelect: (DashboardFilter) -> Unit,
    onNewOrderClick: () -> Unit,
    onOrderClick: (Long) -> Unit,
    onOpenUpdatesClick: () -> Unit,
    onOpenSettingsClick: () -> Unit,
    bottomBar: @Composable () -> Unit = {}
) {
    Scaffold(
        containerColor = WorkshopBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = bottomBar,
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
                                imageVector = Icons.Filled.Build,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier
                                    .padding(7.dp)
                                    .size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "TallerFix",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "Gestión de reparaciones • v${BuildConfig.VERSION_NAME}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = onOpenUpdatesClick,
                        modifier = Modifier.testTag("updates_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SystemUpdate,
                            contentDescription = "Buscar actualizaciones",
                            tint = Color.White
                        )
                    }
                    IconButton(
                        onClick = onOpenSettingsClick,
                        modifier = Modifier.testTag("settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = "Ajustes y respaldo",
                            tint = Color.White
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNewOrderClick,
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
                        text = "Nueva orden",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                },
                modifier = Modifier.testTag("new_order_fab")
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
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. Search bar at the top
                item {
                    OutlinedTextField(
                        value = uiState.searchQuery,
                        onValueChange = onSearchQueryChange,
                        singleLine = true,
                        placeholder = {
                            Text(
                                text = "Buscar por cliente, modelo o código (ej. ORD-...)",
                                color = InkSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = "Buscar",
                                tint = CobaltPrimary
                            )
                        },
                        trailingIcon = {
                            if (uiState.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchQueryChange("") }) {
                                    Icon(
                                        imageVector = Icons.Filled.Clear,
                                        contentDescription = "Limpiar búsqueda",
                                        tint = InkSecondary
                                    )
                                }
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = WorkshopSurface,
                            unfocusedContainerColor = WorkshopSurface,
                            focusedTextColor = InkPrimary,
                            unfocusedTextColor = InkPrimary,
                            focusedBorderColor = CobaltPrimary,
                            unfocusedBorderColor = InkOutline
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("search_input")
                    )
                }

                // 2. Quick filter chips directly below search bar
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DashboardFilter.entries.forEach { filter ->
                            val selected = uiState.selectedFilter == filter
                            Surface(
                                color = if (selected) CobaltPrimary else WorkshopSurface,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (selected) CobaltPrimary else InkOutline
                                ),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onFilterSelect(filter) }
                                    .testTag("filter_tab_${filter.name}")
                            ) {
                                Text(
                                    text = filter.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                                    color = if (selected) Color.White else InkPrimary,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }

                // 3. Quick counter cards
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DashboardCounterCard(
                            title = "Pendientes",
                            count = uiState.pendingCount,
                            icon = Icons.Filled.PendingActions,
                            accentColor = AmberWarning,
                            containerColor = AmberWarningContainer,
                            textColor = OnAmberContainer,
                            onClick = { onFilterSelect(DashboardFilter.PENDIENTES) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("counter_pending")
                        )
                        DashboardCounterCard(
                            title = "Para entregar hoy",
                            count = uiState.dueTodayCount,
                            icon = Icons.Filled.Today,
                            accentColor = InfoBlue,
                            containerColor = InfoBlueContainer,
                            textColor = OnInfoBlueContainer,
                            onClick = { onFilterSelect(DashboardFilter.PARA_ENTREGAR_HOY) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("counter_due_today")
                        )
                        DashboardCounterCard(
                            title = "Listos para retirar",
                            count = uiState.readyForPickupCount,
                            icon = Icons.Filled.CheckCircle,
                            accentColor = EmeraldGreen,
                            containerColor = EmeraldGreenContainer,
                            textColor = OnEmeraldContainer,
                            onClick = { onFilterSelect(DashboardFilter.LISTOS_ENTREGADOS) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("counter_ready")
                        )
                    }
                }

                // 4. Monthly Net Profit Financial Summary (Internal)
                item {
                    MonthlyBalanceCard(
                        monthLabel = uiState.monthlyLabel,
                        completedCount = uiState.monthlyCompletedCount,
                        revenue = uiState.monthlyRevenue,
                        partCost = uiState.monthlyPartCost,
                        netProfit = uiState.monthlyNetProfit
                    )
                }

                // Section header
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Órdenes de reparación",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary
                        )
                        Text(
                            text = "${uiState.orders.size} mostradas",
                            style = MaterialTheme.typography.labelMedium,
                            color = InkSecondary
                        )
                    }
                }

                if (uiState.orders.isEmpty()) {
                    item {
                        EmptyOrdersCard(
                            hasExistingOrders = uiState.totalOrdersCount > 0,
                            onCreateOrder = onNewOrderClick
                        )
                    }
                } else {
                    items(uiState.orders, key = { it.id }) { order ->
                        OrderSummaryCard(
                            order = order,
                            onClick = { onOrderClick(order.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthlyBalanceCard(
    monthLabel: String,
    completedCount: Int,
    revenue: Double,
    partCost: Double,
    netProfit: Double
) {
    val profitColor = if (netProfit >= 0.0) EmeraldGreen else CrimsonRed
    Card(
        colors = CardDefaults.cardColors(containerColor = WorkshopSurface),
        border = BorderStroke(1.dp, EmeraldGreen.copy(alpha = 0.4f)),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("monthly_balance_card")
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = EmeraldGreenContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AccountBalanceWallet,
                            contentDescription = null,
                            tint = OnEmeraldContainer,
                            modifier = Modifier
                                .padding(6.dp)
                                .size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Balance • $monthLabel",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary
                        )
                        Text(
                            text = "$completedCount orden(es) reparadas / entregadas",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkSecondary
                        )
                    }
                }
                Surface(
                    color = SlateNeutralContainer,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = null,
                            tint = InkPrimary,
                            modifier = Modifier.size(11.dp)
                        )
                        Text(
                            text = "Interno",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary
                        )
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
                        text = "Ganancia neta del mes",
                        style = MaterialTheme.typography.labelMedium,
                        color = InkSecondary
                    )
                    Text(
                        text = Formatters.formatCurrency(netProfit),
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = profitColor
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Cobrado: ${Formatters.formatCurrency(revenue)}",
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = InkPrimary
                    )
                    Text(
                        text = "Repuestos: ${Formatters.formatCurrency(partCost)}",
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = InkSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun DashboardCounterCard(
    title: String,
    count: Int,
    icon: ImageVector,
    accentColor: Color,
    containerColor: Color,
    textColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(14.dp)
    Card(
        colors = CardDefaults.cardColors(containerColor = WorkshopSurface),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
        shape = shape,
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .clip(shape)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                color = containerColor,
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = textColor,
                    modifier = Modifier
                        .padding(6.dp)
                        .size(18.dp)
                )
            }
            Text(
                text = count.toString(),
                fontFamily = JetBrainsMonoFontFamily,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = InkPrimary
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = InkSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun OrderSummaryCard(
    order: RepairOrder,
    onClick: () -> Unit
) {
    val isDueToday = order.status != OrderStatus.ENTREGADO &&
        Formatters.isSameLocalDay(order.estimatedDeliveryMillis)
    val shape = RoundedCornerShape(16.dp)

    Card(
        colors = CardDefaults.cardColors(containerColor = WorkshopSurface),
        border = BorderStroke(1.dp, InkOutline),
        shape = shape,
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(onClick = onClick)
            .testTag("order_card_${order.orderCode}")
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
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OrderCodeChip(orderCode = order.orderCode)
                    if (isDueToday) {
                        Surface(
                            color = CobaltContainer,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "HOY",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = OnCobaltContainer,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
                OrderStatusBadge(status = order.status)
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Smartphone,
                    contentDescription = null,
                    tint = CobaltPrimary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = order.deviceModel,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Text(
                text = order.reportedIssue,
                style = MaterialTheme.typography.bodyMedium,
                color = InkSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            HorizontalDivider(color = InkOutline.copy(alpha = 0.6f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = order.clientName,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = InkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Phone,
                            contentDescription = null,
                            tint = InkSecondary,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = order.clientPhone,
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = Formatters.formatCurrency(order.estimatedBudget),
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldGreen
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CalendarToday,
                            contentDescription = null,
                            tint = InkSecondary,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "Entrega: ${Formatters.formatDate(order.estimatedDeliveryMillis)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyOrdersCard(
    hasExistingOrders: Boolean,
    onCreateOrder: () -> Unit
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
                .padding(28.dp),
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
                    imageVector = Icons.Filled.Smartphone,
                    contentDescription = null,
                    tint = CobaltPrimary,
                    modifier = Modifier.size(28.dp)
                )
            }
            Text(
                text = if (hasExistingOrders) {
                    "No hay órdenes que coincidan"
                } else {
                    "Aún no hay reparaciones registradas"
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = InkPrimary
            )
            Text(
                text = if (hasExistingOrders) {
                    "Prueba cambiando el filtro rápido o limpiando el texto de búsqueda."
                } else {
                    "Toca el botón \"+ Nueva orden\" para recibir el primer equipo y generar su boleta."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = InkSecondary
            )
            if (!hasExistingOrders) {
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    color = CobaltPrimary,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onCreateOrder)
                ) {
                    Text(
                        text = "Registrar primera orden",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }
}
