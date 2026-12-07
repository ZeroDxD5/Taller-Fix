package com.example.model

data class FrpBrandSupportItem(
    val brand: String,
    val detail: String
)

data class FrpRecoveryStep(
    val stepNumber: Int,
    val shortTitle: String,
    val title: String,
    val badge: String,
    val summary: String,
    val details: List<String>,
    val highlightWarning: String? = null,
    val brandSupportItems: List<FrpBrandSupportItem> = emptyList(),
    val hasGoogleRecoveryActions: Boolean = false
)

object FrpRecoveryGuide {
    const val GOOGLE_RECOVERY_URL = "https://accounts.google.com/signin/recovery"

    val steps: List<FrpRecoveryStep> = listOf(
        FrpRecoveryStep(
            stepNumber = 1,
            shortTitle = "PIN / Patrón",
            title = "Paso 1: Desbloqueo con PIN o Patrón anterior",
            badge = "Validación en pantalla",
            summary = "En la pantalla de verificación de cuenta Google (FRP) tras un restablecimiento, el sistema permite validar la titularidad con la clave de pantalla previa sin necesitar la contraseña del correo.",
            details = listOf(
                "Conecta el equipo a una red Wi-Fi estable y avanza hasta la pantalla \"Verifica tu cuenta\" / \"Se restableció este dispositivo\".",
                "Toca la opción \"Usar mi cuenta de Google en su lugar\" o busca debajo del campo de correo el enlace \"Usar mi PIN en su lugar\" / \"Usar mi patrón en su lugar\".",
                "Pídele al cliente que ingrese el PIN, patrón o contraseña que usaba antes del formateo (verifica si figura en la boleta de recepción).",
                "En iPhone / iPad con Apple ID y autenticación de dos factores activa, toca \"Desbloquear con código\" e ingresa el código anterior del dispositivo."
            )
        ),
        FrpRecoveryStep(
            stepNumber = 2,
            shortTitle = "Recuperación SMS",
            title = "Paso 2: Recuperación oficial por SMS o correo alternativo",
            badge = "Google Account Recovery",
            summary = "Si el cliente no recuerda el PIN previo ni la contraseña del correo, restablece el acceso de forma oficial desde otro equipo usando su chip SIM activo o correo de respaldo.",
            details = listOf(
                "Retira el chip SIM del cliente e insértalo temporalmente en otro teléfono funcional para poder recibir el código de verificación por SMS.",
                "Abre el portal oficial de Google desde una PC o celular secundario tocando el botón \"Abrir Recuperación de Google\" o envíale el enlace por WhatsApp al cliente.",
                "Ingresa el correo vinculado o el número de teléfono del titular y sigue las verificaciones oficiales (SMS, código de respaldo o aviso en otro dispositivo).",
                "Una vez recuperada la cuenta, anota la nueva contraseña junto al cliente antes de continuar."
            ),
            hasGoogleRecoveryActions = true
        ),
        FrpRecoveryStep(
            stepNumber = 3,
            shortTitle = "Alerta 24 horas",
            title = "Paso 3: Alerta de seguridad de 24 horas",
            badge = "Regla crítica post-cambio",
            summary = "Google bloquea temporalmente el inicio de sesión en dispositivos recién formateados cuando la contraseña de la cuenta acaba de modificarse.",
            details = listOf(
                "Explica al cliente que si acaba de cambiar o restablecer la contraseña de Google, NO debe intentar iniciar sesión de inmediato en el equipo formateado.",
                "Debe esperar al menos 24 horas completas (en algunos modelos hasta 48–72 horas) con el equipo apagado o sin reintentos fallidos.",
                "Reintentar antes de cumplirse las 24 horas puede reiniciar el contador de seguridad de Google y extender el bloqueo.",
                "Pasadas las 24 horas, conectar a Wi-Fi e ingresar el correo con la nueva contraseña."
            ),
            highlightWarning = "ALERTA DE SEGURIDAD DE 24 HORAS: Si el cliente acaba de cambiar la contraseña de Google, debe esperar 24 horas antes de intentar iniciar sesión en el equipo formateado."
        ),
        FrpRecoveryStep(
            stepNumber = 4,
            shortTitle = "Soporte oficial",
            title = "Paso 4: Soporte oficial de marca",
            badge = "Documentación titular",
            summary = "Cuando no existe acceso al PIN previo, al chip SIM ni al correo alternativo, solo el fabricante puede retirar el bloqueo validando la compra legítima.",
            details = listOf(
                "Reúne la documentación obligatoria del cliente: Factura de compra original (donde figure modelo e IMEI/Serie) + DNI del titular.",
                "Verifica que el IMEI en la etiqueta/bandeja SIM coincida con la factura antes de derivar.",
                "Gestiona el turno o solicitud en el canal oficial de la marca correspondiente:"
            ),
            brandSupportItems = listOf(
                FrpBrandSupportItem(
                    brand = "Requisitos indispensables",
                    detail = "Factura de compra original + DNI del titular (si aplica, caja original con etiqueta IMEI)."
                ),
                FrpBrandSupportItem(
                    brand = "Samsung",
                    detail = "Centros de Servicio Autorizados Samsung o soporte oficial desde Samsung Members / web oficial."
                ),
                FrpBrandSupportItem(
                    brand = "Motorola",
                    detail = "Centros de atención autorizados Motorola / soporte oficial Lenovo presentando factura + DNI."
                ),
                FrpBrandSupportItem(
                    brand = "Xiaomi",
                    detail = "Soporte oficial Xiaomi / cuenta Mi (i.mi.com) para recuperación de Mi Account con comprobante de compra."
                ),
                FrpBrandSupportItem(
                    brand = "Apple (iPhone / iPad)",
                    detail = "Solicitud de retiro de Bloqueo de Activación en soporte oficial Apple (al-support.apple.com) adjuntando factura original."
                )
            )
        )
    )
}
