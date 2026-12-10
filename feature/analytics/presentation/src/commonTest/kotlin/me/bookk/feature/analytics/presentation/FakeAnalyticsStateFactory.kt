package me.bookk.feature.analytics.presentation

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import me.bookk.designsystem.test.FakeAppBarState
import me.bookk.designsystem.test.FakeButtonState
import me.bookk.designsystem.test.FakeDateRangePickerState
import me.bookk.designsystem.test.FakeNavigationState
import me.bookk.designsystem.test.FakeNotificationState
import me.bookk.designsystem.test.FakeRadioButtonState
import me.bookk.feature.analytics.presentation.screen.overview.AnalyticsOverviewDestinations
import me.bookk.feature.analytics.presentation.screen.overview.AnalyticsOverviewState
import me.bookk.feature.analytics.presentation.screen.period.AnalyticsPeriodState

internal class FakeAnalyticsStateFactory : AnalyticsStateFactory {
    override fun createAnalyticsOverviewState(): AnalyticsOverviewState {
        return FakeAnalyticsOverviewState()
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
}

internal class FakeAnalyticsOverviewState : AnalyticsOverviewState {
    override val appBar = FakeAppBarState()
    override val period = FakeAnalyticsPeriodState()
    override var title: StringDesc = "".desc()
    override var message: StringDesc = "".desc()
    override val notifications = FakeNotificationState()
    override val navigation = FakeNavigationState<AnalyticsOverviewDestinations>()
}
