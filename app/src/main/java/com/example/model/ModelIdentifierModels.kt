package com.example.model

import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import java.text.Normalizer

enum class ModelTechnicalBrand(val label: String) {
    SAMSUNG("Samsung"),
    MOTOROLA("Motorola"),
    XIAOMI("Xiaomi / Redmi / POCO"),
    IPHONE("iPhone")
}

data class DeviceModelTechEntry(
    val brand: ModelTechnicalBrand,
    val technicalCode: String,
    val commercialName: String,
    val variantNote: String = "",
    val keywords: String = ""
) {
    val searchDisplayName: String
        get() = commercialName
}

object ModelTechnicalCatalog {
    val entries: List<DeviceModelTechEntry> = listOf(
        // ==================== SAMSUNG ====================
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.SAMSUNG,
            technicalCode = "SM-A035M",
            commercialName = "Samsung Galaxy A03 (4G)",
            variantNote = "Módulo distinto al A03s (SM-A037M) y A03 Core (SM-A032M)",
            keywords = "a03 a035 sm-a035m"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.SAMSUNG,
            technicalCode = "SM-A037M",
            commercialName = "Samsung Galaxy A03s",
            variantNote = "Lector de huella lateral y USB-C; distinto al A03 normal",
            keywords = "a03s a037 sm-a037m"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.SAMSUNG,
            technicalCode = "SM-A042M",
            commercialName = "Samsung Galaxy A04e",
            variantNote = "2 cámaras traseras sin huella; verificar flex de módulo",
            keywords = "a04e a042 sm-a042m"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.SAMSUNG,
            technicalCode = "SM-A045M",
            commercialName = "Samsung Galaxy A04 (4G)",
            variantNote = "Distinto flex y cámara al A04s (SM-A047M) y A04e",
            keywords = "a04 a045 sm-a045m"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.SAMSUNG,
            technicalCode = "SM-A047M",
            commercialName = "Samsung Galaxy A04s",
            variantNote = "Triple cámara trasera + huella lateral",
            keywords = "a04s a047 sm-a047m"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.SAMSUNG,
            technicalCode = "SM-A055M",
            commercialName = "Samsung Galaxy A05 (4G)",
            variantNote = "Módulo 6.7\" sin huella lateral; distinto al A05s",
            keywords = "a05 a055 sm-a055m"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.SAMSUNG,
            technicalCode = "SM-A057M",
            commercialName = "Samsung Galaxy A05s",
            variantNote = "FHD+ 90Hz con huella lateral y triple cámara",
            keywords = "a05s a057 sm-a057m"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.SAMSUNG,
            technicalCode = "SM-A125M",
            commercialName = "Samsung Galaxy A12 (MediaTek)",
            variantNote = "Verificar versión de flex antes de pedir módulo (A125 vs A127)",
            keywords = "a12 a125 sm-a125m"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.SAMSUNG,
            technicalCode = "SM-A127M",
            commercialName = "Samsung Galaxy A12 Nacho (Exynos)",
            variantNote = "Placa Exynos; módulo compatible verificando revisión",
            keywords = "a12 nacho a127 sm-a127m"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.SAMSUNG,
            technicalCode = "SM-A135M",
            commercialName = "Samsung Galaxy A13 (4G)",
            variantNote = "4G: 4 cámaras traseras; módulo distinto al A13 5G (SM-A136M)",
            keywords = "a13 4g a135 sm-a135m"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.SAMSUNG,
            technicalCode = "SM-A136M",
            commercialName = "Samsung Galaxy A13 (5G)",
            variantNote = "5G: 3 cámaras traseras; repuestos distintos al A13 4G",
            keywords = "a13 5g a136 sm-a136m"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.SAMSUNG,
            technicalCode = "SM-A145M",
            commercialName = "Samsung Galaxy A14 (4G)",
            variantNote = "4G: distinto flex de carga y módulo respecto al A14 5G (SM-A146M)",
            keywords = "a14 4g a145 sm-a145m"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.SAMSUNG,
            technicalCode = "SM-A146M",
            commercialName = "Samsung Galaxy A14 (5G)",
            variantNote = "5G: verificar versión de placa y módulo distinto al 4G",
            keywords = "a14 5g a146 sm-a146m"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.SAMSUNG,
            technicalCode = "SM-A155M",
            commercialName = "Samsung Galaxy A15 (4G)",
            variantNote = "4G: pantalla Super AMOLED 90Hz; verificar marco 4G vs 5G",
            keywords = "a15 4g a155 sm-a155m"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.SAMSUNG,
            technicalCode = "SM-A156M",
            commercialName = "Samsung Galaxy A15 (5G)",
            variantNote = "5G: placa y sub-placa distintas al A15 4G",
            keywords = "a15 5g a156 sm-a156m"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.SAMSUNG,
            technicalCode = "SM-A225M",
            commercialName = "Samsung Galaxy A22 (4G)",
            variantNote = "4G: pantalla AMOLED 6.4\" (incompatible con A22 5G LCD)",
            keywords = "a22 4g a225 sm-a225m"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.SAMSUNG,
            technicalCode = "SM-A226B",
            commercialName = "Samsung Galaxy A22 (5G)",
            variantNote = "5G: pantalla LCD IPS 6.6\" (incompatible con A22 4G)",
            keywords = "a22 5g a226 sm-a226b"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.SAMSUNG,
            technicalCode = "SM-A235M",
            commercialName = "Samsung Galaxy A23 (4G)",
            variantNote = "4G: verificar pin de carga y módulo distinto al A23 5G",
            keywords = "a23 4g a235 sm-a235m"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.SAMSUNG,
            technicalCode = "SM-A236M",
            commercialName = "Samsung Galaxy A23 (5G)",
            variantNote = "5G: distinto flex principal respecto al A23 4G",
            keywords = "a23 5g a236 sm-a236m"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.SAMSUNG,
            technicalCode = "SM-A245M",
            commercialName = "Samsung Galaxy A24 (4G)",
            variantNote = "Super AMOLED 6.5\"; cámara triple vertical",
            keywords = "a24 4g a245 sm-a245m"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.SAMSUNG,
            technicalCode = "SM-A256E",
            commercialName = "Samsung Galaxy A25 (5G)",
            variantNote = "Super AMOLED 120Hz con diseño Key Island",
            keywords = "a25 5g a256 sm-a256e"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.SAMSUNG,
            technicalCode = "SM-A325M",
            commercialName = "Samsung Galaxy A32 (4G)",
            variantNote = "4G: AMOLED 6.4\" con huella en pantalla (distinto al 5G)",
            keywords = "a32 4g a325 sm-a325m"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.SAMSUNG,
            technicalCode = "SM-A326B",
            commercialName = "Samsung Galaxy A32 (5G)",
            variantNote = "5G: LCD TFT 6.5\" con huella lateral (incompatible con 4G)",
            keywords = "a32 5g a326 sm-a326b"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.SAMSUNG,
            technicalCode = "SM-A346M",
            commercialName = "Samsung Galaxy A34 (5G)",
            variantNote = "Super AMOLED 6.6\" 120Hz; verificar versión M/E/B en flex",
            keywords = "a34 5g a346 sm-a346m"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.SAMSUNG,
            technicalCode = "SM-A356E",
            commercialName = "Samsung Galaxy A35 (5G)",
            variantNote = "Vidrio trasero + Key Island; distinto al A55",
            keywords = "a35 5g a356 sm-a356e"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.SAMSUNG,
            technicalCode = "SM-A525M",
            commercialName = "Samsung Galaxy A52 (4G)",
            variantNote = "4G: verificar versión de placa frente a A52 5G / A52s (SM-A528B)",
            keywords = "a52 4g a525 sm-a525m"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.SAMSUNG,
            technicalCode = "SM-A528B",
            commercialName = "Samsung Galaxy A52s (5G)",
            variantNote = "5G 120Hz; flex y sub-placa específicos del A52s",
            keywords = "a52s 5g a528 sm-a528b"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.SAMSUNG,
            technicalCode = "SM-A536E",
            commercialName = "Samsung Galaxy A53 (5G)",
            variantNote = "Super AMOLED 6.5\" 120Hz; sin jack 3.5mm",
            keywords = "a53 5g a536 sm-a536e"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.SAMSUNG,
            technicalCode = "SM-A546E",
            commercialName = "Samsung Galaxy A54 (5G)",
            variantNote = "Tapa de vidrio trasera y 3 lentes sueltos sin isla",
            keywords = "a54 5g a546 sm-a546e"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.SAMSUNG,
            technicalCode = "SM-A556E",
            commercialName = "Samsung Galaxy A55 (5G)",
            variantNote = "Marco de aluminio con Key Island; distinto al A54",
            keywords = "a55 5g a556 sm-a556e"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.SAMSUNG,
            technicalCode = "SM-G991B",
            commercialName = "Samsung Galaxy S21 (5G)",
            variantNote = "Exynos global; módulo plano 6.2\"",
            keywords = "s21 5g g991 sm-g991b"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.SAMSUNG,
            technicalCode = "SM-G990E",
            commercialName = "Samsung Galaxy S21 FE (5G)",
            variantNote = "Fan Edition 6.4\"; distinto al S21 estándar",
            keywords = "s21 fe g990 sm-g990e"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.SAMSUNG,
            technicalCode = "SM-S918B",
            commercialName = "Samsung Galaxy S23 Ultra",
            variantNote = "Con S-Pen integrado y bordes curvos sutiles",
            keywords = "s23 ultra s918 sm-s918b"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.SAMSUNG,
            technicalCode = "SM-S928B",
            commercialName = "Samsung Galaxy S24 Ultra",
            variantNote = "Marco de titanio y pantalla plana con S-Pen",
            keywords = "s24 ultra s928 sm-s928b"
        ),

