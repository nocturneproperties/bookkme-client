package me.bookk.feature.business.presentation.factory

import me.bookk.feature.business.presentation.BusinessStateFactory
import me.bookk.feature.business.presentation.screen.analytics.AndroidBusinessAnalyticsState
import me.bookk.feature.business.presentation.screen.analytics.BusinessAnalyticsState
import me.bookk.feature.business.presentation.screen.dashboard.AndroidDashboardState
import me.bookk.feature.business.presentation.screen.dashboard.state.BusinessDashboardState
import me.bookk.feature.business.presentation.screen.export.AndroidBusinessDataExportState
import me.bookk.feature.business.presentation.screen.export.BusinessDataExportState
import me.bookk.feature.business.presentation.screen.hours.AndroidWorkHoursState
import me.bookk.feature.business.presentation.screen.hours.WorkHoursState
import me.bookk.feature.business.presentation.screen.link.AndroidBusinessLinkState
import me.bookk.feature.business.presentation.screen.link.BusinessLinkState
import me.bookk.feature.business.presentation.screen.plugins.AndroidBusinessPluginListState
import me.bookk.feature.business.presentation.screen.plugins.AndroidBusinessPluginState
import me.bookk.feature.business.presentation.screen.plugins.BusinessPluginListState
import me.bookk.feature.business.presentation.screen.plugins.BusinessPluginState
import me.bookk.feature.business.presentation.screen.settings.AndroidBusinessSettingsState
import me.bookk.feature.business.presentation.screen.settings.state.BusinessSettingsState

class AndroidBusinessStateFactory : BusinessStateFactory {
    override fun createBusinessDashboardState(): BusinessDashboardState {
        return AndroidDashboardState()
    }

    override fun createBusinessSettingsState(
        initData: BusinessSettingsState.InitData,
    ): BusinessSettingsState {
        return AndroidBusinessSettingsState(initData)
    }

    override fun createBusinessPluginListState(): BusinessPluginListState {
        return AndroidBusinessPluginListState()
    }

    override fun createBusinessPluginState(): BusinessPluginState {
        return AndroidBusinessPluginState()
    }

    override fun createBusinessAnalyticsState(): BusinessAnalyticsState {
        return AndroidBusinessAnalyticsState()
    }

    override fun createBusinessDataExportState(): BusinessDataExportState {
        return AndroidBusinessDataExportState()
    }

    override fun createBusinessLinkState(): BusinessLinkState {
        return AndroidBusinessLinkState()
    }

    override fun createWorkHoursState(): WorkHoursState {
        return AndroidWorkHoursState()
    }
}
