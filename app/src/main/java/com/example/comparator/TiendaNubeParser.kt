package com.example.comparator

import com.example.model.ComparatorFilterOption
import com.example.model.ComparatorSortOption
import com.example.model.ComparedPartResult
import com.example.model.FrameVariantTag
import com.example.model.PartQualityTag
import com.example.model.SupplierProvider
import org.jsoup.Jsoup
import org.jsoup.nodes.Element
import java.net.URI
import java.net.URLEncoder
import java.text.Normalizer

object TiendaNubeParser {
    private val CURRENCY_REGEX = Regex("""\$\s*([0-9]+(?:[.,][0-9]+)*)""")
    private val NUMBER_TOKEN_REGEX = Regex("""([0-9]+(?:[.,][0-9]+)*)""")

    fun buildSearchUrl(template: String, rawQuery: String): String {
        val encoded = URLEncoder.encode(rawQuery.trim(), "UTF-8")
        val trimmedTemplate = template.trim()
        return when {
            trimmedTemplate.contains("{QUERY}") ->
                trimmedTemplate.replace("{QUERY}", encoded)
            trimmedTemplate.contains("{query}") ->
                trimmedTemplate.replace("{query}", encoded)
            trimmedTemplate.contains("?") -> {
                val sep = if (trimmedTemplate.endsWith("?") || trimmedTemplate.endsWith("&")) "" else "&"
                "${trimmedTemplate}${sep}q=$encoded"
            }
            else -> "${trimmedTemplate.trimEnd('/')}/search/?q=$encoded"
        }
    }

    fun parseArgentinePrice(raw: String): Double? {
        val cleaned = raw.replace(Regex("""[^0-9.,]"""), "")
        if (cleaned.isEmpty() || !cleaned.any { it.isDigit() }) return null

        val normalized = when {
            cleaned.contains(',') -> {
                val lastComma = cleaned.lastIndexOf(',')
                val afterComma = cleaned.substring(lastComma + 1)
                if (afterComma.length <= 2) {
                    val integerPart = cleaned.substring(0, lastComma).replace(".", "").replace(",", "")
                    val decimalPart = afterComma.replace(".", "")
                    "$integerPart.$decimalPart"
                } else {
                    // Edge case like "$32,500" with 3 trailing digits and no dot
                    if (!cleaned.contains('.')) {
                        cleaned.replace(",", "")
                    } else {
                        val integerPart = cleaned.substring(0, lastComma).replace(".", "").replace(",", "")
                        val decimalPart = afterComma.replace(".", "")
                        "$integerPart.$decimalPart"
                    }
                }
            }
            cleaned.contains('.') -> {
                val parts = cleaned.split('.')
                if (parts.size > 2) {
                    // Multiple dots -> Argentine thousands separators (e.g. "1.250.000")
                    cleaned.replace(".", "")
                } else {
                    val afterDot = parts.getOrNull(1).orEmpty()
                    if (afterDot.length == 3) {
                        // Standard Argentine thousands separator without decimals (e.g. "32.500")
                        cleaned.replace(".", "")
                    } else {
                        cleaned
                    }
                }
            }
            else -> cleaned
        }

        return normalized.toDoubleOrNull()
    }

    fun analyzeTags(title: String): Pair<List<PartQualityTag>, FrameVariantTag?> {
        val normalized = Normalizer.normalize(title.lowercase(), Normalizer.Form.NFD)
            .replace(Regex("""\p{InCombiningDiacriticalMarks}+"""), "")

        val qualityTags = mutableListOf<PartQualityTag>()
        if (normalized.contains("original") ||
            Regex("""\bsvc\b""").containsMatchIn(normalized) ||
            normalized.contains("service pack") ||
            normalized.contains("servicepack") ||
            Regex("""\borig\b""").containsMatchIn(normalized)
        ) {
            qualityTags.add(PartQualityTag.ORIGINAL_SVC)
        }

        val hasSoftOled = normalized.contains("soft oled") ||
            normalized.contains("soft-oled") ||
            normalized.contains("softoled")
        if (hasSoftOled) {
            qualityTags.add(PartQualityTag.SOFT_OLED)
        }

        val hasHardOled = normalized.contains("hard oled") ||
            normalized.contains("hard-oled") ||
            normalized.contains("hardoled")
        if (hasHardOled) {
            qualityTags.add(PartQualityTag.HARD_OLED)
        }

        if (!hasSoftOled && !hasHardOled &&
            (normalized.contains("oled") || normalized.contains("amoled"))
        ) {
            qualityTags.add(PartQualityTag.OLED)
        }

        if (normalized.contains("incell") ||
            normalized.contains("in-cell") ||
            normalized.contains("in cell")
        ) {
            qualityTags.add(PartQualityTag.INCELL)
        }

        val frameTag = when {
            normalized.contains("con marco") ||
                normalized.contains("c/ marco") ||
                normalized.contains("c/marco") ||
                Regex("""\bc\s+marco\b""").containsMatchIn(normalized) -> FrameVariantTag.CON_MARCO

            normalized.contains("sin marco") ||
                normalized.contains("s/ marco") ||
                normalized.contains("s/marco") ||
                Regex("""\bs\s+marco\b""").containsMatchIn(normalized) -> FrameVariantTag.SIN_MARCO

            else -> null
        }

        return qualityTags to frameTag
    }

