# Kế Hoạch Chuyển Đổi FamilyDrugCabinet Sang iOS

## 📋 Tổng Quan App

| Thông tin | Chi tiết |
|-----------|----------|
| **App Android** | FamilyDrugCabinet v1.0.0 |
| **Package** | com.superkent.familydrugcabinet |
| **Chiến lược** | KMP (shared module) + SwiftUI |
| **Môi trường dev** | Windows (chính) + Mac M1 (mượn cuối) |
| **Branch** | `ios-migration` |

---

## 🎯 Phân Tích Kiến Trúc Hiện Tại

### Layers

```
app/src/main/java/com/superkent/familydrugcabinet/
├── MainActivity.kt
├── data/                  # Room DB + Repository
│   ├── local/
│   │   ├── AppDatabase.kt
│   │   ├── DatabaseSeeder.kt
│   │   ├── dao/           # Room DAOs
│   │   └── entity/        # Room Entities
│   ├── repository/
│   ├── SettingsStore.kt
│   └── PremiumManager.kt
├── util/                  # ⭐ PURE KOTLIN LOGIC - migrate được ngay
│   ├── DoseSafetyChecker.kt    (~260 lines)
│   ├── HealthTwinHelper.kt     (~300 lines)
│   ├── DrugInteractionHelper.kt (~100 lines)
│   └── AllergyWarningHelper.kt  (~180 lines)
├── ui/                    # Compose screens
│   ├── screens/           # HomeScreen, MedicineDetail, etc.
│   └── cabinet/           # ViewModels
├── notification/          # WorkManager + Alarm
└── ads/                   # AdMob
```

### Entities (Room)
- `CabinetEntity` - Tủ thuốc
- `MemberEntity` - Thành viên gia đình
- `MedicineEntity` - Thuốc
- `MedicineGroupEntity` - Nhóm thuốc
- `DrugMonographEntity` - Dược thư
- `InventoryItemEntity` - Tồn kho
- `UsageLogEntity` - Lịch sử dùng thuốc
- `DrugInteractionEntity` - Tương tác thuốc
- `EssentialMedicineRuleEntity` - Rules cho Health Twin

### Platform-Specific Dependencies
| Feature | Android | iOS Equivalent |
|---------|---------|----------------|
| **Database** | Room | SQLDelight or CoreData |
| **Settings** | DataStore | UserDefaults |
| **Camera** | CameraX + ML Kit | AVFoundation + Vision |
| **Notifications** | WorkManager + Alarm | UNUserNotificationCenter |
| **Ads** | AdMob | AdMob iOS SDK |
| **Billing** | (chưa có) | StoreKit 2 |

---

## 🔄 Đánh Giá Độ Khó Migration

### ✅ Dễ - Pure Kotlin Logic (Migrate ngay trên Windows)

| File | Lines | Ghi chú |
|------|-------|---------|
| `DoseSafetyChecker.kt` | ~260 | Logic tính liều an toàn - PURE KOTLIN |
| `HealthTwinHelper.kt` | ~300 | Logic gợi ý thuốc - PURE KOTLIN |
| `DrugInteractionHelper.kt` | ~100 | Check tương tác thuốc - PURE KOTLIN |
| `AllergyWarningHelper.kt` | ~180 | Check dị ứng - PURE KOTLIN |
| **Tổng** | **~840 lines** | Copy gần nguyên vẹn |

### ⚠️ Trung Bình - Cần Abstraction

| Component | Cách tiếp cận |
|-----------|---------------|
| **Repository pattern** | Interface trong `shared`, actual trong `androidMain`/`iosMain` |
| **Date handling** | Dùng `kotlinx-datetime` thay `java.time` |
| **JSON parsing** | Dùng `kotlinx.serialization` thay Gson |

### ❌ Khó - Platform Specific (Code riêng mỗi nền tảng)

| Component | Android | iOS |
|-----------|---------|-----|
| **Database** | Room | SQLDelight hoặc CoreData (Swift) |
| **Camera/OCR** | CameraX + ML Kit | AVFoundation + Vision Framework |
| **Notifications** | WorkManager + AlarmManager | UNUserNotificationCenter |
| **Ads** | AdMob Android | AdMob iOS |

---

## 📦 Cấu Trúc Shared Module Đề Xuất

