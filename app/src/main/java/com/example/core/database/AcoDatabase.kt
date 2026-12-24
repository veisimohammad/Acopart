package com.example.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        CategoryEntity::class,
        ProductEntity::class,
        FavoriteEntity::class,
        CartItemEntity::class,
        SavedAddressEntity::class,
        LocalOrderEntity::class,
        OrderItemEntity::class,
        SearchHistoryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AcoDatabase : RoomDatabase() {
    abstract fun categoryDao(): CategoryDao
    abstract fun productDao(): ProductDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun cartDao(): CartDao
    abstract fun addressDao(): AddressDao
    abstract fun orderDao(): OrderDao
    abstract fun searchHistoryDao(): SearchHistoryDao

    suspend fun ensureSeeded() {
        if (categoryDao().countCategories() == 0) {
            categoryDao().insertAll(SeedCatalogData.categories.map { it.toEntity() })
        }
        if (productDao().countProducts() == 0) {
            productDao().insertAll(SeedCatalogData.products.map { it.toEntity() })
        }
    }

    companion object {
        @Volatile
        private var instance: AcoDatabase? = null

        fun getInstance(context: Context): AcoDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AcoDatabase::class.java,
                    "aco_part_podineh.db"
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
