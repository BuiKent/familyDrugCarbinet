import Foundation
import SwiftUI

class ScheduleViewModel: ObservableObject {
    @Published var todaySchedules: [ScheduleItem] = []
    @Published var upcomingSchedules: [ScheduleItem] = []
    @Published var todayCompletedCount: Int = 0
    @Published var todayTotalCount: Int = 0
    
    init() {
        loadData()
    }
    
    private func loadData() {
        // Mock data
        todaySchedules = [
            ScheduleItem(
                id: 1,
                medicineName: "Paracetamol 500mg",
                dosage: "1",
                dosageUnit: "viên",
                time: "08:00",
                memberName: "Bé Bi",
                isCompleted: true
            ),
            ScheduleItem(
                id: 2,
                medicineName: "Vitamin C",
                dosage: "1",
                dosageUnit: "viên",
                time: "12:00",
                memberName: nil,
                isCompleted: false
            ),
            ScheduleItem(
                id: 3,
                medicineName: "Paracetamol 500mg",
                dosage: "1",
                dosageUnit: "viên",
                time: "20:00",
                memberName: "Bé Bi",
                isCompleted: false
            )
        ]
        
        upcomingSchedules = [
            ScheduleItem(
                id: 4,
                medicineName: "Thuốc ho Prospan",
                dosage: "5",
                dosageUnit: "ml",
                time: "08:00",
                memberName: "Bé An",
                isCompleted: false
            )
        ]
        
        todayTotalCount = todaySchedules.count
        todayCompletedCount = todaySchedules.filter { $0.isCompleted }.count
    }
    
    func toggleSchedule(_ schedule: ScheduleItem) {
        if let index = todaySchedules.firstIndex(where: { $0.id == schedule.id }) {
            todaySchedules[index].isCompleted.toggle()
            todayCompletedCount = todaySchedules.filter { $0.isCompleted }.count
        }
    }
}

class HistoryViewModel: ObservableObject {
    @Published var expiringMedicines: [MedicineExpiry] = []
    @Published var expiredMedicines: [MedicineExpiry] = []
    @Published var topUsedMedicines: [MedicineUsage] = []
    @Published var recentActions: [RecentAction] = []
    
    init() {
        loadData()
    }
    
    private func loadData() {
        expiringMedicines = [
            MedicineExpiry(id: 1, name: "Paracetamol 500mg", expiryText: "HSD: 15/01/2025", daysText: "30 ngày"),
            MedicineExpiry(id: 2, name: "Augmentin 625mg", expiryText: "HSD: 20/01/2025", daysText: "35 ngày")
        ]
        
        topUsedMedicines = [
            MedicineUsage(id: 1, name: "Paracetamol 500mg", rank: 1, usageCount: 45, usagePercentage: 1.0),
            MedicineUsage(id: 2, name: "Vitamin C 1000mg", rank: 2, usageCount: 30, usagePercentage: 0.67),
            MedicineUsage(id: 3, name: "Ibuprofen 400mg", rank: 3, usageCount: 15, usagePercentage: 0.33)
        ]
        
        recentActions = [
            RecentAction(id: 1, icon: "pills.fill", title: "Đã uống Paracetamol", subtitle: "Bé Bi - 1 viên", timeAgo: "5 phút trước"),
            RecentAction(id: 2, icon: "plus.circle.fill", title: "Thêm thuốc mới", subtitle: "Augmentin 625mg", timeAgo: "2 giờ trước"),
            RecentAction(id: 3, icon: "arrow.down.circle.fill", title: "Đã trừ tồn kho", subtitle: "Vitamin C -5 viên", timeAgo: "Hôm qua")
        ]
    }
}

class ScanViewModel: ObservableObject {
    @Published var cameraPermissionGranted = false
    @Published var flashMode: FlashMode = .auto
    @Published var scannedText: String = ""
    
    init() {
        checkCameraPermission()
    }
    
    func checkCameraPermission() {
        // Check camera permission
    }
    
    func requestCameraPermission() {
        // Request camera permission
    }
    
    func capturePhoto() {
        // Capture photo
    }
    
    func toggleFlash() {
        switch flashMode {
        case .off: flashMode = .on
        case .on: flashMode = .auto
        case .auto: flashMode = .off
        }
    }
}

class SettingsViewModel: ObservableObject {
    @Published var isPremium = false
    @Published var memberCount = 3
    @Published var currentLanguage = "Tiếng Việt"
    @Published var medicineRemindersEnabled = true
    @Published var expiryAlertsEnabled = true
    @Published var appVersion = "1.0.0"
}

class PremiumViewModel: ObservableObject {
    @Published var isLoading = false
    @Published var priceText = "99.000đ"
    
    func purchase() {
        isLoading = true
        // Implement StoreKit purchase
        DispatchQueue.main.asyncAfter(deadline: .now() + 2) {
            self.isLoading = false
        }
    }
    
    func restorePurchases() {
        // Implement StoreKit restore
    }
}

