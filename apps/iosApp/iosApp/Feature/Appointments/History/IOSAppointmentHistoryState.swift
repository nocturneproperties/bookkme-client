//
//  IOSAppointmentHistoryState.swift
//  iosApp
//
//  Created by BookkMe on 24.06.2026.
//  Copyright © 2026 BookkMe. All rights reserved.
//

import shared
import SwiftUI

@Observable
@MainActor
class IOSAppointmentHistoryState: @MainActor AppointmentHistoryState, NativeStateRepresentation {

    typealias SwiftType = IOSAppointmentHistoryState
    typealias KotlinType = AppointmentHistoryState

    let appBar: any AppBarState
    let searchField: any TextFieldState
    let statusFilter: any StatusFilterState
    let periodFilter: any PeriodFilterState
    let clientFilter: any ClientFilterState
    let employeeFilter: any EmployeeFilterState
    let appointments: any ListState
    let refresh: any RefreshState
    let navigation: any NavigationState
    let notifications: any PresentationNotificationState

    init() {
        appBar = IOSAppBarState()
        searchField = IOSTextFieldState()
        statusFilter = IOSStatusFilterState()
        periodFilter = IOSPeriodFilterState()
        clientFilter = IOSClientFilterState()
        employeeFilter = IOSEmployeeFilterState()
        appointments = IOSListState<AppointmentHistoryItemState>()
        refresh = IOSRefreshState()
        navigation = IOSNavigationState()
        notifications = IOSNotificationState()
    }
}

@Observable
@MainActor
class IOSStatusFilterState: @MainActor StatusFilterState, NativeStateRepresentation {

    typealias SwiftType = IOSStatusFilterState
    typealias KotlinType = StatusFilterState

    let chip: any FilterChipState
    let picker: any MultiSelectPickerState

    init() {
        chip = IOSFilterChipState()
        picker = IOSMultiSelectPickerState()
    }
}

@Observable
@MainActor
class IOSPeriodFilterState: @MainActor PeriodFilterState, NativeStateRepresentation {

    typealias SwiftType = IOSPeriodFilterState
    typealias KotlinType = PeriodFilterState

    let chip: any FilterChipState
    let picker: any SingleSelectFieldState
    let customRange: any DateRangePickerState

    init() {
        chip = IOSFilterChipState()
        picker = IOSSingleSelectFieldState()
        customRange = IOSDateRangePickerState()
    }
}

@Observable
@MainActor
class IOSClientFilterState: @MainActor ClientFilterState, NativeStateRepresentation {

    typealias SwiftType = IOSClientFilterState
    typealias KotlinType = ClientFilterState

    let chip: any FilterChipState
    var isPickerVisible: Bool
    var onClientPicked: (KotlinUuid) -> Void

    init() {
        chip = IOSFilterChipState()
        isPickerVisible = false
        onClientPicked = { _ in }
    }
}

@Observable
@MainActor
class IOSEmployeeFilterState: @MainActor EmployeeFilterState, NativeStateRepresentation {

    typealias SwiftType = IOSEmployeeFilterState
    typealias KotlinType = EmployeeFilterState

    let chip: any FilterChipState
    let picker: any SingleSelectFieldState

    init() {
        chip = IOSFilterChipState()
        picker = IOSSingleSelectFieldState()
    }
}

extension AppointmentHistoryItemState: @retroactive Identifiable {}
