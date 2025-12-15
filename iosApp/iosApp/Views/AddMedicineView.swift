import SwiftUI

struct AddMedicineView: View {
    @EnvironmentObject var themeManager: ThemeManager
    @Environment(\.dismiss) var dismiss
    @StateObject private var viewModel = AddMedicineViewModel()
    let cabinetId: Int64?
    
    var body: some View {
        NavigationStack {
            ZStack {
                themeManager.backgroundGradient
                    .ignoresSafeArea()
                
                ScrollView {
                    VStack(spacing: 20) {
                        // Step indicator
                        stepIndicator
                        
                        // Content based on step
                        switch viewModel.currentStep {
                        case 0:
                            basicInfoStep
                        case 1:
                            activeIngredientStep
                        case 2:
                            inventoryStep
                        default:
                            basicInfoStep
                        }
                    }
                    .padding()
                }
            }
            .navigationTitle("Thêm thuốc")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .navigationBarLeading) {
                    Button("Hủy") { dismiss() }
                }
                
                ToolbarItem(placement: .navigationBarTrailing) {
                    if viewModel.currentStep == 2 {
                        Button("Lưu") {
                            viewModel.saveMedicine()
                            dismiss()
                        }
                        .disabled(!viewModel.canSave)
                    } else {
                        Button("Tiếp") {
                            viewModel.nextStep()
                        }
                        .disabled(!viewModel.canProceed)
                    }
                }
            }
        }
    }
    
    // MARK: - Step Indicator
    private var stepIndicator: some View {
        HStack(spacing: 8) {
            ForEach(0..<3, id: \.self) { step in
                Capsule()
                    .fill(step <= viewModel.currentStep ? themeManager.primaryColor : themeManager.surfaceColor)
                    .frame(height: 4)
            }
        }
    }
    
    // MARK: - Basic Info Step
    private var basicInfoStep: some View {
        VStack(spacing: 16) {
            Text("Thông tin cơ bản")
                .font(themeManager.headlineFont())
                .foregroundColor(themeManager.textPrimaryColor)
                .frame(maxWidth: .infinity, alignment: .leading)
            
            // Medicine name
            GlassCard {
                VStack(alignment: .leading, spacing: 8) {
                    Text("Tên thuốc *")
                        .font(themeManager.captionFont())
                        .foregroundColor(themeManager.textSecondaryColor)
                    
                    TextField("VD: Paracetamol 500mg", text: $viewModel.medicineName)
                        .font(.system(size: 16))
                        .foregroundColor(themeManager.textPrimaryColor)
                }
                .padding(16)
            }
            
            // Category
            GlassCard {
                VStack(alignment: .leading, spacing: 8) {
                    Text("Nhóm thuốc")
                        .font(themeManager.captionFont())
                        .foregroundColor(themeManager.textSecondaryColor)
                    
                    Picker("Nhóm", selection: $viewModel.selectedCategory) {
                        ForEach(viewModel.categories, id: \.self) { category in
                            Text(category).tag(category)
                        }
                    }
                    .pickerStyle(.menu)
                }
                .padding(16)
            }
            
            // Form (tablet, syrup, etc)
            GlassCard {
                VStack(alignment: .leading, spacing: 8) {
                    Text("Dạng bào chế")
                        .font(themeManager.captionFont())
                        .foregroundColor(themeManager.textSecondaryColor)
                    
                    ScrollView(.horizontal, showsIndicators: false) {
                        HStack(spacing: 8) {
                            ForEach(viewModel.medicineFormsData, id: \.name) { form in
                                FormChip(
                                    emoji: form.emoji,
                                    name: form.name,
                                    isSelected: viewModel.selectedForm == form.name,
                                    action: { viewModel.selectedForm = form.name }
                                )
                            }
                        }
                    }
                }
                .padding(16)
            }
        }
    }
    
    // MARK: - Active Ingredient Step
    private var activeIngredientStep: some View {
        VStack(spacing: 16) {
            Text("Hoạt chất")
                .font(themeManager.headlineFont())
                .foregroundColor(themeManager.textPrimaryColor)
                .frame(maxWidth: .infinity, alignment: .leading)
            
            // Search
            GlassCard {
                HStack {
                    Image(systemName: "magnifyingglass")
                        .foregroundColor(themeManager.textSecondaryColor)
                    
                    TextField("Tìm hoạt chất…", text: $viewModel.ingredientSearch)
                        .foregroundColor(themeManager.textPrimaryColor)
                }
                .padding(16)
            }
            
            // Suggested ingredients
            if !viewModel.suggestedIngredients.isEmpty {
                VStack(alignment: .leading, spacing: 8) {
                    Text("Gợi ý")
                        .font(themeManager.captionFont())
                        .foregroundColor(themeManager.textSecondaryColor)
                    
                    FlowLayout(spacing: 8) {
                        ForEach(viewModel.suggestedIngredients, id: \.self) { ingredient in
                            Button(action: { viewModel.selectIngredient(ingredient) }) {
                                Text(ingredient)
                                    .font(.system(size: 14))
                                    .foregroundColor(viewModel.selectedIngredient == ingredient ? .white : themeManager.textPrimaryColor)
                                    .padding(.horizontal, 12)
                                    .padding(.vertical, 8)
                                    .background(
                                        Capsule()
                                            .fill(viewModel.selectedIngredient == ingredient ? themeManager.primaryColor : themeManager.surfaceColor)
                                    )
                            }
                        }
                    }
                }
            }
            
            // Manual entry
            GlassCard {
                VStack(alignment: .leading, spacing: 8) {
                    HStack {
                        Image(systemName: "square.and.pencil")
                        Text("Nhập thủ công")
                    }
                    .font(themeManager.captionFont())
                    .foregroundColor(themeManager.textSecondaryColor)
                    
                    TextField("Hoạt chất", text: $viewModel.manualIngredient)
                        .foregroundColor(themeManager.textPrimaryColor)
                }
                .padding(16)
            }
        }
    }
    
    // MARK: - Inventory Step
    private var inventoryStep: some View {
        VStack(spacing: 16) {
            Text("Tồn kho")
                .font(themeManager.headlineFont())
                .foregroundColor(themeManager.textPrimaryColor)
                .frame(maxWidth: .infinity, alignment: .leading)
            
            // Quantity
            GlassCard {
                VStack(alignment: .leading, spacing: 8) {
                    Text("Số lượng")
                        .font(themeManager.captionFont())
                        .foregroundColor(themeManager.textSecondaryColor)
                    
                    HStack {
                        Button(action: { viewModel.decrementQuantity() }) {
                            Image(systemName: "minus.circle.fill")
                                .font(.title)
                                .foregroundColor(themeManager.primaryColor)
                        }
                        
                        TextField("0", text: $viewModel.quantityText)
                            .keyboardType(.numberPad)
                            .multilineTextAlignment(.center)
                            .font(.system(size: 24, weight: .bold))
                            .foregroundColor(themeManager.textPrimaryColor)
                            .frame(width: 80)
                        
                        Text(viewModel.quantityUnit)
                            .foregroundColor(themeManager.textSecondaryColor)
                        
                        Button(action: { viewModel.incrementQuantity() }) {
                            Image(systemName: "plus.circle.fill")
                                .font(.title)
                                .foregroundColor(themeManager.primaryColor)
                        }
                    }
                }
                .padding(16)
            }
            
            // Expiry date
            GlassCard {
                VStack(alignment: .leading, spacing: 8) {
                    Text("Hạn sử dụng")
                        .font(themeManager.captionFont())
                        .foregroundColor(themeManager.textSecondaryColor)
                    
                    DatePicker(
                        "",
                        selection: $viewModel.expiryDate,
                        displayedComponents: .date
                    )
                    .datePickerStyle(.compact)
                    .labelsHidden()
                }
                .padding(16)
            }
            
            // Low stock alert
            GlassCard {
                VStack(alignment: .leading, spacing: 8) {
                    Text("Cảnh báo sắp hết")
                        .font(themeManager.captionFont())
                        .foregroundColor(themeManager.textSecondaryColor)
                    
                    HStack {
                        Text("Khi còn dưới")
                            .foregroundColor(themeManager.textSecondaryColor)
                        
                        TextField("5", text: $viewModel.lowStockThreshold)
                            .keyboardType(.numberPad)
                            .multilineTextAlignment(.center)
                            .frame(width: 50)
                            .padding(8)
                            .background(themeManager.surfaceColor)
                            .cornerRadius(8)
                        
                        Text(viewModel.quantityUnit)
                            .foregroundColor(themeManager.textSecondaryColor)
                    }
                }
                .padding(16)
            }
            
            // Notes
            GlassCard {
                VStack(alignment: .leading, spacing: 8) {
                    Text("Ghi chú")
                        .font(themeManager.captionFont())
                        .foregroundColor(themeManager.textSecondaryColor)
                    
                    TextField("VD: Sau ăn...", text: $viewModel.notes)
                        .foregroundColor(themeManager.textPrimaryColor)
                }
                .padding(16)
            }
        }
    }
}

