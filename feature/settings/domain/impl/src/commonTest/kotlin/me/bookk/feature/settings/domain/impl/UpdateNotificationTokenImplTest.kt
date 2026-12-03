package me.bookk.feature.settings.domain.impl

import dev.mokkery.answering.calls
import dev.mokkery.answering.returns
import dev.mokkery.answering.throws
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.setMain
import library.permissions.api.PermissionChecker
import library.permissions.api.PermissionManager
import library.permissions.api.PermissionStatus
import library.permissions.api.PermissionType
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.authorization.domain.datasource.device.DeviceDataSource
import me.bookk.feature.settings.domain.api.entity.Device
import me.bookk.feature.settings.domain.api.entity.SyncedNotificationToken
import me.bookk.feature.settings.domain.datasource.NotificationSettingsDataSource
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

class UpdateNotificationTokenImplTest {

    private companion object {
        val NOW = Instant.parse("2026-12-03T12:00:00Z")
    }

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
        var synced: SyncedNotificationToken? = null,
    ) {
        val notificationSettingsDataSource = mock<NotificationSettingsDataSource> {
            everySuspend { getSyncedNotificationToken() } calls { synced }
            everySuspend { saveSyncedNotificationToken(any()) } calls
                { (marker: SyncedNotificationToken) -> synced = marker }
        }
        val deviceDataSource = mock<DeviceDataSource>()
        val permission = mock<PermissionChecker> {
            every { type } returns PermissionType.NOTIFICATIONS
            everySuspend { status() } returns permissionStatus
        }
        val sut = UpdateNotificationTokenImpl(
            notificationSettingsDataSource,
            deviceDataSource,
            PermissionManager(
                checkers = mapOf(PermissionType.NOTIFICATIONS to permission),
                fallbackChecker = permission,
            ),
            object : Clock {
                override fun now(): Instant {
                    return NOW
                }
            },
        )

        fun stubUpload(deviceUuid: String = "device-uuid") {
            everySuspend { deviceDataSource.getOrCreateDeviceUUID() } returns deviceUuid
            everySuspend {
                notificationSettingsDataSource.updateNotificationToken(any(), any())
            } returns Device.stub()
        }

        fun stubRemove(deviceUuid: String = "device-uuid") {
            everySuspend { deviceDataSource.getOrCreateDeviceUUID() } returns deviceUuid
            everySuspend { notificationSettingsDataSource.removeNotificationToken(any()) } returns
                Unit
        }

        fun stubSave() {
            everySuspend { notificationSettingsDataSource.saveNotificationToken(any()) } returns
                Unit
        }
    }

    @Test
    fun `uploads the issued token for the current device`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubSave()
        fixture.stubUpload(deviceUuid = "device-uuid")

        whenn()
        fixture.sut("fcm-token")

        then()
        verifySuspend(VerifyMode.exactly(1)) {
            fixture.notificationSettingsDataSource.updateNotificationToken(
                "device-uuid",
                "fcm-token",
            )
        }
    }

    @Test
    fun `keeps the issued token for later uploads`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubSave()
        fixture.stubUpload()

        whenn()
        fixture.sut("fcm-token")

        then()
        verifySuspend(VerifyMode.exactly(1)) {
            fixture.notificationSettingsDataSource.saveNotificationToken("fcm-token")
        }
    }

    @Test
    fun `keeps the issued token when the upload fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubSave()
        everySuspend { fixture.deviceDataSource.getOrCreateDeviceUUID() } returns "device-uuid"
        everySuspend {
            fixture.notificationSettingsDataSource.updateNotificationToken(any(), any())
        } throws IllegalStateException("network unavailable")

        whenn()
        runCatching { fixture.sut("fcm-token") }

        then()
        verifySuspend(VerifyMode.exactly(1)) {
            fixture.notificationSettingsDataSource.saveNotificationToken("fcm-token")
        }
    }

    @Test
    fun `rethrows when the upload of the issued token fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubSave()
        everySuspend { fixture.deviceDataSource.getOrCreateDeviceUUID() } returns "device-uuid"
        everySuspend {
            fixture.notificationSettingsDataSource.updateNotificationToken(any(), any())
        } throws IllegalStateException("network unavailable")

        whenn()
        val result = runCatching { fixture.sut("fcm-token") }

        then()
        assertFailsWith<IllegalStateException> { result.getOrThrow() }
    }

    @Test
    fun `does nothing when no token was issued`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.notificationSettingsDataSource.getNotificationToken() } returns null

        whenn()
        fixture.sut()

        then()
        verifySuspend(VerifyMode.exactly(0)) {
            fixture.notificationSettingsDataSource.updateNotificationToken(any(), any())
        }
    }

    @Test
    fun `uploads the stored token again`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend {
            fixture.notificationSettingsDataSource.getNotificationToken()
        } returns "stored-fcm-token"
        fixture.stubUpload(deviceUuid = "device-uuid")

        whenn()
        fixture.sut()

        then()
        verifySuspend(VerifyMode.exactly(1)) {
            fixture.notificationSettingsDataSource.updateNotificationToken(
                "device-uuid",
                "stored-fcm-token",
            )
        }
    }

    @Test
    fun `rethrows when the upload of the stored token fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend {
            fixture.notificationSettingsDataSource.getNotificationToken()
        } returns "stored-fcm-token"
        everySuspend { fixture.deviceDataSource.getOrCreateDeviceUUID() } returns "device-uuid"
        everySuspend {
            fixture.notificationSettingsDataSource.updateNotificationToken(any(), any())
        } throws IllegalStateException("network unavailable")

        whenn()
        val result = runCatching { fixture.sut() }

        then()
        assertFailsWith<IllegalStateException> { result.getOrThrow() }
    }

    @Test
    fun `uploads the stored token when the background data fetch runs`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend {
            fixture.notificationSettingsDataSource.getNotificationToken()
        } returns "stored-fcm-token"
        fixture.stubUpload(deviceUuid = "device-uuid")

        whenn()
        fixture.sut.doOnBackgroundDataFetch()

        then()
        verifySuspend(VerifyMode.exactly(1)) {
            fixture.notificationSettingsDataSource.updateNotificationToken(
                "device-uuid",
                "stored-fcm-token",
            )
        }
    }

    @Test
    fun `removes the token of the current device when notifications are not allowed`() =
        runUnitTest {
            given()
            val fixture = Fixture(PermissionStatus.DENIED)
            everySuspend {
                fixture.notificationSettingsDataSource.getNotificationToken()
            } returns "stored-fcm-token"
            fixture.stubRemove(deviceUuid = "device-uuid")

            whenn()
            fixture.sut()

            then()
            verifySuspend(VerifyMode.exactly(1)) {
                fixture.notificationSettingsDataSource.removeNotificationToken("device-uuid")
            }
        }

    @Test
    fun `does not upload the stored token when notifications are not allowed`() = runUnitTest {
        given()
        val fixture = Fixture(PermissionStatus.REQUESTABLE)
        everySuspend {
            fixture.notificationSettingsDataSource.getNotificationToken()
        } returns "stored-fcm-token"
        fixture.stubRemove()

        whenn()
        fixture.sut()

        then()
        verifySuspend(VerifyMode.exactly(0)) {
            fixture.notificationSettingsDataSource.updateNotificationToken(any(), any())
        }
    }

    @Test
    fun `keeps an issued token without uploading it when notifications are not allowed`() =
        runUnitTest {
            given()
            val fixture = Fixture(PermissionStatus.DENIED)
            fixture.stubSave()
            fixture.stubRemove()

            whenn()
            fixture.sut("fcm-token")

            then()
            verifySuspend(VerifyMode.exactly(1)) {
                fixture.notificationSettingsDataSource.saveNotificationToken("fcm-token")
                fixture.notificationSettingsDataSource.removeNotificationToken("device-uuid")
            }
            verifySuspend(VerifyMode.exactly(0)) {
                fixture.notificationSettingsDataSource.updateNotificationToken(any(), any())
            }
        }

    @Test
    fun `does not remove anything when no token was issued`() = runUnitTest {
        given()
        val fixture = Fixture(PermissionStatus.DENIED)
        everySuspend { fixture.notificationSettingsDataSource.getNotificationToken() } returns null

        whenn()
        fixture.sut()

        then()
        verifySuspend(VerifyMode.exactly(0)) {
            fixture.notificationSettingsDataSource.removeNotificationToken(any())
        }
    }

    @Test
    fun `does not upload the token again when the backend already holds it for this device`() =
        runUnitTest {
            given()
            val fixture = Fixture(
                synced = SyncedNotificationToken(
                    deviceUuid = "device-uuid",
                    token = "fcm-token",
                    syncedAt = NOW,
                ),
            )
            everySuspend {
                fixture.notificationSettingsDataSource.getNotificationToken()
            } returns "fcm-token"
            fixture.stubUpload(deviceUuid = "device-uuid")

            whenn()
            fixture.sut()

            then()
            verifySuspend(VerifyMode.exactly(0)) {
                fixture.notificationSettingsDataSource.updateNotificationToken(any(), any())
            }
        }

    @Test
    fun `does not upload an issued token the backend already holds for this device`() =
        runUnitTest {
            given()
            val fixture = Fixture(
                synced = SyncedNotificationToken(
                    deviceUuid = "device-uuid",
                    token = "fcm-token",
                    syncedAt = NOW,
                ),
            )
            fixture.stubSave()
            fixture.stubUpload(deviceUuid = "device-uuid")

            whenn()
            fixture.sut("fcm-token")

            then()
            verifySuspend(VerifyMode.exactly(0)) {
                fixture.notificationSettingsDataSource.updateNotificationToken(any(), any())
            }
        }

    @Test
    fun `does not remove the token again when the backend already has none for this device`() =
        runUnitTest {
            given()
            val fixture = Fixture(
                permissionStatus = PermissionStatus.DENIED,
                synced = SyncedNotificationToken(
                    deviceUuid = "device-uuid",
                    token = null,
                    syncedAt = NOW,
                ),
            )
            everySuspend {
                fixture.notificationSettingsDataSource.getNotificationToken()
            } returns "fcm-token"
            fixture.stubRemove(deviceUuid = "device-uuid")

            whenn()
            fixture.sut()

            then()
            verifySuspend(VerifyMode.exactly(0)) {
                fixture.notificationSettingsDataSource.removeNotificationToken(any())
            }
        }

    @Test
    fun `uploads a token that differs from the one the backend holds`() = runUnitTest {
        given()
        val fixture = Fixture(
            synced = SyncedNotificationToken(
                deviceUuid = "device-uuid",
                token = "old-fcm-token",
                syncedAt = NOW,
            ),
        )
        fixture.stubSave()
        fixture.stubUpload(deviceUuid = "device-uuid")

        whenn()
        fixture.sut("new-fcm-token")

        then()
        verifySuspend(VerifyMode.exactly(1)) {
            fixture.notificationSettingsDataSource.updateNotificationToken(
                "device-uuid",
                "new-fcm-token",
            )
        }
    }

    @Test
    fun `uploads the token when it was synced for another device`() = runUnitTest {
        given()
        val fixture = Fixture(
            synced = SyncedNotificationToken(
                deviceUuid = "old-device-uuid",
                token = "fcm-token",
                syncedAt = NOW,
            ),
        )
        everySuspend {
            fixture.notificationSettingsDataSource.getNotificationToken()
        } returns "fcm-token"
        fixture.stubUpload(deviceUuid = "device-uuid")

        whenn()
        fixture.sut()

        then()
        verifySuspend(VerifyMode.exactly(1)) {
            fixture.notificationSettingsDataSource.updateNotificationToken(
                "device-uuid",
                "fcm-token",
            )
        }
    }

    @Test
    fun `uploads the token again once notifications are allowed after a removal`() = runUnitTest {
        given()
        val fixture = Fixture(
            synced = SyncedNotificationToken(
                deviceUuid = "device-uuid",
                token = null,
                syncedAt = NOW,
            ),
        )
        everySuspend {
            fixture.notificationSettingsDataSource.getNotificationToken()
        } returns "fcm-token"
        fixture.stubUpload(deviceUuid = "device-uuid")

        whenn()
        fixture.sut()

        then()
        verifySuspend(VerifyMode.exactly(1)) {
            fixture.notificationSettingsDataSource.updateNotificationToken(
                "device-uuid",
                "fcm-token",
            )
        }
    }

    @Test
    fun `remembers the uploaded token of this device`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubSave()
        fixture.stubUpload(deviceUuid = "device-uuid")

        whenn()
        fixture.sut("fcm-token")

        then()
        assertEquals(
            SyncedNotificationToken(
                deviceUuid = "device-uuid",
                token = "fcm-token",
                syncedAt = NOW,
            ),
            fixture.synced,
        )
    }

    @Test
    fun `remembers that this device has no token after the removal`() = runUnitTest {
        given()
        val fixture = Fixture(PermissionStatus.DENIED)
        everySuspend {
            fixture.notificationSettingsDataSource.getNotificationToken()
        } returns "fcm-token"
        fixture.stubRemove(deviceUuid = "device-uuid")

        whenn()
        fixture.sut()

        then()
        assertEquals(
            SyncedNotificationToken(
                deviceUuid = "device-uuid",
                token = null,
                syncedAt = NOW,
            ),
            fixture.synced,
        )
    }

    @Test
    fun `does not remember a token whose upload failed`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubSave()
        everySuspend { fixture.deviceDataSource.getOrCreateDeviceUUID() } returns "device-uuid"
        everySuspend {
            fixture.notificationSettingsDataSource.updateNotificationToken(any(), any())
        } throws IllegalStateException("network unavailable")

        whenn()
        runCatching { fixture.sut("fcm-token") }

        then()
        assertNull(fixture.synced)
    }

    @Test
    fun `uploads the token once when two syncs overlap`() = runUnitTest {
        given()
        val fixture = Fixture()
        val uploaded = CompletableDeferred<Unit>()
        everySuspend {
            fixture.notificationSettingsDataSource.getNotificationToken()
        } returns "fcm-token"
        everySuspend { fixture.deviceDataSource.getOrCreateDeviceUUID() } returns "device-uuid"
        everySuspend {
            fixture.notificationSettingsDataSource.updateNotificationToken(any(), any())
        } calls {
            uploaded.await()
            Device.stub()
        }

        whenn()
        val first = launch { fixture.sut() }
        val second = launch { fixture.sut.doOnBackgroundDataFetch() }
        runCurrent()
        uploaded.complete(Unit)
        first.join()
        second.join()

        then()
        verifySuspend(VerifyMode.exactly(1)) {
            fixture.notificationSettingsDataSource.updateNotificationToken(any(), any())
        }
    }

    @Test
    fun `uploads the token again once a week has passed since the last sync`() = runUnitTest {
        given()
        val fixture = Fixture(
            synced = SyncedNotificationToken(
                deviceUuid = "device-uuid",
                token = "fcm-token",
                syncedAt = NOW - 7.days,
            ),
        )
        everySuspend {
            fixture.notificationSettingsDataSource.getNotificationToken()
        } returns "fcm-token"
        fixture.stubUpload(deviceUuid = "device-uuid")

        whenn()
        fixture.sut()

        then()
        verifySuspend(VerifyMode.exactly(1)) {
            fixture.notificationSettingsDataSource.updateNotificationToken(
                "device-uuid",
                "fcm-token",
            )
        }
    }

    @Test
    fun `removes the token again once a week has passed since the last sync`() = runUnitTest {
        given()
        val fixture = Fixture(
            permissionStatus = PermissionStatus.DENIED,
            synced = SyncedNotificationToken(
                deviceUuid = "device-uuid",
                token = null,
                syncedAt = NOW - 7.days,
            ),
        )
        everySuspend {
            fixture.notificationSettingsDataSource.getNotificationToken()
        } returns "fcm-token"
        fixture.stubRemove(deviceUuid = "device-uuid")

        whenn()
        fixture.sut()

        then()
        verifySuspend(VerifyMode.exactly(1)) {
            fixture.notificationSettingsDataSource.removeNotificationToken("device-uuid")
        }
    }

    @Test
    fun `does not upload the token again within a week of the last sync`() = runUnitTest {
        given()
        val fixture = Fixture(
            synced = SyncedNotificationToken(
                deviceUuid = "device-uuid",
                token = "fcm-token",
                syncedAt = NOW - 7.days + 1.hours,
            ),
        )
        everySuspend {
            fixture.notificationSettingsDataSource.getNotificationToken()
        } returns "fcm-token"
        fixture.stubUpload(deviceUuid = "device-uuid")

        whenn()
        fixture.sut()

        then()
        verifySuspend(VerifyMode.exactly(0)) {
            fixture.notificationSettingsDataSource.updateNotificationToken(any(), any())
        }
    }

    @Test
    fun `remembers when the token was synced`() = runUnitTest {
        given()
        val fixture = Fixture(
            synced = SyncedNotificationToken(
                deviceUuid = "device-uuid",
                token = "fcm-token",
                syncedAt = NOW - 8.days,
            ),
        )
        everySuspend {
            fixture.notificationSettingsDataSource.getNotificationToken()
        } returns "fcm-token"
        fixture.stubUpload(deviceUuid = "device-uuid")

        whenn()
        fixture.sut()

        then()
        assertEquals(NOW, fixture.synced?.syncedAt)
    }
}
