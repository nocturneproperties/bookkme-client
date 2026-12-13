package me.bookk.feature.business.domain.impl.business

import kotlinx.coroutines.flow.first
import me.bookk.core.domain.fetch.DataFetchAction
import me.bookk.feature.business.domain.api.business.ObserveDashboardBusinessChanges
import me.bookk.feature.business.domain.api.business.RefreshBusinessInfo
import me.bookk.feature.business.domain.api.business.RefreshDashboardSetupStatus

internal class DashboardSetupDataFetch(
    private val refreshBusinessInfo: RefreshBusinessInfo,
    private val observeDashboardBusinessChanges: ObserveDashboardBusinessChanges,
    private val refreshDashboardSetupStatus: RefreshDashboardSetupStatus,
) : DataFetchAction {

    override suspend fun doOnDataFetch(isSignIn: Boolean) {
        refreshBusinessInfo(applyDashboardIdFromRemote = isSignIn)
        val business = observeDashboardBusinessChanges().first() ?: return
        refreshDashboardSetupStatus(business.id)
    }
}