// MARK: - Form Chip
struct FormChip: View {
    @EnvironmentObject var themeManager: ThemeManager
    let emoji: String
    let name: String
    let isSelected: Bool
    let action: () -> Void
    
    var body: some View {
        Button(action: action) {
            HStack(spacing: 4) {
                Text(emoji)
                Text(name)
            }
            .font(.system(size: 14))
            .foregroundColor(isSelected ? .white : themeManager.textPrimaryColor)
            .padding(.horizontal, 12)
            .padding(.vertical, 8)
            .background(
                Capsule()
                    .fill(isSelected ? themeManager.primaryColor : themeManager.surfaceColor.opacity(0.8))
            )
        }
    }
}

// MARK: - Flow Layout
struct FlowLayout: Layout {
    var spacing: CGFloat = 8
    
    func sizeThatFits(proposal: ProposedViewSize, subviews: Subviews, cache: inout ()) -> CGSize {
        let result = FlowResult(in: proposal.width ?? 0, subviews: subviews, spacing: spacing)
        return CGSize(width: proposal.width ?? 0, height: result.height)
    }
    
    func placeSubviews(in bounds: CGRect, proposal: ProposedViewSize, subviews: Subviews, cache: inout ()) {
        let result = FlowResult(in: bounds.width, subviews: subviews, spacing: spacing)
        for (index, subview) in subviews.enumerated() {
            subview.place(at: CGPoint(x: bounds.minX + result.positions[index].x, y: bounds.minY + result.positions[index].y), proposal: .unspecified)
        }
    }
    
    struct FlowResult {
        var positions: [CGPoint] = []
        var height: CGFloat = 0
        
        init(in width: CGFloat, subviews: Subviews, spacing: CGFloat) {
            var x: CGFloat = 0
            var y: CGFloat = 0
            var rowHeight: CGFloat = 0
            
            for subview in subviews {
                let size = subview.sizeThatFits(.unspecified)
                if x + size.width > width && x > 0 {
                    x = 0
                    y += rowHeight + spacing
                    rowHeight = 0
                }
                positions.append(CGPoint(x: x, y: y))
                rowHeight = max(rowHeight, size.height)
                x += size.width + spacing
            }
            height = y + rowHeight
        }
    }
}

#Preview {
    AddMedicineView(cabinetId: nil)
        .environmentObject(ThemeManager())
}
