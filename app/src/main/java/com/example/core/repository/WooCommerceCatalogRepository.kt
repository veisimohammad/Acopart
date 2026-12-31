package com.example.core.repository

import android.text.Html
import androidx.room.withTransaction
import com.example.core.database.AcoDatabase
import com.example.core.database.CategoryEntity
import com.example.core.database.ProductEntity
import com.example.core.model.CategoryGroup
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** Reads the public WooCommerce Store API and atomically refreshes the Room catalog. */
class WooCommerceCatalogRepository(private val database: AcoDatabase) {
    private val baseUrl = "https://akopart-pudineh.ir/wp-json/wc/store/v1"

    suspend fun removeDemoProducts() = withContext(Dispatchers.IO) {
        database.productDao().deleteDemoProducts()
    }

    suspend fun syncCatalog(): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val rawCategories = fetchAllPages("$baseUrl/products/categories?hide_empty=false")
                .mapNotNull { it as? JSONObject }
            val parentById = rawCategories.associate { it.optLong("id") to it.optLong("parent", 0L) }
            val groupById = rawCategories.associate { category ->
                category.optLong("id").toString() to categoryGroupFor(category.optLong("id"), parentById)
            }
            val categoryRows = rawCategories.mapNotNull { it.toCategoryEntity(groupById) }
            val productRows = fetchAllPages("$baseUrl/products")
                .mapNotNull { (it as? JSONObject)?.toProductEntity(groupById) }
            require(categoryRows.isNotEmpty()) { "Empty or invalid category response; cached catalog preserved." }
            require(productRows.isNotEmpty()) { "Empty or invalid product response; cached catalog preserved." }

