package com.example.core.database

import com.example.core.model.Category
import com.example.core.model.CategoryGroup
import com.example.core.model.Product
import com.example.core.model.ProductSpec
import com.example.core.model.PromoSlide
import com.example.core.model.VehicleCompatibility

/**
 * Demonstration offline catalog for ACO PART PODINEH (آکو پارت پودینه).
 * IMPORTANT: All prices (in IRR / ریال), stock counts, SKUs, and compatibility records
 * below are clearly labeled demonstration entries for offline catalog testing.
 * Real inventory will replace these records via the future administration system.
 */
object SeedCatalogData {

    val promoSlides: List<PromoSlide> = listOf(
        PromoSlide(
            id = "slide_official_brand",
            badgeFa = "آکو پارت پودینه",
            badgeEn = "ACO PART PODINEH",
            titleFa = "تولید کننده قطعات برقی خودرو",
            titleEn = "Automotive Electrical Parts Manufacturer",
            subtitleFa = "دسته‌سیم‌های خودرو، سوکت و کانکتورهای الکتریکی",
            subtitleEn = "Automotive wiring harnesses, sockets & connectors",
            ctaFa = "مشاهده کاتالوگ",
            ctaEn = "Browse Catalog",
            imageKey = "official_logo",
            targetCategoryGroup = null
        ),
        PromoSlide(
            id = "slide_harnesses",
            badgeFa = "تخصصی دسته‌سیم خودرو",
            badgeEn = "Automotive Wiring Systems",
            titleFa = "دسته‌سیم‌های موتور، داشبورد و بدنه",
            titleEn = "Engine, Dashboard & Body Harnesses",
            subtitleFa = "طراحی‌شده بر اساس استاندارد برق خودرو • نمایش کاتالوگ آفلاین",
            subtitleEn = "Automotive electrical standard catalog • Offline demonstration mode",
            ctaFa = "مشاهده دسته‌سیم‌ها",
            ctaEn = "Browse Harnesses",
            imageKey = "hero_banner",
            targetCategoryGroup = CategoryGroup.WIRING_HARNESSES
        ),
        PromoSlide(
            id = "slide_connectors",
            badgeFa = "سوکت و کانکتور ضدآب",
            badgeEn = "Sealed Connectors & Sockets",
            titleFa = "انواع سوکت ECU، سنسور و چندپین",
            titleEn = "ECU, Sensor & Multi-Pin Sockets",
            subtitleFa = "جستجو سریع بر اساس کد فنی، تعداد پین و مدل خودرو",
            subtitleEn = "Fast lookup by technical code, pin count and vehicle model",
            ctaFa = "مشاهده سوکت‌ها",
            ctaEn = "Explore Sockets",
            imageKey = "hero_wire",
            targetCategoryGroup = CategoryGroup.CONNECTORS
        ),
        PromoSlide(
            id = "slide_cables",
            badgeFa = "سیم، کابل و ترمینال",
            badgeEn = "Cables & Crimp Terminals",
            titleFa = "کابل‌های تقویتی، خرطومی و سرسیم خودرو",
            titleEn = "Booster Cables, Looms & Terminals",
            subtitleFa = "قیمت‌ها صرفاً به ریال (IRR) در نسخه نمایشی آفلاین",
            subtitleEn = "All catalog pricing strictly in Iranian Rial (IRR)",
            ctaFa = "مشاهده تجهیزات جانبی",
            ctaEn = "View Accessories",
            imageKey = "terminals_relays",
            targetCategoryGroup = CategoryGroup.COMPLEMENTARY
        )
    )

