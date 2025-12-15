import SwiftUI

struct HistoryView: View {
    @EnvironmentObject var themeManager: ThemeManager
    @StateObject private var viewModel = HistoryViewModel()
    @State private var selectedTab: HistoryTab = .expiring
    
    enum HistoryTab: String, CaseIterable {
        case expiring = "Sắp hết hạn"
        case expired = "Đã hết hạn"
        case topUsed = "Hay dùng"
        case recent = "Gần đây"
    }
    
    var body: some View {
        NavigationStack {
            ZStack {
                themeManager.backgroundGradient
                    .ignoresSafeArea()
                
                VStack(spacing: 16) {
                    // Tab Selector
                    tabSelector
                    
                    // Content
                    contentSection
                }
                .padding()
            }
            .navigationTitle("Thống kê")
        }
    }
    
    // MARK: - Tab Selector
    private var tabSelector: some View {
        ScrollView(.horizontal, showsIndicators: false) {
            HStack(spacing: 12) {
                ForEach(HistoryTab.allCases, id: \.self) { tab in
                    Button(action: { selectedTab = tab }) {
                        Text(tab.rawValue)
                            .font(themeManager.captionFont())
                            .foregroundColor(selectedTab == tab ? .white : themeManager.textPrimaryColor)
                            .padding(.horizontal, 16)
                            .padding(.vertical, 10)
                            .background(
                                Capsule()
                                    .fill(selectedTab == tab ? themeManager.primaryColor : themeManager.surfaceColor.opacity(0.8))
                            )
                    }
                }
            }
        }
    }
    
    // MARK: - Content Section
    private var contentSection: some View {
        ScrollView {
            switch selectedTab {
            case .expiring:
                expiringSection
            case .expired:
                expiredSection
            case .topUsed:
                topUsedSection
            case .recent:
                recentSection
            }
        }
    }
    
    // MARK: - Expiring Section
    private var expiringSection: some View {
        VStack(spacing: 12) {
            if viewModel.expiringMedicines.isEmpty {
                EmptyStateView(
                    icon: "checkmark.seal",
                    title: "Tuyệt vời!",
                    message: "Không có thuốc nào sắp hết hạn"
                )
            } else {
                ForEach(viewModel.expiringMedicines, id: \.id) { medicine in
                    ExpiryCard(medicine: medicine, type: .expiring)
                }
            }
        }
    }
    
    // MARK: - Expired Section
    private var expiredSection: some View {
        VStack(spacing: 12) {
            if viewModel.expiredMedicines.isEmpty {
                EmptyStateView(
                    icon: "checkmark.seal",
                    title: "Tuyệt vời!",
                    message: "Không có thuốc nào hết hạn"
                )
            } else {
                ForEach(viewModel.expiredMedicines, id: \.id) { medicine in
                    ExpiryCard(medicine: medicine, type: .expired)
                }
            }
        }
    }
    
    // MARK: - Top Used Section
    private var topUsedSection: some View {
        VStack(spacing: 12) {
            if viewModel.topUsedMedicines.isEmpty {
                EmptyStateView(
                    icon: "chart.bar",
                    title: "Chưa có dữ liệu",
                    message: "Bắt đầu dùng thuốc để xem thống kê"
                )
            } else {
                ForEach(viewModel.topUsedMedicines, id: \.id) { medicine in
                    UsageCard(medicine: medicine)
                }
            }
        }
    }
    
    // MARK: - Recent Section
    private var recentSection: some View {
        VStack(spacing: 12) {
            if viewModel.recentActions.isEmpty {
                EmptyStateView(
                    icon: "clock",
                    title: "Chưa có hoạt động",
                    message: "Các hoạt động gần đây sẽ hiển thị ở đây"
                )
            } else {
                ForEach(viewModel.recentActions, id: \.id) { action in
                    ActionCard(action: action)
                }
            }
        }
    }
}

// MARK: - Expiry Card
struct ExpiryCard: View {
    @EnvironmentObject var themeManager: ThemeManager
    let medicine: MedicineExpiry
    let type: ExpiryType
    
    enum ExpiryType {
        case expiring, expired
    }
    
    var body: some View {
        GlassCard {
            HStack(spacing: 12) {
                // Icon
                ZStack {
                    Circle()
                        .fill(type == .expired ? Color.red.opacity(0.2) : Color.orange.opacity(0.2))
                        .frame(width: 44, height: 44)
                    
                    Image(systemName: type == .expired ? "exclamationmark.triangle.fill" : "clock.badge.exclamationmark")
                        .foregroundColor(type == .expired ? .red : .orange)
                }
                
                // Info
                VStack(alignment: .leading, spacing: 4) {
                    Text(medicine.name)
                        .font(.system(size: 16, weight: .semibold))
                        .foregroundColor(themeManager.textPrimaryColor)
                    
                    Text(medicine.expiryText)
                        .font(themeManager.captionFont())
                        .foregroundColor(type == .expired ? .red : .orange)
                }
                
                Spacer()
                
                // Days badge
                Text(medicine.daysText)
                    .font(.system(size: 12, weight: .bold))
                    .foregroundColor(.white)
                    .padding(.horizontal, 10)
                    .padding(.vertical, 6)
                    .background(
                        Capsule()
                            .fill(type == .expired ? Color.red : Color.orange)
                    )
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
                Text("#\(medicine.rank)")
                    .font(.system(size: 20, weight: .bold))
                    .foregroundColor(themeManager.primaryColor)
                    .frame(width: 40)
                
                // Info
                VStack(alignment: .leading, spacing: 4) {
                    Text(medicine.name)
                        .font(.system(size: 16, weight: .semibold))
                        .foregroundColor(themeManager.textPrimaryColor)
                    
                    Text("Dùng \(medicine.usageCount) lần")
                        .font(themeManager.captionFont())
                        .foregroundColor(themeManager.textSecondaryColor)
                }
                
                Spacer()
                
                // Usage bar
                GeometryReader { geo in
                    RoundedRectangle(cornerRadius: 4)
                        .fill(themeManager.primaryColor.opacity(0.2))
                        .overlay(
                            HStack {
                                RoundedRectangle(cornerRadius: 4)
                                    .fill(themeManager.primaryColor)
                                    .frame(width: geo.size.width * CGFloat(medicine.usagePercentage))
                                Spacer(minLength: 0)
                            }
                        )
                }
                .frame(width: 60, height: 8)
            }
            .padding(16)
        }
    }
}

// MARK: - Action Card
struct ActionCard: View {
    @EnvironmentObject var themeManager: ThemeManager
    let action: RecentAction
    
    var body: some View {
        GlassCard {
            HStack(spacing: 12) {
                // Icon
                Image(systemName: action.icon)
                    .font(.title2)
                    .foregroundColor(themeManager.primaryColor)
                    .frame(width: 40)
                
                // Info
                VStack(alignment: .leading, spacing: 4) {
                    Text(action.title)
                        .font(.system(size: 16, weight: .semibold))
                        .foregroundColor(themeManager.textPrimaryColor)
                    
                    Text(action.subtitle)
                        .font(themeManager.captionFont())
                        .foregroundColor(themeManager.textSecondaryColor)
                }
                
                Spacer()
                
                // Time
                Text(action.timeAgo)
                    .font(.caption)
                    .foregroundColor(themeManager.textSecondaryColor)
            }
            .padding(16)
        }
    }
}

// MARK: - Helper Types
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
        .environmentObject(NavigationRouter())
}
