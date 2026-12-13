package me.bookk.feature.analytics.presentation.screen.overview

import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.desc.image.ImageDesc
import dev.icerock.moko.resources.format
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import me.bookk.android.feature.analytics.resources.AnalyticsRes
import me.bookk.core.coroutine.DispatcherProvider
import me.bookk.core.presentation.ViewModel
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.date.DateLocalizer
import me.bookk.core.presentation.memory.weakVMClosure
import me.bookk.designsystem.resources.icon.refresh
import me.bookk.designsystem.uistate.TopBarSize
import me.bookk.designsystem.uistate.action
import me.bookk.designsystem.uistate.startLoading
import me.bookk.designsystem.uistate.stopLoading
import me.bookk.feature.analytics.domain.api.GetAnalyticsOverview
import me.bookk.feature.analytics.domain.api.ObserveAnalyticsPeriod
import me.bookk.feature.analytics.domain.api.SelectAnalyticsPeriod
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientsOverview
import me.bookk.feature.analytics.domain.api.entity.AnalyticsOverview
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriod
import me.bookk.feature.analytics.domain.api.entity.AnalyticsTeamReport
import me.bookk.feature.analytics.presentation.AnalyticsDestinations
import me.bookk.feature.analytics.presentation.AnalyticsStateFactory
import me.bookk.feature.analytics.presentation.screen.figures.AnalyticsFiguresRenderer
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsClientsSummary
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsFootnote
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsResolve
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsSection
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsTeamSummary
import me.bookk.feature.analytics.presentation.screen.figures.analyticsBannerError
import me.bookk.feature.analytics.presentation.screen.figures.analyticsLoading
import me.bookk.feature.analytics.presentation.screen.figures.whileRefreshing
import me.bookk.feature.analytics.presentation.screen.figures.zeroed
import me.bookk.feature.analytics.presentation.screen.overview.AnalyticsOverviewDestinations.Back
import me.bookk.feature.analytics.presentation.screen.overview.AnalyticsOverviewDestinations.Clients
import me.bookk.feature.analytics.presentation.screen.overview.AnalyticsOverviewDestinations.Team
import me.bookk.feature.analytics.presentation.screen.overview.AnalyticsOverviewDestinations.UnresolvedAppointments
import me.bookk.feature.analytics.presentation.screen.period.AnalyticsPeriodControl
import me.bookk.feature.analytics.presentation.screen.period.AnalyticsRefreshTrigger
import org.koin.core.annotation.InjectedParam
import kotlin.uuid.Uuid

