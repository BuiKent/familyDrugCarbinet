import SwiftUI

// MARK: - Glass Card
struct GlassCard<Content: View>: View {
    @EnvironmentObject var themeManager: ThemeManager
    @ViewBuilder let content: () -> Content
    
    var body: some View {
        content()
            .background(
                ZStack {
                    // Base blur effect
                    RoundedRectangle(cornerRadius: 16)
                        .fill(themeManager.cardGradient)
                    
                    // Top shine
                    RoundedRectangle(cornerRadius: 16)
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
                    RoundedRectangle(cornerRadius: 16)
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
    
    var body: some View {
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
                    
                    Text(medicine.activeIngredient)
                        .font(themeManager.captionFont())
                        .foregroundColor(themeManager.textSecondaryColor)
                        .lineLimit(1)
                    
                    HStack(spacing: 8) {
                        // Quantity
                        Label("\(medicine.quantity) \(medicine.unit)", systemImage: "shippingbox")
                            .font(.caption)
                            .foregroundColor(medicine.isLowStock ? .orange : themeManager.textSecondaryColor)
                        
                        // Expiry
                        if let expiryText = medicine.expiryText {
                            Label(expiryText, systemImage: "calendar")
                                .font(.caption)
                                .foregroundColor(medicine.isExpired ? .red : (medicine.isExpiringSoon ? .orange : themeManager.textSecondaryColor))
                        }
                    }
                }
                
                Spacer()
                
                // Chevron
                Image(systemName: "chevron.right")
                    .foregroundColor(themeManager.textSecondaryColor)
            }
            .padding(16)
        }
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
    @EnvironmentObject var themeManager: ThemeManager
    
    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .font(.system(size: 16, weight: .semibold))
            .foregroundColor(.white)
            .padding(.horizontal, 24)
            .padding(.vertical, 14)
            .background(themeManager.primaryColor)
            .cornerRadius(12)
            .scaleEffect(configuration.isPressed ? 0.96 : 1.0)
            .animation(.easeInOut(duration: 0.1), value: configuration.isPressed)
    }
}

// MARK: - Medicine Item Model
struct MedicineItem: Identifiable {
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
}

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
    }
    .padding()
    .background(Color.gray.opacity(0.2))
    .environmentObject(ThemeManager())
}
