package com.example.model

import java.util.Calendar

enum class TagColorOption(
    val label: String,
    val containerHex: Long,
    val textHex: Long,
    val accentHex: Long
) {
    RED("Rojo", 0xFFFEE2E2, 0xFF7F1D1D, 0xFFB91C1C),
    BLUE("Azul", 0xFFDBEAFE, 0xFF1E3A8A, 0xFF1D4ED8),
    CYAN("Celeste", 0xFFE0F2FE, 0xFF0C4A6E, 0xFF0369A1),
    AMBER("Ámbar", 0xFFFEF3C7, 0xFF78350F, 0xFFB45309),
    GREEN("Verde", 0xFFDCFCE7, 0xFF14532D, 0xFF15803D),
    PURPLE("Violeta", 0xFFF3E8FF, 0xFF581C87, 0xFF7E22CE),
    SLATE("Gris", 0xFFE2E8F0, 0xFF1E293B, 0xFF475569)
}

data class WorkshopTag(
    val id: Long = 0L,
    val name: String,
    val colorOption: TagColorOption = TagColorOption.BLUE,
    val createdAtMillis: Long = System.currentTimeMillis()
)

data class OrderLabel(
    val name: String,
    val colorOption: TagColorOption = TagColorOption.BLUE
)

object DefaultWorkshopTags {
    fun entries(nowMillis: Long = System.currentTimeMillis()): List<WorkshopTag> = listOf(
        WorkshopTag(name = "Urgente", colorOption = TagColorOption.RED, createdAtMillis = nowMillis),
        WorkshopTag(name = "Garantía", colorOption = TagColorOption.BLUE, createdAtMillis = nowMillis),
        WorkshopTag(name = "Equipo Mojado", colorOption = TagColorOption.CYAN, createdAtMillis = nowMillis),
        WorkshopTag(name = "Cliente VIP", colorOption = TagColorOption.AMBER, createdAtMillis = nowMillis),
        WorkshopTag(name = "Falta Seña", colorOption = TagColorOption.PURPLE, createdAtMillis = nowMillis)
    )
}

enum class PaymentStatus(val label: String) {
    PENDIENTE("Pendiente de pago"),
    SENADO("Señado"),
    PAGADO_TOTAL("Pagado total")
}

enum class CashMovementType(val label: String) {
    INGRESO_EXTRA("Ingreso extra"),
    EGRESO_GASTO("Gasto del taller")
}

data class CashMovement(
    val id: Long = 0L,
    val type: CashMovementType,
    val category: String,
    val description: String,
    val amount: Double,
    val timestampMillis: Long = System.currentTimeMillis()
)

enum class CashFilterMode(val label: String) {
    MES("Por Mes"),
    DIA("Por Día")
}

data class RankedStatItem(
    val name: String,
    val count: Int,
    val totalRevenue: Double
)

data class MonthlyReportSummary(
    val year: Int,
    val monthZeroBased: Int,
    val totalOrdersInMonth: Int,
    val repairedAndDeliveredCount: Int,
    val deliveredCount: Int,
    val readyForPickupCount: Int,
    val totalBilled: Double,
    val totalPartCost: Double,
    val netRepairProfit: Double,
    val extraIncome: Double,
    val workshopExpenses: Double,
    val realCashBalance: Double,
    val monthTopIssues: List<RankedStatItem>,
    val monthTopModels: List<RankedStatItem>,
    val allTimeTopIssues: List<RankedStatItem>,
    val allTimeTopModels: List<RankedStatItem>,
    val monthCompletedOrders: List<RepairOrder>
)

data class CashBalanceSummary(
    val filterMode: CashFilterMode,
    val repairRevenue: Double,
    val repairPartCost: Double,
    val repairNetProfit: Double,
    val extraIncome: Double,
    val workshopExpenses: Double,
    val realCashBalance: Double,
    val movements: List<CashMovement>
)

object WorkshopStatsCalculator {

    fun effectiveCompletionMillis(order: RepairOrder): Long =
        if (order.status == OrderStatus.ENTREGADO) {
            order.deliveredAtMillis ?: order.updatedAtMillis
        } else {
            order.updatedAtMillis
        }

    fun isSameLocalMonthYear(millis: Long, year: Int, monthZeroBased: Int): Boolean {
        val cal = Calendar.getInstance().apply { timeInMillis = millis }
        return cal.get(Calendar.YEAR) == year && cal.get(Calendar.MONTH) == monthZeroBased
    }

    fun isSameLocalDay(millisA: Long, millisB: Long): Boolean {
        val calA = Calendar.getInstance().apply { timeInMillis = millisA }
        val calB = Calendar.getInstance().apply { timeInMillis = millisB }
        return calA.get(Calendar.YEAR) == calB.get(Calendar.YEAR) &&
            calA.get(Calendar.DAY_OF_YEAR) == calB.get(Calendar.DAY_OF_YEAR)
    }

