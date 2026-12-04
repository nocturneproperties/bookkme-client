package me.bookk.feature.business.domain.api.notifications

import kotlinx.coroutines.flow.Flow
import me.bookk.feature.business.domain.api.entity.NotificationsStep

interface ObserveNotificationsStep {
    operator fun invoke(): Flow<NotificationsStep>
}
