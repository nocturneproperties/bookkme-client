package me.bookk.feature.settings.presentation.passkey

import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.desc.image.ImageDesc
import dev.icerock.moko.resources.format
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.android.feature.settings.resources.SettingsRes
import me.bookk.core.UsedInSwift
import me.bookk.core.coroutine.DispatcherProvider
import me.bookk.core.presentation.ViewModel
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.date.DateLocalizer
import me.bookk.core.presentation.date.DateStyle
import me.bookk.core.presentation.error.ActionType
import me.bookk.core.presentation.error.ButtonDescriptor
import me.bookk.core.presentation.error.PresentationNotification
import me.bookk.core.presentation.memory.weakVMClosure
import me.bookk.designsystem.keepDemoFirst
import me.bookk.designsystem.resources.icon.add
import me.bookk.designsystem.simple
import me.bookk.designsystem.uistate.AppBarActionState
import me.bookk.designsystem.uistate.addAction
import me.bookk.designsystem.uistate.startLoading
import me.bookk.designsystem.uistate.stopLoading
import me.bookk.feature.settings.domain.api.CreateNewPasskey
import me.bookk.feature.settings.domain.api.DeletePasskey
import me.bookk.feature.settings.domain.api.GetAvailablePasskeys
import me.bookk.feature.settings.domain.api.entity.Passkey
import me.bookk.feature.settings.presentation.SettingsStateFactory
import me.bookk.feature.settings.presentation.passkey.PasskeyState.PasskeyItem
import kotlin.uuid.Uuid

