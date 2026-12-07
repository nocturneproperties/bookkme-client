package me.bookk.feature.business.domain.impl.notifications

import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.mock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import library.permissions.api.PermissionStatus
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.business.domain.api.entity.NotificationsStep
import me.bookk.feature.business.domain.datasource.DashboardSetupDataSource
import me.bookk.feature.business.domain.impl.FakeNotificationPermission
import me.bookk.feature.business.domain.impl.stubNotificationSettings
import me.bookk.feature.settings.domain.api.GetNotificationSettings
import me.bookk.feature.settings.domain.api.entity.NotificationSettings
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class ObserveNotificationsStepImplTest {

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
        permissionStatus: PermissionStatus = PermissionStatus.GRANTED,
        settings: NotificationSettings? = stubNotificationSettings(),
        isSkipped: Boolean = false,
    ) {
        val permission = FakeNotificationPermission(permissionStatus)
        val getNotificationSettings = mock<GetNotificationSettings> {
            every { flow() } returns flowOf(settings)
        }
        val dataSource = mock<DashboardSetupDataSource> {
            every { observeNotificationsStepSkipped() } returns flowOf(isSkipped)
        }
        val sut = ObserveNotificationsStepImpl(
            permission.asManager(),
            getNotificationSettings,
            dataSource,
        )
    }

    @Test
    fun `is done when permission is granted and push appointment notifications are on`() =
        runUnitTest {
            given()
            val fixture = Fixture()

            whenn()
            val result = fixture.sut().first()

            then()
            assertEquals(NotificationsStep.DONE, result)
        }

    @Test
    fun `is to do when permission is granted but push channel is off`() = runUnitTest {
        given()
        val fixture = Fixture(settings = stubNotificationSettings(isPushEnabled = false))

        whenn()
        val result = fixture.sut().first()

        then()
        assertEquals(NotificationsStep.TO_DO, result)
    }

    @Test
    fun `is to do when permission is granted but booking notifications at work are off`() =
        runUnitTest {
            given()
            val fixture =
                Fixture(settings = stubNotificationSettings(isBusinessAppointmentsEnabled = false))

            whenn()
            val result = fixture.sut().first()

            then()
            assertEquals(NotificationsStep.TO_DO, result)
        }

    @Test
    fun `is to do when notification settings were never loaded`() = runUnitTest {
        given()
        val fixture = Fixture(settings = null)

        whenn()
        val result = fixture.sut().first()

        then()
        assertEquals(NotificationsStep.TO_DO, result)
    }

    @Test
    fun `is to do when permission was never asked`() = runUnitTest {
        given()
        val fixture = Fixture(permissionStatus = PermissionStatus.REQUESTABLE)

        whenn()
        val result = fixture.sut().first()

        then()
        assertEquals(NotificationsStep.TO_DO, result)
    }

    @Test
    fun `is turned off when permission is denied`() = runUnitTest {
        given()
        val fixture = Fixture(permissionStatus = PermissionStatus.DENIED)

        whenn()
        val result = fixture.sut().first()

        then()
        assertEquals(NotificationsStep.TURNED_OFF, result)
    }

    @Test
    fun `is skipped when skipped while permission is denied`() = runUnitTest {
        given()
        val fixture = Fixture(permissionStatus = PermissionStatus.DENIED, isSkipped = true)

        whenn()
        val result = fixture.sut().first()

        then()
        assertEquals(NotificationsStep.SKIPPED, result)
    }

    @Test
    fun `is skipped when skipped while push channel is off`() = runUnitTest {
        given()
        val fixture = Fixture(
            settings = stubNotificationSettings(isPushEnabled = false),
            isSkipped = true,
        )

        whenn()
        val result = fixture.sut().first()

        then()
        assertEquals(NotificationsStep.SKIPPED, result)
    }

    @Test
    fun `is done when notifications are turned on after the step was skipped`() = runUnitTest {
        given()
        val fixture = Fixture(isSkipped = true)

        whenn()
        val result = fixture.sut().first()

        then()
        assertEquals(NotificationsStep.DONE, result)
    }

    @Test
    fun `updates when permission gets granted`() = runUnitTest {
        given()
        val fixture = Fixture(permissionStatus = PermissionStatus.DENIED)
        val results = mutableListOf<NotificationsStep>()
        val job = launch(Dispatchers.Unconfined) { fixture.sut().collect { results.add(it) } }

        whenn()
        fixture.permission.statusFlow.value = PermissionStatus.GRANTED

        then()
        job.cancel()
        assertEquals(listOf(NotificationsStep.TURNED_OFF, NotificationsStep.DONE), results)
    }

    @Test
    fun `updates when the step gets skipped`() = runUnitTest {
        given()
        val fixture = Fixture(permissionStatus = PermissionStatus.REQUESTABLE)
        val isSkipped = MutableStateFlow(false)
        every { fixture.dataSource.observeNotificationsStepSkipped() } returns isSkipped
        val results = mutableListOf<NotificationsStep>()
        val job = launch(Dispatchers.Unconfined) { fixture.sut().collect { results.add(it) } }

        whenn()
        isSkipped.value = true

        then()
        job.cancel()
        assertEquals(listOf(NotificationsStep.TO_DO, NotificationsStep.SKIPPED), results)
    }
}
