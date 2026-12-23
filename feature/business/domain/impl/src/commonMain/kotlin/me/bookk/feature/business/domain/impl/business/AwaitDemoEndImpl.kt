package me.bookk.feature.business.domain.impl.business

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import me.bookk.core.coroutine.runSuspendCatching
import me.bookk.feature.business.domain.api.business.AwaitDemoEnd
import me.bookk.feature.business.domain.api.business.ObserveDashboardBusinessChanges
import me.bookk.feature.business.domain.api.business.RefreshBusinessInfo
import kotlin.time.Duration.Companion.seconds

internal class AwaitDemoEndImpl(
    private val refreshBusinessInfo: RefreshBusinessInfo,
    private val observeDashboardBusinessChanges: ObserveDashboardBusinessChanges,
) : AwaitDemoEnd {

    override suspend fun invoke() {
        withTimeoutOrNull(MAX_WAIT) {
            while (isStillDemo()) {
                delay(REFRESH_INTERVAL)
            }
        }
    }

    private suspend fun isStillDemo(): Boolean {
        runSuspendCatching { refreshBusinessInfo() }
        return observeDashboardBusinessChanges().first()?.isDemo == true
    }

    private companion object {
        val MAX_WAIT = 10.seconds
        val REFRESH_INTERVAL = 1.seconds
    }
}
