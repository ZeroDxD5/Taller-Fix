package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.model.CheckItemKey
import com.example.model.CheckStatus
import com.example.model.OrderStatus
import com.example.model.RepairOrder
import com.example.model.defaultReceptionCheck
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader

@JsonClass(generateAdapter = true)
data class BackupOrderDto(
    val orderCode: String,
    val createdAtMillis: Long,
    val clientName: String,
    val clientPhone: String,
    val deviceModel: String,
    val reportedIssue: String,
    val estimatedDeliveryMillis: Long,
    val estimatedBudget: Double,
    val internalPartCost: Double,
    val receptionCheck: Map<String, String> = emptyMap(),
    val status: String,
    val repairNotes: String = "",
    val updatedAtMillis: Long
)

@JsonClass(generateAdapter = true)
data class BackupPayloadDto(
    val schemaVersion: Int = 1,
    val app: String = "TallerFix",
    val exportedAtMillis: Long,
    val totalOrders: Int,
    val orders: List<BackupOrderDto>
)

object BackupManager {
    private val moshi: Moshi = Moshi.Builder().build()
    private val payloadAdapter = moshi.adapter(BackupPayloadDto::class.java).indent("  ")

    fun suggestedFileName(nowMillis: Long = System.currentTimeMillis()): String =
        "TallerFix_Backup_${Formatters.formatBackupTimestamp(nowMillis)}.json"

    fun serializeOrdersToJson(
        orders: List<RepairOrder>,
        exportedAtMillis: Long = System.currentTimeMillis()
    ): String {
        val dtoOrders = orders.map { order ->
            BackupOrderDto(
                orderCode = order.orderCode,
                createdAtMillis = order.createdAtMillis,
                clientName = order.clientName,
                clientPhone = order.clientPhone,
                deviceModel = order.deviceModel,
                reportedIssue = order.reportedIssue,
                estimatedDeliveryMillis = order.estimatedDeliveryMillis,
                estimatedBudget = order.estimatedBudget,
                internalPartCost = order.internalPartCost,
                receptionCheck = CheckItemKey.entries.associate { item ->
                    item.storageKey to (order.receptionCheck[item] ?: CheckStatus.SIN_PROBAR).name
                },
                status = order.status.name,
                repairNotes = order.repairNotes,
                updatedAtMillis = order.updatedAtMillis
            )
        }
        val payload = BackupPayloadDto(
            schemaVersion = 1,
            app = "TallerFix",
            exportedAtMillis = exportedAtMillis,
            totalOrders = dtoOrders.size,
            orders = dtoOrders
        )
        return payloadAdapter.toJson(payload)
    }

    fun parseOrdersFromJson(rawJson: String): Result<List<RepairOrder>> {
        if (rawJson.isBlank()) {
            return Result.failure(IllegalArgumentException("El archivo seleccionado está vacío."))
        }
        return runCatching {
            val payload = payloadAdapter.fromJson(rawJson)
                ?: throw IllegalArgumentException("El formato del respaldo JSON no es válido.")

            if (payload.app != "TallerFix" && payload.orders.isEmpty()) {
                throw IllegalArgumentException("El archivo no corresponde a un respaldo de TallerFix.")
            }

            payload.orders.map { dto ->
                require(dto.orderCode.isNotBlank()) { "Hay una orden sin código en el respaldo." }
                val checkMap = defaultReceptionCheck().toMutableMap()
                dto.receptionCheck.forEach { (keyStr, statusStr) ->
                    val item = CheckItemKey.fromStorageKey(keyStr)
                    val status = runCatching { CheckStatus.valueOf(statusStr) }.getOrNull()
                    if (item != null && status != null) {
                        checkMap[item] = status
                    }
                }
                val parsedStatus = runCatching { OrderStatus.valueOf(dto.status) }
                    .getOrDefault(OrderStatus.RECIBIDO)

                RepairOrder(
                    id = 0L,
                    orderCode = dto.orderCode.trim().uppercase(),
                    createdAtMillis = dto.createdAtMillis,
                    clientName = dto.clientName,
                    clientPhone = dto.clientPhone,
                    deviceModel = dto.deviceModel,
                    reportedIssue = dto.reportedIssue,
                    estimatedDeliveryMillis = dto.estimatedDeliveryMillis,
                    estimatedBudget = dto.estimatedBudget,
                    internalPartCost = dto.internalPartCost,
                    receptionCheck = checkMap,
                    status = parsedStatus,
                    repairNotes = dto.repairNotes,
                    updatedAtMillis = dto.updatedAtMillis
                )
            }
        }
    }

    suspend fun writeBackupToUri(
        context: Context,
        uri: Uri,
        orders: List<RepairOrder>
    ): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val json = serializeOrdersToJson(orders)
            val outputStream = context.contentResolver.openOutputStream(uri)
                ?: throw IllegalStateException("No se pudo abrir el archivo de destino para escritura.")
            outputStream.use { stream ->
                stream.write(json.toByteArray(Charsets.UTF_8))
                stream.flush()
            }
            orders.size
        }
    }

    suspend fun readBackupFromUri(
        context: Context,
        uri: Uri
    ): Result<List<RepairOrder>> = withContext(Dispatchers.IO) {
        runCatching {
            val inputStream = context.contentResolver.openInputStream(uri)
                ?: throw IllegalStateException("No se pudo leer el archivo seleccionado.")
            val rawJson = inputStream.use { stream ->
                BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).readText()
            }
            parseOrdersFromJson(rawJson).getOrThrow()
        }
    }

    fun shareBackupUri(context: Context, uri: Uri): Result<Unit> {
        return runCatching {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/json"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Respaldo TallerFix")
                putExtra(Intent.EXTRA_TEXT, "Respaldo de historial de reparaciones de TallerFix (.json).")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(shareIntent, "Compartir respaldo JSON").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        }
    }
}
