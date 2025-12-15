import SwiftUI
import shared

@main
struct FamilyDrugCabinetApp: App {
    @StateObject private var themeManager = ThemeManager()
    @StateObject private var navigationRouter = NavigationRouter()
    
    init() {
        // Initialize shared SDK
        SharedSDK.shared.initialize()
    }
    
    var body: some Scene {
        WindowGroup {
            ContentView()
                .environmentObject(themeManager)
                .environmentObject(navigationRouter)
                .preferredColorScheme(themeManager.isDarkMode ? .dark : .light)
        }
    }
}
