package me.bookk.feature.appointments.presentation.screen.request.edit

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.format
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import me.bookk.android.feature.appointments.resources.AppointmentsRes
import me.bookk.core.presentation.date.DateLocalizer
import me.bookk.designsystem.resources.toStringDesc
import me.bookk.feature.appointments.domain.api.entity.Appointment
import me.bookk.feature.appointments.domain.api.entity.BookingBlocker
import me.bookk.feature.appointments.domain.api.entity.BookingBlocker.Reason
import kotlin.time.Duration

data class BlockedTimeNoticePresentation(
    val title: StringDesc,
    val hint: StringDesc,
    val appointment: StringDesc,
    val services: String,
    val onClick: () -> Unit,
)

internal fun BookingBlocker.toNotice(
    timeFormatter: DateLocalizer.Formatter,
    canPickEmployee: Boolean,
    onClick: () -> Unit,
): BlockedTimeNoticePresentation {
    return BlockedTimeNoticePresentation(
        title = title(),
        hint = hint(canPickEmployee),
        appointment = appointment.schedule(timeFormatter),
        services = appointment.services.joinToString { it.name },
        onClick = onClick,
    )
}

private fun BookingBlocker.title(): StringDesc {
    if (reason == Reason.TIME_TAKEN) {
        return AppointmentsRes.strings.appointments_requests_blocked.desc()
    }

    return AppointmentsRes.strings.appointments_request_too_close.desc()
}

private fun BookingBlocker.hint(canPickEmployee: Boolean): StringDesc {
    val neededBreak = breakTime?.takeIf { reason != Reason.TIME_TAKEN }
    if (neededBreak != null) {
        return AppointmentsRes.strings.appointments_request_break_hint.format(
            neededBreak.toStringDesc(),
        )
    }
    if (canPickEmployee) {
        return AppointmentsRes.strings.appointments_request_blocked_hint_employee.desc()
    }

    return AppointmentsRes.strings.appointments_request_blocked_hint.desc()
}

private fun Appointment.schedule(timeFormatter: DateLocalizer.Formatter): StringDesc {
    return AppointmentsRes.strings.appointments_request_blocking_appointment.format(
        timeFormatter.format(date.time),
        timeFormatter.format(endTime()),
        client.fullName,
    )
}

private fun Appointment.endTime(): LocalTime {
    val timeZone = TimeZone.currentSystemDefault()
    val duration = services.fold(Duration.ZERO) { total, service -> total + service.duration }
    return (date.toInstant(timeZone) + duration).toLocalDateTime(timeZone).time
}
