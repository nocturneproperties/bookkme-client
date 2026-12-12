package me.bookk.feature.analytics.presentation.screen.team

import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.format
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import me.bookk.android.feature.analytics.resources.AnalyticsRes
import me.bookk.core.coroutine.DispatcherProvider
import me.bookk.core.presentation.ViewModel
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.date.DateLocalizer
import me.bookk.core.presentation.memory.weakVMClosure
import me.bookk.designsystem.uistate.TopBarSize
import me.bookk.feature.analytics.domain.api.GetAnalyticsTeam
import me.bookk.feature.analytics.domain.api.ObserveAnalyticsPeriod
import me.bookk.feature.analytics.domain.api.SelectAnalyticsPeriod
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriod
import me.bookk.feature.analytics.domain.api.entity.AnalyticsTeam
import me.bookk.feature.analytics.domain.api.entity.AnalyticsTeamMember
import me.bookk.feature.analytics.domain.api.entity.AnalyticsTeamReport
import me.bookk.feature.analytics.presentation.AnalyticsDestinations
import me.bookk.feature.analytics.presentation.AnalyticsStateFactory
import me.bookk.feature.analytics.presentation.screen.figures.AnalyticsFormat
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsFootnote
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsSection
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsSegment
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsStat
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsTeamMember
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsTeamTotal
import me.bookk.feature.analytics.presentation.screen.figures.analyticsBannerError
import me.bookk.feature.analytics.presentation.screen.figures.analyticsLoading
import me.bookk.feature.analytics.presentation.screen.figures.color
import me.bookk.feature.analytics.presentation.screen.figures.fullName
import me.bookk.feature.analytics.presentation.screen.figures.revenueSharePercents
import me.bookk.feature.analytics.presentation.screen.figures.whileRefreshing
import me.bookk.feature.analytics.presentation.screen.figures.zeroed
import me.bookk.feature.analytics.presentation.screen.period.AnalyticsPeriodControl
import me.bookk.feature.analytics.presentation.screen.period.AnalyticsRefreshTrigger
import me.bookk.feature.analytics.presentation.screen.team.AnalyticsTeamDestinations.Back
import me.bookk.feature.analytics.presentation.screen.team.AnalyticsTeamDestinations.Employee
import org.koin.core.annotation.InjectedParam
import kotlin.uuid.Uuid

