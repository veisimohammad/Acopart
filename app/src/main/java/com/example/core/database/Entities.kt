package com.example.core.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey val id: String,
    val groupId: String,
    val nameFa: String,
    val nameEn: String,
    val imageKey: String,
    val sortOrder: Int,
    val isPopular: Boolean,
    val isActive: Boolean,
    val hasStockNotice: Boolean,
    @ColumnInfo(defaultValue = "'0'") val parentId: String = "0"
)

@Entity(
    tableName = "products",
    indices = [
        Index(value = ["categoryId"]),
        Index(value = ["categoryGroup"]),
        Index(value = ["sku"], unique = true),
        Index(value = ["technicalCode"])
    ]
)
data class ProductEntity(
    @PrimaryKey val id: String,
    val nameFa: String,
    val nameEn: String,
    val sku: String,
    val technicalCode: String,
    val oemNumber: String,
    val categoryId: String,
    val categoryGroup: String,
    val brand: String,
    val descriptionFa: String,
    val descriptionEn: String,
    val imageKeysPacked: String,
    val specsPacked: String,
    val compatibilityPacked: String,
    val stockQuantity: Int,
    val priceRial: Long?,
    val discountRial: Long,
    val isAvailable: Boolean,
    val warrantyFa: String,
    val warrantyEn: String,
    val isFeatured: Boolean,
    val isNewest: Boolean,
    val isBestselling: Boolean,
    val isSpecial: Boolean,
    val harnessType: String,
    val wireCount: Int?,
    val cableLengthCm: Int?,
    val connectorCount: Int?,
    val connectorType: String,
    val pinCount: Int?,
    val rowCount: Int?,
    val waterproofRating: String,
    val terminalType: String,
    val connectorGender: String,
    val isDemoData: Boolean,
    @ColumnInfo(defaultValue = "''") val categoryIdsPacked: String = ""
)

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val productId: String,
    val addedAtMillis: Long
)

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey val productId: String,
    val productNameFa: String,
    val productNameEn: String,
    val sku: String,
    val technicalCode: String,
    val imageKey: String,
    val unitPriceRial: Long,
    val unitDiscountRial: Long,
    val quantity: Int,
    val availableStock: Int,
    val updatedAtMillis: Long
)

@Entity(tableName = "saved_addresses")
data class SavedAddressEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val fullName: String,
    val mobile: String,
    val province: String,
    val city: String,
    val postalCode: String,
    val addressLine: String,
    val isDefault: Boolean,
    val updatedAtMillis: Long
)

@Entity(
    tableName = "local_orders",
    indices = [Index(value = ["orderNumber"], unique = true)]
)
data class LocalOrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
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
    val statusKey: String,
    val isOfflineLocal: Boolean
)

@Entity(
    tableName = "order_items",
    foreignKeys = [
        ForeignKey(
            entity = LocalOrderEntity::class,
            parentColumns = ["id"],
            childColumns = ["orderId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["orderId"])]
)
data class OrderItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val orderId: Long,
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

@Entity(tableName = "search_history")
data class SearchHistoryEntity(
    @PrimaryKey val query: String,
    val timestampMillis: Long
)
