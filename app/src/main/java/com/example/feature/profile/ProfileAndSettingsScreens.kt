package com.example.feature.profile

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.localization.AppLanguage
import com.example.core.localization.AppThemeMode
import com.example.core.model.CustomerProfile
import com.example.core.model.Product
import com.example.core.model.SavedAddress
import com.example.core.ui.components.AcoLogoMark
import com.example.core.ui.components.EmptyStateView
import com.example.core.ui.components.ProductCard
import com.example.core.ui.theme.AcoError
import com.example.core.ui.theme.AcoNavyDeep
import com.example.core.ui.theme.AcoOrangeAccent
import com.example.core.ui.theme.AcoWhite
import com.example.core.ui.theme.InterFontFamily
import com.example.core.ui.theme.LocalAppLanguage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    profile: CustomerProfile,
    favoritesCount: Int,
    ordersCount: Int,
    addressesCount: Int,
    themeMode: AppThemeMode,
    onSetLanguage: (AppLanguage) -> Unit,
    onSetThemeMode: (AppThemeMode) -> Unit,
    onSaveProfile: (CustomerProfile) -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenAddresses: () -> Unit,
    onOpenOrders: () -> Unit,
    onOpenAbout: () -> Unit
) {
    val lang = LocalAppLanguage.current
    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showSupportDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (lang == AppLanguage.PERSIAN) "پروفایل و تنظیمات" else "Profile & Settings") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AcoNavyDeep,
                    titleContentColor = AcoWhite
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
            // Guest customer profile header
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = AcoNavyDeep)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AcoLogoMark(size = 54.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = profile.fullName.ifBlank {
                                    if (lang == AppLanguage.PERSIAN) "کاربر مهمان (آفلاین)" else "Guest Customer (Offline)"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = AcoWhite
                            )
                            Text(
                                text = profile.mobile.ifBlank {
                                    if (lang == AppLanguage.PERSIAN) "اطلاعات فقط روی این دستگاه ذخیره می‌شود" else "Stored locally on this device only"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = AcoWhite.copy(alpha = 0.78f)
                            )
                        }
                        OutlinedButton(
                            onClick = { showEditProfileDialog = true },
                            border = BorderStroke(1.dp, AcoOrangeAccent)
                        ) {
                            Text(if (lang == AppLanguage.PERSIAN) "ویرایش" else "Edit", color = AcoWhite)
                        }
                    }
                }
            }

            // Menu items
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column {
                        ProfileMenuRow(
                            icon = Icons.Filled.Favorite,
                            title = if (lang == AppLanguage.PERSIAN) "علاقه‌مندی‌ها" else "Favorites",
                            subtitle = if (lang == AppLanguage.PERSIAN) "$favoritesCount محصول ذخیره‌شده" else "$favoritesCount saved items",
                            onClick = onOpenFavorites,
                            testTag = "profile_favorites_row"
                        )
                        HorizontalDivider()
                        ProfileMenuRow(
                            icon = Icons.Filled.LocationOn,
                            title = if (lang == AppLanguage.PERSIAN) "آدرس‌های ذخیره‌شده" else "Saved Addresses",
                            subtitle = if (lang == AppLanguage.PERSIAN) "$addressesCount آدرس محلی" else "$addressesCount local addresses",
                            onClick = onOpenAddresses,
                            testTag = "profile_addresses_row"
                        )
                        HorizontalDivider()
                        ProfileMenuRow(
                            icon = Icons.Filled.ReceiptLong,
                            title = if (lang == AppLanguage.PERSIAN) "تاریخچه سفارشات محلی" else "Local Order History",
                            subtitle = if (lang == AppLanguage.PERSIAN) "$ordersCount سفارش ثبت‌شده" else "$ordersCount local orders",
                            onClick = onOpenOrders
                        )
                    }
                }
            }

            // Language & Theme Settings
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(if (lang == AppLanguage.PERSIAN) "زبان برنامه (RTL / LTR)" else "Language (RTL / LTR)", style = MaterialTheme.typography.titleSmall)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = lang == AppLanguage.PERSIAN,
                                onClick = { onSetLanguage(AppLanguage.PERSIAN) },
                                label = { Text("فارسی (RTL)") },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AcoNavyDeep, selectedLabelColor = AcoWhite),
                                modifier = Modifier.testTag("lang_fa_chip")
                            )
                            FilterChip(
                                selected = lang == AppLanguage.ENGLISH,
                                onClick = { onSetLanguage(AppLanguage.ENGLISH) },
                                label = { Text("English (LTR)") },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AcoNavyDeep, selectedLabelColor = AcoWhite),
                                modifier = Modifier.testTag("lang_en_chip")
                            )
                        }

                        HorizontalDivider()
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.Settings, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(if (lang == AppLanguage.PERSIAN) "پوسته ظاهری" else "Appearance", style = MaterialTheme.typography.titleSmall)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AppThemeMode.entries.forEach { mode ->
                                val label = when (mode) {
                                    AppThemeMode.LIGHT -> if (lang == AppLanguage.PERSIAN) "روشن" else "Light"
                                    AppThemeMode.DARK -> if (lang == AppLanguage.PERSIAN) "تیره" else "Dark"
                                    AppThemeMode.SYSTEM -> if (lang == AppLanguage.PERSIAN) "سیستم" else "System"
                                }
                                FilterChip(
                                    selected = themeMode == mode,
                                    onClick = { onSetThemeMode(mode) },
                                    label = { Text(label) },
                                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AcoOrangeAccent, selectedLabelColor = AcoWhite)
                                )
                            }
                        }
                    }
                }
            }

            // Support & About
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column {
                        ProfileMenuRow(
                            icon = Icons.Filled.SupportAgent,
                            title = if (lang == AppLanguage.PERSIAN) "پشتیبانی مشتریان" else "Customer Support",
                            subtitle = if (lang == AppLanguage.PERSIAN) "راهنمای نسخه آفلاین" else "Offline edition info",
                            onClick = { showSupportDialog = true }
                        )
                        HorizontalDivider()
                        ProfileMenuRow(
                            icon = Icons.Filled.Info,
                            title = if (lang == AppLanguage.PERSIAN) "درباره آکو پارت پودینه" else "About ACO PART PODINEH",
                            subtitle = "ACO PART PODINEH • v1.0.0",
                            onClick = onOpenAbout,
                            testTag = "profile_about_row"
                        )
                    }
                }
            }
        }
    }

    if (showEditProfileDialog) {
        var name by remember { mutableStateOf(profile.fullName) }
        var mobile by remember { mutableStateOf(profile.mobile) }
        var company by remember { mutableStateOf(profile.companyName) }
        var province by remember { mutableStateOf(profile.defaultProvince) }
        var city by remember { mutableStateOf(profile.defaultCity) }

        AlertDialog(
            onDismissRequest = { showEditProfileDialog = false },
            title = { Text(if (lang == AppLanguage.PERSIAN) "ویرایش اطلاعات مشتری (محلی)" else "Edit Local Profile") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(if (lang == AppLanguage.PERSIAN) "نام و نام خانوادگی" else "Full Name") }, singleLine = true)
                    OutlinedTextField(value = mobile, onValueChange = { mobile = it }, label = { Text(if (lang == AppLanguage.PERSIAN) "شماره موبایل" else "Mobile") }, singleLine = true)
                    OutlinedTextField(value = company, onValueChange = { company = it }, label = { Text(if (lang == AppLanguage.PERSIAN) "نام مجموعه / فروشگاه" else "Company") }, singleLine = true)
                    OutlinedTextField(value = province, onValueChange = { province = it }, label = { Text(if (lang == AppLanguage.PERSIAN) "استان" else "Province") }, singleLine = true)
                    OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text(if (lang == AppLanguage.PERSIAN) "شهر" else "City") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSaveProfile(CustomerProfile(name, mobile, company, province, city))
                    showEditProfileDialog = false
                }) {
                    Text(if (lang == AppLanguage.PERSIAN) "ذخیره" else "Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditProfileDialog = false }) {
                    Text(if (lang == AppLanguage.PERSIAN) "انصراف" else "Cancel")
                }
            }
        )
    }

    if (showSupportDialog) {
        AlertDialog(
            onDismissRequest = { showSupportDialog = false },
            title = { Text(if (lang == AppLanguage.PERSIAN) "پشتیبانی مشتریان" else "Customer Support") },
            text = {
                Text(
                    if (lang == AppLanguage.PERSIAN) {
                        "این نسخه کاملاً آفلاین است و داده‌های شما با هیچ سروری همگام‌سازی نمی‌شوند. شماره تماس و راه‌های ارتباطی رسمی شرکت در فاز اتصال سرور اضافه خواهند شد."
                    } else {
                        "This edition runs strictly offline and does not sync data across devices. Official company contacts will be added after backend integration."
                    }
                )
            },
            confirmButton = {
                TextButton(onClick = { showSupportDialog = false }) {
                    Text(if (lang == AppLanguage.PERSIAN) "بستن" else "Close")
                }
            }
        )
    }
}

