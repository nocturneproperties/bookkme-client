package me.bookk.feature.business.domain.datasource

import me.bookk.feature.business.domain.api.entity.BusinessAccess

interface BusinessAccessDataSource {
    fun get(): BusinessAccess?
    fun save(access: BusinessAccess?)
}
