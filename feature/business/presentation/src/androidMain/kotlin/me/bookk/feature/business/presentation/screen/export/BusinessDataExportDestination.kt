package me.bookk.feature.business.presentation.screen.export

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalContext
import androidx.navigation3.runtime.EntryProviderScope
import me.bookk.core.presentation.LocalKeepDemoHandler
import me.bookk.core.presentation.SendLifecycleEventsTo
import me.bookk.designsystem.components.ObserveNavigation
import me.bookk.designsystem.components.ObserveNotifications
import me.bookk.feature.business.presentation.navigation.BusinessDestination
import me.bookk.feature.business.presentation.navigation.BusinessNavigation
import me.bookk.feature.business.presentation.navigation.LocalNavigation
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

internal fun EntryProviderScope<Any>.businessDataExportScreen(navigation: BusinessNavigation) {
    entry<BusinessDestination.DataExport> { entry ->
        val viewModel: BusinessDataExportViewModel = koinViewModel { parametersOf(entry.id) }
        val keepDemo = LocalKeepDemoHandler.current
        val context = LocalContext.current
        CompositionLocalProvider(LocalNavigation provides navigation) {
            ObserveNotifications(viewModel.uiState.notifications)
            SendLifecycleEventsTo(viewModel)
            BusinessDataExportScreen(viewModel.uiState)
        }
        ObserveNavigation(viewModel.uiState.navigation) {
            when (it) {
                BusinessDataExportDestinations.Back -> {
                    navigation.goBack()
                }

                BusinessDataExportDestinations.KeepDemo -> {
                    keepDemo.openKeepDemo()
                }

                is BusinessDataExportDestinations.Share -> {
                    context.shareBusinessExportFile(it.filePath)
                }
            }
        }
    }
}
