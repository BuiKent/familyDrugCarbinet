import Foundation
import SwiftUI
import AVFoundation

// MARK: - Home View Model
class HomeViewModel: ObservableObject {
    @Published var cabinets: [CabinetItem] = []
    @Published var medicines: [MedicineItem] = []
    @Published var filteredMedicines: [MedicineItem] = []
    @Published var filter: MedicineFilter = .all {
        didSet { applyFilter() }
    }
    @Published var showAddCabinet = false
    @Published var isLoading = false
    @Published var errorMessage: String?
    
    var totalMedicines: Int {
        medicines.count
    }
    
    var filterLabel: String {
        filter.label
    }
    
    enum MedicineFilter: CaseIterable {
        case all, expiringSoon, expired, lowStock
        
        var label: String {
            switch self {
            case .all: return L10n.Home.all
            case .expiringSoon: return L10n.Home.expiringSoon
            case .expired: return L10n.Home.expired
            case .lowStock: return L10n.Home.lowStock
            }
        }
    }
    
    init() {
        loadData()
    }
    
    func loadData() {
        isLoading = true
        
        // TODO: Replace with SharedBridge calls when available
        // Mock data for now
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
            ),
            MedicineItem(
                id: 3,
                name: "Augmentin 625mg",
                activeIngredient: "Amoxicillin + Clavulanic acid",
                emoji: "💊",
                categoryColor: .red,
                quantity: 10,
                unit: "viên",
                expiryText: "Hết hạn",
                isExpired: true,
                isExpiringSoon: false,
                isLowStock: false
            )
        ]
        
        applyFilter()
        isLoading = false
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
    
    func refresh() async {
        loadData()
    }
}

// MARK: - Schedule View Model
class ScheduleViewModel: ObservableObject {
    @Published var todaySchedules: [ScheduleItem] = []
    @Published var upcomingSchedules: [ScheduleItem] = []
    @Published var todayCompletedCount: Int = 0
    @Published var todayTotalCount: Int = 0
    @Published var isLoading = false
    
    init() {
        loadData()
    }
    
    private func loadData() {
        isLoading = true
        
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
        
        updateCounts()
        isLoading = false
    }
    
    private func updateCounts() {
        todayTotalCount = todaySchedules.count
        todayCompletedCount = todaySchedules.filter { $0.isCompleted }.count
    }
    
    func toggleSchedule(_ schedule: ScheduleItem) {
        if let index = todaySchedules.firstIndex(where: { $0.id == schedule.id }) {
            todaySchedules[index].isCompleted.toggle()
            updateCounts()
            
            // TODO: Save to SharedBridge
        }
    }
}

// MARK: - History View Model
class HistoryViewModel: ObservableObject {
    @Published var expiringMedicines: [MedicineExpiry] = []
    @Published var expiredMedicines: [MedicineExpiry] = []
    @Published var topUsedMedicines: [MedicineUsage] = []
    @Published var recentActions: [RecentAction] = []
    @Published var isLoading = false
    
    init() {
        loadData()
    }
    
    private func loadData() {
        isLoading = true
        
        expiringMedicines = [
            MedicineExpiry(id: 1, name: "Paracetamol 500mg", expiryText: "HSD: 15/01/2025", daysText: "30 ngày"),
            MedicineExpiry(id: 2, name: "Augmentin 625mg", expiryText: "HSD: 20/01/2025", daysText: "35 ngày")
        ]
        
        expiredMedicines = []
        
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
        
        isLoading = false
    }
}

// MARK: - Scan View Model
class ScanViewModel: ObservableObject {
    @Published var cameraPermissionGranted = false
    @Published var flashMode: FlashMode = .auto
    @Published var scannedText: String = ""
    @Published var isProcessing = false
    @Published var parsedPrescription: ParsedPrescriptionData?
    
    init() {
        checkCameraPermission()
    }
    
    func checkCameraPermission() {
        // Check camera permission using AVCaptureDevice
        switch AVCaptureDevice.authorizationStatus(for: .video) {
        case .authorized:
            cameraPermissionGranted = true
        case .notDetermined:
            cameraPermissionGranted = false
        default:
            cameraPermissionGranted = false
        }
    }
    
