package me.bookk.feature.clients.presentation.details

import dev.icerock.moko.resources.desc.desc
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.withIndex
import library.device.api.DeviceFacade
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.android.feature.clients.resources.ClientsRes
import me.bookk.core.coroutine.DispatcherProvider
import me.bookk.core.presentation.LaunchBehaviour
import me.bookk.core.presentation.ViewModel
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.error.PresentationNotification
import me.bookk.core.presentation.memory.weakVMClosure
import me.bookk.designsystem.uistate.TopBarSize
import me.bookk.designsystem.uistate.action
import me.bookk.designsystem.uistate.simple.Action
import me.bookk.designsystem.uistate.simple.BannerErrorState
import me.bookk.designsystem.uistate.simple.EmptyState
import me.bookk.designsystem.uistate.simple.ErrorState
import me.bookk.designsystem.uistate.simple.InfoLine
import me.bookk.feature.clients.domain.api.GetClient
import me.bookk.feature.clients.domain.api.GetClientsPermissions
import me.bookk.feature.clients.domain.api.ObserveCurrentBusinessId
import me.bookk.feature.clients.domain.api.SetClientSuspended
import me.bookk.feature.clients.domain.api.entity.Client
import me.bookk.feature.clients.domain.api.entity.ClientsPermissions
import me.bookk.feature.clients.presentation.ClientsStateFactory
import me.bookk.feature.clients.presentation.details.ClientDetailsDestination.Back
import me.bookk.feature.clients.presentation.details.ClientDetailsDestination.Edit
import org.koin.core.annotation.InjectedParam
import kotlin.uuid.Uuid

