import Foundation
import SwiftUI
#if canImport(shared)
import shared
#endif

/// Bridge between iOS app and KMP shared module
/// Provides Swift-friendly wrappers around Kotlin code
/// NOTE: Full functionality requires shared module to be compiled for iOS
final class SharedBridge {
    static let shared = SharedBridge()
    
    private var isInitialized = false
    
    private init() {
        initialize()
    }
    
    private func initialize() {
        #if canImport(shared)
        // Initialize shared SDK
        SharedSDKKt.doInitialize()
        isInitialized = true
        #else
        // Shared module not available (Windows development)
        print("[SharedBridge] Shared module not available. Using mock implementations.")
        isInitialized = false
        #endif
    }
    
    // MARK: - Drug Interaction Checker
    
    /// Check for drug interactions between medicines
    func checkDrugInteractions(medicineNames: [String]) -> [DrugInteraction] {
        guard medicineNames.count >= 2 else { return [] }
        
        #if canImport(shared)
        let checker = DrugInteractionChecker()
        let kotlinResult = checker.checkInteractions(medicines: medicineNames)
        return kotlinResult.map { interaction in
            DrugInteraction(
                medicine1: interaction.medicine1,
                medicine2: interaction.medicine2,
                severity: InteractionSeverity(rawValue: interaction.severity.name) ?? .low,
                description: interaction.description_
            )
        }
        #else
        // Mock implementation for development
        return mockDrugInteractions(medicineNames)
        #endif
    }
    
    // MARK: - Allergy Warning Checker
    
    /// Check for allergy warnings
    func checkAllergyWarnings(
        medicineIngredient: String,
        memberAllergies: [String]
    ) -> AllergyWarningResult {
        guard !memberAllergies.isEmpty else {
            return AllergyWarningResult(hasWarning: false, matchedAllergies: [], warningMessage: nil)
        }
        
        #if canImport(shared)
        let checker = AllergyWarningChecker()
        let result = checker.check(
            ingredient: medicineIngredient,
            allergies: memberAllergies
        )
        return AllergyWarningResult(
            hasWarning: result.hasWarning,
            matchedAllergies: Array(result.matchedAllergies),
            warningMessage: result.warningMessage
        )
        #else
        // Mock implementation
        return mockAllergyCheck(medicineIngredient, memberAllergies)
        #endif
    }
    
    // MARK: - Dose Safety Checker
    
    /// Check if dosage is safe for member
    func checkDoseSafety(
        medicineName: String,
        dosage: Double,
        memberAgeYears: Int?,
        memberWeightKg: Double?,
        isPregnant: Bool,
        isBreastfeeding: Bool
    ) -> DoseSafetyResult {
        #if canImport(shared)
        let checker = DoseSafetyChecker()
        let result = checker.checkSafety(
            medicine: medicineName,
            dosage: dosage,
            ageYears: memberAgeYears.map { KotlinInt(value: Int32($0)) },
            weightKg: memberWeightKg.map { KotlinDouble(value: $0) },
            isPregnant: isPregnant,
            isBreastfeeding: isBreastfeeding
        )
        return DoseSafetyResult(
            isSafe: result.isSafe,
            warnings: Array(result.warnings),
            recommendations: Array(result.recommendations)
        )
        #else
        // Mock implementation
        return mockDoseSafety(medicineName, dosage, memberAgeYears, isPregnant, isBreastfeeding)
        #endif
    }
    
    // MARK: - Prescription Parser
    
    /// Parse prescription text from OCR
    func parsePrescription(ocrText: String) -> ParsedPrescription {
        guard !ocrText.isEmpty else {
            return ParsedPrescription(medicines: [], patientName: nil, doctorName: nil, date: nil, diagnosis: nil)
        }
        
        #if canImport(shared)
        let parser = PrescriptionParser()
        let result = parser.parse(text: ocrText)
        return ParsedPrescription(
            medicines: result.medicines.map { med in
                ParsedMedicine(
                    name: med.name,
                    dosage: med.dosage,
                    frequency: med.frequency,
                    duration: med.duration,
                    notes: med.notes
                )
            },
            patientName: result.patientName,
            doctorName: result.doctorName,
            date: result.date,
            diagnosis: result.diagnosis
        )
        #else
        // Mock implementation
        return mockParsePrescription(ocrText)
        #endif
    }
    
