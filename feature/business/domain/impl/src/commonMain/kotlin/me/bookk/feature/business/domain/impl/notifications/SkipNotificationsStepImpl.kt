package me.bookk.feature.business.domain.impl.notifications

import me.bookk.feature.business.domain.api.notifications.SkipNotificationsStep
import me.bookk.feature.business.domain.datasource.DashboardSetupDataSource

internal class SkipNotificationsStepImpl(
    private val dashboardSetupDataSource: DashboardSetupDataSource,
) : SkipNotificationsStep {

    override suspend fun invoke() {
        dashboardSetupDataSource.saveNotificationsStepSkipped()
    }
}
