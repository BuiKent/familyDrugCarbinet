//
//  MedicineDetailView.swift
//  FamilyDrugCabinet
//
//  Medicine detail screen showing comprehensive medicine information.
//  Based on Android MedicineDetailScreen.kt
//

import SwiftUI

struct MedicineDetailView: View {
    let inventoryId: Int64
    @EnvironmentObject var themeManager: ThemeManager
    @StateObject private var viewModel = MedicineDetailViewModel()
    @Environment(\.dismiss) var dismiss
    
    @State private var showTakeDoseSheet = false
    @State private var showAddStockSheet = false
    
    var body: some View {
        NavigationView {
            ZStack {
                // Background
                themeManager.backgroundGradient
                    .ignoresSafeArea()
                
                if viewModel.isLoading {
                    LoadingView()
                } else if viewModel.notFound {
                    EmptyStateView(
                        icon: "pills",
                        title: "Không tìm thấy thuốc",
                        message: "Thuốc này có thể đã bị xóa"
                    )
                } else {
                    ScrollView {
                        VStack(spacing: 16) {
                            // Header
                            medicineHeader
                            
                            // Inventory Section
                            inventorySection
                            
                            // Drug Info Section
                            if viewModel.activeIngredient != nil {
                                drugInfoSection
                            }
                            
                            // Safety Warnings Section
                            if !viewModel.safetyWarnings.isEmpty {
                                safetyWarningsSection
                            }
                            
                            // Drug Interactions Section
                            if !viewModel.drugInteractions.isEmpty {
                                drugInteractionsSection
                            }
                            
                            // Notes Section
                            if let notes = viewModel.notes, !notes.isEmpty {
                                notesSection(notes)
                            }
                        }
                        .padding()
                        .padding(.bottom, 40)
                    }
                }
            }
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .navigationBarLeading) {
                    Button(action: { dismiss() }) {
                        Image(systemName: "chevron.left")
                    }
                }
                
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button(action: { /* Edit */ }) {
                        Image(systemName: "pencil")
                    }
                }
            }
        }
        .onAppear {
            viewModel.loadMedicine(inventoryId)
        }
        .sheet(isPresented: $showTakeDoseSheet) {
            TakeDoseSheet(
                medicineName: viewModel.name,
                currentQuantity: viewModel.quantity,
                unit: viewModel.unit,
                members: viewModel.members,
                onConfirm: { amount, memberId, notes in
                    viewModel.logUsageDose(amount: amount, memberId: memberId, notes: notes)
                    showTakeDoseSheet = false
                }
            )
        }
        .sheet(isPresented: $showAddStockSheet) {
            AddStockSheet(
                medicineName: viewModel.name,
                currentQuantity: viewModel.quantity,
                unit: viewModel.unit,
                onConfirm: { amount in
                    viewModel.addStock(amount: amount)
                    showAddStockSheet = false
                }
            )
        }
    }
    
    // MARK: - Medicine Header
    private var medicineHeader: some View {
        VStack(spacing: 16) {
            // Medicine Icon
            ZStack {
                RoundedRectangle(cornerRadius: 24)
                    .fill(
                        LinearGradient(
                            colors: [viewModel.groupColor.opacity(0.3), viewModel.groupColor.opacity(0.15)],
                            startPoint: .top,
                            endPoint: .bottom
                        )
                    )
                    .frame(width: 120, height: 120)
                
                Image(systemName: "pills.fill")
                    .font(.system(size: 56))
                    .foregroundColor(viewModel.groupColor)
            }
            
            // Name
            Text(viewModel.name)
                .font(.title2)
                .fontWeight(.bold)
                .foregroundColor(themeManager.textPrimaryColor)
                .multilineTextAlignment(.center)
            
            // Brand Name
            if let brandName = viewModel.brandName {
                Text(brandName)
                    .font(.subheadline)
                    .foregroundColor(themeManager.textSecondaryColor)
            }
            
            // Tags
            HStack(spacing: 8) {
                TagChip(text: viewModel.form, color: viewModel.groupColor)
                
                if let strength = viewModel.strength {
                    TagChip(text: strength, color: viewModel.groupColor)
                }
                
                if viewModel.isPrescription {
                    TagChip(text: "Kê đơn", color: .red)
                }
                
                if viewModel.isForChildren {
                    TagChip(text: "Trẻ em", color: .cyan)
                }
            }
            
            // Group Label
            Text(viewModel.groupLabel)
                .font(.caption)
                .foregroundColor(viewModel.groupColor)
        }
    }
    
    // MARK: - Inventory Section
    private var inventorySection: some View {
        SectionCard(title: "Tồn kho", icon: "shippingbox.fill", iconColor: themeManager.primaryColor) {
            VStack(spacing: 12) {
                HStack {
                    // Quantity
                    VStack(alignment: .leading) {
                        Text("Số lượng")
                            .font(.caption)
                            .foregroundColor(themeManager.textSecondaryColor)
                        Text("\(Int(viewModel.quantity)) \(viewModel.unit)")
                            .font(.title2)
                            .fontWeight(.bold)
                            .foregroundColor(themeManager.textPrimaryColor)
                    }
                    
                    Spacer()
                    
                    // Expiry
                    VStack(alignment: .trailing) {
                        Text("Hạn dùng")
                            .font(.caption)
                            .foregroundColor(themeManager.textSecondaryColor)
                        HStack(spacing: 6) {
                            Circle()
                                .fill(viewModel.expiryStatusColor)
                                .frame(width: 8, height: 8)
                            Text(viewModel.expiryDisplay)
                                .font(.body)
                                .fontWeight(.medium)
                                .foregroundColor(viewModel.expiryStatusColor)
                        }
                    }
                }
                
                // Location
                if let location = viewModel.locationNote {
                    HStack {
                        Image(systemName: "location.fill")
                            .font(.caption)
                            .foregroundColor(themeManager.textSecondaryColor)
                        Text(location)
                            .font(.subheadline)
                            .foregroundColor(themeManager.textSecondaryColor)
                        Spacer()
                    }
                }
                
                // Action Buttons
                HStack(spacing: 12) {
                    Button(action: { showTakeDoseSheet = true }) {
                        HStack {
                            Image(systemName: "minus.circle")
                            Text("Sử dụng")
                        }
                        .font(.subheadline)
                        .fontWeight(.medium)
                        .foregroundColor(.white)
                        .frame(maxWidth: .infinity)
                        .padding(.vertical, 12)
                        .background(viewModel.groupColor)
                        .cornerRadius(12)
                    }
                    
                    Button(action: { showAddStockSheet = true }) {
                        HStack {
                            Image(systemName: "plus.circle")
                            Text("Thêm")
                        }
                        .font(.subheadline)
                        .fontWeight(.medium)
                        .foregroundColor(themeManager.textPrimaryColor)
                        .frame(maxWidth: .infinity)
                        .padding(.vertical, 12)
                        .background(
                            RoundedRectangle(cornerRadius: 12)
                                .stroke(themeManager.textSecondaryColor.opacity(0.3), lineWidth: 1)
                        )
                    }
                }
            }
        }
    }
    
    // MARK: - Drug Info Section
    private var drugInfoSection: some View {
        SectionCard(title: "Thông tin thuốc", icon: "info.circle.fill", iconColor: .blue) {
            VStack(alignment: .leading, spacing: 12) {
                if let ingredient = viewModel.activeIngredient {
                    InfoRow(label: "Hoạt chất", value: ingredient)
                }
                if let therapeutic = viewModel.therapeuticClass {
                    InfoRow(label: "Nhóm điều trị", value: therapeutic)
                }
                if let indications = viewModel.indicationsSummary {
                    InfoRow(label: "Chỉ định", value: indications)
                }
                
                Button(action: { /* Navigate to drug reference */ }) {
                    HStack {
                        Text("Xem đầy đủ")
                        Image(systemName: "chevron.right")
                    }
                    .font(.subheadline)
                    .foregroundColor(themeManager.primaryColor)
                }
                .frame(maxWidth: .infinity, alignment: .trailing)
            }
        }
    }
    
    // MARK: - Safety Warnings Section
    private var safetyWarningsSection: some View {
        let hasHighSeverity = viewModel.safetyWarnings.contains { $0.severity == .high }
        
        return SectionCard(
            title: "Cảnh báo an toàn",
            icon: "exclamationmark.triangle.fill",
            iconColor: hasHighSeverity ? .red : .orange
        ) {
            VStack(spacing: 8) {
                ForEach(viewModel.safetyWarnings) { warning in
                    WarningRow(warning: warning)
                }
            }
        }
    }
    
    // MARK: - Drug Interactions Section
    private var drugInteractionsSection: some View {
        let hasHighSeverity = viewModel.drugInteractions.contains { $0.severity == .high || $0.severity == .critical }
        
        return SectionCard(
            title: "Tương tác thuốc",
            icon: "exclamationmark.triangle.fill",
            iconColor: hasHighSeverity ? .red : .orange
        ) {
            VStack(spacing: 8) {
                ForEach(viewModel.drugInteractions) { interaction in
                    InteractionRow(interaction: interaction, currentDrug: viewModel.activeIngredient ?? viewModel.name)
                }
            }
        }
    }
    
    // MARK: - Notes Section
    private func notesSection(_ notes: String) -> some View {
        SectionCard(title: "Ghi chú", icon: "note.text", iconColor: themeManager.primaryColor) {
            Text(notes)
                .font(.body)
                .foregroundColor(themeManager.textSecondaryColor)
        }
    }
}

