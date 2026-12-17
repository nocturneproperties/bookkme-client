package me.bookk.feature.appointments.domain.impl

import me.bookk.feature.appointments.domain.api.ResumeOnlineBooking
import me.bookk.feature.appointments.domain.api.entity.AppointmentSettings
import me.bookk.feature.appointments.domain.datasource.AppointmentSettingsDataSource
import kotlin.uuid.Uuid

internal class ResumeOnlineBookingImpl(
    private val appointmentSettingsDataSource: AppointmentSettingsDataSource,
) : ResumeOnlineBooking {

    override suspend fun invoke(businessId: Uuid) {
        val settings = appointmentSettingsDataSource.getAppointmentSettings(businessId)
        val resumed = resumed(settings)
        appointmentSettingsDataSource.saveAppointmentSettingsInDB(resumed)
    }

    private suspend fun resumed(settings: AppointmentSettings): AppointmentSettings {
        if (!settings.onlineBookingPaused) return settings
        return appointmentSettingsDataSource.updateAppointmentSettings(
            settings.copy(onlineBookingPaused = false),
        )
    }
}
