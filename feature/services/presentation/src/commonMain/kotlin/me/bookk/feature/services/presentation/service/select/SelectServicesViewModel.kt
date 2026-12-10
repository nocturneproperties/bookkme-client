package me.bookk.feature.services.presentation.service.select

import dev.icerock.moko.resources.desc.desc
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flowOn
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.android.feature.services.resources.ServicesRes
import me.bookk.core.coroutine.DispatcherProvider
import me.bookk.core.presentation.ViewModel
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.memory.weakVMClosure
import me.bookk.designsystem.convenience.loadList
import me.bookk.designsystem.convenience.resetListOnChange
import me.bookk.designsystem.uistate.TopBarSize
import me.bookk.designsystem.uistate.action
import me.bookk.designsystem.uistate.simple.EmptyState
import me.bookk.feature.services.domain.api.ObserveCurrentBusinessId
import me.bookk.feature.services.domain.api.group.entity.ServiceGroup
import me.bookk.feature.services.domain.api.service.GetServices
import me.bookk.feature.services.domain.api.service.entity.Service
import me.bookk.feature.services.presentation.ServicesStateFactory
import org.koin.core.annotation.InjectedParam
import kotlin.uuid.Uuid

class SelectServicesViewModel(
    @InjectedParam selectedIds: List<Uuid>,
    private val getServices: GetServices,
    private val observeCurrentBusinessId: ObserveCurrentBusinessId,
    stateFactory: ServicesStateFactory,
    vmArgs: VmArgs,
) : ViewModel(vmArgs) {

    val uiState: SelectServicesState = stateFactory.createSelectServicesState().setup()

    private val selection = selectedIds.distinct().toMutableList()
    private var services = listOf<Service>()

    init {
        observeServices()
        observeBusinessChanges()
    }

    private fun observeServices() {
        getServices.flow()
            .flowOn(DispatcherProvider.io)
            .safeOnEach { renderServices(it) }
            .onError { uiState.notifications.add(it.notification()) }
            .observe()
    }

    private fun observeBusinessChanges() {
        observeCurrentBusinessId()
            .filterNotNull()
            .flowOn(DispatcherProvider.io)
            .resetListOnChange(uiState.sections)
            .safeOnEach { loadServices(it) }
            .onError { uiState.notifications.add(it.notification()) }
            .observe()
    }

    private fun loadServices(businessId: Uuid) {
        loadList(
            listState = uiState.sections,
            notifications = uiState.notifications,
            refreshState = uiState.refreshState,
            call = { getServices.refresh(businessId) },
        )
    }

    private fun renderServices(services: List<Service>) {
        if (services.isEmpty() && uiState.sections.isInitialLoading) return
        this.services = services
        renderSections()
    }

    private fun renderSections() {
        val query = uiState.searchField.text.trim()
        val sections = services
            .groupBy { it.group }
            .mapNotNull { (group, groupServices) ->
                section(group, groupServices.matching(group, query))
            }
        uiState.sections.replace(sections)
    }

    private fun List<Service>.matching(group: ServiceGroup, query: String): List<Service> {
        if (query.isEmpty() || group.name.contains(query, ignoreCase = true)) return this
        return filter { it.name.contains(query, ignoreCase = true) }
    }

    private fun section(group: ServiceGroup, services: List<Service>): SelectServicesSection? {
        if (services.isEmpty()) return null
        return SelectServicesSection(
            id = group.id.toString(),
            name = group.name,
            items = services.map(::selectableService),
        )
    }

    private fun selectableService(service: Service): SelectableService {
        return SelectableService(
            id = service.id.toString(),
            title = service.name,
            isSelected = service.id in selection,
            onClick = weakVMClosure { it.onServiceClick(service.id) },
        )
    }

    private fun onServiceClick(serviceId: Uuid) {
        if (!selection.remove(serviceId)) selection += serviceId
        renderSections()
    }

    private fun onSearchQueryChanged(query: String) {
        uiState.searchField.text = query
        renderSections()
    }

    private fun onDoneClick() {
        val existingIds = services.map { it.id }.toSet()
        val selected = selection.filter { it in existingIds }
        uiState.navigation.push(SelectServicesDestination.Selected(selected))
    }

    private fun SelectServicesState.setup() = apply {
        appBar.size = TopBarSize.SMALL
        appBar.title = ServicesRes.strings.services_select_title.desc()
        appBar.onBackClick = weakVMClosure {
            it.uiState.navigation.push(SelectServicesDestination.Back)
        }
        appBar.actions.replace(
            listOf(
                appBar.action(
                    contentDescription = DesignSystem.strings.action_done.desc(),
                    onClick = weakVMClosure { it.onDoneClick() },
                ),
            ),
        )
        searchField.placeholder = DesignSystem.strings.action_search.desc()
        searchField.onTextChanged = weakVMClosure { vm, query -> vm.onSearchQueryChanged(query) }
        sections.emptyState = EmptyState(
            image = DesignSystem.images.empty,
            label = ServicesRes.strings.services_empty.desc(),
        )
    }
}
