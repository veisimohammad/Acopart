package com.example.core.database

import com.example.core.model.CartItem
import com.example.core.model.Category
import com.example.core.model.CategoryGroup
import com.example.core.model.LocalOrder
import com.example.core.model.OrderLineItem
import com.example.core.model.OrderStatus
import com.example.core.model.Product
import com.example.core.model.ProductSpec
import com.example.core.model.SavedAddress
import com.example.core.model.VehicleCompatibility

private const val FIELD_SEP = "||"
private const val RECORD_SEP = ";;"

fun CategoryEntity.toDomain(): Category = Category(
    id = id,
    group = CategoryGroup.entries.firstOrNull { it.id == groupId } ?: CategoryGroup.WIRING_HARNESSES,
    nameFa = nameFa,
    nameEn = nameEn,
    imageKey = imageKey,
    sortOrder = sortOrder,
    isPopular = isPopular,
    isActive = isActive,
    hasStockNotice = hasStockNotice,
    parentId = parentId
)

fun Category.toEntity(): CategoryEntity = CategoryEntity(
    id = id,
    groupId = group.id,
    nameFa = nameFa,
    nameEn = nameEn,
    imageKey = imageKey,
    sortOrder = sortOrder,
    isPopular = isPopular,
    isActive = isActive,
    hasStockNotice = hasStockNotice,
    parentId = parentId
)

fun packSpecs(specs: List<ProductSpec>): String =
    specs.joinToString(RECORD_SEP) { listOf(it.labelFa, it.labelEn, it.valueFa, it.valueEn).joinToString(FIELD_SEP) }

fun unpackSpecs(packed: String): List<ProductSpec> {
    if (packed.isBlank()) return emptyList()
    return packed.split(RECORD_SEP).mapNotNull { row ->
        val parts = row.split(FIELD_SEP)
        if (parts.size >= 4) ProductSpec(parts[0], parts[1], parts[2], parts[3]) else null
    }
}

fun packCompatibility(items: List<VehicleCompatibility>): String =
    items.joinToString(RECORD_SEP) {
        listOf(it.manufacturer, it.model, it.productionYear, it.engineOrTrim).joinToString(FIELD_SEP)
    }

fun unpackCompatibility(packed: String): List<VehicleCompatibility> {
    if (packed.isBlank()) return emptyList()
    return packed.split(RECORD_SEP).mapNotNull { row ->
        val parts = row.split(FIELD_SEP)
        if (parts.size >= 3) {
            VehicleCompatibility(
                manufacturer = parts[0],
                model = parts[1],
                productionYear = parts[2],
                engineOrTrim = parts.getOrNull(3).orEmpty()
            )
        } else null
    }
}

fun ProductEntity.toDomain(): Product = Product(
    id = id,
    nameFa = nameFa,
    nameEn = nameEn,
    sku = sku,
    technicalCode = technicalCode,
    oemNumber = oemNumber,
    categoryId = categoryId,
    categoryGroup = CategoryGroup.entries.firstOrNull { it.id == categoryGroup } ?: CategoryGroup.WIRING_HARNESSES,
    brand = brand,
    descriptionFa = descriptionFa,
    descriptionEn = descriptionEn,
    imageKeys = imageKeysPacked.split(RECORD_SEP).filter { it.isNotBlank() },
    specs = unpackSpecs(specsPacked),
    compatibility = unpackCompatibility(compatibilityPacked),
    stockQuantity = stockQuantity,
    priceRial = priceRial,
    discountRial = discountRial,
    isAvailable = isAvailable,
    warrantyFa = warrantyFa,
    warrantyEn = warrantyEn,
    isFeatured = isFeatured,
    isNewest = isNewest,
    isBestselling = isBestselling,
    isSpecial = isSpecial,
    harnessType = harnessType,
    wireCount = wireCount,
    cableLengthCm = cableLengthCm,
    connectorCount = connectorCount,
    connectorType = connectorType,
    pinCount = pinCount,
    rowCount = rowCount,
    waterproofRating = waterproofRating,
    terminalType = terminalType,
    connectorGender = connectorGender,
    isDemoData = isDemoData,
    categoryIds = categoryIdsPacked.split(RECORD_SEP).filter { it.isNotBlank() }.ifEmpty { listOf(categoryId).filter { it.isNotBlank() } }
)

