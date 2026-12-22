package me.bookk.feature.business.domain.impl.business

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import me.bookk.core.coroutine.runSuspendCatching
import me.bookk.feature.business.domain.api.business.AwaitDemoBusiness
import me.bookk.feature.business.domain.api.business.ObserveDashboardBusinessChanges
import me.bookk.feature.business.domain.api.business.RefreshBusinessInfo
import me.bookk.feature.business.domain.api.plugin.IsAppointmentsPluginEnabled
import kotlin.time.Duration.Companion.seconds

internal class AwaitDemoBusinessImpl(
    private val refreshBusinessInfo: RefreshBusinessInfo,
    private val observeDashboardBusinessChanges: ObserveDashboardBusinessChanges,
    private val isAppointmentsPluginEnabled: IsAppointmentsPluginEnabled,
) : AwaitDemoBusiness {

    override suspend fun invoke(hasSampleData: Boolean) {
        withTimeoutOrNull(MAX_WAIT) {
            while (!hasArrived(hasSampleData)) {
                delay(REFRESH_INTERVAL)
            }
        }
    }

    private suspend fun hasArrived(hasSampleData: Boolean): Boolean {
        runSuspendCatching { refreshBusinessInfo(applyDashboardIdFromRemote = true) }
        val business = observeDashboardBusinessChanges().first() ?: return false
        return !hasSampleData || isAppointmentsPluginEnabled.flow(business.id).first() == true
    }

    private companion object {
        val MAX_WAIT = 10.seconds
        val REFRESH_INTERVAL = 1.seconds
    }
}
