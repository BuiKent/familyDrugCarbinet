# iOS Development Quickstart Guide

## Related Documentation

- 📐 **[IOS_ARCHITECTURE.md](./IOS_ARCHITECTURE.md)** - Architecture patterns & best practices
- ✅ **[IOS_TASKS.md](./IOS_TASKS.md)** - Development task tracker

## Prerequisites

Before starting iOS development, ensure you have:

1. **Mac with macOS 14+ (Sonoma)**
2. **Xcode 15+** - Install from App Store
3. **CocoaPods** - `sudo gem install cocoapods`
4. **Android Studio** (optional, for editing shared module)

## First-Time Setup

### Step 1: Clone Repository (if not done)

```bash
git clone https://github.com/BuiKent/familyDrugCarbinet.git
cd familyDrugCarbinet
```

### Step 2: Open in Xcode

```bash
cd iosApp
open iosApp.xcodeproj
```

**⚠️ IMPORTANT:** On first open, Xcode will prompt to regenerate project files. Click "Yes".

### Step 3: Install CocoaPods Dependencies

```bash
cd iosApp
pod install --repo-update
```

After pod install, **always use the `.xcworkspace` file**:

```bash
open iosApp.xcworkspace
```

### Step 4: Build Shared Framework

From the root project directory:

```bash
./gradlew :shared:linkDebugFrameworkIosArm64
# For simulator:
./gradlew :shared:linkDebugFrameworkIosSimulatorArm64
```

### Step 5: Run on Simulator/Device

1. Open `iosApp.xcworkspace` in Xcode
2. Select target device (iPhone 15 Pro recommended)
3. Press **Cmd+R** or click the Play button

## Project Structure

```
iosApp/
├── iosApp.xcodeproj/        # Xcode project (will be regenerated)
├── iosApp.xcworkspace/      # Use this after pod install!
├── Podfile                  # CocoaPods dependencies
├── iosApp/
│   ├── FamilyDrugCabinetApp.swift   # App entry point
│   ├── ContentView.swift             # Main tab navigation
│   ├── Info.plist                    # App configuration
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
│   ├── ViewModels/                   # View logic
│   │   ├── HomeViewModel.swift
│   │   └── ViewModels.swift
│   ├── Components/                   # Reusable UI components
│   │   └── GlassComponents.swift
│   ├── Theme/                        # Theme management
│   │   ├── ThemeManager.swift
│   │   └── NavigationRouter.swift
│   └── Resources/                    # Assets
│       └── Assets.xcassets/
```

## Integrating Shared Module

The shared KMP module provides:
- `SharedSDK` - Main entry point
- Business logic (DrugInteractionChecker, HealthTwinHelper, etc.)
- Domain models
- Repositories

### Example Usage

```swift
import shared

// Initialize
SharedSDK.shared.initialize()

// Use shared logic
let checker = DrugInteractionChecker()
let interactions = checker.checkInteractions(medicines: [...])
```

## Common Issues

### 1. "Module 'shared' not found"

Run:
```bash
./gradlew :shared:linkDebugFrameworkIosSimulatorArm64
cd iosApp && pod install
```

### 2. "Signing Certificate" error

1. Open Xcode > Project Settings > Signing & Capabilities
2. Select your Apple Developer Team
3. Let Xcode manage signing automatically

### 3. CocoaPods version mismatch

```bash
sudo gem install cocoapods
pod repo update
pod install
```

### 4. Build fails after Kotlin changes

After modifying shared module:
```bash
./gradlew clean
./gradlew :shared:build
cd iosApp && pod install
```

## Release Build

### For TestFlight / App Store

1. In Xcode, select **Product > Archive**
2. Click **Distribute App**
3. Choose **App Store Connect**
4. Follow the prompts

### Environment Configuration

Create `iosApp/Config/` folder with:
- `Debug.xcconfig` - Debug settings
- `Release.xcconfig` - Release settings (production API keys)

## Testing

Run unit tests:
```bash
xcodebuild test -workspace iosApp.xcworkspace -scheme iosApp -destination 'platform=iOS Simulator,name=iPhone 15 Pro'
```

## Next Steps

1. ✅ Run app on simulator
2. ✅ Test all screens
3. 🔄 Connect ViewModels to shared KMP module
4. 🔄 Implement StoreKit for in-app purchases
5. 🔄 Add Firebase Analytics (optional)
6. 🔄 Configure push notifications
7. 🔄 Set up CI/CD with GitHub Actions

## Contact

For issues or questions:
- GitHub Issues: [https://github.com/BuiKent/familyDrugCarbinet/issues](https://github.com/BuiKent/familyDrugCarbinet/issues)
- Email: support@superkent.com
