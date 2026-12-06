package com.example.model

import java.text.Normalizer

enum class DiagnosticCategory(
    val shortTitle: String,
    val title: String,
    val subtitle: String
) {
    BATTERY(
        shortTitle = "Batería",
        title = "Batería",
        subtitle = "Se descarga rápido, hinchada o no retiene carga"
    ),
    CHARGING_PORT(
        shortTitle = "Carga / Pin",
        title = "Pin o Placa de Carga",
        subtitle = "No carga, carga lento o falso contacto"
    ),
    NO_POWER(
        shortTitle = "No enciende",
        title = "No Enciende / Cortocircuito",
        subtitle = "Equipo muerto, consumo anormal o reinicios"
    ),
    SCREEN_MODULE(
        shortTitle = "Pantalla",
        title = "Pantalla / Módulo",
        subtitle = "Roto, sin imagen, sin luz o táctil fallando"
    ),
    WATER_DAMAGE(
        shortTitle = "Mojado",
        title = "Equipo Mojado / Humedad",
        subtitle = "Contacto con líquidos, humedad o sulfatación"
    ),
    AUDIO(
        shortTitle = "Audio",
        title = "Audio (Micrófono / Parlante)",
        subtitle = "Micrófono, auricular de llamada o altavoz"
    ),
    GLASS_OCA(
        shortTitle = "Glass / Visor",
        title = "Cambio de Glass / Visor",
        subtitle = "Pantalla da imagen y táctil perfecto, solo vidrio roto"
    ),
    SOFTWARE_FLASH(
        shortTitle = "Software",
        title = "Software, Flasheo y Cuentas",
        subtitle = "Logo pegado / Bootloop, reinicios o sistema corrupto"
    ),
    SIGNAL_WIFI(
        shortTitle = "Señal / WiFi",
        title = "Señal, SIM y WiFi / Bluetooth",
        subtitle = "Sin servicio, solo llamadas de emergencia o WiFi débil"
    ),
    CAMERAS_SENSORS(
        shortTitle = "Cámaras",
        title = "Cámaras y Sensores",
        subtitle = "Cámara borrosa, no enfoca, pantalla negra o proximidad"
    ),
    BUTTONS_FINGERPRINT(
        shortTitle = "Botones / Huella",
        title = "Botones, Flex Power y Huella Dactilar",
        subtitle = "Botón en corto, no responde o falla lector biométrico"
    ),
    MICROSOLDERING(
        shortTitle = "Microsoldadura",
        title = "Microsoldadura y Placas",
        subtitle = "FPC, filtros, líneas abiertas o blindajes"
    ),
    DATA_RECOVERY(
        shortTitle = "Datos / Placa",
        title = "Recuperación de Datos y Placas Muertas",
        subtitle = "Equipos destruidos donde el cliente solo quiere fotos/contactos"
    ),
    IDLE_DRAIN_HEAT(
        shortTitle = "Fuga / Calor",
        title = "Consumo Excesivo / Calentamiento en Reposo",
        subtitle = "Equipos que se descargan apagados o calientan mucho"
    ),
    WIRELESS_NFC_SENSORS(
        shortTitle = "Wireless / NFC",
        title = "Carga Inalámbrica, NFC y Sensores de Tapa",
        subtitle = "Fallas tras abrir tapas de vidrio en Samsung, iPhone o Motorola"
    ),
    PREVENTIVE_MAINTENANCE(
        shortTitle = "Limpieza / Mant.",
        title = "Mantenimiento Preventivo y Limpieza General",
        subtitle = "Recalentamiento en juegos, carga floja por pelusa o audio bajo"
    )
}

data class DiagnosticGuide(
    val category: DiagnosticCategory,
    val urgentWarning: String? = null,
    val possibleCauses: List<String>,
    val measurementAndDiagnosis: List<String>,
    val requiredTools: List<String>,
    val safeStepByStep: List<String>
)

