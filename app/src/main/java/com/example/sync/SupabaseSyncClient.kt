package com.example.sync

import com.squareup.moshi.JsonAdapter
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.concurrent.TimeUnit

sealed class SupabaseResult<out T> {
    data class Success<T>(val data: T) : SupabaseResult<T>()
    data class Failure(val httpCode: Int?, val message: String) : SupabaseResult<Nothing>()
}

class SupabaseSyncClient(
    private val client: OkHttpClient = defaultClient(),
    private val moshi: Moshi = Moshi.Builder().build()
) {
    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    private val orderListAdapter: JsonAdapter<List<RemoteOrderDto>> = moshi.adapter<List<RemoteOrderDto>>(
        Types.newParameterizedType(List::class.java, RemoteOrderDto::class.java)
    ).serializeNulls()

    private val partListAdapter: JsonAdapter<List<RemoteSparePartDto>> = moshi.adapter<List<RemoteSparePartDto>>(
        Types.newParameterizedType(List::class.java, RemoteSparePartDto::class.java)
    ).serializeNulls()

    private val movementListAdapter: JsonAdapter<List<RemoteCashMovementDto>> = moshi.adapter<List<RemoteCashMovementDto>>(
        Types.newParameterizedType(List::class.java, RemoteCashMovementDto::class.java)
    ).serializeNulls()

    private val mapAdapter: JsonAdapter<Map<String, Any?>> = moshi.adapter(
        Types.newParameterizedType(Map::class.java, String::class.java, Any::class.java)
    )

    fun validateConfig(config: CloudSyncConfig): String? {
        val cleanUrl = config.normalizedUrl
        if (cleanUrl.isBlank() || (!cleanUrl.startsWith("https://") && !cleanUrl.startsWith("http://"))) {
            return "La Supabase URL no es válida (debe iniciar con https://)."
        }
        if (config.normalizedKey.isBlank()) {
            return "Falta la Supabase Anon Key. Pégala en Ajustes para sincronizar."
        }
        return null
    }

    suspend fun upsertOrders(
        config: CloudSyncConfig,
        items: List<RemoteOrderDto>
    ): SupabaseResult<Unit> = upsertJson(
        config = config,
        table = CloudSyncDefaults.TABLE_ORDENES,
        jsonBody = orderListAdapter.toJson(items),
        isEmpty = items.isEmpty()
    )

    suspend fun upsertSpareParts(
        config: CloudSyncConfig,
        items: List<RemoteSparePartDto>
    ): SupabaseResult<Unit> = upsertJson(
        config = config,
        table = CloudSyncDefaults.TABLE_REPUESTOS,
        jsonBody = partListAdapter.toJson(items),
        isEmpty = items.isEmpty()
    )

    suspend fun upsertCashMovements(
        config: CloudSyncConfig,
        items: List<RemoteCashMovementDto>
    ): SupabaseResult<Unit> = upsertJson(
        config = config,
        table = CloudSyncDefaults.TABLE_CAJA_MOVIMIENTOS,
        jsonBody = movementListAdapter.toJson(items),
        isEmpty = items.isEmpty()
    )

    suspend fun fetchOrders(config: CloudSyncConfig): SupabaseResult<List<RemoteOrderDto>> =
        fetchList(config, CloudSyncDefaults.TABLE_ORDENES, orderListAdapter)

    suspend fun fetchSpareParts(config: CloudSyncConfig): SupabaseResult<List<RemoteSparePartDto>> =
        fetchList(config, CloudSyncDefaults.TABLE_REPUESTOS, partListAdapter)

    suspend fun fetchCashMovements(config: CloudSyncConfig): SupabaseResult<List<RemoteCashMovementDto>> =
        fetchList(config, CloudSyncDefaults.TABLE_CAJA_MOVIMIENTOS, movementListAdapter)

    private suspend fun upsertJson(
        config: CloudSyncConfig,
        table: String,
        jsonBody: String,
        isEmpty: Boolean
    ): SupabaseResult<Unit> {
        if (isEmpty) return SupabaseResult.Success(Unit)
        validateConfig(config)?.let { err ->
            return SupabaseResult.Failure(httpCode = null, message = err)
        }
        return withContext(Dispatchers.IO) {
            runCatching {
                val url = "${config.normalizedUrl}/rest/v1/$table"
                val key = config.normalizedKey
                val request = Request.Builder()
                    .url(url)
                    .post(jsonBody.toRequestBody(jsonMediaType))
                    .header("Prefer", "resolution=merge-duplicates")
                    .header("apikey", key)
                    .header("Authorization", "Bearer $key")
                    .header("Content-Type", "application/json")
                    .build()

                client.newCall(request).execute().use { response ->
                    val bodyStr = response.body?.string().orEmpty()
                    if (!response.isSuccessful) {
                        SupabaseResult.Failure(
                            httpCode = response.code,
                            message = formatHttpError(response.code, table, bodyStr)
                        )
                    } else {
                        SupabaseResult.Success(Unit)
                    }
                }
            }.getOrElse { err ->
                SupabaseResult.Failure(
                    httpCode = null,
                    message = "Sin conexión al subir $table: ${err.localizedMessage ?: "error de red"}"
                )
            }
        }
    }

    private suspend fun <T> fetchList(
        config: CloudSyncConfig,
        table: String,
        adapter: JsonAdapter<List<T>>
    ): SupabaseResult<List<T>> {
        validateConfig(config)?.let { err ->
            return SupabaseResult.Failure(httpCode = null, message = err)
        }
        return withContext(Dispatchers.IO) {
            runCatching {
                val encodedTaller = URLEncoder.encode(config.normalizedTallerId, StandardCharsets.UTF_8.name())
                val url = "${config.normalizedUrl}/rest/v1/$table?taller_id=eq.$encodedTaller&select=*"
                val key = config.normalizedKey
                val request = Request.Builder()
                    .url(url)
                    .get()
                    .header("apikey", key)
                    .header("Authorization", "Bearer $key")
                    .header("Accept", "application/json")
                    .build()

                client.newCall(request).execute().use { response ->
                    val bodyStr = response.body?.string().orEmpty()
                    if (!response.isSuccessful) {
                        SupabaseResult.Failure(
                            httpCode = response.code,
                            message = formatHttpError(response.code, table, bodyStr)
                        )
                    } else {
                        val parsed = if (bodyStr.isBlank()) {
                            emptyList()
                        } else {
                            adapter.fromJson(bodyStr).orEmpty()
                        }
                        SupabaseResult.Success(parsed)
                    }
                }
            }.getOrElse { err ->
                SupabaseResult.Failure(
                    httpCode = null,
                    message = "Sin conexión al consultar $table: ${err.localizedMessage ?: "error de red"}"
                )
            }
        }
    }

    private fun formatHttpError(code: Int, table: String, body: String): String {
        val parsedMsg = runCatching {
            if (body.isBlank()) null
            else {
                val map = mapAdapter.fromJson(body)
                (map?.get("message") as? String)
                    ?: (map?.get("error_description") as? String)
                    ?: (map?.get("error") as? String)
                    ?: (map?.get("hint") as? String)
            }
        }.getOrNull()

        val hint = when {
            !parsedMsg.isNullOrBlank() -> parsedMsg
            code == 401 || code == 403 -> "Anon Key inválida o políticas RLS bloqueando '$table'"
            code == 404 -> "Tabla '$table' no encontrada en Supabase"
            else -> body.take(120).ifBlank { "Error de servidor" }
        }
        return "Error HTTP $code ($table): $hint"
    }

    companion object {
        fun defaultClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .build()
    }
}
