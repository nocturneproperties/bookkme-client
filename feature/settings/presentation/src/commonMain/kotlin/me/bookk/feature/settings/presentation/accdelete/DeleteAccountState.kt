package me.bookk.feature.settings.presentation.accdelete

import dev.icerock.moko.resources.desc.StringDesc
import me.bookk.designsystem.uistate.AppBarState
import me.bookk.designsystem.uistate.BooleanState
import me.bookk.designsystem.uistate.ButtonState
import me.bookk.designsystem.uistate.NavigationState
import me.bookk.designsystem.uistate.PresentationNotificationState
import me.bookk.designsystem.uistate.UIDemoNotice
import me.bookk.feature.settings.presentation.confirmation.ChatConfirmationState

interface DeleteAccountState {
    val appBar: AppBarState
    var confirmationMessage: StringDesc
    var pendingDeletion: StringDesc?
    var demoNotice: UIDemoNotice?
    val keepDemoButton: ButtonState
    val logOutButton: ButtonState
    val confirmation: BooleanState
    val deleteButton: ButtonState
    val chatConfirmation: ChatConfirmationState

    val notifications: PresentationNotificationState
    val navigation: NavigationState<DeleteAccountNavigationDestination>
}
