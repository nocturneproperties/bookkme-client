package me.bookk.di.feature

import me.bookk.feature.analytics.data.di.analyticsDataModule
import me.bookk.feature.analytics.domain.impl.di.analyticsDomainModule
import me.bookk.feature.analytics.presentation.di.analyticsPresentationModule
import org.koin.dsl.module

internal fun analyticsDiModule() = module {
    includes(
        analyticsPresentationModule(),
        analyticsDomainModule(),
        analyticsDataModule(),
    )
}
