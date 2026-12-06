//
//  AddServiceScreen.swift
//  iosApp
//
//  Created by BookkMe on 29.05.2026.
//  Copyright © 2026 BookkMe. All rights reserved.
//

import shared
import SwiftUI

struct AddServiceScreen: View {
	
	@EnvironmentObject var navigationStack: NavigationStackHolder
	@StateViewModel var viewModel: AddServiceViewModel
	
	private enum FocusField {
		case name
		case duration
		case price
	}
	@FocusState private var focusedField: FocusField?
	
	init(businessId: KotlinUuid) {
		_viewModel = StateViewModel(wrappedValue: IosServicesPresentationDiKt.addServiceVM(businessId: businessId))
	}
	
	var body: some View {
		let uiState = IOSAddServiceState.cast(viewModel.uiState)
		List {
			Section {
				StateTextField(uiState.name)
					.focused($focusedField, equals: .name)
					.submitLabel(.next)
					.onSubmit {
						focusedField = .duration
					}
					.textFieldStyle(.inListTrailing)
				SingleSelectField(uiState.group) { onPick, onDismiss in
					SelectServiceGroupScreen(
						onSelected: { onPick(ServiceGroupOption(domain: $0)) },
						onDismiss: onDismiss
					)
				}
				.textFieldStyle(.inListTrailing)
			}
			Section {
				StateTextField(uiState.duration)
					.focused($focusedField, equals: .duration)
					.submitLabel(.next)
					.onSubmit {
						focusedField = .price
					}
					.textFieldStyle(.inListTrailing)
				StateTextField(uiState.price)
					.focused($focusedField, equals: .price)
					.submitLabel(.done)
					.textFieldStyle(.inListTrailing)
			}
			Section {
				StateSwitch(state: uiState.enabled_)
			}
			ServiceEmployeesSection(state: uiState.employees)
		}
		.toolbar {
			TextButton(uiState.create)
		}
		.listSectionSpacing(.compact)
		.scrollDismissesKeyboard(.immediately)
		.withNavigationBar(uiState.appBar)
		.sendLifecycleEventsTo(viewModel)
		.handleNotifications(uiState.notifications)
		.handleNavigation(uiState.navigation) { destination in
			switch destination {
			case is AddServiceDestination.Back:
				navigationStack.popLast()
			default:
				break
			}
		}
	}
}

#Preview {
	AddServiceScreen(businessId: KotlinUuid.companion.random())
}
