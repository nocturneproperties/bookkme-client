import SwiftUI
import shared

struct AppointmentSettingsScreen: View {

    @EnvironmentObject var navigationStack: NavigationStackHolder
    @StateViewModel var viewModel: AppointmentSettingsViewModel

    init(businessId: KotlinUuid) {
        _viewModel = StateViewModel(
            wrappedValue: IosAppointmentsPresentationDiKt.appointmentSettingsVM(businessId: businessId)
        )
    }

    var body: some View {
        let state = IOSAppointmentSettingsState.cast(viewModel.uiState)
		List {
			ListBannerErrorSection(state: state.bannerError)
			Section(AppointmentsRes.strings().appointments_settings_online_booking.desc().localized()) {
				OnlineBookingSettings(state: state)
			}
			Section(AppointmentsRes.strings().appointments_settings_note_header.desc().localized()) {
				StateTextField(state.note, textEditor: true)
					.lineLimit(3...5)
					.textFieldStyle(.inList)
			}
			Section(AppointmentsRes.strings().appointments_settings_appointments.desc().localized()) {
				AppointmentsSettings(state: state)
			}
			Section {
				StateCheckBox(state.reminderOneHour)
				StateCheckBox(state.reminderTwoHours)
				StateCheckBox(state.reminderOneDay)
				StateCheckBox(state.reminderTwoDays)
			} header: {
				Text(AppointmentsRes.strings().appointments_settings_reminders_header.desc().localized())
			} footer: {
				Text(AppointmentsRes.strings().appointments_settings_reminders_footer.desc().localized())
			}
        }
		.animation(.easeInOut(duration: 0.25), value: state.bannerError != nil)
        .scrollDismissesKeyboard(.immediately)
        .withNavigationBar(state.appBar)
        .sendLifecycleEventsTo(viewModel)
        .handleNotifications(state.notifications)
        .handleNavigation(state.navigation) { destination in
            switch destination {
            case is AppointmentSettingsDestination.Back:
                navigationStack.popLast()
            default:
                break
            }
        }
    }
}

private struct OnlineBookingSettings: View {
	let state: IOSAppointmentSettingsState

	var body: some View {
		StateSwitch(state: state.automaticApproval)
		SingleSelectField(state.bookingLimit, showsHint: true)
			.textFieldStyle(.inListTrailing)
		SingleSelectField(state.minNotice, showsHint: true)
			.textFieldStyle(.inListTrailing)
		StateSwitch(state: state.pauseOnlineBooking)
	}
}

private struct AppointmentsSettings: View {
	let state: IOSAppointmentSettingsState

	var body: some View {
		VStack(alignment: .leading, spacing: 4) {
			StateTextField(state.minimalBreak)
				.textFieldStyle(.inListTrailing)
			if let hint = state.minimalBreak.supportingTextRes {
				RowHint(text: hint)
			}
		}
		StateSwitch(state: state.automaticCompletion)
	}
}
