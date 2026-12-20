import SwiftUI
import shared

struct EditEmployeeScreen: View {
	@EnvironmentObject var navigationStack: NavigationStackHolder
	@StateViewModel var viewModel: EditEmployeeViewModel

	init(id: KotlinUuid, name: String) {
		_viewModel = StateViewModel(wrappedValue: IosEmployeesPresentationDiKt.editEmployeeVM(id: id, name: name))
	}

	var body: some View {
		let state = IOSEditEmployeeState.cast(viewModel.uiState)
		List {
			ListBannerErrorSection(state: state.bannerError)
			if state.isContentVisible {
				Section {
					ForEach(state.contacts.items(InfoLine.self)) { line in
						InfoSection(section: line)
					}
				}

				if state.labelField.isVisible {
					SectionTextField(state.labelField)
						.textFieldStyle(.inList)
				}

				Section {
					SingleSelectField(state.scheduleFollowing)
						.textFieldStyle(.inList)
				} footer: {
					if let note = state.scheduleFollowing.textField.supportingTextRes {
						Text(note.localized())
					}
				}

				WeeklyHoursSection(state: state.schedule)

				DayOffsSection(state: state.schedule)

				ExtraWorkDaysSection(state: state.schedule)

				Section {
					QuantitySelectSingleSelectField(
						state.services,
						screenPicker: { dismiss in
							AnyView(
								SelectServicesScreen(
									selectedIds: EmployeeServicePresentationKt.pickedServiceIds(state.services),
									onSelected: { ids in
										withAnimation { state.onServicesPicked(ids) }
										dismiss()
									},
									onDismiss: dismiss
								)
							)
						}
					) { item, onRemove in
						EmployeeServiceItem(
							service: item as! EmployeeServicePresentation,
							onRemove: state.services.isEditable ? onRemove : nil
						)
					}
					.listRowInsets(EdgeInsets())
				} header: {
					Text(state.services.pickerTitle.localized())
				}

				if state.suspension.isVisible {
					Section {
						StateButton(state.suspension)
					}
					.listRowInsets(EdgeInsets())
					.listRowBackground(Color.clear)
				}

				if state.isPermissionsVisible {
					ForEach(state.permissions.items(ResourcePermissionState.self), id: \.id) { permission in
						ResourcePermissionSection(state: permission)
					}
				} else if let hint = state.permissionsHint {
					Section {
					} header: {
						Text(EmployeesRes.strings().employees_edit_permissions.desc().localized())
					} footer: {
						Text(hint.localized())
					}
				}
			}
		}
		.listSectionSpacing(.compact)
		.animation(.easeInOut(duration: 0.25), value: state.bannerError != nil)
		.toolbar {
			if state.save.isVisible {
				TextButton(state.save)
			}
		}
		.withNavigationBar(state.appBar)
		.sendLifecycleEventsTo(viewModel)
		.handleNotifications(state.notifications)
		.handleNavigation(state.navigation) { destination in
			switch destination {
			case is EditEmployeeDestinations.Back:
				navigationStack.popLast()
			default:
				break
			}
		}
	}
}

private struct ResourcePermissionSection: View {
	let state: any ResourcePermissionState

	var body: some View {
		Section {
			StateSwitch(state: state.canView)
			StateSwitch(state: state.canUpdate)
			StateSwitch(state: state.canDelete)
		} header: {
			Text(state.title.localized())
		}
	}
}

private struct EmployeeServiceItem: View {
	let service: EmployeeServicePresentation
	let onRemove: (() -> Void)?

	var body: some View {
		HStack(spacing: 0) {
			VStack(alignment: .leading, spacing: 2) {
				Text(service.displayName.localized())
					.font(.headline)
					.foregroundStyle(AppColors.primary)
				Text(service.duration.localized())
					.font(.caption)
					.foregroundStyle(AppColors.secondary)
			}
			.padding(.leading, 16)
			Spacer(minLength: 8)
			Text(service.price)
				.font(.headline)
				.foregroundStyle(AppColors.primary)
			if let onRemove {
				CircleSymbolButton(symbol: .minus, action: onRemove)
					.padding(.trailing, 8)
			} else {
				Spacer()
					.frame(width: 16)
			}
		}
		.padding(.vertical, 16)
	}
}
