package com.example.core.database

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

data class OrderWithItems(
    @Embedded val order: LocalOrderEntity,
    @Relation(parentColumn = "id", entityColumn = "orderId")
    val items: List<OrderItemEntity>
)

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories WHERE isActive = 1 ORDER BY sortOrder ASC")
    fun observeAllCategories(): Flow<List<CategoryEntity>>
    @Query("SELECT * FROM categories WHERE groupId = :groupId AND isActive = 1 ORDER BY sortOrder ASC")
    fun observeCategoriesByGroup(groupId: String): Flow<List<CategoryEntity>>
    @Query("SELECT COUNT(*) FROM categories")
    suspend fun countCategories(): Int
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(categories: List<CategoryEntity>)
    @Query("DELETE FROM categories")
    suspend fun deleteAll()
}

@Dao
interface ProductDao {
    @Query("SELECT * FROM products ORDER BY isFeatured DESC, nameFa ASC")
    fun observeAllProducts(): Flow<List<ProductEntity>>
    @Query("SELECT * FROM products WHERE id = :productId LIMIT 1")
    fun observeProductById(productId: String): Flow<ProductEntity?>
    @Query("SELECT * FROM products WHERE id = :productId LIMIT 1")
    suspend fun getProductById(productId: String): ProductEntity?
    @Query("SELECT * FROM products WHERE categoryId = :categoryId ORDER BY isFeatured DESC")
    fun observeProductsByCategory(categoryId: String): Flow<List<ProductEntity>>
    @Query("SELECT COUNT(*) FROM products")
    suspend fun countProducts(): Int
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(products: List<ProductEntity>)
    @Query("DELETE FROM products WHERE isDemoData = 1")
    suspend fun deleteDemoProducts()
    @Query("DELETE FROM products WHERE isDemoData = 0")
    suspend fun deleteRemoteProducts()
}

@Dao
interface FavoriteDao {
    @Query("SELECT productId FROM favorites ORDER BY addedAtMillis DESC")
    fun observeFavoriteIds(): Flow<List<String>>
    @Query("""
        SELECT p.* FROM products p
        INNER JOIN favorites f ON p.id = f.productId
        ORDER BY f.addedAtMillis DESC
    """)
    fun observeFavoriteProducts(): Flow<List<ProductEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(favorite: FavoriteEntity)
    @Query("DELETE FROM favorites WHERE productId = :productId")
    suspend fun removeFavorite(productId: String)
    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE productId = :productId)")
    suspend fun isFavorite(productId: String): Boolean
}

@Dao
interface CartDao {
    @Query("SELECT * FROM cart_items ORDER BY updatedAtMillis DESC")
    fun observeCartItems(): Flow<List<CartItemEntity>>
    @Query("SELECT * FROM cart_items")
    suspend fun getCartItemsSnapshot(): List<CartItemEntity>
    @Query("SELECT * FROM cart_items WHERE productId = :productId LIMIT 1")
    suspend fun getItem(productId: String): CartItemEntity?
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertItem(item: CartItemEntity)
    @Query("DELETE FROM cart_items WHERE productId = :productId")
    suspend fun deleteItem(productId: String)
    @Query("DELETE FROM cart_items")
    suspend fun clearCart()
}

@Dao
interface AddressDao {
    @Query("SELECT * FROM saved_addresses ORDER BY isDefault DESC, updatedAtMillis DESC")
    fun observeAddresses(): Flow<List<SavedAddressEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAddress(address: SavedAddressEntity): Long
    @Query("UPDATE saved_addresses SET isDefault = 0")
    suspend fun clearDefaultFlags()
    @Query("UPDATE saved_addresses SET isDefault = 1 WHERE id = :id")
    suspend fun setDefaultAddress(id: Long)
    @Query("DELETE FROM saved_addresses WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface OrderDao {
    @Transaction
    @Query("SELECT * FROM local_orders ORDER BY createdAtMillis DESC")
    fun observeOrdersWithItems(): Flow<List<OrderWithItems>>
    @Query("SELECT COUNT(*) FROM local_orders WHERE orderNumber = :orderNumber")
    suspend fun countByOrderNumber(orderNumber: String): Int
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertOrder(order: LocalOrderEntity): Long
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertOrderItems(items: List<OrderItemEntity>)
    @Transaction
    suspend fun insertOrderWithItems(order: LocalOrderEntity, items: List<OrderItemEntity>): Long {
        val orderId = insertOrder(order)
        insertOrderItems(items.map { it.copy(orderId = orderId) })
        return orderId
    }
}

@Dao
interface SearchHistoryDao {
    @Query("SELECT query FROM search_history ORDER BY timestampMillis DESC LIMIT 10")
    fun observeRecentQueries(): Flow<List<String>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertQuery(entity: SearchHistoryEntity)
    @Query("DELETE FROM search_history WHERE query = :query")
    suspend fun deleteQuery(query: String)
    @Query("DELETE FROM search_history")
    suspend fun clearAll()
}