data class TechnicianTip(
    val id: Long = 0L,
    val category: DiagnosticCategory,
    val title: String,
    val content: String,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

object DiagnosticMatcher {
    fun normalize(raw: String): String {
        return Normalizer.normalize(raw.lowercase(), Normalizer.Form.NFD)
            .replace(Regex("""\p{InCombiningDiacriticalMarks}+"""), "")
    }

    private fun containsKeyword(text: String, keyword: String): Boolean {
        return if (keyword.length <= 4 && !keyword.contains(' ')) {
            Regex("""\b${Regex.escape(keyword)}\b""").containsMatchIn(text)
        } else {
            text.contains(keyword)
        }
    }

    private fun matchesAny(text: String, keywords: List<String>): Boolean =
        keywords.any { containsKeyword(text, it) }

    fun detectCategory(reportedIssue: String): DiagnosticCategory {
        val text = normalize(reportedIssue)
        if (text.isBlank()) return DiagnosticCategory.NO_POWER

        // Priority 1: Water/humidity protocol is time-critical even if device also doesn't turn on
        val waterKeywords = listOf(
            "mojado", "mojo", "mojar", "agua", "humedad", "humedo",
            "lluvia", "liquido", "sulfato", "sulfatado", "pileta", "inodoro", "cafe", "cerveza"
        )
        if (matchesAny(text, waterKeywords)) {
            return DiagnosticCategory.WATER_DAMAGE
        }

        // Priority 1b: Data recovery on destroyed/dead devices
        val dataRecoveryKeywords = listOf(
            "recuperacion de datos", "recuperar datos", "recuperar fotos", "rescatar fotos",
            "rescatar datos", "placa muerta", "solo quiere fotos", "solo contactos",
            "swap", "trasplante", "otg", "mouse usb", "ufs", "emmc"
        )
        if (matchesAny(text, dataRecoveryKeywords)) {
            return DiagnosticCategory.DATA_RECOVERY
        }

        // Priority 2: Glass / Visor / OCA (when screen still displays image and touch works)
        val glassKeywords = listOf(
            "glass", "visor", "oca", "solo vidrio", "solo cristal", "hilo de molibdeno", "autoclave"
        )
        val deadDisplaySignals = listOf(
            "sin imagen", "no da imagen", "mancha", "rayas", "modulo", "negra", "no funciona tactil"
        )
        if (matchesAny(text, glassKeywords) ||
            ((text.contains("vidrio roto") || text.contains("cristal roto")) && !matchesAny(text, deadDisplaySignals))
        ) {
            return DiagnosticCategory.GLASS_OCA
        }

        // Priority 3: Software / Flash / Bootloop
        val softwareKeywords = listOf(
            "software", "flasheo", "flashear", "firmware", "bootloop", "logo pegado",
            "se queda en el logo", "no pasa del logo", "en el logo", "recovery", "fastboot",
            "download mode", "odin", "brick", "brickeado", "cuenta google", "frp",
            "cuenta mi", "icloud", "sistema corrupto", "actualizacion"
        )
        if (matchesAny(text, softwareKeywords)) {
            return DiagnosticCategory.SOFTWARE_FLASH
        }

        // Priority 4: Microsoldering & board-level repairs
        val microsolderingKeywords = listOf(
            "microsoldadura", "fpc", "conector fpc", "pista", "pistas", "blindaje",
            "componente volado", "bga", "reballing", "puente", "jumper", "caida de tension",
            "placa madre", "filtro", "filtros"
        )
        if (matchesAny(text, microsolderingKeywords)) {
            return DiagnosticCategory.MICROSOLDERING
        }

        // Priority 5: Buttons / Flex Power / Fingerprint
        val buttonsFingerprintKeywords = listOf(
            "huella", "dactilar", "touch id", "biometr", "pulsador", "micro switch",
            "flex power", "boton de encendido", "boton encendido", "boton volumen",
            "subir volumen", "bajar volumen", "botones", "boton en corto", "boton roto",
            "boton hundido"
        )
        if (matchesAny(text, buttonsFingerprintKeywords)) {
            return DiagnosticCategory.BUTTONS_FINGERPRINT
        }

        // Priority 5b: Wireless Charging, NFC & Back-Cover Sensors
        val wirelessNfcKeywords = listOf(
            "carga inalambrica", "inalambrica", "wireless", "bobina", "nfc",
            "termistor", "temperatura baja", "temperatura alta", "sensor de temperatura"
        )
        if (matchesAny(text, wirelessNfcKeywords)) {
            return DiagnosticCategory.WIRELESS_NFC_SENSORS
        }

        // Priority 5c: Preventive Maintenance & General Cleaning
        val maintenanceKeywords = listOf(
            "mantenimiento", "preventivo", "limpieza general", "limpieza de puerto",
            "pasta termica", "recalienta en juegos", "pelusa", "malla anti-polvo",
            "malla antipolvo", "rejillas", "carga flojo", "disipador", "camara de vapor"
        )
        if (matchesAny(text, maintenanceKeywords)) {
            return DiagnosticCategory.PREVENTIVE_MAINTENANCE
        }

        // Priority 5d: Idle Drain / Overheating in Sleep Mode
        val idleDrainKeywords = listOf(
            "consumo excesivo", "consumo en reposo", "se descarga apagado", "descarga apagado",
            "calienta en reposo", "calentamiento", "sobrecalienta", "calienta mucho",
            "fuga", "corto parcial", "tristar", "hydra", "rosin", "colofonia", "camara termica"
        )
        if (matchesAny(text, idleDrainKeywords)) {
            return DiagnosticCategory.IDLE_DRAIN_HEAT
        }

        // Priority 6: Battery
        val batteryKeywords = listOf(
            "bateria", "hinchada", "inflada", "inflado", "se descarga",
            "descarga rapido", "no retiene", "dura poco", "porcentaje", "pila"
        )
        if (matchesAny(text, batteryKeywords)) {
            return DiagnosticCategory.BATTERY
        }

        // Priority 7: Charging port / flex
        val chargingKeywords = listOf(
            "no carga", "carga lento", "carga falsa", "pin de carga", "puerto",
            "cargador", "usb", "tipo c", "type c", "lightning", "v8", "placa de carga", "subplaca", "carga"
        )
        if (matchesAny(text, chargingKeywords)) {
            return DiagnosticCategory.CHARGING_PORT
        }

        // Priority 8: Screen / Module
        val screenKeywords = listOf(
            "pantalla", "modulo", "display", "tactil", "touch", "vidrio",
            "cristal", "astillado", "mancha", "rayas", "sin imagen", "negra", "no da imagen", "oled", "lcd", "backlight"
        )
        if (matchesAny(text, screenKeywords)) {
            return DiagnosticCategory.SCREEN_MODULE
        }

        // Priority 9: Audio
        val audioKeywords = listOf(
            "microfono", "mic", "parlante", "altavoz", "auricular", "audio",
            "sonido", "no suena", "no escucho", "no me escuchan", "buzzer", "speaker"
        )
        if (matchesAny(text, audioKeywords)) {
            return DiagnosticCategory.AUDIO
        }

        // Priority 10: Signal / SIM / Wi-Fi / Bluetooth
        val signalKeywords = listOf(
            "senal", "sin servicio", "emergencia", "sim", "chip", "red", "imei",
            "baseband", "banda base", "modem", "antena", "coaxial", "wifi", "wi-fi",
            "bluetooth", "4g", "5g", "lte"
        )
        if (matchesAny(text, signalKeywords)) {
            return DiagnosticCategory.SIGNAL_WIFI
        }

        // Priority 11: Cameras & Sensors
        val cameraSensorKeywords = listOf(
            "camara", "camaras", "lente", "foto", "borrosa", "enfoque", "no enfoca",
            "flash", "proximidad", "face id", "sensor", "giroscopio"
        )
        if (matchesAny(text, cameraSensorKeywords)) {
            return DiagnosticCategory.CAMERAS_SENSORS
        }

        // Priority 12: Power / Short circuit
        val powerKeywords = listOf(
            "no enciende", "no prende", "muerto", "corto", "cortocircuito",
            "calienta", "reinicia", "logo", "boot", "apagado", "se apago", "boton power"
        )
        if (matchesAny(text, powerKeywords)) {
            return DiagnosticCategory.NO_POWER
        }

        return DiagnosticCategory.NO_POWER
    }
}

object DiagnosticKnowledgeBase {
    private val guides: Map<DiagnosticCategory, DiagnosticGuide> = listOf(
        DiagnosticGuide(
            category = DiagnosticCategory.BATTERY,
            urgentWarning = "REGLA DE ORO: Desconecta SIEMPRE el flex de la batería PRIMERO antes que cualquier otro flex. Nunca uses espátulas metálicas para despegar la batería.",
            possibleCauses = listOf(
                "Degradación química natural por exceso de ciclos de carga.",
                "Batería hinchada por sobrecalentamiento, golpes o cargadores de mala calidad.",
                "Batería sobredescargada por debajo de 3.5V (el PMIC no la reconoce al conectar USB).",
                "Falso contacto o sulfato en el conector FPC de la batería.",
                "Consumo parásito en placa madre que drena la batería rápidamente en reposo."
            ),
            measurementAndDiagnosis = listOf(
                "Medir voltaje en bornes con multímetro en escala de 20V DC: debe estar entre 3.7V y 4.2V; si marca menos de 3.5V requiere reactivación controlada con fuente o activador de baterías.",
                "Revisar consumo en reposo con fuente de alimentación regulada (4.0V): con la pantalla apagada debe caer cerca de 0.00A - 0.02A.",
                "Controlar temperatura e integridad física del empaque (si presenta hinchazón o olor dulce químico, reemplazar de inmediato sin cargar)."
            ),
            requiredTools = listOf(
                "Multímetro digital (escala 20V DC)",
                "Fuente de alimentación / activador de baterías",
                "Plancha calentadora (70-80°C)",
                "Alcohol isopropílico",
                "Espátula plástica o naipe flexible",
                "Cinta doble faz o pegamento T7000/B7000"
            ),
            safeStepByStep = listOf(
                "Calentar la tapa trasera en plancha a 75°C durante 2-3 minutos para ablandar el adhesivo.",
                "Retirar la tapa trasera cuidadosamente, quitar tornillos y desmontar el blindaje superior.",
                "REGLA DE ORO: Desconectar el flex de la batería PRIMERO antes que el flex de pantalla, subplaca o cámaras.",
                "Aplicar alcohol isopropílico alrededor de los bordes de la batería para ablandar el pegamento (sin inundar la pantalla).",
                "Levantar suavemente con espátula plástica o naipe (NUNCA metálica para evitar perforación e incendio).",
                "Limpiar restos de adhesivo del chasis, fijar la batería nueva con cinta doble faz, conectar al final y verificar carga."
            )
        ),
        DiagnosticGuide(
            category = DiagnosticCategory.CHARGING_PORT,
            urgentWarning = "Antes de aplicar calor para cambiar un pin soldado, protege el micrófono MEMS y conectores plásticos cercanos con cinta Kapton térmica.",
            possibleCauses = listOf(
                "Pelusa, polvo compactado o sulfato dentro del puerto USB-C / Lightning.",
                "Pines internos doblados o soldaduras fisuradas por tirones del cable.",
                "Flex main (interconexión subplaca-placa madre) dañado o desconectado por caída.",
                "Líneas de datos D+/D- o CC abiertas (carga muy lento o solo carga de un lado del USB-C).",
                "Falla en circuito integrado de carga (IC de carga / OVP / PMIC)."
            ),
            measurementAndDiagnosis = listOf(
                "Inspeccionar el puerto con lupa o microscopio buscando pelusa comprimida en el fondo, pines quebrados o sulfato.",
                "Medir con tester USB en serie: el consumo normal de carga oscila entre 1.0A y 2.0A (o 9V en carga rápida).",
                "Medir continuidad y voltaje de 5V (VBUS) desde la placa de carga por todo el flex main hasta el conector de la placa madre.",
                "Medir caída de tensión en escala de diodo (punta roja a tierra) en pines VBUS, D+, D-, CC1/CC2 para descartar líneas abiertas o en corto."
            ),
            requiredTools = listOf(
                "Tester USB (voltaje y amperaje)",
                "Multímetro digital",
                "Lupa o microscopio",
                "Estación de aire caliente (350-380°C) y cautín",
                "Flux, malla desoldante y estaño en pasta",
                "Cinta Kapton térmica y alcohol isopropílico"
            ),
            safeStepByStep = listOf(
                "Descartar primero limpieza de pin retirando pelusa compactada con pinza fina y alcohol (batería desconectada).",
                "Desmontar módulo inferior, desconectar batería primero y retirar la subplaca de carga.",
                "Proteger micrófono, filtros y componentes plásticos cercanos con doble capa de cinta Kapton antes de dar calor.",
                "Aplicar flux y retirar el pin dañado a 350-380°C; limpiar los pads con malla desoldante y estañar con pasta nueva.",
                "Si se opta por reemplazo de placa de carga completa, verificar calidad de componentes y líneas de datos (D+/D-) para mantener carga rápida.",
                "Probar con tester USB verificando 5V/9V y consumo estable de 1A-2A antes de cerrar el equipo."
            )
        ),
        DiagnosticGuide(
            category = DiagnosticCategory.NO_POWER,
            urgentWarning = "Nunca conectes un equipo sospechoso de cortocircuito directo a una batería cargada sin medir antes en la fuente de laboratorio con límite de corriente.",
            possibleCauses = listOf(
                "Cortocircuito en línea primaria (VBAT / VPH_PWR / VDD_MAIN) por capacitor cerámico en fuga.",
                "Batería por debajo de 3.5V o flex de encendido (Power) dañado/presionado.",
                "Falla de cristal oscilador o líneas de encendido hacia el PMIC (consumo congelado en 50-100mA).",
                "Corto en línea secundaria después de pulsar Power (consumo alto inmediato al dar encendido).",
                "Corrupción de software/bootloader o memoria eMMC/UFS dañada."
            ),
            measurementAndDiagnosis = listOf(
                "Conectar placa madre a fuente de alimentación regulada (4.0V / 2A límite) ANTES de pulsar Power: si consume amperaje sin presionar el botón, hay corto en línea primaria (VBAT/VPH_PWR).",
                "Si antes de pulsar marca 0.00A, presionar Power 2 segundos: si sube y queda fijo en 50-100mA al soltar, revisar cristal oscilador, PMIC o software.",
                "Medir impedancia y escala de diodo en bornes del conector de batería respecto a tierra para detectar corto total o fuga."
            ),
            requiredTools = listOf(
                "Fuente de alimentación de laboratorio regulable",
                "Multímetro en modo continuidad y diodo",
                "Cámara térmica o técnica de Rosin (colofonia) + cautín",
                "Microscopio de inspección",
                "Cable boot de pruebas"
            ),
            safeStepByStep = listOf(
                "Descartar batería descargada (<3.5V) o falla de pantalla antes de intervenir la placa.",
                "Conectar solo la placa madre a la fuente regulada en 4.0V / 2A y verificar si existe consumo inicial sin pulsar Power.",
                "Si hay corto en línea primaria, cubrir la zona sospechosa con humo de Rosin (colofonia) o observar con cámara térmica.",
                "Inyectar voltaje controlado empezando bajo (1.0V a 3.8V con límite de corriente) para localizar el componente que calienta.",
                "Retirar el componente en corto, verificar con multímetro que desapareció la derivación a tierra y confirmar consumo 0A en reposo.",
                "Si queda fijo en 50-100mA al dar Power, revisar reloj del cristal oscilador, voltajes buck del PMIC y detección USB en PC."
            )
        ),
        DiagnosticGuide(
            category = DiagnosticCategory.SCREEN_MODULE,
            urgentWarning = "Prueba SIEMPRE el módulo repuesto conectado por fuera ANTES de aplicar pegamento y ANTES de retirar sellos o films de garantía.",
            possibleCauses = listOf(
                "Rotura del panel OLED/LCD interno por golpe o torsión del chasis.",
                "Flex del módulo cortado o conector FPC flojo tras una caída.",
                "Falla del circuito de Backlight en la placa madre (el equipo da imagen tenue a trasluz pero sin luz).",
                "Suciedad o restos de vidrio bajo la pantalla nueva provocando presión puntual y manchas blancas."
            ),
            measurementAndDiagnosis = listOf(
                "Iluminar la pantalla encendida en ángulo a trasluz: si se ve imagen oscura sin luz de fondo, diagnosticar circuito de Backlight en placa vs módulo.",
                "Inspeccionar pines del conector FPC en placa con lupa buscando corrosión, estaño frío o pines doblados.",
                "Conectar el módulo nuevo por fuera (con batería desconectada al enchufar) y probar brillo, colores, táctil en toda el área y proximidad."
            ),
            requiredTools = listOf(
                "Plancha calentadora a 80°C",
                "Espátula fina o lámina plástica",
                "Alcohol isopropílico",
                "Pegamento T7000 negro (o transparente B7000 según marco)",
                "Prensas o bandas elásticas de sujeción"
            ),
            safeStepByStep = listOf(
                "Calentar la pantalla dañada en plancha a 80°C, despegar con cuidado y desconectar la batería primero antes de retirar el flex.",
                "Limpiar meticulosamente todo resto de vidrio astillado, polvo y pegamento viejo del marco antes de asentar el módulo nuevo (evita manchas blancas o roturas por presión).",
                "Probar el repuesto conectado por fuera con el equipo armado parcialmente antes de pegar ni quitar sellos de garantía.",
                "Desconectar la batería, aplicar un cordón fino y continuo de T7000/B7000 en el marco sin tapar sensores ni cámara frontal.",
                "Asentar el módulo suavemente sin presionar el centro del cristal y colocar prensas o bandas elásticas con presión moderada.",
                "Dejar curar el adhesivo 30-45 minutos, limpiar excedentes con alcohol isopropílico y verificar todas las funciones."
            )
        ),
        DiagnosticGuide(
            category = DiagnosticCategory.WATER_DAMAGE,
            urgentWarning = "PROTOCOLO URGENTE: NO intentes encender el equipo ni lo conectes al cargador. Cada segundo con corriente acelera la electrólisis y destruye pistas.",
            possibleCauses = listOf(
                "Ingreso de agua, humedad ambiental o líquidos salinos/azucarados.",
                "Electrólisis activa entre líneas de voltaje positivas y tierra generando sulfato verde/blanco.",
                "Corrosión oculta debajo de blindajes metálicos y circuitos integrados BGA.",
                "Condensación en lentes de cámaras o cortocircuito en flex de carga y pantalla."
            ),
            measurementAndDiagnosis = listOf(
                "Revisar conectores FPC (batería, pantalla, subplaca) con microscopio buscando sulfato u oxidación.",
                "Comprobar con multímetro que no haya corto en bornes de batería ni en líneas principales antes de aplicar tensión.",
                "Una vez limpia y seca la placa, conectar a fuente regulada (4.0V) vigilando el consumo antes de probar pantalla o batería."
            ),
            requiredTools = listOf(
                "Alcohol isopropílico de alta pureza (99%)",
                "Cepillo antiestático ESD de cerdas suaves",
                "Batea ultrasónica (opcional, solo placa sin cámaras)",
                "Estación de aire caliente para secado suave (100-110°C)",
                "Multímetro y fuente de laboratorio"
            ),
            safeStepByStep = listOf(
                "NO intentar encender ni conectar cargador; desarmar el dispositivo inmediatamente.",
                "Desconectar el flex de la batería apenas se acceda a la placa madre y retirar la bandeja SIM.",
                "Retirar módulos de cámaras (NUNCA sumergir cámaras en alcohol ni batea), micrófonos expuestos y blindajes removibles.",
                "Cepillar suavemente todas las zonas con sulfato usando alcohol isopropílico de alta pureza y cepillo antiestático (o batea ultrasónica en placa limpia).",
                "Secar completamente la placa y conectores con aire tibio moderado (<110°C) evitando derretir plásticos.",
                "Medir impedancias y consumos en fuente de alimentación antes de reconectar la batería o la pantalla."
            )
        ),
        DiagnosticGuide(
            category = DiagnosticCategory.AUDIO,
            urgentWarning = "Nunca perfores con agujas el orificio del micrófono ni dejes entrar alcohol isopropílico directo dentro de micrófonos MEMS.",
            possibleCauses = listOf(
                "Rejillas de auricular o altavoz tapadas con polvo, maquillaje o limadura metálica atraída por el imán.",
                "Parlante o auricular con bobina quemada / abierta.",
                "Orificio del micrófono obstruido o micrófono MEMS dañado por humedad o calor excesivo.",
                "Contactos de presión sucios entre módulo parlante y placa, o falla en flex inferior / Codec de audio."
            ),
            measurementAndDiagnosis = listOf(
                "Inspeccionar y limpiar rejillas obstruidas antes de desarmar o cambiar componentes.",
                "Medir impedancia del parlante o auricular con multímetro en escala de Ohms: valor típico entre 8 y 32 Ohms (si marca OL está abierto).",
                "Verificar caída de tensión (escala de diodo) en las líneas del micrófono y pads del altavoz.",
                "Aislar la falla probando grabadora de voz, llamada en altavoz y auriculares."
            ),
            requiredTools = listOf(
                "Multímetro digital (Ohms y diodo)",
                "Lupa o microscopio",
                "Cepillo antiestático seco y masilla limpiadora",
                "Cautín / aire caliente y cinta Kapton (si requiere cambio de micrófono SMD)"
            ),
            safeStepByStep = listOf(
                "Limpiar cuidadosamente las rejillas externas e internas con cepillo seco y masilla limpiadora (sin introducir objetos punzantes).",
                "Desconectar batería, desmontar parlante/auricular y medir su resistencia con multímetro (debe marcar entre 8 y 32 Ohms).",
                "Limpiar los contactos dorados de la placa/subplaca donde apoya el altavoz y enderezar pestañas suavemente si es necesario.",
                "Si hay que cambiar un micrófono MEMS soldado: proteger la zona con Kapton, no aplicar líquido sobre el puerto acústico y usar temperatura controlada.",
                "Verificar caída de tensión en los pads del micrófono antes de soldar el repuesto.",
                "Realizar pruebas de grabación de audio, timbre de llamada y auricular antes del sellado final."
            )
        ),
        DiagnosticGuide(
            category = DiagnosticCategory.GLASS_OCA,
            urgentWarning = "ADVERTENCIA AL CLIENTE: Antes de aceptar el cambio de glass, verifica que no haya manchas negras, líneas ni zonas muertas en el táctil y advierte por escrito el riesgo de rotura del panel OLED/LCD.",
            possibleCauses = listOf(
                "Impacto frontal que astilló únicamente el cristal protector exterior sin perforar el panel OLED/LCD.",
                "Despegue de lámina OCA en esquinas o bordes por golpes previos o calor.",
                "Microgrietas que dejan pasar humedad o polvo hacia el polarizador si no se reemplaza el visor a tiempo."
            ),
            measurementAndDiagnosis = listOf(
                "Verificar minuciosamente sobre fondo blanco, gris y colores sólidos que no existan manchas negras, líneas de colores ni puntos muertos.",
                "Probar el táctil recorriendo toda la superficie (modo desarrollador o cuadrícula de dibujo) para descartar zonas muertas antes de aceptar el trabajo.",
                "Inspeccionar bordes del panel curvo o flexible (AMOLED/OLED) evaluando si el polarizador fue afectado por una esquirla profunda."
            ),
            requiredTools = listOf(
                "Plancha separadora con succión (80-90°C)",
                "Hilo de molibdeno (0.03mm o 0.04mm)",
                "Líquido removedor de pegamento OCA y paños libres de pelusa",
                "Dremel / torno eléctrico para limpiar OCA",
                "Laminadora y autoclave saca burbujas (5-6 bar)",
                "Molde de alineación y glass nuevo con lámina OCA"
            ),
            safeStepByStep = listOf(
                "Cubrir todo el vidrio roto con cinta transparente firme para que no se desprendan astillas sueltas ni dañen el polarizador al pasar el hilo.",
                "Colocar la pantalla en la plancha separadora con succión a 85°C hasta alcanzar temperatura uniforme.",
                "Pasar el hilo de molibdeno (0.03mm o 0.04mm) bien pegado al vidrio roto con movimiento continuo, evitando tocar o levantar el polarizador.",
                "Limpiar todos los residuos de OCA usando el torno/dremel a baja velocidad, líquido removedor de OCA y paño libre de pelusa hasta dejar espejo limpio.",
                "Colocar el display limpio en el molde de alineación libre de partículas de polvo y asentar el glass con OCA nuevo.",
                "Laminar (en frío/calor según máquina) y llevar a la autoclave a 5-6 bar durante 10-15 minutos; probar imagen y táctil antes de pegar al marco."
            )
        ),
        DiagnosticGuide(
            category = DiagnosticCategory.SOFTWARE_FLASH,
            urgentWarning = "Antes de flashear o restaurar: consulta si el cliente necesita respaldo de datos y verifica binario/región exacta para evitar daño de IMEI o brick irreversible.",
            possibleCauses = listOf(
                "Corrupción de particiones del sistema por actualización interrumpida o corte de energía.",
                "Botón de encendido en corto o batería deficiente que reinicia al pedir pico de corriente en el logo.",
                "Bloqueo de seguridad por cuenta Google (FRP), cuenta Mi o iCloud tras restablecimiento.",
                "Firmware incompatible o degradación física de la memoria interna eMMC / UFS."
            ),
            measurementAndDiagnosis = listOf(
                "Descartar primero botón de encendido en corto o batería deficiente (que reinicia el equipo al pedir pico de corriente en el logo) probando con fuente regulada o flex desconectado.",
                "Verificar si el equipo entra en modo Recovery, Fastboot, Download (Samsung) o EDL (Qualcomm).",
                "Comprobar que la PC detecte el puerto USB de forma estable en Administrador de Dispositivos e identificar modelo exacto, CSC y versión de binario."
            ),
            requiredTools = listOf(
                "Cable USB de datos certificado de buena calidad",
                "PC con drivers oficiales (Samsung USB, MediaTek, Qualcomm, iTunes/3uTools)",
                "Herramientas de flasheo (Odin, SP Flash Tool, MiFlash, 3uTools)",
                "Cargador o fuente para asegurar batería al 50% o más"
            ),
            safeStepByStep = listOf(
                "Consultar al cliente si necesita respaldar fotos/chats antes de realizar cualquier proceso que borre particiones de usuario.",
                "Descartar falla física (botón Power o batería <3.7V) y asegurar al menos 50% de carga en batería antes de iniciar el flasheo.",
                "Verificar el binario, modelo exacto y región del firmware antes de flashear para no corromper el módem/IMEI ni dejar el equipo brickeado.",
                "Conectar el dispositivo en modo Download / Fastboot / EDL / Recovery mediante cable USB certificado conectado directo a puerto de la placa madre de la PC.",
                "Ejecutar el flasheo en Odin, SP Flash Tool, MiFlash o 3uTools sin interrumpir la conexión ni cerrar la herramienta.",
                "Aguardar el primer arranque completo, comprobar IMEI (*#06#), conectividad Wi-Fi y estado de cuentas."
            )
        ),
        DiagnosticGuide(
            category = DiagnosticCategory.SIGNAL_WIFI,
            urgentWarning = "Prueba SIEMPRE la señal y Wi-Fi con la tapa trasera o marco superior/inferior atornillado: muchos equipos usan pines de antena contra la carcasa y pierden señal abiertos.",
            possibleCauses = listOf(
                "Cable coaxial de antena desconectado, mordido o cortado tras un golpe o reparación anterior.",
                "Pines elásticos de antena en la placa doblados o sin contacto con la carcasa trasera.",
                "Subplaca de carga genérica sin filtros ni línea RF completa.",
                "Pines del lector SIM sulfatados o falla del circuito Baseband / Módem / IC Wi-Fi."
            ),
            measurementAndDiagnosis = listOf(
                "Marcar *#06# para verificar que el IMEI esté presente (si dice Null o desconocido, diagnosticar falla de baseband/módem).",
                "Revisar en Ajustes la Versión de Banda Base y si activa correctamente Wi-Fi y Bluetooth.",
                "Inspeccionar si el cable coaxial de antena está desconectado, mordido o cortado, y medir continuidad de punta a punta con multímetro.",
                "Verificar caída de tensión en los pines del lector SIM bajo microscopio."
            ),
            requiredTools = listOf(
                "Multímetro digital (continuidad en cable coaxial y diodo)",
                "Microscopio de inspección",
                "Estación de aire caliente (360°C)",
                "Flux y malla desoldante",
                "Pinzas de precisión y tarjeta SIM funcional de prueba"
            ),
            safeStepByStep = listOf(
                "Probar con otro chip/SIM funcional y marcar *#06# para confirmar lectura válida de IMEI y banda base.",
                "Desconectar batería, revisar visualmente conectores IPEX y verificar continuidad de punta a punta en el cable coaxial (descartar corte o derivación a masa).",
                "Revisar y limpiar los contactos de los pines de antena de la placa que apoyan contra la carcasa trasera o marco (enderezar suavemente si están aplastados).",
                "Si la falla comenzó tras cambiar el pin/placa de carga, comparar los componentes RF respecto a la subplaca original.",
                "Si hay soldaduras frías o sulfato en lector SIM / filtros RF, limpiar y resoldar con flux y aire caliente a 360°C protegiendo conectores plásticos.",
                "Atornillar tapa/marco completo antes de realizar la prueba final de llamadas, datos móviles y alcance de Wi-Fi/Bluetooth."
            )
        ),
        DiagnosticGuide(
            category = DiagnosticCategory.CAMERAS_SENSORS,
            urgentWarning = "NUNCA toques el lente interno ni el sensor CMOS con hisopos ni alcohol. En iPhone, el módulo de cámara frontal y Face ID están vinculados criptográficamente a la placa madre.",
            possibleCauses = listOf(
                "Vidrio protector externo rayado, opaco o con suciedad interna.",
                "Módulo de cámara desconectado, dañado por caída o en corto (en varios modelos una cámara en corto bloquea la apertura de las demás).",
                "Motor de enfoque / estabilizador OIS trabado.",
                "Sensor de proximidad obstruido por pegamento de pantalla, polvo o falta de gomita difusora."
            ),
            measurementAndDiagnosis = listOf(
                "Revisar si el vidrio protector externo está rayado o sucio antes de desarmar.",
                "Probar cámara frontal, trasera y gran angular por separado (una cámara en corto puede provocar pantalla negra al abrir la app en todas).",
                "Verificar el sensor de proximidad realizando una llamada de prueba o test de sensores y comprobar que no haya fuga de pegamento sobre su ventana.",
                "Inspeccionar conectores FPC de cámaras bajo microscopio y medir caída de tensión en sus pines."
            ),
            requiredTools = listOf(
                "Pinzas antiestáticas de punta curva",
                "Aire comprimido o pera de aire (sin solventes)",
                "Microscopio de inspección",
                "Cinta Kapton protectora y multímetro en diodo"
            ),
            safeStepByStep = listOf(
                "Descartar primero suciedad o rayaduras en el vidrio externo de cámara y verificar que no haya vidrio protector tapando el sensor de proximidad.",
                "Desconectar SIEMPRE la batería antes de desenchufar o conectar cualquier módulo de cámara.",
                "Proteger los lentes con cinta Kapton durante todo el desarme para evitar polvo, pelusa o huellas sobre el sensor óptico.",
                "Probar conectando cada módulo de cámara de forma individual para identificar si alguno en corto bloquea las demás.",
                "En iPhone, recordar que el módulo de cámara frontal/Face ID está vinculado a la placa madre: manipular con extremo cuidado sin tocar ni mojar el proyector.",
                "Si hubiera polvo suelto, usar únicamente pera de aire (NUNCA hisopos ni alcohol en el lente interno); verificar enfoque, flash y proximidad al cerrar."
            )
        ),
        DiagnosticGuide(
            category = DiagnosticCategory.BUTTONS_FINGERPRINT,
            urgentWarning = "Ten EXTREMO cuidado al abrir tapas traseras con púa o lámina: los flex de huella dactilar lateral son muy frágiles y se cortan con facilidad en el borde del marco.",
            possibleCauses = listOf(
                "Pulsador micro-switch en corto o sulfatado provocando reinicios continuos o entrada directa al modo Recovery.",
                "Flex de encendido/volumen rasgado, doblado o con pistas partidas.",
                "Flex del lector de huella lateral dañado al abrir la tapa trasera o por humedad.",
                "Botón externo desgastado, hundido o desalineado del marco."
            ),
            measurementAndDiagnosis = listOf(
                "Medir continuidad con el multímetro en los pines del pulsador: debe pitar SOLO al presionar (si pita sin presionar está en corto y hace que el equipo se reinicie solo).",
                "Inspeccionar bajo lupa/microscopio el estado del flex de huella lateral y los contactos dorados de presión en la placa madre.",
                "Verificar en el sistema si el lector biométrico aparece disponible o si arroja error de hardware tras un golpe o apertura."
            ),
            requiredTools = listOf(
                "Multímetro digital (modo continuidad)",
                "Cautín de punta fina (C210 o T12)",
                "Flux y estaño fino",
                "Pinzas de precisión y alcohol isopropílico",
                "Pegamento B7000"
            ),
            safeStepByStep = listOf(
                "Al abrir la tapa trasera, deslizar la púa plástica superficialmente evitando introducirla de más en la zona lateral donde pasa el flex de huella/botones.",
                "Desconectar batería y medir continuidad en cada pulsador del flex (solo debe cerrar circuito al presionar).",
                "Si el botón está sulfatado, limpiar con alcohol isopropílico o reemplazar el micro-switch con cautín C210/T12 y flux, o cambiar el flex completo.",
                "Limpiar los contactos dorados del marco y de la placa madre donde asienta el flex; verificar alineación del botón plástico externo.",
                "Si se reemplaza botón/marco suelto, fijar con una mínima aplicación de pegamento B7000 sin manchar el pulsador ni el sensor de huella.",
                "Confirmar encendido normal, botones de volumen sin trabas y reconocimiento correcto de huella dactilar."
            )
        ),
        DiagnosticGuide(
            category = DiagnosticCategory.MICROSOLDERING,
            urgentWarning = "Retira SIEMPRE cámaras, micrófonos y componentes plásticos antes de aplicar aire caliente. Usa estaño 138°C (baja fusión) para retirar FPC o blindajes sin arrancar pistas.",
            possibleCauses = listOf(
                "Sulfato oculto o fisuras en las soldaduras de conectores FPC por golpes o torsión de placa.",
                "Componentes SMD volados (filtros, bobinas o condensadores) al manipular conectores con herramientas metálicas.",
                "Líneas de datos o alimentación abiertas debajo de conectores FPC o blindajes metálicos.",
                "Pines de conector FPC deformados o quemados por conectar flex con batería energizada."
            ),
            measurementAndDiagnosis = listOf(
                "Realizar inspección visual exhaustiva bajo microscopio trinocular buscando sulfato, fisuras en soldaduras de conectores FPC o componentes volados tras un golpe.",
                "Medir caída de tensión en escala de diodos (punta roja a tierra y punta negra a la línea) pin por pin comparando con valores de referencia para identificar líneas abiertas (OL) o en corto.",
                "Comprobar integridad de filtros en serie y bobinas acopladas antes de desmontar circuitos integrados."
            ),
            requiredTools = listOf(
                "Microscopio trinocular",
                "Estación de aire caliente con boquillas finas",
                "Cautín de microsoldadura (JBC/Sugon/Aifen C115-C210)",
                "Estaño en pasta 138°C (baja fusión) y 183°C",
                "Cinta Kapton, disipador térmico, flux y alcohol isopropílico"
            ),
            safeStepByStep = listOf(
                "Retirar cámaras, micrófonos y plásticos cercanos y cubrir componentes adyacentes con cinta Kapton y disipador térmico antes de dar calor.",
                "Para desmontar conectores FPC dañados o blindajes metálicos sin estrés ni arrancar pistas de la placa madre, aplicar aleación de baja fusión (estaño en pasta 138°C) con flux.",
                "Limpiar cuidadosamente los pads con malla desoldante y reconstruir pistas arrancadas si es necesario con hilo de cobre fino y máscara UV.",
                "Aplicar estaño en pasta de 183°C de manera uniforme, alinear el nuevo conector FPC o filtro bajo el microscopio y soldar controlando el flujo de aire.",
                "Limpiar siempre todos los restos de flux con alcohol isopropílico y cepillo suave al finalizar.",
                "Medir nuevamente caída de tensión (escala de diodos) en cada pin respecto a tierra para confirmar soldadura perfecta antes de energizar."
            )
        ),
        DiagnosticGuide(
            category = DiagnosticCategory.DATA_RECOVERY,
            urgentWarning = "REGLA CRÍTICA DE DATOS: NUNCA restaures ni flashees software si el cliente necesita fotos o contactos (borra y reescribe las llaves de cifrado UFS/eMMC de forma irreversible).",
            possibleCauses = listOf(
                "Equipo destruido físicamente (pantalla estallada o chasis doblado) con placa madre funcional.",
                "Cortocircuito en línea secundaria o periférico (cámara/flex de carga) impidiendo el arranque.",
                "Pantalla que da imagen pero tiene táctil dañado tras caída.",
                "Placa madre fisurada o dañada con memoria UFS/eMMC y CPU físicamente sanos."
            ),
            measurementAndDiagnosis = listOf(
                "Verificar bajo microscopio que la memoria interna (UFS/eMMC) y el procesador (CPU) no estén fisurados ni con soldaduras reventadas por impacto.",
                "Medir con multímetro en escala de diodo/continuidad que no haya cortos en líneas principales (VBAT/VPH_PWR) antes de intentar encender temporalmente.",
                "Probar consumo en fuente de laboratorio desconectando todos los periféricos (cámaras, subplaca, botones) dejando solo placa base + pantalla de prueba."
            ),
            requiredTools = listOf(
                "Fuente de laboratorio regulada",
                "Multímetro digital",
                "Pantalla de prueba (test screen)",
                "Batería funcional cargada",
                "Adaptador OTG + mouse USB (si da imagen sin táctil)"
            ),
            safeStepByStep = listOf(
                "NO restaurar, NO formatear ni flashear software bajo ninguna circunstancia (eliminaría la información de forma definitiva).",
                "Desarmar y desconectar periféricos prescindibles (cámaras, subplaca) y medir líneas principales para descartar cortos antes de energizar.",
                "Conectar una pantalla de prueba y batería funcional cargada para verificar si el equipo logra iniciar al sistema.",
                "Si la pantalla da imagen pero el táctil no responde, conectar un adaptador OTG con un mouse USB de PC para ingresar el PIN y respaldar archivos a la nube o PC.",
                "Si la placa está muerta por corto externo, reparar únicamente lo mínimo indispensable para que logre encender y extraer el respaldo.",
                "En placas partidas o irrecuperables con CPU/memoria sanos, evaluar swap (trasplante) de CPU + memoria UFS/eMMC emparejados a una placa donante sana."
            )
        ),
        DiagnosticGuide(
            category = DiagnosticCategory.IDLE_DRAIN_HEAT,
            urgentWarning = "PELIGRO DE DAÑO AL CPU: NUNCA inyectes voltaje alto en líneas de CPU/RAM. Usa máximo 1.0V a 1.8V con corriente baja limitada para no quemar el procesador.",
            possibleCauses = listOf(
                "Capacitores cerámicos con fuga parcial en líneas principales (VBAT / VDD_MAIN / VPH_PWR).",
                "IC de carga dañado por cargadores genéricos o picos de tensión (Tristar/Hydra en iPhone, OVP/PMIC en Android).",
                "Amplificadores de señal (PA) o IC de Wi-Fi en corto parcial consumiendo batería apagado.",
                "Residuos conductivos de humedad bajo blindajes generando fuga continua."
            ),
            measurementAndDiagnosis = listOf(
                "Conectar la placa madre a la fuente regulada en 4.0V SIN pulsar Power: si marca consumo mayor a 0.00A-0.01A, existe una fuga o corto parcial.",
                "Observar con cámara térmica o aplicar humo de Rosin / alcohol isopropílico para detectar el primer punto que evapora o calienta.",
                "Medir caída de tensión (escala de diodos) en las líneas sospechosas antes y después de retirar cada componente."
            ),
            requiredTools = listOf(
                "Cámara térmica o técnica de Rosin (colofonia) / alcohol isopropílico",
                "Fuente de alimentación de laboratorio regulable",
                "Multímetro digital (escala de diodos y amperímetro)",
                "Microscopio de inspección",
                "Estación de aire caliente y cautín"
            ),
            safeStepByStep = listOf(
                "Conectar solo la placa base a la fuente regulada (4.0V) sin pulsar el botón de encendido y confirmar el consumo anómalo en reposo.",
                "Aplicar Rosin o alcohol isopropílico (o revisar con cámara térmica) para identificar qué componente calienta primero (capacitores principales, Tristar/Hydra, OVP/PMIC o PA).",
                "Si se requiere inyección de tensión controlada en una línea con fuga, respetar estrictamente un máximo de 1.0V-1.8V con corriente baja en líneas de CPU.",
                "Retirar el capacitor o circuito integrado sospechoso con temperatura controlada protegiendo componentes vecinos.",
                "Medir obligatoriamente en escala de diodos sobre los pads donde estaba el componente para confirmar que volvió la lectura normal.",
                "Verificar en la fuente regulada que el consumo en reposo haya caído a 0.00A antes de rearmar el equipo."
            )
        ),
        DiagnosticGuide(
            category = DiagnosticCategory.WIRELESS_NFC_SENSORS,
            urgentWarning = "CUIDADO AL ABRIR TAPAS DE VIDRIO: Introduce la púa plástica máximo 2 a 3 mm por el borde. Si la metes más adentro cortarás la bobina NFC/carga inalámbrica o el flex del termistor.",
            possibleCauses = listOf(
                "Bobina de carga inalámbrica / NFC cortada o rasgada al abrir tapa trasera de vidrio (Samsung S/Note, iPhone, Motorola Edge).",
                "Flex del termistor de batería dañado o desconectado (el teléfono muestra alerta de 'Temperatura baja/alta' y detiene la carga).",
                "Pines dorados de contacto entre la placa madre y la tapa trasera sulfatados, doblados o sin presión por tornillos flojos.",
                "Carcasa o tapa trasera de reemplazo sin lámina de cobre/bobina NFC transferida."
            ),
            measurementAndDiagnosis = listOf(
                "Medir continuidad con multímetro entre los pads de la bobina de carga inalámbrica y NFC: si marca abierto (OL), la pista de cobre está cortada.",
                "Revisar visualmente bajo lupa el estado del flex del termistor (muy común cuando el equipo avisa temperatura extrema al enchufar el cargador).",
                "Verificar que los contactos dorados elásticos de la placa madre estén limpios y alineados con los pads de la bobina."
            ),
            requiredTools = listOf(
                "Multímetro digital en modo continuidad",
                "Lupa o microscopio",
                "Cinta Kapton térmica",
                "Plancha calentadora (75-80°C)",
                "Púa plástica fina y alcohol isopropílico"
            ),
            safeStepByStep = listOf(
                "Calentar la tapa trasera de vidrio en plancha a 75-80°C para ablandar el adhesivo de fábrica.",
                "Deslizar la púa plástica introduciendo máximo 2-3 mm en los bordes para no cortar la bobina NFC/wireless ni el flex del termistor.",
                "Inspeccionar la bobina y medir continuidad entre sus pads con multímetro para confirmar que no esté abierta.",
                "Si aparece el cartel 'Temperatura baja/alta' al cargar, revisar el flex del termistor y su conector en placa o subplaca.",
                "Limpiar los pines dorados de contacto de la placa madre con alcohol isopropílico y asegurar el respaldo con cinta Kapton si es necesario.",
                "Colocar y ajustar TODOS los tornillos del marco medio (son los que hacen presión contra los contactos) antes de probar carga inalámbrica y NFC."
            )
        ),
        DiagnosticGuide(
            category = DiagnosticCategory.PREVENTIVE_MAINTENANCE,
            urgentWarning = "NO raspes los pines centrales del puerto USB-C/Lightning ni perfores micrófonos con agujas. Trabaja siempre sin batería conectada o con el equipo apagado.",
            possibleCauses = listOf(
                "Pelusa, tierra o residuos compactados en el fondo del puerto USB-C/Lightning impidiendo que el cable trabe y cargue firme.",
                "Rejillas de auricular y altavoz obstruidas por polvo, grasa o limaduras metálicas.",
                "Pasta térmica seca o desplazada en equipos gamer / gama alta provocando estrangulamiento térmico y recalentamiento en juegos.",
                "Mallas anti-polvo rotas o ausentes dejando ingresar suciedad a lentes y parlantes."
            ),
            measurementAndDiagnosis = listOf(
                "Inspeccionar bajo lupa o microscopio el fondo del conector de carga buscando pelusa comprimida al fondo de la cavidad.",
                "Verificar visualmente el estado de rejillas acústicas de auricular superior y parlante inferior.",
                "En equipos con sobrecalentamiento en juegos, revisar al abrir si la pasta térmica sobre el blindaje del procesador/cámara de vapor está reseca o cuarteada."
            ),
            requiredTools = listOf(
                "Pinzas finas antiestáticas",
                "Cepillo ESD de cerdas suaves",
                "Alcohol isopropílico y aire comprimido",
                "Masilla limpiadora para rejillas",
                "Pasta térmica nueva y malla anti-polvo de repuesto"
            ),
            safeStepByStep = listOf(
                "Apagar el equipo (y desconectar batería si está abierto) para trabajar sin corriente y evitar cortos en pines VBUS.",
                "Retirar la pelusa del fondo del puerto de carga raspando suavemente el suelo del conector con pinza fina SIN doblar ni rayar la lengüeta central de pines.",
                "Limpiar rejillas de auricular y parlante con cepillo ESD seco y masilla limpiadora (sin introducir objetos punzantes ni alcohol directo sobre micrófonos).",
                "Reemplazar mallas anti-polvo dañadas para proteger los parlantes y cámaras de futuros ingresos de suciedad.",
                "En equipos con disipador térmico o cámara de vapor, limpiar con alcohol la pasta térmica seca y aplicar una capa nueva uniforme antes de cerrar.",
                "Probar firmeza del cable al cargar, volumen de parlantes/auricular y temperatura estable antes de entregar."
            )
        )
    ).associateBy { it.category }

    fun allGuides(): List<DiagnosticGuide> =
        DiagnosticCategory.entries.mapNotNull { guides[it] }

    fun getGuide(category: DiagnosticCategory): DiagnosticGuide =
        guides.getValue(category)
}

data class WorkshopTip(
    val number: Int,
    val title: String,
    val message: String
)

object WorkshopTips {
    val tips: List<WorkshopTip> = listOf(
        WorkshopTip(
            number = 1,
            title = "Desconecta siempre la batería primero",
            message = "Antes de tocar pantalla, cámaras o subplaca, desconecta el flex de la batería para evitar cortos en líneas de backlight e imagen."
        ),
        WorkshopTip(
            number = 2,
            title = "Prueba módulos antes de pegar",
            message = "Prueba toda pantalla nueva conectada por fuera (sin quitar films ni sellos de garantía) durante unos minutos antes de aplicar pegamento."
        ),
        WorkshopTip(
            number = 3,
            title = "Máximo 2-3 mm en tapas de vidrio",
            message = "Al abrir tapas traseras con púa plástica, no la introduzcas más de 2-3 mm en los bordes para no cortar flex de huella, NFC o termistor."
        ),
        WorkshopTip(
            number = 4,
            title = "Revisa pelusa antes de cambiar el pin",
            message = "Antes de desoldar un puerto USB-C o Lightning que carga flojo, inspecciona el fondo con lupa: muchas veces es solo pelusa compactada."
        ),
        WorkshopTip(
            number = 5,
            title = "Protege micrófonos con cinta Kapton",
            message = "Cubre micrófonos MEMS, conectores plásticos y cámaras con cinta Kapton térmica antes de acercar la estación de aire caliente."
        ),
        WorkshopTip(
            number = 6,
            title = "Checklist completo en recepción",
            message = "Marca el estado de pantalla, cámaras, audio, carga y señal delante del cliente al recibir el equipo para evitar reclamos posteriores."
        ),
        WorkshopTip(
            number = 7,
            title = "Protocolo inmediato en equipos mojados",
            message = "Si entra un equipo mojado, no lo enciendas ni lo enchufes al cargador: desármalo rápido, desconecta batería y limpia con alcohol al 99%."
        )
    )

    fun nextIndex(currentIndex: Int): Int =
        if (tips.isEmpty()) 0 else (currentIndex + 1) % tips.size
}
