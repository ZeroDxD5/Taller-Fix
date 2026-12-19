package com.example.sync

import com.example.data.CashMovementRepository
import com.example.data.RepairOrderRepository
import com.example.data.SparePartRepository
import com.example.data.TarifarioRepository
import com.example.model.AiEngineSettings
import com.example.model.CashMovement
import com.example.model.CashMovementType
import com.example.model.RepairOrder
import com.example.model.SparePart
import com.example.model.TarifarioItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.Locale

interface LocalSyncDataSource {
    suspend fun getOrdersSnapshot(): List<RepairOrder>
    suspend fun upsertOrderFromSync(order: RepairOrder)
    suspend fun deleteOrderByCodeFromSync(orderCode: String)

    suspend fun getSparePartsSnapshot(): List<SparePart>
    suspend fun upsertSparePartFromSync(part: SparePart)
    suspend fun deleteSparePartByKeyFromSync(name: String, compatibleModel: String)

    suspend fun getCashMovementsSnapshot(): List<CashMovement>
    suspend fun insertCashMovementFromSync(movement: CashMovement)
    suspend fun deleteCashMovementByKeyFromSync(
        type: CashMovementType,
        timestampMillis: Long,
        amount: Double,
        description: String
    )

    suspend fun getTarifarioSnapshot(): List<TarifarioItem>
    suspend fun upsertTarifarioFromSync(item: TarifarioItem)
    suspend fun deleteTarifarioByKeyFromSync(name: String, category: String)
}

class RepositoryLocalSyncDataSource(
    private val orderRepository: RepairOrderRepository,
    private val sparePartRepository: SparePartRepository,
    private val cashMovementRepository: CashMovementRepository?,
    private val tarifarioRepository: TarifarioRepository? = null
) : LocalSyncDataSource {
    override suspend fun getOrdersSnapshot(): List<RepairOrder> =
        orderRepository.getAllOrdersSnapshot()

    override suspend fun upsertOrderFromSync(order: RepairOrder) =
        orderRepository.upsertOrderFromSync(order)

    override suspend fun deleteOrderByCodeFromSync(orderCode: String) =
        orderRepository.deleteOrderByCodeFromSync(orderCode)

    override suspend fun getSparePartsSnapshot(): List<SparePart> =
        sparePartRepository.getAllSparePartsSnapshot()

    override suspend fun upsertSparePartFromSync(part: SparePart) =
        sparePartRepository.upsertPartFromSync(part)

    override suspend fun deleteSparePartByKeyFromSync(name: String, compatibleModel: String) =
        sparePartRepository.deletePartBySyncKeyFromSync(name, compatibleModel)

    override suspend fun getCashMovementsSnapshot(): List<CashMovement> =
        cashMovementRepository?.getAllMovementsSnapshot().orEmpty()

    override suspend fun insertCashMovementFromSync(movement: CashMovement) {
        cashMovementRepository?.insertMovementFromSync(movement)
    }

    override suspend fun deleteCashMovementByKeyFromSync(
        type: CashMovementType,
        timestampMillis: Long,
        amount: Double,
        description: String
    ) {
        cashMovementRepository?.deleteMovementBySyncKeyFromSync(type, timestampMillis, amount, description)
    }

    override suspend fun getTarifarioSnapshot(): List<TarifarioItem> =
        tarifarioRepository?.getAllSnapshot().orEmpty()

    override suspend fun upsertTarifarioFromSync(item: TarifarioItem) {
        tarifarioRepository?.upsertFromSync(item)
    }

    override suspend fun deleteTarifarioByKeyFromSync(name: String, category: String) {
        tarifarioRepository?.deleteBySyncKeyFromSync(name, category)
    }
}