    func requestCameraPermission() {
        AVCaptureDevice.requestAccess(for: .video) { [weak self] granted in
            DispatchQueue.main.async {
                self?.cameraPermissionGranted = granted
            }
        }
    }
    
    func capturePhoto() {
        // Capture photo implementation
        isProcessing = true
        
        // Simulate processing
        DispatchQueue.main.asyncAfter(deadline: .now() + 2) { [weak self] in
            self?.isProcessing = false
        }
    }
    
    func toggleFlash() {
        switch flashMode {
        case .off: flashMode = .on
        case .on: flashMode = .auto
        case .auto: flashMode = .off
        }
    }
    
    func processImage(_ image: UIImage) {
        isProcessing = true
        
        // TODO: Use Vision framework for OCR
        // Then use SharedBridge.parsePrescription()
        
        DispatchQueue.main.asyncAfter(deadline: .now() + 2) { [weak self] in
            self?.isProcessing = false
        }
    }
}

// MARK: - Settings View Model
class SettingsViewModel: ObservableObject {
    @Published var isPremium: Bool = false
    @Published var memberCount: Int = 3
    @Published var currentLanguage: String = "Tiếng Việt"
    @Published var medicineRemindersEnabled: Bool = true
    @Published var expiryAlertsEnabled: Bool = true
    
    var appVersion: String {
        Bundle.main.infoDictionary?["CFBundleShortVersionString"] as? String ?? "1.0.0"
    }
    
    var buildNumber: String {
        Bundle.main.infoDictionary?["CFBundleVersion"] as? String ?? "1"
    }
    
    init() {
        loadSettings()
    }
    
    private func loadSettings() {
        isPremium = UserDefaults.standard.bool(forKey: "isPremium")
        medicineRemindersEnabled = UserDefaults.standard.object(forKey: "medicineRemindersEnabled") as? Bool ?? true
        expiryAlertsEnabled = UserDefaults.standard.object(forKey: "expiryAlertsEnabled") as? Bool ?? true
    }
    
    func saveSettings() {
        UserDefaults.standard.set(medicineRemindersEnabled, forKey: "medicineRemindersEnabled")
        UserDefaults.standard.set(expiryAlertsEnabled, forKey: "expiryAlertsEnabled")
    }
    
    func openAppStore() {
        if let url = URL(string: "https://apps.apple.com/app/id123456789") {
            UIApplication.shared.open(url)
        }
    }
    
    func sendFeedback() {
        if let url = URL(string: "mailto:support@superkent.com?subject=Family%20Drug%20Cabinet%20Feedback") {
            UIApplication.shared.open(url)
        }
    }
}

// MARK: - Premium View Model
class PremiumViewModel: ObservableObject {
    @Published var isLoading = false
    @Published var isPurchased = false
    @Published var errorMessage: String?
    
    var priceText: String {
        // TODO: Get from StoreKit
        "99.000đ"
    }
    
    func purchase() {
        isLoading = true
        errorMessage = nil
        
        // TODO: Implement StoreKit 2 purchase
        DispatchQueue.main.asyncAfter(deadline: .now() + 2) { [weak self] in
            self?.isLoading = false
            // self?.isPurchased = true
        }
    }
    
    func restorePurchases() {
        isLoading = true
        errorMessage = nil
        
        // TODO: Implement StoreKit 2 restore
        DispatchQueue.main.asyncAfter(deadline: .now() + 2) { [weak self] in
            self?.isLoading = false
        }
    }
}

// MARK: - Add Medicine View Model
class AddMedicineViewModel: ObservableObject {
    @Published var currentStep = 0
    @Published var medicineName = ""
    @Published var selectedCategory: String
    @Published var selectedForm: String
    @Published var ingredientSearch = ""
    @Published var selectedIngredient: String?
    @Published var manualIngredient = ""
    @Published var quantityText = "10"
    @Published var expiryDate = Date().addingTimeInterval(365 * 24 * 60 * 60)
    @Published var lowStockThreshold = "5"
    @Published var notes = ""
    @Published var isSaving = false
    @Published var errorMessage: String?
    
