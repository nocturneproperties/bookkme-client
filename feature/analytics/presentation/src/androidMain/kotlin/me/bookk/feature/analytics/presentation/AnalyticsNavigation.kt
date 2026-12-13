package me.bookk.feature.analytics.presentation

import androidx.compose.runtime.compositionLocalOf
import me.bookk.feature.analytics.presentation.screen.overview.AnalyticsOverviewDestinations
import kotlin.uuid.Uuid

class AnalyticsNavigation(
    val onBack: () -> Unit,
    val toTeam: (Uuid) -> Unit,
    val toEmployee: (AnalyticsDestinations.Employee) -> Unit,
    val toClients: (AnalyticsDestinations.Clients) -> Unit,
    val toLostClients: (AnalyticsDestinations.LostClients) -> Unit,
    val toClientDetails: (Uuid, String) -> Unit,
    val toUnresolvedAppointments: (AnalyticsOverviewDestinations.UnresolvedAppointments) -> Unit,
)

internal val LocalNavigation = compositionLocalOf {
    AnalyticsNavigation(
        onBack = {},
        toTeam = {},
        toEmployee = {},
        toClients = {},
        toLostClients = {},
        toClientDetails = { _, _ -> },
        toUnresolvedAppointments = {},
    )
}
