import shared

@MainActor
class IOSAppointmentsStateFactory: @MainActor AppointmentsStateFactory {

    func createAppointmentListState() -> any AppointmentListState {
        return IOSAppointmentListState()
    }

    func createAppointmentCreateState() -> any AppointmentCreateState {
        return IOSAppointmentCreateState()
    }

    func createAppointmentDetailsState() -> any AppointmentDetailsState {
        return IOSAppointmentDetailsState()
    }

    func createAppointmentEditState() -> any AppointmentEditState {
        return IOSAppointmentEditState()
    }

    func createAppointmentSettingsState() -> any AppointmentSettingsState {
        return IOSAppointmentSettingsState()
    }

    func createAppointmentHistoryState() -> any AppointmentHistoryState {
        return IOSAppointmentHistoryState()
    }

    func createAppointmentRequestState() -> any AppointmentRequestState {
        return IOSAppointmentRequestState()
    }

    func createAppointmentRequestEditState() -> any AppointmentRequestEditState {
        return IOSAppointmentRequestEditState()
    }

    func createAppointmentRequestItemState() -> any AppointmentRequestItemState {
        return IOSAppointmentRequestItemState()
    }

	func createServicePickerItemState() -> any SingleSelectFieldState {
		return IOSSingleSelectFieldState()
	}
}
