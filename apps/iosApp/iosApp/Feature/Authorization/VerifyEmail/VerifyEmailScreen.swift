import shared
import SwiftUI

struct VerifyEmailScreen: View {
    @EnvironmentObject var navigationStack: NavigationStackHolder
    @EnvironmentObject var keepDemo: KeepDemoPresenter
    @StateViewModel var viewModel: VerifyEmailViewModel

    init(pendingSignUp: ApiStartSignUpPendingSignUp) {
        self._viewModel = StateViewModel(wrappedValue: IOSAuthDiKt.verifyEmailVM(pendingSignUp: pendingSignUp))
    }

    init(pendingEmailChange: ApiStartEmailChangePendingEmailChange) {
        self._viewModel = StateViewModel(
            wrappedValue: IOSAuthDiKt.verifyEmailChangeVM(pendingEmailChange: pendingEmailChange)
        )
    }

    init(pendingDemoUpgrade: ApiStartDemoUpgradePendingDemoUpgrade) {
        self._viewModel = StateViewModel(
            wrappedValue: IOSAuthDiKt.verifyKeepDemoVM(pendingDemoUpgrade: pendingDemoUpgrade)
        )
    }

    var body: some View {
        let uiState = IOSVerifyEmailState.cast(viewModel.uiState)
        List {
            Section {
                Text(uiState.codeSentMessage.localized())
                    .foregroundStyle(AppColors.secondary)
            }
            SectionTextField(uiState.code, textContentType: .oneTimeCode)
                .textFieldStyle(.inList)
            Section {
                TextButton(uiState.resendButton)
					.listRowBackground(Color.clear)
					.listRowInsets(EdgeInsets())
			}.listRowSeparator(.hidden)
        }
        .listSectionSpacing(.compact)
        .scrollDismissesKeyboard(.immediately)
        .withNavigationBar(uiState.appBar)
        .sendLifecycleEventsTo(viewModel)
        .handleNotifications(uiState.notifications)
        .handleNavigation(uiState.navigation) { dest in
            switch dest {
            case is VerifyEmailDestinations.Back:
                navigationStack.popLast()

            case is VerifyEmailDestinations.EmailChanged:
                navigationStack.popLast(2)

            case is VerifyEmailDestinations.DemoKept:
                keepDemo.close()

            default:
                break
            }
        }
    }
}
