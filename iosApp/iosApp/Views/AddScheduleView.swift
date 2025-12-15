import SwiftUI

struct AddScheduleView: View {
    @EnvironmentObject var themeManager: ThemeManager
    @Environment(\.dismiss) var dismiss
    @StateObject private var viewModel = AddScheduleViewModel()
    
    var body: some View {
        NavigationStack {
            ZStack {
                themeManager.backgroundGradient
                    .ignoresSafeArea()
                
                ScrollView {
                    VStack(spacing: 20) {
                        // Medicine selection
                        medicineSection
                        
                        // Dosage
                        dosageSection
                        
                        // Frequency
                        frequencySection
                        
                        // Duration
                        durationSection
                        
                        // Member
                        memberSection
                    }
                    .padding()
                }
            }
            .navigationTitle("Tạo lịch uống")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .navigationBarLeading) {
                    Button("Hủy") { dismiss() }
                }
                
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button("Lưu") {
                        viewModel.saveSchedule()
                        dismiss()
                    }
                    .disabled(!viewModel.canSave)
                }
            }
        }
    }
    
    // MARK: - Medicine Section
    private var medicineSection: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text("Chọn thuốc")
                .font(themeManager.headlineFont())
                .foregroundColor(themeManager.textPrimaryColor)
            
            GlassCard {
                VStack(spacing: 12) {
                    ForEach(viewModel.availableMedicines, id: \.id) { medicine in
                        Button(action: { viewModel.selectMedicine(medicine) }) {
                            HStack {
                                VStack(alignment: .leading, spacing: 4) {
                                    Text(medicine.name)
                                        .font(.system(size: 16, weight: .medium))
                                        .foregroundColor(themeManager.textPrimaryColor)
                                    
                                    Text("Còn \(medicine.quantity) \(medicine.unit)")
                                        .font(themeManager.captionFont())
                                        .foregroundColor(themeManager.textSecondaryColor)
                                }
                                
                                Spacer()
                                
                                if viewModel.selectedMedicineId == medicine.id {
                                    Image(systemName: "checkmark.circle.fill")
                                        .foregroundColor(themeManager.primaryColor)
                                }
                            }
                            .padding(12)
                            .background(
                                RoundedRectangle(cornerRadius: 8)
                                    .fill(viewModel.selectedMedicineId == medicine.id ? themeManager.primaryColor.opacity(0.1) : Color.clear)
                            )
                        }
                    }
                }
                .padding(8)
            }
        }
    }
    
    // MARK: - Dosage Section
    private var dosageSection: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text("Liều lượng")
                .font(themeManager.headlineFont())
                .foregroundColor(themeManager.textPrimaryColor)
            
            GlassCard {
                HStack {
                    TextField("1", text: $viewModel.dosage)
                        .keyboardType(.decimalPad)
                        .multilineTextAlignment(.center)
                        .font(.system(size: 24, weight: .bold))
                        .foregroundColor(themeManager.textPrimaryColor)
                        .frame(width: 60)
                    
                    Picker("Đơn vị", selection: $viewModel.dosageUnit) {
                        Text("viên").tag("viên")
                        Text("ml").tag("ml")
                        Text("gói").tag("gói")
                        Text("ống").tag("ống")
                    }
                    .pickerStyle(.segmented)
                }
                .padding(16)
            }
        }
    }
    
    // MARK: - Frequency Section
    private var frequencySection: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text("Tần suất")
                .font(themeManager.headlineFont())
                .foregroundColor(themeManager.textPrimaryColor)
            
            GlassCard {
                VStack(spacing: 12) {
                    // Times per day
                    HStack {
                        Text("Số lần/ngày")
                            .foregroundColor(themeManager.textPrimaryColor)
                        
                        Spacer()
                        
                        Picker("", selection: $viewModel.timesPerDay) {
                            ForEach(1..<5, id: \.self) { i in
                                Text("\(i) lần").tag(i)
                            }
                        }
                        .pickerStyle(.menu)
                    }
                    
                    Divider()
                    
                    // Time pickers
                    ForEach(0..<viewModel.timesPerDay, id: \.self) { index in
                        HStack {
                            Text("Lần \(index + 1)")
                                .foregroundColor(themeManager.textSecondaryColor)
                            
                            Spacer()
                            
                            DatePicker(
                                "",
                                selection: viewModel.reminderTimeBinding(for: index),
                                displayedComponents: .hourAndMinute
                            )
                            .labelsHidden()
                        }
                    }
                }
                .padding(16)
            }
        }
    }
    
    // MARK: - Duration Section
    private var durationSection: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text("Thời gian")
                .font(themeManager.headlineFont())
                .foregroundColor(themeManager.textPrimaryColor)
            
            GlassCard {
                VStack(spacing: 12) {
                    // Duration type
                    Picker("", selection: $viewModel.isOngoing) {
                        Text("Có thời hạn").tag(false)
                        Text("Liên tục").tag(true)
                    }
                    .pickerStyle(.segmented)
                    
                    if !viewModel.isOngoing {
                        HStack {
                            Text("Số ngày")
                                .foregroundColor(themeManager.textSecondaryColor)
                            
                            Spacer()
                            
                            TextField("7", text: $viewModel.durationDaysText)
                                .keyboardType(.numberPad)
                                .multilineTextAlignment(.center)
                                .frame(width: 60)
                                .padding(8)
                                .background(themeManager.surfaceColor)
                                .cornerRadius(8)
                            
                            Text("ngày")
                                .foregroundColor(themeManager.textSecondaryColor)
                        }
                    }
                }
                .padding(16)
            }
        }
    }
    
    // MARK: - Member Section
    private var memberSection: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text("Cho ai?")
                .font(themeManager.headlineFont())
                .foregroundColor(themeManager.textPrimaryColor)
            
            ScrollView(.horizontal, showsIndicators: false) {
                HStack(spacing: 12) {
                    // All family
                    MemberChip(
                        name: "Cả nhà",
                        emoji: "👨‍👩‍👧‍👦",
                        isSelected: viewModel.selectedMemberId == nil,
                        action: { viewModel.selectedMemberId = nil }
                    )
                    
                    ForEach(viewModel.members, id: \.id) { member in
                        MemberChip(
                            name: member.name,
                            emoji: member.emoji,
                            isSelected: viewModel.selectedMemberId == member.id,
                            action: { viewModel.selectedMemberId = member.id }
                        )
                    }
                }
            }
        }
    }
}

// MARK: - Member Chip
struct MemberChip: View {
    @EnvironmentObject var themeManager: ThemeManager
    let name: String
    let emoji: String
    let isSelected: Bool
    let action: () -> Void
    
    var body: some View {
        Button(action: action) {
            HStack(spacing: 6) {
                Text(emoji)
                Text(name)
            }
            .font(.system(size: 14, weight: .medium))
            .foregroundColor(isSelected ? .white : themeManager.textPrimaryColor)
            .padding(.horizontal, 16)
            .padding(.vertical, 10)
            .background(
                Capsule()
                    .fill(isSelected ? themeManager.primaryColor : themeManager.surfaceColor.opacity(0.8))
            )
        }
    }
}

// MARK: - Helper Types
struct MedicineOption: Identifiable {
    let id: Int64
    let name: String
    let quantity: Int
    let unit: String
}

struct MemberOption: Identifiable {
    let id: Int64
    let name: String
    let emoji: String
}

#Preview {
    AddScheduleView()
        .environmentObject(ThemeManager())
}
