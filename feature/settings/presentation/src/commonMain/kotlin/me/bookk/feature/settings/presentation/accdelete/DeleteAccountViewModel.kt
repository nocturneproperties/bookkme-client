package me.bookk.feature.settings.presentation.accdelete

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.format
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.android.feature.settings.resources.SettingsRes
import me.bookk.core.coroutine.DispatcherProvider
import me.bookk.core.presentation.LaunchBehaviour
import me.bookk.core.presentation.ViewModel
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.date.DateLocalizer
import me.bookk.core.presentation.date.DateStyle
import me.bookk.core.presentation.error.PresentationNotification
import me.bookk.core.presentation.memory.weakVMClosure
import me.bookk.designsystem.leaveDemo
import me.bookk.designsystem.simple
import me.bookk.designsystem.uistate.TopBarSize
import me.bookk.designsystem.uistate.UIDemoNotice
import me.bookk.feature.settings.domain.api.GetAccountDeletion
import me.bookk.feature.settings.domain.api.LogOutAccount
import me.bookk.feature.settings.domain.api.ObserveDemoAccount
import me.bookk.feature.settings.domain.api.RequestAccountDeletion
import me.bookk.feature.settings.domain.api.entity.DemoAccount
import me.bookk.feature.settings.presentation.SettingsStateFactory
import me.bookk.feature.settings.presentation.accdelete.DeleteAccountNavigationDestination.Back
import me.bookk.feature.settings.presentation.accdelete.DeleteAccountNavigationDestination.KeepDemo
import me.bookk.feature.settings.presentation.confirmation.ChatConfirmationRequest
import kotlin.time.Instant

