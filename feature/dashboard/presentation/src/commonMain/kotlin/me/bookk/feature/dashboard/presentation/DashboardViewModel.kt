package me.bookk.feature.dashboard.presentation

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.format
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.mapNotNull
import library.device.api.DeviceFacade
import library.notifications.api.PushTarget
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.android.feature.dashboard.resources.DashboardRes
import me.bookk.core.coroutine.DispatcherProvider
import me.bookk.core.presentation.LaunchBehaviour
import me.bookk.core.presentation.ViewModel
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.error.ActionType
import me.bookk.core.presentation.error.ButtonDescriptor
import me.bookk.core.presentation.error.PresentationNotification
import me.bookk.core.presentation.memory.weakVMClosure
import me.bookk.designsystem.simple
import me.bookk.designsystem.uistate.startLoading
import me.bookk.designsystem.uistate.stopLoading
import me.bookk.feature.business.domain.api.business.CreateBusiness
import me.bookk.feature.business.domain.api.business.JoinBusiness
import me.bookk.feature.business.domain.api.business.ObserveDashboardSetupStatus
import me.bookk.feature.business.domain.api.business.ObservePushTarget
import me.bookk.feature.business.domain.api.business.OpenPushTarget
import me.bookk.feature.business.domain.api.business.RefreshBusinessInfo
import me.bookk.feature.business.domain.api.business.RefreshDashboardSetupStatus
import me.bookk.feature.business.domain.api.business.SwitchDashboardBusiness
import me.bookk.feature.business.domain.api.entity.BusinessResource
import me.bookk.feature.business.domain.api.entity.DashboardSetupStatus
import me.bookk.feature.business.domain.api.entity.NotificationsStep
import me.bookk.feature.business.domain.api.notifications.SkipNotificationsStep
import me.bookk.feature.business.domain.api.notifications.SyncPushTokenWithPermission
import me.bookk.feature.business.domain.api.notifications.TurnOnNotifications
import me.bookk.feature.dashboard.presentation.state.DashboardState
import me.bookk.feature.dashboard.presentation.state.HomeContent
import me.bookk.feature.dashboard.presentation.state.OnboardingBusinessItem
import me.bookk.feature.dashboard.presentation.state.OnboardingState
import me.bookk.feature.dashboard.presentation.state.TabItem
import me.bookk.feature.dashboard.presentation.state.TabItemsState
import kotlin.uuid.Uuid

