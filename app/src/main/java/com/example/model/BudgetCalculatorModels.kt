package com.example.model

import android.content.Context
import com.example.util.Formatters
import kotlin.math.roundToLong

data class PaymentMethodPreset(
    val id: String,
    val label: String,
    val feePercent: Double,
    val installments: Int
) {
    val defaultFeePercent: Double
        get() = feePercent
}

data class BudgetCalculationResult(
    val partCost: Double,
    val laborCost: Double,
    val method: PaymentMethodPreset,
    val feePercent: Double,
    val installments: Int,
    val netWorkshopTarget: Double,
    val totalToCharge: Double,
    val installmentAmount: Double,
    val estimatedFeeAmount: Double,
    val netWorkshopProfit: Double
) {
    val estimatedCommissionFee: Double
        get() = estimatedFeeAmount
    val cleanNetProfit: Double
        get() = netWorkshopProfit
}

data class PrefilledBudgetQuote(
    val totalToCharge: Double,
    val partCost: Double,
    val laborCost: Double,
    val paymentMethodLabel: String,
    val installments: Int,
    val installmentAmount: Double,
    val descriptionNote: String = ""
)

object BudgetCalculator {
    val defaultPresets: List<PaymentMethodPreset> = listOf(
        PaymentMethodPreset(
            id = "efectivo_transferencia",
            label = "Efectivo / Transferencia",
            feePercent = 0.0,
            installments = 1
        ),
        PaymentMethodPreset(
            id = "debito_qr",
            label = "Débito / QR",
            feePercent = 3.5,
            installments = 1
        ),
        PaymentMethodPreset(
            id = "credito_1",
            label = "Mercado Pago / Crédito 1 cuota",
            feePercent = 6.5,
            installments = 1
        ),
        PaymentMethodPreset(
            id = "cuotas_3",
            label = "3 cuotas",
            feePercent = 18.0,
            installments = 3
        ),
        PaymentMethodPreset(
            id = "cuotas_6",
            label = "6 cuotas",
            feePercent = 30.0,
            installments = 6
        ),
        PaymentMethodPreset(
            id = "cuotas_12",
            label = "12 cuotas",
            feePercent = 48.0,
            installments = 12
        )
    )

    val presets: List<PaymentMethodPreset>
        get() = defaultPresets

    fun defaultFeeRates(): Map<String, Double> =
        defaultPresets.associate { it.id to it.feePercent }

    fun calculate(
        partCost: Double,
        laborCost: Double,
        method: PaymentMethodPreset
    ): BudgetCalculationResult {
        val safePart = partCost.coerceAtLeast(0.0)
        val safeLabor = laborCost.coerceAtLeast(0.0)
        val safeInstallments = method.installments.coerceAtLeast(1)
        val clampedFee = method.feePercent.coerceIn(0.0, 85.0)
        val effectiveMethod = method.copy(feePercent = clampedFee, installments = safeInstallments)
        val netTarget = safePart + safeLabor
        val multiplier = 1.0 - (clampedFee / 100.0)
        val rawTotal = if (multiplier > 0.0) netTarget / multiplier else netTarget
        val roundedTotal = ((rawTotal * 100.0).roundToLong() / 100.0).coerceAtLeast(0.0)
        val estimatedFee = ((roundedTotal - netTarget).coerceAtLeast(0.0) * 100.0).roundToLong() / 100.0
        val perInstallment = (((roundedTotal / safeInstallments) * 100.0).roundToLong() / 100.0).coerceAtLeast(0.0)
        return BudgetCalculationResult(
            partCost = safePart,
            laborCost = safeLabor,
            method = effectiveMethod,
            feePercent = clampedFee,
            installments = safeInstallments,
            netWorkshopTarget = netTarget,
            totalToCharge = roundedTotal,
            installmentAmount = perInstallment,
            estimatedFeeAmount = estimatedFee,
            netWorkshopProfit = safeLabor
        )
    }

    fun calculate(
        partCost: Double,
        laborCost: Double,
        feePercent: Double,
        installments: Int
    ): BudgetCalculationResult {
        val preset = PaymentMethodPreset(
            id = "custom",
            label = if (installments > 1) "$installments cuotas" else "Personalizado",
            feePercent = feePercent,
            installments = installments
        )
        return calculate(partCost = partCost, laborCost = laborCost, method = preset)
    }

    fun buildWhatsAppQuoteMessage(
        deviceOrRepairTitle: String,
        paymentLabel: String,
        result: BudgetCalculationResult
    ): String {
        val cleanTitle = deviceOrRepairTitle.trim().ifBlank { "tu reparación" }
        return buildString {
            appendLine("¡Hola! Te pasamos el presupuesto estimado para *$cleanTitle* en *TallerFix* 📱🔧")
            appendLine()
            appendLine("*Forma de pago:* $paymentLabel")
            appendLine("*Total final:* ${Formatters.formatCurrency(result.totalToCharge)}")
            if (result.installments > 1) {
                appendLine("*Cuotas:* ${result.installments} cuotas de ${Formatters.formatCurrency(result.installmentAmount)}")
            }
            appendLine()
            append("¿Confirmamos para avanzar con el trabajo?")
        }
    }
}

class BudgetFeePreferences(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadPresets(): List<PaymentMethodPreset> =
        BudgetCalculator.defaultPresets.map { preset ->
            if (prefs.contains(KEY_PREFIX + preset.id)) {
                val stored = prefs.getFloat(KEY_PREFIX + preset.id, preset.feePercent.toFloat()).toDouble()
                preset.copy(feePercent = stored.coerceIn(0.0, 85.0))
            } else {
                preset
            }
        }

    fun saveCustomPercent(presetId: String, percent: Double) {
        val clamped = percent.coerceIn(0.0, 85.0)
        prefs.edit().putFloat(KEY_PREFIX + presetId, clamped.toFloat()).apply()
    }

    fun loadRates(): Map<String, Double> =
        loadPresets().associate { it.id to it.feePercent }

    fun saveRate(presetId: String, percent: Double) = saveCustomPercent(presetId, percent)

    fun resetDefaults(): Map<String, Double> {
        val editor = prefs.edit()
        BudgetCalculator.defaultPresets.forEach { preset ->
            editor.remove(KEY_PREFIX + preset.id)
        }
        editor.apply()
        return BudgetCalculator.defaultFeeRates()
    }

    companion object {
        private const val PREFS_NAME = "tallerfix_budget_fees"
        private const val KEY_PREFIX = "fee_pct_"
    }
}
