import Foundation

/// Repository protocol for Cabinet operations
protocol CabinetRepository {
    func getAllCabinets() async throws -> [Cabinet]
    func getCabinet(id: Int64) async throws -> Cabinet?
    func createCabinet(name: String, icon: String?) async throws -> Int64
    func updateCabinet(_ cabinet: Cabinet) async throws
    func deleteCabinet(id: Int64) async throws
}

/// Repository protocol for Medicine operations
protocol MedicineRepository {
    func getAllMedicines(cabinetId: Int64?) async throws -> [Medicine]
    func getMedicine(id: Int64) async throws -> Medicine?
    func createMedicine(_ medicine: Medicine) async throws -> Int64
    func updateMedicine(_ medicine: Medicine) async throws
    func deleteMedicine(id: Int64) async throws
    func searchMedicines(query: String) async throws -> [Medicine]
    func getMedicinesExpiringSoon(days: Int) async throws -> [Medicine]
    func getExpiredMedicines() async throws -> [Medicine]
    func getLowStockMedicines() async throws -> [Medicine]
}

/// Repository protocol for Schedule operations
protocol ScheduleRepository {
    func getAllSchedules(memberId: Int64?) async throws -> [MedicineSchedule]
    func getSchedulesForDate(_ date: Date) async throws -> [MedicineSchedule]
    func getSchedule(id: Int64) async throws -> MedicineSchedule?
    func createSchedule(_ schedule: MedicineSchedule) async throws -> Int64
    func updateSchedule(_ schedule: MedicineSchedule) async throws
    func deleteSchedule(id: Int64) async throws
    func markScheduleCompleted(id: Int64, completed: Bool) async throws
}

/// Repository protocol for Member operations
protocol MemberRepository {
    func getAllMembers() async throws -> [Member]
    func getMember(id: Int64) async throws -> Member?
    func createMember(_ member: Member) async throws -> Int64
    func updateMember(_ member: Member) async throws
    func deleteMember(id: Int64) async throws
}

/// Repository protocol for Inventory operations
protocol InventoryRepository {
    func getInventory(medicineId: Int64) async throws -> Inventory?
    func updateQuantity(medicineId: Int64, delta: Int) async throws
    func setQuantity(medicineId: Int64, quantity: Int) async throws
}

// MARK: - Domain Models

struct Cabinet: Identifiable, Equatable {
    let id: Int64
    var name: String
    var icon: String?
    var medicineCount: Int
    let createdAt: Date
}

struct Medicine: Identifiable, Equatable {
    let id: Int64
    var name: String
    var activeIngredient: String?
    var category: MedicineCategory
    var form: MedicineForm
    var cabinetId: Int64
    var quantity: Int
    var unit: String
    var expiryDate: Date?
    var lowStockThreshold: Int
    var notes: String?
    let createdAt: Date
    
    var isExpired: Bool {
        guard let expiry = expiryDate else { return false }
        return expiry < Date()
    }
    
    var isExpiringSoon: Bool {
        guard let expiry = expiryDate else { return false }
        let thirtyDaysFromNow = Calendar.current.date(byAdding: .day, value: 30, to: Date()) ?? Date()
        return expiry <= thirtyDaysFromNow && expiry > Date()
    }
    
    var isLowStock: Bool {
        quantity <= lowStockThreshold
    }
}

enum MedicineCategory: String, CaseIterable {
    case painRelief = "PAIN_RELIEF"
    case antibiotic = "ANTIBIOTIC"
    case vitamin = "VITAMIN"
    case cough = "COUGH"
    case digestive = "DIGESTIVE"
    case allergy = "ALLERGY"
    case heart = "HEART"
    case diabetes = "DIABETES"
    case other = "OTHER"
    
    var localizedName: String {
        switch self {
        case .painRelief: return L10n.Category.painRelief
        case .antibiotic: return L10n.Category.antibiotic
        case .vitamin: return L10n.Category.vitamin
        case .cough: return L10n.Category.cough
        case .digestive: return L10n.Category.digestive
        case .allergy: return L10n.Category.allergy
        case .heart: return L10n.Category.heart
        case .diabetes: return L10n.Category.diabetes
        case .other: return L10n.Category.other
        }
    }
}

enum MedicineForm: String, CaseIterable {
    case tablet = "TABLET"
    case capsule = "CAPSULE"
    case syrup = "SYRUP"
    case powder = "POWDER"
    case injection = "INJECTION"
    case patch = "PATCH"
    case drops = "DROPS"
    case cream = "CREAM"
    
    var localizedName: String {
        switch self {
        case .tablet: return L10n.Form.tablet
        case .capsule: return L10n.Form.capsule
        case .syrup: return L10n.Form.syrup
        case .powder: return L10n.Form.powder
        case .injection: return L10n.Form.injection
        case .patch: return L10n.Form.patch
        case .drops: return L10n.Form.drops
        case .cream: return L10n.Form.cream
        }
    }
    
    var emoji: String {
        switch self {
        case .tablet: return "💊"
        case .capsule: return "💊"
        case .syrup: return "🧴"
        case .powder: return "🧪"
        case .injection: return "💉"
        case .patch: return "🩹"
        case .drops: return "👁️"
        case .cream: return "🧴"
        }
    }
}

struct MedicineSchedule: Identifiable, Equatable {
    let id: Int64
    var medicineId: Int64
    var memberId: Int64?
    var dosage: Double
    var dosageUnit: String
    var timesPerDay: Int
    var reminderTimes: [String]
    var startDate: Date
    var endDate: Date?
    var isOngoing: Bool
    var notes: String?
    var status: ScheduleStatus
    let createdAt: Date
}

enum ScheduleStatus: String {
    case active = "ACTIVE"
    case paused = "PAUSED"
    case completed = "COMPLETED"
}

struct Member: Identifiable, Equatable {
    let id: Int64
    var name: String
    var emoji: String
    var birthYear: Int?
    var weightKg: Double?
    var allergies: [String]
    var conditions: [String]
    var isPregnant: Bool
    var isBreastfeeding: Bool
    let createdAt: Date
    
    var age: Int? {
        guard let birthYear = birthYear else { return nil }
        let currentYear = Calendar.current.component(.year, from: Date())
        return currentYear - birthYear
    }
}

struct Inventory: Identifiable, Equatable {
    let id: Int64
    var medicineId: Int64
    var quantity: Int
    var lastUpdated: Date
}
