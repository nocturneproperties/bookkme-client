package me.bookk.feature.analytics.data.mapping

import library.money.api.Money
import me.bookk.database.entity.AnalyticsVisitEntity
import me.bookk.database.entity.AnalyticsVisitSyncEntity
import me.bookk.feature.analytics.domain.api.entity.AnalyticsVisit
import me.bookk.feature.analytics.domain.api.entity.AnalyticsVisitStatus
import me.bookk.feature.analytics.domain.api.entity.AnalyticsVisitSync
import kotlin.uuid.Uuid

internal fun AnalyticsVisit.toEntity(businessId: Uuid): AnalyticsVisitEntity {
    return AnalyticsVisitEntity(
        businessId = businessId,
        clientId = clientId,
        day = day,
        employeeId = employeeId,
        status = status.name,
        currency = finalPrice.currencyType.code,
        finalPrice = finalPrice.value,
        hasAccount = hasAccount,
    )
}

internal fun AnalyticsVisitEntity.toDomain(): AnalyticsVisit {
    return AnalyticsVisit(
        clientId = clientId,
        day = day,
        employeeId = employeeId,
        status = AnalyticsVisitStatus.valueOf(status),
        finalPrice = Money(finalPrice, Money.SupportedCurrency.fromCode(currency)),
        hasAccount = hasAccount,
    )
}

internal fun AnalyticsVisitSyncEntity.toDomain(): AnalyticsVisitSync {
    return AnalyticsVisitSync(syncToken = syncToken, fetchedAt = fetchedAt)
}
