package me.bookk.feature.analytics.presentation

import kotlinx.serialization.Serializable
import me.bookk.core.presentation.navigation.NavigationDestination
import kotlin.uuid.Uuid

sealed class AnalyticsDestinations : NavigationDestination() {
    @Serializable
    data class Overview(
        val businessId: Uuid,
    ) : AnalyticsDestinations()
}
