# Release Checklist - TempleApp

## Before Release

### 1. AdMob Configuration

Replace test Ad Unit IDs with production IDs in `local.properties`:

```properties
# Production AdMob IDs from Google AdMob Console
AD_UNIT_BANNER=ca-app-pub-XXXXXXXXXXXXXXXX/YYYYYYYYYY
AD_UNIT_INTERSTITIAL=ca-app-pub-XXXXXXXXXXXXXXXX/YYYYYYYYYY
AD_UNIT_APP_OPEN=ca-app-pub-XXXXXXXXXXXXXXXX/YYYYYYYYYY
```

**Files to update:**
- [local.properties](file:///d:/AndroidStudioProjects/TempleApp-Mau14112025/local.properties) - Add production Ad unit IDs
- [AndroidManifest.xml](file:///d:/AndroidStudioProjects/TempleApp-Mau14112025/app/src/main/AndroidManifest.xml) - Replace test Application ID

**Current test IDs (development only):**
- Banner: `ca-app-pub-3940256099942544/6300978111`
- Interstitial: `ca-app-pub-3940256099942544/1033173712`
- App Open: `ca-app-pub-3940256099942544/9257395921`
- Application ID: `ca-app-pub-3940256099942544~3347511713`

---

### 2. BillingManager Integration

**Status:** Not implemented (placeholder UI only)

> [!CAUTION]
> **Premium status is NOT persisted after app reinstall!**
> Current implementation uses local DataStore which is cleared when app is uninstalled.
> You MUST integrate Google Play Billing for premium to persist across reinstalls.

**TODO:**
1. Set up Google Play Console with in-app product:
   - Product ID: `premium_lifetime`
   - Price: Configure in Play Console

2. Add Play Billing dependency to `build.gradle.kts`:
   ```kotlin
   implementation("com.android.billingclient:billing-ktx:7.0.0")
   ```

3. Create `BillingManager.kt` based on SmartRecord implementation:
   - File location: `app/src/main/java/com/superkent/templeapp/billing/BillingManager.kt`
   - Reference: `SmartRecorderNotes/app/src/main/java/com/yourname/smartrecorder/core/billing/BillingManager.kt`

4. Connect `PremiumManager.kt` to `BillingManager`:
   - Update `PremiumManager.setPremiumStatus()` to be called after purchase verification
   - Add purchase flow to `PremiumScreen.kt`
   - Query purchases on app start to restore premium status after reinstall

---

### 3. App Store Listing

**Package Name:** `com.superkent.templeapp`

**Required assets:**
- [ ] App icon (512x512)
- [ ] Feature graphic (1024x500)
- [ ] Screenshots (phone + tablet)
- [ ] Privacy policy URL
- [ ] Terms of service URL

---

### 4. Version Update

Update `app/build.gradle.kts`:
```kotlin
versionCode = 1  // Increment for each release
versionName = "1.0.0"  // Update for major.minor.patch
```

---

### 5. ProGuard / R8 Rules

Add any ProGuard rules for:
- AdMob SDK
- Billing SDK
- DataStore

---

## Files Changed for Ads/Premium

| File | Purpose |
|------|---------|
| `ads/AdManager.kt` | Core ad manager, auto-disables for premium |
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
- [ ] Implement BillingManager for in-app purchases
- [ ] Connect BillingManager to PremiumManager
- [ ] Add purchase flow to PremiumScreen
- [ ] Update version code and name
- [ ] Create app store assets
- [ ] Test on multiple devices
- [ ] Sign APK/AAB for release