class SupabaseSyncManager(
    private val store: CloudSyncStore,
    private val client: SupabaseSyncClient,
    private val localData: LocalSyncDataSource
) {
    private val syncMutex = Mutex()
    private val trialMutex = Mutex()

    val configFlow: Flow<CloudSyncConfig> = store.configFlow
    val authSessionFlow: Flow<SupabaseAuthSession> = store.authSessionFlow
    val vipLicenseFlow: Flow<VipLicenseState> = store.vipLicenseFlow
    val trialStateFlow: Flow<VipTrialState> = store.trialStateFlow
    val deviceIdFlow: Flow<String> = store.deviceIdFlow
    val testerBetaModeFlow: Flow<Boolean> = store.testerBetaModeFlow
    val lastSeenVersionFlow: Flow<String> = store.lastSeenVersionFlow
    val geminiPhotoApiKeyFlow: Flow<String> = store.geminiPhotoApiKeyFlow
    val aiEngineSettingsFlow: Flow<AiEngineSettings> = store.aiEngineSettingsFlow

    suspend fun getConfig(): CloudSyncConfig = store.getConfig()

    suspend fun getAuthSession(): SupabaseAuthSession = store.getAuthSession()

    suspend fun getVipLicense(): VipLicenseState = store.getVipLicense()

    suspend fun getTrialState(): VipTrialState = store.getTrialState()

    suspend fun ensureDeviceIdInitialized(): String = store.getOrCreateDeviceId()

    suspend fun isTesterBetaMode(): Boolean = store.isTesterBetaMode()

    suspend fun setTesterBetaMode(enabled: Boolean) {
        store.setTesterBetaMode(enabled)
    }

    suspend fun getLastSeenVersion(): String = store.getLastSeenVersion()

    suspend fun saveLastSeenVersion(version: String) {
        store.saveLastSeenVersion(version)
    }

    suspend fun getGeminiPhotoApiKey(): String = store.getGeminiPhotoApiKey()

    suspend fun saveGeminiPhotoApiKey(apiKey: String) {
        store.saveGeminiPhotoApiKey(apiKey)
    }

    suspend fun getAiEngineSettings(): AiEngineSettings = store.getAiEngineSettings()

    suspend fun saveAiEngineSettings(settings: AiEngineSettings) {
        store.saveAiEngineSettings(settings)
    }

    suspend fun isVipActiveNow(nowMillis: Long = System.currentTimeMillis()): Boolean =
        store.isTesterBetaMode() ||
            store.getVipLicense().isCurrentlyActive(nowMillis) ||
            store.getTrialState().isCurrentlyActive(nowMillis)

    suspend fun ensureOrCheckFreeTrial(nowMillis: Long = System.currentTimeMillis()): VipTrialState =
        trialMutex.withLock {
            val config = store.getConfig()
            if (!config.hasValidKey) {
                return@withLock store.getTrialState()
            }
            if (store.getVipLicense().isCurrentlyActive(nowMillis)) {
                return@withLock store.getTrialState()
            }
            val deviceId = store.getOrCreateDeviceId()
            val session = store.getAuthSession()
            val userId = session.userId.trim()

            val byDeviceRes = client.fetchVipTrialByDeviceId(config, deviceId)
            if (byDeviceRes is SupabaseResult.Failure) {
                return@withLock store.getTrialState()
            }
            var existingRows = (byDeviceRes as SupabaseResult.Success).data
            if (existingRows.isEmpty() && userId.isNotBlank()) {
                val byUserRes = client.fetchVipTrialByUserId(config, userId)
                if (byUserRes is SupabaseResult.Failure) {
                    return@withLock store.getTrialState()
                }
                existingRows = (byUserRes as SupabaseResult.Success).data
            }

            if (existingRows.isNotEmpty()) {
                val latest = existingRows.maxByOrNull {
                    LicenseValidator.parseExpiryMillis(it.fechaFin) ?: 0L
                } ?: existingRows.first()
                val updated = VipTrialEvaluator.fromRemoteDto(latest, nowMillis)
                store.saveTrialState(updated)
                return@withLock updated
            }

            val insertDto = VipTrialEvaluator.buildNewTrialInsert(
                deviceId = deviceId,
                userId = userId.ifBlank { null },
                nowMillis = nowMillis
            )
            return@withLock when (val createRes = client.createVipTrial(config, insertDto)) {
                is SupabaseResult.Success -> {
                    val createdState = VipTrialEvaluator.fromRemoteDto(createRes.data, nowMillis)
                    store.saveTrialState(createdState)
                    createdState
                }
                is SupabaseResult.Failure -> {
                    if (createRes.httpCode == 409) {
                        val retryFetch = client.fetchVipTrialByDeviceId(config, deviceId)
                        if (retryFetch is SupabaseResult.Success && retryFetch.data.isNotEmpty()) {
                            val existing = VipTrialEvaluator.fromRemoteDto(retryFetch.data.first(), nowMillis)
                            store.saveTrialState(existing)
                            existing
                        } else {
                            store.getTrialState()
                        }
                    } else {
                        store.getTrialState()
                    }
                }
            }
        }

    suspend fun saveConfig(supabaseUrl: String, supabaseAnonKey: String, tallerId: String) {
        store.saveConfig(supabaseUrl, supabaseAnonKey, tallerId)
    }

    suspend fun saveVipPurchaseUrl(vipPurchaseUrl: String) {
        store.saveVipPurchaseUrl(vipPurchaseUrl)
    }

    suspend fun signUp(
        email: String,
        password: String,
        nowMillis: Long = System.currentTimeMillis()
    ): AuthUiState {
        val config = store.getConfig()
        client.validateConfig(config)?.let { return AuthUiState.Error(it) }
        return when (val res = client.signUp(config, email, password)) {
            is SupabaseResult.Failure -> AuthUiState.Error(res.message)
            is SupabaseResult.Success -> when (val data = res.data) {
                is AuthAttemptResult.PendingEmailConfirmation -> AuthUiState.Success(data.message)
                is AuthAttemptResult.Authenticated -> {
                    store.saveAuthSession(data.session)
                    val recoveryNote = restoreVipAndRecoverCloudData(config, data.session, nowMillis)
                    AuthUiState.Success("Cuenta creada e iniciada ✓ $recoveryNote".trim())
                }
            }
        }
    }

    suspend fun signIn(
        email: String,
        password: String,
        nowMillis: Long = System.currentTimeMillis()
    ): AuthUiState {
        val config = store.getConfig()
        client.validateConfig(config)?.let { return AuthUiState.Error(it) }
        return when (val res = client.signIn(config, email, password)) {
            is SupabaseResult.Failure -> AuthUiState.Error(res.message)
            is SupabaseResult.Success -> {
                val session = res.data
                store.saveAuthSession(session)
                val recoveryNote = restoreVipAndRecoverCloudData(config, session, nowMillis)
                AuthUiState.Success("Sesión iniciada ✓ $recoveryNote".trim())
            }
        }
    }

    suspend fun signOut() {
        store.clearAuthSession()
        store.clearVipLicense()
    }

    suspend fun refreshLinkedLicense(nowMillis: Long = System.currentTimeMillis()): LicenseUiState {
        val config = store.getConfig()
        client.validateConfig(config)?.let { return LicenseUiState.Error(it) }
        val session = store.getAuthSession()
        if (!session.isLoggedIn) {
            return LicenseUiState.Error("Inicia sesión en Mi Cuenta TallerFix para verificar tu licencia.")
        }
        val deviceId = store.getOrCreateDeviceId()
        return when (val res = client.fetchActiveLicensesByUserId(config, session.userId)) {
            is SupabaseResult.Failure -> LicenseUiState.Error(res.message)
            is SupabaseResult.Success -> {
                val best = LicenseValidator.pickBestActiveLicense(
                    rows = res.data,
                    currentUserId = session.userId,
                    nowMillis = nowMillis,
                    currentDeviceId = deviceId
                )
                if (best != null) {
                    val matchedRow = res.data.firstOrNull {
                        it.codigo.trim().uppercase(Locale.ROOT) == best.codigo
                    }
                    if (matchedRow?.deviceId.isNullOrBlank()) {
                        client.claimLicenseForUser(
                            config = config,
                            codigo = best.codigo,
                            userId = session.userId,
                            deviceId = deviceId
                        )
                    }
                    store.saveVipLicense(best)
                    LicenseUiState.Success("Licencia VIP restaurada: ${best.statusDetail(nowMillis)}")
                } else {
                    val hasDeviceLockedRow = res.data.any { row ->
                        val assignedDev = row.deviceId?.trim().orEmpty()
                        row.activa && assignedDev.isNotBlank() && assignedDev != deviceId
                    }
                    val current = store.getVipLicense()
                    if (current.linkedUserId.isNotBlank() && current.linkedUserId != session.userId) {
                        store.clearVipLicense()
                    }
                    LicenseUiState.Error(
                        if (hasDeviceLockedRow) {
                            "Esta licencia ya está vinculada a otro dispositivo."
                        } else {
                            "No se encontró una licencia VIP activa vinculada a esta cuenta."
                        }
                    )
                }
            }
        }
    }

    suspend fun activateLicenseCode(
        rawCode: String,
        nowMillis: Long = System.currentTimeMillis()
    ): LicenseUiState {
        val config = store.getConfig()
        client.validateConfig(config)?.let { return LicenseUiState.Error(it) }
        val cleanCode = rawCode.trim().uppercase(Locale.ROOT)
        if (cleanCode.isBlank()) {
            return LicenseUiState.Error("Ingresa un Código de Activación (ej. TALLER-VIP-2026).")
        }
        val session = store.getAuthSession()
        if (!session.isLoggedIn) {
            return LicenseUiState.Error("Inicia sesión o crea tu cuenta en Mi Cuenta TallerFix para vincular tu licencia.")
        }
        val deviceId = store.getOrCreateDeviceId()

        val lookupRes = client.fetchLicenseByCode(config, cleanCode)
        if (lookupRes is SupabaseResult.Failure) {
            return LicenseUiState.Error(lookupRes.message)
        }
        val rows = (lookupRes as SupabaseResult.Success).data
        if (rows.isEmpty()) {
            return LicenseUiState.Error("El código \"$cleanCode\" no existe o no es válido.")
        }
        val row = rows.first()
        when (val validation = LicenseValidator.validateRow(row, session.userId, nowMillis, deviceId)) {
            is LicenseValidationResult.Invalid -> return LicenseUiState.Error(validation.reason)
            is LicenseValidationResult.Valid -> {
                val patchRes = client.claimLicenseForUser(
                    config = config,
                    codigo = cleanCode,
                    userId = session.userId,
                    deviceId = deviceId
                )
                if (patchRes is SupabaseResult.Failure) {
                    return LicenseUiState.Error(patchRes.message)
                }
                store.saveVipLicense(validation.license)
                return LicenseUiState.Success("TallerFix VIP Activo ✓ (${validation.license.statusDetail(nowMillis)})")
            }
        }
    }

    suspend fun generateAndInsertVipLicense(
        planType: AdminLicensePlanType,
        nowMillis: Long = System.currentTimeMillis(),
        random: kotlin.random.Random = kotlin.random.Random.Default
    ): AdminLicenseGenUiState {
        val config = store.getConfig()
        client.validateConfig(config)?.let { return AdminLicenseGenUiState.Error(it) }

        val expiresIso = when (planType) {
            AdminLicensePlanType.MENSUAL -> AdminLicenseGenerator.computeMonthlyExpiryIso(nowMillis)
            AdminLicensePlanType.VITALICIA -> null
        }
        val expiresMillis = when (planType) {
            AdminLicensePlanType.MENSUAL -> AdminLicenseGenerator.computeMonthlyExpiryMillis(nowMillis)
            AdminLicensePlanType.VITALICIA -> null
        }

        var lastError: AdminLicenseGenUiState.Error? = null
        repeat(2) {
            val code = AdminLicenseGenerator.generateCode(planType, random)
            when (val res = client.createLicense(
                config = config,
                codigo = code,
                tipo = planType.apiTipo,
                activa = true,
                fechaVencimiento = expiresIso
            )) {
                is SupabaseResult.Success -> {
                    return AdminLicenseGenUiState.Success(
                        codigo = code,
                        planType = planType,
                        fechaVencimientoIso = expiresIso,
                        fechaVencimientoMillis = expiresMillis,
                        message = "Código $code guardado en Supabase ✓"
                    )
                }
                is SupabaseResult.Failure -> {
                    val err = AdminLicenseGenUiState.Error(res.message)
                    lastError = err
                    if (res.httpCode != 409) {
                        return err
                    }
                }
            }
        }
        return lastError ?: AdminLicenseGenUiState.Error("No se pudo crear la licencia en Supabase.")
    }

    suspend fun submitProblemReport(
        categoria: String,
        mensaje: String,
        versionApp: String,
        dispositivo: String
    ): ReportSubmitUiState {
        val cleanCategory = categoria.trim().ifBlank { "Error / Falla técnica" }
        val cleanMsg = mensaje.trim()
        if (cleanMsg.isBlank()) {
            return ReportSubmitUiState.Error(
                message = "Escribe un comentario antes de enviar el reporte.",
                category = cleanCategory,
                attemptedText = mensaje
            )
        }
        val config = store.getConfig()
        client.validateConfig(config)?.let { validationErr ->
            return ReportSubmitUiState.Error(
                message = "$validationErr También puedes avisar por WhatsApp.",
                category = cleanCategory,
                attemptedText = cleanMsg
            )
        }
        val session = store.getAuthSession()
        val payload = RemoteProblemReportInsertDto(
            userId = session.userId.takeIf { it.isNotBlank() },
            emailUsuario = session.email.ifBlank { "Invitado" },
            versionApp = versionApp.trim(),
            dispositivo = dispositivo.trim(),
            categoria = cleanCategory,
            mensaje = cleanMsg
        )
        return when (val res = client.submitProblemReport(config, payload)) {
            is SupabaseResult.Success -> ReportSubmitUiState.Success(
                message = "¡Gracias! Tu reporte fue enviado al desarrollador ✓",
                category = cleanCategory,
                submittedText = cleanMsg
            )
            is SupabaseResult.Failure -> ReportSubmitUiState.Error(
                message = "${res.message}. Si es urgente, avisa por WhatsApp.",
                category = cleanCategory,
                attemptedText = cleanMsg
            )
        }
    }

    suspend fun fetchAdminProblemReports(): AdminReportsUiState {
        val config = store.getConfig()
        client.validateConfig(config)?.let { return AdminReportsUiState.Error(it) }
        return when (val res = client.fetchProblemReports(config)) {
            is SupabaseResult.Success -> AdminReportsUiState.Success(res.data)
            is SupabaseResult.Failure -> AdminReportsUiState.Error(res.message)
        }
    }

    private suspend fun restoreVipAndRecoverCloudData(
        config: CloudSyncConfig,
        session: SupabaseAuthSession,
        nowMillis: Long
    ): String {
        var vipNote = ""
        val deviceId = store.getOrCreateDeviceId()
        when (val licRes = client.fetchActiveLicensesByUserId(config, session.userId)) {
            is SupabaseResult.Success -> {
                val best = LicenseValidator.pickBestActiveLicense(
                    rows = licRes.data,
                    currentUserId = session.userId,
                    nowMillis = nowMillis,
                    currentDeviceId = deviceId
                )
                if (best != null) {
                    val matchedRow = licRes.data.firstOrNull {
                        it.codigo.trim().uppercase(Locale.ROOT) == best.codigo
                    }
                    if (matchedRow?.deviceId.isNullOrBlank()) {
                        client.claimLicenseForUser(
                            config = config,
                            codigo = best.codigo,
                            userId = session.userId,
                            deviceId = deviceId
                        )
                    }
                    store.saveVipLicense(best)
                    vipNote = "• Licencia VIP restaurada (${best.statusDetail(nowMillis)})."
                } else {
                    val hasDeviceLockedRow = licRes.data.any { row ->
                        val assignedDev = row.deviceId?.trim().orEmpty()
                        row.activa && assignedDev.isNotBlank() && assignedDev != deviceId
                    }
                    val current = store.getVipLicense()
                    if (current.linkedUserId.isNotBlank() && current.linkedUserId != session.userId) {
                        store.clearVipLicense()
                    }
                    if (hasDeviceLockedRow) {
                        vipNote = "• Esta licencia ya está vinculada a otro dispositivo."
                    } else {
                        val trialState = ensureOrCheckFreeTrial(nowMillis)
                        if (trialState.isCurrentlyActive(nowMillis)) {
                            vipNote = "• ${trialState.activeBannerText(nowMillis)}."
                        }
                    }
                }
            }
            is SupabaseResult.Failure -> {
                val trialState = ensureOrCheckFreeTrial(nowMillis)
                if (trialState.isCurrentlyActive(nowMillis)) {
                    vipNote = "• ${trialState.activeBannerText(nowMillis)}."
                }
            }
        }

        return when (val syncRes = syncAll(nowMillis = nowMillis, requireVipForSync = false)) {
            is CloudSyncUiState.Success -> "Datos recuperados de la nube ✓ $vipNote".trim()
            is CloudSyncUiState.Error -> "(Respaldo pendiente: ${syncRes.message}) $vipNote".trim()
            else -> vipNote
        }
    }

    suspend fun pushOrderUpsert(order: RepairOrder) {
        val config = store.getConfig()
        if (!config.hasValidKey || !isVipActiveNow()) return
        val session = store.getAuthSession()
        val uid = session.userId.takeIf { it.isNotBlank() }
        val dto = order.toRemoteDto(tallerId = config.normalizedTallerId, eliminado = false, userId = uid)
        store.enqueueOrder(dto)
        val result = client.upsertOrders(config, listOf(dto))
        if (result is SupabaseResult.Success) {
            removePendingOrder(dto.id)
        }
    }

    suspend fun pushOrderDelete(order: RepairOrder) {
        val config = store.getConfig()
        if (!config.hasValidKey || !isVipActiveNow()) return
        val session = store.getAuthSession()
        val uid = session.userId.takeIf { it.isNotBlank() }
        val dto = order.toRemoteDto(
            tallerId = config.normalizedTallerId,
            eliminado = true,
            overrideUpdatedAt = System.currentTimeMillis(),
            userId = uid
        )
        store.enqueueOrder(dto)
        val result = client.upsertOrders(config, listOf(dto))
        if (result is SupabaseResult.Success) {
            removePendingOrder(dto.id)
        }
    }

    suspend fun pushSparePartUpsert(part: SparePart) {
        val config = store.getConfig()
        if (!config.hasValidKey || !isVipActiveNow()) return
        val session = store.getAuthSession()
        val uid = session.userId.takeIf { it.isNotBlank() }
        val dto = part.toRemoteDto(tallerId = config.normalizedTallerId, eliminado = false, userId = uid)
        store.enqueueSparePart(dto)
        val result = client.upsertSpareParts(config, listOf(dto))
        if (result is SupabaseResult.Success) {
            removePendingSparePart(dto.id)
        }
    }

    suspend fun pushSparePartDelete(part: SparePart) {
        val config = store.getConfig()
        if (!config.hasValidKey || !isVipActiveNow()) return
        val session = store.getAuthSession()
        val uid = session.userId.takeIf { it.isNotBlank() }
        val dto = part.toRemoteDto(
            tallerId = config.normalizedTallerId,
            eliminado = true,
            overrideUpdatedAt = System.currentTimeMillis(),
            userId = uid
        )
        store.enqueueSparePart(dto)
        val result = client.upsertSpareParts(config, listOf(dto))
        if (result is SupabaseResult.Success) {
            removePendingSparePart(dto.id)
        }
    }

    suspend fun pushCashMovementUpsert(movement: CashMovement) {
        val config = store.getConfig()
        if (!config.hasValidKey || !isVipActiveNow()) return
        val session = store.getAuthSession()
        val uid = session.userId.takeIf { it.isNotBlank() }
        val dto = movement.toRemoteDto(tallerId = config.normalizedTallerId, eliminado = false, userId = uid)
        store.enqueueCashMovement(dto)
        val result = client.upsertCashMovements(config, listOf(dto))
        if (result is SupabaseResult.Success) {
            removePendingCashMovement(dto.id)
        }
    }

    suspend fun pushCashMovementDelete(movement: CashMovement) {
        val config = store.getConfig()
        if (!config.hasValidKey || !isVipActiveNow()) return
        val session = store.getAuthSession()
        val uid = session.userId.takeIf { it.isNotBlank() }
        val dto = movement.toRemoteDto(
            tallerId = config.normalizedTallerId,
            eliminado = true,
            overrideUpdatedAt = System.currentTimeMillis(),
            userId = uid
        )
        store.enqueueCashMovement(dto)
        val result = client.upsertCashMovements(config, listOf(dto))
        if (result is SupabaseResult.Success) {
            removePendingCashMovement(dto.id)
        }
    }

    suspend fun pushTarifarioUpsert(item: TarifarioItem) {
        val config = store.getConfig()
        if (!config.hasValidKey || !isVipActiveNow()) return
        val session = store.getAuthSession()
        val uid = session.userId.takeIf { it.isNotBlank() }
        val dto = item.toRemoteDto(tallerId = config.normalizedTallerId, eliminado = false, userId = uid)
        store.enqueueTarifario(dto)
        val result = client.upsertTarifario(config, listOf(dto))
        if (result is SupabaseResult.Success) {
            removePendingTarifario(dto.id)
        }
    }

    suspend fun pushTarifarioBatchUpsert(items: List<TarifarioItem>) {
        if (items.isEmpty()) return
        val config = store.getConfig()
        if (!config.hasValidKey || !isVipActiveNow()) return
        val session = store.getAuthSession()
        val uid = session.userId.takeIf { it.isNotBlank() }
        val dtos = items.map { it.toRemoteDto(tallerId = config.normalizedTallerId, eliminado = false, userId = uid) }
        dtos.forEach { store.enqueueTarifario(it) }
        val result = client.upsertTarifario(config, dtos)
        if (result is SupabaseResult.Success) {
            val ids = dtos.map { it.id }.toSet()
            val current = store.getPendingQueue()
            store.savePendingQueue(current.copy(tarifario = current.tarifario - ids))
        }
    }

    suspend fun pushTarifarioDelete(item: TarifarioItem) {
        val config = store.getConfig()
        if (!config.hasValidKey || !isVipActiveNow()) return
        val session = store.getAuthSession()
        val uid = session.userId.takeIf { it.isNotBlank() }
        val dto = item.toRemoteDto(
            tallerId = config.normalizedTallerId,
            eliminado = true,
            overrideUpdatedAt = System.currentTimeMillis(),
            userId = uid
        )
        store.enqueueTarifario(dto)
        val result = client.upsertTarifario(config, listOf(dto))
        if (result is SupabaseResult.Success) {
            removePendingTarifario(dto.id)
        }
    }

    suspend fun syncAll(
        nowMillis: Long = System.currentTimeMillis(),
        requireVipForSync: Boolean = false
    ): CloudSyncUiState = syncMutex.withLock {
        val config = store.getConfig()
        client.validateConfig(config)?.let { validationErr ->
            store.updateLastSyncStatus(0L, validationErr)
            return@withLock CloudSyncUiState.Error(validationErr)
        }
        if (requireVipForSync && !isVipActiveNow(nowMillis)) {
            val msg = "La sincronización automática en la nube requiere TallerFix PRO / VIP."
            return@withLock CloudSyncUiState.Error(msg)
        }

        val session = store.getAuthSession()
        val userId = session.userId.takeIf { it.isNotBlank() }

        // 1. Push any queued offline mutations first
        val pending = store.getPendingQueue()
        var remainingPending = pending

        if (pending.orders.isNotEmpty()) {
            when (val res = client.upsertOrders(config, pending.orders.values.toList())) {
                is SupabaseResult.Failure -> {
                    store.updateLastSyncStatus(0L, res.message)
                    return@withLock CloudSyncUiState.Error(res.message)
                }
                is SupabaseResult.Success -> {
                    remainingPending = remainingPending.copy(orders = emptyMap())
                    store.savePendingQueue(remainingPending)
                }
            }
        }

        if (pending.spareParts.isNotEmpty()) {
            when (val res = client.upsertSpareParts(config, pending.spareParts.values.toList())) {
                is SupabaseResult.Failure -> {
                    store.updateLastSyncStatus(0L, res.message)
                    return@withLock CloudSyncUiState.Error(res.message)
                }
                is SupabaseResult.Success -> {
                    remainingPending = remainingPending.copy(spareParts = emptyMap())
                    store.savePendingQueue(remainingPending)
                }
            }
        }

        if (pending.cashMovements.isNotEmpty()) {
            when (val res = client.upsertCashMovements(config, pending.cashMovements.values.toList())) {
                is SupabaseResult.Failure -> {
                    store.updateLastSyncStatus(0L, res.message)
                    return@withLock CloudSyncUiState.Error(res.message)
                }
                is SupabaseResult.Success -> {
                    remainingPending = remainingPending.copy(cashMovements = emptyMap())
                    store.savePendingQueue(remainingPending)
                }
            }
        }

        if (pending.tarifario.isNotEmpty()) {
            when (val res = client.upsertTarifario(config, pending.tarifario.values.toList())) {
                is SupabaseResult.Failure -> {
                    if (res.httpCode != 404) {
                        store.updateLastSyncStatus(0L, res.message)
                        return@withLock CloudSyncUiState.Error(res.message)
                    }
                }
                is SupabaseResult.Success -> {
                    remainingPending = remainingPending.copy(tarifario = emptyMap())
                    store.savePendingQueue(remainingPending)
                }
            }
        }

        // 2. Pull remote snapshots scoped by user_id (if signed in) or taller_id
        val remoteOrdersRes = client.fetchOrders(config, userId = userId)
        if (remoteOrdersRes is SupabaseResult.Failure) {
            store.updateLastSyncStatus(0L, remoteOrdersRes.message)
            return@withLock CloudSyncUiState.Error(remoteOrdersRes.message)
        }
        val remotePartsRes = client.fetchSpareParts(config, userId = userId)
        if (remotePartsRes is SupabaseResult.Failure) {
            store.updateLastSyncStatus(0L, remotePartsRes.message)
            return@withLock CloudSyncUiState.Error(remotePartsRes.message)
        }
        val remoteMovementsRes = client.fetchCashMovements(config, userId = userId)
        if (remoteMovementsRes is SupabaseResult.Failure) {
            store.updateLastSyncStatus(0L, remoteMovementsRes.message)
            return@withLock CloudSyncUiState.Error(remoteMovementsRes.message)
        }

        val remoteOrders = (remoteOrdersRes as SupabaseResult.Success).data
        val remoteParts = (remotePartsRes as SupabaseResult.Success).data
        val remoteMovements = (remoteMovementsRes as SupabaseResult.Success).data

        val tallerId = config.normalizedTallerId

        // 3. Merge Orders (preserve offline/local-only records and push them up)
        val localOrders = localData.getOrdersSnapshot()
        val localOrdersByCode = localOrders.associateBy { it.orderCode.trim().uppercase(Locale.ROOT) }
        val remoteOrdersByCode = remoteOrders.associateBy {
            it.orderCode.trim().uppercase(Locale.ROOT)
                .ifBlank { it.id.substringAfter("__").trim().uppercase(Locale.ROOT) }
        }

        for ((code, remoteDto) in remoteOrdersByCode) {
            if (code.isBlank()) continue
            val local = localOrdersByCode[code]
            if (remoteDto.eliminado) {
                if (local != null && remoteDto.updatedAtMillis >= local.updatedAtMillis) {
                    localData.deleteOrderByCodeFromSync(code)
                }
            } else {
                if (local == null) {
                    localData.upsertOrderFromSync(remoteDto.toDomain(0L))
                } else if (remoteDto.updatedAtMillis > local.updatedAtMillis) {
                    localData.upsertOrderFromSync(remoteDto.toDomain(local.id))
                }
            }
        }

        val ordersToPushUp = localOrders.filter { local ->
            val code = local.orderCode.trim().uppercase(Locale.ROOT)
            val remote = remoteOrdersByCode[code]
            remote == null ||
                (remote.eliminado && local.updatedAtMillis > remote.updatedAtMillis) ||
                (!remote.eliminado && local.updatedAtMillis > remote.updatedAtMillis)
        }.map { it.toRemoteDto(tallerId = tallerId, eliminado = false, userId = userId) }

        if (ordersToPushUp.isNotEmpty()) {
            val pushRes = client.upsertOrders(config, ordersToPushUp)
            if (pushRes is SupabaseResult.Failure) {
                store.updateLastSyncStatus(0L, pushRes.message)
                return@withLock CloudSyncUiState.Error(pushRes.message)
            }
        }

        // 4. Merge Spare Parts
        val localParts = localData.getSparePartsSnapshot()
        val localPartsByKey = localParts.associateBy { SyncKeyHelper.sparePartKey(it.name, it.compatibleModel) }
        val remotePartsByKey = remoteParts.associateBy { SyncKeyHelper.sparePartKey(it.nombre, it.modeloCompatible) }

        for ((key, remoteDto) in remotePartsByKey) {
            if (remoteDto.nombre.isBlank()) continue
            val local = localPartsByKey[key]
            if (remoteDto.eliminado) {
                if (local != null && remoteDto.updatedAtMillis >= local.updatedAtMillis) {
                    localData.deleteSparePartByKeyFromSync(remoteDto.nombre, remoteDto.modeloCompatible)
                }
            } else {
                if (local == null) {
                    localData.upsertSparePartFromSync(remoteDto.toDomain(0L))
                } else if (remoteDto.updatedAtMillis > local.updatedAtMillis) {
                    localData.upsertSparePartFromSync(remoteDto.toDomain(local.id))
                }
            }
        }

        val partsToPushUp = localParts.filter { local ->
            val key = SyncKeyHelper.sparePartKey(local.name, local.compatibleModel)
            val remote = remotePartsByKey[key]
            remote == null ||
                (remote.eliminado && local.updatedAtMillis > remote.updatedAtMillis) ||
                (!remote.eliminado && local.updatedAtMillis > remote.updatedAtMillis)
        }.map { it.toRemoteDto(tallerId = tallerId, eliminado = false, userId = userId) }

        if (partsToPushUp.isNotEmpty()) {
            val pushRes = client.upsertSpareParts(config, partsToPushUp)
            if (pushRes is SupabaseResult.Failure) {
                store.updateLastSyncStatus(0L, pushRes.message)
                return@withLock CloudSyncUiState.Error(pushRes.message)
            }
        }

        // 5. Merge Cash Movements
        val localMovements = localData.getCashMovementsSnapshot()
        val localMovByKey = localMovements.associateBy {
            SyncKeyHelper.cashMovementKey(it.type, it.timestampMillis, it.amount, it.description)
        }
        val remoteMovByKey = remoteMovements.associateBy { dto ->
            val t = runCatching { CashMovementType.valueOf(dto.tipo.trim()) }
                .getOrDefault(CashMovementType.INGRESO_EXTRA)
            SyncKeyHelper.cashMovementKey(t, dto.timestampMillis, dto.monto, dto.descripcion)
        }

        for ((key, remoteDto) in remoteMovByKey) {
            val local = localMovByKey[key]
            if (remoteDto.eliminado) {
                if (local != null && remoteDto.updatedAtMillis >= local.timestampMillis) {
                    localData.deleteCashMovementByKeyFromSync(
                        type = local.type,
                        timestampMillis = local.timestampMillis,
                        amount = local.amount,
                        description = local.description
                    )
                }
            } else if (local == null && remoteDto.descripcion.isNotBlank()) {
                localData.insertCashMovementFromSync(remoteDto.toDomain(0L))
            }
        }

        val movementsToPushUp = localMovements.filter { local ->
            val key = SyncKeyHelper.cashMovementKey(local.type, local.timestampMillis, local.amount, local.description)
            val remote = remoteMovByKey[key]
            remote == null || (remote.eliminado && local.timestampMillis > remote.updatedAtMillis)
        }.map { it.toRemoteDto(tallerId = tallerId, eliminado = false, userId = userId) }

        if (movementsToPushUp.isNotEmpty()) {
            val pushRes = client.upsertCashMovements(config, movementsToPushUp)
            if (pushRes is SupabaseResult.Failure) {
                store.updateLastSyncStatus(0L, pushRes.message)
                return@withLock CloudSyncUiState.Error(pushRes.message)
            }
        }

        // 6. Merge Tarifario (gracefully skipped if table is not yet provisioned)
        when (val remoteTarifarioRes = client.fetchTarifario(config, userId = userId)) {
            is SupabaseResult.Failure -> {
                if (remoteTarifarioRes.httpCode != 404) {
                    store.updateLastSyncStatus(0L, remoteTarifarioRes.message)
                    return@withLock CloudSyncUiState.Error(remoteTarifarioRes.message)
                }
            }
            is SupabaseResult.Success -> {
                val remoteTarifario = remoteTarifarioRes.data
                val localTarifario = localData.getTarifarioSnapshot()
                val localTarifarioByKey = localTarifario.associateBy {
                    SyncKeyHelper.tarifarioKey(it.name, it.category)
                }
                val remoteTarifarioByKey = remoteTarifario.associateBy {
                    SyncKeyHelper.tarifarioKey(it.nombre, it.categoria)
                }

                for ((_, remoteDto) in remoteTarifarioByKey) {
                    if (remoteDto.nombre.isBlank()) continue
                    val key = SyncKeyHelper.tarifarioKey(remoteDto.nombre, remoteDto.categoria)
                    val local = localTarifarioByKey[key]
                    if (remoteDto.eliminado) {
                        if (local != null && remoteDto.updatedAtMillis >= local.updatedAtMillis) {
                            localData.deleteTarifarioByKeyFromSync(remoteDto.nombre, remoteDto.categoria)
                        }
                    } else {
                        if (local == null) {
                            localData.upsertTarifarioFromSync(remoteDto.toDomain(0L))
                        } else if (remoteDto.updatedAtMillis > local.updatedAtMillis) {
                            localData.upsertTarifarioFromSync(remoteDto.toDomain(local.id))
                        }
                    }
                }

                val tarifarioToPushUp = localTarifario.filter { local ->
                    val key = SyncKeyHelper.tarifarioKey(local.name, local.category)
                    val remote = remoteTarifarioByKey[key]
                    remote == null ||
                        (remote.eliminado && local.updatedAtMillis > remote.updatedAtMillis) ||
                        (!remote.eliminado && local.updatedAtMillis > remote.updatedAtMillis)
                }.map { it.toRemoteDto(tallerId = tallerId, eliminado = false, userId = userId) }

                if (tarifarioToPushUp.isNotEmpty()) {
                    val pushRes = client.upsertTarifario(config, tarifarioToPushUp)
                    if (pushRes is SupabaseResult.Failure && pushRes.httpCode != 404) {
                        store.updateLastSyncStatus(0L, pushRes.message)
                        return@withLock CloudSyncUiState.Error(pushRes.message)
                    }
                }
            }
        }

        val successMessage = "Conectado y sincronizado ✓"
        store.updateLastSyncStatus(nowMillis, successMessage)
        CloudSyncUiState.Success(message = successMessage, syncedAtMillis = nowMillis)
    }

    private suspend fun removePendingOrder(id: String) {
        val current = store.getPendingQueue()
        if (id in current.orders) {
            store.savePendingQueue(current.copy(orders = current.orders - id))
        }
    }

    private suspend fun removePendingSparePart(id: String) {
        val current = store.getPendingQueue()
        if (id in current.spareParts) {
            store.savePendingQueue(current.copy(spareParts = current.spareParts - id))
        }
    }

    private suspend fun removePendingCashMovement(id: String) {
        val current = store.getPendingQueue()
        if (id in current.cashMovements) {
            store.savePendingQueue(current.copy(cashMovements = current.cashMovements - id))
        }
    }

    private suspend fun removePendingTarifario(id: String) {
        val current = store.getPendingQueue()
        if (id in current.tarifario) {
            store.savePendingQueue(current.copy(tarifario = current.tarifario - id))
        }
    }
}