        // ==================== MOTOROLA ====================
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.MOTOROLA,
            technicalCode = "XT2053",
            commercialName = "Moto E6s",
            variantNote = "Micro-USB, doble cámara y huella trasera en logo M",
            keywords = "moto e6s xt2053"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.MOTOROLA,
            technicalCode = "XT2095",
            commercialName = "Moto G9 Power",
            variantNote = "Batería 6000mAh; módulo grande 6.8\"",
            keywords = "moto g9 power xt2095"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.MOTOROLA,
            technicalCode = "XT2127",
            commercialName = "Moto G10 / Moto G10 Power",
            variantNote = "Verificar variante (XT2127-1 / XT2127-2); trasera texturizada",
            keywords = "moto g10 power xt2127"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.MOTOROLA,
            technicalCode = "XT2129",
            commercialName = "Moto G30",
            variantNote = "Cámara 64MP cuádruple y huella trasera",
            keywords = "moto g30 xt2129"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.MOTOROLA,
            technicalCode = "XT2163",
            commercialName = "Moto G31",
            variantNote = "Pantalla OLED 6.4\"; distinto al G41 en cámara/estabilizador",
            keywords = "moto g31 xt2163"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.MOTOROLA,
            technicalCode = "XT2173",
            commercialName = "Moto G22",
            variantNote = "IPS 90Hz con 4 cámaras; ojo con XT2239/E32s parecidos",
            keywords = "moto g22 xt2173"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.MOTOROLA,
            technicalCode = "XT2221",
            commercialName = "Moto G52",
            variantNote = "pOLED 6.6\" 90Hz muy delgado; incompatible con G32",
            keywords = "moto g52 xt2221"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.MOTOROLA,
            technicalCode = "XT2235",
            commercialName = "Moto G32",
            variantNote = "LCD IPS 6.5\" 90Hz; distinto al G52 aunque el cuerpo sea similar",
            keywords = "moto g32 xt2235"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.MOTOROLA,
            technicalCode = "XT2239",
            commercialName = "Moto E22 / Moto E22i",
            variantNote = "Doble cámara rectangular y altavoces Dolby Atmos",
            keywords = "moto e22 e22i xt2239"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.MOTOROLA,
            technicalCode = "XT2335",
            commercialName = "Moto G23 / Moto G13",
            variantNote = "XT2335-1/2 suele ser G23 (50MP); XT2331 es G13",
            keywords = "moto g23 g13 xt2335"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.MOTOROLA,
            technicalCode = "XT2343",
            commercialName = "Moto G54 (5G)",
            variantNote = "5G con eSIM/5G; módulo 6.5\" 120Hz",
            keywords = "moto g54 5g xt2343"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.MOTOROLA,
            technicalCode = "XT2417",
            commercialName = "Moto G24 / Moto G24 Power",
            variantNote = "Verificar variante Power (batería 6000mAh más gruesa)",
            keywords = "moto g24 power xt2417"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.MOTOROLA,
            technicalCode = "XT2429",
            commercialName = "Moto G85 (5G)",
            variantNote = "Pantalla pOLED curva 6.67\" con huella en pantalla",
            keywords = "moto g85 5g xt2429"
        ),

        // ==================== XIAOMI / REDMI / POCO ====================
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.XIAOMI,
            technicalCode = "M2006C3LG",
            commercialName = "Xiaomi Redmi 9A",
            variantNote = "Micro-USB, una cámara trasera; distinto al 9C (huella)",
            keywords = "redmi 9a m2006c3lg"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.XIAOMI,
            technicalCode = "M2006C3MG",
            commercialName = "Xiaomi Redmi 9C",
            variantNote = "Micro-USB con lector de huellas trasero",
            keywords = "redmi 9c m2006c3mg"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.XIAOMI,
            technicalCode = "M2010J19CG",
            commercialName = "POCO M3 / Redmi 9T",
            variantNote = "M2010J19CG = POCO M3 (6000mAh); J19SY = Redmi 9T",
            keywords = "poco m3 redmi 9t m2010j19cg"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.XIAOMI,
            technicalCode = "21061119AG",
            commercialName = "Xiaomi Redmi 10 (4G)",
            variantNote = "MediaTek Helio G88; distinto al Redmi 10 2022 / 10C",
            keywords = "redmi 10 21061119ag"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.XIAOMI,
            technicalCode = "2201117TG",
            commercialName = "Xiaomi Redmi Note 11 (4G)",
            variantNote = "AMOLED 6.43\" (no confundir con Note 11S ni Note 11 Pro 5G)",
            keywords = "redmi note 11 4g 2201117tg"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.XIAOMI,
            technicalCode = "2201116TG",
            commercialName = "Xiaomi Redmi Note 11 Pro (5G)",
            variantNote = "AMOLED 6.67\" 120Hz; distinto tamaño al Note 11 normal",
            keywords = "redmi note 11 pro 5g 2201116tg"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.XIAOMI,
            technicalCode = "220333QAG",
            commercialName = "Xiaomi Redmi 10C",
            variantNote = "Isla cuadrada grande con huella incluida dentro del módulo",
            keywords = "redmi 10c 220333qag"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.XIAOMI,
            technicalCode = "22120RN86G",
            commercialName = "Xiaomi Redmi 12C",
            variantNote = "Micro-USB y huella dentro del módulo trasero rayado",
            keywords = "redmi 12c 22120rn86g"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.XIAOMI,
            technicalCode = "23021RAA2Y",
            commercialName = "Xiaomi Redmi Note 12 (4G)",
            variantNote = "4G Snapdragon 685; distinto al Note 12 5G en placa/cámara",
            keywords = "redmi note 12 4g 23021raa2y"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.XIAOMI,
            technicalCode = "23053RN02A",
            commercialName = "Xiaomi Redmi 12 (4G)",
            variantNote = "Tapa trasera de vidrio y lentes sueltos sin isla",
            keywords = "redmi 12 4g 23053rn02a"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.XIAOMI,
            technicalCode = "23106RN0DA",
            commercialName = "Xiaomi Redmi 13C / POCO C65",
            variantNote = "USB-C, 50MP; comparten repuestos base 13C y C65",
            keywords = "redmi 13c poco c65 23106rn0da"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.XIAOMI,
            technicalCode = "23129RAA4G",
            commercialName = "Xiaomi Redmi Note 13 (4G)",
            variantNote = "4G: huella en pantalla AMOLED; distinto al Note 13 5G (huella lateral)",
            keywords = "redmi note 13 4g 23129raa4g"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.XIAOMI,
            technicalCode = "2312DRA50G",
            commercialName = "Xiaomi Redmi Note 13 Pro (5G)",
            variantNote = "Cámara 200MP y pantalla 1.5K; distinto al 4G",
            keywords = "redmi note 13 pro 5g 2312dra50g"
        ),

        // ==================== IPHONE ====================
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.IPHONE,
            technicalCode = "A1865",
            commercialName = "iPhone X (Global / Qualcomm)",
            variantNote = "También A1901 (GSM); revisar bandeja SIM para confirmar",
            keywords = "iphone x a1865 a1901"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.IPHONE,
            technicalCode = "A1901",
            commercialName = "iPhone X (GSM)",
            variantNote = "Módulo OLED 5.8\" idéntico al A1865; distinta placa base",
            keywords = "iphone x gsm a1901"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.IPHONE,
            technicalCode = "A2101",
            commercialName = "iPhone XS Max",
            variantNote = "OLED 6.5\"; no compatible con 11 Pro Max",
            keywords = "iphone xs max a2101"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.IPHONE,
            technicalCode = "A2105",
            commercialName = "iPhone XR",
            variantNote = "LCD 6.1\" con 1 cámara trasera; distinto al iPhone 11",
            keywords = "iphone xr a2105"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.IPHONE,
            technicalCode = "A2111",
            commercialName = "iPhone 11 (USA / América)",
            variantNote = "LCD 6.1\" con doble cámara vertical en isla cuadrada",
            keywords = "iphone 11 a2111 a2221"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.IPHONE,
            technicalCode = "A2221",
            commercialName = "iPhone 11 (Global)",
            variantNote = "Comparte pantalla y batería con A2111",
            keywords = "iphone 11 global a2221"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.IPHONE,
            technicalCode = "A2403",
            commercialName = "iPhone 12 (Global)",
            variantNote = "Bordes rectos + OLED 6.1\"; batería distinta al 12 Pro",
            keywords = "iphone 12 a2403"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.IPHONE,
            technicalCode = "A2407",
            commercialName = "iPhone 12 Pro (Global)",
            variantNote = "Triple cámara + LiDAR y marco de acero inoxidable",
            keywords = "iphone 12 pro a2407"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.IPHONE,
            technicalCode = "A2633",
            commercialName = "iPhone 13 (Global)",
            variantNote = "2 cámaras en diagonal y notch más angosto que el iPhone 12",
            keywords = "iphone 13 a2633"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.IPHONE,
            technicalCode = "A2638",
            commercialName = "iPhone 13 Pro (Global)",
            variantNote = "ProMotion 120Hz con 3 lentes grandes + LiDAR",
            keywords = "iphone 13 pro a2638"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.IPHONE,
            technicalCode = "A2882",
            commercialName = "iPhone 14 (Global)",
            variantNote = "Tapa trasera desmontable por separado (a diferencia del 13)",
            keywords = "iphone 14 a2882"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.IPHONE,
            technicalCode = "A2890",
            commercialName = "iPhone 14 Pro (Global)",
            variantNote = "Dynamic Island y cámara 48MP",
            keywords = "iphone 14 pro a2890"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.IPHONE,
            technicalCode = "A3090",
            commercialName = "iPhone 15 (Global)",
            variantNote = "Puerto USB-C y Dynamic Island con vidrio trasero mate",
            keywords = "iphone 15 a3090"
        ),
        DeviceModelTechEntry(
            brand = ModelTechnicalBrand.IPHONE,
            technicalCode = "A3106",
            commercialName = "iPhone 15 Pro Max (Global)",
            variantNote = "Marco de titanio, USB-C y botón de Acción",
            keywords = "iphone 15 pro max a3106"
        )
    )
}

