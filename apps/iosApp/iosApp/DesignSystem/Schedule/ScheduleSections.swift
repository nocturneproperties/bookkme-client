import SwiftUI
import shared

struct ScheduleSections: View {

	let state: any ScheduleState
	var dayOffsNote: String? = nil

	var body: some View {
		WeeklyHoursSection(state: state)
		DayOffsSection(state: state, note: dayOffsNote)
		ExtraWorkDaysSection(state: state)
	}
}

struct ExtraWorkDaysSection: View {

	let state: any ScheduleState

	var body: some View {
		let extraDays = IOSExtraWorkDaysState.cast(state.extraWorkDays)
		Section {
			ExtraWorkDayRows(extraDays: extraDays)
		} header: {
			Text(DesignSystem.strings().schedule_extra_work_days.desc().localized())
		} footer: {
			if !extraDays.notes.isEmpty {
				VStack(alignment: .leading, spacing: 8) {
					ForEach(Array(extraDays.notes.enumerated()), id: \.offset) { _, note in
						Text(note.localized())
					}
				}
			}
		}
	}
}

private struct ExtraWorkDayRows: View {

	let extraDays: IOSExtraWorkDaysState

	var body: some View {
		let editor = IOSExtraWorkDayEditorState.cast(extraDays.editor)
		if extraDays.rows.isEmpty {
			Text(DesignSystem.strings().schedule_no_extra_work_days.desc().localized())
				.font(.body)
				.foregroundStyle(AppColors.secondary)
				.multilineTextAlignment(.center)
				.frame(maxWidth: .infinity)
				.padding(.vertical, 16)
				.alignmentGuide(.listRowSeparatorLeading) { d in d[.leading] }
				.alignmentGuide(.listRowSeparatorTrailing) { d in d[.trailing] }
		}
		ForEach(extraDays.rows, id: \.id) { item in
			ExtraWorkDayRow(item: item)
		}
		if extraDays.isEditable {
			TextButton(extraDays.addButton)
				.buttonStyle(.textInList)
				.contentShape(Rectangle())
				.sheet(isPresented: Binding(
					get: { editor.isVisible },
					set: { editor.isVisible = $0 }
				)) {
					ExtraWorkDaySheet(editor: editor)
				}
		}
	}
}

private struct ExtraWorkDayRow: View {

	let item: ExtraWorkDayItem

	var body: some View {
		ScheduleValueRow(
			value: item.hours.localized(),
			onRemoveClick: item.onRemoveClick,
			onClick: item.onClick
		) {
			Text(item.title.localized())
			if let notice = item.notice {
				Text(notice.localized())
					.font(.footnote)
					.foregroundStyle(AppColors.warning)
			}
		}
	}
}

private struct ScheduleValueRow<Title: View>: View {

	let value: String
	let onRemoveClick: (() -> Void)?
	var onClick: (() -> Void)? = nil
	@ViewBuilder let title: () -> Title

	var body: some View {
		HStack(alignment: .center, spacing: 12) {
			if let onRemoveClick {
				RemoveRowButton {
					withAnimation {
						onRemoveClick()
					}
				}
			}
			HStack(spacing: 8) {
				VStack(alignment: .leading, spacing: 4) {
					title()
				}
				.frame(maxWidth: .infinity, alignment: .leading)
				Text(value)
					.foregroundStyle(AppColors.secondary)
					.multilineTextAlignment(.trailing)
			}
			.contentShape(Rectangle())
			.onTapGesture {
				onClick?()
			}
		}
	}
}

private struct ExtraWorkDaySheet: View {

	let editor: IOSExtraWorkDayEditorState

	var body: some View {
		let hours = editor.daySettings.impl()
		let saveButton = editor.saveButton.impl()
		NavigationStack {
			List {
				Section {
					DatePickerRow(state: editor.date)
				} footer: {
					if let error = editor.date.textField.supportingTextRes {
						Text(error.localized())
							.foregroundStyle(AppColors.error)
					}
				}
				Section {
					ForEach(hours.intervals, id: \.id) { interval in
						HoursRow(timeSettings: interval) {
							withAnimation {
								hours.onDeleteInterval(interval)
							}
						}
					}
					TextButton(hours.addTimeButton)
						.buttonStyle(.textInList)
				}
			}
			.screenBackground()
			.navigationTitle(DesignSystem.strings().schedule_extra_work_day_title.desc().localized())
			.navigationBarTitleDisplayMode(.inline)
			.sheetActions(
				confirmLabel: saveButton.text.localized(),
				isConfirmEnabled: saveButton.isEnabled,
				onCancel: { editor.isVisible = false }
			) {
				saveButton.onClick?()
			}
		}
		.presentationDetents([.medium, .large])
		.presentationBackground(AppColors.background)
	}
}

struct DayOffsSection: View {

	let state: any ScheduleState
	var note: String? = nil

