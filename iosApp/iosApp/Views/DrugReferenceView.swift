//
//  DrugReferenceView.swift
//  FamilyDrugCabinet
//
//  Drug reference/monograph search and detail view.
//  Based on Android DrugReferenceScreen.kt and DrugMonographDetailScreen.kt
//

import SwiftUI

struct DrugReferenceView: View {
    @EnvironmentObject var themeManager: ThemeManager
    @StateObject private var viewModel = DrugReferenceViewModel()
    @Environment(\.dismiss) var dismiss
    
    var body: some View {
        NavigationView {
            ZStack {
                // Background
                themeManager.backgroundGradient
                    .ignoresSafeArea()
                
                VStack(spacing: 0) {
                    // Search Bar
                    searchBar
                    
                    // Content
                    if viewModel.isLoading {
                        LoadingView()
                    } else if viewModel.searchResults.isEmpty && !viewModel.searchQuery.isEmpty {
                        EmptyStateView(
                            icon: "magnifyingglass",
                            title: "Không tìm thấy",
                            message: "Không có kết quả cho \"\(viewModel.searchQuery)\""
                        )
                    } else if viewModel.searchQuery.isEmpty {
                        recentSearches
                    } else {
                        searchResultsList
                    }
                }
            }
            .navigationTitle("Tra cứu thuốc")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .navigationBarLeading) {
                    Button(action: { dismiss() }) {
                        Image(systemName: "chevron.left")
                    }
                }
            }
        }
    }
    
    // MARK: - Search Bar
    private var searchBar: some View {
        HStack(spacing: 12) {
            HStack {
                Image(systemName: "magnifyingglass")
                    .foregroundColor(themeManager.textSecondaryColor)
                
                TextField("Nhập tên thuốc hoặc hoạt chất...", text: $viewModel.searchQuery)
                    .foregroundColor(themeManager.textPrimaryColor)
                    .autocapitalization(.none)
                    .disableAutocorrection(true)
                    .onChange(of: viewModel.searchQuery) { _ in
                        viewModel.search()
                    }
                
                if !viewModel.searchQuery.isEmpty {
                    Button(action: { viewModel.searchQuery = "" }) {
                        Image(systemName: "xmark.circle.fill")
                            .foregroundColor(themeManager.textSecondaryColor)
                    }
                }
            }
            .padding(12)
            .background(
                RoundedRectangle(cornerRadius: 12)
                    .fill(themeManager.isDarkMode ? Color.white.opacity(0.1) : Color.black.opacity(0.05))
            )
        }
        .padding()
    }
    
    // MARK: - Recent Searches
    private var recentSearches: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                if !viewModel.recentSearches.isEmpty {
                    Text("Tìm kiếm gần đây")
                        .font(.headline)
                        .foregroundColor(themeManager.textPrimaryColor)
                    
                    ForEach(viewModel.recentSearches, id: \.self) { query in
                        Button(action: { viewModel.searchQuery = query }) {
                            HStack {
                                Image(systemName: "clock.arrow.circlepath")
                                    .foregroundColor(themeManager.textSecondaryColor)
                                Text(query)
                                    .foregroundColor(themeManager.textPrimaryColor)
                                Spacer()
                            }
                            .padding(.vertical, 8)
                        }
                    }
                }
                
                Divider()
                
                // Popular Searches
                Text("Tìm kiếm phổ biến")
                    .font(.headline)
                    .foregroundColor(themeManager.textPrimaryColor)
                
                FlowLayout(spacing: 8) {
                    ForEach(viewModel.popularSearches, id: \.self) { query in
                        Button(action: { viewModel.searchQuery = query }) {
                            Text(query)
                                .font(.subheadline)
                                .foregroundColor(themeManager.primaryColor)
                                .padding(.horizontal, 12)
                                .padding(.vertical, 8)
                                .background(
                                    Capsule()
                                        .fill(themeManager.primaryColor.opacity(0.15))
                                )
                        }
                    }
                }
            }
            .padding()
        }
    }
    
    // MARK: - Search Results List
    private var searchResultsList: some View {
        ScrollView {
            LazyVStack(spacing: 12) {
                ForEach(viewModel.searchResults) { result in
                    NavigationLink(destination: DrugMonographDetailView(drugId: result.id)) {
                        DrugResultCard(drug: result)
                    }
                }
            }
            .padding()
        }
    }
}

// MARK: - Drug Result Card
struct DrugResultCard: View {
    let drug: DrugSearchResult
    @EnvironmentObject var themeManager: ThemeManager
    
