package com.example.model

import android.os.Build
import com.example.sync.VipPurchaseLinkHelper
import com.example.updater.VersionComparator
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

enum class WhatsNewNavigationTarget {
    ORDERS,
    INVENTORY,
    COMPARATOR,
    DIAGNOSTIC,
    REPORTS,
    SETTINGS_ADMIN,
    SETTINGS_FEEDBACK,
    ACCOUNT_VIP
}

enum class SpotlightTargetId {
    DASHBOARD_NEW_ORDER_FAB,
    DASHBOARD_SEARCH_AND_FILTERS,
    DASHBOARD_BUDGET_CALCULATOR,
    NEW_ORDER_SIGNATURE_CARD,
    ORDER_DETAIL_PUBLIC_TRACKING,
    INVENTORY_ADD_PART_FAB,
    INVENTORY_TARIFARIO_SUBTAB,
    DIAGNOSTIC_HARDWARE_TEST_CARD,
    DIAGNOSTIC_CODES_IMEI_SECTION,
    DIAGNOSTIC_MODEL_IDENTIFIER_SECTION,
    DIAGNOSTIC_AI_ASSISTANT_SECTION,
    REPORTS_CASHFLOW_TAB,
    TOPBAR_ACCOUNT_VIP_PILL,
    TOPBAR_SETTINGS_BUTTON
}

enum class GuidedTourMode(val title: String) {
    FULL_APP("Tour Completo de TallerFix"),
    WHATS_NEW("Recorrido de Novedades")
}

data class SpotlightTourStep(
    val id: String,
    val badge: String,
    val title: String,
    val description: String,
    val screenTarget: WhatsNewNavigationTarget,
    val spotlightTarget: SpotlightTargetId,
    val inventorySubTab: String? = null,
    val diagnosticSubTab: String? = null,
    val reportsSubTab: String? = null,
    val openOrderDetailIfAvailable: Boolean = false,
    val openNewOrderForTour: Boolean = false
)

data class WhatsNewLocationChange(
    val title: String,
    val fromLocation: String,
    val toLocation: String,
    val target: WhatsNewNavigationTarget
)

data class WhatsNewTourStep(
    val badge: String,
    val title: String,
    val description: String,
    val target: WhatsNewNavigationTarget? = null,
    val targetLabel: String = "",
    val spotlightTarget: SpotlightTargetId? = null
)

data class WhatsNewVersionNotes(
    val version: String,
    val headline: String,
    val fixes: List<String>,
    val features: List<String>,
    val locationChanges: List<WhatsNewLocationChange>,
    val tourSteps: List<WhatsNewTourStep>
)

data class ParsedReleaseNotes(
    val fixes: List<String>,
    val features: List<String>,
    val locationChanges: List<WhatsNewLocationChange>
)

