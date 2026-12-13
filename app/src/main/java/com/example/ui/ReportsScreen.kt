package com.example.ui

import android.widget.Toast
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
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.CashBalanceSummary
import com.example.model.CashFilterMode
import com.example.model.CashMovement
import com.example.model.CashMovementType
import com.example.model.MonthlyReportSummary
import com.example.model.RankedStatItem
import com.example.sync.ProLockedFeature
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
import com.example.ui.theme.TechCyanSecondary
import com.example.ui.theme.WorkshopBackground
import com.example.ui.theme.WorkshopSurface
import com.example.util.Formatters
import com.example.util.MonthlyReportPdfGenerator

private enum class ReportsSectionTab(val label: String) {
    MONTHLY_STATS("Reportes del Mes"),
    CASHFLOW("Caja y Gastos")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(
    monthlySummary: MonthlyReportSummary,
    cashSummary: CashBalanceSummary,
    selectedDayMillis: Long,
    onShiftMonth: (Int) -> Unit,
    onResetToCurrentPeriod: () -> Unit,
    onCashFilterModeChange: (CashFilterMode) -> Unit,
    onSelectCashDay: (Long) -> Unit,
    onAddCashMovement: (CashMovementType, String, String, Double, Long) -> Unit,
    onDeleteCashMovement: (Long) -> Unit,
    onOpenUpdatesClick: () -> Unit,
    onOpenSettingsClick: () -> Unit,
    onOpenBudgetCalculatorClick: () -> Unit = {},
    isLoggedIn: Boolean = false,
    isVipActive: Boolean = false,
    onOpenAccountVipClick: (ProLockedFeature?) -> Unit = {},
    tourForceCashflowTrigger: Int = 0,
    bottomBar: @Composable () -> Unit = {}
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()
    var activeTab by remember { mutableStateOf(ReportsSectionTab.MONTHLY_STATS) }
    LaunchedEffect(tourForceCashflowTrigger) {
        if (tourForceCashflowTrigger > 0) {
            activeTab = ReportsSectionTab.CASHFLOW
            listState.animateScrollToItem(0)
        }
    }
    var useAllTimeRankings by remember { mutableStateOf(true) }
    var showAddMovementDialog by remember { mutableStateOf(false) }
    var movementToDelete by remember { mutableStateOf<CashMovement?>(null) }
    var showCashDayPicker by remember { mutableStateOf(false) }

    if (showCashDayPicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = Formatters.localMillisToUtcMidnight(selectedDayMillis)
        )
        DatePickerDialog(
            onDismissRequest = { showCashDayPicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { utcMillis ->
                            onSelectCashDay(Formatters.utcMidnightToLocalNoon(utcMillis))
                        }
                        showCashDayPicker = false
                    }
                ) {
                    Text("Aceptar", color = CobaltPrimary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCashDayPicker = false }) {
                    Text("Cancelar", color = InkSecondary)
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    if (showAddMovementDialog) {
        AddCashMovementDialog(
            defaultTimestampMillis = if (cashSummary.filterMode == CashFilterMode.DIA) {
                selectedDayMillis
            } else {
                System.currentTimeMillis()
            },
            onSave = { type, category, description, amount, timestamp ->
                onAddCashMovement(type, category, description, amount, timestamp)
                showAddMovementDialog = false
            },
            onDismiss = { showAddMovementDialog = false }
        )
    }

    if (movementToDelete != null) {
        val target = movementToDelete!!
        WorkshopDeleteConfirmDialog(
            title = "Eliminar movimiento",
            message = "¿Eliminar \"${target.description}\" (${Formatters.formatCurrency(target.amount)}) de la caja?",
            onConfirm = {
                onDeleteCashMovement(target.id)
                movementToDelete = null
            },
            onDismiss = { movementToDelete = null }
        )
    }

    val monthLabel = Formatters.formatMonthYear(monthlySummary.year, monthlySummary.monthZeroBased)

    Scaffold(
        containerColor = WorkshopBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = bottomBar,
        topBar = {
            TallerFixSectionTopBar(
                title = "Reportes y Caja",
                subtitle = "Estadísticas, Top 5 y control de caja real",
                icon = Icons.Filled.Assessment,
                onOpenUpdatesClick = onOpenUpdatesClick,
                onOpenSettingsClick = onOpenSettingsClick,
                onOpenAccountVipClick = {
                    val feature = if (activeTab == ReportsSectionTab.MONTHLY_STATS) {
                        ProLockedFeature.MONTHLY_REPORTS
                    } else {
                        ProLockedFeature.CASHFLOW
                    }
                    onOpenAccountVipClick(feature)
                },
                isLoggedIn = isLoggedIn,
                isVipActive = isVipActive,
                updatesTestTag = "reports_updates_button",
                settingsTestTag = "reports_settings_button"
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
                // Quick Budget & Installments Calculator (always accessible)
                item {
                    Surface(
                        color = CobaltContainer.copy(alpha = 0.72f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, CobaltPrimary.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onOpenBudgetCalculatorClick)
                            .testTag("reports_open_budget_calculator_button")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(color = CobaltPrimary, shape = RoundedCornerShape(8.dp)) {
                                    Icon(
                                        imageVector = Icons.Filled.Calculate,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.padding(6.dp).size(18.dp)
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
                                        text = "Calcular recargo MP/tarjetas y enviar por WhatsApp",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = OnCobaltContainer.copy(alpha = 0.85f)
                                    )
                                }
                            }
                            Text(
                                text = "Abrir",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = CobaltPrimary
                            )
                        }
                    }
                }

                // Segmented Sub-Tab Selector
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ReportsSectionTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            Surface(
                                color = if (selected) CobaltPrimary else WorkshopSurface,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, if (selected) CobaltPrimary else InkOutline),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { activeTab = tab }
                                    .spotlightTarget(
                                        if (tab == ReportsSectionTab.CASHFLOW) {
                                            com.example.model.SpotlightTargetId.REPORTS_CASHFLOW_TAB
                                        } else {
                                            null
                                        }
                                    )
                                    .testTag("reports_tab_${tab.name}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) Color.White else InkPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (!isVipActive) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        ProBadgePill(label = "PRO")
                                    }
                                }
                            }
                        }
                    }
                }

                if (!isVipActive) {
                    item {
                        val feature = if (activeTab == ReportsSectionTab.MONTHLY_STATS) {
                            ProLockedFeature.MONTHLY_REPORTS
                        } else {
                            ProLockedFeature.CASHFLOW
                        }
                        ProFeatureLockCard(
                            featureTitle = feature.title,
                            featureDescription = feature.description,
                            onUnlockClick = { onOpenAccountVipClick(feature) },
                            modifier = Modifier.testTag("reports_pro_lock_card")
                        )
                    }
                } else if (activeTab == ReportsSectionTab.MONTHLY_STATS) {
                    // Month & Year Selector
                    item {
                        PeriodStepperCard(
                            label = monthLabel,
                            subtitle = "Mes y Año seleccionados",
                            onPrevious = { onShiftMonth(-1) },
                            onNext = { onShiftMonth(1) },
                            onLabelClick = onResetToCurrentPeriod
                        )
                    }

                    // KPI 2x2 Grid
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ReportKpiCard(
                                    title = "Total facturado",
                                    value = Formatters.formatCurrency(monthlySummary.totalBilled),
                                    subtitle = "${monthlySummary.repairedAndDeliveredCount} orden(es)",
                                    icon = Icons.AutoMirrored.Filled.TrendingUp,
                                    accentColor = InfoBlue,
                                    containerColor = InfoBlueContainer,
                                    onContainerColor = OnInfoBlueContainer,
                                    modifier = Modifier.weight(1f).testTag("kpi_total_billed")
                                )
                                ReportKpiCard(
                                    title = "Costo repuestos",
                                    value = Formatters.formatCurrency(monthlySummary.totalPartCost),
                                    subtitle = "Insumo técnico",
                                    icon = Icons.Filled.Inventory2,
                                    accentColor = AmberWarning,
                                    containerColor = AmberWarningContainer,
                                    onContainerColor = OnAmberContainer,
                                    modifier = Modifier.weight(1f).testTag("kpi_part_cost")
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                val positiveNet = monthlySummary.netRepairProfit >= 0.0
                                ReportKpiCard(
                                    title = "Ganancia neta limpia",
                                    value = Formatters.formatCurrency(monthlySummary.netRepairProfit),
                                    subtitle = "Facturado - repuestos",
                                    icon = Icons.Filled.AccountBalanceWallet,
                                    accentColor = if (positiveNet) EmeraldGreen else CrimsonRed,
                                    containerColor = if (positiveNet) EmeraldGreenContainer else CrimsonRedContainer,
                                    onContainerColor = if (positiveNet) OnEmeraldContainer else OnCrimsonContainer,
                                    modifier = Modifier.weight(1f).testTag("kpi_net_profit")
                                )
                                ReportKpiCard(
                                    title = "Equipos reparados",
                                    value = monthlySummary.repairedAndDeliveredCount.toString(),
                                    subtitle = "${monthlySummary.deliveredCount} entregados • ${monthlySummary.readyForPickupCount} listos",
                                    icon = Icons.Filled.Smartphone,
                                    accentColor = CobaltPrimary,
                                    containerColor = CobaltContainer,
                                    onContainerColor = OnCobaltContainer,
                                    modifier = Modifier.weight(1f).testTag("kpi_repaired_count")
                                )
                            }
                        }
                    }

                    // Export Monthly Report PDF Button
                    item {
                        Button(
                            onClick = {
                                MonthlyReportPdfGenerator.generateAndShareMonthlyReport(
                                    context = context,
                                    summary = monthlySummary,
                                    useAllTimeRankings = useAllTimeRankings
                                ).onFailure { err ->
                                    Toast.makeText(
                                        context,
                                        "No se pudo generar el reporte PDF: ${err.localizedMessage ?: "Error"}",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CobaltPrimary,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("export_monthly_pdf_button")
                        ) {
                            Icon(Icons.Filled.PictureAsPdf, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Exportar reporte mensual en PDF",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    // Rankings Scope Selector + Top 5 Cards
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Estadísticas Top 5",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = InkPrimary
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                RankingScopeChip(
                                    label = "Historial total",
                                    selected = useAllTimeRankings,
                                    onClick = { useAllTimeRankings = true }
                                )
                                RankingScopeChip(
                                    label = "Solo este mes",
                                    selected = !useAllTimeRankings,
                                    onClick = { useAllTimeRankings = false }
                                )
                            }
                        }
                    }

                    item {
                        val issues = if (useAllTimeRankings) monthlySummary.allTimeTopIssues else monthlySummary.monthTopIssues
                        TopRankingCard(
                            title = "Top 5 Fallas más frecuentes",
                            emptyText = "Aún no hay fallas suficientes para mostrar estadísticas.",
                            items = issues,
                            barColor = CobaltPrimary,
                            modifier = Modifier.testTag("top_5_issues_card")
                        )
                    }

                    item {
                        val models = if (useAllTimeRankings) monthlySummary.allTimeTopModels else monthlySummary.monthTopModels
                        TopRankingCard(
                            title = "Top 5 Modelos más reparados",
                            emptyText = "Aún no hay modelos registrados en este período.",
                            items = models,
                            barColor = TechCyanSecondary,
                            modifier = Modifier.testTag("top_5_models_card")
                        )
                    }
                } else {
                    // CASHFLOW & EXPENSES TAB
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CashFilterMode.entries.forEach { mode ->
                                val selected = cashSummary.filterMode == mode
                                Surface(
                                    color = if (selected) TechCyanSecondary else WorkshopSurface,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, if (selected) TechCyanSecondary else InkOutline),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 44.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onCashFilterModeChange(mode) }
                                        .testTag("cash_filter_${mode.name}")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = mode.label,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) Color.White else InkPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        if (cashSummary.filterMode == CashFilterMode.MES) {
                            PeriodStepperCard(
                                label = monthLabel,
                                subtitle = "Filtrando caja por mes",
                                onPrevious = { onShiftMonth(-1) },
                                onNext = { onShiftMonth(1) },
                                onLabelClick = onResetToCurrentPeriod
                            )
                        } else {
                            PeriodStepperCard(
                                label = Formatters.formatDate(selectedDayMillis),
                                subtitle = "Toca la fecha para elegir otro día",
                                onPrevious = { onSelectCashDay(selectedDayMillis - 86_400_000L) },
                                onNext = { onSelectCashDay(selectedDayMillis + 86_400_000L) },
                                onLabelClick = { showCashDayPicker = true }
                            )
                        }
                    }

                    // Real Cash Balance Card
                    item {
                        val isPositive = cashSummary.realCashBalance >= 0.0
                        Card(
                            colors = CardDefaults.cardColors(containerColor = WorkshopSurface),
                            border = BorderStroke(1.5.dp, if (isPositive) EmeraldGreen else CrimsonRed),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("real_cash_balance_card")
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
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Surface(
                                            color = if (isPositive) EmeraldGreenContainer else CrimsonRedContainer,
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.PointOfSale,
                                                contentDescription = null,
                                                tint = if (isPositive) OnEmeraldContainer else OnCrimsonContainer,
                                                modifier = Modifier.padding(8.dp).size(22.dp)
                                            )
                                        }
                                        Column {
                                            Text(
                                                text = "Saldo real en caja",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = InkPrimary
                                            )
                                            Text(
                                                text = "Reparaciones + Extras - Gastos",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = InkSecondary
                                            )
                                        }
                                    }
                                    Text(
                                        text = Formatters.formatCurrency(cashSummary.realCashBalance),
                                        fontFamily = JetBrainsMonoFontFamily,
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isPositive) EmeraldGreen else CrimsonRed
                                    )
                                }

                                HorizontalDivider(color = InkOutline.copy(alpha = 0.6f))

                                CashBreakdownRow(
                                    label = "Ganancia neta de reparaciones",
                                    amount = cashSummary.repairNetProfit,
                                    color = if (cashSummary.repairNetProfit >= 0.0) EmeraldGreen else CrimsonRed
                                )
                                CashBreakdownRow(
                                    label = "Ingresos extra (accesorios, etc.)",
                                    amount = cashSummary.extraIncome,
                                    color = EmeraldGreen,
                                    prefix = "+"
                                )
                                CashBreakdownRow(
                                    label = "Gastos del taller",
                                    amount = cashSummary.workshopExpenses,
                                    color = CrimsonRed,
                                    prefix = "-"
                                )
                            }
                        }
                    }

                    // Add Movement CTA
                    item {
                        Button(
                            onClick = { showAddMovementDialog = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldGreen,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("add_cash_movement_button")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Registrar movimiento en caja",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    item {
                        Text(
                            text = "Movimientos registrados (${cashSummary.movements.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary
                        )
                    }

                    if (cashSummary.movements.isEmpty()) {
                        item {
                            WorkshopEmptyStateCard(
                                icon = Icons.Filled.PointOfSale,
                                title = "Sin movimientos en este período",
                                description = "Registra ventas extra (vidrios, cargadores, fundas) o gastos del taller (insumos, alquiler, herramientas).",
                                actionLabel = "Registrar movimiento",
                                onActionClick = { showAddMovementDialog = true }
                            )
                        }
                    } else {
                        items(cashSummary.movements, key = { it.id }) { movement ->
                            CashMovementCard(
                                movement = movement,
                                onDeleteClick = { movementToDelete = movement }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PeriodStepperCard(
    label: String,
    subtitle: String,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onLabelClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = WorkshopSurface),
        border = BorderStroke(1.dp, InkOutline),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onPrevious,
                modifier = Modifier.size(48.dp).testTag("period_prev_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = "Período anterior",
                    tint = CobaltPrimary
                )
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onLabelClick)
                    .padding(vertical = 4.dp)
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = InkSecondary
                )
            }
            IconButton(
                onClick = onNext,
                modifier = Modifier.size(48.dp).testTag("period_next_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Período siguiente",
                    tint = CobaltPrimary
                )
            }
        }
    }
}

