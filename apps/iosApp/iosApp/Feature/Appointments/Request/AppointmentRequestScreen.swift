//
//  AppointmentRequestScreen.swift
//  iosApp
//
//  Created by BookkMe on 25.06.2026.
//  Copyright © 2026 BookkMe. All rights reserved.
//

import SwiftUI
import shared

struct AppointmentRequestScreen: View {

    @EnvironmentObject var navigationStack: NavigationStackHolder
    @StateViewModel var viewModel: AppointmentRequestViewModel

    init() {
        self._viewModel = StateViewModel(
            wrappedValue: IosAppointmentsPresentationDiKt.appointmentRequestVM()
        )
    }

    var body: some View {
        let state = IOSAppointmentRequestState.cast(viewModel.uiState)
        let listState = IOSListState<IOSAppointmentRequestItemState>.cast(state.requests)
        ListGroup(listState: listState, listStyle: .plain) { item in
            RequestItem(item: item)
                .listRowInsets(EdgeInsets(top: 0, leading: 16, bottom: 0, trailing: 16))
                .listRowSeparator(.hidden)
                .listRowBackground(Color.clear)
        }
        .refreshable { await state.refresh.impl().awaitRefresh() }
        .withNavigationBar(state.appBar)
        .sendLifecycleEventsTo(viewModel)
        .handleNotifications(state.notifications)
        .handleNavigation(state.navigation) { dest in
            switch dest {
            case is AppointmentRequestDestinations.Back:
                navigationStack.popLast()
            case let request as AppointmentRequestDestinations.Request:
                navigationStack.push(AppointmentsDestination.EditRequest(requestId: request.requestId))
            case let details as AppointmentRequestDestinations.AppointmentDetails:
                navigationStack.push(
                    AppointmentsDestination.Details(
                        appointmentId: details.appointmentId,
                        reference: details.reference,
                        canEdit: details.canEdit
                    )
                )
            default:
                break
            }
        }
    }
}

@MainActor
private struct RequestItem: View {

    @Bindable var item: IOSAppointmentRequestItemState

    var body: some View {
        VStack(alignment: .leading, spacing: 12) {
            HStack(spacing: 8) {
                RequestDetails(item: item)
                RequestActions(item: item)
            }
            if let note = item.note {
                ClientNote(note: note)
            }
            if let blockedTime = item.blockedTime {
                BlockedTimeBox(blockedTime: blockedTime)
            }
        }
        .padding(.horizontal, 16)
        .padding(.vertical, 12)
        .background(AppColors.elevated)
        .overlay(alignment: .top) {
            if !item.isFirst {
                Divider().padding(.leading, 16)
            }
        }
        .clipShape(cardShape)
        .contentShape(cardShape)
        .onTapGesture { item.onClick() }
    }

    private var cardShape: UnevenRoundedRectangle {
        let top: CGFloat = item.isFirst ? 16 : 0
        let bottom: CGFloat = item.isLast ? 16 : 0
        return UnevenRoundedRectangle(
            topLeadingRadius: top,
            bottomLeadingRadius: bottom,
            bottomTrailingRadius: bottom,
            topTrailingRadius: top
        )
    }
}

@MainActor
private struct RequestDetails: View {

    @Bindable var item: IOSAppointmentRequestItemState

    var body: some View {
        VStack(alignment: .leading, spacing: 2) {
            Text(item.clientName)
                .font(.headline)
                .foregroundStyle(AppColors.primary)
            Text(item.schedule.localized())
                .font(.subheadline)
                .foregroundStyle(item.scheduleColor.color)
            Text(item.total.localized())
                .font(.subheadline)
                .foregroundStyle(AppColors.secondary)
            Text(item.services)
                .font(.subheadline)
                .foregroundStyle(AppColors.secondary)
                .fixedSize(horizontal: false, vertical: true)
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .accessibilityElement(children: .combine)
        .accessibilityAddTraits(.isButton)
        .accessibilityAction { item.onClick() }
    }
}

private struct ClientNote: View {

    let note: String

    var body: some View {
        InfoNote(
            text: note,
            title: AppointmentsRes.strings().appointments_details_client_note.desc().localized(),
            lineLimit: 3
        )
        .accessibilityElement(children: .combine)
    }
}

@MainActor
private struct RequestActions: View {

    @Bindable var item: IOSAppointmentRequestItemState

    var body: some View {
        HStack(spacing: 8) {
            RoundButton(
                state: item.declineButton,
                icon: "xmark",
                contentColor: AppColors.error,
                borderColor: AppColors.divider
            )
            if item.approveButton.isVisible {
                RoundButton(
                    state: item.approveButton,
                    icon: "checkmark",
                    contentColor: .white,
                    borderColor: AppColors.buttonActive,
                    containerColor: AppColors.buttonActive
                )
            }
            if item.changeTimeButton.isVisible {
                RoundButton(
                    state: item.changeTimeButton,
                    icon: "clock",
                    contentColor: AppColors.actionText,
                    borderColor: AppColors.actionText
                )
            }
        }
    }
}

@MainActor
private struct RoundButton: View {

    @Bindable private var state: IOSButtonState
    private let icon: String
    private let contentColor: Color
    private let borderColor: Color
    private let containerColor: Color

    init(
        state: any ButtonState,
        icon: String,
        contentColor: Color,
        borderColor: Color,
        containerColor: Color = .clear
    ) {
        self._state = Bindable(wrappedValue: state.impl())
        self.icon = icon
        self.contentColor = contentColor
        self.borderColor = borderColor
        self.containerColor = containerColor
    }

    var body: some View {
        Button {
            state.onClick?()
        } label: {
            ZStack {
                if state.isLoading {
                    ProgressView()
                        .tint(contentColor)
                } else {
                    Image(systemName: icon)
                        .font(.body)
                        .fontWeight(.medium)
                        .foregroundStyle(contentColor)
                }
            }
            .frame(width: 40, height: 40)
            .background(Circle().fill(containerColor))
            .overlay(Circle().strokeBorder(borderColor, lineWidth: 1))
            .contentShape(Circle())
        }
        .buttonStyle(.plain)
        .disabled(!state.isEnabled)
        .accessibilityLabel(state.text.localized())
    }
}
