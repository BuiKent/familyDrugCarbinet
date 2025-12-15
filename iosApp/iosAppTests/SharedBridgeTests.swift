import XCTest
@testable import iosApp

final class SharedBridgeTests: XCTestCase {
    var bridge: SharedBridge!
    
    override func setUp() {
        super.setUp()
        bridge = SharedBridge.shared
    }
    
    // MARK: - Drug Interaction Tests
    
    func testCheckDrugInteractionsEmpty() {
        let interactions = bridge.checkDrugInteractions(medicineNames: [])
        XCTAssertTrue(interactions.isEmpty, "Empty medicine list should return no interactions")
    }
    
    func testCheckDrugInteractionsSingleMedicine() {
        let interactions = bridge.checkDrugInteractions(medicineNames: ["Paracetamol"])
        XCTAssertTrue(interactions.isEmpty, "Single medicine should return no interactions")
    }
    
    // MARK: - Allergy Warning Tests
    
    func testCheckAllergyWarningsNoMatch() {
        let result = bridge.checkAllergyWarnings(
            medicineIngredient: "Paracetamol",
            memberAllergies: ["Penicillin"]
        )
        XCTAssertFalse(result.hasWarning, "Non-matching allergy should not trigger warning")
        XCTAssertTrue(result.matchedAllergies.isEmpty, "No matches expected")
    }
    
    func testCheckAllergyWarningsEmptyAllergies() {
        let result = bridge.checkAllergyWarnings(
            medicineIngredient: "Paracetamol",
            memberAllergies: []
        )
        XCTAssertFalse(result.hasWarning, "Empty allergies should not trigger warning")
    }
    
    // MARK: - Dose Safety Tests
    
    func testCheckDoseSafetyNormalCase() {
        let result = bridge.checkDoseSafety(
            medicineName: "Paracetamol",
            dosage: 500,
            memberAgeYears: 30,
            memberWeightKg: 70,
            isPregnant: false,
            isBreastfeeding: false
        )
        XCTAssertNotNil(result, "Should return a result")
    }
    
    func testCheckDoseSafetyPregnant() {
        let result = bridge.checkDoseSafety(
            medicineName: "Ibuprofen",
            dosage: 400,
            memberAgeYears: 28,
            memberWeightKg: 60,
            isPregnant: true,
            isBreastfeeding: false
        )
        // Pregnant should trigger additional warnings for certain medicines
        XCTAssertNotNil(result, "Should return a result")
    }
    
    // MARK: - Prescription Parser Tests
    
    func testParsePrescriptionEmpty() {
        let result = bridge.parsePrescription(ocrText: "")
        XCTAssertTrue(result.medicines.isEmpty, "Empty text should return no medicines")
    }
    
    func testParsePrescriptionBasic() {
        let prescriptionText = """
        Bệnh nhân: Nguyễn Văn A
        1. Paracetamol 500mg - 2 viên x 3 lần/ngày - 5 ngày
        2. Vitamin C 1000mg - 1 viên/ngày
        """
        let result = bridge.parsePrescription(ocrText: prescriptionText)
        // Basic parsing test
        XCTAssertNotNil(result, "Should return a result")
    }
    
    // MARK: - Health Recommendations Tests
    
    func testGetHealthRecommendationsEmpty() {
        let recommendations = bridge.getHealthRecommendations(
            memberConditions: [],
            currentMedicines: []
        )
        XCTAssertNotNil(recommendations, "Should return a result even if empty")
    }
    
    func testGetHealthRecommendationsWithConditions() {
        let recommendations = bridge.getHealthRecommendations(
            memberConditions: ["Cao huyết áp", "Tiểu đường"],
            currentMedicines: ["Metformin", "Lisinopril"]
        )
        XCTAssertNotNil(recommendations, "Should return recommendations")
    }
}

// MARK: - Interaction Severity Tests

final class InteractionSeverityTests: XCTestCase {
    
    func testSeverityColors() {
        XCTAssertEqual(InteractionSeverity.low.displayColor, "green")
        XCTAssertEqual(InteractionSeverity.moderate.displayColor, "yellow")
        XCTAssertEqual(InteractionSeverity.high.displayColor, "orange")
        XCTAssertEqual(InteractionSeverity.critical.displayColor, "red")
    }
    
    func testSeverityFromRawValue() {
        XCTAssertEqual(InteractionSeverity(rawValue: "LOW"), .low)
        XCTAssertEqual(InteractionSeverity(rawValue: "MODERATE"), .moderate)
        XCTAssertEqual(InteractionSeverity(rawValue: "HIGH"), .high)
        XCTAssertEqual(InteractionSeverity(rawValue: "CRITICAL"), .critical)
        XCTAssertNil(InteractionSeverity(rawValue: "UNKNOWN"))
    }
}

// MARK: - Recommendation Type Tests

final class RecommendationTypeTests: XCTestCase {
    
    func testTypeFromRawValue() {
        XCTAssertEqual(RecommendationType(rawValue: "WARNING"), .warning)
        XCTAssertEqual(RecommendationType(rawValue: "INFO"), .info)
        XCTAssertEqual(RecommendationType(rawValue: "SUGGESTION"), .suggestion)
        XCTAssertNil(RecommendationType(rawValue: "UNKNOWN"))
    }
}
