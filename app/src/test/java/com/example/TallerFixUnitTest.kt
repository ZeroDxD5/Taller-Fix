package com.example

import com.example.data.PatternAndPhotoSerializer
import com.example.data.ReceptionCheckSerializer
import com.example.model.CheckItemKey
import com.example.model.CheckStatus
import com.example.model.OrderCodeGenerator
import com.example.model.OrderStatus
import com.example.model.RepairOrder
import com.example.model.SparePart
import com.example.model.WARRANTY_CONDITIONS_TEXT
import com.example.notifications.DeliveryAlertNotifier
import com.example.notifications.DeliveryAlertScheduler
import com.example.updater.GitHubUpdater
import com.example.updater.VersionComparator
import com.example.util.BackupManager
import com.example.util.WhatsAppHelper
import com.example.widget.TallerSummaryWidgetProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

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
    fun patternAndPhotoSerializer_roundTripsCleanly() {
        val pattern = listOf(0, 1, 4, 7, 8)
        val paths = listOf("/data/user/0/app/files/device_photos/a.jpg", "/data/user/0/app/files/device_photos/b.jpg")
        assertEquals(
            pattern,
            PatternAndPhotoSerializer.deserializePattern(PatternAndPhotoSerializer.serializePattern(pattern))
        )
        assertEquals(
            paths,
            PatternAndPhotoSerializer.deserializePaths(PatternAndPhotoSerializer.serializePaths(paths))
        )
    }

    @Test
    fun sparePart_detectsLowStockAtZeroOrOne() {
        assertTrue(SparePart(name = "A", compatibleModel = "M", stockQuantity = 0, unitCost = 10.0).isLowStock)
        assertTrue(SparePart(name = "A", compatibleModel = "M", stockQuantity = 1, unitCost = 10.0).isLowStock)
        assertFalse(SparePart(name = "A", compatibleModel = "M", stockQuantity = 2, unitCost = 10.0).isLowStock)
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
            updatedAtMillis = 1764800000000L,
            unlockPinOrPassword = "9988"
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
        assertFalse(message.contains("9988"))
    }

    @Test
    fun whatsAppStatusNotification_adaptsPerOrderStatus() {
        val order = RepairOrder(
            id = 1L,
            orderCode = "ORD-AB12",
            createdAtMillis = 1764800000000L,
            clientName = "Juan",
            clientPhone = "5491112345678",
            deviceModel = "Galaxy A54",
            reportedIssue = "No carga",
            estimatedDeliveryMillis = 1764886400000L,
            estimatedBudget = 85.0,
            internalPartCost = 20.0,
            receptionCheck = emptyMap(),
            status = OrderStatus.EN_REPARACION,
            repairNotes = "",
            updatedAtMillis = 1764800000000L
        )

        val diagMsg = WhatsAppHelper.buildStatusNotificationMessage(order, OrderStatus.EN_DIAGNOSTICO)
        assertEquals(
            "Hola Juan, te informamos que tu Galaxy A54 (Orden #ORD-AB12) ya está siendo revisado en nuestro taller.",
            diagMsg
        )

        val waitMsg = WhatsAppHelper.buildStatusNotificationMessage(order, OrderStatus.ESPERANDO_REPUESTO)
        assertEquals(
            "Hola Juan, ya gestionamos el repuesto para tu Galaxy A54 (Orden #ORD-AB12). Te avisamos apenas llegue.",
            waitMsg
        )

        val readyMsg = WhatsAppHelper.buildStatusNotificationMessage(order, OrderStatus.LISTO_PARA_ENTREGAR, 90.0)
        assertEquals(
            "Hola Juan, ¡buenas noticias! Tu Galaxy A54 (Orden #ORD-AB12) ya está reparado y probado. El total es $90.00. ¡Te esperamos para retirarlo!",
            readyMsg
        )
    }

    @Test
    fun backupManager_serializesAndRestoresOrdersAndSparePartsCleanly() {
        val originalOrders = listOf(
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
                updatedAtMillis = 1764805000000L,
                unlockPinOrPassword = "4321",
                unlockPattern = listOf(0, 3, 6, 7),
                photoPaths = listOf("/tmp/photo1.jpg"),
                usedSparePartId = 2L,
                usedSparePartName = "Placa de carga"
            )
        )
        val originalParts = listOf(
            SparePart(
                id = 2L,
                name = "Placa de carga",
                compatibleModel = "Redmi Note 13",
                stockQuantity = 3,
                unitCost = 18.0,
                updatedAtMillis = 1764805000000L
            )
        )

        val json = BackupManager.serializeOrdersToJson(
            orders = originalOrders,
            spareParts = originalParts,
            exportedAtMillis = 1764810000000L
        )
        val parsed = BackupManager.parseBackupFromJson(json).getOrThrow()

        assertEquals(1, parsed.orders.size)
        assertEquals(1, parsed.spareParts.size)
        val item = parsed.orders.first()
        assertEquals("ORD-BKP1", item.orderCode)
        assertEquals("4321", item.unlockPinOrPassword)
        assertEquals(listOf(0, 3, 6, 7), item.unlockPattern)
        assertEquals(listOf("/tmp/photo1.jpg"), item.photoPaths)
        assertEquals("Placa de carga", item.usedSparePartName)
        assertEquals(47.0, item.netProfit, 0.001)
        assertEquals("Placa de carga", parsed.spareParts.first().name)
    }

    @Test
    fun backupManager_rejectsBlankJson() {
        val result = BackupManager.parseBackupFromJson("   ")
        assertTrue(result.isFailure)
    }

    @Test
    fun deliveryAlertNotifier_evaluatesDueTodayAndStaleReadyOrders() {
        val nowCal = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 4, 9, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val nowMillis = nowCal.timeInMillis
        val twoDaysAgo = nowMillis - (48L * 60L * 60L * 1000L)
        val fiveHoursAgo = nowMillis - (5L * 60L * 60L * 1000L)
        val tomorrowMillis = nowMillis + (24L * 60L * 60L * 1000L)

        val dueTodayPending = RepairOrder(
            id = 1L,
            orderCode = "ORD-HOY1",
            createdAtMillis = twoDaysAgo,
            clientName = "Ana",
            clientPhone = "111",
            deviceModel = "Pixel 8",
            reportedIssue = "Batería",
            estimatedDeliveryMillis = nowMillis + 3_600_000L,
            estimatedBudget = 50.0,
            internalPartCost = 10.0,
            receptionCheck = emptyMap(),
            status = OrderStatus.EN_REPARACION,
            repairNotes = "",
            updatedAtMillis = fiveHoursAgo
        )
        val dueTodayAlreadyDelivered = dueTodayPending.copy(
            id = 2L,
            orderCode = "ORD-ENT1",
            status = OrderStatus.ENTREGADO
        )
        val staleReady = dueTodayPending.copy(
            id = 3L,
            orderCode = "ORD-LST1",
            estimatedDeliveryMillis = tomorrowMillis,
            status = OrderStatus.LISTO_PARA_ENTREGAR,
            updatedAtMillis = twoDaysAgo
        )
        val freshReady = dueTodayPending.copy(
            id = 4L,
            orderCode = "ORD-LST2",
            estimatedDeliveryMillis = tomorrowMillis,
            status = OrderStatus.LISTO_PARA_ENTREGAR,
            updatedAtMillis = fiveHoursAgo
        )

        val evaluation = DeliveryAlertNotifier.evaluateAlerts(
            orders = listOf(dueTodayPending, dueTodayAlreadyDelivered, staleReady, freshReady),
            nowMillis = nowMillis
        )

        assertEquals(listOf("ORD-HOY1"), evaluation.dueTodayOrders.map { it.orderCode })
        assertEquals(listOf("ORD-LST1"), evaluation.staleReadyOrders.map { it.orderCode })
        assertEquals(
            "Entregas para hoy: tienes 1 equipos programados para entregar hoy",
            DeliveryAlertNotifier.buildDueTodayMessage(evaluation.dueTodayOrders.size)
        )
    }

    @Test
    fun deliveryAlertScheduler_computesNextNineAmDelay() {
        val beforeNine = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 4, 8, 15, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val delayBeforeNine = DeliveryAlertScheduler.computeInitialDelayMillis(9, 0, beforeNine)
        assertEquals(45L * 60L * 1000L, delayBeforeNine)

        val afterNine = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 4, 10, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val delayAfterNine = DeliveryAlertScheduler.computeInitialDelayMillis(9, 0, afterNine)
        assertEquals(23L * 60L * 60L * 1000L, delayAfterNine)
    }

    @Test
    fun widgetProvider_computesPendingAndDueTodayCountsAccurately() {
        val nowMillis = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 4, 11, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val tomorrowMillis = nowMillis + (24L * 60L * 60L * 1000L)

        val base = RepairOrder(
            id = 1L,
            orderCode = "ORD-W1",
            createdAtMillis = nowMillis,
            clientName = "Carlos",
            clientPhone = "123",
            deviceModel = "Moto G84",
            reportedIssue = "Pin",
            estimatedDeliveryMillis = nowMillis,
            estimatedBudget = 40.0,
            internalPartCost = 5.0,
            receptionCheck = emptyMap(),
            status = OrderStatus.RECIBIDO,
            repairNotes = "",
            updatedAtMillis = nowMillis
        )
        val orders = listOf(
            base,
            base.copy(id = 2L, orderCode = "ORD-W2", status = OrderStatus.ESPERANDO_REPUESTO, estimatedDeliveryMillis = tomorrowMillis),
            base.copy(id = 3L, orderCode = "ORD-W3", status = OrderStatus.LISTO_PARA_ENTREGAR, estimatedDeliveryMillis = nowMillis),
            base.copy(id = 4L, orderCode = "ORD-W4", status = OrderStatus.ENTREGADO, estimatedDeliveryMillis = nowMillis)
        )

        val counts = TallerSummaryWidgetProvider.computeWidgetCounts(orders, nowMillis)
        assertEquals(2, counts.pendingCount)
        assertEquals(2, counts.dueTodayCount)
    }
}