    val categories: List<Category> = listOf(
        // Group A: Automotive Wiring Harnesses (10 categories)
        Category("cat_engine_harness", CategoryGroup.WIRING_HARNESSES, "دسته‌سیم موتور", "Engine Harness", "harness", 1, isPopular = true),
        Category("cat_dashboard_harness", CategoryGroup.WIRING_HARNESSES, "سیم‌کشی داشبورد", "Dashboard Harness", "hero_wire", 2, isPopular = true),
        Category("cat_body_harness", CategoryGroup.WIRING_HARNESSES, "سیم‌کشی بدنه", "Body Harness", "harness", 3, isPopular = false),
        Category("cat_door_harness", CategoryGroup.WIRING_HARNESSES, "سیم‌کشی درب خودرو", "Door Harness", "hero_wire", 4, isPopular = false),
        Category("cat_headlight_harness", CategoryGroup.WIRING_HARNESSES, "سیم‌کشی چراغ جلو", "Headlight Harness", "waterproof_connector", 5, isPopular = false),
        Category("cat_taillight_harness", CategoryGroup.WIRING_HARNESSES, "سیم‌کشی چراغ عقب", "Taillight Harness", "ecu_sensor_socket", 6, isPopular = false),
        Category("cat_fusebox_harness", CategoryGroup.WIRING_HARNESSES, "سیم‌کشی جعبه فیوز", "Fuse Box Harness", "terminals_relays", 7, isPopular = true),
        Category("cat_custom_harness", CategoryGroup.WIRING_HARNESSES, "دسته‌سیم سفارشی", "Custom Harness", "hero_banner", 8, isPopular = false, hasStockNotice = false),
        Category("cat_auto_wires", CategoryGroup.WIRING_HARNESSES, "انواع سیم خودرو", "Automotive Wires", "fuse_wire", 9, isPopular = true),
        Category("cat_booster_cables", CategoryGroup.WIRING_HARNESSES, "کابل‌های تقویتی", "Booster Cables", "battery_cable", 10, isPopular = false),

        // Group B: Automotive Electrical Connectors (10 categories)
        Category("cat_all_sockets", CategoryGroup.CONNECTORS, "انواع سوکت خودرو", "Auto Sockets", "waterproof_connector", 11, isPopular = true),
        Category("cat_waterproof_socket", CategoryGroup.CONNECTORS, "سوکت ضدآب", "Waterproof Socket", "waterproof_connector", 12, isPopular = true),
        Category("cat_multipin_socket", CategoryGroup.CONNECTORS, "سوکت چندپین", "Multi-Pin Socket", "ecu_sensor_socket", 13, isPopular = true),
        Category("cat_sensor_socket", CategoryGroup.CONNECTORS, "سوکت سنسور", "Sensor Socket", "ecu_sensor_socket", 14, isPopular = true),
        Category("cat_ecu_socket", CategoryGroup.CONNECTORS, "سوکت ECU", "ECU Socket", "ecu_sensor_socket", 15, isPopular = true),
        Category("cat_relay_socket", CategoryGroup.CONNECTORS, "سوکت رله", "Relay Socket", "terminals_relays", 16, isPopular = false),
        Category("cat_fuse_socket", CategoryGroup.CONNECTORS, "سوکت فیوز", "Fuse Socket", "terminals_relays", 17, isPopular = false),
        Category("cat_pigtail_socket", CategoryGroup.CONNECTORS, "سوکت سیم‌دار", "Pigtail Connector", "ecu_sensor_socket", 18, isPopular = false),
        Category("cat_terminals", CategoryGroup.CONNECTORS, "سرسیم و ترمینال", "Wire Terminals", "terminals_relays", 19, isPopular = true),
        Category("cat_repair_kit", CategoryGroup.CONNECTORS, "کیت تعمیر سوکت", "Socket Repair Kit", "waterproof_connector", 20, isPopular = false, hasStockNotice = false),

        // Group C: Complementary Products (8 categories)
        Category("cat_wire_cable", CategoryGroup.COMPLEMENTARY, "سیم و کابل خودرو", "Wire & Cable", "fuse_wire", 21, isPopular = false),
        Category("cat_conduit_loom", CategoryGroup.COMPLEMENTARY, "روکش سیم خرطومی", "Corrugated Loom", "terminals_relays", 22, isPopular = false),
        Category("cat_wire_protection", CategoryGroup.COMPLEMENTARY, "محافظ سیم", "Wire Protection", "harness", 23, isPopular = false),
        Category("cat_cable_ties", CategoryGroup.COMPLEMENTARY, "بست سیم‌کشی", "Wiring Clips & Ties", "terminals_relays", 24, isPopular = false),
        Category("cat_electrical_fittings", CategoryGroup.COMPLEMENTARY, "اتصالات الکتریکی", "Electrical Fittings", "waterproof_connector", 25, isPopular = false),
        Category("cat_wiring_accessories", CategoryGroup.COMPLEMENTARY, "تجهیزات جانبی", "Wiring Accessories", "terminals_relays", 26, isPopular = false),
        Category("cat_ignition_cable", CategoryGroup.COMPLEMENTARY, "وایر و کابل تقویتی", "Power & Ignition Leads", "battery_cable", 27, isPopular = false),
        Category("cat_relays_aux", CategoryGroup.COMPLEMENTARY, "رله و تجهیزات جانبی", "Relays & Aux", "terminals_relays", 28, isPopular = false)
    )

