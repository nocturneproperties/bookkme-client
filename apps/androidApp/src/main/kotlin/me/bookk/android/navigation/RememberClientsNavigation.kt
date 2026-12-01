package me.bookk.android.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavController
import me.bookk.feature.appointments.presentation.navigation.AppointmentsDestination
import me.bookk.feature.clients.presentation.ClientsDestinations
import me.bookk.feature.clients.presentation.ClientsNavigation
import kotlin.uuid.ExperimentalUuidApi

@OptIn(ExperimentalUuidApi::class)
@Composable
fun rememberClientsNavigation(controller: NavController) = remember(controller) {
    ClientsNavigation(
        onBack = { controller.popBackStack() },
        toAddClient = { controller.navigate(ClientsDestinations.CreateClient(it)) },
        toClientDetails = { id, name ->
            controller.navigate(ClientsDestinations.ClientDetails(id, name))
        },
        toEditClient = { controller.navigate(ClientsDestinations.EditClient(it)) },
        toAppointmentHistory = { businessId, clientId ->
            controller.navigate(AppointmentsDestination.History(businessId, clientId))
        },
    )
}
