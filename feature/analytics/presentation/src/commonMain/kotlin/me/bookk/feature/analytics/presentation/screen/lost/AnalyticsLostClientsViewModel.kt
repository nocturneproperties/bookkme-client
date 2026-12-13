package me.bookk.feature.analytics.presentation.screen.lost

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.format
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.android.feature.analytics.resources.AnalyticsRes
import me.bookk.core.coroutine.DispatcherProvider
import me.bookk.core.presentation.ViewModel
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.date.DateLocalizer
import me.bookk.core.presentation.memory.weakVMClosure
import me.bookk.designsystem.uistate.TopBarSize
import me.bookk.designsystem.uistate.simple.EmptyState
import me.bookk.feature.analytics.domain.api.GetAnalyticsLostClientList
import me.bookk.feature.analytics.domain.api.ObserveAnalyticsPeriod
import me.bookk.feature.analytics.domain.api.entity.AnalyticsLostClient
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriod
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriodSelection
import me.bookk.feature.analytics.presentation.AnalyticsStateFactory
import me.bookk.feature.analytics.presentation.screen.clients.AnalyticsClientLink
import me.bookk.feature.analytics.presentation.screen.clients.AnalyticsClientsArgs
import me.bookk.feature.analytics.presentation.screen.clients.AnalyticsClientsRenderer
import me.bookk.feature.analytics.presentation.screen.figures.analyticsBannerError
import me.bookk.feature.analytics.presentation.screen.figures.whileRefreshing
import me.bookk.feature.analytics.presentation.screen.lost.AnalyticsLostClientsDestinations.Back
import me.bookk.feature.analytics.presentation.screen.lost.AnalyticsLostClientsDestinations.Client
import me.bookk.feature.analytics.presentation.screen.period.AnalyticsPeriodLabels
import me.bookk.feature.analytics.presentation.screen.period.AnalyticsRefreshTrigger
import org.koin.core.annotation.InjectedParam

class AnalyticsLostClientsViewModel(
    @InjectedParam private val args: AnalyticsClientsArgs,
    private val observeAnalyticsPeriod: ObserveAnalyticsPeriod,
    private val getAnalyticsLostClientList: GetAnalyticsLostClientList,
    dateLocalizer: DateLocalizer,
    stateFactory: AnalyticsStateFactory,
    vmArgs: VmArgs,
) : ViewModel(vmArgs) {

    val uiState: AnalyticsLostClientsState = stateFactory.createAnalyticsLostClientsState().setup()

    private val renderer = AnalyticsClientsRenderer(dateLocalizer)
    private val periodLabels = AnalyticsPeriodLabels(dateLocalizer)
    private var shownPeriod: AnalyticsPeriod? = null

    init {
        observePeriod()
        observeClients()
    }

    private fun AnalyticsLostClientsState.setup() = apply {
        appBar.size = TopBarSize.LARGE
        appBar.title = AnalyticsRes.strings.analytics_clients_lost_title.desc()
        appBar.onBackClick = weakVMClosure { it.uiState.navigation.push(Back) }
        refresh.onRefresh = weakVMClosure { it.refreshShownPeriod(AnalyticsRefreshTrigger.PULL) }
        clients.isInitialLoading = true
        clients.emptyState = EmptyState(
            image = DesignSystem.images.empty,
            label = AnalyticsRes.strings.analytics_lost_empty.desc(),
        )
    }

    private fun observePeriod() {
        observeAnalyticsPeriod.flow(args.businessId)
            .flowOn(DispatcherProvider.io)
            .safeOnEach { uiState.appBar.subtitle = subtitle(it) }
            .map { it.period }
            .distinctUntilChanged()
            .safeOnEach { refresh(it, AnalyticsRefreshTrigger.OPEN) }
            .observe()
    }

    private fun subtitle(selection: AnalyticsPeriodSelection): StringDesc {
        val period = periodLabels.title(selection.period, selection.today)
        val employeeName = args.employeeName ?: return period
        return AnalyticsRes.strings.analytics_name_and_period.format(employeeName, period)
    }

    private fun observeClients() {
        getAnalyticsLostClientList.flow(args.businessId, args.employeeId)
            .flowOn(DispatcherProvider.io)
            .safeOnEach { show(it) }
            .onError { uiState.notifications.add(it.notification()) }
            .observe()
    }

    private fun show(clients: List<AnalyticsLostClient>) {
        val onClientClick = weakVMClosure { vm, link: AnalyticsClientLink ->
            vm.uiState.navigation.push(Client(link.id, link.name))
        }
        uiState.clients.replace(clients.map { renderer.lostClientRow(it, onClientClick) })
        uiState.clients.isInitialLoading = false
    }

    private fun refreshShownPeriod(trigger: AnalyticsRefreshTrigger) {
        shownPeriod?.let { refresh(it, trigger) }
    }

    private fun refresh(period: AnalyticsPeriod, trigger: AnalyticsRefreshTrigger) {
        shownPeriod = period
        launch(
            key = REFRESH_KEY,
            launchIn = DispatcherProvider.io,
            onStart = {
                uiState.clients.bannerError = uiState.clients.bannerError.whileRefreshing(trigger)
                uiState.refresh.isRefreshing = trigger == AnalyticsRefreshTrigger.PULL
            },
            call = {
                getAnalyticsLostClientList.refresh(
                    args.businessId,
                    args.employeeId,
                    period,
                    trigger.isForced,
                )
            },
            onComplete = {
                uiState.clients.bannerError = null
            },
            onError = {
                uiState.clients.bannerError = it.analyticsBannerError(
                    onRetryClick = weakVMClosure { vm ->
                        vm.refreshShownPeriod(AnalyticsRefreshTrigger.RETRY)
                    },
                )
            },
            onTerminate = {
                uiState.refresh.isRefreshing = false
            },
        )
    }

    private companion object {
        const val REFRESH_KEY = "refresh"
    }
}