    let categories: [String]
    let suggestedIngredients = ["Paracetamol", "Ibuprofen", "Amoxicillin", "Vitamin C", "Vitamin D3", "Aspirin", "Omeprazole"]
    
    struct MedicineFormData {
        let emoji: String
        let name: String
    }
    
    let medicineFormsData: [MedicineFormData]
    
    var quantityUnit: String {
        switch selectedForm {
        case L10n.Form.tablet, L10n.Form.capsule: return "viên"
        case L10n.Form.syrup: return "ml"
        case L10n.Form.powder: return "gói"
        case L10n.Form.injection: return "ống"
        case L10n.Form.drops: return "ml"
        case L10n.Form.cream: return "tuýp"
        default: return "đơn vị"
        }
    }
    
    var canProceed: Bool {
        switch currentStep {
        case 0: return !medicineName.trimmingCharacters(in: .whitespaces).isEmpty
        case 1: return selectedIngredient != nil || !manualIngredient.trimmingCharacters(in: .whitespaces).isEmpty
        default: return true
        }
    }
    
    var canSave: Bool {
        !medicineName.trimmingCharacters(in: .whitespaces).isEmpty && 
        Int(quantityText) != nil &&
        Int(quantityText)! >= 0
    }
    
    init() {
        categories = [
            L10n.Category.painRelief,
            L10n.Category.antibiotic,
            L10n.Category.vitamin,
            L10n.Category.cough,
            L10n.Category.digestive,
            L10n.Category.allergy,
            L10n.Category.heart,
            L10n.Category.diabetes,
            L10n.Category.other
        ]
        selectedCategory = L10n.Category.painRelief
        
        medicineFormsData = [
            MedicineFormData(emoji: "💊", name: L10n.Form.tablet),
            MedicineFormData(emoji: "💊", name: L10n.Form.capsule),
            MedicineFormData(emoji: "🧴", name: L10n.Form.syrup),
            MedicineFormData(emoji: "🧪", name: L10n.Form.powder),
            MedicineFormData(emoji: "💉", name: L10n.Form.injection),
            MedicineFormData(emoji: "🩹", name: L10n.Form.patch),
            MedicineFormData(emoji: "👁️", name: L10n.Form.drops),
            MedicineFormData(emoji: "🧴", name: L10n.Form.cream)
        ]
        selectedForm = L10n.Form.tablet
    }
    
    func nextStep() {
        guard currentStep < 2 else { return }
        withAnimation {
            currentStep += 1
        }
    }
    
    func previousStep() {
        guard currentStep > 0 else { return }
        withAnimation {
            currentStep -= 1
        }
    }
    
    func selectIngredient(_ ingredient: String) {
        selectedIngredient = ingredient
        manualIngredient = ""
    }
    
    func clearIngredient() {
        selectedIngredient = nil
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
    
    func saveMedicine() async -> Bool {
        guard canSave else { return false }
        
        isSaving = true
        errorMessage = nil
        
        // TODO: Save using SharedBridge
        try? await Task.sleep(nanoseconds: 1_000_000_000)
        
        isSaving = false
        return true
    }
}

// MARK: - Add Schedule View Model
class AddScheduleViewModel: ObservableObject {
    @Published var availableMedicines: [MedicineOption] = []
    @Published var members: [MemberOption] = []
    @Published var selectedMedicineId: Int64?
    @Published var dosage = "1"
    @Published var dosageUnit = "viên"
    @Published var timesPerDay = 1 {
        didSet { adjustReminderTimes() }
    }
    @Published var reminderTimes: [Date] = [Date()]
    @Published var isOngoing = false
    @Published var durationDaysText = "7"
    @Published var selectedMemberId: Int64?
    @Published var isSaving = false
    
    var canSave: Bool {
        selectedMedicineId != nil && 
        !dosage.trimmingCharacters(in: .whitespaces).isEmpty &&
        Double(dosage) != nil
    }
    
    init() {
        loadData()
    }
    
