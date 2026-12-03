package me.bookk.feature.business.domain.api.notifications

interface SkipNotificationsStep {
    suspend operator fun invoke()
}
