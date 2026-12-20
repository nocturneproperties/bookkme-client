package me.bookk.feature.business.domain.impl.business

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onEach
import me.bookk.core.coroutine.flatMapLatestOrNull
import me.bookk.feature.authorization.domain.api.UserProfileCRUD
import me.bookk.feature.business.domain.api.business.CacheBusinessAccess
import me.bookk.feature.business.domain.api.business.ObserveDashboardBusinessChanges
import me.bookk.feature.business.domain.api.entity.Business
import me.bookk.feature.business.domain.api.entity.BusinessAccess
import me.bookk.feature.business.domain.api.plugin.IsAppointmentsPluginEnabled
import me.bookk.feature.business.domain.datasource.BusinessAccessDataSource

internal class CacheBusinessAccessImpl(
    private val observeDashboardBusinessChanges: ObserveDashboardBusinessChanges,
    private val isAppointmentsPluginEnabled: IsAppointmentsPluginEnabled,
    private val userProfileCRUD: UserProfileCRUD,
    private val dataSource: BusinessAccessDataSource,
) : CacheBusinessAccess {

    override fun invoke(): Flow<BusinessAccess?> {
        return observeDashboardBusinessChanges()
            .flatMapLatestOrNull { access(it) }
            .onEach { dataSource.save(it) }
    }

    private fun access(business: Business): Flow<BusinessAccess> {
        return combine(
            isAppointmentsPluginEnabled.flow(business.id),
            userProfileCRUD.observe(),
        ) { isPluginEnabled, profile ->
            BusinessAccess(
                business = business,
                userId = profile?.id,
                isAppointmentsPluginEnabled = isPluginEnabled == true,
            )
        }
    }
}
