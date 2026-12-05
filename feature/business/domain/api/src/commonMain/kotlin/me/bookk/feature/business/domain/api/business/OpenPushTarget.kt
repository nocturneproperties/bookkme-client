package me.bookk.feature.business.domain.api.business

import library.notifications.api.PushTarget

interface OpenPushTarget {
    suspend operator fun invoke(target: PushTarget)

    sealed interface Error {
        class BusinessUnavailable :
            Exception(),
            Error
    }
}
