package me.bookk.feature.business.domain.impl.business

import me.bookk.core.coroutine.runSuspendCatching
import me.bookk.feature.business.domain.api.business.RefreshDashboardSetupStatus
import me.bookk.feature.business.domain.api.link.GetBusinessLink
import me.bookk.feature.business.domain.api.plugin.IsAppointmentsPluginEnabled
import me.bookk.feature.services.domain.api.service.GetServices
import me.bookk.feature.settings.domain.api.GetNotificationSettings
import kotlin.uuid.Uuid

internal class RefreshDashboardSetupStatusImpl(
    private val isAppointmentsPluginEnabled: IsAppointmentsPluginEnabled,
    private val getServices: GetServices,
    private val getNotificationSettings: GetNotificationSettings,
    private val getBusinessLink: GetBusinessLink,
) : RefreshDashboardSetupStatus {

    override suspend fun invoke(businessId: Uuid) {
        val failure = listOf(
            runSuspendCatching { isAppointmentsPluginEnabled.refresh(businessId) },
            runSuspendCatching { getServices.refresh(businessId) },
            runSuspendCatching { getNotificationSettings.refresh() },
            runSuspendCatching { getBusinessLink.refresh(businessId) },
        ).firstNotNullOfOrNull { it.exceptionOrNull() }
        failure?.let { throw it }
    }
}
