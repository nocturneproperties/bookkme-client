package me.bookk.feature.analytics.presentation.screen.lost

import me.bookk.core.presentation.navigation.NavigationDestination
import kotlin.uuid.Uuid

sealed class AnalyticsLostClientsDestinations : NavigationDestination() {
    data object Back : AnalyticsLostClientsDestinations()

    data class Client(
        val id: Uuid,
        val name: String,
    ) : AnalyticsLostClientsDestinations()
}