    fun parseSearchHtml(
        html: String,
        searchUrl: String,
        supplier: SupplierProvider
    ): List<ComparedPartResult> {
        if (html.isBlank()) return emptyList()
        val doc = Jsoup.parse(html, searchUrl)

        var cards = doc.select(".js-item-product")
        if (cards.isEmpty()) {
            cards = doc.select("article.item-product, div.item-product, div.product-item, li.js-item-product")
        }
        if (cards.isEmpty()) return emptyList()

        val results = mutableListOf<ComparedPartResult>()
        val seenKeys = mutableSetOf<String>()

        cards.forEachIndexed { index, card ->
            val title = extractTitle(card)
            if (title.isBlank()) return@forEachIndexed

            val productUrl = extractProductUrl(card, searchUrl)
            val price = extractSalePriceFromElement(card)
            val inStock = !detectOutOfStock(card)
            val imageUrl = extractImageUrl(card, searchUrl)
            val (qualityTags, frameTag) = analyzeTags(title)

            val dedupKey = "${supplier.id}|${productUrl.ifBlank { title }}|$index"
            if (dedupKey in seenKeys) return@forEachIndexed
            seenKeys.add(dedupKey)

            results.add(
                ComparedPartResult(
                    id = "${supplier.id}_${index}_${title.hashCode()}",
                    supplierId = supplier.id,
                    supplierName = supplier.name,
                    title = title,
                    price = price,
                    inStock = inStock,
                    productUrl = productUrl.ifBlank { searchUrl },
                    imageUrl = imageUrl,
                    qualityTags = qualityTags,
                    frameTag = frameTag
                )
            )
        }

        return results
    }

    private fun extractTitle(card: Element): String {
        val candidates = listOf(
            card.selectFirst(".js-item-name")?.text(),
            card.selectFirst(".item-name")?.text(),
            card.selectFirst(".product-name")?.text(),
            card.selectFirst("h2, h3, h4")?.text(),
            card.selectFirst("a.item-link[title]")?.attr("title"),
            card.selectFirst("a[href*=/productos/][title]")?.attr("title"),
            card.selectFirst("a[href*=/productos/]")?.text(),
            card.selectFirst("a[title]")?.attr("title")
        )
        return candidates
            .firstOrNull { !it.isNullOrBlank() }
            ?.replace(Regex("""\s+"""), " ")
            ?.trim()
            .orEmpty()
    }

    private fun extractProductUrl(card: Element, baseUrl: String): String {
        val anchor = card.selectFirst("a.item-link[href]")
            ?: card.selectFirst("a[href*=/productos/]")
            ?: card.selectFirst(".js-item-name a[href]")
            ?: card.selectFirst("a[href]")
        val abs = anchor?.absUrl("href").orEmpty()
        if (abs.isNotBlank()) return abs
        val rawHref = anchor?.attr("href").orEmpty().trim()
        if (rawHref.isBlank() || rawHref.startsWith("#") || rawHref.startsWith("javascript:")) {
            return ""
        }
        return runCatching { URI(baseUrl).resolve(rawHref).toString() }.getOrDefault(rawHref)
    }

    private fun extractImageUrl(card: Element, baseUrl: String): String? {
        val img = card.selectFirst("img") ?: return null
        val candidates = listOf(
            img.attr("data-src"),
            img.attr("data-lazy"),
            img.attr("data-srcset").split(",").firstOrNull()?.trim()?.split(" ")?.firstOrNull().orEmpty(),
            img.attr("srcset").split(",").firstOrNull()?.trim()?.split(" ")?.firstOrNull().orEmpty(),
            img.attr("src")
        )
        val raw = candidates.firstOrNull { candidate ->
            candidate.isNotBlank() && !candidate.startsWith("data:image", ignoreCase = true)
        } ?: return null

        val fixedProtocol = if (raw.startsWith("//")) "https:$raw" else raw
        return runCatching { URI(baseUrl).resolve(fixedProtocol).toString() }.getOrDefault(fixedProtocol)
    }

