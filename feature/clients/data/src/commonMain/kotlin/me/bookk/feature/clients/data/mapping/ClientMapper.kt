package me.bookk.feature.clients.data.mapping

import me.bookk.database.entity.ClientEntity
import me.bookk.feature.clients.data.remote.model.ClientRemote
import me.bookk.feature.clients.data.remote.model.ClientUpdateRemote
import me.bookk.feature.clients.domain.api.entity.Client
import kotlin.uuid.Uuid

internal fun Client.toRemote(): ClientRemote {
    return ClientRemote(
        id = id,
        name = name,
        lastName = lastName,
        phone = phone,
        email = email,
        userId = (this as? Client.Integrated)?.userId,
        description = description,
        createdAt = createdAt,
        telegramUsername = telegramUsername,
        suspendedAt = suspendedAt,
    )
}

internal fun Client.toUpdateRemote(): ClientUpdateRemote {
    val detached = this as? Client.Detached
    return ClientUpdateRemote(
        id = id,
        name = detached?.name,
        lastName = detached?.lastName,
        phone = detached?.phone,
        email = detached?.email,
        description = description,
        telegramUsername = detached?.telegramUsername,
    )
}

internal fun ClientRemote.toDomain(businessId: Uuid): Client {
    return when (val userId = userId) {
        null -> Client.Detached(
            id = id,
            name = name,
            lastName = lastName,
            phone = phone,
            email = email,
            businessId = businessId,
            description = description,
            createdAt = createdAt,
            telegramUsername = telegramUsername,
            suspendedAt = suspendedAt,
        )

        else -> Client.Integrated(
            id = id,
            name = name,
            lastName = lastName,
            phone = phone,
            email = email,
            businessId = businessId,
            userId = userId,
            description = description,
            createdAt = createdAt,
            telegramUsername = telegramUsername,
            suspendedAt = suspendedAt,
        )
    }
}

internal fun Client.toDbEntity(): ClientEntity {
    return ClientEntity(
        id = id,
        name = name,
        lastName = lastName,
        phone = phone,
        email = email,
        businessId = businessId,
        userId = (this as? Client.Integrated)?.userId,
        description = description,
        createdAt = createdAt,
        telegramUsername = telegramUsername,
        suspendedAt = suspendedAt,
    )
}

internal fun ClientEntity.toDomain(): Client {
    return when (val userId = userId) {
        null -> Client.Detached(
            id = id,
            name = name,
            lastName = lastName,
            phone = phone,
            email = email,
            businessId = businessId,
            description = description,
            createdAt = createdAt,
            telegramUsername = telegramUsername,
            suspendedAt = suspendedAt,
        )

        else -> Client.Integrated(
            id = id,
            name = name,
            lastName = lastName,
            phone = phone,
            email = email,
            businessId = businessId,
            userId = userId,
            description = description,
            createdAt = createdAt,
            telegramUsername = telegramUsername,
            suspendedAt = suspendedAt,
        )
    }
}
