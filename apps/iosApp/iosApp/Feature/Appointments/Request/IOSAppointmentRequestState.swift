//
//  IOSAppointmentRequestState.swift
//  iosApp
//
//  Created by BookkMe on 25.06.2026.
//  Copyright © 2026 BookkMe. All rights reserved.
//

import shared
import SwiftUI

@Observable
@MainActor
class IOSAppointmentRequestState: @MainActor AppointmentRequestState, NativeStateRepresentation {

    typealias SwiftType = IOSAppointmentRequestState
    typealias KotlinType = AppointmentRequestState

    let appBar: any AppBarState
    let requests: any ListState
    let notifications: any PresentationNotificationState
    let navigation: any NavigationState

    init() {
        appBar = IOSAppBarState()
        requests = IOSListState<IOSAppointmentRequestItemState>()
        notifications = IOSNotificationState()
        navigation = IOSNavigationState()
    }

    func createAppointmentRequestItemState() -> any AppointmentRequestItemState {
        return IOSAppointmentRequestItemState()
    }
}
