package me.bookk.feature.settings.domain.impl

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import me.bookk.feature.business.domain.api.business.ObserveUserBusinessesChanges
import me.bookk.feature.settings.domain.api.ObserveWorksInBusiness

internal class ObserveWorksInBusinessImpl(
    private val observeUserBusinessesChanges: ObserveUserBusinessesChanges,
) : ObserveWorksInBusiness {

    override fun invoke(): Flow<Boolean> {
        return observeUserBusinessesChanges()
            .map { businesses -> businesses.any { it.employeeId != null } }
            .distinctUntilChanged()
    }
}
