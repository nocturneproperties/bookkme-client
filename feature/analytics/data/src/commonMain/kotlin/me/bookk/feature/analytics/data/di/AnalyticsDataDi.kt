package me.bookk.feature.analytics.data.di

import me.bookk.core.domain.logout.LogOutAction
import me.bookk.feature.analytics.data.datasource.CommonAnalyticsClientCountsDataSource
import me.bookk.feature.analytics.data.datasource.CommonAnalyticsClientNameDataSource
import me.bookk.feature.analytics.data.datasource.CommonAnalyticsDayDataSource
import me.bookk.feature.analytics.data.datasource.CommonAnalyticsVisitDataSource
import me.bookk.feature.analytics.data.datasource.InMemoryAnalyticsPeriodDataSource
import me.bookk.feature.analytics.domain.datasource.AnalyticsClientCountsDataSource
import me.bookk.feature.analytics.domain.datasource.AnalyticsClientNameDataSource
import me.bookk.feature.analytics.domain.datasource.AnalyticsDayDataSource
import me.bookk.feature.analytics.domain.datasource.AnalyticsPeriodDataSource
import me.bookk.feature.analytics.domain.datasource.AnalyticsVisitDataSource
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.binds
import org.koin.dsl.module

fun analyticsDataModule(): Module {
    return module {
        singleOf(::InMemoryAnalyticsPeriodDataSource) binds
            arrayOf(AnalyticsPeriodDataSource::class, LogOutAction::class)
        singleOf(::CommonAnalyticsDayDataSource) binds
            arrayOf(AnalyticsDayDataSource::class, LogOutAction::class)
        singleOf(::CommonAnalyticsVisitDataSource) binds
            arrayOf(AnalyticsVisitDataSource::class, LogOutAction::class)
        singleOf(::CommonAnalyticsClientNameDataSource) binds
            arrayOf(AnalyticsClientNameDataSource::class, LogOutAction::class)
        singleOf(::CommonAnalyticsClientCountsDataSource) binds
            arrayOf(AnalyticsClientCountsDataSource::class, LogOutAction::class)
    }
}