// MARK: - Supporting Views

struct TagChip: View {
    let text: String
    let color: Color
    
    var body: some View {
        Text(text)
            .font(.caption)
            .fontWeight(.medium)
            .foregroundColor(color)
            .padding(.horizontal, 8)
            .padding(.vertical, 4)
            .background(
                RoundedRectangle(cornerRadius: 8)
                    .fill(color.opacity(0.15))
            )
    }
}

struct SectionCard<Content: View>: View {
    let title: String
    let icon: String
    let iconColor: Color
    @ViewBuilder let content: () -> Content
    @EnvironmentObject var themeManager: ThemeManager
    
    var body: some View {
        GlassCard {
            VStack(alignment: .leading, spacing: 12) {
                HStack {
                    Image(systemName: icon)
                        .foregroundColor(iconColor)
                    Text(title)
                        .font(.headline)
                        .foregroundColor(themeManager.textPrimaryColor)
                }
                
                content()
            }
            .padding()
        }
    }
}

struct InfoRow: View {
    let label: String
    let value: String
    @EnvironmentObject var themeManager: ThemeManager
    
    var body: some View {
        VStack(alignment: .leading, spacing: 2) {
            Text(label)
                .font(.caption)
                .foregroundColor(themeManager.textSecondaryColor)
            Text(value)
                .font(.body)
                .foregroundColor(themeManager.textPrimaryColor)
        }
    }
}

