package me.bookk.feature.services.presentation.group.list

import dev.icerock.moko.resources.StringResource
import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.desc.image.ImageDesc
import dev.icerock.moko.resources.format
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flowOn
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.android.feature.services.resources.ServicesRes
import me.bookk.core.coroutine.DispatcherProvider
import me.bookk.core.presentation.ViewModel
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.error.PresentationNotification
import me.bookk.core.presentation.memory.weakVMClosure
import me.bookk.designsystem.convenience.loadList
import me.bookk.designsystem.convenience.resetListOnChange
import me.bookk.designsystem.deleteConfirmation
import me.bookk.designsystem.resources.icon.add
import me.bookk.designsystem.simple
import me.bookk.designsystem.uistate.action
import me.bookk.designsystem.uistate.simple.EmptyState
import me.bookk.feature.services.domain.api.GetServicesPermissions
import me.bookk.feature.services.domain.api.ObserveCurrentBusinessId
import me.bookk.feature.services.domain.api.entity.ServicesPermissions
import me.bookk.feature.services.domain.api.group.CreateServiceGroup
import me.bookk.feature.services.domain.api.group.DeleteServiceGroup
import me.bookk.feature.services.domain.api.group.GetServiceGroups
import me.bookk.feature.services.domain.api.group.RenameServiceGroup
import me.bookk.feature.services.domain.api.group.entity.ServiceGroup
import me.bookk.feature.services.domain.api.service.GetServices
import me.bookk.feature.services.domain.api.service.entity.Service
import me.bookk.feature.services.presentation.ServicesStateFactory
import me.bookk.feature.services.presentation.group.ServiceGroupCreation
import me.bookk.feature.services.presentation.group.ServiceGroupItem
import me.bookk.feature.services.presentation.group.item
import me.bookk.feature.services.presentation.group.matching
import org.koin.core.annotation.InjectedParam
import kotlin.uuid.Uuid

