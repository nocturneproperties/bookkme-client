//
//  AppointmentListScreen.swift
//  iosApp
//
//  Created by BookkMe on 11.06.2026.
//  Copyright © 2026 BookkMe. All rights reserved.
//

import SwiftUI
import shared

struct AppointmentListScreen: View {

    @EnvironmentObject var navigationStack: NavigationStackHolder
    @StateViewModel var viewModel: AppointmentListViewModel

    init() {
        self._viewModel = StateViewModel(
            wrappedValue: IosAppointmentsPresentationDiKt.appointmentListVM()
        )
    }

    var body: some View {
        let state = IOSAppointmentListState.cast(viewModel.uiState)
        let listState = IOSListState<AppointmentItemState>.cast(state.appointments)
		ListGroup(listState: listState, listStyle: .automatic) { item in
			AppointmentRequestRow(state: item)
				.listRowSeparator(.hidden)
		} header : {
			Section {
				WeekPager(
					weeks: state.weeks,
					onPreviousWeek: state.onPreviousWeek,
					onNextWeek: state.onNextWeek
				) { days in
					DateStrip(
						days: days,
						onDateSelected: { state.datePicker.onDatePicked?($0) }
					)
				}
				.listRowBackground(AppColors.background)
				.listRowInsets(EdgeInsets())
			}
			.zeroHorizontalListSectionMargins()
			.listSectionSeparator(.hidden)
		}
		.toolbar {
			ToolbarItem(placement: .navigation) {
				TextButton(state.requestsButton)
			}
		}
		.frame(maxHeight: .infinity)
		.safeAreaInset(edge: .bottom, spacing: 0) {
			OnlineBookingPausedStrip(state: state)
		}
		.refreshable { await state.refresh.impl().awaitRefresh() }
		.sheet(isPresented: Binding(
            get: { state.datePicker.isDatePickerVisible },
            set: { state.datePicker.isDatePickerVisible = $0 }
        )) {
            AppDatePicker(state: state.datePicker)
        }
		.listSectionSpacing(.compact)
		.contentMargins(.top, 8, for: .scrollContent)
		.withNavigationBar(state.appBar)
        .sendLifecycleEventsTo(viewModel)
        .handleNotifications(state.notifications)
        .handleNavigation(state.navigation) { dest in
            switch dest {
			case let dest as AppointmentListDestinations.CreateAppointment:
				navigationStack.push(AppointmentsDestination.Create(businessId: dest.businessId))
			case let dest as AppointmentListDestinations.AppointmentDetails:
				navigationStack.push(AppointmentsDestination.Details(
					appointmentId: dest.appointmentId,
					reference: dest.reference,
					canEdit: dest.canEdit
				))
			case is AppointmentListDestinations.Requests:
				navigationStack.push(AppointmentsDestination.Requests.shared)
            default:
                break
            }
        }
    }
}

private struct OnlineBookingPausedStrip: View {

	var state: IOSAppointmentListState

	var body: some View {
		VStack(spacing: 0) {
			if state.isOnlineBookingPaused {
				AlertStrip(
					text: state.onlineBookingPausedText,
					action: state.isResumeOnlineBookingVisible ? state.resumeOnlineBooking : nil,
					icon: nil,
					tone: .warning
				)
				.transition(.move(edge: .bottom).combined(with: .opacity))
			}
		}
		.animation(.default, value: state.isOnlineBookingPaused)
	}
}

private struct DateStrip: View {

	let days: [DateInfo]
    let onDateSelected: (LocalDate) -> Void

    var body: some View {
        HStack(spacing: 0) {
			ForEach(days, id: \.date.day) { day in
                DateCell(
					day: day,
                    onTap: { onDateSelected(day.date) }
                )
            }
        }
        .accessibilityIdentifier("date_strip")
    }
}

private struct DateCell: View {

    let day: DateInfo
    let onTap: () -> Void

    var body: some View {
        VStack(spacing: 4) {
			Text(day.str)
                .font(.caption2)
                .foregroundStyle(AppColors.secondary)
			Text("\(day.date.day)")
                .font(.system(size: 14, weight: .semibold))
                .frame(width: 30, height: 30)
                .background(
                    Circle().fill(day.isSelected ? AppColors.buttonPrimary : Color.clear)
                )
				.foregroundStyle(day.isSelected ? AppColors.onAction : AppColors.primary)
                .animation(.easeInOut(duration: 0.15), value: day.isSelected)
        }
        .frame(maxWidth: .infinity)
        .padding(.vertical, 8)
        .overlay(
            RoundedRectangle(cornerRadius: 24)
				.stroke(day.isToday ? AppColors.actionText : Color.clear, lineWidth: 1)
				.padding(1)
        )
        .contentShape(Rectangle())
        .onTapGesture { onTap() }
        .accessibilityAddTraits(.isButton)
        .accessibilityElement(children: .combine)
    }
}

private struct AppointmentRequestRow: View {

    let state: AppointmentItemState

    var body: some View {
		Section {
			Button(action: state.onItemClick) {
				HStack(spacing: 16) {
					Text(state.scheduledAt)
						.font(.title2)
						.fontWeight(.medium)
						.foregroundStyle(AppColors.primary)
						.fixedSize()

					VStack(alignment: .leading, spacing: 2) {
						Text(state.clientName)
							.font(.headline)
							.foregroundStyle(AppColors.primary)
						Text(state.serviceName)
							.font(.subheadline)
							.foregroundStyle(AppColors.secondary)
					}

					Spacer()

					HStack(spacing: 4) {
						if let completedMark = state.completedMark {
							Image(systemName: "checkmark.circle.fill")
								.font(.footnote)
								.foregroundStyle(completedMark.color.color)
								.accessibilityLabel(completedMark.label.localized())
						}
						Text(state.earnings)
							.font(.subheadline)
							.fontWeight(.semibold)
							.foregroundStyle(AppColors.primary)
					}
				}
				.frame(maxWidth: .infinity)
				.contentShape(Rectangle())
			}
			.buttonStyle(.plain)
		}
    }
}
