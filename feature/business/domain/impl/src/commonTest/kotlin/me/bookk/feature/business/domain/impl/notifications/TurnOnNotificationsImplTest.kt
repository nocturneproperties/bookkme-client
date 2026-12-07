package me.bookk.feature.business.domain.impl.notifications

import dev.mokkery.answering.calls
import dev.mokkery.answering.returns
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import library.permissions.api.PermissionStatus
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.business.domain.api.notifications.TurnOnNotifications
import me.bookk.feature.business.domain.impl.FakeNotificationPermission
import me.bookk.feature.business.domain.impl.stubNotificationSettings
import me.bookk.feature.settings.domain.api.GetNotificationSettings
import me.bookk.feature.settings.domain.api.UpdateNotificationSettings
import me.bookk.feature.settings.domain.api.entity.NotificationChannel
import me.bookk.feature.settings.domain.api.entity.NotificationSettings
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

@OptIn(ExperimentalCoroutinesApi::class)
class TurnOnNotificationsImplTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private class Fixture(
        permissionStatus: PermissionStatus = PermissionStatus.REQUESTABLE,
        grantsOnRequest: Boolean = true,
        settings: NotificationSettings = stubNotificationSettings(
            isPushEnabled = false,
            isBusinessAppointmentsEnabled = false,
        ),
    ) {
        val permission = FakeNotificationPermission(permissionStatus, grantsOnRequest)
        val savedSettings = mutableListOf<NotificationSettings>()
        val getNotificationSettings = mock<GetNotificationSettings> {
            everySuspend { refresh() } returns settings
        }
        val updateNotificationSettings = mock<UpdateNotificationSettings> {
            everySuspend { invoke(any()) } calls { (saved: NotificationSettings) ->
                savedSettings.add(saved)
                saved
            }
        }
        val sut = TurnOnNotificationsImpl(
            permission.asManager(),
            getNotificationSettings,
            updateNotificationSettings,
        )
    }

    @Test
    fun `asks for the permission when it was never asked`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut()

        then()
        assertEquals(1, fixture.permission.requestCount)
    }

    @Test
    fun `does not ask for the permission when it is granted`() = runUnitTest {
        given()
        val fixture = Fixture(permissionStatus = PermissionStatus.GRANTED)

        whenn()
        fixture.sut()

        then()
        assertEquals(0, fixture.permission.requestCount)
    }

    @Test
    fun `turns on push and booking notifications at work once the permission is granted`() =
        runUnitTest {
            given()
            val original = stubNotificationSettings(
                isPushEnabled = false,
                isBusinessAppointmentsEnabled = false,
                isEmailEnabled = true,
            )
            val fixture = Fixture(settings = original)

            whenn()
            fixture.sut()

            then()
            val expected = original
                .withToggled(NotificationChannel.PUSH_NOTIFICATIONS, true)
                .copy(business = original.business.copy(appointments = true))
            assertEquals(listOf(expected), fixture.savedSettings)
        }

    @Test
    fun `does not update notification settings when push appointment notifications are on`() =
        runUnitTest {
            given()
            val fixture = Fixture(settings = stubNotificationSettings())

            whenn()
            fixture.sut()

            then()
            assertEquals(emptyList(), fixture.savedSettings)
        }

    @Test
    fun `throws permission denied when the permission is declined`() = runUnitTest {
        given()
        val fixture = Fixture(grantsOnRequest = false)

        whenn()
        val result = runCatching { fixture.sut() }

        then()
        assertFailsWith<TurnOnNotifications.Error.PermissionDenied> { result.getOrThrow() }
    }

    @Test
    fun `does not touch notification settings when the permission is declined`() = runUnitTest {
        given()
        val fixture = Fixture(grantsOnRequest = false)

        whenn()
        runCatching { fixture.sut() }

        then()
        verifySuspend(VerifyMode.not) { fixture.getNotificationSettings.refresh() }
        assertEquals(emptyList(), fixture.savedSettings)
    }
}
