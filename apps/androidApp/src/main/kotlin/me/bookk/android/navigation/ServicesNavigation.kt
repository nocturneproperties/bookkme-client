package me.bookk.android.navigation

import me.bookk.core.presentation.navigation.BackStack
import me.bookk.feature.services.presentation.ServicesDestination
import me.bookk.feature.services.presentation.ServicesNavigation

internal fun servicesNavigation(backStack: BackStack): ServicesNavigation {
    return ServicesNavigation(
        onBack = backStack::pop,
        toEditService = { backStack.push(ServicesDestination.EditService(it)) },
        toCreateService = { backStack.push(ServicesDestination.AddService(it)) },
        toCreateServiceGroup = {},
        toServiceGroupList = { backStack.push(ServicesDestination.ServiceGroupList) },
    )
}