	var body: some View {
		let schedule = IOSScheduleState.cast(state)
		Section {
			CustomMultiSelectPicker(
				schedule.dayOffs,
				pickerContent: {
					DateRangePicker(state: schedule.dateRange) {
						schedule.dayOffs.isPickerVisible = false
					}
				},
				itemContent: { item, onRemove in
					DayOffItem(item: item, onDeleteClick: schedule.dayOffs.isEditable ? onRemove : nil)
				}
			)
		} header: {
			Text(schedule.dayOffs.pickerTitle.localized())
		} footer: {
			if let note {
				Text(note)
			}
		}
	}
}

struct WeeklyHoursSection: View {

	let state: any ScheduleState

	var body: some View {
		let schedule = IOSScheduleState.cast(state)
		if schedule.isWeeklyHoursVisible {
			WeeklyHours(schedule: schedule)
		}
	}
}

private struct WeeklyHours: View {

	let schedule: IOSScheduleState

	var body: some View {
		let scheduleDays = schedule.list.items(DaySettingsState.self)
		Section {
			ScheduleStrip(schedule: scheduleDays)
				.listRowInsets(EdgeInsets())
			if let expanded = scheduleDays.first(where: { $0.isVisible }) {
				ScheduleDay(state: expanded, isEditable: schedule.isEditable)
					.listRowInsets(EdgeInsets())
			}
		} header: {
			Text(DesignSystem.strings().schedule_title.desc().localized())
		} footer: {
			if let note = schedule.weeklyHoursNote {
				Text(note.localized())
			}
		}
		.listRowSeparator(.hidden)
	}
}

private struct DayOffItem: View {
    let item: PickerPresentation
    let onDeleteClick: (() -> Void)?

    var body: some View {
		ScheduleValueRow(
			value: (item as? DateRangePickerPresentation)?.length.localized() ?? "",
			onRemoveClick: onDeleteClick
		) {
			Text(item.displayName.localized())
		}
    }
}

private struct ScheduleStrip: View {

    let schedule: [DaySettingsState]

    var body: some View {
		HStack(spacing: 0) {
			ForEach(schedule, id: \.id) { day in
				DayOfWeekCell(state: day) {
					withAnimation {
						for d in schedule {
							d.isVisible = d.id == day.id ? !d.isVisible : false
						}
					}
				}
			}
		}
		.padding(10)
    }
}

private struct DayOfWeekCell: View {
    let state: any DaySettingsState
    let onClick: () -> Void

    var body: some View {
        Button(action: onClick) {
            Text(state.dayIndicator.localized())
                .font(.headline)
                .frame(width: 40, height: 40)
				.foregroundStyle(state.isActive.isChecked ? AppColors.onAction : AppColors.primary)
                .background(state.isActive.isChecked ? AppColors.buttonPrimary : Color.clear, in: Circle())
                .overlay(
                    Circle()
						.stroke(AppColors.primary, lineWidth: state.isVisible ? 2 : 0)
                )
        }
        .buttonStyle(.plain)
        .frame(maxWidth: .infinity)
    }
}

private struct ScheduleDay: View {
    let state: any DaySettingsState
    let isEditable: Bool

    var body: some View {
		HStack(spacing: 8) {
			Text(state.dayIndicator.localized())
				.font(.headline)
				.frame(width: 40, height: 40)
				.foregroundStyle(AppColors.onAction)
				.background(state.isActive.isChecked ? AppColors.actionText : AppColors.inactive, in: Circle())
			Text(state.title.localized())
				.font(.headline)
				.frame(maxWidth: .infinity, alignment: .leading)
			StateSwitch(state: state.isActive) { newValue in
				state.isActive.onCheckedChange?(KotlinBoolean(bool: newValue))
			}
		}
		.padding(16)

		ForEach(state.intervals, id: \.id) { interval in
			TimeRow(timeSettings: interval, onDeleteClick: isEditable ? {
				withAnimation {
					state.onDeleteInterval(interval)
				}
			} : nil)
			.padding(.horizontal, 16)
			.padding(.bottom, 8)
		}

		if isEditable {
			TextButton(state.addTimeButton)
		}
    }
}

private struct TimeRow: View {
    let timeSettings: any TimeSettingState
    let onDeleteClick: (() -> Void)?

    var body: some View {
        HStack(spacing: 0) {
			if let onDeleteClick {
				RemoveRowButton(action: onDeleteClick)
					.padding(.trailing, 12)
			}
			TimePickerField(state: timeSettings.timeFromPicker)
				.textFieldStyle(.onElevated)
            Text("-")
                .font(.subheadline)
                .foregroundStyle(AppColors.secondary)
                .padding(.horizontal, 8)
            TimePickerField(state: timeSettings.timeToPicker)
				.textFieldStyle(.onElevated)
        }.background(AppColors.elevated)
    }
}

private struct HoursRow: View {
	let timeSettings: any TimeSettingState
	let onDeleteClick: () -> Void

	var body: some View {
		HStack(spacing: 12) {
			RemoveRowButton(action: onDeleteClick)
			PickerValueRow(label: DesignSystem.strings().schedule_extra_work_day_hours.desc().localized()) {
				TimePickerChip(state: timeSettings.timeFromPicker)
				Text("–")
					.foregroundStyle(AppColors.secondary)
				TimePickerChip(state: timeSettings.timeToPicker)
			}
		}
	}
}
