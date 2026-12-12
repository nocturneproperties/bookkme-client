package me.bookk.feature.analytics.domain.datasource

object AnalyticsErrorCodes {
    private const val BASE = 300000

    const val ANALYTICS_ACCESS_DENIED = BASE + 38
    const val ANALYTICS_SYNC_TOKEN_INVALID = BASE + 39
}