object GuidedTourCatalog {
    val fullTourSteps: List<SpotlightTourStep> = listOf(
        SpotlightTourStep(
            id = "full_new_order",
            badge = "1 · Recepción",
            title = "Crear Orden de Reparación",
            description = "Toca \"+ Nueva orden\" para registrar un equipo con código único ORD-XXXX, checklist de recepción, patrón táctil 3x3, fotos y declaración de propiedad.",
            screenTarget = WhatsNewNavigationTarget.ORDERS,
            spotlightTarget = SpotlightTargetId.DASHBOARD_NEW_ORDER_FAB
        ),
        SpotlightTourStep(
            id = "full_status_whatsapp",
            badge = "2 · Seguimiento y Avisos",
            title = "Estados y Avisos por WhatsApp",
            description = "Usa el buscador y los filtros rápidos para encontrar órdenes por cliente, modelo o código. Al abrir una orden puedes cambiar su estado y avisar por WhatsApp en un toque.",
            screenTarget = WhatsNewNavigationTarget.ORDERS,
            spotlightTarget = SpotlightTargetId.DASHBOARD_SEARCH_AND_FILTERS
        ),
        SpotlightTourStep(
            id = "full_budget_calculator",
            badge = "3 · Presupuestos",
            title = "Calculadora de Cuotas y Comisiones",
            description = "Calcula el precio final para Efectivo, Transferencia, Débito, Mercado Pago o 3, 6 y 12 cuotas absorbiendo las comisiones sin perder tu ganancia neta.",
            screenTarget = WhatsNewNavigationTarget.ORDERS,
            spotlightTarget = SpotlightTargetId.DASHBOARD_BUDGET_CALCULATOR
        ),
        SpotlightTourStep(
            id = "full_client_signature",
            badge = "4 · Conformidad PDF",
            title = "Firma Digital del Cliente",
            description = "Al recibir o entregar un equipo, el cliente firma con el dedo sobre la pantalla. La firma se guarda en la nube y sale impresa automáticamente en el comprobante PDF.",
            screenTarget = WhatsNewNavigationTarget.ORDERS,
            spotlightTarget = SpotlightTargetId.NEW_ORDER_SIGNATURE_CARD,
            openNewOrderForTour = true
        ),
        SpotlightTourStep(
            id = "full_public_tracking",
            badge = "5 · Modo Mostrador",
            title = "Seguimiento Público para el Cliente",
            description = "Cada orden genera un link de seguimiento único. Compártelo por WhatsApp para que tu cliente consulte el estado de su reparación sin iniciar sesión ni ver datos internos.",
            screenTarget = WhatsNewNavigationTarget.ORDERS,
            spotlightTarget = SpotlightTargetId.ORDER_DETAIL_PUBLIC_TRACKING,
            openOrderDetailIfAvailable = true
        ),
        SpotlightTourStep(
            id = "full_inventory_stock",
            badge = "6 · Repuestos",
            title = "Control de Stock de Repuestos",
            description = "Carga módulos, baterías y pines con su costo unitario. TallerFix te avisa cuando queda 1 o 0 unidades y descuenta el repuesto al vincularlo a una orden.",
            screenTarget = WhatsNewNavigationTarget.INVENTORY,
            spotlightTarget = SpotlightTargetId.INVENTORY_ADD_PART_FAB,
            inventorySubTab = "STOCK"
        ),
        SpotlightTourStep(
            id = "full_tarifario",
            badge = "7 · Tarifario",
            title = "Tarifario de Precios y Ajuste %",
            description = "Guarda tus precios estándar por reparación y actualízalos todos juntos con un porcentaje masivo cuando cambian los costos de repuestos.",
            screenTarget = WhatsNewNavigationTarget.INVENTORY,
            spotlightTarget = SpotlightTargetId.INVENTORY_TARIFARIO_SUBTAB,
            inventorySubTab = "TARIFARIO"
        ),
        SpotlightTourStep(
            id = "full_hardware_test",
            badge = "8 · Diagnóstico",
            title = "Test de Hardware y Guías Técnicas",
            description = "Prueba pantalla, táctil, vibración, parlantes y micrófono en el mostrador con el Test de Hardware integrado, además de consultar guías offline paso a paso.",
            screenTarget = WhatsNewNavigationTarget.DIAGNOSTIC,
            spotlightTarget = SpotlightTargetId.DIAGNOSTIC_HARDWARE_TEST_CARD,
            diagnosticSubTab = "GUIDES"
        ),
        SpotlightTourStep(
            id = "full_codes_imei",
            badge = "9 · Códigos e IMEI",
            title = "Códigos Secretos e IMEI (ENACOM)",
            description = "Busca códigos de test hardware, batería o menú ingeniero por marca (Samsung, Motorola, Xiaomi, iPhone) para copiar o marcar directo, y valida IMEI de 15 dígitos con Luhn antes de consultar en ENACOM.",
            screenTarget = WhatsNewNavigationTarget.DIAGNOSTIC,
            spotlightTarget = SpotlightTargetId.DIAGNOSTIC_CODES_IMEI_SECTION,
            diagnosticSubTab = "CODES_IMEI"
        ),
        SpotlightTourStep(
            id = "full_model_identifier",
            badge = "10 · Identificador",
            title = "Identificador de Modelo (Código y Foto IA)",
            description = "Busca modelos exactos por código técnico de tapa o bandeja SIM (SM-A145M, XT2343, 23129, A2633) diferenciando 4G vs 5G, o saca una foto con Gemini IA cuando no tiene etiqueta.",
            screenTarget = WhatsNewNavigationTarget.DIAGNOSTIC,
            spotlightTarget = SpotlightTargetId.DIAGNOSTIC_MODEL_IDENTIFIER_SECTION,
            diagnosticSubTab = "MODEL_IDENTIFIER"
        ),
        SpotlightTourStep(
            id = "full_ai_assistant",
            badge = "11 · Asistente IA",
            title = "Asistente Técnico IA (Offline / Ollama)",
            description = "Consulta fallas de hardware o microelectrónica y redacta presupuestos listos para WhatsApp usando IA Offline en el celular (MediaPipe), Ollama en tu PC por Wi-Fi o Gemini Nube.",
            screenTarget = WhatsNewNavigationTarget.DIAGNOSTIC,
            spotlightTarget = SpotlightTargetId.DIAGNOSTIC_AI_ASSISTANT_SECTION,
            diagnosticSubTab = "AI_ASSISTANT"
        ),
        SpotlightTourStep(
            id = "full_cashflow_reports",
            badge = "12 · Finanzas",
            title = "Caja, Gastos y Reportes",
            description = "Registra ingresos extra y gastos del taller en Caja y Gastos para ver tu saldo real, y revisa estadísticas mensuales Top 5 y reportes PDF en Reportes.",
            screenTarget = WhatsNewNavigationTarget.REPORTS,
            spotlightTarget = SpotlightTargetId.REPORTS_CASHFLOW_TAB,
            reportsSubTab = "CASHFLOW"
        ),
        SpotlightTourStep(
            id = "full_cloud_vip",
            badge = "13 · Nube y VIP",
            title = "Respaldo en la Nube y Prueba VIP",
            description = "Desde aquí creas tu cuenta TallerFix para sincronizar órdenes en la nube, activar tu prueba gratuita VIP de 15 días o ingresar tu código de licencia.",
            screenTarget = WhatsNewNavigationTarget.ORDERS,
            spotlightTarget = SpotlightTargetId.TOPBAR_ACCOUNT_VIP_PILL
        ),
        SpotlightTourStep(
            id = "full_settings",
            badge = "14 · Ajustes",
            title = "Ajustes, Motores IA y Soporte",
            description = "En Ajustes eliges tu motor de IA (Offline MediaPipe, Ollama Local o Gemini), exportas copias .json, reportas fallas y puedes reiniciar este Tour Guiado cuando quieras.",
            screenTarget = WhatsNewNavigationTarget.ORDERS,
            spotlightTarget = SpotlightTargetId.TOPBAR_SETTINGS_BUTTON
        )
    )

