package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cable
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.ElectricalServices
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.localization.AppLanguage
import com.example.core.localization.LocaleFormatter
import com.example.core.model.CategoryGroup
import com.example.core.ui.components.AcoLogoMark
import com.example.core.ui.theme.AcoBlueSoft
import com.example.core.ui.theme.AcoNavyDeep
import com.example.core.ui.theme.AcoOrangeAccent
import com.example.core.ui.theme.AcoPartPodinehTheme
import com.example.core.ui.theme.AcoWhite
import com.example.core.ui.theme.InterFontFamily
import com.example.feature.cart.CartScreen
import com.example.feature.cart.CheckoutScreen
import com.example.feature.catalog.CatalogScreen
import com.example.feature.catalog.VehicleCompatibilityScreen
import com.example.feature.home.HomeScreen
import com.example.feature.orders.OrdersScreen
import com.example.feature.product.ProductDetailScreen
import com.example.feature.profile.AboutScreen
import com.example.feature.profile.AddressesScreen
import com.example.feature.profile.FavoritesScreen
import com.example.feature.profile.ProfileScreen
import com.example.feature.search.SearchScreen
import com.example.feature.splash.SplashScreen
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AcoPartPodinehApp()
        }
    }
}

private enum class MainTab(
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    HOME(Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    CART(Icons.Filled.ShoppingCart, Icons.Outlined.ShoppingCart, "nav_cart"),
    ORDERS(Icons.Filled.ReceiptLong, Icons.Outlined.ReceiptLong, "nav_orders"),
    PROFILE(Icons.Filled.Person, Icons.Outlined.Person, "nav_profile")
}

private sealed interface AppRoute {
    data class Catalog(val group: CategoryGroup? = null, val categoryId: String? = null) : AppRoute
    data object Search : AppRoute
    data object VehicleFinder : AppRoute
    data class ProductDetail(val productId: String) : AppRoute
    data object Checkout : AppRoute
    data object Favorites : AppRoute
    data object Addresses : AppRoute
    data object About : AppRoute
}

@Composable
private fun AcoPartPodinehApp(viewModel: AppViewModel = viewModel()) {
    val language by viewModel.language.collectAsStateWithLifecycle()
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()

    AcoPartPodinehTheme(language = language, themeMode = themeMode) {
        var showSplash by remember { mutableStateOf(true) }
        if (showSplash) {
            SplashScreen(onFinished = { showSplash = false })
        } else {
            MainAppShell(viewModel = viewModel)
        }
    }
}

@Composable
private fun MainAppShell(viewModel: AppViewModel) {
    val lang by viewModel.language.collectAsStateWithLifecycle()
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val products by viewModel.products.collectAsStateWithLifecycle()
    val filteredProducts by viewModel.filteredProducts.collectAsStateWithLifecycle()
    val searchFilter by viewModel.searchFilter.collectAsStateWithLifecycle()
    val recentQueries by viewModel.recentQueries.collectAsStateWithLifecycle()
    val favoriteIds by viewModel.favoriteIds.collectAsStateWithLifecycle()
    val favoriteProducts by viewModel.favoriteProducts.collectAsStateWithLifecycle()
    val cartSummary by viewModel.cartSummary.collectAsStateWithLifecycle()
    val addresses by viewModel.addresses.collectAsStateWithLifecycle()
    val orders by viewModel.orders.collectAsStateWithLifecycle()
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val isSubmittingOrder by viewModel.isSubmittingOrder.collectAsStateWithLifecycle()

    var activeTab by remember { mutableStateOf(MainTab.HOME) }
    val backStack = remember { mutableStateListOf<AppRoute>() }
    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    LaunchedEffect(viewModel) {
        viewModel.toastEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val pushRoute: (AppRoute) -> Unit = { route -> backStack.add(route) }
    val popRoute: () -> Unit = {
        if (backStack.isNotEmpty()) backStack.removeAt(backStack.lastIndex)
    }

    val tabLabel: (MainTab) -> String = { tab ->
        when (tab) {
            MainTab.HOME -> if (lang == AppLanguage.PERSIAN) "خانه" else "Home"
            MainTab.CART -> if (lang == AppLanguage.PERSIAN) "سبد خرید" else "Cart"
            MainTab.ORDERS -> if (lang == AppLanguage.PERSIAN) "سفارشات" else "Orders"
            MainTab.PROFILE -> if (lang == AppLanguage.PERSIAN) "پروفایل" else "Profile"
        }
    }

    val currentOverlay = backStack.lastOrNull()

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = currentOverlay == null && activeTab == MainTab.HOME,
        drawerContent = {
            ModalDrawerSheet(modifier = Modifier.width(292.dp)) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(AcoNavyDeep)
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AcoLogoMark(size = 56.dp)
                    Text("آکو پارت پودینه", style = MaterialTheme.typography.titleLarge, color = AcoWhite)
                    Text(
                        "ACO PART PODINEH",
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = InterFontFamily),
                        color = AcoOrangeAccent
                    )
                }
                Spacer(Modifier.height(8.dp))
                NavigationDrawerItem(
                    icon = { Icon(Icons.Filled.Cable, null) },
                    label = { Text(if (lang == AppLanguage.PERSIAN) "دسته‌سیم‌های خودرو" else "Wiring Harnesses") },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        pushRoute(AppRoute.Catalog(CategoryGroup.WIRING_HARNESSES))
                    }
                )
                NavigationDrawerItem(
                    icon = { Icon(Icons.Filled.ElectricalServices, null) },
                    label = { Text(if (lang == AppLanguage.PERSIAN) "سوکت و کانکتورها" else "Electrical Connectors") },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        pushRoute(AppRoute.Catalog(CategoryGroup.CONNECTORS))
                    }
                )
                NavigationDrawerItem(
                    icon = { Icon(Icons.Filled.GridView, null) },
                    label = { Text(if (lang == AppLanguage.PERSIAN) "تمام دسته‌بندی‌ها" else "All Categories") },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        pushRoute(AppRoute.Catalog(null))
                    }
                )
                NavigationDrawerItem(
                    icon = { Icon(Icons.Filled.DirectionsCar, null) },
                    label = { Text(if (lang == AppLanguage.PERSIAN) "جستجو بر اساس خودرو" else "Vehicle Finder") },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        pushRoute(AppRoute.VehicleFinder)
                    }
                )
                NavigationDrawerItem(
                    icon = { Icon(Icons.Filled.Search, null) },
                    label = { Text(if (lang == AppLanguage.PERSIAN) "جستجوی فنی" else "Technical Search") },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        pushRoute(AppRoute.Search)
                    }
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                NavigationDrawerItem(
                    icon = { Icon(Icons.Filled.Favorite, null) },
                    label = { Text(if (lang == AppLanguage.PERSIAN) "علاقه‌مندی‌ها" else "Favorites") },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        pushRoute(AppRoute.Favorites)
                    }
                )
                NavigationDrawerItem(
                    icon = { Icon(Icons.Filled.Info, null) },
                    label = { Text(if (lang == AppLanguage.PERSIAN) "درباره شرکت" else "About Company") },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        pushRoute(AppRoute.About)
                    }
                )
            }
        }
    ) {
        if (currentOverlay != null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (currentOverlay) {
                    is AppRoute.Catalog -> CatalogScreen(
                        categories = categories,
                        products = products,
                        favoriteIds = favoriteIds,
                        initialGroup = currentOverlay.group,
                        initialCategoryId = currentOverlay.categoryId,
                        onBack = popRoute,
                        onOpenSearch = { pushRoute(AppRoute.Search) },
                        onProductClick = { pushRoute(AppRoute.ProductDetail(it)) },
                        onToggleFavorite = viewModel::toggleFavorite,
                        onAddToCart = { viewModel.addToCart(it, 1) }
                    )

                    AppRoute.Search -> SearchScreen(
                        allProducts = products,
                        filteredProducts = filteredProducts,
                        filter = searchFilter,
                        recentQueries = recentQueries,
                        favoriteIds = favoriteIds,
                        onBack = popRoute,
                        onUpdateFilter = viewModel::updateSearchFilter,
                        onClearFilters = viewModel::clearSearchFilters,
                        onCommitSearch = viewModel::commitSearchQuery,
                        onClearHistory = viewModel::clearSearchHistory,
                        onProductClick = { pushRoute(AppRoute.ProductDetail(it)) },
                        onToggleFavorite = viewModel::toggleFavorite,
                        onAddToCart = { viewModel.addToCart(it, 1) }
                    )

                    AppRoute.VehicleFinder -> VehicleCompatibilityScreen(
                        products = products,
                        favoriteIds = favoriteIds,
                        onBack = popRoute,
                        onProductClick = { pushRoute(AppRoute.ProductDetail(it)) },
                        onToggleFavorite = viewModel::toggleFavorite,
                        onAddToCart = { viewModel.addToCart(it, 1) }
                    )

                    is AppRoute.ProductDetail -> {
                        val product = products.firstOrNull { it.id == currentOverlay.productId }
                        if (product != null) {
                            val related = remember(products, product.id) {
                                products.filter { it.id != product.id && it.categoryGroup == product.categoryGroup }.take(6)
                            }
                            ProductDetailScreen(
                                product = product,
                                relatedProducts = related,
                                isFavorite = favoriteIds.contains(product.id),
                                favoriteIds = favoriteIds,
                                onBack = popRoute,
                                onToggleFavorite = viewModel::toggleFavorite,
                                onAddToCart = { p, qty -> viewModel.addToCart(p, qty) },
                                onOpenProduct = { pushRoute(AppRoute.ProductDetail(it)) }
                            )
                        } else {
                            LaunchedEffect(Unit) { popRoute() }
                        }
                    }

                    AppRoute.Checkout -> CheckoutScreen(
                        summary = cartSummary,
                        profile = profile,
                        savedAddresses = addresses,
                        isSubmitting = isSubmittingOrder,
                        onBack = popRoute,
                        onSubmitLocalOrder = { name, mobile, province, city, postal, addr, notes, key ->
                            viewModel.submitLocalOrder(
                                customerName = name,
                                mobile = mobile,
                                province = province,
                                city = city,
                                postalCode = postal,
                                fullAddress = addr,
                                notes = notes,
                                idempotencyKey = key,
                                onSuccess = {
                                    backStack.clear()
                                    activeTab = MainTab.ORDERS
                                }
                            )
                        }
                    )

                    AppRoute.Favorites -> FavoritesScreen(
                        favoriteProducts = favoriteProducts,
                        favoriteIds = favoriteIds,
                        onBack = popRoute,
                        onProductClick = { pushRoute(AppRoute.ProductDetail(it)) },
                        onToggleFavorite = viewModel::toggleFavorite,
                        onAddToCart = { viewModel.addToCart(it, 1) }
                    )

                    AppRoute.Addresses -> AddressesScreen(
                        addresses = addresses,
                        onBack = popRoute,
                        onSaveAddress = viewModel::saveAddress,
                        onSetDefault = viewModel::setDefaultAddress,
                        onDeleteAddress = viewModel::deleteAddress
                    )

                    AppRoute.About -> AboutScreen(onBack = popRoute)
                }
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 16.dp)
                )
                }
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    windowInsets = WindowInsets.navigationBars
                ) {
                    MainTab.entries.forEach { tab ->
                        val selected = activeTab == tab
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                backStack.clear()
                                activeTab = tab
                            },
                            icon = {
                                if (tab == MainTab.CART && cartSummary.totalQuantity > 0) {
                                    BadgedBox(
                                        badge = {
                                            Badge(containerColor = AcoOrangeAccent) {
                                                Text(
                                                    LocaleFormatter.formatInt(cartSummary.totalQuantity, lang),
                                                    color = AcoWhite
                                                )
                                            }
                                        }
                                    ) {
                                        Icon(
                                            if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tabLabel(tab)
                                        )
                                    }
                                } else {
                                    Icon(
                                        if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tabLabel(tab)
                                    )
                                }
                            },
                            label = {
                                Text(
                                    tabLabel(tab),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = AcoNavyDeep,
                                selectedTextColor = AcoNavyDeep,
                                indicatorColor = AcoBlueSoft
                            ),
                            modifier = Modifier.testTag(tab.testTag)
                        )
                    }
                }
            }
        } else {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useRail = maxWidth >= 600.dp
                Scaffold(
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    contentWindowInsets = WindowInsets.safeDrawing,
                    bottomBar = {
                        if (!useRail) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                windowInsets = WindowInsets.navigationBars
                            ) {
                                MainTab.entries.forEach { tab ->
                                    val selected = activeTab == tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { activeTab = tab },
                                        icon = {
                                            if (tab == MainTab.CART && cartSummary.totalQuantity > 0) {
                                                BadgedBox(
                                                    badge = {
                                                        Badge(containerColor = AcoOrangeAccent) {
                                                            Text(
                                                                LocaleFormatter.formatInt(cartSummary.totalQuantity, lang),
                                                                color = AcoWhite
                                                            )
                                                        }
                                                    }
                                                ) {
                                                    Icon(
                                                        if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                        contentDescription = tabLabel(tab)
                                                    )
                                                }
                                            } else {
                                                Icon(
                                                    if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                    contentDescription = tabLabel(tab)
                                                )
                                            }
                                        },
                                        label = {
                                            Text(
                                                tabLabel(tab),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = AcoNavyDeep,
                                            selectedTextColor = AcoNavyDeep,
                                            indicatorColor = AcoBlueSoft
                                        ),
                                        modifier = Modifier.testTag(tab.testTag)
                                    )
                                }
                            }
                        }
                    }
                ) { padding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                    ) {
                        if (useRail) {
                            NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                                MainTab.entries.forEach { tab ->
                                    val selected = activeTab == tab
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { activeTab = tab },
                                        icon = {
                                            if (tab == MainTab.CART && cartSummary.totalQuantity > 0) {
                                                BadgedBox(
                                                    badge = {
                                                        Badge(containerColor = AcoOrangeAccent) {
                                                            Text(LocaleFormatter.formatInt(cartSummary.totalQuantity, lang), color = AcoWhite)
                                                        }
                                                    }
                                                ) {
                                                    Icon(if (selected) tab.selectedIcon else tab.unselectedIcon, contentDescription = tabLabel(tab))
                                                }
                                            } else {
                                                Icon(if (selected) tab.selectedIcon else tab.unselectedIcon, contentDescription = tabLabel(tab))
                                            }
                                        },
                                        label = { Text(tabLabel(tab), maxLines = 1) }
                                    )
                                }
                            }
                        }

                        Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                            when (activeTab) {
                                MainTab.HOME -> HomeScreen(
                                    categories = categories,
                                    products = products,
                                    favoriteIds = favoriteIds,
                                    onOpenMenu = { scope.launch { drawerState.open() } },
                                    onOpenSearch = { pushRoute(AppRoute.Search) },
                                    onOpenCatalog = { grp, catId -> pushRoute(AppRoute.Catalog(grp, catId)) },
                                    onOpenVehicleFinder = { pushRoute(AppRoute.VehicleFinder) },
                                    onProductClick = { pushRoute(AppRoute.ProductDetail(it)) },
                                    onToggleFavorite = viewModel::toggleFavorite,
                                    onAddToCart = { viewModel.addToCart(it, 1) }
                                )

                                MainTab.CART -> CartScreen(
                                    summary = cartSummary,
                                    onUpdateQty = viewModel::updateCartQuantity,
                                    onRemoveItem = viewModel::removeCartItem,
                                    onProductClick = { pushRoute(AppRoute.ProductDetail(it)) },
                                    onBrowseCatalog = { pushRoute(AppRoute.Catalog(null)) },
                                    onProceedCheckout = { pushRoute(AppRoute.Checkout) }
                                )

                                MainTab.ORDERS -> OrdersScreen(
                                    orders = orders,
                                    onBrowseCatalog = { pushRoute(AppRoute.Catalog(null)) }
                                )

                                MainTab.PROFILE -> ProfileScreen(
                                    profile = profile,
                                    favoritesCount = favoriteIds.size,
                                    ordersCount = orders.size,
                                    addressesCount = addresses.size,
                                    themeMode = themeMode,
                                    onSetLanguage = viewModel::setLanguage,
                                    onSetThemeMode = viewModel::setThemeMode,
                                    onSaveProfile = viewModel::saveProfile,
                                    onOpenFavorites = { pushRoute(AppRoute.Favorites) },
                                    onOpenAddresses = { pushRoute(AppRoute.Addresses) },
                                    onOpenOrders = { activeTab = MainTab.ORDERS },
                                    onOpenAbout = { pushRoute(AppRoute.About) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
