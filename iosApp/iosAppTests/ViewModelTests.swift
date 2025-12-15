import XCTest
@testable import iosApp

final class HomeViewModelTests: XCTestCase {
    var viewModel: HomeViewModel!
    
    override func setUp() {
        super.setUp()
        viewModel = HomeViewModel()
    }
    
    override func tearDown() {
        viewModel = nil
        super.tearDown()
    }
    
    // MARK: - Initial State Tests
    
    func testInitialState() {
        XCTAssertFalse(viewModel.cabinets.isEmpty, "Cabinets should have mock data")
        XCTAssertFalse(viewModel.medicines.isEmpty, "Medicines should have mock data")
        XCTAssertEqual(viewModel.filter, .all, "Default filter should be 'all'")
        XCTAssertFalse(viewModel.showAddCabinet, "Add cabinet dialog should be hidden initially")
    }
    
    func testTotalMedicinesCount() {
        XCTAssertEqual(viewModel.totalMedicines, viewModel.medicines.count, "Total medicines count should match medicines array count")
    }
    
    // MARK: - Filter Tests
    
    func testFilterAll() {
        viewModel.filter = .all
        viewModel.applyFilter()
        XCTAssertEqual(viewModel.filteredMedicines.count, viewModel.medicines.count, "All filter should show all medicines")
    }
    
    func testFilterExpiringSoon() {
        viewModel.filter = .expiringSoon
        viewModel.applyFilter()
        XCTAssertTrue(viewModel.filteredMedicines.allSatisfy { $0.isExpiringSoon }, "Expiring soon filter should only show expiring medicines")
    }
    
    func testFilterExpired() {
        viewModel.filter = .expired
        viewModel.applyFilter()
        XCTAssertTrue(viewModel.filteredMedicines.allSatisfy { $0.isExpired }, "Expired filter should only show expired medicines")
    }
    
    func testFilterLowStock() {
        viewModel.filter = .lowStock
        viewModel.applyFilter()
        XCTAssertTrue(viewModel.filteredMedicines.allSatisfy { $0.isLowStock }, "Low stock filter should only show low stock medicines")
    }
    
    // MARK: - Filter Label Tests
    
    func testFilterLabelAll() {
        viewModel.filter = .all
        XCTAssertEqual(viewModel.filterLabel, "Tất cả")
    }
    
    func testFilterLabelExpiringSoon() {
        viewModel.filter = .expiringSoon
        XCTAssertEqual(viewModel.filterLabel, "Sắp hết hạn")
    }
}

final class ScheduleViewModelTests: XCTestCase {
    var viewModel: ScheduleViewModel!
    
    override func setUp() {
        super.setUp()
        viewModel = ScheduleViewModel()
    }
    
    override func tearDown() {
        viewModel = nil
        super.tearDown()
    }
    
    func testInitialState() {
        XCTAssertFalse(viewModel.todaySchedules.isEmpty, "Today schedules should have mock data")
        XCTAssertGreaterThanOrEqual(viewModel.todayTotalCount, 0, "Total count should be non-negative")
    }
    
    func testToggleSchedule() {
        guard !viewModel.todaySchedules.isEmpty else {
            XCTFail("No schedules to test")
            return
        }
        
        let schedule = viewModel.todaySchedules[0]
        let initialState = schedule.isCompleted
        
        viewModel.toggleSchedule(schedule)
        
        XCTAssertNotEqual(viewModel.todaySchedules[0].isCompleted, initialState, "Schedule completion state should toggle")
    }
    
    func testCompletedCountUpdates() {
        let initialCompleted = viewModel.todayCompletedCount
        
        guard let incomplete = viewModel.todaySchedules.first(where: { !$0.isCompleted }) else {
            return // All completed, skip test
        }
        
        viewModel.toggleSchedule(incomplete)
        
        XCTAssertEqual(viewModel.todayCompletedCount, initialCompleted + 1, "Completed count should increase when marking complete")
    }
}

final class AddMedicineViewModelTests: XCTestCase {
    var viewModel: AddMedicineViewModel!
    
    override func setUp() {
        super.setUp()
        viewModel = AddMedicineViewModel()
    }
    
    override func tearDown() {
        viewModel = nil
        super.tearDown()
    }
    
    func testInitialStep() {
        XCTAssertEqual(viewModel.currentStep, 0, "Initial step should be 0")
    }
    
    func testCannotProceedWithoutName() {
        viewModel.medicineName = ""
        XCTAssertFalse(viewModel.canProceed, "Should not be able to proceed without medicine name")
    }
    
    func testCanProceedWithName() {
        viewModel.medicineName = "Paracetamol"
        XCTAssertTrue(viewModel.canProceed, "Should be able to proceed with medicine name")
    }
    
    func testNextStep() {
        viewModel.medicineName = "Test Medicine"
        let initialStep = viewModel.currentStep
        
        viewModel.nextStep()
        
        XCTAssertEqual(viewModel.currentStep, initialStep + 1, "Step should increment")
    }
    
    func testIncrementQuantity() {
        viewModel.quantityText = "10"
        viewModel.incrementQuantity()
        XCTAssertEqual(viewModel.quantityText, "11", "Quantity should increment by 1")
    }
    
    func testDecrementQuantity() {
        viewModel.quantityText = "10"
        viewModel.decrementQuantity()
        XCTAssertEqual(viewModel.quantityText, "9", "Quantity should decrement by 1")
    }
    
    func testDecrementQuantityAtZero() {
        viewModel.quantityText = "0"
        viewModel.decrementQuantity()
        XCTAssertEqual(viewModel.quantityText, "0", "Quantity should not go below 0")
    }
    
    func testCanSaveRequiresName() {
        viewModel.medicineName = ""
        viewModel.quantityText = "10"
        XCTAssertFalse(viewModel.canSave, "Cannot save without medicine name")
    }
    
    func testCanSaveRequiresValidQuantity() {
        viewModel.medicineName = "Test"
        viewModel.quantityText = "invalid"
        XCTAssertFalse(viewModel.canSave, "Cannot save with invalid quantity")
    }
    
    func testCanSaveWithValidData() {
        viewModel.medicineName = "Test"
        viewModel.quantityText = "10"
        XCTAssertTrue(viewModel.canSave, "Should be able to save with valid data")
    }
}

final class SettingsViewModelTests: XCTestCase {
    var viewModel: SettingsViewModel!
    
    override func setUp() {
        super.setUp()
        viewModel = SettingsViewModel()
    }
    
    func testInitialPremiumState() {
        XCTAssertFalse(viewModel.isPremium, "Premium should be false by default")
    }
    
    func testAppVersionFormat() {
        XCTAssertFalse(viewModel.appVersion.isEmpty, "App version should not be empty")
        XCTAssertTrue(viewModel.appVersion.contains("."), "App version should contain dot separator")
    }
}
