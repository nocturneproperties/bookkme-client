package me.bookk.android.navigation

import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.entryProvider
import me.bookk.core.presentation.navigation.BackStack
import me.bookk.feature.analytics.presentation.analyticsEntries
import me.bookk.feature.appointments.presentation.navigation.appointmentsEntries
import me.bookk.feature.authorization.presentation.navigation.emailChangeEntries
import me.bookk.feature.authorization.presentation.navigation.keepDemoEntries
import me.bookk.feature.business.presentation.navigation.businessEntries
import me.bookk.feature.clients.presentation.clientsEntries
import me.bookk.feature.dashboard.presentation.navigation.dashboardSetupRequiredEntry
import me.bookk.feature.dashboard.presentation.state.DashboardHomeState
import me.bookk.feature.employees.presentation.employeesEntries
import me.bookk.feature.services.presentation.servicesEntries
import me.bookk.feature.settings.presentation.navigation.settingsEntries

internal fun tabEntryProvider(
    backStack: BackStack,
    home: DashboardHomeState,
): (Any) -> NavEntry<Any> {
    return entryProvider {
        dashboardSetupRequiredEntry(home)
        analyticsEntries(analyticsNavigation(backStack))
        appointmentsEntries(appointmentsNavigation(backStack))
        businessEntries(businessNavigation(backStack))
        clientsEntries(clientsNavigation(backStack))
        employeesEntries(employeesNavigation(backStack))
        servicesEntries(servicesNavigation(backStack))
        settingsEntries(settingsNavigation(backStack))
        emailChangeEntries(emailChangeNavigation(backStack))
        keepDemoEntries(keepDemoNavigation(backStack))
    }
}