    var body: some View {
        GlassCard {
            HStack(spacing: 12) {
                // Icon
                ZStack {
                    RoundedRectangle(cornerRadius: 12)
                        .fill(themeManager.primaryColor.opacity(0.15))
                        .frame(width: 48, height: 48)
                    
                    Image(systemName: "pills.fill")
                        .foregroundColor(themeManager.primaryColor)
                }
                
                VStack(alignment: .leading, spacing: 4) {
                    Text(drug.name)
                        .font(.headline)
                        .foregroundColor(themeManager.textPrimaryColor)
                    
                    if let activeIngredient = drug.activeIngredient {
                        Text(activeIngredient)
                            .font(.subheadline)
                            .foregroundColor(themeManager.textSecondaryColor)
                    }
                    
                    if let therapeuticClass = drug.therapeuticClass {
                        Text(therapeuticClass)
                            .font(.caption)
                            .foregroundColor(themeManager.primaryColor)
                    }
                }
                
                Spacer()
                
                Image(systemName: "chevron.right")
                    .foregroundColor(themeManager.textSecondaryColor)
            }
            .padding()
        }
    }
}

// MARK: - Drug Monograph Detail View
struct DrugMonographDetailView: View {
    let drugId: String
    @EnvironmentObject var themeManager: ThemeManager
    @StateObject private var viewModel = DrugMonographViewModel()
    @Environment(\.dismiss) var dismiss
    
    var body: some View {
        ZStack {
            themeManager.backgroundGradient
                .ignoresSafeArea()
            
            if viewModel.isLoading {
                LoadingView()
            } else {
                ScrollView {
                    VStack(spacing: 16) {
                        // Header
                        VStack(spacing: 8) {
                            Text(viewModel.name)
                                .font(.title2)
                                .fontWeight(.bold)
                                .foregroundColor(themeManager.textPrimaryColor)
                            
                            if let activeIngredient = viewModel.activeIngredient {
                                Text(activeIngredient)
                                    .font(.subheadline)
                                    .foregroundColor(themeManager.textSecondaryColor)
                            }
                        }
                        
                        // Therapeutic Class
                        if let therapeutic = viewModel.therapeuticClass {
                            infoSection(title: "Nhóm điều trị", content: therapeutic, icon: "cross.case.fill")
                        }
                        
                        // Indications
                        if let indications = viewModel.indications {
                            infoSection(title: "Chỉ định", content: indications, icon: "checkmark.circle.fill")
                        }
                        
                        // Contraindications
                        if let contraindications = viewModel.contraindications {
                            warningSection(title: "Chống chỉ định", content: contraindications)
                        }
                        
                        // Dosage
                        if let dosage = viewModel.dosage {
                            infoSection(title: "Liều dùng", content: dosage, icon: "clock.fill")
                        }
                        
                        // Side Effects
                        if let sideEffects = viewModel.sideEffects {
                            warningSection(title: "Tác dụng phụ", content: sideEffects, color: .orange)
                        }
                        
                        // Drug Interactions
                        if let interactions = viewModel.drugInteractions {
                            warningSection(title: "Tương tác thuốc", content: interactions)
                        }
                        
                        // Pregnancy/Breastfeeding
                        if let pregnancy = viewModel.pregnancyWarning {
                            infoSection(title: "Thai kỳ & cho con bú", content: pregnancy, icon: "figure.and.child.holdinghands")
                        }
                        
                        // Storage
                        if let storage = viewModel.storage {
                            infoSection(title: "Bảo quản", content: storage, icon: "archivebox.fill")
                        }
                    }
                    .padding()
                    .padding(.bottom, 40)
                }
            }
        }
        .navigationBarTitleDisplayMode(.inline)
        .toolbar {
            ToolbarItem(placement: .navigationBarTrailing) {
                Button(action: { /* Add to cabinet */ }) {
                    Image(systemName: "plus.circle")
                }
            }
        }
        .onAppear {
            viewModel.loadDrug(drugId)
        }
    }
    
    private func infoSection(title: String, content: String, icon: String) -> some View {
        GlassCard {
            VStack(alignment: .leading, spacing: 8) {
                HStack {
                    Image(systemName: icon)
                        .foregroundColor(themeManager.primaryColor)
                    Text(title)
                        .font(.headline)
                        .foregroundColor(themeManager.textPrimaryColor)
                }
                
                Text(content)
                    .font(.body)
                    .foregroundColor(themeManager.textSecondaryColor)
            }
            .padding()
            .frame(maxWidth: .infinity, alignment: .leading)
        }
    }
    
    private func warningSection(title: String, content: String, color: Color = .red) -> some View {
        GlassCard {
            VStack(alignment: .leading, spacing: 8) {
                HStack {
                    Image(systemName: "exclamationmark.triangle.fill")
                        .foregroundColor(color)
                    Text(title)
                        .font(.headline)
                        .foregroundColor(themeManager.textPrimaryColor)
                }
                
                Text(content)
                    .font(.body)
                    .foregroundColor(themeManager.textSecondaryColor)
            }
            .padding()
            .frame(maxWidth: .infinity, alignment: .leading)
        }
    }
}

// MARK: - View Models

class DrugReferenceViewModel: ObservableObject {
    @Published var searchQuery = ""
    @Published var searchResults: [DrugSearchResult] = []
    @Published var isLoading = false
    @Published var recentSearches: [String] = ["Paracetamol", "Amoxicillin"]
    
