package me.bookk.feature.dashboard.presentation.state

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import me.bookk.designsystem.uistate.AndroidButtonState
import me.bookk.designsystem.uistate.AndroidNavigationState
import me.bookk.designsystem.uistate.AndroidNotificationState
import me.bookk.designsystem.uistate.AndroidRefreshState
import me.bookk.designsystem.uistate.ButtonState
import me.bookk.designsystem.uistate.NavigationState
import me.bookk.designsystem.uistate.PresentationNotificationState
import me.bookk.designsystem.uistate.RefreshState
import me.bookk.feature.dashboard.presentation.DashboardHomeNavigationDestination

class AndroidDashboardState(
    override val tabItems: TabItemsState,
    override val navigation: NavigationState<DashboardHomeNavigationDestination>,
    override val home: DashboardHomeState,
    override val notifications: PresentationNotificationState,
) : DashboardState {
    constructor(initData: TabItemsState.InitData) : this(
        tabItems = AndroidTabItemState(initData),
        navigation = AndroidNavigationState(),
        home = AndroidDashboardHomeState(),
        notifications = AndroidNotificationState(),
    )
}

class AndroidTabItemState(
    selectedItemId: TabItem.Id,
    override val items: List<TabItem>,
) : TabItemsState {

    override var selectedItemId: TabItem.Id by mutableStateOf(selectedItemId)

    constructor(initData: TabItemsState.InitData) : this(
        selectedItemId = initData.selectedItemId,
        items = initData.tabInitData.map { AndroidTabItem(it) },
    )
}

class AndroidTabItem(
    data: TabItem.InitData,
) : TabItem {
    override val id: TabItem.Id = data.id
    override val text: StringDesc = data.text
    override var badgeText: StringDesc? by mutableStateOf(data.badgeText)
    override var isEnabled: Boolean by mutableStateOf(data.isEnabled)
}

class AndroidDashboardHomeState : DashboardHomeState {
    override var content: HomeContent? by mutableStateOf(null)
    override val onboarding: OnboardingState = AndroidOnboardingState()
}

class AndroidOnboardingState : OnboardingState {
    override var setupSubtitle: StringDesc by mutableStateOf("".desc())
    override var setupNote: StringDesc? by mutableStateOf(null)
    override var awaitingSetupMessage: StringDesc by mutableStateOf("".desc())
    override var onCreateBusinessClick: (() -> Unit)? by mutableStateOf(null)
    override var onJoinBusinessClick: (() -> Unit)? by mutableStateOf(null)
    override val serviceStep: OnboardingStepState = AndroidOnboardingStepState()
    override val appointmentsStep: OnboardingStepState = AndroidOnboardingStepState()
    override val workHoursStep: OnboardingStepState = AndroidOnboardingStepState()
    override val bookingLinkStep: OnboardingStepState = AndroidOnboardingStepState()
    override val notificationsStep: OnboardingStepState = AndroidOnboardingStepState()
    override var businesses: List<OnboardingBusinessItem> by mutableStateOf(emptyList())
    override var onBusinessClick: ((OnboardingBusinessItem) -> Unit)? by mutableStateOf(null)
    override val refresh: RefreshState = AndroidRefreshState()
}

class AndroidOnboardingStepState : OnboardingStepState {
    override var title: StringDesc by mutableStateOf("".desc())
    override var subtitle: StringDesc by mutableStateOf("".desc())
    override var isDone: Boolean by mutableStateOf(false)
    override var isEnabled: Boolean by mutableStateOf(false)
    override var onClick: (() -> Unit)? by mutableStateOf(null)
    override val skip: ButtonState = AndroidButtonState(isVisible = false)
}
