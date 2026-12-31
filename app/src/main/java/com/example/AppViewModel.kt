package com.example

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.database.AcoDatabase
import com.example.core.localization.AppLanguage
import com.example.core.localization.AppThemeMode
import com.example.core.model.CartSummary
import com.example.core.model.Category
import com.example.core.model.CustomerProfile
import com.example.core.model.LocalOrder
import com.example.core.model.Product
import com.example.core.model.SavedAddress
import com.example.core.model.SearchFilter
import com.example.core.repository.AddressRepository
import com.example.core.repository.CartRepository
import com.example.core.repository.FavoriteRepository
import com.example.core.repository.LocalCartRepository
import com.example.core.repository.LocalOrderRepository
import com.example.core.repository.LocalProductRepository
import com.example.core.repository.WooCommerceCatalogRepository
import com.example.core.repository.OrderRepository
import com.example.core.repository.PreferencesRepository
import com.example.core.repository.ProductRepository
import com.example.core.repository.SearchHistoryRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val database: AcoDatabase = AcoDatabase.getInstance(application)
    private val productRepository: ProductRepository =
        LocalProductRepository(database.categoryDao(), database.productDao())
    private val remoteCatalogRepository = WooCommerceCatalogRepository(database)
    private val cartRepository: CartRepository =
        LocalCartRepository(database.cartDao(), database.productDao())
    private val orderRepository: OrderRepository =
        LocalOrderRepository(database.orderDao(), database.cartDao())
    private val favoriteRepository = FavoriteRepository(database.favoriteDao())
    private val addressRepository = AddressRepository(database.addressDao())
    private val searchHistoryRepository = SearchHistoryRepository(database.searchHistoryDao())
    private val prefsRepository = PreferencesRepository(application)

    private val _searchFilter = MutableStateFlow(SearchFilter())
    val searchFilter: StateFlow<SearchFilter> = _searchFilter.asStateFlow()

    private val _isSubmittingOrder = MutableStateFlow(false)
    val isSubmittingOrder: StateFlow<Boolean> = _isSubmittingOrder.asStateFlow()

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastEvents: SharedFlow<String> = _toastEvents.asSharedFlow()

    val language: StateFlow<AppLanguage> = prefsRepository.language
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppLanguage.PERSIAN)

    val themeMode: StateFlow<AppThemeMode> = prefsRepository.themeMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppThemeMode.LIGHT)

    val profile: StateFlow<CustomerProfile> = prefsRepository.customerProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CustomerProfile())

    val categories: StateFlow<List<Category>> = productRepository.categories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val products: StateFlow<List<Product>> = productRepository.products
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredProducts: StateFlow<List<Product>> = combine(products, _searchFilter) { all, filter ->
        productRepository.filterProducts(all, filter)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteIds: StateFlow<Set<String>> = favoriteRepository.favoriteIds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val favoriteProducts: StateFlow<List<Product>> = favoriteRepository.favoriteProducts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cartSummary: StateFlow<CartSummary> = cartRepository.cartSummary
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CartSummary())

    val addresses: StateFlow<List<SavedAddress>> = addressRepository.addresses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val orders: StateFlow<List<LocalOrder>> = orderRepository.orders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentQueries: StateFlow<List<String>> = searchHistoryRepository.recentQueries
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        // Keep the last valid catalog visible until a complete remote snapshot is fetched.
        // The repository replaces cached rows atomically only after validation succeeds.
        viewModelScope.launch {
            remoteCatalogRepository.removeDemoProducts()
            remoteCatalogRepository.syncCatalog()
        }
    }

    private fun localizedError(fa: String, en: String): String =
        if (language.value == AppLanguage.PERSIAN) fa else en

    private fun emitMessage(message: String) {
        _toastEvents.tryEmit(message)
    }

    fun setLanguage(lang: AppLanguage) {
        viewModelScope.launch { prefsRepository.setLanguage(lang) }
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch { prefsRepository.setThemeMode(mode) }
    }

    fun saveProfile(profile: CustomerProfile) {
        viewModelScope.launch {
            prefsRepository.saveProfile(profile)
            emitMessage(localizedError("اطلاعات پروفایل ذخیره شد", "Profile saved locally"))
        }
    }

    fun updateSearchFilter(transform: (SearchFilter) -> SearchFilter) {
        _searchFilter.value = transform(_searchFilter.value)
    }

    fun clearSearchFilters() {
        _searchFilter.value = SearchFilter()
    }

    fun commitSearchQuery(query: String) {
        viewModelScope.launch { searchHistoryRepository.recordQuery(query) }
    }

    fun clearSearchHistory() {
        viewModelScope.launch { searchHistoryRepository.clearHistory() }
    }

    fun toggleFavorite(productId: String) {
        viewModelScope.launch {
            runCatching { favoriteRepository.toggleFavorite(productId) }
        }
    }

    fun addToCart(product: Product, quantity: Int = 1) {
        viewModelScope.launch {
            cartRepository.addToCart(product, quantity)
                .onSuccess {
                    emitMessage(localizedError("به سبد خرید اضافه شد", "Added to shopping cart"))
                }
                .onFailure { err ->
                    val msg = when (err.message) {
                        "PRICE_INQUIRY" -> localizedError("این کالا نیازمند استعلام قیمت است", "This item requires price inquiry")
                        "OUT_OF_STOCK" -> localizedError("این کالا در حال حاضر ناموجود است", "Product is out of stock")
                        "STOCK_LIMIT" -> localizedError("حداکثر موجودی نمونه در سبد ثبت شده است", "Maximum available stock reached")
                        else -> localizedError("مقدار وارد شده نامعتبر است", "Invalid quantity")
                    }
                    emitMessage(msg)
                }
        }
    }

    fun updateCartQuantity(productId: String, newQuantity: Int) {
        viewModelScope.launch {
            cartRepository.updateQuantity(productId, newQuantity)
                .onFailure {
                    emitMessage(localizedError("تعداد انتخابی بیشتر از موجودی است", "Quantity exceeds available stock"))
                }
        }
    }

    fun removeCartItem(productId: String) {
        viewModelScope.launch { cartRepository.removeItem(productId) }
    }

    fun saveAddress(address: SavedAddress) {
        viewModelScope.launch {
            addressRepository.saveAddress(address)
            emitMessage(localizedError("آدرس ذخیره شد", "Address saved locally"))
        }
    }

    fun setDefaultAddress(id: Long) {
        viewModelScope.launch { addressRepository.setDefault(id) }
    }

    fun deleteAddress(id: Long) {
        viewModelScope.launch { addressRepository.deleteAddress(id) }
    }

    fun submitLocalOrder(
        customerName: String,
        mobile: String,
        province: String,
        city: String,
        postalCode: String,
        fullAddress: String,
        notes: String,
        idempotencyKey: String,
        onSuccess: (LocalOrder) -> Unit
    ) {
        if (_isSubmittingOrder.value) return
        _isSubmittingOrder.value = true
        viewModelScope.launch {
            orderRepository.placeLocalOrder(
                customerName = customerName,
                mobile = mobile,
                province = province,
                city = city,
                postalCode = postalCode,
                fullAddress = fullAddress,
                notes = notes,
                idempotencyKey = idempotencyKey
            ).onSuccess { order ->
                emitMessage(
                    localizedError(
                        "سفارش محلی ثبت شد: ${order.orderNumber}",
                        "Local order saved: ${order.orderNumber}"
                    )
                )
                onSuccess(order)
            }.onFailure { err ->
                val msg = when (err.message) {
                    "DUPLICATE_ORDER" -> localizedError("این سفارش قبلاً ثبت شده است", "Duplicate submission blocked")
                    "EMPTY_CART" -> localizedError("سبد خرید خالی است", "Cart is empty")
                    else -> localizedError("لطفاً اطلاعات مشتری را بررسی کنید", "Please check required customer fields")
                }
                emitMessage(msg)
            }
            _isSubmittingOrder.value = false
        }
    }
}
