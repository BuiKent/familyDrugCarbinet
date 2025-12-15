import SwiftUI

struct ContentView: View {
    @EnvironmentObject var themeManager: ThemeManager
    @EnvironmentObject var navigationRouter: NavigationRouter
    @State private var selectedTab: Tab = .home
    
    enum Tab: Int, CaseIterable {
        case home = 0
        case schedule = 1
        case scan = 2
        case history = 3
        case settings = 4
        
        var title: String {
            switch self {
            case .home: return L10n.Nav.home
            case .schedule: return L10n.Nav.schedule
            case .scan: return L10n.Nav.scan
            case .history: return L10n.Nav.history
            case .settings: return L10n.Nav.settings
            }
        }
        
        var icon: String {
            switch self {
            case .home: return "cross.case.fill"
            case .schedule: return "clock.fill"
            case .scan: return "camera.fill"
            case .history: return "chart.bar.fill"
            case .settings: return "gearshape.fill"
            }
        }
    }
    
    var body: some View {
        ZStack {
            // Background gradient
            themeManager.backgroundGradient
                .ignoresSafeArea()
            
            TabView(selection: $selectedTab) {
                HomeView()
                    .tabItem {
                        Label(Tab.home.title, systemImage: Tab.home.icon)
                    }
                    .tag(Tab.home)
                
                ScheduleView()
                    .tabItem {
                        Label(Tab.schedule.title, systemImage: Tab.schedule.icon)
                    }
                    .tag(Tab.schedule)
                
                ScanView()
                    .tabItem {
                        Label(Tab.scan.title, systemImage: Tab.scan.icon)
                    }
                    .tag(Tab.scan)
                
                HistoryView()
                    .tabItem {
                        Label(Tab.history.title, systemImage: Tab.history.icon)
                    }
                    .tag(Tab.history)
                
                SettingsView()
                    .tabItem {
                        Label(Tab.settings.title, systemImage: Tab.settings.icon)
                    }
                    .tag(Tab.settings)
            }
            .tint(themeManager.primaryColor)
        }
    }
}

#Preview {
    ContentView()
        .environmentObject(ThemeManager())
        .environmentObject(NavigationRouter())
}
