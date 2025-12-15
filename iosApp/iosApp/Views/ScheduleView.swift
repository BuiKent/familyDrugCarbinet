import SwiftUI
import shared

struct ScheduleView: View {
    @EnvironmentObject var themeManager: ThemeManager
    @StateObject private var viewModel = ScheduleViewModel()
    @State private var selectedDate = Date()
    @State private var showAddSchedule = false
    
    var body: some View {
        NavigationStack {
            ZStack {
                themeManager.backgroundGradient
                    .ignoresSafeArea()
                
                ScrollView {
                    VStack(spacing: 20) {
                        // Date Selector
                        dateSelector
                        
                        // Today's Schedules
                        todaySchedulesSection
                        
                        // Upcoming Schedules
                        upcomingSection
                    }
                    .padding()
                }
            }
            .navigationTitle("Lịch uống thuốc")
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
                        action: { selectedDate = date }
                    )
                }
            }
        }
    }
    
    // MARK: - Today's Schedules
    private var todaySchedulesSection: some View {
        VStack(alignment: .leading, spacing: 12) {
            HStack {
                Text("Hôm nay")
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
                    title: "Không có lịch hôm nay",
                    message: "Tạo lịch uống thuốc để được nhắc nhở"
                )
            } else {
                ForEach(viewModel.todaySchedules, id: \.id) { schedule in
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
            Text("Sắp tới")
                .font(themeManager.headlineFont())
                .foregroundColor(themeManager.textPrimaryColor)
            
            ForEach(viewModel.upcomingSchedules, id: \.id) { schedule in
                ScheduleCard(
                    schedule: schedule,
                    onToggle: { viewModel.toggleSchedule(schedule) }
                )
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
    
    var body: some View {
        Button(action: action) {
            VStack(spacing: 4) {
                Text(dayFormatter.string(from: date))
                    .font(.system(size: 12, weight: .medium))
                    .foregroundColor(isSelected ? .white : themeManager.textSecondaryColor)
                
                Text(dateFormatter.string(from: date))
                    .font(.system(size: 18, weight: .bold))
                    .foregroundColor(isSelected ? .white : themeManager.textPrimaryColor)
            }
            .frame(width: 50, height: 60)
            .background(
                RoundedRectangle(cornerRadius: 12)
                    .fill(isSelected ? themeManager.primaryColor : themeManager.surfaceColor.opacity(0.8))
            )
        }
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
                        .foregroundColor(themeManager.primaryColor)
                }
                .frame(width: 60)
                
                // Medicine info
                VStack(alignment: .leading, spacing: 4) {
                    Text(schedule.medicineName)
                        .font(.system(size: 16, weight: .semibold))
                        .foregroundColor(themeManager.textPrimaryColor)
                    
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
                        .foregroundColor(schedule.isCompleted ? .green : themeManager.textSecondaryColor)
                }
            }
            .padding(16)
        }
    }
}

// MARK: - Helper Types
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
