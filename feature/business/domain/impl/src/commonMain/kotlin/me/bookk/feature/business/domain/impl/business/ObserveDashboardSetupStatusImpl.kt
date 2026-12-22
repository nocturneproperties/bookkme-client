package me.bookk.feature.business.domain.impl.business

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.onEach
import me.bookk.feature.authorization.domain.api.ObserveDemo
import me.bookk.feature.authorization.domain.api.UserProfileCRUD
import me.bookk.feature.authorization.domain.entity.UserProfile
import me.bookk.feature.business.domain.api.business.ObserveDashboardSetupStatus
import me.bookk.feature.business.domain.api.entity.Business
import me.bookk.feature.business.domain.api.entity.BusinessLink
import me.bookk.feature.business.domain.api.entity.BusinessResource
import me.bookk.feature.business.domain.api.entity.DashboardSetupStatus
import me.bookk.feature.business.domain.api.entity.NotificationsStep
import me.bookk.feature.business.domain.api.entity.UserBusinessInfo
import me.bookk.feature.business.domain.api.link.GetBusinessLink
import me.bookk.feature.business.domain.api.notifications.ObserveNotificationsStep
import me.bookk.feature.business.domain.api.plugin.IsAppointmentsPluginEnabled
import me.bookk.feature.business.domain.datasource.BusinessDataSource
import me.bookk.feature.business.domain.datasource.DashboardSetupDataSource
import me.bookk.feature.services.domain.api.service.GetServices
import me.bookk.feature.services.domain.api.service.entity.Service

internal class ObserveDashboardSetupStatusImpl(
    private val businessDataSource: BusinessDataSource,
    private val isAppointmentsPluginEnabled: IsAppointmentsPluginEnabled,
    private val getServices: GetServices,
    private val observeNotificationsStep: ObserveNotificationsStep,
    private val getBusinessLink: GetBusinessLink,
    private val userProfileCRUD: UserProfileCRUD,
    private val observeDemo: ObserveDemo,
    private val dashboardSetupDataSource: DashboardSetupDataSource,
) : ObserveDashboardSetupStatus {

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun invoke(): Flow<DashboardSetupStatus> {
        return businessDataSource.observeUserBusinessInfoInDb()
            .flatMapLatest { info ->
                info.dashboardBusiness()?.setupStatus()
                    ?: flowOf(info.unselectedStatus())
            }
    }

    private fun UserBusinessInfo.dashboardBusiness(): Business? {
        return businesses.firstOrNull { it.id == dashboardId }
    }

    private fun UserBusinessInfo.unselectedStatus(): DashboardSetupStatus {
        return if (businesses.isEmpty()) {
            DashboardSetupStatus.NoBusiness
        } else {
            DashboardSetupStatus.BusinessNotSelected(businesses)
        }
    }

    private fun Business.setupStatus(): Flow<DashboardSetupStatus> {
        return dashboardSetupDataSource.observeSetupFinished(id)
            .flatMapLatest { isFinished ->
                if (isFinished) flowOf(DashboardSetupStatus.Ready) else stepsStatus()
            }
    }

    private fun Business.stepsStatus(): Flow<DashboardSetupStatus> {
        return combine(
            isAppointmentsPluginEnabled.flow(id),
            getServices.flow(),
            observeNotificationsStep(),
            getBusinessLink.flow(id),
            userProfileCRUD.observe(),
        ) { isEnabled, services, notificationsStep, link, profile ->
            setupRequired(
                isEnabled == true,
                services,
                notificationsStep,
                link,
                profile,
            )
        }.combine(observeDemo()) { setup, demo ->
            setup
                .copy(hasSampleData = demo?.hasSampleData == true)
                .status(name)
        }.onEach {
            if (it == DashboardSetupStatus.Ready) dashboardSetupDataSource.saveSetupFinished(id)
        }
    }

    private fun Business.setupRequired(
        isAppointmentsEnabled: Boolean,
        services: List<Service>,
        notificationsStep: NotificationsStep,
        link: BusinessLink?,
        profile: UserProfile?,
    ): DashboardSetupStatus.SetupRequired {
        return DashboardSetupStatus.SetupRequired(
            businessId = id,
            isAppointmentsEnabled = isDemo || isAppointmentsEnabled,
            hasServices = isDemo || services.isNotEmpty(),
            hasWorkHours = isDemo || isScheduleSet,
            hasBookingLink = isDemo || link != null,
            canEnableAppointments = permissions.business.update,
            canManageServices = permissions.services.view && permissions.services.update,
            canSetWorkHours = permissions.business.update,
            canSetBookingLink = ownerId != null && ownerId == profile?.id,
            missingViewPermissions = missingViewPermissions(),
            notificationsStep = notificationsStep,
            isDemo = isDemo,
            hasSampleData = false,
        )
    }

    private fun DashboardSetupStatus.SetupRequired.status(
        businessName: String,
    ): DashboardSetupStatus {
        return when {
            isComplete() -> DashboardSetupStatus.Ready

            hasStepUserCanComplete() -> this

            else -> DashboardSetupStatus.AwaitingSetup(
                businessId,
                businessName,
                missingViewPermissions,
            )
        }
    }

    private fun Business.missingViewPermissions(): Set<BusinessResource> {
        return buildSet {
            if (!permissions.services.view) add(BusinessResource.SERVICES)
        }
    }

    private fun DashboardSetupStatus.SetupRequired.isComplete(): Boolean {
        return isAppointmentsEnabled &&
            hasServices &&
            hasWorkHours &&
            hasBookingLink &&
            notificationsStep.isAnswered()
    }

    private fun DashboardSetupStatus.SetupRequired.hasStepUserCanComplete(): Boolean {
        val canEnablePlugin = canEnableAppointments && !isAppointmentsEnabled
        val canAddService = canManageServices && !hasServices
        val canSaveWorkHours = canSetWorkHours && !hasWorkHours
        val canChooseLink = canSetBookingLink && !hasBookingLink
        val canAnswerNotifications = !notificationsStep.isAnswered()
        return canEnablePlugin ||
            canAddService ||
            canSaveWorkHours ||
            canChooseLink ||
            canAnswerNotifications
    }
}
