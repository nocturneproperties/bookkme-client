package me.bookk.feature.authorization.presentation.bootstrap

import dev.icerock.moko.resources.desc.desc
import dev.mokkery.answering.calls
import dev.mokkery.answering.returns
import dev.mokkery.answering.throws
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.error.PresentationNotification
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.designsystem.test.FakeErrorMapper
import me.bookk.designsystem.test.TestException
import me.bookk.designsystem.test.ViewModelTestDispatchers
import me.bookk.designsystem.test.assertNothingMapped
import me.bookk.designsystem.test.assertSingle
import me.bookk.feature.authorization.domain.api.EndSession
import me.bookk.feature.authorization.domain.api.GetSettingsColorScheme
import me.bookk.feature.authorization.domain.api.InitialAppDataFetch
import me.bookk.feature.authorization.domain.api.InitiateBusinessSuspend
import me.bookk.feature.authorization.domain.api.IsUserLoggedIn
import me.bookk.feature.authorization.domain.api.KeepBusinessAccessCached
import me.bookk.feature.authorization.domain.api.ObserveDemo
import me.bookk.feature.authorization.domain.entity.ColorScheme
import me.bookk.feature.authorization.domain.entity.Demo
import me.bookk.feature.authorization.presentation.FakeAuthStateFactory
import me.bookk.feature.authorization.presentation.bootstrap.state.BootstrapState
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

class BootstrapViewModelTest {

    private val dispatchers = ViewModelTestDispatchers()

    @BeforeTest
    fun setUp() {
        dispatchers.install()
    }

    @AfterTest
    fun tearDown() {
        dispatchers.uninstall()
    }

    private class Fixture {
        val loggedIn = MutableStateFlow(false)
        val colorScheme = MutableStateFlow(ColorScheme.SYSTEM)
        val isUserLoggedIn = mock<IsUserLoggedIn> {
            every { asFlow() } returns loggedIn
        }
        val getSettingsColorScheme = mock<GetSettingsColorScheme> {
            every { asFlow() } returns colorScheme
        }
        val demo = MutableStateFlow<Demo?>(null)
        val observeDemo = mock<ObserveDemo> {
            every { invoke() } returns demo
        }
        val endSession = mock<EndSession>()
        val initialAppDataFetch = mock<InitialAppDataFetch> {
            everySuspend { publicFetch() } returns Unit
            everySuspend { timestampProtectedFetch() } returns Unit
        }

        val initiateBusinessSuspend = mock<InitiateBusinessSuspend> {
            everySuspend { invoke() } returns Unit
        }
        val accessUpdates = MutableSharedFlow<Unit>()
        val keepBusinessAccessCached = mock<KeepBusinessAccessCached> {
            every { invoke() } returns accessUpdates
        }
        val errorMapper = FakeErrorMapper()

        fun sut() = BootstrapViewModel(
            isUserLoggedIn = isUserLoggedIn,
            getSettingsColorScheme = getSettingsColorScheme,
            observeDemo = observeDemo,
            endSession = endSession,
            initialAppDataFetch = initialAppDataFetch,
            initiateBusinessSuspend = initiateBusinessSuspend,
            keepBusinessAccessCached = keepBusinessAccessCached,
            stateFactory = FakeAuthStateFactory(),
            vmArgs = VmArgs(errorMapper),
        )
    }

    @Test
    fun `keeps the business access cached from the start`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut()

