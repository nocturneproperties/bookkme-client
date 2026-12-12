package me.bookk.feature.analytics.domain.datasource

object AnalyticsErrorCodes {
    private const val BASE = 300000
    private const val BUSINESS_BASE = 200000

    const val ANALYTICS_ACCESS_DENIED = BASE + 38
    const val ANALYTICS_SYNC_TOKEN_INVALID = BASE + 39
    const val BUSINESS_ANALYTICS_ACCESS_DENIED = BUSINESS_BASE + 61
}
