package me.bookk.feature.analytics.domain.api.entity

data class AnalyticsViewer(
    val scope: AnalyticsScope,
    val isOwner: Boolean,
)
