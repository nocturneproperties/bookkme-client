package me.bookk.feature.business.domain.impl.business

import me.bookk.feature.business.domain.api.business.GetCachedBusinessAccess
import me.bookk.feature.business.domain.api.entity.BusinessAccess
import me.bookk.feature.business.domain.datasource.BusinessAccessDataSource

internal class GetCachedBusinessAccessImpl(
    private val dataSource: BusinessAccessDataSource,
) : GetCachedBusinessAccess {

    override fun invoke(): BusinessAccess? {
        return dataSource.get()
    }
}
