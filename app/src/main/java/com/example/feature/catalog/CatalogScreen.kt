package com.example.feature.catalog

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.core.localization.AppLanguage
import com.example.core.model.Category
import com.example.core.model.CategoryGroup
import com.example.core.model.Product
import com.example.core.ui.components.EmptyStateView
import com.example.core.ui.components.ProductCard
import com.example.core.ui.components.SectionHeaderRow
import com.example.core.ui.theme.AcoNavyDeep
import com.example.core.ui.theme.AcoWhite
import com.example.core.ui.theme.LocalAppLanguage
import com.example.feature.home.ResponsiveCategoryGrid

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(
    categories: List<Category>,
    products: List<Product>,
    favoriteIds: Set<String>,
    initialGroup: CategoryGroup?,
    initialCategoryId: String?,
    onBack: () -> Unit,
    onOpenSearch: () -> Unit,
    onProductClick: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onAddToCart: (Product) -> Unit
) {
    BackHandler(onBack = onBack)
    val lang = LocalAppLanguage.current
    var selectedGroup by remember(initialGroup) { mutableStateOf(initialGroup) }
    var selectedCategoryId by remember(initialCategoryId) { mutableStateOf(initialCategoryId) }
    var showCategoriesOverview by remember(initialCategoryId) { mutableStateOf(true) }

    val selectedCategoryIds = remember(categories, selectedCategoryId) {
        if (selectedCategoryId == null) emptySet() else {
            val descendants = mutableSetOf<String>()
            fun collect(id: String) {
                if (descendants.add(id)) {
                    categories.filter { it.parentId == id }.forEach { collect(it.id) }
                }
            }
            collect(selectedCategoryId!!)
            descendants
        }
    }

    val filteredProducts = remember(products, selectedGroup, selectedCategoryId, selectedCategoryIds) {
        products.filter { product ->
            (selectedGroup == null || product.categoryGroup == selectedGroup) &&
                (selectedCategoryId == null || product.categoryId in selectedCategoryIds ||
                    product.categoryIds.any { it in selectedCategoryIds })
        }
    }
    var visiblePage by remember(selectedGroup, selectedCategoryId, products) { mutableStateOf(1) }
    val visibleProducts = filteredProducts.take(visiblePage * 40)

    val selectedCategory = remember(categories, selectedCategoryId) {
        categories.firstOrNull { it.id == selectedCategoryId }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = when {
                            selectedCategory != null -> if (lang == AppLanguage.PERSIAN) selectedCategory.nameFa else selectedCategory.nameEn
                            selectedGroup == CategoryGroup.WIRING_HARNESSES -> if (lang == AppLanguage.PERSIAN) "دسته‌سیم‌های خودرو" else "Wiring Harnesses"
                            selectedGroup == CategoryGroup.CONNECTORS -> if (lang == AppLanguage.PERSIAN) "سوکت و کانکتورها" else "Connectors & Sockets"
                            selectedGroup == CategoryGroup.COMPLEMENTARY -> if (lang == AppLanguage.PERSIAN) "سیم و تجهیزات جانبی" else "Wires & Accessories"
                            else -> if (lang == AppLanguage.PERSIAN) "کاتالوگ و دسته‌بندی‌ها" else "Catalog & Categories"
                        }
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = if (lang == AppLanguage.PERSIAN) "بازگشت" else "Back"
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onOpenSearch) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = if (lang == AppLanguage.PERSIAN) "جستجو" else "Search"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AcoNavyDeep,
                    titleContentColor = AcoWhite,
                    navigationIconContentColor = AcoWhite,
                    actionIconContentColor = AcoWhite
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Categories are loaded dynamically from the WooCommerce catalog.

            // Group filter chips
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedGroup == null && selectedCategoryId == null,
                            onClick = {
                                selectedGroup = null
                                selectedCategoryId = null
                                showCategoriesOverview = true
                            },
                            label = { Text(if (lang == AppLanguage.PERSIAN) "همه" else "All") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AcoNavyDeep,
                                selectedLabelColor = AcoWhite
                            )
                        )
                    }
                    CategoryGroup.entries.forEach { grp ->
                        val label = when (grp) {
                            CategoryGroup.WIRING_HARNESSES -> if (lang == AppLanguage.PERSIAN) "دسته‌سیم" else "Harnesses"
                            CategoryGroup.CONNECTORS -> if (lang == AppLanguage.PERSIAN) "سوکت و کانکتور" else "Connectors"
                            CategoryGroup.COMPLEMENTARY -> if (lang == AppLanguage.PERSIAN) "جانبی و سیم" else "Accessories"
                        }
                        item {
                            FilterChip(
                                selected = selectedGroup == grp && selectedCategoryId == null,
                                onClick = {
                                    selectedGroup = grp
                                    selectedCategoryId = null
                                    showCategoriesOverview = true
                                },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AcoNavyDeep,
                                    selectedLabelColor = AcoWhite
                                )
                            )
                        }
                    }
                }
            }

            if (showCategoriesOverview) {
                val childCategories = categories.filter { category ->
                    category.parentId == (selectedCategoryId ?: "0") &&
                        (selectedGroup == null || category.group == selectedGroup)
                }
                if (childCategories.isNotEmpty() || selectedCategory != null) {
                    item(key = "dynamic_category_tree") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            SectionHeaderRow(
                                title = when {
                                    selectedCategory != null -> if (lang == AppLanguage.PERSIAN) "زیرمجموعه‌های ${selectedCategory.nameFa}" else "Subcategories of ${selectedCategory.nameEn}"
                                    selectedGroup == CategoryGroup.WIRING_HARNESSES -> if (lang == AppLanguage.PERSIAN) "دسته‌سیم‌های خودرو" else "Wiring Harnesses"
                                    selectedGroup == CategoryGroup.CONNECTORS -> if (lang == AppLanguage.PERSIAN) "سوکت و کانکتورها" else "Connectors & Sockets"
                                    selectedGroup == CategoryGroup.COMPLEMENTARY -> if (lang == AppLanguage.PERSIAN) "محصولات تکمیلی" else "Complementary Products"
                                    else -> if (lang == AppLanguage.PERSIAN) "دسته‌بندی‌های فروشگاه" else "Store Categories"
                                },
                                actionLabel = if (selectedCategory != null) {
                                    if (lang == AppLanguage.PERSIAN) "بازگشت به بالاتر" else "Parent category"
                                } else null,
                                onActionClick = {
                                    selectedCategoryId = selectedCategory?.parentId?.takeIf { it != "0" }
                                    showCategoriesOverview = true
                                }
                            )
                            if (childCategories.isNotEmpty()) {
                                ResponsiveCategoryGrid(
                                    categories = childCategories,
                                    onCategoryClick = { category ->
                                        selectedGroup = category.group
                                        selectedCategoryId = category.id
                                        showCategoriesOverview = true
                                    }
                                )
                            }
                        }
                    }
                }
            }

            item {
                SectionHeaderRow(
                    title = if (lang == AppLanguage.PERSIAN) "محصولات (${filteredProducts.size})" else "Products (${filteredProducts.size})",
                    actionLabel = if (!showCategoriesOverview) {
                        if (lang == AppLanguage.PERSIAN) "نمایش دسته‌ها" else "Categories"
                    } else null,
                    onActionClick = {
                        selectedCategoryId = null
                        showCategoriesOverview = true
                    }
                )
            }

            if (filteredProducts.isEmpty()) {
                item {
                    EmptyStateView(
                        title = if (lang == AppLanguage.PERSIAN) "در این دسته‌بندی هنوز محصولی ثبت نشده است" else "No products are currently assigned to this category",
                        subtitle = if (lang == AppLanguage.PERSIAN) {
                            "محصولات این بخش پس از ثبت و انتشار در فروشگاه، در همگام‌سازی بعدی نمایش داده می‌شوند."
                        } else {
                            "Products appear here after they are published in the online store and the catalog is synchronized."
                        },
                        actionLabel = if (lang == AppLanguage.PERSIAN) "مشاهده همه محصولات" else "Show All Products",
                        onAction = {
                            selectedGroup = null
                            selectedCategoryId = null
                        }
                    )
                }
            } else {
                items(visibleProducts.chunked(2)) { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { prod ->
                            ProductCard(
                                product = prod,
                                isFavorite = favoriteIds.contains(prod.id),
                                onProductClick = { onProductClick(prod.id) },
                                onToggleFavorite = { onToggleFavorite(prod.id) },
                                onAddToCart = { onAddToCart(prod) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }

            if (visibleProducts.size < filteredProducts.size) {
                item(key = "catalog_load_more") {
                    Button(
                        onClick = { visiblePage += 1 },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            if (lang == AppLanguage.PERSIAN) {
                                "نمایش ۴۰ محصول دیگر"
                            } else {
                                "Load 40 more products"
                            }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VehicleCompatibilityScreen(
    products: List<Product>,
    favoriteIds: Set<String>,
    onBack: () -> Unit,
    onProductClick: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onAddToCart: (Product) -> Unit
) {
    BackHandler(onBack = onBack)
    val lang = LocalAppLanguage.current

    val manufacturers = remember(products) {
        products.flatMap { it.compatibility.map { c -> c.manufacturer } }.distinct().sorted()
    }
    var selectedMfg by remember { mutableStateOf<String?>(null) }

    val models = remember(products, selectedMfg) {
        products.flatMap { it.compatibility }
            .filter { selectedMfg == null || it.manufacturer == selectedMfg }
            .map { it.model }
            .distinct()
            .sorted()
    }
    var selectedModel by remember { mutableStateOf<String?>(null) }

    val years = remember(products, selectedMfg, selectedModel) {
        products.flatMap { it.compatibility }
            .filter { (selectedMfg == null || it.manufacturer == selectedMfg) && (selectedModel == null || it.model == selectedModel) }
            .map { it.productionYear }
            .distinct()
            .sorted()
    }
    var selectedYear by remember { mutableStateOf<String?>(null) }

    val matchedProducts = remember(products, selectedMfg, selectedModel, selectedYear) {
        products.filter { p ->
            p.compatibility.any { c ->
                (selectedMfg == null || c.manufacturer == selectedMfg) &&
                    (selectedModel == null || c.model == selectedModel) &&
                    (selectedYear == null || c.productionYear == selectedYear)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(if (lang == AppLanguage.PERSIAN) "جستجو بر اساس خودرو" else "Vehicle Compatibility")
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AcoNavyDeep,
                    titleContentColor = AcoWhite,
                    navigationIconContentColor = AcoWhite
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { DemoModeStrip() }

            item {
                Text(
                    text = if (lang == AppLanguage.PERSIAN) "سازنده خودرو" else "Manufacturer",
                    style = MaterialTheme.typography.titleSmall
                )
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedMfg == null,
                            onClick = { selectedMfg = null; selectedModel = null; selectedYear = null },
                            label = { Text(if (lang == AppLanguage.PERSIAN) "همه" else "All") }
                        )
                    }
                    items(manufacturers) { mfg ->
                        FilterChip(
                            selected = selectedMfg == mfg,
                            onClick = { selectedMfg = mfg; selectedModel = null; selectedYear = null },
                            label = { Text(mfg) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AcoNavyDeep, selectedLabelColor = AcoWhite)
                        )
                    }
                }
            }

            if (models.isNotEmpty()) {
                item {
                    Text(
                        text = if (lang == AppLanguage.PERSIAN) "مدل خودرو" else "Model",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Spacer(Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = selectedModel == null,
                                onClick = { selectedModel = null; selectedYear = null },
                                label = { Text(if (lang == AppLanguage.PERSIAN) "همه" else "All") }
                            )
                        }
                        items(models) { model ->
                            FilterChip(
                                selected = selectedModel == model,
                                onClick = { selectedModel = model; selectedYear = null },
                                label = { Text(model) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AcoNavyDeep, selectedLabelColor = AcoWhite)
                            )
                        }
                    }
                }
            }

            if (years.isNotEmpty()) {
                item {
                    Text(
                        text = if (lang == AppLanguage.PERSIAN) "سال ساخت" else "Production Year",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Spacer(Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = selectedYear == null,
                                onClick = { selectedYear = null },
                                label = { Text(if (lang == AppLanguage.PERSIAN) "همه" else "All") }
                            )
                        }
                        items(years) { yr ->
                            FilterChip(
                                selected = selectedYear == yr,
                                onClick = { selectedYear = yr },
                                label = { Text(yr) }
                            )
                        }
                    }
                }
            }

            item {
                SectionHeaderRow(
                    title = if (lang == AppLanguage.PERSIAN) "قطعات سازگار (${matchedProducts.size})" else "Compatible Parts (${matchedProducts.size})"
                )
            }

            if (matchedProducts.isEmpty()) {
                item {
                    EmptyStateView(
                        icon = Icons.Filled.DirectionsCar,
                        title = if (lang == AppLanguage.PERSIAN) "موردی یافت نشد" else "No matches",
                        subtitle = if (lang == AppLanguage.PERSIAN) "فیلتر خودرو را تغییر دهید" else "Try adjusting vehicle filters"
                    )
                }
            } else {
                items(matchedProducts.chunked(2)) { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { prod ->
                            ProductCard(
                                product = prod,
                                isFavorite = favoriteIds.contains(prod.id),
                                onProductClick = { onProductClick(prod.id) },
                                onToggleFavorite = { onToggleFavorite(prod.id) },
                                onAddToCart = { onAddToCart(prod) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
