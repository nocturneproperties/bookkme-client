package me.bookk.feature.business.presentation

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.desc.image.ImageDesc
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
import me.bookk.designsystem.uistate.UIDemoNotice
import me.bookk.designsystem.uistate.simple.BannerErrorState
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
import me.bookk.feature.business.presentation.screen.plugins.PluginFeature
import me.bookk.feature.business.presentation.screen.settings.state.BusinessSettingsDestination
import me.bookk.feature.business.presentation.screen.settings.state.BusinessSettingsState
import me.bookk.feature.business.presentation.screen.settings.state.CurrencyUI

internal class FakeBusinessStateFactory : BusinessStateFactory {
    override fun createBusinessDashboardState(): BusinessDashboardState {
        return FakeBusinessDashboardState()
    }

    override fun createBusinessSettingsState(): BusinessSettingsState {
        return FakeBusinessSettingsState()
    }

    override fun createBusinessPluginListState(): BusinessPluginListState {
        return FakeBusinessPluginListState()
    }

    override fun createBusinessPluginState(): BusinessPluginState {
        return FakeBusinessPluginState()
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
    override var bannerError: BannerErrorState? = null
    override val navigation = FakeNavigationState<BusinessPluginsDestinations>()
}

internal class FakeBusinessPluginState : BusinessPluginState {
    override var title: StringDesc = "".desc()
    override var subtitle: StringDesc = "".desc()
    override var isEnabled: Boolean = false
    override var canEnable: Boolean = false
    override var isExpanded: Boolean = false
    override val features = FakeListState<PluginFeature>()
    override var whatsIncluded: StringDesc = "".desc()
    override var onClick: (() -> Unit)? = null
    override var isEnableSectionVisible: Boolean = false
    override var permissionHint: StringDesc? = null
    override val enable = FakeButtonState()
}

internal class FakeBusinessSettingsState : BusinessSettingsState {
    override val appBar = FakeAppBarState()
    override var logo: ImageDesc? = null
    override var logoInitials: String = ""
    override var logoHint: StringDesc = "".desc()
    override val changeLogo = FakeButtonState()
    override var isLogoPickerVisible: Boolean = false
    override var onLogoPicked: (String) -> Unit = {}
    override val name = FakeTextFieldState()
    override val description = FakeTextFieldState()
    override val address = FakeTextFieldState()
    override val location = FakeTextFieldState()
    override val testLocation = FakeButtonState()
    override val phone = FakeTextFieldState()
    override val telegram = FakeTextFieldState()
    override val instagram = FakeTextFieldState()
    override val viber = FakeTextFieldState()
    override val schedule = FakeScheduleState()
    override val currency = FakeSingleSelectFieldState<CurrencyUI>()
    override val clientDataRetentionMonths = FakeTextFieldState()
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
    override var demoNotice: UIDemoNotice? = null
    override val keepDemoButton = FakeButtonState()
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
    override val share = FakeButtonState()
    override val notifications = FakeNotificationState()
    override val navigation = FakeNavigationState<BusinessLinkDestinations>()
}

internal class FakeWorkHoursState : WorkHoursState {
    override val appBar = FakeAppBarState()
    override var note: StringDesc = "".desc()
    override val schedule = FakeScheduleState()
    override val notifications = FakeNotificationState()
    override val navigation = FakeNavigationState<WorkHoursDestinations>()
}
