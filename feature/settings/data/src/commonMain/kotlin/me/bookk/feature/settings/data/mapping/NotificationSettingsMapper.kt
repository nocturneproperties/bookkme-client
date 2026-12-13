package me.bookk.feature.settings.data.mapping

import me.bookk.database.entity.NotificationSettingsChannelEntity
import me.bookk.database.entity.NotificationSettingsEntity
import me.bookk.database.relation.NotificationSettingsLocal
import me.bookk.feature.settings.data.remote.model.BusinessNotificationsRemote
import me.bookk.feature.settings.data.remote.model.NotificationChannelRemote
import me.bookk.feature.settings.data.remote.model.NotificationChannelSettingsRemote
import me.bookk.feature.settings.data.remote.model.PersonalNotificationsRemote
import me.bookk.feature.settings.data.remote.model.UpdateNotificationSettingsRequestRemote
import me.bookk.feature.settings.domain.api.entity.BusinessNotifications
import me.bookk.feature.settings.domain.api.entity.NotificationChannel
import me.bookk.feature.settings.domain.api.entity.NotificationChannelSettings
import me.bookk.feature.settings.domain.api.entity.NotificationSettings
import me.bookk.feature.settings.domain.api.entity.PersonalNotifications

internal fun NotificationSettings.toUpdateRequestRemote() = UpdateNotificationSettingsRequestRemote(
    id = id,
    channels = channels.map { it.toRemote() },
    personal = PersonalNotificationsRemote(
        appointments = personal.appointments,
        reminders = personal.reminders,
    ),
    business = BusinessNotificationsRemote(
        appointments = business.appointments,
        reminders = business.reminders,
        schedule = business.schedule,
    ),
)

private fun NotificationChannelSettings.toRemote() = NotificationChannelSettingsRemote(
    id = id,
    channel = channel.toRemote(),
    enabled = enabled,
    availableToClients = availableToClients,
)

private fun NotificationChannel.toRemote() = when (this) {
    NotificationChannel.TELEGRAM -> NotificationChannelRemote.TELEGRAM
    NotificationChannel.EMAIL -> NotificationChannelRemote.EMAIL
    NotificationChannel.PUSH_NOTIFICATIONS -> NotificationChannelRemote.PUSH_NOTIFICATIONS
}

internal fun NotificationSettings.toEntity() = NotificationSettingsEntity(
    id = id,
    userId = userId,
    personalAppointments = personal.appointments,
    personalReminders = personal.reminders,
    businessAppointments = business.appointments,
    businessReminders = business.reminders,
    businessSchedule = business.schedule,
)

internal fun NotificationSettings.toChannelEntities() = channels.map { channel ->
    NotificationSettingsChannelEntity(
        id = channel.id,
        settingsId = id,
        channel = channel.channel.name,
        enabled = channel.enabled,
        availableToClients = channel.availableToClients,
    )
}

internal fun NotificationSettingsLocal.toDomain() = NotificationSettings(
    id = entity.id,
    userId = entity.userId,
    personal = PersonalNotifications(
        appointments = entity.personalAppointments,
        reminders = entity.personalReminders,
    ),
    business = BusinessNotifications(
        appointments = entity.businessAppointments,
        reminders = entity.businessReminders,
        schedule = entity.businessSchedule,
    ),
    channels = channels.map {
        NotificationChannelSettings(
            id = it.id,
            channel = NotificationChannel.valueOf(it.channel),
            enabled = it.enabled,
            availableToClients = it.availableToClients,
        )
    },
)