class DeleteAccountViewModel(
    private val requestAccountDeletion: RequestAccountDeletion,
    private val getAccountDeletion: GetAccountDeletion,
    private val observeDemoAccount: ObserveDemoAccount,
    private val logOutAccount: LogOutAccount,
    private val dateLocalizer: DateLocalizer,
    settingsStateFactory: SettingsStateFactory,
    vmArgs: VmArgs,
) : ViewModel(vmArgs) {

    val uiState: DeleteAccountState = settingsStateFactory.createDeleteAccountState().setup()

    private val deletion = ChatConfirmationRequest(
        viewModel = this,
        key = DELETE_KEY,
        state = uiState.chatConfirmation,
        button = uiState.deleteButton,
        notifications = uiState.notifications,
        action = { requestAccountDeletion() },
        onCompleted = { onAccountDeleted() },
        onError = { uiState.notifications.add(deletionFailure(it)) },
        isActionAllowed = { uiState.confirmation.isChecked },
    )

    init {
        observeDeletion()
        refreshDeletion()
    }

    private fun DeleteAccountState.setup() = apply {
        appBar.title = SettingsRes.strings.settings_delete_account_title.desc()
        appBar.size = TopBarSize.LARGE
        appBar.onBackClick = weakVMClosure { it.uiState.navigation.push(Back) }
        confirmationMessage = SettingsRes.strings.settings_delete_account_confirmation.desc()
        confirmation.text = SettingsRes.strings.settings_delete_account_confirmation_switch.desc()
        confirmation.isChecked = false
        confirmation.isVisible = false
        confirmation.onCheckedChange = weakVMClosure { vm, isChecked: Boolean ->
            vm.onAgreementChanged(isChecked)
        }
        deleteButton.text = SettingsRes.strings.settings_delete_account_confirmation_button.desc()
        deleteButton.isEnabled = false
        deleteButton.isVisible = false
        deleteButton.onClick = weakVMClosure { it.deletion.send() }
        chatConfirmation.onWriteAccessAnswered = weakVMClosure { vm, isGranted: Boolean ->
            vm.deletion.onWriteAccessAnswered(isGranted)
        }
        keepDemoButton.text = DesignSystem.strings.demo_keep_account.desc()
        keepDemoButton.isVisible = false
        keepDemoButton.onClick = weakVMClosure { it.openKeepDemo() }
        logOutButton.text = DesignSystem.strings.demo_log_out.desc()
        logOutButton.isVisible = false
        logOutButton.onClick = weakVMClosure { it.confirmLogOut() }
    }

    private fun openKeepDemo() {
        uiState.navigation.push(KeepDemo)
    }

    private fun confirmLogOut() {
        uiState.notifications.add(
            PresentationNotification.Message.leaveDemo(
                onKeep = weakVMClosure { it.openKeepDemo() },
                onLogOut = weakVMClosure { it.logOut() },
            ),
        )
    }

    private fun logOut() {
        launch(
            key = LOG_OUT_KEY,
            launchBehaviour = LaunchBehaviour.DropLatest,
            launchIn = DispatcherProvider.io,
            call = { logOutAccount() },
            onError = { uiState.notifications.add(it.notification()) },
        )
    }

    private fun observeDeletion() {
        combine(getAccountDeletion.flow(), observeDemoAccount()) { deletesAt, demo ->
            AccountStatus(deletesAt, demo)
        }
            .flowOn(DispatcherProvider.io)
            .safeOnEach { render(it) }
            .observe()
    }

    private fun refreshDeletion() {
        launch(
            key = REFRESH_KEY,
            launchBehaviour = LaunchBehaviour.DropLatest,
            launchIn = DispatcherProvider.io,
            call = { getAccountDeletion.refresh() },
            onError = { handleError(it) },
        )
    }

    private fun render(status: AccountStatus) {
        renderDemo(status.demo)
        renderDeletion(status)
    }

    private fun renderDemo(demo: DemoAccount?) {
        uiState.demoNotice = demo?.let { demoNotice(it) }
        uiState.keepDemoButton.isVisible = demo != null
        uiState.logOutButton.isVisible = demo != null
    }

    private fun demoNotice(demo: DemoAccount): UIDemoNotice {
        return UIDemoNotice(
            title = SettingsRes.strings.settings_demo_delete_title.desc(),
            message = SettingsRes.strings.settings_demo_delete_message.format(
                formatDate(demo.endsAt),
                formatDate(demo.erasedAt),
            ),
        )
    }

    private fun formatDate(instant: Instant): String {
        return dateLocalizer.forStyle(DateStyle.MEDIUM).format(
            instant.toLocalDateTime(TimeZone.currentSystemDefault()),
        )
    }

    private fun renderDeletion(status: AccountStatus) {
        val canRequestDeletion = status.deletesAt == null && status.demo == null
        uiState.pendingDeletion = status.deletesAt?.let { pendingDeletionMessage(it) }
        uiState.confirmation.isVisible = canRequestDeletion
        uiState.deleteButton.isVisible = canRequestDeletion
    }

    private fun pendingDeletionMessage(deletesAt: Instant): StringDesc {
        return SettingsRes.strings.settings_delete_account_pending.format(formatDate(deletesAt))
    }

    private fun deletionFailure(error: Throwable): PresentationNotification {
        return when (error) {
            is RequestAccountDeletion.Error.DeletionOnHold -> {
                PresentationNotification.Message.simple(
                    SettingsRes.strings.settings_delete_account_on_hold.desc(),
                )
            }

            else -> {
                error.notification()
            }
        }
    }

    private fun onAgreementChanged(isChecked: Boolean) {
        uiState.confirmation.isChecked = isChecked
        uiState.deleteButton.isEnabled = deletion.canSend()
    }

    private fun onAccountDeleted() {
        uiState.notifications.add(PresentationNotification.SuccessHaptic)
    }

    private data class AccountStatus(
        val deletesAt: Instant?,
        val demo: DemoAccount?,
    )

    private companion object {
        const val DELETE_KEY = "deleteAccount"
        const val LOG_OUT_KEY = "logOut"
        const val REFRESH_KEY = "accountDeletionStatus"
    }
}
