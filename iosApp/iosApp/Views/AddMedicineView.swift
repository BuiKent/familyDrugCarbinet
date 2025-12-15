import SwiftUI

struct AddMedicineView: View {
    @Environment(\.dismiss) var dismiss
    @EnvironmentObject var themeManager: ThemeManager
    @StateObject private var viewModel = AddMedicineViewModel()
    
    let cabinetId: Int64?
    
    var body: some View {
        NavigationStack {
            ZStack {
                themeManager.backgroundGradient
                    .ignoresSafeArea()
                
                VStack(spacing: 0) {
                    stepIndicator
                    
                    TabView(selection: $viewModel.currentStep) {
                        step1BasicInfo.tag(0)
                        step2Ingredient.tag(1)
                        step3Inventory.tag(2)
                    }
                    .tabViewStyle(.page(indexDisplayMode: .never))
                    .animation(.easeInOut, value: viewModel.currentStep)
                    
                    bottomNavigation
                }
                
                if viewModel.isSaving {
                    Color.black.opacity(0.3)
                        .ignoresSafeArea()
                    LoadingView()
                }
            }
            .navigationTitle(L10n.AddMedicine.title)
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .navigationBarLeading) {
                    Button(L10n.cancel) { dismiss() }
                        .foregroundColor(themeManager.primaryColor)
                }
            }
        }
    }
    
    // MARK: - Step Indicator
    private var stepIndicator: some View {
        HStack(spacing: 8) {
            ForEach(0..<3) { step in
                Capsule()
                    .fill(step <= viewModel.currentStep ? themeManager.primaryColor : themeManager.surfaceColor)
                    .frame(height: 4)
            }
        }
        .padding()
    }
    
    // MARK: - Step 1: Basic Info
    private var step1BasicInfo: some View {
        ScrollView {
            VStack(spacing: 20) {
                // Medicine name
                VStack(alignment: .leading, spacing: 8) {
                    Text(L10n.AddMedicine.name)
                        .font(themeManager.captionFont())
                        .foregroundColor(themeManager.textSecondaryColor)
                    
                    TextField(L10n.AddMedicine.namePlaceholder, text: $viewModel.medicineName)
                        .textFieldStyle(GlassTextFieldStyle())
                }
                
                // Category
                VStack(alignment: .leading, spacing: 8) {
                    Text(L10n.AddMedicine.category)
                        .font(themeManager.captionFont())
                        .foregroundColor(themeManager.textSecondaryColor)
                    
                    ScrollView(.horizontal, showsIndicators: false) {
                        HStack(spacing: 8) {
                            ForEach(viewModel.categories, id: \.self) { category in
                                CategoryChip(
                                    title: category,
                                    isSelected: viewModel.selectedCategory == category,
                                    action: { viewModel.selectedCategory = category }
                                )
                            }
                        }
                    }
                }
                
                // Form
                VStack(alignment: .leading, spacing: 8) {
                    Text(L10n.AddMedicine.form)
                        .font(themeManager.captionFont())
                        .foregroundColor(themeManager.textSecondaryColor)
                    
                    LazyVGrid(columns: [
                        GridItem(.flexible()),
                        GridItem(.flexible()),
                        GridItem(.flexible()),
                        GridItem(.flexible())
                    ], spacing: 12) {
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
            .padding()
        }
    }
    
    // MARK: - Step 2: Ingredient
    private var step2Ingredient: some View {
        ScrollView {
            VStack(spacing: 20) {
                // Search
                VStack(alignment: .leading, spacing: 8) {
                    Text(L10n.AddMedicine.activeIngredient)
                        .font(themeManager.captionFont())
                        .foregroundColor(themeManager.textSecondaryColor)
                    
                    TextField(L10n.AddMedicine.searchIngredient, text: $viewModel.ingredientSearch)
                        .textFieldStyle(GlassTextFieldStyle())
                }
                
                // Selected ingredient
                if let selected = viewModel.selectedIngredient {
                    HStack {
                        Text(selected)
                            .font(.system(size: 16, weight: .medium))
                            .foregroundColor(themeManager.textPrimaryColor)
                        
                        Spacer()
                        
                        Button(action: { viewModel.clearIngredient() }) {
                            Image(systemName: "xmark.circle.fill")
                                .foregroundColor(themeManager.textSecondaryColor)
                        }
                    }
                    .padding()
                    .background(themeManager.primaryColor.opacity(0.1))
                    .cornerRadius(12)
                }
                
                // Suggestions
                VStack(alignment: .leading, spacing: 12) {
                    Text(L10n.AddMedicine.suggested)
                        .font(themeManager.captionFont())
                        .foregroundColor(themeManager.textSecondaryColor)
                    
                    FlowLayout(spacing: 8) {
                        ForEach(filteredIngredients, id: \.self) { ingredient in
                            Button(action: { viewModel.selectIngredient(ingredient) }) {
                                Text(ingredient)
                                    .font(.system(size: 14))
                                    .foregroundColor(themeManager.textPrimaryColor)
                                    .padding(.horizontal, 12)
                                    .padding(.vertical, 8)
                                    .background(themeManager.surfaceColor)
                                    .cornerRadius(20)
                            }
                        }
                    }
                }
                
                // Manual entry
                VStack(alignment: .leading, spacing: 8) {
                    Text(L10n.AddMedicine.manualEntry)
                        .font(themeManager.captionFont())
                        .foregroundColor(themeManager.textSecondaryColor)
                    
                    TextField("", text: $viewModel.manualIngredient)
                        .textFieldStyle(GlassTextFieldStyle())
                        .disabled(viewModel.selectedIngredient != nil)
                }
            }
            .padding()
        }
    }
    
    private var filteredIngredients: [String] {
        if viewModel.ingredientSearch.isEmpty {
            return viewModel.suggestedIngredients
        }
        return viewModel.suggestedIngredients.filter {
            $0.localizedCaseInsensitiveContains(viewModel.ingredientSearch)
        }
    }
    
    // MARK: - Step 3: Inventory
    private var step3Inventory: some View {
        ScrollView {
            VStack(spacing: 20) {
                // Quantity
                VStack(alignment: .leading, spacing: 8) {
                    Text(L10n.AddMedicine.quantity)
                        .font(themeManager.captionFont())
                        .foregroundColor(themeManager.textSecondaryColor)
                    
                    HStack(spacing: 16) {
                        Button(action: { viewModel.decrementQuantity() }) {
                            Image(systemName: "minus.circle.fill")
                                .font(.title)
                                .foregroundColor(themeManager.primaryColor)
                        }
                        
                        HStack(spacing: 4) {
                            TextField("", text: $viewModel.quantityText)
                                .font(.system(size: 24, weight: .bold))
                                .foregroundColor(themeManager.textPrimaryColor)
                                .multilineTextAlignment(.center)
                                .keyboardType(.numberPad)
                                .frame(width: 60)
                            
                            Text(viewModel.quantityUnit)
                                .font(.system(size: 16))
                                .foregroundColor(themeManager.textSecondaryColor)
                        }
                        
                        Button(action: { viewModel.incrementQuantity() }) {
                            Image(systemName: "plus.circle.fill")
                                .font(.title)
                                .foregroundColor(themeManager.primaryColor)
                        }
                    }
                    .padding()
                    .background(themeManager.surfaceColor.opacity(0.5))
                    .cornerRadius(16)
                }
                
                // Expiry date
                VStack(alignment: .leading, spacing: 8) {
                    Text(L10n.AddMedicine.expiry)
                        .font(themeManager.captionFont())
                        .foregroundColor(themeManager.textSecondaryColor)
                    
                    DatePicker("", selection: $viewModel.expiryDate, displayedComponents: .date)
                        .datePickerStyle(.compact)
                        .labelsHidden()
                }
                
                // Low stock threshold
                VStack(alignment: .leading, spacing: 8) {
                    Text(L10n.AddMedicine.lowStockAlert)
                        .font(themeManager.captionFont())
                        .foregroundColor(themeManager.textSecondaryColor)
                    
                    HStack {
                        Text(L10n.AddMedicine.whenBelow)
                            .foregroundColor(themeManager.textSecondaryColor)
                        
                        TextField("", text: $viewModel.lowStockThreshold)
                            .textFieldStyle(GlassTextFieldStyle())
                            .frame(width: 60)
                            .keyboardType(.numberPad)
                        
                        Text(viewModel.quantityUnit)
                            .foregroundColor(themeManager.textSecondaryColor)
                    }
                }
                
                // Notes
                VStack(alignment: .leading, spacing: 8) {
                    Text(L10n.AddMedicine.notes)
                        .font(themeManager.captionFont())
                        .foregroundColor(themeManager.textSecondaryColor)
                    
                    TextField(L10n.AddMedicine.notesPlaceholder, text: $viewModel.notes, axis: .vertical)
                        .textFieldStyle(GlassTextFieldStyle())
                        .lineLimit(3...6)
                }
            }
            .padding()
        }
    }
    
    // MARK: - Bottom Navigation
    private var bottomNavigation: some View {
        HStack(spacing: 12) {
            if viewModel.currentStep > 0 {
                Button(action: { viewModel.previousStep() }) {
                    Text(L10n.back)
                        .frame(maxWidth: .infinity)
                }
                .buttonStyle(SecondaryButtonStyle())
            }
            
            if viewModel.currentStep < 2 {
                Button(action: { viewModel.nextStep() }) {
                    Text(L10n.next)
                        .frame(maxWidth: .infinity)
                }
                .buttonStyle(PrimaryButtonStyle())
                .disabled(!viewModel.canProceed)
            } else {
                Button(action: {
                    Task {
                        if await viewModel.saveMedicine() {
                            dismiss()
                        }
                    }
                }) {
                    Text(L10n.save)
                        .frame(maxWidth: .infinity)
                }
                .buttonStyle(PrimaryButtonStyle())
                .disabled(!viewModel.canSave)
            }
        }
        .padding()
        .background(themeManager.backgroundColor)
    }
}

// MARK: - Glass TextField Style
struct GlassTextFieldStyle: TextFieldStyle {
    func _body(configuration: TextField<Self._Label>) -> some View {
        configuration
            .padding(16)
            .background(Color.white.opacity(0.1))
            .cornerRadius(12)
            .overlay(
                RoundedRectangle(cornerRadius: 12)
                    .stroke(Color.white.opacity(0.2), lineWidth: 1)
            )
    }
}

// MARK: - Category Chip
struct CategoryChip: View {
    @EnvironmentObject var themeManager: ThemeManager
    let title: String
    let isSelected: Bool
    let action: () -> Void
    
    var body: some View {
        Button(action: action) {
            Text(title)
                .font(.system(size: 14, weight: .medium))
                .foregroundColor(isSelected ? .white : themeManager.textPrimaryColor)
                .padding(.horizontal, 16)
                .padding(.vertical, 10)
                .background(
                    Capsule()
                        .fill(isSelected ? themeManager.primaryColor : themeManager.surfaceColor)
                )
        }
        .buttonStyle(.plain)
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
            VStack(spacing: 4) {
                Text(emoji)
                    .font(.title2)
                Text(name)
                    .font(.caption)
                    .lineLimit(1)
                    .minimumScaleFactor(0.8)
            }
            .foregroundColor(isSelected ? .white : themeManager.textPrimaryColor)
            .frame(maxWidth: .infinity)
            .padding(.vertical, 12)
            .background(
                RoundedRectangle(cornerRadius: 12)
                    .fill(isSelected ? themeManager.primaryColor : themeManager.surfaceColor)
            )
        }
        .buttonStyle(.plain)
    }
}

// MARK: - Flow Layout
struct FlowLayout: Layout {
    var spacing: CGFloat = 8
    
    func sizeThatFits(proposal: ProposedViewSize, subviews: Subviews, cache: inout ()) -> CGSize {
        let result = layout(proposal: proposal, subviews: subviews)
        return result.size
    }
    
    func placeSubviews(in bounds: CGRect, proposal: ProposedViewSize, subviews: Subviews, cache: inout ()) {
        let result = layout(proposal: proposal, subviews: subviews)
        for (index, position) in result.positions.enumerated() {
            subviews[index].place(at: CGPoint(x: bounds.minX + position.x, y: bounds.minY + position.y), proposal: .unspecified)
        }
    }
    
    private func layout(proposal: ProposedViewSize, subviews: Subviews) -> (size: CGSize, positions: [CGPoint]) {
        let maxWidth = proposal.width ?? .infinity
        var positions: [CGPoint] = []
        var currentX: CGFloat = 0
        var currentY: CGFloat = 0
        var lineHeight: CGFloat = 0
        
        for subview in subviews {
            let size = subview.sizeThatFits(.unspecified)
            
            if currentX + size.width > maxWidth, currentX > 0 {
                currentX = 0
                currentY += lineHeight + spacing
                lineHeight = 0
            }
            
            positions.append(CGPoint(x: currentX, y: currentY))
            currentX += size.width + spacing
            lineHeight = max(lineHeight, size.height)
        }
        
        return (CGSize(width: maxWidth, height: currentY + lineHeight), positions)
    }
}

#Preview {
    AddMedicineView(cabinetId: 1)
        .environmentObject(ThemeManager())
}
