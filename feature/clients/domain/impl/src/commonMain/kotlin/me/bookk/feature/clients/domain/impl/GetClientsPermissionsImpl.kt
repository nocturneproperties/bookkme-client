package me.bookk.feature.clients.domain.impl

import kotlinx.coroutines.flow.first
import me.bookk.feature.authorization.domain.api.UserProfileCRUD
import me.bookk.feature.business.domain.api.business.GetCachedBusinessAccess
import me.bookk.feature.business.domain.api.business.ObserveUserBusinessesChanges
import me.bookk.feature.business.domain.api.entity.Business
import me.bookk.feature.business.domain.api.plugin.IsAppointmentsPluginEnabled
import me.bookk.feature.clients.domain.api.GetClientsPermissions
import me.bookk.feature.clients.domain.api.entity.ClientsPermissions
import kotlin.uuid.Uuid

internal class GetClientsPermissionsImpl(
    private val observeUserBusinessesChanges: ObserveUserBusinessesChanges,
    private val userProfileCRUD: UserProfileCRUD,
    private val isAppointmentsPluginEnabled: IsAppointmentsPluginEnabled,
    private val getCachedBusinessAccess: GetCachedBusinessAccess,
) : GetClientsPermissions {
    override suspend fun invoke(businessId: Uuid): ClientsPermissions {
        val business = observeUserBusinessesChanges().first()
            .firstOrNull { it.id == businessId }
        return business.clientsPermissions(
            userId = userProfileCRUD.observe().first()?.id,
            isAppointmentsPluginEnabled =
            isAppointmentsPluginEnabled.flow(businessId).first() == true,
        )
    }

    override fun snapshot(): ClientsPermissions? {
        val access = getCachedBusinessAccess() ?: return null

        return access.business.clientsPermissions(access.userId, access.isAppointmentsPluginEnabled)
    }
}

private fun Business?.clientsPermissions(
    userId: Uuid?,
    isAppointmentsPluginEnabled: Boolean,
): ClientsPermissions {
    val clients = this?.permissions?.clients
    return ClientsPermissions(
        canEdit = clients?.update == true,
        canDeleteDetached = clients?.delete == true,
        canDeleteIntegrated = this?.ownerId != null && ownerId == userId,
        canViewAppointments =
        this?.permissions?.appointments?.view == true && isAppointmentsPluginEnabled,
    )
}
