import SwiftUI

class NavigationRouter: ObservableObject {
    @Published var path = NavigationPath()
    
    enum Destination: Hashable {
        case medicineDetail(id: Int64)
        case addMedicine(cabinetId: Int64?)
        case cabinetDetail(id: Int64)
        case memberDetail(id: Int64)
        case addMember
        case scheduleDetail(id: Int64)
        case addSchedule
        case emergencyKit(id: Int64?)
        case drugReference
        case prescriptionScanner
        case premium
        case about
    }
    
    func navigate(to destination: Destination) {
        path.append(destination)
    }
    
    func goBack() {
        if !path.isEmpty {
            path.removeLast()
        }
    }
    
    func goToRoot() {
        path = NavigationPath()
    }
}
