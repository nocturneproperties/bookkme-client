package me.bookk.feature.dashboard.presentation.screen.bookinglink

import dev.icerock.moko.resources.desc.desc
import dev.mokkery.answering.calls
import dev.mokkery.answering.returns
import dev.mokkery.answering.throws
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import me.bookk.core.config.TelegramBot
import me.bookk.core.presentation.VmArgs
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.designsystem.test.FakeErrorMapper
import me.bookk.designsystem.test.TestException
import me.bookk.designsystem.test.ViewModelTestDispatchers
import me.bookk.feature.business.domain.api.entity.BusinessLink
import me.bookk.feature.business.domain.api.link.ResolveBusinessLink
import me.bookk.feature.dashboard.presentation.FakeClientDashboardStateFactory
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.uuid.Uuid

class BookingLinkViewModelTest {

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
        val resolveBusinessLink = mock<ResolveBusinessLink> {
            everySuspend { invoke(any()) } returns BusinessLink(Uuid.random(), "my-salon")
        }

        fun sut(link: String = "my-salon") = BookingLinkViewModel(
            link = link,
            resolveBusinessLink = resolveBusinessLink,
            telegramBot = TelegramBot("bookkmetestbot"),
            stateFactory = FakeClientDashboardStateFactory(),
            vmArgs = VmArgs(FakeErrorMapper()),
        )
    }

    private suspend fun TestScope.loadedSut(
        fixture: Fixture,
        link: String = "my-salon",
    ): BookingLinkViewModel {
        val sut = fixture.sut(link)
        advanceUntilIdle()
        return sut
    }

    @Test
    fun `shows a loader while the link is looked up`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.resolveBusinessLink(any()) } calls { awaitCancellation() }

        whenn()
        val sut = loadedSut(fixture, link = "My-Salon")

        then()
        assertEquals(BookingLinkPhase.LOADING, sut.uiState.phase)
    }

    @Test
    fun `shows not found for a name no link can have`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = loadedSut(fixture, link = "my salon")

        then()
        assertEquals(BookingLinkPhase.NOT_FOUND, sut.uiState.phase)
        verifySuspend(VerifyMode.exactly(0)) { fixture.resolveBusinessLink(any()) }
    }

    @Test
    fun `offers Telegram once the link is found`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = loadedSut(fixture)

        then()
        assertEquals(BookingLinkPhase.READY, sut.uiState.phase)
    }

    @Test
    fun `links to the bot's mini app with the link name`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = loadedSut(fixture, link = "my-salon")

        then()
        assertEquals("https://t.me/bookkmetestbot?startapp=my-salon", sut.uiState.telegramUrl)
    }

    @Test
    fun `links with the current name when the business renamed its link`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.resolveBusinessLink("old-salon") } returns
            BusinessLink(Uuid.random(), "new-salon")

        whenn()
        val sut = loadedSut(fixture, link = "old-salon")

        then()
        assertEquals("https://t.me/bookkmetestbot?startapp=new-salon", sut.uiState.telegramUrl)
    }

    @Test
    fun `shows the link name`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = loadedSut(fixture, link = "my-salon")

        then()
        assertEquals("my-salon".desc(), sut.uiState.linkName)
    }

    @Test
    fun `links to the mini app with a business id`() = runUnitTest {
        given()
        val fixture = Fixture()
        val businessId = Uuid.random()

        whenn()
        val sut = loadedSut(fixture, link = businessId.toString())

        then()
        assertEquals(BookingLinkPhase.READY, sut.uiState.phase)
        assertEquals("https://t.me/bookkmetestbot?startapp=$businessId", sut.uiState.telegramUrl)
    }

    @Test
    fun `does not look up a business id`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        loadedSut(fixture, link = Uuid.random().toString())

        then()
        verifySuspend(VerifyMode.exactly(0)) { fixture.resolveBusinessLink(any()) }
    }

    @Test
    fun `shows no link name for a business id`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = loadedSut(fixture, link = Uuid.random().toString())

        then()
        assertNull(sut.uiState.linkName)
    }

    @Test
    fun `shows not found when no business uses the link`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.resolveBusinessLink(any()) } throws
            ResolveBusinessLink.Error.NotFound()

        whenn()
        val sut = loadedSut(fixture)

        then()
        assertEquals(BookingLinkPhase.NOT_FOUND, sut.uiState.phase)
    }

    @Test
    fun `still offers Telegram when the lookup fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.resolveBusinessLink(any()) } throws TestException()

        whenn()
        val sut = loadedSut(fixture, link = "My-Salon")

        then()
        assertEquals(BookingLinkPhase.READY, sut.uiState.phase)
        assertEquals("https://t.me/bookkmetestbot?startapp=my-salon", sut.uiState.telegramUrl)
    }

    @Test
    fun `shows not found for one of our own operation links`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = loadedSut(fixture, link = "op_delete-account_0123456789abcdef0123456789abcdef")

        then()
        assertEquals(BookingLinkPhase.NOT_FOUND, sut.uiState.phase)
        verifySuspend(VerifyMode.exactly(0)) { fixture.resolveBusinessLink(any()) }
    }

    @Test
    fun `shows not found for an empty link`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = loadedSut(fixture, link = "")

        then()
        assertEquals(BookingLinkPhase.NOT_FOUND, sut.uiState.phase)
    }
}
