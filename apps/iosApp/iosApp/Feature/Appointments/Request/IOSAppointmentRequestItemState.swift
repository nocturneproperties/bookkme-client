//
//  IOSAppointmentRequestItemState.swift
//  iosApp
//
//  Created by BookkMe on 26.06.2026.
//  Copyright © 2026 BookkMe. All rights reserved.
//

import shared
import SwiftUI

@Observable
@MainActor
class IOSAppointmentRequestItemState: IOSViewState, @MainActor AppointmentRequestItemState {

    var isFirst: Bool = false
    var isLast: Bool = false
    var clientName: String = ""
    var schedule: any StringDesc = RawStringDesc(string: "")
    var scheduleColor: ColorToken = .primarytext
    var total: any StringDesc = RawStringDesc(string: "")
    var note: String?
    var services: String = ""
    var blockedTime: BlockedTimePresentation?
    var onClick: () -> Void = {}
    let approveButton: any ButtonState
    let changeTimeButton: any ButtonState
    let declineButton: any ButtonState

	init() {
        approveButton = IOSButtonState()
        changeTimeButton = IOSButtonState()
        declineButton = IOSButtonState()
        super.init()
    }
}
