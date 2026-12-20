package me.bookk.feature.services.domain.impl

import kotlinx.coroutines.flow.first
import me.bookk.feature.business.domain.api.business.GetCachedBusinessAccess
import me.bookk.feature.business.domain.api.business.ObserveUserBusinessesChanges
import me.bookk.feature.business.domain.api.entity.Business
import me.bookk.feature.services.domain.api.GetServicesPermissions
import me.bookk.feature.services.domain.api.entity.ServicesPermissions
import kotlin.uuid.Uuid

internal class GetServicesPermissionsImpl(
    private val observeUserBusinessesChanges: ObserveUserBusinessesChanges,
    private val getCachedBusinessAccess: GetCachedBusinessAccess,
) : GetServicesPermissions {
    override suspend fun invoke(businessId: Uuid): ServicesPermissions {
        val business = observeUserBusinessesChanges().first()
            .firstOrNull { it.id == businessId }
        return business.servicesPermissions()
    }

    override fun snapshot(): ServicesPermissions? {
        val access = getCachedBusinessAccess() ?: return null

        return access.business.servicesPermissions()
    }
}

private fun Business?.servicesPermissions(): ServicesPermissions {
    val services = this?.permissions?.services
    return ServicesPermissions(
        canEdit = services?.update == true,
        canDelete = services?.delete == true,
    )
}
