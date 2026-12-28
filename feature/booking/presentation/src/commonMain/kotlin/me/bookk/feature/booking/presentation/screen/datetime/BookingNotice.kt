package me.bookk.feature.booking.presentation.screen.datetime

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.format
import me.bookk.android.feature.booking.resources.BookingRes
import me.bookk.designsystem.resources.toStringDescWithDays
import me.bookk.feature.booking.domain.api.entity.BookingDay
import me.bookk.feature.booking.domain.api.entity.BookingTimetable
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

private const val MINUTES_IN_HOUR = 60
private const val MINUTES_IN_DAY = 24 * MINUTES_IN_HOUR

internal fun BookingTimetable.noticeOn(day: BookingDay, now: Instant): StringDesc? {
    if (day.isBusinessClosed || !isInsideNotice(day.date, now)) return null

    return noticeText(minBookingNoticeMinutes)
}

private fun noticeText(notice: Int): StringDesc {
    val days = notice / MINUTES_IN_DAY
    val hours = notice / MINUTES_IN_HOUR
    return when {
        notice % MINUTES_IN_DAY == 0 -> {
            BookingRes.plurals.booking_date_time_notice_days.format(days, days)
        }

        notice % MINUTES_IN_HOUR == 0 -> {
            BookingRes.plurals.booking_date_time_notice_hours.format(hours, hours)
        }

        hours == 0 -> {
            BookingRes.plurals.booking_date_time_notice_minutes.format(notice, notice)
        }

        else -> {
            BookingRes.strings.booking_date_time_notice.format(
                notice.minutes.toStringDescWithDays(),
            )
        }
    }
}