    fun detectOutOfStock(card: Element): Boolean {
        val labelText = card.select(
            ".js-stock-label, .label-out-of-stock, .out-of-stock, .item-labels, .labels, .badge"
        ).text().lowercase()
        val fullText = card.text().lowercase()
        return labelText.contains("sin stock") ||
            labelText.contains("agotado") ||
            fullText.contains("sin stock") ||
            fullText.contains("agotado")
    }

    fun extractSalePriceFromElement(card: Element): Double? {
        val clone = card.clone()

        // Remove crossed-out / compare prices and installment quotes before scanning
        clone.select(
            "del, s, strike, .js-compare-price-display, .item-price-compare, " +
                "[class*=compare], [style*=line-through], " +
                ".js-max-installments-container, .item-installments, [class*=installment], [class*=cuota]"
        ).remove()

        // Prefer dedicated Tienda Nube price elements first
        val priceContainers = clone.select(".js-price-display, .item-price, .item-price-container, .price")
        val sourceText = if (priceContainers.isNotEmpty()) {
            // Avoid double-counting parent + nested child by preferring innermost .js-price-display if present
            val displays = clone.select(".js-price-display")
            if (displays.isNotEmpty()) {
                displays.joinToString(" ") { it.text() }
            } else {
                priceContainers.joinToString(" ") { it.text() }
            }
        } else {
            clone.text()
        }

        val currencyValues = CURRENCY_REGEX.findAll(sourceText)
            .mapNotNull { match -> parseArgentinePrice(match.groupValues[1]) }
            .filter { it > 0.0 }
            .toList()

        if (currencyValues.isNotEmpty()) {
            return if (currencyValues.size >= 2) currencyValues[1] else currencyValues[0]
        }

        // Fallback if theme omitted "$" inside .js-price-display
        if (priceContainers.isNotEmpty()) {
            val numericValues = NUMBER_TOKEN_REGEX.findAll(sourceText)
                .mapNotNull { match -> parseArgentinePrice(match.groupValues[1]) }
                .filter { it > 0.0 }
                .toList()
            if (numericValues.isNotEmpty()) {
                return if (numericValues.size >= 2) numericValues[1] else numericValues[0]
            }
        }

        return null
    }
}

object ComparatorFilterSorter {
    fun apply(
        results: List<ComparedPartResult>,
        sortOption: ComparatorSortOption,
        activeFilters: Set<ComparatorFilterOption>
    ): List<ComparedPartResult> {
        val filtered = results.filter { item ->
            var matches = true
            if (ComparatorFilterOption.IN_STOCK_ONLY in activeFilters && !item.inStock) {
                matches = false
            }
            if (ComparatorFilterOption.CON_MARCO in activeFilters &&
                item.frameTag != FrameVariantTag.CON_MARCO
            ) {
                matches = false
            }
            if (ComparatorFilterOption.SIN_MARCO in activeFilters &&
                item.frameTag != FrameVariantTag.SIN_MARCO
            ) {
                matches = false
            }
            if (ComparatorFilterOption.OLED_OR_ORIGINAL in activeFilters) {
                val hasOledOrOriginal = item.qualityTags.any {
                    it == PartQualityTag.ORIGINAL_SVC ||
                        it == PartQualityTag.SOFT_OLED ||
                        it == PartQualityTag.HARD_OLED ||
                        it == PartQualityTag.OLED
                }
                if (!hasOledOrOriginal) matches = false
            }
            if (ComparatorFilterOption.INCELL in activeFilters &&
                PartQualityTag.INCELL !in item.qualityTags
            ) {
                matches = false
            }
            matches
        }

        return when (sortOption) {
            ComparatorSortOption.LOWEST_PRICE ->
                filtered.sortedWith(
                    compareBy<ComparedPartResult> { it.price == null }
                        .thenBy { it.price ?: Double.MAX_VALUE }
                        .thenBy { it.supplierName }
                )

            ComparatorSortOption.HIGHEST_PRICE ->
                filtered.sortedWith(
                    compareBy<ComparedPartResult> { it.price == null }
                        .thenByDescending { it.price ?: -1.0 }
                        .thenBy { it.supplierName }
                )

            ComparatorSortOption.BY_SUPPLIER ->
                filtered.sortedWith(
                    compareBy<ComparedPartResult> { it.supplierName.lowercase() }
                        .thenBy { it.price == null }
                        .thenBy { it.price ?: Double.MAX_VALUE }
                )
        }
    }
}
