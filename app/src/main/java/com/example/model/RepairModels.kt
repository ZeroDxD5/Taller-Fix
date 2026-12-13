package com.example.model

import java.security.SecureRandom

const val WARRANTY_CONDITIONS_TEXT =
    "Garantía de 30 días sobre la reparación realizada. No cubre humedad, golpes ni sellos rotos."

const val OWNERSHIP_DECLARATION_CHECKBOX_LABEL =
    "Cliente declara titularidad y conoce sus claves de Google/iCloud"

const val OWNERSHIP_FRP_DISCLAIMER_TEXT =
    "Nota: El cliente declara ser titular del equipo. El taller no se responsabiliza por bloqueos de cuentas personales (Google/iCloud) olvidadas tras actualizaciones o restablecimientos."

enum class OrderStatus(val label: String) {
    RECIBIDO("Recibido"),
    EN_DIAGNOSTICO("En diagnóstico"),
    ESPERANDO_REPUESTO("Esperando repuesto"),
    EN_REPARACION("En reparación"),
    LISTO_PARA_ENTREGAR("Listo para entregar"),
    ENTREGADO("Entregado")
}

enum class DashboardFilter(val label: String) {
    TODAS("Todas"),
    PARA_ENTREGAR_HOY("Para entregar hoy"),
    PENDIENTES("Pendientes"),
    LISTOS_ENTREGADOS("Listos / Entregados")
}

enum class CheckStatus(val label: String) {
    FUNCIONA("Funciona"),
    NO_FUNCIONA("No funciona"),
    SIN_PROBAR("Sin probar");

    fun next(): CheckStatus = when (this) {
        SIN_PROBAR -> FUNCIONA
        FUNCIONA -> NO_FUNCIONA
        NO_FUNCIONA -> SIN_PROBAR
    }
}

enum class CheckItemKey(val storageKey: String, val label: String) {
    ENCIENDE("enciende", "Enciende"),
    PANTALLA("pantalla", "Pantalla"),
    TACTIL("tactil", "Táctil"),
    SENAL_SIM("senal_sim", "Señal/SIM"),
    CARGA("carga", "Carga"),
    ALTAVOZ("altavoz", "Altavoz"),
    MICROFONO("microfono", "Micrófono"),
    CAMARAS("camaras", "Cámaras");

    companion object {
        fun fromStorageKey(key: String): CheckItemKey? = entries.find { it.storageKey == key }
    }
}

data class SparePart(
    val id: Long = 0L,
    val name: String,
    val compatibleModel: String,
    val stockQuantity: Int,
    val unitCost: Double,
    val updatedAtMillis: Long = System.currentTimeMillis()
) {
    val isOutOfStock: Boolean get() = stockQuantity <= 0
    val isLowStock: Boolean get() = stockQuantity <= 1
}

data class RepairOrder(
    val id: Long = 0L,
    val orderCode: String,
    val createdAtMillis: Long,
    val clientName: String,
    val clientPhone: String,
    val deviceModel: String,
    val reportedIssue: String,
    val estimatedDeliveryMillis: Long,
    val estimatedBudget: Double,
    val internalPartCost: Double,
    val receptionCheck: Map<CheckItemKey, CheckStatus>,
    val status: OrderStatus,
    val repairNotes: String,
    val updatedAtMillis: Long,
    val unlockPinOrPassword: String = "",
    val unlockPattern: List<Int> = emptyList(),
    val photoPaths: List<String> = emptyList(),
    val usedSparePartId: Long? = null,
    val usedSparePartName: String = "",
    val deliveredAtMillis: Long? = null,
    val labels: List<OrderLabel> = emptyList(),
    val paymentStatus: PaymentStatus = PaymentStatus.PENDIENTE,
    val advancePaymentAmount: Double = 0.0,
    val ownershipDeclared: Boolean = true,
    val clientSignatureBase64: String = ""
) {
    val netProfit: Double
        get() = estimatedBudget - internalPartCost

    val normalizedAdvancePayment: Double
        get() = when (paymentStatus) {
            PaymentStatus.PENDIENTE -> 0.0
            PaymentStatus.SENADO -> advancePaymentAmount.coerceIn(0.0, estimatedBudget.coerceAtLeast(0.0))
            PaymentStatus.PAGADO_TOTAL -> estimatedBudget.coerceAtLeast(0.0)
        }

    val remainingBalance: Double
        get() = when (paymentStatus) {
            PaymentStatus.PENDIENTE -> estimatedBudget.coerceAtLeast(0.0)
            PaymentStatus.SENADO -> (estimatedBudget - advancePaymentAmount.coerceAtLeast(0.0)).coerceAtLeast(0.0)
            PaymentStatus.PAGADO_TOTAL -> 0.0
        }

    val isPending: Boolean
        get() = status == OrderStatus.RECIBIDO ||
            status == OrderStatus.EN_DIAGNOSTICO ||
            status == OrderStatus.ESPERANDO_REPUESTO ||
            status == OrderStatus.EN_REPARACION

    val isReadyForPickup: Boolean
        get() = status == OrderStatus.LISTO_PARA_ENTREGAR

    val isCompletedOrReady: Boolean
        get() = status == OrderStatus.LISTO_PARA_ENTREGAR || status == OrderStatus.ENTREGADO
}

