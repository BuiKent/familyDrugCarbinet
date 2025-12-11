# TODO: Remaining Warnings to Fix

These warnings are currently functional but should be addressed in future updates.

## 1. LocalLifecycleOwner Deprecation
**Files:**
- `ScannerScreen.kt` (lines 26, 77, 459)
- `CabinetScanScreen.kt` (lines 30, 67, 354)
- `SettingsScreen.kt` (lines 41, 81)

**Issue:**
`LocalLifecycleOwner` từ `androidx.compose.ui.platform` đã deprecated. Cần migrate sang `androidx.lifecycle.compose` package.

**Fix:**
```kotlin
// OLD:
import androidx.compose.ui.platform.LocalLifecycleOwner

// NEW:
import androidx.lifecycle.compose.LocalLifecycleOwner
```

**Priority:** LOW (vẫn hoạt động bình thường)

---

## 2. CameraX setTargetResolution Deprecation
**Files:**
- `ScannerScreen.kt` (line 487)
- `CabinetScanScreen.kt` (line 379)

**Issue:**
`setTargetResolution(Size)` đã deprecated trong CameraX API mới.

**Fix:**
Sử dụng `ResolutionSelector` với `ResolutionStrategy`.

```kotlin
// OLD:
ImageAnalysis.Builder()
    .setTargetResolution(Size(1280, 720))

// NEW:
val resolutionSelector = ResolutionSelector.Builder()
    .setResolutionStrategy(ResolutionStrategy(
        Size(1280, 720),
        ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER
    ))
    .build()

ImageAnalysis.Builder()
    .setResolutionSelector(resolutionSelector)
```

**Priority:** MEDIUM

---

## 3. CabinetViewModel Delicate API
**File:**
- `CabinetViewModel.kt` (line 248)

**Issue:**
Sử dụng delicate coroutine API cần opt-in.

**Fix:**
Thêm `@OptIn(DelicateCoroutinesApi::class)` annotation nếu cần thiết.

**Priority:** LOW

---

## Date Added: 2024-12-12
## Status: Pending for v1.2.0
