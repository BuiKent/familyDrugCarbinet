# Cross-Platform Development Strategy
# Chiến lược phát triển iOS & Android song song

## Tình huống hiện tại
- **Windows PC**: Máy chính, dùng thường xuyên
- **MacBook M1**: Máy mượn vợ, dùng không thường xuyên
- **1 người làm**, cần tối đa hóa chia sẻ code

---

## 🎯 Lựa chọn công nghệ khuyến nghị

### Option 1: Flutter (⭐ Khuyến nghị cho bạn)

| Ưu điểm | Nhược điểm |
|---------|------------|
| 95%+ code chia sẻ | Học Dart (dễ) |
| Hot reload nhanh | App size lớn hơn native |
| Phát triển 100% trên Windows | Cần Mac để build iOS |
| UI đẹp, hiệu năng cao | Một số plugin chưa có iOS |
| Cộng đồng lớn | |

**Workflow thực tế:**
- Làm 100% logic + UI trên Windows
- Chỉ cần Mac để: `flutter build ios` và test trên iPhone

### Option 2: React Native

| Ưu điểm | Nhược điểm |
|---------|------------|
| JavaScript/TypeScript quen thuộc | Hiệu năng kém hơn Flutter |
| 90%+ code chia sẻ | Bridge overhead |
| Expo cho build cloud | Native modules phức tạp |

### Option 3: Kotlin Multiplatform (KMP)

| Ưu điểm | Nhược điểm |
|---------|------------|
| Logic 100% Kotlin | UI riêng cho từng platform |
| Native hiệu năng | Nhiều code hơn |
| Tận dụng code Android hiện có | Cần học SwiftUI/UIKit cho iOS |

---

## 📋 Recommended: Flutter Migration Path

### Phase 1: Chuẩn bị (Windows)

```powershell
# 1. Cài Flutter SDK
# Download từ: https://flutter.dev/docs/get-started/install/windows
# Giải nén vào: C:\flutter

# 2. Thêm vào PATH
$env:PATH += ";C:\flutter\bin"

# 3. Kiểm tra
flutter doctor
```

### Phase 2: Tạo project Flutter mới

```powershell
flutter create family_drug_cabinet_flutter
cd family_drug_cabinet_flutter
```

### Phase 3: Cấu trúc thư mục chia sẻ code

```
family_drug_cabinet_flutter/
├── lib/
│   ├── main.dart                    # Entry point
│   ├── core/                        # ⭐ SHARED CODE (100%)
│   │   ├── models/                  # Data models
│   │   │   ├── medicine.dart
│   │   │   ├── prescription.dart
│   │   │   └── member.dart
│   │   ├── services/                # Business logic
│   │   │   ├── prescription_parser.dart
│   │   │   ├── ocr_service.dart
│   │   │   └── database_service.dart
│   │   ├── utils/                   # Utilities
│   │   │   ├── prescription_dictionary.dart
│   │   │   └── validators.dart
│   │   └── repositories/            # Data access
│   │       └── medicine_repository.dart
│   ├── ui/                          # ⭐ SHARED UI (95%)
│   │   ├── screens/
│   │   │   ├── home_screen.dart
│   │   │   ├── scanner_screen.dart
│   │   │   └── settings_screen.dart
│   │   ├── widgets/                 # Reusable components
│   │   │   ├── glass_card.dart
│   │   │   └── medicine_item.dart
│   │   └── theme/
│   │       └── app_theme.dart
│   └── platform/                    # ⚠️ PLATFORM-SPECIFIC (5%)
│       ├── android/
│       │   └── android_specific.dart
│       └── ios/
│           └── ios_specific.dart
├── android/                         # Android native config
├── ios/                             # iOS native config (need Mac)
├── test/                            # Unit tests
├── integration_test/                # E2E tests
└── pubspec.yaml                     # Dependencies
```

---

## 🔄 Git Workflow cho 2 máy

### Repository Structure

```
GitHub Repository
       │
       ├── main           # Production-ready
       ├── develop        # Integration branch
       ├── feature/*      # Feature branches
       └── platform/*     # Platform-specific fixes
```

### Daily Workflow