class ClientDetailsViewModel(
    @InjectedParam private val id: Uuid,
    @InjectedParam private val name: String,
    private val getClient: GetClient,
    private val observeCurrentBusinessId: ObserveCurrentBusinessId,
    private val getClientsPermissions: GetClientsPermissions,
    private val setClientSuspended: SetClientSuspended,
    private val device: DeviceFacade,
    stateFactory: ClientsStateFactory,
    vmArgs: VmArgs,
) : ViewModel(vmArgs) {

    private var savedSuspended = false
    private var requestedSuspended: Boolean? = null

    val uiState: ClientDetailsState = stateFactory.createClientDetailsState().setup()

    init {
        getClientsPermissions.snapshot()?.let { renderEditAction(it.canEdit) }
        observeClient()
        observeBusiness()
    }

    private fun currentBusinessIds(): Flow<Uuid> {
        return observeCurrentBusinessId()
            .filterNotNull()
            .distinctUntilChanged()
    }

    private fun observeBusiness() {
        currentBusinessIds()
            .withIndex()
            .flowOn(DispatcherProvider.io)
            .safeOnEach { (index, businessId) ->
                if (index == 0) startRefreshing(businessId) else leaveClient()
            }
            .observe()
    }

    private fun observeClient() {
        combine(currentBusinessIds(), getClient.flow(id)) { businessId, client ->
            client?.takeIf { it.businessId == businessId }
        }
            .mapLatest { client -> client?.let { it to getClientsPermissions(it.businessId) } }
            .filterNotNull()
            .flowOn(DispatcherProvider.io)
            .safeOnEach { (client, permissions) -> renderClient(client, permissions) }
            .onError { uiState.notifications.add(it.notification()) }
            .observe()
    }

    private fun renderClient(client: Client, permissions: ClientsPermissions) {
        renderEditAction(permissions.canEdit)
        uiState.appBar.title = client.fullName.desc()
        uiState.infoSections.replace(contactLines(client))
        uiState.activity = activity(client, permissions)
        renderSuspension(client, permissions)
    }

    private fun activity(client: Client, permissions: ClientsPermissions): List<Action> {
        return listOfNotNull(
            appointmentHistoryAction(client).takeIf { permissions.canViewAppointments },
        )
    }

    private fun appointmentHistoryAction(client: Client): Action {
        return Action(
            title = ClientsRes.strings.clients_details_appointment_history.desc(),
            onClick = weakVMClosure { it.onAppointmentHistoryClick(client.businessId) },
        )
    }

    private fun onAppointmentHistoryClick(businessId: Uuid) {
        uiState.navigation.push(ClientDetailsDestination.AppointmentHistory(businessId, id))
    }

    private fun renderSuspension(client: Client, permissions: ClientsPermissions) {
        savedSuspended = client.isSuspended
        uiState.suspension.isVisible = permissions.canEdit
        uiState.suspension.onCheckedChange = weakVMClosure { vm, suspended ->
            vm.setSuspended(client.businessId, suspended)
        }
        renderSuspensionValue()
    }

    private fun renderSuspensionValue() {
        uiState.suspension.isChecked = requestedSuspended ?: savedSuspended
    }

    private fun setSuspended(businessId: Uuid, suspended: Boolean) {
        launch(
            key = SUSPEND_KEY,
            launchBehaviour = LaunchBehaviour.DropLatest,
            launchIn = DispatcherProvider.io,
            onStart = { startSavingSuspension(suspended) },
            call = { setClientSuspended(businessId, id, suspended) },
            onComplete = {
                savedSuspended = it.isSuspended
                uiState.notifications.add(PresentationNotification.SuccessHaptic)
            },
            onError = { uiState.notifications.add(it.notification()) },
            onTerminate = { stopSavingSuspension() },
        )
    }

    private fun startSavingSuspension(suspended: Boolean) {
        requestedSuspended = suspended
        uiState.suspension.isEnabled = false
        renderSuspensionValue()
    }

    private fun stopSavingSuspension() {
        requestedSuspended = null
        uiState.suspension.isEnabled = true
        renderSuspensionValue()
    }

    private fun contactLines(client: Client): List<InfoLine> {
        return listOfNotNull(
            phoneLine(client),
            emailLine(client),
            telegramLine(client),
            descriptionLine(client),
        )
    }

    private fun phoneLine(client: Client): InfoLine? {
        return client.phone?.takeIf { it.isNotBlank() }?.let { phone ->
            InfoLine(
                title = ClientsRes.strings.clients_create_phone,
                value = phone,
                onClick = { device.dial(phone) },
            )
        }
    }

    private fun emailLine(client: Client): InfoLine? {
        return client.email?.takeIf { it.isNotBlank() }?.let { email ->
            InfoLine(
                title = ClientsRes.strings.clients_create_email,
                value = email,
                onClick = { device.mail(email) },
                isSingleLine = true,
            )
        }
    }

    private fun telegramLine(client: Client): InfoLine? {
        return client.telegramUsername?.takeIf { it.isNotBlank() }?.let { username ->
            InfoLine(
                title = ClientsRes.strings.clients_details_telegram,
                value = "@$username",
                onClick = { device.openUrlPreview("https://t.me/$username") },
                isSingleLine = true,
            )
        }
    }

    private fun descriptionLine(client: Client): InfoLine? {
        return client.description?.takeIf { it.isNotBlank() }?.let { description ->
            InfoLine(
                title = ClientsRes.strings.clients_details_description,
                value = description,
            )
        }
    }

    private fun renderEditAction(canEdit: Boolean) {
        val actions = if (canEdit) {
            listOf(
                uiState.appBar.action(
                    contentDescription = DesignSystem.strings.action_edit.desc(),
                    onClick = weakVMClosure { it.onEditClick() },
                ),
            )
        } else {
            emptyList()
        }
        uiState.appBar.actions.replace(actions)
    }

    private fun onEditClick() {
        uiState.navigation.push(Edit(id))
    }

    private fun startRefreshing(businessId: Uuid) {
        uiState.refresh.onRefresh = weakVMClosure { it.onPullToRefresh(businessId) }
        refreshClient(businessId)
    }

    private fun onPullToRefresh(businessId: Uuid) {
        uiState.refresh.isRefreshing = true
        refreshClient(businessId)
    }

    private fun refreshClient(businessId: Uuid) {
        launch(
            key = REFRESH_KEY,
            launchBehaviour = LaunchBehaviour.DropLatest,
            launchIn = DispatcherProvider.io,
            onStart = {
                uiState.infoSections.errorState = null
                uiState.infoSections.bannerError = null
            },
            call = { getClient.refresh(businessId, id) },
            onError = { handleRefreshError(it, businessId) },
            onTerminate = { uiState.refresh.isRefreshing = false },
        )
    }

    private fun handleRefreshError(error: Throwable, businessId: Uuid) {
        when (error) {
            is GetClient.Error.NotFound -> showDeletedClient()
            else -> handleLoadFailure(error, businessId)
        }
    }

    private fun handleLoadFailure(error: Throwable, businessId: Uuid) {
        when (val notification = error.notification()) {
            PresentationNotification.Ignore -> {
            }

            PresentationNotification.Unauthorized -> {
                uiState.notifications.add(notification)
            }

            PresentationNotification.BusinessAccessSuspended -> {
                uiState.notifications.add(notification)
                showLoadError(error, businessId)
            }

            else -> {
                showLoadError(error, businessId)
            }
        }
    }

    private fun showLoadError(error: Throwable, businessId: Uuid) {
        val retry = weakVMClosure { it.refreshClient(businessId) }
        if (isClientHidden()) {
            val description = error.description()
            uiState.infoSections.errorState =
                ErrorState(title = description.title, subtitle = description.message, retry)
        } else {
            uiState.infoSections.bannerError = BannerErrorState.default(onRetryClick = retry)
        }
    }

    private fun isClientHidden(): Boolean {
        return uiState.infoSections.items.isEmpty() &&
            uiState.activity.isEmpty() &&
            !uiState.suspension.isVisible
    }

    private fun leaveClient() {
        clearClient()
        uiState.navigation.push(Back)
    }

    private fun clearClient() {
        uiState.appBar.title = "".desc()
        uiState.appBar.actions.replace(emptyList())
        uiState.infoSections.clear()
        uiState.activity = emptyList()
        uiState.suspension.isVisible = false
    }

    private fun showDeletedClient() {
        clearClient()
        uiState.infoSections.emptyState = EmptyState(
            image = DesignSystem.images.empty,
            label = ClientsRes.strings.clients_details_deleted.desc(),
        )
        uiState.infoSections.isInitialLoading = false
    }

    private fun ClientDetailsState.setup() = apply {
        appBar.size = TopBarSize.LARGE
        appBar.title = name.desc()
        appBar.onBackClick = weakVMClosure { it.uiState.navigation.push(Back) }
        suspension.text = ClientsRes.strings.clients_details_suspend.desc()
        suspension.supportingTextRes = ClientsRes.strings.clients_details_suspend_hint.desc()
        suspension.isVisible = false
    }

    private companion object {
        const val REFRESH_KEY = "client-details-refresh"
        const val SUSPEND_KEY = "client-details-suspend"
    }
}
