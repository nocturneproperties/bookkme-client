package me.bookk.feature.business.presentation

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import me.bookk.designsystem.resources.color.ColorToken
import me.bookk.designsystem.test.FakeAppBarState
import me.bookk.designsystem.test.FakeBusinessMenuState
import me.bookk.designsystem.test.FakeButtonState
import me.bookk.designsystem.test.FakeListState
import me.bookk.designsystem.test.FakeNavigationState
import me.bookk.designsystem.test.FakeNotificationState
import me.bookk.designsystem.test.FakeRefreshState
import me.bookk.designsystem.test.FakeScheduleState
import me.bookk.designsystem.test.FakeSingleSelectFieldState
import me.bookk.designsystem.test.FakeTextFieldState
import me.bookk.designsystem.uistate.simple.Action
import me.bookk.designsystem.uistate.simple.OptionalInfoLine
import me.bookk.feature.business.presentation.screen.analytics.BusinessAnalyticsDestinations
import me.bookk.feature.business.presentation.screen.analytics.BusinessAnalyticsState
import me.bookk.feature.business.presentation.screen.dashboard.DashboardNavigationDestination
import me.bookk.feature.business.presentation.screen.dashboard.state.BusinessDashboardSection
import me.bookk.feature.business.presentation.screen.dashboard.state.BusinessDashboardState
import me.bookk.feature.business.presentation.screen.export.BusinessDataExportDestinations
import me.bookk.feature.business.presentation.screen.export.BusinessDataExportState
import me.bookk.feature.business.presentation.screen.export.UIBusinessExportStatus
import me.bookk.feature.business.presentation.screen.hours.WorkHoursDestinations
import me.bookk.feature.business.presentation.screen.hours.WorkHoursState
import me.bookk.feature.business.presentation.screen.link.BusinessLinkDestinations
import me.bookk.feature.business.presentation.screen.link.BusinessLinkState
import me.bookk.feature.business.presentation.screen.plugins.BusinessPluginListState
import me.bookk.feature.business.presentation.screen.plugins.BusinessPluginState
import me.bookk.feature.business.presentation.screen.plugins.BusinessPluginsDestinations
import me.bookk.feature.business.presentation.screen.settings.state.BusinessSettingsDestination
import me.bookk.feature.business.presentation.screen.settings.state.BusinessSettingsState
import me.bookk.feature.business.presentation.screen.settings.state.CurrencyUI

internal class FakeBusinessStateFactory : BusinessStateFactory {
    var businessSettingsInitData: BusinessSettingsState.InitData? = null

    override fun createBusinessDashboardState(): BusinessDashboardState {
        return FakeBusinessDashboardState()
    }

    override fun createBusinessSettingsState(
        initData: BusinessSettingsState.InitData,
    ): BusinessSettingsState {
        businessSettingsInitData = initData
        return FakeBusinessSettingsState()
    }

    override fun createBusinessPluginListState(): BusinessPluginListState {
        return FakeBusinessPluginListState()
    }

    override fun createBusinessPluginState(): BusinessPluginState {
        return FakeBusinessPluginState()
    }

    override fun createBusinessAnalyticsState(): BusinessAnalyticsState {
        return FakeBusinessAnalyticsState()
    }

    override fun createBusinessDataExportState(): BusinessDataExportState {
        return FakeBusinessDataExportState()
    }

    override fun createBusinessLinkState(): BusinessLinkState {
        return FakeBusinessLinkState()
    }

    override fun createWorkHoursState(): WorkHoursState {
        return FakeWorkHoursState()
    }
}

internal class FakeBusinessAnalyticsState : BusinessAnalyticsState {
    override val appBar = FakeAppBarState()
    override var title: StringDesc = "".desc()
    override var message: StringDesc = "".desc()
    override val notifications = FakeNotificationState()
    override val navigation = FakeNavigationState<BusinessAnalyticsDestinations>()
}

internal class FakeBusinessDashboardState : BusinessDashboardState {
    override val appBar = FakeAppBarState()
    override val sections: MutableList<BusinessDashboardSection> = mutableListOf()
    override val businessMenu = FakeBusinessMenuState()
    override val notifications = FakeNotificationState()
    override val navigation = FakeNavigationState<DashboardNavigationDestination>()

    override fun updateSections(sections: List<BusinessDashboardSection>) {
        this.sections.clear()
        this.sections += sections
    }
}

internal class FakeBusinessPluginListState : BusinessPluginListState {
    override val appBar = FakeAppBarState()
    override val appointmentPlugin = FakeBusinessPluginState()
    override val notifications = FakeNotificationState()
    override val navigation = FakeNavigationState<BusinessPluginsDestinations>()
}

internal class FakeBusinessPluginState : BusinessPluginState {
    override var title: StringDesc = "".desc()
    override var subtitle: StringDesc = "".desc()
    override var isEnabled: Boolean = false
    override var canEnable: Boolean = false
    override var isExpanded: Boolean = false
    override val youCan = FakeListState<OptionalInfoLine>()
    override val clientCan = FakeListState<OptionalInfoLine>()
    override var demo: Action? = null
    override val enable = FakeButtonState()
}

internal class FakeBusinessSettingsState : BusinessSettingsState {
    override val appBar = FakeAppBarState()
    override val photo = FakeButtonState()
    override val name = FakeTextFieldState()
    override val description = FakeTextFieldState()
    override val location = FakeTextFieldState()
    override val address = FakeTextFieldState()
    override val currency = FakeSingleSelectFieldState<CurrencyUI>()
    override val clientDataRetentionMonths = FakeTextFieldState()
    override val phone = FakeTextFieldState()
    override val instagram = FakeTextFieldState()
    override val telegram = FakeTextFieldState()
    override val viber = FakeTextFieldState()
    override val schedule = FakeScheduleState()
    override val testLocation = FakeButtonState()
    override val save = FakeButtonState()
    override val notifications = FakeNotificationState()
    override val navigation = FakeNavigationState<BusinessSettingsDestination>()
}

internal class FakeBusinessDataExportState : BusinessDataExportState {
    override val appBar = FakeAppBarState()
    override var status = UIBusinessExportStatus(
        title = "".desc(),
        message = null,
        footer = null,
        icon = null,
        color = ColorToken.ActionText,
        isInProgress = false,
        showsFile = false,
    )
    override var expiry: StringDesc? = null
    override var requestAvailability: StringDesc? = null
    override var error: StringDesc? = null
    override val request = FakeButtonState()
    override val download = FakeButtonState()
    override val retry = FakeButtonState()
    override val notifications = FakeNotificationState()
    override val navigation = FakeNavigationState<BusinessDataExportDestinations>()
}

internal class FakeBusinessLinkState : BusinessLinkState {
    override val appBar = FakeAppBarState()
    override val name = FakeTextFieldState()
    override var preview: StringDesc = "".desc()
    override var loadError: StringDesc? = null
    override val refresh = FakeRefreshState()
    override val save = FakeButtonState()
    override val share = FakeButtonState()
    override val notifications = FakeNotificationState()
    override val navigation = FakeNavigationState<BusinessLinkDestinations>()
}

internal class FakeWorkHoursState : WorkHoursState {
    override val appBar = FakeAppBarState()
    override var note: StringDesc = "".desc()
    override val schedule = FakeScheduleState()
    override val save = FakeButtonState()
    override val notifications = FakeNotificationState()
    override val navigation = FakeNavigationState<WorkHoursDestinations>()
}
