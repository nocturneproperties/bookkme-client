package me.bookk.feature.analytics.domain.api.entity

import kotlin.uuid.Uuid

sealed interface AnalyticsScope {
    data object Business : AnalyticsScope

    data class Employee(
        val id: Uuid,
    ) : AnalyticsScope
}
