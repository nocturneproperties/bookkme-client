import shared
import SwiftUI

struct BusinessLinkScreen: View {
    @EnvironmentObject var navigationStack: NavigationStackHolder
    @EnvironmentObject var keepDemo: KeepDemoPresenter
    @StateViewModel var viewModel: BusinessLinkViewModel

    init(businessId: KotlinUuid, closesWhenSaved: Bool = false) {
        self._viewModel = StateViewModel(
            wrappedValue: IOSBusinessDiKt.businessLinkVM(id: businessId, closesWhenSaved: closesWhenSaved)
        )
    }

    var body: some View {
        let state = IOSBusinessLinkState.cast(viewModel.uiState)
        BusinessLinkContent(state: state)
            .scrollDismissesKeyboard(.immediately)
            .withNavigationBar(state.appBar)
            .sendLifecycleEventsTo(viewModel)
            .handleNotifications(state.notifications)
            .handleNavigation(state.navigation) { destination in
                switch destination {
                case is BusinessLinkDestinations.Back:
                    navigationStack.popLast()
                case is BusinessLinkDestinations.KeepDemo:
                    keepDemo.open()
                default:
                    break
                }
            }
    }
}

struct BusinessLinkContent: View {
    let state: IOSBusinessLinkState

    var body: some View {
        List {
            description
            nameSection
            changeNote
        }
        .listStyle(.automatic)
        .refreshable { await state.refresh.impl().awaitRefresh() }
    }

    private var description: some View {
        Section {
            InfoNote(text: BusinessRes.strings().business_link_description.desc().localized())
                .listRowInsets(EdgeInsets())
                .listRowBackground(Color.clear)
        }
    }

    private var nameSection: some View {
        Section {
            HStack(spacing: 8) {
                StateTextField(state.name)
                    .textInputAutocapitalization(.never)
                    .autocorrectionDisabled()
                    .textFieldStyle(.inList)
                if state.share.isVisible {
                    TextButton(state.share)
                        .buttonStyle(.textAction)
                        .fixedSize()
                }
            }
        } header: {
            Text(BusinessRes.strings().business_link_name_label.desc().localized())
                .textCase(nil)
        } footer: {
            VStack(alignment: .leading, spacing: 8) {
                if let loadError = state.loadError {
                    Text(loadError.localized())
                        .foregroundStyle(AppColors.error)
                }
                Text(state.preview.localized())
                    .font(.body.weight(.semibold))
                    .foregroundStyle(AppColors.actionText)
            }
        }
    }

    private var changeNote: some View {
        Section {
        } footer: {
            Text(BusinessRes.strings().business_link_change_note.desc().localized())
        }
    }
}
