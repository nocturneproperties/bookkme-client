package me.bookk.feature.dashboard.presentation

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import me.bookk.designsystem.test.FakeButtonState
import me.bookk.feature.dashboard.presentation.state.OnboardingStepState

internal class FakeOnboardingStepState : OnboardingStepState {
    override var title: StringDesc = "".desc()
    override var subtitle: StringDesc = "".desc()
    override var isDone: Boolean = false
    override var isEnabled: Boolean = false
    override var onClick: (() -> Unit)? = null
    override val skip = FakeButtonState().apply { isVisible = false }
}
