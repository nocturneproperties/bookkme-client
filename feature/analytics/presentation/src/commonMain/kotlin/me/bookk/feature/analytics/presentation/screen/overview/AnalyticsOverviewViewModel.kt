package me.bookk.feature.analytics.presentation.screen.overview

import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.desc.image.ImageDesc
import dev.icerock.moko.resources.format
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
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
import me.bookk.feature.analytics.domain.api.GetAnalyticsReport
import me.bookk.feature.analytics.domain.api.GetAnalyticsTeam
import me.bookk.feature.analytics.domain.api.GetAnalyticsViewer
import me.bookk.feature.analytics.domain.api.ObserveAnalyticsPeriod
import me.bookk.feature.analytics.domain.api.SelectAnalyticsPeriod
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriod
import me.bookk.feature.analytics.domain.api.entity.AnalyticsReport
import me.bookk.feature.analytics.domain.api.entity.AnalyticsTeamReport
import me.bookk.feature.analytics.domain.api.entity.AnalyticsViewer
import me.bookk.feature.analytics.presentation.AnalyticsStateFactory
import me.bookk.feature.analytics.presentation.screen.figures.AnalyticsFiguresRenderer
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsFootnote
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsResolve
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsSection
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsTeamSummary
import me.bookk.feature.analytics.presentation.screen.figures.analyticsBannerError
import me.bookk.feature.analytics.presentation.screen.figures.analyticsLoading
import me.bookk.feature.analytics.presentation.screen.figures.whileRefreshing
import me.bookk.feature.analytics.presentation.screen.figures.zeroed
import me.bookk.feature.analytics.presentation.screen.overview.AnalyticsOverviewDestinations.Back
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
    private val getAnalyticsViewer: GetAnalyticsViewer,
    private val getAnalyticsReport: GetAnalyticsReport,
    private val getAnalyticsTeam: GetAnalyticsTeam,
    dateLocalizer: DateLocalizer,
    stateFactory: AnalyticsStateFactory,
    vmArgs: VmArgs,
) : ViewModel(vmArgs) {

    val uiState: AnalyticsOverviewState = stateFactory.createAnalyticsOverviewState().setup()

    private val renderer = AnalyticsFiguresRenderer(dateLocalizer)
    private val viewer = MutableStateFlow<AnalyticsViewer?>(null)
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
        loadViewer()
        observePeriod()
        refreshPeriods()
        observeFigures()
    }

    private fun AnalyticsOverviewState.setup() = apply {
        appBar.size = TopBarSize.SMALL
        appBar.title = AnalyticsRes.strings.analytics_title.desc()
        appBar.onBackClick = weakVMClosure { it.uiState.navigation.push(Back) }
        refresh.onRefresh = weakVMClosure { it.refreshShownPeriod(AnalyticsRefreshTrigger.PULL) }
        sections.isInitialLoading = true
    }

    private fun loadViewer() {
        launch(
            launchIn = DispatcherProvider.io,
            call = { getAnalyticsViewer(businessId) },
            onComplete = { viewer.value = it },
            onError = { uiState.notifications.add(it.notification()) },
        )
    }

    private fun periods(): Flow<AnalyticsPeriod> {
        return observeAnalyticsPeriod.flow(businessId)
            .map { it.period }
            .distinctUntilChanged()
    }

    private fun observePeriod() {
        observeAnalyticsPeriod.flow(businessId)
            .flowOn(DispatcherProvider.io)
            .safeOnEach { periodControl.render(it) }
            .observe()
    }

    private fun refreshPeriods() {
        periods()
            .flowOn(DispatcherProvider.io)
            .safeOnEach { showPeriod(it) }
            .observe()
    }

    private fun observeFigures() {
        combine(periods(), viewer.filterNotNull()) { period, viewer -> period to viewer }
            .flatMapLatest { (period, viewer) -> reports(period, viewer) }
            .combine(isRefreshing, ::Pair)
            .flowOn(DispatcherProvider.io)
            .safeOnEach { (reports, isRefreshing) -> show(reports, isRefreshing) }
            .onError { uiState.notifications.add(it.notification()) }
            .observe()
    }

    private fun reports(period: AnalyticsPeriod, viewer: AnalyticsViewer): Flow<OverviewReports> {
        return combine(
            getAnalyticsReport.flow(businessId, period, viewer.scope),
            teamReports(period, viewer),
        ) { report, team -> OverviewReports(report, team) }
    }

    private fun teamReports(
        period: AnalyticsPeriod,
        viewer: AnalyticsViewer,
    ): Flow<AnalyticsTeamReport?> {
        if (!viewer.isOwner) return flowOf(null)
        return getAnalyticsTeam.flow(businessId, period)
    }

    private fun showPeriod(period: AnalyticsPeriod) {
        uiState.sections.bannerError = null
        refresh(period, AnalyticsRefreshTrigger.OPEN)
    }

    private fun refreshShownPeriod(trigger: AnalyticsRefreshTrigger) {
        periodControl.period?.let { refresh(it, trigger) }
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
            call = { getAnalyticsReport.refresh(businessId, period, trigger.isForced) },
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

    private fun overviewFigures(reports: OverviewReports): OverviewFigures {
        val report = reports.report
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
                teamSummary(reports.team),
                figures?.let { renderer.services(it, isEmployee = false) },
                revenue?.let {
                    UIAnalyticsFootnote(AnalyticsRes.strings.analytics_revenue_footnote.desc())
                },
            ),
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

    private suspend fun show(reports: OverviewReports, isRefreshing: Boolean) {
        val figures = withContext(DispatcherProvider.default) { overviewFigures(reports) }
        val isLoading = !reports.isSynced && isRefreshing
        uiState.sections.replace(figures.sections)
        uiState.sections.isInitialLoading =
            figures.isWaiting && uiState.sections.bannerError == null
        uiState.period.loading = analyticsLoading(isLoading)
        refreshAction.isVisible = figures.isRefreshable && !isLoading
    }

    private fun selectPeriod(period: AnalyticsPeriod) {
        launch(
            key = SELECT_PERIOD_KEY,
            launchIn = DispatcherProvider.io,
            call = { selectAnalyticsPeriod(businessId, period) },
            onError = { uiState.notifications.add(it.notification()) },
        )
    }

    private class OverviewReports(
        val report: AnalyticsReport,
        val team: AnalyticsTeamReport?,
    ) {
        val isSynced: Boolean = report.isSynced && team?.isSynced != false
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