class DashboardViewModel(
    private val observeDashboardSetupStatus: ObserveDashboardSetupStatus,
    private val refreshBusinessInfo: RefreshBusinessInfo,
    private val refreshDashboardSetupStatus: RefreshDashboardSetupStatus,
    private val switchDashboardBusiness: SwitchDashboardBusiness,
    private val joinBusiness: JoinBusiness,
    private val createBusiness: CreateBusiness,
    private val observePushTarget: ObservePushTarget,
    private val openPushTarget: OpenPushTarget,
    private val turnOnNotifications: TurnOnNotifications,
    private val skipNotificationsStep: SkipNotificationsStep,
    private val syncPushTokenWithPermission: SyncPushTokenWithPermission,
    private val device: DeviceFacade,
    stateFactory: DashboardStateFactory,
    vmArgs: VmArgs,
) : ViewModel(vmArgs) {

    val uiState: DashboardState = stateFactory.createDashboardState(createInitData()).setup()

    private var lastSetupStatus: DashboardSetupStatus? = null

    init {
        requestSilentInformationRefresh()
        observeSetupStatus()
        refreshSetupDataOfEachDashboardBusiness()
        observePushTargets()
        syncPushToken()
    }

    private fun DashboardState.setup() = apply {
        home.onboarding.onCreateBusinessClick = weakVMClosure { it.showBusinessNameDialog() }
        home.onboarding.onJoinBusinessClick = weakVMClosure { it.onJoinBusinessClick() }
        home.onboarding.onBusinessClick = weakVMClosure { vm, item -> vm.onBusinessSelected(item) }
        home.onboarding.refresh.onRefresh = weakVMClosure { it.refreshOnboarding() }
        home.onboarding.setupSteps()
    }

    private fun OnboardingState.setupSteps() {
        appointmentsStep.title = DashboardRes.strings.dashboard_onboarding_booking_title.desc()
        appointmentsStep.subtitle =
            DashboardRes.strings.dashboard_onboarding_booking_subtitle.desc()
        appointmentsStep.onClick = weakVMClosure { it.onEnablePluginsClick() }
        serviceStep.title = DashboardRes.strings.dashboard_onboarding_service_title.desc()
        serviceStep.onClick = weakVMClosure { it.onAddServiceClick() }
        workHoursStep.title = DashboardRes.strings.dashboard_onboarding_hours_title.desc()
        workHoursStep.onClick = weakVMClosure { it.onSetWorkHoursClick() }
        bookingLinkStep.title = DashboardRes.strings.dashboard_onboarding_link_title.desc()
        bookingLinkStep.onClick = weakVMClosure { it.onChooseBookingLinkClick() }
        notificationsStep.title =
            DashboardRes.strings.dashboard_onboarding_notifications_title.desc()
        notificationsStep.isEnabled = true
        notificationsStep.onClick = weakVMClosure { it.onNotificationsStepClick() }
        notificationsStep.skip.text =
            DashboardRes.strings.dashboard_onboarding_notifications_skip.desc()
        notificationsStep.skip.onClick = weakVMClosure { it.skipNotifications() }
    }

    private fun requestSilentInformationRefresh() {
        launch(
            launchIn = DispatcherProvider.io,
            call = { refreshBusinessInfo() },
            onComplete = {},
            onError = {},
        )
    }

    private fun syncPushToken() {
        syncPushTokenWithPermission()
            .flowOn(DispatcherProvider.io)
            .observe()
    }

    private fun observePushTargets() {
        observePushTarget()
            .flowOn(DispatcherProvider.io)
            .safeOnEach { openTarget(it) }
            .observe()
    }

    private fun openTarget(target: PushTarget) {
        launch(
            key = OPEN_PUSH_TARGET_KEY,
            launchIn = DispatcherProvider.io,
            call = { openPushTarget(target) },
            onComplete = { showTarget(target) },
            onError = { if (it !is OpenPushTarget.Error.BusinessUnavailable) handleError(it) },
        )
    }

    private fun showTarget(target: PushTarget) {
        target.tab()?.let { uiState.tabItems.selectedItemId = it }
        uiState.navigation.push(target.destination())
    }

    private fun PushTarget.tab(): TabItem.Id? {
        return when (this) {
            is PushTarget.AppointmentRequests -> null
            is PushTarget.Appointment, is PushTarget.AppointmentDay -> TabItem.Id.HOME
            is PushTarget.Employee, is PushTarget.BusinessDataExport -> TabItem.Id.BUSINESS
            PushTarget.PersonalDataExport, PushTarget.AccountDeletion -> TabItem.Id.SETTINGS
        }
    }

    private fun PushTarget.destination(): DashboardHomeNavigationDestination {
        return when (this) {
            is PushTarget.AppointmentRequests -> {
                DashboardHomeNavigationDestination.AppointmentRequests
            }

            is PushTarget.Appointment -> {
                DashboardHomeNavigationDestination.AppointmentDetails(appointmentId)
            }

            is PushTarget.AppointmentDay -> {
                DashboardHomeNavigationDestination.Schedule
            }

            is PushTarget.Employee -> {
                DashboardHomeNavigationDestination.EmployeeDetails(employeeId)
            }

            is PushTarget.BusinessDataExport -> {
                DashboardHomeNavigationDestination.BusinessDataExport(businessId)
            }

            PushTarget.PersonalDataExport -> {
                DashboardHomeNavigationDestination.PersonalDataExport
            }

            PushTarget.AccountDeletion -> {
                DashboardHomeNavigationDestination.DeleteAccount
            }
        }
    }

    private fun refreshSetupDataOfEachDashboardBusiness() {
        observeDashboardSetupStatus()
            .mapNotNull { it.dashboardBusinessId() }
            .distinctUntilChanged()
            .flowOn(DispatcherProvider.io)
            .safeOnEach { refreshSetupDataSilently(it) }
            .observe()
    }

    private fun refreshSetupDataSilently(businessId: Uuid) {
        launch(
            launchIn = DispatcherProvider.io,
            call = { refreshDashboardSetupStatus(businessId) },
            onComplete = {},
            onError = {},
        )
    }

    private fun refreshOnboarding() {
        val dashboardBusinessId = lastSetupStatus?.dashboardBusinessId()
        launch(
            launchIn = DispatcherProvider.io,
            onStart = { uiState.home.onboarding.refresh.isRefreshing = true },
            call = {
                refreshBusinessInfo()
                dashboardBusinessId?.let { refreshDashboardSetupStatus(it) }
            },
            onComplete = {},
            onError = { uiState.notifications.add(it.notification()) },
            onTerminate = { uiState.home.onboarding.refresh.isRefreshing = false },
        )
    }

    private fun observeSetupStatus() {
        observeDashboardSetupStatus()
            .flowOn(DispatcherProvider.io)
            .safeOnEach { renderSetupStatus(it) }
            .onError { uiState.notifications.add(it.notification()) }
            .observe()
    }

    private fun onBusinessSelected(item: OnboardingBusinessItem) {
        launch(
            launchIn = DispatcherProvider.io,
            call = { switchDashboardBusiness(item.id) },
            onError = { uiState.notifications.add(it.notification()) },
        )
    }

    private fun onEnablePluginsClick() {
        currentSetupRequired()?.let {
            uiState.navigation.push(DashboardHomeNavigationDestination.EnablePlugins(it.businessId))
        }
    }

    private fun onAddServiceClick() {
        currentSetupRequired()?.let {
            uiState.navigation.push(DashboardHomeNavigationDestination.AddService(it.businessId))
        }
    }

    private fun onSetWorkHoursClick() {
        uiState.navigation.push(DashboardHomeNavigationDestination.SetWorkHours)
    }

    private fun onChooseBookingLinkClick() {
        currentSetupRequired()?.let {
            uiState.navigation.push(
                DashboardHomeNavigationDestination.ChooseBookingLink(it.businessId),
            )
        }
    }

    private fun onNotificationsStepClick() {
        if (currentSetupRequired()?.notificationsStep == NotificationsStep.TURNED_OFF) {
            device.openAppSettings()
        } else {
            turnOnNotificationsFromStep()
        }
    }

    private fun turnOnNotificationsFromStep() {
        launch(
            key = TURN_ON_NOTIFICATIONS_KEY,
            launchBehaviour = LaunchBehaviour.DropLatest,
            launchIn = DispatcherProvider.default,
            call = { turnOnNotifications() },
            onComplete = { uiState.notifications.add(PresentationNotification.SuccessHaptic) },
            onError = {
                if (it !is TurnOnNotifications.Error.PermissionDenied) {
                    uiState.notifications.add(it.notification())
                }
            },
        )
    }

    private fun skipNotifications() {
        launch(
            key = SKIP_NOTIFICATIONS_KEY,
            launchBehaviour = LaunchBehaviour.DropLatest,
            launchIn = DispatcherProvider.default,
            onStart = { uiState.home.onboarding.notificationsStep.skip.startLoading() },
            call = { skipNotificationsStep() },
            onError = { uiState.notifications.add(it.notification()) },
            onTerminate = { uiState.home.onboarding.notificationsStep.skip.stopLoading() },
        )
    }

    private fun currentSetupRequired(): DashboardSetupStatus.SetupRequired? {
        return lastSetupStatus as? DashboardSetupStatus.SetupRequired
    }

    private fun showBusinessNameDialog() {
        uiState.notifications.add(
            PresentationNotification.InputMessage(
                title = DashboardRes.strings.dashboard_create_dialog_title.desc(),
                message = DashboardRes.strings.dashboard_create_dialog_message.desc(),
                placeholder = DashboardRes.strings.dashboard_create_dialog_placeholder.desc(),
                cancelText = DesignSystem.strings.action_cancel.desc(),
                confirmText = DesignSystem.strings.action_create.desc(),
                onConfirm = weakVMClosure { vm, name -> vm.onBusinessNameSubmit(name) },
            ),
        )
    }

    private fun onBusinessNameSubmit(name: String) {
        launch(
            launchIn = DispatcherProvider.io,
            call = { createBusiness(name) },
            onComplete = { uiState.notifications.add(PresentationNotification.SuccessHaptic) },
            onError = {
                when (it) {
                    is CreateBusiness.Error.OwnedBusinessesLimitReached -> {
                        uiState.notifications.add(
                            PresentationNotification.Message.simple(
                                DashboardRes.strings.create_business_limit_reached_error.desc(),
                            ),
                        )
                    }

                    is CreateBusiness.Error.InvalidName -> {
                        uiState.notifications.add(
                            PresentationNotification.Message.simple(
                                DashboardRes.strings.create_business_invalid_name_error.desc(),
                            ),
                        )
                    }

                    is CreateBusiness.Error.EmptyName -> {
                        uiState.notifications.add(
                            PresentationNotification.Message.simple(
                                DashboardRes.strings.dashboard_create_error_empty_name.desc(),
                            ),
                        )
                    }

                    is CreateBusiness.Error.LegalDocumentsNotAccepted -> {
                        showLegalDocumentsRequired()
                    }

                    else -> {
                        uiState.notifications.add(it.notification())
                    }
                }
            },
        )
    }

    private fun showLegalDocumentsRequired() {
        uiState.notifications.add(
            PresentationNotification.Message(
                title = DashboardRes.strings.dashboard_create_dpa_required_title.desc(),
                message = DashboardRes.strings.dashboard_create_dpa_required_message.desc(),
                buttons = listOf(
                    ButtonDescriptor(
                        DesignSystem.strings.action_cancel.desc(),
                        actionType = ActionType.CANCEL,
                    ),
                    ButtonDescriptor(
                        DashboardRes.strings.dashboard_create_dpa_required_action.desc(),
                        actionType = ActionType.POSITIVE,
                        onClick = weakVMClosure { it.openPrivacy() },
                    ),
                ),
            ),
        )
    }

    private fun openPrivacy() {
        uiState.tabItems.selectedItemId = TabItem.Id.SETTINGS
        uiState.navigation.push(DashboardHomeNavigationDestination.Privacy)
    }

    private fun onJoinBusinessClick() {
        uiState.notifications.add(
            PresentationNotification.InputMessage(
                title = DashboardRes.strings.dashboard_join_dialog_title.desc(),
                message = DashboardRes.strings.dashboard_join_dialog_message.desc(),
                placeholder = DashboardRes.strings.dashboard_join_dialog_placeholder.desc(),
                cancelText = DesignSystem.strings.action_cancel.desc(),
                confirmText = DashboardRes.strings.dashboard_join_dialog_confirm.desc(),
                onConfirm = weakVMClosure { vm, code -> vm.onJoinSubmit(code) },
            ),
        )
    }

    private fun onJoinSubmit(code: String) {
        launch(
            launchIn = DispatcherProvider.io,
            call = { joinBusiness(code) },
            onComplete = {
                uiState.notifications.add(PresentationNotification.SuccessHaptic)
                uiState.notifications.add(
                    PresentationNotification.GlobalMessage(
                        text = DashboardRes.strings.dashboard_join_success.desc(),
                        state = PresentationNotification.GlobalMessage.State.SUCCESS,
                    ),
                )
            },
            onError = {
                when (it) {
                    is JoinBusiness.Error.EmptyCode -> {
                        uiState.notifications.add(
                            PresentationNotification.Message.simple(
                                DashboardRes.strings.dashboard_join_error_empty_code.desc(),
                            ),
                        )
                    }

                    is JoinBusiness.Error.AlreadyProcessed -> {
                        uiState.notifications.add(
                            PresentationNotification.Message.simple(
                                DashboardRes.strings.dashboard_join_error_already_processed.desc(),
                            ),
                        )
                    }

                    is JoinBusiness.Error.EmployeeExists -> {
                        uiState.notifications.add(
                            PresentationNotification.Message.simple(
                                DashboardRes.strings.dashboard_join_error_employee_exists.desc(),
                            ),
                        )
                    }

                    is JoinBusiness.Error.EmployeesLimitReached -> {
                        uiState.notifications.add(
                            PresentationNotification.Message.simple(
                                DashboardRes.strings.dashboard_join_error_employees_limit.desc(),
                            ),
                        )
                    }

                    else -> {
                        uiState.notifications.add(it.notification())
                    }
                }
            },
        )
    }

    private fun renderSetupStatus(status: DashboardSetupStatus) {
        renderTabs(status)
        renderOnboarding(status)
        uiState.home.content = status.homeContent()
        lastSetupStatus = status
    }

    private fun renderTabs(status: DashboardSetupStatus) {
        if (isDashboardBusinessLost(status)) {
            uiState.tabItems.selectedItemId = TabItem.Id.HOME
        }
        uiState.tabItems.items.first { it.id == TabItem.Id.BUSINESS }.isEnabled =
            status.hasDashboardBusiness()
    }

    private fun renderOnboarding(status: DashboardSetupStatus) {
        when (status) {
            is DashboardSetupStatus.BusinessNotSelected -> {
                renderSelectableBusinesses(status)
            }

            is DashboardSetupStatus.SetupRequired -> {
                renderSetupSteps(status)
            }

            is DashboardSetupStatus.AwaitingSetup -> {
                uiState.home.onboarding.awaitingSetupMessage = status.message()
            }

            DashboardSetupStatus.NoBusiness,
            DashboardSetupStatus.Ready,
            -> {
            }
        }
    }

    private fun renderSelectableBusinesses(status: DashboardSetupStatus.BusinessNotSelected) {
        uiState.home.onboarding.businesses =
            status.businesses.map { OnboardingBusinessItem(it.id, it.name) }
    }

    private fun DashboardSetupStatus.homeContent(): HomeContent {
        return when (this) {
            DashboardSetupStatus.NoBusiness -> HomeContent.NoBusiness
            is DashboardSetupStatus.BusinessNotSelected -> HomeContent.BusinessNotSelected
            is DashboardSetupStatus.SetupRequired -> HomeContent.SetupRequired
            is DashboardSetupStatus.AwaitingSetup -> HomeContent.AwaitingSetup
            DashboardSetupStatus.Ready -> HomeContent.ActivePlugin
        }
    }

    private fun renderSetupSteps(setup: DashboardSetupStatus.SetupRequired) {
        with(uiState.home.onboarding) {
            renderSetupIntro(setup)
            serviceStep.isDone = setup.hasServices
            serviceStep.isEnabled = setup.canManageServices
            serviceStep.subtitle = setup.serviceStepSubtitle()
            appointmentsStep.isDone = setup.isAppointmentsEnabled
            appointmentsStep.isEnabled = setup.canEnableAppointments
            renderWorkHoursStep(setup)
            renderBookingLinkStep(setup)
            renderNotificationsStep(setup.notificationsStep)
        }
    }

    private fun OnboardingState.renderSetupIntro(setup: DashboardSetupStatus.SetupRequired) {
        setupSubtitle = if (setup.isDemo) {
            DashboardRes.strings.dashboard_onboarding_demo_subtitle.desc()
        } else {
            DashboardRes.strings.dashboard_onboarding_setup_subtitle.desc()
        }
        setupNote = if (setup.isDemo && setup.hasSampleData) {
            DashboardRes.strings.dashboard_onboarding_demo_note.desc()
        } else {
            null
        }
    }

    private fun OnboardingState.renderWorkHoursStep(setup: DashboardSetupStatus.SetupRequired) {
        workHoursStep.isDone = setup.hasWorkHours
        workHoursStep.isEnabled = setup.canSetWorkHours
        workHoursStep.subtitle = if (!setup.canSetWorkHours && !setup.hasWorkHours) {
            DashboardRes.strings.dashboard_onboarding_hours_no_permission.desc()
        } else {
            DashboardRes.strings.dashboard_onboarding_hours_subtitle.desc()
        }
    }

    private fun OnboardingState.renderBookingLinkStep(setup: DashboardSetupStatus.SetupRequired) {
        bookingLinkStep.isDone = setup.hasBookingLink
        bookingLinkStep.isEnabled = setup.canSetBookingLink
        bookingLinkStep.subtitle = if (!setup.canSetBookingLink && !setup.hasBookingLink) {
            DashboardRes.strings.dashboard_onboarding_link_not_owner.desc()
        } else {
            DashboardRes.strings.dashboard_onboarding_link_subtitle.desc()
        }
    }

    private fun OnboardingState.renderNotificationsStep(step: NotificationsStep) {
        notificationsStep.isDone = step.isAnswered()
        notificationsStep.subtitle = step.subtitle()
        notificationsStep.skip.isVisible = !step.isAnswered()
    }

    private fun NotificationsStep.subtitle(): StringDesc {
        val resource = when (this) {
            NotificationsStep.TO_DO, NotificationsStep.DONE -> {
                DashboardRes.strings.dashboard_onboarding_notifications_subtitle
            }

            NotificationsStep.TURNED_OFF -> {
                DashboardRes.strings.dashboard_onboarding_notifications_off
            }

            NotificationsStep.SKIPPED -> {
                DashboardRes.strings.dashboard_onboarding_notifications_skipped
            }
        }
        return resource.desc()
    }

    private fun DashboardSetupStatus.SetupRequired.serviceStepSubtitle(): StringDesc {
        return if (!canManageServices && !hasServices) {
            DashboardRes.strings.dashboard_onboarding_service_no_permission.desc()
        } else {
            DashboardRes.strings.dashboard_onboarding_service_subtitle.desc()
        }
    }

    private fun DashboardSetupStatus.AwaitingSetup.message(): StringDesc {
        val resource = if (BusinessResource.SERVICES in missingViewPermissions) {
            DashboardRes.strings.dashboard_onboarding_awaiting_no_services_access
        } else {
            DashboardRes.strings.dashboard_onboarding_awaiting_message
        }
        return resource.format(businessName)
    }

    private fun DashboardSetupStatus.hasDashboardBusiness(): Boolean {
        return this !is DashboardSetupStatus.NoBusiness &&
            this !is DashboardSetupStatus.BusinessNotSelected
    }

    private fun DashboardSetupStatus.dashboardBusinessId(): Uuid? {
        return when (this) {
            is DashboardSetupStatus.SetupRequired -> businessId
            is DashboardSetupStatus.AwaitingSetup -> businessId
            else -> null
        }
    }

    private fun isDashboardBusinessLost(status: DashboardSetupStatus): Boolean {
        return lastSetupStatus?.hasDashboardBusiness() == true && !status.hasDashboardBusiness()
    }

    companion object {
        private const val OPEN_PUSH_TARGET_KEY = "open_push_target"
        private const val TURN_ON_NOTIFICATIONS_KEY = "turn_on_notifications"
        private const val SKIP_NOTIFICATIONS_KEY = "skip_notifications"

        fun createInitData() = TabItemsState.InitData(
            selectedItemId = TabItem.Id.HOME,
            tabInitData = listOf(
                TabItem.InitData(
                    id = TabItem.Id.HOME,
                    text = DashboardRes.strings.dashboard_item_home.desc(),
                ),
                TabItem.InitData(
                    id = TabItem.Id.BUSINESS,
                    text = DashboardRes.strings.dashboard_item_business.desc(),
                    isEnabled = false,
                ),
                TabItem.InitData(
                    id = TabItem.Id.SETTINGS,
                    text = DashboardRes.strings.dashboard_item_settings.desc(),
                ),
            ),
        )
    }
}
