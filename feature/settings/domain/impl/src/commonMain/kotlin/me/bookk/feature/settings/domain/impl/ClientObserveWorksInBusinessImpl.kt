package me.bookk.feature.settings.domain.impl

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import me.bookk.feature.settings.domain.api.ObserveWorksInBusiness

internal class ClientObserveWorksInBusinessImpl : ObserveWorksInBusiness {

    override fun invoke(): Flow<Boolean> {
        return flowOf(false)
    }
}
