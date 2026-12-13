package com.example.model

enum class SecretCodeBrand(val label: String) {
    SAMSUNG("Samsung"),
    MOTOROLA("Motorola"),
    XIAOMI("Xiaomi / Redmi / POCO"),
    IPHONE("iPhone / iOS"),
    UNIVERSAL("Universal / Android")
}

enum class SecretCodeRisk(val label: String, val isDestructive: Boolean) {
    SAFE_DIAGNOSTIC("Solo diagnóstico", false),
    WARNING_DATA_RESET("Advertencia: borra datos / fábrica", true)
}

data class SecretWorkshopCode(
    val id: String,
    val code: String,
    val brand: SecretCodeBrand,
    val title: String,
    val description: String,
    val risk: SecretCodeRisk,
    val keywords: List<String> = emptyList()
)

enum class ImeiValidationStatus {
    EMPTY,
    INCOMPLETE,
    VALID,
    INVALID_CHECKSUM,
    TOO_LONG
}

data class ImeiValidationResult(
    val sanitizedDigits: String,
    val status: ImeiValidationStatus,
    val isValid: Boolean,
    val expectedCheckDigit: Int? = null,
    val tacPrefix: String = "",
    val message: String
)

object SecretWorkshopCodeCatalog {
    val entries: List<SecretWorkshopCode> = listOf(
        // ==================== SAMSUNG ====================
        SecretWorkshopCode(
            id = "sam_hw_test",
            code = "*#0*#",
            brand = SecretCodeBrand.SAMSUNG,
            title = "Test completo de hardware (LCD, Táctil y Sensores)",
            description = "Abre el menú oficial de prueba Samsung para testear colores RGB, táctil, parlante, vibración, cámaras y sensores.",
            risk = SecretCodeRisk.SAFE_DIAGNOSTIC,
            keywords = listOf("test hardware", "pantalla", "tactil", "touch", "sensores", "rgb", "camara")
        ),
        SecretWorkshopCode(
            id = "sam_imei",
            code = "*#06#",
            brand = SecretCodeBrand.SAMSUNG,
            title = "Consultar IMEI y número de serie",
            description = "Muestra en pantalla el IMEI 1, IMEI 2, MEID y código de barras S/N para verificar en ENACOM o en la orden.",
            risk = SecretCodeRisk.SAFE_DIAGNOSTIC,
            keywords = listOf("imei", "serie", "sn", "enacom")
        ),
        SecretWorkshopCode(
            id = "sam_battery",
            code = "*#0228#",
            brand = SecretCodeBrand.SAMSUNG,
            title = "Estado y calibración de batería (Battery Status)",
            description = "Muestra voltaje real en mV, nivel ADC, temperatura y botón Quick Start para recalibrar porcentaje errático.",
            risk = SecretCodeRisk.SAFE_DIAGNOSTIC,
            keywords = listOf("bateria", "voltaje", "calibrar", "porcentaje")
        ),
        SecretWorkshopCode(
            id = "sam_sw_version",
            code = "*#1234#",
            brand = SecretCodeBrand.SAMSUNG,
            title = "Versión de software (AP / CP / CSC)",
            description = "Indica versión exacta de compilación, módem/banda base y región CSC antes de flashear firmware.",
            risk = SecretCodeRisk.SAFE_DIAGNOSTIC,
            keywords = listOf("version software", "firmware", "csc", "binario", "flash")
        ),
        SecretWorkshopCode(
            id = "sam_sw_hw_info",
            code = "*#12580*369#",
            brand = SecretCodeBrand.SAMSUNG,
            title = "Información combinada de Software y Hardware",
            description = "Detalla versión de software AP/CP/CSC y fecha de calibración RF de placa (útil para detectar placas cambiadas).",
            risk = SecretCodeRisk.SAFE_DIAGNOSTIC,
            keywords = listOf("version software", "hardware", "rf cal", "placa")
        ),
        SecretWorkshopCode(
            id = "sam_sysdump",
            code = "*#9900#",
            brand = SecretCodeBrand.SAMSUNG,
            title = "SysDump (Logs de sistema, batería y memoria)",
            description = "Permite revisar registros de fallas, liberar memoria dumpstate y activar/desactivar registro de batería.",
            risk = SecretCodeRisk.SAFE_DIAGNOSTIC,
            keywords = listOf("bateria", "logs", "memoria", "dump", "ingeniero")
        ),
        SecretWorkshopCode(
            id = "sam_quick_test",
            code = "*#7353#",
            brand = SecretCodeBrand.SAMSUNG,
            title = "Menú rápido de test (Audio, Cámara y Bluetooth)",
            description = "Lista rápida para probar melodía, vibración, altavoz, cámara, Bluetooth y sensor de proximidad.",
            risk = SecretCodeRisk.SAFE_DIAGNOSTIC,
            keywords = listOf("test hardware", "audio", "parlante", "vibracion", "camara")
        ),
        SecretWorkshopCode(
            id = "sam_usb",
            code = "*#0808#",
            brand = SecretCodeBrand.SAMSUNG,
            title = "Configuración de puerto USB (MTP / ADB)",
            description = "Cambia el modo USB entre MTP, ADB y puertos de servicio cuando la PC no reconoce el equipo.",
            risk = SecretCodeRisk.SAFE_DIAGNOSTIC,
            keywords = listOf("usb", "adb", "mtp", "pc", "software")
        ),
        SecretWorkshopCode(
            id = "sam_hard_reset",
            code = "*2767*3855#",
            brand = SecretCodeBrand.SAMSUNG,
            title = "Hard Reset total inmediato",
            description = "Formatea el teléfono por completo y reinstala parámetros de fábrica sin confirmación previa en modelos clásicos.",
            risk = SecretCodeRisk.WARNING_DATA_RESET,
            keywords = listOf("reset", "formatear", "fabrica", "borrar")
        ),

        // ==================== MOTOROLA ====================
        SecretWorkshopCode(
            id = "moto_cqa",
            code = "*#*#2486#*#* ",
            brand = SecretCodeBrand.MOTOROLA,
            title = "CQA Test (Test de Hardware oficial Motorola)",
            description = "Abre Moto CQA Hardware Test para probar pantalla, táctil, carga, audio, micrófonos, huella y sensores.",
            risk = SecretCodeRisk.SAFE_DIAGNOSTIC,
            keywords = listOf("test hardware", "cqa", "tactil", "bateria", "audio", "sensores")
        ).let { it.copy(code = it.code.trim()) },
        SecretWorkshopCode(
            id = "moto_imei",
            code = "*#06#",
            brand = SecretCodeBrand.MOTOROLA,
            title = "Ver IMEI 1, IMEI 2 y número de serie",
            description = "Muestra los IMEI del equipo para validar estado en ENACOM o registrar la boleta.",
            risk = SecretCodeRisk.SAFE_DIAGNOSTIC,
            keywords = listOf("imei", "serie", "enacom")
        ),
        SecretWorkshopCode(
            id = "moto_info",
            code = "*#*#4636#*#*",
            brand = SecretCodeBrand.MOTOROLA,
            title = "Información de teléfono, red, Wi-Fi y batería",
            description = "Permite verificar salud/voltaje de batería, intensidad de señal celular y estadísticas de uso.",
            risk = SecretCodeRisk.SAFE_DIAGNOSTIC,
            keywords = listOf("bateria", "senal", "red", "wifi", "menu ingeniero")
        ),
        SecretWorkshopCode(
            id = "moto_regulatory",
            code = "*#07#",
            brand = SecretCodeBrand.MOTOROLA,
            title = "Etiqueta regulatoria, modelo exacto y SAR",
            description = "Confirma el código comercial/modelo XT exacto y datos regulatorios del equipo.",
            risk = SecretCodeRisk.SAFE_DIAGNOSTIC,
            keywords = listOf("modelo", "xt", "version software", "sar")
        ),
        SecretWorkshopCode(
            id = "moto_factory_reset",
            code = "*#*#7780#*#*",
            brand = SecretCodeBrand.MOTOROLA,
            title = "Restablecer valores de fábrica (Factory Reset)",
            description = "Borra aplicaciones instaladas, cuentas y configuración del usuario dejando el sistema limpio.",
            risk = SecretCodeRisk.WARNING_DATA_RESET,
            keywords = listOf("reset", "fabrica", "borrar", "formatear")
        ),

        // ==================== XIAOMI / REDMI / POCO ====================
        SecretWorkshopCode(
            id = "xiaomi_cit",
            code = "*#*#64663#*#*",
            brand = SecretCodeBrand.XIAOMI,
            title = "CIT Test (Menú completo de Test de Hardware)",
            description = "Menú de diagnóstico Xiaomi/Redmi/POCO para probar táctil, sensores, parlantes, cámaras, SIM y carga.",
            risk = SecretCodeRisk.SAFE_DIAGNOSTIC,
            keywords = listOf("test hardware", "cit", "miui", "hyperos", "sensores", "tactil")
        ),
        SecretWorkshopCode(
            id = "xiaomi_cit_alt",
            code = "*#*#6484#*#*",
            brand = SecretCodeBrand.XIAOMI,
            title = "CIT Alternativo (Pruebas de fábrica)",
            description = "Acceso alternativo al menú de test de hardware cuando el código 64663 no responde en ciertas ROMs.",
            risk = SecretCodeRisk.SAFE_DIAGNOSTIC,
            keywords = listOf("test hardware", "cit", "fabrica", "menu ingeniero")
        ),
        SecretWorkshopCode(
            id = "xiaomi_battery",
            code = "*#*#6485#*#*",
            brand = SecretCodeBrand.XIAOMI,
            title = "Diagnóstico avanzado de batería y ciclos de carga",
            description = "Muestra salud de batería (MB_06), ciclos de carga reales (MF_02), voltaje y temperatura de carga rápida.",
            risk = SecretCodeRisk.SAFE_DIAGNOSTIC,
            keywords = listOf("bateria", "ciclos", "salud", "carga rapida", "voltaje")
        ),
        SecretWorkshopCode(
            id = "xiaomi_imei",
            code = "*#06#",
            brand = SecretCodeBrand.XIAOMI,
            title = "Consultar IMEI / EID",
            description = "Despliega IMEI 1, IMEI 2 y códigos identificadores para validar en ENACOM.",
            risk = SecretCodeRisk.SAFE_DIAGNOSTIC,
            keywords = listOf("imei", "enacom")
        ),
        SecretWorkshopCode(
            id = "xiaomi_ram_sw",
            code = "*#*#3264#*#*",
            brand = SecretCodeBrand.XIAOMI,
            title = "Versión de memoria RAM y software",
            description = "Muestra información de hardware de memoria RAM instalada y revisión del sistema.",
            risk = SecretCodeRisk.SAFE_DIAGNOSTIC,
            keywords = listOf("version software", "ram", "memoria")
        ),
        SecretWorkshopCode(
            id = "xiaomi_phone_info",
            code = "*#*#4636#*#*",
            brand = SecretCodeBrand.XIAOMI,
            title = "Pruebas de red, VoLTE, Wi-Fi y batería",
            description = "Diagnóstico de radio móvil, bandas 4G/5G y estado energético de la batería.",
            risk = SecretCodeRisk.SAFE_DIAGNOSTIC,
            keywords = listOf("bateria", "red", "wifi", "menu ingeniero", "senal")
        ),

        // ==================== iPHONE / iOS ====================
        SecretWorkshopCode(
            id = "ios_imei",
            code = "*#06#",
            brand = SecretCodeBrand.IPHONE,
            title = "Ver IMEI, IMEI2, MEID y EID (eSIM)",
            description = "Muestra al instante el IMEI físico/eSIM y número de serie sin necesidad de entrar a Ajustes.",
            risk = SecretCodeRisk.SAFE_DIAGNOSTIC,
            keywords = listOf("imei", "esim", "eid", "enacom")
        ),
        SecretWorkshopCode(
            id = "ios_field_test",
            code = "*3001#12345#*",
            brand = SecretCodeBrand.IPHONE,
            title = "Field Test Mode (Menú ingeniero de señal iOS)",
            description = "Muestra mediciones reales en dBm (RSRP), bandas LTE/5G activas, celda y estado de radio/baseband.",
            risk = SecretCodeRisk.SAFE_DIAGNOSTIC,
            keywords = listOf("menu ingeniero", "senal", "baseband", "dbm", "lte", "5g")
        ),
        SecretWorkshopCode(
            id = "ios_call_forward",
            code = "*#21#",
            brand = SecretCodeBrand.IPHONE,
            title = "Estado de desvío de llamadas",
            description = "Verifica en red si el cliente tiene algún desvío de voz o datos activado por error.",
            risk = SecretCodeRisk.SAFE_DIAGNOSTIC,
            keywords = listOf("llamadas", "desvio", "senal", "diagnostico")
        ),
        SecretWorkshopCode(
            id = "ios_call_busy",
            code = "*#67#",
            brand = SecretCodeBrand.IPHONE,
            title = "Estado de desvío cuando está ocupado",
            description = "Consulta el número al que se desvían las llamadas si la línea está ocupada o rechazada.",
            risk = SecretCodeRisk.SAFE_DIAGNOSTIC,
            keywords = listOf("llamadas", "desvio", "diagnostico")
        ),
        SecretWorkshopCode(
            id = "ios_call_barring",
            code = "*#33#",
            brand = SecretCodeBrand.IPHONE,
            title = "Consultar restricción de llamadas salientes",
            description = "Comprueba si existen bloqueos de operador sobre llamadas salientes o SMS.",
            risk = SecretCodeRisk.SAFE_DIAGNOSTIC,
            keywords = listOf("llamadas", "bloqueo", "operador", "diagnostico")
        ),

        // ==================== UNIVERSAL / ANDROID ====================
        SecretWorkshopCode(
            id = "uni_imei",
            code = "*#06#",
            brand = SecretCodeBrand.UNIVERSAL,
            title = "Consultar IMEI (Universal en todas las marcas)",
            description = "Funciona en prácticamente cualquier celular Android o iOS para mostrar los dígitos de IMEI.",
            risk = SecretCodeRisk.SAFE_DIAGNOSTIC,
            keywords = listOf("imei", "enacom", "serie")
        ),
        SecretWorkshopCode(
            id = "uni_testing",
            code = "*#*#4636#*#*",
            brand = SecretCodeBrand.UNIVERSAL,
            title = "Menú de pruebas Android (Teléfono, Batería y Wi-Fi)",
            description = "Abre estadísticas de señal, tipo de red preferida, estado de batería y pruebas de conectividad.",
            risk = SecretCodeRisk.SAFE_DIAGNOSTIC,
            keywords = listOf("bateria", "menu ingeniero", "wifi", "senal", "test hardware")
        ),
        SecretWorkshopCode(
            id = "uni_mtk_engineer",
            code = "*#*#3646633#*#*",
            brand = SecretCodeBrand.UNIVERSAL,
            title = "Menú Ingeniero MediaTek (MTK Engineering Mode)",
            description = "Acceso técnico en equipos con procesador MediaTek para testear bandas RF, audio, sensores y GPS.",
            risk = SecretCodeRisk.SAFE_DIAGNOSTIC,
            keywords = listOf("menu ingeniero", "mediatek", "mtk", "test hardware", "audio", "bandas")
        ),
        SecretWorkshopCode(
            id = "uni_sw_ver",
            code = "*#0000#",
            brand = SecretCodeBrand.UNIVERSAL,
            title = "Versión de software y compilación",
            description = "Muestra información rápida de versión de firmware y modelo en Huawei, Honor y equipos genéricos.",
            risk = SecretCodeRisk.SAFE_DIAGNOSTIC,
            keywords = listOf("version software", "firmware", "compilacion")
        ),
        SecretWorkshopCode(
            id = "uni_touch",
            code = "*#*#2664#*#*",
            brand = SecretCodeBrand.UNIVERSAL,
            title = "Test de pantalla táctil (Touch Screen)",
            description = "Prueba la respuesta del panel táctil en equipos Android compatibles.",
            risk = SecretCodeRisk.SAFE_DIAGNOSTIC,
            keywords = listOf("test hardware", "tactil", "pantalla", "touch")
        ),
        SecretWorkshopCode(
            id = "uni_vibration_backlight",
            code = "*#*#0842#*#*",
            brand = SecretCodeBrand.UNIVERSAL,
            title = "Test de vibración y retroiluminación",
            description = "Comprueba el motor vibrador y el brillo/backlight de la pantalla.",
            risk = SecretCodeRisk.SAFE_DIAGNOSTIC,
            keywords = listOf("test hardware", "vibracion", "pantalla", "backlight")
        ),
        SecretWorkshopCode(
            id = "uni_reset",
            code = "*#*#7780#*#*",
            brand = SecretCodeBrand.UNIVERSAL,
            title = "Restablecer datos de fábrica Android",
            description = "Inicia el borrado de datos del usuario, cuentas y aplicaciones instaladas.",
            risk = SecretCodeRisk.WARNING_DATA_RESET,
            keywords = listOf("reset", "fabrica", "borrar", "formatear")
        )
    )
}