```
shared/
├── src/
│   ├── commonMain/kotlin/
│   │   ├── core/
│   │   │   ├── DoseSafetyChecker.kt    # ← copy từ util/
│   │   │   ├── HealthTwinHelper.kt     # ← copy từ util/
│   │   │   ├── DrugInteractionChecker.kt
│   │   │   └── AllergyWarningChecker.kt
│   │   ├── domain/
│   │   │   ├── models/                 # Data classes (serializable)
│   │   │   │   ├── Medicine.kt
│   │   │   │   ├── Member.kt
│   │   │   │   ├── UsageLog.kt
│   │   │   │   ├── DrugMonograph.kt
│   │   │   │   └── SafetyResult.kt
│   │   │   └── repository/             # Interfaces
│   │   │       ├── MedicineRepository.kt
│   │   │       └── UsageLogRepository.kt
│   │   └── util/
│   │       └── DateTimeUtils.kt        # expect/actual
│   ├── androidMain/kotlin/
│   │   └── platform/
│   │       ├── DateTimeUtils.kt        # actual với java.time
│   │       └── RepositoryFactory.kt    # tạo Room-backed repos
│   └── iosMain/kotlin/
│       └── platform/
│           ├── DateTimeUtils.kt        # actual với NSDate
│           └── RepositoryFactory.kt    # stub → sửa trên Mac
```

---

## 🚀 Kế Hoạch Phase-by-Phase

### Phase 0: Setup Branch (Windows)
```bash
git checkout -b ios-migration
```

---

### Phase 1: Thêm Module KMP `shared` (Windows)

**1.1. Tạo module**
```kotlin
// shared/build.gradle.kts
plugins {
    kotlin("multiplatform")
    id("com.android.library")
    kotlin("plugin.serialization") version "2.2.21"
}

kotlin {
    androidTarget {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_21)
        }
    }
    // iOS - bật trên Mac
    // iosX64()
    // iosArm64()
    // iosSimulatorArm64()
    
    sourceSets {
        commonMain.dependencies {
            implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.9.0")
            implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")
            implementation("org.jetbrains.kotlinx:kotlinx-datetime:0.6.1")
        }
    }
}
```

**1.2. Update settings.gradle.kts**
```kotlin
include(":shared")
```

---

### Phase 2: Migrate Core Logic (Windows)

**2.1. Copy Pure Kotlin Utils**
```
util/DoseSafetyChecker.kt → shared/commonMain/core/
util/HealthTwinHelper.kt → shared/commonMain/core/
util/DrugInteractionHelper.kt → shared/commonMain/core/
util/AllergyWarningHelper.kt → shared/commonMain/core/
```

**2.2. Thay java.time bằng kotlinx-datetime**
```kotlin
// TRƯỚC (Android-only)
import java.time.LocalDateTime
val now = LocalDateTime.now()

// SAU (Cross-platform)
import kotlinx.datetime.*
val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
```

**2.3. Tạo expect/actual cho platform-specific**
```kotlin
// commonMain - util/DateTimeUtils.kt
expect fun now(): LocalDateTime
expect fun parseDate(dateStr: String): LocalDate

// androidMain
actual fun now(): LocalDateTime = 
    java.time.LocalDateTime.now().toKotlinLocalDateTime()

// iosMain (stub)
actual fun now(): LocalDateTime = 
    Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
```

**2.4. Tạo Domain Models (kotlinx.serialization)**
```kotlin
@Serializable
data class SafetyCheckResult(
    val isAllowed: Boolean,
    val warnings: List<SafetyMessage>,
    val errors: List<SafetyMessage>
)

@Serializable
data class HealthTwinAnalysis(
    val healthScore: Int,
    val suggestions: List<MedicineSuggestion>,
    val warnings: List<String>
)
```

---

### Phase 3: Android Dùng Shared (Windows)

**3.1. Add dependency**
```kotlin
// app/build.gradle.kts
dependencies {
    implementation(project(":shared"))
}
```

**3.2. Refactor ViewModels**
```kotlin
// TRƯỚC
import com.superkent.familydrugcabinet.util.DoseSafetyChecker

// SAU
import core.DoseSafetyChecker
```

**3.3. Verify**
```bash
./gradlew :shared:assemble
./gradlew :app:assembleDebug
```

---

### Phase 4: Bật iOS Target (Mac M1)

**4.1. Enable iOS targets**
```kotlin
// shared/build.gradle.kts
kotlin {
    androidTarget { ... }
    iosX64()
    iosArm64()
    iosSimulatorArm64()
}
```

**4.2. Fix iosMain implementations**
- Implement actual functions với iOS APIs
- Test build: `./gradlew :shared:assemble`

---

### Phase 5: Tạo iOS App (Mac M1)

**5.1. Database Strategy - CHỌN 1 TRONG 2:**

| Option | Pros | Cons |
|--------|------|------|
| **SQLDelight** | Shared schema, type-safe | Learning curve |
| **CoreData (Swift)** | Native iOS, familiar | Không share với Android |

> **Recommendation:** Dùng **CoreData** riêng cho iOS, copy schema từ Room. Đơn giản hơn vì database chỉ local.

**5.2. SwiftUI Screens**

