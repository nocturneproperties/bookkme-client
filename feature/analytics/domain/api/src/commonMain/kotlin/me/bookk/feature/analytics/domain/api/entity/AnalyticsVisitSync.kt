package me.bookk.feature.analytics.domain.api.entity

import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

data class AnalyticsVisitSync(
    val syncToken: String,
    val fetchedAt: Instant,
) {

    fun needsFetch(now: Instant, force: Boolean): Boolean {
        return force || now - fetchedAt >= REFRESH_INTERVAL
    }

    private companion object {
        val REFRESH_INTERVAL = 10.minutes
    }
}