object SecretCodeSearchHelper {
    private val accentMap = mapOf(
        'á' to 'a', 'à' to 'a', 'ä' to 'a', 'â' to 'a',
        'é' to 'e', 'è' to 'e', 'ë' to 'e', 'ê' to 'e',
        'í' to 'i', 'ì' to 'i', 'ï' to 'i', 'î' to 'i',
        'ó' to 'o', 'ò' to 'o', 'ö' to 'o', 'ô' to 'o',
        'ú' to 'u', 'ù' to 'u', 'ü' to 'u', 'û' to 'u',
        'ñ' to 'n'
    )

    fun normalizeForSearch(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input.lowercase()) {
            sb.append(accentMap[ch] ?: ch)
        }
        return sb.toString().trim()
    }

    fun filter(
        query: String,
        brandFilter: SecretCodeBrand? = null,
        entries: List<SecretWorkshopCode> = SecretWorkshopCodeCatalog.entries
    ): List<SecretWorkshopCode> {
        val normalizedQuery = normalizeForSearch(query)
        val tokens = normalizedQuery.split(Regex("""\s+""")).filter { it.isNotBlank() }

        return entries.filter { item ->
            val matchesBrand = brandFilter == null || item.brand == brandFilter
            if (!matchesBrand) return@filter false
            if (tokens.isEmpty()) return@filter true

            val haystack = normalizeForSearch(
                buildString {
                    append(item.brand.label)
                    append(' ')
                    append(item.code)
                    append(' ')
                    append(item.title)
                    append(' ')
                    append(item.description)
                    append(' ')
                    append(item.keywords.joinToString(" "))
                }
            )
            tokens.all { token -> haystack.contains(token) }
        }
    }
}

