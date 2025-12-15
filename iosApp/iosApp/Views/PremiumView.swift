import SwiftUI

struct PremiumView: View {
    @Environment(\.dismiss) var dismiss
    @EnvironmentObject var themeManager: ThemeManager
    @StateObject private var viewModel = PremiumViewModel()
    
    private let features: [(icon: String, title: String, description: String)] = [
        ("nosign", L10n.Premium.noAds, L10n.Premium.noAdsDesc),
        ("infinity", L10n.Premium.unlimited, L10n.Premium.unlimitedDesc),
        ("person.2.fill", L10n.Premium.multiMember, L10n.Premium.multiMemberDesc),
        ("bell.badge.fill", L10n.Premium.smartNotify, L10n.Premium.smartNotifyDesc),
        ("icloud.fill", L10n.Premium.cloudBackup, L10n.Premium.cloudBackupDesc)
    ]
    
    var body: some View {
        NavigationStack {
            ZStack {
                // Background gradient
                LinearGradient(
                    colors: [
                        Color(red: 0.1, green: 0.1, blue: 0.2),
                        Color(red: 0.05, green: 0.05, blue: 0.1)
                    ],
                    startPoint: .top,
                    endPoint: .bottom
                )
                .ignoresSafeArea()
                
                ScrollView {
                    VStack(spacing: 24) {
                        headerSection
                        featuresSection
                        pricingSection
                        buttonsSection
                    }
                    .padding()
                }
                
                if viewModel.isLoading {
                    Color.black.opacity(0.5)
                        .ignoresSafeArea()
                    LoadingView()
                }
            }
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .navigationBarLeading) {
                    Button(action: { dismiss() }) {
                        Image(systemName: "xmark.circle.fill")
                            .font(.title2)
                            .foregroundColor(.white.opacity(0.7))
                    }
                }
            }
            .alert(L10n.error, isPresented: .constant(viewModel.errorMessage != nil)) {
                Button(L10n.ok) {
                    viewModel.errorMessage = nil
                }
            } message: {
                Text(viewModel.errorMessage ?? "")
            }
        }
    }
    
    // MARK: - Header
    private var headerSection: some View {
        VStack(spacing: 16) {
            // Crown icon
            ZStack {
                Circle()
                    .fill(themeManager.premiumGradient)
                    .frame(width: 80, height: 80)
                
                Image(systemName: "crown.fill")
                    .font(.system(size: 40))
                    .foregroundColor(.white)
            }
            .shadow(color: .orange.opacity(0.5), radius: 20, y: 5)
            
            Text(L10n.Premium.title)
                .font(.system(size: 32, weight: .bold))
                .foregroundColor(.white)
            
            Text(L10n.Premium.unlock)
                .font(.system(size: 16))
                .foregroundColor(.white.opacity(0.8))
        }
        .padding(.top, 20)
    }
    
    // MARK: - Features
    private var featuresSection: some View {
        VStack(spacing: 16) {
            ForEach(features.indices, id: \.self) { index in
                FeatureRow(
                    icon: features[index].icon,
                    title: features[index].title,
                    description: features[index].description
                )
            }
        }
    }
    
    // MARK: - Pricing
    private var pricingSection: some View {
        GlassCard {
            VStack(spacing: 8) {
                Text(L10n.Premium.lifetime)
                    .font(.system(size: 14, weight: .medium))
                    .foregroundColor(.white.opacity(0.7))
                
                Text(viewModel.priceText)
                    .font(.system(size: 48, weight: .bold))
                    .foregroundStyle(themeManager.premiumGradient)
                
                Text(L10n.Premium.oneTime)
                    .font(.system(size: 14))
                    .foregroundColor(.white.opacity(0.6))
            }
            .padding(24)
        }
    }
    
    // MARK: - Buttons
    private var buttonsSection: some View {
        VStack(spacing: 12) {
            Button(action: { viewModel.purchase() }) {
                HStack {
                    Image(systemName: "crown.fill")
                    Text(L10n.Premium.buyNow)
                }
                .font(.system(size: 18, weight: .bold))
                .foregroundColor(.white)
                .frame(maxWidth: .infinity)
                .padding(.vertical, 16)
                .background(themeManager.premiumGradient)
                .cornerRadius(16)
            }
            .disabled(viewModel.isLoading)
            
            Button(action: { viewModel.restorePurchases() }) {
                Text(L10n.Premium.restore)
                    .font(.system(size: 16, weight: .medium))
                    .foregroundColor(.white.opacity(0.7))
            }
            .disabled(viewModel.isLoading)
        }
        .padding(.top, 8)
    }
}

// MARK: - Feature Row
struct FeatureRow: View {
    let icon: String
    let title: String
    let description: String
    
    var body: some View {
        HStack(spacing: 16) {
            Image(systemName: icon)
                .font(.title2)
                .foregroundColor(.orange)
                .frame(width: 44, height: 44)
                .background(
                    Circle()
                        .fill(Color.orange.opacity(0.2))
                )
            
            VStack(alignment: .leading, spacing: 4) {
                Text(title)
                    .font(.system(size: 16, weight: .semibold))
                    .foregroundColor(.white)
                
                Text(description)
                    .font(.system(size: 14))
                    .foregroundColor(.white.opacity(0.7))
            }
            
            Spacer()
            
            Image(systemName: "checkmark.circle.fill")
                .foregroundColor(.green)
        }
        .padding(16)
        .background(
            RoundedRectangle(cornerRadius: 16)
                .fill(Color.white.opacity(0.05))
        )
    }
}

#Preview {
    PremiumView()
        .environmentObject(ThemeManager())
}
