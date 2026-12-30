package com.example.core.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.localization.AppLanguage
import com.example.core.localization.LocaleFormatter
import com.example.core.model.Category
import com.example.core.model.Product
import com.example.core.model.PromoSlide
import com.example.core.ui.theme.AcoError
import com.example.core.ui.theme.AcoIndustrialBlue
import com.example.core.ui.theme.AcoNavyDeep
import com.example.core.ui.theme.AcoOrangeAccent
import com.example.core.ui.theme.AcoSuccess
import com.example.core.ui.theme.AcoWhite
import com.example.core.ui.theme.JetBrainsMonoFontFamily
import com.example.core.ui.theme.LocalAppLanguage

object ImageAssetMapper {
    @DrawableRes
    fun drawableForKey(key: String?): Int = when (key) {
        "official_logo", "logo" -> R.drawable.img_aco_official_logo
        "hero_banner" -> R.drawable.img_aco_hero_banner_1798148575276
        "hero_wire" -> R.drawable.img_hero_automotive_wire_1797941904868
        "harness" -> R.drawable.img_cat_harness_1797941906208
        "fuse_wire" -> R.drawable.img_cat_fuse_wire_1797941906273
        "battery_cable" -> R.drawable.img_cat_battery_cable_1797941906372
        "waterproof_connector" -> R.drawable.img_cat_waterproof_connector_1798148574854
        "ecu_sensor_socket" -> R.drawable.img_cat_ecu_sensor_socket_1798148575967
        "terminals_relays" -> R.drawable.img_cat_terminals_relays_1798148576546
        else -> R.drawable.img_aco_hero_banner_1798148575276
    }
}

@Composable
fun AcoAsyncDrawable(
    imageKey: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val resId = ImageAssetMapper.drawableForKey(imageKey)
    val fallbackPainter = painterResource(resId)
    val model = if (imageKey.startsWith("https://") || imageKey.startsWith("http://")) imageKey else resId
    AsyncImage(
        model = model,
        contentDescription = contentDescription,
        placeholder = fallbackPainter,
        error = fallbackPainter,
        modifier = modifier,
        contentScale = contentScale
    )
}

@Composable
fun AcoLogoMark(
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.height(size).width(size * 1.48f),
        shape = RoundedCornerShape(10.dp),
        color = AcoWhite,
        border = BorderStroke(1.dp, AcoOrangeAccent.copy(alpha = 0.45f)),
        shadowElevation = 1.dp
    ) {
        AcoAsyncDrawable(
            imageKey = "official_logo",
            contentDescription = "آکو پارت پودینه - ACO PART PODINEH Logo",
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp, vertical = 2.dp),
            contentScale = ContentScale.Fit
        )
    }
}

@Composable
fun AcoOfficialLogoBanner(
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1.5f),
        shape = RoundedCornerShape(20.dp),
        color = AcoWhite,
        shadowElevation = 3.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
    ) {
        AcoAsyncDrawable(
            imageKey = "official_logo",
            contentDescription = "آکو پارت پودینه - تولید کننده قطعات برقی خودرو",
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            contentScale = ContentScale.Fit
        )
    }
}

@Composable
fun DemoModeStrip(modifier: Modifier = Modifier) {
    val lang = LocalAppLanguage.current
    val text = if (lang == AppLanguage.PERSIAN) {
        "نسخه نمایشی آفلاین • اطلاعات فنی و قیمت‌ها صرفاً آزمایشی و به ریال (IRR) است"
    } else {
        "Offline Demo Mode • Sample specs & prices strictly in Iranian Rial (IRR)"
    }
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.72f),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(0.8.dp, AcoOrangeAccent.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Info,
                contentDescription = null,
                tint = AcoOrangeAccent,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun SectionHeaderRow(
    title: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(18.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(AcoOrangeAccent)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (actionLabel != null && onActionClick != null) {
            TextButton(
                onClick = onActionClick,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
                Spacer(Modifier.width(2.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp),
                    tint = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}

@Composable
fun PromoBannerCarousel(
    slides: List<PromoSlide>,
    onSlideClick: (PromoSlide) -> Unit,
    modifier: Modifier = Modifier
) {
    if (slides.isEmpty()) return
    val lang = LocalAppLanguage.current
    val pagerState = rememberPagerState(pageCount = { slides.size })

    Column(modifier = modifier.fillMaxWidth()) {
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 16.dp),
            pageSpacing = 12.dp,
            modifier = Modifier.fillMaxWidth()
        ) { page ->
            val slide = slides[page]
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(198.dp)
                    .clickable { onSlideClick(slide) }
                    .testTag("promo_banner_$page"),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = AcoWhite),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                if (slide.imageKey == "official_logo") {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(AcoWhite)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        AcoAsyncDrawable(
                            imageKey = slide.imageKey,
                            contentDescription = if (lang == AppLanguage.PERSIAN) slide.titleFa else slide.titleEn,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit
                        )
                    }
                } else {
                    Box(modifier = Modifier.fillMaxSize()) {
                        AcoAsyncDrawable(
                            imageKey = slide.imageKey,
                            contentDescription = if (lang == AppLanguage.PERSIAN) slide.titleFa else slide.titleEn,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            AcoNavyDeep.copy(alpha = 0.90f),
                                            AcoIndustrialBlue.copy(alpha = 0.72f),
                                            Color.Transparent
                                        )
                                    )
                                )
                        )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            color = AcoOrangeAccent,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = if (lang == AppLanguage.PERSIAN) slide.badgeFa else slide.badgeEn,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = AcoWhite,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = if (lang == AppLanguage.PERSIAN) slide.titleFa else slide.titleEn,
                                style = MaterialTheme.typography.titleLarge,
                                color = AcoWhite,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (lang == AppLanguage.PERSIAN) slide.subtitleFa else slide.subtitleEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = AcoWhite.copy(alpha = 0.88f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            color = AcoWhite,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = if (lang == AppLanguage.PERSIAN) slide.ctaFa else slide.ctaEn,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = AcoNavyDeep,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(slides.size) { idx ->
                val selected = pagerState.currentPage == idx
                Box(
                    modifier = Modifier
                        .padding(horizontal = 3.dp)
                        .height(6.dp)
                        .width(if (selected) 20.dp else 6.dp)
                        .clip(CircleShape)
                        .background(
                            if (selected) AcoOrangeAccent
                            else MaterialTheme.colorScheme.outline
                        )
                )
            }
        }
    }
}

@Composable
fun CategoryGridTile(
    category: Category,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = LocalAppLanguage.current
    val name = if (lang == AppLanguage.PERSIAN) category.nameFa else category.nameEn
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 2.dp)
            .testTag("category_tile_${category.id}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
            shadowElevation = 1.dp
        ) {
            AcoAsyncDrawable(
                imageKey = category.imageKey,
                contentDescription = name,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(4.dp)
                    .clip(RoundedCornerShape(10.dp)),
                contentScale = ContentScale.Crop
            )
        }
        Spacer(Modifier.height(5.dp))
        Text(
            text = name,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            lineHeight = 14.sp
        )
    }
}