object ModelTechnicalSearchHelper {
    fun normalizeCode(raw: String): String =
        raw.trim().uppercase().replace("-", "").replace(" ", "")

    private fun normalizeText(raw: String): String {
        val decomposed = Normalizer.normalize(raw.lowercase(), Normalizer.Form.NFD)
        return decomposed.replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "").trim()
    }

    fun search(
        query: String,
        brandFilter: ModelTechnicalBrand? = null
    ): List<DeviceModelTechEntry> {
        val normalizedCodeQuery = normalizeCode(query)
        val normalizedTextQuery = normalizeText(query)
        return ModelTechnicalCatalog.entries.filter { entry ->
            val matchesBrand = brandFilter == null || entry.brand == brandFilter
            if (!matchesBrand) return@filter false
            if (normalizedCodeQuery.isBlank()) return@filter true

            val entryCodeNorm = normalizeCode(entry.technicalCode)
            val commercialNorm = normalizeText(entry.commercialName)
            val keywordsNorm = normalizeText(entry.keywords)
            val variantNorm = normalizeText(entry.variantNote)

            entryCodeNorm.contains(normalizedCodeQuery) ||
                commercialNorm.contains(normalizedTextQuery) ||
                keywordsNorm.contains(normalizedTextQuery) ||
                keywordsNorm.replace("-", "").replace(" ", "").uppercase().contains(normalizedCodeQuery) ||
                variantNorm.contains(normalizedTextQuery) ||
                entry.brand.label.lowercase().contains(normalizedTextQuery)
        }
    }
}

