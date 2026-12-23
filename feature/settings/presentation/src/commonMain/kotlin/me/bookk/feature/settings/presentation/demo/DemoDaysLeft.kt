package me.bookk.feature.settings.presentation.demo

import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import me.bookk.feature.settings.domain.api.entity.DemoAccount
import kotlin.time.Instant

internal fun DemoAccount.daysLeft(now: Instant): Int {
    val timeZone = TimeZone.currentSystemDefault()
    return daysLeft(now.toLocalDateTime(timeZone).date, timeZone)
}
