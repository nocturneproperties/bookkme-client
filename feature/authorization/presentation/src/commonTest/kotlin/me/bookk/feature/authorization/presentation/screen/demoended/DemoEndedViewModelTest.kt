package me.bookk.feature.authorization.presentation.screen.demoended

import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.format
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import kotlinx.coroutines.flow.flowOf
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import me.bookk.android.feature.authorization.resources.AuthRes
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.error.ActionType
import me.bookk.core.presentation.error.PresentationNotification
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.designsystem.test.FakeDateLocalizer
import me.bookk.designsystem.test.FakeErrorMapper
import me.bookk.designsystem.test.ViewModelTestDispatchers
import me.bookk.designsystem.test.assertSingle
import me.bookk.designsystem.test.tap
import me.bookk.feature.authorization.domain.api.LogOut
import me.bookk.feature.authorization.domain.api.ObserveDemo
import me.bookk.feature.authorization.domain.entity.Demo
import me.bookk.feature.authorization.presentation.FakeAuthStateFactory
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Instant

class DemoEndedViewModelTest {

    private val dispatchers = ViewModelTestDispatchers()

    @BeforeTest
    fun setUp() {
        dispatchers.install()
    }

    @AfterTest
    fun tearDown() {
        dispatchers.uninstall()
    }

    private class Fixture(
        var now: Instant = Instant.parse("2027-01-02T10:00:00Z"),
    ) {
        val demo = Demo(
            endsAt = Instant.parse("2026-12-31T10:00:00Z"),
            erasedAt = Instant.parse("2027-01-07T10:00:00Z"),
            hasEnded = true,
        )
        val observeDemo = mock<ObserveDemo> { every { invoke() } returns flowOf(demo) }
        val logOut = mock<LogOut> { everySuspend { invoke() } returns Unit }
        val clock = object : Clock {
            override fun now(): Instant {
                return now
            }
        }

        val sut = DemoEndedViewModel(
            observeDemo = observeDemo,
            logOut = logOut,
            clock = clock,
            dateLocalizer = FakeDateLocalizer(),
            stateFactory = FakeAuthStateFactory(),
            vmArgs = VmArgs(FakeErrorMapper()),
        )
    }

    @Test
    fun `says until when the account can be kept`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val state = fixture.sut.uiState

        then()
        val erasedAt = fixture.demo.erasedAt.toLocalDateTime(TimeZone.currentSystemDefault())
        assertEquals(AuthRes.strings.demo_ended_message.format(erasedAt.toString()), state.message)
        assertTrue(state.keepButton.isVisible)
        assertTrue(state.logOutButton.isVisible)
        assertFalse(state.signInButton.isVisible)
    }

    @Test
    fun `only leads to sign-in once the 7 days passed`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.now = Instant.parse("2027-01-07T10:00:00Z")
        fixture.sut.onViewPresented()

        then()
        val state = fixture.sut.uiState
        assertEquals(AuthRes.strings.demo_over_message.desc(), state.message)
        assertFalse(state.keepButton.isVisible)
        assertFalse(state.logOutButton.isVisible)
        assertTrue(state.signInButton.isVisible)
    }

    @Test
    fun `opens the keep the account form`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut.uiState.keepButton.onClick?.invoke()

        then()
        assertEquals(
            DemoEndedDestinations.KeepDemo,
            fixture.sut.uiState.navigation.navigationDestination.last(),
        )
    }

    @Test
    fun `warns before it logs out`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut.uiState.logOutButton.onClick?.invoke()
        verifySuspend(VerifyMode.exactly(0)) { fixture.logOut() }

        whenn()
        fixture.sut.uiState.notifications.assertSingle<PresentationNotification.Message>()
            .tap(ActionType.NEGATIVE)

        then()
        verifySuspend(VerifyMode.exactly(1)) { fixture.logOut() }
    }

    @Test
    fun `goes to sign-in without a warning when nothing can be kept`() = runUnitTest {
        given()
        val fixture = Fixture(now = Instant.parse("2027-01-08T10:00:00Z"))

        whenn()
        fixture.sut.uiState.signInButton.onClick?.invoke()

        then()
        verifySuspend(VerifyMode.exactly(1)) { fixture.logOut() }
    }
}