data class AiModelCandidate(
    val brand: String,
    val commercialName: String,
    val technicalCode: String,
    val confidence: String,
    val visualCues: String
)

sealed interface GeminiModelIdentifyUiState {
    data object Idle : GeminiModelIdentifyUiState
    data object Analyzing : GeminiModelIdentifyUiState
    data class Success(val candidates: List<AiModelCandidate>) : GeminiModelIdentifyUiState
    data class MissingApiKey(val message: String) : GeminiModelIdentifyUiState
    data class Error(val message: String) : GeminiModelIdentifyUiState
}

object GeminiModelIdentifierPrompt {
    const val GOOGLE_AI_STUDIO_APIKEY_URL = "https://aistudio.google.com/apikey"
    const val GEMINI_MODEL_ID = "gemini-3.5-flash-lite"
    const val GEMINI_FALLBACK_MODEL_ID = "gemini-flash-latest"

    fun buildGenerateContentUrl(modelId: String, apiKey: String): String =
        "https://generativelanguage.googleapis.com/v1beta/models/${modelId}:generateContent?key=${apiKey.trim()}"

    val SPECIALIZED_PROMPT: String = """
        Eres un técnico experto en reparación de celulares en Argentina y Latinoamérica.
        Analiza la foto del teléfono (parte trasera, módulo de cámaras, marco lateral, bandeja o frente) e identifica los 3 modelos comerciales MÁS PROBABLES.
        Diferencia explícitamente versiones 4G vs 5G o variantes parecidas cuando afecten repuestos (módulo/pantalla/pin de carga).
        Responde EXCLUSIVAMENTE con un JSON válido (sin texto adicional) con esta estructura exacta:
        {
          "candidates": [
            {
              "brand": "Samsung",
              "commercialName": "Samsung Galaxy A14 (4G)",
              "technicalCode": "SM-A145M",
              "confidence": "Alta",
              "visualCues": "3 lentes verticales sin isla, flash a la derecha del primer lente y sensor de huella lateral en botón de encendido."
            }
          ]
        }
        Devuelve siempre un arreglo "candidates" con exactamente 3 opciones ordenadas de mayor a menor probabilidad, en español claro y técnico.
    """.trimIndent()
}

