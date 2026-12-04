package me.bookk.feature.business.presentation.di

import me.bookk.core.UsedInSwift
import me.bookk.feature.business.presentation.screen.analytics.BusinessAnalyticsViewModel
import me.bookk.feature.business.presentation.screen.dashboard.BusinessDashboardViewModel
import me.bookk.feature.business.presentation.screen.export.BusinessDataExportViewModel
import me.bookk.feature.business.presentation.screen.hours.WorkHoursViewModel
import me.bookk.feature.business.presentation.screen.link.BusinessLinkViewModel
import me.bookk.feature.business.presentation.screen.plugins.BusinessPluginsViewModel
import me.bookk.feature.business.presentation.screen.settings.BusinessSettingsViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.core.parameter.parametersOf
import org.koin.dsl.module
import org.koin.mp.KoinPlatform
import kotlin.uuid.Uuid

internal actual fun platformBusinessDiModule(): Module = module {
    factoryOf(::BusinessDashboardViewModel)
    factoryOf(::BusinessPluginsViewModel)
    factoryOf(::BusinessSettingsViewModel)
    factoryOf(::BusinessAnalyticsViewModel)
    factoryOf(::BusinessDataExportViewModel)
    factoryOf(::BusinessLinkViewModel)
    factoryOf(::WorkHoursViewModel)
}

@UsedInSwift
fun businessDashboardVM(): BusinessDashboardViewModel = KoinPlatform.getKoin().get()

@UsedInSwift
fun businessSettingsVM(): BusinessSettingsViewModel = KoinPlatform.getKoin().get()

@UsedInSwift
fun businessAnalyticsVM(): BusinessAnalyticsViewModel = KoinPlatform.getKoin().get()

@UsedInSwift
fun businessPluginsVM(id: Uuid, closesWhenEnabled: Boolean): BusinessPluginsViewModel =
    KoinPlatform.getKoin().get(parameters = { parametersOf(id, closesWhenEnabled) })

@UsedInSwift
fun businessDataExportVM(id: Uuid): BusinessDataExportViewModel =
    KoinPlatform.getKoin().get(parameters = { parametersOf(id) })

@UsedInSwift
fun businessLinkVM(id: Uuid, closesWhenSaved: Boolean): BusinessLinkViewModel =
    KoinPlatform.getKoin().get(parameters = { parametersOf(id, closesWhenSaved) })

@UsedInSwift
fun workHoursVM(): WorkHoursViewModel = KoinPlatform.getKoin().get()
