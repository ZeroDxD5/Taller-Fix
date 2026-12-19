package com.example.sync

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AiEngineMode
import com.example.model.AiEngineSettings
import com.example.model.OfflineModelCatalog
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException
import java.util.UUID

private val Context.cloudSyncDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "tallerfix_cloud_sync"
)

interface CloudSyncStore {
    val configFlow: Flow<CloudSyncConfig>
    val authSessionFlow: Flow<SupabaseAuthSession>
    val vipLicenseFlow: Flow<VipLicenseState>
    val trialStateFlow: Flow<VipTrialState>
    val deviceIdFlow: Flow<String>
    val testerBetaModeFlow: Flow<Boolean>
    val lastSeenVersionFlow: Flow<String>
    val geminiPhotoApiKeyFlow: Flow<String>
    val aiEngineSettingsFlow: Flow<AiEngineSettings>
    suspend fun getConfig(): CloudSyncConfig
    suspend fun saveConfig(supabaseUrl: String, supabaseAnonKey: String, tallerId: String)
    suspend fun saveVipPurchaseUrl(vipPurchaseUrl: String)
    suspend fun updateLastSyncStatus(syncedAtMillis: Long, message: String)
    suspend fun getAuthSession(): SupabaseAuthSession
    suspend fun saveAuthSession(session: SupabaseAuthSession)
    suspend fun clearAuthSession()
    suspend fun getVipLicense(): VipLicenseState
    suspend fun saveVipLicense(license: VipLicenseState)
    suspend fun clearVipLicense()
    suspend fun getTrialState(): VipTrialState
    suspend fun saveTrialState(trial: VipTrialState)
    suspend fun getOrCreateDeviceId(): String
    suspend fun isTesterBetaMode(): Boolean
    suspend fun setTesterBetaMode(enabled: Boolean)
    suspend fun getLastSeenVersion(): String
    suspend fun saveLastSeenVersion(version: String)
    suspend fun getGeminiPhotoApiKey(): String
    suspend fun saveGeminiPhotoApiKey(apiKey: String)
    suspend fun getAiEngineSettings(): AiEngineSettings
    suspend fun saveAiEngineSettings(settings: AiEngineSettings)
    suspend fun getPendingQueue(): PendingSyncQueue
    suspend fun savePendingQueue(queue: PendingSyncQueue)
    suspend fun enqueueOrder(dto: RemoteOrderDto)
    suspend fun enqueueSparePart(dto: RemoteSparePartDto)
    suspend fun enqueueCashMovement(dto: RemoteCashMovementDto)
    suspend fun enqueueTarifario(dto: RemoteTarifarioDto)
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
        val VIP_PURCHASE_URL = stringPreferencesKey("vip_purchase_url")
        val PENDING_ORDERS_JSON = stringPreferencesKey("pending_orders_json")
        val PENDING_PARTS_JSON = stringPreferencesKey("pending_parts_json")
        val PENDING_MOVEMENTS_JSON = stringPreferencesKey("pending_movements_json")
        val PENDING_TARIFARIO_JSON = stringPreferencesKey("pending_tarifario_json")
        val AUTH_ACCESS_TOKEN = stringPreferencesKey("auth_access_token")
        val AUTH_REFRESH_TOKEN = stringPreferencesKey("auth_refresh_token")
        val AUTH_USER_ID = stringPreferencesKey("auth_user_id")
        val AUTH_USER_EMAIL = stringPreferencesKey("auth_user_email")
        val AUTH_LOGGED_IN_AT = longPreferencesKey("auth_logged_in_at")
        val VIP_IS_ACTIVE = booleanPreferencesKey("vip_is_active")
        val VIP_CODE = stringPreferencesKey("vip_code")
        val VIP_TYPE = stringPreferencesKey("vip_type")
        val VIP_EXPIRES_AT = longPreferencesKey("vip_expires_at")
        val VIP_LINKED_USER_ID = stringPreferencesKey("vip_linked_user_id")
        val VIP_LINKED_DEVICE_ID = stringPreferencesKey("vip_linked_device_id")
        val VIP_VALIDATED_AT = longPreferencesKey("vip_validated_at")
        val DEVICE_ID = stringPreferencesKey("device_id")
        val TESTER_BETA_MODE = booleanPreferencesKey("tester_beta_mode")
        val LAST_SEEN_VERSION = stringPreferencesKey("last_seen_version")
        val TRIAL_HAS_RECORD = booleanPreferencesKey("trial_has_record")
        val TRIAL_DEVICE_ID = stringPreferencesKey("trial_device_id")
        val TRIAL_USER_ID = stringPreferencesKey("trial_user_id")
        val TRIAL_STARTED_AT = longPreferencesKey("trial_started_at")
        val TRIAL_ENDS_AT = longPreferencesKey("trial_ends_at")
        val TRIAL_LAST_CHECKED_AT = longPreferencesKey("trial_last_checked_at")
        val GEMINI_PHOTO_API_KEY = stringPreferencesKey("gemini_photo_api_key")
        val AI_ENGINE_MODE = stringPreferencesKey("ai_engine_mode")
        val AI_OFFLINE_MODEL_PATH = stringPreferencesKey("ai_offline_model_path")
        val AI_OFFLINE_MODEL_NAME = stringPreferencesKey("ai_offline_model_name")
        val AI_OFFLINE_MODEL_SIZE = longPreferencesKey("ai_offline_model_size")
        val AI_OFFLINE_DOWNLOAD_URL = stringPreferencesKey("ai_offline_download_url")
        val AI_OLLAMA_BASE_URL = stringPreferencesKey("ai_ollama_base_url")
        val AI_OLLAMA_MODEL_NAME = stringPreferencesKey("ai_ollama_model_name")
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

