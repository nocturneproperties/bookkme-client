package me.bookk.feature.analytics.presentation

import androidx.navigation3.runtime.EntryProviderScope
import me.bookk.feature.analytics.presentation.screen.clients.analyticsClientsScreen
import me.bookk.feature.analytics.presentation.screen.employee.analyticsEmployeeScreen
import me.bookk.feature.analytics.presentation.screen.lost.analyticsLostClientsScreen
import me.bookk.feature.analytics.presentation.screen.overview.analyticsOverviewScreen
import me.bookk.feature.analytics.presentation.screen.team.analyticsTeamScreen

fun EntryProviderScope<Any>.analyticsEntries(navigation: AnalyticsNavigation) {
    analyticsOverviewScreen(navigation)
    analyticsTeamScreen(navigation)
    analyticsEmployeeScreen(navigation)
    analyticsClientsScreen(navigation)
    analyticsLostClientsScreen(navigation)
}
