package me.bookk.feature.dashboard.presentation.state

import dev.icerock.moko.resources.desc.StringDesc
import me.bookk.designsystem.uistate.ButtonState
import me.bookk.designsystem.uistate.RefreshState
import kotlin.uuid.Uuid

interface DashboardHomeState {
    var content: HomeContent?
    val onboarding: OnboardingState
}

sealed class HomeContent {
    data object NoBusiness : HomeContent()
    data object BusinessNotSelected : HomeContent()
    data object SetupRequired : HomeContent()
    data object AwaitingSetup : HomeContent()
    data object ActivePlugin : HomeContent()
}

interface OnboardingState {
    var setupSubtitle: StringDesc
    var setupNote: StringDesc?
    var awaitingSetupMessage: StringDesc
    var onCreateBusinessClick: (() -> Unit)?
    var onJoinBusinessClick: (() -> Unit)?
    val serviceStep: OnboardingStepState
    val appointmentsStep: OnboardingStepState
    val workHoursStep: OnboardingStepState
    val bookingLinkStep: OnboardingStepState
    val notificationsStep: OnboardingStepState
    var businesses: List<OnboardingBusinessItem>
    var onBusinessClick: ((OnboardingBusinessItem) -> Unit)?
    val refresh: RefreshState
}

interface OnboardingStepState {
    var title: StringDesc
    var subtitle: StringDesc
    var isDone: Boolean
    var isEnabled: Boolean
    var onClick: (() -> Unit)?
    val skip: ButtonState
}

data class OnboardingBusinessItem(
    val id: Uuid,
    val name: String,
)
