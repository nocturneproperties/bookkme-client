package me.bookk.feature.analytics.presentation.screen.period

internal enum class AnalyticsRefreshTrigger {
    OPEN,
    PULL,
    ACTION,
    RETRY,
    ;

    val isForced: Boolean
        get() {
            return this != OPEN
        }
}
