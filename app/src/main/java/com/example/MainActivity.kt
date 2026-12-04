package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.RepairOrderRepository
import com.example.data.TallerFixDatabase
import com.example.ui.DashboardScreen
import com.example.ui.NewOrderScreen
import com.example.ui.OrderDetailScreen
import com.example.ui.TallerFixViewModel
import com.example.ui.UpdateDialog
import com.example.ui.theme.TallerFixTheme
import com.example.updater.GitHubUpdater
import com.example.updater.UpdateState

const val ROUTE_DASHBOARD = "dashboard"
const val ROUTE_NEW_ORDER = "new_order"
const val ROUTE_ORDER_DETAIL = "order_detail/{orderId}"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = TallerFixDatabase.getInstance(applicationContext)
        val repository = RepairOrderRepository(database.repairOrderDao())
        val viewModelFactory = TallerFixViewModel.Factory(repository)
        val updater = GitHubUpdater()

        setContent {
            TallerFixTheme {
                val context = LocalContext.current
                val navController = rememberNavController()
                val viewModel: TallerFixViewModel = viewModel(factory = viewModelFactory)

                val dashboardState by viewModel.dashboardUiState.collectAsStateWithLifecycle()
                val updateState by viewModel.updateState.collectAsStateWithLifecycle()
                var showUpdateDialog by remember { mutableStateOf(false) }
                var recentlySavedOrderCode by remember { mutableStateOf<String?>(null) }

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

                NavHost(
                    navController = navController,
                    startDestination = ROUTE_DASHBOARD
                ) {
                    composable(ROUTE_DASHBOARD) {
                        DashboardScreen(
                            uiState = dashboardState,
                            onSearchQueryChange = viewModel::onSearchQueryChanged,
                            onFilterSelect = viewModel::onFilterSelected,
                            onNewOrderClick = { navController.navigate(ROUTE_NEW_ORDER) },
                            onOrderClick = { orderId ->
                                recentlySavedOrderCode = null
                                navController.navigate("order_detail/$orderId")
                            },
                            onOpenUpdatesClick = {
                                showUpdateDialog = true
                                viewModel.checkForUpdates()
                            }
                        )
                    }

                    composable(ROUTE_NEW_ORDER) {
                        NewOrderScreen(
                            generateUniqueCode = { viewModel.generateUniqueOrderCode() },
                            onSaveOrder = { orderCode, createdAt, clientName, clientPhone, deviceModel, reportedIssue, deliveryMillis, budget, partCost, receptionCheck ->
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
                                    receptionCheck = receptionCheck
                                ) { newOrderId ->
                                    recentlySavedOrderCode = orderCode
                                    navController.navigate("order_detail/$newOrderId") {
                                        popUpTo(ROUTE_DASHBOARD)
                                    }
                                }
                            },
                            onBackClick = { navController.popBackStack() }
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
                            initialSavedMessage = recentlySavedOrderCode?.let { code ->
                                "Boleta $code guardada correctamente"
                            },
                            onSaveTechnicalDetails = { id, status, notes, cost, onComplete ->
                                viewModel.updateTechnicalDetails(
                                    orderId = id,
                                    newStatus = status,
                                    repairNotes = notes,
                                    internalPartCost = cost,
                                    onComplete = onComplete
                                )
                            },
                            onDeleteOrder = { id ->
                                viewModel.deleteOrder(id) {
                                    navController.popBackStack()
                                }
                            },
                            onBackClick = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
