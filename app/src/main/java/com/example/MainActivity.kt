package com.example

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.CashMovementRepository
import com.example.data.DiagnosticRepository
import com.example.data.RepairOrderRepository
import com.example.data.SparePartRepository
import com.example.data.SupplierRepository
import com.example.data.TallerFixDatabase
import com.example.data.TarifarioRepository
import com.example.data.WorkshopTagRepository
import com.example.model.FrequentClient
import com.example.model.PrefilledBudgetQuote
import com.example.model.PrefilledComparatorPart
import com.example.ui.BackupStatusDialog
import com.example.ui.BackupUiState
import com.example.ui.BudgetCalculatorDialog
import com.example.ui.ComparatorScreen
import com.example.ui.DashboardScreen
import com.example.ui.DiagnosticScreen
import com.example.ui.DiagnosticSubTab
import com.example.ui.InventoryScreen
import com.example.ui.InventorySubTab
import com.example.ui.LocalSpotlightRegistry
import com.example.ui.NewOrderScreen
import com.example.ui.OrderDetailScreen
import com.example.ui.ReportsScreen
import com.example.ui.SettingsDialog
import com.example.ui.SpotlightRegistry
import com.example.ui.SpotlightTourOverlay
import com.example.ui.TallerFixViewModel
import com.example.ui.UpdateDialog
import com.example.ui.theme.CobaltContainer
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.TallerFixTheme
import com.example.ui.theme.WorkshopSurface
import com.example.notifications.AlertPreferences
import com.example.notifications.DeliveryAlertNotifier
import com.example.notifications.DeliveryAlertScheduler
import com.example.sync.DataStoreCloudSyncStore
import com.example.sync.PlanLimits
import com.example.sync.ProLockedFeature
import com.example.ui.AccountAndVipDialog
import com.example.ui.AccountVipTab
import com.example.model.GuidedTourCatalog
import com.example.model.GuidedTourMode
import com.example.model.SpotlightTargetId
import com.example.model.WhatsNewNavigationTarget
import com.example.sync.AdminReportsUiState
import com.example.ui.AdminUserReportsDialog
import com.example.ui.WhatsNewDialog
import com.example.updater.GitHubUpdater
import com.example.updater.UpdateState
import com.example.util.BackupManager
import com.example.widget.TallerSummaryWidgetProvider

const val ROUTE_DASHBOARD = "dashboard"
const val ROUTE_INVENTORY = "inventory"
const val ROUTE_COMPARATOR = "comparator"
const val ROUTE_DIAGNOSTIC = "diagnostic"
const val ROUTE_REPORTS = "reports"
const val ROUTE_NEW_ORDER = "new_order"
const val ROUTE_ORDER_DETAIL = "order_detail/{orderId}"
const val ROUTE_ORDER_DIAGNOSTIC = "order_diagnostic/{orderId}"

class MainActivity : ComponentActivity() {
    companion object {
        const val EXTRA_OPEN_ROUTE = "extra_open_route"
    }

    private var pendingRouteFromIntent by mutableStateOf<String?>(null)

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pendingRouteFromIntent = intent.getStringExtra(EXTRA_OPEN_ROUTE)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        pendingRouteFromIntent = intent?.getStringExtra(EXTRA_OPEN_ROUTE)
        DeliveryAlertNotifier.ensureNotificationChannel(applicationContext)
        DeliveryAlertScheduler.scheduleOrCancelFromPreferences(applicationContext)
        TallerSummaryWidgetProvider.refreshAllWidgets(applicationContext)

        val database = TallerFixDatabase.getInstance(applicationContext)
        val sparePartRepository = SparePartRepository(database.sparePartDao())
        val supplierRepository = SupplierRepository(database.supplierDao())
        val diagnosticRepository = DiagnosticRepository(database.diagnosticDao())
        val workshopTagRepository = WorkshopTagRepository(database.workshopTagDao())
        val cashMovementRepository = CashMovementRepository(database.cashMovementDao())
        val tarifarioRepository = TarifarioRepository(database.tarifarioDao())
        val repository = RepairOrderRepository(
            dao = database.repairOrderDao(),
            sparePartDao = database.sparePartDao(),
            database = database,
            onOrdersChanged = { TallerSummaryWidgetProvider.refreshAllWidgets(applicationContext) }
        )
        val viewModelFactory = TallerFixViewModel.Factory(
            repository = repository,
            sparePartRepository = sparePartRepository,
            supplierRepository = supplierRepository,
            diagnosticRepository = diagnosticRepository,
            workshopTagRepository = workshopTagRepository,
            cashMovementRepository = cashMovementRepository,
            tarifarioRepository = tarifarioRepository,
            cloudSyncStore = DataStoreCloudSyncStore(applicationContext)
        )
        val updater = GitHubUpdater()