fun Product.toEntity(): ProductEntity = ProductEntity(
    id = id,
    nameFa = nameFa,
    nameEn = nameEn,
    sku = sku,
    technicalCode = technicalCode,
    oemNumber = oemNumber,
    categoryId = categoryId,
    categoryGroup = categoryGroup.id,
    brand = brand,
    descriptionFa = descriptionFa,
    descriptionEn = descriptionEn,
    imageKeysPacked = imageKeys.joinToString(RECORD_SEP),
    specsPacked = packSpecs(specs),
    compatibilityPacked = packCompatibility(compatibility),
    stockQuantity = stockQuantity,
    priceRial = priceRial,
    discountRial = discountRial,
    isAvailable = isAvailable,
    warrantyFa = warrantyFa,
    warrantyEn = warrantyEn,
    isFeatured = isFeatured,
    isNewest = isNewest,
    isBestselling = isBestselling,
    isSpecial = isSpecial,
    harnessType = harnessType,
    wireCount = wireCount,
    cableLengthCm = cableLengthCm,
    connectorCount = connectorCount,
    connectorType = connectorType,
    pinCount = pinCount,
    rowCount = rowCount,
    waterproofRating = waterproofRating,
    terminalType = terminalType,
    connectorGender = connectorGender,
    isDemoData = isDemoData,
    categoryIdsPacked = categoryIds.distinct().joinToString(RECORD_SEP)
)

fun CartItemEntity.toDomain(): CartItem = CartItem(
    productId = productId,
    productNameFa = productNameFa,
    productNameEn = productNameEn,
    sku = sku,
    technicalCode = technicalCode,
    imageKey = imageKey,
    unitPriceRial = unitPriceRial,
    unitDiscountRial = unitDiscountRial,
    quantity = quantity,
    availableStock = availableStock
)

fun SavedAddressEntity.toDomain(): SavedAddress = SavedAddress(
    id = id,
    title = title,
    fullName = fullName,
    mobile = mobile,
    province = province,
    city = city,
    postalCode = postalCode,
    addressLine = addressLine,
    isDefault = isDefault
)

fun SavedAddress.toEntity(): SavedAddressEntity = SavedAddressEntity(
    id = id,
    title = title,
    fullName = fullName,
    mobile = mobile,
    province = province,
    city = city,
    postalCode = postalCode,
    addressLine = addressLine,
    isDefault = isDefault,
    updatedAtMillis = System.currentTimeMillis()
)

fun OrderWithItems.toDomain(): LocalOrder = LocalOrder(
    id = order.id,
    orderNumber = order.orderNumber,
    createdAtMillis = order.createdAtMillis,
    customerName = order.customerName,
    mobile = order.mobile,
    province = order.province,
    city = order.city,
    postalCode = order.postalCode,
    fullAddress = order.fullAddress,
    notes = order.notes,
    subtotalRial = order.subtotalRial,
    discountRial = order.discountRial,
    shippingRial = order.shippingRial,
    totalRial = order.totalRial,
    status = OrderStatus.LOCAL_REGISTERED,
    isOfflineLocal = order.isOfflineLocal,
    items = items.map {
        OrderLineItem(
            productId = it.productId,
            productNameFa = it.productNameFa,
            productNameEn = it.productNameEn,
            sku = it.sku,
            technicalCode = it.technicalCode,
            quantity = it.quantity,
            unitPriceRial = it.unitPriceRial,
            unitDiscountRial = it.unitDiscountRial,
            lineTotalRial = it.lineTotalRial
        )
    }
)
