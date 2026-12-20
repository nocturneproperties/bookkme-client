package me.bookk.feature.appointments.data.mapping

import me.bookk.feature.appointments.data.remote.api.AppointmentRouting.Api
import me.bookk.feature.appointments.domain.api.entity.AppointmentHistoryQuery

internal fun AppointmentHistoryQuery.toResource(cursor: String?): Api.Appointment.History {
    return Api.Appointment.History(
        businessId = businessId,
        cursor = cursor,
        query = search.takeIf { reference == null },
        clientId = filter.clientId,
        employeeId = filter.employeeId,
        status = filter.statuses.sorted().map { it.toRemote() },
        from = filter.from,
        to = filter.to,
        reference = reference?.value,
    )
}
