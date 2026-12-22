package me.bookk.android.navigation

import me.bookk.core.presentation.navigation.BackStack
import me.bookk.feature.analytics.presentation.AnalyticsDestinations
import me.bookk.feature.appointments.presentation.navigation.AppointmentsDestination
import me.bookk.feature.authorization.presentation.navigation.KeepDemoDestination
import me.bookk.feature.business.presentation.navigation.BusinessDestination
import me.bookk.feature.business.presentation.navigation.BusinessNavigation
import me.bookk.feature.clients.presentation.ClientsDestinations
import me.bookk.feature.employees.presentation.EmployeesDestinations
import me.bookk.feature.services.presentation.ServicesDestination
import me.bookk.feature.settings.presentation.navigation.SettingsDestination

internal fun businessNavigation(backStack: BackStack): BusinessNavigation {
    return BusinessNavigation(
        toAnalytics = { backStack.push(AnalyticsDestinations.Overview(it)) },
        toClients = { backStack.push(ClientsDestinations.Clients) },
        toEmployees = { backStack.push(EmployeesDestinations.EmployeeList) },
        toBusinessSettings = { backStack.push(BusinessDestination.Settings) },
        toBusinessServices = { backStack.push(ServicesDestination.Services) },
        toBusinessPlugins = { backStack.push(BusinessDestination.Plugins(it)) },
        toBusinessDataExport = { backStack.push(BusinessDestination.DataExport(it)) },
        toBusinessLink = { backStack.push(BusinessDestination.BusinessLink(it)) },
        toAppointmentSettings = { backStack.push(AppointmentsDestination.Settings(it)) },
        toAppointmentHistory = { backStack.push(AppointmentsDestination.History(it)) },
        toPrivacy = { backStack.push(SettingsDestination.Privacy) },
        toKeepDemo = { backStack.push(KeepDemoDestination.Form) },
        goBack = backStack::pop,
    )
}
