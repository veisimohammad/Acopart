package com.example.feature.cart

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.localization.AppLanguage
import com.example.core.localization.LocaleFormatter
import com.example.core.model.CartItem
import com.example.core.model.CartSummary
import com.example.core.model.CustomerProfile
import com.example.core.model.SavedAddress
import com.example.core.ui.components.AcoAsyncDrawable
import com.example.core.ui.components.EmptyStateView
import com.example.core.ui.theme.AcoError
import com.example.core.ui.theme.AcoNavyDeep
import com.example.core.ui.theme.AcoOrangeAccent
import com.example.core.ui.theme.AcoSuccess
import com.example.core.ui.theme.AcoWhite
import com.example.core.ui.theme.LocalAppLanguage
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    summary: CartSummary,
    onUpdateQty: (String, Int) -> Unit,
    onRemoveItem: (String) -> Unit,
    onProductClick: (String) -> Unit,
    onBrowseCatalog: () -> Unit,
    onProceedCheckout: () -> Unit
) {
    val lang = LocalAppLanguage.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    val countText = LocaleFormatter.formatInt(summary.totalQuantity, lang)
                    Text(
                        if (lang == AppLanguage.PERSIAN) "سبد خرید ($countText)"
                        else "Shopping Cart ($countText)"
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AcoNavyDeep,
                    titleContentColor = AcoWhite
                )
            )
        },
        bottomBar = {
            if (summary.items.isNotEmpty()) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 6.dp,
                    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                if (lang == AppLanguage.PERSIAN) "جمع نهایی (ریال)" else "Total (IRR)",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                LocaleFormatter.formatPriceRial(summary.totalRial, lang),
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Button(
                            onClick = onProceedCheckout,
                            colors = ButtonDefaults.buttonColors(containerColor = AcoNavyDeep),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("cart_proceed_checkout_btn")
                        ) {
                            Text(
                                if (lang == AppLanguage.PERSIAN) "ادامه و ثبت محلی سفارش"
                                else "Proceed to Local Checkout"
                            )
                        }
                    }
                }
            }
        }
    ) { padding ->
        if (summary.items.isEmpty()) {
            EmptyStateView(
                icon = Icons.Outlined.ShoppingCart,
                title = if (lang == AppLanguage.PERSIAN) "سبد خرید شما خالی است" else "Your cart is empty",
                subtitle = if (lang == AppLanguage.PERSIAN) {
                    "دسته‌سیم‌ها و سوکت‌های مورد نیاز خود را از کاتالوگ اضافه کنید"
                } else {
                    "Add wiring harnesses or connectors from the offline catalog"
                },
                actionLabel = if (lang == AppLanguage.PERSIAN) "مشاهده کاتالوگ" else "Browse Catalog",
                onAction = onBrowseCatalog,
                modifier = Modifier
                    .padding(padding)
                    .padding(top = 48.dp)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(summary.items, key = { it.productId }) { item ->
                    CartItemRowCard(
                        item = item,
                        onOpenProduct = { onProductClick(item.productId) },
                        onDecrease = { onUpdateQty(item.productId, item.quantity - 1) },
                        onIncrease = { onUpdateQty(item.productId, item.quantity + 1) },
                        onRemove = { onRemoveItem(item.productId) }
                    )
                }

                item {
                    SummaryTotalsCard(summary = summary)
                }
            }
        }
    }
}

@Composable
private fun CartItemRowCard(
    item: CartItem,
    onOpenProduct: () -> Unit,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    onRemove: () -> Unit
) {
    val lang = LocalAppLanguage.current
    val name = if (lang == AppLanguage.PERSIAN) item.productNameFa else item.productNameEn

    Card(
        onClick = onOpenProduct,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AcoAsyncDrawable(
                imageKey = item.imageKey,
                contentDescription = name,
                modifier = Modifier
                    .size(76.dp)
                    .clip(RoundedCornerShape(10.dp)),
                contentScale = ContentScale.Crop
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.technicalCode,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = LocaleFormatter.formatPriceRial(item.lineTotalRial, lang),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = onDecrease) {
                                Icon(Icons.Filled.Remove, contentDescription = "Decrease", modifier = Modifier.size(18.dp))
                            }
                            Text(
                                text = LocaleFormatter.formatInt(item.quantity, lang),
                                style = MaterialTheme.typography.labelLarge
                            )
                            IconButton(onClick = onIncrease) {
                                Icon(Icons.Filled.Add, contentDescription = "Increase", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                    IconButton(onClick = onRemove) {
                        Icon(Icons.Filled.Delete, contentDescription = "Remove", tint = AcoError)
                    }
                }
            }
        }
    }
}

