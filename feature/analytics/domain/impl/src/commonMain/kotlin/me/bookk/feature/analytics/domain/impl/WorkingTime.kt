package me.bookk.feature.analytics.domain.impl

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atTime
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toInstant
import me.bookk.feature.business.domain.api.entity.WorkHour
import me.bookk.feature.business.domain.api.entity.WorkingSchedule
import kotlin.time.Instant

internal class WorkingTime(
    private val businessSchedule: WorkingSchedule,
    private val timeZone: TimeZone,
) {

    fun minutes(
        schedule: WorkingSchedule,
        days: List<LocalDate>,
        after: Instant = Instant.DISTANT_PAST,
    ): Int {
        return days.sumOf { minutesAfter(schedule, it, after) }
    }

    private fun minutesAfter(schedule: WorkingSchedule, day: LocalDate, after: Instant): Int {
        val businessSlots = listOf(
            day.minus(1, DateTimeUnit.DAY),
            day,
            day.plus(1, DateTimeUnit.DAY),
        )
            .flatMap { businessSchedule.slotsOn(it) }
            .merged()
        return schedule.slotsOn(day)
            .merged()
            .mapNotNull { it.from(after) }
            .sumOf { slot -> businessSlots.sumOf { slot.overlapMinutes(it) } }
    }

    private fun WorkingSchedule.slotsOn(day: LocalDate): List<Slot> {
        val daySchedule = days[day.dayOfWeek]
        val isDayOff = dayOffs.any { day in it.start..it.end }
        if (daySchedule == null || !daySchedule.isActive || isDayOff) return emptyList()
        return daySchedule.workingTime.map { it.slotOn(day) }
    }

    private fun WorkHour.slotOn(day: LocalDate): Slot {
        val endDay = if (to < from) day.plus(1, DateTimeUnit.DAY) else day
        return Slot(day.atTime(from).toInstant(timeZone), endDay.atTime(to).toInstant(timeZone))
    }
}

private data class Slot(
    val start: Instant,
    val end: Instant,
) {
    fun from(instant: Instant): Slot? {
        val start = maxOf(start, instant)
        return if (start < end) Slot(start, end) else null
    }

    fun overlapMinutes(other: Slot): Int {
        val overlap = minOf(end, other.end) - maxOf(start, other.start)
        return overlap.inWholeMinutes.coerceAtLeast(0).toInt()
    }
}

private fun List<Slot>.merged(): List<Slot> {
    return sortedBy { it.start }.fold(mutableListOf()) { merged, slot ->
        val last = merged.lastOrNull()
        if (last != null && slot.start <= last.end) {
            merged[merged.lastIndex] = last.copy(end = maxOf(last.end, slot.end))
        } else {
            merged += slot
        }
        merged
    }
}
