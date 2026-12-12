package me.bookk.feature.analytics.presentation

import androidx.compose.runtime.compositionLocalOf
import me.bookk.feature.analytics.presentation.screen.overview.AnalyticsOverviewDestinations
import kotlin.uuid.Uuid

class AnalyticsNavigation(
    val onBack: () -> Unit,
    val toTeam: (Uuid) -> Unit,
    val toEmployee: (AnalyticsDestinations.Employee) -> Unit,
    val toUnresolvedAppointments: (AnalyticsOverviewDestinations.UnresolvedAppointments) -> Unit,
)

internal val LocalNavigation = compositionLocalOf {
    AnalyticsNavigation(onBack = {}, toTeam = {}, toEmployee = {}, toUnresolvedAppointments = {})
}
