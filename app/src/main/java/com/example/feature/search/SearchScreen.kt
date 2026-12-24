package com.example.feature.search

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.core.localization.AppLanguage
import com.example.core.model.CategoryGroup
import com.example.core.model.Product
import com.example.core.model.SearchFilter
import com.example.core.model.SortOption
import com.example.core.ui.components.EmptyStateView
import com.example.core.ui.components.ProductCard
import com.example.core.ui.theme.AcoNavyDeep
import com.example.core.ui.theme.AcoOrangeAccent
import com.example.core.ui.theme.AcoWhite
import com.example.core.ui.theme.LocalAppLanguage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    allProducts: List<Product>,
    filteredProducts: List<Product>,
    filter: SearchFilter,
    recentQueries: List<String>,
    favoriteIds: Set<String>,
    onBack: () -> Unit,
    onUpdateFilter: ((SearchFilter) -> SearchFilter) -> Unit,
    onClearFilters: () -> Unit,
    onCommitSearch: (String) -> Unit,
    onClearHistory: () -> Unit,
    onProductClick: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onAddToCart: (Product) -> Unit
) {
    BackHandler(onBack = onBack)
    val lang = LocalAppLanguage.current
    var showFilterSheet by remember { mutableStateOf(false) }

    val pinOptions = remember(allProducts) {
        allProducts.mapNotNull { it.pinCount }.distinct().sorted()
    }
    val ratingOptions = remember(allProducts) {
        allProducts.map { it.waterproofRating }.filter { it.isNotBlank() }.distinct().sorted()
    }
    val harnessTypes = remember(allProducts) {
        allProducts.map { it.harnessType }.filter { it.isNotBlank() }.distinct().sorted()
    }

    val quickSuggestions = remember(lang) {
        if (lang == AppLanguage.PERSIAN) {
            listOf("سوکت ضدآب", "دسته‌سیم موتور", "ECU", "سنسور", "رله", "کابل تقویتی")
        } else {
            listOf("Waterproof", "Engine Harness", "ECU", "Sensor", "Relay", "Booster")
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(if (lang == AppLanguage.PERSIAN) "جستجوی پیشرفته آفلاین" else "Advanced Search")
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showFilterSheet = true },
                        modifier = Modifier.testTag("open_filters_btn")
                    ) {
                        Icon(Icons.Filled.FilterList, contentDescription = if (lang == AppLanguage.PERSIAN) "فیلتر فنی" else "Filters")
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                OutlinedTextField(
                    value = filter.query,
                    onValueChange = { q -> onUpdateFilter { it.copy(query = q) } },
                    placeholder = {
                        Text(
                            if (lang == AppLanguage.PERSIAN) "نام محصول، کد فنی، SKU، OEM یا خودرو..."
                            else "Name, tech code, SKU, OEM or vehicle..."
                        )
                    },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (filter.query.isNotEmpty()) {
                            IconButton(onClick = { onUpdateFilter { it.copy(query = "") } }) {
                                Icon(Icons.Filled.Close, contentDescription = "Clear")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onCommitSearch(filter.query) }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_input_field")
                )
            }

            // Quick suggestions
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(quickSuggestions) { sug ->
                        FilterChip(
                            selected = filter.query.equals(sug, ignoreCase = true),
                            onClick = {
                                onUpdateFilter { it.copy(query = sug) }
                                onCommitSearch(sug)
                            },
                            label = { Text(sug) }
                        )
                    }
                }
            }

            // Recent search history
            if (recentQueries.isNotEmpty() && filter.query.isBlank()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Filled.History, contentDescription = null, modifier = Modifier.size(18.dp))
                                Text(
                                    text = if (lang == AppLanguage.PERSIAN) "جستجوهای اخیر" else "Recent Searches",
                                    style = MaterialTheme.typography.titleSmall
                                )
                            }
                            TextButton(onClick = onClearHistory) {
                                Text(if (lang == AppLanguage.PERSIAN) "پاک کردن" else "Clear")
                            }
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(recentQueries) { rec ->
                                FilterChip(
                                    selected = false,
                                    onClick = { onUpdateFilter { it.copy(query = rec) } },
                                    label = { Text(rec) }
                                )
                            }
                        }
                    }
                }
            }

            // Sort options & active filter status
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (lang == AppLanguage.PERSIAN) "نتایج: ${filteredProducts.size} کالا" else "${filteredProducts.size} Results",
                        style = MaterialTheme.typography.titleSmall
                    )
                    TextButton(onClick = onClearFilters) {
                        Text(if (lang == AppLanguage.PERSIAN) "بازنشانی فیلترها" else "Reset Filters")
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SortOption.entries.forEach { sort ->
                        val label = when (sort) {
                            SortOption.RELEVANCE -> if (lang == AppLanguage.PERSIAN) "مرتبط‌ترین" else "Relevance"
                            SortOption.PRICE_LOW_TO_HIGH -> if (lang == AppLanguage.PERSIAN) "ارزان‌ترین (ریال)" else "Price ↑"
                            SortOption.PRICE_HIGH_TO_LOW -> if (lang == AppLanguage.PERSIAN) "گران‌ترین (ریال)" else "Price ↓"
                            SortOption.NEWEST -> if (lang == AppLanguage.PERSIAN) "جدیدترین" else "Newest"
                            SortOption.NAME_ASC -> if (lang == AppLanguage.PERSIAN) "حروف الفبا" else "Name A-Z"
                        }
                        item {
                            FilterChip(
                                selected = filter.sortOption == sort,
                                onClick = { onUpdateFilter { it.copy(sortOption = sort) } },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AcoOrangeAccent,
                                    selectedLabelColor = AcoWhite
                                )
                            )
                        }
                    }
                }
            }

            if (filteredProducts.isEmpty()) {
                item {
                    EmptyStateView(
                        icon = Icons.Filled.Search,
                        title = if (lang == AppLanguage.PERSIAN) "محصولی مطابق جستجو یافت نشد" else "No matching products",
                        subtitle = if (lang == AppLanguage.PERSIAN) "عبارت یا فیلترهای فنی را تغییر دهید" else "Try another code or clear technical filters",
                        actionLabel = if (lang == AppLanguage.PERSIAN) "پاک کردن فیلترها" else "Clear Filters",
                        onAction = onClearFilters
                    )
                }
            } else {
                items(filteredProducts.chunked(2)) { pair ->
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

    if (showFilterSheet) {
        ModalBottomSheet(onDismissRequest = { showFilterSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (lang == AppLanguage.PERSIAN) "فیلترهای فنی دسته‌سیم و سوکت" else "Technical Filters",
                    style = MaterialTheme.typography.titleMedium
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = filter.availableOnly,
                        onClick = { onUpdateFilter { it.copy(availableOnly = !it.availableOnly) } },
                        label = { Text(if (lang == AppLanguage.PERSIAN) "فقط موجود" else "In Stock Only") }
                    )
                    FilterChip(
                        selected = filter.categoryGroup == CategoryGroup.WIRING_HARNESSES,
                        onClick = {
                            onUpdateFilter {
                                it.copy(categoryGroup = if (it.categoryGroup == CategoryGroup.WIRING_HARNESSES) null else CategoryGroup.WIRING_HARNESSES)
                            }
                        },
                        label = { Text(if (lang == AppLanguage.PERSIAN) "دسته‌سیم" else "Harnesses") }
                    )
                    FilterChip(
                        selected = filter.categoryGroup == CategoryGroup.CONNECTORS,
                        onClick = {
                            onUpdateFilter {
                                it.copy(categoryGroup = if (it.categoryGroup == CategoryGroup.CONNECTORS) null else CategoryGroup.CONNECTORS)
                            }
                        },
                        label = { Text(if (lang == AppLanguage.PERSIAN) "سوکت" else "Connectors") }
                    )
                }

                if (pinOptions.isNotEmpty()) {
                    Text(if (lang == AppLanguage.PERSIAN) "تعداد پین سوکت" else "Connector Pin Count", style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(pinOptions) { pins ->
                            FilterChip(
                                selected = filter.pinCount == pins,
                                onClick = { onUpdateFilter { it.copy(pinCount = if (it.pinCount == pins) null else pins) } },
                                label = { Text("$pins Pin") }
                            )
                        }
                    }
                }

                if (ratingOptions.isNotEmpty()) {
                    Text(if (lang == AppLanguage.PERSIAN) "درجه ضدآب (IP)" else "Waterproof Rating", style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(ratingOptions) { rating ->
                            FilterChip(
                                selected = filter.waterproofRating == rating,
                                onClick = { onUpdateFilter { it.copy(waterproofRating = if (it.waterproofRating == rating) null else rating) } },
                                label = { Text(rating) }
                            )
                        }
                    }
                }

                if (harnessTypes.isNotEmpty()) {
                    Text(if (lang == AppLanguage.PERSIAN) "نوع دسته‌سیم" else "Harness Type", style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(harnessTypes) { hType ->
                            FilterChip(
                                selected = filter.harnessType == hType,
                                onClick = { onUpdateFilter { it.copy(harnessType = if (it.harnessType == hType) null else hType) } },
                                label = { Text(hType) }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { onClearFilters(); showFilterSheet = false },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(if (lang == AppLanguage.PERSIAN) "حذف فیلترها" else "Clear All")
                    }
                    Button(
                        onClick = { showFilterSheet = false },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(if (lang == AppLanguage.PERSIAN) "اعمال فیلتر" else "Apply")
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
