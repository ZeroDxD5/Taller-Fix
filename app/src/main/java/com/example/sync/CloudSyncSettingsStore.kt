package com.example.sync

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.cloudSyncDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "tallerfix_cloud_sync"
)

interface CloudSyncStore {
    val configFlow: Flow<CloudSyncConfig>
    suspend fun getConfig(): CloudSyncConfig
    suspend fun saveConfig(supabaseUrl: String, supabaseAnonKey: String, tallerId: String)
    suspend fun updateLastSyncStatus(syncedAtMillis: Long, message: String)
    suspend fun getPendingQueue(): PendingSyncQueue
    suspend fun savePendingQueue(queue: PendingSyncQueue)
    suspend fun enqueueOrder(dto: RemoteOrderDto)
    suspend fun enqueueSparePart(dto: RemoteSparePartDto)
    suspend fun enqueueCashMovement(dto: RemoteCashMovementDto)
    suspend fun clearAllPending()
}

class DataStoreCloudSyncStore(
    private val context: Context,
    private val moshi: Moshi = Moshi.Builder().build()
) : CloudSyncStore {

    private object Keys {
        val SUPABASE_URL = stringPreferencesKey("supabase_url")
        val SUPABASE_ANON_KEY = stringPreferencesKey("supabase_anon_key")
        val TALLER_ID = stringPreferencesKey("taller_id")
        val LAST_SYNC_MILLIS = longPreferencesKey("last_sync_millis")
        val LAST_SYNC_MESSAGE = stringPreferencesKey("last_sync_message")
        val PENDING_ORDERS_JSON = stringPreferencesKey("pending_orders_json")
        val PENDING_PARTS_JSON = stringPreferencesKey("pending_parts_json")
        val PENDING_MOVEMENTS_JSON = stringPreferencesKey("pending_movements_json")
    }

    private val orderListAdapter = moshi.adapter<List<RemoteOrderDto>>(
        Types.newParameterizedType(List::class.java, RemoteOrderDto::class.java)
    ).serializeNulls()

    private val partListAdapter = moshi.adapter<List<RemoteSparePartDto>>(
        Types.newParameterizedType(List::class.java, RemoteSparePartDto::class.java)
    ).serializeNulls()

    private val movementListAdapter = moshi.adapter<List<RemoteCashMovementDto>>(
        Types.newParameterizedType(List::class.java, RemoteCashMovementDto::class.java)
    ).serializeNulls()

    private val safePreferences: Flow<Preferences> = context.cloudSyncDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }

    override val configFlow: Flow<CloudSyncConfig> = safePreferences.map { prefs ->
        mapPrefsToConfig(prefs)
    }

    override suspend fun getConfig(): CloudSyncConfig =
        mapPrefsToConfig(safePreferences.first())

    override suspend fun saveConfig(supabaseUrl: String, supabaseAnonKey: String, tallerId: String) {
        context.cloudSyncDataStore.edit { prefs ->
            prefs[Keys.SUPABASE_URL] = supabaseUrl.trim().ifBlank { CloudSyncDefaults.DEFAULT_SUPABASE_URL }
            prefs[Keys.SUPABASE_ANON_KEY] = supabaseAnonKey.trim()
            prefs[Keys.TALLER_ID] = tallerId.trim().ifBlank { CloudSyncDefaults.DEFAULT_TALLER_ID }
        }
    }

    override suspend fun updateLastSyncStatus(syncedAtMillis: Long, message: String) {
        context.cloudSyncDataStore.edit { prefs ->
            if (syncedAtMillis > 0L) {
                prefs[Keys.LAST_SYNC_MILLIS] = syncedAtMillis
            }
            prefs[Keys.LAST_SYNC_MESSAGE] = message
        }
    }

    override suspend fun getPendingQueue(): PendingSyncQueue {
        val prefs = safePreferences.first()
        val orders = parseOrderList(prefs[Keys.PENDING_ORDERS_JSON]).associateBy { it.id }
        val parts = parsePartList(prefs[Keys.PENDING_PARTS_JSON]).associateBy { it.id }
        val movements = parseMovementList(prefs[Keys.PENDING_MOVEMENTS_JSON]).associateBy { it.id }
        return PendingSyncQueue(
            orders = orders,
            spareParts = parts,
            cashMovements = movements
        )
    }

    override suspend fun savePendingQueue(queue: PendingSyncQueue) {
        context.cloudSyncDataStore.edit { prefs ->
            prefs[Keys.PENDING_ORDERS_JSON] = orderListAdapter.toJson(queue.orders.values.toList())
            prefs[Keys.PENDING_PARTS_JSON] = partListAdapter.toJson(queue.spareParts.values.toList())
            prefs[Keys.PENDING_MOVEMENTS_JSON] = movementListAdapter.toJson(queue.cashMovements.values.toList())
        }
    }

    override suspend fun enqueueOrder(dto: RemoteOrderDto) {
        context.cloudSyncDataStore.edit { prefs ->
            val map = parseOrderList(prefs[Keys.PENDING_ORDERS_JSON]).associateBy { it.id }.toMutableMap()
            map[dto.id] = dto
            prefs[Keys.PENDING_ORDERS_JSON] = orderListAdapter.toJson(map.values.toList())
        }
    }

    override suspend fun enqueueSparePart(dto: RemoteSparePartDto) {
        context.cloudSyncDataStore.edit { prefs ->
            val map = parsePartList(prefs[Keys.PENDING_PARTS_JSON]).associateBy { it.id }.toMutableMap()
            map[dto.id] = dto
            prefs[Keys.PENDING_PARTS_JSON] = partListAdapter.toJson(map.values.toList())
        }
    }

    override suspend fun enqueueCashMovement(dto: RemoteCashMovementDto) {
        context.cloudSyncDataStore.edit { prefs ->
            val map = parseMovementList(prefs[Keys.PENDING_MOVEMENTS_JSON]).associateBy { it.id }.toMutableMap()
            map[dto.id] = dto
            prefs[Keys.PENDING_MOVEMENTS_JSON] = movementListAdapter.toJson(map.values.toList())
        }
    }

    override suspend fun clearAllPending() {
        context.cloudSyncDataStore.edit { prefs ->
            prefs.remove(Keys.PENDING_ORDERS_JSON)
            prefs.remove(Keys.PENDING_PARTS_JSON)
            prefs.remove(Keys.PENDING_MOVEMENTS_JSON)
        }
    }

    private fun mapPrefsToConfig(prefs: Preferences): CloudSyncConfig {
        val url = prefs[Keys.SUPABASE_URL]?.takeIf { it.isNotBlank() }
            ?: CloudSyncDefaults.DEFAULT_SUPABASE_URL
        val key = prefs[Keys.SUPABASE_ANON_KEY] ?: ""
        val tallerId = prefs[Keys.TALLER_ID]?.takeIf { it.isNotBlank() }
            ?: CloudSyncDefaults.DEFAULT_TALLER_ID
        val lastMillis = prefs[Keys.LAST_SYNC_MILLIS] ?: 0L
        val lastMessage = prefs[Keys.LAST_SYNC_MESSAGE] ?: ""
        return CloudSyncConfig(
            supabaseUrl = url,
            supabaseAnonKey = key,
            tallerId = tallerId,
            lastSyncMillis = lastMillis,
            lastSyncMessage = lastMessage
        )
    }

    private fun parseOrderList(raw: String?): List<RemoteOrderDto> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching { orderListAdapter.fromJson(raw).orEmpty() }.getOrDefault(emptyList())
    }

    private fun parsePartList(raw: String?): List<RemoteSparePartDto> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching { partListAdapter.fromJson(raw).orEmpty() }.getOrDefault(emptyList())
    }

    private fun parseMovementList(raw: String?): List<RemoteCashMovementDto> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching { movementListAdapter.fromJson(raw).orEmpty() }.getOrDefault(emptyList())
    }
}
