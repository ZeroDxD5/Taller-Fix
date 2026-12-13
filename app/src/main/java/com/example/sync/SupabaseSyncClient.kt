package com.example.sync

import com.squareup.moshi.JsonAdapter
import com.squareup.moshi.JsonReader
import com.squareup.moshi.JsonWriter
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.lang.reflect.Type
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.Locale
import java.util.concurrent.TimeUnit

sealed class SupabaseResult<out T> {
    data class Success<T>(val data: T) : SupabaseResult<T>()
    data class Failure(val httpCode: Int?, val message: String) : SupabaseResult<Nothing>()
}

sealed interface AuthAttemptResult {
    data class Authenticated(val session: SupabaseAuthSession) : AuthAttemptResult
    data class PendingEmailConfirmation(val email: String, val message: String) : AuthAttemptResult
}

class SupabaseSyncClient(
    private val client: OkHttpClient = defaultClient(),
    baseMoshi: Moshi = Moshi.Builder().build()
) {
    private val moshi: Moshi = baseMoshi.newBuilder()
        .add(FlexibleRemoteOrderAdapterFactory())
        .build()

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

    private val tarifarioListAdapter: JsonAdapter<List<RemoteTarifarioDto>> = moshi.adapter<List<RemoteTarifarioDto>>(
        Types.newParameterizedType(List::class.java, RemoteTarifarioDto::class.java)
    ).serializeNulls()

    private val licenseListAdapter: JsonAdapter<List<RemoteLicenseDto>> = moshi.adapter<List<RemoteLicenseDto>>(
        Types.newParameterizedType(List::class.java, RemoteLicenseDto::class.java)
    )

    private val vipTrialListAdapter: JsonAdapter<List<RemoteVipTrialDto>> = moshi.adapter<List<RemoteVipTrialDto>>(
        Types.newParameterizedType(List::class.java, RemoteVipTrialDto::class.java)
    )

    private val vipTrialInsertAdapter: JsonAdapter<RemoteVipTrialInsertDto> =
        moshi.adapter(RemoteVipTrialInsertDto::class.java)

    private val problemReportInsertAdapter: JsonAdapter<RemoteProblemReportInsertDto> =
        moshi.adapter(RemoteProblemReportInsertDto::class.java)

    private val problemReportListAdapter: JsonAdapter<List<RemoteProblemReportDto>> =
        moshi.adapter<List<RemoteProblemReportDto>>(
            Types.newParameterizedType(List::class.java, RemoteProblemReportDto::class.java)
        )

    private val authResponseAdapter: JsonAdapter<SupabaseAuthResponseDto> =
        moshi.adapter(SupabaseAuthResponseDto::class.java)

    private val mapAdapter: JsonAdapter<Map<String, Any?>> = moshi.adapter(
        Types.newParameterizedType(Map::class.java, String::class.java, Any::class.java)
    )

    private val rawMapListAdapter: JsonAdapter<List<Map<String, Any?>>> = moshi.adapter<List<Map<String, Any?>>>(
        Types.newParameterizedType(
            List::class.java,
            Types.newParameterizedType(Map::class.java, String::class.java, Any::class.java)
        )
    ).serializeNulls()

    fun validateConfig(config: CloudSyncConfig): String? {
        val cleanUrl = config.normalizedUrl
        if (cleanUrl.isBlank() || (!cleanUrl.startsWith("https://") && !cleanUrl.startsWith("http://"))) {
            return "La Supabase URL no es válida (debe iniciar con https://)."
        }
        if (config.normalizedKey.isBlank()) {
            return "Falta la Supabase Anon Key. Pégala en Ajustes para continuar."
        }
        return null
    }

    suspend fun signUp(
        config: CloudSyncConfig,
        email: String,
        password: String
    ): SupabaseResult<AuthAttemptResult> {
        validateConfig(config)?.let { return SupabaseResult.Failure(null, it) }
        val cleanEmail = email.trim()
        if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
            return SupabaseResult.Failure(null, "Ingresa un email válido.")
        }
        if (password.length < 6) {
            return SupabaseResult.Failure(null, "La contraseña debe tener al menos 6 caracteres.")
        }
        return withContext(Dispatchers.IO) {
            runCatching {
                val url = "${config.normalizedUrl}/auth/v1/signup"
                val key = config.normalizedKey
                val jsonBody = mapAdapter.toJson(mapOf("email" to cleanEmail, "password" to password))
                val request = Request.Builder()
                    .url(url)
                    .post(jsonBody.toRequestBody(jsonMediaType))
                    .header("apikey", key)
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .build()

                client.newCall(request).execute().use { response ->
                    val bodyStr = response.body?.string().orEmpty()
                    if (!response.isSuccessful) {
                        SupabaseResult.Failure(
                            httpCode = response.code,
                            message = formatAuthHttpError(response.code, bodyStr)
                        )
                    } else {
                        val parsed = runCatching { authResponseAdapter.fromJson(bodyStr) }.getOrNull()
                        val token = parsed?.accessToken?.trim().orEmpty()
                        val uid = parsed?.user?.id?.trim()?.ifBlank { null }
                            ?: parsed?.id?.trim().orEmpty()
                        val resolvedEmail = parsed?.user?.email?.trim()?.ifBlank { null }
                            ?: parsed?.email?.trim()?.ifBlank { null }
                            ?: cleanEmail
                        if (token.isNotBlank() && uid.isNotBlank()) {
                            SupabaseResult.Success(
                                AuthAttemptResult.Authenticated(
                                    SupabaseAuthSession(
                                        accessToken = token,
                                        refreshToken = parsed?.refreshToken?.trim().orEmpty(),
                                        userId = uid,
                                        email = resolvedEmail,
                                        loggedInAtMillis = System.currentTimeMillis()
                                    )
                                )
                            )
                        } else {
                            SupabaseResult.Success(
                                AuthAttemptResult.PendingEmailConfirmation(
                                    email = resolvedEmail,
                                    message = "Cuenta creada. Si tu proyecto exige confirmación, revisa tu email y luego inicia sesión."
                                )
                            )
                        }
                    }
                }
            }.getOrElse { err ->
                SupabaseResult.Failure(
                    httpCode = null,
                    message = "Sin conexión al crear cuenta: ${err.localizedMessage ?: "error de red"}"
                )
            }
        }
    }

    suspend fun signIn(
        config: CloudSyncConfig,
        email: String,
        password: String
    ): SupabaseResult<SupabaseAuthSession> {
        validateConfig(config)?.let { return SupabaseResult.Failure(null, it) }
        val cleanEmail = email.trim()
        if (cleanEmail.isBlank() || password.isBlank()) {
            return SupabaseResult.Failure(null, "Ingresa tu email y contraseña.")
        }
        return withContext(Dispatchers.IO) {
            runCatching {
                val url = "${config.normalizedUrl}/auth/v1/token?grant_type=password"
                val key = config.normalizedKey
                val jsonBody = mapAdapter.toJson(mapOf("email" to cleanEmail, "password" to password))
                val request = Request.Builder()
                    .url(url)
                    .post(jsonBody.toRequestBody(jsonMediaType))
                    .header("apikey", key)
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .build()

                client.newCall(request).execute().use { response ->
                    val bodyStr = response.body?.string().orEmpty()
                    if (!response.isSuccessful) {
                        SupabaseResult.Failure(
                            httpCode = response.code,
                            message = formatAuthHttpError(response.code, bodyStr)
                        )
                    } else {
                        val parsed = runCatching { authResponseAdapter.fromJson(bodyStr) }.getOrNull()
                        val token = parsed?.accessToken?.trim().orEmpty()
                        val uid = parsed?.user?.id?.trim().orEmpty()
                        val resolvedEmail = parsed?.user?.email?.trim()?.ifBlank { null } ?: cleanEmail
                        if (token.isBlank() || uid.isBlank()) {
                            SupabaseResult.Failure(
                                httpCode = response.code,
                                message = "Respuesta de sesión inválida desde Supabase Auth."
                            )
                        } else {
                            SupabaseResult.Success(
                                SupabaseAuthSession(
                                    accessToken = token,
                                    refreshToken = parsed?.refreshToken?.trim().orEmpty(),
                                    userId = uid,
                                    email = resolvedEmail,
                                    loggedInAtMillis = System.currentTimeMillis()
                                )
                            )
                        }
                    }
                }
            }.getOrElse { err ->
                SupabaseResult.Failure(
                    httpCode = null,
                    message = "Sin conexión al iniciar sesión: ${err.localizedMessage ?: "error de red"}"
                )
            }
        }
    }

    suspend fun fetchLicenseByCode(
        config: CloudSyncConfig,
        codigo: String,
        accessToken: String? = null
    ): SupabaseResult<List<RemoteLicenseDto>> {
        validateConfig(config)?.let { return SupabaseResult.Failure(null, it) }
        val cleanCode = codigo.trim().uppercase(Locale.ROOT)
        if (cleanCode.isBlank()) {
            return SupabaseResult.Failure(null, "Ingresa un Código de Activación.")
        }
        return withContext(Dispatchers.IO) {
            runCatching {
                val encodedCode = URLEncoder.encode(cleanCode, StandardCharsets.UTF_8.name())
                val url = "${config.normalizedUrl}/rest/v1/${CloudSyncDefaults.TABLE_LICENCIAS}?codigo=eq.$encodedCode&select=*"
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
                            message = formatHttpError(response.code, CloudSyncDefaults.TABLE_LICENCIAS, bodyStr)
                        )
                    } else {
                        val parsed = if (bodyStr.isBlank()) emptyList() else licenseListAdapter.fromJson(bodyStr).orEmpty()
                        SupabaseResult.Success(parsed)
                    }
                }
            }.getOrElse { err ->
                SupabaseResult.Failure(
                    httpCode = null,
                    message = "Sin conexión al verificar licencia: ${err.localizedMessage ?: "error de red"}"
                )
            }
        }
    }

    suspend fun fetchActiveLicensesByUserId(
        config: CloudSyncConfig,
        userId: String,
        accessToken: String? = null
    ): SupabaseResult<List<RemoteLicenseDto>> {
        validateConfig(config)?.let { return SupabaseResult.Failure(null, it) }
        val cleanUid = userId.trim()
        if (cleanUid.isBlank()) return SupabaseResult.Success(emptyList())
        return withContext(Dispatchers.IO) {
            runCatching {
                val encodedUid = URLEncoder.encode(cleanUid, StandardCharsets.UTF_8.name())
                val url = "${config.normalizedUrl}/rest/v1/${CloudSyncDefaults.TABLE_LICENCIAS}?user_id=eq.$encodedUid&activa=eq.true&select=*"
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
                            message = formatHttpError(response.code, CloudSyncDefaults.TABLE_LICENCIAS, bodyStr)
                        )
                    } else {
                        val parsed = if (bodyStr.isBlank()) emptyList() else licenseListAdapter.fromJson(bodyStr).orEmpty()
                        SupabaseResult.Success(parsed)
                    }
                }
            }.getOrElse { err ->
                SupabaseResult.Failure(
                    httpCode = null,
                    message = "Sin conexión al consultar licencias: ${err.localizedMessage ?: "error de red"}"
                )
            }
        }
    }

    suspend fun claimLicenseForUser(
        config: CloudSyncConfig,
        codigo: String,
        userId: String,
        accessToken: String? = null,
        deviceId: String? = null
    ): SupabaseResult<Unit> {
        validateConfig(config)?.let { return SupabaseResult.Failure(null, it) }
        val cleanCode = codigo.trim().uppercase(Locale.ROOT)
        val cleanUid = userId.trim()
        if (cleanCode.isBlank() || cleanUid.isBlank()) {
            return SupabaseResult.Failure(null, "Faltan datos de usuario o código para vincular la licencia.")
        }
        return withContext(Dispatchers.IO) {
            runCatching {
                val encodedCode = URLEncoder.encode(cleanCode, StandardCharsets.UTF_8.name())
                val url = "${config.normalizedUrl}/rest/v1/${CloudSyncDefaults.TABLE_LICENCIAS}?codigo=eq.$encodedCode"
                val key = config.normalizedKey
                val payload = linkedMapOf<String, Any?>("user_id" to cleanUid)
                val cleanDevice = deviceId?.trim().orEmpty()
                if (cleanDevice.isNotBlank()) {
                    payload["device_id"] = cleanDevice
                }
                val jsonBody = mapAdapter.toJson(payload)
                val request = Request.Builder()
                    .url(url)
                    .patch(jsonBody.toRequestBody(jsonMediaType))
                    .header("Prefer", "return=representation")
                    .header("apikey", key)
                    .header("Authorization", "Bearer $key")
                    .header("Content-Type", "application/json")
                    .build()

                client.newCall(request).execute().use { response ->
                    val bodyStr = response.body?.string().orEmpty()
                    if (!response.isSuccessful) {
                        SupabaseResult.Failure(
                            httpCode = response.code,
                            message = formatHttpError(response.code, CloudSyncDefaults.TABLE_LICENCIAS, bodyStr)
                        )
                    } else {
                        SupabaseResult.Success(Unit)
                    }
                }
            }.getOrElse { err ->
                SupabaseResult.Failure(
                    httpCode = null,
                    message = "Sin conexión al vincular licencia: ${err.localizedMessage ?: "error de red"}"
                )
            }
        }
    }

    suspend fun createLicense(
        config: CloudSyncConfig,
        codigo: String,
        tipo: String,
        activa: Boolean = true,
        fechaVencimiento: String? = null
    ): SupabaseResult<RemoteLicenseDto> {
        validateConfig(config)?.let { return SupabaseResult.Failure(null, it) }
        val cleanCode = codigo.trim().uppercase(Locale.ROOT)
        val cleanTipo = tipo.trim().uppercase(Locale.ROOT).ifBlank { "MENSUAL" }
        if (cleanCode.isBlank()) {
            return SupabaseResult.Failure(null, "El código generado no es válido.")
        }
        return withContext(Dispatchers.IO) {
            runCatching {
                val url = "${config.normalizedUrl}/rest/v1/${CloudSyncDefaults.TABLE_LICENCIAS}"
                val key = config.normalizedKey
                val payload = linkedMapOf<String, Any?>(
                    "codigo" to cleanCode,
                    "tipo" to cleanTipo,
                    "activa" to activa,
                    "fecha_vencimiento" to fechaVencimiento
                )
                val jsonBody = mapAdapter.serializeNulls().toJson(payload)
                val request = Request.Builder()
                    .url(url)
                    .post(jsonBody.toRequestBody(jsonMediaType))
                    .header("Prefer", "return=representation")
                    .header("apikey", key)
                    .header("Authorization", "Bearer $key")
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .build()

                client.newCall(request).execute().use { response ->
                    val bodyStr = response.body?.string().orEmpty()
                    if (!response.isSuccessful) {
                        SupabaseResult.Failure(
                            httpCode = response.code,
                            message = formatHttpError(response.code, CloudSyncDefaults.TABLE_LICENCIAS, bodyStr)
                        )
                    } else {
                        val parsed = runCatching {
                            if (bodyStr.isBlank()) null else licenseListAdapter.fromJson(bodyStr)?.firstOrNull()
                        }.getOrNull()
                        SupabaseResult.Success(
                            parsed ?: RemoteLicenseDto(
                                codigo = cleanCode,
                                tipo = cleanTipo,
                                activa = activa,
                                fechaVencimiento = fechaVencimiento
                            )
                        )
                    }
                }
            }.getOrElse { err ->
                SupabaseResult.Failure(
                    httpCode = null,
                    message = "Sin conexión al crear licencia: ${err.localizedMessage ?: "error de red"}"
                )
            }
        }
    }

    suspend fun fetchVipTrialByDeviceId(
        config: CloudSyncConfig,
        deviceId: String
    ): SupabaseResult<List<RemoteVipTrialDto>> {
        validateConfig(config)?.let { return SupabaseResult.Failure(null, it) }
        val cleanDeviceId = deviceId.trim()
        if (cleanDeviceId.isBlank()) return SupabaseResult.Success(emptyList())
        return withContext(Dispatchers.IO) {
            runCatching {
                val encodedDevice = URLEncoder.encode(cleanDeviceId, StandardCharsets.UTF_8.name())
                val url = "${config.normalizedUrl}/rest/v1/${CloudSyncDefaults.TABLE_PRUEBAS_VIP}?device_id=eq.$encodedDevice&select=*"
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
                            message = formatHttpError(response.code, CloudSyncDefaults.TABLE_PRUEBAS_VIP, bodyStr)
                        )
                    } else {
                        val parsed = if (bodyStr.isBlank()) emptyList() else vipTrialListAdapter.fromJson(bodyStr).orEmpty()
                        SupabaseResult.Success(parsed)
                    }
                }
            }.getOrElse { err ->
                SupabaseResult.Failure(
                    httpCode = null,
                    message = "Sin conexión al consultar prueba gratuita: ${err.localizedMessage ?: "error de red"}"
                )
            }
        }
    }

    suspend fun fetchVipTrialByUserId(
        config: CloudSyncConfig,
        userId: String
    ): SupabaseResult<List<RemoteVipTrialDto>> {
        validateConfig(config)?.let { return SupabaseResult.Failure(null, it) }
        val cleanUserId = userId.trim()
        if (cleanUserId.isBlank()) return SupabaseResult.Success(emptyList())
        return withContext(Dispatchers.IO) {
            runCatching {
                val encodedUid = URLEncoder.encode(cleanUserId, StandardCharsets.UTF_8.name())
                val url = "${config.normalizedUrl}/rest/v1/${CloudSyncDefaults.TABLE_PRUEBAS_VIP}?user_id=eq.$encodedUid&select=*"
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
                            message = formatHttpError(response.code, CloudSyncDefaults.TABLE_PRUEBAS_VIP, bodyStr)
                        )
                    } else {
                        val parsed = if (bodyStr.isBlank()) emptyList() else vipTrialListAdapter.fromJson(bodyStr).orEmpty()
                        SupabaseResult.Success(parsed)
                    }
                }
            }.getOrElse { err ->
                SupabaseResult.Failure(
                    httpCode = null,
                    message = "Sin conexión al consultar prueba gratuita: ${err.localizedMessage ?: "error de red"}"
                )
            }
        }
    }

    suspend fun createVipTrial(
        config: CloudSyncConfig,
        insertDto: RemoteVipTrialInsertDto
    ): SupabaseResult<RemoteVipTrialDto> {
        validateConfig(config)?.let { return SupabaseResult.Failure(null, it) }
        if (insertDto.deviceId.isBlank()) {
            return SupabaseResult.Failure(null, "Device ID inválido para registrar prueba gratuita.")
        }
        return withContext(Dispatchers.IO) {
            runCatching {
                val url = "${config.normalizedUrl}/rest/v1/${CloudSyncDefaults.TABLE_PRUEBAS_VIP}"
                val key = config.normalizedKey
                val sanitizedDto = insertDto.copy(
                    deviceId = insertDto.deviceId.trim(),
                    userId = insertDto.userId?.trim()?.ifBlank { null }
                )
                val jsonBody = vipTrialInsertAdapter.toJson(sanitizedDto)
                val request = Request.Builder()
                    .url(url)
                    .post(jsonBody.toRequestBody(jsonMediaType))
                    .header("Prefer", "return=representation")
                    .header("apikey", key)
                    .header("Authorization", "Bearer $key")
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .build()

                client.newCall(request).execute().use { response ->
                    val bodyStr = response.body?.string().orEmpty()
                    if (!response.isSuccessful) {
                        SupabaseResult.Failure(
                            httpCode = response.code,
                            message = formatHttpError(response.code, CloudSyncDefaults.TABLE_PRUEBAS_VIP, bodyStr)
                        )
                    } else {
                        val parsed = runCatching {
                            if (bodyStr.isBlank()) null else vipTrialListAdapter.fromJson(bodyStr)?.firstOrNull()
                        }.getOrNull()
                        SupabaseResult.Success(
                            parsed ?: RemoteVipTrialDto(
                                deviceId = sanitizedDto.deviceId,
                                userId = sanitizedDto.userId,
                                fechaInicio = sanitizedDto.fechaInicio,
                                fechaFin = sanitizedDto.fechaFin
                            )
                        )
                    }
                }
            }.getOrElse { err ->
                SupabaseResult.Failure(
                    httpCode = null,
                    message = "Sin conexión al iniciar prueba gratuita: ${err.localizedMessage ?: "error de red"}"
                )
            }
        }
    }

    suspend fun submitProblemReport(
        config: CloudSyncConfig,
        report: RemoteProblemReportInsertDto
    ): SupabaseResult<Unit> {
        validateConfig(config)?.let { return SupabaseResult.Failure(null, it) }
        if (report.mensaje.isBlank()) {
            return SupabaseResult.Failure(null, "Escribe un comentario o descripción antes de enviar.")
        }
        return withContext(Dispatchers.IO) {
            runCatching {
                val url = "${config.normalizedUrl}/rest/v1/${CloudSyncDefaults.TABLE_REPORTES_PROBLEMAS}"
                val key = config.normalizedKey
                val jsonBody = problemReportInsertAdapter.toJson(report)
                val request = Request.Builder()
                    .url(url)
                    .post(jsonBody.toRequestBody(jsonMediaType))
                    .header("Prefer", "return=representation")
                    .header("apikey", key)
                    .header("Authorization", "Bearer $key")
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .build()

                client.newCall(request).execute().use { response ->
                    val bodyStr = response.body?.string().orEmpty()
                    if (!response.isSuccessful) {
                        SupabaseResult.Failure(
                            httpCode = response.code,
                            message = formatHttpError(response.code, CloudSyncDefaults.TABLE_REPORTES_PROBLEMAS, bodyStr)
                        )
                    } else {
                        SupabaseResult.Success(Unit)
                    }
                }
            }.getOrElse { err ->
                SupabaseResult.Failure(
                    httpCode = null,
                    message = "Sin conexión al enviar reporte: ${err.localizedMessage ?: "error de red"}"
                )
            }
        }
    }

    suspend fun fetchProblemReports(
        config: CloudSyncConfig
    ): SupabaseResult<List<RemoteProblemReportDto>> {
        validateConfig(config)?.let { return SupabaseResult.Failure(null, it) }
        return withContext(Dispatchers.IO) {
            runCatching {
                val url = "${config.normalizedUrl}/rest/v1/${CloudSyncDefaults.TABLE_REPORTES_PROBLEMAS}?order=created_at.desc&select=*"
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
                            message = formatHttpError(response.code, CloudSyncDefaults.TABLE_REPORTES_PROBLEMAS, bodyStr)
                        )
                    } else {
                        val parsed = if (bodyStr.isBlank()) {
                            emptyList()
                        } else {
                            problemReportListAdapter.fromJson(bodyStr).orEmpty()
                        }
                        SupabaseResult.Success(parsed)
                    }
                }
            }.getOrElse { err ->
                SupabaseResult.Failure(
                    httpCode = null,
                    message = "Sin conexión al consultar reportes: ${err.localizedMessage ?: "error de red"}"
                )
            }
        }
    }

    suspend fun upsertOrders(
        config: CloudSyncConfig,
        items: List<RemoteOrderDto>,
        accessToken: String? = null
    ): SupabaseResult<Unit> = upsertJson(
        config = config,
        table = CloudSyncDefaults.TABLE_ORDENES,
        jsonBody = orderListAdapter.toJson(items),
        isEmpty = items.isEmpty(),
        accessToken = accessToken
    )

    suspend fun upsertSpareParts(
        config: CloudSyncConfig,
        items: List<RemoteSparePartDto>,
        accessToken: String? = null
    ): SupabaseResult<Unit> = upsertJson(
        config = config,
        table = CloudSyncDefaults.TABLE_REPUESTOS,
        jsonBody = partListAdapter.toJson(items),
        isEmpty = items.isEmpty(),
        accessToken = accessToken
    )

    suspend fun upsertCashMovements(
        config: CloudSyncConfig,
        items: List<RemoteCashMovementDto>,
        accessToken: String? = null
    ): SupabaseResult<Unit> = upsertJson(
        config = config,
        table = CloudSyncDefaults.TABLE_CAJA_MOVIMIENTOS,
        jsonBody = movementListAdapter.toJson(items),
        isEmpty = items.isEmpty(),
        accessToken = accessToken
    )

    suspend fun upsertTarifario(
        config: CloudSyncConfig,
        items: List<RemoteTarifarioDto>,
        accessToken: String? = null
    ): SupabaseResult<Unit> = upsertJson(
        config = config,
        table = CloudSyncDefaults.TABLE_TARIFARIO,
        jsonBody = tarifarioListAdapter.toJson(items),
        isEmpty = items.isEmpty(),
        accessToken = accessToken
    )

    suspend fun fetchOrders(
        config: CloudSyncConfig,
        accessToken: String? = null,
        userId: String? = null
    ): SupabaseResult<List<RemoteOrderDto>> =
        fetchList(config, CloudSyncDefaults.TABLE_ORDENES, orderListAdapter, accessToken, userId)

    suspend fun fetchSpareParts(
        config: CloudSyncConfig,
        accessToken: String? = null,
        userId: String? = null
    ): SupabaseResult<List<RemoteSparePartDto>> =
        fetchList(config, CloudSyncDefaults.TABLE_REPUESTOS, partListAdapter, accessToken, userId)

    suspend fun fetchCashMovements(
        config: CloudSyncConfig,
        accessToken: String? = null,
        userId: String? = null
    ): SupabaseResult<List<RemoteCashMovementDto>> =
        fetchList(config, CloudSyncDefaults.TABLE_CAJA_MOVIMIENTOS, movementListAdapter, accessToken, userId)

    suspend fun fetchTarifario(
        config: CloudSyncConfig,
        accessToken: String? = null,
        userId: String? = null
    ): SupabaseResult<List<RemoteTarifarioDto>> =
        fetchList(config, CloudSyncDefaults.TABLE_TARIFARIO, tarifarioListAdapter, accessToken, userId)

    suspend fun fetchPublicOrderByCode(
        config: CloudSyncConfig,
        orderCode: String
    ): SupabaseResult<RemoteOrderDto?> {
        validateConfig(config)?.let { err ->
            return SupabaseResult.Failure(httpCode = null, message = err)
        }
        val cleanCode = orderCode.trim().uppercase(Locale.ROOT)
        if (cleanCode.isBlank()) {
            return SupabaseResult.Failure(httpCode = null, message = "Ingresa un código de orden válido (ej. ORD-1234).")
        }
        return withContext(Dispatchers.IO) {
            runCatching {
                val encodedCode = URLEncoder.encode(cleanCode, StandardCharsets.UTF_8.name())
                val url = "${config.normalizedUrl}/rest/v1/${CloudSyncDefaults.TABLE_ORDENES}?order_code=eq.$encodedCode&eliminado=eq.false&select=*"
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
                            message = formatHttpError(response.code, CloudSyncDefaults.TABLE_ORDENES, bodyStr)
                        )
                    } else {
                        val parsed = if (bodyStr.isBlank()) emptyList() else orderListAdapter.fromJson(bodyStr).orEmpty()
                        SupabaseResult.Success(parsed.firstOrNull { !it.eliminado })
                    }
                }
            }.getOrElse { err ->
                SupabaseResult.Failure(
                    httpCode = null,
                    message = "Sin conexión al consultar la orden: ${err.localizedMessage ?: "error de red"}"
                )
            }
        }
    }

    private suspend fun upsertJson(
        config: CloudSyncConfig,
        table: String,
        jsonBody: String,
        isEmpty: Boolean,
        accessToken: String? = null
    ): SupabaseResult<Unit> {
        if (isEmpty) return SupabaseResult.Success(Unit)
        validateConfig(config)?.let { err ->
            return SupabaseResult.Failure(httpCode = null, message = err)
        }
        return withContext(Dispatchers.IO) {
            runCatching {
                val url = "${config.normalizedUrl}/rest/v1/$table"
                val key = config.normalizedKey

                fun sanitizeBody(raw: String, stripAllUserId: Boolean, stripFirmaBase64: Boolean): String {
                    val rows = runCatching { rawMapListAdapter.fromJson(raw) }.getOrNull() ?: return raw
                    val cleaned = rows.map { row ->
                        val copy = LinkedHashMap<String, Any?>(row)
                        val uidVal = copy["user_id"]
                        if (stripAllUserId || uidVal == null || (uidVal is String && uidVal.isBlank())) {
                            copy.remove("user_id")
                        }
                        val sigVal = copy["firma_base64"]
                        if (stripFirmaBase64 || sigVal == null || (sigVal is String && sigVal.isBlank())) {
                            copy.remove("firma_base64")
                        }
                        copy
                    }
                    return rawMapListAdapter.toJson(cleaned)
                }

                fun executePost(payload: String): Pair<Int, String> {
                    val request = Request.Builder()
                        .url(url)
                        .post(payload.toRequestBody(jsonMediaType))
                        .header("Prefer", "resolution=merge-duplicates")
                        .header("apikey", key)
                        .header("Authorization", "Bearer $key")
                        .header("Content-Type", "application/json")
                        .build()
                    return client.newCall(request).execute().use { response ->
                        response.code to response.body?.string().orEmpty()
                    }
                }

                var stripUser = false
                var stripSignature = false
                val initialPayload = sanitizeBody(jsonBody, stripAllUserId = false, stripFirmaBase64 = false)
                var (code, bodyStr) = executePost(initialPayload)
                repeat(2) {
                    if (code == 400) {
                        val needsUserStrip = !stripUser && bodyStr.contains("user_id", ignoreCase = true)
                        val needsSigStrip = !stripSignature && bodyStr.contains("firma_base64", ignoreCase = true)
                        if (needsUserStrip || needsSigStrip) {
                            stripUser = stripUser || needsUserStrip
                            stripSignature = stripSignature || needsSigStrip
                            val fallbackRes = executePost(
                                sanitizeBody(jsonBody, stripAllUserId = stripUser, stripFirmaBase64 = stripSignature)
                            )
                            code = fallbackRes.first
                            bodyStr = fallbackRes.second
                        }
                    }
                }

                if (code !in 200..299) {
                    SupabaseResult.Failure(
                        httpCode = code,
                        message = formatHttpError(code, table, bodyStr)
                    )
                } else {
                    SupabaseResult.Success(Unit)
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
        adapter: JsonAdapter<List<T>>,
        accessToken: String? = null,
        userId: String? = null
    ): SupabaseResult<List<T>> {
        validateConfig(config)?.let { err ->
            return SupabaseResult.Failure(httpCode = null, message = err)
        }
        return withContext(Dispatchers.IO) {
            runCatching {
                val encodedTaller = URLEncoder.encode(config.normalizedTallerId, StandardCharsets.UTF_8.name())
                val cleanUid = userId?.trim().orEmpty()
                val key = config.normalizedKey

                val primaryUrl = if (cleanUid.isNotBlank()) {
                    val encodedUid = URLEncoder.encode(cleanUid, StandardCharsets.UTF_8.name())
                    "${config.normalizedUrl}/rest/v1/$table?or=(user_id.eq.$encodedUid,taller_id.eq.$encodedTaller)&select=*"
                } else {
                    "${config.normalizedUrl}/rest/v1/$table?taller_id=eq.$encodedTaller&select=*"
                }
                val fallbackUrl = "${config.normalizedUrl}/rest/v1/$table?taller_id=eq.$encodedTaller&select=*"

                fun executeFetch(targetUrl: String): Pair<Int, String> {
                    val request = Request.Builder()
                        .url(targetUrl)
                        .get()
                        .header("apikey", key)
                        .header("Authorization", "Bearer $key")
                        .header("Accept", "application/json")
                        .build()
                    return client.newCall(request).execute().use { response ->
                        response.code to response.body?.string().orEmpty()
                    }
                }

                var (code, bodyStr) = executeFetch(primaryUrl)
                if (code !in 200..299 &&
                    cleanUid.isNotBlank() &&
                    (code == 400 || code == 404) &&
                    bodyStr.contains("user_id", ignoreCase = true)
                ) {
                    val fallbackRes = executeFetch(fallbackUrl)
                    code = fallbackRes.first
                    bodyStr = fallbackRes.second
                }

                if (code !in 200..299) {
                    SupabaseResult.Failure(
                        httpCode = code,
                        message = formatHttpError(code, table, bodyStr)
                    )
                } else {
                    val parsed = if (bodyStr.isBlank()) {
                        emptyList()
                    } else {
                        adapter.fromJson(bodyStr).orEmpty()
                    }
                    SupabaseResult.Success(parsed)
                }
            }.getOrElse { err ->
                SupabaseResult.Failure(
                    httpCode = null,
                    message = "Sin conexión al consultar $table: ${err.localizedMessage ?: "error de red"}"
                )
            }
        }
    }

    private fun formatAuthHttpError(code: Int, body: String): String {
        val parsedMsg = extractJsonMessage(body)
        val lower = parsedMsg.orEmpty().lowercase(Locale.ROOT)
        val hint = when {
            lower.contains("invalid login credentials") -> "Email o contraseña incorrectos."
            lower.contains("email not confirmed") -> "Confirma tu email antes de iniciar sesión."
            lower.contains("user already registered") -> "Ya existe una cuenta registrada con ese email."
            lower.contains("password") && lower.contains("6") -> "La contraseña debe tener al menos 6 caracteres."
            !parsedMsg.isNullOrBlank() -> parsedMsg
            code == 401 || code == 403 -> "Anon Key inválida para Supabase Auth."
            else -> body.take(120).ifBlank { "Error de autenticación" }
        }
        return "Error Auth HTTP $code: $hint"
    }

    private fun formatHttpError(code: Int, table: String, body: String): String {
        val parsedMsg = extractJsonMessage(body)
        val hint = when {
            !parsedMsg.isNullOrBlank() -> parsedMsg
            code == 401 || code == 403 -> "Anon Key inválida o políticas RLS bloqueando '$table'"
            code == 404 -> "Tabla '$table' no encontrada en Supabase"
            else -> body.take(120).ifBlank { "Error de servidor" }
        }
        return "Error HTTP $code ($table): $hint"
    }

    private fun extractJsonMessage(body: String): String? = runCatching {
        if (body.isBlank()) null
        else {
            val map = mapAdapter.fromJson(body)
            (map?.get("msg") as? String)
                ?: (map?.get("message") as? String)
                ?: (map?.get("error_description") as? String)
                ?: (map?.get("error") as? String)
                ?: (map?.get("hint") as? String)
        }
    }.getOrNull()

    companion object {
        fun defaultClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .build()
    }
}

private class FlexibleRemoteOrderAdapterFactory : JsonAdapter.Factory {
    override fun create(
        type: Type,
        annotations: MutableSet<out Annotation>,
        moshi: Moshi
    ): JsonAdapter<*>? {
        if (annotations.isNotEmpty() || Types.getRawType(type) != RemoteOrderDto::class.java) {
            return null
        }
        val delegate: JsonAdapter<RemoteOrderDto> = moshi.nextAdapter(this, type, annotations)
        val mapAdapter: JsonAdapter<Map<String, Any?>> = moshi.adapter(
            Types.newParameterizedType(Map::class.java, String::class.java, Any::class.java)
        )
        val anyAdapter: JsonAdapter<Any> = moshi.adapter(Any::class.java)

        return object : JsonAdapter<RemoteOrderDto>() {
            override fun fromJson(reader: JsonReader): RemoteOrderDto? {
                val raw = mapAdapter.fromJson(reader) ?: return null
                val normalized = normalizeOrderJsonMap(raw, anyAdapter)
                return delegate.fromJsonValue(normalized)
            }

            override fun toJson(writer: JsonWriter, value: RemoteOrderDto?) {
                delegate.toJson(writer, value)
            }
        }
    }

    private fun normalizeOrderJsonMap(
        raw: Map<String, Any?>,
        anyAdapter: JsonAdapter<Any>
    ): Map<String, Any?> {
        val out = LinkedHashMap<String, Any?>()
        for ((k, v) in raw) {
            // Preserve nullable delivered_at_millis; drop nulls on non-null Kotlin default fields
            if (v != null || k == "delivered_at_millis") {
                out[k] = v
            }
        }

        // 1. unlock_pattern (List<Int>)
        out["unlock_pattern"] = parsePatternField(raw["unlock_pattern"], anyAdapter)

        // 2. labels / etiquetas_json (List<RemoteOrderLabelDto>)
        val primaryLabels = parseLabelsField(raw["labels"], anyAdapter)
        val fallbackLabels = if (primaryLabels.isEmpty()) {
            parseLabelsField(raw["etiquetas_json"], anyAdapter)
        } else {
            emptyList()
        }
        out["labels"] = if (primaryLabels.isNotEmpty()) primaryLabels else fallbackLabels

        // 3. reception_check / checklist_json (Map<String, String>)
        val primaryCheck = parseChecklistField(raw["reception_check"], anyAdapter)
        val fallbackCheck = if (primaryCheck.isEmpty()) {
            parseChecklistField(raw["checklist_json"], anyAdapter)
        } else {
            emptyMap()
        }
        out["reception_check"] = if (primaryCheck.isNotEmpty()) primaryCheck else fallbackCheck

        return out
    }

    private fun parseJsonValueIfString(rawValue: Any?, anyAdapter: JsonAdapter<Any>): Any? {
        if (rawValue !is String) return rawValue
        val trimmed = rawValue.trim()
        if (trimmed.isEmpty() || trimmed.equals("null", ignoreCase = true)) return null
        return runCatching { anyAdapter.fromJson(trimmed) }.getOrNull() ?: trimmed
    }

    private fun parsePatternField(rawValue: Any?, anyAdapter: JsonAdapter<Any>): List<Int> {
        val resolved = parseJsonValueIfString(rawValue, anyAdapter) ?: return emptyList()
        return when (resolved) {
            is List<*> -> resolved.mapNotNull { elem ->
                when (elem) {
                    is Number -> elem.toInt()
                    is String -> elem.trim().toIntOrNull()
                    else -> null
                }
            }.filter { it in 0..8 }
            is String -> resolved.split(',', '-', ' ', '→', ';')
                .mapNotNull { it.trim().toIntOrNull() }
                .filter { it in 0..8 }
            else -> emptyList()
        }
    }

    private fun parseLabelsField(
        rawValue: Any?,
        anyAdapter: JsonAdapter<Any>
    ): List<Map<String, String>> {
        val resolved = parseJsonValueIfString(rawValue, anyAdapter) ?: return emptyList()
        val rawItems: List<*> = when (resolved) {
            is List<*> -> resolved
            is Map<*, *> -> listOf(resolved)
            else -> return emptyList()
        }
        return rawItems.mapNotNull { item ->
            when (item) {
                is Map<*, *> -> {
                    val name = (item["name"] ?: item["nombre"] ?: item["label"])?.toString()?.trim().orEmpty()
                    if (name.isBlank()) return@mapNotNull null
                    val color = (item["colorOption"] ?: item["color_option"] ?: item["color"])
                        ?.toString()
                        ?.trim()
                        ?.ifBlank { null }
                        ?: "BLUE"
                    mapOf("name" to name, "colorOption" to color)
                }
                is String -> {
                    val clean = item.trim()
                    if (clean.isBlank()) null else mapOf("name" to clean, "colorOption" to "BLUE")
                }
                else -> null
            }
        }
    }

    private fun parseChecklistField(
        rawValue: Any?,
        anyAdapter: JsonAdapter<Any>
    ): Map<String, String> {
        val resolved = parseJsonValueIfString(rawValue, anyAdapter) ?: return emptyMap()
        return when (resolved) {
            is Map<*, *> -> {
                val map = LinkedHashMap<String, String>()
                for ((k, v) in resolved) {
                    val keyStr = k?.toString()?.trim().orEmpty()
                    val valStr = v?.toString()?.trim().orEmpty()
                    if (keyStr.isNotBlank() && valStr.isNotBlank()) {
                        map[keyStr] = valStr
                    }
                }
                map
            }
            is List<*> -> {
                val map = LinkedHashMap<String, String>()
                for (item in resolved) {
                    if (item is Map<*, *>) {
                        val keyStr = (item["key"] ?: item["item"] ?: item["id"] ?: item["name"])
                            ?.toString()?.trim().orEmpty()
                        val valStr = (item["status"] ?: item["state"] ?: item["value"] ?: item["estado"])
                            ?.toString()?.trim().orEmpty()
                        if (keyStr.isNotBlank() && valStr.isNotBlank()) {
                            map[keyStr] = valStr
                        }
                    }
                }
                map
            }
            else -> emptyMap()
        }
    }
}
