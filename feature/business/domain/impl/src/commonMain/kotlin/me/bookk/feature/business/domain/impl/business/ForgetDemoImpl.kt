package me.bookk.feature.business.domain.impl.business

import me.bookk.feature.business.domain.api.business.ForgetDemo
import me.bookk.feature.business.domain.datasource.BusinessDataSource

internal class ForgetDemoImpl(
    private val businessDataSource: BusinessDataSource,
) : ForgetDemo {
    override suspend fun invoke() {
        businessDataSource.clearDemoInDb()
    }
}
