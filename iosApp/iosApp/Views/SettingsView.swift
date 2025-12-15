import SwiftUI

struct SettingsView: View {
    @EnvironmentObject var themeManager: ThemeManager
    @StateObject private var viewModel = SettingsViewModel()
    @State private var showPremium = false
    @State private var showAbout = false
    @State private var showMembers = false
    
    var body: some View {
        NavigationStack {
            ZStack {
                themeManager.backgroundGradient
                    .ignoresSafeArea()
                
                ScrollView {
                    VStack(spacing: 20) {
                        // Premium Card
                        premiumCard
                        
                        // Appearance
                        appearanceSection
                        
                        // Family Members
                        membersSection
                        
                        // Notifications
                        notificationsSection
                        
                        // About
                        aboutSection
                    }
                    .padding()
                }
            }
            .navigationTitle("Cài đặt")
            .sheet(isPresented: $showPremium) {
                PremiumView()
            }
            .sheet(isPresented: $showMembers) {
                MembersView()
            }
        }
    }
    
    // MARK: - Premium Card
    private var premiumCard: some View {
        Button(action: { showPremium = true }) {
            GlassCard {
                HStack(spacing: 16) {
                    // Crown icon
                    ZStack {
                        Circle()
                            .fill(
                                LinearGradient(
                                    colors: [Color.yellow, Color.orange],
                                    startPoint: .topLeading,
                                    endPoint: .bottomTrailing
                                )
                            )
                            .frame(width: 50, height: 50)
                        
                        Image(systemName: "crown.fill")
                            .font(.title2)
                            .foregroundColor(.white)
                    }
                    
                    VStack(alignment: .leading, spacing: 4) {
                        Text(viewModel.isPremium ? "Premium đã kích hoạt" : "Nâng cấp Premium")
                            .font(.system(size: 18, weight: .bold))
                            .foregroundColor(themeManager.textPrimaryColor)
                        
                        Text(viewModel.isPremium ? "Cảm ơn bạn đã ủng hộ!" : "Không quảng cáo, mọi tính năng")
                            .font(themeManager.captionFont())
                            .foregroundColor(themeManager.textSecondaryColor)
                    }
                    
                    Spacer()
                    
                    if !viewModel.isPremium {
                        Image(systemName: "chevron.right")
                            .foregroundColor(themeManager.textSecondaryColor)
                    }
                }
                .padding(16)
            }
        }
        .disabled(viewModel.isPremium)
    }
    
    // MARK: - Appearance Section
    private var appearanceSection: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text("Giao diện")
                .font(themeManager.headlineFont())
                .foregroundColor(themeManager.textPrimaryColor)
            
