package me.bookk.feature.services.domain.impl.group

import me.bookk.core.coroutine.runSuspendCatching
import me.bookk.core.domain.entity.onBusinessError
import me.bookk.feature.services.domain.api.group.RenameServiceGroup
import me.bookk.feature.services.domain.api.group.RenameServiceGroup.Error
import me.bookk.feature.services.domain.api.group.entity.ServiceGroup
import me.bookk.feature.services.domain.datasource.ServiceErrorCodes
import me.bookk.feature.services.domain.datasource.ServiceGroupDataSource

internal class RenameServiceGroupImpl(
    private val dataSource: ServiceGroupDataSource,
) : RenameServiceGroup {

    override suspend fun invoke(group: ServiceGroup, name: String): ServiceGroup {
        val renamed = update(group.copy(name = name.trim()))
        dataSource.saveGroupInDB(renamed)
        return renamed
    }

    private suspend fun update(group: ServiceGroup): ServiceGroup {
        return runSuspendCatching { dataSource.updateServiceGroup(group) }
            .onBusinessError { error ->
                when (error.errorCode) {
                    ServiceErrorCodes.BUSINESS_SERVICE_GROUP_EXISTS -> {
                        throw Error.NameExists(error)
                    }

                    ServiceErrorCodes.BUSINESS_SERVICE_GROUP_VALIDATION_ERROR -> {
                        throw Error.InvalidName(error)
                    }
                }
            }
            .getOrThrow()
    }
}