@Composable
fun ProductCard(
    product: Product,
    isFavorite: Boolean,
    onProductClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onAddToCart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = LocalAppLanguage.current
    val title = if (lang == AppLanguage.PERSIAN) product.nameFa else product.nameEn
    val effectivePrice = product.effectivePriceRial

    Card(
        modifier = modifier
            .clickable(onClick = onProductClick)
            .testTag("product_card_${product.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                AcoAsyncDrawable(
                    imageKey = product.imageKeys.firstOrNull().orEmpty(),
                    contentDescription = title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                if (product.hasDiscount) {
                    Surface(
                        color = AcoOrangeAccent,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                    ) {
                        val pct = ((product.discountRial * 100L) / (product.priceRial ?: 1L)).coerceAtLeast(1L)
                        val label = "${LocaleFormatter.formatNumber(pct, lang)}%"
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = AcoWhite,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .testTag("fav_btn_${product.id}")
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f)
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = if (lang == AppLanguage.PERSIAN) "علاقه‌مندی" else "Favorite",
                            tint = if (isFavorite) AcoError else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .padding(6.dp)
                                .size(18.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (product.technicalCode.isNotBlank()) {
                    Text(
                        text = product.technicalCode,
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = MaterialTheme.colorScheme.secondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    minLines = 2
                )
                Spacer(Modifier.height(2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        if (product.hasDiscount && product.priceRial != null) {
                            Text(
                                text = LocaleFormatter.formatPriceRial(product.priceRial, lang),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    textDecoration = TextDecoration.LineThrough
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = LocaleFormatter.formatPriceRial(effectivePrice, lang),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = if (effectivePrice == null) AcoOrangeAccent else MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (effectivePrice != null && product.isAvailable && product.stockQuantity > 0) {
                        IconButton(
                            onClick = onAddToCart,
                            modifier = Modifier.testTag("add_cart_${product.id}")
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = AcoNavyDeep
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AddShoppingCart,
                                    contentDescription = if (lang == AppLanguage.PERSIAN) "افزودن به سبد" else "Add to cart",
                                    tint = AcoWhite,
                                    modifier = Modifier
                                        .padding(8.dp)
                                        .size(18.dp)
                                )
                            }
                        }
                    } else {
                        Surface(
                            color = if (!product.isAvailable) MaterialTheme.colorScheme.surfaceVariant else AcoOrangeAccent.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = when {
                                    effectivePrice == null -> if (lang == AppLanguage.PERSIAN) "استعلام" else "Inquiry"
                                    else -> if (lang == AppLanguage.PERSIAN) "ناموجود" else "Out"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (!product.isAvailable) MaterialTheme.colorScheme.onSurfaceVariant else AcoOrangeAccent,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyStateView(
    icon: ImageVector = Icons.Outlined.Inventory2,
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            modifier = Modifier.size(68.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(4.dp))
            Button(
                onClick = onAction,
                colors = ButtonDefaults.buttonColors(containerColor = AcoNavyDeep)
            ) {
                Text(actionLabel)
            }
        }
    }
}

@Composable
fun AvailabilityBadge(isAvailable: Boolean, stockQuantity: Int, isInquiry: Boolean) {
    val lang = LocalAppLanguage.current
    val (bg, fg, label) = when {
        isInquiry -> Triple(AcoOrangeAccent.copy(alpha = 0.14f), AcoOrangeAccent, if (lang == AppLanguage.PERSIAN) "استعلام قیمت" else "Price Inquiry")
        isAvailable && stockQuantity > 0 -> Triple(AcoSuccess.copy(alpha = 0.14f), AcoSuccess, if (lang == AppLanguage.PERSIAN) "موجود (${LocaleFormatter.formatInt(stockQuantity, lang)})" else "In Stock ($stockQuantity)")
        else -> Triple(AcoError.copy(alpha = 0.12f), AcoError, if (lang == AppLanguage.PERSIAN) "ناموجود" else "Out of Stock")
    }
    Surface(color = bg, shape = RoundedCornerShape(8.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = fg,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
