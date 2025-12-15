import SwiftUI

struct HomeView: View {
    @EnvironmentObject var themeManager: ThemeManager
    @EnvironmentObject var navigationRouter: NavigationRouter
    @StateObject private var viewModel = HomeViewModel()
    @State private var selectedCabinetId: Int64? = nil
    @State private var showAddMedicine = false
    @State private var searchText = ""
    
    var body: some View {
        NavigationStack {
            ZStack {
                themeManager.backgroundGradient
                    .ignoresSafeArea()
                
                if viewModel.isLoading {
                    LoadingView()
                } else {
                    ScrollView {
                        VStack(spacing: 16) {
                            headerSection
                            cabinetSelectorSection
                            quickActionsSection
                            medicinesSection
                        }
                        .padding()
                    }
                    .refreshable {
                        await viewModel.refresh()
                    }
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
                    .environmentObject(themeManager)
            }
            .sheet(isPresented: $viewModel.showAddCabinet) {
                AddCabinetView()
                    .environmentObject(themeManager)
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
                ForEach(viewModel.cabinets) { cabinet in
                    CabinetChip(
                        name: cabinet.name,
                        count: cabinet.medicineCount,
                        isSelected: selectedCabinetId == cabinet.id,
                        action: { 
                            withAnimation {
                                selectedCabinetId = selectedCabinetId == cabinet.id ? nil : cabinet.id
                            }
                        }
                    )
                }
                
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
                // Navigate to scan tab
            }
            
            QuickActionCard(
                icon: "cross.case",
                title: L10n.Home.emergencyKit,
                color: .red
            ) {
                navigationRouter.navigate(to: .emergencyKit)
            }
            
            QuickActionCard(
                icon: "book.closed",
                title: L10n.Home.drugReference,
                color: .purple
            ) {
                navigationRouter.navigate(to: .drugReference)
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
                    ForEach(HomeViewModel.MedicineFilter.allCases, id: \.self) { filter in
                        Button(filter.label) {
                            viewModel.filter = filter
                        }
                    }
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
                    message: L10n.Home.noMedicinesDesc,
                    action: { showAddMedicine = true },
                    actionLabel: L10n.add
                )
            } else {
                ForEach(filteredMedicines) { medicine in
                    MedicineCard(medicine: medicine) {
                        navigationRouter.navigate(to: .medicineDetail(id: medicine.id))
                    }
                }
            }
        }
    }
    
    private var filteredMedicines: [MedicineItem] {
        if searchText.isEmpty {
            return viewModel.filteredMedicines
        }
        return viewModel.filteredMedicines.filter { medicine in
            medicine.name.localizedCaseInsensitiveContains(searchText) ||
            medicine.activeIngredient.localizedCaseInsensitiveContains(searchText)
        }
    }
}

// MARK: - Cabinet Chip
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
                Capsule()
                    .fill(isSelected ? themeManager.primaryColor : themeManager.surfaceColor.opacity(0.8))
            )
        }
        .buttonStyle(.plain)
    }
}

// MARK: - Quick Action Card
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
                        .minimumScaleFactor(0.8)
                }
                .frame(maxWidth: .infinity)
                .padding(.vertical, 16)
            }
        }
        .buttonStyle(.plain)
    }
}

#Preview {
    HomeView()
        .environmentObject(ThemeManager())
        .environmentObject(NavigationRouter())
}