struct WarningRow: View {
    let warning: SafetyWarning
    @EnvironmentObject var themeManager: ThemeManager
    
    var body: some View {
        HStack(alignment: .top, spacing: 12) {
            Image(systemName: warning.icon)
                .foregroundColor(warning.color)
                .frame(width: 20)
            
            Text(warning.message)
                .font(.subheadline)
                .foregroundColor(themeManager.textPrimaryColor)
        }
        .padding(12)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(
            RoundedRectangle(cornerRadius: 8)
                .fill(warning.color.opacity(0.1))
        )
    }
}

struct InteractionRow: View {
    let interaction: DrugInteraction
    let currentDrug: String
    @EnvironmentObject var themeManager: ThemeManager
    
    var otherDrug: String {
        interaction.medicine1.lowercased() == currentDrug.lowercased() ? interaction.medicine2 : interaction.medicine1
    }
    
    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            HStack {
                Image(systemName: "exclamationmark.triangle.fill")
                    .foregroundColor(interaction.severityColor)
                    .font(.caption)
                Text(interaction.severity.localizedName.uppercased())
                    .font(.caption)
                    .fontWeight(.bold)
                    .foregroundColor(interaction.severityColor)
            }
            
            Text("Tương tác với \(otherDrug)")
                .font(.subheadline)
                .fontWeight(.semibold)
                .foregroundColor(themeManager.textPrimaryColor)
            
            Text(interaction.description)
                .font(.caption)
                .foregroundColor(themeManager.textSecondaryColor)
        }
        .padding(12)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(
            RoundedRectangle(cornerRadius: 8)
                .fill(interaction.severityColor.opacity(0.1))
        )
    }
}

// MARK: - Sheets

struct TakeDoseSheet: View {
    let medicineName: String
    let currentQuantity: Float
    let unit: String
    let members: [FamilyMember]
    let onConfirm: (Float, Int64?, String?) -> Void
    
    @State private var amount = "1"
    @State private var selectedMemberId: Int64? = nil
    @State private var notes = ""
    @Environment(\.dismiss) var dismiss
    
    var body: some View {
        NavigationView {
            Form {
                Section(header: Text("Thông tin")) {
                    HStack {
                        Text("Thuốc")
                        Spacer()
                        Text(medicineName)
                            .foregroundColor(.secondary)
                    }
                    HStack {
                        Text("Tồn kho")
                        Spacer()
                        Text("\(Int(currentQuantity)) \(unit)")
                            .foregroundColor(.secondary)
                    }
                }
                
                Section(header: Text("Sử dụng")) {
                    TextField("Số lượng", text: $amount)
                        .keyboardType(.decimalPad)
                    
                    if !members.isEmpty {
                        Picker("Người dùng", selection: $selectedMemberId) {
                            Text("Khách").tag(nil as Int64?)
                            ForEach(members) { member in
                                Text(member.name).tag(member.id as Int64?)
                            }
                        }
                    }
                    
                    TextField("Ghi chú (tùy chọn)", text: $notes)
                }
            }
            .navigationTitle("Sử dụng thuốc")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("Hủy") { dismiss() }
                }
                ToolbarItem(placement: .confirmationAction) {
                    Button("Xác nhận") {
                        if let qty = Float(amount) {
                            onConfirm(qty, selectedMemberId, notes.isEmpty ? nil : notes)
                        }
                    }
                    .disabled(Float(amount) == nil)
                }
            }
        }
    }
}

