package me.bookk.designsystem.convenience

import me.bookk.core.presentation.ViewModel
import me.bookk.core.presentation.error.PresentationNotification
import me.bookk.designsystem.uistate.PresentationNotificationState
import me.bookk.designsystem.uistate.simple.BannerErrorState

fun ViewModel.refreshErrorBanner(
    error: Throwable,
    notifications: PresentationNotificationState,
    retry: () -> Unit,
): BannerErrorState? {
    return when (val notification = error.notification()) {
        PresentationNotification.Ignore -> {
            null
        }

        PresentationNotification.Unauthorized -> {
            notifications.add(notification)
            null
        }

        PresentationNotification.BusinessAccessSuspended -> {
            notifications.add(notification)
            BannerErrorState.default(onRetryClick = retry)
        }

        else -> {
            BannerErrorState.default(onRetryClick = retry)
        }
    }
}