    // MARK: - Health Twin Helper
    
    /// Get health recommendations for member
    func getHealthRecommendations(
        memberConditions: [String],
        currentMedicines: [String]
    ) -> [HealthRecommendation] {
        #if canImport(shared)
        let helper = HealthTwinHelper()
        let result = helper.getRecommendations(
            conditions: memberConditions,
            medicines: currentMedicines
        )
        return result.map { rec in
            HealthRecommendation(
                type: RecommendationType(rawValue: rec.type.name) ?? .info,
                title: rec.title,
                description: rec.description_,
                priority: Int(rec.priority)
            )
        }
        #else
        // Mock implementation
        return []
        #endif
    }
    
    // MARK: - Mock Implementations (for development without shared module)
    
    private func mockDrugInteractions(_ medicines: [String]) -> [DrugInteraction] {
        // Simple mock: check for common known interactions
        var interactions: [DrugInteraction] = []
        
        let lowercased = medicines.map { $0.lowercased() }
        
        if lowercased.contains(where: { $0.contains("ibuprofen") }) &&
           lowercased.contains(where: { $0.contains("aspirin") }) {
            interactions.append(DrugInteraction(
                medicine1: "Ibuprofen",
                medicine2: "Aspirin",
                severity: .moderate,
                description: "Có thể làm tăng nguy cơ chảy máu dạ dày"
            ))
        }
        
        if lowercased.contains(where: { $0.contains("warfarin") }) &&
           lowercased.contains(where: { $0.contains("aspirin") }) {
            interactions.append(DrugInteraction(
                medicine1: "Warfarin",
                medicine2: "Aspirin",
                severity: .high,
                description: "Tăng nguy cơ chảy máu nghiêm trọng"
            ))
        }
        
        return interactions
    }
    
    private func mockAllergyCheck(_ ingredient: String, _ allergies: [String]) -> AllergyWarningResult {
        let lowercasedIngredient = ingredient.lowercased()
        let matchedAllergies = allergies.filter { allergy in
            lowercasedIngredient.contains(allergy.lowercased()) ||
            allergy.lowercased().contains(lowercasedIngredient)
        }
        
        if !matchedAllergies.isEmpty {
            return AllergyWarningResult(
                hasWarning: true,
                matchedAllergies: matchedAllergies,
                warningMessage: "Cảnh báo: Thành viên có thể dị ứng với \(matchedAllergies.joined(separator: ", "))"
            )
        }
        
        return AllergyWarningResult(hasWarning: false, matchedAllergies: [], warningMessage: nil)
    }
    
    private func mockDoseSafety(
        _ medicineName: String,
        _ dosage: Double,
        _ ageYears: Int?,
        _ isPregnant: Bool,
        _ isBreastfeeding: Bool
    ) -> DoseSafetyResult {
        var warnings: [String] = []
        var recommendations: [String] = []
        
        // Check for children
        if let age = ageYears, age < 12 {
            if medicineName.lowercased().contains("aspirin") {
                warnings.append("Aspirin không khuyến cáo cho trẻ dưới 12 tuổi")
            }
            if dosage > 250 && medicineName.lowercased().contains("paracetamol") {
                recommendations.append("Liều lượng có thể cần điều chỉnh theo cân nặng trẻ")
            }
        }
        
        // Check for pregnancy
        if isPregnant {
            if medicineName.lowercased().contains("ibuprofen") {
                warnings.append("Ibuprofen không khuyến cáo trong 3 tháng cuối thai kỳ")
            }
            recommendations.append("Tham khảo ý kiến bác sĩ trước khi dùng thuốc khi mang thai")
        }
        
        // Check for breastfeeding
        if isBreastfeeding {
            recommendations.append("Một số thuốc có thể truyền qua sữa mẹ, tham khảo bác sĩ")
        }
        
        return DoseSafetyResult(
            isSafe: warnings.isEmpty,
            warnings: warnings,
            recommendations: recommendations
        )
    }
    
