package com.example

import com.example.data.ReceptionCheckSerializer
import com.example.model.CheckItemKey
import com.example.model.CheckStatus
import com.example.model.OrderCodeGenerator
import com.example.model.OrderStatus
import com.example.model.RepairOrder
import com.example.model.WARRANTY_CONDITIONS_TEXT
import com.example.updater.GitHubUpdater
import com.example.updater.VersionComparator
import com.example.util.BackupManager
import com.example.util.WhatsAppHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TallerFixUnitTest {

    @Test
    fun orderCodeGenerator_producesEightCharUniqueCode() {
        val code = OrderCodeGenerator.generate(setOf("ORD-AAAA"))
        assertEquals(8, code.length)
        assertTrue(code.startsWith("ORD-"))
        assertTrue(code.drop(4).all { it in 'A'..'Z' || it in '0'..'9' })
    }

    @Test
    fun receptionCheckSerializer_roundTripsAllItems() {
        val initial = mapOf(
            CheckItemKey.ENCIENDE to CheckStatus.FUNCIONA,
            CheckItemKey.PANTALLA to CheckStatus.NO_FUNCIONA,
            CheckItemKey.TACTIL to CheckStatus.SIN_PROBAR,
            CheckItemKey.SENAL_SIM to CheckStatus.FUNCIONA,
            CheckItemKey.CARGA to CheckStatus.NO_FUNCIONA,
            CheckItemKey.ALTAVOZ to CheckStatus.FUNCIONA,
            CheckItemKey.MICROFONO to CheckStatus.SIN_PROBAR,
            CheckItemKey.CAMARAS to CheckStatus.FUNCIONA
        )
        val serialized = ReceptionCheckSerializer.serialize(initial)
        val restored = ReceptionCheckSerializer.deserialize(serialized)
        assertEquals(initial, restored)
    }

    @Test
    fun versionComparator_handlesSemanticVersions() {
        assertTrue(VersionComparator.isNewerVersion("v1.0.1", "1.0.0"))
        assertTrue(VersionComparator.isNewerVersion("1.10.0", "1.2.0"))
        assertTrue(VersionComparator.isNewerVersion("2.0.0", "1.9.9"))
        assertFalse(VersionComparator.isNewerVersion("v1.0.0", "1.0.0"))
        assertFalse(VersionComparator.isNewerVersion("0.9.9", "1.0.0"))
    }

    @Test
    fun gitHubUpdater_parsesReleaseAndApkAsset() {
        val sampleJson = """
            {
              "tag_name": "v1.2.0",
              "name": "TallerFix v1.2.0",
              "body": "Mejoras en boletas PDF",
              "assets": [
                {
                  "name": "TallerFix-1.2.0.apk",
                  "url": "https://api.github.com/repos/test/app/releases/assets/123",
                  "browser_download_url": "https://github.com/test/app/releases/download/v1.2.0/TallerFix-1.2.0.apk",
                  "size": 4520000,
                  "content_type": "application/vnd.android.package-archive"
                }
              ]
            }
        """.trimIndent()

        val release = GitHubUpdater().parseReleaseJson(sampleJson)
        assertEquals("1.2.0", release.versionName)
        assertNotNull(release.apkAsset)
        assertEquals(
            "https://api.github.com/repos/test/app/releases/assets/123",
            release.apkAsset?.url
        )
    }

    @Test
    fun whatsAppMessage_containsRequiredReceiptInfoAndExcludesInternalCostAndNetProfit() {
        val order = RepairOrder(
            id = 1L,
            orderCode = "ORD-K9P2",
            createdAtMillis = 1764800000000L,
            clientName = "María López",
            clientPhone = "+54 9 11 5555-1234",
            deviceModel = "iPhone 13",
            reportedIssue = "Pantalla rota",
            estimatedDeliveryMillis = 1764886400000L,
            estimatedBudget = 120.0,
            internalPartCost = 47.5,
            receptionCheck = mapOf(
                CheckItemKey.ENCIENDE to CheckStatus.FUNCIONA,
                CheckItemKey.PANTALLA to CheckStatus.NO_FUNCIONA
            ),
            status = OrderStatus.EN_REPARACION,
            repairNotes = "Cambio de módulo OLED",
            updatedAtMillis = 1764800000000L
        )

        assertEquals(72.5, order.netProfit, 0.001)
        val message = WhatsAppHelper.buildReceiptMessage(order)
        assertTrue(message.contains("María López"))
        assertTrue(message.contains("ORD-K9P2"))
        assertTrue(message.contains("iPhone 13"))
        assertTrue(message.contains("Pantalla rota"))
        assertTrue(message.contains("Cambio de módulo OLED"))
        assertTrue(message.contains("120.00"))
        assertTrue(message.contains(WARRANTY_CONDITIONS_TEXT))
        assertFalse(message.contains("47.5"))
        assertFalse(message.contains("72.5"))
    }

    @Test
    fun backupManager_serializesAndRestoresOrdersCleanly() {
        val original = listOf(
            RepairOrder(
                id = 10L,
                orderCode = "ORD-BKP1",
                createdAtMillis = 1764800000000L,
                clientName = "Lucía Pérez",
                clientPhone = "5491133334444",
                deviceModel = "Xiaomi Redmi Note 13",
                reportedIssue = "No carga",
                estimatedDeliveryMillis = 1764886400000L,
                estimatedBudget = 65.0,
                internalPartCost = 18.0,
                receptionCheck = mapOf(
                    CheckItemKey.ENCIENDE to CheckStatus.FUNCIONA,
                    CheckItemKey.CARGA to CheckStatus.NO_FUNCIONA
                ),
                status = OrderStatus.ESPERANDO_REPUESTO,
                repairNotes = "Se pidió placa de carga",
                updatedAtMillis = 1764805000000L
            )
        )

        val json = BackupManager.serializeOrdersToJson(original, exportedAtMillis = 1764810000000L)
        val parsed = BackupManager.parseOrdersFromJson(json).getOrThrow()

        assertEquals(1, parsed.size)
        val item = parsed.first()
        assertEquals("ORD-BKP1", item.orderCode)
        assertEquals("Lucía Pérez", item.clientName)
        assertEquals(OrderStatus.ESPERANDO_REPUESTO, item.status)
        assertEquals(65.0, item.estimatedBudget, 0.001)
        assertEquals(18.0, item.internalPartCost, 0.001)
        assertEquals(47.0, item.netProfit, 0.001)
        assertEquals(CheckStatus.NO_FUNCIONA, item.receptionCheck[CheckItemKey.CARGA])
        assertTrue(item.isPending)
    }

    @Test
    fun backupManager_rejectsBlankJson() {
        val result = BackupManager.parseOrdersFromJson("   ")
        assertTrue(result.isFailure)
    }
}