```
┌─────────────────────────────────────────────────────────────┐
│                    WINDOWS (Daily Work)                     │
├─────────────────────────────────────────────────────────────┤
│  1. git pull origin develop                                 │
│  2. Code: lib/core/*, lib/ui/* (Shared code)               │
│  3. flutter run -d windows     # Test on Windows           │
│  4. flutter run -d chrome      # Test on Web               │
│  5. git commit & push                                       │
└─────────────────────────────────────────────────────────────┘
                         │
                         ▼ (Khi mượn được Mac)
┌─────────────────────────────────────────────────────────────┐
│                    MACBOOK M1 (Periodic)                    │
├─────────────────────────────────────────────────────────────┤
│  1. git pull origin develop                                 │
│  2. flutter run -d ios         # Test on iOS Simulator     │
│  3. flutter build ios          # Build IPA                  │
│  4. Fix iOS-specific issues                                 │
│  5. git commit & push                                       │
└─────────────────────────────────────────────────────────────┘
```

### Branch Rules

| Branch | Mục đích | Merge vào |
|--------|----------|-----------|
| `main` | Release ready | - |
| `develop` | Integration | `main` |
| `feature/ocr-parser` | Tính năng mới | `develop` |
| `fix/ios-camera` | Fix iOS | `develop` |
| `fix/android-permission` | Fix Android | `develop` |

---

## 📝 Commit Convention

```
<type>(<scope>): <description>

Types:
  feat     - Tính năng mới
  fix      - Sửa bug
  refactor - Refactor code
  docs     - Documentation
  test     - Tests
  chore    - Build, config

Scopes:
  core     - Shared logic
  ui       - Shared UI
  android  - Android-specific
  ios      - iOS-specific
  all      - Both platforms

Examples:
  feat(core): add prescription parser
  fix(ios): camera permission on iOS 16
  feat(ui): add glass effect card widget
  chore(all): update flutter to 3.16
```

---

## 🏗️ Feature Development Flow

### Quy trình phát triển 1 tính năng mới

```
┌────────────────────────────────────────────────────────────────────┐
│ STEP 1: Plan (Windows)                                             │
├────────────────────────────────────────────────────────────────────┤
│ • Tạo file: docs/features/FEATURE_NAME.md                          │
│ • Mô tả: Input/Output, UI wireframe, Dependencies                  │
│ • Đánh dấu: [SHARED] hoặc [PLATFORM-SPECIFIC]                      │
└────────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌────────────────────────────────────────────────────────────────────┐
│ STEP 2: Core Logic (Windows - 100% portable)                       │
├────────────────────────────────────────────────────────────────────┤
│ • File: lib/core/services/feature_service.dart                     │
│ • Pure Dart, no platform imports                                   │
│ • Unit tests: test/core/feature_service_test.dart                  │
│ • flutter test --coverage                                          │
└────────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌────────────────────────────────────────────────────────────────────┐
│ STEP 3: UI (Windows - 95% portable)                                │
├────────────────────────────────────────────────────────────────────┤
│ • File: lib/ui/screens/feature_screen.dart                         │
│ • Test on Windows/Chrome emulator                                  │
│ • Use Platform.isIOS/Platform.isAndroid for minor tweaks           │
└────────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌────────────────────────────────────────────────────────────────────┐
│ STEP 4: Android Test (Windows)                                     │
├────────────────────────────────────────────────────────────────────┤
│ • flutter run -d android                                           │
│ • Test on real device or emulator                                  │
│ • Fix Android-specific issues                                      │
│ • Commit: fix(android): ...                                        │
└────────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌────────────────────────────────────────────────────────────────────┐
│ STEP 5: iOS Test (MacBook - khi mượn được)                         │
├────────────────────────────────────────────────────────────────────┤
│ • git pull                                                         │
│ • flutter run -d ios                                               │
│ • Fix iOS-specific issues                                          │
│ • Commit: fix(ios): ...                                            │
│ • flutter build ios --release                                      │
└────────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌────────────────────────────────────────────────────────────────────┐
│ STEP 6: Merge & Release                                            │
├────────────────────────────────────────────────────────────────────┤
│ • git checkout develop && git merge feature/xxx                    │
│ • Test both platforms                                              │
│ • git checkout main && git merge develop                           │
│ • Tag release: git tag v1.0.0                                      │
└────────────────────────────────────────────────────────────────────┘
```

---

## 📁 Documentation Structure

