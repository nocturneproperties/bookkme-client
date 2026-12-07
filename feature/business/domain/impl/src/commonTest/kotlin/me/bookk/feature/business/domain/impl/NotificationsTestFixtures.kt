package me.bookk.feature.business.domain.impl

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import library.permissions.api.PermissionChecker
import library.permissions.api.PermissionManager
import library.permissions.api.PermissionStatus
import library.permissions.api.PermissionType
import me.bookk.feature.settings.domain.api.entity.BusinessNotifications
import me.bookk.feature.settings.domain.api.entity.NotificationChannel
import me.bookk.feature.settings.domain.api.entity.NotificationChannelSettings
import me.bookk.feature.settings.domain.api.entity.NotificationSettings
import me.bookk.feature.settings.domain.api.entity.PersonalNotifications
import kotlin.uuid.Uuid

internal class FakeNotificationPermission(
    initialStatus: PermissionStatus = PermissionStatus.REQUESTABLE,
    private val grantsOnRequest: Boolean = true,
) : PermissionChecker {
    val statusFlow = MutableStateFlow(initialStatus)
    var requestCount = 0
        private set

    override val type: PermissionType = PermissionType.NOTIFICATIONS

    override suspend fun requestPermission(): Boolean {
        requestCount++
        statusFlow.value = if (grantsOnRequest) {
            PermissionStatus.GRANTED
        } else {
            PermissionStatus.DENIED
        }
        return grantsOnRequest
    }

    override suspend fun hasPermission(): Boolean {
        return statusFlow.value == PermissionStatus.GRANTED
    }

    override suspend fun status(): PermissionStatus {
        return statusFlow.value
    }

    override fun observeStatus(): Flow<PermissionStatus> {
        return statusFlow
    }

    fun asManager(): PermissionManager {
        return PermissionManager(checkers = mapOf(type to this), fallbackChecker = this)
    }
}

internal fun stubNotificationSettings(
    isPushEnabled: Boolean = true,
    isBusinessAppointmentsEnabled: Boolean = true,
    isEmailEnabled: Boolean = false,
) = NotificationSettings(
    id = Uuid.random(),
    userId = Uuid.random(),
    personal = PersonalNotifications(appointments = true, reminders = true),
    business = BusinessNotifications(
        appointments = isBusinessAppointmentsEnabled,
        reminders = false,
        schedule = false,
    ),
    channels = listOf(
        stubChannel(NotificationChannel.PUSH_NOTIFICATIONS, isPushEnabled),
        stubChannel(NotificationChannel.EMAIL, isEmailEnabled),
        stubChannel(NotificationChannel.TELEGRAM, enabled = false),
    ),
)

private fun stubChannel(channel: NotificationChannel, enabled: Boolean) =
    NotificationChannelSettings(
        id = Uuid.random(),
        channel = channel,
        enabled = enabled,
        availableToClients = true,
    )
