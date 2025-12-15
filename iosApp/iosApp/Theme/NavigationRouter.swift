import SwiftUI

/// Navigation router for managing navigation state
/// Uses NavigationPath for programmatic navigation
final class NavigationRouter: ObservableObject {
    @Published var path = NavigationPath()
    @Published var presentedSheet: Sheet?
    @Published var presentedAlert: AlertItem?
    
    // MARK: - Navigation Destinations
    enum Destination: Hashable {
        case medicineDetail(id: Int64)
        case cabinetDetail(id: Int64)
        case memberDetail(id: Int64)
        case scheduleDetail(id: Int64)
        case addMedicine(cabinetId: Int64?)
        case addSchedule(medicineId: Int64?)
        case addMember
        case addCabinet
        case emergencyKit
        case drugReference
        case prescriptionResult(ParsedPrescriptionData)
    }
    
    // MARK: - Sheet Types
    enum Sheet: Identifiable {
        case premium
        case settings
        case members
        case addMedicine(cabinetId: Int64?)
        case addSchedule
        case addMember
        case addCabinet
        case imagePicker
        case medicineDetail(id: Int64)
        
        var id: String {
            switch self {
            case .premium: return "premium"
            case .settings: return "settings"
            case .members: return "members"
            case .addMedicine: return "addMedicine"
            case .addSchedule: return "addSchedule"
            case .addMember: return "addMember"
            case .addCabinet: return "addCabinet"
            case .imagePicker: return "imagePicker"
            case .medicineDetail: return "medicineDetail"
            }
        }
    }
    
    // MARK: - Navigation Methods
    func navigate(to destination: Destination) {
        path.append(destination)
    }
    
    func pop() {
        guard !path.isEmpty else { return }
        path.removeLast()
    }
    
    func popToRoot() {
        path.removeLast(path.count)
    }
    
    func present(_ sheet: Sheet) {
        presentedSheet = sheet
    }
    
    func dismissSheet() {
        presentedSheet = nil
    }
    
    func showAlert(_ alert: AlertItem) {
        presentedAlert = alert
    }
    
    func dismissAlert() {
        presentedAlert = nil
    }
}

// MARK: - Alert Item
struct AlertItem: Identifiable {
    let id = UUID()
    let title: String
    let message: String
    let primaryButton: Alert.Button
    let secondaryButton: Alert.Button?
    
    init(
        title: String,
        message: String,
        primaryButton: Alert.Button = .default(Text(L10n.ok)),
        secondaryButton: Alert.Button? = nil
    ) {
        self.title = title
        self.message = message
        self.primaryButton = primaryButton
        self.secondaryButton = secondaryButton
    }
    
    static func error(_ message: String) -> AlertItem {
        AlertItem(
            title: L10n.error,
            message: message
        )
    }
    
    static func confirmation(
        title: String,
        message: String,
        onConfirm: @escaping () -> Void
    ) -> AlertItem {
        AlertItem(
            title: title,
            message: message,
            primaryButton: .destructive(Text(L10n.confirm), action: onConfirm),
            secondaryButton: .cancel(Text(L10n.cancel))
        )
    }
}

// MARK: - Parsed Prescription Data (for navigation)
struct ParsedPrescriptionData: Hashable {
    let medicines: [ParsedMedicineData]
    let patientName: String?
    let doctorName: String?
    let date: String?
    let diagnosis: String?
}

struct ParsedMedicineData: Hashable {
    let name: String
    let dosage: String?
    let frequency: String?
    let duration: String?
    let notes: String?
}

// MARK: - View Extension for Navigation
extension View {
    func withNavigationDestinations() -> some View {
        self.navigationDestination(for: NavigationRouter.Destination.self) { destination in
            switch destination {
            case .medicineDetail(let id):
                MedicineDetailView(medicineId: id)
            case .cabinetDetail(let id):
                CabinetDetailView(cabinetId: id)
            case .memberDetail(let id):
                MemberDetailView(memberId: id)
            case .scheduleDetail(let id):
                ScheduleDetailView(scheduleId: id)
            case .addMedicine(let cabinetId):
                AddMedicineView(cabinetId: cabinetId)
            case .addSchedule(let medicineId):
                AddScheduleView()
            case .addMember:
                AddMemberView()
            case .addCabinet:
                AddCabinetView()
            case .emergencyKit:
                EmergencyKitView()
            case .drugReference:
                DrugReferenceView()
            case .prescriptionResult(let data):
                PrescriptionResultView(data: data)
            }
        }
    }
}

// MARK: - Placeholder Views (to be implemented)
struct MedicineDetailView: View {
    let medicineId: Int64
    var body: some View {
        Text("Medicine Detail: \(medicineId)")
    }
}

struct CabinetDetailView: View {
    let cabinetId: Int64
    var body: some View {
        Text("Cabinet Detail: \(cabinetId)")
    }
}

struct MemberDetailView: View {
    let memberId: Int64
    var body: some View {
        Text("Member Detail: \(memberId)")
    }
}

struct ScheduleDetailView: View {
    let scheduleId: Int64
    var body: some View {
        Text("Schedule Detail: \(scheduleId)")
    }
}

struct AddCabinetView: View {
    var body: some View {
        Text("Add Cabinet")
    }
}

struct EmergencyKitView: View {
    var body: some View {
        Text("Emergency Kit")
    }
}

struct DrugReferenceView: View {
    var body: some View {
        Text("Drug Reference")
    }
}

struct PrescriptionResultView: View {
    let data: ParsedPrescriptionData
    var body: some View {
        Text("Prescription Result")
    }
}
