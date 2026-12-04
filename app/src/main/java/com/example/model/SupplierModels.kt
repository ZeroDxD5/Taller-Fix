package com.example.model

data class SupplierProvider(
    val id: Long = 0L,
    val name: String,
    val searchUrlTemplate: String,
    val isEnabled: Boolean = true,
    val isDefault: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis()
)

enum class PartQualityTag(val label: String) {
    ORIGINAL_SVC("Original / SVC"),
    SOFT_OLED("Soft OLED"),
    HARD_OLED("Hard OLED"),
    OLED("OLED"),
    INCELL("Incell")
}

enum class FrameVariantTag(val label: String) {
    CON_MARCO("Con Marco"),
    SIN_MARCO("Sin Marco")
}

enum class ComparatorSortOption(val label: String) {
    LOWEST_PRICE("Menor precio"),
    HIGHEST_PRICE("Mayor precio"),
    BY_SUPPLIER("Por proveedor")
}

enum class ComparatorFilterOption(val label: String) {
    IN_STOCK_ONLY("Solo con stock"),
    CON_MARCO("Con Marco"),
    SIN_MARCO("Sin Marco"),
    OLED_OR_ORIGINAL("OLED / Original"),
    INCELL("Incell")
}

data class ComparedPartResult(
    val id: String,
    val supplierId: Long,
    val supplierName: String,
    val title: String,
    val price: Double?,
    val inStock: Boolean,
    val productUrl: String,
    val imageUrl: String? = null,
    val qualityTags: List<PartQualityTag> = emptyList(),
    val frameTag: FrameVariantTag? = null
)

data class SupplierSearchStatus(
    val supplierId: Long,
    val supplierName: String,
    val resultCount: Int,
    val errorMessage: String? = null
)

data class PrefilledComparatorPart(
    val description: String,
    val cost: Double?,
    val queryHint: String
)

object DefaultSuppliers {
    fun entries(nowMillis: Long = System.currentTimeMillis()): List<SupplierProvider> = listOf(
        SupplierProvider(
            name = "World Cell",
            searchUrlTemplate = "https://www.worldcell.com.ar/search/?q={QUERY}",
            isEnabled = true,
            isDefault = true,
            createdAtMillis = nowMillis
        ),
        SupplierProvider(
            name = "Sara Cell",
            searchUrlTemplate = "https://saracellmayorista.mitiendanube.com/search/?q={QUERY}",
            isEnabled = true,
            isDefault = true,
            createdAtMillis = nowMillis + 1L
        ),
        SupplierProvider(
            name = "Premium Cell",
            searchUrlTemplate = "https://premiumcell.com.ar/search/?q={QUERY}",
            isEnabled = true,
            isDefault = true,
            createdAtMillis = nowMillis + 2L
        )
    )
}
