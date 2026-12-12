package me.bookk.feature.analytics.domain.api.entity

import kotlinx.datetime.LocalDate
import kotlin.uuid.Uuid

data class AnalyticsVisitChanges(
    val replacesFrom: LocalDate?,
    val syncToken: String,
    val visits: List<AnalyticsVisit>,
    val scheduledClientIds: Set<Uuid>,
)
