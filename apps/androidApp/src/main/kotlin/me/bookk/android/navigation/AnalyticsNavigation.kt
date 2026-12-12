package me.bookk.android.navigation

import me.bookk.core.presentation.navigation.BackStack
import me.bookk.feature.analytics.presentation.AnalyticsDestinations
import me.bookk.feature.analytics.presentation.AnalyticsNavigation
import me.bookk.feature.appointments.presentation.navigation.AppointmentsDestination
import me.bookk.feature.clients.presentation.ClientsDestinations

internal fun analyticsNavigation(backStack: BackStack): AnalyticsNavigation {
    return AnalyticsNavigation(
        onBack = backStack::pop,
        toTeam = { backStack.push(AnalyticsDestinations.Team(it)) },
        toEmployee = { backStack.push(it) },
        toClients = { backStack.push(it) },
        toLostClients = { backStack.push(it) },
        toClientDetails = { id, name ->
            backStack.push(ClientsDestinations.ClientDetails(id, name))
        },
        toUnresolvedAppointments = {
            backStack.push(
                AppointmentsDestination.History(
                    businessId = it.businessId,
                    unresolvedOnly = true,
                    from = it.from,
                    to = it.to,
                ),
            )
        },
    )
}