    val whatsNewTourSteps: List<SpotlightTourStep> = listOf(
        SpotlightTourStep(
            id = "wn_ai_assistant",
            badge = "Novedad 1 · Asistente IA",
            title = "Asistente Técnico IA (Offline / Ollama)",
            description = "Nuevo chat especialista en diagnóstico y redactor de presupuestos para WhatsApp. Funciona 100% offline en la app (MediaPipe .task), con Ollama en tu PC por Wi-Fi o con Gemini.",
            screenTarget = WhatsNewNavigationTarget.DIAGNOSTIC,
            spotlightTarget = SpotlightTargetId.DIAGNOSTIC_AI_ASSISTANT_SECTION,
            diagnosticSubTab = "AI_ASSISTANT"
        ),
        SpotlightTourStep(
            id = "wn_model_identifier",
            badge = "Novedad 2 · Identificador",
            title = "Identificador de Modelo (Código y Foto IA)",
            description = "Buscador offline por código técnico (SM-A145M, XT2343, 23129, A2633) con esquema de cámaras trasero, foto con Gemini IA y uso directo en órdenes.",
            screenTarget = WhatsNewNavigationTarget.DIAGNOSTIC,
            spotlightTarget = SpotlightTargetId.DIAGNOSTIC_MODEL_IDENTIFIER_SECTION,
            diagnosticSubTab = "MODEL_IDENTIFIER"
        ),
        SpotlightTourStep(
            id = "wn_codes_imei",
            badge = "Novedad 2 · Códigos e IMEI",
            title = "Códigos Secretos e IMEI (ENACOM)",
            description = "Nuevo directorio por marca para copiar o marcar códigos de taller con ACTION_DIAL, más validador Luhn de 15 dígitos con acceso directo a ENACOM Argentina.",
            screenTarget = WhatsNewNavigationTarget.DIAGNOSTIC,
            spotlightTarget = SpotlightTargetId.DIAGNOSTIC_CODES_IMEI_SECTION,
            diagnosticSubTab = "CODES_IMEI"
        ),
        SpotlightTourStep(
            id = "wn_public_tracking",
            badge = "Novedad 3 · Mostrador",
            title = "Seguimiento Público para Clientes",
            description = "Ahora cada orden incluye un link público de seguimiento para compartir por WhatsApp. Tu cliente consulta el progreso en tiempo real sin iniciar sesión.",
            screenTarget = WhatsNewNavigationTarget.ORDERS,
            spotlightTarget = SpotlightTargetId.ORDER_DETAIL_PUBLIC_TRACKING,
            openOrderDetailIfAvailable = true
        ),
        SpotlightTourStep(
            id = "wn_client_signature",
            badge = "Novedad 4 · Firma PDF",
            title = "Firma Digital del Cliente en Pantalla",
            description = "Captura la firma del cliente con el dedo al crear o entregar la orden. Se guarda en la nube y queda impresa automáticamente dentro del comprobante PDF.",
            screenTarget = WhatsNewNavigationTarget.ORDERS,
            spotlightTarget = SpotlightTargetId.NEW_ORDER_SIGNATURE_CARD,
            openNewOrderForTour = true
        ),
        SpotlightTourStep(
            id = "wn_budget_calculator",
            badge = "Novedad 5 · Cuotas",
            title = "Calculadora Rápida de Presupuestos",
            description = "Calcula precios con comisión de Mercado Pago, débito o 3, 6 y 12 cuotas al instante, envía el presupuesto por WhatsApp o crea la orden con un toque.",
            screenTarget = WhatsNewNavigationTarget.ORDERS,
            spotlightTarget = SpotlightTargetId.DASHBOARD_BUDGET_CALCULATOR
        ),
        SpotlightTourStep(
            id = "wn_vip_trial",
            badge = "Novedad 6 · 15 Días VIP",
            title = "Prueba Gratuita VIP y Cuenta Nube",
            description = "Los equipos nuevos reciben 15 días de prueba VIP automática para probar respaldo en la nube, reportes y comparador de repuestos sin límites.",
            screenTarget = WhatsNewNavigationTarget.ORDERS,
            spotlightTarget = SpotlightTargetId.TOPBAR_ACCOUNT_VIP_PILL
        ),
        SpotlightTourStep(
            id = "wn_settings_tour",
            badge = "Novedad 7 · Ayuda",
            title = "Tour Completo y API Key en Ajustes",
            description = "En Ajustes puedes cargar tu API Key gratuita de Gemini para fotos IA o reiniciar este Tour Guiado Completo cuando quieras.",
            screenTarget = WhatsNewNavigationTarget.ORDERS,
            spotlightTarget = SpotlightTargetId.TOPBAR_SETTINGS_BUTTON
        )
    )
}