Mapping từ Android → iOS:
| Android Screen | iOS Screen |
|----------------|------------|
| HomeScreen | HomeView |
| MedicineDetailScreen | MedicineDetailView |
| AddMedicineScreen | AddMedicineView |
| ScheduleScreen | ScheduleView |
| HealthTwinScreen | HealthTwinView |

**5.3. Camera/OCR**
```swift
// iOS: Dùng AVFoundation + Vision Framework
import AVFoundation
import Vision

// Thay thế ML Kit với Vision Framework
let request = VNRecognizeTextRequest { ... }
```

---

### Phase 6: Platform iOS Features (Mac M1)

| Feature | Implementation |
|---------|----------------|
| **Ads** | AdMob iOS SDK (App ID riêng) |
| **Notifications** | UNUserNotificationCenter |
| **OCR** | Vision Framework |
| **Barcode** | AVCaptureSession + barcode detection |

---

### Phase 7: App Store (Mac M1)

- [ ] Bundle ID: `com.superkent.familydrugcabinet.ios` (khác Android)
- [ ] AdMob iOS App ID
- [ ] Privacy Policy (đề cập HealthKit nếu dùng)
- [ ] Screenshots 6.5", 5.5", iPad
- [ ] App Store Connect submission

---

## ⚠️ Pitfalls Dự Kiến

### 1. Date/Time Handling
```kotlin
// ❌ java.time.LocalDateTime (Android only)
// ✅ kotlinx.datetime.LocalDateTime (Cross-platform)
```

### 2. JSON Parsing
```kotlin
// ❌ Gson (Android only)
// ✅ kotlinx.serialization (Cross-platform)
```

### 3. Database
- Room entities có `@Entity`, `@PrimaryKey` - không dùng được trên iOS
- Tạo plain data classes trong shared, map sang Room Entity trong androidMain

### 4. Notifications
- Android: WorkManager + AlarmManager phức tạp
- iOS: UNUserNotificationCenter đơn giản hơn, nhưng logic khác

### 5. Camera/OCR
- ML Kit không có trên iOS → Vision Framework
- Cần viết lại hoàn toàn phần OCR cho iOS

---

## 📊 Timeline Dự Kiến

| Phase | Môi trường | Thời gian |
|-------|------------|-----------|
| Phase 0-1 | Windows | 1 ngày |
| Phase 2-3 | Windows | 2-3 ngày |
| Phase 4-5 | Mac M1 | 1 tuần |
| Phase 6-7 | Mac M1 | 1 tuần |
| **Tổng** | | **~2-3 tuần** |

> [!NOTE]
> FamilyDrugCabinet phức tạp hơn NumerologyApp do có:
> - Database với 8+ entities (vs 1-2 entities)
> - Camera/OCR integration
> - Complex notification scheduling

---

## 🔁 Workflow Cho Feature Mới (Sau khi iOS ready)

```
1) TẠO BRANCH
   git checkout -b feature/<tên-feature>

2) SỬA SHARED (KMP)
   - Logic mới → shared/commonMain
   - Platform-specific → expect/actual

3) SỬA ANDROID
   - ViewModel gọi shared
   - Compose UI update

4) SỬA iOS
   - ViewModel Swift gọi shared
   - SwiftUI update

5) TEST & MERGE
   - Build cả 2 platform
   - PR → main
```

---

## 📂 Files Cần Migrate Đầu Tiên

### Priority 1: Pure Kotlin (Copy gần nguyên)
- [x] `util/DoseSafetyChecker.kt` → `shared/core/`
- [x] `util/HealthTwinHelper.kt` → `shared/core/`
- [x] `util/DrugInteractionHelper.kt` → `shared/core/`
- [x] `util/AllergyWarningHelper.kt` → `shared/core/`

### Priority 2: Data Models
- [ ] `entity/MemberEntity.kt` → `shared/domain/models/Member.kt`
- [ ] `entity/DrugMonographEntity.kt` → `shared/domain/models/DrugMonograph.kt`
- [ ] `entity/UsageLogEntity.kt` → `shared/domain/models/UsageLog.kt`

### Priority 3: Repository Interfaces
- [ ] `repository/MedicineRepository.kt` → interface trong shared
- [ ] Actual implementations trong androidMain/iosMain

---

## ✅ So Sánh Với NumerologyApp

| Aspect | NumerologyApp | FamilyDrugCabinet |
|--------|---------------|-------------------|
| **Core logic size** | ~700 lines | ~840 lines |
| **Database** | Room (simple) | Room (8+ entities) |
| **Camera** | ❌ Không có | ✅ CameraX + ML Kit |
| **Notifications** | Simple | Complex (schedules) |
| **Migration difficulty** | ⭐⭐ | ⭐⭐⭐⭐ |
| **Estimated time** | 2 tuần | 3 tuần |