class ServiceGroupListViewModel(
    @InjectedParam private val isPicker: Boolean,
    private val getServiceGroups: GetServiceGroups,
    private val getServices: GetServices,
    private val deleteServiceGroup: DeleteServiceGroup,
    private val renameServiceGroup: RenameServiceGroup,
    createServiceGroup: CreateServiceGroup,
    private val observeCurrentBusinessId: ObserveCurrentBusinessId,
    private val getServicesPermissions: GetServicesPermissions,
    stateFactory: ServicesStateFactory,
    vmArgs: VmArgs,
) : ViewModel(vmArgs) {

    val uiState: ServiceGroupListState = stateFactory.createServiceGroupListState().setup()
    private var groups = listOf<ServiceGroup>()
    private var serviceCounts = mapOf<Uuid, Int>()
    private var groupsUI = listOf<ServiceGroupItem>()
    private var permissions: ServicesPermissions? = null
    private var businessId: Uuid? = null

    private val creation = ServiceGroupCreation(
        viewModel = this,
        notifications = uiState.notifications,
        refreshState = uiState.refreshState,
        createServiceGroup = createServiceGroup,
    )

    init {
        getServicesPermissions.snapshot()?.let { renderPermissions(it) }
        observeGroups()
        observeBusinessChanges()
    }

    private fun observeGroups() {
        combine(getServiceGroups.flow(), getServices.flow(), ::GroupsWithServices)
            .flowOn(DispatcherProvider.io)
            .safeOnEach {
                groups = it.groups
                serviceCounts = it.services.groupingBy { service -> service.group.id }.eachCount()
                groupsUI = groups.map(::item)
                renderGroups(groupsUI)
            }
            .onError { uiState.notifications.add(it.notification()) }
            .observe()
    }

    private fun renderGroups(groups: List<ServiceGroupItem>) {
        if (groups.isEmpty() && uiState.groups.isInitialLoading) return
        uiState.groups.replace(groups.matching(uiState.search.text))
    }

    private fun onTextQueryChanged(query: String) {
        uiState.search.text = query
        renderGroups(groupsUI)
    }

    private fun observeBusinessChanges() {
        observeCurrentBusinessId()
            .filterNotNull()
            .flowOn(DispatcherProvider.io)
            .resetListOnChange(uiState.groups)
            .safeOnEach {
                businessId = it
                loadGroups(it)
                loadPermissions(it)
            }
            .onError { uiState.notifications.add(it.notification()) }
            .observe()
    }

    private fun loadGroups(businessId: Uuid) {
        loadList(
            listState = uiState.groups,
            notifications = uiState.notifications,
            refreshState = uiState.refreshState,
            call = { getServiceGroups.refresh(businessId) },
        )
    }

    private fun item(group: ServiceGroup): ServiceGroupItem {
        val canEdit = permissions?.canEdit == true
        val canDelete = permissions?.canDelete == true
        return group.item(
            serviceCount = serviceCounts[group.id] ?: 0,
            onItemClick = weakVMClosure { it.onGroupClicked(group) },
            onRenameClick = if (canEdit) weakVMClosure { it.onRenameClicked(group) } else null,
            onDeleteClick = if (canDelete) weakVMClosure { it.onDeleteClicked(group) } else null,
        )
    }

    private fun loadPermissions(businessId: Uuid) {
        launch(
            key = PERMISSIONS_KEY,
            launchIn = DispatcherProvider.io,
            call = { getServicesPermissions(businessId) },
            onComplete = { renderPermissions(it) },
            onError = { uiState.notifications.add(it.notification()) },
        )
    }

    private fun renderPermissions(permissions: ServicesPermissions) {
        this.permissions = permissions
        val actions = if (permissions.canEdit) {
            listOf(
                uiState.appBar.action(
                    icon = ImageDesc.add,
                    contentDescription = DesignSystem.strings.action_add.desc(),
                    onClick = weakVMClosure { vm ->
                        vm.businessId?.let { vm.creation.askName(it) }
                    },
                ),
            )
        } else {
            emptyList()
        }
        uiState.appBar.actions.replace(actions)
        groupsUI = groups.map(::item)
        renderGroups(groupsUI)
    }

    private fun onGroupClicked(group: ServiceGroup) {
        if (isPicker) {
            uiState.navigation.push(ServiceGroupListDestination.Selected(group))
        }
    }

    private fun onRenameClicked(group: ServiceGroup) {
        uiState.notifications.add(
            PresentationNotification.InputMessage(
                title = ServicesRes.strings.services_group_rename_title.desc(),
                message = ServicesRes.strings.services_group_rename_message.desc(),
                placeholder = ServicesRes.strings.services_create_name.desc(),
                initialText = group.name,
                cancelText = DesignSystem.strings.action_cancel.desc(),
                confirmText = DesignSystem.strings.action_save.desc(),
                onConfirm = weakVMClosure { vm, name -> vm.renameGroup(group, name) },
            ),
        )
    }

    private fun renameGroup(group: ServiceGroup, name: String) {
        launch(
            launchIn = DispatcherProvider.io,
            call = { renameServiceGroup(group, name) },
            onStart = { uiState.refreshState.isRefreshing = true },
            onComplete = { uiState.notifications.add(PresentationNotification.SuccessHaptic) },
            onError = { uiState.notifications.add(renameErrorNotification(it)) },
            onTerminate = { uiState.refreshState.isRefreshing = false },
        )
    }

    private fun renameErrorNotification(error: Throwable): PresentationNotification {
        return when (error) {
            is RenameServiceGroup.Error.NameExists -> {
                message(ServicesRes.strings.services_group_add_name_exists)
            }

            is RenameServiceGroup.Error.InvalidName -> {
                message(ServicesRes.strings.services_group_add_name_invalid)
            }

            else -> {
                error.notification()
            }
        }
    }

    private fun message(text: StringResource): PresentationNotification {
        return PresentationNotification.Message.simple(text.desc())
    }

    private fun onDeleteClicked(group: ServiceGroup) {
        uiState.notifications.add(
            PresentationNotification.Message.deleteConfirmation(
                message = deleteMessage(group),
                onConfirmed = {
                    deleteGroup(group)
                },
            ),
        )
    }

    private fun deleteMessage(group: ServiceGroup): StringDesc {
        if (serviceCounts[group.id] == null) {
            return ServicesRes.strings.services_group_delete.format(group.name)
        }

        return ServicesRes.strings.services_group_delete_with_services.format(group.name)
    }

    private fun deleteGroup(group: ServiceGroup) {
        launch(
            launchIn = DispatcherProvider.io,
            call = { deleteServiceGroup(group) },
            onStart = { uiState.refreshState.isRefreshing = true },
            onComplete = { uiState.notifications.add(PresentationNotification.SuccessHaptic) },
            onError = { uiState.notifications.add(it.notification()) },
            onTerminate = { uiState.refreshState.isRefreshing = false },
        )
    }

    private fun ServiceGroupListState.setup() = apply {
        appBar.title = if (isPicker) {
            ServicesRes.strings.services_group_pick.desc()
        } else {
            ServicesRes.strings.services_create_groups.desc()
        }
        appBar.onBackClick = weakVMClosure {
            it.uiState.navigation.push(ServiceGroupListDestination.Back)
        }

        search.placeholder = DesignSystem.strings.action_search.desc()
        search.onTextChanged = weakVMClosure { vm, query -> vm.onTextQueryChanged(query) }

        groups.emptyState = EmptyState(
            image = DesignSystem.images.empty,
            label = ServicesRes.strings.service_group_empty.desc(),
        )
    }

    private class GroupsWithServices(
        val groups: List<ServiceGroup>,
        val services: List<Service>,
    )

    private companion object {
        const val PERMISSIONS_KEY = "service_group_list_permissions"
    }
}
