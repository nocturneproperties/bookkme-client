package me.bookk.feature.analytics.domain.api.entity

import kotlinx.datetime.LocalDate
import kotlin.uuid.Uuid

data class AnalyticsLostClient(
    val clientId: Uuid,
    val name: String?,
    val lastVisit: LocalDate,
    val visits: Int,
)