    fun computeMonthlyReport(
        orders: List<RepairOrder>,
        cashMovements: List<CashMovement>,
        year: Int,
        monthZeroBased: Int
    ): MonthlyReportSummary {
        val completedInMonth = orders.filter { order ->
            order.isCompletedOrReady &&
                isSameLocalMonthYear(effectiveCompletionMillis(order), year, monthZeroBased)
        }
        val receivedOrCompletedInMonth = orders.filter { order ->
            isSameLocalMonthYear(order.createdAtMillis, year, monthZeroBased) ||
                (order.isCompletedOrReady && isSameLocalMonthYear(effectiveCompletionMillis(order), year, monthZeroBased))
        }

        val totalBilled = completedInMonth.sumOf { it.estimatedBudget }
        val totalPartCost = completedInMonth.sumOf { it.internalPartCost }
        val netRepairProfit = totalBilled - totalPartCost

        val monthMovements = cashMovements.filter {
            isSameLocalMonthYear(it.timestampMillis, year, monthZeroBased)
        }
        val extraIncome = monthMovements
            .filter { it.type == CashMovementType.INGRESO_EXTRA }
            .sumOf { it.amount }
        val workshopExpenses = monthMovements
            .filter { it.type == CashMovementType.EGRESO_GASTO }
            .sumOf { it.amount }
        val realCashBalance = netRepairProfit + extraIncome - workshopExpenses

        return MonthlyReportSummary(
            year = year,
            monthZeroBased = monthZeroBased,
            totalOrdersInMonth = receivedOrCompletedInMonth.size,
            repairedAndDeliveredCount = completedInMonth.size,
            deliveredCount = completedInMonth.count { it.status == OrderStatus.ENTREGADO },
            readyForPickupCount = completedInMonth.count { it.status == OrderStatus.LISTO_PARA_ENTREGAR },
            totalBilled = totalBilled,
            totalPartCost = totalPartCost,
            netRepairProfit = netRepairProfit,
            extraIncome = extraIncome,
            workshopExpenses = workshopExpenses,
            realCashBalance = realCashBalance,
            monthTopIssues = rankOrdersBy(receivedOrCompletedInMonth) { it.reportedIssue },
            monthTopModels = rankOrdersBy(receivedOrCompletedInMonth) { it.deviceModel },
            allTimeTopIssues = rankOrdersBy(orders) { it.reportedIssue },
            allTimeTopModels = rankOrdersBy(orders) { it.deviceModel },
            monthCompletedOrders = completedInMonth.sortedByDescending { effectiveCompletionMillis(it) }
        )
    }

    fun computeCashBalance(
        orders: List<RepairOrder>,
        cashMovements: List<CashMovement>,
        filterMode: CashFilterMode,
        year: Int,
        monthZeroBased: Int,
        dayMillis: Long
    ): CashBalanceSummary {
        val matchesPeriod: (Long) -> Boolean = { millis ->
            when (filterMode) {
                CashFilterMode.MES -> isSameLocalMonthYear(millis, year, monthZeroBased)
                CashFilterMode.DIA -> isSameLocalDay(millis, dayMillis)
            }
        }

        val completedOrders = orders.filter { order ->
            order.isCompletedOrReady && matchesPeriod(effectiveCompletionMillis(order))
        }
        val repairRevenue = completedOrders.sumOf { it.estimatedBudget }
        val repairPartCost = completedOrders.sumOf { it.internalPartCost }
        val repairNetProfit = repairRevenue - repairPartCost

        val filteredMovements = cashMovements
            .filter { matchesPeriod(it.timestampMillis) }
            .sortedByDescending { it.timestampMillis }
        val extraIncome = filteredMovements
            .filter { it.type == CashMovementType.INGRESO_EXTRA }
            .sumOf { it.amount }
        val workshopExpenses = filteredMovements
            .filter { it.type == CashMovementType.EGRESO_GASTO }
            .sumOf { it.amount }
        val realCashBalance = repairNetProfit + extraIncome - workshopExpenses

        return CashBalanceSummary(
            filterMode = filterMode,
            repairRevenue = repairRevenue,
            repairPartCost = repairPartCost,
            repairNetProfit = repairNetProfit,
            extraIncome = extraIncome,
            workshopExpenses = workshopExpenses,
            realCashBalance = realCashBalance,
            movements = filteredMovements
        )
    }

    private fun rankOrdersBy(
        orders: List<RepairOrder>,
        selector: (RepairOrder) -> String
    ): List<RankedStatItem> {
        if (orders.isEmpty()) return emptyList()
        data class Bucket(
            val displayCounts: MutableMap<String, Int> = linkedMapOf(),
            var count: Int = 0,
            var totalRevenue: Double = 0.0
        )

        val grouped = linkedMapOf<String, Bucket>()
        orders.forEach { order ->
            val raw = selector(order).trim().replace(Regex("""\s+"""), " ")
            if (raw.isBlank()) return@forEach
            val key = raw.lowercase()
            val bucket = grouped.getOrPut(key) { Bucket() }
            bucket.count += 1
            bucket.totalRevenue += order.estimatedBudget
            bucket.displayCounts[raw] = (bucket.displayCounts[raw] ?: 0) + 1
        }

        return grouped.values
            .map { bucket ->
                val bestLabel = bucket.displayCounts.maxByOrNull { it.value }?.key.orEmpty()
                RankedStatItem(
                    name = bestLabel,
                    count = bucket.count,
                    totalRevenue = bucket.totalRevenue
                )
            }
            .sortedWith(
                compareByDescending<RankedStatItem> { it.count }
                    .thenByDescending { it.totalRevenue }
                    .thenBy { it.name.lowercase() }
            )
            .take(5)
    }
}
