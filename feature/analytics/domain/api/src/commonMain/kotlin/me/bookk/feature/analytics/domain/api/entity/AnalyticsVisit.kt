package me.bookk.feature.analytics.domain.api.entity

import kotlinx.datetime.LocalDate
import library.money.api.Money
import kotlin.uuid.Uuid

data class AnalyticsVisit(
    val clientId: Uuid,
    val day: LocalDate,
    val employeeId: Uuid,
    val status: AnalyticsVisitStatus,
    val finalPrice: Money,
    val hasAccount: Boolean,
)

enum class AnalyticsVisitStatus {
    SCHEDULED,
    COMPLETED,
    CANCELLED,
    NO_SHOW,
    UNRESOLVED,
}
