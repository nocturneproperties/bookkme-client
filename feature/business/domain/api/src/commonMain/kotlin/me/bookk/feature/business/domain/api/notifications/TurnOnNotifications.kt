package me.bookk.feature.business.domain.api.notifications

interface TurnOnNotifications {
    suspend operator fun invoke()

    sealed interface Error {
        class PermissionDenied : Exception()
    }
}
