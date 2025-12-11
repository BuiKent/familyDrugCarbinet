# Release Checklist - FamilyDrugCabinet

## Before Release

### 1. AdMob Configuration

Replace test Ad Unit IDs with production IDs in `local.properties`:

```properties
# Production AdMob IDs from Google AdMob Console
AD_UNIT_BANNER=ca-app-pub-XXXXXXXXXXXXXXXX/YYYYYYYYYY
AD_UNIT_INTERSTITIAL=ca-app-pub-XXXXXXXXXXXXXXXX/YYYYYYYYYY
AD_UNIT_APP_OPEN=ca-app-pub-XXXXXXXXXXXXXXXX/YYYYYYYYYY
```

✅ **Application ID already configured in AndroidManifest.xml:**
- Application ID: `ca-app-pub-7030881794489733~9247795431`

**Current test IDs (development only) - replace with your ad unit IDs:**
- Banner: `ca-app-pub-3940256099942544/6300978111`
- Interstitial: `ca-app-pub-3940256099942544/1033173712`
- App Open: `ca-app-pub-3940256099942544/9257395921`

---

### 2. Privacy Policy & Terms of Service URLs

✅ **Legal URLs configured with language-aware routing:**

| Language | Privacy Policy | Terms of Service |
|----------|----------------|------------------|
| **English** | `privacy_policy_en.html` | `terms_of_use_en.html` |
| **Vietnamese** | `privacy_policy_vi.html` | `terms_of_use_vi.html` |

**Host:** `https://superkentbui-web.github.io/drugcarbinet_privacy/`

**Updated files:**
- `values/strings.xml` → English URLs
- `values-vi/strings.xml` → Vietnamese URLs
- `SettingsScreen.kt` → Uses `R.string.privacy_policy_url` and `R.string.terms_of_service_url`
- `OnboardingScreen.kt` → Uses `context.getString(R.string.privacy_policy_url)`

---

### 3. BillingManager Integration

**Status:** Not implemented (placeholder UI only)

> [!CAUTION]
> **Premium status is NOT persisted after app reinstall!**
> Current implementation uses local DataStore which is cleared when app is uninstalled.
> You MUST integrate Google Play Billing for premium to persist across reinstalls.

**TODO:**
1. Set up Google Play Console with in-app product:
   - Product ID: `lifetime_premium`
   - Purchase Option ID: `lifetime-premium-option`
   - Price: Configure in Play Console

2. Add Play Billing dependency to `build.gradle.kts`:
   ```kotlin
   implementation("com.android.billingclient:billing-ktx:7.1.1")
   ```

3. Create `BillingManager.kt`:
   - File location: `app/src/main/java/com/superkent/familydrugcabinet/billing/BillingManager.kt`

4. Connect `PremiumManager.kt` to `BillingManager`:
   - Update `PremiumManager.setPremiumStatus()` after purchase verification
   - Add purchase flow to `PremiumScreen.kt`
   - Query purchases on app start to restore premium status

---

### 4. App Store Listing

**Package Name:** `com.superkent.familydrugcabinet`

**Required assets:**
- [ ] App icon (512x512)
- [ ] Feature graphic (1024x500)
- [ ] Screenshots (phone + tablet)
- [ ] Privacy policy URL
- [ ] Terms of service URL

---

### 5. Version Update

Update `app/build.gradle.kts`:
```kotlin
versionCode = 1  // Increment for each release
versionName = "1.0.0"  // Update for major.minor.patch
```

---

### 6. Toolchain Version (Optional)

Current versions are preview/canary:
- AGP: 8.13.1 (preview)
- Kotlin: 2.2.21 (preview)
- Compose BOM: 2025.12.00 (preview)
- compileSdk/targetSdk: 36 (preview)

**For stable release, consider downgrading to:**
- AGP: 8.7.x
- Kotlin: 2.0.x
- Compose BOM: 2024.xx.xx (stable)
- compileSdk/targetSdk: 35

---

### 7. Accessibility (Optional)

Add content descriptions to icons in:
- Settings cards (arrow icons)
- Navigation icons
- Action buttons

---

## Files Changed for Ads/Premium

| File | Purpose |
|------|---------|
| `ads/AdManager.kt` | Core ad manager with frequency cap & premium check |
| `ads/BannerAd.kt` | Banner composables with premium auto-hide |
| `ads/InterstitialAdManager.kt` | Smart interstitial with placements |
| `data/PremiumManager.kt` | Premium status persistence |
| `data/AppUsageTracker.kt` | Usage tracking for ad frequency |
| `ui/screens/PremiumScreen.kt` | Premium upgrade UI |
| `ui/screens/SettingsScreen.kt` | Premium card navigation |

---

## Build Commands

```bash
# Debug build (with test ads)
./gradlew assembleDebug

# Release build (with production ads)
./gradlew assembleRelease

# Install on device
./gradlew installRelease
```

---

## Checklist Summary

- [ ] Replace AdMob test IDs with production IDs
- [ ] Replace AdMob Application ID in AndroidManifest.xml
- [ ] Replace Privacy Policy placeholder URL
- [ ] Replace Terms of Service placeholder URL
- [ ] Implement BillingManager for in-app purchases
- [ ] Connect BillingManager to PremiumManager
- [ ] Add purchase flow to PremiumScreen
- [ ] Update version code and name
- [ ] Create app store assets
- [ ] Test on multiple devices
- [ ] Sign APK/AAB for release

