package me.bookk.feature.appointments.presentation.screen.request

import dev.icerock.moko.resources.desc.StringDesc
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

data class BlockedTimePresentation(
    val title: StringDesc,
    val details: StringDesc,
    val onClick: () -> Unit,
)

internal fun BookingBlocker.toPresentation(
    timeFormatter: DateLocalizer.Formatter,
    onClick: () -> Unit,
): BlockedTimePresentation {
    return BlockedTimePresentation(title(timeFormatter), details(), onClick)
}

private fun BookingBlocker.title(timeFormatter: DateLocalizer.Formatter): StringDesc {
    val start = timeFormatter.format(appointment.date.time)
    val end = timeFormatter.format(appointment.endTime())
    return when (reason) {
        Reason.TIME_TAKEN -> AppointmentsRes.strings.appointments_blocked_taken.format(start, end)
        Reason.TOO_CLOSE_AFTER -> AppointmentsRes.strings.appointments_blocked_until.format(end)
        Reason.TOO_CLOSE_BEFORE -> AppointmentsRes.strings.appointments_blocked_from.format(start)
    }
}

private fun Appointment.endTime(): LocalTime {
    val timeZone = TimeZone.currentSystemDefault()
    val duration = services.fold(Duration.ZERO) { total, service -> total + service.duration }
    return (date.toInstant(timeZone) + duration).toLocalDateTime(timeZone).time
}

private fun BookingBlocker.details(): StringDesc {
    val clientName = appointment.client.fullName
    val neededBreak = breakTime?.takeIf { reason != Reason.TIME_TAKEN }
    if (neededBreak != null) {
        return AppointmentsRes.strings.appointments_blocked_break.format(
            clientName,
            neededBreak.toStringDesc(),
        )
    }

    return AppointmentsRes.strings.appointments_blocked_client.format(
        clientName,
        appointment.services.joinToString { it.name },
    )
}
