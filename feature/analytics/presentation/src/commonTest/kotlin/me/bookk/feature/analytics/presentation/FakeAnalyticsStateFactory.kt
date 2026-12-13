package me.bookk.feature.analytics.presentation

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import me.bookk.designsystem.test.FakeAppBarState
import me.bookk.designsystem.test.FakeButtonState
import me.bookk.designsystem.test.FakeDateRangePickerState
import me.bookk.designsystem.test.FakeListState
import me.bookk.designsystem.test.FakeNavigationState
import me.bookk.designsystem.test.FakeNotificationState
import me.bookk.designsystem.test.FakeRadioButtonState
import me.bookk.designsystem.test.FakeRefreshState
import me.bookk.feature.analytics.presentation.screen.clients.AnalyticsClientsDestinations
import me.bookk.feature.analytics.presentation.screen.clients.AnalyticsClientsState
import me.bookk.feature.analytics.presentation.screen.employee.AnalyticsEmployeeDestinations
import me.bookk.feature.analytics.presentation.screen.employee.AnalyticsEmployeeState
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsClientRow
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsSection
import me.bookk.feature.analytics.presentation.screen.lost.AnalyticsLostClientsDestinations
import me.bookk.feature.analytics.presentation.screen.lost.AnalyticsLostClientsState
import me.bookk.feature.analytics.presentation.screen.overview.AnalyticsOverviewDestinations
import me.bookk.feature.analytics.presentation.screen.overview.AnalyticsOverviewState
import me.bookk.feature.analytics.presentation.screen.period.AnalyticsPeriodState
import me.bookk.feature.analytics.presentation.screen.team.AnalyticsTeamDestinations
import me.bookk.feature.analytics.presentation.screen.team.AnalyticsTeamState

internal class FakeAnalyticsStateFactory : AnalyticsStateFactory {
    override fun createAnalyticsOverviewState(): AnalyticsOverviewState {
        return FakeAnalyticsOverviewState()
    }

    override fun createAnalyticsTeamState(): AnalyticsTeamState {
        return FakeAnalyticsTeamState()
    }

    override fun createAnalyticsEmployeeState(): AnalyticsEmployeeState {
        return FakeAnalyticsEmployeeState()
    }

    override fun createAnalyticsClientsState(): AnalyticsClientsState {
        return FakeAnalyticsClientsState()
    }

    override fun createAnalyticsLostClientsState(): AnalyticsLostClientsState {
        return FakeAnalyticsLostClientsState()
    }
}

internal class FakeAnalyticsPeriodState : AnalyticsPeriodState {
    override var label: StringDesc = "".desc()
    override val week = FakeRadioButtonState()
    override val month = FakeRadioButtonState()
    override val custom = FakeRadioButtonState()
    override val previous = FakeButtonState()
    override val next = FakeButtonState()
    override var title: StringDesc = "".desc()
    override var kind: StringDesc = "".desc()
    override var comparedWith: StringDesc = "".desc()
    override val customRange = FakeDateRangePickerState()
    override var loading: StringDesc? = null
}

internal class FakeAnalyticsOverviewState : AnalyticsOverviewState {
    override val appBar = FakeAppBarState()
    override val period = FakeAnalyticsPeriodState()
    override val refresh = FakeRefreshState()
    override val sections = FakeListState<UIAnalyticsSection>()
    override val notifications = FakeNotificationState()
    override val navigation = FakeNavigationState<AnalyticsOverviewDestinations>()
}

internal class FakeAnalyticsTeamState : AnalyticsTeamState {
    override val appBar = FakeAppBarState()
    override val period = FakeAnalyticsPeriodState()
    override val refresh = FakeRefreshState()
    override val sections = FakeListState<UIAnalyticsSection>()
    override val notifications = FakeNotificationState()
    override val navigation = FakeNavigationState<AnalyticsTeamDestinations>()
}

internal class FakeAnalyticsEmployeeState : AnalyticsEmployeeState {
    override val appBar = FakeAppBarState()
    override val period = FakeAnalyticsPeriodState()
    override val refresh = FakeRefreshState()
    override val sections = FakeListState<UIAnalyticsSection>()
    override val notifications = FakeNotificationState()
    override val navigation = FakeNavigationState<AnalyticsEmployeeDestinations>()
}

internal class FakeAnalyticsClientsState : AnalyticsClientsState {
    override val appBar = FakeAppBarState()
    override val period = FakeAnalyticsPeriodState()
    override val refresh = FakeRefreshState()
    override val sections = FakeListState<UIAnalyticsSection>()
    override val notifications = FakeNotificationState()
    override val navigation = FakeNavigationState<AnalyticsClientsDestinations>()
}

internal class FakeAnalyticsLostClientsState : AnalyticsLostClientsState {
    override val appBar = FakeAppBarState()
    override val refresh = FakeRefreshState()
    override val clients = FakeListState<UIAnalyticsClientRow>()
    override val notifications = FakeNotificationState()
    override val navigation = FakeNavigationState<AnalyticsLostClientsDestinations>()
}
