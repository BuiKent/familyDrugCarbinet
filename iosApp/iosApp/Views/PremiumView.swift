import SwiftUI

struct PremiumView: View {
    @EnvironmentObject var themeManager: ThemeManager
    @Environment(\.dismiss) var dismiss
    @StateObject private var viewModel = PremiumViewModel()
    
    var body: some View {
        NavigationStack {
            ZStack {
                // Background gradient
                LinearGradient(
                    colors: [
                        Color(red: 0.1, green: 0.05, blue: 0.2),
                        Color(red: 0.05, green: 0.02, blue: 0.1)
                    ],
                    startPoint: .top,
                    endPoint: .bottom
                )
                .ignoresSafeArea()
                
                ScrollView {
                    VStack(spacing: 32) {
                        // Header
                        headerSection
                        
                        // Features
                        featuresSection
                        
                        // Pricing
                        pricingSection
                        
                        // Buttons
                        buttonsSection
                    }
                    .padding()
                }
            }
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button(action: { dismiss() }) {
                        Image(systemName: "xmark.circle.fill")
                            .font(.title2)
                            .foregroundColor(.white.opacity(0.6))
                    }
                }
            }
        }
    }
    
    // MARK: - Header
    private var headerSection: some View {
        VStack(spacing: 16) {
            // Crown animation placeholder
            ZStack {
                Circle()
                    .fill(
                        LinearGradient(
                            colors: [Color.yellow.opacity(0.3), Color.orange.opacity(0.1)],
                            startPoint: .topLeading,
                            endPoint: .bottomTrailing
                        )
                    )
                    .frame(width: 120, height: 120)
                
                Image(systemName: "crown.fill")
                    .font(.system(size: 50))
                    .foregroundStyle(
                        LinearGradient(
                            colors: [Color.yellow, Color.orange],
                            startPoint: .topLeading,
                            endPoint: .bottomTrailing
                        )
                    )
            }
            
            Text("Premium")
                .font(.system(size: 36, weight: .bold))
                .foregroundStyle(
                    LinearGradient(
                        colors: [Color.yellow, Color.orange],
                        startPoint: .leading,
                        endPoint: .trailing
                    )
                )
            
            Text("Mở khóa toàn bộ tính năng")
                .font(.title3)
                .foregroundColor(.white.opacity(0.8))
        }
        .padding(.top, 20)
    }
    
    // MARK: - Features
    private var featuresSection: some View {
        VStack(spacing: 16) {
            PremiumFeatureRow(
                icon: "xmark.circle.fill",
                iconColor: .red,
                title: "Không quảng cáo",
                description: "Trải nghiệm ứng dụng mượt mà"
            )
            
            PremiumFeatureRow(
                icon: "infinity",
                iconColor: .purple,
                title: "Không giới hạn",
                description: "Thêm bao nhiêu thuốc tùy thích"
            )
            
            PremiumFeatureRow(
                icon: "person.3.fill",
                iconColor: .green,
                title: "Nhiều thành viên",
                description: "Quản lý cho cả gia đình"
            )
            
            PremiumFeatureRow(
                icon: "bell.badge.fill",
                iconColor: .orange,
                title: "Thông báo nâng cao",
                description: "Nhắc nhở thông minh hơn"
            )
            
            PremiumFeatureRow(
                icon: "icloud.fill",
                iconColor: .blue,
                title: "Sao lưu đám mây",
                description: "Dữ liệu an toàn, đồng bộ"
            )
        }
    }
    
    // MARK: - Pricing
    private var pricingSection: some View {
        VStack(spacing: 12) {
            // Price card
            ZStack {
                RoundedRectangle(cornerRadius: 20)
                    .fill(
                        LinearGradient(
                            colors: [
                                Color.yellow.opacity(0.15),
                                Color.orange.opacity(0.1)
                            ],
                            startPoint: .topLeading,
                            endPoint: .bottomTrailing
                        )
                    )
                    .overlay(
                        RoundedRectangle(cornerRadius: 20)
                            .stroke(
                                LinearGradient(
                                    colors: [Color.yellow.opacity(0.5), Color.orange.opacity(0.3)],
                                    startPoint: .topLeading,
                                    endPoint: .bottomTrailing
                                ),
                                lineWidth: 1.5
                            )
                    )
                
                VStack(spacing: 8) {
                    Text("Trọn đời")
                        .font(.headline)
                        .foregroundColor(.white.opacity(0.7))
                    
                    HStack(alignment: .bottom, spacing: 4) {
                        Text(viewModel.priceText)
                            .font(.system(size: 40, weight: .bold))
                            .foregroundStyle(
                                LinearGradient(
                                    colors: [Color.yellow, Color.orange],
                                    startPoint: .leading,
                                    endPoint: .trailing
                                )
                            )
                    }
                    
                    Text("Thanh toán một lần, dùng mãi mãi")
                        .font(.caption)
                        .foregroundColor(.white.opacity(0.6))
                }
                .padding(24)
            }
        }
    }
    
    // MARK: - Buttons
    private var buttonsSection: some View {
        VStack(spacing: 16) {
            // Buy button
            Button(action: { viewModel.purchase() }) {
                HStack {
                    if viewModel.isLoading {
                        ProgressView()
                            .progressViewStyle(CircularProgressViewStyle(tint: .black))
                    } else {
                        Text("Mua ngay")
                            .font(.headline)
                    }
                }
                .frame(maxWidth: .infinity)
                .padding(.vertical, 16)
                .background(
                    LinearGradient(
                        colors: [Color.yellow, Color.orange],
                        startPoint: .leading,
                        endPoint: .trailing
                    )
                )
                .foregroundColor(.black)
                .cornerRadius(16)
            }
            .disabled(viewModel.isLoading)
            
            // Restore button
            Button(action: { viewModel.restorePurchases() }) {
                Text("Khôi phục mua hàng")
                    .font(.subheadline)
                    .foregroundColor(.white.opacity(0.7))
            }
        }
    }
}

// MARK: - Feature Row
struct PremiumFeatureRow: View {
    let icon: String
    let iconColor: Color
    let title: String
    let description: String
    
    var body: some View {
        HStack(spacing: 16) {
            ZStack {
                Circle()
                    .fill(iconColor.opacity(0.2))
                    .frame(width: 44, height: 44)
                
                Image(systemName: icon)
                    .font(.title3)
                    .foregroundColor(iconColor)
            }
            
            VStack(alignment: .leading, spacing: 2) {
                Text(title)
                    .font(.system(size: 16, weight: .semibold))
                    .foregroundColor(.white)
                
                Text(description)
                    .font(.caption)
                    .foregroundColor(.white.opacity(0.6))
            }
            
            Spacer()
            
            Image(systemName: "checkmark.circle.fill")
                .foregroundColor(.green)
        }
        .padding(16)
        .background(
            RoundedRectangle(cornerRadius: 12)
                .fill(Color.white.opacity(0.05))
        )
    }
}

#Preview {
    PremiumView()
        .environmentObject(ThemeManager())
}
