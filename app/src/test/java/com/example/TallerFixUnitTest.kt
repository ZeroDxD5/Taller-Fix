package com.example

import com.example.comparator.ComparatorFilterSorter
import com.example.comparator.TiendaNubeParser
import com.example.data.DiagnosticRepository
import com.example.data.OrderLabelsSerializer
import com.example.data.PatternAndPhotoSerializer
import com.example.data.ReceptionCheckSerializer
import com.example.data.SupplierRepository
import com.example.model.BudgetCalculator
import com.example.model.CameraBackLayout
import com.example.model.CashFilterMode
import com.example.model.CashMovement
import com.example.model.CashMovementType
import com.example.model.CheckItemKey
import com.example.model.CheckStatus
import com.example.model.ComparatorFilterOption
import com.example.model.ComparatorSortOption
import com.example.model.ComparedPartResult
import com.example.model.DefaultTarifarioItems
import com.example.model.DiagnosticCategory
import com.example.model.DiagnosticKnowledgeBase
import com.example.model.DiagnosticMatcher
import com.example.model.FeedbackCategory
import com.example.model.FingerprintLocation
import com.example.model.FrameVariantTag
import com.example.model.FrequentClientSuggester
import com.example.model.FrpRecoveryGuide
import com.example.model.GeminiModelDiscoveryHelper
import com.example.model.GeminiModelIdentifierPrompt
import com.example.model.GeminiModelPhotoParser
import com.example.model.GuidedTourCatalog
import com.example.model.ImeiValidationStatus
import com.example.model.ImeiValidator
import com.example.model.ModelTechnicalBrand
import com.example.model.ModelTechnicalCatalog
import com.example.model.ModelTechnicalSearchHelper
import com.example.model.OWNERSHIP_DECLARATION_CHECKBOX_LABEL
import com.example.model.OWNERSHIP_FRP_DISCLAIMER_TEXT
import com.example.model.OrderCodeGenerator
import com.example.model.OrderLabel
import com.example.model.OrderPublicTrackingFilter
import com.example.model.OrderStatus
import com.example.model.PartQualityTag
import com.example.model.PaymentMethodPreset
import com.example.model.PaymentStatus
import com.example.model.PublicTrackingStage
import com.example.model.RepairOrder
import com.example.model.SecretCodeBrand
import com.example.model.SecretCodeRisk
import com.example.model.SecretCodeSearchHelper
import com.example.model.SecretWorkshopCodeCatalog
import com.example.model.SparePart
import com.example.model.SpotlightTargetId
import com.example.model.SupplierProvider
import com.example.model.TagColorOption
import com.example.model.TarifarioCalculator
import com.example.model.TarifarioItem
import com.example.model.TrackingLinkHelper
import com.example.model.UrgentReportWhatsAppHelper
import com.example.model.UsbConnectorType
import com.example.model.WARRANTY_CONDITIONS_TEXT
import com.example.model.WarrantyCalculator
import com.example.model.WarrantyStatus
import com.example.model.WhatsNewNavigationTarget
import com.example.ai.LocalOfflineLlmEngine
import com.example.ai.MultiEngineAiResult
import com.example.ai.MultiEngineAiService
import com.example.model.AiChatMessage
import com.example.model.AiChatRole
import com.example.model.AiEngineMode
import com.example.model.AiEngineSettings
import com.example.model.OfflineModelCatalog
import com.example.model.WhatsAppQuoteDraftInput
import com.example.model.WorkshopAiPromptBuilder
import com.example.model.WorkshopChangelog
import com.example.model.WorkshopStatsCalculator
import com.example.model.WorkshopTag
import com.example.model.WorkshopTips
import com.example.notifications.DeliveryAlertNotifier
import com.example.notifications.DeliveryAlertScheduler
import com.example.sync.AdminAccessGate
import com.example.sync.AuthUiState
import com.example.sync.CloudSyncConfig
import com.example.sync.CloudSyncDefaults
import com.example.sync.CloudSyncStore
import com.example.sync.CloudSyncUiState
import com.example.sync.GeminiPhotoIdentifierClient
import com.example.sync.GeminiPhotoIdentifyResult
import com.example.sync.LicenseValidationResult
import com.example.sync.LicenseValidator
import com.example.sync.LocalSyncDataSource
import com.example.sync.OllamaChatMessageDto
import com.example.sync.OllamaChatResult
import com.example.sync.OllamaClient
import com.example.sync.OllamaTagsResult
import com.example.sync.PendingSyncQueue
import com.example.sync.PlanLimits
import com.example.sync.RemoteCashMovementDto
import com.example.sync.RemoteLicenseDto
import com.example.sync.RemoteOrderDto
import com.example.sync.RemoteProblemReportInsertDto
import com.example.sync.RemoteSparePartDto
import com.example.sync.RemoteTarifarioDto
import com.example.sync.SupabaseAuthSession
import com.example.sync.SupabaseResult
import com.example.sync.SupabaseSyncClient
import com.example.sync.SupabaseSyncManager
import com.example.sync.VipLicenseState
import com.example.sync.VipPurchaseLinkHelper
import com.example.sync.VipTrialEvaluator
import com.example.sync.VipTrialState
import com.example.sync.toDomain
import com.example.sync.toRemoteDto
import com.example.ui.OnboardingContent
import com.example.updater.GitHubUpdater
import com.example.updater.UpdateState
import com.example.updater.VersionComparator
import com.example.util.BackupManager
import com.example.util.WhatsAppHelper
import com.example.util.formatearTelefonoWhatsApp
import com.example.widget.TallerSummaryWidgetProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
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
    fun buildConfig_exposesDefaultReleaseUrlAndUpdateToken() {
        assertTrue(BuildConfig.APP_RELEASE_URL.isNotBlank())
        assertTrue(BuildConfig.APP_UPDATE_TOKEN.isNotBlank())
    }

    @Test
    fun gitHubUpdater_separatesHeadersBetweenMetadataAndAssetDownload() {
        val updater = GitHubUpdater()
        val metadataReq = updater.buildMetadataRequest(
            releaseUrl = GitHubUpdater.OFFICIAL_RELEASE_URL,
            token = "ghp_test123"
        )
        assertEquals(
            setOf("Accept", "X-GitHub-Api-Version", "User-Agent", "Authorization"),
            metadataReq.headers.names()
        )
        assertEquals("application/vnd.github+json", metadataReq.header("Accept"))
        assertEquals("2022-11-28", metadataReq.header("X-GitHub-Api-Version"))
        assertEquals("TallerFix-Android", metadataReq.header("User-Agent"))
        assertEquals("Bearer ghp_test123", metadataReq.header("Authorization"))

        val downloadReq = updater.buildAssetDownloadRequest(
            assetUrl = "https://api.github.com/repos/ZeroDxD5/Taller-Fix/releases/assets/999",
            token = "ghp_test123"
        )
        assertEquals(
            setOf("Accept", "X-GitHub-Api-Version", "User-Agent", "Authorization"),
            downloadReq.headers.names()
        )
        assertEquals("application/octet-stream", downloadReq.header("Accept"))
        assertEquals("2022-11-28", downloadReq.header("X-GitHub-Api-Version"))
        assertEquals("TallerFix-Android", downloadReq.header("User-Agent"))
        assertEquals("Bearer ghp_test123", downloadReq.header("Authorization"))
    }

    @Test
    fun gitHubUpdater_non200ResponseIncludesExactUrlAndHttpCode() = runBlocking {
        var capturedUrl = ""
        val mockClient = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val req = chain.request()
                capturedUrl = req.url.toString()
                Response.Builder()
                    .request(req)
                    .protocol(Protocol.HTTP_1_1)
                    .code(404)
                    .message("Not Found")
                    .body("{}".toResponseBody("application/json".toMediaType()))
                    .build()
            }
            .build()

        val targetUrl = GitHubUpdater.OFFICIAL_RELEASE_URL
        val state = GitHubUpdater(mockClient).checkForUpdate(
            token = "",
            installedVersion = "1.0.0",
            releaseUrl = targetUrl
        )
        assertEquals(targetUrl, capturedUrl)
        assertTrue(state is UpdateState.Error)
        val msg = (state as UpdateState.Error).message
        assertEquals(
            "HTTP 404 al consultar $targetUrl. No se encontró un release publicado.",
            msg
        )
        assertTrue(msg.contains("404"))
        assertTrue(msg.contains(targetUrl))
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

    @Test
    fun tiendaNubeParser_parsesArgentinePriceFormatsAccurately() {
        assertEquals(32500.0, TiendaNubeParser.parseArgentinePrice("$32.500")!!, 0.001)
        assertEquals(130254.0, TiendaNubeParser.parseArgentinePrice("$130.254,00")!!, 0.001)
        assertEquals(4590.5, TiendaNubeParser.parseArgentinePrice("$4.590,50")!!, 0.001)
        assertEquals(0.0, TiendaNubeParser.parseArgentinePrice("$0,00")!!, 0.001)
        assertEquals(1250000.0, TiendaNubeParser.parseArgentinePrice("$1.250.000")!!, 0.001)
    }

    @Test
    fun tiendaNubeParser_extractsCardsIgnoresCrossedAndZeroPricesDetectsTagsAndStock() {
        val sampleHtml = """
            <html>
              <body>
                <div class="js-item-product">
                  <a class="item-link" href="/productos/modulo-samsung-a20s-original-con-marco/">
                    <img data-src="//cdn.mitiendanube.com/img1.jpg" />
                  </a>
                  <div class="js-item-name">Modulo Samsung A20s Original SVC Con Marco</div>
                  <div class="item-price-container">
                    <span class="js-compare-price-display">$45.000,00</span>
                    <span class="js-price-display">$32.500,00</span>
                    <div class="js-max-installments-container">6 cuotas de $5.416</div>
                  </div>
                </div>
                <div class="js-item-product">
                  <a class="item-link" href="/productos/modulo-samsung-a20s-incell-sin-marco/"></a>
                  <div class="js-item-name">Pantalla Samsung A20s Incell Sin Marco</div>
                  <div class="item-price">
                    <span>$0,00</span>
                    <span>$18.900</span>
                  </div>
                  <span class="label-out-of-stock">Sin stock</span>
                </div>
                <div class="js-item-product">
                  <a class="item-link" href="/productos/modulo-a54-soft-oled/"></a>
                  <div class="js-item-name">Modulo A54 Soft OLED c/ marco</div>
                  <div class="item-price">
                    <span>$145.000</span>
                    <span>$130.254,00</span>
                  </div>
                </div>
              </body>
            </html>
        """.trimIndent()

        val supplier = SupplierProvider(
            id = 1L,
            name = "World Cell",
            searchUrlTemplate = "https://www.worldcell.com.ar/search/?q={QUERY}"
        )

        val results = TiendaNubeParser.parseSearchHtml(
            html = sampleHtml,
            searchUrl = "https://www.worldcell.com.ar/search/?q=Samsung+A20s",
            supplier = supplier
        )

        assertEquals(3, results.size)

        val first = results[0]
        assertEquals(32500.0, first.price!!, 0.001)
        assertTrue(first.inStock)
        assertTrue(PartQualityTag.ORIGINAL_SVC in first.qualityTags)
        assertEquals(FrameVariantTag.CON_MARCO, first.frameTag)
        assertEquals(
            "https://www.worldcell.com.ar/productos/modulo-samsung-a20s-original-con-marco/",
            first.productUrl
        )

        val second = results[1]
        assertEquals(18900.0, second.price!!, 0.001)
        assertFalse(second.inStock)
        assertTrue(PartQualityTag.INCELL in second.qualityTags)
        assertEquals(FrameVariantTag.SIN_MARCO, second.frameTag)

        val third = results[2]
        assertEquals(130254.0, third.price!!, 0.001)
        assertTrue(PartQualityTag.SOFT_OLED in third.qualityTags)
        assertEquals(FrameVariantTag.CON_MARCO, third.frameTag)
    }

    @Test
    fun comparatorFilterSorter_filtersAndSortsCorrectly() {
        val items = listOf(
            ComparedPartResult(
                id = "1",
                supplierId = 1L,
                supplierName = "World Cell",
                title = "Modulo A20s Incell Sin Marco",
                price = 18900.0,
                inStock = false,
                productUrl = "https://a.com/1",
                qualityTags = listOf(PartQualityTag.INCELL),
                frameTag = FrameVariantTag.SIN_MARCO
            ),
            ComparedPartResult(
                id = "2",
                supplierId = 2L,
                supplierName = "Sara Cell",
                title = "Modulo A20s Original Con Marco",
                price = 32500.0,
                inStock = true,
                productUrl = "https://b.com/2",
                qualityTags = listOf(PartQualityTag.ORIGINAL_SVC),
                frameTag = FrameVariantTag.CON_MARCO
            ),
            ComparedPartResult(
                id = "3",
                supplierId = 3L,
                supplierName = "Premium Cell",
                title = "Modulo A20s OLED Con Marco",
                price = 28000.0,
                inStock = true,
                productUrl = "https://c.com/3",
                qualityTags = listOf(PartQualityTag.OLED),
                frameTag = FrameVariantTag.CON_MARCO
            )
        )

        val sortedLowestInStockOled = ComparatorFilterSorter.apply(
            results = items,
            sortOption = ComparatorSortOption.LOWEST_PRICE,
            activeFilters = setOf(
                ComparatorFilterOption.IN_STOCK_ONLY,
                ComparatorFilterOption.CON_MARCO,
                ComparatorFilterOption.OLED_OR_ORIGINAL
            )
        )
        assertEquals(listOf("3", "2"), sortedLowestInStockOled.map { it.id })

        val sortedBySupplier = ComparatorFilterSorter.apply(
            results = items,
            sortOption = ComparatorSortOption.BY_SUPPLIER,
            activeFilters = emptySet()
        )
        assertEquals(listOf("3", "2", "1"), sortedBySupplier.map { it.id })
    }

    @Test
    fun supplierRepository_normalizesUrlsAndBuildsEncodedSearchUrl() {
        assertEquals(
            "https://tienda.com.ar/search/?q={QUERY}",
            SupplierRepository.normalizeSearchTemplate("tienda.com.ar")
        )
        assertEquals(
            "https://www.worldcell.com.ar/search/?q=Modulo+Samsung+A20s",
            TiendaNubeParser.buildSearchUrl(
                "https://www.worldcell.com.ar/search/?q={QUERY}",
                "Modulo Samsung A20s"
            )
        )
    }

    @Test
    fun diagnosticMatcher_detectsAllCategoriesWithWaterPriority() {
        assertEquals(
            DiagnosticCategory.WATER_DAMAGE,
            DiagnosticMatcher.detectCategory("Se cayó al agua y ahora no enciende")
        )
        assertEquals(
            DiagnosticCategory.BATTERY,
            DiagnosticMatcher.detectCategory("Batería hinchada y se descarga rápido")
        )
        assertEquals(
            DiagnosticCategory.CHARGING_PORT,
            DiagnosticMatcher.detectCategory("Falla pin de carga tipo C, no carga")
        )
        assertEquals(
            DiagnosticCategory.SCREEN_MODULE,
            DiagnosticMatcher.detectCategory("Módulo roto sin imagen ni táctil")
        )
        assertEquals(
            DiagnosticCategory.GLASS_OCA,
            DiagnosticMatcher.detectCategory("Cambio de glass, solo vidrio roto y táctil perfecto")
        )
        assertEquals(
            DiagnosticCategory.SOFTWARE_FLASH,
            DiagnosticMatcher.detectCategory("Logo pegado en bootloop, requiere flasheo")
        )
        assertEquals(
            DiagnosticCategory.AUDIO,
            DiagnosticMatcher.detectCategory("No funciona el micrófono ni el parlante")
        )
        assertEquals(
            DiagnosticCategory.SIGNAL_WIFI,
            DiagnosticMatcher.detectCategory("Sin señal de red, solo llamadas de emergencia y WiFi débil")
        )
        assertEquals(
            DiagnosticCategory.CAMERAS_SENSORS,
            DiagnosticMatcher.detectCategory("Cámara trasera borrosa, no enfoca y falla sensor de proximidad")
        )
        assertEquals(
            DiagnosticCategory.BUTTONS_FINGERPRINT,
            DiagnosticMatcher.detectCategory("Flex de huella lateral cortado y botón de volumen hundido")
        )
        assertEquals(
            DiagnosticCategory.MICROSOLDERING,
            DiagnosticMatcher.detectCategory("Conector FPC de pantalla dañado, requiere microsoldadura en placa madre")
        )
        assertEquals(
            DiagnosticCategory.DATA_RECOVERY,
            DiagnosticMatcher.detectCategory("Equipo destruido, solo quiere recuperar fotos y contactos con OTG")
        )
        assertEquals(
            DiagnosticCategory.IDLE_DRAIN_HEAT,
            DiagnosticMatcher.detectCategory("Consumo excesivo en reposo, se descarga apagado y calienta mucho")
        )
        assertEquals(
            DiagnosticCategory.WIRELESS_NFC_SENSORS,
            DiagnosticMatcher.detectCategory("Falla carga inalámbrica y NFC, marca temperatura baja en termistor")
        )
        assertEquals(
            DiagnosticCategory.PREVENTIVE_MAINTENANCE,
            DiagnosticMatcher.detectCategory("Mantenimiento preventivo: pelusa en puerto y cambio de pasta térmica")
        )
        assertEquals(
            DiagnosticCategory.NO_POWER,
            DiagnosticMatcher.detectCategory("No enciende ni responde al botón power")
        )
    }

    @Test
    fun diagnosticKnowledgeBase_hasAllSixteenCategoriesWithFourBlocks() {
        val guides = DiagnosticKnowledgeBase.allGuides()
        assertEquals(16, guides.size)
        guides.forEach { guide ->
            assertTrue("Causes empty for ${guide.category}", guide.possibleCauses.isNotEmpty())
            assertTrue("Measurements empty for ${guide.category}", guide.measurementAndDiagnosis.isNotEmpty())
            assertTrue("Tools empty for ${guide.category}", guide.requiredTools.isNotEmpty())
            assertTrue("Steps empty for ${guide.category}", guide.safeStepByStep.size >= 5)
        }
    }

    @Test
    fun workshopTips_hasSevenRotatingTips() {
        val tips = WorkshopTips.tips
        assertEquals(7, tips.size)
        assertEquals(listOf(1, 2, 3, 4, 5, 6, 7), tips.map { it.number })
        assertTrue(tips.all { it.title.isNotBlank() && it.message.isNotBlank() })
        assertEquals(1, WorkshopTips.nextIndex(0))
        assertEquals(0, WorkshopTips.nextIndex(6))
    }

    @Test
    fun diagnosticRepository_buildsConsistentScopeAndChecklistIds() {
        assertEquals("quick_ref", DiagnosticRepository.scopeForOrder(null))
        assertEquals("order_42", DiagnosticRepository.scopeForOrder(42L))
        assertEquals(
            "order_42|WATER_DAMAGE|2",
            DiagnosticRepository.buildStepProgressId("order_42", DiagnosticCategory.WATER_DAMAGE, 2)
        )
    }

    @Test
    fun frequentClientSuggester_extractsDeduplicatesAndSuggestsByNameOrPhone() {
        val base = RepairOrder(
            id = 1L,
            orderCode = "ORD-C1",
            createdAtMillis = 1764800000000L,
            clientName = "María López",
            clientPhone = "+54 9 11 5555-1234",
            deviceModel = "iPhone 13",
            reportedIssue = "Pantalla",
            estimatedDeliveryMillis = 1764886400000L,
            estimatedBudget = 100.0,
            internalPartCost = 40.0,
            receptionCheck = emptyMap(),
            status = OrderStatus.ENTREGADO,
            repairNotes = "",
            updatedAtMillis = 1764800000000L
        )
        val orders = listOf(
            base,
            base.copy(
                id = 2L,
                orderCode = "ORD-C2",
                createdAtMillis = 1764890000000L,
                clientName = "Maria Lopez",
                clientPhone = "5491155551234"
            ),
            base.copy(
                id = 3L,
                orderCode = "ORD-C3",
                createdAtMillis = 1764850000000L,
                clientName = "Carlos Gómez",
                clientPhone = "+54 9 11 7777-8888"
            )
        )

        val frequent = FrequentClientSuggester.extractFrequentClients(orders)
        assertEquals(2, frequent.size)
        assertEquals("Maria Lopez", frequent.first().clientName)
        assertEquals(2, frequent.first().orderCount)

        val byName = FrequentClientSuggester.findSuggestions(frequent, nameQuery = "mar", phoneQuery = "")
        assertEquals(1, byName.size)
        assertEquals("Maria Lopez", byName.first().clientName)

        val byPhone = FrequentClientSuggester.findSuggestions(frequent, nameQuery = "", phoneQuery = "7777")
        assertEquals(1, byPhone.size)
        assertEquals("Carlos Gómez", byPhone.first().clientName)

        val exactMatch = FrequentClientSuggester.findSuggestions(
            frequent,
            nameQuery = "Carlos Gómez",
            phoneQuery = "+54 9 11 7777-8888"
        )
        assertTrue(exactMatch.isEmpty())
    }

    @Test
    fun warrantyCalculator_computesActiveAndExpiredDaysAccurately() {
        val delivered = Calendar.getInstance().apply {
            set(2026, Calendar.NOVEMBER, 1, 14, 30, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val sameDay = WarrantyCalculator.evaluate(delivered, delivered)
        assertTrue(sameDay is WarrantyStatus.Active)
        assertEquals(30, (sameDay as WarrantyStatus.Active).remainingDays)

        val day15 = Calendar.getInstance().apply {
            set(2026, Calendar.NOVEMBER, 16, 10, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val midWarranty = WarrantyCalculator.evaluate(delivered, day15)
        assertTrue(midWarranty is WarrantyStatus.Active)
        assertEquals(15, (midWarranty as WarrantyStatus.Active).remainingDays)

        val day30 = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 1, 9, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val expiredToday = WarrantyCalculator.evaluate(delivered, day30)
        assertTrue(expiredToday is WarrantyStatus.Expired)
        assertEquals(0, (expiredToday as WarrantyStatus.Expired).daysExpired)

        val day35 = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 6, 18, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val expiredFiveDays = WarrantyCalculator.evaluate(delivered, day35)
        assertTrue(expiredFiveDays is WarrantyStatus.Expired)
        assertEquals(5, (expiredFiveDays as WarrantyStatus.Expired).daysExpired)
    }

    @Test
    fun backupManager_preservesDeliveredAtMillisForDeliveredOrders() {
        val deliveredAt = 1764822222000L
        val deliveredOrder = RepairOrder(
            id = 5L,
            orderCode = "ORD-GAR1",
            createdAtMillis = 1764800000000L,
            clientName = "Pedro Ruiz",
            clientPhone = "5491144445555",
            deviceModel = "Motorola Edge 40",
            reportedIssue = "Cambio de módulo",
            estimatedDeliveryMillis = 1764886400000L,
            estimatedBudget = 110.0,
            internalPartCost = 45.0,
            receptionCheck = emptyMap(),
            status = OrderStatus.ENTREGADO,
            repairNotes = "Módulo cambiado y probado",
            updatedAtMillis = deliveredAt,
            deliveredAtMillis = deliveredAt
        )

        val json = BackupManager.serializeOrdersToJson(listOf(deliveredOrder), emptyList())
        val parsed = BackupManager.parseBackupFromJson(json).getOrThrow()
        assertEquals(deliveredAt, parsed.orders.first().deliveredAtMillis)
    }

    @Test
    fun repairOrder_calculatesRemainingBalanceAcrossPaymentStatuses() {
        val base = RepairOrder(
            id = 1L,
            orderCode = "ORD-PAY1",
            createdAtMillis = 1764800000000L,
            clientName = "Sofía",
            clientPhone = "5491112345678",
            deviceModel = "Samsung A54",
            reportedIssue = "Módulo roto",
            estimatedDeliveryMillis = 1764886400000L,
            estimatedBudget = 50000.0,
            internalPartCost = 20000.0,
            receptionCheck = emptyMap(),
            status = OrderStatus.LISTO_PARA_ENTREGAR,
            repairNotes = "",
            updatedAtMillis = 1764800000000L
        )

        val pending = base.copy(paymentStatus = PaymentStatus.PENDIENTE, advancePaymentAmount = 0.0)
        assertEquals(50000.0, pending.remainingBalance, 0.001)
        assertEquals(0.0, pending.normalizedAdvancePayment, 0.001)

        val deposit = base.copy(paymentStatus = PaymentStatus.SENADO, advancePaymentAmount = 15000.0)
        assertEquals(35000.0, deposit.remainingBalance, 0.001)
        assertEquals(15000.0, deposit.normalizedAdvancePayment, 0.001)

        val paid = base.copy(paymentStatus = PaymentStatus.PAGADO_TOTAL, advancePaymentAmount = 0.0)
        assertEquals(0.0, paid.remainingBalance, 0.001)
        assertEquals(50000.0, paid.normalizedAdvancePayment, 0.001)

        val whatsAppMsg = WhatsAppHelper.buildReceiptMessage(deposit)
        assertTrue(whatsAppMsg.contains("Señado"))
        assertTrue(whatsAppMsg.contains("15,000.00"))
        assertTrue(whatsAppMsg.contains("35,000.00"))
    }

    @Test
    fun orderLabelsSerializer_roundTripsWithEscapedSpecialCharacters() {
        val labels = listOf(
            OrderLabel("Urgente: Hoy|YA%", TagColorOption.RED),
            OrderLabel("Garantía", TagColorOption.BLUE),
            OrderLabel("Cliente VIP", TagColorOption.AMBER)
        )
        val raw = OrderLabelsSerializer.serialize(labels)
        val restored = OrderLabelsSerializer.deserialize(raw)
        assertEquals(labels, restored)
    }

    @Test
    fun workshopStatsCalculator_computesMonthlyMetricsTopFiveAndCashBalance() {
        val dec10 = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 10, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val dec12 = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 12, 15, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val nov20 = Calendar.getInstance().apply {
            set(2026, Calendar.NOVEMBER, 20, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        fun order(
            code: String,
            model: String,
            issue: String,
            budget: Double,
            partCost: Double,
            status: OrderStatus,
            whenMillis: Long
        ) = RepairOrder(
            id = code.hashCode().toLong(),
            orderCode = code,
            createdAtMillis = whenMillis,
            clientName = "Cliente",
            clientPhone = "123",
            deviceModel = model,
            reportedIssue = issue,
            estimatedDeliveryMillis = whenMillis,
            estimatedBudget = budget,
            internalPartCost = partCost,
            receptionCheck = emptyMap(),
            status = status,
            repairNotes = "",
            updatedAtMillis = whenMillis,
            deliveredAtMillis = if (status == OrderStatus.ENTREGADO) whenMillis else null
        )

        val orders = listOf(
            order("ORD-1", "Samsung A20s", "Modulo roto", 40000.0, 15000.0, OrderStatus.ENTREGADO, dec10),
            order("ORD-2", "samsung a20s", "modulo roto", 42000.0, 16000.0, OrderStatus.LISTO_PARA_ENTREGAR, dec12),
            order("ORD-3", "Moto G52", "Pin de carga", 20000.0, 4000.0, OrderStatus.ENTREGADO, dec12),
            // Pending order shouldn't count toward billed/delivered revenue
            order("ORD-4", "iPhone 13", "Batería", 50000.0, 20000.0, OrderStatus.EN_REPARACION, dec12),
            // Previous month shouldn't count in December KPIs
            order("ORD-5", "Moto G52", "Pin de carga", 18000.0, 3000.0, OrderStatus.ENTREGADO, nov20)
        )

        val movements = listOf(
            CashMovement(1L, CashMovementType.INGRESO_EXTRA, "Accesorios", "Vidrio templado", 5000.0, dec10),
            CashMovement(2L, CashMovementType.EGRESO_GASTO, "Insumos", "Estaño y flux", 7000.0, dec12),
            CashMovement(3L, CashMovementType.INGRESO_EXTRA, "Accesorios", "Cable USB-C", 3000.0, nov20)
        )

        val monthly = WorkshopStatsCalculator.computeMonthlyReport(
            orders = orders,
            cashMovements = movements,
            year = 2026,
            monthZeroBased = Calendar.DECEMBER
        )

        assertEquals(3, monthly.repairedAndDeliveredCount)
        assertEquals(2, monthly.deliveredCount)
        assertEquals(1, monthly.readyForPickupCount)
        assertEquals(102000.0, monthly.totalBilled, 0.001)
        assertEquals(35000.0, monthly.totalPartCost, 0.001)
        assertEquals(67000.0, monthly.netRepairProfit, 0.001)
        assertEquals(5000.0, monthly.extraIncome, 0.001)
        assertEquals(7000.0, monthly.workshopExpenses, 0.001)
        assertEquals(65000.0, monthly.realCashBalance, 0.001)

        // All-time Top 5 rankings group case-insensitively
        assertEquals("Modulo roto", monthly.allTimeTopIssues.first().name.replaceFirstChar { it.uppercase() })
        assertEquals(2, monthly.allTimeTopIssues.first().count)
        assertEquals(2, monthly.allTimeTopModels.first().count)

        val dayCash = WorkshopStatsCalculator.computeCashBalance(
            orders = orders,
            cashMovements = movements,
            filterMode = CashFilterMode.DIA,
            year = 2026,
            monthZeroBased = Calendar.DECEMBER,
            dayMillis = dec10
        )
        // On Dec 10: ORD-1 net (25,000) + extra (5,000) - expense (0) = 30,000
        assertEquals(25000.0, dayCash.repairNetProfit, 0.001)
        assertEquals(5000.0, dayCash.extraIncome, 0.001)
        assertEquals(0.0, dayCash.workshopExpenses, 0.001)
        assertEquals(30000.0, dayCash.realCashBalance, 0.001)
    }

    @Test
    fun backupManager_v3PreservesLabelsPaymentStatusTagsAndCashMovements() {
        val orders = listOf(
            RepairOrder(
                id = 1L,
                orderCode = "ORD-V3",
                createdAtMillis = 1764800000000L,
                clientName = "Diego",
                clientPhone = "5491199990000",
                deviceModel = "iPhone 14",
                reportedIssue = "Módulo",
                estimatedDeliveryMillis = 1764886400000L,
                estimatedBudget = 120000.0,
                internalPartCost = 50000.0,
                receptionCheck = emptyMap(),
                status = OrderStatus.LISTO_PARA_ENTREGAR,
                repairNotes = "OK",
                updatedAtMillis = 1764800000000L,
                labels = listOf(OrderLabel("Urgente", TagColorOption.RED)),
                paymentStatus = PaymentStatus.SENADO,
                advancePaymentAmount = 40000.0
            )
        )
        val tags = listOf(WorkshopTag(1L, "Express", TagColorOption.PURPLE, 1764800000000L))
        val cash = listOf(CashMovement(1L, CashMovementType.INGRESO_EXTRA, "Accesorios", "Funda", 6000.0, 1764800000000L))

        val json = BackupManager.serializeOrdersToJson(
            orders = orders,
            spareParts = emptyList(),
            workshopTags = tags,
            cashMovements = cash
        )
        val parsed = BackupManager.parseBackupFromJson(json).getOrThrow()

        assertEquals(PaymentStatus.SENADO, parsed.orders.first().paymentStatus)
        assertEquals(40000.0, parsed.orders.first().advancePaymentAmount, 0.001)
        assertEquals(80000.0, parsed.orders.first().remainingBalance, 0.001)
        assertEquals("Urgente", parsed.orders.first().labels.first().name)
        assertEquals("Express", parsed.workshopTags.first().name)
        assertEquals(6000.0, parsed.cashMovements.first().amount, 0.001)
    }

    @Test
    fun formatearTelefonoWhatsApp_normalizesArgentinaAndPreservesForeignNumbers() {
        // Argentina local 10 digits, spaces, hyphens, parentheses, leading 0 and 15
        assertEquals("5491127537869", formatearTelefonoWhatsApp("1127537869"))
        assertEquals("5491127537869", formatearTelefonoWhatsApp("11 2753-7869"))
        assertEquals("5491127537869", formatearTelefonoWhatsApp("(011) 2753-7869"))
        assertEquals("5491127537869", formatearTelefonoWhatsApp("011 15 2753-7869"))
        assertEquals("5491127537869", formatearTelefonoWhatsApp("111527537869"))
        assertEquals("5493515123456", formatearTelefonoWhatsApp("0351 15 512-3456"))
        assertEquals("5492323123456", formatearTelefonoWhatsApp("02323 15 12-3456"))

        // Already has 54 without 9, or already has 549
        assertEquals("5491127537869", formatearTelefonoWhatsApp("541127537869"))
        assertEquals("5491127537869", formatearTelefonoWhatsApp("+54 11 2753-7869"))
        assertEquals("5491127537869", formatearTelefonoWhatsApp("+54 9 11 2753-7869"))
        assertEquals("5491127537869", formatearTelefonoWhatsApp("54111527537869"))
        assertEquals("5491127537869", WhatsAppHelper.formatearTelefonoWhatsApp("011-2753-7869"))

        // Foreign country numbers with country code must be preserved without adding 549
        assertEquals("5511999998888", formatearTelefonoWhatsApp("+55 11 99999-8888"))
        assertEquals("5511999998888", formatearTelefonoWhatsApp("5511999998888"))
        assertEquals("56912345678", formatearTelefonoWhatsApp("56912345678"))
        assertEquals("59171234567", formatearTelefonoWhatsApp("59171234567"))
        assertEquals("591712345678", formatearTelefonoWhatsApp("591712345678"))
        assertEquals("13055551234", formatearTelefonoWhatsApp("+1 (305) 555-1234"))
        assertEquals("130555512345", formatearTelefonoWhatsApp("130555512345"))
    }

    @Test
    fun onboardingContent_hasSixStructuredTutorialSteps() {
        val steps = OnboardingContent.steps
        assertEquals(6, steps.size)
        assertEquals(listOf(1, 2, 3, 4, 5, 6), steps.map { it.stepNumber })
        assertTrue(steps.all { it.title.isNotBlank() && it.description.isNotBlank() && it.highlights.isNotEmpty() })
        assertTrue(steps[0].description.contains("código único"))
        assertTrue(steps[1].description.contains("patrón de desbloqueo"))
        assertTrue(steps[2].description.contains("WhatsApp"))
        assertTrue(steps[3].description.contains("stock de repuestos"))
        assertTrue(steps[3].highlights.any { it.contains("16 guías") })
        assertTrue(steps[4].description.contains(".json"))
        assertTrue(steps[5].description.contains("Safari"))
        assertTrue(steps[5].description.contains("Agregar a inicio"))
        assertTrue(steps[5].description.contains("Android"))
    }

    private class InMemoryCloudSyncStore(
        initialConfig: CloudSyncConfig = CloudSyncConfig(),
        initialAuthSession: SupabaseAuthSession = SupabaseAuthSession(),
        initialVipLicense: VipLicenseState = VipLicenseState(),
        initialTrialState: VipTrialState = VipTrialState(),
        initialDeviceId: String = "device-uuid-test-001",
        initialTesterBeta: Boolean = false,
        initialLastSeenVersion: String = ""
    ) : CloudSyncStore {
        private val configState = MutableStateFlow(initialConfig)
        private val authSessionState = MutableStateFlow(initialAuthSession)
        private val vipLicenseState = MutableStateFlow(initialVipLicense)
        private val trialState = MutableStateFlow(initialTrialState)
        private val deviceIdState = MutableStateFlow(initialDeviceId)
        private val testerBetaState = MutableStateFlow(initialTesterBeta)
        private val lastSeenVersionState = MutableStateFlow(initialLastSeenVersion)
        private val geminiPhotoApiKeyState = MutableStateFlow("")
        private val aiEngineSettingsState = MutableStateFlow(AiEngineSettings())
        private var queue = PendingSyncQueue()

        override val configFlow: Flow<CloudSyncConfig> = configState
        override val authSessionFlow: Flow<SupabaseAuthSession> = authSessionState
        override val vipLicenseFlow: Flow<VipLicenseState> = vipLicenseState
        override val trialStateFlow: Flow<VipTrialState> = trialState
        override val deviceIdFlow: Flow<String> = deviceIdState
        override val testerBetaModeFlow: Flow<Boolean> = testerBetaState
        override val lastSeenVersionFlow: Flow<String> = lastSeenVersionState
        override val geminiPhotoApiKeyFlow: Flow<String> = geminiPhotoApiKeyState
        override val aiEngineSettingsFlow: Flow<AiEngineSettings> = aiEngineSettingsState

        override suspend fun getConfig(): CloudSyncConfig = configState.value

        override suspend fun saveConfig(supabaseUrl: String, supabaseAnonKey: String, tallerId: String) {
            configState.value = configState.value.copy(
                supabaseUrl = supabaseUrl.trim().ifBlank { CloudSyncDefaults.DEFAULT_SUPABASE_URL },
                supabaseAnonKey = supabaseAnonKey.trim(),
                tallerId = tallerId.trim().ifBlank { CloudSyncDefaults.DEFAULT_TALLER_ID }
            )
        }

        override suspend fun saveVipPurchaseUrl(vipPurchaseUrl: String) {
            configState.value = configState.value.copy(vipPurchaseUrl = vipPurchaseUrl.trim())
        }

        override suspend fun updateLastSyncStatus(syncedAtMillis: Long, message: String) {
            configState.value = configState.value.copy(
                lastSyncMillis = if (syncedAtMillis > 0L) syncedAtMillis else configState.value.lastSyncMillis,
                lastSyncMessage = message
            )
        }

        override suspend fun getAuthSession(): SupabaseAuthSession = authSessionState.value

        override suspend fun saveAuthSession(session: SupabaseAuthSession) {
            authSessionState.value = session
        }

        override suspend fun clearAuthSession() {
            authSessionState.value = SupabaseAuthSession()
        }

        override suspend fun getVipLicense(): VipLicenseState = vipLicenseState.value

        override suspend fun saveVipLicense(license: VipLicenseState) {
            vipLicenseState.value = license
        }

        override suspend fun clearVipLicense() {
            vipLicenseState.value = VipLicenseState()
        }

        override suspend fun getTrialState(): VipTrialState = trialState.value

        override suspend fun saveTrialState(trial: VipTrialState) {
            trialState.value = trial
        }

        override suspend fun getOrCreateDeviceId(): String {
            val cur = deviceIdState.value.trim()
            if (cur.isNotBlank()) return cur
            val generated = "device-uuid-generated-1"
            deviceIdState.value = generated
            return generated
        }

        override suspend fun isTesterBetaMode(): Boolean = testerBetaState.value

        override suspend fun setTesterBetaMode(enabled: Boolean) {
            testerBetaState.value = enabled
        }

        override suspend fun getLastSeenVersion(): String = lastSeenVersionState.value

        override suspend fun saveLastSeenVersion(version: String) {
            lastSeenVersionState.value = version.trim()
        }

        override suspend fun getGeminiPhotoApiKey(): String = geminiPhotoApiKeyState.value

        override suspend fun saveGeminiPhotoApiKey(apiKey: String) {
            geminiPhotoApiKeyState.value = apiKey.trim()
            aiEngineSettingsState.value = aiEngineSettingsState.value.copy(geminiApiKey = apiKey.trim())
        }

        override suspend fun getAiEngineSettings(): AiEngineSettings = aiEngineSettingsState.value

        override suspend fun saveAiEngineSettings(settings: AiEngineSettings) {
            aiEngineSettingsState.value = settings
            geminiPhotoApiKeyState.value = settings.geminiApiKey.trim()
        }

        override suspend fun getPendingQueue(): PendingSyncQueue = queue

        override suspend fun savePendingQueue(queue: PendingSyncQueue) {
            this.queue = queue
        }

        override suspend fun enqueueOrder(dto: RemoteOrderDto) {
            queue = queue.copy(orders = queue.orders + (dto.id to dto))
        }

        override suspend fun enqueueSparePart(dto: RemoteSparePartDto) {
            queue = queue.copy(spareParts = queue.spareParts + (dto.id to dto))
        }

        override suspend fun enqueueCashMovement(dto: RemoteCashMovementDto) {
            queue = queue.copy(cashMovements = queue.cashMovements + (dto.id to dto))
        }

        override suspend fun enqueueTarifario(dto: RemoteTarifarioDto) {
            queue = queue.copy(tarifario = queue.tarifario + (dto.id to dto))
        }

        override suspend fun clearAllPending() {
            queue = PendingSyncQueue()
        }
    }

    private class InMemoryLocalSyncDataSource : LocalSyncDataSource {
        val orders = mutableListOf<RepairOrder>()
        val spareParts = mutableListOf<SparePart>()
        val cashMovements = mutableListOf<CashMovement>()
        val tarifario = mutableListOf<TarifarioItem>()

        override suspend fun getOrdersSnapshot(): List<RepairOrder> = orders.toList()

        override suspend fun upsertOrderFromSync(order: RepairOrder) {
            val code = order.orderCode.trim().uppercase()
            val idx = orders.indexOfFirst { it.orderCode.trim().uppercase() == code }
            if (idx >= 0) orders[idx] = order.copy(id = orders[idx].id) else orders.add(order.copy(id = (orders.size + 1).toLong()))
        }

        override suspend fun deleteOrderByCodeFromSync(orderCode: String) {
            val code = orderCode.trim().uppercase()
            orders.removeAll { it.orderCode.trim().uppercase() == code }
        }

        override suspend fun getSparePartsSnapshot(): List<SparePart> = spareParts.toList()

        override suspend fun upsertSparePartFromSync(part: SparePart) {
            val idx = spareParts.indexOfFirst {
                it.name.equals(part.name, ignoreCase = true) && it.compatibleModel.equals(part.compatibleModel, ignoreCase = true)
            }
            if (idx >= 0) spareParts[idx] = part.copy(id = spareParts[idx].id) else spareParts.add(part.copy(id = (spareParts.size + 1).toLong()))
        }

        override suspend fun deleteSparePartByKeyFromSync(name: String, compatibleModel: String) {
            spareParts.removeAll {
                it.name.equals(name, ignoreCase = true) && it.compatibleModel.equals(compatibleModel, ignoreCase = true)
            }
        }

        override suspend fun getCashMovementsSnapshot(): List<CashMovement> = cashMovements.toList()

        override suspend fun insertCashMovementFromSync(movement: CashMovement) {
            cashMovements.add(movement.copy(id = (cashMovements.size + 1).toLong()))
        }

        override suspend fun deleteCashMovementByKeyFromSync(
            type: CashMovementType,
            timestampMillis: Long,
            amount: Double,
            description: String
        ) {
            cashMovements.removeAll {
                it.type == type && it.timestampMillis == timestampMillis && it.amount == amount && it.description.equals(description, ignoreCase = true)
            }
        }

        override suspend fun getTarifarioSnapshot(): List<TarifarioItem> = tarifario.toList()

        override suspend fun upsertTarifarioFromSync(item: TarifarioItem) {
            val idx = tarifario.indexOfFirst {
                it.name.equals(item.name, ignoreCase = true) && it.category.equals(item.category, ignoreCase = true)
            }
            if (idx >= 0) tarifario[idx] = item.copy(id = tarifario[idx].id) else tarifario.add(item.copy(id = (tarifario.size + 1).toLong()))
        }

        override suspend fun deleteTarifarioByKeyFromSync(name: String, category: String) {
            tarifario.removeAll {
                it.name.equals(name, ignoreCase = true) && it.category.equals(category, ignoreCase = true)
            }
        }
    }

    @Test
    fun supabaseSyncClient_sendsExpectedUpsertAndFetchHeaders() = runBlocking {
        val capturedRequests = mutableListOf<okhttp3.Request>()
        val mockHttp = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val req = chain.request()
                capturedRequests.add(req)
                val body = if (req.method == "GET") "[]" else ""
                Response.Builder()
                    .request(req)
                    .protocol(Protocol.HTTP_1_1)
                    .code(if (req.method == "POST") 201 else 200)
                    .message("OK")
                    .body(body.toResponseBody("application/json".toMediaType()))
                    .build()
            }
            .build()

        val client = SupabaseSyncClient(client = mockHttp)
        val config = CloudSyncConfig(
            supabaseUrl = "https://cbhvchqjtqrlmvbcfbmh.supabase.co/",
            supabaseAnonKey = "sb_publishable_test_123",
            tallerId = "mi_taller"
        )
        val sampleOrder = RepairOrder(
            id = 1L,
            orderCode = "ORD-1001",
            createdAtMillis = 1764800000000L,
            clientName = "Ana",
            clientPhone = "5491122334455",
            deviceModel = "iPhone 13",
            reportedIssue = "Batería",
            estimatedDeliveryMillis = 1764886400000L,
            estimatedBudget = 55000.0,
            internalPartCost = 20000.0,
            receptionCheck = emptyMap(),
            status = OrderStatus.RECIBIDO,
            repairNotes = "",
            updatedAtMillis = 1764800000000L
        )

        val upsertRes = client.upsertOrders(config, listOf(sampleOrder.toRemoteDto("mi_taller")))
        assertTrue(upsertRes is SupabaseResult.Success)
        val postReq = capturedRequests[0]
        assertEquals("POST", postReq.method)
        assertEquals("https://cbhvchqjtqrlmvbcfbmh.supabase.co/rest/v1/ordenes", postReq.url.toString())
        assertEquals("resolution=merge-duplicates", postReq.header("Prefer"))
        assertEquals("sb_publishable_test_123", postReq.header("apikey"))
        assertEquals("Bearer sb_publishable_test_123", postReq.header("Authorization"))
        assertTrue(postReq.header("Content-Type").orEmpty().startsWith("application/json"))

        val fetchRes = client.fetchOrders(config)
        assertTrue(fetchRes is SupabaseResult.Success)
        val getReq = capturedRequests[1]
        assertEquals("GET", getReq.method)
        assertEquals("https://cbhvchqjtqrlmvbcfbmh.supabase.co/rest/v1/ordenes?taller_id=eq.mi_taller&select=*", getReq.url.toString())
        assertEquals("sb_publishable_test_123", getReq.header("apikey"))
        assertEquals("Bearer sb_publishable_test_123", getReq.header("Authorization"))
    }

    @Test
    fun supabaseSyncManager_validatesMissingKeyAndMergesWithoutDeletingOfflineRecords() = runBlocking {
        val store = InMemoryCloudSyncStore(
            CloudSyncConfig(
                supabaseUrl = CloudSyncDefaults.DEFAULT_SUPABASE_URL,
                supabaseAnonKey = "",
                tallerId = "mi_taller"
            )
        )
        val localData = InMemoryLocalSyncDataSource()
        val offlineOrder = RepairOrder(
            id = 1L,
            orderCode = "ORD-OFF1",
            createdAtMillis = 1764800000000L,
            clientName = "Offline User",
            clientPhone = "1122334455",
            deviceModel = "Moto G54",
            reportedIssue = "Pin carga",
            estimatedDeliveryMillis = 1764886400000L,
            estimatedBudget = 30000.0,
            internalPartCost = 5000.0,
            receptionCheck = emptyMap(),
            status = OrderStatus.RECIBIDO,
            repairNotes = "",
            updatedAtMillis = 1764800500000L
        )
        localData.orders.add(offlineOrder)

        val remoteStore = mutableMapOf<String, String>()
        remoteStore["ordenes"] = """
            [
              {
                "id": "mi_taller__ORD-WEB1",
                "taller_id": "mi_taller",
                "order_code": "ORD-WEB1",
                "created_at_millis": 1764800100000,
                "updated_at_millis": 1764800200000,
                "client_name": "Web Client",
                "client_phone": "5491199887766",
                "device_model": "Samsung A54",
                "reported_issue": "Pantalla",
                "estimated_delivery_millis": 1764886400000,
                "estimated_budget": 90000.0,
                "internal_part_cost": 40000.0,
                "status": "LISTO_PARA_ENTREGAR",
                "repair_notes": "OK",
                "eliminado": false
              }
            ]
        """.trimIndent()
        remoteStore["repuestos"] = "[]"
        remoteStore["caja_movimientos"] = "[]"

        val pushedTables = mutableListOf<String>()
        val mockHttp = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val req = chain.request()
                val table = req.url.encodedPath.substringAfterLast("/")
                val body = if (req.method == "GET") {
                    remoteStore[table] ?: "[]"
                } else {
                    pushedTables.add(table)
                    ""
                }
                Response.Builder()
                    .request(req)
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body(body.toResponseBody("application/json".toMediaType()))
                    .build()
            }
            .build()

        val manager = SupabaseSyncManager(
            store = store,
            client = SupabaseSyncClient(client = mockHttp),
            localData = localData
        )

        // 1. Missing key returns clear error
        val missingKeyRes = manager.syncAll()
        assertTrue(missingKeyRes is CloudSyncUiState.Error)
        assertTrue((missingKeyRes as CloudSyncUiState.Error).message.contains("Anon Key"))

        // 2. Save key and sync -> preserves ORD-OFF1, imports ORD-WEB1, pushes ORD-OFF1 up, returns Conectado y sincronizado ✓
        manager.saveConfig(CloudSyncDefaults.DEFAULT_SUPABASE_URL, "sb_publishable_valid", "mi_taller")
        val syncRes = manager.syncAll(nowMillis = 1764801000000L)
        assertTrue(syncRes is CloudSyncUiState.Success)
        assertEquals("Conectado y sincronizado ✓", (syncRes as CloudSyncUiState.Success).message)
        assertEquals(2, localData.orders.size)
        assertTrue(localData.orders.any { it.orderCode == "ORD-OFF1" })
        assertTrue(localData.orders.any { it.orderCode == "ORD-WEB1" })
        assertTrue("ordenes" in pushedTables)
    }

    @Test
    fun frpRecoveryGuide_containsFourLegitimateStepsWithOfficialRecoveryAndBrands() {
        val steps = FrpRecoveryGuide.steps
        assertEquals(4, steps.size)
        assertEquals("https://accounts.google.com/signin/recovery", FrpRecoveryGuide.GOOGLE_RECOVERY_URL)

        // Step 1: PIN / Patrón anterior
        assertTrue(steps[0].details.any { it.contains("Usar mi PIN", ignoreCase = true) })

        // Step 2: Google recovery actions
        assertTrue(steps[1].hasGoogleRecoveryActions)
        assertFalse(steps[0].hasGoogleRecoveryActions)

        // Step 3: 24-hour security alert
        val warning = steps[2].highlightWarning.orEmpty()
        assertTrue(warning.contains("24 horas", ignoreCase = true))

        // Step 4: Official brand support requirements
        val brandText = steps[3].brandSupportItems.joinToString(" ") { "${it.brand} ${it.detail}" }
        assertTrue(brandText.contains("Factura", ignoreCase = true))
        assertTrue(brandText.contains("DNI", ignoreCase = true))
        assertTrue(brandText.contains("Samsung"))
        assertTrue(brandText.contains("Motorola"))
        assertTrue(brandText.contains("Xiaomi"))
        assertTrue(brandText.contains("Apple"))
    }

    @Test
    fun ownershipClause_appearsInWhatsAppReceipt_andRecoveryLinkMessageIncludesUrlAnd24hNote() {
        assertEquals(
            "Cliente declara titularidad y conoce sus claves de Google/iCloud",
            OWNERSHIP_DECLARATION_CHECKBOX_LABEL
        )
        val order = RepairOrder(
            id = 10L,
            orderCode = "ORD-2026",
            createdAtMillis = 1764800000000L,
            clientName = "Lucas Pérez",
            clientPhone = "1144556677",
            deviceModel = "Samsung Galaxy A54",
            reportedIssue = "Cambio de módulo",
            estimatedDeliveryMillis = 1764886400000L,
            estimatedBudget = 85000.0,
            internalPartCost = 35000.0,
            receptionCheck = emptyMap(),
            status = OrderStatus.RECIBIDO,
            repairNotes = "",
            updatedAtMillis = 1764800000000L
        )
        assertTrue(order.ownershipDeclared)

        val receiptMessage = WhatsAppHelper.buildReceiptMessage(order)
        assertTrue(receiptMessage.contains(OWNERSHIP_FRP_DISCLAIMER_TEXT))
        assertTrue(receiptMessage.contains("titular del equipo"))
        assertTrue(receiptMessage.contains("Google/iCloud"))

        val recoveryMessage = WhatsAppHelper.buildRecoveryLinkWhatsAppMessage(
            clientName = "Lucas",
            deviceModel = "Samsung A54"
        )
        assertTrue(recoveryMessage.contains("https://accounts.google.com/signin/recovery"))
        assertTrue(recoveryMessage.contains("SIM"))
        assertTrue(recoveryMessage.contains("24 horas"))
    }

    @Test
    fun backupManager_roundTripsOwnershipDeclaredAndDefaultsMissingToTrue() {
        val customOrder = RepairOrder(
            id = 1L,
            orderCode = "ORD-FRP1",
            createdAtMillis = 1764800000000L,
            clientName = "Marta",
            clientPhone = "5491133445566",
            deviceModel = "Moto G54",
            reportedIssue = "Software",
            estimatedDeliveryMillis = 1764886400000L,
            estimatedBudget = 25000.0,
            internalPartCost = 0.0,
            receptionCheck = emptyMap(),
            status = OrderStatus.RECIBIDO,
            repairNotes = "",
            updatedAtMillis = 1764800000000L,
            ownershipDeclared = false
        )
        val json = BackupManager.serializeOrdersToJson(
            orders = listOf(customOrder),
            spareParts = emptyList(),
            exportedAtMillis = 1764800000000L,
            workshopTags = emptyList(),
            cashMovements = emptyList()
        )
        val parsed = BackupManager.parseBackupFromJson(json).getOrThrow()
        assertEquals(1, parsed.orders.size)
        assertFalse(parsed.orders.first().ownershipDeclared)

        val legacyJson = """
            {
              "schemaVersion": 2,
              "app": "TallerFix",
              "exportedAtMillis": 1764800000000,
              "totalOrders": 1,
              "orders": [
                {
                  "orderCode": "ORD-LEG",
                  "createdAtMillis": 1764800000000,
                  "clientName": "Old",
                  "clientPhone": "1122334455",
                  "deviceModel": "iPhone 11",
                  "reportedIssue": "Batería",
                  "estimatedDeliveryMillis": 1764886400000,
                  "estimatedBudget": 50000.0,
                  "internalPartCost": 10000.0,
                  "status": "RECIBIDO",
                  "updatedAtMillis": 1764800000000
                }
              ]
            }
        """.trimIndent()
        val legacyParsed = BackupManager.parseBackupFromJson(legacyJson).getOrThrow()
        assertEquals(1, legacyParsed.orders.size)
        assertTrue(legacyParsed.orders.first().ownershipDeclared)
    }

    @Test
    fun planLimits_allowsUpToFifteenActiveOrdersThenRequiresVip() {
        val sampleOrders = (1..15).map { idx ->
            RepairOrder(
                id = idx.toLong(),
                orderCode = "ORD-$idx",
                createdAtMillis = 1764800000000L + idx,
                clientName = "Cliente $idx",
                clientPhone = "1122334455",
                deviceModel = "Moto G",
                reportedIssue = "Pantalla",
                estimatedDeliveryMillis = 1764886400000L,
                estimatedBudget = 10000.0,
                internalPartCost = 2000.0,
                receptionCheck = emptyMap(),
                status = OrderStatus.RECIBIDO,
                repairNotes = "",
                updatedAtMillis = 1764800000000L
            )
        } + (16..20).map { idx ->
            RepairOrder(
                id = idx.toLong(),
                orderCode = "ORD-$idx",
                createdAtMillis = 1764800000000L + idx,
                clientName = "Entregado $idx",
                clientPhone = "1122334455",
                deviceModel = "Samsung A14",
                reportedIssue = "Batería",
                estimatedDeliveryMillis = 1764886400000L,
                estimatedBudget = 10000.0,
                internalPartCost = 2000.0,
                receptionCheck = emptyMap(),
                status = OrderStatus.ENTREGADO,
                repairNotes = "",
                updatedAtMillis = 1764800000000L,
                deliveredAtMillis = 1764800000000L
            )
        }

        val activeCount = PlanLimits.countActiveOrders(sampleOrders)
        assertEquals(15, activeCount)
        assertTrue(PlanLimits.canCreateOrder(activeOrdersCount = 14, isVipActive = false))
        assertFalse(PlanLimits.canCreateOrder(activeOrdersCount = activeCount, isVipActive = false))
        assertTrue(PlanLimits.canCreateOrder(activeOrdersCount = activeCount, isVipActive = true))
    }

    @Test
    fun licenseValidator_handlesLifetimeMonthlyExpiredInactiveAndOtherOwner() {
        val now = 1767225600000L // 2026-01-01T00:00:00Z
        val uid = "user-abc-123"

        val lifetimeRow = RemoteLicenseDto(
            codigo = "TALLER-VIP-LIFE",
            tipo = "DE_POR_VIDA",
            activa = true,
            userId = null,
            fechaVencimiento = null
        )
        val lifeRes = LicenseValidator.validateRow(lifetimeRow, uid, now)
        assertTrue(lifeRes is LicenseValidationResult.Valid)
        val lifeState = (lifeRes as LicenseValidationResult.Valid).license
        assertTrue(lifeState.isLifetime)
        assertTrue(lifeState.isCurrentlyActive(now))
        assertEquals("Licencia De Por Vida", lifeState.statusDetail(now))

        val monthlyRow = RemoteLicenseDto(
            codigo = "TALLER-VIP-MES",
            tipo = "MENSUAL",
            activa = true,
            userId = uid,
            fechaVencimiento = "2026-02-01"
        )
        val monthRes = LicenseValidator.validateRow(monthlyRow, uid, now)
        assertTrue(monthRes is LicenseValidationResult.Valid)
        assertTrue((monthRes as LicenseValidationResult.Valid).license.isCurrentlyActive(now))

        val expiredRow = monthlyRow.copy(fechaVencimiento = "2025-12-01")
        assertTrue(LicenseValidator.validateRow(expiredRow, uid, now) is LicenseValidationResult.Invalid)

        val inactiveRow = lifetimeRow.copy(activa = false)
        assertTrue(LicenseValidator.validateRow(inactiveRow, uid, now) is LicenseValidationResult.Invalid)

        val otherOwnerRow = lifetimeRow.copy(userId = "other-user-999")
        assertTrue(LicenseValidator.validateRow(otherOwnerRow, uid, now) is LicenseValidationResult.Invalid)
    }

    @Test
    fun supabaseSyncClient_authAndLicenseRequests_useExpectedEndpointsAndHeaders() = runBlocking {
        val captured = mutableListOf<okhttp3.Request>()
        val mockHttp = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val req = chain.request()
                captured.add(req)
                val path = req.url.encodedPath
                val body = when {
                    path.endsWith("/signup") || path.endsWith("/token") -> """
                        {"access_token":"jwt-token-123","refresh_token":"ref-1","user":{"id":"uid-1","email":"taller@test.com"}}
                    """.trimIndent()
                    req.method == "GET" && path.endsWith("/licencias") -> """
                        [{"codigo":"TALLER-VIP-2026","tipo":"VITALICIA","activa":true,"user_id":null,"fecha_vencimiento":null}]
                    """.trimIndent()
                    req.method == "PATCH" && path.endsWith("/licencias") -> """
                        [{"codigo":"TALLER-VIP-2026","tipo":"VITALICIA","activa":true,"user_id":"uid-1","fecha_vencimiento":null}]
                    """.trimIndent()
                    else -> "[]"
                }
                Response.Builder()
                    .request(req)
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body(body.toResponseBody("application/json".toMediaType()))
                    .build()
            }
            .build()

        val client = SupabaseSyncClient(client = mockHttp)
        val config = CloudSyncConfig(
            supabaseUrl = CloudSyncDefaults.DEFAULT_SUPABASE_URL,
            supabaseAnonKey = "sb_publishable_demo_key",
            tallerId = "mi_taller"
        )

        val signInRes = client.signIn(config, "taller@test.com", "secret123")
        assertTrue(signInRes is SupabaseResult.Success)
        val session = (signInRes as SupabaseResult.Success).data
        assertEquals("uid-1", session.userId)
        assertEquals("jwt-token-123", session.accessToken)
        assertEquals("${CloudSyncDefaults.DEFAULT_SUPABASE_URL}/auth/v1/token?grant_type=password", captured[0].url.toString())
        assertEquals("sb_publishable_demo_key", captured[0].header("apikey"))

        val licFetchRes = client.fetchLicenseByCode(config, "TALLER-VIP-2026", session.accessToken)
        assertTrue(licFetchRes is SupabaseResult.Success)
        assertEquals("TALLER-VIP-2026", (licFetchRes as SupabaseResult.Success).data.first().codigo)
        assertEquals("Bearer sb_publishable_demo_key", captured[1].header("Authorization"))
        assertEquals("sb_publishable_demo_key", captured[1].header("apikey"))

        val claimRes = client.claimLicenseForUser(
            config = config,
            codigo = "TALLER-VIP-2026",
            userId = "uid-1",
            accessToken = session.accessToken,
            deviceId = "dev-uuid-123"
        )
        assertTrue(claimRes is SupabaseResult.Success)
        assertEquals("PATCH", captured[2].method)
        assertEquals("Bearer sb_publishable_demo_key", captured[2].header("Authorization"))
        val patchBuffer = okio.Buffer()
        captured[2].body?.writeTo(patchBuffer)
        val patchBody = patchBuffer.readUtf8()
        assertTrue(patchBody.contains("\"user_id\":\"uid-1\""))
        assertTrue(patchBody.contains("\"device_id\":\"dev-uuid-123\""))
    }

    @Test
    fun supabaseSyncManager_signInRestoresVipAndCloudData_andGatesPushWhenFree() = runBlocking {
        val store = InMemoryCloudSyncStore(
            initialConfig = CloudSyncConfig(
                supabaseUrl = CloudSyncDefaults.DEFAULT_SUPABASE_URL,
                supabaseAnonKey = "sb_publishable_demo",
                tallerId = "mi_taller"
            )
        )
        val localData = InMemoryLocalSyncDataSource()
        val mockHttp = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val req = chain.request()
                val path = req.url.encodedPath
                val body = when {
                    path.endsWith("/token") -> """
                        {"access_token":"jwt-user-1","refresh_token":"r1","user":{"id":"uid-1","email":"nico@taller.com"}}
                    """.trimIndent()
                    path.endsWith("/licencias") -> """
                        [{"codigo":"VIP-LIFE-1","tipo":"DE_POR_VIDA","activa":true,"user_id":"uid-1","fecha_vencimiento":null}]
                    """.trimIndent()
                    path.endsWith("/ordenes") && req.method == "GET" -> """
                        [
                          {
                            "id":"mi_taller__ORD-REC1",
                            "taller_id":"mi_taller",
                            "user_id":"uid-1",
                            "order_code":"ORD-REC1",
                            "created_at_millis":1764800100000,
                            "updated_at_millis":1764800200000,
                            "client_name":"Carlos",
                            "client_phone":"5491122334455",
                            "device_model":"iPhone 14",
                            "reported_issue":"Batería",
                            "estimated_delivery_millis":1764886400000,
                            "estimated_budget":70000.0,
                            "internal_part_cost":25000.0,
                            "status":"EN_REPARACION",
                            "repair_notes":"",
                            "eliminado":false
                          }
                        ]
                    """.trimIndent()
                    else -> "[]"
                }
                Response.Builder()
                    .request(req)
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body(body.toResponseBody("application/json".toMediaType()))
                    .build()
            }
            .build()

        val manager = SupabaseSyncManager(
            store = store,
            client = SupabaseSyncClient(client = mockHttp),
            localData = localData
        )

        // Before signIn/VIP: manual VIP-gated sync refuses and pushOrderUpsert skips enqueue
        val freeSync = manager.syncAll(requireVipForSync = true)
        assertTrue(freeSync is CloudSyncUiState.Error)
        val dummyOrder = RepairOrder(
            id = 9L,
            orderCode = "ORD-FREE",
            createdAtMillis = 1764800000000L,
            clientName = "Free",
            clientPhone = "1122334455",
            deviceModel = "Moto E",
            reportedIssue = "Pin",
            estimatedDeliveryMillis = 1764886400000L,
            estimatedBudget = 15000.0,
            internalPartCost = 3000.0,
            receptionCheck = emptyMap(),
            status = OrderStatus.RECIBIDO,
            repairNotes = "",
            updatedAtMillis = 1764800000000L
        )
        manager.pushOrderUpsert(dummyOrder)
        assertTrue(store.getPendingQueue().orders.isEmpty())

        // Sign in -> restores VIP license AND downloads cloud order ORD-REC1
        val authRes = manager.signIn("nico@taller.com", "clave1234", nowMillis = 1767225600000L)
        assertTrue(authRes is AuthUiState.Success)
        assertTrue(manager.getAuthSession().isLoggedIn)
        assertTrue(manager.getVipLicense().isCurrentlyActive(1767225600000L))
        assertTrue(localData.orders.any { it.orderCode == "ORD-REC1" })
    }

    @Test
    fun vipPurchaseLinkHelper_buildsHttpsOrWhatsAppFallback() {
        assertEquals(
            "https://mpago.la/tallerfix-vip",
            VipPurchaseLinkHelper.buildTargetUrl("https://mpago.la/tallerfix-vip")
        )
        val waPhoneUrl = VipPurchaseLinkHelper.buildTargetUrl("+54 9 11 2753-7869")
        assertTrue(waPhoneUrl.startsWith("https://api.whatsapp.com/send?phone=5491127537869&text="))

        val waFallbackUrl = VipPurchaseLinkHelper.buildTargetUrl("")
        assertTrue(waFallbackUrl.startsWith("https://api.whatsapp.com/send?phone=5491154703299&text="))
        assertTrue(waFallbackUrl.contains("solicitar"))
    }

    @Test
    fun supabaseSyncClient_fetchOrders_parsesStringifiedAndNullJsonFields() = runBlocking {
        val mockJson = """
            [
              {
                "id": "mi_taller__ORD-STR1",
                "taller_id": "mi_taller",
                "order_code": "ORD-STR1",
                "created_at_millis": 1764800100000,
                "updated_at_millis": 1764800200000,
                "delivered_at_millis": null,
                "client_name": "Marta",
                "client_phone": "1122334455",
                "device_model": "Samsung A54",
                "reported_issue": "No enciende",
                "estimated_delivery_millis": 1764886400000,
                "estimated_budget": 50000.0,
                "internal_part_cost": 15000.0,
                "status": "RECIBIDO",
                "repair_notes": null,
                "unlock_pin": null,
                "unlock_pattern": "[0, 1, 2, 4]",
                "labels": "",
                "etiquetas_json": "[{\"name\":\"Urgente\",\"colorOption\":\"RED\"}]",
                "reception_check": null,
                "checklist_json": "{\"enciende\":\"NO_FUNCIONA\",\"pantalla\":\"FUNCIONA\"}",
                "used_spare_part_name": null,
                "payment_status": "PENDIENTE",
                "advance_payment_amount": 0.0,
                "eliminado": false
              },
              {
                "id": "mi_taller__ORD-NULL",
                "taller_id": "mi_taller",
                "order_code": "ORD-NULL",
                "created_at_millis": 1764800100000,
                "updated_at_millis": 1764800200000,
                "client_name": "Juan",
                "client_phone": "1199887766",
                "device_model": "Moto G54",
                "reported_issue": "Pin de carga",
                "estimated_delivery_millis": 1764886400000,
                "estimated_budget": 30000.0,
                "internal_part_cost": 5000.0,
                "status": "RECIBIDO",
                "unlock_pattern": null,
                "labels": null,
                "etiquetas_json": "",
                "reception_check": "",
                "checklist_json": "[]",
                "eliminado": false
              }
            ]
        """.trimIndent()

        val mockHttp = OkHttpClient.Builder()
            .addInterceptor { chain ->
                Response.Builder()
                    .request(chain.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body(mockJson.toResponseBody("application/json".toMediaType()))
                    .build()
            }
            .build()

        val client = SupabaseSyncClient(client = mockHttp)
        val config = CloudSyncConfig(
            supabaseUrl = CloudSyncDefaults.DEFAULT_SUPABASE_URL,
            supabaseAnonKey = "sb_publishable_demo_key",
            tallerId = "mi_taller"
        )

        val result = client.fetchOrders(config)
        assertTrue(result is SupabaseResult.Success)
        val orders = (result as SupabaseResult.Success).data
        assertEquals(2, orders.size)

        val firstDomain = orders[0].toDomain(existingLocalId = 1L)
        assertEquals(listOf(0, 1, 2, 4), firstDomain.unlockPattern)
        assertEquals(1, firstDomain.labels.size)
        assertEquals("Urgente", firstDomain.labels[0].name)
        assertEquals(TagColorOption.RED, firstDomain.labels[0].colorOption)
        assertEquals(CheckStatus.NO_FUNCIONA, firstDomain.receptionCheck[CheckItemKey.ENCIENDE])
        assertEquals(CheckStatus.FUNCIONA, firstDomain.receptionCheck[CheckItemKey.PANTALLA])

        val secondDomain = orders[1].toDomain(existingLocalId = 2L)
        assertTrue(secondDomain.unlockPattern.isEmpty())
        assertTrue(secondDomain.labels.isEmpty())
        assertEquals(CheckStatus.SIN_PROBAR, secondDomain.receptionCheck[CheckItemKey.ENCIENDE])
    }

    @Test
    fun licenseValidator_enforcesDeviceIdLockAndRejectsOtherDevices() {
        val now = 1767225600000L
        val uid = "user-abc-123"
        val myDevice = "dev-uuid-111"

        val freeRow = RemoteLicenseDto(
            codigo = "VIP-DEVICE-1",
            tipo = "DE_POR_VIDA",
            activa = true,
            userId = uid,
            deviceId = null
        )
        val freeRes = LicenseValidator.validateRow(freeRow, uid, now, myDevice)
        assertTrue(freeRes is LicenseValidationResult.Valid)
        assertEquals(myDevice, (freeRes as LicenseValidationResult.Valid).license.linkedDeviceId)

        val sameDeviceRes = LicenseValidator.validateRow(freeRow.copy(deviceId = myDevice), uid, now, myDevice)
        assertTrue(sameDeviceRes is LicenseValidationResult.Valid)

        val otherDeviceRes = LicenseValidator.validateRow(freeRow.copy(deviceId = "other-device-999"), uid, now, myDevice)
        assertTrue(otherDeviceRes is LicenseValidationResult.Invalid)
        assertEquals(
            "Esta licencia ya está vinculada a otro dispositivo.",
            (otherDeviceRes as LicenseValidationResult.Invalid).reason
        )
    }

    @Test
    fun supabaseSyncClient_restEndpointsAlwaysUseAnonKeyInsteadOfExpiredJwt() = runBlocking {
        val capturedAuthHeaders = mutableListOf<Pair<String, String?>>()
        val mockHttp = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val req = chain.request()
                capturedAuthHeaders.add(req.url.encodedPath to req.header("Authorization"))
                val body = if (req.method == "GET") "[]" else ""
                Response.Builder()
                    .request(req)
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body(body.toResponseBody("application/json".toMediaType()))
                    .build()
            }
            .build()

        val client = SupabaseSyncClient(client = mockHttp)
        val config = CloudSyncConfig(
            supabaseUrl = CloudSyncDefaults.DEFAULT_SUPABASE_URL,
            supabaseAnonKey = "sb_publishable_fixed_key",
            tallerId = "mi_taller"
        )
        val expiredJwt = "expired.jwt.session.token"

        client.fetchOrders(config, accessToken = expiredJwt, userId = "uid-1")
        client.fetchSpareParts(config, accessToken = expiredJwt, userId = "uid-1")
        client.fetchCashMovements(config, accessToken = expiredJwt, userId = "uid-1")
        client.fetchActiveLicensesByUserId(config, userId = "uid-1", accessToken = expiredJwt)
        client.upsertSpareParts(
            config,
            listOf(SparePart(1L, "Modulo A54", "A54", 2, 15000.0).toRemoteDto("mi_taller", userId = "uid-1")),
            accessToken = expiredJwt
        )

        assertEquals(5, capturedAuthHeaders.size)
        capturedAuthHeaders.forEach { (path, authHeader) ->
            assertEquals("Failed on $path", "Bearer sb_publishable_fixed_key", authHeader)
        }
    }

    @Test
    fun adminAccessGate_andTesterBetaMode_workCorrectly() = runBlocking {
        assertTrue(AdminAccessGate.verifyPin("202699"))
        assertTrue(AdminAccessGate.verifyPin(" 202699 "))
        assertFalse(AdminAccessGate.verifyPin("000000"))
        assertFalse(AdminAccessGate.verifyPin(""))

        val store = InMemoryCloudSyncStore()
        val manager = SupabaseSyncManager(
            store = store,
            client = SupabaseSyncClient(),
            localData = InMemoryLocalSyncDataSource()
        )
        assertFalse(manager.isVipActiveNow())
        manager.setTesterBetaMode(true)
        assertTrue(manager.isVipActiveNow())
        manager.setTesterBetaMode(false)
        assertFalse(manager.isVipActiveNow())
    }

    @Test
    fun workshopChangelog_detectsUpdateAndParsesRemoteReleaseNotes() {
        assertFalse(
            WorkshopChangelog.shouldShowOnStartup(
                currentVersion = "1.5.0",
                lastSeenVersion = "1.4.0",
                tutorialCompleted = false
            )
        )
        assertTrue(
            WorkshopChangelog.shouldShowOnStartup(
                currentVersion = "1.5.0",
                lastSeenVersion = "",
                tutorialCompleted = true
            )
        )
        assertTrue(
            WorkshopChangelog.shouldShowOnStartup(
                currentVersion = "1.5.0",
                lastSeenVersion = "1.4.9",
                tutorialCompleted = true
            )
        )
        assertFalse(
            WorkshopChangelog.shouldShowOnStartup(
                currentVersion = "1.5.0",
                lastSeenVersion = "1.5.0",
                tutorialCompleted = true
            )
        )

        val remoteBody = """
            ### Qué se arregló
            - Corrección de lectura JSON en órdenes.
            ### Nuevas funciones
            - Reporte de problemas directo en Ajustes.
            ### Cambios de ubicación
            - Antes estaba en Ajustes generales -> Ahora está en Acceso Administrador (PIN)
        """.trimIndent()

        val resolved = WorkshopChangelog.resolveNotesForVersion(
            currentVersion = "v1.5.0",
            remoteReleaseBody = remoteBody
        )
        assertEquals("1.5.0", resolved.version)
        assertEquals(listOf("Corrección de lectura JSON en órdenes."), resolved.fixes)
        assertEquals(listOf("Reporte de problemas directo en Ajustes."), resolved.features)
        assertEquals(1, resolved.locationChanges.size)
        assertEquals("Ajustes generales", resolved.locationChanges[0].fromLocation)
        assertEquals("Acceso Administrador (PIN)", resolved.locationChanges[0].toLocation)
        assertEquals(WhatsNewNavigationTarget.SETTINGS_ADMIN, resolved.locationChanges[0].target)
        assertTrue(resolved.tourSteps.isNotEmpty())
    }

    @Test
    fun urgentReportWhatsAppHelper_buildsEncodedUrlWithFallbackAndCustomNumber() {
        val fallbackUrl = UrgentReportWhatsAppHelper.buildUrl(
            categoria = FeedbackCategory.ERROR_TECNICO.label,
            mensaje = "No sincroniza la orden #44",
            versionApp = "1.5.0",
            emailUsuario = "taller@demo.com",
            configuredVipTarget = ""
        )
        assertTrue(fallbackUrl.startsWith("https://api.whatsapp.com/send?phone=5491154703299&text="))
        assertTrue(fallbackUrl.contains("1.5.0"))
        assertTrue(fallbackUrl.contains("taller%40demo.com"))

        val customUrl = UrgentReportWhatsAppHelper.buildUrl(
            categoria = FeedbackCategory.CUENTA_O_VIP.label,
            mensaje = "Problema VIP",
            versionApp = "1.5.0",
            emailUsuario = "",
            configuredVipTarget = "+54 9 11 2233-4455"
        )
        assertTrue(customUrl.startsWith("https://api.whatsapp.com/send?phone=5491122334455&text="))
        assertTrue(customUrl.contains("Invitado"))
    }

    @Test
    fun supabaseSyncClient_submitsAndFetchesProblemReportsWithAnonKeyHeaders() = runBlocking {
        data class CapturedReq(
            val method: String,
            val pathWithQuery: String,
            val apiKey: String?,
            val auth: String?,
            val body: String
        )

        val captured = mutableListOf<CapturedReq>()
        val mockHttp = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val req = chain.request()
                val buffer = okio.Buffer()
                req.body?.writeTo(buffer)
                val query = req.url.encodedQuery?.let { "?$it" }.orEmpty()
                captured.add(
                    CapturedReq(
                        method = req.method,
                        pathWithQuery = req.url.encodedPath + query,
                        apiKey = req.header("apikey"),
                        auth = req.header("Authorization"),
                        body = buffer.readUtf8()
                    )
                )
                val (code, responseJson) = if (req.method == "POST") {
                    201 to "[]"
                } else {
                    200 to """
                        [
                          {
                            "id": "rep-1",
                            "user_id": "uid-1",
                            "email_usuario": "demo@tallerfix.app",
                            "version_app": "1.5.0",
                            "dispositivo": "Android Pixel 8",
                            "categoria": "Error / Falla técnica",
                            "mensaje": "Falla al abrir PDF",
                            "created_at": "2026-12-07T18:00:00Z"
                          }
                        ]
                    """.trimIndent()
                }
                Response.Builder()
                    .request(req)
                    .protocol(Protocol.HTTP_1_1)
                    .code(code)
                    .message("OK")
                    .body(responseJson.toResponseBody("application/json".toMediaType()))
                    .build()
            }
            .build()

        val client = SupabaseSyncClient(client = mockHttp)
        val config = CloudSyncConfig(
            supabaseUrl = CloudSyncDefaults.DEFAULT_SUPABASE_URL,
            supabaseAnonKey = "sb_publishable_test_anon",
            tallerId = "taller_demo"
        )

        val insertRes = client.submitProblemReport(
            config = config,
            report = RemoteProblemReportInsertDto(
                userId = "uid-1",
                emailUsuario = "demo@tallerfix.app",
                versionApp = "1.5.0",
                dispositivo = "Android Pixel 8",
                categoria = FeedbackCategory.ERROR_TECNICO.label,
                mensaje = "Falla al abrir PDF"
            )
        )
        assertTrue(insertRes is SupabaseResult.Success)

        val fetchRes = client.fetchProblemReports(config)
        assertTrue(fetchRes is SupabaseResult.Success)
        val rows = (fetchRes as SupabaseResult.Success).data
        assertEquals(1, rows.size)
        assertEquals("rep-1", rows[0].id)
        assertEquals("Falla al abrir PDF", rows[0].mensaje)

        assertEquals(2, captured.size)
        val postReq = captured[0]
        assertEquals("POST", postReq.method)
        assertEquals("/rest/v1/reportes_problemas", postReq.pathWithQuery)
        assertEquals("sb_publishable_test_anon", postReq.apiKey)
        assertEquals("Bearer sb_publishable_test_anon", postReq.auth)
        assertTrue(postReq.body.contains("Falla al abrir PDF"))
        assertTrue(postReq.body.contains("demo@tallerfix.app"))

        val getReq = captured[1]
        assertEquals("GET", getReq.method)
        assertEquals("/rest/v1/reportes_problemas?order=created_at.desc&select=*", getReq.pathWithQuery)
        assertEquals("sb_publishable_test_anon", getReq.apiKey)
        assertEquals("Bearer sb_publishable_test_anon", getReq.auth)
    }

    @Test
    fun vipTrialEvaluator_andSupabaseSyncManager_enforce15DayAntiResetTrialWithAnonKey() = runBlocking {
        val now = 1780000000000L
        var returnExistingExpiredRow = false
        val capturedTrialRequests = mutableListOf<Triple<String, String?, String?>>()

        val mockHttp = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val req = chain.request()
                capturedTrialRequests.add(
                    Triple(
                        "${req.method} ${req.url.encodedPath}",
                        req.header("apikey"),
                        req.header("Authorization")
                    )
                )
                val (code, respBody) = when {
                    req.method == "GET" && req.url.encodedPath.endsWith("/pruebas_vip") && !returnExistingExpiredRow ->
                        200 to "[]"
                    req.method == "POST" && req.url.encodedPath.endsWith("/pruebas_vip") ->
                        201 to """
                            [{
                              "device_id":"dev-trial-01",
                              "user_id":"uid-1",
                              "fecha_inicio":"${VipTrialEvaluator.formatIsoUtc(now)}",
                              "fecha_fin":"${VipTrialEvaluator.formatIsoUtc(now + VipTrialEvaluator.TRIAL_DURATION_MILLIS)}"
                            }]
                        """.trimIndent()
                    req.method == "GET" && req.url.encodedPath.endsWith("/pruebas_vip") && returnExistingExpiredRow ->
                        200 to """
                            [{
                              "device_id":"dev-trial-01",
                              "user_id":"uid-1",
                              "fecha_inicio":"${VipTrialEvaluator.formatIsoUtc(now - 20L * 86400000L)}",
                              "fecha_fin":"${VipTrialEvaluator.formatIsoUtc(now - 5L * 86400000L)}"
                            }]
                        """.trimIndent()
                    else -> 200 to "[]"
                }
                Response.Builder()
                    .request(req)
                    .protocol(Protocol.HTTP_1_1)
                    .code(code)
                    .message("OK")
                    .body(respBody.toResponseBody("application/json".toMediaType()))
                    .build()
            }
            .build()

        val store = InMemoryCloudSyncStore(
            initialConfig = CloudSyncConfig(
                supabaseUrl = CloudSyncDefaults.DEFAULT_SUPABASE_URL,
                supabaseAnonKey = "sb_publishable_trial_key",
                tallerId = "taller_trial"
            ),
            initialAuthSession = SupabaseAuthSession(
                accessToken = "expired.session.jwt",
                userId = "uid-1",
                email = "nuevo@taller.com"
            ),
            initialDeviceId = "dev-trial-01"
        )
        val manager = SupabaseSyncManager(
            store = store,
            client = SupabaseSyncClient(client = mockHttp),
            localData = InMemoryLocalSyncDataSource()
        )

        val createdTrial = manager.ensureOrCheckFreeTrial(nowMillis = now)
        assertTrue(createdTrial.hasRecord)
        assertTrue(createdTrial.isCurrentlyActive(now))
        assertEquals(15, createdTrial.remainingDays(now))
        assertEquals("Prueba Gratuita VIP Activa: te quedan 15 días", createdTrial.activeBannerText(now))
        assertTrue(manager.isVipActiveNow(now))
        assertEquals(3, capturedTrialRequests.size)
        assertEquals("GET /rest/v1/pruebas_vip", capturedTrialRequests[0].first)
        assertEquals("GET /rest/v1/pruebas_vip", capturedTrialRequests[1].first)
        assertEquals("POST /rest/v1/pruebas_vip", capturedTrialRequests[2].first)
        capturedTrialRequests.forEach { (_, apiKey, auth) ->
            assertEquals("sb_publishable_trial_key", apiKey)
            assertEquals("Bearer sb_publishable_trial_key", auth)
        }

        // Anti-reset check: existing expired row in pruebas_vip must revoke VIP without inserting a new trial
        returnExistingExpiredRow = true
        val requestsBeforeSecondCheck = capturedTrialRequests.size
        val expiredTrial = manager.ensureOrCheckFreeTrial(nowMillis = now)
        assertTrue(expiredTrial.hasRecord)
        assertTrue(expiredTrial.isExpired(now))
        assertFalse(expiredTrial.isCurrentlyActive(now))
        assertFalse(manager.isVipActiveNow(now))
        assertEquals(requestsBeforeSecondCheck + 1, capturedTrialRequests.size)
        assertEquals("GET /rest/v1/pruebas_vip", capturedTrialRequests.last().first)
    }

    @Test
    fun tarifarioCalculator_andSyncManager_adjustPricesAndSyncWithAnonKey() = runBlocking {
        val defaults = DefaultTarifarioItems.entries(nowMillis = 1765000000000L)
        assertEquals(6, defaults.size)
        assertEquals(18400.0, TarifarioCalculator.applyPercentageAdjustment(16000.0, 15.0, roundToHundreds = true), 0.001)
        assertEquals(9500.0, TarifarioCalculator.applyPercentageAdjustment(10000.0, -5.0, roundToHundreds = false), 0.001)

        val bulkUpdated = TarifarioCalculator.applyBulkPercentage(
            items = defaults,
            percent = 10.0,
            roundToHundreds = true,
            nowMillis = 1766000000000L
        )
        assertEquals(49500.0, bulkUpdated.first().price, 0.001)

        val capturedRequests = mutableListOf<Triple<String, String?, String?>>()
        val mockHttp = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val req = chain.request()
                capturedRequests.add(
                    Triple(
                        "${req.method} ${req.url.encodedPath}",
                        req.header("apikey"),
                        req.header("Authorization")
                    )
                )
                val body = when {
                    req.method == "GET" && req.url.encodedPath.endsWith("/tarifario") -> """
                        [
                          {
                            "id":"taller_tar__cambio de módulo oled__pantallas",
                            "taller_id":"taller_tar",
                            "nombre":"Cambio de módulo OLED",
                            "categoria":"Pantallas",
                            "precio":52000.0,
                            "updated_at_millis":1767000000000,
                            "eliminado":false
                          }
                        ]
                    """.trimIndent()
                    else -> "[]"
                }
                Response.Builder()
                    .request(req)
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body(body.toResponseBody("application/json".toMediaType()))
                    .build()
            }
            .build()

        val localData = InMemoryLocalSyncDataSource().apply {
            tarifario.add(TarifarioItem(id = 1L, name = "Limpieza pin", category = "Energía y Carga", price = 9000.0, updatedAtMillis = 1767000001000L))
        }
        val store = InMemoryCloudSyncStore(
            initialConfig = CloudSyncConfig(
                supabaseUrl = CloudSyncDefaults.DEFAULT_SUPABASE_URL,
                supabaseAnonKey = "sb_publishable_tarifario_key",
                tallerId = "taller_tar"
            ),
            initialTesterBeta = true
        )
        val manager = SupabaseSyncManager(
            store = store,
            client = SupabaseSyncClient(client = mockHttp),
            localData = localData
        )

        val syncRes = manager.syncAll(requireVipForSync = true)
        assertTrue(syncRes is CloudSyncUiState.Success)
        assertTrue(localData.tarifario.any { it.name == "Cambio de módulo OLED" && it.price == 52000.0 })
        assertTrue(capturedRequests.any { it.first == "POST /rest/v1/tarifario" })
        capturedRequests.forEach { (endpoint, apiKey, auth) ->
            assertEquals("Expected fixed apikey on $endpoint", "sb_publishable_tarifario_key", apiKey)
            assertEquals("Expected fixed Bearer Anon Key on $endpoint", "Bearer sb_publishable_tarifario_key", auth)
        }
    }

    @Test
    fun budgetCalculator_computesAllPresetsInstallmentsCustomRatesAndWhatsAppQuote() {
        assertEquals(6, BudgetCalculator.defaultPresets.size)

        val cash = BudgetCalculator.calculate(
            partCost = 20000.0,
            laborCost = 15000.0,
            method = BudgetCalculator.defaultPresets[0]
        )
        assertEquals(35000.0, cash.totalToCharge, 0.001)
        assertEquals(35000.0, cash.installmentAmount, 0.001)
        assertEquals(0.0, cash.estimatedFeeAmount, 0.001)
        assertEquals(15000.0, cash.netWorkshopProfit, 0.001)

        // 6 cuotas at 30%: net = 35000 -> total = 35000 / 0.70 = 50000 -> 6 installments of 8333.33
        val sixInstallments = BudgetCalculator.calculate(
            partCost = 20000.0,
            laborCost = 15000.0,
            method = BudgetCalculator.defaultPresets[4]
        )
        assertEquals(50000.0, sixInstallments.totalToCharge, 0.001)
        assertEquals(8333.33, sixInstallments.installmentAmount, 0.01)
        assertEquals(15000.0, sixInstallments.estimatedFeeAmount, 0.001)
        assertEquals(15000.0, sixInstallments.netWorkshopProfit, 0.001)

        val clamped = BudgetCalculator.calculate(
            partCost = -500.0,
            laborCost = 10000.0,
            method = PaymentMethodPreset(id = "custom", label = "Test", feePercent = 99.0, installments = 0)
        )
        assertEquals(85.0, clamped.feePercent, 0.001)
        assertEquals(1, clamped.installments)

        val quoteMsg = WhatsAppHelper.buildBudgetQuoteWhatsAppMessage(
            calculation = sixInstallments,
            descriptionHint = "Módulo Samsung A54"
        )
        assertTrue(quoteMsg.contains("Módulo Samsung A54"))
        assertTrue(quoteMsg.contains("6 cuotas de"))
        assertTrue(quoteMsg.contains("50,000.00") || quoteMsg.contains("50.000,00"))
    }

    @Test
    fun orderPublicTrackingFilter_andTrackingLinkHelper_sanitizeDataAndMapAllStatuses() {
        val sampleOrder = RepairOrder(
            id = 42L,
            orderCode = "  ord-tr99  ",
            createdAtMillis = 1764800000000L,
            clientName = "Carlos Privado",
            clientPhone = "5491199998888",
            deviceModel = "iPhone 14 Pro",
            reportedIssue = "Cambio de módulo",
            estimatedDeliveryMillis = 1764900000000L,
            estimatedBudget = 120000.0,
            internalPartCost = 65000.0,
            receptionCheck = emptyMap(),
            status = OrderStatus.ESPERANDO_REPUESTO,
            repairNotes = "Nota interna secreta: placa con sulfato",
            updatedAtMillis = 1764805000000L,
            unlockPinOrPassword = "PIN-SECRETO-9988",
            unlockPattern = listOf(0, 1, 2),
            paymentStatus = PaymentStatus.SENADO,
            advancePaymentAmount = 30000.0,
            clientSignatureBase64 = "ZmFrZV9zaWduYXR1cmU="
        )

        val publicInfo = OrderPublicTrackingFilter.filter(sampleOrder)
        assertEquals("ORD-TR99", publicInfo.orderCode)
        assertEquals("iPhone 14 Pro", publicInfo.deviceModel)
        assertEquals("Cambio de módulo", publicInfo.reportedIssue)
        assertEquals(PublicTrackingStage.EN_REPARACION, publicInfo.activeStage)
        assertEquals(3, publicInfo.stageStepNumber)
        assertTrue(publicInfo.isWaitingSparePart)
        assertEquals(90000.0, publicInfo.remainingBalance, 0.001)
        assertFalse(publicInfo.toString().contains("Carlos Privado"))
        assertFalse(publicInfo.toString().contains("5491199998888"))
        assertFalse(publicInfo.toString().contains("Nota interna secreta"))
        assertFalse(publicInfo.toString().contains("PIN-SECRETO-9988"))
        assertFalse(publicInfo.toString().contains("65000"))
        assertFalse(publicInfo.toString().contains("ZmFrZV9zaWduYXR1cmU="))

        assertEquals(1, OrderPublicTrackingFilter.resolveStage(OrderStatus.RECIBIDO).stepIndex)
        assertEquals(2, OrderPublicTrackingFilter.resolveStage(OrderStatus.EN_DIAGNOSTICO).stepIndex)
        assertEquals(3, OrderPublicTrackingFilter.resolveStage(OrderStatus.ESPERANDO_REPUESTO).stepIndex)
        assertEquals(3, OrderPublicTrackingFilter.resolveStage(OrderStatus.EN_REPARACION).stepIndex)
        assertEquals(4, OrderPublicTrackingFilter.resolveStage(OrderStatus.LISTO_PARA_ENTREGAR).stepIndex)
        assertEquals(5, OrderPublicTrackingFilter.resolveStage(OrderStatus.ENTREGADO).stepIndex)

        val url = TrackingLinkHelper.buildTrackingUrl(" ord-tr99 ")
        assertEquals("https://zerodxd5.github.io/Taller-Fix/?orden=ORD-TR99", url)
        val waMsg = WhatsAppHelper.buildTrackingLinkMessage(sampleOrder.copy(orderCode = "ORD-TR99"), url)
        assertTrue(waMsg.contains("Carlos Privado"))
        assertTrue(waMsg.contains(url))
    }

    @Test
    fun signatureRoundTrip_andSupabasePublicOrderFetch_preserveSignatureAndSendFixedAnonKey() = runBlocking {
        val sampleSig = "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mNk+A8AAQUBAScY42YAAAAASUVORK5CYII="
        val order = RepairOrder(
            id = 77L,
            orderCode = "ORD-SIG1",
            createdAtMillis = 1764800000000L,
            clientName = "Lucía",
            clientPhone = "5491122223333",
            deviceModel = "Moto G84",
            reportedIssue = "Pin de carga",
            estimatedDeliveryMillis = 1764900000000L,
            estimatedBudget = 35000.0,
            internalPartCost = 8000.0,
            receptionCheck = emptyMap(),
            status = OrderStatus.ENTREGADO,
            repairNotes = "Listo",
            updatedAtMillis = 1764810000000L,
            deliveredAtMillis = 1764810000000L,
            clientSignatureBase64 = sampleSig
        )

        // Backup round-trip preserves clientSignatureBase64
        val backupJson = BackupManager.serializeOrdersToJson(orders = listOf(order), spareParts = emptyList())
        val parsedBackup = BackupManager.parseBackupFromJson(backupJson).getOrThrow()
        assertEquals(sampleSig, parsedBackup.orders.first().clientSignatureBase64)

        // DTO round-trip preserves firma_base64 <-> clientSignatureBase64
        val dto = order.toRemoteDto(tallerId = "mi_taller", userId = "uid-sig")
        assertEquals(sampleSig, dto.firmaBase64)
        val domainOrder = dto.toDomain()
        assertEquals(sampleSig, domainOrder.clientSignatureBase64)

        // SupabaseSyncClient public order lookup + 400 retry stripping firma_base64
        val capturedCalls = mutableListOf<Triple<String, String?, String?>>()
        var postAttempt = 0
        val mockHttp = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val req = chain.request()
                capturedCalls.add(
                    Triple(
                        "${req.method} ${req.url.encodedPath}?${req.url.encodedQuery.orEmpty()}",
                        req.header("apikey"),
                        req.header("Authorization")
                    )
                )
                if (req.method == "POST" && req.url.encodedPath.endsWith("/ordenes")) {
                    postAttempt += 1
                    val (code, body) = if (postAttempt == 1) {
                        400 to """{"code":"PGRST204","message":"Could not find the 'firma_base64' column of 'ordenes'"}"""
                    } else {
                        201 to "[]"
                    }
                    Response.Builder()
                        .request(req)
                        .protocol(Protocol.HTTP_1_1)
                        .code(code)
                        .message("Resp")
                        .body(body.toResponseBody("application/json".toMediaType()))
                        .build()
                } else {
                    val body = """
                        [{
                          "id":"mi_taller__ORD-SIG1",
                          "taller_id":"mi_taller",
                          "order_code":"ORD-SIG1",
                          "device_model":"Moto G84",
                          "reported_issue":"Pin de carga",
                          "estimated_budget":35000.0,
                          "status":"ENTREGADO",
                          "payment_status":"PENDIENTE",
                          "firma_base64":"$sampleSig",
                          "eliminado":false
                        }]
                    """.trimIndent()
                    Response.Builder()
                        .request(req)
                        .protocol(Protocol.HTTP_1_1)
                        .code(200)
                        .message("OK")
                        .body(body.toResponseBody("application/json".toMediaType()))
                        .build()
                }
            }
            .build()

        val client = SupabaseSyncClient(client = mockHttp)
        val cfg = CloudSyncConfig(
            supabaseUrl = CloudSyncDefaults.DEFAULT_SUPABASE_URL,
            supabaseAnonKey = "sb_publishable_sig_key",
            tallerId = "mi_taller"
        )

        val upsertRes = client.upsertOrders(cfg, listOf(dto), accessToken = "ignored_token")
        assertTrue(upsertRes is SupabaseResult.Success)
        assertEquals(2, postAttempt)

        val publicFetchRes = client.fetchPublicOrderByCode(cfg, " ord-sig1 ")
        assertTrue(publicFetchRes is SupabaseResult.Success)
        val fetched = (publicFetchRes as SupabaseResult.Success).data
        assertNotNull(fetched)
        assertEquals("ORD-SIG1", fetched!!.orderCode)
        assertEquals(sampleSig, fetched.firmaBase64)

        assertTrue(capturedCalls.last().first.contains("order_code=eq.ORD-SIG1"))
        assertTrue(capturedCalls.last().first.contains("eliminado=eq.false"))
        capturedCalls.forEach { (url, apiKey, auth) ->
            assertEquals("Fixed apikey required on $url", "sb_publishable_sig_key", apiKey)
            assertEquals("Fixed Bearer Anon Key required on $url", "Bearer sb_publishable_sig_key", auth)
        }
    }

    @Test
    fun guidedTourCatalog_andChangelog160_coverAllAppAndWhatsNewSpotlightSteps() {
        val fullSteps = GuidedTourCatalog.fullTourSteps
        assertEquals(14, fullSteps.size)
        assertEquals(14, fullSteps.map { it.id }.distinct().size)
        assertEquals(SpotlightTargetId.entries.size, fullSteps.map { it.spotlightTarget }.distinct().size)
        fullSteps.forEach { step ->
            assertTrue(step.badge.isNotBlank())
            assertTrue(step.title.isNotBlank())
            assertTrue(step.description.isNotBlank())
        }
        val joinedTitles = fullSteps.joinToString(" ") { it.title }
        assertTrue(joinedTitles.contains("Orden"))
        assertTrue(joinedTitles.contains("WhatsApp"))
        assertTrue(joinedTitles.contains("Cuotas"))
        assertTrue(joinedTitles.contains("Firma"))
        assertTrue(joinedTitles.contains("Seguimiento Público"))
        assertTrue(joinedTitles.contains("Stock"))
        assertTrue(joinedTitles.contains("Tarifario"))
        assertTrue(joinedTitles.contains("Hardware"))
        assertTrue(joinedTitles.contains("Códigos Secretos e IMEI"))
        assertTrue(joinedTitles.contains("Identificador de Modelo"))
        assertTrue(joinedTitles.contains("Asistente Técnico IA"))
        assertTrue(joinedTitles.contains("Caja"))
        assertTrue(joinedTitles.contains("Nube"))
        assertTrue(joinedTitles.contains("Ajustes"))

        val whatsNewSteps = GuidedTourCatalog.whatsNewTourSteps
        assertEquals(8, whatsNewSteps.size)
        assertTrue(whatsNewSteps.any { it.title.contains("Asistente Técnico IA") })
        assertTrue(whatsNewSteps.any { it.title.contains("Identificador de Modelo") })
        assertTrue(whatsNewSteps.any { it.title.contains("Códigos Secretos e IMEI") })
        whatsNewSteps.forEach { step ->
            assertTrue(step.badge.isNotBlank())
            assertTrue(step.title.isNotBlank())
            assertTrue(step.description.isNotBlank())
        }

        val notes160 = WorkshopChangelog.resolveNotesForVersion("v1.6.0")
        assertEquals("1.6.0", notes160.version)
        assertTrue(notes160.fixes.isNotEmpty())
        assertTrue(notes160.features.any { it.contains("Spotlight") })
        assertTrue(notes160.features.any { it.contains("Seguimiento Público") })
        assertTrue(notes160.features.any { it.contains("Firma Digital") })
        assertTrue(notes160.features.any { it.contains("Calculadora") })
        assertTrue(notes160.locationChanges.isNotEmpty())
        assertTrue(notes160.tourSteps.all { it.spotlightTarget != null })

        val notes170 = WorkshopChangelog.resolveNotesForVersion("v1.7.0")
        assertEquals("1.7.0", notes170.version)
        assertTrue(notes170.features.any { it.contains("Códigos Secretos") })
        assertTrue(notes170.features.any { it.contains("Luhn") })
        assertTrue(notes170.features.any { it.contains("ENACOM") })
        assertTrue(notes170.locationChanges.isNotEmpty())
        assertTrue(notes170.tourSteps.all { it.spotlightTarget != null })

        val notes180 = WorkshopChangelog.resolveNotesForVersion("v1.8.0")
        assertEquals("1.8.0", notes180.version)
        assertTrue(notes180.features.any { it.contains("Gemini") })
        assertTrue(notes180.features.any { it.contains("4G vs 5G") })
        assertTrue(notes180.locationChanges.isNotEmpty())
        assertTrue(notes180.tourSteps.isNotEmpty())
        assertTrue(notes180.tourSteps.all { it.spotlightTarget != null })

        val notes190 = WorkshopChangelog.resolveNotesForVersion("v1.9.0")
        assertEquals("1.9.0", notes190.version)
        assertTrue(notes190.features.any { it.contains("MediaPipe") })
        assertTrue(notes190.features.any { it.contains("Ollama") })
        assertTrue(notes190.locationChanges.isNotEmpty())
        assertTrue(notes190.tourSteps.any { it.spotlightTarget == SpotlightTargetId.DIAGNOSTIC_AI_ASSISTANT_SECTION })
    }

    @Test
    fun imeiValidator_luhnCheck_acceptsValidImeisAndRejectsInvalidChecksumsAndLengths() {
        assertEquals("https://www.enacom.gob.ar/imei", ImeiValidator.ENACOM_OFFICIAL_URL)

        // Known valid 15-digit IMEIs (Luhn checksum passes)
        val valid1 = ImeiValidator.validate("356938035643809")
        assertTrue(valid1.isValid)
        assertEquals(ImeiValidationStatus.VALID, valid1.status)
        assertEquals(9, valid1.expectedCheckDigit)
        assertEquals("35693803", valid1.tacPrefix)

        val validFormatted = ImeiValidator.validate("490154-203237-518")
        assertTrue(validFormatted.isValid)
        assertEquals("490154203237518", validFormatted.sanitizedDigits)

        // Invalid Luhn check digit (ends in 0 instead of 9)
        val invalidChecksum = ImeiValidator.validate("356938035643800")
        assertFalse(invalidChecksum.isValid)
        assertEquals(ImeiValidationStatus.INVALID_CHECKSUM, invalidChecksum.status)
        assertEquals(9, invalidChecksum.expectedCheckDigit)

        // Incomplete, empty, and overly long inputs
        assertEquals(ImeiValidationStatus.EMPTY, ImeiValidator.validate("   ").status)
        val incomplete = ImeiValidator.validate("35693803")
        assertFalse(incomplete.isValid)
        assertEquals(ImeiValidationStatus.INCOMPLETE, incomplete.status)
        val tooLong = ImeiValidator.validate("3569380356438091")
        assertFalse(tooLong.isValid)
        assertEquals(ImeiValidationStatus.TOO_LONG, tooLong.status)

        // Extract 15-digit IMEI from existing order text
        val extracted = ImeiValidator.extractImeisFromText(
            "Samsung A54 · IMEI: 356938035643809 · Tel 1155667788 · 490154203237518"
        )
        assertEquals(listOf("356938035643809", "490154203237518"), extracted)
    }

    @Test
    fun secretCodeSearchHelper_filtersByBrandAndKeywordsAcrossCatalog() {
        // All 5 required brands present
        val presentBrands = SecretWorkshopCodeCatalog.entries.map { it.brand }.toSet()
        assertEquals(SecretCodeBrand.entries.toSet(), presentBrands)

        // Filter by Samsung returns only Samsung items including *#0*#
        val samsungCodes = SecretCodeSearchHelper.filter(query = "", brandFilter = SecretCodeBrand.SAMSUNG)
        assertTrue(samsungCodes.isNotEmpty())
        assertTrue(samsungCodes.all { it.brand == SecretCodeBrand.SAMSUNG })
        assertTrue(samsungCodes.any { it.code == "*#0*#" })

        // Keyword searches (accent-insensitive)
        val hwCodes = SecretCodeSearchHelper.filter("test hardware")
        assertTrue(hwCodes.any { it.code == "*#0*#" })
        assertTrue(hwCodes.any { it.code == "*#*#2486#*#*" })
        assertTrue(hwCodes.any { it.code == "*#*#64663#*#*" })

        val imeiCodes = SecretCodeSearchHelper.filter("IMEI")
        assertTrue(imeiCodes.any { it.code == "*#06#" })

        val batteryCodes = SecretCodeSearchHelper.filter("bateria")
        assertTrue(batteryCodes.any { it.code == "*#0228#" })
        assertTrue(batteryCodes.any { it.code == "*#*#6485#*#*" })

        val swCodes = SecretCodeSearchHelper.filter("version software")
        assertTrue(swCodes.any { it.code == "*#1234#" })
        assertTrue(swCodes.any { it.code == "*#0000#" })

        val engineerCodes = SecretCodeSearchHelper.filter("menu ingeniero")
        assertTrue(engineerCodes.any { it.code == "*#*#3646633#*#*" })
        assertTrue(engineerCodes.any { it.code == "*3001#12345#*" })

        // Destructive reset codes are explicitly flagged
        val destructive = SecretWorkshopCodeCatalog.entries.filter { it.risk == SecretCodeRisk.WARNING_DATA_RESET }
        assertTrue(destructive.isNotEmpty())
        assertTrue(destructive.all { it.risk.isDestructive })
    }

    @Test
    fun modelTechnicalSearch_normalizesHyphensAndDifferentiates4GAnd5G() {
        val presentBrands = ModelTechnicalCatalog.entries.map { it.brand }.toSet()
        assertEquals(ModelTechnicalBrand.entries.toSet(), presentBrands)

        assertEquals("SMA145M", ModelTechnicalSearchHelper.normalizeCode(" sm-a145m "))
        assertEquals("XT2343", ModelTechnicalSearchHelper.normalizeCode("xt 2343"))

        // Flexible query without hyphen/prefix matches Samsung A14 (4G), distinct from A14 (5G)
        val a145Matches = ModelTechnicalSearchHelper.search("sma145")
        assertTrue(a145Matches.any { it.technicalCode == "SM-A145M" && it.commercialName == "Samsung Galaxy A14 (4G)" })
        val a146Matches = ModelTechnicalSearchHelper.search("SM-A146M")
        assertTrue(a146Matches.any { it.technicalCode == "SM-A146M" && it.commercialName == "Samsung Galaxy A14 (5G)" })

        // Motorola, Xiaomi/Redmi/POCO, iPhone lookups & brand filter
        val motoMatches = ModelTechnicalSearchHelper.search("xt2343", ModelTechnicalBrand.MOTOROLA)
        assertTrue(motoMatches.any { it.commercialName.contains("Moto G54") })

        val xiaomiMatches = ModelTechnicalSearchHelper.search("23129raa4g", ModelTechnicalBrand.XIAOMI)
        assertTrue(xiaomiMatches.any { it.commercialName.contains("Redmi Note 13 (4G)") })

        val iphoneMatches = ModelTechnicalSearchHelper.search("a2633", ModelTechnicalBrand.IPHONE)
        assertTrue(iphoneMatches.any { it.commercialName.contains("iPhone 13") })

        // Cross-brand filter excludes other brands
        assertTrue(ModelTechnicalSearchHelper.search("SM-A145M", ModelTechnicalBrand.MOTOROLA).isEmpty())

        // Suffix variant code matching (XT2235-2 -> XT2235) and newer Samsung S23 FE / A36 / A56
        val motoSuffix = ModelTechnicalSearchHelper.search("XT2235-2")
        assertTrue(motoSuffix.any { it.technicalCode == "XT2235" && it.commercialName == "Moto G32" })

        val s23Fe = ModelTechnicalSearchHelper.search("SM-S711B")
        assertTrue(s23Fe.any { it.commercialName == "Samsung Galaxy S23 FE (5G)" && it.cameraLayout == CameraBackLayout.TRIPLE_VERTICAL_LOOSE })

        val a36 = ModelTechnicalSearchHelper.search("SM-A366E")
        assertTrue(a36.any { it.commercialName == "Samsung Galaxy A36 (5G)" && it.cameraLayout == CameraBackLayout.TRIPLE_VERTICAL_ISLAND })

        val a56 = ModelTechnicalSearchHelper.search("SM-A566E")
        assertTrue(a56.any { it.commercialName == "Samsung Galaxy A56 (5G)" && it.fingerprintLocation == FingerprintLocation.IN_DISPLAY })

        // Visual specs, connector types and real photo search URLs are populated for every entry
        assertTrue(ModelTechnicalCatalog.entries.all {
            it.screenInches.isNotBlank() &&
                it.networkVariants.isNotBlank() &&
                it.cameraCountLabel.isNotBlank() &&
                it.realPhotoSearchUrl().startsWith("https://www.google.com/search?tbm=isch&q=")
        })
        val iphone15 = ModelTechnicalSearchHelper.search("A3090").first()
        assertEquals(UsbConnectorType.USB_C, iphone15.connectorType)
        assertEquals(CameraBackLayout.DUAL_DIAGONAL_ISLAND, iphone15.cameraLayout)
    }

    @Test
    fun geminiModelPhotoParser_extractsTop3CandidatesFromMarkdownFencedOrRawJson() {
        val fencedResponse = """
            ```json
            {
              "candidates": [
                {
                  "brand": "Samsung",
                  "commercialName": "Samsung Galaxy A14 (4G)",
                  "technicalCode": "SM-A145M",
                  "confidence": "Alta",
                  "visualCues": "3 lentes verticales sin isla y lector lateral"
                },
                {
                  "brand": "Samsung",
                  "commercialName": "Samsung Galaxy A14 (5G)",
                  "technicalCode": "SM-A146M",
                  "confidence": "Media",
                  "visualCues": "Mismo módulo trasero, verificar etiqueta SM-A146M"
                },
                {
                  "brand": "Samsung",
                  "commercialName": "Samsung Galaxy A04s",
                  "technicalCode": "SM-A047M",
                  "confidence": "Baja",
                  "visualCues": "Triple cámara sin borde de isla"
                },
                {
                  "brand": "Samsung",
                  "commercialName": "Modelo Extra 4",
                  "technicalCode": "SM-X000",
                  "confidence": "Baja",
                  "visualCues": "Debe ignorarse al limitar a 3"
                }
              ]
            }
            ```
        """.trimIndent()

        val parsedFenced = GeminiModelPhotoParser.parseCandidatesJson(fencedResponse)
        assertEquals(3, parsedFenced.size)
        assertEquals("Samsung Galaxy A14 (4G)", parsedFenced[0].commercialName)
        assertEquals("SM-A145M", parsedFenced[0].technicalCode)
        assertEquals("Alta", parsedFenced[0].confidence)

        val rawArrayResponse = """
            [
              {"brand":"Motorola","commercialName":"Moto G54 5G","technicalCode":"XT2343","confidence":"Alta","visualCues":"Isla rectangular con 2 lentes y OIS"},
              {"brand":"","commercialName":"   ","technicalCode":"","confidence":"","visualCues":""}
            ]
        """.trimIndent()

        val parsedArray = GeminiModelPhotoParser.parseCandidatesJson(rawArrayResponse)
        assertEquals(1, parsedArray.size)
        assertEquals("Motorola", parsedArray[0].brand)
        assertEquals("Moto G54 5G", parsedArray[0].commercialName)
        assertEquals("XT2343", parsedArray[0].technicalCode)
    }

    @Test
    fun geminiModelDiscovery_filtersAndOrdersActiveVisionModelsWithout404() = runBlocking {
        assertEquals(
            "https://generativelanguage.googleapis.com/v1beta/models?key=AIzaTest",
            GeminiModelDiscoveryHelper.buildListModelsUrl(" AIzaTest ")
        )

        val rawListJson = """
            {
              "models": [
                {"name": "models/text-embedding-004", "supportedGenerationMethods": ["embedContent"]},
                {"name": "models/imagen-3.0-generate-002", "supportedGenerationMethods": ["generateContent"]},
                {"name": "models/gemini-1.0-pro", "supportedGenerationMethods": ["generateContent"]},
                {"name": "models/gemini-2.5-flash-preview-tts", "supportedGenerationMethods": ["generateContent"]},
                {"name": "models/gemini-2.0-flash", "supportedGenerationMethods": ["generateContent"]},
                {"name": "models/gemini-2.5-flash-lite", "supportedGenerationMethods": ["generateContent"]},
                {"name": "models/gemini-2.5-flash", "supportedGenerationMethods": ["generateContent"]},
                {"name": "models/gemini-1.5-flash", "supportedGenerationMethods": ["generateContent"]}
              ]
            }
        """.trimIndent()

        val ordered = GeminiModelDiscoveryHelper.selectOrderedVisionModels(rawListJson)
        assertEquals(
            listOf(
                "gemini-2.5-flash",
                "gemini-2.5-flash-lite",
                "gemini-2.0-flash",
                "gemini-1.5-flash"
            ),
            ordered
        )
        assertEquals("gemini-2.5-flash", GeminiModelDiscoveryHelper.pickBestVisionModel(rawListJson))

        // When only gemini-2.0-flash is active for the key, auto-discovery picks it directly without hitting 404
        val calledRequests = mutableListOf<String>()
        val mockHttp = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val req = chain.request()
                val fullUrl = req.url.toString()
                calledRequests.add("${req.method} $fullUrl")
                val (code, body) = when {
                    req.method == "GET" && fullUrl.contains("/v1beta/models?key=AIzaTest") -> {
                        200 to """
                            {
                              "models": [
                                {"name": "models/embedding-001", "supportedGenerationMethods": ["embedContent"]},
                                {"name": "models/gemini-2.0-flash", "supportedGenerationMethods": ["generateContent"]},
                                {"name": "models/gemini-1.5-flash", "supportedGenerationMethods": ["generateContent"]}
                              ]
                            }
                        """.trimIndent()
                    }
                    req.method == "POST" && fullUrl.contains("models/gemini-2.0-flash:generateContent?key=AIzaTest") -> {
                        200 to """
                            {
                              "candidates": [
                                {
                                  "content": {
                                    "parts": [
                                      {
                                        "text": "{\"candidates\":[{\"brand\":\"Samsung\",\"commercialName\":\"Samsung Galaxy A54 (5G)\",\"technicalCode\":\"SM-A546E\",\"confidence\":\"Alta\",\"visualCues\":\"3 lentes verticales grandes sin isla\"}]}"
                                      }
                                    ]
                                  }
                                }
                              ]
                            }
                        """.trimIndent()
                    }
                    req.method == "GET" && fullUrl.contains("/v1beta/models?key=AIzaBad") -> {
                        401 to """{"error":{"code":401,"message":"API key invalid"}}"""
                    }
                    else -> 404 to """{"error":{"code":404,"message":"Model not found"}}"""
                }
                Response.Builder()
                    .request(req)
                    .protocol(Protocol.HTTP_1_1)
                    .code(code)
                    .message("Resp")
                    .body(body.toResponseBody("application/json".toMediaType()))
                    .build()
            }
            .build()

        val client = GeminiPhotoIdentifierClient(client = mockHttp)
        val discoveryResult = client.identifyFromBase64Jpeg(
            base64Jpeg = "ZmFrZV9qcGVn",
            apiKey = "AIzaTest"
        )
        assertTrue(discoveryResult is GeminiPhotoIdentifyResult.Success)
        val candidates = (discoveryResult as GeminiPhotoIdentifyResult.Success).candidates
        assertEquals(1, candidates.size)
        assertEquals("Samsung Galaxy A54 (5G)", candidates[0].commercialName)
        assertEquals("SM-A546E", candidates[0].technicalCode)
        assertEquals(2, calledRequests.size)
        assertTrue(calledRequests[0].startsWith("GET https://generativelanguage.googleapis.com/v1beta/models?key=AIzaTest"))
        assertTrue(calledRequests[1].startsWith("POST https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key=AIzaTest"))

        // Auth error (401) during model discovery fails immediately without making a generateContent POST
        calledRequests.clear()
        val authErrResult = client.identifyFromBase64Jpeg(
            base64Jpeg = "ZmFrZV9qcGVn",
            apiKey = "AIzaBad"
        )
        assertTrue(authErrResult is GeminiPhotoIdentifyResult.Failure)
        assertTrue((authErrResult as GeminiPhotoIdentifyResult.Failure).isAuthOrKeyError)
        assertEquals(1, calledRequests.size)
        assertTrue(calledRequests[0].startsWith("GET "))
    }

    @Test
    fun workshopAiPromptBuilder_buildsTechnicalPromptAndFallbackWhatsAppQuote() {
        assertTrue(OfflineModelCatalog.isSupportedModelFileName("Qwen2.5-0.5B.task"))
        assertTrue(OfflineModelCatalog.isSupportedModelFileName("gemma-2b-it-gpu-int4.BIN"))
        assertFalse(OfflineModelCatalog.isSupportedModelFileName("model.gguf"))

        val prompt = WorkshopAiPromptBuilder.buildDiagnosticChatPrompt(
            question = "Consumo de 0.08A al presionar power",
            deviceModel = "Samsung A54",
            reportedIssue = "No enciende",
            history = listOf(
                AiChatMessage(id = "1", role = AiChatRole.USER, text = "Revisé VBUS y marca 5V")
            )
        )
        assertTrue(prompt.contains("Samsung A54"))
        assertTrue(prompt.contains("No enciende"))
        assertTrue(prompt.contains("Revisé VBUS y marca 5V"))
        assertTrue(prompt.contains("Consumo de 0.08A"))

        val waFallback = WorkshopAiPromptBuilder.buildFallbackWhatsAppQuote(
            WhatsAppQuoteDraftInput(
                clientName = "Carlos",
                deviceModel = "Moto G54",
                repairOrFault = "Cambio de módulo",
                sparePartName = "Módulo Original",
                priceText = "65000",
                estimatedDelay = "24 hs",
                warrantyText = "30 días de garantía"
            )
        )
        assertTrue(waFallback.contains("¡Hola Carlos!"))
        assertTrue(waFallback.contains("Moto G54"))
        assertTrue(waFallback.contains("Módulo Original"))
        assertTrue(waFallback.contains("$65000"))
        assertTrue(waFallback.contains("24 hs"))
    }

    @Test
    fun ollamaClient_fetchesTagsAndChatsWith404GenerateFallback() = runBlocking {
        assertEquals("http://192.168.1.50:11434", OllamaClient.normalizeBaseUrl("192.168.1.50:11434/"))
        assertEquals(OfflineModelCatalog.DEFAULT_OLLAMA_URL, OllamaClient.normalizeBaseUrl("   "))

        val requestsSeen = mutableListOf<String>()
        val mockHttp = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val req = chain.request()
                val path = req.url.encodedPath
                requestsSeen.add("${req.method} $path")
                val (code, body) = when {
                    req.method == "GET" && path == "/api/tags" -> {
                        200 to """{"models":[{"name":"qwen2.5:3b","size":1900000000},{"name":"llama3.2:latest","size":2000000000}]}"""
                    }
                    req.method == "POST" && path == "/api/chat" -> {
                        404 to """{"error":"not found"}"""
                    }
                    req.method == "POST" && path == "/api/generate" -> {
                        200 to """{"response":"Medir caída de tensión en línea VBAT con multímetro en escala de diodo."}"""
                    }
                    else -> 500 to """{"error":"unexpected"}"""
                }
                Response.Builder()
                    .request(req)
                    .protocol(Protocol.HTTP_1_1)
                    .code(code)
                    .message("Resp")
                    .body(body.toResponseBody("application/json".toMediaType()))
                    .build()
            }
            .build()

        val ollama = OllamaClient(client = mockHttp)
        val tagsRes = ollama.fetchInstalledModels("192.168.1.50:11434")
        assertTrue(tagsRes is OllamaTagsResult.Success)
        assertEquals(listOf("qwen2.5:3b", "llama3.2:latest"), (tagsRes as OllamaTagsResult.Success).models)

        val chatRes = ollama.generateChat(
            baseUrl = "http://192.168.1.50:11434",
            model = "qwen2.5:3b",
            systemPrompt = "Eres técnico.",
            messages = listOf(OllamaChatMessageDto(role = "user", content = "Corto VBAT"))
        )
        assertTrue(chatRes is OllamaChatResult.Success)
        assertTrue((chatRes as OllamaChatResult.Success).text.contains("escala de diodo"))
        assertEquals(listOf("GET /api/tags", "POST /api/chat", "POST /api/generate"), requestsSeen)
    }

    @Test
    fun multiEngineAiService_routesAcrossOfflineOllamaAndGeminiModes() = runBlocking {
        val fakeOfflineEngine = object : LocalOfflineLlmEngine {
            override suspend fun generate(modelPath: String, prompt: String): Result<String> {
                return if (modelPath == "/tmp/qwen.task") {
                    Result.success("OFFLINE_OK: Revisar diodo y bobina de backlight.")
                } else {
                    Result.failure(IllegalStateException("Modelo no encontrado"))
                }
            }

            override fun close() = Unit
        }

        val mockHttp = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val req = chain.request()
                val fullUrl = req.url.toString()
                val (code, body) = when {
                    fullUrl.endsWith("/api/chat") -> {
                        200 to """{"message":{"role":"assistant","content":"OLLAMA_OK: Medir 5V en VBUS."}}"""
                    }
                    req.method == "GET" && fullUrl.contains("/v1beta/models?key=AIzaMulti") -> {
                        200 to """{"models":[{"name":"models/gemini-2.5-flash","supportedGenerationMethods":["generateContent"]}]}"""
                    }
                    req.method == "POST" && fullUrl.contains("gemini-2.5-flash:generateContent?key=AIzaMulti") -> {
                        200 to """{"candidates":[{"content":{"parts":[{"text":"GEMINI_OK: Presupuesto redactado."}]}}]}"""
                    }
                    else -> 404 to """{"error":{"message":"not found"}}"""
                }
                Response.Builder()
                    .request(req)
                    .protocol(Protocol.HTTP_1_1)
                    .code(code)
                    .message("OK")
                    .body(body.toResponseBody("application/json".toMediaType()))
                    .build()
            }
            .build()

        val service = MultiEngineAiService(
            offlineEngine = fakeOfflineEngine,
            ollamaClient = OllamaClient(client = mockHttp),
            geminiClient = GeminiPhotoIdentifierClient(client = mockHttp)
        )

        val offlineReply = service.generateDiagnosticReply(
            settings = AiEngineSettings(
                mode = AiEngineMode.OFFLINE_LOCAL,
                offlineModelPath = "/tmp/qwen.task",
                offlineModelName = "Qwen 0.5B"
            ),
            question = "Sin backlight"
        )
        assertTrue(offlineReply is MultiEngineAiResult.Success)
        assertTrue((offlineReply as MultiEngineAiResult.Success).text.startsWith("OFFLINE_OK"))
        assertTrue(offlineReply.engineLabel.contains("Qwen 0.5B"))

        val ollamaReply = service.generateDiagnosticReply(
            settings = AiEngineSettings(
                mode = AiEngineMode.OLLAMA_LOCAL,
                ollamaBaseUrl = "http://192.168.1.99:11434",
                ollamaModelName = "llama3.2"
            ),
            question = "No carga"
        )
        assertTrue(ollamaReply is MultiEngineAiResult.Success)
        assertTrue((ollamaReply as MultiEngineAiResult.Success).text.startsWith("OLLAMA_OK"))

        val geminiQuote = service.generateWhatsAppQuote(
            settings = AiEngineSettings(
                mode = AiEngineMode.GEMINI_CLOUD,
                geminiApiKey = "AIzaMulti"
            ),
            input = WhatsAppQuoteDraftInput(clientName = "Ana", deviceModel = "iPhone 13", priceText = "80000")
        )
        assertTrue(geminiQuote is MultiEngineAiResult.Success)
        assertEquals("GEMINI_OK: Presupuesto redactado.", (geminiQuote as MultiEngineAiResult.Success).text)
    }
}