class PasskeyViewModel(
    private val deletePasskey: DeletePasskey,
    private val createNewPasskey: CreateNewPasskey,
    private val getAvailablePasskeys: GetAvailablePasskeys,
    private val dateLocalizer: DateLocalizer,
    settingsStateFactory: SettingsStateFactory,
    vmArgs: VmArgs,
) : ViewModel(vmArgs) {

    val uiState = settingsStateFactory.createPasskeyState(createInitData())
    private val addPasskey: AppBarActionState = uiState.appBar.addAction(
        contentDescription = SettingsRes.strings.settings_passkey_add_button.desc(),
        icon = ImageDesc.add,
        onClick = weakVMClosure { it.onAddPasskeyClick() },
    )

    init {
        uiState.appBar.onBackClick = weakVMClosure {
            it.uiState.navigation.push(PasskeyNavigationDestination.Back)
        }
        getPasskeyList()
    }

    private fun onAddPasskeyClick() {
        launch(
            launchIn = DispatcherProvider.io,
            onStart = { addPasskey.startLoading() },
            call = {
                createNewPasskey()
                getAvailablePasskeys()
            },
            onComplete = {
                uiState.notification.add(PresentationNotification.SuccessHaptic)
                updatePasskeyList(it)
            },
            onTerminate = { addPasskey.stopLoading() },
            onError = { uiState.notification.add(it.addPasskeyErrorNotification()) },
        )
    }

    private fun Throwable.addPasskeyErrorNotification(): PresentationNotification {
        return when (this) {
            is CreateNewPasskey.Error.PasskeysLimitReached -> {
                PresentationNotification.Message.simple(
                    SettingsRes.strings.settings_passkey_limit_reached_error.desc(),
                )
            }

            is CreateNewPasskey.Error.DemoUpgradeRequired -> {
                PresentationNotification.Message.keepDemoFirst(
                    message = SettingsRes.strings.settings_demo_passkey_message.desc(),
                    onKeep = weakVMClosure {
                        it.uiState.navigation.push(PasskeyNavigationDestination.KeepDemo)
                    },
                )
            }

            else -> {
                errorMapper.mapToNotification(this)
            }
        }
    }

    fun onDeletePasskeyClick(passkeyItem: PasskeyItem) {
        uiState.notification.add(
            PresentationNotification.Message(
                title = SettingsRes.strings.settings_passkey_delete_dialog_title.desc(),
                message = SettingsRes.strings.settings_passkey_delete_dialog_message.format(
                    passkeyItem.title,
                ),
                buttons = listOf(
                    ButtonDescriptor(
                        text = DesignSystem.strings.action_cancel.desc(),
                        actionType = ActionType.CANCEL,
                    ),
                    ButtonDescriptor(
                        text = DesignSystem.strings.action_confirm.desc(),
                        actionType = ActionType.NEGATIVE,
                        onClick = { deletePasskeyById(passkeyItem.id) },
                    ),
                ),
            ),
        )
    }

    @UsedInSwift
    fun onDeletePasskeyList(itemList: List<PasskeyItem>) {
        uiState.notification.add(
            PresentationNotification.Message(
                title = SettingsRes.strings.settings_passkey_delete_dialog_title.desc(),
                message = SettingsRes.strings.settings_passkey_delete_dialog_message.format(
                    itemList.joinToString { it.title },
                ),
                buttons = listOf(
                    ButtonDescriptor(
                        text = DesignSystem.strings.action_cancel.desc(),
                        actionType = ActionType.CANCEL,
                    ),
                    ButtonDescriptor(
                        text = DesignSystem.strings.action_confirm.desc(),
                        actionType = ActionType.NEGATIVE,
                        onClick = { deletePasskeyByIdList(itemList.map { it.id }) },
                    ),
                ),
            ),
        )
    }

    fun getPasskeyList() {
        launch(
            launchIn = DispatcherProvider.io,
            onStart = { uiState.refresh.isRefreshing = true },
            call = { getAvailablePasskeys() },
            onComplete = ::updatePasskeyList,
            onError = { uiState.notification.add(errorMapper.mapToNotification(it)) },
            onTerminate = { uiState.refresh.isRefreshing = false },
        )
    }

    private fun deletePasskeyById(id: Uuid) {
        launch(
            launchIn = DispatcherProvider.io,
            call = {
                deletePasskey(id)
                getAvailablePasskeys()
            },
            onComplete = ::onPasskeysDeleted,
            onError = ::onDeletePasskeyError,
        )
    }

    private fun deletePasskeyByIdList(ids: List<Uuid>) {
        launch(
            launchIn = DispatcherProvider.io,
            call = {
                ids.forEach { id ->
                    deletePasskey(id)
                }
                getAvailablePasskeys()
            },
            onComplete = ::onPasskeysDeleted,
            onError = ::onDeletePasskeyError,
        )
    }

    private fun onDeletePasskeyError(error: Throwable) {
        when (error) {
            is DeletePasskey.Error.LastPasskey -> {
                uiState.notification.add(
                    PresentationNotification.Message.simple(
                        SettingsRes.strings.settings_passkey_last_error.desc(),
                    ),
                )
            }

            else -> {
                uiState.notification.add(error.notification())
            }
        }
    }

    private fun onPasskeysDeleted(passkeys: List<Passkey>) {
        uiState.notification.add(PresentationNotification.SuccessHaptic)
        updatePasskeyList(passkeys)
    }

    private fun updatePasskeyList(passkeys: List<Passkey>) {
        val localized = dateLocalizer.forStyle(DateStyle.MEDIUM)
        uiState.replacePasskeyList(passkeys.map { it.toViewItem(localized, passkeys.size) })
    }

    private fun Passkey.toViewItem(
        formatter: DateLocalizer.Formatter,
        totalItemCount: Int,
    ): PasskeyItem {
        return PasskeyItem(
            id = id,
            title = name,
            isBackedUp = isBackedUp,
            isDeletable = totalItemCount > 1,
            addedOn = SettingsRes.strings.settings_passkey_added_on_format.format(
                formatter.format(createdAt.date),
            ),
        )
    }

    companion object {
        fun createInitData(): PasskeyState.InitData {
            return PasskeyState.InitData(
                title = SettingsRes.strings.settings_passkey_title.desc(),
            )
        }
    }
}
