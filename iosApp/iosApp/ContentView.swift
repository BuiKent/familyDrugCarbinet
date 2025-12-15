import SwiftUI
import shared

struct ContentView: View {
    @EnvironmentObject var themeManager: ThemeManager
    @EnvironmentObject var navigationRouter: NavigationRouter
    @State private var selectedTab: Tab = .home
    
    enum Tab {
        case home, schedule, scan, history, settings
    }
    
    var body: some View {
        ZStack {
            // Background gradient
            themeManager.backgroundGradient
                .ignoresSafeArea()
            
            TabView(selection: $selectedTab) {
                HomeView()
                    .tabItem {
                        Label("Tủ thuốc", systemImage: "cross.case.fill")
                    }
                    .tag(Tab.home)
                
                ScheduleView()
                    .tabItem {
                        Label("Lịch uống", systemImage: "clock.fill")
                    }
                    .tag(Tab.schedule)
                
                ScanView()
                    .tabItem {
                        Label("Quét", systemImage: "camera.fill")
                    }
                    .tag(Tab.scan)
                
                HistoryView()
                    .tabItem {
                        Label("Lịch sử", systemImage: "chart.bar.fill")
                    }
                    .tag(Tab.history)
                
                SettingsView()
                    .tabItem {
                        Label("Cài đặt", systemImage: "gearshape.fill")
                    }
                    .tag(Tab.settings)
            }
            .accentColor(themeManager.primaryColor)
        }
    }
}

#Preview {
    ContentView()
        .environmentObject(ThemeManager())
        .environmentObject(NavigationRouter())
}
