package me.bookk.feature.analytics.presentation.screen.employee

import dev.icerock.moko.resources.desc.desc
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import me.bookk.core.coroutine.DispatcherProvider
import me.bookk.core.presentation.ViewModel
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.date.DateLocalizer
import me.bookk.core.presentation.memory.weakVMClosure
import me.bookk.designsystem.uistate.TopBarSize
import me.bookk.feature.analytics.domain.api.GetAnalyticsReport
import me.bookk.feature.analytics.domain.api.GetAnalyticsTeam
import me.bookk.feature.analytics.domain.api.ObserveAnalyticsPeriod
import me.bookk.feature.analytics.domain.api.SelectAnalyticsPeriod
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriod
import me.bookk.feature.analytics.domain.api.entity.AnalyticsReport
import me.bookk.feature.analytics.domain.api.entity.AnalyticsScope
import me.bookk.feature.analytics.domain.api.entity.AnalyticsTeamReport
import me.bookk.feature.analytics.presentation.AnalyticsStateFactory
import me.bookk.feature.analytics.presentation.screen.employee.AnalyticsEmployeeDestinations.Back
import me.bookk.feature.analytics.presentation.screen.figures.AnalyticsFiguresRenderer
import me.bookk.feature.analytics.presentation.screen.figures.AnalyticsTeamContext
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsSection
import me.bookk.feature.analytics.presentation.screen.figures.analyticsBannerError
import me.bookk.feature.analytics.presentation.screen.figures.analyticsLoading
import me.bookk.feature.analytics.presentation.screen.figures.whileRefreshing
import me.bookk.feature.analytics.presentation.screen.figures.zeroed
import me.bookk.feature.analytics.presentation.screen.period.AnalyticsPeriodControl
import me.bookk.feature.analytics.presentation.screen.period.AnalyticsRefreshTrigger
import org.koin.core.annotation.InjectedParam

class AnalyticsEmployeeViewModel(
    @InjectedParam private val args: AnalyticsEmployeeArgs,
    private val observeAnalyticsPeriod: ObserveAnalyticsPeriod,
    private val selectAnalyticsPeriod: SelectAnalyticsPeriod,
    private val getAnalyticsReport: GetAnalyticsReport,
    private val getAnalyticsTeam: GetAnalyticsTeam,
    dateLocalizer: DateLocalizer,
    stateFactory: AnalyticsStateFactory,
    vmArgs: VmArgs,
) : ViewModel(vmArgs) {

    val uiState: AnalyticsEmployeeState = stateFactory.createAnalyticsEmployeeState().setup()

    private val renderer = AnalyticsFiguresRenderer(dateLocalizer)
    private val scope = AnalyticsScope.Employee(args.employeeId)
    private val isRefreshing = MutableStateFlow(false)

    private val periodControl = AnalyticsPeriodControl(
        state = uiState.period,
        dateLocalizer = dateLocalizer,
        onPeriodPicked = weakVMClosure { vm, period: AnalyticsPeriod -> vm.selectPeriod(period) },
    )

    init {
        observePeriod()
        refreshPeriods()
        observeFigures()
    }

    private fun AnalyticsEmployeeState.setup() = apply {
        appBar.size = TopBarSize.LARGE
        appBar.title = args.name.desc()
        appBar.subtitle = args.label?.desc()
        appBar.onBackClick = weakVMClosure { it.uiState.navigation.push(Back) }
        refresh.onRefresh = weakVMClosure { it.refreshShownPeriod(AnalyticsRefreshTrigger.PULL) }
        sections.isInitialLoading = true
    }

    private fun periods(): Flow<AnalyticsPeriod> {
        return observeAnalyticsPeriod.flow(args.businessId)
            .map { it.period }
            .distinctUntilChanged()
    }

    private fun observePeriod() {
        observeAnalyticsPeriod.flow(args.businessId)
            .flowOn(DispatcherProvider.io)
            .safeOnEach { periodControl.render(it) }
            .observe()
    }

    private fun refreshPeriods() {
        periods()
            .flowOn(DispatcherProvider.io)
            .safeOnEach { refresh(it, AnalyticsRefreshTrigger.OPEN) }
            .observe()
    }

    private fun observeFigures() {
        periods()
            .flatMapLatest { period ->
                combine(
                    getAnalyticsReport.flow(args.businessId, period, scope),
                    getAnalyticsTeam.flow(args.businessId, period),
                ) { report, team -> EmployeeReports(report, team) }
            }
            .combine(isRefreshing, ::Pair)
            .flowOn(DispatcherProvider.io)
            .safeOnEach { (reports, isRefreshing) -> show(reports, isRefreshing) }
            .onError { uiState.notifications.add(it.notification()) }
            .observe()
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
            },
            call = { getAnalyticsReport.refresh(args.businessId, period, trigger.isForced) },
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
            },
        )
    }

    private fun employeeFigures(
        report: AnalyticsReport,
        teamReport: AnalyticsTeamReport,
    ): EmployeeFigures {
        val figures = report.figures?.let { if (report.isSynced) it else it.zeroed() }
        val team = teamReport.team
            ?.let { if (teamReport.isSynced) it else it.zeroed() }
            ?.let { AnalyticsTeamContext.of(it, args.employeeId) }
        return EmployeeFigures(
            isWaiting = figures == null && !report.isSynced,
            sections = figures?.let {
                listOfNotNull(
                    renderer.headlines(it, team),
                    renderer.revenue(it),
                    renderer.workingTime(it),
                    renderer.outcomes(it.current, resolve = null),
                    renderer.services(it, isEmployee = true),
                )
            }.orEmpty(),
        )
    }

    private suspend fun show(reports: EmployeeReports, isRefreshing: Boolean) {
        val figures = withContext(DispatcherProvider.default) {
            employeeFigures(reports.report, reports.team)
        }
        uiState.sections.replace(figures.sections)
        uiState.sections.isInitialLoading =
            figures.isWaiting && uiState.sections.bannerError == null
        uiState.period.loading = analyticsLoading(!reports.isSynced && isRefreshing)
    }

    private fun selectPeriod(period: AnalyticsPeriod) {
        launch(
            key = SELECT_PERIOD_KEY,
            launchIn = DispatcherProvider.io,
            call = { selectAnalyticsPeriod(args.businessId, period) },
            onError = { uiState.notifications.add(it.notification()) },
        )
    }

    private class EmployeeReports(
        val report: AnalyticsReport,
        val team: AnalyticsTeamReport,
    ) {
        val isSynced: Boolean = report.isSynced && team.isSynced
    }

    private class EmployeeFigures(
        val isWaiting: Boolean,
        val sections: List<UIAnalyticsSection>,
    )

    private companion object {
        const val SELECT_PERIOD_KEY = "select_period"
        const val REFRESH_KEY = "refresh"
    }
}
