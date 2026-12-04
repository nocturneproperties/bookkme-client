import shared
import SwiftUI

@Observable
@MainActor
class IOSWorkHoursState: @MainActor WorkHoursState, NativeStateRepresentation {
    typealias SwiftType = IOSWorkHoursState
    typealias KotlinType = WorkHoursState

    let appBar: any AppBarState = IOSAppBarState()
    var note: any StringDesc = RawStringDesc(string: "")
    let schedule: any ScheduleState = IOSScheduleState()
    let save: any ButtonState = IOSButtonState()
    let notifications: any PresentationNotificationState = IOSNotificationState()
    let navigation: any NavigationState = IOSNavigationState()
}
