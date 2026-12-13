package me.bookk.feature.appointments.domain.api.entity

enum class ReminderOffset {
    ONE_HOUR,
    TWO_HOURS,
    ONE_DAY,
    TWO_DAYS,
    ;

    companion object {
        const val MAX_CLIENT_REMINDERS = 2
    }
}
