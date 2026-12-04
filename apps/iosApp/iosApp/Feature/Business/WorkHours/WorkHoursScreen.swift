import shared
import SwiftUI

struct WorkHoursScreen: View {
    @EnvironmentObject var navigationStack: NavigationStackHolder
    @StateViewModel var viewModel: WorkHoursViewModel

    init() {
        self._viewModel = StateViewModel(wrappedValue: IOSBusinessDiKt.workHoursVM())
    }

    var body: some View {
        let state = IOSWorkHoursState.cast(viewModel.uiState)
        List {
            Section {
                InfoNote(text: state.note.localized())
                    .listRowInsets(EdgeInsets())
                    .listRowBackground(Color.clear)
            }
            WeeklyHoursSection(state: state.schedule)
        }
        .listSectionSpacing(.compact)
        .toolbar {
            TextButton(state.save)
        }
        .withNavigationBar(state.appBar)
        .sendLifecycleEventsTo(viewModel)
        .handleNotifications(state.notifications)
        .handleNavigation(state.navigation) { destination in
            switch destination {
            case is WorkHoursDestinations.Back:
                navigationStack.popLast()
            default:
                break
            }
        }
    }
}
