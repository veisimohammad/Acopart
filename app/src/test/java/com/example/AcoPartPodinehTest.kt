package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.core.database.AcoDatabase
import com.example.core.database.SeedCatalogData
import com.example.core.database.toEntity
import com.example.core.localization.AppLanguage
import com.example.core.localization.LocaleFormatter
import com.example.core.model.CartItem
import com.example.core.model.CategoryGroup
import com.example.core.model.OrderStatus
import com.example.core.model.SearchFilter
import com.example.core.model.SortOption
import com.example.core.repository.FavoriteRepository
import com.example.core.repository.LocalCartRepository
import com.example.core.repository.LocalOrderRepository
import com.example.core.repository.LocalProductRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AcoPartPodinehTest {

    private lateinit var db: AcoDatabase
    private lateinit var productRepo: LocalProductRepository
    private lateinit var cartRepo: LocalCartRepository
    private lateinit var orderRepo: LocalOrderRepository
    private lateinit var favoriteRepo: FavoriteRepository

    @Before
    fun setup() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AcoDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        db.ensureSeeded()
        productRepo = LocalProductRepository(db.categoryDao(), db.productDao())
        cartRepo = LocalCartRepository(db.cartDao(), db.productDao())
        orderRepo = LocalOrderRepository(db.orderDao(), db.cartDao())
        favoriteRepo = FavoriteRepository(db.favoriteDao())
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `database seeds all 28 categories and 20 demo products offline`() = runTest {
        val categories = productRepo.categories.first()
        val products = productRepo.products.first()
        assertEquals(28, categories.size)
        assertEquals(20, products.size)
        assertEquals(10, categories.count { it.group == CategoryGroup.WIRING_HARNESSES })
        assertEquals(10, categories.count { it.group == CategoryGroup.CONNECTORS })
        assertEquals(8, categories.count { it.group == CategoryGroup.COMPLEMENTARY })
    }

    @Test
    fun `search and technical filters match Persian names, codes, and connector specs`() = runTest {
        val products = productRepo.products.first()
        val byCode = productRepo.filterProducts(products, SearchFilter(query = "ecu-32p"))
        assertEquals(1, byCode.size)
        assertEquals("aco_cn_003", byCode.first().id)

        val waterproof6Pin = productRepo.filterProducts(
            products,
            SearchFilter(categoryGroup = CategoryGroup.CONNECTORS, pinCount = 6, waterproofRating = "IP67")
        )
        assertEquals(1, waterproof6Pin.size)
        assertEquals("aco_cn_001", waterproof6Pin.first().id)

        val sortedLow = productRepo.filterProducts(products, SearchFilter(sortOption = SortOption.PRICE_LOW_TO_HIGH))
        val firstPriced = sortedLow.first().effectivePriceRial!!
        val lastNonNull = sortedLow.last { it.effectivePriceRial != null }.effectivePriceRial!!
        assertTrue(firstPriced <= lastNonNull)
    }

    @Test
    fun `cart and local checkout compute strictly integer Rial totals and block duplicate orders`() = runTest {
        val harness = SeedCatalogData.products.first { it.id == "aco_wh_001" } // 48,500,000 - 3,500,000 discount
        val socket = SeedCatalogData.products.first { it.id == "aco_cn_001" }  // 1,850,000 - 150,000 discount

        assertTrue(cartRepo.addToCart(harness, 2).isSuccess)
        assertTrue(cartRepo.addToCart(socket, 3).isSuccess)

        val summary = cartRepo.cartSummary.first()
        val expectedSubtotal = (48_500_000L * 2) + (1_850_000L * 3)
        val expectedDiscount = (3_500_000L * 2) + (150_000L * 3)
        val expectedTotal = expectedSubtotal - expectedDiscount
        assertEquals(expectedSubtotal, summary.subtotalRial)
        assertEquals(expectedDiscount, summary.discountRial)
        assertEquals(expectedTotal, summary.totalRial)
        assertEquals(5, summary.totalQuantity)

        val firstOrder = orderRepo.placeLocalOrder(
            customerName = "علی رضایی",
            mobile = "۰۹۱۲۳۴۵۶۷۸۹",
            province = "تهران",
            city = "تهران",
            postalCode = "1234567890",
            fullAddress = "خیابان امیرکبیر، پلاک ۱۲",
            notes = "سفارش نمایشی",
            idempotencyKey = "idem-1"
        )
        assertTrue(firstOrder.isSuccess)
        val saved = firstOrder.getOrThrow()
        assertEquals(OrderStatus.LOCAL_REGISTERED, saved.status)
        assertEquals(expectedTotal, saved.totalRial)
        assertTrue(saved.isOfflineLocal)
        assertEquals("09123456789", saved.mobile)

        // Cart is cleared after checkout
        assertTrue(cartRepo.cartSummary.first().items.isEmpty())

        // Duplicate idempotency key is rejected
        val dup = orderRepo.placeLocalOrder(
            customerName = "علی رضایی",
            mobile = "09123456789",
            province = "تهران",
            city = "تهران",
            postalCode = "",
            fullAddress = "تهران",
            notes = "",
            idempotencyKey = "idem-1"
        )
        assertTrue(dup.isFailure)

        // Order history persisted
        assertEquals(1, orderRepo.orders.first().size)
    }

    @Test
    fun `favorites toggle and inquiry-only products cannot enter cart`() = runTest {
        val inquiryItem = SeedCatalogData.products.first { it.priceRial == null }
        assertTrue(cartRepo.addToCart(inquiryItem, 1).isFailure)

        favoriteRepo.toggleFavorite(inquiryItem.id)
        assertTrue(favoriteRepo.favoriteIds.first().contains(inquiryItem.id))
        favoriteRepo.toggleFavorite(inquiryItem.id)
        assertFalse(favoriteRepo.favoriteIds.first().contains(inquiryItem.id))
    }

    @Test
    fun `rial formatting never emits Toman and formats Persian and English numerals`() {
        val faPrice = LocaleFormatter.formatPriceRial(1_000_000L, AppLanguage.PERSIAN)
        val enPrice = LocaleFormatter.formatPriceRial(1_000_000L, AppLanguage.ENGLISH)
        assertTrue(faPrice.contains("ریال"))
        assertFalse(faPrice.contains("تومان"))
        assertEquals("۱٬۰۰۰٬۰۰۰ ریال", faPrice)
        assertEquals("1,000,000 IRR", enPrice)
        assertEquals("استعلام قیمت", LocaleFormatter.formatPriceRial(null, AppLanguage.PERSIAN))
        assertEquals("Price Inquiry", LocaleFormatter.formatPriceRial(null, AppLanguage.ENGLISH))

        val (jy, jm, jd) = LocaleFormatter.gregorianToJalali(2026, 3, 21)
        assertEquals(Triple(1405, 1, 1), Triple(jy, jm, jd))
    }
}