            GlassCard {
                VStack(spacing: 0) {
                    // Dark Mode Toggle
                    SettingsRow(
                        icon: "moon.fill",
                        iconColor: .purple,
                        title: "Chế độ tối",
                        trailing: {
                            Toggle("", isOn: $themeManager.isDarkMode)
                                .labelsHidden()
                        }
                    )
                    
                    Divider()
                        .padding(.horizontal)
                    
                    // Premium UI Toggle
                    SettingsRow(
                        icon: "sparkles",
                        iconColor: .yellow,
                        title: "Giao diện Premium",
                        trailing: {
                            Toggle("", isOn: $themeManager.isPremiumUI)
                                .labelsHidden()
                                .disabled(!viewModel.isPremium)
                        }
                    )
                    
                    Divider()
                        .padding(.horizontal)
                    
                    // Language
                    SettingsRow(
                        icon: "globe",
                        iconColor: .blue,
                        title: "Ngôn ngữ",
                        trailing: {
                            Text(viewModel.currentLanguage)
                                .font(themeManager.captionFont())
                                .foregroundColor(themeManager.textSecondaryColor)
                            Image(systemName: "chevron.right")
                                .foregroundColor(themeManager.textSecondaryColor)
                        }
                    )
                }
            }
        }
    }
    
    // MARK: - Members Section
    private var membersSection: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text("Gia đình")
                .font(themeManager.headlineFont())
                .foregroundColor(themeManager.textPrimaryColor)
            
            Button(action: { showMembers = true }) {
                GlassCard {
                    SettingsRow(
                        icon: "person.3.fill",
                        iconColor: .green,
                        title: "Thành viên",
                        trailing: {
                            Text("\(viewModel.memberCount) người")
                                .font(themeManager.captionFont())
                                .foregroundColor(themeManager.textSecondaryColor)
                            Image(systemName: "chevron.right")
                                .foregroundColor(themeManager.textSecondaryColor)
                        }
                    )
                }
            }
        }
    }
    
    // MARK: - Notifications Section
    private var notificationsSection: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text("Thông báo")
                .font(themeManager.headlineFont())
                .foregroundColor(themeManager.textPrimaryColor)
            
            GlassCard {
                VStack(spacing: 0) {
                    SettingsRow(
                        icon: "bell.fill",
                        iconColor: .red,
                        title: "Nhắc uống thuốc",
                        trailing: {
                            Toggle("", isOn: $viewModel.medicineRemindersEnabled)
                                .labelsHidden()
                        }
                    )
                    
                    Divider()
                        .padding(.horizontal)
                    
                    SettingsRow(
                        icon: "exclamationmark.triangle.fill",
                        iconColor: .orange,
                        title: "Cảnh báo hết hạn",
                        trailing: {
                            Toggle("", isOn: $viewModel.expiryAlertsEnabled)
                                .labelsHidden()
                        }
                    )
                }
            }
        }
    }
    
    // MARK: - About Section
    private var aboutSection: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text("Về ứng dụng")
                .font(themeManager.headlineFont())
                .foregroundColor(themeManager.textPrimaryColor)
            
            GlassCard {
                VStack(spacing: 0) {
                    SettingsRow(
                        icon: "star.fill",
                        iconColor: .yellow,
                        title: "Đánh giá ứng dụng",
                        trailing: {
                            Image(systemName: "chevron.right")
                                .foregroundColor(themeManager.textSecondaryColor)
                        }
                    )
                    
                    Divider()
                        .padding(.horizontal)
                    
                    SettingsRow(
                        icon: "envelope.fill",
                        iconColor: .blue,
                        title: "Liên hệ hỗ trợ",
                        trailing: {
                            Image(systemName: "chevron.right")
                                .foregroundColor(themeManager.textSecondaryColor)
                        }
                    )
                    
                    Divider()
                        .padding(.horizontal)
                    
                    SettingsRow(
                        icon: "doc.text.fill",
                        iconColor: .gray,
                        title: "Chính sách bảo mật",
                        trailing: {
                            Image(systemName: "chevron.right")
                                .foregroundColor(themeManager.textSecondaryColor)
                        }
                    )
                    
                    Divider()
                        .padding(.horizontal)
                    
                    SettingsRow(
                        icon: "info.circle.fill",
                        iconColor: .cyan,
                        title: "Phiên bản",
                        trailing: {
                            Text(viewModel.appVersion)
                                .font(themeManager.captionFont())
                                .foregroundColor(themeManager.textSecondaryColor)
                        }
                    )
                }
            }
        }
    }
}

// MARK: - Settings Row
struct SettingsRow<Trailing: View>: View {
    @EnvironmentObject var themeManager: ThemeManager
    let icon: String
    let iconColor: Color
    let title: String
    @ViewBuilder let trailing: () -> Trailing
    
    var body: some View {
        HStack(spacing: 12) {
            // Icon
            ZStack {
                RoundedRectangle(cornerRadius: 8)
                    .fill(iconColor.opacity(0.15))
                    .frame(width: 36, height: 36)
                
                Image(systemName: icon)
                    .foregroundColor(iconColor)
            }
            
            // Title
            Text(title)
                .font(.system(size: 16, weight: .medium))
                .foregroundColor(themeManager.textPrimaryColor)
            
            Spacer()
            
            // Trailing
            trailing()
        }
        .padding(16)
    }
}

#Preview {
    SettingsView()
        .environmentObject(ThemeManager())
        .environmentObject(NavigationRouter())
}
