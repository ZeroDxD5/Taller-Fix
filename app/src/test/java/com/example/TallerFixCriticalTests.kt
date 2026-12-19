package com.example

import com.example.data.CashMovementRepository
import com.example.model.AiEngineSettings
import com.example.model.CashMovement
import com.example.model.CashMovementType
import com.example.model.OrderStatus
import com.example.model.PaymentStatus
import com.example.model.RepairOrder
import com.example.model.SparePart
import com.example.model.TarifarioItem
import com.example.model.WarrantyCalculator
import com.example.model.WarrantyStatus
import com.example.sync.AdminLicenseGenUiState
import com.example.sync.AdminLicenseGenerator
import com.example.sync.AdminLicensePlanType
import com.example.sync.CloudSyncConfig
import com.example.sync.CloudSyncDefaults
import com.example.sync.CloudSyncStore
import com.example.sync.LicenseValidationResult
import com.example.sync.LicenseValidator
import com.example.sync.LocalSyncDataSource
import com.example.sync.PendingSyncQueue
import com.example.sync.RemoteCashMovementDto
import com.example.sync.RemoteLicenseDto
import com.example.sync.RemoteOrderDto
import com.example.sync.RemoteSparePartDto
import com.example.sync.RemoteTarifarioDto
import com.example.sync.SupabaseAuthSession
import com.example.sync.SupabaseResult
import com.example.sync.SupabaseSyncClient
import com.example.sync.SupabaseSyncManager
import com.example.sync.VipLicenseState
import com.example.sync.VipTrialState
import com.example.util.formatearTelefonoWhatsApp
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Buffer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import kotlin.random.Random

class TallerFixCriticalTests {

    @Test
    fun whatsappArgentina_formatsLocalAndPrefixed15NumbersCorrectly() {
        assertEquals("5491127537869", formatearTelefonoWhatsApp("1127537869"))
        assertEquals("5491127537869", formatearTelefonoWhatsApp("011-15-2753-7869"))
        assertEquals("5491127537869", formatearTelefonoWhatsApp("+54 11 2753-7869"))
        assertEquals("5491127537869", formatearTelefonoWhatsApp("+54 9 11 2753-7869"))
        assertEquals("5493515123456", formatearTelefonoWhatsApp("0351-15-5123456"))
        assertEquals("5511999998888", formatearTelefonoWhatsApp("+55 11 99999-8888"))
    }

    @Test
    fun orderFinancials_calculatesNetProfitAndRemainingBalanceCorrectly() {
        fun sampleOrder(
            budget: Double,
            partCost: Double,
            paymentStatus: PaymentStatus,
            advance: Double
        ) = RepairOrder(
            id = 1L,
            orderCode = "TF-FIN",
            createdAtMillis = 1764800000000L,
            clientName = "Cliente",
            clientPhone = "1127537869",
            deviceModel = "Samsung A54",
            reportedIssue = "Cambio de módulo",
            estimatedDeliveryMillis = 1764886400000L,
            estimatedBudget = budget,
            internalPartCost = partCost,
            receptionCheck = emptyMap(),
            status = OrderStatus.EN_REPARACION,
            repairNotes = "",
            updatedAtMillis = 1764800000000L,
            paymentStatus = paymentStatus,
            advancePaymentAmount = advance
        )

        val pendingOrder = sampleOrder(
            budget = 85000.0,
            partCost = 30000.0,
            paymentStatus = PaymentStatus.PENDIENTE,
            advance = 0.0
        )
        assertEquals(55000.0, pendingOrder.netProfit, 0.001)
        assertEquals(85000.0, pendingOrder.remainingBalance, 0.001)

        val partialOrder = sampleOrder(
            budget = 85000.0,
            partCost = 30000.0,
            paymentStatus = PaymentStatus.SENADO,
            advance = 25000.0
        )
        assertEquals(55000.0, partialOrder.netProfit, 0.001)
        assertEquals(60000.0, partialOrder.remainingBalance, 0.001)

        val paidOrder = sampleOrder(
            budget = 85000.0,
            partCost = 30000.0,
            paymentStatus = PaymentStatus.PAGADO_TOTAL,
            advance = 85000.0
        )
        assertEquals(55000.0, paidOrder.netProfit, 0.001)
        assertEquals(0.0, paidOrder.remainingBalance, 0.001)

        val overAdvanceOrder = sampleOrder(
            budget = 50000.0,
            partCost = 20000.0,
            paymentStatus = PaymentStatus.SENADO,
            advance = 70000.0
        )
        assertEquals(0.0, overAdvanceOrder.remainingBalance, 0.001)
    }

