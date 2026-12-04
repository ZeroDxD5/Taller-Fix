package com.example.ui

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.RepairOrderRepository
import com.example.data.RestoreMode
import com.example.data.RestoreSummary
import com.example.model.CheckItemKey
import com.example.model.CheckStatus
import com.example.model.DashboardFilter
import com.example.model.OrderStatus
import com.example.model.RepairOrder
import com.example.updater.GitHubUpdater
import com.example.updater.ReleaseInfo
import com.example.updater.UpdateState
import com.example.util.BackupManager
import com.example.util.Formatters
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DashboardUiState(
    val orders: List<RepairOrder> = emptyList(),
    val totalOrdersCount: Int = 0,
    val pendingCount: Int = 0,
    val dueTodayCount: Int = 0,
    val readyForPickupCount: Int = 0,
    val monthlyLabel: String = Formatters.formatMonthYear(),
    val monthlyCompletedCount: Int = 0,
    val monthlyRevenue: Double = 0.0,
    val monthlyPartCost: Double = 0.0,
    val monthlyNetProfit: Double = 0.0,
    val searchQuery: String = "",
    val selectedFilter: DashboardFilter = DashboardFilter.TODAS
)

sealed interface BackupUiState {
    data object Idle : BackupUiState
    data class Processing(val message: String) : BackupUiState
    data class ExportSuccess(val exportedCount: Int, val fileUri: Uri) : BackupUiState
    data class RestoreConfirmPending(
        val orders: List<RepairOrder>,
        val duplicateCount: Int
    ) : BackupUiState
    data class RestoreSuccess(val summary: RestoreSummary) : BackupUiState
    data class Error(val message: String) : BackupUiState
}