@Composable
private fun ProfileMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .let { if (testTag != null) it.testTag(testTag) else it }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    favoriteProducts: List<Product>,
    favoriteIds: Set<String>,
    onBack: () -> Unit,
    onProductClick: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onAddToCart: (Product) -> Unit
) {
    BackHandler(onBack = onBack)
    val lang = LocalAppLanguage.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (lang == AppLanguage.PERSIAN) "محصولات مورد علاقه" else "Favorites") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null) }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AcoNavyDeep,
                    titleContentColor = AcoWhite,
                    navigationIconContentColor = AcoWhite
                )
            )
        }
    ) { padding ->
        if (favoriteProducts.isEmpty()) {
            EmptyStateView(
                icon = Icons.Filled.Favorite,
                title = if (lang == AppLanguage.PERSIAN) "لیست علاقه‌مندی‌ها خالی است" else "No favorites saved",
                subtitle = if (lang == AppLanguage.PERSIAN) "روی آیکون قلب روی محصولات بزنید تا اینجا ذخیره شوند." else "Tap the heart icon on any product to save it here.",
                modifier = Modifier.padding(padding).padding(top = 48.dp)
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(favoriteProducts.chunked(2)) { pair ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddressesScreen(
    addresses: List<SavedAddress>,
    onBack: () -> Unit,
    onSaveAddress: (SavedAddress) -> Unit,
    onSetDefault: (Long) -> Unit,
    onDeleteAddress: (Long) -> Unit
) {
    BackHandler(onBack = onBack)
    val lang = LocalAppLanguage.current
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (lang == AppLanguage.PERSIAN) "آدرس‌های ذخیره‌شده" else "Saved Addresses") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null) }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AcoNavyDeep,
                    titleContentColor = AcoWhite,
                    navigationIconContentColor = AcoWhite
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }, containerColor = AcoOrangeAccent) {
                Icon(Icons.Filled.Add, contentDescription = "Add Address", tint = AcoWhite)
            }
        }
    ) { padding ->
        if (addresses.isEmpty()) {
            EmptyStateView(
                icon = Icons.Filled.LocationOn,
                title = if (lang == AppLanguage.PERSIAN) "آدرسی ذخیره نشده است" else "No saved addresses",
                subtitle = if (lang == AppLanguage.PERSIAN) "برای تسریع در ثبت محلی سفارش، آدرس خود را اضافه کنید." else "Add an address for faster local checkout.",
                modifier = Modifier.padding(padding).padding(top = 48.dp)
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(addresses, key = { it.id }) { addr ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(if (addr.isDefault) 1.5.dp else 1.dp, if (addr.isDefault) AcoOrangeAccent else MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(addr.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Row {
                                    if (!addr.isDefault) {
                                        TextButton(onClick = { onSetDefault(addr.id) }) {
                                            Text(if (lang == AppLanguage.PERSIAN) "پیش‌فرض" else "Set Default")
                                        }
                                    }
                                    IconButton(onClick = { onDeleteAddress(addr.id) }) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = AcoError)
                                    }
                                }
                            }
                            Text("${addr.fullName} • ${addr.mobile}", style = MaterialTheme.typography.bodySmall)
                            Text("${addr.province}، ${addr.city} — ${addr.addressLine}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var name by remember { mutableStateOf("") }
        var mobile by remember { mutableStateOf("") }
        var province by remember { mutableStateOf("") }
        var city by remember { mutableStateOf("") }
        var postal by remember { mutableStateOf("") }
        var line by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text(if (lang == AppLanguage.PERSIAN) "افزودن آدرس جدید" else "New Local Address") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text(if (lang == AppLanguage.PERSIAN) "عنوان (مثلاً فروشگاه)" else "Label") }, singleLine = true)
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(if (lang == AppLanguage.PERSIAN) "نام تحویل‌گیرنده" else "Full Name") }, singleLine = true)
                    OutlinedTextField(value = mobile, onValueChange = { mobile = it }, label = { Text(if (lang == AppLanguage.PERSIAN) "موبایل" else "Mobile") }, singleLine = true)
                    OutlinedTextField(value = province, onValueChange = { province = it }, label = { Text(if (lang == AppLanguage.PERSIAN) "استان" else "Province") }, singleLine = true)
                    OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text(if (lang == AppLanguage.PERSIAN) "شهر" else "City") }, singleLine = true)
                    OutlinedTextField(value = postal, onValueChange = { postal = it }, label = { Text(if (lang == AppLanguage.PERSIAN) "کد پستی" else "Postal Code") }, singleLine = true)
                    OutlinedTextField(value = line, onValueChange = { line = it }, label = { Text(if (lang == AppLanguage.PERSIAN) "آدرس کامل" else "Address Line") }, minLines = 2)
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank() && name.isNotBlank() && line.isNotBlank()) {
                        onSaveAddress(
                            SavedAddress(
                                title = title.trim(),
                                fullName = name.trim(),
                                mobile = mobile.trim(),
                                province = province.trim(),
                                city = city.trim(),
                                postalCode = postal.trim(),
                                addressLine = line.trim(),
                                isDefault = addresses.isEmpty()
                            )
                        )
                        showAddDialog = false
                    }
                }) {
                    Text(if (lang == AppLanguage.PERSIAN) "ذخیره" else "Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text(if (lang == AppLanguage.PERSIAN) "انصراف" else "Cancel")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    val lang = LocalAppLanguage.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (lang == AppLanguage.PERSIAN) "درباره آکو پارت پودینه" else "About ACO PART PODINEH") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null) }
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
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                com.example.core.ui.components.AcoOfficialLogoBanner()
            }
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            if (lang == AppLanguage.PERSIAN) "حوزه فعالیت تخصصی" else "Specialization",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            if (lang == AppLanguage.PERSIAN) {
                                "کاتالوگ دیجیتال و سامانه ثبت محلی سفارش تخصصی دسته‌سیم‌های خودرو، سوکت و کانکتورهای ضدآب و چندپین، سوکت سنسور و ECU، سرسیم، ترمینال، سیم و کابل برق خودرو."
                            } else {
                                "Specialized offline digital catalog and local order app for automotive wiring harnesses, waterproof and multi-pin connectors, sensor & ECU sockets, crimp terminals, and automotive electrical cables."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        HorizontalDivider()
                        Text(
                            if (lang == AppLanguage.PERSIAN) "وضعیت نسخه ۱.۰" else "Version 1.0 Status",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            if (lang == AppLanguage.PERSIAN) {
                                "• کاملاً آفلاین با پایگاه‌داده Room\n• قیمت‌گذاری و محاسبات صرفاً به ریال (IRR)\n• آماده اتصال به سرور Node.js / TypeScript / PostgreSQL در فاز آینده\n• فاقد اتصال به درگاه پرداخت آنلاین در این نسخه"
                            } else {
                                "• 100% offline with local Room database\n• Strictly Iranian Rial (IRR) integer pricing\n• Architecture prepared for future Node.js / TypeScript / PostgreSQL API\n• No live online payment in this offline release"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