data class FrequentClient(
    val clientName: String,
    val clientPhone: String,
    val orderCount: Int = 1,
    val lastOrderMillis: Long = 0L
)

object FrequentClientSuggester {
    private fun normalizeDigits(phone: String): String =
        phone.filter { it.isDigit() }

    private fun normalizeName(name: String): String =
        name.trim().lowercase().replace(Regex("""\s+"""), " ")

    fun extractFrequentClients(orders: List<RepairOrder>): List<FrequentClient> {
        if (orders.isEmpty()) return emptyList()
        val sortedOrders = orders.sortedByDescending { it.createdAtMillis }
        val grouped = linkedMapOf<String, MutableList<RepairOrder>>()
        sortedOrders.forEach { order ->
            val name = order.clientName.trim()
            val phone = order.clientPhone.trim()
            if (name.isBlank() && phone.isBlank()) return@forEach
            val digits = normalizeDigits(phone)
            val key = if (digits.length >= 6) {
                "phone:$digits"
            } else {
                "name:${normalizeName(name)}"
            }
            grouped.getOrPut(key) { mutableListOf() }.add(order)
        }
        return grouped.values.map { group ->
            val latest = group.first()
            FrequentClient(
                clientName = latest.clientName.trim(),
                clientPhone = latest.clientPhone.trim(),
                orderCount = group.size,
                lastOrderMillis = latest.createdAtMillis
            )
        }.sortedWith(
            compareByDescending<FrequentClient> { it.orderCount }
                .thenByDescending { it.lastOrderMillis }
        )
    }

    fun findSuggestions(
        clients: List<FrequentClient>,
        nameQuery: String,
        phoneQuery: String,
        maxResults: Int = 5
    ): List<FrequentClient> {
        val trimmedName = normalizeName(nameQuery)
        val trimmedPhoneRaw = phoneQuery.trim().lowercase()
        val queryDigits = normalizeDigits(phoneQuery)

        if (trimmedName.length < 2 && queryDigits.length < 3 && trimmedPhoneRaw.length < 3) {
            return emptyList()
        }

        // Hide suggestions if the user already filled an exact match
        val alreadyExactMatch = clients.any { client ->
            normalizeName(client.clientName) == trimmedName &&
                client.clientPhone.trim().equals(phoneQuery.trim(), ignoreCase = true)
        }
        if (alreadyExactMatch) return emptyList()

        return clients.filter { client ->
            val nameMatches = trimmedName.length >= 2 &&
                normalizeName(client.clientName).contains(trimmedName)
            val phoneMatches = (queryDigits.length >= 3 && normalizeDigits(client.clientPhone).contains(queryDigits)) ||
                (trimmedPhoneRaw.length >= 3 && client.clientPhone.lowercase().contains(trimmedPhoneRaw))
            nameMatches || phoneMatches
        }.take(maxResults)
    }
}

sealed interface WarrantyStatus {
    val deliveredAtMillis: Long
    val expiresAtMillis: Long

    data class Active(
        val remainingDays: Int,
        override val deliveredAtMillis: Long,
        override val expiresAtMillis: Long
    ) : WarrantyStatus

    data class Expired(
        val daysExpired: Int,
        override val deliveredAtMillis: Long,
        override val expiresAtMillis: Long
    ) : WarrantyStatus
}

object WarrantyCalculator {
    const val WARRANTY_DAYS = 30

    fun evaluate(
        deliveredAtMillis: Long,
        nowMillis: Long = System.currentTimeMillis()
    ): WarrantyStatus {
        val deliveredDayStart = localDayStartMillis(deliveredAtMillis)
        val todayStart = localDayStartMillis(nowMillis)
        val elapsedDays = ((todayStart - deliveredDayStart) / 86_400_000L).toInt().coerceAtLeast(0)
        val expiresAtMillis = addDays(deliveredAtMillis, WARRANTY_DAYS)
        val remainingDays = WARRANTY_DAYS - elapsedDays

        return if (remainingDays > 0) {
            WarrantyStatus.Active(
                remainingDays = remainingDays,
                deliveredAtMillis = deliveredAtMillis,
                expiresAtMillis = expiresAtMillis
            )
        } else {
            WarrantyStatus.Expired(
                daysExpired = (elapsedDays - WARRANTY_DAYS).coerceAtLeast(0),
                deliveredAtMillis = deliveredAtMillis,
                expiresAtMillis = expiresAtMillis
            )
        }
    }

