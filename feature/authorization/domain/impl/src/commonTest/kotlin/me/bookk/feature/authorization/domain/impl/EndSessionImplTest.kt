package me.bookk.feature.authorization.domain.impl

import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import kotlinx.coroutines.flow.flowOf
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.authorization.domain.api.LogOut
import me.bookk.feature.authorization.domain.api.ObserveDemo
import me.bookk.feature.authorization.domain.datasource.authorization.AuthorizationDataSource
import me.bookk.feature.authorization.domain.entity.Demo
import kotlin.test.Test
import kotlin.time.Clock
import kotlin.time.Instant

class EndSessionImplTest {

    private class FixedClock(
        private val instant: Instant,
    ) : Clock {
        override fun now(): Instant {
            return instant
        }
    }

    private class Fixture(
        demo: Demo?,
        now: Instant = Instant.parse("2026-12-20T10:00:00Z"),
    ) {
        val authorizationDataSource = mock<AuthorizationDataSource> {
            everySuspend { saveDemoEnded() } returns Unit
        }
        val logOut = mock<LogOut> { everySuspend { invoke() } returns Unit }
        val observeDemo = mock<ObserveDemo> { every { invoke() } returns flowOf(demo) }
        val sut = EndSessionImpl(observeDemo, logOut, authorizationDataSource, FixedClock(now))
    }

    private fun demo(hasEnded: Boolean): Demo {
        return Demo(
            endsAt = Instant.parse("2026-12-31T10:00:00Z"),
            erasedAt = Instant.parse("2027-01-07T10:00:00Z"),
            hasEnded = hasEnded,
        )
    }

    @Test
    fun `logs out a regular account`() = runUnitTest {
        given()
        val fixture = Fixture(demo = null)

        whenn()
        fixture.sut()

        then()
        verifySuspend(VerifyMode.exactly(1)) { fixture.logOut() }
    }

    @Test
    fun `logs out a running demo`() = runUnitTest {
        given()
        val fixture = Fixture(demo(hasEnded = false))

        whenn()
        fixture.sut()

        then()
        verifySuspend(VerifyMode.exactly(1)) { fixture.logOut() }
    }

    @Test
    fun `keeps an ended demo so that it can still be kept`() = runUnitTest {
        given()
        val fixture = Fixture(demo(hasEnded = true))

        whenn()
        fixture.sut()

        then()
        verifySuspend(VerifyMode.exactly(0)) { fixture.logOut() }
    }

    @Test
    fun `a demo past its end has ended even when the server no longer knows it`() = runUnitTest {
        given()
        val fixture = Fixture(demo(hasEnded = false), now = Instant.parse("2027-01-09T10:00:00Z"))

        whenn()
        fixture.sut()

        then()
        verifySuspend(VerifyMode.exactly(0)) { fixture.logOut() }
        verifySuspend(VerifyMode.exactly(1)) { fixture.authorizationDataSource.saveDemoEnded() }
    }
}