```
docs/
├── README.md                 # Tổng quan project
├── SETUP.md                  # Hướng dẫn cài đặt
├── ARCHITECTURE.md           # Kiến trúc app
├── CODING_STANDARDS.md       # Quy tắc code
├── GIT_WORKFLOW.md           # Quy trình Git
├── features/                 # Mô tả từng tính năng
│   ├── prescription_ocr.md
│   ├── medicine_inventory.md
│   └── schedule_reminder.md
└── platform/                 # Platform-specific notes
    ├── android_notes.md
    └── ios_notes.md
```

---

## 🔧 Mac Setup Checklist (Làm 1 lần)

Khi lần đầu mượn Mac, setup các thứ sau:

```bash
# 1. Xcode (từ App Store)
# 2. Xcode Command Line Tools
xcode-select --install

# 3. Flutter SDK
# Download từ: https://flutter.dev/docs/get-started/install/macos

# 4. CocoaPods (iOS dependencies)
sudo gem install cocoapods

# 5. Clone repository
git clone https://github.com/your-repo.git
cd family_drug_cabinet_flutter

# 6. Get Flutter dependencies
flutter pub get

# 7. iOS dependencies
cd ios && pod install && cd ..

# 8. Run on iOS Simulator
flutter run -d ios

# 9. Build for release
flutter build ios --release
```

---

## ⚡ Quick Reference Card

### Windows Daily Commands

```powershell
# Start work
git pull origin develop
flutter pub get

# Development
flutter run -d windows    # Quick test
flutter run -d chrome     # Web test
flutter run -d android    # Android device

# Testing
flutter test
flutter analyze

# Commit
git add .
git commit -m "feat(core): add feature"
git push origin feature/xxx
```

### Mac Commands (Khi mượn được)

```bash
# Setup
git pull origin develop
flutter pub get
cd ios && pod install && cd ..

# Test
flutter run -d ios

# Build
flutter build ios --release
flutter build ipa

# Commit fixes
git add .
git commit -m "fix(ios): camera issue"
git push origin develop
```

---

## 🎨 Migration từ Android Native sang Flutter

### Mapping Code hiện tại

| Android (Kotlin) | Flutter (Dart) |
|------------------|----------------|
| `PrescriptionDictionary.kt` | `lib/core/utils/prescription_dictionary.dart` |
| `PrescriptionParser.kt` | `lib/core/services/prescription_parser.dart` |
| `ParsedDrugEntity.kt` | `lib/core/models/parsed_drug.dart` |
| `ScannerScreen.kt` | `lib/ui/screens/scanner_screen.dart` |
| `strings.xml` | `lib/l10n/app_vi.arb`, `app_en.arb` |

### Migration Steps

1. **Core Logic First**: Chuyển `util/` → `lib/core/`
2. **Models**: Chuyển entities → `lib/core/models/`
3. **UI Components**: Tạo lại với Flutter widgets
4. **Database**: Dùng `sqflite` hoặc `drift` thay Room
5. **i18n**: Dùng `flutter_localizations`

---

## 📊 Timeline Estimate

| Phase | Thời gian | Làm ở đâu |
|-------|-----------|-----------|
| Flutter setup + học cơ bản | 1-2 tuần | Windows |
| Migrate core logic | 1 tuần | Windows |
| Migrate UI (80%) | 2-3 tuần | Windows |
| Android testing | 1 tuần | Windows |
| iOS setup + testing | 2-3 ngày | Mac |
| iOS-specific fixes | 1-2 ngày | Mac |
| Release preparation | 1 tuần | Both |

**Tổng ước tính: 6-8 tuần** cho migration từ Android sang Cross-platform

---

## ✅ Decision Checklist

Trước khi bắt đầu, trả lời các câu hỏi:

- [ ] Có sẵn sàng học Dart/Flutter? (Khuyến nghị nếu muốn long-term)
- [ ] App hiện tại có native features phức tạp? (Camera, sensors, etc.)
- [ ] Có kế hoạch thuê thêm người? (Document everything)
- [ ] Timeline release iOS? (Xác định để plan Mac time)

---

## 🔗 Resources

- [Flutter Documentation](https://flutter.dev/docs)
- [Flutter for Android Developers](https://flutter.dev/docs/get-started/flutter-for/android-devs)
- [Dart Language Tour](https://dart.dev/guides/language/language-tour)
- [Flutter Packages](https://pub.dev)
- [Flutter ML Kit](https://pub.dev/packages/google_mlkit_text_recognition) - OCR

---

*Tài liệu này được tạo: 2024-12-11*
*Cần cập nhật khi có thay đổi workflow*
