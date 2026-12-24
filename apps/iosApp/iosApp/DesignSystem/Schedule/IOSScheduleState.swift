import shared

@MainActor
@Observable
final class IOSScheduleState: @MainActor ScheduleState, NativeStateRepresentation {

    typealias SwiftType = IOSScheduleState
    typealias KotlinType = ScheduleState

    let monday: any DaySettingsState
    let tuesday: any DaySettingsState
    let wednesday: any DaySettingsState
    let thursday: any DaySettingsState
    let friday: any DaySettingsState
    let saturday: any DaySettingsState
    let sunday: any DaySettingsState

	let list: any ListState

	let dayOffs: any CustomMultiSelectPickerState
	let dateRange: any DateRangePickerState
	var isEditable: Bool
	var isWeeklyHoursVisible: Bool
	var weeklyHoursNote: (any StringDesc)?
	let extraWorkDays: any ExtraWorkDaysState

    init() {
        monday = IOSDaySettingsState()
        tuesday = IOSDaySettingsState()
        wednesday = IOSDaySettingsState()
        thursday = IOSDaySettingsState()
        friday = IOSDaySettingsState()
        saturday = IOSDaySettingsState()
        sunday = IOSDaySettingsState()
		list = IOSListState<DaySettingsState>()
		dayOffs = IOSCustomMultiSelectPickerState()
		dateRange = IOSDateRangePickerState()
		isEditable = true
		isWeeklyHoursVisible = true
		weeklyHoursNote = nil
		extraWorkDays = IOSExtraWorkDaysState()
    }
}
