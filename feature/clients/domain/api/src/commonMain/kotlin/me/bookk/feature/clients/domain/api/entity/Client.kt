package me.bookk.feature.clients.domain.api.entity

import kotlin.time.Instant
import kotlin.uuid.Uuid

sealed interface Client {
    val id: Uuid
    val name: String
    val lastName: String
    val phone: String?
    val email: String?
    val businessId: Uuid
    val description: String?
    val createdAt: Instant?
    val telegramUsername: String?
    val suspendedAt: Instant?
    val fullName: String

    val isSuspended: Boolean
        get() = suspendedAt != null

    data class Detached(
        override val id: Uuid,
        override val name: String,
        override val lastName: String,
        override val phone: String?,
        override val email: String?,
        override val businessId: Uuid,
        override val description: String? = null,
        override val createdAt: Instant? = null,
        override val telegramUsername: String? = null,
        override val suspendedAt: Instant? = null,
    ) : Client {
        override val fullName: String = "$name $lastName"
    }

    data class Integrated(
        override val id: Uuid,
        override val name: String,
        override val lastName: String,
        override val phone: String?,
        override val email: String?,
        override val businessId: Uuid,
        val userId: Uuid,
        override val description: String? = null,
        override val createdAt: Instant? = null,
        override val telegramUsername: String? = null,
        override val suspendedAt: Instant? = null,
    ) : Client {
        override val fullName: String = "$name $lastName"
    }
}
