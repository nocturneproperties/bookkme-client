package me.bookk.feature.clients.presentation.select

import androidx.activity.compose.BackHandler
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.rememberViewModelStoreOwner
import me.bookk.designsystem.components.DesignSystemBottomSheet
import me.bookk.designsystem.components.ObserveNavigation
import me.bookk.designsystem.components.ObserveNotifications
import me.bookk.feature.clients.presentation.create.CreateClientDestination
import me.bookk.feature.clients.presentation.create.CreateClientScreen
import me.bookk.feature.clients.presentation.create.CreateClientViewModel
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf
import kotlin.uuid.Uuid

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectClientSheet(onClientSelected: (Uuid) -> Unit, onDismiss: () -> Unit) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    DesignSystemBottomSheet(sheetState = sheetState, onDismiss = onDismiss) {
        val storeOwner = rememberViewModelStoreOwner()
        var newClient by remember { mutableStateOf<SelectClientDestination.AddClient?>(null) }
        val addClient = newClient
        if (addClient == null) {
            SelectClientContent(
                storeOwner = storeOwner,
                onClientSelected = onClientSelected,
                onAddClient = { newClient = it },
                onDismiss = onDismiss,
            )
        } else {
            NewClientContent(
                addClient = addClient,
                onCreated = onClientSelected,
                onBack = { newClient = null },
            )
        }
    }
}

@Composable
private fun SelectClientContent(
    storeOwner: ViewModelStoreOwner,
    onClientSelected: (Uuid) -> Unit,
    onAddClient: (SelectClientDestination.AddClient) -> Unit,
    onDismiss: () -> Unit,
) {
    val viewModel: SelectClientViewModel = koinViewModel(viewModelStoreOwner = storeOwner)
    ObserveNotifications(viewModel.uiState.notifications)
    SelectClientScreen(viewModel.uiState)
    ObserveNavigation(viewModel.uiState.navigation) { destination ->
        when (destination) {
            is SelectClientDestination.Selected -> onClientSelected(destination.clientId)
            is SelectClientDestination.AddClient -> onAddClient(destination)
            SelectClientDestination.Back -> onDismiss()
        }
    }
}

@Composable
private fun NewClientContent(
    addClient: SelectClientDestination.AddClient,
    onCreated: (Uuid) -> Unit,
    onBack: () -> Unit,
) {
    val storeOwner = rememberViewModelStoreOwner()
    val viewModel: CreateClientViewModel = koinViewModel(viewModelStoreOwner = storeOwner) {
        parametersOf(addClient.businessId, addClient.searchText)
    }
    BackHandler(onBack = onBack)
    ObserveNotifications(viewModel.uiState.notifications)
    CreateClientScreen(viewModel.uiState)
    ObserveNavigation(viewModel.uiState.navigation) { destination ->
        when (destination) {
            is CreateClientDestination.Details -> onCreated(destination.id)
            CreateClientDestination.Back -> onBack()
        }
    }
}
