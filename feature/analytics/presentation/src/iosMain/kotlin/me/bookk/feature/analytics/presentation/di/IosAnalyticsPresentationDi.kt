package me.bookk.feature.analytics.presentation.di

import me.bookk.core.UsedInSwift
import me.bookk.feature.analytics.presentation.screen.overview.AnalyticsOverviewViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.core.parameter.parametersOf
import org.koin.dsl.module
import org.koin.mp.KoinPlatform
import kotlin.uuid.Uuid

internal actual fun platformAnalyticsDiModule(): Module = module {
    factoryOf(::AnalyticsOverviewViewModel)
}

@UsedInSwift
fun analyticsOverviewVM(businessId: Uuid): AnalyticsOverviewViewModel {
    return KoinPlatform.getKoin().get(parameters = { parametersOf(businessId) })
}
