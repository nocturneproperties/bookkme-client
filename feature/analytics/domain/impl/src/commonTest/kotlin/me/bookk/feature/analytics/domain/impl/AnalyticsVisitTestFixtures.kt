package me.bookk.feature.analytics.domain.impl

import kotlinx.datetime.LocalDate
import library.money.api.Money
import me.bookk.feature.analytics.domain.api.entity.AnalyticsVisit
import me.bookk.feature.analytics.domain.api.entity.AnalyticsVisitStatus
import kotlin.uuid.Uuid

internal fun stubClientId(number: Int): Uuid {
    return Uuid.parse("00000000-0000-0000-0000-${number.toString().padStart(12, '0')}")
}

internal fun stubVisit(
    clientId: Uuid,
    day: LocalDate,
    status: AnalyticsVisitStatus = AnalyticsVisitStatus.COMPLETED,
    employeeId: Uuid = stubEmployeeId,
    finalPrice: Long = 5000L,
    hasAccount: Boolean = false,
): AnalyticsVisit {
    return AnalyticsVisit(
        clientId = clientId,
        day = day,
        employeeId = employeeId,
        status = status,
        finalPrice = Money(finalPrice, Money.SupportedCurrency.EUR),
        hasAccount = hasAccount,
    )
}
