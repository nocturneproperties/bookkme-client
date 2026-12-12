package me.bookk.feature.analytics.data.mapping

import kotlinx.datetime.LocalDate
import me.bookk.database.entity.AnalyticsClientCountsEntity
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientCounts
import kotlin.time.Instant
import kotlin.uuid.Uuid

internal fun AnalyticsClientCounts.toEntity(
    businessId: Uuid,
    periodStart: LocalDate,
    periodEnd: LocalDate,
    fetchedAt: Instant,
): AnalyticsClientCountsEntity {
    return AnalyticsClientCountsEntity(
        businessId = businessId,
        periodStart = periodStart,
        periodEnd = periodEnd,
        newOnline = newOnline,
        newByTeam = newByTeam,
        withAccount = withAccount,
        withoutAccount = withoutAccount,
        fetchedAt = fetchedAt,
    )
}

internal fun AnalyticsClientCountsEntity.toDomain(): AnalyticsClientCounts {
    return AnalyticsClientCounts(newOnline, newByTeam, withAccount, withoutAccount)
}
