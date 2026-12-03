package me.bookk.feature.business.domain.impl.notifications

import me.bookk.feature.settings.domain.api.entity.NotificationChannel
import me.bookk.feature.settings.domain.api.entity.NotificationSettings

internal fun NotificationSettings.hasAppointmentPushes(): Boolean {
    val isPushEnabled = channels.any {
        it.channel == NotificationChannel.PUSH_NOTIFICATIONS && it.enabled
    }
    return appointmentEnabled && isPushEnabled
}

internal fun NotificationSettings.withAppointmentPushes(): NotificationSettings {
    return withToggled(NotificationChannel.PUSH_NOTIFICATIONS, true)
        .copy(appointmentEnabled = true)
}
