package me.bookk.feature.business.domain.impl.business

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filterNotNull
import library.notifications.api.PendingPushTarget
import library.notifications.api.PushTarget
import me.bookk.feature.business.domain.api.business.ObservePushTarget

internal class ObservePushTargetImpl(
    private val pendingTarget: PendingPushTarget,
) : ObservePushTarget {

    override fun invoke(): Flow<PushTarget> {
        return pendingTarget.observe().filterNotNull()
    }
}
