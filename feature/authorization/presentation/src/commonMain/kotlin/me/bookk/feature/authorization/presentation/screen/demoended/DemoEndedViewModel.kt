package me.bookk.feature.authorization.presentation.screen.demoended

import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.format
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flowOn
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.android.feature.authorization.resources.AuthRes
import me.bookk.core.coroutine.DispatcherProvider
import me.bookk.core.presentation.LaunchBehaviour
import me.bookk.core.presentation.ViewModel
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.date.DateLocalizer
import me.bookk.core.presentation.date.DateStyle
import me.bookk.core.presentation.error.PresentationNotification
import me.bookk.core.presentation.memory.weakVMClosure
import me.bookk.designsystem.leaveDemo
import me.bookk.designsystem.uistate.ButtonState
import me.bookk.designsystem.uistate.startLoading
import me.bookk.designsystem.uistate.stopLoading
import me.bookk.feature.authorization.domain.api.LogOut
import me.bookk.feature.authorization.domain.api.ObserveDemo
import me.bookk.feature.authorization.domain.entity.Demo
import me.bookk.feature.authorization.presentation.AuthStateFactory
import kotlin.time.Clock
import kotlin.time.Instant

class DemoEndedViewModel(
    private val observeDemo: ObserveDemo,
    private val logOut: LogOut,
    private val clock: Clock,
    private val dateLocalizer: DateLocalizer,
    stateFactory: AuthStateFactory,
    vmArgs: VmArgs,
) : ViewModel(vmArgs) {

    val uiState: DemoEndedState = stateFactory.createDemoEndedState().setup()
    private val presentedAt = MutableStateFlow(clock.now())

    init {
        observeEndedDemo()
    }

    override fun onViewPresented() {
        presentedAt.value = clock.now()
    }

    private fun DemoEndedState.setup() = apply {
        keepButton.text = DesignSystem.strings.demo_keep_account.desc()
        keepButton.onClick = weakVMClosure { it.openKeepDemo() }
        logOutButton.text = DesignSystem.strings.demo_log_out.desc()
        logOutButton.onClick = weakVMClosure { it.confirmLogOut() }
        signInButton.text = AuthRes.strings.demo_over_sign_in.desc()
        signInButton.onClick = weakVMClosure { it.leave(it.uiState.signInButton) }
        signInButton.isVisible = false
    }

    private fun observeEndedDemo() {
        observeDemo()
            .filterNotNull()
            .combine(presentedAt) { demo, now -> demo to (now >= demo.erasedAt) }
            .flowOn(DispatcherProvider.io)
            .safeOnEach { (demo, isOver) -> render(demo, isOver) }
            .observe()
    }

    private fun render(demo: Demo, isOver: Boolean) {
        uiState.keepButton.isVisible = !isOver
        uiState.logOutButton.isVisible = !isOver
        uiState.signInButton.isVisible = isOver
        if (isOver) {
            uiState.headline = AuthRes.strings.demo_over_headline.desc()
            uiState.message = AuthRes.strings.demo_over_message.desc()
        } else {
            uiState.headline = AuthRes.strings.demo_ended_headline.desc()
            uiState.message = AuthRes.strings.demo_ended_message.format(formatDate(demo.erasedAt))
        }
    }

    private fun formatDate(instant: Instant): String {
        return dateLocalizer.forStyle(DateStyle.MEDIUM).format(
            instant.toLocalDateTime(TimeZone.currentSystemDefault()),
        )
    }

    private fun openKeepDemo() {
        uiState.navigation.push(DemoEndedDestinations.KeepDemo)
    }

    private fun confirmLogOut() {
        uiState.notifications.add(
            PresentationNotification.Message.leaveDemo(
                onKeep = weakVMClosure { it.openKeepDemo() },
                onLogOut = weakVMClosure { it.leave(it.uiState.logOutButton) },
            ),
        )
    }

    private fun leave(button: ButtonState) {
        launch(
            key = LEAVE_KEY,
            launchBehaviour = LaunchBehaviour.DropLatest,
            launchIn = DispatcherProvider.io,
            onStart = { button.startLoading() },
            call = { logOut() },
            onError = { uiState.notifications.add(it.notification()) },
            onTerminate = { button.stopLoading() },
        )
    }

    private companion object {
        const val LEAVE_KEY = "leave_demo"
    }
}
