package me.bookk.feature.analytics.data.mapping

import me.bookk.database.entity.AnalyticsClientNameEntity
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientName
import kotlin.uuid.Uuid

internal fun AnalyticsClientName.toEntity(
    businessId: Uuid,
    clientId: Uuid,
): AnalyticsClientNameEntity {
    return when (this) {
        is AnalyticsClientName.Named -> AnalyticsClientNameEntity(
            businessId,
            clientId,
            name,
            lastName,
        )

        AnalyticsClientName.Removed -> AnalyticsClientNameEntity(businessId, clientId, null, null)
    }
}

internal fun AnalyticsClientNameEntity.toDomain(): AnalyticsClientName {
    return name?.let { AnalyticsClientName.Named(it, lastName.orEmpty()) }
        ?: AnalyticsClientName.Removed
}
