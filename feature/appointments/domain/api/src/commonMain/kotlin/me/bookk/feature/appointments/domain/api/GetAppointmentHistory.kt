package me.bookk.feature.appointments.domain.api

import kotlinx.coroutines.flow.Flow
import me.bookk.core.domain.pagination.PagedSource
import me.bookk.feature.appointments.domain.api.entity.Appointment
import me.bookk.feature.appointments.domain.api.entity.AppointmentHistoryQuery

interface GetAppointmentHistory : PagedSource<AppointmentHistoryQuery, Appointment> {
    fun flow(query: AppointmentHistoryQuery): Flow<List<Appointment>>
}