class TallerFixViewModel(
    private val repository: RepairOrderRepository,
    private val updater: GitHubUpdater = GitHubUpdater()
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _selectedFilter = MutableStateFlow(DashboardFilter.TODAS)

    val dashboardUiState: StateFlow<DashboardUiState> = combine(
        repository.allOrders,
        _searchQuery,
        _selectedFilter
    ) { allOrders, query, filter ->
        val nowMillis = System.currentTimeMillis()
        val trimmedQuery = query.trim().lowercase()

        val filtered = allOrders.filter { order ->
            val matchesFilter = when (filter) {
                DashboardFilter.TODAS -> true
                DashboardFilter.PARA_ENTREGAR_HOY ->
                    order.status != OrderStatus.ENTREGADO &&
                        Formatters.isSameLocalDay(order.estimatedDeliveryMillis, nowMillis)
                DashboardFilter.PENDIENTES -> order.isPending
                DashboardFilter.LISTOS_ENTREGADOS -> order.isCompletedOrReady
            }
            val matchesQuery = if (trimmedQuery.isEmpty()) {
                true
            } else {
                order.clientName.lowercase().contains(trimmedQuery) ||
                    order.deviceModel.lowercase().contains(trimmedQuery) ||
                    order.orderCode.lowercase().contains(trimmedQuery)
            }
            matchesFilter && matchesQuery
        }

        val monthlyCompletedOrders = allOrders.filter { order ->
            order.isCompletedOrReady && Formatters.isSameLocalMonth(order.updatedAtMillis, nowMillis)
        }
        val monthlyRevenue = monthlyCompletedOrders.sumOf { it.estimatedBudget }
        val monthlyPartCost = monthlyCompletedOrders.sumOf { it.internalPartCost }
        val monthlyNetProfit = monthlyRevenue - monthlyPartCost

        DashboardUiState(
            orders = filtered,
            totalOrdersCount = allOrders.size,
            pendingCount = allOrders.count { it.isPending },
            dueTodayCount = allOrders.count { order ->
                order.status != OrderStatus.ENTREGADO &&
                    Formatters.isSameLocalDay(order.estimatedDeliveryMillis, nowMillis)
            },
            readyForPickupCount = allOrders.count { it.isReadyForPickup },
            monthlyLabel = Formatters.formatMonthYear(nowMillis),
            monthlyCompletedCount = monthlyCompletedOrders.size,
            monthlyRevenue = monthlyRevenue,
            monthlyPartCost = monthlyPartCost,
            monthlyNetProfit = monthlyNetProfit,
            searchQuery = query,
            selectedFilter = filter
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardUiState()
    )

    private val _updateState = MutableStateFlow<UpdateState>(UpdateState.Idle)
    val updateState: StateFlow<UpdateState> = _updateState.asStateFlow()

    private val _backupState = MutableStateFlow<BackupUiState>(BackupUiState.Idle)
    val backupState: StateFlow<BackupUiState> = _backupState.asStateFlow()

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun onFilterSelected(filter: DashboardFilter) {
        _selectedFilter.value = filter
    }

    fun observeOrder(orderId: Long): Flow<RepairOrder?> = repository.observeOrder(orderId)

    suspend fun generateUniqueOrderCode(): String = repository.generateUniqueOrderCode()

    fun createOrder(
        orderCode: String,
        createdAtMillis: Long,
        clientName: String,
        clientPhone: String,
        deviceModel: String,
        reportedIssue: String,
        estimatedDeliveryMillis: Long,
        estimatedBudget: Double,
        internalPartCost: Double,
        receptionCheck: Map<CheckItemKey, CheckStatus>,
        onSaved: (Long) -> Unit
    ) {
        viewModelScope.launch {
            val order = RepairOrder(
                orderCode = orderCode,
                createdAtMillis = createdAtMillis,
                clientName = clientName.trim(),
                clientPhone = clientPhone.trim(),
                deviceModel = deviceModel.trim(),
                reportedIssue = reportedIssue.trim(),
                estimatedDeliveryMillis = estimatedDeliveryMillis,
                estimatedBudget = estimatedBudget,
                internalPartCost = internalPartCost,
                receptionCheck = receptionCheck,
                status = OrderStatus.RECIBIDO,
                repairNotes = "",
                updatedAtMillis = createdAtMillis
            )
            val newId = repository.createOrder(order)
            onSaved(newId)
        }
    }

    fun updateTechnicalDetails(
        orderId: Long,
        newStatus: OrderStatus,
        repairNotes: String,
        estimatedBudget: Double,
        internalPartCost: Double,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.updateTechnicalDetails(
                orderId = orderId,
                newStatus = newStatus,
                repairNotes = repairNotes.trim(),
                estimatedBudget = estimatedBudget,
                internalPartCost = internalPartCost
            )
            onComplete()
        }
    }

    fun deleteOrder(orderId: Long, onDeleted: () -> Unit) {
        viewModelScope.launch {
            repository.deleteOrder(orderId)
            onDeleted()
        }
    }

    fun exportBackupToUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            _backupState.value = BackupUiState.Processing("Generando archivo de respaldo...")
            val orders = repository.getAllOrdersSnapshot()
            BackupManager.writeBackupToUri(context.applicationContext, uri, orders).fold(
                onSuccess = { count ->
                    _backupState.value = BackupUiState.ExportSuccess(
                        exportedCount = count,
                        fileUri = uri
                    )
                },
                onFailure = { err ->
                    _backupState.value = BackupUiState.Error(
                        err.message ?: "No se pudo guardar el respaldo JSON."
                    )
                }
            )
        }
    }

    fun loadBackupFromUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            _backupState.value = BackupUiState.Processing("Leyendo archivo de respaldo...")
            BackupManager.readBackupFromUri(context.applicationContext, uri).fold(
                onSuccess = { parsedOrders ->
                    if (parsedOrders.isEmpty()) {
                        _backupState.value = BackupUiState.Error(
                            "El archivo seleccionado no contiene órdenes para restaurar."
                        )
                        return@launch
                    }
                    val existingCodes = repository.getAllOrdersSnapshot()
                        .map { it.orderCode.trim().uppercase() }
                        .toSet()
                    val duplicates = parsedOrders.count {
                        it.orderCode.trim().uppercase() in existingCodes
                    }
                    _backupState.value = BackupUiState.RestoreConfirmPending(
                        orders = parsedOrders,
                        duplicateCount = duplicates
                    )
                },
                onFailure = { err ->
                    _backupState.value = BackupUiState.Error(
                        err.message ?: "El archivo JSON no es válido."
                    )
                }
            )
        }
    }

    fun confirmRestore(orders: List<RepairOrder>, mode: RestoreMode) {
        viewModelScope.launch {
            _backupState.value = BackupUiState.Processing("Restaurando órdenes en la base de datos...")
            runCatching {
                repository.restoreOrders(orders, mode)
            }.fold(
                onSuccess = { summary ->
                    _backupState.value = BackupUiState.RestoreSuccess(summary)
                },
                onFailure = { err ->
                    _backupState.value = BackupUiState.Error(
                        err.message ?: "No se pudo completar la restauración."
                    )
                }
            )
        }
    }

    fun resetBackupState() {
        _backupState.value = BackupUiState.Idle
    }

    fun checkForUpdates() {
        if (_updateState.value is UpdateState.Checking || _updateState.value is UpdateState.Downloading) {
            return
        }
        viewModelScope.launch {
            _updateState.value = UpdateState.Checking
            _updateState.value = updater.checkForUpdate()
        }
    }

    fun downloadAndPrepareInstall(context: Context, release: ReleaseInfo) {
        if (_updateState.value is UpdateState.Downloading) return
        viewModelScope.launch {
            _updateState.value = UpdateState.Downloading(
                release = release,
                progressPercent = 0,
                downloadedBytes = 0L,
                totalBytes = release.apkAsset?.sizeBytes ?: 0L
            )
            val result = updater.downloadApk(context.applicationContext, release) { percent, downloaded, total ->
                _updateState.value = UpdateState.Downloading(
                    release = release,
                    progressPercent = percent,
                    downloadedBytes = downloaded,
                    totalBytes = total
                )
            }
            result.fold(
                onSuccess = { apkFile ->
                    if (updater.canRequestPackageInstalls(context)) {
                        _updateState.value = UpdateState.ReadyToInstall(release, apkFile)
                    } else {
                        _updateState.value = UpdateState.PermissionRequired(release, apkFile)
                    }
                },
                onFailure = { err ->
                    _updateState.value = UpdateState.Error(
                        err.message ?: "No se pudo descargar la actualización."
                    )
                }
            )
        }
    }

    fun refreshInstallPermissionState(context: Context) {
        val current = _updateState.value
        if (current is UpdateState.PermissionRequired && updater.canRequestPackageInstalls(context)) {
            _updateState.value = UpdateState.ReadyToInstall(current.release, current.apkFile)
        }
    }

    fun resetUpdateState() {
        _updateState.value = UpdateState.Idle
    }

    class Factory(
        private val repository: RepairOrderRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(TallerFixViewModel::class.java)) {
                return TallerFixViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
