# ShopKart - High-Performance E-Commerce App (Java + XML)

## Kaise chalayein
1. ZIP extract karein.
2. Android Studio (Ladybug ya naya) mein **File > Open** karke `ShopKart` folder chunein.
3. Gradle Sync poora hone dein. Pehli baar internet chahiye.
4. Phone (USB debugging) ya Emulator chunkar **Run** dabayein.

APK: **Build > Build APK(s)**, file `app/build/outputs/apk/debug/` mein milegi.

- minSdk 23 (Android 6.0), compileSdk/targetSdk 34, Java 17
- Android Gradle Plugin 8.5.2, Gradle 8.7
- Koi external library nahi

## Demo login
Koi bhi sahi email ya 10 digit mobile number (6-9 se shuru) aur 6+ character password.

## Screens
| # | Screen | File |
|---|--------|------|
| 1 | Splash | SplashActivity |
| 2 | Onboarding | OnboardingActivity |
| 3 | Login / Signup | LoginActivity |
| 4 | Home | MainActivity (tab_home) |
| 5 | Categories | MainActivity (tab_categories) |
| 6 | Product Listing | ProductListActivity |
| 7 | Product Details | ProductDetailActivity |
| 8 | Cart | MainActivity (tab_cart) |
| 9 | Checkout and Payment | CheckoutActivity |
| 10 | Order Tracking | MainActivity (tab_orders) |
| 11 | Wishlist | WishlistActivity |
| 12 | Profile | MainActivity (tab_profile) |
| 13 | Offers | OffersActivity |
| 14 | Settings | SettingsActivity |

Extra: Order Success screen, search, voice search, sort/filter/brand, coupons, dark mode, English/Hinglish.

## Performance
- ListView + ViewHolder pattern (rows recycle hoti hain)
- Vector images (chhota app size, har screen par sharp)
- Release build mein code aur resource shrinking

## Demo ki seemayein
- Products offline demo data hain (`Catalog.java`); koi server nahi.
- Payment, Google/Apple login aur order tracking simulated hain.
- Data SharedPreferences mein save hota hai; password save nahi hota.
- Language switch main labels badalta hai; kuch text English hi rehta hai.
