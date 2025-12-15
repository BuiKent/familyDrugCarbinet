# iOS Architecture Guide

## Overview

The iOS app follows **MVVM (Model-View-ViewModel)** architecture with SwiftUI, integrating with the **Kotlin Multiplatform (KMP)** shared module for business logic.

## Architecture Diagram

```
┌─────────────────────────────────────────────────────────────┐
│                        iOS App (SwiftUI)                     │
├─────────────────────────────────────────────────────────────┤
│                                                              │
│  ┌─────────────┐    ┌─────────────┐    ┌─────────────┐      │
│  │    Views    │    │  ViewModels │    │ Components  │      │
│  │  (SwiftUI)  │◄───│   (State)   │    │  (Reusable) │      │
│  └─────────────┘    └──────┬──────┘    └─────────────┘      │
│                            │                                 │
│                            ▼                                 │
│  ┌─────────────────────────────────────────────────────┐    │
│  │                    SharedBridge                      │    │
│  │         (Swift wrappers for KMP module)             │    │
│  └─────────────────────────┬───────────────────────────┘    │
│                            │                                 │
├────────────────────────────┼────────────────────────────────┤
│                            ▼                                 │
│  ┌─────────────────────────────────────────────────────┐    │
│  │               Shared KMP Module (Kotlin)             │    │
│  │                                                      │    │
│  │  ┌──────────────┐  ┌──────────────┐  ┌────────────┐ │    │
│  │  │    Domain    │  │     Core     │  │    OCR     │ │    │
│  │  │   (Models)   │  │   (Logic)    │  │  (Parser)  │ │    │
│  │  └──────────────┘  └──────────────┘  └────────────┘ │    │
│  └─────────────────────────────────────────────────────┘    │
│                                                              │
└─────────────────────────────────────────────────────────────┘
```

## Directory Structure

```
iosApp/
├── iosApp.xcodeproj/           # Xcode project
├── Podfile                      # CocoaPods config
│
├── iosApp/
│   ├── FamilyDrugCabinetApp.swift   # App entry point
│   ├── ContentView.swift             # Main tab navigation
│   ├── Info.plist                    # App configuration
│   ├── SharedBridge.swift            # KMP integration layer
│   ├── Repositories.swift            # Protocol definitions
│   │
│   ├── Views/                        # SwiftUI screens
│   │   ├── HomeView.swift
│   │   ├── ScheduleView.swift
│   │   ├── ScanView.swift
│   │   ├── HistoryView.swift
│   │   ├── SettingsView.swift
│   │   ├── PremiumView.swift
│   │   ├── AddMedicineView.swift
│   │   ├── AddScheduleView.swift
│   │   └── MembersView.swift
│   │
│   ├── ViewModels/                   # State management
│   │   ├── HomeViewModel.swift
│   │   └── ViewModels.swift
│   │
│   ├── Components/                   # Reusable UI
│   │   └── GlassComponents.swift
│   │
│   ├── Theme/                        # App-wide styling
│   │   ├── ThemeManager.swift
│   │   ├── NavigationRouter.swift
│   │   └── Localization.swift
│   │
│   └── Resources/                    # Assets & Strings
│       ├── Assets.xcassets/
│       ├── en.lproj/
│       │   └── Localizable.strings
│       └── vi.lproj/
│           └── Localizable.strings
│
└── iosAppTests/                      # Unit tests
    ├── ViewModelTests.swift
    ├── LocalizationTests.swift
    └── SharedBridgeTests.swift
```

## Key Components

### 1. Views (SwiftUI)

Views are stateless UI components that render based on ViewModel state.

```swift
struct HomeView: View {
    @StateObject private var viewModel = HomeViewModel()
    @EnvironmentObject var themeManager: ThemeManager
    
    var body: some View {
        NavigationStack {
            // UI content using viewModel state
        }
    }
}
```

### 2. ViewModels (ObservableObject)

