package me.bookk.feature.business.data.datasource

import kotlinx.coroutines.flow.MutableStateFlow
import me.bookk.core.domain.logout.LogOutAction
import me.bookk.feature.business.domain.api.entity.BusinessAccess
import me.bookk.feature.business.domain.datasource.BusinessAccessDataSource

internal class InMemoryBusinessAccessDataSource :
    BusinessAccessDataSource,
    LogOutAction {

    private val access = MutableStateFlow<BusinessAccess?>(null)

    override fun get(): BusinessAccess? {
        return access.value
    }

    override fun save(access: BusinessAccess?) {
        this.access.value = access
    }

    override suspend fun doOnLogOut() {
        access.value = null
    }
}
