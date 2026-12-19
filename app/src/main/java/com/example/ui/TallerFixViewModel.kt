package com.example.ui

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.ai.LocalOfflineLlmEngine
import com.example.ai.MediaPipeOfflineLlmClient
import com.example.ai.MultiEngineAiResult
import com.example.ai.MultiEngineAiService
import com.example.comparator.ComparatorFilterSorter
import com.example.comparator.SupplierSearchEngine
import com.example.data.CashMovementRepository
import com.example.data.DiagnosticRepository
import com.example.data.RepairOrderRepository
import com.example.data.RestoreMode
import com.example.data.RestoreSummary
import com.example.data.SparePartRepository
import com.example.data.SupplierRepository
import com.example.data.TarifarioRepository
import com.example.data.WorkshopTagRepository
import com.example.model.AiAssistantReplyState
import com.example.model.AiChatMessage
import com.example.model.AiChatRole
import com.example.model.AiEngineMode
import com.example.model.AiEngineSettings
import com.example.model.CashBalanceSummary
import com.example.model.CashFilterMode
import com.example.model.CashMovement
import com.example.model.CashMovementType
import com.example.model.CheckItemKey
import com.example.model.CheckStatus
import com.example.model.ComparatorFilterOption
import com.example.model.ComparatorSortOption
import com.example.model.ComparedPartResult
import com.example.model.DashboardFilter
import com.example.model.DiagnosticCategory
import com.example.model.DiagnosticGuide
import com.example.model.DiagnosticKnowledgeBase
import com.example.model.DiagnosticMatcher
import com.example.model.FrequentClient
import com.example.model.FrequentClientSuggester
import com.example.model.GeminiModelIdentifyUiState
import com.example.model.MonthlyReportSummary
import com.example.model.OfflineModelCatalog
import com.example.model.OfflineModelDownloadState
import com.example.model.OllamaTestState
import com.example.model.OrderLabel
import com.example.model.OrderStatus
import com.example.model.PaymentStatus
import com.example.model.RepairOrder
import com.example.model.SparePart
import com.example.model.SupplierProvider
import com.example.model.SupplierSearchStatus
import com.example.model.TagColorOption
import com.example.model.TarifarioItem
import com.example.model.TechnicianTip
import com.example.model.UrgentReportWhatsAppHelper
import com.example.model.WhatsAppQuoteDraftInput
import com.example.model.WhatsNewVersionNotes
import com.example.model.WorkshopAiPromptBuilder
import com.example.model.WorkshopChangelog
import com.example.model.WorkshopStatsCalculator
import com.example.model.WorkshopTag
import com.example.notifications.AlertPreferences
import com.example.notifications.AlertSettings
import com.example.notifications.DeliveryAlertNotifier
import com.example.notifications.DeliveryAlertScheduler
import com.example.sync.AdminLicenseGenUiState
import com.example.sync.AdminLicensePlanType
import com.example.sync.AdminReportsUiState
import com.example.sync.AuthUiState
import com.example.sync.CloudSyncConfig
import com.example.sync.CloudSyncStore
import com.example.sync.CloudSyncUiState
import com.example.sync.GeminiPhotoIdentifierClient
import com.example.sync.GeminiPhotoIdentifyResult
import com.example.sync.LicenseUiState
import com.example.sync.OllamaClient
import com.example.sync.OllamaTagsResult
import com.example.sync.PlanLimits
import com.example.sync.ReportSubmitUiState
import com.example.sync.RepositoryLocalSyncDataSource
import com.example.sync.SupabaseAuthSession
import com.example.sync.SupabaseSyncClient
import com.example.sync.SupabaseSyncManager
import com.example.sync.SyncKeyHelper
import com.example.sync.VipLicenseState
import com.example.sync.VipTrialState
import com.example.updater.GitHubUpdater
import com.example.updater.ReleaseInfo
import com.example.updater.UpdateState
import com.example.util.BackupManager
import com.example.util.Formatters
import java.util.Calendar
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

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

data class InventoryUiState(
    val parts: List<SparePart> = emptyList(),
    val totalPartsCount: Int = 0,
    val lowStockCount: Int = 0,
    val searchQuery: String = ""
)

data class ComparatorUiState(
    val query: String = "",
    val lastSearchedQuery: String = "",
    val suppliers: List<SupplierProvider> = emptyList(),
    val rawResults: List<ComparedPartResult> = emptyList(),
    val filteredResults: List<ComparedPartResult> = emptyList(),
    val supplierStatuses: List<SupplierSearchStatus> = emptyList(),
    val sortOption: ComparatorSortOption = ComparatorSortOption.LOWEST_PRICE,
    val activeFilters: Set<ComparatorFilterOption> = emptySet(),
    val isLoading: Boolean = false,
    val hasSearched: Boolean = false,
    val errorMessage: String? = null
)

data class DiagnosticUiState(
    val selectedCategory: DiagnosticCategory = DiagnosticCategory.BATTERY,
    val guide: DiagnosticGuide = DiagnosticKnowledgeBase.getGuide(DiagnosticCategory.BATTERY),
    val scopeKey: String = DiagnosticRepository.scopeForOrder(null),
    val completedStepIndices: Set<Int> = emptySet(),
    val customTips: List<TechnicianTip> = emptyList(),
    val orderContextCode: String? = null,
    val orderDeviceModel: String? = null,
    val orderReportedIssue: String? = null,
    val autoDetectedCategory: DiagnosticCategory? = null
)

private data class DiagnosticContextMeta(
    val selectedCategory: DiagnosticCategory = DiagnosticCategory.BATTERY,
    val scopeKey: String = DiagnosticRepository.scopeForOrder(null),
    val orderContextCode: String? = null,
    val orderDeviceModel: String? = null,
    val orderReportedIssue: String? = null,
    val autoDetectedCategory: DiagnosticCategory? = null
)

data class ReportsUiState(
    val monthlySummary: MonthlyReportSummary = WorkshopStatsCalculator.computeMonthlyReport(
        orders = emptyList(),
        cashMovements = emptyList(),
        year = Calendar.getInstance().get(Calendar.YEAR),
        monthZeroBased = Calendar.getInstance().get(Calendar.MONTH)
    ),
    val cashSummary: CashBalanceSummary = WorkshopStatsCalculator.computeCashBalance(
        orders = emptyList(),
        cashMovements = emptyList(),
        filterMode = CashFilterMode.MES,
        year = Calendar.getInstance().get(Calendar.YEAR),
        monthZeroBased = Calendar.getInstance().get(Calendar.MONTH),
        dayMillis = System.currentTimeMillis()
    ),
    val selectedDayMillis: Long = System.currentTimeMillis()
)

sealed interface BackupUiState {
    data object Idle : BackupUiState
    data class Processing(val message: String) : BackupUiState
    data class ExportSuccess(val exportedCount: Int, val fileUri: Uri) : BackupUiState
    data class RestoreConfirmPending(
        val orders: List<RepairOrder>,
        val spareParts: List<SparePart>,
        val workshopTags: List<WorkshopTag> = emptyList(),
        val cashMovements: List<CashMovement> = emptyList(),
        val duplicateCount: Int
    ) : BackupUiState
    data class RestoreSuccess(val summary: RestoreSummary) : BackupUiState
    data class Error(val message: String) : BackupUiState
}

