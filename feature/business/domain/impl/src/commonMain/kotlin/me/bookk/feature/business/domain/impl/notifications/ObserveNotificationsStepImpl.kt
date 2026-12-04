package me.bookk.feature.business.domain.impl.notifications

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import library.permissions.api.PermissionManager
import library.permissions.api.PermissionStatus
import library.permissions.api.PermissionType
import me.bookk.feature.business.domain.api.entity.NotificationsStep
import me.bookk.feature.business.domain.api.notifications.ObserveNotificationsStep
import me.bookk.feature.business.domain.datasource.DashboardSetupDataSource
import me.bookk.feature.settings.domain.api.GetNotificationSettings
import me.bookk.feature.settings.domain.api.entity.NotificationSettings

internal class ObserveNotificationsStepImpl(
    private val permissionManager: PermissionManager,
    private val getNotificationSettings: GetNotificationSettings,
    private val dashboardSetupDataSource: DashboardSetupDataSource,
) : ObserveNotificationsStep {

    override fun invoke(): Flow<NotificationsStep> {
        return combine(
            permissionManager.observeStatus(PermissionType.NOTIFICATIONS),
            getNotificationSettings.flow(),
            dashboardSetupDataSource.observeNotificationsStepSkipped(),
        ) { permission, settings, isSkipped ->
            step(permission, settings, isSkipped)
        }
    }

    private fun step(
        permission: PermissionStatus,
        settings: NotificationSettings?,
        isSkipped: Boolean,
    ): NotificationsStep {
        val isTurnedOn = permission == PermissionStatus.GRANTED &&
            settings?.hasAppointmentPushes() == true
        return when {
            isTurnedOn -> NotificationsStep.DONE
            isSkipped -> NotificationsStep.SKIPPED
            permission == PermissionStatus.DENIED -> NotificationsStep.TURNED_OFF
            else -> NotificationsStep.TO_DO
        }
    }
}
