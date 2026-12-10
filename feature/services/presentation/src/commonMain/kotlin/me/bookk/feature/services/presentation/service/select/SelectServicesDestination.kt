package me.bookk.feature.services.presentation.service.select

import me.bookk.core.presentation.navigation.NavigationDestination
import kotlin.uuid.Uuid

sealed class SelectServicesDestination : NavigationDestination() {
    data object Back : SelectServicesDestination()
    data class Selected(
        val serviceIds: List<Uuid>,
    ) : SelectServicesDestination()
}
