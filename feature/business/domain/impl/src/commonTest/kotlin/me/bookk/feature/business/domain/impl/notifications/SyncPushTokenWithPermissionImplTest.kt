package me.bookk.feature.business.domain.impl.notifications

import dev.mokkery.answering.returns
import dev.mokkery.answering.throws
import dev.mokkery.everySuspend
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import library.permissions.api.PermissionStatus
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.business.domain.impl.FakeNotificationPermission
import me.bookk.feature.settings.domain.api.UpdateNotificationToken
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class SyncPushTokenWithPermissionImplTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private class SyncFailure : Exception()

    private class Fixture {
        val permission = FakeNotificationPermission(PermissionStatus.GRANTED)
        val updateNotificationToken = mock<UpdateNotificationToken> {
            everySuspend { invoke() } returns Unit
        }
        val sut = SyncPushTokenWithPermissionImpl(
            permission.asManager(),
            updateNotificationToken,
        )
    }

    @Test
    fun `syncs the push token when observed`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut().first()

        then()
        verifySuspend(VerifyMode.exactly(1)) { fixture.updateNotificationToken() }
    }

    @Test
    fun `syncs the push token again when the permission changes`() = runUnitTest {
        given()
        val fixture = Fixture()
        val job = launch(Dispatchers.Unconfined) { fixture.sut().collect {} }

        whenn()
        fixture.permission.statusFlow.value = PermissionStatus.DENIED

        then()
        job.cancel()
        verifySuspend(VerifyMode.exactly(2)) { fixture.updateNotificationToken() }
    }

    @Test
    fun `keeps observing when a sync fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.updateNotificationToken() } throws SyncFailure()
        val results = mutableListOf<Unit>()
        val job = launch(Dispatchers.Unconfined) { fixture.sut().collect { results.add(it) } }

        whenn()
        fixture.permission.statusFlow.value = PermissionStatus.DENIED

        then()
        job.cancel()
        assertEquals(2, results.size)
    }
}
