package me.bookk.feature.business.domain.api.business

import kotlinx.coroutines.flow.Flow
import library.notifications.api.PushTarget

interface ObservePushTarget {
    operator fun invoke(): Flow<PushTarget>
}
