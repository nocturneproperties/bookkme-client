package me.bookk.feature.analytics.presentation.di

import me.bookk.feature.analytics.presentation.screen.overview.AnalyticsOverviewViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

internal actual fun platformAnalyticsDiModule(): Module = module {
    viewModelOf(::AnalyticsOverviewViewModel)
}
