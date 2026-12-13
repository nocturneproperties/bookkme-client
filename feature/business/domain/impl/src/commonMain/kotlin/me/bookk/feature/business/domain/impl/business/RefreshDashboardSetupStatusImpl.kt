package me.bookk.feature.business.domain.impl.business

import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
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
        val failure = refreshAll(businessId).firstNotNullOfOrNull { it.exceptionOrNull() }
        failure?.let { throw it }
    }

    private suspend fun refreshAll(businessId: Uuid): List<Result<Any>> = coroutineScope {
        listOf(
            async { runSuspendCatching { isAppointmentsPluginEnabled.refresh(businessId) } },
            async { runSuspendCatching { getServices.refresh(businessId) } },
            async { runSuspendCatching { getNotificationSettings.refresh() } },
            async { runSuspendCatching { getBusinessLink.refresh(businessId) } },
        ).awaitAll()
    }
}
