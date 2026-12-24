package me.bookk.feature.authorization.presentation.troubleshoot.state

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.image.ImageDesc
import me.bookk.designsystem.uistate.AppBarState
import me.bookk.designsystem.uistate.ButtonState
import me.bookk.designsystem.uistate.NavigationState
import me.bookk.feature.authorization.presentation.troubleshoot.TroubleshootNavigationDestination

interface TroubleshootState {
    val appBar: AppBarState
    var subtitle: StringDesc
    var reasons: List<TroubleshootReason>
    val contactSupportButton: ButtonState
    val restoreAccessButton: ButtonState

    val navigation: NavigationState<TroubleshootNavigationDestination>
}

data class TroubleshootReason(
    val id: Int,
    val icon: ImageDesc,
    val title: StringDesc,
    val explanation: StringDesc,
)
