package me.bookk.android.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.navigation3.runtime.NavEntry
import me.bookk.core.presentation.BusinessAccessSuspendedHandler
import me.bookk.core.presentation.LocalBusinessAccessSuspendedHandler
import me.bookk.core.presentation.navigation.BackStack
import me.bookk.core.presentation.navigation.rememberBackStack
import me.bookk.designsystem.components.ObserveNavigation
import me.bookk.feature.appointments.presentation.navigation.AppointmentsDestination
import me.bookk.feature.appointments.presentation.screen.request.AppointmentRequestsSheet
import me.bookk.feature.business.presentation.navigation.BusinessDestination
import me.bookk.feature.clients.presentation.ClientsDestinations
import me.bookk.feature.dashboard.presentation.DashboardHomeContent
import me.bookk.feature.dashboard.presentation.DashboardHomeNavigationDestination
import me.bookk.feature.dashboard.presentation.DashboardScreen
import me.bookk.feature.dashboard.presentation.navigation.DashboardSetupRequiredDestination
import me.bookk.feature.dashboard.presentation.state.DashboardState
import me.bookk.feature.dashboard.presentation.state.TabItem
import me.bookk.feature.employees.presentation.EmployeesDestinations
import me.bookk.feature.services.presentation.ServicesDestination
import me.bookk.feature.settings.presentation.deletionbanner.AccountDeletionBanner
import me.bookk.feature.settings.presentation.navigation.SettingsDestination

internal class DashboardTabStacks(
    val home: BackStack,
    val onboarding: BackStack,
    val business: BackStack,
    val settings: BackStack,
) {
    fun resetAll() {
        home.reset(AppointmentsDestination.List)
        onboarding.reset(DashboardSetupRequiredDestination)
        business.reset(BusinessDestination.Dashboard)
        settings.reset(SettingsDestination.Dashboard)
    }
}

@Composable
private fun rememberDashboardTabStacks(): DashboardTabStacks {
    val home = rememberBackStack(AppointmentsDestination.List)
    val onboarding = rememberBackStack(DashboardSetupRequiredDestination)
    val business = rememberBackStack(BusinessDestination.Dashboard)
    val settings = rememberBackStack(SettingsDestination.Dashboard)
    return remember(home, onboarding, business, settings) {
        DashboardTabStacks(home, onboarding, business, settings)
    }
}

@Composable
internal fun DashboardTabs(state: DashboardState) {
    val stacks = rememberDashboardTabStacks()
    var isRequestsVisible by rememberSaveable { mutableStateOf(false) }
    val homeEntries = rememberTabEntries(stacks.home, state)
    val onboardingEntries = rememberTabEntries(stacks.onboarding, state)
    val businessEntries = rememberTabEntries(stacks.business, state)
    val settingsEntries = rememberTabEntries(stacks.settings, state)

    ResetBusinessWhenDisabled(state, stacks.business)
    ResetOnBusinessAccessSuspended(stacks) {
        DashboardScreen(
            state = state,
            tabContent = { tab ->
                when (tab) {
                    TabItem.Id.HOME -> DashboardHomeContent(
                        home = state.home,
                        setupRequired = { TabStackDisplay(stacks.onboarding, onboardingEntries) },
                        activePlugin = { TabStackDisplay(stacks.home, homeEntries) },
                    )

                    TabItem.Id.BUSINESS -> TabStackDisplay(stacks.business, businessEntries)

                    TabItem.Id.SETTINGS -> TabStackDisplay(stacks.settings, settingsEntries)
                }
            },
            accountNotice = { AccountDeletionBanner() },
        )
    }
    ObserveNavigation(state.navigation) { destination ->
        stacks.open(destination, showRequests = { isRequestsVisible = true })
    }
    if (isRequestsVisible) {
        AppointmentRequestsSheet(onDismiss = { isRequestsVisible = false })
    }
}

@Composable
private fun rememberTabEntries(backStack: BackStack, state: DashboardState): List<NavEntry<Any>> {
    val entryProvider = remember(backStack, state) { tabEntryProvider(backStack, state.home) }
    return rememberStackEntries(backStack, entryProvider)
}

@Composable
private fun ResetBusinessWhenDisabled(state: DashboardState, business: BackStack) {
    val isEnabled = state.tabItems.items.firstOrNull { it.id == TabItem.Id.BUSINESS }?.isEnabled
    var wasEnabled by remember { mutableStateOf(isEnabled) }
    LaunchedEffect(isEnabled) {
        if (wasEnabled == true && isEnabled == false) {
            business.reset(BusinessDestination.Dashboard)
        }
        wasEnabled = isEnabled
    }
}

@Composable
private fun ResetOnBusinessAccessSuspended(
    stacks: DashboardTabStacks,
    content: @Composable () -> Unit,
) {
    val parent = LocalBusinessAccessSuspendedHandler.current
    val handler = remember(stacks, parent) {
        BusinessAccessSuspendedHandler {
            stacks.resetAll()
            parent.onBusinessAccessSuspended()
        }
    }
    CompositionLocalProvider(
        LocalBusinessAccessSuspendedHandler provides handler,
        content = content,
    )
}

private fun DashboardTabStacks.open(
    destination: DashboardHomeNavigationDestination,
    showRequests: () -> Unit,
) {
    when (destination) {
        is DashboardHomeNavigationDestination.EnablePlugins -> {
            onboarding.push(BusinessDestination.Plugins(destination.businessId))
        }

        DashboardHomeNavigationDestination.AddServiceGroup -> {
            onboarding.push(ServicesDestination.ServiceGroupList)
        }

        is DashboardHomeNavigationDestination.AddService -> {
            onboarding.push(ServicesDestination.AddService(destination.businessId))
        }

        is DashboardHomeNavigationDestination.AddClient -> {
            onboarding.push(ClientsDestinations.CreateClient(destination.businessId))
        }

        DashboardHomeNavigationDestination.AppointmentRequests -> {
            showRequests()
        }

        is DashboardHomeNavigationDestination.AppointmentDetails -> {
            home.push(AppointmentsDestination.Details(destination.appointmentId))
        }

        is DashboardHomeNavigationDestination.EmployeeDetails -> {
            business.push(EmployeesDestinations.EditEmployee(destination.employeeId, ""))
        }

        is DashboardHomeNavigationDestination.BusinessDataExport -> {
            business.push(BusinessDestination.DataExport(destination.businessId))
        }

        DashboardHomeNavigationDestination.PersonalDataExport -> {
            settings.push(SettingsDestination.PersonalDataExport)
        }

        DashboardHomeNavigationDestination.DeleteAccount -> {
            settings.push(SettingsDestination.DeleteAccount)
        }
    }
}
