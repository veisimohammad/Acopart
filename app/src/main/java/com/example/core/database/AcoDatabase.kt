package com.example.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        CategoryEntity::class, ProductEntity::class, FavoriteEntity::class,
        CartItemEntity::class, SavedAddressEntity::class, LocalOrderEntity::class,
        OrderItemEntity::class, SearchHistoryEntity::class
    ],
    version = 3,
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

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Remove only demonstration catalog rows; preserve cart, favorites, orders and profile data.
                db.execSQL("DELETE FROM products WHERE isDemoData = 1")
                db.execSQL("DELETE FROM categories")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE categories ADD COLUMN parentId TEXT NOT NULL DEFAULT '0'")
                db.execSQL("ALTER TABLE products ADD COLUMN categoryIdsPacked TEXT NOT NULL DEFAULT ''")
            }
        }

        @Volatile private var instance: AcoDatabase? = null

        fun getInstance(context: Context): AcoDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AcoDatabase::class.java,
                    "aco_part_podineh.db"
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3).build().also { instance = it }
            }
    }
}
