package me.bookk.feature.appointments.presentation.screen.details

import kotlin.uuid.Uuid

data class AppointmentDetailsArgs(
    val appointmentId: Uuid,
    val reference: Int? = null,
    val canEdit: Boolean = false,
)