@Composable
fun SummaryTotalsCard(summary: CartSummary) {
    val lang = LocalAppLanguage.current
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                if (lang == AppLanguage.PERSIAN) "خلاصه مالی (صرفاً به ریال)" else "Order Summary (IRR Only)",
                style = MaterialTheme.typography.titleSmall
            )
            PriceRow(
                label = if (lang == AppLanguage.PERSIAN) "جمع کل کالاها" else "Subtotal",
                value = LocaleFormatter.formatPriceRial(summary.subtotalRial, lang)
            )
            if (summary.discountRial > 0L) {
                PriceRow(
                    label = if (lang == AppLanguage.PERSIAN) "تخفیف" else "Discount",
                    value = LocaleFormatter.formatDiscountRial(summary.discountRial, lang),
                    valueColor = AcoSuccess
                )
            }
            PriceRow(
                label = if (lang == AppLanguage.PERSIAN) "هزینه ارسال (نسخه آفلاین)" else "Shipping (Offline v1)",
                value = LocaleFormatter.formatPriceRial(summary.shippingRial, lang)
            )
            HorizontalDivider()
            PriceRow(
                label = if (lang == AppLanguage.PERSIAN) "مبلغ نهایی" else "Final Total",
                value = LocaleFormatter.formatPriceRial(summary.totalRial, lang),
                bold = true
            )
        }
    }
}

