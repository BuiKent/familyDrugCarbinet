import SwiftUI

// MARK: - Glass Card
/// Glassmorphism card component matching Android design
struct GlassCard<Content: View>: View {
    @EnvironmentObject var themeManager: ThemeManager
    let cornerRadius: CGFloat
    @ViewBuilder let content: () -> Content
    
    init(cornerRadius: CGFloat = 16, @ViewBuilder content: @escaping () -> Content) {
        self.cornerRadius = cornerRadius
        self.content = content
    }
    
    var body: some View {
        content()
            .background(
                ZStack {
                    // Base blur effect
                    RoundedRectangle(cornerRadius: cornerRadius)
                        .fill(themeManager.cardGradient)
                    
                    // Top shine
                    RoundedRectangle(cornerRadius: cornerRadius)
                        .fill(
                            LinearGradient(
                                colors: [
                                    Color.white.opacity(themeManager.isDarkMode ? 0.08 : 0.5),
                                    Color.clear
                                ],
                                startPoint: .top,
                                endPoint: .center
                            )
                        )
                    
                    // Border
                    RoundedRectangle(cornerRadius: cornerRadius)
                        .stroke(
                            LinearGradient(
                                colors: [
                                    Color.white.opacity(themeManager.isDarkMode ? 0.15 : 0.6),
                                    Color.white.opacity(themeManager.isDarkMode ? 0.05 : 0.2)
                                ],
                                startPoint: .topLeading,
                                endPoint: .bottomTrailing
                            ),
                            lineWidth: 1
                        )
                }
            )
            .shadow(
                color: Color.black.opacity(themeManager.isDarkMode ? 0.3 : 0.08),
                radius: 12,
                x: 0,
                y: 4
            )
    }
}

// MARK: - Medicine Card
struct MedicineCard: View {
    @EnvironmentObject var themeManager: ThemeManager
    let medicine: MedicineItem
    var onTap: (() -> Void)? = nil
    
    var body: some View {
        Button(action: { onTap?() }) {
            GlassCard {
                HStack(spacing: 12) {
                    // Icon
                    ZStack {
                        RoundedRectangle(cornerRadius: 12)
                            .fill(medicine.categoryColor.opacity(0.15))
                            .frame(width: 50, height: 50)
                        
                        Text(medicine.emoji)
                            .font(.title2)
                    }
                    
                    // Info
                    VStack(alignment: .leading, spacing: 4) {
                        Text(medicine.name)
                            .font(.system(size: 16, weight: .semibold))
                            .foregroundColor(themeManager.textPrimaryColor)
                            .lineLimit(1)
                        
                        if !medicine.activeIngredient.isEmpty {
                            Text(medicine.activeIngredient)
                                .font(themeManager.captionFont())
                                .foregroundColor(themeManager.textSecondaryColor)
                                .lineLimit(1)
                        }
                        
                        HStack(spacing: 8) {
                            // Quantity
                            Label("\(medicine.quantity) \(medicine.unit)", systemImage: "shippingbox")
                                .font(.caption)
                                .foregroundColor(medicine.isLowStock ? themeManager.warningColor : themeManager.textSecondaryColor)
                            
                            // Expiry
                            if let expiryText = medicine.expiryText {
                                Label(expiryText, systemImage: "calendar")
                                    .font(.caption)
                                    .foregroundColor(medicine.isExpired ? themeManager.errorColor : (medicine.isExpiringSoon ? themeManager.warningColor : themeManager.textSecondaryColor))
                            }
                        }
                    }
                    
                    Spacer()
                    
                    // Chevron
                    Image(systemName: "chevron.right")
                        .foregroundColor(themeManager.textSecondaryColor)
                        .font(.caption)
                }
                .padding(16)
            }
        }
        .buttonStyle(.plain)
    }
}

// MARK: - Empty State View
struct EmptyStateView: View {
    @EnvironmentObject var themeManager: ThemeManager
    let icon: String
    let title: String
    let message: String
    var action: (() -> Void)? = nil
    var actionLabel: String? = nil
    
