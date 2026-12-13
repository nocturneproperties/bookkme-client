package me.bookk.feature.settings.domain.api.entity

import kotlin.uuid.Uuid

data class NotificationSettings(
    val id: Uuid,
    val userId: Uuid,
    val personal: PersonalNotifications,
    val business: BusinessNotifications,
    val channels: List<NotificationChannelSettings>,
) {

    fun withToggled(channel: NotificationChannel, enabled: Boolean): NotificationSettings {
        return copy(
            channels = channels.map {
                if (it.channel == channel) it.copy(enabled = enabled) else it
            },
        )
    }

    companion object {
        fun stub(userId: Uuid = Uuid.random()) = NotificationSettings(
            id = Uuid.random(),
            userId = userId,
            personal = PersonalNotifications(appointments = true, reminders = true),
            business = BusinessNotifications(
                appointments = true,
                reminders = false,
                schedule = false,
            ),
            channels = NotificationChannel.entries.map {
                NotificationChannelSettings(
                    id = Uuid.random(),
                    channel = it,
                    enabled = true,
                    availableToClients = true,
                )
            },
        )
    }
}

data class PersonalNotifications(
    val appointments: Boolean,
    val reminders: Boolean,
)

data class BusinessNotifications(
    val appointments: Boolean,
    val reminders: Boolean,
    val schedule: Boolean,
)

data class NotificationChannelSettings(
    val id: Uuid,
    val channel: NotificationChannel,
    val enabled: Boolean,
    val availableToClients: Boolean,
)

enum class NotificationChannel {
    TELEGRAM,
    EMAIL,
    PUSH_NOTIFICATIONS,
}
