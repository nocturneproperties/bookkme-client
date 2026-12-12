package me.bookk.android.navigation

import me.bookk.core.presentation.navigation.BackStack
import me.bookk.feature.analytics.presentation.AnalyticsDestinations
import me.bookk.feature.analytics.presentation.AnalyticsNavigation
import me.bookk.feature.appointments.presentation.navigation.AppointmentsDestination

internal fun analyticsNavigation(backStack: BackStack): AnalyticsNavigation {
    return AnalyticsNavigation(
        onBack = backStack::pop,
        toTeam = { backStack.push(AnalyticsDestinations.Team(it)) },
        toEmployee = { backStack.push(it) },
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
