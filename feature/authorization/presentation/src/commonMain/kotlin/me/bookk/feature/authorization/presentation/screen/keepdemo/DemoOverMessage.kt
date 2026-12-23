package me.bookk.feature.authorization.presentation.screen.keepdemo

import dev.icerock.moko.resources.desc.desc
import me.bookk.android.feature.authorization.resources.AuthRes
import me.bookk.core.presentation.error.ButtonDescriptor
import me.bookk.core.presentation.error.PresentationNotification

internal fun demoOverMessage(onConfirm: () -> Unit): PresentationNotification.Message {
    return PresentationNotification.Message(
        title = AuthRes.strings.keep_demo_over_title.desc(),
        message = AuthRes.strings.keep_demo_over_message.desc(),
        buttons = listOf(
            ButtonDescriptor(
                text = AuthRes.strings.demo_over_sign_in.desc(),
                onClick = onConfirm,
            ),
        ),
    )
}
