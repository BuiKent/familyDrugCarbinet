import Foundation
import shared

class HomeViewModel: ObservableObject {
    @Published var cabinets: [CabinetItem] = []
    @Published var medicines: [MedicineItem] = []
    @Published var filteredMedicines: [MedicineItem] = []
    @Published var filter: MedicineFilter = .all
    @Published var showAddCabinet = false
    @Published var totalMedicines: Int = 0
    
    enum MedicineFilter {
        case all, expiringSoon, expired, lowStock
    }
    
    var filterLabel: String {
        switch filter {
        case .all: return "Tất cả"
        case .expiringSoon: return "Sắp hết hạn"
        case .expired: return "Đã hết hạn"
        case .lowStock: return "Sắp hết"
        }
    }
    
    init() {
        loadData()
    }
    
    private func loadData() {
        // TODO: Load from shared SDK
        // For now, use mock data
        cabinets = [
            CabinetItem(id: 1, name: "Tủ thuốc nhà", medicineCount: 12),
            CabinetItem(id: 2, name: "Bé Bi", medicineCount: 5),
            CabinetItem(id: 3, name: "Du lịch", medicineCount: 8)
        ]
        
        medicines = [
            MedicineItem(
                id: 1,
                name: "Paracetamol 500mg",
                activeIngredient: "Paracetamol",
                emoji: "💊",
                categoryColor: .blue,
                quantity: 20,
                unit: "viên",
                expiryText: "Còn 30 ngày",
                isExpired: false,
                isExpiringSoon: true,
                isLowStock: false
            ),
            MedicineItem(
                id: 2,
                name: "Vitamin C 1000mg",
                activeIngredient: "Ascorbic acid",
                emoji: "🍊",
                categoryColor: .orange,
                quantity: 5,
                unit: "viên",
                expiryText: "Còn 90 ngày",
                isExpired: false,
                isExpiringSoon: false,
                isLowStock: true
            )
        ]
        
        filteredMedicines = medicines
        totalMedicines = medicines.count
    }
    
    func applyFilter() {
        switch filter {
        case .all:
            filteredMedicines = medicines
        case .expiringSoon:
            filteredMedicines = medicines.filter { $0.isExpiringSoon }
        case .expired:
            filteredMedicines = medicines.filter { $0.isExpired }
        case .lowStock:
            filteredMedicines = medicines.filter { $0.isLowStock }
        }
    }
}

struct CabinetItem: Identifiable {
    let id: Int64
    let name: String
    let medicineCount: Int
}
