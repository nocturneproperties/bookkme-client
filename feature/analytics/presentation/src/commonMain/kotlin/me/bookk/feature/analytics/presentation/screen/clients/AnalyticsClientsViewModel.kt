package me.bookk.feature.analytics.presentation.screen.clients

import dev.icerock.moko.resources.desc.desc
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
import me.bookk.designsystem.uistate.TopBarSize
import me.bookk.feature.analytics.domain.api.GetAnalyticsClientDetails
import me.bookk.feature.analytics.domain.api.ObserveAnalyticsPeriod
import me.bookk.feature.analytics.domain.api.SelectAnalyticsPeriod
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientCounts
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientDetails
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriod
import me.bookk.feature.analytics.presentation.AnalyticsDestinations
import me.bookk.feature.analytics.presentation.AnalyticsStateFactory
import me.bookk.feature.analytics.presentation.screen.clients.AnalyticsClientsDestinations.Back
import me.bookk.feature.analytics.presentation.screen.clients.AnalyticsClientsDestinations.Client
import me.bookk.feature.analytics.presentation.screen.clients.AnalyticsClientsDestinations.LostClients
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsSection
import me.bookk.feature.analytics.presentation.screen.figures.analyticsBannerError
import me.bookk.feature.analytics.presentation.screen.figures.analyticsLoading
import me.bookk.feature.analytics.presentation.screen.figures.whileRefreshing
import me.bookk.feature.analytics.presentation.screen.figures.zeroed
import me.bookk.feature.analytics.presentation.screen.period.AnalyticsPeriodControl
import me.bookk.feature.analytics.presentation.screen.period.AnalyticsRefreshTrigger
import org.koin.core.annotation.InjectedParam

class AnalyticsClientsViewModel(
    @InjectedParam private val args: AnalyticsClientsArgs,
    private val observeAnalyticsPeriod: ObserveAnalyticsPeriod,
    private val selectAnalyticsPeriod: SelectAnalyticsPeriod,
    private val getAnalyticsClientDetails: GetAnalyticsClientDetails,
    dateLocalizer: DateLocalizer,
    stateFactory: AnalyticsStateFactory,
    vmArgs: VmArgs,
) : ViewModel(vmArgs) {

    val uiState: AnalyticsClientsState = stateFactory.createAnalyticsClientsState().setup()

    private val renderer = AnalyticsClientsRenderer(dateLocalizer)
    private val activityRenderer = AnalyticsActivityRenderer(dateLocalizer)
    private val isRefreshing = MutableStateFlow(false)

    private val periodControl = AnalyticsPeriodControl(
        state = uiState.period,
        dateLocalizer = dateLocalizer,
        onPeriodPicked = weakVMClosure { vm, period: AnalyticsPeriod -> vm.selectPeriod(period) },
    )

    init {
        observePeriod()
        observeDetails()
    }

    private fun AnalyticsClientsState.setup() = apply {
        appBar.size = TopBarSize.LARGE
        appBar.title = AnalyticsRes.strings.analytics_clients_title.desc()
        appBar.subtitle = args.employeeName?.desc()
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

    private fun observeDetails() {
        getAnalyticsClientDetails.flow(args.businessId, args.employeeId)
            .combine(isRefreshing, ::Pair)
            .flowOn(DispatcherProvider.io)
            .safeOnEach { (details, isRefreshing) -> show(details, isRefreshing) }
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
            call = {
                getAnalyticsClientDetails.refresh(
                    args.businessId,
                    args.employeeId,
                    period,
                    trigger.isForced,
                )
            },
            onComplete = {
                uiState.sections.bannerError = null
            },
            onError = {
                uiState.sections.bannerError = it.analyticsBannerError(
                    onRetryClick = weakVMClosure { vm ->
                        vm.refreshShownPeriod(AnalyticsRefreshTrigger.RETRY)
                    },
                )
            },
            onTerminate = {
                isRefreshing.value = false
                uiState.refresh.isRefreshing = false
            },
        )
    }

    private suspend fun show(details: AnalyticsClientDetails, isRefreshing: Boolean) {
        val sections = withContext(DispatcherProvider.default) { sections(details) }
        uiState.sections.replace(sections)
        uiState.sections.isInitialLoading = false
        uiState.period.loading = analyticsLoading(!details.isSynced && isRefreshing)
    }

    private fun sections(details: AnalyticsClientDetails): List<UIAnalyticsSection> {
        val shown = if (details.isSynced) details else details.zeroed()
        val counts = shown.businessCounts
        val figures = shown.report.figures
        val onClientClick =
            weakVMClosure { vm, link: AnalyticsClientLink ->
                vm.uiState.navigation.push(Client(link.id, link.name))
            }
        return listOfNotNull(
            renderer.headlines(shown),
            counts?.let { renderer.newClients(shown, it) },
            renderer.comingBack(shown.figures.current),
            renderer.lostClients(
                shown,
                onClientClick = onClientClick,
                onSeeAllClick = weakVMClosure { vm ->
                    vm.uiState.navigation.push(
                        LostClients(
                            AnalyticsDestinations.LostClients(
                                vm.args.businessId,
                                vm.args.employeeId,
                                vm.args.employeeName,
                            ),
                        ),
                    )
                },
            ),
            counts?.let { renderer.accounts(shown.figures.current, it) },
            renderer.topClients(shown.topClients, onClientClick),
            renderer.repeatedNoShows(shown.repeatedNoShows, onClientClick),
            figures?.let { activityRenderer.heatmap(it) },
            figures?.let { activityRenderer.leadTime(it) },
        )
    }

    private fun AnalyticsClientDetails.zeroed(): AnalyticsClientDetails {
        return copy(
            report = report.copy(figures = report.figures?.zeroed()),
            figures = figures.zeroed(),
            newClients = 0,
            previousNewClients = 0,
            businessCounts = businessCounts?.let { NO_COUNTS },
            lostClients = emptyList(),
            topClients = emptyList(),
            repeatedNoShows = emptyList(),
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

    private companion object {
        const val SELECT_PERIOD_KEY = "select_period"
        const val REFRESH_KEY = "refresh"
        val NO_COUNTS = AnalyticsClientCounts(
            newOnline = 0,
            newByTeam = 0,
            withAccount = 0,
            withoutAccount = 0,
        )
    }
}
