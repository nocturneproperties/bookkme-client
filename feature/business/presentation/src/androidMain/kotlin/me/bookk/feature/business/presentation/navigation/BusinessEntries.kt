package me.bookk.feature.business.presentation.navigation

import androidx.navigation3.runtime.EntryProviderScope
import me.bookk.feature.business.presentation.screen.analytics.analyticsScreen
import me.bookk.feature.business.presentation.screen.dashboard.dashboardScreen
import me.bookk.feature.business.presentation.screen.export.businessDataExportScreen
import me.bookk.feature.business.presentation.screen.hours.workHoursScreen
import me.bookk.feature.business.presentation.screen.link.businessLinkScreen
import me.bookk.feature.business.presentation.screen.plugins.pluginsScreen
import me.bookk.feature.business.presentation.screen.settings.settingsScreen

fun EntryProviderScope<Any>.businessEntries(navigation: BusinessNavigation) {
    dashboardScreen(navigation)
    settingsScreen(navigation)
    pluginsScreen(navigation)
    analyticsScreen(navigation)
    businessDataExportScreen(navigation)
    businessLinkScreen(navigation)
    workHoursScreen(navigation)
}