    @Test
    fun warrantyCalculator_validates30DayActiveAndExpiredBoundaries() {
        val delivered = Calendar.getInstance().apply {
            set(2026, Calendar.MAY, 1, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val day15 = Calendar.getInstance().apply {
            timeInMillis = delivered
            add(Calendar.DAY_OF_MONTH, 15)
        }.timeInMillis

        val day29 = Calendar.getInstance().apply {
            timeInMillis = delivered
            add(Calendar.DAY_OF_MONTH, 29)
        }.timeInMillis

        val day30 = Calendar.getInstance().apply {
            timeInMillis = delivered
            add(Calendar.DAY_OF_MONTH, 30)
        }.timeInMillis

        val day35 = Calendar.getInstance().apply {
            timeInMillis = delivered
            add(Calendar.DAY_OF_MONTH, 35)
        }.timeInMillis

        val active15 = WarrantyCalculator.evaluate(delivered, day15)
        assertTrue(active15 is WarrantyStatus.Active)
        assertEquals(15, (active15 as WarrantyStatus.Active).remainingDays)

        val active29 = WarrantyCalculator.evaluate(delivered, day29)
        assertTrue(active29 is WarrantyStatus.Active)
        assertEquals(1, (active29 as WarrantyStatus.Active).remainingDays)

        val expired30 = WarrantyCalculator.evaluate(delivered, day30)
        assertTrue(expired30 is WarrantyStatus.Expired)

        val expired35 = WarrantyCalculator.evaluate(delivered, day35)
        assertTrue(expired35 is WarrantyStatus.Expired)
        assertEquals(5, (expired35 as WarrantyStatus.Expired).daysExpired)
    }

    @Test
    fun monthlyVipLicense_validatesActiveVsExpiredStates() {
        val now = 1780000000000L
        val futureIso = AdminLicenseGenerator.computeMonthlyExpiryIso(now)
        val futureMillis = LicenseValidator.parseExpiryMillis(futureIso)!!
        assertTrue(futureMillis > now)

        val activeRow = RemoteLicenseDto(
            codigo = "TF-MES-48291",
            tipo = "MENSUAL",
            activa = true,
            userId = "user-123",
            deviceId = "dev-123",
            fechaVencimiento = futureIso
        )
        val validResult = LicenseValidator.validateRow(activeRow, "user-123", now, "dev-123")
        assertTrue(validResult is LicenseValidationResult.Valid)
        val activeState = (validResult as LicenseValidationResult.Valid).license
        assertTrue(activeState.isCurrentlyActive(now))
        assertFalse(activeState.isExpiredMonthly(now))

        // Advance time past 31 days -> monthly license must be expired
        val after31Days = now + 31L * 24L * 60L * 60L * 1000L
        assertFalse(activeState.isCurrentlyActive(after31Days))
        assertTrue(activeState.isExpiredMonthly(after31Days))

        val expiredRowResult = LicenseValidator.validateRow(activeRow, "user-123", after31Days, "dev-123")
        assertTrue(expiredRowResult is LicenseValidationResult.Invalid)

        val lifetimeRow = RemoteLicenseDto(
            codigo = "TF-VIP-93014",
            tipo = "VITALICIA",
            activa = true,
            userId = "user-123",
            deviceId = "dev-123",
            fechaVencimiento = null
        )
        val lifetimeResult = LicenseValidator.validateRow(lifetimeRow, "user-123", after31Days, "dev-123")
        assertTrue(lifetimeResult is LicenseValidationResult.Valid)
        val lifetimeState = (lifetimeResult as LicenseValidationResult.Valid).license
        assertTrue(lifetimeState.isLifetime)
        assertTrue(lifetimeState.isCurrentlyActive(after31Days))
    }

    @Test
    fun adminLicenseGenerator_createsAndInsertsMonthlyAndLifetimeLicensesInSupabase() = runBlocking {
        val monthlyCode = AdminLicenseGenerator.generateCode(AdminLicensePlanType.MENSUAL, Random(42))
        val lifetimeCode = AdminLicenseGenerator.generateCode(AdminLicensePlanType.VITALICIA, Random(42))
        assertTrue(Regex("""^TF-MES-\d{5}$""").matches(monthlyCode))
        assertTrue(Regex("""^TF-VIP-\d{5}$""").matches(lifetimeCode))

        val capturedRequests = mutableListOf<Triple<String, String?, String>>()
        val mockHttp = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val req = chain.request()
                val buf = Buffer()
                req.body?.writeTo(buf)
                val reqBody = buf.readUtf8()
                capturedRequests.add(Triple(req.url.encodedPath, req.header("Authorization"), reqBody))
                Response.Builder()
                    .request(req)
                    .protocol(Protocol.HTTP_1_1)
                    .code(201)
                    .message("Created")
                    .body("[]".toResponseBody("application/json".toMediaType()))
                    .build()
            }
            .build()

        val client = SupabaseSyncClient(client = mockHttp)
        val store = FakeSyncStore(
            CloudSyncConfig(
                supabaseUrl = CloudSyncDefaults.DEFAULT_SUPABASE_URL,
                supabaseAnonKey = "sb_publishable_admin_key",
                tallerId = "mi_taller"
            )
        )
        val manager = SupabaseSyncManager(
            store = store,
            client = client,
            localData = EmptyLocalSyncDataSource()
        )

        val fixedNow = 1780000000000L
        val monthlyState = manager.generateAndInsertVipLicense(
            planType = AdminLicensePlanType.MENSUAL,
            nowMillis = fixedNow,
            random = Random(7)
        )
        assertTrue(monthlyState is AdminLicenseGenUiState.Success)
        val monthlySuccess = monthlyState as AdminLicenseGenUiState.Success
        assertTrue(monthlySuccess.codigo.startsWith("TF-MES-"))
        assertTrue(!monthlySuccess.fechaVencimientoIso.isNullOrBlank())

        val lifetimeState = manager.generateAndInsertVipLicense(
            planType = AdminLicensePlanType.VITALICIA,
            nowMillis = fixedNow,
            random = Random(9)
        )
        assertTrue(lifetimeState is AdminLicenseGenUiState.Success)
        val lifetimeSuccess = lifetimeState as AdminLicenseGenUiState.Success
        assertTrue(lifetimeSuccess.codigo.startsWith("TF-VIP-"))
        assertNull(lifetimeSuccess.fechaVencimientoIso)

        assertEquals(2, capturedRequests.size)
        assertEquals("/rest/v1/licencias", capturedRequests[0].first)
        assertEquals("Bearer sb_publishable_admin_key", capturedRequests[0].second)
        assertTrue(capturedRequests[0].third.contains("\"tipo\":\"MENSUAL\""))
        assertTrue(capturedRequests[0].third.contains("\"activa\":true"))
        assertTrue(capturedRequests[1].third.contains("\"tipo\":\"VITALICIA\""))
        assertTrue(capturedRequests[1].third.contains("\"fecha_vencimiento\":null"))
    }

    private class FakeSyncStore(initialConfig: CloudSyncConfig) : CloudSyncStore {
        private val cfg = MutableStateFlow(initialConfig)
        private val auth = MutableStateFlow(SupabaseAuthSession())
        private val lic = MutableStateFlow(VipLicenseState())
        private val trial = MutableStateFlow(VipTrialState())
        private val dev = MutableStateFlow("test-device")
        private val beta = MutableStateFlow(false)
        private val lastSeen = MutableStateFlow("")
        private val geminiKey = MutableStateFlow("")
        private val aiSettings = MutableStateFlow(AiEngineSettings())
        private var queue = PendingSyncQueue()

        override val configFlow: Flow<CloudSyncConfig> = cfg
        override val authSessionFlow: Flow<SupabaseAuthSession> = auth
        override val vipLicenseFlow: Flow<VipLicenseState> = lic
        override val trialStateFlow: Flow<VipTrialState> = trial
        override val deviceIdFlow: Flow<String> = dev
        override val testerBetaModeFlow: Flow<Boolean> = beta
        override val lastSeenVersionFlow: Flow<String> = lastSeen
        override val geminiPhotoApiKeyFlow: Flow<String> = geminiKey
        override val aiEngineSettingsFlow: Flow<AiEngineSettings> = aiSettings

        override suspend fun getConfig(): CloudSyncConfig = cfg.value
        override suspend fun saveConfig(supabaseUrl: String, supabaseAnonKey: String, tallerId: String) {
            cfg.value = cfg.value.copy(supabaseUrl = supabaseUrl, supabaseAnonKey = supabaseAnonKey, tallerId = tallerId)
        }
        override suspend fun saveVipPurchaseUrl(vipPurchaseUrl: String) {}
        override suspend fun updateLastSyncStatus(syncedAtMillis: Long, message: String) {}
        override suspend fun getAuthSession(): SupabaseAuthSession = auth.value
        override suspend fun saveAuthSession(session: SupabaseAuthSession) { auth.value = session }
        override suspend fun clearAuthSession() { auth.value = SupabaseAuthSession() }
        override suspend fun getVipLicense(): VipLicenseState = lic.value
        override suspend fun saveVipLicense(license: VipLicenseState) { lic.value = license }
        override suspend fun clearVipLicense() { lic.value = VipLicenseState() }
        override suspend fun getTrialState(): VipTrialState = trial.value
        override suspend fun saveTrialState(trial: VipTrialState) { this.trial.value = trial }
        override suspend fun getOrCreateDeviceId(): String = dev.value
        override suspend fun isTesterBetaMode(): Boolean = beta.value
        override suspend fun setTesterBetaMode(enabled: Boolean) { beta.value = enabled }
        override suspend fun getLastSeenVersion(): String = lastSeen.value
        override suspend fun saveLastSeenVersion(version: String) { lastSeen.value = version.trim() }
        override suspend fun getGeminiPhotoApiKey(): String = geminiKey.value
        override suspend fun saveGeminiPhotoApiKey(apiKey: String) {
            geminiKey.value = apiKey.trim()
            aiSettings.value = aiSettings.value.copy(geminiApiKey = apiKey.trim())
        }
        override suspend fun getAiEngineSettings(): AiEngineSettings = aiSettings.value
        override suspend fun saveAiEngineSettings(settings: AiEngineSettings) {
            aiSettings.value = settings
            geminiKey.value = settings.geminiApiKey.trim()
        }
        override suspend fun getPendingQueue(): PendingSyncQueue = queue
        override suspend fun savePendingQueue(queue: PendingSyncQueue) { this.queue = queue }
        override suspend fun enqueueOrder(dto: RemoteOrderDto) {}
        override suspend fun enqueueSparePart(dto: RemoteSparePartDto) {}
        override suspend fun enqueueCashMovement(dto: RemoteCashMovementDto) {}
        override suspend fun enqueueTarifario(dto: RemoteTarifarioDto) {}
        override suspend fun clearAllPending() { queue = PendingSyncQueue() }
    }

    private class EmptyLocalSyncDataSource : LocalSyncDataSource {
        override suspend fun getOrdersSnapshot(): List<RepairOrder> = emptyList()
        override suspend fun upsertOrderFromSync(order: RepairOrder) {}
        override suspend fun deleteOrderByCodeFromSync(orderCode: String) {}
        override suspend fun getSparePartsSnapshot(): List<SparePart> = emptyList()
        override suspend fun upsertSparePartFromSync(part: SparePart) {}
        override suspend fun deleteSparePartByKeyFromSync(name: String, compatibleModel: String) {}
        override suspend fun getCashMovementsSnapshot(): List<CashMovement> = emptyList()
        override suspend fun insertCashMovementFromSync(movement: CashMovement) {}
        override suspend fun deleteCashMovementByKeyFromSync(
            type: CashMovementType,
            timestampMillis: Long,
            amount: Double,
            description: String
        ) {}
        override suspend fun getTarifarioSnapshot(): List<TarifarioItem> = emptyList()
        override suspend fun upsertTarifarioFromSync(item: TarifarioItem) {}
        override suspend fun deleteTarifarioByKeyFromSync(name: String, category: String) {}
    }
}
