package me.bookk.feature.analytics.presentation

import androidx.compose.runtime.compositionLocalOf
import kotlin.uuid.Uuid

class AnalyticsNavigation(
    val onBack: () -> Unit,
    val toTeam: (Uuid) -> Unit,
    val toEmployee: (AnalyticsDestinations.Employee) -> Unit,
    val toUnresolvedAppointments: (Uuid) -> Unit,
)

internal val LocalNavigation = compositionLocalOf {
    AnalyticsNavigation(onBack = {}, toTeam = {}, toEmployee = {}, toUnresolvedAppointments = {})
}
