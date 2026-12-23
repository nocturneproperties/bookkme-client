package me.bookk.feature.settings.domain.api.entity

import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.daysUntil
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

data class DemoAccount(
    val endsAt: Instant,
    val erasedAt: Instant,
) {
    fun daysLeft(today: LocalDate, timeZone: TimeZone): Int {
        return today.daysUntil(endsAt.toLocalDateTime(timeZone).date).coerceAtLeast(0)
    }
}
