package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
import com.example.model.WorkshopTips
import com.example.sync.PlanLimits
import java.util.Calendar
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

@Composable
fun DashboardScreen(
    uiState: DashboardUiState,
    activeOrdersCount: Int = 0,
    isLoggedIn: Boolean = false,
    isVipActive: Boolean = false,
    authEmail: String = "",
    onOpenAccountVipClick: () -> Unit = {},
    onSearchQueryChange: (String) -> Unit,
    onFilterSelect: (DashboardFilter) -> Unit,
    onNewOrderClick: () -> Unit,
    onOrderClick: (Long) -> Unit,
    onOpenUpdatesClick: () -> Unit,
    onOpenSettingsClick: () -> Unit,
    onOpenBudgetCalculatorClick: () -> Unit = {},
    tourScrollTopTrigger: Int = 0,
    bottomBar: @Composable () -> Unit = {}
) {
    val freeLimitReached = !PlanLimits.canCreateOrder(activeOrdersCount, isVipActive)
    val listState = rememberLazyListState()
    LaunchedEffect(tourScrollTopTrigger) {
        if (tourScrollTopTrigger > 0) {
            listState.animateScrollToItem(0)
        }
    }

    Scaffold(
        containerColor = WorkshopBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = bottomBar,
        topBar = {
            TallerFixSectionTopBar(
                title = "TallerFix",
                subtitle = "Gestión de reparaciones • v${BuildConfig.VERSION_NAME}",
                icon = Icons.Filled.Build,
                onOpenUpdatesClick = onOpenUpdatesClick,
                onOpenSettingsClick = onOpenSettingsClick,
                onOpenAccountVipClick = onOpenAccountVipClick,
                isLoggedIn = isLoggedIn,
                isVipActive = isVipActive,
                updatesTestTag = "updates_button",
                settingsTestTag = "settings_button"
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNewOrderClick,
                containerColor = if (freeLimitReached) CobaltPrimary else EmeraldGreen,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp),
                icon = {
                    Icon(
                        imageVector = if (freeLimitReached) Icons.Filled.Lock else Icons.Filled.Add,
                        contentDescription = null,
                        tint = Color.White
                    )
                },
                text = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Nueva orden",
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        if (freeLimitReached) {
                            ProBadgePill(label = "PRO")
                        }
                    }
                },
                modifier = Modifier
                    .spotlightTarget(com.example.model.SpotlightTargetId.DASHBOARD_NEW_ORDER_FAB)
                    .testTag("new_order_fab")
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
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 0. Quick-access Account & Plan Banner
                item {
                    Surface(
                        color = if (isVipActive) EmeraldGreenContainer else WorkshopSurface,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            1.dp,
                            if (isVipActive) EmeraldGreen.copy(alpha = 0.6f)
                            else if (freeLimitReached) AmberWarning
                            else CobaltPrimary.copy(alpha = 0.35f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onOpenAccountVipClick)
                            .testTag("dashboard_account_vip_banner")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = if (isVipActive) {
                                        "TallerFix VIP Activo ✓"
                                    } else {
                                        "Plan Gratuito • $activeOrdersCount/${PlanLimits.FREE_ACTIVE_ORDERS_LIMIT} órdenes activas"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isVipActive) OnEmeraldContainer else InkPrimary
                                )
                                Text(
                                    text = if (isLoggedIn) {
                                        "Cuenta: $authEmail"
                                    } else {
                                        "Toca aquí para respaldo en la nube y licencia VIP"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isVipActive) OnEmeraldContainer else InkSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            ProBadgePill(label = if (isVipActive) "VIP ✓" else "PRO")
                        }
                    }
                }

                // 1. Search bar at the top
                item {
                    WorkshopSearchBar(
                        query = uiState.searchQuery,
                        onQueryChange = onSearchQueryChange,
                        placeholder = "Buscar por cliente, modelo o código (ej. ORD-...)",
                        modifier = Modifier
                            .spotlightTarget(com.example.model.SpotlightTargetId.DASHBOARD_SEARCH_AND_FILTERS)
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

                // 4b. Quick Budget & Installments Calculator
                item {
                    Surface(
                        color = CobaltContainer.copy(alpha = 0.72f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, CobaltPrimary.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onOpenBudgetCalculatorClick)
                            .spotlightTarget(com.example.model.SpotlightTargetId.DASHBOARD_BUDGET_CALCULATOR)
                            .testTag("open_budget_calculator_button")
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
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    color = CobaltPrimary,
                                    shape = RoundedCornerShape(9.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Calculate,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier
                                            .padding(7.dp)
                                            .size(18.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "Calculadora de Presupuestos y Cuotas",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = OnCobaltContainer
                                    )
                                    Text(
                                        text = "Efectivo, MP, débito o 3/6/12 cuotas sin perder margen",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = OnCobaltContainer.copy(alpha = 0.85f)
                                    )
                                }
                            }
                            Surface(
                                color = CobaltPrimary,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "Abrir",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }

                // 5. Discreet Collapsible Workshop Tip of the Day
                item {
                    DailyWorkshopTipCard()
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
                        WorkshopEmptyStateCard(
                            icon = Icons.Filled.Smartphone,
                            title = if (uiState.totalOrdersCount > 0) {
                                "No hay órdenes que coincidan"
                            } else {
                                "Aún no hay reparaciones registradas"
                            },
                            description = if (uiState.totalOrdersCount > 0) {
                                "Prueba cambiando el filtro rápido o limpiando el texto de búsqueda."
                            } else {
                                "Toca el botón \"+ Nueva orden\" para recibir el primer equipo y generar su boleta."
                            },
                            actionLabel = if (uiState.totalOrdersCount == 0) "Registrar primera orden" else null,
                            onActionClick = if (uiState.totalOrdersCount == 0) onNewOrderClick else null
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
private fun DailyWorkshopTipCard() {
    val tips = WorkshopTips.tips
    if (tips.isEmpty()) return

    val initialTipIndex = remember {
        Calendar.getInstance().get(Calendar.DAY_OF_YEAR) % tips.size
    }
    var tipIndex by rememberSaveable { mutableIntStateOf(initialTipIndex) }
    var isExpanded by rememberSaveable { mutableStateOf(true) }
    val currentTip = tips[tipIndex % tips.size]

    Card(
        colors = CardDefaults.cardColors(containerColor = WorkshopSurface),
        border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.45f)),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("daily_workshop_tip_card")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isExpanded = !isExpanded }
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .testTag("daily_tip_toggle_row"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        color = AmberWarningContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lightbulb,
                            contentDescription = null,
                            tint = AmberWarning,
                            modifier = Modifier
                                .padding(5.dp)
                                .size(16.dp)
                        )
                    }
                    Text(
                        text = "Tip del día para el taller",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary
                    )
                    Surface(
                        color = AmberWarningContainer,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "${(tipIndex % tips.size) + 1}/${tips.size}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = OnAmberContainer,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Icon(
                    imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (isExpanded) "Ocultar tip" else "Mostrar tip",
                    tint = InkSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, bottom = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    HorizontalDivider(color = InkOutline.copy(alpha = 0.45f))
                    Text(
                        text = currentTip.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = OnAmberContainer
                    )
                    Text(
                        text = currentTip.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(
                            onClick = { tipIndex = WorkshopTips.nextIndex(tipIndex) },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier
                                .heightIn(min = 36.dp)
                                .testTag("next_daily_tip_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = null,
                                tint = CobaltPrimary,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Siguiente tip",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = CobaltPrimary
                            )
                        }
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

@OptIn(ExperimentalLayoutApi::class)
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

            if (order.labels.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    order.labels.forEach { label ->
                        OrderLabelPill(label = label, compact = true)
                    }
                }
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
                    verticalArrangement = Arrangement.spacedBy(4.dp),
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
                    PaymentStatusBadgePill(
                        paymentStatus = order.paymentStatus,
                        remainingBalance = order.remainingBalance
                    )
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
