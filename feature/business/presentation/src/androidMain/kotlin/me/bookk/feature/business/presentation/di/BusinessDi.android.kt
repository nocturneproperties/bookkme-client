package me.bookk.feature.business.presentation.di

import me.bookk.feature.business.presentation.screen.analytics.BusinessAnalyticsViewModel
import me.bookk.feature.business.presentation.screen.dashboard.BusinessDashboardViewModel
import me.bookk.feature.business.presentation.screen.export.BusinessDataExportViewModel
import me.bookk.feature.business.presentation.screen.hours.WorkHoursViewModel
import me.bookk.feature.business.presentation.screen.link.BusinessLinkViewModel
import me.bookk.feature.business.presentation.screen.plugins.BusinessPluginsViewModel
import me.bookk.feature.business.presentation.screen.settings.BusinessSettingsViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

internal actual fun platformBusinessDiModule(): Module = module {
    viewModelOf(::BusinessDashboardViewModel)
    viewModelOf(::BusinessPluginsViewModel)
    viewModelOf(::BusinessSettingsViewModel)
    viewModelOf(::BusinessAnalyticsViewModel)
    viewModelOf(::BusinessDataExportViewModel)
    viewModelOf(::BusinessLinkViewModel)
    viewModelOf(::WorkHoursViewModel)
}
