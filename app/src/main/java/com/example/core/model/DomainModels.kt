package com.example.core.model

enum class CategoryGroup(val id: String) {
    WIRING_HARNESSES("wiring_harnesses"),
    CONNECTORS("connectors"),
    COMPLEMENTARY("complementary")
}

enum class ProductSection {
    FEATURED,
    NEWEST,
    BESTSELLING,
    SPECIAL
}

enum class SortOption {
    RELEVANCE,
    PRICE_LOW_TO_HIGH,
    PRICE_HIGH_TO_LOW,
    NEWEST,
    NAME_ASC
}

enum class OrderStatus(val key: String) {
    LOCAL_REGISTERED("LOCAL_REGISTERED")
}

data class Category(
    val id: String,
    val group: CategoryGroup,
    val nameFa: String,
    val nameEn: String,
    val imageKey: String,
    val sortOrder: Int,
    val isPopular: Boolean = false,
    val isActive: Boolean = true,
    val hasStockNotice: Boolean = true,
    val parentId: String = "0"
)

data class VehicleCompatibility(
    val manufacturer: String,
    val model: String,
    val productionYear: String,
    val engineOrTrim: String = ""
)

data class ProductSpec(
    val labelFa: String,
    val labelEn: String,
    val valueFa: String,
    val valueEn: String
)

/**
 * All monetary amounts are strictly integer Iranian Rial (IRR / ریال).
 * A null priceRial means the item requires a price inquiry ("استعلام قیمت").
 */
data class Product(
    val id: String,
    val nameFa: String,
    val nameEn: String,
    val sku: String,
    val technicalCode: String,
    val oemNumber: String,
    val categoryId: String,
    val categoryGroup: CategoryGroup,
    val brand: String,
    val descriptionFa: String,
    val descriptionEn: String,
    val imageKeys: List<String>,
    val specs: List<ProductSpec>,
    val compatibility: List<VehicleCompatibility>,
    val stockQuantity: Int,
    val priceRial: Long?,
    val discountRial: Long = 0L,
    val isAvailable: Boolean = true,
    val warrantyFa: String = "",
    val warrantyEn: String = "",
    val isFeatured: Boolean = false,
    val isNewest: Boolean = false,
    val isBestselling: Boolean = false,
    val isSpecial: Boolean = false,
    // Optional category-specific technical attributes for offline search filters
    val harnessType: String = "",
    val wireCount: Int? = null,
    val cableLengthCm: Int? = null,
    val connectorCount: Int? = null,
    val connectorType: String = "",
    val pinCount: Int? = null,
    val rowCount: Int? = null,
    val waterproofRating: String = "",
    val terminalType: String = "",
    val connectorGender: String = "",
    val isDemoData: Boolean = true,
    val categoryIds: List<String> = emptyList()
) {
    val effectivePriceRial: Long?
        get() = priceRial?.let { (it - discountRial).coerceAtLeast(0L) }

    val hasDiscount: Boolean
        get() = priceRial != null && discountRial > 0L && discountRial < priceRial
}

data class PromoSlide(
    val id: String,
    val badgeFa: String,
    val badgeEn: String,
    val titleFa: String,
    val titleEn: String,
    val subtitleFa: String,
    val subtitleEn: String,
    val ctaFa: String,
    val ctaEn: String,
    val imageKey: String,
    val targetCategoryGroup: CategoryGroup? = null,
    val targetCategoryId: String? = null
)

data class SearchFilter(
    val query: String = "",
    val categoryGroup: CategoryGroup? = null,
    val categoryId: String? = null,
    val vehicleManufacturer: String? = null,
    val vehicleModel: String? = null,
    val productionYear: String? = null,
    val harnessType: String? = null,
    val connectorType: String? = null,
    val pinCount: Int? = null,
    val rowCount: Int? = null,
    val waterproofRating: String? = null,
    val brand: String? = null,
    val technicalCode: String? = null,
    val availableOnly: Boolean = false,
    val sortOption: SortOption = SortOption.RELEVANCE
)

data class CartItem(
    val productId: String,
    val productNameFa: String,
    val productNameEn: String,
    val sku: String,
    val technicalCode: String,
    val imageKey: String,
    val unitPriceRial: Long,
    val unitDiscountRial: Long,
    val quantity: Int,
    val availableStock: Int
) {
    val netUnitPriceRial: Long
        get() = (unitPriceRial - unitDiscountRial).coerceAtLeast(0L)

    val lineSubtotalRial: Long
        get() = unitPriceRial * quantity.toLong()

    val lineDiscountRial: Long
        get() = unitDiscountRial.coerceAtLeast(0L).coerceAtMost(unitPriceRial) * quantity.toLong()

    val lineTotalRial: Long
        get() = (lineSubtotalRial - lineDiscountRial).coerceAtLeast(0L)
}

data class CartSummary(
    val items: List<CartItem> = emptyList(),
    val subtotalRial: Long = 0L,
    val discountRial: Long = 0L,
    val shippingRial: Long = 0L,
    val totalRial: Long = 0L,
    val totalQuantity: Int = 0
)

data class SavedAddress(
    val id: Long = 0L,
    val title: String,
    val fullName: String,
    val mobile: String,
    val province: String,
    val city: String,
    val postalCode: String,
    val addressLine: String,
    val isDefault: Boolean = false
)

data class CustomerProfile(
    val fullName: String = "",
    val mobile: String = "",
    val companyName: String = "",
    val defaultProvince: String = "",
    val defaultCity: String = ""
)

data class OrderLineItem(
    val productId: String,
    val productNameFa: String,
    val productNameEn: String,
    val sku: String,
    val technicalCode: String,
    val quantity: Int,
    val unitPriceRial: Long,
    val unitDiscountRial: Long,
    val lineTotalRial: Long
)

data class LocalOrder(
    val id: Long = 0L,
    val orderNumber: String,
    val createdAtMillis: Long,
    val customerName: String,
    val mobile: String,
    val province: String,
    val city: String,
    val postalCode: String,
    val fullAddress: String,
    val notes: String,
    val subtotalRial: Long,
    val discountRial: Long,
    val shippingRial: Long,
    val totalRial: Long,
    val status: OrderStatus = OrderStatus.LOCAL_REGISTERED,
    val isOfflineLocal: Boolean = true,
    val items: List<OrderLineItem> = emptyList()
)
