package me.bookk.feature.settings.presentation.dashboard

import androidx.compose.runtime.CompositionLocalProvider
import androidx.navigation3.runtime.EntryProviderScope
import me.bookk.core.presentation.LocalKeepDemoHandler
import me.bookk.core.presentation.SendLifecycleEventsTo
import me.bookk.designsystem.components.ObserveNavigation
import me.bookk.feature.settings.presentation.navigation.LocalNavigation
import me.bookk.feature.settings.presentation.navigation.SettingsDestination
import me.bookk.feature.settings.presentation.navigation.SettingsNavigation
import org.koin.androidx.compose.koinViewModel

internal fun EntryProviderScope<Any>.dashboardScreen(navigation: SettingsNavigation) {
    entry<SettingsDestination.Dashboard> {
        val viewModel: SettingsDashboardViewModel = koinViewModel()
        val keepDemo = LocalKeepDemoHandler.current
        val listener = DashboardEventListener(
            selectScheme = viewModel::onSchemeSelected,
            performLogout = viewModel::onLogOutClick,
        )

        CompositionLocalProvider(
            LocalNavigation provides navigation,
            LocalDashboardEventListener provides listener,
        ) {
            SendLifecycleEventsTo(viewModel)
            SettingsDashboardScreen(viewModel.uiState)
            ObserveNavigation(viewModel.uiState.navigation) {
                when (it) {
                    SettingsDashboardDestination.KeepDemo -> {
                        keepDemo.openKeepDemo()
                    }

                    SettingsDashboardDestination.EditProfile -> {
                        navigation.navigateToEditProfile()
                    }

                    SettingsDashboardDestination.Notifications -> {
                        navigation.navigateToNotifications()
                    }

                    SettingsDashboardDestination.Privacy -> {
                        navigation.navigateToPrivacy()
                    }

                    SettingsDashboardDestination.PersonalDataExport -> {
                        navigation.navigateToPersonalDataExport()
                    }

                    SettingsDashboardDestination.DeleteAccount -> {
                        navigation.navigateToDeleteAccount()
                    }

                    SettingsDashboardDestination.ContactPage,
                    SettingsDashboardDestination.TermsOfUse,
                    SettingsDashboardDestination.PrivacyPolicy,
                    -> {
                        Unit
                    }
                }
            }
        }
    }
}
