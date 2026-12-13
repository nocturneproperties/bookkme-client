package me.bookk.feature.business.presentation.screen.dashboard

import androidx.compose.runtime.CompositionLocalProvider
import androidx.navigation3.runtime.EntryProviderScope
import me.bookk.core.presentation.SendLifecycleEventsTo
import me.bookk.designsystem.components.ObserveNavigation
import me.bookk.designsystem.components.ObserveNotifications
import me.bookk.feature.business.presentation.navigation.BusinessDestination
import me.bookk.feature.business.presentation.navigation.BusinessNavigation
import org.koin.androidx.compose.koinViewModel

internal fun EntryProviderScope<Any>.dashboardScreen(navigation: BusinessNavigation) {
    entry<BusinessDestination.Dashboard> {
        val viewModel: BusinessDashboardViewModel = koinViewModel()
        val listener = DashboardEventListener(
            onItemClicked = { navigation.open(it.navigation) },
        )
        CompositionLocalProvider(
            LocalDashboardEventListener provides listener,
        ) {
            ObserveNotifications(viewModel.uiState.notifications)
            ObserveNavigation(viewModel.uiState.navigation) { navigation.open(it) }
            SendLifecycleEventsTo(viewModel)
            DashboardScreen(viewModel.uiState)
        }
    }
}

private fun BusinessNavigation.open(destination: DashboardNavigationDestination) {
    when (destination) {
        is DashboardNavigationDestination.Analytics -> {
            toAnalytics(destination.businessId)
        }

        is DashboardNavigationDestination.AppointmentSettings -> {
            toAppointmentSettings(destination.businessId)
        }

        DashboardNavigationDestination.Assortment -> {
            toShopAssortment()
        }

        DashboardNavigationDestination.Clients -> {
            toClients()
        }

        DashboardNavigationDestination.Employees -> {
            toEmployees()
        }

        is DashboardNavigationDestination.History -> {
            toAppointmentHistory(destination.businessId)
        }

        DashboardNavigationDestination.Orders -> {
            toShopOrders()
        }

        DashboardNavigationDestination.Services -> {
            toBusinessServices()
        }

        DashboardNavigationDestination.Settings -> {
            toBusinessSettings()
        }

        is DashboardNavigationDestination.BusinessLink -> {
            toBusinessLink(destination.businessId)
        }

        is DashboardNavigationDestination.Plugins -> {
            toBusinessPlugins(destination.id)
        }

        is DashboardNavigationDestination.DataExport -> {
            toBusinessDataExport(destination.businessId)
        }

        DashboardNavigationDestination.Warehouse -> {
            toShopWarehouse()
        }

        DashboardNavigationDestination.Privacy -> {
            toPrivacy()
        }
    }
}
