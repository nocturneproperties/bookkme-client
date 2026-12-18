package me.bookk.feature.booking.presentation.screen.datetime

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import me.bookk.core.presentation.date.DateLocalizer
import me.bookk.core.presentation.date.startOfWeek
import me.bookk.designsystem.uistate.WeekPages
import me.bookk.feature.booking.domain.api.entity.BookingDay

internal class BookingWeekStrip(
    dateLocalizer: DateLocalizer,
) {

    private val weekdayFormat = dateLocalizer.strict(WEEKDAY_PATTERN, respectUserSettings = true)
    private val dayOfMonthFormat = dateLocalizer.strict(
        DAY_OF_MONTH_PATTERN,
        respectUserSettings = true,
    )
    private val monthFormat = dateLocalizer.strict(MONTH_PATTERN, respectUserSettings = true)

    fun monthTitle(date: LocalDate): StringDesc {
        return monthFormat.format(date).desc()
    }

    fun weeks(
        picked: LocalDate,
        bookable: ClosedRange<LocalDate>,
        week: Map<LocalDate, BookingDay>,
        onDayClick: (LocalDate) -> Unit,
    ): WeekPages<BookingDayItem> {
        return WeekPages(
            previous = picked.previousWeekDate(bookable.start)?.let {
                days(it, bookable, week, onDayClick)
            },
            current = days(picked, bookable, week, onDayClick),
            next = picked.nextWeekDate(bookable.endInclusive)?.let {
                days(it, bookable, week, onDayClick)
            },
        )
    }

    private fun days(
        picked: LocalDate,
        bookable: ClosedRange<LocalDate>,
        week: Map<LocalDate, BookingDay>,
        onDayClick: (LocalDate) -> Unit,
    ): List<BookingDayItem> {
        return picked.weekDates().map { date ->
            dayItem(date, bookable, isPicked = date == picked, week[date], onDayClick)
        }
    }

    private fun dayItem(
        date: LocalDate,
        bookable: ClosedRange<LocalDate>,
        isPicked: Boolean,
        day: BookingDay?,
        onDayClick: (LocalDate) -> Unit,
    ): BookingDayItem {
        val isBookable = date in bookable
        val isClosed = isBookable && day?.isBusinessClosed == true
        return BookingDayItem(
            id = date.toString(),
            weekday = weekdayFormat.format(date).desc(),
            dayOfMonth = dayOfMonthFormat.format(date).desc(),
            isToday = date == bookable.start,
            isSelected = isPicked,
            isEnabled = day != null && isBookable && !isClosed,
            isClosed = isClosed,
            onClick = { onDayClick(date) },
        )
    }

    private companion object {
        const val WEEKDAY_PATTERN = "EEE"
        const val DAY_OF_MONTH_PATTERN = "d"
        const val MONTH_PATTERN = "LLLL yyyy"
    }
}

internal fun LocalDate.weekDates(): List<LocalDate> {
    val weekStart = startOfWeek()
    return (0 until DAYS_IN_WEEK).map { weekStart.plus(it, DateTimeUnit.DAY) }
}

internal fun LocalDate.nextWeekDate(lastBookableDay: LocalDate): LocalDate? {
    if (startOfWeek() >= lastBookableDay.startOfWeek()) return null
    return minOf(plus(1, DateTimeUnit.WEEK), lastBookableDay)
}

internal fun LocalDate.previousWeekDate(today: LocalDate): LocalDate? {
    if (startOfWeek() <= today.startOfWeek()) return null
    return maxOf(minus(1, DateTimeUnit.WEEK), today)
}

internal fun Iterable<BookingDay>.firstFreeDayFrom(date: LocalDate): LocalDate? {
    return filter { it.date >= date && it.slots.isNotEmpty() }
        .minOfOrNull { it.date }
}

private const val DAYS_IN_WEEK = 7
