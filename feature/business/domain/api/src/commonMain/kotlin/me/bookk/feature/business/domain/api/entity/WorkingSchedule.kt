package me.bookk.feature.business.domain.api.entity

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

data class WorkingSchedule(
    val days: Map<DayOfWeek, DayOfWeekSchedule>,
    val dayOffs: List<DayOffRange>,
    val extraWorkDays: List<ExtraWorkDay> = emptyList(),
) {

    val monday = days[DayOfWeek.MONDAY] ?: DayOfWeekSchedule.disabled(DayOfWeek.MONDAY)
    val tuesday = days[DayOfWeek.TUESDAY] ?: DayOfWeekSchedule.disabled(DayOfWeek.TUESDAY)
    val wednesday = days[DayOfWeek.WEDNESDAY] ?: DayOfWeekSchedule.disabled(DayOfWeek.WEDNESDAY)
    val thursday = days[DayOfWeek.THURSDAY] ?: DayOfWeekSchedule.disabled(DayOfWeek.THURSDAY)
    val friday = days[DayOfWeek.FRIDAY] ?: DayOfWeekSchedule.disabled(DayOfWeek.FRIDAY)
    val saturday = days[DayOfWeek.SATURDAY] ?: DayOfWeekSchedule.disabled(DayOfWeek.SATURDAY)
    val sunday = days[DayOfWeek.SUNDAY] ?: DayOfWeekSchedule.disabled(DayOfWeek.SUNDAY)

    constructor() : this(
        days = DayOfWeek.entries.associateWith { DayOfWeekSchedule.default(it) },
        dayOffs = listOf(),
        extraWorkDays = listOf(),
    )

    fun workingTimeOn(date: LocalDate): List<WorkHour> {
        val extraWorkDay = extraWorkDays.firstOrNull { it.date == date }
        if (extraWorkDay != null) return extraWorkDay.workingTime
        if (dayOffs.any { date in it.start..it.end }) return emptyList()

        val weekday = days[date.dayOfWeek]
        return if (weekday?.isActive == true) weekday.workingTime else emptyList()
    }
}

data class DayOfWeekSchedule(
    val dayOfWeek: DayOfWeek,
    val workingTime: List<WorkHour>,
    val isActive: Boolean,
) {
    companion object {
        fun default(dayOfWeek: DayOfWeek): DayOfWeekSchedule {
            return DayOfWeekSchedule(
                dayOfWeek = dayOfWeek,
                workingTime = listOf(dayOfWeek.nineToFive()),
                isActive = dayOfWeek < DayOfWeek.SATURDAY,
            )
        }

        fun disabled(dayOfWeek: DayOfWeek): DayOfWeekSchedule {
            return DayOfWeekSchedule(
                dayOfWeek = dayOfWeek,
                workingTime = listOf(),
                isActive = false,
            )
        }
    }
}

data class WorkHour(
    val from: LocalTime,
    val to: LocalTime,
) {
    fun isWithin(hours: List<WorkHour>): Boolean {
        val own = seconds()
        return hours.map { it.seconds() }.joined().any {
            own.first >= it.first &&
                own.last <= it.last
        }
    }

    private fun seconds(): IntRange {
        val start = from.toSecondOfDay()
        val end = to.toSecondOfDay()
        return start..(if (end > start) end else end + SECONDS_IN_DAY)
    }

    private fun List<IntRange>.joined(): List<IntRange> {
        return sortedBy { it.first }.fold(emptyList()) { joined, range ->
            val last = joined.lastOrNull()
            if (last == null || range.first > last.last) {
                joined + listOf(range)
            } else {
                joined.dropLast(1) + listOf(last.first..maxOf(last.last, range.last))
            }
        }
    }

    private companion object {
        const val SECONDS_IN_DAY = 86_400
    }
}

data class DayOffRange(
    val start: LocalDate,
    val end: LocalDate,
)

data class ExtraWorkDay(
    val date: LocalDate,
    val workingTime: List<WorkHour>,
)

fun DayOfWeek.nineToFive() = WorkHour(
    from = LocalTime(9, 0),
    to = LocalTime(17, 0),
)