        then()
        assertEquals(1, fixture.accessUpdates.subscriptionCount.value)
    }

    @Test
    fun `starts at login when user is logged out`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(BootstrapNavigationDestination.Login, sut.state.startDestination)
    }

    @Test
    fun `switches to main when user logs in`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.loggedIn.value = true

        then()
        assertEquals(BootstrapNavigationDestination.Main, sut.state.startDestination)
    }

    @Test
    fun `offers to keep the demo once it ended`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.loggedIn.value = true
        fixture.demo.value = demo(hasEnded = false)
        val sut = fixture.sut()
        val before = sut.state.startDestination

        whenn()
        fixture.demo.value = demo(hasEnded = true)

        then()
        assertEquals(BootstrapNavigationDestination.Main, before)
        assertEquals(BootstrapNavigationDestination.DemoEnded, sut.state.startDestination)
    }

    @Test
    fun `opens the app when the ended demo was kept`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.loggedIn.value = true
        fixture.demo.value = demo(hasEnded = true)
        val sut = fixture.sut()

        whenn()
        fixture.demo.value = null

        then()
        assertEquals(BootstrapNavigationDestination.Main, sut.state.startDestination)
    }

    private fun demo(hasEnded: Boolean): Demo {
        return Demo(
            endsAt = Instant.parse("2026-12-31T10:00:00Z"),
            erasedAt = Instant.parse("2027-01-07T10:00:00Z"),
            hasEnded = hasEnded,
        )
    }

    @Test
    fun `applies color scheme changes`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.colorScheme.value = ColorScheme.DARK

        then()
        assertEquals(BootstrapState.UIColorScheme.DARK, sut.state.colorScheme)
    }

    @Test
    fun `fetches public data on start when user is logged out`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.loggedIn.value = false

        whenn()
        fixture.sut()

        then()
        verifySuspend(VerifyMode.exactly(1)) { fixture.initialAppDataFetch.publicFetch() }
    }

    @Test
    fun `starts and fetches initial data while public data is loading`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.loggedIn.value = true
        everySuspend { fixture.initialAppDataFetch.publicFetch() } calls { awaitCancellation() }

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(BootstrapNavigationDestination.Main, sut.state.startDestination)
        verifySuspend { fixture.initialAppDataFetch.timestampProtectedFetch() }
    }

    @Test
    fun `runs throttled initial data fetch on start`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut()

        then()
        verifySuspend { fixture.initialAppDataFetch.timestampProtectedFetch() }
    }

    @Test
    fun `ignores initial data fetch failure`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.initialAppDataFetch.timestampProtectedFetch() } throws
            TestException()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(BootstrapNavigationDestination.Login, sut.state.startDestination)
    }

    @Test
    fun `logs out`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.endSession() } returns Unit
        val sut = fixture.sut()

        whenn()
        sut.logOut()

        then()
        verifySuspend { fixture.endSession() }
    }

    @Test
    fun `tells the user their business access is suspended`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        sut.onBusinessAccessSuspended()

        then()
        val message = sut.state.notifications.assertSingle<PresentationNotification.Message>()
        assertEquals(DesignSystem.strings.error_access_suspended_title.desc(), message.title)
        assertEquals(DesignSystem.strings.error_access_suspended.desc(), message.message)
    }

    @Test
    fun `initiates the business suspension when business access is suspended`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        sut.onBusinessAccessSuspended()

        then()
        verifySuspend(VerifyMode.exactly(1)) { fixture.initiateBusinessSuspend() }
    }

    @Test
    fun `ignores suspensions reported while the previous one is in progress`() = runUnitTest {
        given()
        val fixture = Fixture()
        val refresh = CompletableDeferred<Unit>()
        everySuspend { fixture.initiateBusinessSuspend() } calls { refresh.await() }
        val sut = fixture.sut()

        whenn()
        sut.onBusinessAccessSuspended()
        sut.onBusinessAccessSuspended()
        sut.onBusinessAccessSuspended()

        then()
        verifySuspend(VerifyMode.exactly(1)) { fixture.initiateBusinessSuspend() }
        sut.state.notifications.assertSingle<PresentationNotification.Message>()
        refresh.complete(Unit)
    }

    @Test
    fun `handles a suspension reported after the previous one finished`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        sut.onBusinessAccessSuspended()

        whenn()
        sut.onBusinessAccessSuspended()

        then()
        verifySuspend(VerifyMode.exactly(2)) { fixture.initiateBusinessSuspend() }
    }

    @Test
    fun `does not surface a failed business suspension`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.initiateBusinessSuspend() } throws TestException()
        val sut = fixture.sut()

        whenn()
        sut.onBusinessAccessSuspended()

        then()
        sut.state.notifications.assertSingle<PresentationNotification.Message>()
        fixture.errorMapper.assertNothingMapped()
    }
}