object WorkshopChangelog {
    val entries: List<WhatsNewVersionNotes> = listOf(
        WhatsNewVersionNotes(
            version = "1.9.0",
            headline = "Nuevo Asistente Técnico IA Multi-Motor (Offline en la App + Ollama PC + Gemini)",
            fixes = listOf(
                "Selector unificado de motor IA en Ajustes para operar sin internet ni límites diarios o conectar con tu PC del taller por Wi-Fi.",
                "Acceso directo desde el detalle de cualquier orden hacia el Asistente Técnico IA con equipo, falla y presupuesto pre-cargados."
            ),
            features = listOf(
                "IA Offline integrada en Android con MediaPipe Tasks GenAI: descarga modelos .task livianos desde la app o elige un archivo .task/.bin del celular.",
                "Conexión directa a Ollama en tu PC vía Wi-Fi (http://IP:11434) con detector automático de modelos instalados (/api/tags).",
                "Chat Técnico de Diagnóstico para hardware, consumos de fuente y software + Redactor Profesional de Presupuestos listo para enviar por WhatsApp."
            ),
            locationChanges = listOf(
                WhatsNewLocationChange(
                    title = "Selector de Motor de Inteligencia Artificial",
                    fromLocation = "Solo API Key de Gemini en Ajustes",
                    toLocation = "Ajustes → Inteligencia Artificial (Offline / Ollama / Gemini)",
                    target = WhatsNewNavigationTarget.SETTINGS_FEEDBACK
                ),
                WhatsNewLocationChange(
                    title = "Asistente Técnico IA y Presupuestos WhatsApp",
                    fromLocation = "Redacción manual",
                    toLocation = "Guía de Diagnóstico → ✨ Asistente Técnico IA (y en cada Orden)",
                    target = WhatsNewNavigationTarget.DIAGNOSTIC
                )
            ),
            tourSteps = listOf(
                WhatsNewTourStep(
                    badge = "Novedad 1 · Asistente IA",
                    title = "Asistente Técnico IA (Offline / Ollama)",
                    description = "Consulta fallas de placa o software y redacta presupuestos para WhatsApp usando IA Offline en el celular, Ollama en tu PC o Gemini.",
                    target = WhatsNewNavigationTarget.DIAGNOSTIC,
                    targetLabel = "Abrir Asistente IA",
                    spotlightTarget = SpotlightTargetId.DIAGNOSTIC_AI_ASSISTANT_SECTION
                ),
                WhatsNewTourStep(
                    badge = "Novedad 2 · Motores IA",
                    title = "Selector Multi-Motor en Ajustes",
                    description = "Descarga modelos .task offline, conecta tu PC con Ollama por Wi-Fi o usa Gemini Nube desde Ajustes → Inteligencia Artificial.",
                    target = WhatsNewNavigationTarget.SETTINGS_FEEDBACK,
                    targetLabel = "Abrir Ajustes",
                    spotlightTarget = SpotlightTargetId.TOPBAR_SETTINGS_BUTTON
                ),
                WhatsNewTourStep(
                    badge = "Novedad 3 · Identificador",
                    title = "Identificador de Modelo Visual y Foto IA",
                    description = "Busca por código técnico con vista previa trasera o identifica celulares por foto con Gemini.",
                    target = WhatsNewNavigationTarget.DIAGNOSTIC,
                    targetLabel = "Abrir Identificador",
                    spotlightTarget = SpotlightTargetId.DIAGNOSTIC_MODEL_IDENTIFIER_SECTION
                )
            )
        ),
        WhatsNewVersionNotes(
            version = "1.8.0",
            headline = "Nuevo Identificador de Modelo por Código Técnico offline y Foto con Gemini IA",
            fixes = listOf(
                "Acceso directo '¿No sabés el modelo?' integrado dentro de Nueva Orden para completar el equipo sin salir del formulario.",
                "Guía de Diagnóstico renovada en cuadrícula 2×2 para acceder sin cortes a Guías, FRP, Códigos/IMEI e Identificar Modelo."
            ),
            features = listOf(
                "Base offline de códigos técnicos frecuentes (Samsung, Motorola, Xiaomi/Redmi/POCO e iPhone) con búsqueda flexible con o sin guiones y distinción 4G vs 5G.",
                "Identificación visual por foto (cámara o galería) usando Gemini 2.5 Flash con top 3 modelos probables y detalles de confirmación (flash, huella y cámaras).",
                "Nuevo campo opcional 'API Key Gemini (Identificador por Foto)' en Ajustes con acceso directo a Google AI Studio."
            ),
            locationChanges = listOf(
                WhatsNewLocationChange(
                    title = "Identificador de Modelo (Código y Foto IA)",
                    fromLocation = "Búsqueda manual",
                    toLocation = "Guía de Diagnóstico → Identificar Modelo (y botón en Nueva Orden)",
                    target = WhatsNewNavigationTarget.DIAGNOSTIC
                )
            ),
            tourSteps = listOf(
                WhatsNewTourStep(
                    badge = "Novedad 1 · Identificador",
                    title = "Identificador de Modelo (Código y Foto IA)",
                    description = "Busca por código técnico (SM-A145M, XT2343, 23129, A2633) o identifica con foto vía Gemini 2.5 Flash y úsalo en una nueva orden.",
                    target = WhatsNewNavigationTarget.DIAGNOSTIC,
                    targetLabel = "Abrir Identificador",
                    spotlightTarget = SpotlightTargetId.DIAGNOSTIC_MODEL_IDENTIFIER_SECTION
                ),
                WhatsNewTourStep(
                    badge = "Novedad 2 · Códigos e IMEI",
                    title = "Códigos Secretos e IMEI (ENACOM)",
                    description = "Busca códigos de diagnóstico por marca y valida IMEIs con Luhn antes de consultar en ENACOM Argentina.",
                    target = WhatsNewNavigationTarget.DIAGNOSTIC,
                    targetLabel = "Ir a Códigos e IMEI",
                    spotlightTarget = SpotlightTargetId.DIAGNOSTIC_CODES_IMEI_SECTION
                ),
                WhatsNewTourStep(
                    badge = "Novedad 3 · Mostrador",
                    title = "Seguimiento Público para Clientes",
                    description = "Comparte el link único de cada orden por WhatsApp para que tu cliente consulte el estado sin iniciar sesión.",
                    target = WhatsNewNavigationTarget.ORDERS,
                    targetLabel = "Ir a Órdenes",
                    spotlightTarget = SpotlightTargetId.ORDER_DETAIL_PUBLIC_TRACKING
                ),
                WhatsNewTourStep(
                    badge = "Novedad 4 · Firma PDF",
                    title = "Firma Digital del Cliente",
                    description = "Captura la firma táctil en recepción o entrega para guardarla en la nube e imprimirla en el PDF.",
                    target = WhatsNewNavigationTarget.ORDERS,
                    targetLabel = "Crear orden",
                    spotlightTarget = SpotlightTargetId.NEW_ORDER_SIGNATURE_CARD
                )
            )
        ),
        WhatsNewVersionNotes(
            version = "1.7.0",
            headline = "Nuevo directorio de Códigos Secretos por marca y Verificador Rápido de IMEI (ENACOM)",
            fixes = listOf(
                "Acceso unificado dentro de Guía de Diagnóstico para herramientas de hardware, recuperación FRP y códigos técnicos.",
                "Tour Guiado Spotlight actualizado con navegación directa a Códigos Secretos e IMEI."
            ),
            features = listOf(
                "Directorio de Códigos Secretos de Taller organizado por Samsung, Motorola, Xiaomi/Redmi/POCO, iPhone y Universal con buscador instantáneo.",
                "Botones rápidos para copiar código o abrir el marcador del teléfono (ACTION_DIAL) con advertencia en códigos destructivos.",
                "Verificador Rápido de IMEI (15 dígitos) con validación automática mediante algoritmo de Luhn y copia desde órdenes existentes.",
                "Acceso directo 'Consultar en ENACOM Oficial' que copia el IMEI al portapapeles y abre enacom.gob.ar/imei."
            ),
            locationChanges = listOf(
                WhatsNewLocationChange(
                    title = "Códigos Secretos e IMEI (ENACOM)",
                    fromLocation = "Búsqueda externa",
                    toLocation = "Guía de Diagnóstico → Códigos / IMEI",
                    target = WhatsNewNavigationTarget.DIAGNOSTIC
                )
            ),
            tourSteps = listOf(
                WhatsNewTourStep(
                    badge = "Novedad 1 · Códigos e IMEI",
                    title = "Códigos Secretos e IMEI (ENACOM)",
                    description = "Busca códigos de diagnóstico por marca y valida IMEIs con Luhn antes de consultar en ENACOM Argentina.",
                    target = WhatsNewNavigationTarget.DIAGNOSTIC,
                    targetLabel = "Ir a Códigos e IMEI",
                    spotlightTarget = SpotlightTargetId.DIAGNOSTIC_CODES_IMEI_SECTION
                ),
                WhatsNewTourStep(
                    badge = "Novedad 2 · Mostrador",
                    title = "Seguimiento Público para Clientes",
                    description = "Comparte el link único de cada orden por WhatsApp para que tu cliente consulte el estado sin iniciar sesión.",
                    target = WhatsNewNavigationTarget.ORDERS,
                    targetLabel = "Ir a Órdenes",
                    spotlightTarget = SpotlightTargetId.ORDER_DETAIL_PUBLIC_TRACKING
                ),
                WhatsNewTourStep(
                    badge = "Novedad 3 · Firma PDF",
                    title = "Firma Digital del Cliente",
                    description = "Captura la firma táctil en recepción o entrega para guardarla en la nube e imprimirla en el PDF.",
                    target = WhatsNewNavigationTarget.ORDERS,
                    targetLabel = "Crear orden",
                    spotlightTarget = SpotlightTargetId.NEW_ORDER_SIGNATURE_CARD
                ),
                WhatsNewTourStep(
                    badge = "Novedad 4 · Cuotas",
                    title = "Calculadora de Presupuestos y Cuotas",
                    description = "Calcula recargos de tarjetas y cuotas sin perder margen y envía la cotización por WhatsApp.",
                    target = WhatsNewNavigationTarget.ORDERS,
                    targetLabel = "Abrir calculadora",
                    spotlightTarget = SpotlightTargetId.DASHBOARD_BUDGET_CALCULATOR
                )
            )
        ),
        WhatsNewVersionNotes(
            version = "1.6.0",
            headline = "Tour interactivo con Spotlight, Seguimiento Público, Firma Digital PDF y Calculadora de Cuotas",
            fixes = listOf(
                "Tutorial reemplazado por un Tour Guiado Interactivo real con spotlight que resalta cada botón en su pantalla.",
                "Consultas REST a Supabase unificadas siempre con Anon Key fija y lectura segura de firma_base64.",
                "Sincronización más estable entre la app nativa Android y la versión Web/PWA."
            ),
            features = listOf(
                "Tour Guiado Interactivo (Spotlight) completo para toda la app y recorrido rápido post-actualización.",
                "Modo Mostrador / Seguimiento Público: link único por orden para que el cliente consulte su reparación sin iniciar sesión.",
                "Firma Digital del cliente en pantalla (recepción y entrega), guardada en la nube e incrustada en el PDF.",
                "Calculadora Rápida de Presupuestos y Cuotas (Efectivo, Débito, MP y 3/6/12 cuotas sin perder margen).",
                "Prueba Gratuita VIP automática de 15 días anti-reinicio vinculada al dispositivo."
            ),
            locationChanges = listOf(
                WhatsNewLocationChange(
                    title = "Tour Guiado Completo (Spotlight)",
                    fromLocation = "Modal estático de bienvenida",
                    toLocation = "Ajustes → Iniciar Tour Guiado Completo",
                    target = WhatsNewNavigationTarget.SETTINGS_FEEDBACK
                ),
                WhatsNewLocationChange(
                    title = "Calculadora de Presupuestos y Cuotas",
                    fromLocation = "Cálculo manual",
                    toLocation = "Inicio (Órdenes) y Reportes → Calculadora de Presupuestos",
                    target = WhatsNewNavigationTarget.ORDERS
                )
            ),
            tourSteps = listOf(
                WhatsNewTourStep(
                    badge = "Novedad 1 · Mostrador",
                    title = "Seguimiento Público para Clientes",
                    description = "Comparte el link único de cada orden por WhatsApp para que tu cliente consulte el estado sin iniciar sesión.",
                    target = WhatsNewNavigationTarget.ORDERS,
                    targetLabel = "Ir a Órdenes",
                    spotlightTarget = SpotlightTargetId.ORDER_DETAIL_PUBLIC_TRACKING
                ),
                WhatsNewTourStep(
                    badge = "Novedad 2 · Firma PDF",
                    title = "Firma Digital del Cliente",
                    description = "Captura la firma táctil en recepción o entrega para guardarla en la nube e imprimirla en el PDF.",
                    target = WhatsNewNavigationTarget.ORDERS,
                    targetLabel = "Crear orden",
                    spotlightTarget = SpotlightTargetId.NEW_ORDER_SIGNATURE_CARD
                ),
                WhatsNewTourStep(
                    badge = "Novedad 3 · Cuotas",
                    title = "Calculadora de Presupuestos y Cuotas",
                    description = "Calcula recargos de tarjetas y cuotas sin perder margen y envía la cotización por WhatsApp.",
                    target = WhatsNewNavigationTarget.ORDERS,
                    targetLabel = "Abrir calculadora",
                    spotlightTarget = SpotlightTargetId.DASHBOARD_BUDGET_CALCULATOR
                ),
                WhatsNewTourStep(
                    badge = "Novedad 4 · 15 Días VIP",
                    title = "Prueba VIP Gratuita y Nube",
                    description = "Disfruta 15 días VIP automáticos y sincroniza tus reparaciones con la nube.",
                    target = WhatsNewNavigationTarget.ACCOUNT_VIP,
                    targetLabel = "Abrir Mi Cuenta / VIP",
                    spotlightTarget = SpotlightTargetId.TOPBAR_ACCOUNT_VIP_PILL
                ),
                WhatsNewTourStep(
                    badge = "Novedad 5 · Ayuda",
                    title = "Tour Interactivo y Soporte",
                    description = "Inicia el Tour Guiado Completo cuando quieras o envía reportes desde Ajustes.",
                    target = WhatsNewNavigationTarget.SETTINGS_FEEDBACK,
                    targetLabel = "Ir a Ajustes",
                    spotlightTarget = SpotlightTargetId.TOPBAR_SETTINGS_BUTTON
                )
            )
        ),
        WhatsNewVersionNotes(
            version = "1.5.0",
            headline = "Mayor estabilidad en la nube, soporte directo y novedades guiadas",
            fixes = listOf(
                "Lectura corregida de campos JSON en órdenes desde Supabase (patrón de desbloqueo, etiquetas y checklist).",
                "Uso permanente de la Anon Key fija en consultas REST para evitar errores de sesión expirada (HTTP 401).",
                "Actualizador directo conectado al último release oficial sin bloqueos HTTP 406."
            ),
            features = listOf(
                "Informe automático de novedades y tour guiado interactivo tras cada actualización.",
                "Nueva zona 'Reportar un problema o sugerencia' en Ajustes con guardado directo y aviso urgente por WhatsApp.",
                "Bloqueo anti-compartir de licencias VIP por dispositivo y generador rápido en Panel Administrador."
            ),
            locationChanges = listOf(
                WhatsNewLocationChange(
                    title = "Configuración técnica de Supabase",
                    fromLocation = "Ajustes generales (visible para todos)",
                    toLocation = "Ajustes → Acceso Administrador (PIN)",
                    target = WhatsNewNavigationTarget.SETTINGS_ADMIN
                ),
                WhatsNewLocationChange(
                    title = "Mi Cuenta TallerFix y Licencia VIP",
                    fromLocation = "Configuración técnica",
                    toLocation = "Botón superior Mi Cuenta / PRO y cabecera de Ajustes",
                    target = WhatsNewNavigationTarget.ACCOUNT_VIP
                ),
                WhatsNewLocationChange(
                    title = "Reportar fallas o sugerencias",
                    fromLocation = "Contacto externo",
                    toLocation = "Ajustes → Reportar un problema o sugerencia",
                    target = WhatsNewNavigationTarget.SETTINGS_FEEDBACK
                )
            ),
            tourSteps = listOf(
                WhatsNewTourStep(
                    badge = "Novedad 1 · Informe",
                    title = "Resumen de cada actualización",
                    description = "Cada vez que TallerFix se actualice verás qué se arregló, qué funciones nuevas llegaron y si alguna opción cambió de ubicación.",
                    target = null,
                    targetLabel = ""
                ),
                WhatsNewTourStep(
                    badge = "Novedad 2 · Ubicación",
                    title = "Ajustes técnicos protegidos por PIN",
                    description = "Para mantener una interfaz más limpia, las credenciales de Supabase y el generador rápido de licencias ahora están dentro de Acceso Administrador.",
                    target = WhatsNewNavigationTarget.SETTINGS_ADMIN,
                    targetLabel = "Ir a Ajustes"
                ),
                WhatsNewTourStep(
                    badge = "Novedad 3 · Soporte",
                    title = "Reporta problemas o sugerencias",
                    description = "Desde Ajustes puedes enviar comentarios o reportes técnicos directo al desarrollador y avisar urgente por WhatsApp si lo necesitas.",
                    target = WhatsNewNavigationTarget.SETTINGS_FEEDBACK,
                    targetLabel = "Ir a Reportar problema"
                ),
                WhatsNewTourStep(
                    badge = "Novedad 4 · Seguridad VIP",
                    title = "Cuenta y Licencia VIP por dispositivo",
                    description = "Gestiona tu cuenta en la nube desde el botón superior y mantén tu licencia VIP protegida en tu equipo.",
                    target = WhatsNewNavigationTarget.ACCOUNT_VIP,
                    targetLabel = "Abrir Mi Cuenta / VIP"
                )
            )
        )
    )

