package com.example.model

import java.util.Locale
import kotlin.math.roundToLong

data class TarifarioItem(
    val id: Long = 0L,
    val name: String,
    val category: String,
    val price: Double,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

object DefaultTarifarioItems {
    fun entries(nowMillis: Long = 1_700_000_000_000L): List<TarifarioItem> = listOf(
        TarifarioItem(
            name = "Cambio de módulo / pantalla",
            category = "Pantallas",
            price = 45000.0,
            updatedAtMillis = nowMillis
        ),
        TarifarioItem(
            name = "Cambio de pin de carga",
            category = "Energía y Carga",
            price = 18000.0,
            updatedAtMillis = nowMillis
        ),
        TarifarioItem(
            name = "Cambio de batería",
            category = "Energía y Carga",
            price = 25000.0,
            updatedAtMillis = nowMillis
        ),
        TarifarioItem(
            name = "Limpieza por humedad / ultrasonido",
            category = "Limpieza",
            price = 15000.0,
            updatedAtMillis = nowMillis
        ),
        TarifarioItem(
            name = "Flasheo / Reinstalación de software",
            category = "Software",
            price = 12000.0,
            updatedAtMillis = nowMillis
        ),
        TarifarioItem(
            name = "Diagnóstico general",
            category = "Diagnóstico",
            price = 5000.0,
            updatedAtMillis = nowMillis
        )
    )

    val suggestedCategories: List<String> = listOf(
        "Pantallas",
        "Energía y Carga",
        "Limpieza",
        "Software",
        "Diagnóstico",
        "Microsoldadura",
        "Audio y Cámaras",
        "General"
    )
}

object TarifarioCalculator {
    fun applyPercentageAdjustment(
        price: Double,
        percent: Double,
        roundToHundreds: Boolean
    ): Double {
        val safeBase = price.coerceAtLeast(0.0)
        val rawAdjusted = (safeBase * (1.0 + (percent / 100.0))).coerceAtLeast(0.0)
        return if (roundToHundreds) {
            ((rawAdjusted / 100.0).roundToLong() * 100L).toDouble()
        } else {
            ((rawAdjusted * 100.0).roundToLong()).toDouble() / 100.0
        }
    }

    fun applyBulkPercentage(
        items: List<TarifarioItem>,
        percent: Double,
        roundToHundreds: Boolean,
        nowMillis: Long = System.currentTimeMillis()
    ): List<TarifarioItem> = items.map { item ->
        item.copy(
            price = applyPercentageAdjustment(
                price = item.price,
                percent = percent,
                roundToHundreds = roundToHundreds
            ),
            updatedAtMillis = nowMillis
        )
    }

    fun formatEditablePrice(price: Double): String {
        val safe = price.coerceAtLeast(0.0)
        return if (safe % 1.0 == 0.0) {
            safe.toLong().toString()
        } else {
            String.format(Locale.US, "%.2f", safe)
        }
    }
}