    val products: List<Product> = listOf(
        Product(
            id = "aco_wh_001",
            nameFa = "دسته‌سیم کامل موتور (نمونه آزمایشی)",
            nameEn = "Complete Engine Wiring Harness (Demo)",
            sku = "ACO-WH-1001",
            technicalCode = "ENG-HRN-D01",
            oemNumber = "DEMO-OEM-0101",
            categoryId = "cat_engine_harness",
            categoryGroup = CategoryGroup.WIRING_HARNESSES,
            brand = "ACO PART PODINEH",
            descriptionFa = "نمونه نمایشی دسته‌سیم اصلی موتور دارای روکش خرطومی مقاوم در برابر حرارت و سوکت‌های آب‌بندی‌شده. این کالا صرفاً جهت نمایش ساختار کاتالوگ آفلاین ثبت شده است.",
            descriptionEn = "Demonstration engine wiring harness entry featuring corrugated heat-resistant loom and sealed connectors. Offline catalog sample data.",
            imageKeys = listOf("harness", "hero_banner"),
            specs = listOf(
                ProductSpec("نوع دسته‌سیم", "Harness Type", "اصلی موتور", "Main Engine"),
                ProductSpec("تعداد رشته سیم (نمونه)", "Wire Count (Demo)", "۴۸ رشته", "48 wires"),
                ProductSpec("طول تقریبی کابل", "Approx. Length", "۱۸۵ سانتی‌متر", "185 cm"),
                ProductSpec("تعداد کانکتور", "Connector Count", "۱۴ عدد", "14 pcs"),
                ProductSpec("وضعیت داده", "Data Status", "داده نمایشی آفلاین", "Offline Demo Data")
            ),
            compatibility = listOf(
                VehicleCompatibility("ایران‌خودرو", "پژو ۲۰۶ تیپ ۵ (نمونه)", "1395-1400", "TU5"),
                VehicleCompatibility("ایران‌خودرو", "رانا پلاس (نمونه)", "1399-1402", "TU5P")
            ),
            stockQuantity = 12,
            priceRial = 48_500_000L,
            discountRial = 3_500_000L,
            isAvailable = true,
            warrantyFa = "اطلاعات گارانتی نمونه (پس از اتصال سرور تأیید می‌شود)",
            warrantyEn = "Sample warranty field (verified after backend sync)",
            isFeatured = true,
            isBestselling = true,
            isSpecial = true,
            harnessType = "engine",
            wireCount = 48,
            cableLengthCm = 185,
            connectorCount = 14
        ),
        Product(
            id = "aco_wh_002",
            nameFa = "دسته‌سیم پشت داشبورد (نمونه نمایشی)",
            nameEn = "Dashboard Sub-Harness Assembly (Demo)",
            sku = "ACO-WH-1002",
            technicalCode = "DSH-HRN-D02",
            oemNumber = "DEMO-OEM-0102",
            categoryId = "cat_dashboard_harness",
            categoryGroup = CategoryGroup.WIRING_HARNESSES,
            brand = "ACO PART PODINEH",
            descriptionFa = "مدل نمایشی سیم‌کشی داشبورد شامل شاخه‌های کلیدهای کنسول، پشت آمپر و سیستم تهویه.",
            descriptionEn = "Demonstration dashboard harness assembly covering cluster, console switches, and HVAC branches.",
            imageKeys = listOf("hero_wire", "harness"),
            specs = listOf(
                ProductSpec("نوع دسته‌سیم", "Harness Type", "داشبورد", "Dashboard"),
                ProductSpec("تعداد رشته سیم", "Wire Count", "۳۶ رشته", "36 wires"),
                ProductSpec("تعداد کانکتور", "Connector Count", "۱۱ عدد", "11 pcs")
            ),
            compatibility = listOf(
                VehicleCompatibility("ایران‌خودرو", "سمند LX (نمونه)", "1394-1399", "EF7"),
                VehicleCompatibility("ایران‌خودرو", "دنا پلاس (نمونه)", "1398-1402", "EF7")
            ),
            stockQuantity = 6,
            priceRial = 39_000_000L,
            discountRial = 0L,
            isAvailable = true,
            warrantyFa = "نیازمند تأیید نهایی در سیستم مدیریت",
            warrantyEn = "Pending final verification in admin panel",
            isFeatured = true,
            isNewest = true,
            harnessType = "dashboard",
            wireCount = 36,
            cableLengthCm = 145,
            connectorCount = 11
        ),
        Product(
            id = "aco_wh_003",
            nameFa = "دسته‌سیم درب جلو سمت راننده (نمونه)",
            nameEn = "Front Door Wiring Harness (Demo)",
            sku = "ACO-WH-1003",
            technicalCode = "DOR-HRN-D03",
            oemNumber = "DEMO-OEM-0103",
            categoryId = "cat_door_harness",
            categoryGroup = CategoryGroup.WIRING_HARNESSES,
            brand = "ACO PART PODINEH",
            descriptionFa = "نمونه کاتالوگ دسته‌سیم درب خودرو جهت شیشه‌بالابر، قفل مرکزی و آینه برقی.",
            descriptionEn = "Sample door wiring harness for power window, central lock, and mirror circuits.",
            imageKeys = listOf("harness", "hero_wire"),
            specs = listOf(
                ProductSpec("نوع دسته‌سیم", "Harness Type", "درب خودرو", "Door Harness"),
                ProductSpec("طول کابل", "Cable Length", "۹۵ سانتی‌متر", "95 cm"),
                ProductSpec("تعداد رشته سیم", "Wire Count", "۱۸ رشته", "18 wires")
            ),
            compatibility = listOf(
                VehicleCompatibility("سایپا", "کوییک (نمونه)", "1398-1403", "M15"),
                VehicleCompatibility("سایپا", "تیبا ۲ (نمونه)", "1395-1401", "M15")
            ),
            stockQuantity = 18,
            priceRial = 9_400_000L,
            discountRial = 400_000L,
            isAvailable = true,
            warrantyFa = "داده آزمایشی",
            warrantyEn = "Demo record",
            isNewest = true,
            harnessType = "door",
            wireCount = 18,
            cableLengthCm = 95,
            connectorCount = 6
        ),
        Product(
            id = "aco_wh_004",
            nameFa = "دسته‌سیم چراغ جلو تقویت‌شده (نمونه)",
            nameEn = "Headlight Relay Wiring Harness (Demo)",
            sku = "ACO-WH-1004",
            technicalCode = "HLT-HRN-D04",
            oemNumber = "DEMO-OEM-0104",
            categoryId = "cat_headlight_harness",
            categoryGroup = CategoryGroup.WIRING_HARNESSES,
            brand = "ACO PART PODINEH",
            descriptionFa = "دسته‌سیم نمایشی چراغ جلو با سوکت ضدآب و پایه رله جهت محافظت از مدار برق روشنایی.",
            descriptionEn = "Sample headlight wiring harness with sealed sockets and relay base.",
            imageKeys = listOf("waterproof_connector", "terminals_relays"),
            specs = listOf(
                ProductSpec("نوع دسته‌سیم", "Harness Type", "چراغ جلو", "Headlight"),
                ProductSpec("تعداد رشته سیم", "Wire Count", "۱۰ رشته", "10 wires"),
                ProductSpec("طول کابل", "Cable Length", "۱۱۰ سانتی‌متر", "110 cm")
            ),
            compatibility = listOf(
                VehicleCompatibility("عمومی", "خودروهای سواری (نمونه)", "1390-1403", "Universal")
            ),
            stockQuantity = 24,
            priceRial = 6_800_000L,
            discountRial = 0L,
            isAvailable = true,
            isBestselling = true,
            isSpecial = true,
            harnessType = "headlight",
            wireCount = 10,
            cableLengthCm = 110,
            connectorCount = 4
        ),
        Product(
            id = "aco_wh_005",
            nameFa = "دسته‌سیم جعبه فیوز محفظه موتور (نمونه)",
            nameEn = "Engine Bay Fuse Box Harness (Demo)",
            sku = "ACO-WH-1005",
            technicalCode = "FSB-HRN-D05",
            oemNumber = "DEMO-OEM-0105",
            categoryId = "cat_fusebox_harness",
            categoryGroup = CategoryGroup.WIRING_HARNESSES,
            brand = "ACO PART PODINEH",
            descriptionFa = "نمونه نمایشی شاخه سیم‌کشی متصل به جعبه فیوز داخل موتور با ترمینال‌های پرسی استاندارد.",
            descriptionEn = "Demonstration engine bay fuse box harness branch with crimped terminals.",
            imageKeys = listOf("terminals_relays", "harness"),
            specs = listOf(
                ProductSpec("نوع دسته‌سیم", "Harness Type", "جعبه فیوز", "Fuse Box"),
                ProductSpec("تعداد رشته سیم", "Wire Count", "۲۶ رشته", "26 wires"),
                ProductSpec("تعداد کانکتور", "Connector Count", "۸ عدد", "8 pcs")
            ),
            compatibility = listOf(
                VehicleCompatibility("ایران‌خودرو", "پژو ۴۰۵ / پارس (نمونه)", "1392-1401", "XU7")
            ),
            stockQuantity = 0,
            priceRial = null, // Triggers "استعلام قیمت"
            discountRial = 0L,
            isAvailable = false,
            isFeatured = true,
            harnessType = "fusebox",
            wireCount = 26,
            cableLengthCm = 120,
            connectorCount = 8
        ),
        Product(
            id = "aco_wh_006",
            nameFa = "دسته‌سیم سفارشی پروژه صنعتی (نمونه)",
            nameEn = "Custom Industrial Wiring Harness (Demo)",
            sku = "ACO-WH-1006",
            technicalCode = "CST-HRN-D06",
            oemNumber = "DEMO-CUSTOM-01",
            categoryId = "cat_custom_harness",
            categoryGroup = CategoryGroup.WIRING_HARNESSES,
            brand = "ACO PART PODINEH",
            descriptionFa = "ثبت مشخصات برای ساخت دسته‌سیم‌های سفارشی بر اساس نقشه فنی. قیمت‌گذاری پس از بررسی مهندسی انجام می‌شود.",
            descriptionEn = "Custom wiring harness fabrication entry based on technical schematics. Pricing requires inquiry.",
            imageKeys = listOf("hero_banner", "harness"),
            specs = listOf(
                ProductSpec("نوع دسته‌سیم", "Harness Type", "سفارشی", "Custom"),
                ProductSpec("شیوه قیمت‌گذاری", "Pricing", "استعلام قیمت", "Price Inquiry")
            ),
            compatibility = listOf(
                VehicleCompatibility("سفارشی", "بر اساس نقشه فنی", "همه سال‌ها", "Custom")
            ),
            stockQuantity = 0,
            priceRial = null,
            discountRial = 0L,
            isAvailable = true,
            isSpecial = true,
            harnessType = "custom"
        ),
        Product(
            id = "aco_cn_001",
            nameFa = "سوکت ضدآب ۶ پین دو ردیفه (نمونه)",
            nameEn = "6-Pin Sealed Waterproof Connector (Demo)",
            sku = "ACO-CN-2001",
            technicalCode = "WP-6P-2R-D01",
            oemNumber = "DEMO-CN-601",
            categoryId = "cat_waterproof_socket",
            categoryGroup = CategoryGroup.CONNECTORS,
            brand = "ACO PART PODINEH",
            descriptionFa = "سوکت خودرو ضدآب ۶ پین مجهز به واشر سیلیکونی مقاوم در برابر رطوبت و گردوغبار. داده نمایشی جهت آزمایش فیلتر تعداد پین و درجه آب‌بندی.",
            descriptionEn = "Demonstration 6-pin dual-row sealed automotive connector with silicone weather seals.",
            imageKeys = listOf("waterproof_connector", "ecu_sensor_socket"),
            specs = listOf(
                ProductSpec("نوع سوکت", "Connector Type", "ضدآب سیلیکونی", "Waterproof"),
                ProductSpec("تعداد پین", "Pin Count", "۶ پین", "6 Pin"),
                ProductSpec("تعداد ردیف", "Rows", "۲ ردیف", "2 Rows"),
                ProductSpec("درجه حفاظت (نمونه)", "Protection Rating", "IP67", "IP67"),
                ProductSpec("جنسیت", "Gender", "مادگی / نری", "Female / Male")
            ),
            compatibility = listOf(
                VehicleCompatibility("عمومی", "اتصالات موتور و چراغ", "1390-1404", "Universal")
            ),
            stockQuantity = 120,
            priceRial = 1_850_000L,
            discountRial = 150_000L,
            isAvailable = true,
            warrantyFa = "تست نمایشی کاتالوگ",
            warrantyEn = "Catalog demo entry",
            isFeatured = true,
            isBestselling = true,
            connectorType = "waterproof",
            pinCount = 6,
            rowCount = 2,
            waterproofRating = "IP67",
            terminalType = "Sealed Crimp",
            connectorGender = "Female"
        ),
        Product(
            id = "aco_cn_002",
            nameFa = "سوکت ضدآب ۸ پین با قفل ایمنی (نمونه)",
            nameEn = "8-Pin Waterproof Locking Connector (Demo)",
            sku = "ACO-CN-2002",
            technicalCode = "WP-8P-2R-D02",
            oemNumber = "DEMO-CN-802",
            categoryId = "cat_waterproof_socket",
            categoryGroup = CategoryGroup.CONNECTORS,
            brand = "ACO PART PODINEH",
            descriptionFa = "سوکت آب‌بندی‌شده ۸ پین دو ردیفه با خار قفل‌شو مناسب شاخه‌های در معرض پاشش آب.",
            descriptionEn = "Sample 8-pin dual-row waterproof locking socket designed for harsh automotive environments.",
            imageKeys = listOf("waterproof_connector"),
            specs = listOf(
                ProductSpec("نوع سوکت", "Connector Type", "ضدآب", "Waterproof"),
                ProductSpec("تعداد پین", "Pin Count", "۸ پین", "8 Pin"),
                ProductSpec("تعداد ردیف", "Rows", "۲ ردیف", "2 Rows"),
                ProductSpec("درجه حفاظت", "Rating", "IP68", "IP68")
            ),
            compatibility = listOf(
                VehicleCompatibility("ایران‌خودرو", "دنا / سورن (نمونه)", "1394-1403", "EF7"),
                VehicleCompatibility("سایپا", "شاهین (نمونه)", "1400-1403", "M15TC")
            ),
            stockQuantity = 85,
            priceRial = 2_450_000L,
            discountRial = 0L,
            isAvailable = true,
            isNewest = true,
            isBestselling = true,
            connectorType = "waterproof",
            pinCount = 8,
            rowCount = 2,
            waterproofRating = "IP68",
            terminalType = "Gold/Brass Pin",
            connectorGender = "Female"
        ),
        Product(
            id = "aco_cn_003",
            nameFa = "سوکت ECU چندردیفه ۳۲ پین (نمونه)",
            nameEn = "32-Pin Multi-Row ECU Connector (Demo)",
            sku = "ACO-CN-2003",
            technicalCode = "ECU-32P-2R-D03",
            oemNumber = "DEMO-ECU-320",
            categoryId = "cat_ecu_socket",
            categoryGroup = CategoryGroup.CONNECTORS,
            brand = "ACO PART PODINEH",
            descriptionFa = "نمونه نمایشی سوکت یونیت کنترل موتور (ECU) ۳۲ پین دو ردیفه مناسب تعمیرات برق خودرو.",
            descriptionEn = "Demonstration 32-pin dual-row ECU socket housing with wire leads.",
            imageKeys = listOf("ecu_sensor_socket", "hero_banner"),
            specs = listOf(
                ProductSpec("نوع سوکت", "Connector Type", "سوکت ECU", "ECU Connector"),
                ProductSpec("تعداد پین", "Pin Count", "۳۲ پین", "32 Pin"),
                ProductSpec("تعداد ردیف", "Rows", "۲ ردیف", "2 Rows"),
                ProductSpec("درجه حفاظت", "Rating", "IP65", "IP65")
            ),
            compatibility = listOf(
                VehicleCompatibility("ایران‌خودرو", "پژو ۲۰۶ / ۲۰۷ (نمونه)", "1393-1402", "TU5"),
                VehicleCompatibility("ایران‌خودرو", "پژو پارس (نمونه)", "1394-1401", "XU7")
            ),
            stockQuantity = 19,
            priceRial = 12_800_000L,
            discountRial = 1_200_000L,
            isAvailable = true,
            isFeatured = true,
            isSpecial = true,
            connectorType = "ecu",
            pinCount = 32,
            rowCount = 2,
            waterproofRating = "IP65",
            terminalType = "Micro ECU Terminal",
            connectorGender = "Female"
        ),
        Product(
            id = "aco_cn_004",
            nameFa = "سوکت سنسور اکسیژن و دریچه گاز سیم‌دار (نمونه)",
            nameEn = "4-Pin Sensor Pigtail Socket (Demo)",
            sku = "ACO-CN-2004",
            technicalCode = "SNS-4P-1R-D04",
            oemNumber = "DEMO-SNS-404",
            categoryId = "cat_sensor_socket",
            categoryGroup = CategoryGroup.CONNECTORS,
            brand = "ACO PART PODINEH",
            descriptionFa = "سوکت سنسور ۴ پین سیم‌دار (Pigtail) مناسب نمایش کاتالوگ تعویض سریع سوکت‌های آسیب‌دیده.",
            descriptionEn = "Demonstration 4-pin pre-wired sensor pigtail socket.",
            imageKeys = listOf("ecu_sensor_socket"),
            specs = listOf(
                ProductSpec("نوع سوکت", "Connector Type", "سنسور سیم‌دار", "Sensor Pigtail"),
                ProductSpec("تعداد پین", "Pin Count", "۴ پین", "4 Pin"),
                ProductSpec("تعداد ردیف", "Rows", "۱ ردیف", "1 Row"),
                ProductSpec("درجه حفاظت", "Rating", "IP67", "IP67")
            ),
            compatibility = listOf(
                VehicleCompatibility("ایران‌خودرو", "دنا پلاس / رانا (نمونه)", "1397-1403", "EF7/TU5"),
                VehicleCompatibility("سایپا", "ساینا / کوییک (نمونه)", "1397-1403", "M15")
            ),
            stockQuantity = 140,
            priceRial = 1_350_000L,
            discountRial = 0L,
            isAvailable = true,
            isBestselling = true,
            isNewest = true,
            connectorType = "sensor",
            pinCount = 4,
            rowCount = 1,
            waterproofRating = "IP67",
            terminalType = "Sealed Pigtail",
            connectorGender = "Female"
        ),
        Product(
            id = "aco_cn_005",
            nameFa = "سوکت چندپین ۲۴ پین صنعتی (نمونه)",
            nameEn = "24-Pin Multi-Pin Connector (Demo)",
            sku = "ACO-CN-2005",
            technicalCode = "MPN-24P-2R-D05",
            oemNumber = "DEMO-MP-240",
            categoryId = "cat_multipin_socket",
            categoryGroup = CategoryGroup.CONNECTORS,
            brand = "ACO PART PODINEH",
            descriptionFa = "کانکتور چندپین ۲۴ پین مناسب انشعابات سیم‌کشی بدنه و داشبورد.",
            descriptionEn = "Sample 24-pin multi-pin automotive connector for body and interior looms.",
            imageKeys = listOf("ecu_sensor_socket", "waterproof_connector"),
            specs = listOf(
                ProductSpec("تعداد پین", "Pin Count", "۲۴ پین", "24 Pin"),
                ProductSpec("تعداد ردیف", "Rows", "۲ ردیف", "2 Rows"),
                ProductSpec("درجه حفاظت", "Rating", "IP54", "IP54")
            ),
            compatibility = listOf(
                VehicleCompatibility("عمومی", "کابین و داشبورد", "1392-1404", "Universal")
            ),
            stockQuantity = 42,
            priceRial = 4_900_000L,
            discountRial = 0L,
            isAvailable = true,
            isFeatured = true,
            connectorType = "multipin",
            pinCount = 24,
            rowCount = 2,
            waterproofRating = "IP54",
            connectorGender = "Female"
        ),
        Product(
            id = "aco_cn_006",
            nameFa = "سوکت رله ۵ پین سیم‌دار (نمونه)",
            nameEn = "5-Pin Automotive Relay Socket (Demo)",
            sku = "ACO-CN-2006",
            technicalCode = "RLY-5P-D06",
            oemNumber = "DEMO-RLY-05",
            categoryId = "cat_relay_socket",
            categoryGroup = CategoryGroup.CONNECTORS,
            brand = "ACO PART PODINEH",
            descriptionFa = "پایه و سوکت رله ۵ پین با سیم‌های رنگی جهت سیم‌کشی فن، چراغ و بوق خودرو.",
            descriptionEn = "Sample 5-pin automotive relay socket with pre-crimped color-coded leads.",
            imageKeys = listOf("terminals_relays"),
            specs = listOf(
                ProductSpec("نوع سوکت", "Connector Type", "سوکت رله", "Relay Socket"),
                ProductSpec("تعداد پین", "Pin Count", "۵ پین", "5 Pin"),
                ProductSpec("درجه حفاظت", "Rating", "IP54", "IP54")
            ),
            compatibility = listOf(
                VehicleCompatibility("عمومی", "رله ۱۲ ولت خودرو", "همه سال‌ها", "12V")
            ),
            stockQuantity = 210,
            priceRial = 950_000L,
            discountRial = 50_000L,
            isAvailable = true,
            isBestselling = true,
            connectorType = "relay",
            pinCount = 5,
            rowCount = 2,
            waterproofRating = "IP54"
        ),
        Product(
            id = "aco_cn_007",
            nameFa = "سوکت فیوز تیغه‌ای سیم‌دار ضدآب (نمونه)",
            nameEn = "Inline Blade Fuse Holder Socket (Demo)",
            sku = "ACO-CN-2007",
            technicalCode = "FUS-HLD-D07",
            oemNumber = "DEMO-FUS-07",
            categoryId = "cat_fuse_socket",
            categoryGroup = CategoryGroup.CONNECTORS,
            brand = "ACO PART PODINEH",
            descriptionFa = "نگهدارنده فیوز تیغه‌ای درپوش‌دار همراه با سیم مسی انعطاف‌پذیر.",
            descriptionEn = "Sample inline covered blade fuse holder socket with copper leads.",
            imageKeys = listOf("terminals_relays"),
            specs = listOf(
                ProductSpec("نوع سوکت", "Socket Type", "سوکت فیوز", "Fuse Holder"),
                ProductSpec("درجه حفاظت", "Rating", "IP65", "IP65")
            ),
            compatibility = listOf(
                VehicleCompatibility("عمومی", "مدار محافظ خودرو", "همه سال‌ها", "12V/24V")
            ),
            stockQuantity = 180,
            priceRial = 680_000L,
            discountRial = 0L,
            isAvailable = true,
            isNewest = true,
            connectorType = "fuse",
            pinCount = 2,
            rowCount = 1,
            waterproofRating = "IP65"
        ),
        Product(
            id = "aco_cn_008",
            nameFa = "سوکت سیم‌دار ۲ پین سنسور دور موتور (نمونه)",
            nameEn = "2-Pin Crank Sensor Pigtail (Demo)",
            sku = "ACO-CN-2008",
            technicalCode = "PGT-2P-D08",
            oemNumber = "DEMO-PGT-02",
            categoryId = "cat_pigtail_socket",
            categoryGroup = CategoryGroup.CONNECTORS,
            brand = "ACO PART PODINEH",
            descriptionFa = "نمونه نمایشی سوکت سیم‌دار ۲ پین با واشر سیلیکونی جهت تعمیرات سنسورها.",
            descriptionEn = "Demonstration 2-pin sealed sensor pigtail connector.",
            imageKeys = listOf("ecu_sensor_socket", "waterproof_connector"),
            specs = listOf(
                ProductSpec("تعداد پین", "Pin Count", "۲ پین", "2 Pin"),
                ProductSpec("تعداد ردیف", "Rows", "۱ ردیف", "1 Row"),
                ProductSpec("درجه حفاظت", "Rating", "IP67", "IP67")
            ),
            compatibility = listOf(
                VehicleCompatibility("سایپا", "پراید / تیبا (نمونه)", "1390-1402", "M13/M15")
            ),
            stockQuantity = 95,
            priceRial = 820_000L,
            discountRial = 0L,
            isAvailable = true,
            connectorType = "pigtail",
            pinCount = 2,
            rowCount = 1,
            waterproofRating = "IP67"
        ),
        Product(
            id = "aco_cn_009",
            nameFa = "بسته سرسیم و ترمینال برنجی خودرو (نمونه)",
            nameEn = "Assorted Brass Crimp Terminal Set (Demo)",
            sku = "ACO-CN-2009",
            technicalCode = "TRM-BRS-D09",
            oemNumber = "DEMO-TRM-09",
            categoryId = "cat_terminals",
            categoryGroup = CategoryGroup.CONNECTORS,
            brand = "ACO PART PODINEH",
            descriptionFa = "مجموعه نمایشی سرسیم حلقه‌ای، فیشی و ترمینال‌های پرسی برق خودرو.",
            descriptionEn = "Demonstration assortment of brass ring lugs, spade terminals, and butt splices.",
            imageKeys = listOf("terminals_relays"),
            specs = listOf(
                ProductSpec("نوع ترمینال", "Terminal Type", "حلقه‌ای و فیشی", "Ring & Spade"),
                ProductSpec("تعداد در بسته", "Pack Size", "۵۰ عدد (نمونه)", "50 pcs (Demo)")
            ),
            compatibility = listOf(
                VehicleCompatibility("عمومی", "همه خودروها", "همه سال‌ها", "Universal")
            ),
            stockQuantity = 64,
            priceRial = 3_200_000L,
            discountRial = 200_000L,
            isAvailable = true,
            isSpecial = true,
            isBestselling = true,
            terminalType = "Ring & Spade"
        ),
        Product(
            id = "aco_cm_001",
            nameFa = "قرقره سیم افشان برق خودرو (نمونه)",
            nameEn = "Automotive Primary Wire Spool (Demo)",
            sku = "ACO-CM-3001",
            technicalCode = "WIR-AUTO-D01",
            oemNumber = "DEMO-WIR-15",
            categoryId = "cat_auto_wires",
            categoryGroup = CategoryGroup.WIRING_HARNESSES,
            brand = "ACO PART PODINEH",
            descriptionFa = "نمونه نمایشی سیم مسی افشان خودرویی با عایق رنگی مقاوم در برابر حرارت.",
            descriptionEn = "Sample automotive stranded copper wire spool with heat-resistant insulation.",
            imageKeys = listOf("fuse_wire", "hero_wire"),
            specs = listOf(
                ProductSpec("جنس هادی", "Conductor", "مس افشان (نمونه)", "Stranded Copper"),
                ProductSpec("واحد فروش", "Unit", "قرقره نمایشی", "Sample Spool")
            ),
            compatibility = listOf(
                VehicleCompatibility("عمومی", "سیم‌کشی عمومی خودرو", "همه سال‌ها", "12V/24V")
            ),
            stockQuantity = 50,
            priceRial = 7_500_000L,
            discountRial = 0L,
            isAvailable = true,
            isFeatured = true,
            isNewest = true
        ),
        Product(
            id = "aco_cm_002",
            nameFa = "کابل تقویتی باتری و اتصال بدنه (نمونه)",
            nameEn = "Heavy-Duty Battery & Ground Cable (Demo)",
            sku = "ACO-CM-3002",
            technicalCode = "CBL-BAT-D02",
            oemNumber = "DEMO-BAT-02",
            categoryId = "cat_booster_cables",
            categoryGroup = CategoryGroup.WIRING_HARNESSES,
            brand = "ACO PART PODINEH",
            descriptionFa = "نمونه کابل ضخیم اتصال باتری و ارت مجهز به کابلشو پرسی قلع‌اندود.",
            descriptionEn = "Demonstration heavy-duty battery and chassis ground cable with crimped lugs.",
            imageKeys = listOf("battery_cable"),
            specs = listOf(
                ProductSpec("نوع کابل", "Cable Type", "تقویتی باتری / ارت", "Battery / Ground"),
                ProductSpec("طول تقریبی", "Length", "۶۵ سانتی‌متر (نمونه)", "65 cm (Demo)")
            ),
            compatibility = listOf(
                VehicleCompatibility("عمومی", "سواری و نیمه‌سنگین", "همه سال‌ها", "12V/24V")
            ),
            stockQuantity = 38,
            priceRial = 8_900_000L,
            discountRial = 900_000L,
            isAvailable = true,
            isBestselling = true,
            isSpecial = true,
            cableLengthCm = 65
        ),
        Product(
            id = "aco_cm_003",
            nameFa = "روکش سیم خرطومی محافظ (نمونه)",
            nameEn = "Corrugated Split Loom Conduit (Demo)",
            sku = "ACO-CM-3003",
            technicalCode = "CON-LUM-D03",
            oemNumber = "DEMO-CON-03",
            categoryId = "cat_conduit_loom",
            categoryGroup = CategoryGroup.COMPLEMENTARY,
            brand = "ACO PART PODINEH",
            descriptionFa = "روکش خرطومی چاک‌دار جهت محافظت دسته‌سیم‌ها در برابر سایش و گرما.",
            descriptionEn = "Demonstration split corrugated loom tubing for automotive harness protection.",
            imageKeys = listOf("terminals_relays", "harness"),
            specs = listOf(
                ProductSpec("نوع", "Type", "خرطومی چاک‌دار", "Split Loom"),
                ProductSpec("بسته‌بندی", "Packaging", "کلاف ۱۰ متری (نمونه)", "10m Coil (Demo)")
            ),
            compatibility = listOf(
                VehicleCompatibility("عمومی", "محافظ سیم‌کشی موتور", "همه سال‌ها", "Universal")
            ),
            stockQuantity = 90,
            priceRial = 2_100_000L,
            discountRial = 0L,
            isAvailable = true
        ),
        Product(
            id = "aco_cm_004",
            nameFa = "کیت تعمیر سوکت چندکاره (نمونه)",
            nameEn = "Socket Repair Kit (Demo)",
            sku = "ACO-CN-2010",
            technicalCode = "REP-KIT-D10",
            oemNumber = "DEMO-REP-10",
            categoryId = "cat_repair_kit",
            categoryGroup = CategoryGroup.CONNECTORS,
            brand = "ACO PART PODINEH",
            descriptionFa = "پکیج نمایشی شامل پین، واشر سیلیکونی و قفل یدک جهت تعمیر سوکت‌های خودرو.",
            descriptionEn = "Sample repair assortment with replacement pins, silicone seals, and locks.",
            imageKeys = listOf("waterproof_connector", "terminals_relays"),
            specs = listOf(
                ProductSpec("نوع", "Type", "کیت تعمیر", "Repair Kit"),
                ProductSpec("وضعیت موجودی", "Availability", "استعلام موجودی", "Inquiry")
            ),
            compatibility = listOf(
                VehicleCompatibility("عمومی", "سوکت‌های ضدآب", "همه سال‌ها", "Universal")
            ),
            stockQuantity = 0,
            priceRial = null,
            discountRial = 0L,
            isAvailable = false
        ),
        Product(
            id = "aco_cm_005",
            nameFa = "بست و گیره سیم‌کشی خودرو (نمونه)",
            nameEn = "Automotive Wiring Clips & Ties (Demo)",
            sku = "ACO-CM-3005",
            technicalCode = "CLP-TIE-D05",
            oemNumber = "DEMO-CLP-05",
            categoryId = "cat_cable_ties",
            categoryGroup = CategoryGroup.COMPLEMENTARY,
            brand = "ACO PART PODINEH",
            descriptionFa = "مجموعه نمایشی بست و گیره‌های نگه‌دارنده دسته‌سیم روی بدنه و محفظه موتور.",
            descriptionEn = "Sample assortment of automotive harness routing clips and cable ties.",
            imageKeys = listOf("terminals_relays"),
            specs = listOf(
                ProductSpec("کاربرد", "Application", "مهار دسته‌سیم", "Harness Routing")
            ),
            compatibility = listOf(
                VehicleCompatibility("عمومی", "همه خودروها", "همه سال‌ها", "Universal")
            ),
            stockQuantity = 150,
            priceRial = 1_100_000L,
            discountRial = 0L,
            isAvailable = true,
            isNewest = true
        )
    )
}