class AnalyticsTeamViewModel(
    @InjectedParam private val businessId: Uuid,
    private val observeAnalyticsPeriod: ObserveAnalyticsPeriod,
    private val selectAnalyticsPeriod: SelectAnalyticsPeriod,
    private val getAnalyticsTeam: GetAnalyticsTeam,
    dateLocalizer: DateLocalizer,
    stateFactory: AnalyticsStateFactory,
    vmArgs: VmArgs,
) : ViewModel(vmArgs) {

    val uiState: AnalyticsTeamState = stateFactory.createAnalyticsTeamState().setup()

    private val isRefreshing = MutableStateFlow(false)

    private val periodControl = AnalyticsPeriodControl(
        state = uiState.period,
        dateLocalizer = dateLocalizer,
        onPeriodPicked = weakVMClosure { vm, period: AnalyticsPeriod -> vm.selectPeriod(period) },
    )

    init {
        observePeriod()
        refreshPeriods()
        observeTeam()
    }

    private fun AnalyticsTeamState.setup() = apply {
        appBar.size = TopBarSize.LARGE
        appBar.title = AnalyticsRes.strings.analytics_team_title.desc()
        appBar.onBackClick = weakVMClosure { it.uiState.navigation.push(Back) }
        refresh.onRefresh = weakVMClosure { it.refreshShownPeriod(AnalyticsRefreshTrigger.PULL) }
        sections.isInitialLoading = true
    }

    private fun observePeriod() {
        observeAnalyticsPeriod.flow(businessId)
            .flowOn(DispatcherProvider.io)
            .safeOnEach { periodControl.render(it) }
            .observe()
    }

    private fun periods(): Flow<AnalyticsPeriod> {
        return observeAnalyticsPeriod.flow(businessId)
            .map { it.period }
            .distinctUntilChanged()
    }

    private fun refreshPeriods() {
        periods()
            .flowOn(DispatcherProvider.io)
            .safeOnEach { refresh(it, AnalyticsRefreshTrigger.OPEN) }
            .observe()
    }

    private fun observeTeam() {
        periods()
            .flatMapLatest { getAnalyticsTeam.flow(businessId, it) }
            .combine(isRefreshing, ::Pair)
            .flowOn(DispatcherProvider.io)
            .safeOnEach { (report, isRefreshing) -> show(report, isRefreshing) }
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
            call = { getAnalyticsTeam.refresh(businessId, period, trigger.isForced) },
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

    private fun teamFigures(report: AnalyticsTeamReport): TeamFigures {
        val team = report.team?.let { if (report.isSynced) it else it.zeroed() }
        return TeamFigures(
            isWaiting = team == null && !report.isSynced,
            sections = team?.takeIf { it.members.isNotEmpty() }?.let { sections(it) }.orEmpty(),
        )
    }

    private fun sections(team: AnalyticsTeam): List<UIAnalyticsSection> {
        val total = UIAnalyticsTeamTotal(
            title = AnalyticsRes.strings.analytics_team_revenue_title.desc(),
            value = AnalyticsFormat.money(team.total.earned),
            segments = segments(team),
            segmentsDescription = AnalyticsRes.strings.analytics_team_share_description.desc(),
        )
        return buildList {
            add(total)
            val shares = team.revenueSharePercents()
            addAll(team.members.map { member(it, shares.getValue(it.employee.id)) })
            add(UIAnalyticsFootnote(AnalyticsRes.strings.analytics_team_footnote.desc()))
        }
    }

    private suspend fun show(report: AnalyticsTeamReport, isRefreshing: Boolean) {
        val figures = withContext(DispatcherProvider.default) { teamFigures(report) }
        uiState.sections.replace(figures.sections)
        uiState.sections.isInitialLoading =
            figures.isWaiting && uiState.sections.bannerError == null
        uiState.period.loading = analyticsLoading(!report.isSynced && isRefreshing)
    }

    private fun segments(team: AnalyticsTeam): List<UIAnalyticsSegment> {
        return team.members
            .filter { it.current.earned.value > 0 }
            .map {
                UIAnalyticsSegment(
                    it.employee.id.toString(),
                    it.current.earned.value.toFloat(),
                    it.employee.color,
                )
            }
    }

    private fun member(member: AnalyticsTeamMember, sharePercent: Int): UIAnalyticsTeamMember {
        val employee = member.employee
        val current = member.current
        return UIAnalyticsTeamMember(
            id = employee.id.toString(),
            name = employee.fullName,
            label = employee.label,
            revenue = AnalyticsFormat.money(current.earned),
            share = AnalyticsRes.strings.analytics_share_of_revenue.format(
                AnalyticsFormat.wholePercent(sharePercent),
            ),
            color = employee.color,
            stats = listOf(
                UIAnalyticsStat(
                    "occupancy",
                    AnalyticsFormat.percentOrMissing(current.occupancy),
                    AnalyticsRes.strings.analytics_stat_occupied.desc(),
                ),
                UIAnalyticsStat(
                    "completed",
                    current.completed.toString().desc(),
                    AnalyticsRes.strings.analytics_stat_completed.desc(),
                ),
                UIAnalyticsStat(
                    "no_show",
                    AnalyticsFormat.percentOrMissing(current.noShowRate),
                    AnalyticsRes.strings.analytics_stat_no_shows.desc(),
                ),
            ),
            onClick = weakVMClosure { vm -> vm.openEmployee(member) },
        )
    }

    private fun openEmployee(member: AnalyticsTeamMember) {
        val employee = member.employee
        val destination = AnalyticsDestinations.Employee(
            businessId = businessId,
            employeeId = employee.id,
            name = employee.fullName,
            label = employee.label,
        )
        uiState.navigation.push(Employee(destination))
    }

    private fun selectPeriod(period: AnalyticsPeriod) {
        launch(
            key = SELECT_PERIOD_KEY,
            launchIn = DispatcherProvider.io,
            call = { selectAnalyticsPeriod(businessId, period) },
            onError = { uiState.notifications.add(it.notification()) },
        )
    }

    private class TeamFigures(
        val isWaiting: Boolean,
        val sections: List<UIAnalyticsSection>,
    )

    private companion object {
        const val SELECT_PERIOD_KEY = "select_period"
        const val REFRESH_KEY = "refresh"
    }
}