class TallerFixViewModel(
    private val repository: RepairOrderRepository,
    private val sparePartRepository: SparePartRepository,
    private val supplierRepository: SupplierRepository? = null,
    private val diagnosticRepository: DiagnosticRepository? = null,
    private val workshopTagRepository: WorkshopTagRepository? = null,
    private val cashMovementRepository: CashMovementRepository? = null,
    private val tarifarioRepository: TarifarioRepository? = null,
    private val searchEngine: SupplierSearchEngine = SupplierSearchEngine(),
    private val updater: GitHubUpdater = GitHubUpdater(),
    private val syncManager: SupabaseSyncManager? = null,
    private val geminiPhotoClient: GeminiPhotoIdentifierClient = GeminiPhotoIdentifierClient(),
    private val ollamaClient: OllamaClient = OllamaClient(),
    private val offlineEngineOverride: LocalOfflineLlmEngine? = null
) : ViewModel() {

    init {
        viewModelScope.launch {
            supplierRepository?.ensureDefaultsSeeded()
            workshopTagRepository?.ensureDefaultsSeeded()
            tarifarioRepository?.ensureDefaultsSeeded()
            syncManager?.ensureDeviceIdInitialized()
            if (syncManager != null && syncManager.getConfig().hasValidKey) {
                syncManager.ensureOrCheckFreeTrial()
                if (syncManager.isVipActiveNow()) {
                    runQuietStartupSync()
                }
            }
        }
    }

    private val _searchQuery = MutableStateFlow("")
    private val _selectedFilter = MutableStateFlow(DashboardFilter.TODAS)
    private val _inventorySearchQuery = MutableStateFlow("")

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

    val activeOrdersCount: StateFlow<Int> = repository.allOrders
        .map { orders -> PlanLimits.countActiveOrders(orders) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = 0
        )

    val allSpareParts: StateFlow<List<SparePart>> = sparePartRepository.allSpareParts
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val tarifarioItems: StateFlow<List<TarifarioItem>> = (tarifarioRepository?.allItems ?: flowOf(emptyList()))
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val frequentClients: StateFlow<List<FrequentClient>> = repository.allOrders
        .map { orders -> FrequentClientSuggester.extractFrequentClients(orders) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val workshopTags: StateFlow<List<WorkshopTag>> = (workshopTagRepository?.allTags ?: flowOf(emptyList()))
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    private val _reportMonthYear = MutableStateFlow(
        Calendar.getInstance().let { cal -> cal.get(Calendar.YEAR) to cal.get(Calendar.MONTH) }
    )
    private val _cashFilterMode = MutableStateFlow(CashFilterMode.MES)
    private val _cashDayMillis = MutableStateFlow(System.currentTimeMillis())

    val reportsUiState: StateFlow<ReportsUiState> = combine(
        repository.allOrders,
        cashMovementRepository?.allMovements ?: flowOf(emptyList()),
        _reportMonthYear,
        _cashFilterMode,
        _cashDayMillis
    ) { orders, movements, monthYear, filterMode, dayMillis ->
        val (year, monthZeroBased) = monthYear
        ReportsUiState(
            monthlySummary = WorkshopStatsCalculator.computeMonthlyReport(
                orders = orders,
                cashMovements = movements,
                year = year,
                monthZeroBased = monthZeroBased
            ),
            cashSummary = WorkshopStatsCalculator.computeCashBalance(
                orders = orders,
                cashMovements = movements,
                filterMode = filterMode,
                year = year,
                monthZeroBased = monthZeroBased,
                dayMillis = dayMillis
            ),
            selectedDayMillis = dayMillis
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ReportsUiState()
    )

    val inventoryUiState: StateFlow<InventoryUiState> = combine(
        sparePartRepository.allSpareParts,
        _inventorySearchQuery
    ) { parts, query ->
        val trimmed = query.trim().lowercase()
        val filtered = if (trimmed.isEmpty()) {
            parts
        } else {
            parts.filter {
                it.name.lowercase().contains(trimmed) ||
                    it.compatibleModel.lowercase().contains(trimmed)
            }
        }
        InventoryUiState(
            parts = filtered,
            totalPartsCount = parts.size,
            lowStockCount = parts.count { it.isLowStock },
            searchQuery = query
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = InventoryUiState()
    )

    private val _updateState = MutableStateFlow<UpdateState>(UpdateState.Idle)
    val updateState: StateFlow<UpdateState> = _updateState.asStateFlow()

    private val _backupState = MutableStateFlow<BackupUiState>(BackupUiState.Idle)
    val backupState: StateFlow<BackupUiState> = _backupState.asStateFlow()

    private val _alertSettings = MutableStateFlow(AlertSettings())
    val alertSettings: StateFlow<AlertSettings> = _alertSettings.asStateFlow()

    private val _alertTestFeedback = MutableStateFlow<String?>(null)
    val alertTestFeedback: StateFlow<String?> = _alertTestFeedback.asStateFlow()

    val cloudSyncConfig: StateFlow<CloudSyncConfig> = (syncManager?.configFlow ?: flowOf(CloudSyncConfig()))
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = CloudSyncConfig()
        )

    val authSession: StateFlow<SupabaseAuthSession> = (syncManager?.authSessionFlow ?: flowOf(SupabaseAuthSession()))
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = SupabaseAuthSession()
        )

    val vipLicense: StateFlow<VipLicenseState> = (syncManager?.vipLicenseFlow ?: flowOf(VipLicenseState()))
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = VipLicenseState()
        )

    val vipTrial: StateFlow<VipTrialState> = (syncManager?.trialStateFlow ?: flowOf(VipTrialState()))
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = VipTrialState()
        )

    val deviceId: StateFlow<String> = (syncManager?.deviceIdFlow ?: flowOf(""))
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ""
        )

    val isTesterBetaMode: StateFlow<Boolean> = (syncManager?.testerBetaModeFlow ?: flowOf(false))
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = false
        )

    val isVipActive: StateFlow<Boolean> = combine(vipLicense, vipTrial, isTesterBetaMode) { license, trial, beta ->
        beta || license.isCurrentlyActive() || trial.isCurrentlyActive()
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = false
    )

    private val _cloudSyncState = MutableStateFlow<CloudSyncUiState>(CloudSyncUiState.Idle)
    val cloudSyncState: StateFlow<CloudSyncUiState> = _cloudSyncState.asStateFlow()

    private val _authUiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val authUiState: StateFlow<AuthUiState> = _authUiState.asStateFlow()

    private val _licenseUiState = MutableStateFlow<LicenseUiState>(LicenseUiState.Idle)
    val licenseUiState: StateFlow<LicenseUiState> = _licenseUiState.asStateFlow()

    private val _adminLicenseGenState = MutableStateFlow<AdminLicenseGenUiState>(AdminLicenseGenUiState.Idle)
    val adminLicenseGenState: StateFlow<AdminLicenseGenUiState> = _adminLicenseGenState.asStateFlow()

    private val _whatsNewNotes = MutableStateFlow<WhatsNewVersionNotes?>(null)
    val whatsNewNotes: StateFlow<WhatsNewVersionNotes?> = _whatsNewNotes.asStateFlow()

    private val _reportSubmitState = MutableStateFlow<ReportSubmitUiState>(ReportSubmitUiState.Idle)
    val reportSubmitState: StateFlow<ReportSubmitUiState> = _reportSubmitState.asStateFlow()

    private val _adminReportsState = MutableStateFlow<AdminReportsUiState>(AdminReportsUiState.Idle)
    val adminReportsState: StateFlow<AdminReportsUiState> = _adminReportsState.asStateFlow()

    val geminiPhotoApiKey: StateFlow<String> = (syncManager?.geminiPhotoApiKeyFlow ?: flowOf(""))
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ""
        )

    private val _aiModelSearchState = MutableStateFlow<GeminiModelIdentifyUiState>(GeminiModelIdentifyUiState.Idle)
    val aiModelSearchState: StateFlow<GeminiModelIdentifyUiState> = _aiModelSearchState.asStateFlow()

    val aiEngineSettings: StateFlow<AiEngineSettings> = (syncManager?.aiEngineSettingsFlow ?: flowOf(AiEngineSettings()))
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AiEngineSettings()
        )

    private val _offlineDownloadState = MutableStateFlow<OfflineModelDownloadState>(OfflineModelDownloadState.Idle)
    val offlineDownloadState: StateFlow<OfflineModelDownloadState> = _offlineDownloadState.asStateFlow()

    private val _ollamaTestState = MutableStateFlow<OllamaTestState>(OllamaTestState.Idle)
    val ollamaTestState: StateFlow<OllamaTestState> = _ollamaTestState.asStateFlow()

    private val _ollamaInstalledModels = MutableStateFlow<List<String>>(emptyList())
    val ollamaInstalledModels: StateFlow<List<String>> = _ollamaInstalledModels.asStateFlow()

    private val _aiChatMessages = MutableStateFlow<List<AiChatMessage>>(emptyList())
    val aiChatMessages: StateFlow<List<AiChatMessage>> = _aiChatMessages.asStateFlow()

    private val _aiChatReplyState = MutableStateFlow<AiAssistantReplyState>(AiAssistantReplyState.Idle)
    val aiChatReplyState: StateFlow<AiAssistantReplyState> = _aiChatReplyState.asStateFlow()

    private val _aiWhatsAppQuoteState = MutableStateFlow<AiAssistantReplyState>(AiAssistantReplyState.Idle)
    val aiWhatsAppQuoteState: StateFlow<AiAssistantReplyState> = _aiWhatsAppQuoteState.asStateFlow()

    private val _aiWhatsAppQuoteDraftText = MutableStateFlow("")
    val aiWhatsAppQuoteDraftText: StateFlow<String> = _aiWhatsAppQuoteDraftText.asStateFlow()

    private var cachedOfflineClient: MediaPipeOfflineLlmClient? = null
    private var offlineDownloadJob: Job? = null

    private var hasEvaluatedWhatsNewStartup = false

    @Synchronized
    private fun getOrCreateOfflineClient(context: Context): MediaPipeOfflineLlmClient {
        return cachedOfflineClient ?: MediaPipeOfflineLlmClient(context.applicationContext).also {
            cachedOfflineClient = it
        }
    }

    override fun onCleared() {
        super.onCleared()
        offlineDownloadJob?.cancel()
        cachedOfflineClient?.close()
        offlineEngineOverride?.close()
    }

    private suspend fun runQuietStartupSync() {
        val mgr = syncManager ?: return
        _cloudSyncState.value = CloudSyncUiState.Syncing
        when (val result = mgr.syncAll(requireVipForSync = true)) {
            is CloudSyncUiState.Success -> _cloudSyncState.value = result
            is CloudSyncUiState.Error -> _cloudSyncState.value = CloudSyncUiState.Idle
            else -> _cloudSyncState.value = CloudSyncUiState.Idle
        }
    }

    fun saveCloudSyncConfig(supabaseUrl: String, supabaseAnonKey: String, tallerId: String) {
        viewModelScope.launch {
            syncManager?.saveConfig(supabaseUrl, supabaseAnonKey, tallerId)
            if (syncManager != null && syncManager.getConfig().hasValidKey) {
                syncManager.ensureOrCheckFreeTrial()
            }
        }
    }

    fun saveVipPurchaseUrl(vipPurchaseUrl: String) {
        viewModelScope.launch {
            syncManager?.saveVipPurchaseUrl(vipPurchaseUrl)
        }
    }

    fun setTesterBetaMode(enabled: Boolean) {
        viewModelScope.launch {
            syncManager?.setTesterBetaMode(enabled)
        }
    }

    fun testAndSyncNow(
        supabaseUrl: String? = null,
        supabaseAnonKey: String? = null,
        tallerId: String? = null,
        requireVipForSync: Boolean = true
    ) {
        val mgr = syncManager ?: return
        if (_cloudSyncState.value is CloudSyncUiState.Syncing) return
        viewModelScope.launch {
            if (supabaseUrl != null && supabaseAnonKey != null && tallerId != null) {
                mgr.saveConfig(supabaseUrl, supabaseAnonKey, tallerId)
            }
            _cloudSyncState.value = CloudSyncUiState.Syncing
            _cloudSyncState.value = mgr.syncAll(requireVipForSync = requireVipForSync)
        }
    }

    fun signUpAccount(email: String, password: String, anonKeyOverride: String? = null) {
        val mgr = syncManager ?: return
        if (_authUiState.value is AuthUiState.Loading) return
        viewModelScope.launch {
            if (!anonKeyOverride.isNullOrBlank()) {
                val cur = mgr.getConfig()
                mgr.saveConfig(cur.supabaseUrl, anonKeyOverride, cur.tallerId)
            }
            _authUiState.value = AuthUiState.Loading
            _authUiState.value = mgr.signUp(email, password)
        }
    }

    fun signInAccount(email: String, password: String, anonKeyOverride: String? = null) {
        val mgr = syncManager ?: return
        if (_authUiState.value is AuthUiState.Loading) return
        viewModelScope.launch {
            if (!anonKeyOverride.isNullOrBlank()) {
                val cur = mgr.getConfig()
                mgr.saveConfig(cur.supabaseUrl, anonKeyOverride, cur.tallerId)
            }
            _authUiState.value = AuthUiState.Loading
            _authUiState.value = mgr.signIn(email, password)
        }
    }

    fun signOutAccount() {
        val mgr = syncManager ?: return
        viewModelScope.launch {
            mgr.signOut()
            _authUiState.value = AuthUiState.Idle
            _licenseUiState.value = LicenseUiState.Idle
        }
    }

    fun activateVipLicense(code: String, anonKeyOverride: String? = null) {
        val mgr = syncManager ?: return
        if (_licenseUiState.value is LicenseUiState.Loading) return
        viewModelScope.launch {
            if (!anonKeyOverride.isNullOrBlank()) {
                val cur = mgr.getConfig()
                mgr.saveConfig(cur.supabaseUrl, anonKeyOverride, cur.tallerId)
            }
            _licenseUiState.value = LicenseUiState.Loading
            _licenseUiState.value = mgr.activateLicenseCode(code)
        }
    }

    fun refreshLinkedVipLicense() {
        val mgr = syncManager ?: return
        if (_licenseUiState.value is LicenseUiState.Loading) return
        viewModelScope.launch {
            _licenseUiState.value = LicenseUiState.Loading
            _licenseUiState.value = mgr.refreshLinkedLicense()
        }
    }

    fun resetAccountAndLicenseFeedback() {
        _authUiState.value = AuthUiState.Idle
        _licenseUiState.value = LicenseUiState.Idle
    }

    fun generateAdminVipLicense(
        planType: AdminLicensePlanType,
        supabaseUrl: String? = null,
        supabaseAnonKey: String? = null,
        tallerId: String? = null
    ) {
        val mgr = syncManager ?: return
        if (_adminLicenseGenState.value is AdminLicenseGenUiState.Loading) return
        viewModelScope.launch {
            if (supabaseUrl != null && supabaseAnonKey != null && tallerId != null) {
                mgr.saveConfig(supabaseUrl, supabaseAnonKey, tallerId)
            }
            _adminLicenseGenState.value = AdminLicenseGenUiState.Loading
            _adminLicenseGenState.value = mgr.generateAndInsertVipLicense(planType)
        }
    }

    fun resetAdminLicenseGenState() {
        _adminLicenseGenState.value = AdminLicenseGenUiState.Idle
    }

    fun evaluateWhatsNewOnStartup(tutorialCompleted: Boolean) {
        if (hasEvaluatedWhatsNewStartup) return
        hasEvaluatedWhatsNewStartup = true
        viewModelScope.launch {
            val lastSeen = syncManager?.getLastSeenVersion().orEmpty()
            if (WorkshopChangelog.shouldShowOnStartup(
                    currentVersion = BuildConfig.VERSION_NAME,
                    lastSeenVersion = lastSeen,
                    tutorialCompleted = tutorialCompleted
                )
            ) {
                _whatsNewNotes.value = WorkshopChangelog.resolveNotesForVersion(BuildConfig.VERSION_NAME)
                val remoteBody = updater.fetchLatestReleaseNotesBody()
                if (!remoteBody.isNullOrBlank() && _whatsNewNotes.value != null) {
                    _whatsNewNotes.value = WorkshopChangelog.resolveNotesForVersion(
                        currentVersion = BuildConfig.VERSION_NAME,
                        remoteReleaseBody = remoteBody
                    )
                }
            }
        }
    }

    fun openWhatsNewManually() {
        _whatsNewNotes.value = WorkshopChangelog.resolveNotesForVersion(BuildConfig.VERSION_NAME)
        viewModelScope.launch {
            val remoteBody = updater.fetchLatestReleaseNotesBody()
            if (!remoteBody.isNullOrBlank() && _whatsNewNotes.value != null) {
                _whatsNewNotes.value = WorkshopChangelog.resolveNotesForVersion(
                    currentVersion = BuildConfig.VERSION_NAME,
                    remoteReleaseBody = remoteBody
                )
            }
        }
    }

    fun markWhatsNewSeen(version: String = BuildConfig.VERSION_NAME) {
        viewModelScope.launch {
            syncManager?.saveLastSeenVersion(version)
        }
    }

    fun dismissWhatsNew(markAsSeen: Boolean = true) {
        _whatsNewNotes.value = null
        if (markAsSeen) {
            markWhatsNewSeen(BuildConfig.VERSION_NAME)
        }
    }

    fun submitProblemReport(
        category: String,
        message: String,
        supabaseUrl: String? = null,
        supabaseAnonKey: String? = null,
        tallerId: String? = null
    ) {
        val mgr = syncManager ?: return
        if (_reportSubmitState.value is ReportSubmitUiState.Loading) return
        viewModelScope.launch {
            if (supabaseUrl != null && supabaseAnonKey != null && tallerId != null) {
                mgr.saveConfig(supabaseUrl, supabaseAnonKey, tallerId)
            }
            _reportSubmitState.value = ReportSubmitUiState.Loading
            _reportSubmitState.value = mgr.submitProblemReport(
                categoria = category,
                mensaje = message,
                versionApp = BuildConfig.VERSION_NAME,
                dispositivo = UrgentReportWhatsAppHelper.buildDeviceDescription()
            )
        }
    }

    fun resetReportSubmitState() {
        _reportSubmitState.value = ReportSubmitUiState.Idle
    }

    fun fetchAdminProblemReports(
        supabaseUrl: String? = null,
        supabaseAnonKey: String? = null,
        tallerId: String? = null
    ) {
        val mgr = syncManager ?: return
        if (_adminReportsState.value is AdminReportsUiState.Loading) return
        viewModelScope.launch {
            if (supabaseUrl != null && supabaseAnonKey != null && tallerId != null) {
                mgr.saveConfig(supabaseUrl, supabaseAnonKey, tallerId)
            }
            _adminReportsState.value = AdminReportsUiState.Loading
            _adminReportsState.value = mgr.fetchAdminProblemReports()
        }
    }

    fun resetAdminReportsState() {
        _adminReportsState.value = AdminReportsUiState.Idle
    }

    fun saveGeminiPhotoApiKey(apiKey: String) {
        viewModelScope.launch {
            syncManager?.saveGeminiPhotoApiKey(apiKey)
        }
    }

    fun identifyDeviceModelFromPhoto(
        context: Context,
        imageUri: Uri,
        overrideApiKey: String? = null
    ) {
        if (_aiModelSearchState.value is GeminiModelIdentifyUiState.Analyzing) return
        viewModelScope.launch {
            val resolvedKey = (overrideApiKey ?: syncManager?.getGeminiPhotoApiKey() ?: geminiPhotoApiKey.value).trim()
            if (resolvedKey.isBlank()) {
                _aiModelSearchState.value = GeminiModelIdentifyUiState.MissingApiKey(
                    "Configura tu API Key gratuita de Gemini en Ajustes para identificar celulares por foto."
                )
                return@launch
            }
            _aiModelSearchState.value = GeminiModelIdentifyUiState.Analyzing
            when (val res = geminiPhotoClient.identifyFromUri(context.applicationContext, imageUri, resolvedKey)) {
                is GeminiPhotoIdentifyResult.Success -> {
                    _aiModelSearchState.value = GeminiModelIdentifyUiState.Success(res.candidates)
                }
                is GeminiPhotoIdentifyResult.Failure -> {
                    _aiModelSearchState.value = if (res.isAuthOrKeyError) {
                        GeminiModelIdentifyUiState.MissingApiKey(res.message)
                    } else {
                        GeminiModelIdentifyUiState.Error(res.message)
                    }
                }
            }
        }
    }

    fun resetAiModelSearch() {
        _aiModelSearchState.value = GeminiModelIdentifyUiState.Idle
    }

    fun saveAiEngineMode(mode: AiEngineMode) {
        viewModelScope.launch {
            val current = syncManager?.getAiEngineSettings() ?: aiEngineSettings.value
            syncManager?.saveAiEngineSettings(current.copy(mode = mode))
        }
    }

    fun saveOfflineDownloadUrl(url: String) {
        viewModelScope.launch {
            val current = syncManager?.getAiEngineSettings() ?: aiEngineSettings.value
            val clean = url.trim().ifBlank { OfflineModelCatalog.DEFAULT_DOWNLOAD_URL }
            syncManager?.saveAiEngineSettings(current.copy(offlineDownloadUrl = clean))
        }
    }

    fun startOfflineModelDownload(
        context: Context,
        downloadUrl: String,
        preferredFileName: String
    ) {
        if (_offlineDownloadState.value is OfflineModelDownloadState.Downloading) return
        val cleanUrl = downloadUrl.trim().ifBlank { OfflineModelCatalog.DEFAULT_DOWNLOAD_URL }
        val targetName = preferredFileName.trim().ifBlank { OfflineModelCatalog.DEFAULT_FILE_NAME }
        val offlineClient = getOrCreateOfflineClient(context)

        offlineDownloadJob = viewModelScope.launch {
            val current = syncManager?.getAiEngineSettings() ?: aiEngineSettings.value
            syncManager?.saveAiEngineSettings(current.copy(offlineDownloadUrl = cleanUrl))
            _offlineDownloadState.value = OfflineModelDownloadState.Downloading(
                percent = 0,
                downloadedBytes = 0L,
                totalBytes = 0L,
                modelName = targetName
            )
            val result = offlineClient.downloadModel(
                downloadUrl = cleanUrl,
                preferredFileName = targetName
            ) { percent, downloaded, total ->
                _offlineDownloadState.value = OfflineModelDownloadState.Downloading(
                    percent = percent,
                    downloadedBytes = downloaded,
                    totalBytes = total,
                    modelName = targetName
                )
            }
            result.fold(
                onSuccess = { info ->
                    val latest = syncManager?.getAiEngineSettings() ?: aiEngineSettings.value
                    syncManager?.saveAiEngineSettings(
                        latest.copy(
                            mode = AiEngineMode.OFFLINE_LOCAL,
                            offlineModelPath = info.absolutePath,
                            offlineModelName = info.fileName,
                            offlineModelSizeBytes = info.sizeBytes,
                            offlineDownloadUrl = cleanUrl
                        )
                    )
                    _offlineDownloadState.value = OfflineModelDownloadState.Ready(
                        modelName = info.fileName,
                        modelPath = info.absolutePath,
                        sizeBytes = info.sizeBytes
                    )
                },
                onFailure = { err ->
                    if (err is CancellationException) {
                        _offlineDownloadState.value = OfflineModelDownloadState.Idle
                    } else {
                        _offlineDownloadState.value = OfflineModelDownloadState.Error(
                            err.localizedMessage ?: "No se pudo descargar el modelo offline."
                        )
                    }
                }
            )
        }
    }

    fun cancelOfflineModelDownload() {
        offlineDownloadJob?.cancel()
        offlineDownloadJob = null
        _offlineDownloadState.value = OfflineModelDownloadState.Idle
    }

    fun importOfflineModelFromUri(context: Context, uri: Uri) {
        if (_offlineDownloadState.value is OfflineModelDownloadState.Downloading) return
        val offlineClient = getOrCreateOfflineClient(context)
        viewModelScope.launch {
            _offlineDownloadState.value = OfflineModelDownloadState.Downloading(
                percent = 0,
                downloadedBytes = 0L,
                totalBytes = 0L,
                modelName = "Importando archivo local..."
            )
            offlineClient.importModelFromUri(uri).fold(
                onSuccess = { info ->
                    val latest = syncManager?.getAiEngineSettings() ?: aiEngineSettings.value
                    syncManager?.saveAiEngineSettings(
                        latest.copy(
                            mode = AiEngineMode.OFFLINE_LOCAL,
                            offlineModelPath = info.absolutePath,
                            offlineModelName = info.fileName,
                            offlineModelSizeBytes = info.sizeBytes
                        )
                    )
                    _offlineDownloadState.value = OfflineModelDownloadState.Ready(
                        modelName = info.fileName,
                        modelPath = info.absolutePath,
                        sizeBytes = info.sizeBytes
                    )
                },
                onFailure = { err ->
                    _offlineDownloadState.value = OfflineModelDownloadState.Error(
                        err.localizedMessage ?: "No se pudo importar el archivo .task / .bin."
                    )
                }
            )
        }
    }

    fun deleteOfflineModel(context: Context) {
        viewModelScope.launch {
            val current = syncManager?.getAiEngineSettings() ?: aiEngineSettings.value
            if (current.offlineModelPath.isNotBlank()) {
                getOrCreateOfflineClient(context).deleteModelFile(current.offlineModelPath)
            }
            syncManager?.saveAiEngineSettings(
                current.copy(
                    offlineModelPath = "",
                    offlineModelName = "",
                    offlineModelSizeBytes = 0L
                )
            )
            _offlineDownloadState.value = OfflineModelDownloadState.Idle
        }
    }

    fun testOllamaConnection(baseUrl: String) {
        if (_ollamaTestState.value is OllamaTestState.Testing) return
        val normalized = OllamaClient.normalizeBaseUrl(baseUrl)
        viewModelScope.launch {
            val current = syncManager?.getAiEngineSettings() ?: aiEngineSettings.value
            syncManager?.saveAiEngineSettings(current.copy(ollamaBaseUrl = normalized))
            _ollamaTestState.value = OllamaTestState.Testing
            when (val res = ollamaClient.fetchInstalledModels(normalized)) {
                is OllamaTagsResult.Success -> {
                    _ollamaInstalledModels.value = res.models
                    val chosen = if (current.ollamaModelName in res.models) {
                        current.ollamaModelName
                    } else {
                        res.models.firstOrNull().orEmpty()
                    }
                    syncManager?.saveAiEngineSettings(
                        current.copy(
                            ollamaBaseUrl = normalized,
                            ollamaModelName = chosen
                        )
                    )
                    _ollamaTestState.value = OllamaTestState.Success(
                        models = res.models,
                        message = "Conectado a Ollama ✓ (${res.models.size} modelo(s) en PC)"
                    )
                }
                is OllamaTagsResult.Failure -> {
                    _ollamaTestState.value = OllamaTestState.Error(res.message)
                }
            }
        }
    }

    fun selectOllamaModel(baseUrl: String, modelName: String) {
        viewModelScope.launch {
            val current = syncManager?.getAiEngineSettings() ?: aiEngineSettings.value
            syncManager?.saveAiEngineSettings(
                current.copy(
                    mode = AiEngineMode.OLLAMA_LOCAL,
                    ollamaBaseUrl = OllamaClient.normalizeBaseUrl(baseUrl),
                    ollamaModelName = modelName.trim()
                )
            )
        }
    }

    fun sendAiDiagnosticQuestion(
        context: Context,
        question: String,
        deviceModel: String = "",
        reportedIssue: String = ""
    ) {
        val cleanQuestion = question.trim()
        if (cleanQuestion.isBlank() || _aiChatReplyState.value is AiAssistantReplyState.Generating) return

        viewModelScope.launch {
            val settings = syncManager?.getAiEngineSettings() ?: aiEngineSettings.value
            val userMsg = AiChatMessage(
                id = UUID.randomUUID().toString(),
                role = AiChatRole.USER,
                text = cleanQuestion
            )
            val historyBefore = _aiChatMessages.value
            _aiChatMessages.value = historyBefore + userMsg
            _aiChatReplyState.value = AiAssistantReplyState.Generating(settings.activeEngineSummary)

            val service = MultiEngineAiService(
                offlineEngine = offlineEngineOverride ?: getOrCreateOfflineClient(context),
                ollamaClient = ollamaClient,
                geminiClient = geminiPhotoClient
            )
            when (val res = service.generateDiagnosticReply(
                settings = settings,
                question = cleanQuestion,
                deviceModel = deviceModel,
                reportedIssue = reportedIssue,
                history = historyBefore
            )) {
                is MultiEngineAiResult.Success -> {
                    val replyMsg = AiChatMessage(
                        id = UUID.randomUUID().toString(),
                        role = AiChatRole.ASSISTANT,
                        text = res.text,
                        engineLabel = res.engineLabel
                    )
                    _aiChatMessages.value = _aiChatMessages.value + replyMsg
                    _aiChatReplyState.value = AiAssistantReplyState.Success(
                        text = res.text,
                        engineLabel = res.engineLabel
                    )
                }
                is MultiEngineAiResult.Failure -> {
                    _aiChatReplyState.value = AiAssistantReplyState.Error(res.message)
                }
            }
        }
    }

    fun clearAiDiagnosticChat() {
        _aiChatMessages.value = emptyList()
        _aiChatReplyState.value = AiAssistantReplyState.Idle
    }

    fun generateWhatsAppQuoteDraft(context: Context, input: WhatsAppQuoteDraftInput) {
        if (_aiWhatsAppQuoteState.value is AiAssistantReplyState.Generating) return
        viewModelScope.launch {
            val settings = syncManager?.getAiEngineSettings() ?: aiEngineSettings.value
            _aiWhatsAppQuoteState.value = AiAssistantReplyState.Generating(settings.activeEngineSummary)
            val service = MultiEngineAiService(
                offlineEngine = offlineEngineOverride ?: getOrCreateOfflineClient(context),
                ollamaClient = ollamaClient,
                geminiClient = geminiPhotoClient
            )
            when (val res = service.generateWhatsAppQuote(settings, input)) {
                is MultiEngineAiResult.Success -> {
                    _aiWhatsAppQuoteDraftText.value = res.text
                    _aiWhatsAppQuoteState.value = AiAssistantReplyState.Success(
                        text = res.text,
                        engineLabel = res.engineLabel
                    )
                }
                is MultiEngineAiResult.Failure -> {
                    _aiWhatsAppQuoteState.value = AiAssistantReplyState.Error(res.message)
                }
            }
        }
    }

    fun applyInstantWhatsAppQuoteTemplate(input: WhatsAppQuoteDraftInput) {
        val text = WorkshopAiPromptBuilder.buildFallbackWhatsAppQuote(input)
        _aiWhatsAppQuoteDraftText.value = text
        _aiWhatsAppQuoteState.value = AiAssistantReplyState.Success(
            text = text,
            engineLabel = "Plantilla instantánea offline"
        )
    }

    fun updateWhatsAppQuoteDraftText(text: String) {
        _aiWhatsAppQuoteDraftText.value = text
    }

    fun resetWhatsAppQuoteState() {
        _aiWhatsAppQuoteState.value = AiAssistantReplyState.Idle
    }

    private val _diagnosticMeta = MutableStateFlow(DiagnosticContextMeta())

    @OptIn(ExperimentalCoroutinesApi::class)
    val diagnosticUiState: StateFlow<DiagnosticUiState> = _diagnosticMeta.flatMapLatest { meta ->
        val repo = diagnosticRepository
        val completedFlow = repo?.observeCompletedSteps(meta.scopeKey, meta.selectedCategory)
            ?: flowOf(emptySet())
        val tipsFlow = repo?.observeTips(meta.selectedCategory)
            ?: flowOf(emptyList())
        combine(completedFlow, tipsFlow) { completedSteps, tips ->
            DiagnosticUiState(
                selectedCategory = meta.selectedCategory,
                guide = DiagnosticKnowledgeBase.getGuide(meta.selectedCategory),
                scopeKey = meta.scopeKey,
                completedStepIndices = completedSteps,
                customTips = tips,
                orderContextCode = meta.orderContextCode,
                orderDeviceModel = meta.orderDeviceModel,
                orderReportedIssue = meta.orderReportedIssue,
                autoDetectedCategory = meta.autoDetectedCategory
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DiagnosticUiState()
    )

    fun openDiagnosticAssistant(order: RepairOrder? = null) {
        if (order != null) {
            val detected = DiagnosticMatcher.detectCategory(order.reportedIssue)
            _diagnosticMeta.value = DiagnosticContextMeta(
                selectedCategory = detected,
                scopeKey = DiagnosticRepository.scopeForOrder(order.id),
                orderContextCode = order.orderCode,
                orderDeviceModel = order.deviceModel,
                orderReportedIssue = order.reportedIssue,
                autoDetectedCategory = detected
            )
        } else {
            _diagnosticMeta.update { current ->
                DiagnosticContextMeta(
                    selectedCategory = current.selectedCategory,
                    scopeKey = DiagnosticRepository.scopeForOrder(null),
                    orderContextCode = null,
                    orderDeviceModel = null,
                    orderReportedIssue = null,
                    autoDetectedCategory = null
                )
            }
        }
    }

    fun selectDiagnosticCategory(category: DiagnosticCategory) {
        _diagnosticMeta.update { it.copy(selectedCategory = category) }
    }

    fun toggleDiagnosticStep(stepIndex: Int, completed: Boolean) {
        val meta = _diagnosticMeta.value
        viewModelScope.launch {
            diagnosticRepository?.setStepCompleted(
                scopeKey = meta.scopeKey,
                category = meta.selectedCategory,
                stepIndex = stepIndex,
                completed = completed
            )
        }
    }

    fun resetDiagnosticChecklist() {
        val meta = _diagnosticMeta.value
        viewModelScope.launch {
            diagnosticRepository?.resetChecklist(
                scopeKey = meta.scopeKey,
                category = meta.selectedCategory
            )
        }
    }

    fun saveTechnicianTip(
        id: Long,
        category: DiagnosticCategory,
        title: String,
        content: String
    ) {
        if (title.isBlank() || content.isBlank()) return
        viewModelScope.launch {
            diagnosticRepository?.saveTip(
                id = id,
                category = category,
                title = title,
                content = content
            )
        }
    }

    fun deleteTechnicianTip(tipId: Long) {
        viewModelScope.launch {
            diagnosticRepository?.deleteTip(tipId)
        }
    }

    private val _comparatorInternal = MutableStateFlow(ComparatorUiState())
    val comparatorUiState: StateFlow<ComparatorUiState> = combine(
        supplierRepository?.allSuppliers ?: flowOf(emptyList()),
        _comparatorInternal
    ) { suppliers, internal ->
        val sortedFiltered = ComparatorFilterSorter.apply(
            results = internal.rawResults,
            sortOption = internal.sortOption,
            activeFilters = internal.activeFilters
        )
        internal.copy(
            suppliers = suppliers,
            filteredResults = sortedFiltered
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ComparatorUiState()
    )

    fun onComparatorQueryChanged(query: String) {
        _comparatorInternal.update { it.copy(query = query, errorMessage = null) }
    }

    fun onComparatorSortSelected(option: ComparatorSortOption) {
        _comparatorInternal.update { it.copy(sortOption = option) }
    }

    fun onComparatorFilterToggled(filter: ComparatorFilterOption) {
        _comparatorInternal.update { state ->
            val updated = state.activeFilters.toMutableSet()
            if (filter in updated) {
                updated.remove(filter)
            } else {
                if (filter == ComparatorFilterOption.CON_MARCO) {
                    updated.remove(ComparatorFilterOption.SIN_MARCO)
                } else if (filter == ComparatorFilterOption.SIN_MARCO) {
                    updated.remove(ComparatorFilterOption.CON_MARCO)
                }
                updated.add(filter)
            }
            state.copy(activeFilters = updated)
        }
    }

    fun searchSparePartsAcrossSuppliers(context: Context) {
        val trimmedQuery = _comparatorInternal.value.query.trim()
        if (trimmedQuery.isBlank() || _comparatorInternal.value.isLoading) return

        viewModelScope.launch {
            _comparatorInternal.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    lastSearchedQuery = trimmedQuery
                )
            }
            val activeSuppliers = supplierRepository?.getEnabledSuppliersSnapshot().orEmpty()
            if (activeSuppliers.isEmpty()) {
                _comparatorInternal.update {
                    it.copy(
                        isLoading = false,
                        hasSearched = true,
                        rawResults = emptyList(),
                        supplierStatuses = emptyList(),
                        errorMessage = "Activa al menos una tienda en Proveedores para buscar."
                    )
                }
                return@launch
            }

            runCatching {
                searchEngine.searchAllSuppliers(
                    suppliers = activeSuppliers,
                    query = trimmedQuery,
                    context = context.applicationContext
                )
            }.fold(
                onSuccess = { aggregate ->
                    _comparatorInternal.update {
                        it.copy(
                            isLoading = false,
                            hasSearched = true,
                            rawResults = aggregate.results,
                            supplierStatuses = aggregate.statuses,
                            errorMessage = null
                        )
                    }
                },
                onFailure = { err ->
                    _comparatorInternal.update {
                        it.copy(
                            isLoading = false,
                            hasSearched = true,
                            errorMessage = err.localizedMessage
                                ?: "Error de red al consultar proveedores."
                        )
                    }
                }
            )
        }
    }

    fun toggleSupplierEnabled(supplierId: Long, enabled: Boolean) {
        viewModelScope.launch {
            supplierRepository?.setSupplierEnabled(supplierId, enabled)
        }
    }

    fun addSupplier(name: String, url: String) {
        viewModelScope.launch {
            supplierRepository?.addSupplier(name, url)
        }
    }

    fun deleteSupplier(supplierId: Long) {
        viewModelScope.launch {
            supplierRepository?.deleteSupplier(supplierId)
        }
    }

    fun restoreDefaultSuppliers() {
        viewModelScope.launch {
            supplierRepository?.restoreDefaultSuppliersIfMissing()
        }
    }

    fun loadAlertSettings(context: Context) {
        _alertSettings.value = AlertPreferences(context).getAlertSettings()
    }

    fun updateAlertSchedule(context: Context, enabled: Boolean, hour: Int, minute: Int) {
        val updated = DeliveryAlertScheduler.saveAndSchedule(
            context = context,
            enabled = enabled,
            hour = hour,
            minute = minute
        )
        _alertSettings.value = updated
    }

    fun testDeliveryAlertsNow(context: Context) {
        viewModelScope.launch {
            val orders = repository.getAllOrdersSnapshot()
            val result = withContext(Dispatchers.IO) {
                DeliveryAlertNotifier.checkAndNotify(
                    context = context.applicationContext,
                    orders = orders,
                    isManualTest = true
                )
            }
            _alertTestFeedback.value = if (!result.permissionGranted) {
                "Permiso de notificaciones requerido. Actívalo para recibir avisos."
            } else if (result.dueTodayCount == 0 && result.staleReadyCount == 0) {
                "Notificación de prueba enviada: 0 entregas para hoy y 0 listos (+24 h)."
            } else {
                "Alerta enviada: ${result.dueTodayCount} entrega(s) para hoy y ${result.staleReadyCount} listo(s) hace +24 h."
            }
        }
    }

    fun clearAlertTestFeedback() {
        _alertTestFeedback.value = null
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun onFilterSelected(filter: DashboardFilter) {
        _selectedFilter.value = filter
    }

    fun onInventorySearchQueryChanged(query: String) {
        _inventorySearchQuery.value = query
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
        unlockPinOrPassword: String,
        unlockPattern: List<Int>,
        photoPaths: List<String>,
        usedSparePartId: Long?,
        usedSparePartName: String,
        labels: List<OrderLabel> = emptyList(),
        paymentStatus: PaymentStatus = PaymentStatus.PENDIENTE,
        advancePaymentAmount: Double = 0.0,
        ownershipDeclared: Boolean = true,
        clientSignatureBase64: String = "",
        onSaved: (Long) -> Unit
    ) {
        viewModelScope.launch {
            val normalizedAdvance = when (paymentStatus) {
                PaymentStatus.PENDIENTE -> 0.0
                PaymentStatus.SENADO -> advancePaymentAmount.coerceIn(0.0, estimatedBudget.coerceAtLeast(0.0))
                PaymentStatus.PAGADO_TOTAL -> estimatedBudget.coerceAtLeast(0.0)
            }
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
                updatedAtMillis = createdAtMillis,
                unlockPinOrPassword = unlockPinOrPassword.trim(),
                unlockPattern = unlockPattern,
                photoPaths = photoPaths,
                usedSparePartId = usedSparePartId,
                usedSparePartName = usedSparePartName,
                labels = labels,
                paymentStatus = paymentStatus,
                advancePaymentAmount = normalizedAdvance,
                ownershipDeclared = ownershipDeclared,
                clientSignatureBase64 = clientSignatureBase64.trim()
            )
            val newId = repository.createOrder(order)
            repository.getOrderSnapshot(newId)?.let { saved ->
                syncManager?.pushOrderUpsert(saved)
            }
            if (usedSparePartId != null) {
                sparePartRepository.getById(usedSparePartId)?.let { part ->
                    syncManager?.pushSparePartUpsert(part)
                }
            }
            onSaved(newId)
        }
    }

    fun updateTechnicalDetails(
        orderId: Long,
        newStatus: OrderStatus,
        repairNotes: String,
        estimatedBudget: Double,
        internalPartCost: Double,
        newlySelectedSparePartId: Long? = null,
        newlySelectedSparePartName: String? = null,
        paymentStatus: PaymentStatus? = null,
        advancePaymentAmount: Double? = null,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.updateTechnicalDetails(
                orderId = orderId,
                newStatus = newStatus,
                repairNotes = repairNotes.trim(),
                estimatedBudget = estimatedBudget,
                internalPartCost = internalPartCost,
                newlySelectedSparePartId = newlySelectedSparePartId,
                newlySelectedSparePartName = newlySelectedSparePartName,
                paymentStatus = paymentStatus,
                advancePaymentAmount = advancePaymentAmount
            )
            repository.getOrderSnapshot(orderId)?.let { updated ->
                syncManager?.pushOrderUpsert(updated)
            }
            if (newlySelectedSparePartId != null) {
                sparePartRepository.getById(newlySelectedSparePartId)?.let { part ->
                    syncManager?.pushSparePartUpsert(part)
                }
            }
            onComplete()
        }
    }

    fun saveOrderClientSignature(
        orderId: Long,
        signatureBase64: String,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.updateClientSignature(orderId, signatureBase64.trim())
            repository.getOrderSnapshot(orderId)?.let { updated ->
                syncManager?.pushOrderUpsert(updated)
            }
            onComplete()
        }
    }

    fun toggleOrderLabel(order: RepairOrder, label: OrderLabel) {
        viewModelScope.launch {
            val key = label.name.trim().lowercase()
            val updated = if (order.labels.any { it.name.trim().lowercase() == key }) {
                order.labels.filterNot { it.name.trim().lowercase() == key }
            } else {
                order.labels + label
            }
            repository.updateOrderLabels(order.id, updated)
            repository.getOrderSnapshot(order.id)?.let { updatedOrder ->
                syncManager?.pushOrderUpsert(updatedOrder)
            }
        }
    }

    fun createWorkshopTag(name: String, colorOption: TagColorOption) {
        viewModelScope.launch {
            workshopTagRepository?.createTag(name, colorOption)
        }
    }

    fun deleteWorkshopTag(tagId: Long) {
        viewModelScope.launch {
            workshopTagRepository?.deleteTag(tagId)
        }
    }

    fun shiftReportMonth(deltaMonths: Int) {
        _reportMonthYear.update { (year, month) ->
            Formatters.shiftMonthYear(year, month, deltaMonths)
        }
    }

    fun resetReportPeriodToNow() {
        val now = Calendar.getInstance()
        _reportMonthYear.value = now.get(Calendar.YEAR) to now.get(Calendar.MONTH)
        _cashDayMillis.value = now.timeInMillis
    }

    fun setCashFilterMode(mode: CashFilterMode) {
        _cashFilterMode.value = mode
    }

    fun selectCashDay(dayMillis: Long) {
        _cashDayMillis.value = dayMillis
    }

    fun addCashMovement(
        type: CashMovementType,
        category: String,
        description: String,
        amount: Double,
        timestampMillis: Long
    ) {
        if (description.isBlank() || amount <= 0.0) return
        viewModelScope.launch {
            val movement = CashMovement(
                type = type,
                category = category.trim(),
                description = description.trim(),
                amount = amount,
                timestampMillis = timestampMillis
            )
            cashMovementRepository?.saveMovement(movement)
            syncManager?.pushCashMovementUpsert(movement)
        }
    }

    fun deleteCashMovement(movementId: Long) {
        viewModelScope.launch {
            val existing = cashMovementRepository?.getById(movementId)
            cashMovementRepository?.deleteMovement(movementId)
            if (existing != null) {
                syncManager?.pushCashMovementDelete(existing)
            }
        }
    }

    fun deleteOrder(orderId: Long, onDeleted: () -> Unit) {
        viewModelScope.launch {
            val existing = repository.getOrderSnapshot(orderId)
            repository.deleteOrder(orderId)
            if (existing != null) {
                syncManager?.pushOrderDelete(existing)
            }
            onDeleted()
        }
    }

    fun saveSparePart(
        id: Long = 0L,
        name: String,
        compatibleModel: String,
        stockQuantity: Int,
        unitCost: Double,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val previous = if (id != 0L) sparePartRepository.getById(id) else null
            val savedId = sparePartRepository.saveSparePart(
                SparePart(
                    id = id,
                    name = name.trim(),
                    compatibleModel = compatibleModel.trim(),
                    stockQuantity = stockQuantity.coerceAtLeast(0),
                    unitCost = unitCost.coerceAtLeast(0.0)
                )
            )
            if (previous != null &&
                SyncKeyHelper.sparePartKey(previous.name, previous.compatibleModel) !=
                SyncKeyHelper.sparePartKey(name, compatibleModel)
            ) {
                syncManager?.pushSparePartDelete(previous)
            }
            sparePartRepository.getById(savedId)?.let { saved ->
                syncManager?.pushSparePartUpsert(saved)
            }
            onComplete()
        }
    }

    fun adjustSparePartStock(partId: Long, delta: Int) {
        viewModelScope.launch {
            sparePartRepository.adjustStock(partId, delta)
            sparePartRepository.getById(partId)?.let { updated ->
                syncManager?.pushSparePartUpsert(updated)
            }
        }
    }

    fun deleteSparePart(partId: Long) {
        viewModelScope.launch {
            val existing = sparePartRepository.getById(partId)
            sparePartRepository.deleteSparePart(partId)
            if (existing != null) {
                syncManager?.pushSparePartDelete(existing)
            }
        }
    }

    fun saveTarifarioItem(
        id: Long = 0L,
        name: String,
        category: String,
        price: Double,
        onComplete: () -> Unit = {}
    ) {
        if (name.isBlank() || price < 0.0) return
        viewModelScope.launch {
            val repo = tarifarioRepository ?: return@launch
            val previous = if (id != 0L) repo.getById(id) else null
            val savedId = repo.saveItem(
                TarifarioItem(
                    id = id,
                    name = name.trim(),
                    category = category.trim().ifBlank { "General" },
                    price = price.coerceAtLeast(0.0)
                )
            )
            if (previous != null &&
                SyncKeyHelper.tarifarioKey(previous.name, previous.category) !=
                SyncKeyHelper.tarifarioKey(name, category)
            ) {
                syncManager?.pushTarifarioDelete(previous)
            }
            repo.getById(savedId)?.let { saved ->
                syncManager?.pushTarifarioUpsert(saved)
            }
            onComplete()
        }
    }

    fun deleteTarifarioItem(itemId: Long) {
        viewModelScope.launch {
            val repo = tarifarioRepository ?: return@launch
            val existing = repo.getById(itemId)
            repo.deleteItem(itemId)
            if (existing != null) {
                syncManager?.pushTarifarioDelete(existing)
            }
        }
    }

    fun applyTarifarioBulkPercentage(
        percent: Double,
        roundToHundreds: Boolean,
        onComplete: (Int) -> Unit = {}
    ) {
        viewModelScope.launch {
            val repo = tarifarioRepository ?: return@launch
            val updated = repo.applyBulkPercentage(percent, roundToHundreds)
            syncManager?.pushTarifarioBatchUpsert(updated)
            onComplete(updated.size)
        }
    }

    fun exportBackupToUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            _backupState.value = BackupUiState.Processing("Generando archivo de respaldo...")
            val orders = repository.getAllOrdersSnapshot()
            val parts = sparePartRepository.getAllSparePartsSnapshot()
            val tags = workshopTagRepository?.getAllTagsSnapshot().orEmpty()
            val movements = cashMovementRepository?.getAllMovementsSnapshot().orEmpty()
            BackupManager.writeBackupToUri(
                context = context.applicationContext,
                uri = uri,
                orders = orders,
                spareParts = parts,
                workshopTags = tags,
                cashMovements = movements
            ).fold(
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
                onSuccess = { parsedData ->
                    if (parsedData.orders.isEmpty() && parsedData.spareParts.isEmpty() && parsedData.cashMovements.isEmpty()) {
                        _backupState.value = BackupUiState.Error(
                            "El archivo seleccionado no contiene órdenes ni repuestos para restaurar."
                        )
                        return@launch
                    }
                    val existingCodes = repository.getAllOrdersSnapshot()
                        .map { it.orderCode.trim().uppercase() }
                        .toSet()
                    val duplicates = parsedData.orders.count {
                        it.orderCode.trim().uppercase() in existingCodes
                    }
                    _backupState.value = BackupUiState.RestoreConfirmPending(
                        orders = parsedData.orders,
                        spareParts = parsedData.spareParts,
                        workshopTags = parsedData.workshopTags,
                        cashMovements = parsedData.cashMovements,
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

    fun confirmRestore(
        orders: List<RepairOrder>,
        spareParts: List<SparePart>,
        mode: RestoreMode,
        workshopTags: List<WorkshopTag> = emptyList(),
        cashMovements: List<CashMovement> = emptyList()
    ) {
        viewModelScope.launch {
            _backupState.value = BackupUiState.Processing("Restaurando historial en la base de datos...")
            runCatching {
                val summary = repository.restoreOrders(orders, spareParts, mode)
                workshopTagRepository?.restoreTagsMerge(workshopTags)
                cashMovementRepository?.restoreMovements(
                    movements = cashMovements,
                    replaceAll = mode == RestoreMode.REPLACE_ALL
                )
                summary
            }.fold(
                onSuccess = { summary ->
                    _backupState.value = BackupUiState.RestoreSuccess(summary)
                    if (syncManager != null && syncManager.getConfig().hasValidKey) {
                        viewModelScope.launch { syncManager.syncAll() }
                    }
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
            _updateState.value = updater.checkForUpdate(
                token = BuildConfig.APP_UPDATE_TOKEN,
                installedVersion = BuildConfig.VERSION_NAME
            )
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
            val result = updater.downloadApk(
                context = context.applicationContext,
                release = release,
                token = BuildConfig.APP_UPDATE_TOKEN
            ) { percent, downloaded, total ->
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
        private val repository: RepairOrderRepository,
        private val sparePartRepository: SparePartRepository,
        private val supplierRepository: SupplierRepository? = null,
        private val diagnosticRepository: DiagnosticRepository? = null,
        private val workshopTagRepository: WorkshopTagRepository? = null,
        private val cashMovementRepository: CashMovementRepository? = null,
        private val tarifarioRepository: TarifarioRepository? = null,
        private val cloudSyncStore: CloudSyncStore? = null
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(TallerFixViewModel::class.java)) {
                val manager = cloudSyncStore?.let { store ->
                    SupabaseSyncManager(
                        store = store,
                        client = SupabaseSyncClient(),
                        localData = RepositoryLocalSyncDataSource(
                            orderRepository = repository,
                            sparePartRepository = sparePartRepository,
                            cashMovementRepository = cashMovementRepository,
                            tarifarioRepository = tarifarioRepository
                        )
                    )
                }
                return TallerFixViewModel(
                    repository = repository,
                    sparePartRepository = sparePartRepository,
                    supplierRepository = supplierRepository,
                    diagnosticRepository = diagnosticRepository,
                    workshopTagRepository = workshopTagRepository,
                    cashMovementRepository = cashMovementRepository,
                    tarifarioRepository = tarifarioRepository,
                    syncManager = manager
                ) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
