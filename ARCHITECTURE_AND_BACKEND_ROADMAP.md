# ACO PART PODINEH (آکو پارت پودینه) — Technical Documentation & Roadmap

## 1. Architecture Overview (Offline v1.0)
Native Kotlin + Jetpack Compose + Material 3 application organized cleanly by architectural layers inside `app/src/main/java/com/example/`:

- `core/model/`: Domain models (`Category`, `Product`, `VehicleCompatibility`, `CartItem`, `LocalOrder`, `SavedAddress`, `SearchFilter`) and future backend DTOs (`FutureApiDtos.kt`).
- `core/localization/`: `AppLanguage` (Persian RTL default, English LTR), `AppThemeMode`, and `LocaleFormatter` (strict IRR / ریال integer formatting, localized Persian/English numerals, Solar Hijri Jalali & Gregorian calendar formatting).
- `core/database/`: Room database (`AcoDatabase`) with `CategoryDao`, `ProductDao`, `FavoriteDao`, `CartDao`, `AddressDao`, `OrderDao`, and `SearchHistoryDao`. Seeded idempotently with 28 categories (Groups A/B/C) and 20 clearly labeled demonstration products.
- `core/repository/`: Repository abstractions separating local Room/DataStore storage from future remote APIs (`ProductRepository`, `LocalProductRepository`, `FutureRemoteProductRepository`, `CartRepository`, `LocalCartRepository`, `OrderRepository`, `LocalOrderRepository`, `FutureRemoteOrderRepository`).
- `core/ui/`: Industrial automotive Material 3 theme (`AcoNavyDeep #0A1D37`, `AcoIndustrialBlue #163A63`, `AcoOrangeAccent #F97316`), bundled `Vazirmatn`, `Inter`, and `JetBrains Mono` fonts, and reusable components.
- `feature/`: `splash`, `home`, `catalog`, `search`, `product`, `cart`, `orders`, and `profile`.

## 2. Strict Currency Rule (IRR Only)
- Every price, discount, shipping fee, cart subtotal, order total, and historical order record is stored as an integer `Long` value in **Iranian Rial (IRR / ریال)**.
- Products with `priceRial = null` display **استعلام قیمت / Price Inquiry**.
- Toman is never calculated or displayed anywhere in the app.

## 3. Future Backend Integration (Phase 2)
Prepared for **Node.js + TypeScript + PostgreSQL REST API** without requiring Firebase:
- `/api/v1/catalog/categories` & `/api/v1/catalog/products`
- `/api/v1/inventory` & `/api/v1/vehicles/compatibility`
- `/api/v1/orders` (submit queued local orders with `clientOrderNumber` idempotency key)
- `/api/v1/banners` & object storage URLs to replace bundled `res/drawable/` demo photography
- Sync policy (`SyncConflictPolicy`): catalog updates are server-authoritative while preserving local drafts and local order history.

## 4. Future Web Administration Panel
Designed for managing products, categories, brands, product images, technical specifications, inventory, IRR pricing, vehicle compatibility, orders, customers, promotional banners, and sales reports.

## 5. Building in Android Studio
1. Open the root directory in Android Studio.
2. Sync Gradle (`compileSdk 37`, `minSdk 26`, Kotlin + KSP + Room + Compose).
3. Run unit & Robolectric tests: `./gradlew :app:testDebugUnitTest`
4. Assemble debug APK: `./gradlew :app:assembleDebug`
