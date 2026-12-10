package me.bookk.feature.analytics.domain.api.entity

import kotlinx.datetime.LocalDate

data class AnalyticsPeriodSelection(
    val period: AnalyticsPeriod,
    val today: LocalDate,
) {
    val canGoForward: Boolean
        get() {
            return period.end < today
        }
}
