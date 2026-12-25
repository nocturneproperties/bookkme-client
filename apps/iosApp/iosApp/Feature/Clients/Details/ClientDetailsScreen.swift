//
//  ClientDetailsScreen.swift
//  iosApp
//
//  Created by BookkMe on 07.05.2026.
//  Copyright © 2026 BookkMe. All rights reserved.
//

import SwiftUI
import shared

struct ClientDetailsScreen: View {
	
	@EnvironmentObject var navigationStack: NavigationStackHolder
	@StateViewModel var viewModel: ClientDetailsViewModel
	
	init(id: KotlinUuid, name: String) {
		_viewModel = StateViewModel(wrappedValue: IosClientsPresentationDiKt.createClientDetailsVM(id: id, name: name))
	}
	
	var body: some View {
		let uiState = viewModel.uiState
		let listState = IOSListState<InfoLine>.cast(uiState.infoSections)
		ListGroup(listState: listState, listStyle: .automatic) { section in
			InfoSection(section: section)
		} header: {
			EmptyView()
		} footer: {
			ActivitySection(activity: uiState.activity)
			SuspensionSection(suspension: IOSBooleanState.cast(uiState.suspension))
		}
		.refreshable { await uiState.refresh.impl().awaitRefresh() }
		.withNavigationBar(uiState.appBar)
		.handleNotifications(uiState.notifications)
		.sendLifecycleEventsTo(viewModel)
		.handleNavigation(uiState.navigation) { dest in
			switch dest {
			case is ClientDetailsDestination.Back:
				navigationStack.popLast()
			case let dest as ClientDetailsDestination.Edit:
				navigationStack.push(ClientsDestinations.EditClient(id: dest.id))
			case let dest as ClientDetailsDestination.AppointmentHistory:
				navigationStack.push(
					AppointmentsDestination.History(
						businessId: dest.businessId,
						clientId: dest.clientId,
						unresolvedOnly: false,
						from: nil,
						to: nil
					)
				)
			default :
				break
			}
		}
	}
}

private struct ActivitySection: View {
	let activity: [Action]

	var body: some View {
		if !activity.isEmpty {
			Section {
				ForEach(Array(activity.enumerated()), id: \.offset) { _, action in
					SectionView(action: action)
				}
			} header: {
				Text(ClientsRes.strings().clients_details_activity.desc().localized())
			}
		}
	}
}

private struct SuspensionSection: View {
	let suspension: IOSBooleanState

	var body: some View {
		if suspension.isVisible {
			SectionStateCheckBox(suspension)
		}
	}
}
