import SwiftUI

struct AddScheduleView: View {
    @Environment(\.dismiss) var dismiss
    @EnvironmentObject var themeManager: ThemeManager
    @StateObject private var viewModel = AddScheduleViewModel()
    
    var body: some View {
        NavigationStack {
            ZStack {
                themeManager.backgroundGradient
                    .ignoresSafeArea()
                
                ScrollView {
                    VStack(spacing: 24) {
                        medicineSelector
                        dosageSection
                        frequencySection
                        durationSection
                        memberSelector
                    }
                    .padding()
                }
                
                if viewModel.isSaving {
                    Color.black.opacity(0.3)
                        .ignoresSafeArea()
                    LoadingView()
                }
            }
            .navigationTitle(L10n.AddSchedule.title)
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .navigationBarLeading) {
                    Button(L10n.cancel) { dismiss() }
                        .foregroundColor(themeManager.primaryColor)
                }
                
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button(L10n.save) {
                        Task {
                            if await viewModel.saveSchedule() {
                                dismiss()
                            }
                        }
                    }
                    .foregroundColor(themeManager.primaryColor)
                    .disabled(!viewModel.canSave)
                }
            }
        }
    }
    
    // MARK: - Medicine Selector
    private var medicineSelector: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text(L10n.AddSchedule.selectMedicine)
                .font(themeManager.headlineFont())
                .foregroundColor(themeManager.textPrimaryColor)
            
            ForEach(viewModel.availableMedicines) { medicine in
                Button(action: { viewModel.selectMedicine(medicine) }) {
                    GlassCard {
                        HStack(spacing: 12) {
                            ZStack {
                                Circle()
                                    .fill(themeManager.primaryColor.opacity(viewModel.selectedMedicineId == medicine.id ? 0.2 : 0.1))
                                    .frame(width: 44, height: 44)
                                
                                Image(systemName: "pills.fill")
                                    .foregroundColor(themeManager.primaryColor)
                            }
                            
                            VStack(alignment: .leading, spacing: 4) {
                                Text(medicine.name)
                                    .font(.system(size: 16, weight: .medium))
                                    .foregroundColor(themeManager.textPrimaryColor)
                                
                                Text(L10n.AddSchedule.remaining(medicine.quantity, medicine.unit))
                                    .font(.caption)
                                    .foregroundColor(themeManager.textSecondaryColor)
                            }
                            
                            Spacer()
                            
                            if viewModel.selectedMedicineId == medicine.id {
                                Image(systemName: "checkmark.circle.fill")
                                    .foregroundColor(themeManager.primaryColor)
                            }
                        }
                        .padding(16)
                    }
                }
                .buttonStyle(.plain)
            }
        }
    }
    
    // MARK: - Dosage Section
    private var dosageSection: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text(L10n.AddSchedule.dosage)
                .font(themeManager.headlineFont())
                .foregroundColor(themeManager.textPrimaryColor)
            
            GlassCard {
                HStack(spacing: 16) {
                    TextField("1", text: $viewModel.dosage)
                        .font(.system(size: 24, weight: .bold))
                        .foregroundColor(themeManager.textPrimaryColor)
                        .keyboardType(.decimalPad)
                        .multilineTextAlignment(.center)
                        .frame(width: 60)
                    
                    Text(viewModel.dosageUnit)
                        .font(.system(size: 16))
                        .foregroundColor(themeManager.textSecondaryColor)
                }
                .padding(16)
            }
        }
    }
    
    // MARK: - Frequency Section
    private var frequencySection: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text(L10n.AddSchedule.frequency)
                .font(themeManager.headlineFont())
                .foregroundColor(themeManager.textPrimaryColor)
            
            GlassCard {
                VStack(spacing: 16) {
                    HStack {
                        Text(L10n.AddSchedule.timesDay)
                            .foregroundColor(themeManager.textSecondaryColor)
                        
                        Spacer()
                        
                        Stepper("\(viewModel.timesPerDay)", value: $viewModel.timesPerDay, in: 1...6)
                            .labelsHidden()
                        
                        Text("\(viewModel.timesPerDay)")
                            .font(.system(size: 18, weight: .bold))
                            .foregroundColor(themeManager.textPrimaryColor)
                            .frame(width: 30)
                    }
                    
                    Divider()
                    
                    ForEach(0..<viewModel.timesPerDay, id: \.self) { index in
                        HStack {
                            Text(L10n.AddSchedule.time(index + 1))
                                .foregroundColor(themeManager.textSecondaryColor)
                            
                            Spacer()
                            
                            DatePicker("", selection: viewModel.reminderTimeBinding(for: index), displayedComponents: .hourAndMinute)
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
            Text(L10n.AddSchedule.duration)
                .font(themeManager.headlineFont())
                .foregroundColor(themeManager.textPrimaryColor)
            
            GlassCard {
                VStack(spacing: 16) {
                    Toggle(L10n.AddSchedule.ongoing, isOn: $viewModel.isOngoing)
                        .tint(themeManager.primaryColor)
                    
                    if !viewModel.isOngoing {
                        HStack {
                            TextField("7", text: $viewModel.durationDaysText)
                                .font(.system(size: 18, weight: .bold))
                                .foregroundColor(themeManager.textPrimaryColor)
                                .keyboardType(.numberPad)
                                .multilineTextAlignment(.center)
                                .frame(width: 60)
                            
                            Text(L10n.AddSchedule.days)
                                .foregroundColor(themeManager.textSecondaryColor)
                        }
                    }
                }
                .padding(16)
            }
        }
    }
    
    // MARK: - Member Selector
    private var memberSelector: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text(L10n.AddSchedule.forWho)
                .font(themeManager.headlineFont())
                .foregroundColor(themeManager.textPrimaryColor)
            
            ScrollView(.horizontal, showsIndicators: false) {
                HStack(spacing: 12) {
                    // Whole family option
                    Button(action: { viewModel.selectedMemberId = nil }) {
                        VStack(spacing: 8) {
                            ZStack {
                                Circle()
                                    .fill(viewModel.selectedMemberId == nil ? themeManager.primaryColor : themeManager.surfaceColor)
                                    .frame(width: 56, height: 56)
                                
                                Text("👨‍👩‍👧‍👦")
                                    .font(.title)
                            }
                            
                            Text(L10n.AddSchedule.wholeFamily)
                                .font(.caption)
                                .foregroundColor(viewModel.selectedMemberId == nil ? themeManager.primaryColor : themeManager.textSecondaryColor)
                        }
                    }
                    .buttonStyle(.plain)
                    
                    ForEach(viewModel.members) { member in
                        Button(action: { viewModel.selectedMemberId = member.id }) {
                            VStack(spacing: 8) {
                                ZStack {
                                    Circle()
                                        .fill(viewModel.selectedMemberId == member.id ? themeManager.primaryColor : themeManager.surfaceColor)
                                        .frame(width: 56, height: 56)
                                    
                                    Text(member.emoji)
                                        .font(.title)
                                }
                                
                                Text(member.name)
                                    .font(.caption)
                                    .foregroundColor(viewModel.selectedMemberId == member.id ? themeManager.primaryColor : themeManager.textSecondaryColor)
                            }
                        }
                        .buttonStyle(.plain)
                    }
                }
            }
        }
    }
}

#Preview {
    AddScheduleView()
        .environmentObject(ThemeManager())
}
