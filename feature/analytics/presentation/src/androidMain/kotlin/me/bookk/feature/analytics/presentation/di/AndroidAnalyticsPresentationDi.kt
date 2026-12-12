package me.bookk.feature.analytics.presentation.di

import me.bookk.feature.analytics.presentation.screen.clients.AnalyticsClientsViewModel
import me.bookk.feature.analytics.presentation.screen.employee.AnalyticsEmployeeViewModel
import me.bookk.feature.analytics.presentation.screen.lost.AnalyticsLostClientsViewModel
import me.bookk.feature.analytics.presentation.screen.overview.AnalyticsOverviewViewModel
import me.bookk.feature.analytics.presentation.screen.team.AnalyticsTeamViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

internal actual fun platformAnalyticsDiModule(): Module = module {
    viewModelOf(::AnalyticsOverviewViewModel)
    viewModelOf(::AnalyticsTeamViewModel)
    viewModelOf(::AnalyticsEmployeeViewModel)
    viewModelOf(::AnalyticsClientsViewModel)
    viewModelOf(::AnalyticsLostClientsViewModel)
}
