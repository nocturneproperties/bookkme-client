package me.bookk.feature.analytics.domain.impl.di

import me.bookk.feature.analytics.domain.api.GetAnalyticsClientCounts
import me.bookk.feature.analytics.domain.api.GetAnalyticsClientDetails
import me.bookk.feature.analytics.domain.api.GetAnalyticsClients
import me.bookk.feature.analytics.domain.api.GetAnalyticsDays
import me.bookk.feature.analytics.domain.api.GetAnalyticsEmployee
import me.bookk.feature.analytics.domain.api.GetAnalyticsLostClientList
import me.bookk.feature.analytics.domain.api.GetAnalyticsLostClients
import me.bookk.feature.analytics.domain.api.GetAnalyticsOverview
import me.bookk.feature.analytics.domain.api.GetAnalyticsReport
import me.bookk.feature.analytics.domain.api.GetAnalyticsTeam
import me.bookk.feature.analytics.domain.api.GetAnalyticsViewer
import me.bookk.feature.analytics.domain.api.GetAnalyticsVisits
import me.bookk.feature.analytics.domain.api.ObserveAnalyticsPeriod
import me.bookk.feature.analytics.domain.api.SelectAnalyticsPeriod
import me.bookk.feature.analytics.domain.impl.AnalyticsClientNames
import me.bookk.feature.analytics.domain.impl.GetAnalyticsClientCountsImpl
import me.bookk.feature.analytics.domain.impl.GetAnalyticsClientDetailsImpl
import me.bookk.feature.analytics.domain.impl.GetAnalyticsClientsImpl
import me.bookk.feature.analytics.domain.impl.GetAnalyticsDaysImpl
import me.bookk.feature.analytics.domain.impl.GetAnalyticsEmployeeImpl
import me.bookk.feature.analytics.domain.impl.GetAnalyticsLostClientListImpl
import me.bookk.feature.analytics.domain.impl.GetAnalyticsLostClientsImpl
import me.bookk.feature.analytics.domain.impl.GetAnalyticsOverviewImpl
import me.bookk.feature.analytics.domain.impl.GetAnalyticsReportImpl
import me.bookk.feature.analytics.domain.impl.GetAnalyticsTeamImpl
import me.bookk.feature.analytics.domain.impl.GetAnalyticsViewerImpl
import me.bookk.feature.analytics.domain.impl.GetAnalyticsVisitsImpl
import me.bookk.feature.analytics.domain.impl.ObserveAnalyticsPeriodImpl
import me.bookk.feature.analytics.domain.impl.SelectAnalyticsPeriodImpl
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.bind
import org.koin.dsl.module

fun analyticsDomainModule(): Module {
    return module {
        factoryOf(::ObserveAnalyticsPeriodImpl) bind ObserveAnalyticsPeriod::class
        factoryOf(::SelectAnalyticsPeriodImpl) bind SelectAnalyticsPeriod::class
        factoryOf(::GetAnalyticsDaysImpl) bind GetAnalyticsDays::class
        factoryOf(::GetAnalyticsReportImpl) bind GetAnalyticsReport::class
        factoryOf(::GetAnalyticsTeamImpl) bind GetAnalyticsTeam::class
        factoryOf(::GetAnalyticsViewerImpl) bind GetAnalyticsViewer::class
        factoryOf(::GetAnalyticsVisitsImpl) bind GetAnalyticsVisits::class
        factoryOf(::GetAnalyticsClientsImpl) bind GetAnalyticsClients::class
        factoryOf(::AnalyticsClientNames)
        factoryOf(::GetAnalyticsLostClientsImpl) bind GetAnalyticsLostClients::class
        factoryOf(::GetAnalyticsClientCountsImpl) bind GetAnalyticsClientCounts::class
        factoryOf(::GetAnalyticsOverviewImpl) bind GetAnalyticsOverview::class
        factoryOf(::GetAnalyticsEmployeeImpl) bind GetAnalyticsEmployee::class
        factoryOf(::GetAnalyticsClientDetailsImpl) bind GetAnalyticsClientDetails::class
        factoryOf(::GetAnalyticsLostClientListImpl) bind GetAnalyticsLostClientList::class
    }
}
