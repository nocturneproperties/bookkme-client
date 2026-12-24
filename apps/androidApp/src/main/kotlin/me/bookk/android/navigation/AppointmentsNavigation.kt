package me.bookk.android.navigation

import me.bookk.core.presentation.navigation.BackStack
import me.bookk.feature.appointments.presentation.navigation.AppointmentNavigation
import me.bookk.feature.appointments.presentation.navigation.AppointmentsDestination
import me.bookk.feature.appointments.presentation.navigation.ClientPicker
import me.bookk.feature.appointments.presentation.navigation.ServicesPicker
import me.bookk.feature.clients.presentation.ClientsDestinations
import me.bookk.feature.clients.presentation.select.SelectClientSheet
import me.bookk.feature.employees.presentation.EmployeesDestinations
import me.bookk.feature.services.presentation.service.select.SelectServicesSheet

private val selectClientPicker: ClientPicker = { onClientPicked, onDismiss ->
    SelectClientSheet(onClientSelected = onClientPicked, onDismiss = onDismiss)
}

private val selectServicesPicker: ServicesPicker = { selectedIds, onServicesPicked, onDismiss ->
    SelectServicesSheet(
        selectedIds = selectedIds,
        onServicesSelected = onServicesPicked,
        onDismiss = onDismiss,
    )
}

internal fun appointmentsNavigation(backStack: BackStack): AppointmentNavigation {
    return AppointmentNavigation(
        createAppointment = { backStack.push(AppointmentsDestination.Create(it)) },
        details = { backStack.push(it) },
        editAppointment = { backStack.push(AppointmentsDestination.Edit(it)) },
        requests = { backStack.push(AppointmentsDestination.Requests) },
        editRequest = { backStack.push(AppointmentsDestination.EditRequest(it)) },
        clientDetails = { id, name -> backStack.push(ClientsDestinations.ClientDetails(id, name)) },
        employeeDetails = { id, name ->
            backStack.push(EmployeesDestinations.EditEmployee(id, name))
        },
        appointmentSettings = { backStack.push(AppointmentsDestination.Settings(it)) },
        onBack = backStack::pop,
        clientPicker = selectClientPicker,
        servicesPicker = selectServicesPicker,
    )
}
