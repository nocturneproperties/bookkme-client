package me.bookk.designsystem.uistate.schedule

import dev.icerock.moko.resources.desc.StringDesc
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

data class WeekSchedule(
    val days: List<WeekdaySchedule>,
    val dayOffs: List<DayOffPeriod>,
    val extraWorkDays: List<ExtraWorkDayPeriod> = emptyList(),
)

data class WeekdaySchedule(
    val dayOfWeek: DayOfWeek,
    val isActive: Boolean,
    val workingHours: List<WorkingHours>,
)

data class WorkingHours(
    val from: LocalTime,
    val to: LocalTime,
)

data class DayOffPeriod(
    val start: LocalDate,
    val end: LocalDate,
)

data class ExtraWorkDayPeriod(
    val date: LocalDate,
    val workingHours: List<WorkingHours>,
)

data class ExtraWorkDayNotice(
    val text: StringDesc,
)
