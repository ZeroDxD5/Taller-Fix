package com.example.model

import java.security.SecureRandom

const val WARRANTY_CONDITIONS_TEXT =
    "Garantía de 30 días sobre la reparación realizada. No cubre humedad, golpes ni sellos rotos."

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
    val usedSparePartName: String = ""
) {
    val netProfit: Double
        get() = estimatedBudget - internalPartCost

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
