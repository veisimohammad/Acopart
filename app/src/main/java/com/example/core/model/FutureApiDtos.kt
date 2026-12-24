package com.example.core.model

/**
 * Data Transfer Objects prepared for the future Node.js + TypeScript + PostgreSQL REST API.
 * No external network service is connected in version 1.0 (strictly offline).
 */
data class RemoteProductDto(
    val id: String,
    val nameFa: String,
    val nameEn: String,
    val sku: String,
    val technicalCode: String,
    val oemNumber: String,
    val categoryId: String,
    val brand: String,
    val descriptionFa: String,
    val descriptionEn: String,
    val imageUrls: List<String>,
    val priceRial: Long?,
    val discountRial: Long,
    val stockQuantity: Int,
    val updatedAtIso: String
)

data class RemoteOrderRequestDto(
    val clientOrderNumber: String,
    val currencyCode: String = "IRR",
    val customerName: String,
    val mobile: String,
    val province: String,
    val city: String,
    val postalCode: String,
    val fullAddress: String,
    val notes: String,
    val items: List<RemoteOrderItemDto>,
    val subtotalRial: Long,
    val discountRial: Long,
    val shippingRial: Long,
    val totalRial: Long
)

data class RemoteOrderItemDto(
    val productId: String,
    val sku: String,
    val quantity: Int,
    val unitPriceRial: Long,
    val unitDiscountRial: Long
)

data class SyncConflictPolicy(
    val preserveLocalDrafts: Boolean = true,
    val preserveLocalOrders: Boolean = true,
    val serverAuthoritativeForCatalogOnly: Boolean = true
)
