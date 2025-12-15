import SwiftUI

@main
struct FamilyDrugCabinetApp: App {
    @StateObject private var themeManager = ThemeManager()
    @StateObject private var navigationRouter = NavigationRouter()
    
    init() {
        // Initialize shared SDK when available on Mac
        // Note: shared module import is conditional
        #if canImport(shared)
        _ = SharedBridge.shared
        #endif
        
        // Configure app appearance
        configureAppearance()
    }
    
    var body: some Scene {
        WindowGroup {
            ContentView()
                .environmentObject(themeManager)
                .environmentObject(navigationRouter)
                .preferredColorScheme(themeManager.isDarkMode ? .dark : .light)
        }
    }
    
    private func configureAppearance() {
        // Configure navigation bar appearance
        let appearance = UINavigationBarAppearance()
        appearance.configureWithOpaqueBackground()
        UINavigationBar.appearance().standardAppearance = appearance
        UINavigationBar.appearance().scrollEdgeAppearance = appearance
        
        // Configure tab bar appearance
        let tabBarAppearance = UITabBarAppearance()
        tabBarAppearance.configureWithOpaqueBackground()
        UITabBar.appearance().standardAppearance = tabBarAppearance
        if #available(iOS 15.0, *) {
            UITabBar.appearance().scrollEdgeAppearance = tabBarAppearance
        }
    }
}