    private val tarifarioListAdapter = moshi.adapter<List<RemoteTarifarioDto>>(
        Types.newParameterizedType(List::class.java, RemoteTarifarioDto::class.java)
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

    override val authSessionFlow: Flow<SupabaseAuthSession> = safePreferences.map { prefs ->
        mapPrefsToAuthSession(prefs)
    }

    override val vipLicenseFlow: Flow<VipLicenseState> = safePreferences.map { prefs ->
        mapPrefsToVipLicense(prefs)
    }

    override val trialStateFlow: Flow<VipTrialState> = safePreferences.map { prefs ->
        mapPrefsToTrialState(prefs)
    }

    override val deviceIdFlow: Flow<String> = safePreferences.map { prefs ->
        prefs[Keys.DEVICE_ID].orEmpty()
    }

    override val testerBetaModeFlow: Flow<Boolean> = safePreferences.map { prefs ->
        prefs[Keys.TESTER_BETA_MODE] ?: false
    }

    override val lastSeenVersionFlow: Flow<String> = safePreferences.map { prefs ->
        prefs[Keys.LAST_SEEN_VERSION].orEmpty()
    }

    override val geminiPhotoApiKeyFlow: Flow<String> = safePreferences.map { prefs ->
        prefs[Keys.GEMINI_PHOTO_API_KEY].orEmpty()
    }

    override val aiEngineSettingsFlow: Flow<AiEngineSettings> = safePreferences.map { prefs ->
        mapPrefsToAiEngineSettings(prefs)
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

    override suspend fun saveVipPurchaseUrl(vipPurchaseUrl: String) {
        context.cloudSyncDataStore.edit { prefs ->
            prefs[Keys.VIP_PURCHASE_URL] = vipPurchaseUrl.trim()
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

    override suspend fun getAuthSession(): SupabaseAuthSession =
        mapPrefsToAuthSession(safePreferences.first())

    override suspend fun saveAuthSession(session: SupabaseAuthSession) {
        context.cloudSyncDataStore.edit { prefs ->
            prefs[Keys.AUTH_ACCESS_TOKEN] = session.accessToken.trim()
            prefs[Keys.AUTH_REFRESH_TOKEN] = session.refreshToken.trim()
            prefs[Keys.AUTH_USER_ID] = session.userId.trim()
            prefs[Keys.AUTH_USER_EMAIL] = session.email.trim()
            prefs[Keys.AUTH_LOGGED_IN_AT] = session.loggedInAtMillis
        }
    }

    override suspend fun clearAuthSession() {
        context.cloudSyncDataStore.edit { prefs ->
            prefs.remove(Keys.AUTH_ACCESS_TOKEN)
            prefs.remove(Keys.AUTH_REFRESH_TOKEN)
            prefs.remove(Keys.AUTH_USER_ID)
            prefs.remove(Keys.AUTH_USER_EMAIL)
            prefs.remove(Keys.AUTH_LOGGED_IN_AT)
        }
    }

    override suspend fun getVipLicense(): VipLicenseState =
        mapPrefsToVipLicense(safePreferences.first())

    override suspend fun saveVipLicense(license: VipLicenseState) {
        context.cloudSyncDataStore.edit { prefs ->
            prefs[Keys.VIP_IS_ACTIVE] = license.isVip
            prefs[Keys.VIP_CODE] = license.codigo.trim()
            prefs[Keys.VIP_TYPE] = license.tipo.trim()
            if (license.fechaVencimientoMillis != null) {
                prefs[Keys.VIP_EXPIRES_AT] = license.fechaVencimientoMillis
            } else {
                prefs.remove(Keys.VIP_EXPIRES_AT)
            }
            prefs[Keys.VIP_LINKED_USER_ID] = license.linkedUserId.trim()
            prefs[Keys.VIP_LINKED_DEVICE_ID] = license.linkedDeviceId.trim()
            prefs[Keys.VIP_VALIDATED_AT] = license.validatedAtMillis
        }
    }

    override suspend fun clearVipLicense() {
        context.cloudSyncDataStore.edit { prefs ->
            prefs.remove(Keys.VIP_IS_ACTIVE)
            prefs.remove(Keys.VIP_CODE)
            prefs.remove(Keys.VIP_TYPE)
            prefs.remove(Keys.VIP_EXPIRES_AT)
            prefs.remove(Keys.VIP_LINKED_USER_ID)
            prefs.remove(Keys.VIP_LINKED_DEVICE_ID)
            prefs.remove(Keys.VIP_VALIDATED_AT)
        }
    }

    override suspend fun getTrialState(): VipTrialState =
        mapPrefsToTrialState(safePreferences.first())

    override suspend fun saveTrialState(trial: VipTrialState) {
        context.cloudSyncDataStore.edit { prefs ->
            prefs[Keys.TRIAL_HAS_RECORD] = trial.hasRecord
            prefs[Keys.TRIAL_DEVICE_ID] = trial.deviceId.trim()
            prefs[Keys.TRIAL_USER_ID] = trial.userId.trim()
            prefs[Keys.TRIAL_STARTED_AT] = trial.startedAtMillis
            prefs[Keys.TRIAL_ENDS_AT] = trial.endsAtMillis
            prefs[Keys.TRIAL_LAST_CHECKED_AT] = trial.lastCheckedAtMillis
        }
    }

    override suspend fun getOrCreateDeviceId(): String {
        val current = safePreferences.first()[Keys.DEVICE_ID]?.trim().orEmpty()
        if (current.isNotBlank()) return current
        val created = UUID.randomUUID().toString()
        context.cloudSyncDataStore.edit { prefs ->
            if (prefs[Keys.DEVICE_ID].isNullOrBlank()) {
                prefs[Keys.DEVICE_ID] = created
            }
        }
        return safePreferences.first()[Keys.DEVICE_ID]?.trim()?.ifBlank { created } ?: created
    }

    override suspend fun isTesterBetaMode(): Boolean =
        safePreferences.first()[Keys.TESTER_BETA_MODE] ?: false

    override suspend fun setTesterBetaMode(enabled: Boolean) {
        context.cloudSyncDataStore.edit { prefs ->
            prefs[Keys.TESTER_BETA_MODE] = enabled
        }
    }

    override suspend fun getLastSeenVersion(): String =
        safePreferences.first()[Keys.LAST_SEEN_VERSION]?.trim().orEmpty()

    override suspend fun saveLastSeenVersion(version: String) {
        context.cloudSyncDataStore.edit { prefs ->
            prefs[Keys.LAST_SEEN_VERSION] = version.trim()
        }
    }

    override suspend fun getGeminiPhotoApiKey(): String =
        safePreferences.first()[Keys.GEMINI_PHOTO_API_KEY]?.trim().orEmpty()

    override suspend fun saveGeminiPhotoApiKey(apiKey: String) {
        context.cloudSyncDataStore.edit { prefs ->
            prefs[Keys.GEMINI_PHOTO_API_KEY] = apiKey.trim()
        }
    }

    override suspend fun getAiEngineSettings(): AiEngineSettings =
        mapPrefsToAiEngineSettings(safePreferences.first())

    override suspend fun saveAiEngineSettings(settings: AiEngineSettings) {
        context.cloudSyncDataStore.edit { prefs ->
            prefs[Keys.AI_ENGINE_MODE] = settings.mode.storageKey
            prefs[Keys.AI_OFFLINE_MODEL_PATH] = settings.offlineModelPath.trim()
            prefs[Keys.AI_OFFLINE_MODEL_NAME] = settings.offlineModelName.trim()
            prefs[Keys.AI_OFFLINE_MODEL_SIZE] = settings.offlineModelSizeBytes.coerceAtLeast(0L)
            prefs[Keys.AI_OFFLINE_DOWNLOAD_URL] = settings.offlineDownloadUrl.trim()
                .ifBlank { OfflineModelCatalog.DEFAULT_DOWNLOAD_URL }
            prefs[Keys.AI_OLLAMA_BASE_URL] = settings.ollamaBaseUrl.trim()
                .ifBlank { OfflineModelCatalog.DEFAULT_OLLAMA_URL }
            prefs[Keys.AI_OLLAMA_MODEL_NAME] = settings.ollamaModelName.trim()
            prefs[Keys.GEMINI_PHOTO_API_KEY] = settings.geminiApiKey.trim()
        }
    }

    override suspend fun getPendingQueue(): PendingSyncQueue {
        val prefs = safePreferences.first()
        val orders = parseOrderList(prefs[Keys.PENDING_ORDERS_JSON]).associateBy { it.id }
        val parts = parsePartList(prefs[Keys.PENDING_PARTS_JSON]).associateBy { it.id }
        val movements = parseMovementList(prefs[Keys.PENDING_MOVEMENTS_JSON]).associateBy { it.id }
        val tarifario = parseTarifarioList(prefs[Keys.PENDING_TARIFARIO_JSON]).associateBy { it.id }
        return PendingSyncQueue(
            orders = orders,
            spareParts = parts,
            cashMovements = movements,
            tarifario = tarifario
        )
    }

    override suspend fun savePendingQueue(queue: PendingSyncQueue) {
        context.cloudSyncDataStore.edit { prefs ->
            prefs[Keys.PENDING_ORDERS_JSON] = orderListAdapter.toJson(queue.orders.values.toList())
            prefs[Keys.PENDING_PARTS_JSON] = partListAdapter.toJson(queue.spareParts.values.toList())
            prefs[Keys.PENDING_MOVEMENTS_JSON] = movementListAdapter.toJson(queue.cashMovements.values.toList())
            prefs[Keys.PENDING_TARIFARIO_JSON] = tarifarioListAdapter.toJson(queue.tarifario.values.toList())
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

    override suspend fun enqueueTarifario(dto: RemoteTarifarioDto) {
        context.cloudSyncDataStore.edit { prefs ->
            val map = parseTarifarioList(prefs[Keys.PENDING_TARIFARIO_JSON]).associateBy { it.id }.toMutableMap()
            map[dto.id] = dto
            prefs[Keys.PENDING_TARIFARIO_JSON] = tarifarioListAdapter.toJson(map.values.toList())
        }
    }

    override suspend fun clearAllPending() {
        context.cloudSyncDataStore.edit { prefs ->
            prefs.remove(Keys.PENDING_ORDERS_JSON)
            prefs.remove(Keys.PENDING_PARTS_JSON)
            prefs.remove(Keys.PENDING_MOVEMENTS_JSON)
            prefs.remove(Keys.PENDING_TARIFARIO_JSON)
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
        val vipUrl = prefs[Keys.VIP_PURCHASE_URL] ?: ""
        return CloudSyncConfig(
            supabaseUrl = url,
            supabaseAnonKey = key,
            tallerId = tallerId,
            lastSyncMillis = lastMillis,
            lastSyncMessage = lastMessage,
            vipPurchaseUrl = vipUrl
        )
    }

    private fun mapPrefsToAuthSession(prefs: Preferences): SupabaseAuthSession =
        SupabaseAuthSession(
            accessToken = prefs[Keys.AUTH_ACCESS_TOKEN] ?: "",
            refreshToken = prefs[Keys.AUTH_REFRESH_TOKEN] ?: "",
            userId = prefs[Keys.AUTH_USER_ID] ?: "",
            email = prefs[Keys.AUTH_USER_EMAIL] ?: "",
            loggedInAtMillis = prefs[Keys.AUTH_LOGGED_IN_AT] ?: 0L
        )

    private fun mapPrefsToVipLicense(prefs: Preferences): VipLicenseState =
        VipLicenseState(
            isVip = prefs[Keys.VIP_IS_ACTIVE] ?: false,
            codigo = prefs[Keys.VIP_CODE] ?: "",
            tipo = prefs[Keys.VIP_TYPE] ?: "",
            fechaVencimientoMillis = prefs[Keys.VIP_EXPIRES_AT],
            linkedUserId = prefs[Keys.VIP_LINKED_USER_ID] ?: "",
            linkedDeviceId = prefs[Keys.VIP_LINKED_DEVICE_ID] ?: "",
            validatedAtMillis = prefs[Keys.VIP_VALIDATED_AT] ?: 0L
        )

    private fun mapPrefsToTrialState(prefs: Preferences): VipTrialState =
        VipTrialState(
            hasRecord = prefs[Keys.TRIAL_HAS_RECORD] ?: false,
            deviceId = prefs[Keys.TRIAL_DEVICE_ID] ?: "",
            userId = prefs[Keys.TRIAL_USER_ID] ?: "",
            startedAtMillis = prefs[Keys.TRIAL_STARTED_AT] ?: 0L,
            endsAtMillis = prefs[Keys.TRIAL_ENDS_AT] ?: 0L,
            lastCheckedAtMillis = prefs[Keys.TRIAL_LAST_CHECKED_AT] ?: 0L
        )

    private fun mapPrefsToAiEngineSettings(prefs: Preferences): AiEngineSettings =
        AiEngineSettings(
            mode = AiEngineMode.fromStorageKey(prefs[Keys.AI_ENGINE_MODE]),
            offlineModelPath = prefs[Keys.AI_OFFLINE_MODEL_PATH].orEmpty(),
            offlineModelName = prefs[Keys.AI_OFFLINE_MODEL_NAME].orEmpty(),
            offlineModelSizeBytes = prefs[Keys.AI_OFFLINE_MODEL_SIZE] ?: 0L,
            offlineDownloadUrl = prefs[Keys.AI_OFFLINE_DOWNLOAD_URL]
                ?.takeIf { it.isNotBlank() }
                ?: OfflineModelCatalog.DEFAULT_DOWNLOAD_URL,
            ollamaBaseUrl = prefs[Keys.AI_OLLAMA_BASE_URL]
                ?.takeIf { it.isNotBlank() }
                ?: OfflineModelCatalog.DEFAULT_OLLAMA_URL,
            ollamaModelName = prefs[Keys.AI_OLLAMA_MODEL_NAME].orEmpty(),
            geminiApiKey = prefs[Keys.GEMINI_PHOTO_API_KEY].orEmpty()
        )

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

    private fun parseTarifarioList(raw: String?): List<RemoteTarifarioDto> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching { tarifarioListAdapter.fromJson(raw).orEmpty() }.getOrDefault(emptyList())
    }
}
