package me.bookk.feature.services.presentation.group.select

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.rememberViewModelStoreOwner
import me.bookk.designsystem.components.DesignSystemBottomSheet
import me.bookk.designsystem.components.ObserveNavigation
import me.bookk.designsystem.components.ObserveNotifications
import me.bookk.feature.services.domain.api.group.entity.ServiceGroup
import me.bookk.feature.services.presentation.group.list.ServiceGroupListDestination
import me.bookk.feature.services.presentation.group.list.ServiceGroupListViewModel
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SelectServiceGroupSheet(
    onGroupSelected: (ServiceGroup) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    DesignSystemBottomSheet(sheetState = sheetState, onDismiss = onDismiss) {
        val viewModel: ServiceGroupListViewModel = koinViewModel(
            viewModelStoreOwner = rememberViewModelStoreOwner(),
        ) { parametersOf(true) }
        ObserveNotifications(viewModel.uiState.notifications)
        SelectServiceGroupScreen(viewModel.uiState)
        ObserveNavigation(viewModel.uiState.navigation) { destination ->
            when (destination) {
                is ServiceGroupListDestination.Selected -> onGroupSelected(destination.group)
                ServiceGroupListDestination.Back -> onDismiss()
            }
        }
    }
}