            database.withTransaction {
                database.productDao().deleteDemoProducts()
                database.productDao().deleteRemoteProducts()
                database.categoryDao().deleteAll()
                if (categoryRows.isNotEmpty()) database.categoryDao().insertAll(categoryRows)
                database.productDao().insertAll(productRows)
            }
            productRows.size
        }
    }

    private fun fetchAllPages(endpoint: String): List<Any> {
        val rows = mutableListOf<Any>()
        val pageSize = 100
        val maxPages = 1000
        for (page in 1..maxPages) {
            val separator = if ('?' in endpoint) "&" else "?"
            val url = "$endpoint$separator" + "per_page=$pageSize&page=$page"
            val response = getJson(url) as? JSONArray ?: error("Unexpected Store API response")
            if (response.length() == 0) return rows
            for (i in 0 until response.length()) rows += response.get(i)
            if (response.length() < pageSize) return rows
        }
        error("Pagination safety limit reached; catalog was not replaced.")
    }

    private fun getJson(url: String): Any {
        val connection = URL(url).openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 15_000
            connection.readTimeout = 20_000
            connection.instanceFollowRedirects = true
            connection.setRequestProperty("Accept", "application/json")
            connection.setRequestProperty("User-Agent", "ACOPART-Android/1.0")
            val status = connection.responseCode
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val body = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            if (status !in 200..299) error("Store API HTTP $status")
            return when (body.trim().firstOrNull()) {
                '[' -> JSONArray(body)
                '{' -> JSONObject(body)
                else -> error("Invalid JSON response")
            }
        } finally {
            connection.disconnect()
        }
    }

    private fun categoryGroupFor(id: Long, parentById: Map<Long, Long>): String {
        var current = id
        val visited = mutableSetOf<Long>()
        repeat(100) {
            if (current <= 0L || !visited.add(current)) return CategoryGroup.COMPLEMENTARY.id
            when (current.toString()) {
                "1629" -> return CategoryGroup.WIRING_HARNESSES.id
                "1628" -> return CategoryGroup.CONNECTORS.id
            }
            current = parentById[current] ?: 0L
        }
        return CategoryGroup.COMPLEMENTARY.id
    }

    private fun JSONObject.toCategoryEntity(groupById: Map<String, String>): CategoryEntity? {
        val remoteId = optLong("id", -1L)
        val name = optString("name").trim()
        if (remoteId <= 0L || name.isBlank()) return null
        val id = remoteId.toString()
        val group = groupById[id] ?: CategoryGroup.COMPLEMENTARY.id
        return CategoryEntity(
            id = id, groupId = group, nameFa = name, nameEn = name,
            imageKey = optJSONObject("image")?.optString("src").orEmpty(),
            sortOrder = optInt("menu_order", 0), isPopular = false,
            isActive = true, hasStockNotice = true,
            parentId = optLong("parent", 0L).takeIf { it > 0L }?.toString() ?: "0"
        )
    }

    private fun JSONObject.toProductEntity(groupById: Map<String, String>): ProductEntity? {
        val remoteId = optLong("id", -1L)
        val name = optString("name").trim()
        if (remoteId <= 0L || name.isBlank()) return null

        val categoryIds = buildList {
            optJSONArray("categories")?.let { array ->
                for (index in 0 until array.length()) {
                    val id = array.optJSONObject(index)?.optLong("id", 0L) ?: 0L
                    if (id > 0L) add(id.toString())
                }
            }
        }.distinct()
        val categoryId = categoryIds.firstOrNull().orEmpty()
        val group = groupById[categoryId] ?: CategoryGroup.COMPLEMENTARY.id

        val prices = optJSONObject("prices")
        val currency = prices?.optString("currency_code").orEmpty()
        require(currency.isBlank() || currency.equals("IRT", true)) { "Unsupported currency: $currency" }
        val regularToman = prices?.optString("regular_price")?.toLongOrNull()
            ?: prices?.optString("price")?.toLongOrNull()
        val saleToman = prices?.optString("sale_price")?.toLongOrNull()
        val priceRial = regularToman?.takeIf { it > 0L }?.let { Math.multiplyExact(it, 10L) }
        val discountRial = if (regularToman != null && saleToman != null &&
            regularToman > saleToman && saleToman > 0L
        ) Math.multiplyExact(regularToman - saleToman, 10L) else 0L

        val inStock = optBoolean("is_in_stock", false)
        val purchasable = optBoolean("is_purchasable", false)
        val hasOptions = optBoolean("has_options", false)
        val stock = optInt("low_stock_remaining", -1).takeIf { it > 0 }
            ?: parseStock(optJSONObject("stock_availability")?.optString("text").orEmpty())
            ?: if (inStock) 1 else 0

        val images = mutableListOf<String>()
        optJSONArray("images")?.let { array ->
            for (i in 0 until array.length()) {
                val src = array.optJSONObject(i)?.optString("src").orEmpty()
                if (src.startsWith("https://") || src.startsWith("http://")) images += src
            }
        }

        val sku = optString("sku").trim().ifBlank { "WC-$remoteId" }
        val shortDescription = htmlToText(optString("short_description"))
        val description = htmlToText(optString("description")).ifBlank { shortDescription }
        return ProductEntity(
            id = "wc-$remoteId", nameFa = name, nameEn = name, sku = sku,
            technicalCode = "", oemNumber = "", categoryId = categoryId,
            categoryGroup = group, brand = "", descriptionFa = description,
            descriptionEn = description, imageKeysPacked = images.joinToString(";;"),
            specsPacked = "", compatibilityPacked = "", stockQuantity = stock.coerceAtLeast(0),
            priceRial = priceRial, discountRial = discountRial,
            isAvailable = inStock && purchasable && !hasOptions,
            warrantyFa = "", warrantyEn = "", isFeatured = false, isNewest = false,
            isBestselling = false, isSpecial = false, harnessType = "", wireCount = null,
            cableLengthCm = null, connectorCount = null, connectorType = "", pinCount = null,
            rowCount = null, waterproofRating = "", terminalType = "", connectorGender = "",
            isDemoData = false,
            categoryIdsPacked = categoryIds.joinToString(";;")
        )
    }

    private fun parseStock(raw: String): Int? {
        val digits = buildString {
            raw.forEach { ch ->
                when (ch) {
                    in '0'..'9' -> append(ch)
                    in '۰'..'۹' -> append(('0'.code + ch.code - '۰'.code).toChar())
                    in '٠'..'٩' -> append(('0'.code + ch.code - '٠'.code).toChar())
                }
            }
        }
        return digits.toIntOrNull()?.takeIf { it > 0 }
    }

    @Suppress("DEPRECATION")
    private fun htmlToText(value: String): String =
        Html.fromHtml(value, Html.FROM_HTML_MODE_COMPACT).toString().replace(Regex("\\s+"), " ").trim()
}
