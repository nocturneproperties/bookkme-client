package me.bookk.feature.analytics.presentation.di

import me.bookk.core.UsedInSwift
import me.bookk.feature.analytics.presentation.AnalyticsDestinations
import me.bookk.feature.analytics.presentation.screen.clients.AnalyticsClientsArgs
import me.bookk.feature.analytics.presentation.screen.clients.AnalyticsClientsViewModel
import me.bookk.feature.analytics.presentation.screen.employee.AnalyticsEmployeeArgs
import me.bookk.feature.analytics.presentation.screen.employee.AnalyticsEmployeeViewModel
import me.bookk.feature.analytics.presentation.screen.lost.AnalyticsLostClientsViewModel
import me.bookk.feature.analytics.presentation.screen.overview.AnalyticsOverviewViewModel
import me.bookk.feature.analytics.presentation.screen.team.AnalyticsTeamViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.core.parameter.parametersOf
import org.koin.dsl.module
import org.koin.mp.KoinPlatform
import kotlin.uuid.Uuid

internal actual fun platformAnalyticsDiModule(): Module = module {
    factoryOf(::AnalyticsOverviewViewModel)
    factoryOf(::AnalyticsTeamViewModel)
    factoryOf(::AnalyticsEmployeeViewModel)
    factoryOf(::AnalyticsClientsViewModel)
    factoryOf(::AnalyticsLostClientsViewModel)
}

@UsedInSwift
fun analyticsOverviewVM(businessId: Uuid): AnalyticsOverviewViewModel {
    return KoinPlatform.getKoin().get(parameters = { parametersOf(businessId) })
}

@UsedInSwift
fun analyticsTeamVM(businessId: Uuid): AnalyticsTeamViewModel {
    return KoinPlatform.getKoin().get(parameters = { parametersOf(businessId) })
}

@UsedInSwift
fun analyticsEmployeeVM(destination: AnalyticsDestinations.Employee): AnalyticsEmployeeViewModel {
    val args = AnalyticsEmployeeArgs(
        businessId = destination.businessId,
        employeeId = destination.employeeId,
        name = destination.name,
        label = destination.label,
    )
    return KoinPlatform.getKoin().get(parameters = { parametersOf(args) })
}

@UsedInSwift
fun analyticsClientsVM(destination: AnalyticsDestinations.Clients): AnalyticsClientsViewModel {
    val args = AnalyticsClientsArgs(
        businessId = destination.businessId,
        employeeId = destination.employeeId,
        employeeName = destination.employeeName,
    )
    return KoinPlatform.getKoin().get(parameters = { parametersOf(args) })
}

@UsedInSwift
fun analyticsLostClientsVM(
    destination: AnalyticsDestinations.LostClients,
): AnalyticsLostClientsViewModel {
    val args = AnalyticsClientsArgs(
        businessId = destination.businessId,
        employeeId = destination.employeeId,
        employeeName = destination.employeeName,
    )
    return KoinPlatform.getKoin().get(parameters = { parametersOf(args) })
}
