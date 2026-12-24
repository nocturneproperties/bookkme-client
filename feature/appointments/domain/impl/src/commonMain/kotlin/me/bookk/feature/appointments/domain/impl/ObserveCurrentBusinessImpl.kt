package me.bookk.feature.appointments.domain.impl

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import me.bookk.feature.appointments.domain.api.ObserveCurrentBusiness
import me.bookk.feature.appointments.domain.api.entity.CurrentBusiness
import me.bookk.feature.business.domain.api.business.GetCachedBusinessAccess
import me.bookk.feature.business.domain.api.business.ObserveDashboardBusinessChanges
import me.bookk.feature.business.domain.api.entity.Business

internal class ObserveCurrentBusinessImpl(
    private val observeDashboardBusinessChanges: ObserveDashboardBusinessChanges,
    private val getCachedBusinessAccess: GetCachedBusinessAccess,
) : ObserveCurrentBusiness {
    override fun invoke(): Flow<CurrentBusiness?> {
        return observeDashboardBusinessChanges()
            .map { it?.toCurrentBusiness() }
    }

    override fun snapshot(): CurrentBusiness? {
        return getCachedBusinessAccess()?.business?.toCurrentBusiness()
    }
}

private fun Business.toCurrentBusiness(): CurrentBusiness {
    return CurrentBusiness(
        id = id,
        employeeId = employeeId,
        canViewAppointments = permissions.appointments.view,
        canViewEmployees = permissions.employees.view,
        canUpdateAppointments = permissions.appointments.update,
    )
}