struct AddStockSheet: View {
    let medicineName: String
    let currentQuantity: Float
    let unit: String
    let onConfirm: (Float) -> Void
    
    @State private var amount = ""
    @Environment(\.dismiss) var dismiss
    
    var body: some View {
        NavigationView {
            Form {
                Section(header: Text("Thông tin")) {
                    HStack {
                        Text("Thuốc")
                        Spacer()
                        Text(medicineName)
                            .foregroundColor(.secondary)
                    }
                    HStack {
                        Text("Tồn kho hiện tại")
                        Spacer()
                        Text("\(Int(currentQuantity)) \(unit)")
                            .foregroundColor(.secondary)
                    }
                }
                
                Section(header: Text("Thêm vào")) {
                    TextField("Số lượng thêm", text: $amount)
                        .keyboardType(.decimalPad)
                }
            }
            .navigationTitle("Thêm tồn kho")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("Hủy") { dismiss() }
                }
                ToolbarItem(placement: .confirmationAction) {
                    Button("Thêm") {
                        if let qty = Float(amount) {
                            onConfirm(qty)
                        }
                    }
                    .disabled(Float(amount) == nil)
                }
            }
        }
    }
}

// MARK: - View Model

class MedicineDetailViewModel: ObservableObject {
    @Published var isLoading = false
    @Published var notFound = false
    
    @Published var name = ""
    @Published var brandName: String?
    @Published var form = ""
    @Published var strength: String?
    @Published var groupLabel = ""
    @Published var groupColor = Color.blue
    @Published var isPrescription = false
    @Published var isForChildren = false
    
    @Published var quantity: Float = 0
    @Published var unit = ""
    @Published var expiryDisplay = ""
    @Published var expiryStatusColor = Color.green
    @Published var locationNote: String?
    
    @Published var activeIngredient: String?
    @Published var therapeuticClass: String?
    @Published var indicationsSummary: String?
    
    @Published var safetyWarnings: [SafetyWarning] = []
    @Published var drugInteractions: [DrugInteraction] = []
    @Published var notes: String?
    
    @Published var members: [FamilyMember] = []
    
    func loadMedicine(_ id: Int64) {
        isLoading = true
        
        // TODO: Load from SharedBridge
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.5) { [weak self] in
            self?.name = "Paracetamol"
            self?.brandName = "Panadol Extra"
            self?.form = "Viên nén"
            self?.strength = "500mg"
            self?.groupLabel = "Giảm đau, hạ sốt"
            self?.groupColor = .blue
            self?.isPrescription = false
            self?.isForChildren = true
            
            self?.quantity = 20
            self?.unit = "viên"
            self?.expiryDisplay = "15/06/2025"
            self?.expiryStatusColor = .green
            self?.locationNote = "Tủ thuốc phòng khách"
            
            self?.activeIngredient = "Paracetamol"
            self?.therapeuticClass = "Giảm đau, hạ sốt"
            self?.indicationsSummary = "Giảm đau nhẹ đến vừa, hạ sốt"
            
            self?.members = [
                FamilyMember(id: 1, name: "Bố", relationship: "Chủ hộ"),
                FamilyMember(id: 2, name: "Mẹ", relationship: "Vợ"),
                FamilyMember(id: 3, name: "Con", relationship: "Con")
            ]
            
            self?.isLoading = false
        }
    }
    
    func logUsageDose(amount: Float, memberId: Int64?, notes: String?) {
        // TODO: Implement via SharedBridge
        quantity -= amount
        print("[MedicineDetailVM] Logged usage: \(amount) by member \(memberId ?? 0)")
    }
    
    func addStock(amount: Float) {
        // TODO: Implement via SharedBridge
        quantity += amount
        print("[MedicineDetailVM] Added stock: \(amount)")
    }
}

// MARK: - Models

struct SafetyWarning: Identifiable {
    let id = UUID()
    let type: WarningType
    let severity: WarningSeverity
    let message: String
    
    var icon: String {
        switch type {
        case .allergy: return "exclamationmark.triangle.fill"
        case .pregnancy: return "figure.and.child.holdinghands"
        case .breastfeeding: return "figure.and.child.holdinghands"
        case .age: return "person.fill"
        case .other: return "info.circle.fill"
        }
    }
    
    var color: Color {
        switch severity {
        case .high: return .red
        case .medium: return .orange
        case .low: return .blue
        }
    }
    
    enum WarningType {
        case allergy, pregnancy, breastfeeding, age, other
    }
    
    enum WarningSeverity {
        case high, medium, low
    }
}

struct FamilyMember: Identifiable {
    let id: Int64
    let name: String
    let relationship: String
}

// DrugInteraction is already defined in SharedBridge.swift

#Preview {
    MedicineDetailView(inventoryId: 1)
        .environmentObject(ThemeManager())
}
