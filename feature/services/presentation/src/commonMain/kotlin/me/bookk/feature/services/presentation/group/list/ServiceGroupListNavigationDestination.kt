package me.bookk.feature.services.presentation.group.list

import me.bookk.core.presentation.navigation.NavigationDestination
import me.bookk.feature.services.domain.api.group.entity.ServiceGroup

sealed class ServiceGroupListDestination : NavigationDestination() {

    data object Back : ServiceGroupListDestination()

    data class Selected(
        val group: ServiceGroup,
    ) : ServiceGroupListDestination()
}
