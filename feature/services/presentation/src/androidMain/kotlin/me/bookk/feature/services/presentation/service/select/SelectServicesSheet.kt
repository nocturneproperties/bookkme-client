package me.bookk.feature.services.presentation.service.select

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.rememberViewModelStoreOwner
import me.bookk.designsystem.components.DesignSystemBottomSheet
import me.bookk.designsystem.components.ObserveNavigation
import me.bookk.designsystem.components.ObserveNotifications
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf
import kotlin.uuid.Uuid

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectServicesSheet(
    selectedIds: List<Uuid>,
    onServicesSelected: (List<Uuid>) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    DesignSystemBottomSheet(sheetState = sheetState, onDismiss = onDismiss) {
        val viewModel: SelectServicesViewModel = koinViewModel(
            viewModelStoreOwner = rememberViewModelStoreOwner(),
        ) { parametersOf(selectedIds) }
        ObserveNotifications(viewModel.uiState.notifications)
        SelectServicesScreen(viewModel.uiState)
        ObserveNavigation(viewModel.uiState.navigation) { destination ->
            when (destination) {
                is SelectServicesDestination.Selected -> onServicesSelected(destination.serviceIds)
                SelectServicesDestination.Back -> onDismiss()
            }
        }
    }
}