ViewModels hold state and business logic, publishing changes to Views.

```swift
class HomeViewModel: ObservableObject {
    @Published var medicines: [MedicineItem] = []
    @Published var filter: MedicineFilter = .all
    
    func loadData() {
        // Load from repository or SharedBridge
    }
}
```

### 3. SharedBridge (KMP Integration)

Bridges Swift code to Kotlin shared module with type-safe wrappers.

```swift
final class SharedBridge {
    static let shared = SharedBridge()
    
    func checkDrugInteractions(medicineNames: [String]) -> [DrugInteraction] {
        // Call KMP DrugInteractionChecker
        // Convert Kotlin types to Swift models
    }
}
```

### 4. Domain Models

Swift models matching Android entities, with computed properties.

```swift
struct Medicine: Identifiable {
    let id: Int64
    var name: String
    var expiryDate: Date?
    
    var isExpired: Bool {
        guard let expiry = expiryDate else { return false }
        return expiry < Date()
    }
}
```

### 5. Repositories (Protocols)

Defines data access contracts for dependency injection.

```swift
protocol MedicineRepository {
    func getAllMedicines(cabinetId: Int64?) async throws -> [Medicine]
    func getMedicine(id: Int64) async throws -> Medicine?
    func createMedicine(_ medicine: Medicine) async throws -> Int64
}
```

### 6. Localization (L10n)

Type-safe localization with compile-time checks.

```swift
// Usage
Text(L10n.Home.title)
Text(L10n.Schedule.timesPerDay(3))

// Definition
enum L10n {
    enum Home {
        static let title = "home_title".localized
    }
}
```

## Theme System

### ThemeManager

Manages app-wide appearance with dark/light mode support.

```swift
class ThemeManager: ObservableObject {
    @Published var isDarkMode: Bool = false
    
    var primaryColor: Color { ... }
    var backgroundGradient: LinearGradient { ... }
    
    func titleFont() -> Font { ... }
}
```

### GlassCard

Glassmorphism effect matching Android design.

```swift
struct GlassCard<Content: View>: View {
    @ViewBuilder let content: () -> Content
    
    var body: some View {
        content()
            .background(glassmorphismBackground)
            .shadow(...)
    }
}
```

## Testing

### Unit Tests

Located in `iosAppTests/`:

- **ViewModelTests.swift**: State management, business logic
- **LocalizationTests.swift**: L10n strings, domain models
- **SharedBridgeTests.swift**: KMP integration

### Running Tests

```bash
xcodebuild test \
  -workspace iosApp.xcworkspace \
  -scheme iosApp \
  -destination 'platform=iOS Simulator,name=iPhone 15 Pro'
```

## Dependencies

### CocoaPods

```ruby
platform :ios, '15.0'

target 'iosApp' do
  pod 'shared', :path => '../shared'
end
```

### Swift Packages (Optional)

Add via Xcode > File > Add Package Dependencies:

- Firebase (Analytics, Crashlytics)
- Kingfisher (Image loading)

## Build & Run

### Debug Build

```bash
cd iosApp
pod install
open iosApp.xcworkspace
# Press Cmd+R in Xcode
```

### Release Build

1. Xcode > Product > Archive
2. Distribute App > App Store Connect

## Best Practices

1. **Use L10n for all user-facing strings**
2. **Use @EnvironmentObject for theme/navigation**
3. **Keep Views stateless, logic in ViewModels**
4. **Use SharedBridge for KMP calls**
5. **Write unit tests for ViewModels**
6. **Use GlassCard for consistent UI**

## Related Documents

- [IOS_MAC_QUICKSTART.md](./IOS_MAC_QUICKSTART.md) - Setup guide
- [IOS_TASKS.md](./IOS_TASKS.md) - Development tasks
- [CROSS_PLATFORM_STRATEGY.md](./CROSS_PLATFORM_STRATEGY.md) - KMP strategy
