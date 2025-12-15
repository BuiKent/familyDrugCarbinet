import XCTest
@testable import iosApp

final class LocalizationTests: XCTestCase {
    
    // MARK: - String Extension Tests
    
    func testLocalizedStringExtension() {
        let key = "app_name"
        let localized = key.localized
        XCTAssertFalse(localized.isEmpty, "Localized string should not be empty")
    }
    
    func testLocalizedStringWithArguments() {
        let key = "settings_members_count"
        let count = 5
        let result = key.localized(with: count)
        XCTAssertTrue(result.contains("5") || result.contains(String(count)), "Localized string should contain the argument")
    }
    
    // MARK: - L10n Enum Tests
    
    func testL10nAppName() {
        XCTAssertFalse(L10n.appName.isEmpty, "App name should not be empty")
    }
    
    func testL10nNavigation() {
        XCTAssertFalse(L10n.Nav.home.isEmpty, "Nav home should not be empty")
        XCTAssertFalse(L10n.Nav.schedule.isEmpty, "Nav schedule should not be empty")
        XCTAssertFalse(L10n.Nav.scan.isEmpty, "Nav scan should not be empty")
        XCTAssertFalse(L10n.Nav.history.isEmpty, "Nav history should not be empty")
        XCTAssertFalse(L10n.Nav.settings.isEmpty, "Nav settings should not be empty")
    }
    
    func testL10nHome() {
        XCTAssertFalse(L10n.Home.title.isEmpty, "Home title should not be empty")
        XCTAssertFalse(L10n.Home.greeting.isEmpty, "Home greeting should not be empty")
    }
    
    func testL10nScheduleTimesPerDay() {
        let result = L10n.Schedule.timesPerDay(3)
        XCTAssertTrue(result.contains("3"), "Should contain the count")
    }
    
    func testL10nMembersYearsOld() {
        let result = L10n.Members.yearsOld(25)
        XCTAssertTrue(result.contains("25"), "Should contain the age")
    }
    
    func testL10nAlertLowStockDesc() {
        let result = L10n.Alert.lowStockDesc("Paracetamol", 5, "viên")
        XCTAssertTrue(result.contains("Paracetamol"), "Should contain medicine name")
        XCTAssertTrue(result.contains("5"), "Should contain count")
    }
    
    // MARK: - Category Localization
    
    func testAllCategoriesHaveLocalizedNames() {
        for category in MedicineCategory.allCases {
            XCTAssertFalse(category.localizedName.isEmpty, "\(category) should have localized name")
        }
    }
    
    // MARK: - Form Localization
    
    func testAllFormsHaveLocalizedNames() {
        for form in MedicineForm.allCases {
            XCTAssertFalse(form.localizedName.isEmpty, "\(form) should have localized name")
            XCTAssertFalse(form.emoji.isEmpty, "\(form) should have emoji")
        }
    }
}

final class DomainModelTests: XCTestCase {
    
    // MARK: - Medicine Tests
    
    func testMedicineIsExpired() {
        let expiredMedicine = createMedicine(expiryDate: Date().addingTimeInterval(-86400)) // Yesterday
        XCTAssertTrue(expiredMedicine.isExpired, "Medicine with past expiry should be expired")
    }
    
    func testMedicineIsNotExpired() {
        let validMedicine = createMedicine(expiryDate: Date().addingTimeInterval(86400 * 60)) // 60 days from now
        XCTAssertFalse(validMedicine.isExpired, "Medicine with future expiry should not be expired")
    }
    
    func testMedicineIsExpiringSoon() {
        let expiringSoonMedicine = createMedicine(expiryDate: Date().addingTimeInterval(86400 * 15)) // 15 days from now
        XCTAssertTrue(expiringSoonMedicine.isExpiringSoon, "Medicine expiring within 30 days should be expiring soon")
    }
    
    func testMedicineIsNotExpiringSoon() {
        let validMedicine = createMedicine(expiryDate: Date().addingTimeInterval(86400 * 60)) // 60 days from now
        XCTAssertFalse(validMedicine.isExpiringSoon, "Medicine expiring after 30 days should not be expiring soon")
    }
    
    func testMedicineIsLowStock() {
        let lowStockMedicine = createMedicine(quantity: 3, lowStockThreshold: 5)
        XCTAssertTrue(lowStockMedicine.isLowStock, "Medicine below threshold should be low stock")
    }
    
    func testMedicineIsNotLowStock() {
        let validMedicine = createMedicine(quantity: 10, lowStockThreshold: 5)
        XCTAssertFalse(validMedicine.isLowStock, "Medicine above threshold should not be low stock")
    }
    
    // MARK: - Member Tests
    
    func testMemberAge() {
        let currentYear = Calendar.current.component(.year, from: Date())
        let member = createMember(birthYear: currentYear - 25)
        XCTAssertEqual(member.age, 25, "Age should be calculated correctly")
    }
    
    func testMemberAgeNil() {
        let member = createMember(birthYear: nil)
        XCTAssertNil(member.age, "Age should be nil when birth year is nil")
    }
    
    // MARK: - Helper Functions
    
    private func createMedicine(
        quantity: Int = 10,
        lowStockThreshold: Int = 5,
        expiryDate: Date? = nil
    ) -> Medicine {
        Medicine(
            id: 1,
            name: "Test Medicine",
            activeIngredient: "Test Ingredient",
            category: .painRelief,
            form: .tablet,
            cabinetId: 1,
            quantity: quantity,
            unit: "viên",
            expiryDate: expiryDate,
            lowStockThreshold: lowStockThreshold,
            notes: nil,
            createdAt: Date()
        )
    }
    
    private func createMember(birthYear: Int?) -> Member {
        Member(
            id: 1,
            name: "Test Member",
            emoji: "👤",
            birthYear: birthYear,
            weightKg: 60,
            allergies: [],
            conditions: [],
            isPregnant: false,
            isBreastfeeding: false,
            createdAt: Date()
        )
    }
}
