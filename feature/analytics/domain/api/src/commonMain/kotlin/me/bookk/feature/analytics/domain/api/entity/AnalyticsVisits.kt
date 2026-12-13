package me.bookk.feature.analytics.domain.api.entity

import kotlin.uuid.Uuid

data class AnalyticsVisits(
    val visits: List<AnalyticsVisit>,
    val scheduledClientIds: Set<Uuid>,
    val isSynced: Boolean,
)