class AddMedicineViewModel: ObservableObject {
    @Published var currentStep = 0
    @Published var medicineName = ""
    @Published var selectedCategory = "Thuốc giảm đau"
    @Published var selectedForm = "Viên nén"
    @Published var ingredientSearch = ""
    @Published var selectedIngredient: String?
    @Published var manualIngredient = ""
    @Published var quantityText = "10"
    @Published var expiryDate = Date().addingTimeInterval(365 * 24 * 60 * 60)
    @Published var lowStockThreshold = "5"
    @Published var notes = ""
    
    let categories = ["Thuốc giảm đau", "Thuốc kháng sinh", "Vitamin", "Thuốc ho", "Thuốc tiêu hóa", "Khác"]
    let suggestedIngredients = ["Paracetamol", "Ibuprofen", "Amoxicillin", "Vitamin C", "Vitamin D3"]
    
    struct MedicineForm {
        let emoji: String
        let name: String
    }
    
    let medicineFormsData = [
        MedicineForm(emoji: "💊", name: "Viên nén"),
        MedicineForm(emoji: "💉", name: "Ống tiêm"),
        MedicineForm(emoji: "🧴", name: "Siro"),
        MedicineForm(emoji: "🧪", name: "Gói bột"),
        MedicineForm(emoji: "🩹", name: "Miếng dán"),
        MedicineForm(emoji: "👁️", name: "Thuốc nhỏ")
    ]
    
    var quantityUnit: String {
        switch selectedForm {
        case "Viên nén": return "viên"
        case "Siro": return "ml"
        case "Gói bột": return "gói"
        case "Ống tiêm": return "ống"
        default: return "đơn vị"
        }
    }
    
    var canProceed: Bool {
        switch currentStep {
        case 0: return !medicineName.isEmpty
        case 1: return selectedIngredient != nil || !manualIngredient.isEmpty
        default: return true
        }
    }
    
    var canSave: Bool {
        !medicineName.isEmpty && Int(quantityText) != nil
    }
    
    func nextStep() {
        if currentStep < 2 {
            currentStep += 1
        }
    }
    
    func selectIngredient(_ ingredient: String) {
        selectedIngredient = ingredient
    }
    
    func incrementQuantity() {
        if let qty = Int(quantityText) {
            quantityText = String(qty + 1)
        }
    }
    
    func decrementQuantity() {
        if let qty = Int(quantityText), qty > 0 {
            quantityText = String(qty - 1)
        }
    }
    
    func saveMedicine() {
        // Save medicine using shared SDK
    }
}

class AddScheduleViewModel: ObservableObject {
    @Published var availableMedicines: [MedicineOption] = []
    @Published var members: [MemberOption] = []
    @Published var selectedMedicineId: Int64?
    @Published var dosage = "1"
    @Published var dosageUnit = "viên"
    @Published var timesPerDay = 1
    @Published var reminderTimes: [Date] = [Date()]
    @Published var isOngoing = false
    @Published var durationDaysText = "7"
    @Published var selectedMemberId: Int64?
    
    var canSave: Bool {
        selectedMedicineId != nil && !dosage.isEmpty
    }
    
    init() {
        loadData()
    }
    
    private func loadData() {
        availableMedicines = [
            MedicineOption(id: 1, name: "Paracetamol 500mg", quantity: 20, unit: "viên"),
            MedicineOption(id: 2, name: "Vitamin C 1000mg", quantity: 15, unit: "viên"),
            MedicineOption(id: 3, name: "Thuốc ho Prospan", quantity: 100, unit: "ml")
        ]
        
        members = [
            MemberOption(id: 1, name: "Bé Bi", emoji: "👶"),
            MemberOption(id: 2, name: "Bé An", emoji: "👧"),
            MemberOption(id: 3, name: "Mẹ", emoji: "👩")
        ]
    }
    
    func selectMedicine(_ medicine: MedicineOption) {
        selectedMedicineId = medicine.id
    }
    
    func reminderTimeBinding(for index: Int) -> Binding<Date> {
        Binding(
            get: {
                index < self.reminderTimes.count ? self.reminderTimes[index] : Date()
            },
            set: { newValue in
                while self.reminderTimes.count <= index {
                    self.reminderTimes.append(Date())
                }
                self.reminderTimes[index] = newValue
            }
        )
    }
    
    func saveSchedule() {
        // Save schedule using shared SDK
    }
}

class MembersViewModel: ObservableObject {
    @Published var members: [FamilyMember] = []
    
    init() {
        loadData()
    }
    
    private func loadData() {
        members = [
            FamilyMember(id: 1, name: "Bé Bi", emoji: "👶", age: 3, allergies: "", isPregnant: false, isBreastfeeding: false),
            FamilyMember(id: 2, name: "Bé An", emoji: "👧", age: 7, allergies: "Penicillin", isPregnant: false, isBreastfeeding: false),
            FamilyMember(id: 3, name: "Mẹ", emoji: "👩", age: 35, allergies: "", isPregnant: false, isBreastfeeding: true)
        ]
    }
}
