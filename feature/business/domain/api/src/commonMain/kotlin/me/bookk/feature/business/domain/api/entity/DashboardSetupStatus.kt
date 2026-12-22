package me.bookk.feature.business.domain.api.entity

import kotlin.uuid.Uuid

sealed interface DashboardSetupStatus {
    data object NoBusiness : DashboardSetupStatus
    data class BusinessNotSelected(
        val businesses: List<Business>,
    ) : DashboardSetupStatus
    data class SetupRequired(
        val businessId: Uuid,
        val isAppointmentsEnabled: Boolean,
        val hasServices: Boolean,
        val hasWorkHours: Boolean,
        val hasBookingLink: Boolean,
        val canEnableAppointments: Boolean,
        val canManageServices: Boolean,
        val canSetWorkHours: Boolean,
        val canSetBookingLink: Boolean,
        val missingViewPermissions: Set<BusinessResource>,
        val notificationsStep: NotificationsStep,
        val isDemo: Boolean,
        val hasSampleData: Boolean,
    ) : DashboardSetupStatus
    data class AwaitingSetup(
        val businessId: Uuid,
        val businessName: String,
        val missingViewPermissions: Set<BusinessResource>,
    ) : DashboardSetupStatus
    data object Ready : DashboardSetupStatus
}
