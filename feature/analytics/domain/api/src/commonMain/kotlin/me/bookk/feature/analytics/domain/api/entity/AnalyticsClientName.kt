package me.bookk.feature.analytics.domain.api.entity

sealed interface AnalyticsClientName {
    data class Named(
        val name: String,
        val lastName: String,
    ) : AnalyticsClientName {
        val fullName: String
            get() {
                return listOf(name, lastName).filter { it.isNotBlank() }.joinToString(" ")
            }
    }

    data object Removed : AnalyticsClientName
}