@Composable
private fun PriceRow(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface,
    bold: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = if (bold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium
        )
        Text(
            text = value,
            style = if (bold) MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold) else MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = valueColor
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    summary: CartSummary,
    profile: CustomerProfile,
    savedAddresses: List<SavedAddress>,
    isSubmitting: Boolean,
    onBack: () -> Unit,
    onSubmitLocalOrder: (
        customerName: String,
        mobile: String,
        province: String,
        city: String,
        postalCode: String,
        fullAddress: String,
        notes: String,
        idempotencyKey: String
    ) -> Unit
) {
    BackHandler(onBack = onBack)
    val lang = LocalAppLanguage.current

    val defaultAddr = remember(savedAddresses) { savedAddresses.firstOrNull { it.isDefault } ?: savedAddresses.firstOrNull() }
    var fullName by remember { mutableStateOf(defaultAddr?.fullName?.ifBlank { profile.fullName } ?: profile.fullName) }
    var mobile by remember { mutableStateOf(defaultAddr?.mobile?.ifBlank { profile.mobile } ?: profile.mobile) }
    var province by remember { mutableStateOf(defaultAddr?.province?.ifBlank { profile.defaultProvince } ?: profile.defaultProvince) }
    var city by remember { mutableStateOf(defaultAddr?.city?.ifBlank { profile.defaultCity } ?: profile.defaultCity) }
    var postalCode by remember { mutableStateOf(defaultAddr?.postalCode.orEmpty()) }
    var fullAddress by remember { mutableStateOf(defaultAddr?.addressLine.orEmpty()) }
    var notes by remember { mutableStateOf("") }
    var showReviewStep by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }
    val idempotencyKey = remember { UUID.randomUUID().toString() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (showReviewStep) {
                            if (lang == AppLanguage.PERSIAN) "بازبینی نهایی سفارش محلی" else "Review Local Order"
                        } else {
                            if (lang == AppLanguage.PERSIAN) "اطلاعات مشتری و ثبت محلی" else "Local Checkout"
                        }
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { if (showReviewStep) showReviewStep = false else onBack() }) {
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
            // Mandatory honest offline disclaimer
            item {
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, AcoOrangeAccent.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(Icons.Filled.Info, contentDescription = null, tint = AcoOrangeAccent)
                        Text(
                            text = if (lang == AppLanguage.PERSIAN) {
                                "توجه: این نسخه آفلاین است. سفارش ثبت‌شده فقط روی همین دستگاه ذخیره می‌شود و توسط شرکت دریافت نشده است. پرداخت آنلاین و ارسال سفارش به سرور در فاز بعدی فعال خواهد شد."
                            } else {
                                "Notice: Offline version. This order is saved locally on your device only and has NOT been received by ACO PART PODINEH. Online payment and backend order submission will be enabled later."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
            }

            if (!showReviewStep) {
                if (savedAddresses.isNotEmpty()) {
                    item {
                        Text(
                            if (lang == AppLanguage.PERSIAN) "انتخاب از آدرس‌های ذخیره‌شده:" else "Saved Addresses:",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            savedAddresses.take(3).forEach { addr ->
                                FilterChip(
                                    selected = fullAddress == addr.addressLine,
                                    onClick = {
                                        fullName = addr.fullName
                                        mobile = addr.mobile
                                        province = addr.province
                                        city = addr.city
                                        postalCode = addr.postalCode
                                        fullAddress = addr.addressLine
                                    },
                                    label = { Text(addr.title) }
                                )
                            }
                        }
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it; validationError = null },
                            label = { Text(if (lang == AppLanguage.PERSIAN) "نام و نام خانوادگی *" else "Full Name *") },
                            modifier = Modifier.fillMaxWidth().testTag("checkout_name_input"),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = mobile,
                            onValueChange = { mobile = it; validationError = null },
                            label = { Text(if (lang == AppLanguage.PERSIAN) "شماره موبایل *" else "Mobile Number *") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier.fillMaxWidth().testTag("checkout_mobile_input"),
                            singleLine = true
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = province,
                                onValueChange = { province = it; validationError = null },
                                label = { Text(if (lang == AppLanguage.PERSIAN) "استان *" else "Province *") },
                                modifier = Modifier.weight(1f).testTag("checkout_province_input"),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = city,
                                onValueChange = { city = it; validationError = null },
                                label = { Text(if (lang == AppLanguage.PERSIAN) "شهر *" else "City *") },
                                modifier = Modifier.weight(1f).testTag("checkout_city_input"),
                                singleLine = true
                            )
                        }
                        OutlinedTextField(
                            value = postalCode,
                            onValueChange = { postalCode = it },
                            label = { Text(if (lang == AppLanguage.PERSIAN) "کد پستی" else "Postal Code") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = fullAddress,
                            onValueChange = { fullAddress = it; validationError = null },
                            label = { Text(if (lang == AppLanguage.PERSIAN) "آدرس کامل تحویل *" else "Full Delivery Address *") },
                            modifier = Modifier.fillMaxWidth().testTag("checkout_address_input"),
                            minLines = 2
                        )
                        OutlinedTextField(
                            value = notes,
                            onValueChange = { notes = it },
                            label = { Text(if (lang == AppLanguage.PERSIAN) "توضیحات سفارش (اختیاری)" else "Order Notes (Optional)") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2
                        )
                    }
                }

                if (validationError != null) {
                    item {
                        Text(validationError!!, color = AcoError, style = MaterialTheme.typography.bodySmall)
                    }
                }

                item {
                    SummaryTotalsCard(summary = summary)
                }

                item {
                    Button(
                        onClick = {
                            if (fullName.isBlank() || mobile.isBlank() || province.isBlank() || city.isBlank() || fullAddress.isBlank()) {
                                validationError = if (lang == AppLanguage.PERSIAN) {
                                    "لطفاً تمامی فیلدهای ستاره‌دار را تکمیل کنید."
                                } else {
                                    "Please fill all required fields marked with *."
                                }
                            } else {
                                validationError = null
                                showReviewStep = true
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AcoNavyDeep),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("checkout_review_btn")
                    ) {
                        Text(if (lang == AppLanguage.PERSIAN) "بازبینی سفارش قبل از ثبت" else "Review Order")
                    }
                }
            } else {
                // Order review step
                item {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(if (lang == AppLanguage.PERSIAN) "مشخصات گیرنده" else "Customer Details", style = MaterialTheme.typography.titleSmall)
                            Text(fullName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Text(mobile, style = MaterialTheme.typography.bodySmall)
                            Text("$province، $city — $fullAddress", style = MaterialTheme.typography.bodySmall)
                            if (postalCode.isNotBlank()) {
                                Text("${if (lang == AppLanguage.PERSIAN) "کد پستی" else "Postal"}: $postalCode", style = MaterialTheme.typography.bodySmall)
                            }
                            if (notes.isNotBlank()) {
                                Text("${if (lang == AppLanguage.PERSIAN) "یادداشت" else "Notes"}: $notes", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }

                item {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(if (lang == AppLanguage.PERSIAN) "اقلام سفارش" else "Order Items", style = MaterialTheme.typography.titleSmall)
                            summary.items.forEach { item ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${if (lang == AppLanguage.PERSIAN) item.productNameFa else item.productNameEn} × ${LocaleFormatter.formatInt(item.quantity, lang)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = LocaleFormatter.formatPriceRial(item.lineTotalRial, lang),
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }

                item { SummaryTotalsCard(summary = summary) }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { showReviewStep = false },
                            modifier = Modifier.weight(1f).height(50.dp)
                        ) {
                            Text(if (lang == AppLanguage.PERSIAN) "ویرایش" else "Edit")
                        }
                        Button(
                            enabled = !isSubmitting,
                            onClick = {
                                onSubmitLocalOrder(
                                    fullName, mobile, province, city, postalCode, fullAddress, notes, idempotencyKey
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AcoOrangeAccent),
                            modifier = Modifier
                                .weight(1.6f)
                                .height(50.dp)
                                .testTag("checkout_submit_local_btn")
                        ) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (lang == AppLanguage.PERSIAN) "ثبت محلی سفارش" else "Save Local Order")
                        }
                    }
                }
            }
        }
    }
}
