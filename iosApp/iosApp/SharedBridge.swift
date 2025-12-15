import Foundation
import shared

/// Bridge between iOS app and KMP shared module
/// This provides Swift-friendly wrappers around Kotlin code
final class SharedBridge {
    static let shared = SharedBridge()
    
    private init() {
        // Initialize shared SDK
        SharedSDKKt.doInitialize()
    }
    
    // MARK: - Drug Interaction Checker
    
    /// Check for drug interactions between medicines
    func checkDrugInteractions(medicineNames: [String]) -> [DrugInteraction] {
        let checker = DrugInteractionChecker()
        // Convert result from Kotlin to Swift model
        let kotlinResult = checker.checkInteractions(medicines: medicineNames)
        return kotlinResult.map { interaction in
            DrugInteraction(
                medicine1: interaction.medicine1,
                medicine2: interaction.medicine2,
                severity: InteractionSeverity(rawValue: interaction.severity.name) ?? .low,
                description: interaction.description_
            )
        }
    }
    
    // MARK: - Allergy Warning Checker
    
    /// Check for allergy warnings
    func checkAllergyWarnings(
        medicineIngredient: String,
        memberAllergies: [String]
    ) -> AllergyWarningResult {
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
    }
    
    // MARK: - Prescription Parser
    
    /// Parse prescription text from OCR
    func parsePrescription(ocrText: String) -> ParsedPrescription {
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
    }
    
    // MARK: - Health Twin Helper
    
    /// Get health recommendations for member
    func getHealthRecommendations(
        memberConditions: [String],
        currentMedicines: [String]
    ) -> [HealthRecommendation] {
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
    }
}

// MARK: - Swift Models

struct DrugInteraction {
    let medicine1: String
    let medicine2: String
    let severity: InteractionSeverity
    let description: String
}

enum InteractionSeverity: String {
    case low = "LOW"
    case moderate = "MODERATE"
    case high = "HIGH"
    case critical = "CRITICAL"
    
    var color: String {
        switch self {
        case .low: return "green"
        case .moderate: return "yellow"
        case .high: return "orange"
        case .critical: return "red"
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
}

struct ParsedMedicine {
    let name: String
    let dosage: String?
    let frequency: String?
    let duration: String?
    let notes: String?
}

struct HealthRecommendation {
    let type: RecommendationType
    let title: String
    let description: String
    let priority: Int
}

enum RecommendationType: String {
    case warning = "WARNING"
    case info = "INFO"
    case suggestion = "SUGGESTION"
}
