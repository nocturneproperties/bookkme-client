package me.bookk.feature.authorization.domain.impl

import kotlinx.coroutines.flow.first
import me.bookk.feature.authorization.domain.api.EndSession
import me.bookk.feature.authorization.domain.api.LogOut
import me.bookk.feature.authorization.domain.api.ObserveDemo
import me.bookk.feature.authorization.domain.datasource.authorization.AuthorizationDataSource
import me.bookk.feature.authorization.domain.entity.Demo
import kotlin.time.Clock

internal class EndSessionImpl(
    private val observeDemo: ObserveDemo,
    private val logOut: LogOut,
    private val authorizationDataSource: AuthorizationDataSource,
    private val clock: Clock,
) : EndSession {
    override suspend fun invoke() {
        val demo = observeDemo().first()
        if (demo == null || !isOver(demo)) return logOut()

        authorizationDataSource.saveDemoEnded()
    }

    private fun isOver(demo: Demo): Boolean {
        return demo.hasEnded || clock.now() >= demo.endsAt
    }
}
