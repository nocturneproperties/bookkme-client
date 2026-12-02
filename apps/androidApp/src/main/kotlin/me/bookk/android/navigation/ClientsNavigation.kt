package me.bookk.android.navigation

import me.bookk.core.presentation.navigation.BackStack
import me.bookk.feature.appointments.presentation.navigation.AppointmentsDestination
import me.bookk.feature.clients.presentation.ClientsDestinations
import me.bookk.feature.clients.presentation.ClientsNavigation

internal fun clientsNavigation(backStack: BackStack): ClientsNavigation {
    return ClientsNavigation(
        onBack = backStack::pop,
        toAddClient = { backStack.push(ClientsDestinations.CreateClient(it)) },
        toClientDetails = { id, name ->
            backStack.push(ClientsDestinations.ClientDetails(id, name))
        },
        toEditClient = { backStack.push(ClientsDestinations.EditClient(it)) },
        toAppointmentHistory = { businessId, clientId ->
            backStack.push(AppointmentsDestination.History(businessId, clientId))
        },
    )
}
