package com.example.feature.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cable
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.ElectricalServices
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.localization.AppLanguage
import com.example.core.model.Category
import com.example.core.model.CategoryGroup
import com.example.core.model.Product
import com.example.core.model.PromoSlide
import com.example.core.ui.components.AcoLogoMark
import com.example.core.ui.components.CategoryGridTile
import com.example.core.ui.components.ProductCard
import com.example.core.ui.components.PromoBannerCarousel
import com.example.core.ui.components.SectionHeaderRow
import com.example.core.ui.theme.AcoIndustrialBlue
import com.example.core.ui.theme.AcoNavyDeep
import com.example.core.ui.theme.AcoOrangeAccent
import com.example.core.ui.theme.AcoWhite
import com.example.core.ui.theme.InterFontFamily
import com.example.core.ui.theme.LocalAppLanguage

@Composable
fun HomeScreen(
    categories: List<Category>,
    products: List<Product>,
    favoriteIds: Set<String>,
    onOpenMenu: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenCatalog: (CategoryGroup?, String?) -> Unit,
    onOpenVehicleFinder: () -> Unit,
    onProductClick: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onAddToCart: (Product) -> Unit
) {
    val lang = LocalAppLanguage.current
    var selectedGroupTab by remember { mutableStateOf(CategoryGroup.WIRING_HARNESSES) }

    val featuredProducts = remember(products) { products.filter { it.isFeatured } }
    val newestProducts = remember(products) { products.filter { it.isNewest } }
    val bestsellingProducts = remember(products) { products.filter { it.isBestselling } }
    val specialProducts = remember(products) { products.filter { it.isSpecial } }
    val popularCategories = remember(categories) { categories.filter { it.isPopular }.take(8) }

    // Home banners are derived only from the live WooCommerce catalog.
    // Never fall back to the old hard-coded demo slides.
    val livePromoSlides = remember(products, lang) {
        products.asSequence()
            .filter { product ->
                product.imageKeys.firstOrNull()?.let {
                    it.startsWith("https://") || it.startsWith("http://")
                } == true
            }
            .take(5)
            .map { product ->
                val descriptionFa = product.descriptionFa.take(100)
                    .ifBlank { "مشاهده مشخصات و جزئیات محصول" }
                val descriptionEn = product.descriptionEn.take(100)
                    .ifBlank { "View product details and specifications" }
                PromoSlide(
                    id = product.id,
                    badgeFa = "محصولات آکوپارت",
                    badgeEn = "ACOPART PRODUCTS",
                    titleFa = product.nameFa,
                    titleEn = product.nameEn,
                    subtitleFa = descriptionFa,
                    subtitleEn = descriptionEn,
                    ctaFa = "مشاهده محصول",
                    ctaEn = "View Product",
                    imageKey = product.imageKeys.first(),
                    targetCategoryGroup = product.categoryGroup,
                    targetCategoryId = product.categoryId
                )
            }
            .toList()
    }

    val displayedGroupCategories = remember(categories, selectedGroupTab) {
        categories.filter { it.group == selectedGroupTab }.take(8)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Modern deep-navy header inspired by reference layout
        item(key = "home_header") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(AcoNavyDeep, AcoIndustrialBlue)
                        )
                    )
                    .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        AcoLogoMark(size = 46.dp)
                        Column {
                            Text(
                                text = if (lang == AppLanguage.PERSIAN) "آکو پارت پودینه" else "ACO PART PODINEH",
                                style = MaterialTheme.typography.titleLarge,
                                color = AcoWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (lang == AppLanguage.PERSIAN) "ACO PART PODINEH" else "دسته‌سیم و سوکت خودرو",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = if (lang == AppLanguage.PERSIAN) InterFontFamily else MaterialTheme.typography.labelSmall.fontFamily,
                                    letterSpacing = 1.sp
                                ),
                                color = AcoOrangeAccent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onOpenSearch,
                            modifier = Modifier.testTag("header_search_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = if (lang == AppLanguage.PERSIAN) "جستجو" else "Search",
                                tint = AcoWhite
                            )
                        }
                        IconButton(
                            onClick = onOpenMenu,
                            modifier = Modifier.testTag("header_menu_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Menu,
                                contentDescription = if (lang == AppLanguage.PERSIAN) "منو" else "Menu",
                                tint = AcoWhite
                            )
                        }
                    }
                }

                // Prominent search entry field
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clickable(onClick = onOpenSearch)
                        .testTag("home_search_bar"),
                    shape = RoundedCornerShape(14.dp),
                    color = AcoWhite,
                    shadowElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null,
                            tint = AcoIndustrialBlue,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = if (lang == AppLanguage.PERSIAN) {
                                "نام محصول یا کد فنی را جستجو کنید"
                            } else {
                                "Search product name or technical code"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Live product image carousel. It appears after the real catalog sync completes.
        if (livePromoSlides.isNotEmpty()) {
            item(key = "promo_banners") {
                PromoBannerCarousel(
                    slides = livePromoSlides,
                    onSlideClick = { slide: PromoSlide ->
                        onProductClick(slide.id)
                    }
                )
            }
        }

        // Quick Domain Switch Cards (Wiring Harnesses vs Connectors)
        item(key = "primary_families") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PrimaryFamilyCard(
                    title = if (lang == AppLanguage.PERSIAN) "دسته‌سیم خودرو" else "Wiring Harnesses",
                    subtitle = if (lang == AppLanguage.PERSIAN) "موتور، داشبورد، درب" else "Engine, Dash, Door",
                    icon = Icons.Filled.Cable,
                    isHighlighted = true,
                    onClick = { onOpenCatalog(CategoryGroup.WIRING_HARNESSES, null) },
                    modifier = Modifier.weight(1f).testTag("family_wiring_card")
                )
                PrimaryFamilyCard(
                    title = if (lang == AppLanguage.PERSIAN) "سوکت و کانکتور" else "Connectors",
                    subtitle = if (lang == AppLanguage.PERSIAN) "ضدآب، ECU، سنسور" else "Sealed, ECU, Sensor",
                    icon = Icons.Filled.ElectricalServices,
                    isHighlighted = false,
                    onClick = { onOpenCatalog(CategoryGroup.CONNECTORS, null) },
                    modifier = Modifier.weight(1f).testTag("family_connectors_card")
                )
            }
        }

        // Product Categories — 4-column grid matching reference layout
        item(key = "categories_section") {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeaderRow(
                    title = if (lang == AppLanguage.PERSIAN) "دسته‌بندی محصولات" else "Product Categories",
                    actionLabel = if (lang == AppLanguage.PERSIAN) "مشاهده همه" else "View All",
                    onActionClick = { onOpenCatalog(selectedGroupTab, null) }
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedGroupTab == CategoryGroup.WIRING_HARNESSES,
                            onClick = { selectedGroupTab = CategoryGroup.WIRING_HARNESSES },
                            label = {
                                Text(if (lang == AppLanguage.PERSIAN) "دسته‌سیم‌ها" else "Harnesses")
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AcoNavyDeep,
                                selectedLabelColor = AcoWhite
                            )
                        )
                    }
                    item {
                        FilterChip(
                            selected = selectedGroupTab == CategoryGroup.CONNECTORS,
                            onClick = { selectedGroupTab = CategoryGroup.CONNECTORS },
                            label = {
                                Text(if (lang == AppLanguage.PERSIAN) "سوکت و کانکتور" else "Connectors")
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AcoNavyDeep,
                                selectedLabelColor = AcoWhite
                            )
                        )
                    }
                    item {
                        FilterChip(
                            selected = selectedGroupTab == CategoryGroup.COMPLEMENTARY,
                            onClick = { selectedGroupTab = CategoryGroup.COMPLEMENTARY },
                            label = {
                                Text(if (lang == AppLanguage.PERSIAN) "تجهیزات جانبی" else "Accessories")
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AcoNavyDeep,
                                selectedLabelColor = AcoWhite
                            )
                        )
                    }
                }

                ResponsiveCategoryGrid(
                    categories = displayedGroupCategories,
                    onCategoryClick = { cat -> onOpenCatalog(cat.group, cat.id) }
                )
            }
        }

        // Vehicle Compatibility Finder Card
        item(key = "vehicle_finder") {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clickable(onClick = onOpenVehicleFinder)
                    .testTag("home_vehicle_finder_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = AcoNavyDeep,
                        modifier = Modifier.size(46.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.DirectionsCar,
                                contentDescription = null,
                                tint = AcoOrangeAccent,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (lang == AppLanguage.PERSIAN) "انتخاب قطعه بر اساس خودرو" else "Find by Vehicle Compatibility",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = if (lang == AppLanguage.PERSIAN) {
                                "سازنده، مدل و سال ساخت را انتخاب کنید (نمونه آزمایشی)"
                            } else {
                                "Filter by make, model & production year (demo data)"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Featured Products Carousel
        if (featuredProducts.isNotEmpty()) {
            item(key = "section_featured") {
                ProductCarouselSection(
                    title = if (lang == AppLanguage.PERSIAN) "محصولات منتخب" else "Featured Products",
                    products = featuredProducts,
                    favoriteIds = favoriteIds,
                    onViewAll = { onOpenCatalog(null, null) },
                    onProductClick = onProductClick,
                    onToggleFavorite = onToggleFavorite,
                    onAddToCart = onAddToCart
                )
            }
        }

        // Popular Categories 4-col section
        if (popularCategories.isNotEmpty()) {
            item(key = "section_popular_cats") {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SectionHeaderRow(
                        title = if (lang == AppLanguage.PERSIAN) "دسته‌بندی‌های پرطرفدار" else "Popular Categories",
                        actionLabel = if (lang == AppLanguage.PERSIAN) "همه دسته‌ها" else "All",
                        onActionClick = { onOpenCatalog(null, null) }
                    )
                    ResponsiveCategoryGrid(
                        categories = popularCategories.take(4),
                        onCategoryClick = { cat -> onOpenCatalog(cat.group, cat.id) }
                    )
                }
            }
        }

        // Newest Products Carousel
        if (newestProducts.isNotEmpty()) {
            item(key = "section_newest") {
                ProductCarouselSection(
                    title = if (lang == AppLanguage.PERSIAN) "جدیدترین محصولات" else "Newest Products",
                    products = newestProducts,
                    favoriteIds = favoriteIds,
                    onViewAll = { onOpenCatalog(null, null) },
                    onProductClick = onProductClick,
                    onToggleFavorite = onToggleFavorite,
                    onAddToCart = onAddToCart
                )
            }
        }

        // Bestselling Products Carousel
        if (bestsellingProducts.isNotEmpty()) {
            item(key = "section_bestselling") {
                ProductCarouselSection(
                    title = if (lang == AppLanguage.PERSIAN) "پرفروش‌ترین محصولات" else "Popular Parts",
                    products = bestsellingProducts,
                    favoriteIds = favoriteIds,
                    onViewAll = { onOpenCatalog(null, null) },
                    onProductClick = onProductClick,
                    onToggleFavorite = onToggleFavorite,
                    onAddToCart = onAddToCart
                )
            }
        }

        // Special Products Carousel
        if (specialProducts.isNotEmpty()) {
            item(key = "section_special") {
                ProductCarouselSection(
                    title = if (lang == AppLanguage.PERSIAN) "محصولات ویژه" else "Special Selection",
                    products = specialProducts,
                    favoriteIds = favoriteIds,
                    onViewAll = { onOpenCatalog(null, null) },
                    onProductClick = onProductClick,
                    onToggleFavorite = onToggleFavorite,
                    onAddToCart = onAddToCart
                )
            }
        }
    }
}

@Composable
private fun PrimaryFamilyCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isHighlighted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isHighlighted) AcoNavyDeep else MaterialTheme.colorScheme.surface
        ),
        border = if (isHighlighted) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (isHighlighted) AcoOrangeAccent else MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (isHighlighted) AcoWhite else AcoNavyDeep,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = if (isHighlighted) AcoWhite else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isHighlighted) AcoWhite.copy(alpha = 0.78f) else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun ResponsiveCategoryGrid(
    categories: List<Category>,
    onCategoryClick: (Category) -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val columns = when {
            maxWidth >= 600.dp -> 5
            maxWidth >= 340.dp -> 4
            else -> 3
        }
        val rows = categories.chunked(columns)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            rows.forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowItems.forEach { cat ->
                        CategoryGridTile(
                            category = cat,
                            onClick = { onCategoryClick(cat) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    repeat(columns - rowItems.size) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun ProductCarouselSection(
    title: String,
    products: List<Product>,
    favoriteIds: Set<String>,
    onViewAll: () -> Unit,
    onProductClick: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onAddToCart: (Product) -> Unit
) {
    val lang = LocalAppLanguage.current
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeaderRow(
            title = title,
            actionLabel = if (lang == AppLanguage.PERSIAN) "مشاهده همه" else "See All",
            onActionClick = onViewAll,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(products, key = { it.id }) { product ->
                ProductCard(
                    product = product,
                    isFavorite = favoriteIds.contains(product.id),
                    onProductClick = { onProductClick(product.id) },
                    onToggleFavorite = { onToggleFavorite(product.id) },
                    onAddToCart = { onAddToCart(product) },
                    modifier = Modifier.width(178.dp)
                )
            }
        }
    }
}
