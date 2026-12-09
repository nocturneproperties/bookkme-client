package me.bookk.feature.booking.demo

import dev.icerock.moko.resources.desc.desc
import kotlinx.coroutines.CancellationException
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.core.presentation.error.ButtonDescriptor
import me.bookk.core.presentation.error.ErrorDescription
import me.bookk.core.presentation.error.ErrorMapper
import me.bookk.core.presentation.error.PresentationNotification

internal class DemoErrorMapper : ErrorMapper {
    override fun mapToNotification(e: Throwable): PresentationNotification {
        return when (e) {
            is CancellationException -> PresentationNotification.Ignore

            else -> PresentationNotification.Message(
                message = DesignSystem.strings.error_unexpected.desc(),
                buttons = listOf(ButtonDescriptor(text = DesignSystem.strings.action_ok.desc())),
            )
        }
    }

    override fun mapToDescription(e: Throwable): ErrorDescription {
        return ErrorDescription(
            title = DesignSystem.strings.error_generic_title.desc(),
            message = DesignSystem.strings.error_unexpected.desc(),
        )
    }
}
