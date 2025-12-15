import SwiftUI

struct ScheduleView: View {
    @EnvironmentObject var themeManager: ThemeManager
    @EnvironmentObject var navigationRouter: NavigationRouter
    @StateObject private var viewModel = ScheduleViewModel()
    @State private var selectedDate = Date()
    @State private var showAddSchedule = false
    
    var body: some View {
        NavigationStack {
            ZStack {
                themeManager.backgroundGradient
                    .ignoresSafeArea()
                
                if viewModel.isLoading {
                    LoadingView()
                } else {
                    ScrollView {
                        VStack(spacing: 20) {
                            dateSelector
                            todaySchedulesSection
                            upcomingSection
                        }
                        .padding()
                    }
                }
            }
            .navigationTitle(L10n.Schedule.title)
            .toolbar {
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button(action: { showAddSchedule = true }) {
                        Image(systemName: "plus.circle.fill")
                            .font(.title2)
                            .foregroundColor(themeManager.primaryColor)
                    }
                }
            }
            .sheet(isPresented: $showAddSchedule) {
                AddScheduleView()
                    .environmentObject(themeManager)
            }
        }
    }
    
    // MARK: - Date Selector
    private var dateSelector: some View {
        ScrollView(.horizontal, showsIndicators: false) {
            HStack(spacing: 12) {
                ForEach(-3..<7, id: \.self) { offset in
                    let date = Calendar.current.date(byAdding: .day, value: offset, to: Date()) ?? Date()
                    DateChip(
                        date: date,
                        isSelected: Calendar.current.isDate(date, inSameDayAs: selectedDate),
                        action: { 
                            withAnimation {
                                selectedDate = date 
                            }
                        }
                    )
                }
            }
        }
    }
    
    // MARK: - Today's Schedules
    private var todaySchedulesSection: some View {
        VStack(alignment: .leading, spacing: 12) {
            HStack {
                Text(L10n.Schedule.today)
                    .font(themeManager.headlineFont())
                    .foregroundColor(themeManager.textPrimaryColor)
                
                Spacer()
                
                Text("\(viewModel.todayCompletedCount)/\(viewModel.todayTotalCount)")
                    .font(themeManager.captionFont())
                    .foregroundColor(themeManager.textSecondaryColor)
            }
            
            if viewModel.todaySchedules.isEmpty {
                EmptyStateView(
                    icon: "clock",
                    title: L10n.Schedule.noScheduleToday,
                    message: L10n.Schedule.noScheduleDesc,
                    action: { showAddSchedule = true },
                    actionLabel: L10n.Schedule.add
                )
            } else {
                ForEach(viewModel.todaySchedules) { schedule in
                    ScheduleCard(
                        schedule: schedule,
                        onToggle: { viewModel.toggleSchedule(schedule) }
                    )
                }
            }
        }
    }
    
    // MARK: - Upcoming Section
    private var upcomingSection: some View {
        VStack(alignment: .leading, spacing: 12) {
            if !viewModel.upcomingSchedules.isEmpty {
                Text(L10n.Schedule.upcoming)
                    .font(themeManager.headlineFont())
                    .foregroundColor(themeManager.textPrimaryColor)
                
                ForEach(viewModel.upcomingSchedules) { schedule in
                    ScheduleCard(
                        schedule: schedule,
                        onToggle: { viewModel.toggleSchedule(schedule) }
                    )
                }
            }
        }
    }
}

// MARK: - Date Chip
struct DateChip: View {
    @EnvironmentObject var themeManager: ThemeManager
    let date: Date
    let isSelected: Bool
    let action: () -> Void
    
    private var dayFormatter: DateFormatter {
        let formatter = DateFormatter()
        formatter.dateFormat = "EEE"
        formatter.locale = Locale(identifier: "vi_VN")
        return formatter
    }
    
    private var dateFormatter: DateFormatter {
        let formatter = DateFormatter()
        formatter.dateFormat = "d"
        return formatter
    }
    
    private var isToday: Bool {
        Calendar.current.isDateInToday(date)
    }
    
    var body: some View {
        Button(action: action) {
            VStack(spacing: 4) {
                Text(isToday ? "Hôm nay" : dayFormatter.string(from: date))
                    .font(.system(size: isToday ? 10 : 12, weight: .medium))
                    .foregroundColor(isSelected ? .white : themeManager.textSecondaryColor)
                
                Text(dateFormatter.string(from: date))
                    .font(.system(size: 18, weight: .bold))
                    .foregroundColor(isSelected ? .white : themeManager.textPrimaryColor)
            }
            .frame(width: isToday ? 60 : 50, height: 60)
            .background(
                RoundedRectangle(cornerRadius: 12)
                    .fill(isSelected ? themeManager.primaryColor : themeManager.surfaceColor.opacity(0.8))
            )
        }
        .buttonStyle(.plain)
    }
}

// MARK: - Schedule Card
struct ScheduleCard: View {
    @EnvironmentObject var themeManager: ThemeManager
    let schedule: ScheduleItem
    let onToggle: () -> Void
    
    var body: some View {
        GlassCard {
            HStack(spacing: 12) {
                // Time
                VStack {
                    Text(schedule.time)
                        .font(.system(size: 16, weight: .bold))
                        .foregroundColor(schedule.isCompleted ? themeManager.successColor : themeManager.primaryColor)
                }
                .frame(width: 60)
                
                // Medicine info
                VStack(alignment: .leading, spacing: 4) {
                    Text(schedule.medicineName)
                        .font(.system(size: 16, weight: .semibold))
                        .foregroundColor(themeManager.textPrimaryColor)
                        .strikethrough(schedule.isCompleted, color: themeManager.textSecondaryColor)
                    
                    Text("\(schedule.dosage) \(schedule.dosageUnit)")
                        .font(themeManager.captionFont())
                        .foregroundColor(themeManager.textSecondaryColor)
                    
                    if let memberName = schedule.memberName {
                        HStack(spacing: 4) {
                            Image(systemName: "person.fill")
                                .font(.caption)
                            Text(memberName)
                        }
                        .font(.caption)
                        .foregroundColor(themeManager.textSecondaryColor)
                    }
                }
                
                Spacer()
                
                // Toggle button
                Button(action: onToggle) {
                    Image(systemName: schedule.isCompleted ? "checkmark.circle.fill" : "circle")
                        .font(.title2)
                        .foregroundColor(schedule.isCompleted ? themeManager.successColor : themeManager.textSecondaryColor)
                }
                .buttonStyle(.plain)
            }
            .padding(16)
        }
        .opacity(schedule.isCompleted ? 0.7 : 1.0)
    }
}

// MARK: - Schedule Item Model
struct ScheduleItem: Identifiable {
    let id: Int64
    let medicineName: String
    let dosage: String
    let dosageUnit: String
    let time: String
    let memberName: String?
    var isCompleted: Bool
}

#Preview {
    ScheduleView()
        .environmentObject(ThemeManager())
        .environmentObject(NavigationRouter())
}
