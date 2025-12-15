import SwiftUI

class ThemeManager: ObservableObject {
    @Published var isDarkMode: Bool = false
    @Published var isPremiumUI: Bool = false
    
    // MARK: - Colors
    var primaryColor: Color {
        Color(red: 0.2, green: 0.6, blue: 0.9) // Teal blue
    }
    
    var secondaryColor: Color {
        Color(red: 0.4, green: 0.8, blue: 0.7)
    }
    
    var accentColor: Color {
        Color(red: 1.0, green: 0.6, blue: 0.2) // Orange
    }
    
    var backgroundColor: Color {
        isDarkMode ? Color(red: 0.06, green: 0.09, blue: 0.16) : Color(red: 0.95, green: 0.97, blue: 1.0)
    }
    
    var surfaceColor: Color {
        isDarkMode ? Color(red: 0.1, green: 0.14, blue: 0.22) : Color.white
    }
    
    var textPrimaryColor: Color {
        isDarkMode ? Color.white : Color(red: 0.1, green: 0.1, blue: 0.2)
    }
    
    var textSecondaryColor: Color {
        isDarkMode ? Color(white: 0.7) : Color(white: 0.4)
    }
    
    // MARK: - Gradients
    var backgroundGradient: LinearGradient {
        if isDarkMode {
            return LinearGradient(
                colors: [
                    Color(red: 0.06, green: 0.09, blue: 0.16),
                    Color(red: 0.02, green: 0.02, blue: 0.08)
                ],
                startPoint: .topLeading,
                endPoint: .bottomTrailing
            )
        } else {
            return LinearGradient(
                colors: [
                    Color(red: 0.92, green: 0.95, blue: 1.0),
                    Color(red: 0.85, green: 0.92, blue: 1.0)
                ],
                startPoint: .topLeading,
                endPoint: .bottomTrailing
            )
        }
    }
    
    var cardGradient: LinearGradient {
        if isDarkMode {
            return LinearGradient(
                colors: [
                    Color.white.opacity(0.08),
                    Color.white.opacity(0.02)
                ],
                startPoint: .topLeading,
                endPoint: .bottomTrailing
            )
        } else {
            return LinearGradient(
                colors: [
                    Color.white.opacity(0.9),
                    Color.white.opacity(0.6)
                ],
                startPoint: .topLeading,
                endPoint: .bottomTrailing
            )
        }
    }
    
    var premiumGradient: LinearGradient {
        LinearGradient(
            colors: [
                Color(red: 1.0, green: 0.84, blue: 0.0),
                Color(red: 1.0, green: 0.6, blue: 0.2)
            ],
            startPoint: .topLeading,
            endPoint: .bottomTrailing
        )
    }
    
    // MARK: - Typography
    func titleFont() -> Font {
        .system(size: 28, weight: .bold, design: .rounded)
    }
    
    func headlineFont() -> Font {
        .system(size: 20, weight: .semibold, design: .rounded)
    }
    
    func bodyFont() -> Font {
        .system(size: 16, weight: .regular)
    }
    
    func captionFont() -> Font {
        .system(size: 14, weight: .medium)
    }
    
    // MARK: - Methods
    func toggleDarkMode() {
        withAnimation(.easeInOut(duration: 0.3)) {
            isDarkMode.toggle()
        }
    }
}
