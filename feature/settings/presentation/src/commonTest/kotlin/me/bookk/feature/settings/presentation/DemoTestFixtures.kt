package me.bookk.feature.settings.presentation

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import me.bookk.feature.settings.domain.api.ObserveDemoAccount
import me.bookk.feature.settings.domain.api.entity.DemoAccount
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days
import kotlin.time.Instant

internal val DEMO_NOW = Instant.parse("2026-12-22T12:00:00Z")

internal class FakeObserveDemoAccount(
    demo: DemoAccount? = null,
) : ObserveDemoAccount {
    val demo = MutableStateFlow(demo)

    override fun invoke(): Flow<DemoAccount?> {
        return demo
    }
}

internal class FakeClock(
    var now: Instant = DEMO_NOW,
) : Clock {
    override fun now(): Instant {
        return now
    }
}

internal fun demoAccount(daysLeft: Int): DemoAccount {
    val endsAt = DEMO_NOW + daysLeft.days
    return DemoAccount(endsAt = endsAt, erasedAt = endsAt + 7.days)
}