@JsonClass(generateAdapter = true)
internal data class GeminiCandidatesEnvelopeDto(
    val candidates: List<GeminiCandidateDto>? = null
)

@JsonClass(generateAdapter = true)
internal data class GeminiCandidateDto(
    val brand: String? = null,
    val commercialName: String? = null,
    val technicalCode: String? = null,
    val confidence: String? = null,
    val visualCues: String? = null
)

object GeminiModelPhotoParser {
    private val moshi = Moshi.Builder().build()
    private val envelopeAdapter = moshi.adapter(GeminiCandidatesEnvelopeDto::class.java)
    private val listAdapter = moshi.adapter<List<GeminiCandidateDto>>(
        Types.newParameterizedType(List::class.java, GeminiCandidateDto::class.java)
    )

    fun extractCleanJson(rawText: String): String {
        var text = rawText.trim()
        if (text.startsWith("```")) {
            text = text.removePrefix("```json").removePrefix("```JSON").removePrefix("```")
            val endFence = text.lastIndexOf("```")
            if (endFence >= 0) {
                text = text.substring(0, endFence)
            }
            text = text.trim()
        }
        if (!text.startsWith("{") && !text.startsWith("[")) {
            val firstObj = text.indexOf('{')
            val firstArr = text.indexOf('[')
            val start = listOf(firstObj, firstArr).filter { it >= 0 }.minOrNull() ?: -1
            if (start >= 0) {
                text = text.substring(start).trim()
            }
        }
        return text
    }

