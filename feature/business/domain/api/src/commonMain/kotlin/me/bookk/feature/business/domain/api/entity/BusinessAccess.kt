package me.bookk.feature.business.domain.api.entity

import kotlin.uuid.Uuid

data class BusinessAccess(
    val business: Business,
    val userId: Uuid?,
    val isAppointmentsPluginEnabled: Boolean,
) {
    val isOwner: Boolean
        get() = business.ownerId != null && business.ownerId == userId
}
