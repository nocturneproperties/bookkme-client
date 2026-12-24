//
//  IOSAppointmentRequestListState.swift
//  iosApp
//
//  Created by BookkMe on 11.06.2026.
//  Copyright © 2026 BookkMe. All rights reserved.
//

import shared
import SwiftUI

@Observable
@MainActor
class IOSAppointmentListState: @MainActor AppointmentListState, NativeStateRepresentation {

    typealias SwiftType = IOSAppointmentListState
    typealias KotlinType = AppointmentListState

    let appBar: any AppBarState
    let requestsButton: any ButtonState
	let refresh: any RefreshState
	var weeks: WeekPages<DateInfo> = WeekPages(previous: nil, current: [], next: nil)
	var onPreviousWeek: () -> Void = {}
	var onNextWeek: () -> Void = {}
	let appointments: any ListState
	let datePicker: any DatePickerState
	var isOnlineBookingPaused: Bool = false
	var onlineBookingPausedText: any StringDesc = RawStringDesc(string: "")
	let resumeOnlineBooking: any ButtonState
	var isResumeOnlineBookingVisible: Bool = false
    let navigation: any NavigationState
    let notifications: any PresentationNotificationState

    init() {
        appBar = IOSAppBarState()
        requestsButton = IOSButtonState()
		refresh = IOSRefreshState()
		datePicker = IOSDatePickerState()
		appointments = IOSListState<AppointmentItemState>()
		resumeOnlineBooking = IOSButtonState()
        navigation = IOSNavigationState()
        notifications = IOSNotificationState()
    }
}

extension AppointmentItemState: @retroactive Identifiable {}
