package me.bookk.feature.dashboard.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.EntryProviderScope
import kotlinx.serialization.Serializable
import me.bookk.designsystem.components.ObserveNotifications
import me.bookk.feature.dashboard.presentation.DashboardSetupRequiredScreen
import me.bookk.feature.dashboard.presentation.DashboardViewModel
import me.bookk.feature.dashboard.presentation.state.DashboardHomeState
import me.bookk.feature.dashboard.presentation.state.DashboardState
import org.koin.androidx.compose.koinViewModel

@Serializable
data object DashboardSetupRequiredDestination

fun EntryProviderScope<Any>.dashboardEntry(content: @Composable (DashboardState) -> Unit) {
    entry<DashboardDestination> {
        val viewModel: DashboardViewModel = koinViewModel()
        ObserveNotifications(viewModel.uiState.notifications)
        content(viewModel.uiState)
    }
}

fun EntryProviderScope<Any>.dashboardSetupRequiredEntry(home: DashboardHomeState) {
    entry<DashboardSetupRequiredDestination> {
        DashboardSetupRequiredScreen(home.onboarding)
    }
}