    var body: some View {
        VStack(spacing: 16) {
            Image(systemName: icon)
                .font(.system(size: 48))
                .foregroundColor(themeManager.textSecondaryColor.opacity(0.5))
            
            Text(title)
                .font(themeManager.headlineFont())
                .foregroundColor(themeManager.textPrimaryColor)
            
            Text(message)
                .font(themeManager.captionFont())
                .foregroundColor(themeManager.textSecondaryColor)
                .multilineTextAlignment(.center)
            
            if let action = action, let label = actionLabel {
                Button(action: action) {
                    Text(label)
                        .font(.system(size: 16, weight: .semibold))
                        .foregroundColor(.white)
                        .padding(.horizontal, 24)
                        .padding(.vertical, 12)
                        .background(themeManager.primaryColor)
                        .cornerRadius(12)
                }
            }
        }
        .padding(32)
    }
}

// MARK: - Primary Button Style
struct PrimaryButtonStyle: ButtonStyle {
    @Environment(\.isEnabled) var isEnabled
    
    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .font(.system(size: 16, weight: .semibold))
            .foregroundColor(.white)
            .padding(.horizontal, 24)
            .padding(.vertical, 14)
            .background(
                RoundedRectangle(cornerRadius: 12)
                    .fill(isEnabled ? Color(red: 0.2, green: 0.6, blue: 0.9) : Color.gray)
            )
            .scaleEffect(configuration.isPressed ? 0.96 : 1.0)
            .animation(.easeInOut(duration: 0.1), value: configuration.isPressed)
    }
}

// MARK: - Secondary Button Style  
struct SecondaryButtonStyle: ButtonStyle {
    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .font(.system(size: 16, weight: .semibold))
            .foregroundColor(Color(red: 0.2, green: 0.6, blue: 0.9))
            .padding(.horizontal, 24)
            .padding(.vertical, 14)
            .background(
                RoundedRectangle(cornerRadius: 12)
                    .stroke(Color(red: 0.2, green: 0.6, blue: 0.9), lineWidth: 1.5)
            )
            .scaleEffect(configuration.isPressed ? 0.96 : 1.0)
            .animation(.easeInOut(duration: 0.1), value: configuration.isPressed)
    }
}

// MARK: - Loading View
struct LoadingView: View {
    @EnvironmentObject var themeManager: ThemeManager
    var message: String = L10n.loading
    
    var body: some View {
        VStack(spacing: 16) {
            ProgressView()
                .progressViewStyle(CircularProgressViewStyle(tint: themeManager.primaryColor))
                .scaleEffect(1.5)
            
            Text(message)
                .font(themeManager.captionFont())
                .foregroundColor(themeManager.textSecondaryColor)
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .background(themeManager.backgroundColor.opacity(0.8))
    }
}

// MARK: - Badge View
struct BadgeView: View {
    let text: String
    let color: Color
    
    var body: some View {
        Text(text)
            .font(.system(size: 12, weight: .bold))
            .foregroundColor(.white)
            .padding(.horizontal, 10)
            .padding(.vertical: 6)
            .background(
                Capsule()
                    .fill(color)
            )
    }
}

// MARK: - Medicine Item Model
struct MedicineItem: Identifiable, Equatable {
    let id: Int64
    let name: String
    let activeIngredient: String
    let emoji: String
    let categoryColor: Color
    let quantity: Int
    let unit: String
    let expiryText: String?
    let isExpired: Bool
    let isExpiringSoon: Bool
    let isLowStock: Bool
    
    static func == (lhs: MedicineItem, rhs: MedicineItem) -> Bool {
        lhs.id == rhs.id
    }
}

// MARK: - Preview
#Preview {
    VStack(spacing: 16) {
        GlassCard {
            Text("Test Glass Card")
                .padding()
        }
        
        EmptyStateView(
            icon: "pills",
            title: "Test Empty State",
            message: "This is a test message"
        )
        
        Button("Primary Button") {}
            .buttonStyle(PrimaryButtonStyle())
        
        Button("Secondary Button") {}
            .buttonStyle(SecondaryButtonStyle())
    }
    .padding()
    .background(Color.gray.opacity(0.2))
    .environmentObject(ThemeManager())
}
