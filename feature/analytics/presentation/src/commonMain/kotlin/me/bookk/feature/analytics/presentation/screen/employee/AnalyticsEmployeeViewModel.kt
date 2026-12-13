package me.bookk.feature.analytics.presentation.screen.employee

import dev.icerock.moko.resources.desc.desc
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import me.bookk.core.coroutine.DispatcherProvider
import me.bookk.core.presentation.ViewModel
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.date.DateLocalizer
import me.bookk.core.presentation.memory.weakVMClosure
import me.bookk.designsystem.uistate.TopBarSize
import me.bookk.feature.analytics.domain.api.GetAnalyticsEmployee
import me.bookk.feature.analytics.domain.api.ObserveAnalyticsPeriod
import me.bookk.feature.analytics.domain.api.SelectAnalyticsPeriod
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientsOverview
import me.bookk.feature.analytics.domain.api.entity.AnalyticsEmployeeOverview
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriod
import me.bookk.feature.analytics.domain.api.entity.AnalyticsTeamReport
import me.bookk.feature.analytics.presentation.AnalyticsDestinations
import me.bookk.feature.analytics.presentation.AnalyticsStateFactory
import me.bookk.feature.analytics.presentation.screen.employee.AnalyticsEmployeeDestinations.Back
import me.bookk.feature.analytics.presentation.screen.employee.AnalyticsEmployeeDestinations.Clients
import me.bookk.feature.analytics.presentation.screen.figures.AnalyticsFiguresRenderer
import me.bookk.feature.analytics.presentation.screen.figures.AnalyticsTeamContext
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsClientsSummary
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
    private val getAnalyticsEmployee: GetAnalyticsEmployee,
    dateLocalizer: DateLocalizer,
    stateFactory: AnalyticsStateFactory,
    vmArgs: VmArgs,
) : ViewModel(vmArgs) {

    val uiState: AnalyticsEmployeeState = stateFactory.createAnalyticsEmployeeState().setup()

    private val renderer = AnalyticsFiguresRenderer(dateLocalizer)
    private val isRefreshing = MutableStateFlow(false)

    private val periodControl = AnalyticsPeriodControl(
        state = uiState.period,
        dateLocalizer = dateLocalizer,
        onPeriodPicked = weakVMClosure { vm, period: AnalyticsPeriod -> vm.selectPeriod(period) },
    )

    init {
        observePeriod()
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

    private fun observePeriod() {
        observeAnalyticsPeriod.flow(args.businessId)
            .flowOn(DispatcherProvider.io)
            .safeOnEach { periodControl.render(it) }
            .map { it.period }
            .distinctUntilChanged()
            .safeOnEach { refresh(it, AnalyticsRefreshTrigger.OPEN) }
            .observe()
    }

    private fun observeFigures() {
        getAnalyticsEmployee.flow(args.businessId, args.employeeId)
            .combine(isRefreshing, ::Pair)
            .flowOn(DispatcherProvider.io)
            .safeOnEach { (overview, isRefreshing) -> show(overview, isRefreshing) }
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
            call = { getAnalyticsEmployee.refresh(args.businessId, period, trigger.isForced) },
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

    private suspend fun show(overview: AnalyticsEmployeeOverview, isRefreshing: Boolean) {
        val figures = withContext(DispatcherProvider.default) { employeeFigures(overview) }
        uiState.sections.replace(figures.sections)
        uiState.sections.isInitialLoading =
            figures.isWaiting && uiState.sections.bannerError == null
        uiState.period.loading = analyticsLoading(!overview.isSynced && isRefreshing)
    }

    private fun employeeFigures(overview: AnalyticsEmployeeOverview): EmployeeFigures {
        val report = overview.report
        val figures = report.figures?.let { if (report.isSynced) it else it.zeroed() }
        val team = teamContext(overview.team)
        return EmployeeFigures(
            isWaiting = figures == null && !report.isSynced,
            sections = figures?.let {
                listOfNotNull(
                    renderer.headlines(it, team),
                    renderer.revenue(it),
                    renderer.workingTime(it),
                    renderer.outcomes(it.current, resolve = null),
                    renderer.services(it, isEmployee = true),
                    clientsSummary(overview.clients),
                )
            }.orEmpty(),
        )
    }

    private fun teamContext(report: AnalyticsTeamReport): AnalyticsTeamContext? {
        return report.team
            ?.let { if (report.isSynced) it else it.zeroed() }
            ?.let { AnalyticsTeamContext.of(it, args.employeeId) }
    }

    private fun clientsSummary(clients: AnalyticsClientsOverview): UIAnalyticsClientsSummary {
        val shown = if (clients.isSynced) clients else clients.zeroed()
        return renderer.clientsSummary(
            shown.figures,
            shown.newClients,
            isEmployee = true,
            onClick = weakVMClosure { vm ->
                vm.uiState.navigation.push(
                    Clients(
                        AnalyticsDestinations.Clients(
                            vm.args.businessId,
                            vm.args.employeeId,
                            vm.args.name,
                        ),
                    ),
                )
            },
        )
    }

    private fun selectPeriod(period: AnalyticsPeriod) {
        launch(
            key = SELECT_PERIOD_KEY,
            launchIn = DispatcherProvider.io,
            call = { selectAnalyticsPeriod(args.businessId, period) },
            onError = { uiState.notifications.add(it.notification()) },
        )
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
