package me.bookk.android.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation3.runtime.NavEntry
import me.bookk.core.presentation.BusinessAccessSuspendedHandler
import me.bookk.core.presentation.LocalBusinessAccessSuspendedHandler
import me.bookk.core.presentation.navigation.BackStack
import me.bookk.core.presentation.navigation.rememberBackStack
import me.bookk.designsystem.components.ObserveNavigation
import me.bookk.designsystem.components.ObserveNotifications
import me.bookk.feature.appointments.presentation.navigation.AppointmentsDestination
import me.bookk.feature.authorization.presentation.navigation.KeepDemoDestination
import me.bookk.feature.business.presentation.navigation.BusinessDestination
import me.bookk.feature.dashboard.presentation.DashboardHomeContent
import me.bookk.feature.dashboard.presentation.DashboardHomeNavigationDestination
import me.bookk.feature.dashboard.presentation.DashboardScreen
import me.bookk.feature.dashboard.presentation.navigation.DashboardSetupRequiredDestination
import me.bookk.feature.dashboard.presentation.navigation.DashboardTabStacks
import me.bookk.feature.dashboard.presentation.state.DashboardState
import me.bookk.feature.dashboard.presentation.state.TabItem
import me.bookk.feature.employees.presentation.EmployeesDestinations
import me.bookk.feature.services.presentation.ServicesDestination
import me.bookk.feature.settings.presentation.deletionbanner.AccountDeletionBanner
import me.bookk.feature.settings.presentation.demobanner.DemoBanner
import me.bookk.feature.settings.presentation.navigation.SettingsDestination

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
    val homeEntries = rememberTabEntries(stacks.home, state)
    val onboardingEntries = rememberTabEntries(stacks.onboarding, state)
    val businessEntries = rememberTabEntries(stacks.business, state)
    val settingsEntries = rememberTabEntries(stacks.settings, state)

    OnChange(state.home.content, stacks::onHomeContentChanged)
    OnChange(state.isBusinessTabEnabled(), stacks::onBusinessTabEnabledChanged)
    ResetOnBusinessAccessSuspended(stacks) {
        ObserveNotifications(state.notifications)
        DashboardScreen(
            state = state,
            tabContent = { tab ->
                when (tab) {
                    TabItem.Id.HOME -> DashboardHomeContent(
                        home = state.home,
                        showsOnboarding = stacks.showsOnboarding(state.home.content),
                        onboarding = { TabStackDisplay(stacks.onboarding, onboardingEntries) },
                        activePlugin = { TabStackDisplay(stacks.home, homeEntries) },
                    )

                    TabItem.Id.BUSINESS -> TabStackDisplay(stacks.business, businessEntries)

                    TabItem.Id.SETTINGS -> TabStackDisplay(stacks.settings, settingsEntries)
                }
            },
            accountNotice = {
                AccountDeletionBanner()
                val homeStack = stacks.selectedStack(TabItem.Id.HOME, state.home.content)
                DemoBanner(
                    isHomeShown = state.tabItems.selectedItemId == TabItem.Id.HOME &&
                        homeStack.keys.size == 1,
                    onKeepDemo = { homeStack.push(KeepDemoDestination.Form) },
                )
            },
            onTabReselected = { tab -> stacks.onTabReselected(tab, state.home.content) },
        )
    }
    ObserveNavigation(state.navigation) { destination ->
        stacks.open(destination, state)
    }
}

@Composable
private fun rememberTabEntries(backStack: BackStack, state: DashboardState): List<NavEntry<Any>> {
    val entryProvider = remember(backStack, state) { tabEntryProvider(backStack, state.home) }
    return rememberStackEntries(backStack, entryProvider)
}

private fun DashboardState.isBusinessTabEnabled(): Boolean? {
    return tabItems.items.firstOrNull { it.id == TabItem.Id.BUSINESS }?.isEnabled
}

@Composable
private fun <T> OnChange(value: T, onChange: (previous: T, current: T) -> Unit) {
    var previous by remember { mutableStateOf(value) }
    LaunchedEffect(value) {
        onChange(previous, value)
        previous = value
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
            stacks.onBusinessAccessSuspended()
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
    state: DashboardState,
) {
    when (destination) {
        is DashboardHomeNavigationDestination.EnablePlugins -> {
            onboarding.push(
                BusinessDestination.Plugins(destination.businessId, closesWhenEnabled = true),
            )
        }

        is DashboardHomeNavigationDestination.AddService -> {
            onboarding.push(ServicesDestination.AddService(destination.businessId))
        }

        DashboardHomeNavigationDestination.SetWorkHours -> {
            onboarding.push(BusinessDestination.WorkHours)
        }

        is DashboardHomeNavigationDestination.ChooseBookingLink -> {
            onboarding.push(
                BusinessDestination.BusinessLink(destination.businessId, closesWhenSaved = true),
            )
        }

        DashboardHomeNavigationDestination.AppointmentRequests -> {
            selectedStack(state.tabItems.selectedItemId, state.home.content)
                .push(AppointmentsDestination.Requests)
        }

        DashboardHomeNavigationDestination.Schedule -> {
            home.popToRoot()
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

        DashboardHomeNavigationDestination.Privacy -> {
            settings.push(SettingsDestination.Privacy)
        }
    }
}
