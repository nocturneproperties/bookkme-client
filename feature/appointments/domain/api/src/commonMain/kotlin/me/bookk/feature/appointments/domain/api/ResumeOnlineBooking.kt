package me.bookk.feature.appointments.domain.api

import kotlin.uuid.Uuid

interface ResumeOnlineBooking {
    suspend operator fun invoke(businessId: Uuid)
}
