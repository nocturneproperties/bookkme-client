package me.bookk.feature.dashboard.presentation.screen.clientbusinesses

import me.bookk.core.presentation.navigation.NavigationDestination
import kotlin.uuid.Uuid

sealed class ClientBusinessesDestinations : NavigationDestination() {
    data object Back : ClientBusinessesDestinations()

    data class Services(
        val businessId: Uuid,
    ) : ClientBusinessesDestinations()
}
