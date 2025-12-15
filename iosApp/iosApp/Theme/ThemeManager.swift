import SwiftUI
import Combine

/// Theme manager for app-wide styling
/// Manages dark/light mode, colors, gradients, and typography
final class ThemeManager: ObservableObject {
    // MARK: - Published Properties
    @Published var isDarkMode: Bool {
        didSet {
            UserDefaults.standard.set(isDarkMode, forKey: "isDarkMode")
        }
    }
    
    @Published var isPremiumUI: Bool {
        didSet {
            UserDefaults.standard.set(isPremiumUI, forKey: "isPremiumUI")
        }
    }
    
    // MARK: - Initialization
    init() {
        self.isDarkMode = UserDefaults.standard.bool(forKey: "isDarkMode")
        self.isPremiumUI = UserDefaults.standard.bool(forKey: "isPremiumUI")
    }
    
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
    
    var errorColor: Color {
        Color(red: 0.9, green: 0.3, blue: 0.3)
    }
    
    var successColor: Color {
        Color(red: 0.3, green: 0.8, blue: 0.4)
    }
    
    var warningColor: Color {
        Color(red: 1.0, green: 0.7, blue: 0.2)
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
    
    func smallFont() -> Font {
        .system(size: 12, weight: .regular)
    }
    
    // MARK: - Methods
    func toggleDarkMode() {
        withAnimation(.easeInOut(duration: 0.3)) {
            isDarkMode.toggle()
        }
    }
    
    func togglePremiumUI() {
        withAnimation(.easeInOut(duration: 0.3)) {
            isPremiumUI.toggle()
        }
    }
}

// MARK: - Color Extension for Hex
extension Color {
    init(hex: String) {
        let hex = hex.trimmingCharacters(in: CharacterSet.alphanumerics.inverted)
        var int: UInt64 = 0
        Scanner(string: hex).scanHexInt64(&int)
        let a, r, g, b: UInt64
        switch hex.count {
        case 3: // RGB (12-bit)
            (a, r, g, b) = (255, (int >> 8) * 17, (int >> 4 & 0xF) * 17, (int & 0xF) * 17)
        case 6: // RGB (24-bit)
            (a, r, g, b) = (255, int >> 16, int >> 8 & 0xFF, int & 0xFF)
        case 8: // ARGB (32-bit)
            (a, r, g, b) = (int >> 24, int >> 16 & 0xFF, int >> 8 & 0xFF, int & 0xFF)
        default:
            (a, r, g, b) = (255, 0, 0, 0)
        }
        self.init(
            .sRGB,
            red: Double(r) / 255,
            green: Double(g) / 255,
            blue: Double(b) / 255,
            opacity: Double(a) / 255
        )
    }
}