class AnalyticsOverviewViewModel(
    @InjectedParam private val businessId: Uuid,
    private val observeAnalyticsPeriod: ObserveAnalyticsPeriod,
    private val selectAnalyticsPeriod: SelectAnalyticsPeriod,
    private val getAnalyticsOverview: GetAnalyticsOverview,
    dateLocalizer: DateLocalizer,
    stateFactory: AnalyticsStateFactory,
    vmArgs: VmArgs,
) : ViewModel(vmArgs) {

    val uiState: AnalyticsOverviewState = stateFactory.createAnalyticsOverviewState().setup()

    private val renderer = AnalyticsFiguresRenderer(dateLocalizer)
    private val isRefreshing = MutableStateFlow(false)

    private val refreshAction = uiState.appBar.action(
        contentDescription = AnalyticsRes.strings.analytics_refresh.desc(),
        icon = ImageDesc.refresh,
        onClick = weakVMClosure { it.refreshShownPeriod(AnalyticsRefreshTrigger.ACTION) },
    )

    private val periodControl = AnalyticsPeriodControl(
        state = uiState.period,
        dateLocalizer = dateLocalizer,
        onPeriodPicked = weakVMClosure { vm, period: AnalyticsPeriod -> vm.selectPeriod(period) },
    )

    init {
        uiState.appBar.actions.replace(listOf(refreshAction))
        refreshAction.isVisible = false
        observePeriod()
        observeOverview()
    }

    private fun AnalyticsOverviewState.setup() = apply {
        appBar.size = TopBarSize.SMALL
        appBar.title = AnalyticsRes.strings.analytics_title.desc()
        appBar.onBackClick = weakVMClosure { it.uiState.navigation.push(Back) }
        refresh.onRefresh = weakVMClosure { it.refreshShownPeriod(AnalyticsRefreshTrigger.PULL) }
        sections.isInitialLoading = true
    }

    private fun observePeriod() {
        observeAnalyticsPeriod.flow(businessId)
            .flowOn(DispatcherProvider.io)
            .safeOnEach { periodControl.render(it) }
            .map { it.period }
            .distinctUntilChanged()
            .safeOnEach { showPeriod(it) }
            .observe()
    }

    private fun showPeriod(period: AnalyticsPeriod) {
        uiState.sections.bannerError = null
        refresh(period, AnalyticsRefreshTrigger.OPEN)
    }

    private fun refresh(period: AnalyticsPeriod, trigger: AnalyticsRefreshTrigger) {
        launch(
            key = REFRESH_KEY,
            launchIn = DispatcherProvider.io,
            onStart = {
                isRefreshing.value = true
                uiState.sections.bannerError = uiState.sections.bannerError.whileRefreshing(trigger)
                uiState.refresh.isRefreshing = trigger == AnalyticsRefreshTrigger.PULL
                if (trigger == AnalyticsRefreshTrigger.ACTION) refreshAction.startLoading()
            },
            call = { getAnalyticsOverview.refresh(businessId, period, trigger.isForced) },
            onComplete = {
                uiState.sections.bannerError = null
            },
            onError = {
                uiState.sections.bannerError = it.analyticsBannerError(
                    onRetryClick = weakVMClosure { vm ->
                        vm.refreshShownPeriod(AnalyticsRefreshTrigger.RETRY)
                    },
                )
                uiState.sections.isInitialLoading = false
            },
            onTerminate = {
                isRefreshing.value = false
                uiState.refresh.isRefreshing = false
                refreshAction.stopLoading()
            },
        )
    }

    private fun refreshShownPeriod(trigger: AnalyticsRefreshTrigger) {
        periodControl.period?.let { refresh(it, trigger) }
    }

    private fun observeOverview() {
        getAnalyticsOverview.flow(businessId)
            .combine(isRefreshing, ::Pair)
            .flowOn(DispatcherProvider.io)
            .safeOnEach { (overview, isRefreshing) -> show(overview, isRefreshing) }
            .onError { uiState.notifications.add(it.notification()) }
            .observe()
    }

    private suspend fun show(overview: AnalyticsOverview, isRefreshing: Boolean) {
        val figures = withContext(DispatcherProvider.default) { overviewFigures(overview) }
        val isLoading = !overview.isSynced && isRefreshing
        uiState.sections.replace(figures.sections)
        uiState.sections.isInitialLoading =
            figures.isWaiting && uiState.sections.bannerError == null
        uiState.period.loading = analyticsLoading(isLoading)
        refreshAction.isVisible = figures.isRefreshable && !isLoading
    }

    private fun overviewFigures(overview: AnalyticsOverview): OverviewFigures {
        val report = overview.report
        val figures = report.figures?.let { if (report.isSynced) it else it.zeroed() }
        val revenue = figures?.let { renderer.revenue(it) }
        return OverviewFigures(
            isRefreshable = report.isRefreshable,
            isWaiting = figures == null && !report.isSynced,
            sections = listOfNotNull(
                figures?.let { renderer.headlines(it, team = null) },
                revenue,
                figures?.let { renderer.outcomes(it.current, resolve(it.current.unresolved)) },
                figures?.let { renderer.online(it) },
                teamSummary(overview.team),
                clientsSummary(overview.clients),
                figures?.let { renderer.services(it, isEmployee = false) },
                revenue?.let {
                    UIAnalyticsFootnote(AnalyticsRes.strings.analytics_revenue_footnote.desc())
                },
            ),
        )
    }

    private fun resolve(unresolved: Int): UIAnalyticsResolve {
        return UIAnalyticsResolve(
            text = AnalyticsRes.strings.analytics_resolve.format(unresolved),
            isVisible = unresolved > 0,
            onClick = weakVMClosure { vm ->
                vm.periodControl.period?.let {
                    vm.uiState.navigation.push(
                        UnresolvedAppointments(vm.businessId, it.start, it.end),
                    )
                }
            },
        )
    }

    private fun teamSummary(report: AnalyticsTeamReport?): UIAnalyticsTeamSummary? {
        return report?.team
            ?.let { if (report.isSynced) it else it.zeroed() }
            ?.let { team ->
                renderer.teamSummary(
                    team,
                    weakVMClosure { vm -> vm.uiState.navigation.push(Team(vm.businessId)) },
                )
            }
    }

    private fun clientsSummary(clients: AnalyticsClientsOverview): UIAnalyticsClientsSummary {
        val shown = if (clients.isSynced) clients else clients.zeroed()
        return renderer.clientsSummary(
            shown.figures,
            shown.newClients,
            isEmployee = false,
            onClick = weakVMClosure { vm ->
                vm.uiState.navigation.push(
                    Clients(AnalyticsDestinations.Clients(vm.businessId, null, null)),
                )
            },
        )
    }

    private fun selectPeriod(period: AnalyticsPeriod) {
        launch(
            key = SELECT_PERIOD_KEY,
            launchIn = DispatcherProvider.io,
            call = { selectAnalyticsPeriod(businessId, period) },
            onError = { uiState.notifications.add(it.notification()) },
        )
    }

    private class OverviewFigures(
        val isRefreshable: Boolean,
        val isWaiting: Boolean,
        val sections: List<UIAnalyticsSection>,
    )

    private companion object {
        const val SELECT_PERIOD_KEY = "select_period"
        const val REFRESH_KEY = "refresh"
    }
}
