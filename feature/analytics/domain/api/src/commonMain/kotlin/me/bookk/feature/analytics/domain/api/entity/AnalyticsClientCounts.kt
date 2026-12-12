package me.bookk.feature.analytics.domain.api.entity

data class AnalyticsClientCounts(
    val newOnline: Int,
    val newByTeam: Int,
    val withAccount: Int,
    val withoutAccount: Int,
)
