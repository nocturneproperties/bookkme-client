package me.bookk.feature.services.domain.api.group

import me.bookk.feature.services.domain.api.group.entity.ServiceGroup

interface RenameServiceGroup {
    suspend operator fun invoke(group: ServiceGroup, name: String): ServiceGroup

    sealed interface Error {
        class NameExists(
            cause: Throwable,
        ) : Throwable(cause),
            Error
        class InvalidName(
            cause: Throwable,
        ) : Throwable(cause),
            Error
    }
}
