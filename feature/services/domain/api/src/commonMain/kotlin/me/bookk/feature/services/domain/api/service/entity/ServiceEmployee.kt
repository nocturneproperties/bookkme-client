package me.bookk.feature.services.domain.api.service.entity

import kotlin.uuid.Uuid

data class ServiceEmployee(
    val id: Uuid,
    val fullName: String,
    val label: String?,
    val serviceIds: Set<Uuid>,
    val isCurrentUser: Boolean,
    val isPickable: Boolean,
)
