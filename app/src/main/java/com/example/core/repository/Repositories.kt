package com.example.core.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.core.database.AddressDao
import com.example.core.database.CartDao
import com.example.core.database.CartItemEntity
import com.example.core.database.CategoryDao
import com.example.core.database.FavoriteDao
import com.example.core.database.FavoriteEntity
import com.example.core.database.LocalOrderEntity
import com.example.core.database.OrderDao
import com.example.core.database.OrderItemEntity
import com.example.core.database.ProductDao
import com.example.core.database.SearchHistoryDao
import com.example.core.database.SearchHistoryEntity
import com.example.core.database.toDomain
import com.example.core.database.toEntity
import com.example.core.localization.AppLanguage
import com.example.core.localization.AppThemeMode
import com.example.core.localization.LocaleFormatter
import com.example.core.model.CartItem
import com.example.core.model.CartSummary
import com.example.core.model.Category
import com.example.core.model.CustomerProfile
import com.example.core.model.LocalOrder
import com.example.core.model.OrderStatus
import com.example.core.model.Product
import com.example.core.model.RemoteOrderRequestDto
import com.example.core.model.RemoteProductDto
import com.example.core.model.SavedAddress
import com.example.core.model.SearchFilter
import com.example.core.model.SortOption
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

private val Context.acoPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "aco_podineh_preferences"
)

// ==================== Product Repository Abstraction ====================

interface ProductRepository {
    val categories: Flow<List<Category>>
    val products: Flow<List<Product>>
    fun observeProduct(productId: String): Flow<Product?>
    fun filterProducts(allProducts: List<Product>, filter: SearchFilter): List<Product>
}

class LocalProductRepository(
    private val categoryDao: CategoryDao,
    private val productDao: ProductDao
) : ProductRepository {

    override val categories: Flow<List<Category>> =
        categoryDao.observeAllCategories().map { list -> list.map { it.toDomain() } }

    override val products: Flow<List<Product>> =
        productDao.observeAllProducts().map { list -> list.map { it.toDomain() } }

    override fun observeProduct(productId: String): Flow<Product?> =
        productDao.observeProductById(productId).map { it?.toDomain() }

    override fun filterProducts(allProducts: List<Product>, filter: SearchFilter): List<Product> {
        val normQuery = LocaleFormatter.normalizeForSearch(filter.query)
        val normTech = LocaleFormatter.normalizeForSearch(filter.technicalCode.orEmpty())

        val filtered = allProducts.filter { p ->
            if (filter.categoryGroup != null && p.categoryGroup != filter.categoryGroup) return@filter false
            if (!filter.categoryId.isNullOrBlank() &&
                p.categoryId != filter.categoryId && filter.categoryId !in p.categoryIds
            ) return@filter false
            if (filter.availableOnly && (!p.isAvailable || p.stockQuantity <= 0)) return@filter false
            if (!filter.brand.isNullOrBlank() && !p.brand.equals(filter.brand, ignoreCase = true)) return@filter false
            if (!filter.harnessType.isNullOrBlank() && !p.harnessType.equals(filter.harnessType, ignoreCase = true)) return@filter false
            if (!filter.connectorType.isNullOrBlank() && !p.connectorType.equals(filter.connectorType, ignoreCase = true)) return@filter false
            if (filter.pinCount != null && p.pinCount != filter.pinCount) return@filter false
            if (filter.rowCount != null && p.rowCount != filter.rowCount) return@filter false
            if (!filter.waterproofRating.isNullOrBlank() && !p.waterproofRating.equals(filter.waterproofRating, ignoreCase = true)) return@filter false

            if (normTech.isNotBlank()) {
                val haystack = LocaleFormatter.normalizeForSearch("${p.technicalCode} ${p.sku} ${p.oemNumber}")
                if (!haystack.contains(normTech)) return@filter false
            }

            if (!filter.vehicleManufacturer.isNullOrBlank()) {
                val matchesVehicle = p.compatibility.any { c ->
                    c.manufacturer.equals(filter.vehicleManufacturer, ignoreCase = true) &&
                        (filter.vehicleModel.isNullOrBlank() || c.model.contains(filter.vehicleModel, ignoreCase = true)) &&
                        (filter.productionYear.isNullOrBlank() || c.productionYear.contains(filter.productionYear, ignoreCase = true))
                }
                if (!matchesVehicle) return@filter false
            }

            if (normQuery.isNotBlank()) {
                val combined = buildString {
                    append(p.nameFa).append(' ')
                    append(p.nameEn).append(' ')
                    append(p.sku).append(' ')
                    append(p.technicalCode).append(' ')
                    append(p.oemNumber).append(' ')
                    append(p.brand).append(' ')
                    append(p.harnessType).append(' ')
                    append(p.connectorType).append(' ')
                    append(p.waterproofRating).append(' ')
                    p.compatibility.forEach {
                        append(it.manufacturer).append(' ')
                        append(it.model).append(' ')
                        append(it.productionYear).append(' ')
                    }
                }
                if (!LocaleFormatter.normalizeForSearch(combined).contains(normQuery)) {
                    return@filter false
                }
            }
            true
        }

        return when (filter.sortOption) {
            SortOption.RELEVANCE -> filtered.sortedWith(
                compareByDescending<Product> { it.isFeatured }.thenByDescending { it.isBestselling }
            )
            SortOption.PRICE_LOW_TO_HIGH -> filtered.sortedBy { it.effectivePriceRial ?: Long.MAX_VALUE }
            SortOption.PRICE_HIGH_TO_LOW -> filtered.sortedByDescending { it.effectivePriceRial ?: Long.MIN_VALUE }
            SortOption.NEWEST -> filtered.sortedByDescending { it.isNewest }
            SortOption.NAME_ASC -> filtered.sortedBy { it.nameFa }
        }
    }
}