    private func loadData() {
        // TODO: Load from SharedBridge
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
    
    private func adjustReminderTimes() {
        while reminderTimes.count < timesPerDay {
            reminderTimes.append(Date())
        }
        while reminderTimes.count > timesPerDay {
            reminderTimes.removeLast()
        }
    }
    
    func selectMedicine(_ medicine: MedicineOption) {
        selectedMedicineId = medicine.id
        dosageUnit = medicine.unit
    }
    
    func reminderTimeBinding(for index: Int) -> Binding<Date> {
        Binding(
            get: { [weak self] in
                guard let self = self, index < self.reminderTimes.count else { return Date() }
                return self.reminderTimes[index]
            },
            set: { [weak self] newValue in
                guard let self = self else { return }
                while self.reminderTimes.count <= index {
                    self.reminderTimes.append(Date())
                }
                self.reminderTimes[index] = newValue
            }
        )
    }
    
    func saveSchedule() async -> Bool {
        guard canSave else { return false }
        
        isSaving = true
        
        // TODO: Save using SharedBridge
        try? await Task.sleep(nanoseconds: 1_000_000_000)
        
        isSaving = false
        return true
    }
}

// MARK: - Members View Model
class MembersViewModel: ObservableObject {
    @Published var members: [FamilyMember] = []
    @Published var isLoading = false
    
    init() {
        loadData()
    }
    
    func loadData() {
        isLoading = true
        
        // TODO: Load from SharedBridge
        members = [
            FamilyMember(id: 1, name: "Bé Bi", emoji: "👶", age: 3, allergies: "", isPregnant: false, isBreastfeeding: false),
            FamilyMember(id: 2, name: "Bé An", emoji: "👧", age: 7, allergies: "Penicillin", isPregnant: false, isBreastfeeding: false),
            FamilyMember(id: 3, name: "Mẹ", emoji: "👩", age: 35, allergies: "", isPregnant: false, isBreastfeeding: true)
        ]
        
        isLoading = false
    }
    
    func deleteMember(id: Int64) async -> Bool {
        // TODO: Delete using SharedBridge
        members.removeAll { $0.id == id }
        return true
    }
}

// MARK: - Supporting Types

struct CabinetItem: Identifiable {
    let id: Int64
    let name: String
    let medicineCount: Int
}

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

struct MedicineItem: Identifiable {
    let id: Int64
    let name: String
    let activeIngredient: String
    let emoji: String
    let categoryColor: Color
    let quantity: Int
    let unit: String
    let expiryText: String
    let isExpired: Bool
    let isExpiringSoon: Bool
    let isLowStock: Bool
}

struct ScheduleItem: Identifiable {
    let id: Int64
    let medicineName: String
    let dosage: String
    let dosageUnit: String
    let time: String
    let memberName: String?
    var isCompleted: Bool
}

struct MedicineExpiry: Identifiable {
    let id: Int64
    let name: String
    let expiryText: String
    let daysText: String
}

struct MedicineUsage: Identifiable {
    let id: Int64
    let name: String
    let rank: Int
    let usageCount: Int
    let usagePercentage: Double
}

struct RecentAction: Identifiable {
    let id: Int64
    let icon: String
    let title: String
    let subtitle: String
    let timeAgo: String
}

struct FamilyMember: Identifiable {
    let id: Int64
    let name: String
    let emoji: String
    let age: Int?
    let allergies: String
    let isPregnant: Bool
    let isBreastfeeding: Bool
}

struct ParsedPrescriptionData: Identifiable {
    let id = UUID()
    let patientName: String?
    let doctorName: String?
    let date: String?
    let medicines: [ParsedMedicineData]
}

struct ParsedMedicineData: Identifiable {
    let id = UUID()
    let name: String
    let dosage: String?
    let frequency: String?
    let duration: String?
}

enum FlashMode: String, CaseIterable {
    case off, on, auto
    
    var icon: String {
        switch self {
        case .off: return "bolt.slash.fill"
        case .on: return "bolt.fill"
        case .auto: return "bolt.badge.a.fill"
        }
    }
    
    var label: String {
        switch self {
        case .off: return L10n.Scan.flashOff
        case .on: return L10n.Scan.flashOn
        case .auto: return L10n.Scan.flashAuto
        }
    }
}

