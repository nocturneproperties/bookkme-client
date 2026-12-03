package me.bookk.feature.business.domain.impl.business

import me.bookk.core.coroutine.runSuspendCatching
import me.bookk.feature.business.domain.api.business.RefreshDashboardSetupStatus
import me.bookk.feature.business.domain.api.plugin.IsAppointmentsPluginEnabled
import me.bookk.feature.clients.domain.api.GetClientsList
import me.bookk.feature.clients.domain.api.entity.ClientsQuery
import me.bookk.feature.services.domain.api.group.GetServiceGroups
import me.bookk.feature.services.domain.api.service.GetServices
import me.bookk.feature.settings.domain.api.GetNotificationSettings
import kotlin.uuid.Uuid

internal class RefreshDashboardSetupStatusImpl(
    private val isAppointmentsPluginEnabled: IsAppointmentsPluginEnabled,
    private val getServiceGroups: GetServiceGroups,
    private val getServices: GetServices,
    private val getClientsList: GetClientsList,
    private val getNotificationSettings: GetNotificationSettings,
) : RefreshDashboardSetupStatus {

    override suspend fun invoke(businessId: Uuid) {
        val failure = listOf(
            runSuspendCatching { isAppointmentsPluginEnabled.refresh(businessId) },
            runSuspendCatching { getServiceGroups.refresh(businessId) },
            runSuspendCatching { getServices.refresh(businessId) },
            runSuspendCatching { getClientsList.refresh(ClientsQuery(businessId)) },
            runSuspendCatching { getNotificationSettings.refresh() },
        ).firstNotNullOfOrNull { it.exceptionOrNull() }
        failure?.let { throw it }
    }
}