/**
 * Placeholder contract for the future Node.js/TypeScript/PostgreSQL REST API.
 * Strictly inert in v1.0 offline mode.
 */
interface FutureRemoteProductRepository {
    suspend fun fetchCatalogSnapshot(): Result<List<RemoteProductDto>>
}

// ==================== Cart Repository Abstraction ====================

interface CartRepository {
    val cartItems: Flow<List<CartItem>>
    val cartSummary: Flow<CartSummary>
    suspend fun addToCart(product: Product, quantity: Int): Result<Unit>
    suspend fun updateQuantity(productId: String, newQuantity: Int): Result<Unit>
    suspend fun removeItem(productId: String)
    suspend fun clearCart()
}

class LocalCartRepository(
    private val cartDao: CartDao,
    private val productDao: ProductDao
) : CartRepository {

    override val cartItems: Flow<List<CartItem>> =
        cartDao.observeCartItems().map { list -> list.map { it.toDomain() } }

    override val cartSummary: Flow<CartSummary> = cartItems.map { calculateSummaryRial(it) }

    override suspend fun addToCart(product: Product, quantity: Int): Result<Unit> {
        val unitPrice = product.priceRial
            ?: return Result.failure(IllegalStateException("PRICE_INQUIRY"))
        if (!product.isAvailable || product.stockQuantity <= 0) {
            return Result.failure(IllegalStateException("OUT_OF_STOCK"))
        }
        if (quantity <= 0) {
            return Result.failure(IllegalArgumentException("INVALID_QTY"))
        }
        val existing = cartDao.getItem(product.id)
        val mergedQty = (existing?.quantity ?: 0) + quantity
        val clampedQty = mergedQty.coerceAtMost(product.stockQuantity)
        if (existing != null && existing.quantity >= product.stockQuantity) {
            return Result.failure(IllegalStateException("STOCK_LIMIT"))
        }
        cartDao.upsertItem(
            CartItemEntity(
                productId = product.id,
                productNameFa = product.nameFa,
                productNameEn = product.nameEn,
                sku = product.sku,
                technicalCode = product.technicalCode,
                imageKey = product.imageKeys.firstOrNull().orEmpty(),
                unitPriceRial = unitPrice,
                unitDiscountRial = product.discountRial.coerceAtLeast(0L).coerceAtMost(unitPrice),
                quantity = clampedQty,
                availableStock = product.stockQuantity,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
        return Result.success(Unit)
    }

    override suspend fun updateQuantity(productId: String, newQuantity: Int): Result<Unit> {
        if (newQuantity <= 0) {
            cartDao.deleteItem(productId)
            return Result.success(Unit)
        }
        val existing = cartDao.getItem(productId)
            ?: return Result.failure(IllegalStateException("ITEM_NOT_FOUND"))
        val latestStock = productDao.getProductById(productId)?.stockQuantity ?: existing.availableStock
        val safeStock = latestStock.coerceAtLeast(1)
        if (newQuantity > safeStock) {
            return Result.failure(IllegalStateException("STOCK_LIMIT"))
        }
        cartDao.upsertItem(
            existing.copy(
                quantity = newQuantity,
                availableStock = safeStock,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
        return Result.success(Unit)
    }

    override suspend fun removeItem(productId: String) {
        cartDao.deleteItem(productId)
    }

    override suspend fun clearCart() {
        cartDao.clearCart()
    }

    companion object {
        /**
         * Pure integer Rial calculation helper (easily unit-tested).
         * Shipping cost in v1.0 offline mode is 0 IRR until carrier tariffs are configured in backend.
         */
        fun calculateSummaryRial(items: List<CartItem>, configuredShippingRial: Long = 0L): CartSummary {
            val subtotal = items.sumOf { it.lineSubtotalRial }
            val discount = items.sumOf { it.lineDiscountRial }
            val shipping = if (items.isEmpty()) 0L else configuredShippingRial.coerceAtLeast(0L)
            val total = (subtotal - discount + shipping).coerceAtLeast(0L)
            return CartSummary(
                items = items,
                subtotalRial = subtotal,
                discountRial = discount,
                shippingRial = shipping,
                totalRial = total,
                totalQuantity = items.sumOf { it.quantity }
            )
        }
    }
}

// ==================== Order Repository Abstraction ====================

interface OrderRepository {
    val orders: Flow<List<LocalOrder>>
    suspend fun placeLocalOrder(
        customerName: String,
        mobile: String,
        province: String,
        city: String,
        postalCode: String,
        fullAddress: String,
        notes: String,
        idempotencyKey: String? = null
    ): Result<LocalOrder>
}

class LocalOrderRepository(
    private val orderDao: OrderDao,
    private val cartDao: CartDao
) : OrderRepository {

    private var lastSubmittedKey: String? = null

    override val orders: Flow<List<LocalOrder>> =
        orderDao.observeOrdersWithItems().map { rows -> rows.map { it.toDomain() } }

    override suspend fun placeLocalOrder(
        customerName: String,
        mobile: String,
        province: String,
        city: String,
        postalCode: String,
        fullAddress: String,
        notes: String,
        idempotencyKey: String?
    ): Result<LocalOrder> {
        if (!idempotencyKey.isNullOrBlank() && idempotencyKey == lastSubmittedKey) {
            return Result.failure(IllegalStateException("DUPLICATE_ORDER"))
        }
        val snapshot = cartDao.getCartItemsSnapshot().map { it.toDomain() }
        if (snapshot.isEmpty()) {
            return Result.failure(IllegalStateException("EMPTY_CART"))
        }
        if (customerName.isBlank() || mobile.isBlank() || province.isBlank() || city.isBlank() || fullAddress.isBlank()) {
            return Result.failure(IllegalArgumentException("INVALID_FIELDS"))
        }
        val summary = LocalCartRepository.calculateSummaryRial(snapshot)
        val datePart = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
        val suffix = Random.nextInt(1000, 9999)
        var orderNumber = "ACO-LOC-$datePart-$suffix"
        while (orderDao.countByOrderNumber(orderNumber) > 0) {
            orderNumber = "ACO-LOC-$datePart-${Random.nextInt(1000, 9999)}"
        }
        val now = System.currentTimeMillis()
        val orderEntity = LocalOrderEntity(
            orderNumber = orderNumber,
            createdAtMillis = now,
            customerName = customerName.trim(),
            mobile = LocaleFormatter.toLatinDigits(mobile.trim()),
            province = province.trim(),
            city = city.trim(),
            postalCode = LocaleFormatter.toLatinDigits(postalCode.trim()),
            fullAddress = fullAddress.trim(),
            notes = notes.trim(),
            subtotalRial = summary.subtotalRial,
            discountRial = summary.discountRial,
            shippingRial = summary.shippingRial,
            totalRial = summary.totalRial,
            statusKey = OrderStatus.LOCAL_REGISTERED.key,
            isOfflineLocal = true
        )
        val itemEntities = snapshot.map { item ->
            OrderItemEntity(
                orderId = 0L,
                productId = item.productId,
                productNameFa = item.productNameFa,
                productNameEn = item.productNameEn,
                sku = item.sku,
                technicalCode = item.technicalCode,
                quantity = item.quantity,
                unitPriceRial = item.unitPriceRial,
                unitDiscountRial = item.unitDiscountRial,
                lineTotalRial = item.lineTotalRial
            )
        }
        val id = orderDao.insertOrderWithItems(orderEntity, itemEntities)
        lastSubmittedKey = idempotencyKey
        cartDao.clearCart()
        return Result.success(
            LocalOrder(
                id = id,
                orderNumber = orderNumber,
                createdAtMillis = now,
                customerName = orderEntity.customerName,
                mobile = orderEntity.mobile,
                province = orderEntity.province,
                city = orderEntity.city,
                postalCode = orderEntity.postalCode,
                fullAddress = orderEntity.fullAddress,
                notes = orderEntity.notes,
                subtotalRial = summary.subtotalRial,
                discountRial = summary.discountRial,
                shippingRial = summary.shippingRial,
                totalRial = summary.totalRial,
                status = OrderStatus.LOCAL_REGISTERED,
                isOfflineLocal = true,
                items = itemEntities.map {
                    com.example.core.model.OrderLineItem(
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
        )
    }
}

interface FutureRemoteOrderRepository {
    suspend fun submitOrder(request: RemoteOrderRequestDto): Result<String>
}

// ==================== Favorites, Addresses, Search History ====================

class FavoriteRepository(private val favoriteDao: FavoriteDao) {
    val favoriteIds: Flow<Set<String>> = favoriteDao.observeFavoriteIds().map { it.toSet() }
    val favoriteProducts: Flow<List<Product>> =
        favoriteDao.observeFavoriteProducts().map { list -> list.map { it.toDomain() } }

    suspend fun toggleFavorite(productId: String) {
        if (favoriteDao.isFavorite(productId)) {
            favoriteDao.removeFavorite(productId)
        } else {
            favoriteDao.addFavorite(FavoriteEntity(productId, System.currentTimeMillis()))
        }
    }
}

class AddressRepository(private val addressDao: AddressDao) {
    val addresses: Flow<List<SavedAddress>> =
        addressDao.observeAddresses().map { list -> list.map { it.toDomain() } }

    suspend fun saveAddress(address: SavedAddress) {
        if (address.isDefault) {
            addressDao.clearDefaultFlags()
        }
        addressDao.upsertAddress(address.toEntity())
    }

    suspend fun setDefault(id: Long) {
        addressDao.clearDefaultFlags()
        addressDao.setDefaultAddress(id)
    }

    suspend fun deleteAddress(id: Long) {
        addressDao.deleteById(id)
    }
}

class SearchHistoryRepository(private val searchHistoryDao: SearchHistoryDao) {
    val recentQueries: Flow<List<String>> = searchHistoryDao.observeRecentQueries()

    suspend fun recordQuery(query: String) {
        val cleaned = query.trim()
        if (cleaned.length >= 2) {
            searchHistoryDao.upsertQuery(SearchHistoryEntity(cleaned, System.currentTimeMillis()))
        }
    }

    suspend fun removeQuery(query: String) = searchHistoryDao.deleteQuery(query)
    suspend fun clearHistory() = searchHistoryDao.clearAll()
}

// ==================== DataStore Preferences Repository ====================

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val LANGUAGE = stringPreferencesKey("language_code")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val PROFILE_NAME = stringPreferencesKey("profile_full_name")
        val PROFILE_MOBILE = stringPreferencesKey("profile_mobile")
        val PROFILE_COMPANY = stringPreferencesKey("profile_company")
        val PROFILE_PROVINCE = stringPreferencesKey("profile_province")
        val PROFILE_CITY = stringPreferencesKey("profile_city")
    }

    val language: Flow<AppLanguage> = context.acoPreferencesDataStore.data.map { prefs ->
        AppLanguage.fromCode(prefs[Keys.LANGUAGE] ?: AppLanguage.PERSIAN.code)
    }

    val themeMode: Flow<AppThemeMode> = context.acoPreferencesDataStore.data.map { prefs ->
        AppThemeMode.fromCode(prefs[Keys.THEME_MODE] ?: AppThemeMode.LIGHT.code)
    }

    val customerProfile: Flow<CustomerProfile> = context.acoPreferencesDataStore.data.map { prefs ->
        CustomerProfile(
            fullName = prefs[Keys.PROFILE_NAME].orEmpty(),
            mobile = prefs[Keys.PROFILE_MOBILE].orEmpty(),
            companyName = prefs[Keys.PROFILE_COMPANY].orEmpty(),
            defaultProvince = prefs[Keys.PROFILE_PROVINCE].orEmpty(),
            defaultCity = prefs[Keys.PROFILE_CITY].orEmpty()
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.acoPreferencesDataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.acoPreferencesDataStore.edit { it[Keys.THEME_MODE] = mode.code }
    }

    suspend fun saveProfile(profile: CustomerProfile) {
        context.acoPreferencesDataStore.edit {
            it[Keys.PROFILE_NAME] = profile.fullName.trim()
            it[Keys.PROFILE_MOBILE] = LocaleFormatter.toLatinDigits(profile.mobile.trim())
            it[Keys.PROFILE_COMPANY] = profile.companyName.trim()
            it[Keys.PROFILE_PROVINCE] = profile.defaultProvince.trim()
            it[Keys.PROFILE_CITY] = profile.defaultCity.trim()
        }
    }
}
