package me.bookk.feature.settings.domain.impl

import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.mock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.authorization.domain.api.UserProfileCRUD
import me.bookk.feature.authorization.domain.entity.UserProfile
import me.bookk.feature.settings.domain.api.GetColorScheme
import me.bookk.feature.settings.domain.api.entity.ColorScheme
import me.bookk.feature.settings.domain.api.entity.Settings
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.uuid.Uuid

@OptIn(ExperimentalCoroutinesApi::class)
class GetSettingsImplTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private class Fixture {
        val getColorScheme = mock<GetColorScheme>()
        val userProfileCRUD = mock<UserProfileCRUD>()
        val sut = GetSettingsImpl(getColorScheme, userProfileCRUD)
    }

    private fun stubProfile(
        email: String = "john@example.com",
        phone: String? = "+48123456789",
        isTelegramAttached: Boolean = false,
    ) = UserProfile(
        id = Uuid.random(),
        firstName = "John",
        lastName = "Doe",
        email = email,
        phone = phone,
        isTelegramAttached = isTelegramAttached,
    )

    @Test
    fun `returns settings combining color scheme and profile`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getColorScheme() } returns ColorScheme.DARK
        everySuspend { fixture.userProfileCRUD.get() } returns stubProfile()

        whenn()
        val result = fixture.sut()

        then()
        assertEquals(ColorScheme.DARK, result.colorScheme)
        assertEquals("John", result.profile.firstName)
        assertEquals("Doe", result.profile.lastName)
        assertEquals("john@example.com", result.profile.email)
        assertEquals("+48123456789", result.profile.phone)
    }

    @Test
    fun `returns an empty phone when the profile has none`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getColorScheme() } returns ColorScheme.DARK
        everySuspend { fixture.userProfileCRUD.get() } returns stubProfile(phone = null)

        whenn()
        val result = fixture.sut()

        then()
        assertEquals("", result.profile.phone)
    }

    @Test
    fun `marks a real email address as deliverable`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getColorScheme() } returns ColorScheme.DARK
        everySuspend { fixture.userProfileCRUD.get() } returns stubProfile()

        whenn()
        val result = fixture.sut()

        then()
        assertTrue(result.profile.isEmailDeliverable)
    }

    @Test
    fun `marks the telegram placeholder email as undeliverable`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getColorScheme() } returns ColorScheme.DARK
        everySuspend { fixture.userProfileCRUD.get() } returns
            stubProfile("42@telegramundeliverable.org")

        whenn()
        val result = fixture.sut()

        then()
        assertFalse(result.profile.isEmailDeliverable)
    }

    @Test
    fun `marks the demo placeholder email as undeliverable`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getColorScheme() } returns ColorScheme.DARK
        everySuspend { fixture.userProfileCRUD.get() } returns
            stubProfile("0a1b2c@demoundeliverable.org")

        whenn()
        val result = fixture.sut()

        then()
        assertFalse(result.profile.isEmailDeliverable)
        assertTrue(result.profile.isDemo)
    }

    @Test
    fun `recognises the placeholder domain regardless of case and whitespace`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getColorScheme() } returns ColorScheme.DARK
        everySuspend { fixture.userProfileCRUD.get() } returns
            stubProfile(" 42@TelegramUndeliverable.ORG ")

        whenn()
        val result = fixture.sut()

        then()
        assertFalse(result.profile.isEmailDeliverable)
    }

    @Test
    fun `recognises subdomains of the placeholder domain`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getColorScheme() } returns ColorScheme.DARK
        everySuspend { fixture.userProfileCRUD.get() } returns
            stubProfile("42@mail.telegramundeliverable.org")

        whenn()
        val result = fixture.sut()

        then()
        assertFalse(result.profile.isEmailDeliverable)
    }

    @Test
    fun `marks telegram as attached when the profile has telegram`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getColorScheme() } returns ColorScheme.DARK
        everySuspend { fixture.userProfileCRUD.get() } returns
            stubProfile(isTelegramAttached = true)

        whenn()
        val result = fixture.sut()

        then()
        assertTrue(result.profile.isTelegramAttached)
    }

    @Test
    fun `marks telegram as not attached when the profile has no telegram`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getColorScheme() } returns ColorScheme.DARK
        everySuspend { fixture.userProfileCRUD.get() } returns
            stubProfile(isTelegramAttached = false)

        whenn()
        val result = fixture.sut()

        then()
        assertFalse(result.profile.isTelegramAttached)
    }

    @Test
    fun `emits the settings again once a demo account is kept`() = runUnitTest {
        given()
        val fixture = Fixture()
        val profile = MutableStateFlow<UserProfile?>(stubProfile("1a2b@demoundeliverable.org"))
        every { fixture.getColorScheme.asFlow() } returns MutableStateFlow(ColorScheme.DARK)
        every { fixture.userProfileCRUD.observe() } returns profile
        val emitted = mutableListOf<Settings>()
        val collection = launch(testDispatcher) { fixture.sut.flow().toList(emitted) }

        whenn()
        profile.value = stubProfile("john@example.com")

        then()
        assertEquals(listOf(true, false), emitted.map { it.profile.isDemo })
        assertEquals("john@example.com", emitted.last().profile.email)
        assertEquals(ColorScheme.DARK, emitted.last().colorScheme)
        collection.cancel()
    }

    @Test
    fun `emits no settings until the profile is on the device`() = runUnitTest {
        given()
        val fixture = Fixture()
        val profile = MutableStateFlow<UserProfile?>(null)
        every { fixture.getColorScheme.asFlow() } returns MutableStateFlow(ColorScheme.DARK)
        every { fixture.userProfileCRUD.observe() } returns profile
        val emitted = mutableListOf<Settings>()
        val collection = launch(testDispatcher) { fixture.sut.flow().toList(emitted) }
        val withoutProfile = emitted.size

        whenn()
        profile.value = stubProfile()

        then()
        assertEquals(0, withoutProfile)
        assertEquals(1, emitted.size)
        collection.cancel()
    }
}
