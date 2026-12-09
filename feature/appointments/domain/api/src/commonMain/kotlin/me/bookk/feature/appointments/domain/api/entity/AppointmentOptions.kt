package me.bookk.feature.appointments.domain.api.entity

import kotlin.uuid.Uuid

class AppointmentOptions(
    val services: List<ServiceSnapshot>,
    val groupNames: Map<Uuid, String> = emptyMap(),
)
