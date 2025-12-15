import SwiftUI

struct SettingsView: View {
    @EnvironmentObject var themeManager: ThemeManager
    @EnvironmentObject var navigationRouter: NavigationRouter
    @StateObject private var viewModel = SettingsViewModel()
    @State private var showPremium = false
    @State private var showMembers = false
    
    var body: some View {
        NavigationStack {
            ZStack {
                themeManager.backgroundGradient
                    .ignoresSafeArea()
                
                ScrollView {
                    VStack(spacing: 16) {
                        premiumSection
                        appearanceSection
                        familySection
                        notificationsSection
                        aboutSection
                    }
                    .padding()
                }
            }
            .navigationTitle(L10n.Settings.title)
            .sheet(isPresented: $showPremium) {
                PremiumView()
                    .environmentObject(themeManager)
            }
            .sheet(isPresented: $showMembers) {
                MembersView()
                    .environmentObject(themeManager)
            }
        }
    }
    
    // MARK: - Premium Section
    private var premiumSection: some View {
        Button(action: { showPremium = true }) {
            GlassCard {
                HStack(spacing: 16) {
                    ZStack {
                        Circle()
                            .fill(themeManager.premiumGradient)
                            .frame(width: 50, height: 50)
                        
                        Image(systemName: viewModel.isPremium ? "crown.fill" : "star.fill")
                            .font(.title2)
                            .foregroundColor(.white)
                    }
                    
                    VStack(alignment: .leading, spacing: 4) {
                        Text(viewModel.isPremium ? L10n.Settings.premiumActivated : L10n.Settings.upgradePremium)
                            .font(.system(size: 18, weight: .semibold))
                            .foregroundColor(themeManager.textPrimaryColor)
                        
                        Text(viewModel.isPremium ? L10n.Settings.premiumThanks : L10n.Settings.premiumDesc)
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
        .buttonStyle(.plain)
    }
    
    // MARK: - Appearance Section
    private var appearanceSection: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text(L10n.Settings.appearance)
                .font(themeManager.headlineFont())
                .foregroundColor(themeManager.textPrimaryColor)
            
            GlassCard {
                VStack(spacing: 0) {
                    SettingsToggleRow(
                        icon: "moon.fill",
                        iconColor: .indigo,
                        title: L10n.Settings.darkMode,
                        isOn: $themeManager.isDarkMode
                    )
                    
                    Divider()
                        .padding(.leading, 56)
                    
                    SettingsToggleRow(
                        icon: "sparkles",
                        iconColor: .orange,
                        title: L10n.Settings.premiumUI,
                        isOn: $themeManager.isPremiumUI
                    )
                    .disabled(!viewModel.isPremium)
                    .opacity(viewModel.isPremium ? 1 : 0.5)
                }
            }
        }
    }
    
    // MARK: - Family Section
    private var familySection: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text(L10n.Settings.family)
                .font(themeManager.headlineFont())
                .foregroundColor(themeManager.textPrimaryColor)
            
            Button(action: { showMembers = true }) {
                GlassCard {
                    SettingsNavigationRow(
                        icon: "person.2.fill",
                        iconColor: .blue,
                        title: L10n.Settings.members,
                        subtitle: L10n.Settings.membersCount(viewModel.memberCount)
                    )
                }
            }
            .buttonStyle(.plain)
        }
    }
    
    // MARK: - Notifications Section
    private var notificationsSection: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text(L10n.Settings.notifications)
                .font(themeManager.headlineFont())
                .foregroundColor(themeManager.textPrimaryColor)
            