    private func mockParsePrescription(_ text: String) -> ParsedPrescription {
        // Very simple mock parser
        var medicines: [ParsedMedicine] = []
        
        // Look for common patterns like "1. Medicine 500mg"
        let lines = text.components(separatedBy: .newlines)
        for line in lines {
            let trimmed = line.trimmingCharacters(in: .whitespaces)
            if trimmed.first?.isNumber == true || trimmed.hasPrefix("-") {
                let cleaned = trimmed.drop(while: { $0.isNumber || $0 == "." || $0 == "-" || $0 == " " })
                if !cleaned.isEmpty {
                    medicines.append(ParsedMedicine(
                        name: String(cleaned),
                        dosage: nil,
                        frequency: nil,
                        duration: nil,
                        notes: nil
                    ))
                }
            }
        }
        
        return ParsedPrescription(
            medicines: medicines,
            patientName: nil,
            doctorName: nil,
            date: nil,
            diagnosis: nil
        )
    }
}

// MARK: - Swift Models

struct DrugInteraction: Identifiable, Equatable {
    let id = UUID()
    let medicine1: String
    let medicine2: String
    let severity: InteractionSeverity
    let description: String
    
    var severityColor: Color {
        switch severity {
        case .low: return .green
        case .moderate: return .yellow
        case .high: return .orange
        case .critical: return .red
        }
    }
    
    static func == (lhs: DrugInteraction, rhs: DrugInteraction) -> Bool {
        lhs.medicine1 == rhs.medicine1 && lhs.medicine2 == rhs.medicine2
    }
}

enum InteractionSeverity: String, CaseIterable {
    case low = "LOW"
    case moderate = "MODERATE"
    case high = "HIGH"
    case critical = "CRITICAL"
    
    var displayColor: String {
        switch self {
        case .low: return "green"
        case .moderate: return "yellow"
        case .high: return "orange"
        case .critical: return "red"
        }
    }
    
    var localizedName: String {
        switch self {
        case .low: return "Thấp"
        case .moderate: return "Trung bình"
        case .high: return "Cao"
        case .critical: return "Nghiêm trọng"
        }
    }
}

struct AllergyWarningResult {
    let hasWarning: Bool
    let matchedAllergies: [String]
    let warningMessage: String?
}

struct DoseSafetyResult {
    let isSafe: Bool
    let warnings: [String]
    let recommendations: [String]
}

struct ParsedPrescription {
    let medicines: [ParsedMedicine]
    let patientName: String?
    let doctorName: String?
    let date: String?
    let diagnosis: String?
    
    var isEmpty: Bool {
        medicines.isEmpty && patientName == nil && doctorName == nil
    }
}

struct ParsedMedicine: Identifiable, Equatable {
    let id = UUID()
    let name: String
    let dosage: String?
    let frequency: String?
    let duration: String?
    let notes: String?
    
    static func == (lhs: ParsedMedicine, rhs: ParsedMedicine) -> Bool {
        lhs.name == rhs.name
    }
}

struct HealthRecommendation: Identifiable {
    let id = UUID()
    let type: RecommendationType
    let title: String
    let description: String
    let priority: Int
}

enum RecommendationType: String, CaseIterable {
    case warning = "WARNING"
    case info = "INFO"
    case suggestion = "SUGGESTION"
    
    var iconName: String {
        switch self {
        case .warning: return "exclamationmark.triangle.fill"
        case .info: return "info.circle.fill"
        case .suggestion: return "lightbulb.fill"
        }
    }
}
