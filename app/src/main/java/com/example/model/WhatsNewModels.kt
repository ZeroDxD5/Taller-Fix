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
    val targetLabel: String = ""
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

object WorkshopChangelog {
    val entries: List<WhatsNewVersionNotes> = listOf(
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
