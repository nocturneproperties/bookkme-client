package me.bookk.feature.business.presentation.screen.schedule

import me.bookk.designsystem.uistate.schedule.DayOffPeriod
import me.bookk.designsystem.uistate.schedule.ExtraWorkDayPeriod
import me.bookk.designsystem.uistate.schedule.WeekSchedule
import me.bookk.designsystem.uistate.schedule.WeekdaySchedule
import me.bookk.designsystem.uistate.schedule.WorkingHours
import me.bookk.feature.business.domain.api.entity.DayOfWeekSchedule
import me.bookk.feature.business.domain.api.entity.DayOffRange
import me.bookk.feature.business.domain.api.entity.ExtraWorkDay
import me.bookk.feature.business.domain.api.entity.WorkHour
import me.bookk.feature.business.domain.api.entity.WorkingSchedule

internal fun WorkingSchedule.toWeekSchedule(): WeekSchedule {
    return WeekSchedule(
        days = listOf(monday, tuesday, wednesday, thursday, friday, saturday, sunday).map { day ->
            WeekdaySchedule(
                dayOfWeek = day.dayOfWeek,
                isActive = day.isActive,
                workingHours = day.workingTime.map { WorkingHours(it.from, it.to) },
            )
        },
        dayOffs = dayOffs.map { DayOffPeriod(it.start, it.end) },
        extraWorkDays = extraWorkDays.sortedBy { it.date }.map { day ->
            ExtraWorkDayPeriod(day.date, day.workingTime.map { WorkingHours(it.from, it.to) })
        },
    )
}

internal fun WeekSchedule.toWorkingSchedule(): WorkingSchedule {
    return WorkingSchedule(
        days = days.associate { day ->
            day.dayOfWeek to
                DayOfWeekSchedule(
                    dayOfWeek = day.dayOfWeek,
                    workingTime = day.workingHours.map { WorkHour(it.from, it.to) },
                    isActive = day.isActive,
                )
        },
        dayOffs = dayOffs.map { DayOffRange(it.start, it.end) },
        extraWorkDays = extraWorkDays.map { day ->
            ExtraWorkDay(day.date, day.workingHours.map { WorkHour(it.from, it.to) })
        },
    )
}