    fun parseCandidatesJson(rawText: String): List<AiModelCandidate> {
        val cleaned = extractCleanJson(rawText)
        if (cleaned.isBlank()) return emptyList()

        val rawDtos: List<GeminiCandidateDto> = runCatching {
            if (cleaned.startsWith("[")) {
                listAdapter.fromJson(cleaned).orEmpty()
            } else {
                envelopeAdapter.fromJson(cleaned)?.candidates.orEmpty()
            }
        }.getOrElse {
            runCatching {
                listAdapter.fromJson(cleaned).orEmpty()
            }.getOrDefault(emptyList())
        }

        return rawDtos.mapNotNull { dto ->
            val commercial = dto.commercialName?.trim().orEmpty()
            if (commercial.isBlank()) return@mapNotNull null
            AiModelCandidate(
                brand = dto.brand?.trim().orEmpty().ifBlank { "Equipo" },
                commercialName = commercial,
                technicalCode = dto.technicalCode?.trim().orEmpty().ifBlank { "Verificar etiqueta" },
                confidence = dto.confidence?.trim().orEmpty().ifBlank { "Media" },
                visualCues = dto.visualCues?.trim().orEmpty().ifBlank {
                    "Verifica posición de cámaras, flash y lector de huella."
                }
            )
        }.take(3)
    }
}
