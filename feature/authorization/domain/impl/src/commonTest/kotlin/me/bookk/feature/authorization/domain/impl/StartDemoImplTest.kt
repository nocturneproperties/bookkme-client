package me.bookk.feature.authorization.domain.impl

import dev.mokkery.answering.returns
import dev.mokkery.answering.throws
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.matcher.matches
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.TimeZone
import library.device.api.DeviceFacade
import me.bookk.core.domain.entity.Error
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.authorization.domain.api.InitialAppDataFetch
import me.bookk.feature.authorization.domain.api.StartDemo
import me.bookk.feature.authorization.domain.datasource.AuthErrorCodes
import me.bookk.feature.authorization.domain.datasource.authorization.AuthorizationDataSource
import me.bookk.feature.authorization.domain.datasource.device.DeviceDataSource
import me.bookk.feature.authorization.domain.entity.AcceptedLegalDocuments
import me.bookk.feature.authorization.domain.entity.DemoBusinessKind
import me.bookk.feature.authorization.domain.entity.TokenInfo
import me.bookk.feature.business.domain.api.business.AwaitDemoBusiness
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

@OptIn(ExperimentalCoroutinesApi::class)
class StartDemoImplTest {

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
        val tokenInfo = TokenInfo("access", "refresh")
        val deviceDataSource = mock<DeviceDataSource> {
            everySuspend { getOrCreateDeviceUUID() } returns "device-uuid"
        }
        val deviceFacade = mock<DeviceFacade> {
            every { getDeviceName() } returns "Pixel 9"
        }
        val authorizationDataSource = mock<AuthorizationDataSource> {
            everySuspend { startDemo(any()) } returns tokenInfo
            everySuspend { saveAuthorizationTokens(any()) } returns Unit
            everySuspend { invalidateClientTokens() } returns Unit
            everySuspend { setAuthorizationStatus(any()) } returns Unit
        }
        val awaitDemoBusiness = mock<AwaitDemoBusiness> {
            everySuspend { invoke(any()) } returns Unit
        }
        val initialAppDataFetch = mock<InitialAppDataFetch> {
            everySuspend { rawFetch() } returns Unit
        }
        val sut = StartDemoImpl(
            deviceDataSource,
            deviceFacade,
            authorizationDataSource,
            awaitDemoBusiness,
            initialAppDataFetch,
        )

        fun stubRejection(errorCode: Int) {
            everySuspend { authorizationDataSource.startDemo(any()) } throws
                Error.BusinessError(errorCode, "rejected")
        }
    }

    private val documents = AcceptedLegalDocuments("2026-01", "2026-02", "2026-03")

    @Test
    fun `sends the device, accepted documents, time zone and business kind`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut(documents, DemoBusinessKind.BEAUTY)

        then()
        verifySuspend {
            fixture.authorizationDataSource.startDemo(
                matches({ "demo start data" }) {
                    it.deviceInfo.deviceUUID == "device-uuid" &&
                        it.deviceInfo.deviceName == "Pixel 9" &&
                        it.acceptedDocuments == documents &&
                        it.timeZone == TimeZone.currentSystemDefault() &&
                        it.businessKind == DemoBusinessKind.BEAUTY
                },
            )
        }
    }

    @Test
    fun `sends no business kind when none was picked`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut(documents, null)

        then()
        verifySuspend {
            fixture.authorizationDataSource.startDemo(
                matches({ "no business kind" }) { it.businessKind == null },
            )
        }
    }

    @Test
    fun `waits for the sample business before fetching the app data and signing in`() =
        runUnitTest {
            given()
            val fixture = Fixture()

            whenn()
            fixture.sut(documents, null)

            then()
            verifySuspend(VerifyMode.order) {
                fixture.authorizationDataSource.saveAuthorizationTokens(fixture.tokenInfo)
                fixture.authorizationDataSource.invalidateClientTokens()
                fixture.awaitDemoBusiness(hasSampleData = true)
                fixture.initialAppDataFetch.rawFetch()
                fixture.authorizationDataSource.setAuthorizationStatus(true)
            }
        }

    @Test
    fun `does not wait for sample data when the demo starts empty`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut(documents, DemoBusinessKind.EMPTY)

        then()
        verifySuspend(VerifyMode.order) {
            fixture.awaitDemoBusiness(hasSampleData = false)
            fixture.initialAppDataFetch.rawFetch()
        }
    }

    @Test
    fun `throws Unavailable when no demo can be started right now`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubRejection(AuthErrorCodes.DEMO_UNAVAILABLE)

        whenn()
        then()
        assertFailsWith<StartDemo.Error.Unavailable> { fixture.sut(documents, null) }
    }

    @Test
    fun `throws AccountCreationFailed when the demo account cannot be created`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubRejection(AuthErrorCodes.ACCOUNT_CREATION_FAILED)

        whenn()
        then()
        assertFailsWith<StartDemo.Error.AccountCreationFailed> { fixture.sut(documents, null) }
    }

    @Test
    fun `throws LegalDocumentVersionUnknown when an accepted version is not published`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            fixture.stubRejection(AuthErrorCodes.LEGAL_DOCUMENT_VERSION_UNKNOWN)

            whenn()
            then()
            assertFailsWith<StartDemo.Error.LegalDocumentVersionUnknown> {
                fixture.sut(documents, null)
            }
        }

    @Test
    fun `throws LegalDocumentsNotAccepted when a document in effect is not accepted`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            fixture.stubRejection(AuthErrorCodes.LEGAL_DOCUMENTS_NOT_ACCEPTED)

            whenn()
            then()
            assertFailsWith<StartDemo.Error.LegalDocumentsNotAccepted> {
                fixture.sut(documents, null)
            }
        }

    @Test
    fun `rethrows an unrecognised business error`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubRejection(999)

        whenn()
        val error = assertFailsWith<Error.BusinessError> { fixture.sut(documents, null) }

        then()
        assertEquals(999, error.errorCode)
    }

    @Test
    fun `rethrows a connection error`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.authorizationDataSource.startDemo(any()) } throws
            Error.NoConnectionError(RuntimeException())

        whenn()
        then()
        assertFailsWith<Error.NoConnectionError> { fixture.sut(documents, null) }
    }

    @Test
    fun `stays signed out when the demo is rejected`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubRejection(AuthErrorCodes.DEMO_UNAVAILABLE)

        whenn()
        assertFailsWith<StartDemo.Error.Unavailable> { fixture.sut(documents, null) }

        then()
        verifySuspend(VerifyMode.not) {
            fixture.authorizationDataSource.saveAuthorizationTokens(any())
        }
        verifySuspend(VerifyMode.not) {
            fixture.authorizationDataSource.setAuthorizationStatus(any())
        }
    }

    @Test
    fun `stays signed out when the app data cannot be fetched`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.initialAppDataFetch.rawFetch() } throws
            Error.NoConnectionError(RuntimeException())

        whenn()
        assertFailsWith<Error.NoConnectionError> { fixture.sut(documents, null) }

        then()
        verifySuspend(VerifyMode.not) {
            fixture.authorizationDataSource.setAuthorizationStatus(any())
        }
    }
}
