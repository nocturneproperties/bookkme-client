//
//  AppointmentHistoryScreen.swift
//  iosApp
//
//  Created by BookkMe on 24.06.2026.
//  Copyright © 2026 BookkMe. All rights reserved.
//

import SwiftUI
import shared

struct AppointmentHistoryScreen: View {

    @EnvironmentObject var navigationStack: NavigationStackHolder
    @StateViewModel var viewModel: AppointmentHistoryViewModel

    init(
        businessId: KotlinUuid,
        clientId: KotlinUuid? = nil,
        unresolvedOnly: Bool = false,
        from: LocalDate? = nil,
        to: LocalDate? = nil
    ) {
        self._viewModel = StateViewModel(
            wrappedValue: IosAppointmentsPresentationDiKt.appointmentHistoryVM(
                businessId: businessId,
                clientId: clientId,
                unresolvedOnly: unresolvedOnly,
                from: from,
                to: to
            )
        )
    }

    var body: some View {
        let state = IOSAppointmentHistoryState.cast(viewModel.uiState)
        let listState = IOSListState<AppointmentHistoryItemState>.cast(state.appointments)
        ListGroup(listState: listState, listStyle: .plain) { item in
            AppointmentHistoryRow(state: item)
        }
        .ignoresSafeArea(.keyboard, edges: .bottom)
        .searchable(
            text: state.searchField.binding(),
            placement: .navigationBarDrawer(displayMode: .always),
            prompt: state.searchField.placeholder.localized()
        )
        .searchPresentationToolbarBehavior(.avoidHidingContent)
        .safeAreaInset(edge: .top) {
            FilterChipRow {
                FilterChip(state.statusFilter.chip)
                FilterChip(state.periodFilter.chip)
                FilterChip(state.clientFilter.chip)
                FilterChip(state.employeeFilter.chip)
            }
            .contentMargins(.horizontal, 16, for: .scrollContent)
            .padding(.vertical, 8)
            .background(AppColors.background)
        }
        .multiSelectPicker(state.statusFilter.picker)
        .singleSelectPicker(state.periodFilter.picker)
        .dateRangePicker(state.periodFilter.customRange)
        .fullScreenCover(isPresented: Binding(
            get: { state.clientFilter.isPickerVisible },
            set: { state.clientFilter.isPickerVisible = $0 }
        )) {
            SelectClientScreen(
                onSelected: { state.clientFilter.onClientPicked($0) },
                onDismiss: { state.clientFilter.isPickerVisible = false }
            )
        }
        .singleSelectPicker(state.employeeFilter.picker)
        .refreshable { await state.refresh.impl().awaitRefresh() }
        .withNavigationBar(state.appBar)
        .sendLifecycleEventsTo(viewModel)
        .handleNotifications(state.notifications)
        .handleNavigation(state.navigation) { dest in
            switch dest {
            case let dest as AppointmentHistoryDestinations.AppointmentDetails:
                navigationStack.push(AppointmentsDestination.Details(
                    appointmentId: dest.appointmentId,
                    reference: dest.reference,
                    canEdit: dest.canEdit
                ))
            case is AppointmentHistoryDestinations.Back:
                navigationStack.popLast()
            default:
                break
            }
        }
    }
}

private struct AppointmentHistoryRow: View {

    let state: AppointmentHistoryItemState

    var body: some View {
        Button(action: state.onItemClick) {
            HStack(spacing: 16) {
                VStack(alignment: .leading, spacing: 2) {
                    Text(state.clientName)
                        .font(.headline)
                        .foregroundStyle(AppColors.primary)
                    Text(state.serviceName)
                        .font(.subheadline)
                        .foregroundStyle(AppColors.secondary)
                    Text(state.scheduledAt)
                        .font(.caption)
                        .foregroundStyle(AppColors.secondary)
                }

                Spacer()

                VStack(alignment: .trailing, spacing: 2) {
                    Text(state.earnings)
                        .font(.subheadline)
                        .fontWeight(.semibold)
                        .foregroundStyle(AppColors.primary)
                    StatusLabel(status: state.status)
                }
            }
            .frame(maxWidth: .infinity)
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
    }
}