    private fun localDayStartMillis(millis: Long): Long {
        val cal = java.util.Calendar.getInstance().apply {
            timeInMillis = millis
            set(java.util.Calendar.HOUR_OF_DAY, 0)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    private fun addDays(millis: Long, days: Int): Long {
        val cal = java.util.Calendar.getInstance().apply {
            timeInMillis = millis
            add(java.util.Calendar.DAY_OF_YEAR, days)
        }
        return cal.timeInMillis
    }
}

fun defaultReceptionCheck(): Map<CheckItemKey, CheckStatus> =
    CheckItemKey.entries.associateWith { CheckStatus.SIN_PROBAR }

object OrderCodeGenerator {
    private const val ALPHANUMERIC = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"
    private val random = SecureRandom()

    fun generate(existingCodes: Set<String> = emptySet()): String {
        repeat(50) {
            val suffix = buildString(4) {
                repeat(4) {
                    append(ALPHANUMERIC[random.nextInt(ALPHANUMERIC.length)])
                }
            }
            val code = "ORD-$suffix"
            if (code !in existingCodes) return code
        }
        val fallback = (System.currentTimeMillis() % 1_000_000L)
            .toString(36)
            .uppercase()
            .padStart(4, '0')
            .takeLast(4)
        return "ORD-$fallback"
    }
}

enum class PublicTrackingStage(val stepIndex: Int, val label: String) {
    RECIBIDO(1, "Recibido"),
    EN_DIAGNOSTICO(2, "En diagnóstico"),
    EN_REPARACION(3, "En reparación"),
    LISTO_PARA_RETIRAR(4, "Listo para retirar"),
    ENTREGADO(5, "Entregado")
}

data class PublicOrderTrackingInfo(
    val orderCode: String,
    val deviceModel: String,
    val reportedIssue: String,
    val status: OrderStatus,
    val statusLabel: String,
    val activeStage: PublicTrackingStage,
    val stageStepNumber: Int,
    val totalStages: Int = 5,
    val estimatedBudget: Double,
    val paymentStatus: PaymentStatus,
    val advancePayment: Double,
    val remainingBalance: Double,
    val createdAtMillis: Long,
    val estimatedDeliveryMillis: Long,
    val isWaitingSparePart: Boolean
)

object OrderPublicTrackingFilter {
    fun resolveStage(status: OrderStatus): PublicTrackingStage = when (status) {
        OrderStatus.RECIBIDO -> PublicTrackingStage.RECIBIDO
        OrderStatus.EN_DIAGNOSTICO -> PublicTrackingStage.EN_DIAGNOSTICO
        OrderStatus.ESPERANDO_REPUESTO,
        OrderStatus.EN_REPARACION -> PublicTrackingStage.EN_REPARACION
        OrderStatus.LISTO_PARA_ENTREGAR -> PublicTrackingStage.LISTO_PARA_RETIRAR
        OrderStatus.ENTREGADO -> PublicTrackingStage.ENTREGADO
    }

    fun filter(order: RepairOrder): PublicOrderTrackingInfo {
        val stage = resolveStage(order.status)
        val statusLabel = when (order.status) {
            OrderStatus.ESPERANDO_REPUESTO -> "En reparación · Esperando repuesto"
            OrderStatus.LISTO_PARA_ENTREGAR -> "Listo para retirar"
            else -> order.status.label
        }
        return PublicOrderTrackingInfo(
            orderCode = order.orderCode.trim().uppercase(),
            deviceModel = order.deviceModel.trim().ifBlank { "Equipo en servicio" },
            reportedIssue = order.reportedIssue.trim().ifBlank { "Revisión técnica" },
            status = order.status,
            statusLabel = statusLabel,
            activeStage = stage,
            stageStepNumber = stage.stepIndex,
            estimatedBudget = order.estimatedBudget.coerceAtLeast(0.0),
            paymentStatus = order.paymentStatus,
            advancePayment = order.normalizedAdvancePayment,
            remainingBalance = order.remainingBalance,
            createdAtMillis = order.createdAtMillis,
            estimatedDeliveryMillis = order.estimatedDeliveryMillis,
            isWaitingSparePart = order.status == OrderStatus.ESPERANDO_REPUESTO
        )
    }
}

object TrackingLinkHelper {
    const val PUBLIC_WEB_BASE_URL = "https://zerodxd5.github.io/Taller-Fix/"

    fun buildTrackingUrl(orderCode: String, baseUrl: String = PUBLIC_WEB_BASE_URL): String {
        val cleanCode = orderCode.trim().uppercase()
        val cleanBase = baseUrl.trim().trimEnd('?', '&')
        val separator = if ('?' in cleanBase) "&" else "?"
        val encoded = java.net.URLEncoder.encode(cleanCode, java.nio.charset.StandardCharsets.UTF_8.name())
        return "${cleanBase}${separator}orden=$encoded"
    }
}
