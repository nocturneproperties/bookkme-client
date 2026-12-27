package me.bookk.feature.dashboard.presentation.screen.clientbusinesses

import dev.icerock.moko.resources.desc.desc
import kotlinx.coroutines.flow.flowOn
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.android.feature.dashboard.resources.DashboardRes
import me.bookk.core.config.ClientAppUrl
import me.bookk.core.coroutine.DispatcherProvider
import me.bookk.core.presentation.ViewModel
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.date.DateLocalizer
import me.bookk.core.presentation.memory.weakVMClosure
import me.bookk.designsystem.convenience.loadList
import me.bookk.designsystem.uistate.simple.EmptyState
import me.bookk.feature.appointments.domain.api.GetSavedBusinesses
import me.bookk.feature.appointments.domain.api.entity.SavedBusiness
import me.bookk.feature.dashboard.presentation.ClientDashboardStateFactory
import me.bookk.feature.dashboard.presentation.screen.clienthome.SavedBusinessItem
import me.bookk.feature.dashboard.presentation.screen.clienthome.SavedBusinessItems

class ClientBusinessesViewModel(
    private val getSavedBusinesses: GetSavedBusinesses,
    clientAppUrl: ClientAppUrl,
    stateFactory: ClientDashboardStateFactory,
    dateLocalizer: DateLocalizer,
    vmArgs: VmArgs,
) : ViewModel(vmArgs) {

    private val items = SavedBusinessItems(dateLocalizer, clientAppUrl)

    val uiState: ClientBusinessesState = stateFactory.createClientBusinessesState().setup()

    init {
        observeBusinesses()
        loadBusinesses()
    }

    private fun ClientBusinessesState.setup() = apply {
        appBar.onBackClick = weakVMClosure {
            it.uiState.navigation.push(ClientBusinessesDestinations.Back)
        }
        businesses.emptyState = EmptyState(
            image = DesignSystem.images.empty,
            label = DashboardRes.strings.dashboard_client_home_empty_title.desc(),
        )
    }

    private fun observeBusinesses() {
        getSavedBusinesses.flow()
            .flowOn(DispatcherProvider.io)
            .safeOnEach { renderBusinesses(it) }
            .onError { uiState.notifications.add(it.notification()) }
            .observe()
    }

    private fun renderBusinesses(businesses: List<SavedBusiness>) {
        if (businesses.isEmpty() && uiState.businesses.isInitialLoading) return
        uiState.businesses.replace(businesses.map(::businessItem))
    }

    private fun businessItem(business: SavedBusiness): SavedBusinessItem {
        return items.item(
            business = business,
            onClick = weakVMClosure {
                it.uiState.navigation.push(ClientBusinessesDestinations.Services(business.id))
            },
        )
    }

    private fun loadBusinesses() {
        loadList(
            listState = uiState.businesses,
            notifications = uiState.notifications,
            call = { getSavedBusinesses.refresh() },
        )
    }
}
