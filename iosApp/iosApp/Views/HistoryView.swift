import SwiftUI

struct HistoryView: View {
    @EnvironmentObject var themeManager: ThemeManager
    @StateObject private var viewModel = HistoryViewModel()
    @State private var selectedTab = 0
    
    private let tabs = [
        (icon: "clock.badge.exclamationmark", title: "Sắp hết hạn"),
        (icon: "xmark.circle", title: "Đã hết hạn"),
        (icon: "chart.bar", title: "Hay dùng"),
        (icon: "clock.arrow.circlepath", title: "Gần đây")
    ]
    
    var body: some View {
        NavigationStack {
            ZStack {
                themeManager.backgroundGradient
                    .ignoresSafeArea()
                
                VStack(spacing: 16) {
                    tabSelector
                    
                    TabView(selection: $selectedTab) {
                        expiringTab.tag(0)
                        expiredTab.tag(1)
                        topUsedTab.tag(2)
                        recentTab.tag(3)
                    }
                    .tabViewStyle(.page(indexDisplayMode: .never))
                }
                .padding(.top)
            }
            .navigationTitle(L10n.History.title)
        }
    }
    
    // MARK: - Tab Selector
    private var tabSelector: some View {
        ScrollView(.horizontal, showsIndicators: false) {
            HStack(spacing: 12) {
                ForEach(0..<tabs.count, id: \.self) { index in
                    Button(action: { 
                        withAnimation { selectedTab = index }
                    }) {
                        HStack(spacing: 6) {
                            Image(systemName: tabs[index].icon)
                            Text(tabs[index].title)
                        }
                        .font(themeManager.captionFont())
                        .foregroundColor(selectedTab == index ? .white : themeManager.textPrimaryColor)
                        .padding(.horizontal, 16)
                        .padding(.vertical, 10)
                        .background(
                            Capsule()
                                .fill(selectedTab == index ? themeManager.primaryColor : themeManager.surfaceColor)
                        )
                    }
                    .buttonStyle(.plain)
                }
            }
            .padding(.horizontal)
        }
    }
    
    // MARK: - Expiring Tab
    private var expiringTab: some View {
        ScrollView {
            if viewModel.expiringMedicines.isEmpty {
                EmptyStateView(
                    icon: "checkmark.circle",
                    title: L10n.History.noExpiring,
                    message: L10n.History.noExpiringDesc
                )
            } else {
                LazyVStack(spacing: 12) {
                    ForEach(viewModel.expiringMedicines) { medicine in
                        ExpiryCard(medicine: medicine, isExpired: false)
                    }
                }
                .padding()
            }
        }
    }
    
    // MARK: - Expired Tab
    private var expiredTab: some View {
        ScrollView {
            if viewModel.expiredMedicines.isEmpty {
                EmptyStateView(
                    icon: "checkmark.circle",
                    title: L10n.History.noExpired,
                    message: L10n.History.noExpiredDesc
                )
            } else {
                LazyVStack(spacing: 12) {
                    ForEach(viewModel.expiredMedicines) { medicine in
                        ExpiryCard(medicine: medicine, isExpired: true)
                    }
                }
                .padding()
            }
        }
    }
    
    // MARK: - Top Used Tab
    private var topUsedTab: some View {
        ScrollView {
            if viewModel.topUsedMedicines.isEmpty {
                EmptyStateView(
                    icon: "chart.bar",
                    title: L10n.History.noData,
                    message: L10n.History.noDataDesc
                )
            } else {
                LazyVStack(spacing: 12) {
                    ForEach(viewModel.topUsedMedicines) { medicine in
                        UsageCard(medicine: medicine)
                    }
                }
                .padding()
            }
        }
    }
    
    // MARK: - Recent Tab
    private var recentTab: some View {
        ScrollView {
            if viewModel.recentActions.isEmpty {
                EmptyStateView(
                    icon: "clock.arrow.circlepath",
                    title: L10n.History.noActivity,
                    message: L10n.History.noActivityDesc
                )
            } else {
                LazyVStack(spacing: 12) {
                    ForEach(viewModel.recentActions) { action in
                        RecentActionCard(action: action)
                    }
                }
                .padding()
            }
        }
    }
}

// MARK: - Expiry Card
struct ExpiryCard: View {
    @EnvironmentObject var themeManager: ThemeManager
    let medicine: MedicineExpiry
    let isExpired: Bool
    