    fun shouldShowOnStartup(
        currentVersion: String,
        lastSeenVersion: String,
        tutorialCompleted: Boolean
    ): Boolean {
        if (!tutorialCompleted) return false
        val cleanCurrent = currentVersion.trim()
        if (cleanCurrent.isBlank()) return false
        val cleanLastSeen = lastSeenVersion.trim()
        if (cleanLastSeen.isBlank()) return true
        return VersionComparator.isNewerVersion(cleanCurrent, cleanLastSeen)
    }

    fun parseReleaseNotesBody(body: String?): ParsedReleaseNotes? {
        val raw = body?.trim().orEmpty()
        if (raw.isBlank()) return null

        val fixes = mutableListOf<String>()
        val features = mutableListOf<String>()
        val locations = mutableListOf<WhatsNewLocationChange>()
        var activeSection = "features"

        raw.lines().forEach { line ->
            val trimmed = line.trim()
            if (trimmed.isBlank()) return@forEach
            val lower = trimmed.lowercase()
            when {
                lower.contains("arregl") || lower.contains("fix") || lower.contains("correg") -> {
                    activeSection = "fixes"
                    return@forEach
                }
                lower.contains("ubicaci") || lower.contains("movi") || lower.contains("location") -> {
                    activeSection = "locations"
                    return@forEach
                }
                lower.contains("novedad") || lower.contains("nueva") || lower.contains("feature") || lower.contains("agreg") -> {
                    activeSection = "features"
                    return@forEach
                }
            }
            if (trimmed.startsWith("#")) return@forEach
            val bullet = trimmed.trimStart('-', '*', '•', ' ').trim()
            if (bullet.isBlank()) return@forEach
            when (activeSection) {
                "fixes" -> fixes.add(bullet)
                "locations" -> {
                    val parts = bullet.split(Regex("""\s*->\s*"""))
                    if (parts.size == 2) {
                        locations.add(
                            WhatsNewLocationChange(
                                title = "Cambio de ubicación",
                                fromLocation = parts[0].replace(Regex("(?i)^Antes estaba en\\s*"), "").trim(),
                                toLocation = parts[1].replace(Regex("(?i)^Ahora está en\\s*"), "").trim(),
                                target = WhatsNewNavigationTarget.SETTINGS_ADMIN
                            )
                        )
                    }
                }
                else -> features.add(bullet)
            }
        }

        if (fixes.isEmpty() && features.isEmpty() && locations.isEmpty()) return null
        return ParsedReleaseNotes(
            fixes = fixes,
            features = features,
            locationChanges = locations
        )
    }

