package me.bookk.feature.appointments.presentation.screen

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.format
import me.bookk.android.feature.appointments.resources.AppointmentsRes
import me.bookk.core.presentation.date.DateLocalizer
import me.bookk.feature.business.domain.api.entity.WorkHour

internal fun businessHoursError(
    hours: List<WorkHour>,
    timeFormat: DateLocalizer.Formatter,
): StringDesc {
    if (hours.isEmpty()) return AppointmentsRes.strings.appointments_create_time_error.desc()

    return AppointmentsRes.strings.appointments_business_hours_error.format(hours.text(timeFormat))
}

internal fun employeeHoursError(
    hours: List<WorkHour>,
    timeFormat: DateLocalizer.Formatter,
): StringDesc {
    if (hours.isEmpty()) return AppointmentsRes.strings.appointments_employee_time_error.desc()

    return AppointmentsRes.strings.appointments_employee_hours_error.format(hours.text(timeFormat))
}

private fun List<WorkHour>.text(timeFormat: DateLocalizer.Formatter): String {
    return joinToString(", ") { "${timeFormat.format(it.from)}–${timeFormat.format(it.to)}" }
}
