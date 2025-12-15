import SwiftUI
import shared

struct HomeView: View {
    @EnvironmentObject var themeManager: ThemeManager
    @StateObject private var viewModel = HomeViewModel()
    @State private var selectedCabinetId: Int64? = nil
    @State private var showAddMedicine = false
    @State private var searchText = ""
    
    var body: some View {
        NavigationStack {
            ZStack {
                themeManager.backgroundGradient
                    .ignoresSafeArea()
                
                ScrollView {
                    VStack(spacing: 16) {
                        // Header
                        headerSection
                        
                        // Cabinet Selector
                        cabinetSelectorSection
                        
                        // Quick Actions
                        quickActionsSection
                        
                        // Medicines List
                        medicinesSection
                    }
                    .padding()
                }
            }
            .navigationTitle(L10n.Home.title)
            .navigationBarTitleDisplayMode(.large)
            .searchable(text: $searchText, prompt: L10n.search)
            .toolbar {
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button(action: { showAddMedicine = true }) {
                        Image(systemName: "plus.circle.fill")
                            .font(.title2)
                            .foregroundColor(themeManager.primaryColor)
                    }
                }
            }
            .sheet(isPresented: $showAddMedicine) {
                AddMedicineView(cabinetId: selectedCabinetId)
            }
        }
    }
    
    // MARK: - Header Section
    private var headerSection: some View {
        HStack {
            VStack(alignment: .leading, spacing: 4) {
                Text(L10n.Home.greeting)
                    .font(themeManager.captionFont())
                    .foregroundColor(themeManager.textSecondaryColor)
                
                Text(L10n.Home.subtitle)
                    .font(themeManager.headlineFont())
                    .foregroundColor(themeManager.textPrimaryColor)
            }
            
            Spacer()
            
            // Stats badge
            GlassCard {
                HStack(spacing: 8) {
                    Image(systemName: "pills.fill")
                        .foregroundColor(themeManager.primaryColor)
                    Text("\(viewModel.totalMedicines)")
                        .font(themeManager.headlineFont())
                        .foregroundColor(themeManager.textPrimaryColor)
                }
                .padding(.horizontal, 12)
                .padding(.vertical, 8)
            }
        }
    }
    
    // MARK: - Cabinet Selector
    private var cabinetSelectorSection: some View {
        ScrollView(.horizontal, showsIndicators: false) {
            HStack(spacing: 12) {
                ForEach(viewModel.cabinets, id: \.id) { cabinet in
                    CabinetChip(
                        name: cabinet.name,
                        count: Int(cabinet.medicineCount),
                        isSelected: selectedCabinetId == cabinet.id,
                        action: { selectedCabinetId = cabinet.id }
                    )
                }
                
                // Add cabinet button
                Button(action: { viewModel.showAddCabinet = true }) {
                    HStack(spacing: 4) {
                        Image(systemName: "plus")
                        Text(L10n.Home.addCabinet)
                    }
                    .font(themeManager.captionFont())
                    .foregroundColor(themeManager.primaryColor)
                    .padding(.horizontal, 16)
                    .padding(.vertical, 10)
                    .background(
                        RoundedRectangle(cornerRadius: 20)
                            .stroke(themeManager.primaryColor, lineWidth: 1.5)
                    )
                }
            }
        }
    }
    
    // MARK: - Quick Actions
    private var quickActionsSection: some View {
        LazyVGrid(columns: [
            GridItem(.flexible()),
            GridItem(.flexible()),
            GridItem(.flexible())
        ], spacing: 12) {
            QuickActionCard(
                icon: "doc.text.viewfinder",
                title: L10n.Home.scanPrescription,
                color: .blue
            ) {
                // Navigate to scan
            }
            
            QuickActionCard(
                icon: "cross.case",
                title: L10n.Home.emergencyKit,
                color: .red
            ) {
                // Navigate to emergency kit
            }
            
            QuickActionCard(
                icon: "book.closed",
                title: L10n.Home.drugReference,
                color: .purple
            ) {
                // Navigate to drug reference
            }
        }
    }
    
    // MARK: - Medicines Section
    private var medicinesSection: some View {
        VStack(alignment: .leading, spacing: 12) {
            HStack {
                Text(L10n.Home.medicinesInCabinet)
                    .font(themeManager.headlineFont())
                    .foregroundColor(themeManager.textPrimaryColor)
                
                Spacer()
                
                Menu {
                    Button(L10n.Home.all) { viewModel.filter = .all }
                    Button(L10n.Home.expiringSoon) { viewModel.filter = .expiringSoon }
                    Button(L10n.Home.expired) { viewModel.filter = .expired }
                    Button(L10n.Home.lowStock) { viewModel.filter = .lowStock }
                } label: {
                    HStack(spacing: 4) {
                        Text(viewModel.filterLabel)
                        Image(systemName: "chevron.down")
                    }
                    .font(themeManager.captionFont())
                    .foregroundColor(themeManager.primaryColor)
                }
            }
            
            if viewModel.filteredMedicines.isEmpty {
                EmptyStateView(
                    icon: "pills",
                    title: L10n.Home.noMedicines,
                    message: L10n.Home.noMedicinesDesc
                )
            } else {
                ForEach(viewModel.filteredMedicines, id: \.id) { medicine in
                    MedicineCard(medicine: medicine)
                }
            }
        }
    }
}

// MARK: - Helper Views
struct CabinetChip: View {
    @EnvironmentObject var themeManager: ThemeManager
    let name: String
    let count: Int
    let isSelected: Bool
    let action: () -> Void
    
    var body: some View {
        Button(action: action) {
            HStack(spacing: 6) {
                Text(name)
                Text("(\(count))")
                    .opacity(0.7)
            }
            .font(.system(size: 14, weight: .medium))
            .foregroundColor(isSelected ? .white : themeManager.textPrimaryColor)
            .padding(.horizontal, 16)
            .padding(.vertical, 10)
            .background(
                Group {
                    if isSelected {
                        Capsule()
                            .fill(themeManager.primaryColor)
                    } else {
                        Capsule()
                            .fill(themeManager.surfaceColor.opacity(0.8))
                    }
                }
            )
        }
    }
}

struct QuickActionCard: View {
    @EnvironmentObject var themeManager: ThemeManager
    let icon: String
    let title: String
    let color: Color
    let action: () -> Void
    
    var body: some View {
        Button(action: action) {
            GlassCard {
                VStack(spacing: 8) {
                    Image(systemName: icon)
                        .font(.system(size: 24))
                        .foregroundColor(color)
                    
                    Text(title)
                        .font(themeManager.captionFont())
                        .foregroundColor(themeManager.textPrimaryColor)
                        .lineLimit(1)
                }
                .frame(maxWidth: .infinity)
                .padding(.vertical, 16)
            }
        }
    }
}

#Preview {
    HomeView()
        .environmentObject(ThemeManager())
        .environmentObject(NavigationRouter())
}