object ImeiValidator {
    const val ENACOM_OFFICIAL_URL = "https://www.enacom.gob.ar/imei"

    fun sanitizeDigits(rawInput: String): String =
        rawInput.filter { it.isDigit() }

    /**
     * Computes the expected 15th Luhn check digit for the first 14 digits of an IMEI.
     * Returns null if fewer than 14 digits are provided.
     */
    fun computeCheckDigit(firstFourteenDigits: String): Int? {
        val clean = sanitizeDigits(firstFourteenDigits)
        if (clean.length < 14) return null
        var sum = 0
        for (i in 0 until 14) {
            var digit = clean[i] - '0'
            if (i % 2 == 1) {
                digit *= 2
                if (digit > 9) digit -= 9
            }
            sum += digit
        }
        return (10 - (sum % 10)) % 10
    }

    fun isValidLuhn15(rawInput: String): Boolean {
        val digits = sanitizeDigits(rawInput)
        if (digits.length != 15) return false
        var sum = 0
        for (i in 0 until 15) {
            var digit = digits[i] - '0'
            if (i % 2 == 1) {
                digit *= 2
                if (digit > 9) digit -= 9
            }
            sum += digit
        }
        return sum % 10 == 0
    }

    fun validate(rawInput: String): ImeiValidationResult {
        val digits = sanitizeDigits(rawInput)
        return when {
            digits.isEmpty() -> ImeiValidationResult(
                sanitizedDigits = "",
                status = ImeiValidationStatus.EMPTY,
                isValid = false,
                message = "Ingresa o pega un IMEI de 15 dígitos para validar el dígito verificador."
            )
            digits.length < 15 -> ImeiValidationResult(
                sanitizedDigits = digits,
                status = ImeiValidationStatus.INCOMPLETE,
                isValid = false,
                tacPrefix = if (digits.length >= 8) digits.take(8) else "",
                message = "Faltan ${15 - digits.length} dígitos (${digits.length}/15)."
            )
            digits.length > 15 -> ImeiValidationResult(
                sanitizedDigits = digits,
                status = ImeiValidationStatus.TOO_LONG,
                isValid = false,
                message = "El IMEI debe tener exactamente 15 dígitos (ingresaste ${digits.length})."
            )
            else -> {
                val expected = computeCheckDigit(digits.take(14))
                val actual = digits[14] - '0'
                val valid = expected != null && actual == expected && isValidLuhn15(digits)
                val tac = digits.take(8)
                if (valid) {
                    ImeiValidationResult(
                        sanitizedDigits = digits,
                        status = ImeiValidationStatus.VALID,
                        isValid = true,
                        expectedCheckDigit = expected,
                        tacPrefix = tac,
                        message = "IMEI válido (Luhn correcto · TAC $tac). Listo para consultar en ENACOM."
                    )
                } else {
                    ImeiValidationResult(
                        sanitizedDigits = digits,
                        status = ImeiValidationStatus.INVALID_CHECKSUM,
                        isValid = false,
                        expectedCheckDigit = expected,
                        tacPrefix = tac,
                        message = "IMEI inválido según algoritmo de Luhn (termina en $actual, debería terminar en ${expected ?: "?"})."
                    )
                }
            }
        }
    }

    fun extractImeisFromText(text: String): List<String> {
        if (text.isBlank()) return emptyList()
        return Regex("""(?<!\d)\d{15}(?!\d)""")
            .findAll(text)
            .map { it.value }
            .distinct()
            .toList()
    }
}
