package com.example.sync

import com.example.data.CashMovementRepository
import com.example.data.RepairOrderRepository
import com.example.data.SparePartRepository
import com.example.model.CashMovement
import com.example.model.CashMovementType
import com.example.model.RepairOrder
import com.example.model.SparePart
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
}

class RepositoryLocalSyncDataSource(
    private val orderRepository: RepairOrderRepository,
    private val sparePartRepository: SparePartRepository,
    private val cashMovementRepository: CashMovementRepository?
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
}

class SupabaseSyncManager(
    private val store: CloudSyncStore,
    private val client: SupabaseSyncClient,
    private val localData: LocalSyncDataSource
) {
    private val syncMutex = Mutex()

    val configFlow: Flow<CloudSyncConfig> = store.configFlow

    suspend fun getConfig(): CloudSyncConfig = store.getConfig()

    suspend fun saveConfig(supabaseUrl: String, supabaseAnonKey: String, tallerId: String) {
        store.saveConfig(supabaseUrl, supabaseAnonKey, tallerId)
    }

    suspend fun pushOrderUpsert(order: RepairOrder) {
        val config = store.getConfig()
        if (!config.hasValidKey) return
        val dto = order.toRemoteDto(tallerId = config.normalizedTallerId, eliminado = false)
        store.enqueueOrder(dto)
        val result = client.upsertOrders(config, listOf(dto))
        if (result is SupabaseResult.Success) {
            removePendingOrder(dto.id)
        }
    }

    suspend fun pushOrderDelete(order: RepairOrder) {
        val config = store.getConfig()
        if (!config.hasValidKey) return
        val dto = order.toRemoteDto(
            tallerId = config.normalizedTallerId,
            eliminado = true,
            overrideUpdatedAt = System.currentTimeMillis()
        )
        store.enqueueOrder(dto)
        val result = client.upsertOrders(config, listOf(dto))
        if (result is SupabaseResult.Success) {
            removePendingOrder(dto.id)
        }
    }

    suspend fun pushSparePartUpsert(part: SparePart) {
        val config = store.getConfig()
        if (!config.hasValidKey) return
        val dto = part.toRemoteDto(tallerId = config.normalizedTallerId, eliminado = false)
        store.enqueueSparePart(dto)
        val result = client.upsertSpareParts(config, listOf(dto))
        if (result is SupabaseResult.Success) {
            removePendingSparePart(dto.id)
        }
    }

    suspend fun pushSparePartDelete(part: SparePart) {
        val config = store.getConfig()
        if (!config.hasValidKey) return
        val dto = part.toRemoteDto(
            tallerId = config.normalizedTallerId,
            eliminado = true,
            overrideUpdatedAt = System.currentTimeMillis()
        )
        store.enqueueSparePart(dto)
        val result = client.upsertSpareParts(config, listOf(dto))
        if (result is SupabaseResult.Success) {
            removePendingSparePart(dto.id)
        }
    }

    suspend fun pushCashMovementUpsert(movement: CashMovement) {
        val config = store.getConfig()
        if (!config.hasValidKey) return
        val dto = movement.toRemoteDto(tallerId = config.normalizedTallerId, eliminado = false)
        store.enqueueCashMovement(dto)
        val result = client.upsertCashMovements(config, listOf(dto))
        if (result is SupabaseResult.Success) {
            removePendingCashMovement(dto.id)
        }
    }

    suspend fun pushCashMovementDelete(movement: CashMovement) {
        val config = store.getConfig()
        if (!config.hasValidKey) return
        val dto = movement.toRemoteDto(
            tallerId = config.normalizedTallerId,
            eliminado = true,
            overrideUpdatedAt = System.currentTimeMillis()
        )
        store.enqueueCashMovement(dto)
        val result = client.upsertCashMovements(config, listOf(dto))
        if (result is SupabaseResult.Success) {
            removePendingCashMovement(dto.id)
        }
    }

    suspend fun syncAll(nowMillis: Long = System.currentTimeMillis()): CloudSyncUiState = syncMutex.withLock {
        val config = store.getConfig()
        client.validateConfig(config)?.let { validationErr ->
            store.updateLastSyncStatus(0L, validationErr)
            return@withLock CloudSyncUiState.Error(validationErr)
        }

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

        // 2. Pull remote snapshots scoped by taller_id
        val remoteOrdersRes = client.fetchOrders(config)
        if (remoteOrdersRes is SupabaseResult.Failure) {
            store.updateLastSyncStatus(0L, remoteOrdersRes.message)
            return@withLock CloudSyncUiState.Error(remoteOrdersRes.message)
        }
        val remotePartsRes = client.fetchSpareParts(config)
        if (remotePartsRes is SupabaseResult.Failure) {
            store.updateLastSyncStatus(0L, remotePartsRes.message)
            return@withLock CloudSyncUiState.Error(remotePartsRes.message)
        }
        val remoteMovementsRes = client.fetchCashMovements(config)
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
        }.map { it.toRemoteDto(tallerId = tallerId, eliminado = false) }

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
        }.map { it.toRemoteDto(tallerId = tallerId, eliminado = false) }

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
        }.map { it.toRemoteDto(tallerId = tallerId, eliminado = false) }

        if (movementsToPushUp.isNotEmpty()) {
            val pushRes = client.upsertCashMovements(config, movementsToPushUp)
            if (pushRes is SupabaseResult.Failure) {
                store.updateLastSyncStatus(0L, pushRes.message)
                return@withLock CloudSyncUiState.Error(pushRes.message)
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
}
