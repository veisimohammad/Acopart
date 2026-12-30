package com.example.feature.product

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.core.localization.AppLanguage
import com.example.core.localization.LocaleFormatter
import com.example.core.model.Product
import com.example.core.ui.components.AcoAsyncDrawable
import com.example.core.ui.components.AvailabilityBadge
import com.example.core.ui.components.ProductCard
import com.example.core.ui.components.SectionHeaderRow
import com.example.core.ui.theme.AcoError
import com.example.core.ui.theme.AcoNavyDeep
import com.example.core.ui.theme.AcoOrangeAccent
import com.example.core.ui.theme.AcoWhite
import com.example.core.ui.theme.JetBrainsMonoFontFamily
import com.example.core.ui.theme.LocalAppLanguage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
    product: Product,
    relatedProducts: List<Product>,
    isFavorite: Boolean,
    favoriteIds: Set<String>,
    onBack: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onAddToCart: (Product, Int) -> Unit,
    onOpenProduct: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val lang = LocalAppLanguage.current
    val context = LocalContext.current
    var quantity by remember(product.id) { mutableIntStateOf(1) }
    var showSupportDialog by remember { mutableStateOf(false) }

    val images = remember(product.imageKeys) { product.imageKeys.ifEmpty { listOf("hero_banner") } }
    val pagerState = rememberPagerState(pageCount = { images.size })
    val title = if (lang == AppLanguage.PERSIAN) product.nameFa else product.nameEn
    val description = if (lang == AppLanguage.PERSIAN) product.descriptionFa else product.descriptionEn
    val warranty = if (lang == AppLanguage.PERSIAN) product.warrantyFa else product.warrantyEn
    val canBuy = product.effectivePriceRial != null && product.isAvailable && product.stockQuantity > 0

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                },
                actions = {
                    IconButton(onClick = { onToggleFavorite(product.id) }, modifier = Modifier.testTag("detail_fav_btn")) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (isFavorite) AcoOrangeAccent else AcoWhite
                        )
                    }
                    IconButton(
                        onClick = {
                            val shareText = buildString {
                                append("ACO PART PODINEH | آکو پارت پودینه\n")
                                append(title).append('\n')
                                if (product.sku.isNotBlank() && !product.sku.startsWith("WC-")) append("SKU: ").append(product.sku).append('\n')
                                if (product.technicalCode.isNotBlank()) append("کد فنی: ").append(product.technicalCode).append('\n')
                                append(LocaleFormatter.formatPriceRial(product.effectivePriceRial, lang))
                            }
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(Intent.createChooser(intent, title))
                        }
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = "Share")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AcoNavyDeep,
                    titleContentColor = AcoWhite,
                    navigationIconContentColor = AcoWhite,
                    actionIconContentColor = AcoWhite
                )
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 6.dp,
                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (canBuy) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { if (quantity > 1) quantity-- },
                                    modifier = Modifier.testTag("detail_qty_minus")
                                ) {
                                    Icon(Icons.Filled.Remove, contentDescription = "Decrease")
                                }
                                Text(
                                    text = LocaleFormatter.formatInt(quantity, lang),
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )
                                IconButton(
                                    onClick = { if (quantity < product.stockQuantity) quantity++ },
                                    modifier = Modifier.testTag("detail_qty_plus")
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = "Increase")
                                }
                            }
                        }
                        Button(
                            onClick = { onAddToCart(product, quantity) },
                            colors = ButtonDefaults.buttonColors(containerColor = AcoNavyDeep),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("detail_add_to_cart_btn")
                        ) {
                            Icon(Icons.Filled.AddShoppingCart, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(if (lang == AppLanguage.PERSIAN) "افزودن به سبد خرید" else "Add to Cart")
                        }
                    } else {
                        OutlinedButton(
                            onClick = { showSupportDialog = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Icon(Icons.Filled.SupportAgent, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                if (product.priceRial == null) {
                                    if (lang == AppLanguage.PERSIAN) "استعلام قیمت و تماس با پشتیبانی" else "Price Inquiry & Support"
                                } else {
                                    if (lang == AppLanguage.PERSIAN) "اطلاع از موجودی / پشتیبانی" else "Contact Support"
                                }
                            )
                        }
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Image Gallery
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                ) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(4f / 3f)
                    ) { idx ->
                        AcoAsyncDrawable(
                            imageKey = images[idx],
                            contentDescription = title,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                    if (images.size > 1) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            repeat(images.size) { idx ->
                                Box(
                                    modifier = Modifier
                                        .size(if (pagerState.currentPage == idx) 10.dp else 7.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (pagerState.currentPage == idx) AcoOrangeAccent
                                            else AcoWhite.copy(alpha = 0.7f)
                                        )
                                )
                            }
                        }
                    }
                }
            }

            // Title, Identifiers & Price in IRR
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AvailabilityBadge(
                                isAvailable = product.isAvailable,
                                stockQuantity = product.stockQuantity,
                                isInquiry = product.priceRial == null
                            )
                            if (product.brand.isNotBlank()) {
                                Text(
                                    text = product.brand,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                        Text(text = title, style = MaterialTheme.typography.headlineSmall)
                        if (product.hasDiscount && product.priceRial != null) {
                            Text(
                                text = LocaleFormatter.formatPriceRial(product.priceRial, lang),
                                style = MaterialTheme.typography.bodyMedium.copy(textDecoration = TextDecoration.LineThrough),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = LocaleFormatter.formatPriceRial(product.effectivePriceRial, lang),
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (product.effectivePriceRial == null) AcoOrangeAccent else MaterialTheme.colorScheme.primary
                        )
                        HorizontalDivider()
                        if (product.sku.isNotBlank() && !product.sku.startsWith("WC-")) {
                            KeyValRow("SKU", product.sku, mono = true)
                        }
                        if (product.technicalCode.isNotBlank()) {
                            KeyValRow(if (lang == AppLanguage.PERSIAN) "کد فنی" else "Technical Code", product.technicalCode, mono = true)
                        }
                        if (product.oemNumber.isNotBlank()) {
                            KeyValRow(if (lang == AppLanguage.PERSIAN) "شماره OEM" else "OEM Number", product.oemNumber, mono = true)
                        }
                        if (warranty.isNotBlank()) {
                            KeyValRow(if (lang == AppLanguage.PERSIAN) "گارانتی" else "Warranty", warranty)
                        }
                    }
                }
            }

            // Show descriptions only when supplied by the live WooCommerce product.
            if (description.isNotBlank()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = if (lang == AppLanguage.PERSIAN) "توضیحات محصول" else "Description",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Technical Specifications
            if (product.specs.isNotEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = if (lang == AppLanguage.PERSIAN) "مشخصات فنی" else "Technical Specifications",
                                style = MaterialTheme.typography.titleMedium
                            )
                            product.specs.forEachIndexed { idx, spec ->
                                if (idx > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                                KeyValRow(
                                    label = if (lang == AppLanguage.PERSIAN) spec.labelFa else spec.labelEn,
                                    value = if (lang == AppLanguage.PERSIAN) spec.valueFa else spec.valueEn
                                )
                            }
                        }
                    }
                }
            }

            // Vehicle Compatibility
            if (product.compatibility.isNotEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = if (lang == AppLanguage.PERSIAN) "سازگاری با خودرو (نمونه)" else "Vehicle Compatibility (Demo)",
                                style = MaterialTheme.typography.titleMedium
                            )
                            product.compatibility.forEach { vc ->
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("${vc.manufacturer} — ${vc.model}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                        Text(vc.productionYear, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Related Products
            if (relatedProducts.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeaderRow(
                            title = if (lang == AppLanguage.PERSIAN) "محصولات مرتبط" else "Related Products",
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(relatedProducts, key = { it.id }) { rp ->
                                ProductCard(
                                    product = rp,
                                    isFavorite = favoriteIds.contains(rp.id),
                                    onProductClick = { onOpenProduct(rp.id) },
                                    onToggleFavorite = { onToggleFavorite(rp.id) },
                                    onAddToCart = { onAddToCart(rp, 1) },
                                    modifier = Modifier.width(172.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSupportDialog) {
        AlertDialog(
            onDismissRequest = { showSupportDialog = false },
            title = { Text(if (lang == AppLanguage.PERSIAN) "پشتیبانی فروش آکو پارت پودینه" else "Sales Support") },
            text = {
                Text(
                    if (lang == AppLanguage.PERSIAN) {
                        "در نسخه اول آفلاین، ارتباط مستقیم با سرور فعال نیست. اطلاعات تماس رسمی شرکت پس از اتصال پنل مدیریت در این بخش نمایش داده خواهد شد."
                    } else {
                        "Direct server connectivity is disabled in offline v1.0. Verified company sales contacts will be configured via the future admin panel."
                    }
                )
            },
            confirmButton = {
                TextButton(onClick = { showSupportDialog = false }) {
                    Text(if (lang == AppLanguage.PERSIAN) "متوجه شدم" else "OK")
                }
            }
        )
    }
}

@Composable
private fun KeyValRow(label: String, value: String, mono: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = if (mono) {
                MaterialTheme.typography.bodySmall.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Medium
                )
            } else {
                MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold)
            },
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
