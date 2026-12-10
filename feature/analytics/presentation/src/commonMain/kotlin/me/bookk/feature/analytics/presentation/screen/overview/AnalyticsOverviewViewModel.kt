package me.bookk.feature.analytics.presentation.screen.overview

import dev.icerock.moko.resources.desc.desc
import kotlinx.coroutines.flow.flowOn
import me.bookk.android.feature.analytics.resources.AnalyticsRes
import me.bookk.core.coroutine.DispatcherProvider
import me.bookk.core.presentation.ViewModel
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.date.DateLocalizer
import me.bookk.core.presentation.memory.weakVMClosure
import me.bookk.designsystem.uistate.TopBarSize
import me.bookk.feature.analytics.domain.api.ObserveAnalyticsPeriod
import me.bookk.feature.analytics.domain.api.SelectAnalyticsPeriod
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriod
import me.bookk.feature.analytics.presentation.AnalyticsStateFactory
import me.bookk.feature.analytics.presentation.screen.overview.AnalyticsOverviewDestinations.Back
import me.bookk.feature.analytics.presentation.screen.period.AnalyticsPeriodControl
import org.koin.core.annotation.InjectedParam
import kotlin.uuid.Uuid

class AnalyticsOverviewViewModel(
    @InjectedParam private val businessId: Uuid,
    private val observeAnalyticsPeriod: ObserveAnalyticsPeriod,
    private val selectAnalyticsPeriod: SelectAnalyticsPeriod,
    dateLocalizer: DateLocalizer,
    stateFactory: AnalyticsStateFactory,
    vmArgs: VmArgs,
) : ViewModel(vmArgs) {

    val uiState: AnalyticsOverviewState = stateFactory.createAnalyticsOverviewState().setup()

    private val periodControl = AnalyticsPeriodControl(
        state = uiState.period,
        dateLocalizer = dateLocalizer,
        onPeriodPicked = weakVMClosure { vm, period: AnalyticsPeriod -> vm.selectPeriod(period) },
    )

    init {
        observePeriod()
    }

    private fun AnalyticsOverviewState.setup() = apply {
        appBar.size = TopBarSize.SMALL
        appBar.title = AnalyticsRes.strings.analytics_title.desc()
        appBar.onBackClick = weakVMClosure { it.uiState.navigation.push(Back) }
        title = AnalyticsRes.strings.analytics_coming_soon_title.desc()
        message = AnalyticsRes.strings.analytics_coming_soon_message.desc()
    }

    private fun observePeriod() {
        observeAnalyticsPeriod.flow(businessId)
            .flowOn(DispatcherProvider.io)
            .safeOnEach { periodControl.render(it) }
            .observe()
    }

    private fun selectPeriod(period: AnalyticsPeriod) {
        launch(
            key = SELECT_PERIOD_KEY,
            launchIn = DispatcherProvider.io,
            call = { selectAnalyticsPeriod(businessId, period) },
            onError = { uiState.notifications.add(it.notification()) },
        )
    }

    private companion object {
        const val SELECT_PERIOD_KEY = "select_period"
    }
}
