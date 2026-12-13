package me.bookk.feature.analytics.domain.impl

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.datetime.TimeZone
import me.bookk.feature.appointments.domain.api.GetAppointmentSettings
import kotlin.uuid.Uuid

internal fun GetAppointmentSettings.businessTimeZone(businessId: Uuid): Flow<TimeZone> {
    return flow(businessId)
        .map { it?.timeZone ?: TimeZone.currentSystemDefault() }
        .distinctUntilChanged()
}