            GlassCard {
                VStack(spacing: 0) {
                    SettingsToggleRow(
                        icon: "bell.fill",
                        iconColor: .green,
                        title: L10n.Settings.medicineReminders,
                        isOn: $viewModel.medicineRemindersEnabled
                    )
                    
                    Divider()
                        .padding(.leading, 56)
                    
                    SettingsToggleRow(
                        icon: "exclamationmark.triangle.fill",
                        iconColor: .orange,
                        title: L10n.Settings.expiryAlerts,
                        isOn: $viewModel.expiryAlertsEnabled
                    )
                }
            }
        }
    }
    
    // MARK: - About Section
    private var aboutSection: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text(L10n.Settings.about)
                .font(themeManager.headlineFont())
                .foregroundColor(themeManager.textPrimaryColor)
            
            GlassCard {
                VStack(spacing: 0) {
                    Button(action: { viewModel.openAppStore() }) {
                        SettingsNavigationRow(
                            icon: "star.fill",
                            iconColor: .yellow,
                            title: L10n.Settings.rateApp,
                            subtitle: nil
                        )
                    }
                    .buttonStyle(.plain)
                    
                    Divider()
                        .padding(.leading, 56)
                    
                    Button(action: { viewModel.sendFeedback() }) {
                        SettingsNavigationRow(
                            icon: "envelope.fill",
                            iconColor: .blue,
                            title: L10n.Settings.contact,
                            subtitle: nil
                        )
                    }
                    .buttonStyle(.plain)
                    
                    Divider()
                        .padding(.leading, 56)
                    
                    Button(action: {
                        if let url = URL(string: "https://superkent.com/privacy") {
                            UIApplication.shared.open(url)
                        }
                    }) {
                        SettingsNavigationRow(
                            icon: "hand.raised.fill",
                            iconColor: .purple,
                            title: L10n.Settings.privacy,
                            subtitle: nil
                        )
                    }
                    .buttonStyle(.plain)
                    
                    Divider()
                        .padding(.leading, 56)
                    
                    SettingsInfoRow(
                        icon: "info.circle.fill",
                        iconColor: .gray,
                        title: L10n.Settings.version,
                        value: "\(viewModel.appVersion) (\(viewModel.buildNumber))"
                    )
                }
            }
        }
    }
}

// MARK: - Settings Row Components
struct SettingsToggleRow: View {
    @EnvironmentObject var themeManager: ThemeManager
    let icon: String
    let iconColor: Color
    let title: String
    @Binding var isOn: Bool
    
    var body: some View {
        HStack(spacing: 12) {
            Image(systemName: icon)
                .foregroundColor(iconColor)
                .frame(width: 32, height: 32)
                .background(iconColor.opacity(0.15))
                .cornerRadius(8)
            
            Text(title)
                .font(.system(size: 16))
                .foregroundColor(themeManager.textPrimaryColor)
            
            Spacer()
            
            Toggle("", isOn: $isOn)
                .tint(themeManager.primaryColor)
        }
        .padding(16)
    }
}

struct SettingsNavigationRow: View {
    @EnvironmentObject var themeManager: ThemeManager
    let icon: String
    let iconColor: Color
    let title: String
    let subtitle: String?
    
    var body: some View {
        HStack(spacing: 12) {
            Image(systemName: icon)
                .foregroundColor(iconColor)
                .frame(width: 32, height: 32)
                .background(iconColor.opacity(0.15))
                .cornerRadius(8)
            
            VStack(alignment: .leading, spacing: 2) {
                Text(title)
                    .font(.system(size: 16))
                    .foregroundColor(themeManager.textPrimaryColor)
                
                if let subtitle = subtitle {
                    Text(subtitle)
                        .font(.caption)
                        .foregroundColor(themeManager.textSecondaryColor)
                }
            }
            
            Spacer()
            
            Image(systemName: "chevron.right")
                .foregroundColor(themeManager.textSecondaryColor)
        }
        .padding(16)
    }
}

struct SettingsInfoRow: View {
    @EnvironmentObject var themeManager: ThemeManager
    let icon: String
    let iconColor: Color
    let title: String
    let value: String
    
    var body: some View {
        HStack(spacing: 12) {
            Image(systemName: icon)
                .foregroundColor(iconColor)
                .frame(width: 32, height: 32)
                .background(iconColor.opacity(0.15))
                .cornerRadius(8)
            
            Text(title)
                .font(.system(size: 16))
                .foregroundColor(themeManager.textPrimaryColor)
            
            Spacer()
            
            Text(value)
                .font(.system(size: 14))
                .foregroundColor(themeManager.textSecondaryColor)
        }
        .padding(16)
    }
}

#Preview {
    SettingsView()
        .environmentObject(ThemeManager())
        .environmentObject(NavigationRouter())
}