    fun resolveNotesForVersion(
        currentVersion: String,
        remoteReleaseBody: String? = null
    ): WhatsNewVersionNotes {
        val cleanVersion = currentVersion.trim().removePrefix("v").removePrefix("V").ifBlank { "1.0.0" }
        val base = entries.firstOrNull { it.version == cleanVersion } ?: entries.first()
        val parsed = parseReleaseNotesBody(remoteReleaseBody)
        return WhatsNewVersionNotes(
            version = cleanVersion,
            headline = base.headline,
            fixes = parsed?.fixes?.takeIf { it.isNotEmpty() } ?: base.fixes,
            features = parsed?.features?.takeIf { it.isNotEmpty() } ?: base.features,
            locationChanges = parsed?.locationChanges?.takeIf { it.isNotEmpty() } ?: base.locationChanges,
            tourSteps = base.tourSteps
        )
    }
}

enum class FeedbackCategory(val label: String) {
    ERROR_TECNICO("Error / Falla técnica"),
    SUGERENCIA("Sugerencia de mejora"),
    CUENTA_O_VIP("Problema con mi cuenta o VIP")
}

object UrgentReportWhatsAppHelper {
    fun resolvePhoneDigits(configuredVipTarget: String): String {
        val trimmed = configuredVipTarget.trim()
        if (trimmed.isBlank() ||
            trimmed.startsWith("https://", ignoreCase = true) ||
            trimmed.startsWith("http://", ignoreCase = true)
        ) {
            return VipPurchaseLinkHelper.DEFAULT_VIP_WHATSAPP_NUMBER
        }
        val digits = trimmed.filter { it.isDigit() }
        return if (digits.length >= 8) digits else VipPurchaseLinkHelper.DEFAULT_VIP_WHATSAPP_NUMBER
    }

    fun buildDeviceDescription(): String =
        "Android ${Build.MANUFACTURER} ${Build.MODEL} (SDK ${Build.VERSION.SDK_INT})"

    fun buildUrl(
        categoria: String,
        mensaje: String,
        versionApp: String,
        emailUsuario: String,
        configuredVipTarget: String = ""
    ): String {
        val phone = resolvePhoneDigits(configuredVipTarget)
        val cleanEmail = emailUsuario.trim().ifBlank { "Invitado" }
        val cleanMsg = mensaje.trim().ifBlank { "Necesito asistencia urgente con TallerFix." }
        val text = buildString {
            appendLine("🚨 *Aviso urgente de soporte — TallerFix*")
            appendLine("• Versión: v${versionApp.trim()}")
            appendLine("• Usuario: $cleanEmail")
            appendLine("• Categoría: ${categoria.trim()}")
            append("• Detalle: $cleanMsg")
        }
        val encoded = URLEncoder.encode(text, StandardCharsets.UTF_8.name())
        return "https://api.whatsapp.com/send?phone=$phone&text=$encoded"
    }
}
