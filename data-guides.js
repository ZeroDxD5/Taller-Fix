const TALLERFIX_DIAGNOSTIC_GUIDES = [
  {
    id: 'BATTERY',
    shortTitle: 'Batería',
    title: 'Batería',
    subtitle: 'Se descarga rápido, hinchada o no retiene carga',
    urgentWarning: 'REGLA DE ORO: Desconecta SIEMPRE el flex de la batería PRIMERO antes que cualquier otro flex. Nunca uses espátulas metálicas para despegar la batería.',
    possibleCauses: [
      'Degradación química natural por exceso de ciclos de carga.',
      'Batería hinchada por sobrecalentamiento, golpes o cargadores de mala calidad.',
      'Batería sobredescargada por debajo de 3.5V (el PMIC no la reconoce al conectar USB).',
      'Falso contacto o sulfato en el conector FPC de la batería.',
      'Consumo parásito en placa madre que drena la batería rápidamente en reposo.'
    ],
    measurementAndDiagnosis: [
      'Medir voltaje en bornes con multímetro en escala de 20V DC: debe estar entre 3.7V y 4.2V; si marca menos de 3.5V requiere reactivación controlada con fuente.',
      'Revisar consumo en reposo con fuente regulada (4.0V): con la pantalla apagada debe caer cerca de 0.00A - 0.02A.',
      'Controlar temperatura e integridad física del empaque (si presenta hinchazón u olor dulce químico, reemplazar de inmediato sin cargar).'
    ],
    requiredTools: [
      'Multímetro digital (20V DC)',
      'Fuente de alimentación / activador de baterías',
      'Plancha calentadora (70-80°C)',
      'Alcohol isopropílico',
      'Espátula plástica o naipe flexible',
      'Cinta doble faz o pegamento T7000/B7000'
    ],
    safeStepByStep: [
      'Calentar la tapa trasera en plancha a 75°C durante 2-3 minutos para ablandar el adhesivo.',
      'Retirar la tapa trasera cuidadosamente, quitar tornillos y desmontar el blindaje superior.',
      'REGLA DE ORO: Desconectar el flex de la batería PRIMERO antes que pantalla, subplaca o cámaras.',
      'Aplicar alcohol isopropílico alrededor de los bordes de la batería para ablandar el pegamento sin inundar la pantalla.',
      'Levantar suavemente con espátula plástica o naipe (NUNCA metálica para evitar perforación e incendio).',
      'Limpiar restos de adhesivo, fijar la batería nueva con cinta doble faz, conectar al final y verificar carga.'
    ]
  },
  {
    id: 'CHARGING_PORT',
    shortTitle: 'Carga / Pin',
    title: 'Pin o Placa de Carga',
    subtitle: 'No carga, carga lento o falso contacto',
    urgentWarning: 'Antes de aplicar calor para cambiar un pin soldado, protege el micrófono MEMS y conectores plásticos cercanos con cinta Kapton térmica.',
    possibleCauses: [
      'Pelusa, polvo compactado o sulfato dentro del puerto USB-C / Lightning.',
      'Pines internos doblados o soldaduras fisuradas por tirones del cable.',
      'Flex main (interconexión subplaca-placa madre) dañado o desconectado por caída.',
      'Líneas de datos D+/D- o CC abiertas (carga muy lento o solo de un lado del USB-C).',
      'Falla en circuito integrado de carga (IC de carga / OVP / PMIC).'
    ],
    measurementAndDiagnosis: [
      'Inspeccionar el puerto con lupa o microscopio buscando pelusa comprimida en el fondo, pines quebrados o sulfato.',
      'Medir con tester USB en serie: el consumo normal oscila entre 1.0A y 2.0A (o 9V en carga rápida).',
      'Medir continuidad y voltaje de 5V (VBUS) desde la placa de carga por el flex main hasta el conector de placa madre.',
      'Medir caída de tensión en escala de diodo (punta roja a tierra) en pines VBUS, D+, D-, CC1/CC2.'
    ],
    requiredTools: [
      'Tester USB (voltaje y amperaje)',
      'Multímetro digital',
      'Lupa o microscopio',
      'Estación de aire caliente (350-380°C) y cautín',
      'Flux, malla desoldante y estaño en pasta',
      'Cinta Kapton térmica y alcohol isopropílico'
    ],
    safeStepByStep: [
      'Descartar primero limpieza de pin retirando pelusa compactada con pinza fina y alcohol (batería desconectada).',
      'Desmontar módulo inferior, desconectar batería primero y retirar la subplaca de carga.',
      'Proteger micrófono, filtros y plásticos cercanos con doble capa de cinta Kapton antes de dar calor.',
      'Aplicar flux y retirar el pin dañado a 350-380°C; limpiar pads con malla desoldante y estañar con pasta nueva.',
      'Si reemplazas placa de carga completa, verificar calidad de componentes y líneas D+/D- para conservar carga rápida.',
      'Probar con tester USB verificando 5V/9V y consumo estable de 1A-2A antes de cerrar el equipo.'
    ]
  },
  {
    id: 'NO_POWER',
    shortTitle: 'No enciende',
    title: 'No Enciende / Cortocircuito',
    subtitle: 'Equipo muerto, consumo anormal o reinicios',
    urgentWarning: 'Nunca conectes un equipo sospechoso de cortocircuito directo a una batería cargada sin medir antes en fuente regulada con límite de corriente.',
    possibleCauses: [
      'Cortocircuito en línea primaria (VBAT / VPH_PWR / VDD_MAIN) por capacitor cerámico en fuga.',
      'Batería por debajo de 3.5V o flex de encendido (Power) dañado/presionado.',
      'Falla de cristal oscilador o líneas de encendido hacia el PMIC (consumo congelado en 50-100mA).',
      'Corto en línea secundaria después de pulsar Power (consumo alto inmediato al dar encendido).',
      'Corrupción de software/bootloader o memoria eMMC/UFS dañada.'
    ],
    measurementAndDiagnosis: [
      'Conectar placa madre a fuente regulada (4.0V / 2A límite) ANTES de pulsar Power: si consume sin presionar el botón, hay corto en línea primaria.',
      'Si marca 0.00A antes de pulsar, presionar Power 2 segundos: si queda fijo en 50-100mA al soltar, revisar cristal oscilador, PMIC o software.',
      'Medir impedancia y escala de diodo en bornes del conector de batería respecto a tierra.'
    ],
    requiredTools: [
      'Fuente de alimentación de laboratorio regulable',
      'Multímetro en modo continuidad y diodo',
      'Cámara térmica o Rosin (colofonia) + cautín',
      'Microscopio de inspección',
      'Cable boot de pruebas'
    ],
    safeStepByStep: [
      'Descartar batería descargada (<3.5V) o falla de pantalla antes de intervenir la placa.',
      'Conectar solo la placa madre a la fuente regulada en 4.0V / 2A y verificar consumo inicial en reposo.',
      'Si hay corto en línea primaria, cubrir la zona sospechosa con humo de Rosin o observar con cámara térmica.',
      'Inyectar voltaje controlado empezando bajo (1.0V a 3.8V con límite de corriente) para localizar el componente que calienta.',
      'Retirar el componente en corto, verificar desaparición de derivación a tierra y confirmar consumo 0A en reposo.',
      'Si queda fijo en 50-100mA al dar Power, revisar cristal oscilador, voltajes buck del PMIC y detección USB en PC.'
    ]
  },
  {
    id: 'SCREEN_MODULE',
    shortTitle: 'Pantalla',
    title: 'Pantalla / Módulo',
    subtitle: 'Roto, sin imagen, sin luz o táctil fallando',
    urgentWarning: 'Prueba SIEMPRE el módulo repuesto conectado por fuera ANTES de aplicar pegamento y ANTES de retirar sellos o films de garantía.',
    possibleCauses: [
      'Rotura del panel OLED/LCD interno por golpe o torsión del chasis.',
      'Flex del módulo cortado o conector FPC flojo tras una caída.',
      'Falla del circuito de Backlight en la placa madre (imagen tenue a trasluz pero sin luz).',
      'Suciedad o restos de vidrio bajo la pantalla nueva provocando presión puntual y manchas blancas.'
    ],
    measurementAndDiagnosis: [
      'Iluminar la pantalla encendida en ángulo a trasluz: si se ve imagen oscura sin luz de fondo, diagnosticar Backlight.',
      'Inspeccionar pines del conector FPC en placa con lupa buscando corrosión, estaño frío o pines doblados.',
      'Conectar el módulo nuevo por fuera (batería desconectada al enchufar) y probar brillo, colores, táctil completo y proximidad.'
    ],
    requiredTools: [
      'Plancha calentadora a 80°C',
      'Espátula fina o lámina plástica',
      'Alcohol isopropílico',
      'Pegamento T7000 negro o B7000 transparente',
      'Prensas o bandas elásticas de sujeción'
    ],
    safeStepByStep: [
      'Calentar la pantalla dañada en plancha a 80°C, despegar con cuidado y desconectar la batería primero antes de retirar el flex.',
      'Limpiar meticulosamente todo resto de vidrio astillado, polvo y pegamento viejo del marco antes de asentar el módulo nuevo.',
      'Probar el repuesto conectado por fuera antes de pegar o quitar sellos de garantía.',
      'Desconectar la batería, aplicar cordón fino y continuo de T7000/B7000 en el marco sin tapar sensores ni cámara frontal.',
      'Asentar suavemente sin presionar el centro del cristal y colocar prensas o bandas con presión moderada.',
      'Dejar curar el adhesivo 30-45 minutos, limpiar excedentes con alcohol y verificar todas las funciones.'
    ]
  },
  {
    id: 'WATER_DAMAGE',
    shortTitle: 'Mojado',
    title: 'Equipo Mojado / Humedad',
    subtitle: 'Contacto con líquidos, humedad o sulfatación',
    urgentWarning: 'PROTOCOLO URGENTE: NO intentes encender el equipo ni lo conectes al cargador. Cada segundo con corriente acelera la electrólisis y destruye pistas.',
    possibleCauses: [
      'Ingreso de agua, humedad ambiental o líquidos salinos/azucarados.',
      'Electrólisis activa entre líneas de voltaje positivas y tierra generando sulfato verde/blanco.',
      'Corrosión oculta debajo de blindajes metálicos y circuitos BGA.',
      'Condensación en lentes de cámaras o cortocircuito en flex de carga y pantalla.'
    ],
    measurementAndDiagnosis: [
      'Revisar conectores FPC (batería, pantalla, subplaca) con microscopio buscando sulfato u oxidación.',
      'Comprobar con multímetro que no haya corto en bornes de batería ni en líneas principales antes de dar tensión.',
      'Una vez limpia y seca la placa, conectar a fuente regulada (4.0V) vigilando el consumo antes de probar pantalla o batería.'
    ],
    requiredTools: [
      'Alcohol isopropílico de alta pureza (99%)',
      'Cepillo antiestático ESD de cerdas suaves',
      'Batea ultrasónica (solo placa sin cámaras)',
      'Estación de aire caliente para secado suave (100-110°C)',
      'Multímetro y fuente de laboratorio'
    ],
    safeStepByStep: [
      'NO intentar encender ni conectar cargador; desarmar el dispositivo inmediatamente.',
      'Desconectar el flex de la batería apenas se acceda a la placa madre y retirar la bandeja SIM.',
      'Retirar módulos de cámaras (NUNCA sumergir cámaras en alcohol ni batea), micrófonos expuestos y blindajes removibles.',
      'Cepillar suavemente todas las zonas con sulfato usando alcohol isopropílico 99% y cepillo ESD.',
      'Secar completamente la placa y conectores con aire tibio moderado (<110°C) evitando derretir plásticos.',
      'Medir impedancias y consumos en fuente antes de reconectar la batería o la pantalla.'
    ]
  },
  {
    id: 'AUDIO',
    shortTitle: 'Audio',
    title: 'Audio (Micrófono / Parlante)',
    subtitle: 'Micrófono, auricular de llamada o altavoz',
    urgentWarning: 'Nunca perfores con agujas el orificio del micrófono ni dejes entrar alcohol isopropílico directo dentro de micrófonos MEMS.',
    possibleCauses: [
      'Rejillas de auricular o altavoz tapadas con polvo, maquillaje o limadura metálica.',
      'Parlante o auricular con bobina quemada / abierta.',
      'Orificio del micrófono obstruido o micrófono MEMS dañado por humedad o calor excesivo.',
      'Contactos de presión sucios entre módulo parlante y placa, o falla en flex inferior / Codec de audio.'
    ],
    measurementAndDiagnosis: [
      'Inspeccionar y limpiar rejillas obstruidas antes de desarmar o cambiar componentes.',
      'Medir impedancia del parlante o auricular con multímetro en Ohms: valor típico entre 8 y 32 Ohms (OL = abierto).',
      'Verificar caída de tensión (escala de diodo) en las líneas del micrófono y pads del altavoz.',
      'Aislar la falla probando grabadora de voz, llamada en altavoz y auriculares.'
    ],
    requiredTools: [
      'Multímetro digital (Ohms y diodo)',
      'Lupa o microscopio',
      'Cepillo antiestático seco y masilla limpiadora',
      'Cautín / aire caliente y cinta Kapton'
    ],
    safeStepByStep: [
      'Limpiar cuidadosamente las rejillas externas e internas con cepillo seco y masilla limpiadora.',
      'Desconectar batería, desmontar parlante/auricular y medir su resistencia (entre 8 y 32 Ohms).',
      'Limpiar los contactos dorados de la placa/subplaca donde apoya el altavoz y enderezar pestañas suavemente.',
      'Si cambias un micrófono MEMS soldado: proteger la zona con Kapton, sin líquido en el puerto acústico y con temperatura controlada.',
      'Verificar caída de tensión en los pads del micrófono antes de soldar el repuesto.',
      'Realizar pruebas de grabación de audio, timbre de llamada y auricular antes del sellado final.'
    ]
  },
  {
    id: 'GLASS_OCA',
    shortTitle: 'Glass / Visor',
    title: 'Cambio de Glass / Visor',
    subtitle: 'Pantalla da imagen y táctil perfecto, solo vidrio roto',
    urgentWarning: 'ADVERTENCIA AL CLIENTE: Verifica que no haya manchas negras, líneas ni zonas muertas en el táctil y advierte por escrito el riesgo de rotura del panel OLED/LCD.',
    possibleCauses: [
      'Impacto frontal que astilló únicamente el cristal protector exterior sin perforar el panel OLED/LCD.',
      'Despegue de lámina OCA en esquinas o bordes por golpes previos o calor.',
      'Microgrietas que dejan pasar humedad o polvo hacia el polarizador.'
    ],
    measurementAndDiagnosis: [
      'Verificar sobre fondo blanco, gris y colores sólidos que no existan manchas negras, líneas ni puntos muertos.',
      'Probar el táctil recorriendo toda la superficie para descartar zonas muertas antes de aceptar el trabajo.',
      'Inspeccionar bordes curvos/flexibles evaluando si el polarizador fue afectado.'
    ],
    requiredTools: [
      'Plancha separadora con succión (80-90°C)',
      'Hilo de molibdeno (0.03mm o 0.04mm)',
      'Removedor de OCA y paños libres de pelusa',
      'Torno/dremel para limpiar OCA',
      'Laminadora y autoclave (5-6 bar)',
      'Molde de alineación y glass con OCA'
    ],
    safeStepByStep: [
      'Cubrir todo el vidrio roto con cinta transparente firme para contener astillas al pasar el hilo.',
      'Colocar la pantalla en la plancha separadora con succión a 85°C hasta temperatura uniforme.',
      'Pasar el hilo de molibdeno (0.03-0.04mm) bien pegado al vidrio roto evitando tocar el polarizador.',
      'Limpiar residuos de OCA con torno a baja velocidad, removedor y paño sin pelusa hasta dejar espejo limpio.',
      'Alinear en molde libre de polvo y asentar el glass nuevo con OCA.',
      'Laminar y llevar a autoclave a 5-6 bar durante 10-15 minutos; probar imagen y táctil antes de pegar al marco.'
    ]
  },
  {
    id: 'SOFTWARE_FLASH',
    shortTitle: 'Software',
    title: 'Software, Flasheo y Cuentas',
    subtitle: 'Logo pegado / Bootloop, reinicios o sistema corrupto',
    urgentWarning: 'Antes de flashear o restaurar: consulta si el cliente necesita respaldo de datos y verifica binario/región exacta para evitar daño de IMEI o brick.',
    possibleCauses: [
      'Corrupción de particiones del sistema por actualización interrumpida o corte de energía.',
      'Botón de encendido en corto o batería deficiente que reinicia al pedir pico de corriente en el logo.',
      'Bloqueo de seguridad por cuenta Google (FRP), cuenta Mi o iCloud.',
      'Firmware incompatible o degradación física de la memoria interna eMMC / UFS.'
    ],
    measurementAndDiagnosis: [
      'Descartar primero botón de encendido en corto o batería deficiente probando con fuente regulada o flex desconectado.',
      'Verificar si entra en modo Recovery, Fastboot, Download (Samsung) o EDL (Qualcomm).',
      'Comprobar detección USB estable en PC e identificar modelo exacto, CSC y versión de binario.'
    ],
    requiredTools: [
      'Cable USB de datos certificado',
      'PC con drivers oficiales (Samsung, MTK, Qualcomm, Apple)',
      'Herramientas de flasheo (Odin, SP Flash Tool, MiFlash, 3uTools)',
      'Fuente o cargador (batería >= 50%)'
    ],
    safeStepByStep: [
      'Consultar si el cliente necesita respaldo previo antes de borrar particiones de usuario.',
      'Descartar falla física (botón Power o batería <3.7V) y asegurar al menos 50% de carga.',
      'Verificar binario, modelo exacto y región del firmware antes de flashear.',
      'Conectar en modo Download/Fastboot/EDL con cable certificado directo al puerto de la PC.',
      'Ejecutar flasheo sin interrumpir la conexión.',
      'Comprobar primer arranque, IMEI (*#06#), Wi-Fi y estado de cuentas.'
    ]
  },
  {
    id: 'SIGNAL_WIFI',
    shortTitle: 'Señal / WiFi',
    title: 'Señal, SIM y WiFi / Bluetooth',
    subtitle: 'Sin servicio, solo emergencias o WiFi débil',
    urgentWarning: 'Prueba SIEMPRE señal y WiFi con tapa trasera o marco atornillado: muchos equipos usan pines de antena contra la carcasa.',
    possibleCauses: [
      'Cable coaxial de antena desconectado, mordido o cortado tras golpe o reparación previa.',
      'Pines elásticos de antena en la placa doblados o sin contacto con la carcasa.',
      'Subplaca de carga genérica sin filtros ni línea RF completa.',
      'Pines del lector SIM sulfatados o falla en Baseband / Módem / IC Wi-Fi.'
    ],
    measurementAndDiagnosis: [
      'Marcar *#06# para verificar que el IMEI esté presente (Null/desconocido = falla baseband/módem).',
      'Revisar Versión de Banda Base en Ajustes y activación de Wi-Fi/Bluetooth.',
      'Inspeccionar cable coaxial y medir continuidad de punta a punta con multímetro.',
      'Verificar caída de tensión en pines del lector SIM bajo microscopio.'
    ],
    requiredTools: [
      'Multímetro digital (continuidad y diodo)',
      'Microscopio de inspección',
      'Estación de aire caliente (360°C)',
      'Flux, malla desoldante y SIM funcional'
    ],
    safeStepByStep: [
      'Probar con otro chip/SIM funcional y marcar *#06# para validar IMEI y banda base.',
      'Desconectar batería, revisar conectores IPEX y continuidad del cable coaxial.',
      'Limpiar y revisar contactos de pines de antena contra carcasa/marco.',
      'Si la falla inició tras cambio de subplaca de carga, comparar componentes RF respecto a la original.',
      'Si hay soldaduras frías o sulfato en lector SIM / filtros RF, resoldar protegiendo plásticos.',
      'Atornillar marco completo antes de probar llamadas, datos y alcance Wi-Fi.'
    ]
  },
  {
    id: 'CAMERAS_SENSORS',
    shortTitle: 'Cámaras',
    title: 'Cámaras y Sensores',
    subtitle: 'Cámara borrosa, no enfoca, pantalla negra o proximidad',
    urgentWarning: 'NUNCA toques el lente interno ni el sensor CMOS con hisopos ni alcohol. En iPhone, el módulo frontal/Face ID está vinculado a la placa.',
    possibleCauses: [
      'Vidrio protector externo rayado, opaco o con suciedad interna.',
      'Módulo de cámara desconectado, dañado o en corto (una cámara en corto puede bloquear todas).',
      'Motor de enfoque / estabilizador OIS trabado.',
      'Sensor de proximidad obstruido por pegamento, polvo o falta de gomita difusora.'
    ],
    measurementAndDiagnosis: [
      'Revisar vidrio protector externo antes de desarmar.',
      'Probar cámara frontal, trasera y gran angular por separado.',
      'Verificar sensor de proximidad con llamada de prueba y revisar ventana sin fugas de pegamento.',
      'Inspeccionar conectores FPC de cámaras y medir caída de tensión.'
    ],
    requiredTools: [
      'Pinzas antiestáticas de punta curva',
      'Pera de aire (sin solventes)',
      'Microscopio de inspección',
      'Cinta Kapton y multímetro en diodo'
    ],
    safeStepByStep: [
      'Descartar suciedad o rayaduras en vidrio externo y revisar sensor de proximidad.',
      'Desconectar SIEMPRE la batería antes de manipular módulos de cámara.',
      'Proteger lentes con cinta Kapton durante el desarme.',
      'Probar cada módulo de cámara individualmente para aislar módulos en corto.',
      'En iPhone manipular módulo frontal/Face ID con extremo cuidado sin mojar ni tocar el proyector.',
      'Usar solo pera de aire para polvo suelto; verificar enfoque, flash y proximidad al cerrar.'
    ]
  },
  {
    id: 'BUTTONS_FINGERPRINT',
    shortTitle: 'Botones / Huella',
    title: 'Botones, Flex Power y Huella Dactilar',
    subtitle: 'Botón en corto, no responde o falla lector biométrico',
    urgentWarning: 'Ten EXTREMO cuidado al abrir tapas traseras con púa o lámina: los flex de huella lateral son muy frágiles y se cortan fácil.',
    possibleCauses: [
      'Pulsador micro-switch en corto o sulfatado provocando reinicios continuos o modo Recovery.',
      'Flex de encendido/volumen rasgado, doblado o con pistas partidas.',
      'Flex del lector de huella lateral dañado al abrir la tapa trasera o por humedad.',
      'Botón externo desgastado, hundido o desalineado del marco.'
    ],
    measurementAndDiagnosis: [
      'Medir continuidad en pines del pulsador: debe pitar SOLO al presionar (si pita solo = está en corto).',
      'Inspeccionar flex de huella lateral y contactos dorados de presión bajo microscopio.',
      'Verificar en sistema si el lector biométrico aparece disponible.'
    ],
    requiredTools: [
      'Multímetro digital (continuidad)',
      'Cautín punta fina (C210 / T12)',
      'Flux, estaño fino y alcohol isopropílico',
      'Pinzas de precisión y pegamento B7000'
    ],
    safeStepByStep: [
      'Al abrir tapa trasera, deslizar púa superficialmente cuidando la zona lateral del flex de huella/botones.',
      'Desconectar batería y medir continuidad en cada pulsador.',
      'Si el botón está sulfatado o en corto, limpiar con alcohol o reemplazar micro-switch / flex completo.',
      'Limpiar contactos dorados de marco/placa y revisar alineación del botón externo.',
      'Fijar botón suelto con mínima cantidad de B7000 sin manchar el pulsador ni sensor.',
      'Confirmar encendido, volumen y reconocimiento de huella.'
    ]
  },
  {
    id: 'MICROSOLDERING',
    shortTitle: 'Microsoldadura',
    title: 'Microsoldadura y Placas',
    subtitle: 'FPC, filtros, líneas abiertas o blindajes',
    urgentWarning: 'Retira SIEMPRE cámaras, micrófonos y plásticos antes de dar aire caliente. Usa estaño 138°C (baja fusión) para desmontar FPC o blindajes sin arrancar pistas.',
    possibleCauses: [
      'Sulfato oculto o fisuras en soldaduras de conectores FPC por golpes o torsión.',
      'Componentes SMD volados (filtros, bobinas, capacitores) al manipular con herramientas metálicas.',
      'Líneas de datos o alimentación abiertas bajo conectores FPC o blindajes.',
      'Pines FPC quemados por conectar flex con batería energizada.'
    ],
    measurementAndDiagnosis: [
      'Inspección visual bajo microscopio buscando sulfato, fisuras en soldaduras FPC o componentes volados.',
      'Medir caída de tensión en escala de diodos (punta roja a tierra) pin por pin comparando valores de referencia (OL = línea abierta).',
      'Comprobar continuidad de filtros en serie y bobinas acopladas.'
    ],
    requiredTools: [
      'Microscopio trinocular',
      'Estación de aire caliente con boquillas finas',
      'Cautín de microsoldadura (C115-C210)',
      'Estaño en pasta 138°C y 183°C',
      'Cinta Kapton, disipador, flux y alcohol isopropílico'
    ],
    safeStepByStep: [
      'Retirar cámaras/plásticos y proteger componentes adyacentes con cinta Kapton y disipador térmico.',
      'Aplicar aleación 138°C con flux para desmontar FPC dañados o blindajes sin arrancar pads.',
      'Limpiar pads con malla desoldante y reconstruir pistas con hilo de cobre fino y máscara UV si hace falta.',
      'Aplicar estaño 183°C uniforme, alinear nuevo conector o filtro bajo microscopio y soldar controlando el aire.',
      'Limpiar todo resto de flux con alcohol isopropílico.',
      'Medir caída de tensión en cada pin antes de energizar la placa.'
    ]
  },
  {
    id: 'DATA_RECOVERY',
    shortTitle: 'Datos / Placa',
    title: 'Recuperación de Datos y Placas Muertas',
    subtitle: 'Equipos destruidos donde el cliente solo quiere fotos/contactos',
    urgentWarning: 'REGLA CRÍTICA DE DATOS: NUNCA restaures ni flashees software si el cliente necesita fotos o contactos (borra y reescribe el cifrado UFS/eMMC de forma irreversible).',
    possibleCauses: [
      'Equipo destruido físicamente (pantalla estallada o chasis doblado) con placa madre funcional.',
      'Cortocircuito en línea secundaria o periférico (cámara/flex de carga) impidiendo el arranque.',
      'Pantalla que da imagen pero tiene táctil dañado tras caída.',
      'Placa madre fisurada con memoria UFS/eMMC y CPU físicamente sanos.'
    ],
    measurementAndDiagnosis: [
      'Verificar bajo microscopio que la memoria (UFS/eMMC) y el CPU no estén fisurados ni con soldaduras reventadas.',
      'Medir con multímetro en escala de diodo/continuidad que no haya cortos en líneas principales (VBAT/VPH_PWR) antes de encender temporalmente.',
      'Probar consumo en fuente de laboratorio desconectando periféricos prescindibles (cámaras, subplaca, botones) con pantalla de prueba.'
    ],
    requiredTools: [
      'Fuente de laboratorio regulada',
      'Multímetro digital',
      'Pantalla de prueba (test screen)',
      'Batería funcional cargada',
      'Cable OTG + mouse USB (si da imagen sin táctil)'
    ],
    safeStepByStep: [
      'NO restaurar, formatear ni flashear software bajo ninguna circunstancia (borra los datos de forma permanente).',
      'Desarmar, desconectar periféricos secundarios y medir líneas principales para descartar cortos antes de energizar.',
      'Conectar pantalla de prueba y batería funcional cargada para intentar iniciar al sistema.',
      'Si la pantalla no da táctil pero sí imagen, conectar un adaptador OTG con un mouse USB de PC para desbloquear y subir archivos a la nube o PC.',
      'Si la placa está muerta por corto externo, reparar lo mínimo indispensable para que logre encender y respaldar.',
      'En placas irrecuperables con CPU/memoria sanos, evaluar swap (trasplante) de CPU + memoria a una placa donante sana.'
    ]
  },
  {
    id: 'IDLE_DRAIN_HEAT',
    shortTitle: 'Fuga / Calor',
    title: 'Consumo Excesivo / Calentamiento en Reposo',
    subtitle: 'Equipos que se descargan apagados o calientan mucho',
    urgentWarning: 'PELIGRO DE DAÑO AL CPU: NUNCA inyectes voltaje alto en líneas de CPU. Usa máximo 1.0V a 1.8V con corriente baja limitada para no quemar el procesador.',
    possibleCauses: [
      'Capacitores cerámicos con fuga parcial en líneas principales (VBAT / VDD_MAIN / VPH_PWR).',
      'IC de carga dañado por cargadores genéricos o picos de tensión (Tristar/Hydra en iPhone, OVP/PMIC en Android).',
      'Amplificadores de señal (PA) o IC Wi-Fi en corto parcial consumiendo batería apagado.',
      'Residuos conductivos de humedad bajo blindajes generando fuga continua.'
    ],
    measurementAndDiagnosis: [
      'Conectar la placa madre a fuente regulada (4.0V) SIN pulsar el botón de encendido: si consume más de 0.00A-0.01A, hay fuga o corto parcial.',
      'Observar con cámara térmica o aplicar humo de Rosin / alcohol isopropílico para ver qué componente evapora o calienta primero.',
      'Medir caída de tensión (escala de diodos) en las líneas sospechosas antes y después de retirar cada componente.'
    ],
    requiredTools: [
      'Cámara térmica o técnica de Rosin (colofonia) / alcohol isopropílico',
      'Fuente de laboratorio regulable',
      'Multímetro digital (escala de diodos)',
      'Microscopio de inspección',
      'Estación de aire caliente y cautín'
    ],
    safeStepByStep: [
      'Conectar solo la placa madre a la fuente regulada en 4.0V sin pulsar Power y confirmar consumo en reposo.',
      'Aplicar Rosin o alcohol isopropílico (o revisar con cámara térmica) para localizar qué componente calienta (capacitores principales, Tristar/Hydra, OVP/PMIC o PA).',
      'Si inyectas voltaje controlado, usar máximo 1.0V-1.8V con corriente baja en líneas de CPU.',
      'Retirar el capacitor o circuito sospechoso con temperatura controlada protegiendo componentes vecinos.',
      'Medir en escala de diodos sobre los pads al retirar el capacitor en corto para verificar que volvió la lectura normal.',
      'Comprobar en fuente regulada que el consumo en reposo caiga a 0.00A antes de probar y cerrar.'
    ]
  },
  {
    id: 'WIRELESS_NFC_SENSORS',
    shortTitle: 'Wireless / NFC',
    title: 'Carga Inalámbrica, NFC y Sensores de Tapa',
    subtitle: 'Fallas tras abrir tapas de vidrio en Samsung, iPhone o Motorola',
    urgentWarning: 'CUIDADO AL ABRIR TAPAS DE VIDRIO: Introduce la púa plástica máximo 2-3 mm en los bordes para no cortar la bobina NFC/wireless ni el flex del termistor.',
    possibleCauses: [
      'Bobina de carga inalámbrica / NFC cortada o rasgada al abrir tapa trasera de vidrio (Samsung S/Note, iPhone, Motorola Edge).',
      'Flex del termistor de batería dañado o desconectado (marca "Temperatura baja/alta" y detiene la carga).',
      'Pines dorados de contacto entre la placa madre y la tapa trasera sulfatados o sin presión por tornillos flojos.',
      'Tapa trasera de reemplazo sin lámina de cobre/bobina NFC transferida.'
    ],
    measurementAndDiagnosis: [
      'Medir continuidad con multímetro entre los pads de la bobina de carga inalámbrica y NFC: si no da continuidad, está cortada.',
      'Inspeccionar bajo lupa el flex del termistor de batería (especialmente si aparece alerta de temperatura baja/alta al cargar).',
      'Verificar que los pines dorados de contacto de la placa hagan buen apoyo contra la tapa trasera.'
    ],
    requiredTools: [
      'Multímetro en modo continuidad',
      'Lupa o microscopio',
      'Cinta Kapton térmica',
      'Plancha calentadora (75-80°C)',
      'Púa plástica fina y alcohol isopropílico'
    ],
    safeStepByStep: [
      'Calentar la tapa trasera de vidrio en plancha a 75-80°C para ablandar el adhesivo.',
      'Deslizar la púa plástica introduciendo máximo 2-3 mm en los bordes para no cortar la bobina NFC/wireless ni el flex del termistor.',
      'Medir continuidad entre los pads de la bobina de carga inalámbrica para descartar corte interno.',
      'Si marca temperatura baja/alta al cargar, revisar el flex del termistor y su conector en placa o subplaca.',
      'Limpiar los pines dorados de contacto de la placa con alcohol isopropílico y asegurar con cinta Kapton si es necesario.',
      'Atornillar TODOS los tornillos del marco medio para asegurar presión antes de probar carga inalámbrica y NFC.'
    ]
  },
  {
    id: 'PREVENTIVE_MAINTENANCE',
    shortTitle: 'Limpieza / Mant.',
    title: 'Mantenimiento Preventivo y Limpieza General',
    subtitle: 'Recalentamiento en juegos, carga floja por pelusa o audio bajo',
    urgentWarning: 'NO raspes ni dobles la lengüeta central de pines del puerto USB-C/Lightning ni eches alcohol directo sobre micrófonos MEMS.',
    possibleCauses: [
      'Pelusa compactada en el fondo del puerto USB-C/Lightning impidiendo conexión firme del cargador.',
      'Rejillas de parlantes y auricular obstruidas por polvo o limaduras metálicas.',
      'Pasta térmica seca en equipos gamer / gama alta provocando recalentamiento en juegos.',
      'Mallas anti-polvo rotas dejando entrar suciedad al interior.'
    ],
    measurementAndDiagnosis: [
      'Inspeccionar con microscopio o lupa el fondo del puerto de carga buscando pelusa compactada.',
      'Revisar visualmente obstrucciones en rejillas de parlantes y auricular superior.',
      'Al abrir equipos gamer o gama alta que recalientan en juegos, inspeccionar si la pasta térmica sobre el disipador está seca.'
    ],
    requiredTools: [
      'Pinzas finas antiestáticas',
      'Cepillo ESD de cerdas suaves',
      'Alcohol isopropílico y aire comprimido',
      'Masilla limpiadora para rejillas',
      'Pasta térmica y malla anti-polvo de repuesto'
    ],
    safeStepByStep: [
      'Apagar el equipo y desconectar la batería (si está abierto) para trabajar sin corriente.',
      'Retirar pelusa del fondo del puerto de carga raspando suavemente el suelo del conector SIN doblar ni rayar la lengüeta central de pines.',
      'Limpiar rejillas con cepillo ESD seco y masilla limpiadora (sin perforar ni echar alcohol directo a micrófonos).',
      'Colocar malla anti-polvo de repuesto si la original está dañada o despegada.',
      'En equipos con disipador térmico o cámara de vapor, limpiar la pasta térmica seca con alcohol y aplicar pasta nueva antes de sellar.',
      'Probar firmeza del cable al cargar, volumen de audio y temperatura antes de entregar.'
    ]
  }
];