        setContent {
            TallerFixTheme {
                val context = LocalContext.current
                val navController = rememberNavController()
                val viewModel: TallerFixViewModel = viewModel(factory = viewModelFactory)

                val dashboardState by viewModel.dashboardUiState.collectAsStateWithLifecycle()
                val inventoryState by viewModel.inventoryUiState.collectAsStateWithLifecycle()
                val comparatorState by viewModel.comparatorUiState.collectAsStateWithLifecycle()
                val diagnosticState by viewModel.diagnosticUiState.collectAsStateWithLifecycle()
                val reportsState by viewModel.reportsUiState.collectAsStateWithLifecycle()
                val allSpareParts by viewModel.allSpareParts.collectAsStateWithLifecycle()
                val tarifarioItems by viewModel.tarifarioItems.collectAsStateWithLifecycle()
                val frequentClients by viewModel.frequentClients.collectAsStateWithLifecycle()
                val workshopTags by viewModel.workshopTags.collectAsStateWithLifecycle()
                val updateState by viewModel.updateState.collectAsStateWithLifecycle()
                val backupState by viewModel.backupState.collectAsStateWithLifecycle()
                val alertSettings by viewModel.alertSettings.collectAsStateWithLifecycle()
                val alertTestFeedback by viewModel.alertTestFeedback.collectAsStateWithLifecycle()
                val cloudSyncConfig by viewModel.cloudSyncConfig.collectAsStateWithLifecycle()
                val cloudSyncState by viewModel.cloudSyncState.collectAsStateWithLifecycle()
                val activeOrdersCount by viewModel.activeOrdersCount.collectAsStateWithLifecycle()
                val authSession by viewModel.authSession.collectAsStateWithLifecycle()
                val vipLicense by viewModel.vipLicense.collectAsStateWithLifecycle()
                val vipTrial by viewModel.vipTrial.collectAsStateWithLifecycle()
                val deviceId by viewModel.deviceId.collectAsStateWithLifecycle()
                val isTesterBetaMode by viewModel.isTesterBetaMode.collectAsStateWithLifecycle()
                val isVipActive by viewModel.isVipActive.collectAsStateWithLifecycle()
                val authUiState by viewModel.authUiState.collectAsStateWithLifecycle()
                val licenseUiState by viewModel.licenseUiState.collectAsStateWithLifecycle()
                val adminLicenseGenState by viewModel.adminLicenseGenState.collectAsStateWithLifecycle()
                val whatsNewNotes by viewModel.whatsNewNotes.collectAsStateWithLifecycle()
                val reportSubmitState by viewModel.reportSubmitState.collectAsStateWithLifecycle()
                val adminReportsState by viewModel.adminReportsState.collectAsStateWithLifecycle()
                val geminiPhotoApiKey by viewModel.geminiPhotoApiKey.collectAsStateWithLifecycle()
                val aiIdentifyState by viewModel.aiModelSearchState.collectAsStateWithLifecycle()
                val aiEngineSettings by viewModel.aiEngineSettings.collectAsStateWithLifecycle()
                val offlineDownloadState by viewModel.offlineDownloadState.collectAsStateWithLifecycle()
                val ollamaTestState by viewModel.ollamaTestState.collectAsStateWithLifecycle()
                val ollamaInstalledModels by viewModel.ollamaInstalledModels.collectAsStateWithLifecycle()
                val aiChatMessages by viewModel.aiChatMessages.collectAsStateWithLifecycle()
                val aiChatReplyState by viewModel.aiChatReplyState.collectAsStateWithLifecycle()
                val aiWhatsAppQuoteState by viewModel.aiWhatsAppQuoteState.collectAsStateWithLifecycle()
                val aiWhatsAppQuoteDraftText by viewModel.aiWhatsAppQuoteDraftText.collectAsStateWithLifecycle()

                var hasNotificationPermission by remember {
                    mutableStateOf(DeliveryAlertNotifier.hasNotificationPermission(context))
                }
                var pendingManualAlertTestAfterGrant by remember { mutableStateOf(false) }

                val alertPrefs = remember(context) { AlertPreferences(context) }
                val spotlightRegistry = remember { SpotlightRegistry() }
                var activeTourMode by remember {
                    mutableStateOf<GuidedTourMode?>(
                        if (!alertPrefs.isTutorialCompleted()) GuidedTourMode.FULL_APP else null
                    )
                }
                var activeTourSteps by remember {
                    mutableStateOf(
                        if (!alertPrefs.isTutorialCompleted()) GuidedTourCatalog.fullTourSteps else emptyList()
                    )
                }
                var activeTourIndex by remember { mutableIntStateOf(0) }
                var tourDashboardScrollTrigger by remember { mutableIntStateOf(0) }
                var tourInventorySubTab by remember { mutableStateOf<InventorySubTab?>(null) }
                var tourInventorySubTabTrigger by remember { mutableIntStateOf(0) }
                var tourDiagnosticHardwareTrigger by remember { mutableIntStateOf(0) }
                var tourDiagnosticSubTab by remember { mutableStateOf<DiagnosticSubTab?>(null) }
                var tourDiagnosticSubTabTrigger by remember { mutableIntStateOf(0) }
                var tourReportsCashflowTrigger by remember { mutableIntStateOf(0) }
                var tourNewOrderSignatureTrigger by remember { mutableIntStateOf(0) }
                var tourOrderDetailTrackingTrigger by remember { mutableIntStateOf(0) }
                var pendingOrderDiagnosticSubTab by remember { mutableStateOf(DiagnosticSubTab.GUIDES) }

                var showUpdateDialog by remember { mutableStateOf(false) }
                var showSettingsDialog by remember { mutableStateOf(false) }
                var showAccountVipDialog by remember { mutableStateOf(false) }
                var accountVipInitialTab by remember { mutableStateOf(AccountVipTab.ACCOUNT) }
                var lockedFeaturePrompt by remember { mutableStateOf<ProLockedFeature?>(null) }
                var recentlySavedOrderCode by remember { mutableStateOf<String?>(null) }
                var pendingPrefilledPart by remember { mutableStateOf<PrefilledComparatorPart?>(null) }
                var pendingPrefilledClient by remember { mutableStateOf<FrequentClient?>(null) }
                var pendingPrefilledBudgetQuote by remember { mutableStateOf<PrefilledBudgetQuote?>(null) }
                var pendingPrefilledDeviceModel by remember { mutableStateOf<String?>(null) }
                var showBudgetCalculatorDialog by remember { mutableStateOf(false) }

                val resolvedTourSteps = remember(activeTourSteps, dashboardState.orders.isEmpty()) {
                    val hasOrders = dashboardState.orders.isNotEmpty()
                    activeTourSteps.map { step ->
                        if (step.openOrderDetailIfAvailable && !hasOrders) {
                            step.copy(spotlightTarget = SpotlightTargetId.DASHBOARD_SEARCH_AND_FILTERS)
                        } else {
                            step
                        }
                    }
                }

                val startSpotlightTour: (GuidedTourMode) -> Unit = { mode ->
                    showSettingsDialog = false
                    showAccountVipDialog = false
                    showBudgetCalculatorDialog = false
                    showUpdateDialog = false
                    activeTourSteps = if (mode == GuidedTourMode.FULL_APP) {
                        GuidedTourCatalog.fullTourSteps
                    } else {
                        GuidedTourCatalog.whatsNewTourSteps
                    }
                    activeTourIndex = 0
                    activeTourMode = mode
                }

                val finishOrSkipTour: () -> Unit = {
                    if (activeTourMode == GuidedTourMode.FULL_APP) {
                        alertPrefs.setTutorialCompleted(true)
                    }
                    viewModel.markWhatsNewSeen()
                    activeTourMode = null
                    activeTourSteps = emptyList()
                    activeTourIndex = 0
                    navController.navigate(ROUTE_DASHBOARD) {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }

                LaunchedEffect(activeTourMode, activeTourIndex) {
                    val mode = activeTourMode ?: return@LaunchedEffect
                    if (resolvedTourSteps.isEmpty()) return@LaunchedEffect
                    val currentStep = resolvedTourSteps[activeTourIndex.coerceIn(0, resolvedTourSteps.lastIndex)]
                    if (currentStep.openNewOrderForTour) {
                        navController.navigate(ROUTE_NEW_ORDER) {
                            popUpTo(ROUTE_DASHBOARD) { inclusive = false }
                            launchSingleTop = true
                        }
                        tourNewOrderSignatureTrigger += 1
                    } else if (currentStep.openOrderDetailIfAvailable) {
                        val firstOrder = dashboardState.orders.firstOrNull()
                        if (firstOrder != null) {
                            navController.navigate("order_detail/${firstOrder.id}") {
                                popUpTo(ROUTE_DASHBOARD) { inclusive = false }
                                launchSingleTop = true
                            }
                            tourOrderDetailTrackingTrigger += 1
                        } else {
                            navController.navigate(ROUTE_DASHBOARD) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                            tourDashboardScrollTrigger += 1
                        }
                    } else {
                        when (currentStep.screenTarget) {
                            WhatsNewNavigationTarget.ORDERS -> {
                                navController.navigate(ROUTE_DASHBOARD) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                                tourDashboardScrollTrigger += 1
                            }
                            WhatsNewNavigationTarget.INVENTORY -> {
                                tourInventorySubTab = if (currentStep.inventorySubTab == "TARIFARIO") {
                                    InventorySubTab.TARIFARIO
                                } else {
                                    InventorySubTab.STOCK
                                }
                                tourInventorySubTabTrigger += 1
                                navController.navigate(ROUTE_INVENTORY) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                            WhatsNewNavigationTarget.DIAGNOSTIC -> {
                                when (currentStep.diagnosticSubTab) {
                                    "AI_ASSISTANT" -> {
                                        tourDiagnosticSubTab = DiagnosticSubTab.AI_ASSISTANT
                                        tourDiagnosticSubTabTrigger += 1
                                    }
                                    "MODEL_IDENTIFIER" -> {
                                        tourDiagnosticSubTab = DiagnosticSubTab.MODEL_IDENTIFIER
                                        tourDiagnosticSubTabTrigger += 1
                                    }
                                    "CODES_IMEI" -> {
                                        tourDiagnosticSubTab = DiagnosticSubTab.CODES_IMEI
                                        tourDiagnosticSubTabTrigger += 1
                                    }
                                    "FRP" -> {
                                        tourDiagnosticSubTab = DiagnosticSubTab.FRP
                                        tourDiagnosticSubTabTrigger += 1
                                    }
                                    else -> {
                                        tourDiagnosticHardwareTrigger += 1
                                    }
                                }
                                navController.navigate(ROUTE_DIAGNOSTIC) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                            WhatsNewNavigationTarget.REPORTS -> {
                                if (currentStep.reportsSubTab == "CASHFLOW") {
                                    tourReportsCashflowTrigger += 1
                                }
                                navController.navigate(ROUTE_REPORTS) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                            else -> {
                                navController.navigate(ROUTE_DASHBOARD) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                    }
                    // Reference mode to satisfy lint cleanly
                    @Suppress("UNUSED_EXPRESSION")
                    mode
                }

                val openAccountVipModal: (AccountVipTab, ProLockedFeature?) -> Unit = { tab, feature ->
                    viewModel.resetAccountAndLicenseFeedback()
                    accountVipInitialTab = tab
                    lockedFeaturePrompt = feature
                    showAccountVipDialog = true
                }

                val navigateFromWhatsNew: (WhatsNewNavigationTarget) -> Unit = { target ->
                    viewModel.dismissWhatsNew(markAsSeen = true)
                    when (target) {
                        WhatsNewNavigationTarget.ORDERS -> {
                            navController.navigate(ROUTE_DASHBOARD) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                        WhatsNewNavigationTarget.INVENTORY -> {
                            navController.navigate(ROUTE_INVENTORY) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                        WhatsNewNavigationTarget.COMPARATOR -> {
                            navController.navigate(ROUTE_COMPARATOR) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                        WhatsNewNavigationTarget.DIAGNOSTIC -> {
                            tourDiagnosticSubTab = DiagnosticSubTab.AI_ASSISTANT
                            tourDiagnosticSubTabTrigger += 1
                            navController.navigate(ROUTE_DIAGNOSTIC) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                        WhatsNewNavigationTarget.REPORTS -> {
                            navController.navigate(ROUTE_REPORTS) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                        WhatsNewNavigationTarget.SETTINGS_ADMIN,
                        WhatsNewNavigationTarget.SETTINGS_FEEDBACK -> {
                            showSettingsDialog = true
                        }
                        WhatsNewNavigationTarget.ACCOUNT_VIP -> {
                            openAccountVipModal(
                                if (authSession.isLoggedIn) AccountVipTab.VIP else AccountVipTab.ACCOUNT,
                                null
                            )
                        }
                    }
                }

                val navigateToNewOrderOrVip: () -> Unit = {
                    if (PlanLimits.canCreateOrder(activeOrdersCount, isVipActive)) {
                        navController.navigate(ROUTE_NEW_ORDER) {
                            launchSingleTop = true
                        }
                    } else {
                        pendingPrefilledPart = null
                        pendingPrefilledClient = null
                        pendingPrefilledBudgetQuote = null
                        pendingPrefilledDeviceModel = null
                        openAccountVipModal(AccountVipTab.VIP, ProLockedFeature.UNLIMITED_ORDERS)
                    }
                }

                val exportBackupLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.CreateDocument("application/json")
                ) { uri ->
                    if (uri != null) {
                        viewModel.exportBackupToUri(context, uri)
                    }
                }

                val restoreBackupLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.OpenDocument()
                ) { uri ->
                    if (uri != null) {
                        viewModel.loadBackupFromUri(context, uri)
                    }
                }

                val pickOfflineModelLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.OpenDocument()
                ) { uri ->
                    if (uri != null) {
                        viewModel.importOfflineModelFromUri(context, uri)
                    }
                }

                val installPermissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.StartActivityForResult()
                ) {
                    viewModel.refreshInstallPermissionState(context)
                    val current = viewModel.updateState.value
                    if (current is UpdateState.ReadyToInstall) {
                        runCatching {
                            startActivity(updater.createInstallApkIntent(context, current.apkFile))
                        }.onFailure { err ->
                            Toast.makeText(
                                context,
                                "No se pudo abrir el instalador: ${err.localizedMessage}",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                }

                val notificationPermissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestPermission()
                ) { granted ->
                    hasNotificationPermission = granted ||
                        DeliveryAlertNotifier.hasNotificationPermission(context)
                    if (pendingManualAlertTestAfterGrant) {
                        pendingManualAlertTestAfterGrant = false
                        if (hasNotificationPermission) {
                            viewModel.testDeliveryAlertsNow(context)
                        } else {
                            Toast.makeText(
                                context,
                                "Permiso de notificaciones denegado. Actívalo en Ajustes del sistema.",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                }

                LaunchedEffect(Unit) {
                    viewModel.loadAlertSettings(context)
                    viewModel.evaluateWhatsNewOnStartup(alertPrefs.isTutorialCompleted())
                    hasNotificationPermission = DeliveryAlertNotifier.hasNotificationPermission(context)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotificationPermission) {
                        val prefs = AlertPreferences(context)
                        if (!prefs.hasAskedNotificationPermission()) {
                            prefs.markAskedNotificationPermission()
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    }
                }

                LaunchedEffect(pendingRouteFromIntent, activeOrdersCount, isVipActive) {
                    val target = pendingRouteFromIntent
                    if (!target.isNullOrBlank()) {
                        pendingRouteFromIntent = null
                        intent?.removeExtra(EXTRA_OPEN_ROUTE)
                        when (target) {
                            ROUTE_NEW_ORDER -> {
                                navigateToNewOrderOrVip()
                            }
                            ROUTE_DASHBOARD -> {
                                navController.popBackStack(ROUTE_DASHBOARD, inclusive = false)
                            }
                        }
                    }
                }

                if (showSettingsDialog) {
                    SettingsDialog(
                        totalOrdersCount = dashboardState.totalOrdersCount,
                        alertSettings = alertSettings,
                        hasNotificationPermission = hasNotificationPermission,
                        alertTestFeedback = alertTestFeedback,
                        cloudSyncConfig = cloudSyncConfig,
                        cloudSyncState = cloudSyncState,
                        authSession = authSession,
                        vipLicense = vipLicense,
                        vipTrial = vipTrial,
                        isTesterBetaMode = isTesterBetaMode,
                        deviceId = deviceId,
                        adminLicenseGenState = adminLicenseGenState,
                        onGenerateAdminLicense = { planType, url, key, tallerId ->
                            viewModel.generateAdminVipLicense(planType, url, key, tallerId)
                        },
                        onResetAdminLicenseGenState = viewModel::resetAdminLicenseGenState,
                        onOpenAccountVip = openAccountVipModal,
                        onSaveVipPurchaseUrl = viewModel::saveVipPurchaseUrl,
                        onSaveCloudConfig = viewModel::saveCloudSyncConfig,
                        onTestAndSyncNow = { url, key, tallerId ->
                            viewModel.testAndSyncNow(url, key, tallerId)
                        },
                        onToggleTesterBetaMode = viewModel::setTesterBetaMode,
                        onToggleAlertsEnabled = { enabled ->
                            viewModel.updateAlertSchedule(
                                context = context,
                                enabled = enabled,
                                hour = alertSettings.hour,
                                minute = alertSettings.minute
                            )
                        },
                        onChangeAlertTime = { hour, minute ->
                            viewModel.updateAlertSchedule(
                                context = context,
                                enabled = alertSettings.enabled,
                                hour = hour,
                                minute = minute
                            )
                        },
                        onRequestNotificationPermission = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        },
                        onTestAlertNow = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                !DeliveryAlertNotifier.hasNotificationPermission(context)
                            ) {
                                pendingManualAlertTestAfterGrant = true
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                viewModel.testDeliveryAlertsNow(context)
                            }
                        },
                        onDismiss = {
                            showSettingsDialog = false
                            viewModel.clearAlertTestFeedback()
                        },
                        onExportBackup = {
                            showSettingsDialog = false
                            viewModel.clearAlertTestFeedback()
                            exportBackupLauncher.launch(BackupManager.suggestedFileName())
                        },
                        onRestoreBackup = {
                            showSettingsDialog = false
                            viewModel.clearAlertTestFeedback()
                            restoreBackupLauncher.launch(
                                arrayOf("application/json", "text/plain", "*/*")
                            )
                        },
                        onOpenTutorial = {
                            viewModel.clearAlertTestFeedback()
                            startSpotlightTour(GuidedTourMode.FULL_APP)
                        },
                        onOpenWhatsNew = {
                            showSettingsDialog = false
                            viewModel.clearAlertTestFeedback()
                            viewModel.openWhatsNewManually()
                        },
                        reportSubmitState = reportSubmitState,
                        onSubmitProblemReport = { category, msg, url, key, tallerId ->
                            viewModel.submitProblemReport(
                                category = category,
                                message = msg,
                                supabaseUrl = url,
                                supabaseAnonKey = key,
                                tallerId = tallerId
                            )
                        },
                        onResetReportSubmitState = viewModel::resetReportSubmitState,
                        onOpenAdminUserReports = { url, key, tallerId ->
                            viewModel.fetchAdminProblemReports(
                                supabaseUrl = url,
                                supabaseAnonKey = key,
                                tallerId = tallerId
                            )
                        },
                        geminiPhotoApiKey = geminiPhotoApiKey,
                        onSaveGeminiPhotoApiKey = viewModel::saveGeminiPhotoApiKey,
                        aiEngineSettings = aiEngineSettings,
                        offlineDownloadState = offlineDownloadState,
                        ollamaTestState = ollamaTestState,
                        ollamaInstalledModels = ollamaInstalledModels,
                        onSelectAiEngineMode = viewModel::saveAiEngineMode,
                        onSaveOfflineDownloadUrl = viewModel::saveOfflineDownloadUrl,
                        onStartOfflineModelDownload = { url, fileName ->
                            viewModel.startOfflineModelDownload(context, url, fileName)
                        },
                        onCancelOfflineModelDownload = viewModel::cancelOfflineModelDownload,
                        onPickOfflineModelFile = {
                            pickOfflineModelLauncher.launch(arrayOf("*/*"))
                        },
                        onDeleteOfflineModel = { viewModel.deleteOfflineModel(context) },
                        onTestOllamaConnection = viewModel::testOllamaConnection,
                        onSelectOllamaModel = viewModel::selectOllamaModel,
                        onCheckUpdates = {
                            showSettingsDialog = false
                            viewModel.clearAlertTestFeedback()
                            showUpdateDialog = true
                            viewModel.checkForUpdates()
                        }
                    )
                }

                if (adminReportsState !is AdminReportsUiState.Idle) {
                    AdminUserReportsDialog(
                        state = adminReportsState,
                        onRefresh = { viewModel.fetchAdminProblemReports() },
                        onDismiss = viewModel::resetAdminReportsState
                    )
                }

                if (showAccountVipDialog) {
                    AccountAndVipDialog(
                        initialTab = accountVipInitialTab,
                        lockedFeaturePrompt = lockedFeaturePrompt,
                        activeOrdersCount = activeOrdersCount,
                        cloudSyncConfig = cloudSyncConfig,
                        authSession = authSession,
                        vipLicense = vipLicense,
                        vipTrial = vipTrial,
                        isTesterBetaMode = isTesterBetaMode,
                        authUiState = authUiState,
                        licenseUiState = licenseUiState,
                        cloudSyncState = cloudSyncState,
                        onSignUp = viewModel::signUpAccount,
                        onSignIn = viewModel::signInAccount,
                        onSignOut = viewModel::signOutAccount,
                        onSyncNow = {
                            viewModel.testAndSyncNow(
                                cloudSyncConfig.supabaseUrl,
                                cloudSyncConfig.supabaseAnonKey,
                                cloudSyncConfig.tallerId
                            )
                        },
                        onActivateLicense = viewModel::activateVipLicense,
                        onRefreshLinkedLicense = viewModel::refreshLinkedVipLicense,
                        onDismiss = {
                            showAccountVipDialog = false
                            lockedFeaturePrompt = null
                        }
                    )
                }

                val currentWhatsNew = whatsNewNotes
                if (currentWhatsNew != null && activeTourMode == null) {
                    WhatsNewDialog(
                        notes = currentWhatsNew,
                        onNavigateToTarget = navigateFromWhatsNew,
                        onStartQuickTour = {
                            viewModel.dismissWhatsNew(markAsSeen = true)
                            startSpotlightTour(GuidedTourMode.WHATS_NEW)
                        },
                        onDismiss = {
                            viewModel.dismissWhatsNew(markAsSeen = true)
                        }
                    )
                }

                if (backupState !is BackupUiState.Idle) {
                    val pendingBackup = backupState as? BackupUiState.RestoreConfirmPending
                    BackupStatusDialog(
                        backupState = backupState,
                        onDismiss = { viewModel.resetBackupState() },
                        onShareExportedFile = { uri ->
                            BackupManager.shareBackupUri(context, uri).onFailure { err ->
                                Toast.makeText(
                                    context,
                                    "No se pudo compartir: ${err.localizedMessage}",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        },
                        onConfirmRestore = { orders, spareParts, mode ->
                            viewModel.confirmRestore(
                                orders = orders,
                                spareParts = spareParts,
                                mode = mode,
                                workshopTags = pendingBackup?.workshopTags.orEmpty(),
                                cashMovements = pendingBackup?.cashMovements.orEmpty()
                            )
                        }
                    )
                }

                if (showBudgetCalculatorDialog) {
                    BudgetCalculatorDialog(
                        onCreateOrderFromQuote = { quote ->
                            showBudgetCalculatorDialog = false
                            if (PlanLimits.canCreateOrder(activeOrdersCount, isVipActive)) {
                                pendingPrefilledBudgetQuote = quote
                                navController.navigate(ROUTE_NEW_ORDER) {
                                    launchSingleTop = true
                                }
                            } else {
                                openAccountVipModal(AccountVipTab.VIP, ProLockedFeature.UNLIMITED_ORDERS)
                            }
                        },
                        onDismiss = { showBudgetCalculatorDialog = false }
                    )
                }

                if (showUpdateDialog) {
                    UpdateDialog(
                        updateState = updateState,
                        onDismiss = {
                            showUpdateDialog = false
                            if (updateState !is UpdateState.Downloading) {
                                viewModel.resetUpdateState()
                            }
                        },
                        onCheckUpdates = { viewModel.checkForUpdates() },
                        onDownloadUpdate = { release ->
                            viewModel.downloadAndPrepareInstall(context, release)
                        },
                        onRequestInstallPermission = {
                            installPermissionLauncher.launch(
                                updater.createUnknownSourcesSettingsIntent(context)
                            )
                        },
                        onInstallApk = { apkFile ->
                            if (updater.canRequestPackageInstalls(context)) {
                                runCatching {
                                    startActivity(updater.createInstallApkIntent(context, apkFile))
                                }.onFailure { err ->
                                    Toast.makeText(
                                        context,
                                        "No se pudo lanzar el instalador: ${err.localizedMessage}",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            } else {
                                installPermissionLauncher.launch(
                                    updater.createUnknownSourcesSettingsIntent(context)
                                )
                            }
                        }
                    )
                }

                CompositionLocalProvider(LocalSpotlightRegistry provides spotlightRegistry) {
                    Box(modifier = Modifier.fillMaxSize()) {
                NavHost(
                    navController = navController,
                    startDestination = ROUTE_DASHBOARD
                ) {
                    composable(ROUTE_DASHBOARD) {
                        DashboardScreen(
                            uiState = dashboardState,
                            activeOrdersCount = activeOrdersCount,
                            isLoggedIn = authSession.isLoggedIn,
                            isVipActive = isVipActive,
                            authEmail = authSession.email,
                            onOpenAccountVipClick = {
                                openAccountVipModal(
                                    if (authSession.isLoggedIn) AccountVipTab.VIP else AccountVipTab.ACCOUNT,
                                    null
                                )
                            },
                            onSearchQueryChange = viewModel::onSearchQueryChanged,
                            onFilterSelect = viewModel::onFilterSelected,
                            onNewOrderClick = navigateToNewOrderOrVip,
                            onOrderClick = { orderId ->
                                recentlySavedOrderCode = null
                                navController.navigate("order_detail/$orderId")
                            },
                            onOpenUpdatesClick = {
                                showUpdateDialog = true
                                viewModel.checkForUpdates()
                            },
                            onOpenSettingsClick = {
                                showSettingsDialog = true
                            },
                            onOpenBudgetCalculatorClick = {
                                showBudgetCalculatorDialog = true
                            },
                            tourScrollTopTrigger = tourDashboardScrollTrigger,
                            bottomBar = {
                                TallerFixBottomBar(
                                    selectedRoute = ROUTE_DASHBOARD,
                                    isVipActive = isVipActive,
                                    onNavigate = { targetRoute ->
                                        if (targetRoute != ROUTE_DASHBOARD) {
                                            navController.navigate(targetRoute) {
                                                popUpTo(navController.graph.findStartDestination().id) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                    }
                                )
                            }
                        )
                    }

                    composable(ROUTE_INVENTORY) {
                        InventoryScreen(
                            uiState = inventoryState,
                            onSearchQueryChange = viewModel::onInventorySearchQueryChanged,
                            onSaveSparePart = { id, name, model, stock, unitCost ->
                                viewModel.saveSparePart(
                                    id = id,
                                    name = name,
                                    compatibleModel = model,
                                    stockQuantity = stock,
                                    unitCost = unitCost
                                )
                            },
                            onAdjustStock = viewModel::adjustSparePartStock,
                            onDeleteSparePart = viewModel::deleteSparePart,
                            tarifarioItems = tarifarioItems,
                            onSaveTarifarioItem = { id, name, category, price ->
                                viewModel.saveTarifarioItem(
                                    id = id,
                                    name = name,
                                    category = category,
                                    price = price
                                )
                            },
                            onDeleteTarifarioItem = viewModel::deleteTarifarioItem,
                            onApplyTarifarioBulkPercent = { percent, roundToHundreds, onDone ->
                                viewModel.applyTarifarioBulkPercentage(
                                    percent = percent,
                                    roundToHundreds = roundToHundreds,
                                    onComplete = onDone
                                )
                            },
                            onOpenUpdatesClick = {
                                showUpdateDialog = true
                                viewModel.checkForUpdates()
                            },
                            onOpenSettingsClick = {
                                showSettingsDialog = true
                            },
                            isLoggedIn = authSession.isLoggedIn,
                            isVipActive = isVipActive,
                            onOpenAccountVipClick = {
                                openAccountVipModal(
                                    if (authSession.isLoggedIn) AccountVipTab.VIP else AccountVipTab.ACCOUNT,
                                    null
                                )
                            },
                            tourSubTab = tourInventorySubTab,
                            tourSubTabTrigger = tourInventorySubTabTrigger,
                            bottomBar = {
                                TallerFixBottomBar(
                                    selectedRoute = ROUTE_INVENTORY,
                                    isVipActive = isVipActive,
                                    onNavigate = { targetRoute ->
                                        if (targetRoute != ROUTE_INVENTORY) {
                                            navController.navigate(targetRoute) {
                                                popUpTo(navController.graph.findStartDestination().id) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                    }
                                )
                            }
                        )
                    }

                    composable(ROUTE_COMPARATOR) {
                        ComparatorScreen(
                            uiState = comparatorState,
                            onQueryChange = viewModel::onComparatorQueryChanged,
                            onSearchSubmit = {
                                if (isVipActive) {
                                    viewModel.searchSparePartsAcrossSuppliers(context)
                                } else {
                                    openAccountVipModal(AccountVipTab.VIP, ProLockedFeature.WEB_COMPARATOR)
                                }
                            },
                            onSortSelect = viewModel::onComparatorSortSelected,
                            onToggleFilter = viewModel::onComparatorFilterToggled,
                            onToggleSupplierEnabled = viewModel::toggleSupplierEnabled,
                            onAddSupplier = viewModel::addSupplier,
                            onDeleteSupplier = viewModel::deleteSupplier,
                            onRestoreDefaultSuppliers = viewModel::restoreDefaultSuppliers,
                            onUseInNewOrder = { selectedPart ->
                                if (PlanLimits.canCreateOrder(activeOrdersCount, isVipActive)) {
                                    pendingPrefilledPart = PrefilledComparatorPart(
                                        description = "${selectedPart.title} (${selectedPart.supplierName})",
                                        cost = selectedPart.price,
                                        queryHint = comparatorState.lastSearchedQuery
                                    )
                                    navController.navigate(ROUTE_NEW_ORDER)
                                } else {
                                    openAccountVipModal(AccountVipTab.VIP, ProLockedFeature.UNLIMITED_ORDERS)
                                }
                            },
                            onAddResultToInventory = { name, model, stock, unitCost ->
                                viewModel.saveSparePart(
                                    id = 0L,
                                    name = name,
                                    compatibleModel = model,
                                    stockQuantity = stock,
                                    unitCost = unitCost
                                )
                            },
                            onOpenUpdatesClick = {
                                showUpdateDialog = true
                                viewModel.checkForUpdates()
                            },
                            onOpenSettingsClick = {
                                showSettingsDialog = true
                            },
                            isLoggedIn = authSession.isLoggedIn,
                            isVipActive = isVipActive,
                            onOpenAccountVipClick = {
                                openAccountVipModal(AccountVipTab.VIP, ProLockedFeature.WEB_COMPARATOR)
                            },
                            bottomBar = {
                                TallerFixBottomBar(
                                    selectedRoute = ROUTE_COMPARATOR,
                                    isVipActive = isVipActive,
                                    onNavigate = { targetRoute ->
                                        if (targetRoute != ROUTE_COMPARATOR) {
                                            navController.navigate(targetRoute) {
                                                popUpTo(navController.graph.findStartDestination().id) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                    }
                                )
                            }
                        )
                    }

                    composable(ROUTE_DIAGNOSTIC) {
                        LaunchedEffect(Unit) {
                            viewModel.openDiagnosticAssistant(null)
                        }
                        DiagnosticScreen(
                            uiState = diagnosticState,
                            isOrderContext = false,
                            onSelectCategory = viewModel::selectDiagnosticCategory,
                            onToggleStep = viewModel::toggleDiagnosticStep,
                            onResetChecklist = viewModel::resetDiagnosticChecklist,
                            onSaveTip = viewModel::saveTechnicianTip,
                            onDeleteTip = viewModel::deleteTechnicianTip,
                            frequentClients = frequentClients,
                            orders = dashboardState.orders,
                            onOpenUpdatesClick = {
                                showUpdateDialog = true
                                viewModel.checkForUpdates()
                            },
                            onOpenSettingsClick = {
                                showSettingsDialog = true
                            },
                            isLoggedIn = authSession.isLoggedIn,
                            isVipActive = isVipActive,
                            onOpenAccountVipClick = {
                                openAccountVipModal(
                                    if (authSession.isLoggedIn) AccountVipTab.VIP else AccountVipTab.ACCOUNT,
                                    null
                                )
                            },
                            geminiApiKey = geminiPhotoApiKey,
                            aiIdentifyState = aiIdentifyState,
                            onAnalyzeModelPhoto = { ctx, uri -> viewModel.identifyDeviceModelFromPhoto(ctx, uri) },
                            onResetAiModelSearch = viewModel::resetAiModelSearch,
                            onUseModelInNewOrder = { selectedModel ->
                                if (PlanLimits.canCreateOrder(activeOrdersCount, isVipActive)) {
                                    pendingPrefilledDeviceModel = selectedModel
                                    navController.navigate(ROUTE_NEW_ORDER) {
                                        launchSingleTop = true
                                    }
                                } else {
                                    openAccountVipModal(AccountVipTab.VIP, ProLockedFeature.UNLIMITED_ORDERS)
                                }
                            },
                            aiEngineSettings = aiEngineSettings,
                            aiChatMessages = aiChatMessages,
                            aiChatReplyState = aiChatReplyState,
                            aiQuoteState = aiWhatsAppQuoteState,
                            aiQuoteDraftText = aiWhatsAppQuoteDraftText,
                            onSendAiDiagnosticQuestion = viewModel::sendAiDiagnosticQuestion,
                            onClearAiChat = viewModel::clearAiDiagnosticChat,
                            onGenerateAiWhatsAppQuote = viewModel::generateWhatsAppQuoteDraft,
                            onApplyInstantWhatsAppQuoteTemplate = viewModel::applyInstantWhatsAppQuoteTemplate,
                            onUpdateAiQuoteDraftText = viewModel::updateWhatsAppQuoteDraftText,
                            tourFocusHardwareTrigger = tourDiagnosticHardwareTrigger,
                            tourSubTab = tourDiagnosticSubTab,
                            tourSubTabTrigger = tourDiagnosticSubTabTrigger,
                            bottomBar = {
                                TallerFixBottomBar(
                                    selectedRoute = ROUTE_DIAGNOSTIC,
                                    isVipActive = isVipActive,
                                    onNavigate = { targetRoute ->
                                        if (targetRoute != ROUTE_DIAGNOSTIC) {
                                            navController.navigate(targetRoute) {
                                                popUpTo(navController.graph.findStartDestination().id) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                    }
                                )
                            }
                        )
                    }

                    composable(ROUTE_REPORTS) {
                        ReportsScreen(
                            monthlySummary = reportsState.monthlySummary,
                            cashSummary = reportsState.cashSummary,
                            selectedDayMillis = reportsState.selectedDayMillis,
                            onShiftMonth = viewModel::shiftReportMonth,
                            onResetToCurrentPeriod = viewModel::resetReportPeriodToNow,
                            onCashFilterModeChange = viewModel::setCashFilterMode,
                            onSelectCashDay = viewModel::selectCashDay,
                            onAddCashMovement = viewModel::addCashMovement,
                            onDeleteCashMovement = viewModel::deleteCashMovement,
                            onOpenUpdatesClick = {
                                showUpdateDialog = true
                                viewModel.checkForUpdates()
                            },
                            onOpenSettingsClick = {
                                showSettingsDialog = true
                            },
                            onOpenBudgetCalculatorClick = {
                                showBudgetCalculatorDialog = true
                            },
                            isLoggedIn = authSession.isLoggedIn,
                            isVipActive = isVipActive,
                            onOpenAccountVipClick = { lockedFeature ->
                                openAccountVipModal(
                                    AccountVipTab.VIP,
                                    lockedFeature ?: ProLockedFeature.MONTHLY_REPORTS
                                )
                            },
                            tourForceCashflowTrigger = tourReportsCashflowTrigger,
                            bottomBar = {
                                TallerFixBottomBar(
                                    selectedRoute = ROUTE_REPORTS,
                                    isVipActive = isVipActive,
                                    onNavigate = { targetRoute ->
                                        if (targetRoute != ROUTE_REPORTS) {
                                            navController.navigate(targetRoute) {
                                                popUpTo(navController.graph.findStartDestination().id) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                    }
                                )
                            }
                        )
                    }

                    composable(ROUTE_NEW_ORDER) {
                        NewOrderScreen(
                            spareParts = allSpareParts,
                            tarifarioItems = tarifarioItems,
                            frequentClients = frequentClients,
                            workshopTags = workshopTags,
                            onCreateTag = viewModel::createWorkshopTag,
                            onDeleteTag = viewModel::deleteWorkshopTag,
                            prefilledClient = pendingPrefilledClient,
                            onConsumePrefilledClient = { pendingPrefilledClient = null },
                            prefilledPart = pendingPrefilledPart,
                            onConsumePrefilledPart = { pendingPrefilledPart = null },
                            prefilledBudgetQuote = pendingPrefilledBudgetQuote,
                            onConsumePrefilledBudgetQuote = { pendingPrefilledBudgetQuote = null },
                            prefilledDeviceModel = pendingPrefilledDeviceModel,
                            onConsumePrefilledDeviceModel = { pendingPrefilledDeviceModel = null },
                            geminiApiKey = geminiPhotoApiKey,
                            aiIdentifyState = aiIdentifyState,
                            onAnalyzeModelPhoto = { ctx, uri -> viewModel.identifyDeviceModelFromPhoto(ctx, uri) },
                            onResetAiModelSearch = viewModel::resetAiModelSearch,
                            onOpenSettingsClick = { showSettingsDialog = true },
                            generateUniqueCode = { viewModel.generateUniqueOrderCode() },
                            onSaveOrder = { orderCode, createdAt, clientName, clientPhone, deviceModel, reportedIssue, deliveryMillis, budget, partCost, receptionCheck, unlockPin, unlockPattern, photoPaths, sparePartId, sparePartName, labels, paymentStatus, advancePaymentAmount, ownershipDeclared, clientSignatureBase64 ->
                                viewModel.createOrder(
                                    orderCode = orderCode,
                                    createdAtMillis = createdAt,
                                    clientName = clientName,
                                    clientPhone = clientPhone,
                                    deviceModel = deviceModel,
                                    reportedIssue = reportedIssue,
                                    estimatedDeliveryMillis = deliveryMillis,
                                    estimatedBudget = budget,
                                    internalPartCost = partCost,
                                    receptionCheck = receptionCheck,
                                    unlockPinOrPassword = unlockPin,
                                    unlockPattern = unlockPattern,
                                    photoPaths = photoPaths,
                                    usedSparePartId = sparePartId,
                                    usedSparePartName = sparePartName,
                                    labels = labels,
                                    paymentStatus = paymentStatus,
                                    advancePaymentAmount = advancePaymentAmount,
                                    ownershipDeclared = ownershipDeclared,
                                    clientSignatureBase64 = clientSignatureBase64
                                ) { newOrderId ->
                                    recentlySavedOrderCode = orderCode
                                    navController.navigate("order_detail/$newOrderId") {
                                        popUpTo(ROUTE_DASHBOARD)
                                    }
                                }
                            },
                            onBackClick = { navController.popBackStack() },
                            tourFocusSignatureTrigger = tourNewOrderSignatureTrigger
                        )
                    }

                    composable(
                        route = ROUTE_ORDER_DETAIL,
                        arguments = listOf(
                            navArgument("orderId") { type = NavType.LongType }
                        )
                    ) { backStackEntry ->
                        val orderId = backStackEntry.arguments?.getLong("orderId") ?: -1L
                        val order by viewModel.observeOrder(orderId)
                            .collectAsStateWithLifecycle(initialValue = null)

                        OrderDetailScreen(
                            order = order,
                            spareParts = allSpareParts,
                            tarifarioItems = tarifarioItems,
                            workshopTags = workshopTags,
                            initialSavedMessage = recentlySavedOrderCode?.let { code ->
                                "Boleta $code guardada correctamente"
                            },
                            onSaveTechnicalDetails = { id, status, notes, price, cost, partId, partName, paymentStatus, advanceAmount, onComplete ->
                                viewModel.updateTechnicalDetails(
                                    orderId = id,
                                    newStatus = status,
                                    repairNotes = notes,
                                    estimatedBudget = price,
                                    internalPartCost = cost,
                                    newlySelectedSparePartId = partId,
                                    newlySelectedSparePartName = partName,
                                    paymentStatus = paymentStatus,
                                    advancePaymentAmount = advanceAmount,
                                    onComplete = onComplete
                                )
                            },
                            onToggleOrderLabel = viewModel::toggleOrderLabel,
                            onCreateTag = viewModel::createWorkshopTag,
                            onDeleteTag = viewModel::deleteWorkshopTag,
                            onSaveClientSignature = viewModel::saveOrderClientSignature,
                            onDeleteOrder = { id ->
                                viewModel.deleteOrder(id) {
                                    navController.popBackStack()
                                }
                            },
                            onOpenDiagnosticGuide = { selectedOrder ->
                                pendingOrderDiagnosticSubTab = DiagnosticSubTab.GUIDES
                                viewModel.openDiagnosticAssistant(selectedOrder)
                                navController.navigate("order_diagnostic/${selectedOrder.id}")
                            },
                            onOpenAiAssistant = { selectedOrder ->
                                pendingOrderDiagnosticSubTab = DiagnosticSubTab.AI_ASSISTANT
                                viewModel.openDiagnosticAssistant(selectedOrder)
                                navController.navigate("order_diagnostic/${selectedOrder.id}")
                            },
                            canCreateNewOrder = PlanLimits.canCreateOrder(activeOrdersCount, isVipActive),
                            onRequireVipForNewOrder = {
                                openAccountVipModal(AccountVipTab.VIP, ProLockedFeature.UNLIMITED_ORDERS)
                            },
                            onNewOrderForClient = { selectedOrder ->
                                pendingPrefilledClient = FrequentClient(
                                    clientName = selectedOrder.clientName,
                                    clientPhone = selectedOrder.clientPhone
                                )
                                navigateToNewOrderOrVip()
                            },
                            onBackClick = { navController.popBackStack() },
                            tourFocusTrackingTrigger = tourOrderDetailTrackingTrigger
                        )
                    }

                    composable(
                        route = ROUTE_ORDER_DIAGNOSTIC,
                        arguments = listOf(
                            navArgument("orderId") { type = NavType.LongType }
                        )
                    ) { backStackEntry ->
                        val orderId = backStackEntry.arguments?.getLong("orderId") ?: -1L
                        val order by viewModel.observeOrder(orderId)
                            .collectAsStateWithLifecycle(initialValue = null)

                        LaunchedEffect(order?.id) {
                            val currentOrder = order
                            if (currentOrder != null && diagnosticState.orderContextCode != currentOrder.orderCode) {
                                viewModel.openDiagnosticAssistant(currentOrder)
                            }
                        }

                        DiagnosticScreen(
                            uiState = diagnosticState,
                            isOrderContext = true,
                            onSelectCategory = viewModel::selectDiagnosticCategory,
                            onToggleStep = viewModel::toggleDiagnosticStep,
                            onResetChecklist = viewModel::resetDiagnosticChecklist,
                            onSaveTip = viewModel::saveTechnicianTip,
                            onDeleteTip = viewModel::deleteTechnicianTip,
                            frequentClients = frequentClients,
                            orders = dashboardState.orders,
                            orderClientPhone = order?.clientPhone.orEmpty(),
                            orderClientName = order?.clientName.orEmpty(),
                            orderSparePartName = order?.usedSparePartName.orEmpty(),
                            orderEstimatedBudget = order?.estimatedBudget ?: 0.0,
                            geminiApiKey = geminiPhotoApiKey,
                            aiIdentifyState = aiIdentifyState,
                            onAnalyzeModelPhoto = { ctx, uri -> viewModel.identifyDeviceModelFromPhoto(ctx, uri) },
                            onResetAiModelSearch = viewModel::resetAiModelSearch,
                            onUseModelInNewOrder = { selectedModel ->
                                if (PlanLimits.canCreateOrder(activeOrdersCount, isVipActive)) {
                                    pendingPrefilledDeviceModel = selectedModel
                                    navController.navigate(ROUTE_NEW_ORDER) {
                                        launchSingleTop = true
                                    }
                                } else {
                                    openAccountVipModal(AccountVipTab.VIP, ProLockedFeature.UNLIMITED_ORDERS)
                                }
                            },
                            aiEngineSettings = aiEngineSettings,
                            aiChatMessages = aiChatMessages,
                            aiChatReplyState = aiChatReplyState,
                            aiQuoteState = aiWhatsAppQuoteState,
                            aiQuoteDraftText = aiWhatsAppQuoteDraftText,
                            onSendAiDiagnosticQuestion = viewModel::sendAiDiagnosticQuestion,
                            onClearAiChat = viewModel::clearAiDiagnosticChat,
                            onGenerateAiWhatsAppQuote = viewModel::generateWhatsAppQuoteDraft,
                            onApplyInstantWhatsAppQuoteTemplate = viewModel::applyInstantWhatsAppQuoteTemplate,
                            onUpdateAiQuoteDraftText = viewModel::updateWhatsAppQuoteDraftText,
                            initialSubTab = pendingOrderDiagnosticSubTab,
                            onOpenSettingsClick = { showSettingsDialog = true },
                            onBackClick = { navController.popBackStack() }
                        )
                    }
                }

                val currentTourMode = activeTourMode
                if (currentTourMode != null && resolvedTourSteps.isNotEmpty()) {
                    SpotlightTourOverlay(
                        mode = currentTourMode,
                        steps = resolvedTourSteps,
                        currentIndex = activeTourIndex,
                        registry = spotlightRegistry,
                        onSelectStep = { idx -> activeTourIndex = idx },
                        onPrevious = {
                            if (activeTourIndex > 0) activeTourIndex -= 1
                        },
                        onNext = {
                            if (activeTourIndex < resolvedTourSteps.lastIndex) {
                                activeTourIndex += 1
                            } else {
                                finishOrSkipTour()
                            }
                        },
                        onSkip = finishOrSkipTour
                    )
                }
                    }
                }
            }
        }
    }
}

@Composable
private fun TallerFixBottomBar(
    selectedRoute: String,
    isVipActive: Boolean,
    onNavigate: (String) -> Unit
) {
    val itemColors = NavigationBarItemDefaults.colors(
        selectedIconColor = CobaltPrimary,
        selectedTextColor = CobaltPrimary,
        indicatorColor = CobaltContainer,
        unselectedIconColor = InkSecondary,
        unselectedTextColor = InkSecondary
    )
    NavigationBar(
        containerColor = WorkshopSurface,
        tonalElevation = 3.dp,
        windowInsets = WindowInsets.navigationBars
    ) {
        NavigationBarItem(
            selected = selectedRoute == ROUTE_DASHBOARD,
            onClick = { onNavigate(ROUTE_DASHBOARD) },
            icon = {
                Icon(
                    imageVector = Icons.Filled.Build,
                    contentDescription = "Órdenes"
                )
            },
            label = {
                Text(
                    text = "Órdenes",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontWeight = if (selectedRoute == ROUTE_DASHBOARD) FontWeight.Bold else FontWeight.Medium
                )
            },
            colors = itemColors,
            modifier = Modifier.testTag("nav_orders_tab")
        )
        NavigationBarItem(
            selected = selectedRoute == ROUTE_INVENTORY,
            onClick = { onNavigate(ROUTE_INVENTORY) },
            icon = {
                Icon(
                    imageVector = Icons.Filled.Inventory2,
                    contentDescription = "Inventario"
                )
            },
            label = {
                Text(
                    text = "Stock",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontWeight = if (selectedRoute == ROUTE_INVENTORY) FontWeight.Bold else FontWeight.Medium
                )
            },
            colors = itemColors,
            modifier = Modifier.testTag("nav_inventory_tab")
        )
        NavigationBarItem(
            selected = selectedRoute == ROUTE_COMPARATOR,
            onClick = { onNavigate(ROUTE_COMPARATOR) },
            icon = {
                ProNavIcon(
                    showProBadge = !isVipActive,
                    icon = Icons.Filled.CompareArrows,
                    contentDescription = "Comparador"
                )
            },
            label = {
                Text(
                    text = "Comparar",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontWeight = if (selectedRoute == ROUTE_COMPARATOR) FontWeight.Bold else FontWeight.Medium
                )
            },
            colors = itemColors,
            modifier = Modifier.testTag("nav_comparator_tab")
        )
        NavigationBarItem(
            selected = selectedRoute == ROUTE_DIAGNOSTIC,
            onClick = { onNavigate(ROUTE_DIAGNOSTIC) },
            icon = {
                Icon(
                    imageVector = Icons.Filled.Lightbulb,
                    contentDescription = "Guía Técnica"
                )
            },
            label = {
                Text(
                    text = "Guía",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontWeight = if (selectedRoute == ROUTE_DIAGNOSTIC) FontWeight.Bold else FontWeight.Medium
                )
            },
            colors = itemColors,
            modifier = Modifier.testTag("nav_diagnostic_tab")
        )
        NavigationBarItem(
            selected = selectedRoute == ROUTE_REPORTS,
            onClick = { onNavigate(ROUTE_REPORTS) },
            icon = {
                ProNavIcon(
                    showProBadge = !isVipActive,
                    icon = Icons.Filled.Assessment,
                    contentDescription = "Reportes y Caja"
                )
            },
            label = {
                Text(
                    text = "Reportes",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontWeight = if (selectedRoute == ROUTE_REPORTS) FontWeight.Bold else FontWeight.Medium
                )
            },
            colors = itemColors,
            modifier = Modifier.testTag("nav_reports_tab")
        )
    }
}

@Composable
private fun ProNavIcon(
    showProBadge: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String
) {
    Box(contentAlignment = Alignment.TopEnd) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription
        )
        if (showProBadge) {
            Surface(
                color = Color(0xFFFEF3C7),
                shape = RoundedCornerShape(4.dp),
                border = BorderStroke(0.8.dp, Color(0xFFF59E0B)),
                modifier = Modifier.offset(x = 10.dp, y = (-5).dp)
            ) {
                Text(
                    text = "PRO",
                    fontSize = 7.sp,
                    lineHeight = 8.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF78350F),
                    modifier = Modifier.padding(horizontal = 3.dp, vertical = 0.5.dp)
                )
            }
        }
    }
}
