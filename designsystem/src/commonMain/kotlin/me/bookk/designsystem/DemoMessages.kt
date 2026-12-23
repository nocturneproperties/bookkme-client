package me.bookk.designsystem

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.core.presentation.error.ActionType
import me.bookk.core.presentation.error.ButtonDescriptor
import me.bookk.core.presentation.error.PresentationNotification
import me.bookk.designsystem.uistate.UIDemoNotice

fun PresentationNotification.Message.Companion.keepDemoFirst(
    message: StringDesc,
    onKeep: () -> Unit,
): PresentationNotification.Message {
    return PresentationNotification.Message(
        title = DesignSystem.strings.demo_keep_first_title.desc(),
        message = message,
        buttons = listOf(cancelButton(), keepDemoButton(onKeep)),
    )
}

fun PresentationNotification.Message.Companion.leaveDemo(
    onKeep: () -> Unit,
    onLogOut: () -> Unit,
): PresentationNotification.Message {
    return PresentationNotification.Message(
        title = DesignSystem.strings.demo_log_out_title.desc(),
        message = DesignSystem.strings.demo_log_out_message.desc(),
        buttons = listOf(
            keepDemoButton(onKeep),
            ButtonDescriptor(
                text = DesignSystem.strings.demo_log_out.desc(),
                actionType = ActionType.NEGATIVE,
                onClick = onLogOut,
            ),
            cancelButton(),
        ),
    )
}

fun exportDemoNotice(): UIDemoNotice {
    return UIDemoNotice(
        title = DesignSystem.strings.demo_keep_first_title.desc(),
        message = DesignSystem.strings.demo_export_message.desc(),
    )
}

private fun keepDemoButton(onKeep: () -> Unit): ButtonDescriptor {
    return ButtonDescriptor(
        text = DesignSystem.strings.demo_keep_account.desc(),
        actionType = ActionType.POSITIVE,
        onClick = onKeep,
    )
}

private fun cancelButton(): ButtonDescriptor {
    return ButtonDescriptor(
        text = DesignSystem.strings.action_cancel.desc(),
        actionType = ActionType.CANCEL,
    )
}