    var body: some View {
        GlassCard {
            HStack(spacing: 12) {
                // Warning icon
                ZStack {
                    Circle()
                        .fill((isExpired ? themeManager.errorColor : themeManager.warningColor).opacity(0.15))
                        .frame(width: 44, height: 44)
                    
                    Image(systemName: isExpired ? "xmark.circle" : "clock.badge.exclamationmark")
                        .foregroundColor(isExpired ? themeManager.errorColor : themeManager.warningColor)
                }
                
                VStack(alignment: .leading, spacing: 4) {
                    Text(medicine.name)
                        .font(.system(size: 16, weight: .semibold))
                        .foregroundColor(themeManager.textPrimaryColor)
                    
                    Text(medicine.expiryText)
                        .font(themeManager.captionFont())
                        .foregroundColor(themeManager.textSecondaryColor)
                }
                
                Spacer()
                
                Text(medicine.daysText)
                    .font(.system(size: 14, weight: .bold))
                    .foregroundColor(isExpired ? themeManager.errorColor : themeManager.warningColor)
            }
            .padding(16)
        }
    }
}

// MARK: - Usage Card
struct UsageCard: View {
    @EnvironmentObject var themeManager: ThemeManager
    let medicine: MedicineUsage
    
    var body: some View {
        GlassCard {
            HStack(spacing: 12) {
                // Rank
                ZStack {
                    Circle()
                        .fill(rankColor.opacity(0.15))
                        .frame(width: 44, height: 44)
                    
                    Text("#\(medicine.rank)")
                        .font(.system(size: 16, weight: .bold))
                        .foregroundColor(rankColor)
                }
                
                VStack(alignment: .leading, spacing: 4) {
                    Text(medicine.name)
                        .font(.system(size: 16, weight: .semibold))
                        .foregroundColor(themeManager.textPrimaryColor)
                    
                    Text(L10n.History.usedTimes(medicine.usageCount))
                        .font(themeManager.captionFont())
                        .foregroundColor(themeManager.textSecondaryColor)
                }
                
                Spacer()
                
                // Progress bar
                GeometryReader { geometry in
                    ZStack(alignment: .leading) {
                        RoundedRectangle(cornerRadius: 4)
                            .fill(themeManager.surfaceColor)
                            .frame(height: 8)
                        
                        RoundedRectangle(cornerRadius: 4)
                            .fill(rankColor)
                            .frame(width: geometry.size.width * medicine.usagePercentage, height: 8)
                    }
                }
                .frame(width: 80, height: 8)
            }
            .padding(16)
        }
    }
    
    private var rankColor: Color {
        switch medicine.rank {
        case 1: return .yellow
        case 2: return .gray
        case 3: return .orange
        default: return themeManager.primaryColor
        }
    }
}

// MARK: - Recent Action Card
struct RecentActionCard: View {
    @EnvironmentObject var themeManager: ThemeManager
    let action: RecentAction
    
    var body: some View {
        GlassCard {
            HStack(spacing: 12) {
                Image(systemName: action.icon)
                    .font(.title3)
                    .foregroundColor(themeManager.primaryColor)
                    .frame(width: 44, height: 44)
                    .background(
                        Circle()
                            .fill(themeManager.primaryColor.opacity(0.15))
                    )
                
                VStack(alignment: .leading, spacing: 4) {
                    Text(action.title)
                        .font(.system(size: 16, weight: .semibold))
                        .foregroundColor(themeManager.textPrimaryColor)
                    
                    Text(action.subtitle)
                        .font(themeManager.captionFont())
                        .foregroundColor(themeManager.textSecondaryColor)
                }
                
                Spacer()
                
                Text(action.timeAgo)
                    .font(.caption)
                    .foregroundColor(themeManager.textSecondaryColor)
            }
            .padding(16)
        }
    }
}

// MARK: - Models
struct MedicineExpiry: Identifiable {
    let id: Int64
    let name: String
    let expiryText: String
    let daysText: String
}

struct MedicineUsage: Identifiable {
    let id: Int64
    let name: String
    let rank: Int
    let usageCount: Int
    let usagePercentage: Double
}

struct RecentAction: Identifiable {
    let id: Int64
    let icon: String
    let title: String
    let subtitle: String
    let timeAgo: String
}

#Preview {
    HistoryView()
        .environmentObject(ThemeManager())
}