function detectDiagnosticCategory(reportedIssue) {
  const normalized = String(reportedIssue || '')
    .toLowerCase()
    .normalize('NFD')
    .replace(/[\u0300-\u036f]/g, '');
  if (!normalized.trim()) return 'NO_POWER';

  const hasKeyword = (kw) => {
    if (kw.length <= 4 && !kw.includes(' ')) {
      const escaped = kw.replace(/[.*+?^${}()|[\]\\]/g, '\\$&');
      return new RegExp(`\\b${escaped}\\b`).test(normalized);
    }
    return normalized.includes(kw);
  };
  const matchesAny = (list) => list.some(hasKeyword);

  if (matchesAny(['mojado', 'mojo', 'mojar', 'agua', 'humedad', 'humedo', 'lluvia', 'liquido', 'sulfato', 'sulfatado', 'pileta', 'inodoro', 'cafe', 'cerveza'])) {
    return 'WATER_DAMAGE';
  }
  if (matchesAny(['recuperacion de datos', 'recuperar datos', 'recuperar fotos', 'rescatar fotos', 'rescatar datos', 'placa muerta', 'solo quiere fotos', 'solo contactos', 'swap', 'trasplante', 'otg', 'mouse usb', 'ufs', 'emmc'])) {
    return 'DATA_RECOVERY';
  }
  const deadSignals = ['sin imagen', 'no da imagen', 'mancha', 'rayas', 'modulo', 'negra', 'no funciona tactil'];
  if (matchesAny(['glass', 'visor', 'oca', 'solo vidrio', 'solo cristal', 'hilo de molibdeno', 'autoclave']) ||
      ((normalized.includes('vidrio roto') || normalized.includes('cristal roto')) && !matchesAny(deadSignals))) {
    return 'GLASS_OCA';
  }
  if (matchesAny(['software', 'flasheo', 'flashear', 'firmware', 'bootloop', 'logo pegado', 'se queda en el logo', 'no pasa del logo', 'en el logo', 'recovery', 'fastboot', 'download mode', 'odin', 'brick', 'brickeado', 'cuenta google', 'frp', 'cuenta mi', 'icloud', 'sistema corrupto', 'actualizacion'])) {
    return 'SOFTWARE_FLASH';
  }
  if (matchesAny(['microsoldadura', 'fpc', 'conector fpc', 'pista', 'pistas', 'blindaje', 'componente volado', 'bga', 'reballing', 'puente', 'jumper', 'caida de tension', 'placa madre', 'filtro', 'filtros'])) {
    return 'MICROSOLDERING';
  }
  if (matchesAny(['huella', 'dactilar', 'touch id', 'biometr', 'pulsador', 'micro switch', 'flex power', 'boton de encendido', 'boton encendido', 'boton volumen', 'subir volumen', 'bajar volumen', 'botones', 'boton en corto', 'boton roto', 'boton hundido'])) {
    return 'BUTTONS_FINGERPRINT';
  }
  if (matchesAny(['carga inalambrica', 'inalambrica', 'wireless', 'bobina', 'nfc', 'termistor', 'temperatura baja', 'temperatura alta', 'sensor de temperatura'])) {
    return 'WIRELESS_NFC_SENSORS';
  }
  if (matchesAny(['mantenimiento', 'preventivo', 'limpieza general', 'limpieza de puerto', 'pasta termica', 'recalienta en juegos', 'pelusa', 'malla anti-polvo', 'malla antipolvo', 'rejillas', 'carga flojo', 'disipador', 'camara de vapor'])) {
    return 'PREVENTIVE_MAINTENANCE';
  }
  if (matchesAny(['consumo excesivo', 'consumo en reposo', 'se descarga apagado', 'descarga apagado', 'calienta en reposo', 'calentamiento', 'sobrecalienta', 'calienta mucho', 'fuga', 'corto parcial', 'tristar', 'hydra', 'rosin', 'colofonia', 'camara termica'])) {
    return 'IDLE_DRAIN_HEAT';
  }
  if (matchesAny(['bateria', 'hinchada', 'inflada', 'inflado', 'se descarga', 'descarga rapido', 'no retiene', 'dura poco', 'porcentaje', 'pila'])) {
    return 'BATTERY';
  }
  if (matchesAny(['no carga', 'carga lento', 'carga falsa', 'pin de carga', 'puerto', 'cargador', 'usb', 'tipo c', 'type c', 'lightning', 'v8', 'placa de carga', 'subplaca', 'carga'])) {
    return 'CHARGING_PORT';
  }
  if (matchesAny(['pantalla', 'modulo', 'display', 'tactil', 'touch', 'vidrio', 'cristal', 'astillado', 'mancha', 'rayas', 'sin imagen', 'negra', 'no da imagen', 'oled', 'lcd', 'backlight'])) {
    return 'SCREEN_MODULE';
  }
  if (matchesAny(['microfono', 'mic', 'parlante', 'altavoz', 'auricular', 'audio', 'sonido', 'no suena', 'no escucho', 'no me escuchan', 'buzzer', 'speaker'])) {
    return 'AUDIO';
  }
  if (matchesAny(['senal', 'sin servicio', 'emergencia', 'sim', 'chip', 'red', 'imei', 'baseband', 'banda base', 'modem', 'antena', 'coaxial', 'wifi', 'wi-fi', 'bluetooth', '4g', '5g', 'lte'])) {
    return 'SIGNAL_WIFI';
  }
  if (matchesAny(['camara', 'camaras', 'lente', 'foto', 'borrosa', 'enfoque', 'no enfoca', 'flash', 'proximidad', 'face id', 'sensor', 'giroscopio'])) {
    return 'CAMERAS_SENSORS';
  }
  return 'NO_POWER';
}

if (typeof window !== 'undefined') {
  window.TALLERFIX_DIAGNOSTIC_GUIDES = TALLERFIX_DIAGNOSTIC_GUIDES;
  window.detectDiagnosticCategory = detectDiagnosticCategory;
}
if (typeof module !== 'undefined' && module.exports) {
  module.exports = {
    TALLERFIX_DIAGNOSTIC_GUIDES,
    detectDiagnosticCategory
  };
}