@Composable
private fun ReportKpiCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    containerColor: Color,
    onContainerColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = WorkshopSurface),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(color = containerColor, shape = RoundedCornerShape(8.dp)) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = onContainerColor,
                    modifier = Modifier.padding(6.dp).size(18.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = InkSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                fontFamily = JetBrainsMonoFontFamily,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = InkSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun RankingScopeChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        color = if (selected) CobaltContainer else WorkshopSurface,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, if (selected) CobaltPrimary else InkOutline),
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = if (selected) OnCobaltContainer else InkSecondary,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun TopRankingCard(
    title: String,
    emptyText: String,
    items: List<RankedStatItem>,
    barColor: Color,
    modifier: Modifier = Modifier
) {
    val maxCount = remember(items) { items.maxOfOrNull { it.count }?.coerceAtLeast(1) ?: 1 }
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
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = InkPrimary
            )
            if (items.isEmpty()) {
                Text(
                    text = emptyText,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary
                )
            } else {
                items.forEachIndexed { idx, item ->
                    val ratio = (item.count.toFloat() / maxCount.toFloat()).coerceIn(0.08f, 1f)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${idx + 1}. ${item.name}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = InkPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${item.count} ${if (item.count == 1) "equipo" else "equipos"}",
                                fontFamily = JetBrainsMonoFontFamily,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = barColor
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(WorkshopBackground)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(ratio)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(barColor)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CashBreakdownRow(
    label: String,
    amount: Double,
    color: Color,
    prefix: String = ""
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = InkSecondary,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = "$prefix${Formatters.formatCurrency(amount)}",
            fontFamily = JetBrainsMonoFontFamily,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

@Composable
private fun CashMovementCard(
    movement: CashMovement,
    onDeleteClick: () -> Unit
) {
    val isIncome = movement.type == CashMovementType.INGRESO_EXTRA
    val accent = if (isIncome) EmeraldGreen else CrimsonRed
    val container = if (isIncome) EmeraldGreenContainer else CrimsonRedContainer
    val onContainer = if (isIncome) OnEmeraldContainer else OnCrimsonContainer

    Card(
        colors = CardDefaults.cardColors(containerColor = WorkshopSurface),
        border = BorderStroke(1.dp, InkOutline),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Surface(color = container, shape = RoundedCornerShape(10.dp)) {
                    Icon(
                        imageVector = if (isIncome) {
                            Icons.AutoMirrored.Filled.TrendingUp
                        } else {
                            Icons.AutoMirrored.Filled.TrendingDown
                        },
                        contentDescription = movement.type.label,
                        tint = onContainer,
                        modifier = Modifier.padding(8.dp).size(20.dp)
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = movement.description,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${movement.category} • ${Formatters.formatDateTime(movement.timestampMillis)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkSecondary
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${if (isIncome) "+" else "-"}${Formatters.formatCurrency(movement.amount)}",
                    fontFamily = JetBrainsMonoFontFamily,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = accent
                )
                IconButton(onClick = onDeleteClick) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = "Eliminar movimiento",
                        tint = CrimsonRed
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddCashMovementDialog(
    defaultTimestampMillis: Long,
    onSave: (CashMovementType, String, String, Double, Long) -> Unit,
    onDismiss: () -> Unit
) {
    var movementType by remember { mutableStateOf(CashMovementType.INGRESO_EXTRA) }
    val incomeCategories = remember { listOf("Accesorios", "Vidrio templado", "Cargador / Cable", "Otro ingreso") }
    val expenseCategories = remember { listOf("Insumos / Estaño", "Herramientas", "Servicios / Alquiler", "Otro gasto") }
    var category by remember(movementType) {
        mutableStateOf(
            if (movementType == CashMovementType.INGRESO_EXTRA) incomeCategories.first() else expenseCategories.first()
        )
    }
    var description by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var timestampMillis by remember { mutableLongStateOf(defaultTimestampMillis) }
    var showDatePicker by remember { mutableStateOf(false) }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = Formatters.localMillisToUtcMidnight(timestampMillis)
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { utc ->
                            timestampMillis = Formatters.utcMidnightToLocalNoon(utc)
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

    val parsedAmount = amountText.replace(",", ".").toDoubleOrNull()
    val canSave = description.isNotBlank() && parsedAmount != null && parsedAmount > 0.0

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = WorkshopSurface,
        title = {
            Text(
                text = "Registrar movimiento en caja",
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CashMovementType.entries.forEach { option ->
                        val selected = movementType == option
                        val color = if (option == CashMovementType.INGRESO_EXTRA) EmeraldGreen else CrimsonRed
                        Surface(
                            color = if (selected) color else WorkshopBackground,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (selected) color else InkOutline),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 44.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { movementType = option }
                                .testTag("movement_type_${option.name}")
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
                                Text(
                                    text = option.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) Color.White else InkPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                val categories = if (movementType == CashMovementType.INGRESO_EXTRA) {
                    incomeCategories
                } else {
                    expenseCategories
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categories.forEach { cat ->
                        val selected = category == cat
                        Surface(
                            color = if (selected) CobaltContainer else WorkshopBackground,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, if (selected) CobaltPrimary else InkOutline),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { category = cat }
                        ) {
                            Text(
                                text = cat,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) OnCobaltContainer else InkSecondary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                WorkshopTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = "Detalle *",
                    placeholder = if (movementType == CashMovementType.INGRESO_EXTRA) {
                        "Ej. Vidrio templado + funda Samsung A54"
                    } else {
                        "Ej. Compra de flux y rollo de estaño"
                    },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    modifier = Modifier.testTag("cash_description_input")
                )

                WorkshopTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = "Monto ($) *",
                    placeholder = "0.00",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.testTag("cash_amount_input")
                )

                Surface(
                    color = WorkshopBackground,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, InkOutline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { showDatePicker = true }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.CalendarMonth, contentDescription = null, tint = CobaltPrimary)
                            Text(
                                text = "Fecha: ${Formatters.formatDate(timestampMillis)}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = InkPrimary
                            )
                        }
                        Text(
                            text = "Cambiar",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = CobaltPrimary
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (canSave && parsedAmount != null) {
                        onSave(movementType, category, description.trim(), parsedAmount, timestampMillis)
                    }
                },
                enabled = canSave,
                colors = ButtonDefaults.buttonColors(
                    containerColor = CobaltPrimary,
                    contentColor = Color.White
                ),
                modifier = Modifier.testTag("save_cash_movement_button")
            ) {
                Text("Guardar", fontWeight = FontWeight.Bold, color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = InkSecondary)
            }
        }
    )
}