    let popularSearches = ["Paracetamol", "Ibuprofen", "Aspirin", "Amoxicillin", "Omeprazole", "Vitamin C"]
    
    private var searchTask: DispatchWorkItem?
    
    func search() {
        searchTask?.cancel()
        
        guard !searchQuery.isEmpty else {
            searchResults = []
            return
        }
        
        let task = DispatchWorkItem { [weak self] in
            guard let self = self else { return }
            
            DispatchQueue.main.async {
                self.isLoading = true
            }
            
            // TODO: Search via SharedBridge
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.5) { [weak self] in
                // Mock results
                self?.searchResults = [
                    DrugSearchResult(id: "1", name: "Paracetamol 500mg", activeIngredient: "Paracetamol", therapeuticClass: "Giảm đau, hạ sốt"),
                    DrugSearchResult(id: "2", name: "Panadol Extra", activeIngredient: "Paracetamol + Caffeine", therapeuticClass: "Giảm đau"),
                    DrugSearchResult(id: "3", name: "Efferalgan", activeIngredient: "Paracetamol", therapeuticClass: "Giảm đau, hạ sốt")
                ]
                self?.isLoading = false
            }
        }
        
        searchTask = task
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.3, execute: task)
    }
}

class DrugMonographViewModel: ObservableObject {
    @Published var isLoading = false
    @Published var name = ""
    @Published var activeIngredient: String?
    @Published var therapeuticClass: String?
    @Published var indications: String?
    @Published var contraindications: String?
    @Published var dosage: String?
    @Published var sideEffects: String?
    @Published var drugInteractions: String?
    @Published var pregnancyWarning: String?
    @Published var storage: String?
    
    func loadDrug(_ id: String) {
        isLoading = true
        
        // TODO: Load from SharedBridge
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.5) { [weak self] in
            self?.name = "Paracetamol 500mg"
            self?.activeIngredient = "Paracetamol"
            self?.therapeuticClass = "Thuốc giảm đau, hạ sốt (nhóm non-opioid)"
            self?.indications = "Giảm đau nhẹ đến vừa (đau đầu, đau răng, đau cơ, đau bụng kinh). Hạ sốt do cảm cúm và các bệnh nhiễm trùng."
            self?.contraindications = "Người mẫn cảm với paracetamol. Suy gan nặng. Nghiện rượu."
            self?.dosage = "Người lớn: 500mg - 1000mg mỗi 4-6 giờ. Tối đa 4000mg/ngày.\nTrẻ em: 10-15mg/kg mỗi 4-6 giờ."
            self?.sideEffects = "Hiếm gặp: phản ứng dị ứng da, phát ban. Rất hiếm: giảm tiểu cầu, bạch cầu."
            self?.drugInteractions = "Cẩn thận khi dùng với warfarin (có thể tăng tác dụng chống đông). Rượu làm tăng nguy cơ tổn thương gan."
            self?.pregnancyWarning = "Có thể dùng trong thai kỳ khi cần thiết. Theo dõi khi cho con bú vì thuốc có thể tiết qua sữa mẹ."
            self?.storage = "Bảo quản ở nhiệt độ dưới 30°C, nơi khô ráo, tránh ánh sáng trực tiếp."
            
            self?.isLoading = false
        }
    }
}

// MARK: - Models

struct DrugSearchResult: Identifiable {
    let id: String
    let name: String
    let activeIngredient: String?
    let therapeuticClass: String?
}

// MARK: - Flow Layout Helper
struct FlowLayout: Layout {
    var spacing: CGFloat = 8
    
    func sizeThatFits(proposal: ProposedViewSize, subviews: Subviews, cache: inout ()) -> CGSize {
        let result = arrange(proposal: proposal, subviews: subviews)
        return result.size
    }
    
    func placeSubviews(in bounds: CGRect, proposal: ProposedViewSize, subviews: Subviews, cache: inout ()) {
        let result = arrange(proposal: proposal, subviews: subviews)
        for (index, position) in result.positions.enumerated() {
            subviews[index].place(at: CGPoint(x: bounds.minX + position.x, y: bounds.minY + position.y), proposal: .unspecified)
        }
    }
    
    private func arrange(proposal: ProposedViewSize, subviews: Subviews) -> (size: CGSize, positions: [CGPoint]) {
        var positions: [CGPoint] = []
        var currentX: CGFloat = 0
        var currentY: CGFloat = 0
        var lineHeight: CGFloat = 0
        let maxWidth = proposal.width ?? .infinity
        
        for subview in subviews {
            let size = subview.sizeThatFits(.unspecified)
            
            if currentX + size.width > maxWidth && currentX > 0 {
                currentX = 0
                currentY += lineHeight + spacing
                lineHeight = 0
            }
            
            positions.append(CGPoint(x: currentX, y: currentY))
            lineHeight = max(lineHeight, size.height)
            currentX += size.width + spacing
        }
        
        return (CGSize(width: maxWidth, height: currentY + lineHeight), positions)
    }
}

#Preview {
    DrugReferenceView()
        .environmentObject(ThemeManager())
}
