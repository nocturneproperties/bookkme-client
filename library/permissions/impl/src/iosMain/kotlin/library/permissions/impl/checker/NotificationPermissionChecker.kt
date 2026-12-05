package library.permissions.impl.checker

import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import library.permissions.api.PermissionStatus
import library.permissions.api.PermissionType
import me.bookk.core.coroutine.DispatcherProvider
import platform.UIKit.UIApplication
import platform.UIKit.registerForRemoteNotifications
import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNAuthorizationOptionBadge
import platform.UserNotifications.UNAuthorizationOptionSound
import platform.UserNotifications.UNAuthorizationStatus
import platform.UserNotifications.UNAuthorizationStatusAuthorized
import platform.UserNotifications.UNAuthorizationStatusDenied
import platform.UserNotifications.UNAuthorizationStatusNotDetermined
import platform.UserNotifications.UNUserNotificationCenter
import kotlin.coroutines.resume

internal class NotificationPermissionChecker : IOSPermissionChecker() {
    private val notificationCenter = UNUserNotificationCenter.currentNotificationCenter()

    override val type: PermissionType = PermissionType.NOTIFICATIONS

    override suspend fun requestAccess(): Boolean {
        val hasPermissions = requestAuthorization()
        if (hasPermissions) {
            withContext(DispatcherProvider.main) {
                UIApplication.sharedApplication.registerForRemoteNotifications()
            }
        }
        return hasPermissions
    }

    private suspend fun requestAuthorization(): Boolean = suspendCancellableCoroutine {
        notificationCenter
            .requestAuthorizationWithOptions(
                UNAuthorizationOptionAlert or
                    UNAuthorizationOptionSound or
                    UNAuthorizationOptionBadge,
            ) { hasPermissions, _ ->
                it.resume(hasPermissions)
            }
    }

    override suspend fun hasPermission(): Boolean {
        return authorizationStatus() == UNAuthorizationStatusAuthorized
    }

    override suspend fun status(): PermissionStatus {
        return when (authorizationStatus()) {
            UNAuthorizationStatusNotDetermined -> PermissionStatus.REQUESTABLE
            UNAuthorizationStatusDenied -> PermissionStatus.DENIED
            else -> PermissionStatus.GRANTED
        }
    }

    private suspend fun authorizationStatus(): UNAuthorizationStatus = suspendCancellableCoroutine {
        notificationCenter.getNotificationSettingsWithCompletionHandler { settings ->
            it.resume(settings?.authorizationStatus ?: UNAuthorizationStatusNotDetermined)
        }
    }
}
