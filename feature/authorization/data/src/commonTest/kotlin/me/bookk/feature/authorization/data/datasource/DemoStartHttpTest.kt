package me.bookk.feature.authorization.data.datasource

import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.mock
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.resources.Resources
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.OutgoingContent
import io.ktor.http.contentType
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.protobuf.protobuf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.TimeZone
import library.cache.api.PreferenceProvider
import library.cache.api.Preferences
import me.bookk.core.data.dataSerializer
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.authorization.data.remote.model.DemoStartRequestRemote
import me.bookk.feature.authorization.data.remote.model.TokenInfoResponse
import me.bookk.feature.authorization.domain.datasource.authorization.DemoStartData
import me.bookk.feature.authorization.domain.datasource.authorization.SignInData
import me.bookk.feature.authorization.domain.entity.AcceptedLegalDocuments
import me.bookk.feature.authorization.domain.entity.DemoBusinessKind
import me.bookk.feature.authorization.domain.entity.TokenInfo
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

@OptIn(ExperimentalCoroutinesApi::class)
class DemoStartHttpTest {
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
        val provider = mock<PreferenceProvider>()
        val preferences = mock<Preferences>()
        var path: String? = null
        var request: DemoStartRequestRemote? = null
        val client = HttpClient(
            MockEngine {
                path = it.url.encodedPath
                request = dataSerializer.decodeFromByteArray(
                    DemoStartRequestRemote.serializer(),
                    (it.body as OutgoingContent.ByteArrayContent).bytes(),
                )
                respond(
                    dataSerializer.encodeToByteArray(
                        TokenInfoResponse.serializer(),
                        TokenInfoResponse("access", "refresh"),
                    ),
                    HttpStatusCode.OK,
                    headersOf(HttpHeaders.ContentType, ContentType.Application.ProtoBuf.toString()),
                )
            },
        ) {
            install(Resources)
            install(ContentNegotiation) { protobuf(dataSerializer) }
            defaultRequest { contentType(ContentType.Application.ProtoBuf) }
        }

        init {
            every { provider.getEncrypted("authorization_prefs") } returns preferences
        }

        val sut = CommonAuthorizationDataSource(client, client, provider, mock())
    }

    private fun demoStart(businessKind: DemoBusinessKind? = null): DemoStartData {
        return DemoStartData(
            deviceInfo = SignInData.DeviceInfo("device-uuid", "Pixel 9"),
            acceptedDocuments = AcceptedLegalDocuments("2026-01", "2026-02", "2026-03"),
            timeZone = TimeZone.of("Europe/Warsaw"),
            businessKind = businessKind,
        )
    }

    @Test
    fun `posts the device to the demo route and returns its tokens`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val result = fixture.sut.startDemo(demoStart())

        then()
        assertEquals("/api/auth/demo", fixture.path)
        assertEquals("device-uuid", fixture.request?.deviceInfo?.deviceUUID)
        assertEquals("Pixel 9", fixture.request?.deviceInfo?.deviceName)
        assertEquals(TokenInfo("access", "refresh"), result)
    }

    @Test
    fun `sends the accepted document versions and the time zone`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut.startDemo(demoStart())

        then()
        assertEquals("2026-01", fixture.request?.acceptedDocuments?.privacyPolicy)
        assertEquals("2026-02", fixture.request?.acceptedDocuments?.termsOfService)
        assertEquals("2026-03", fixture.request?.acceptedDocuments?.dataProcessingAgreement)
        assertEquals(TimeZone.of("Europe/Warsaw"), fixture.request?.timeZone)
    }

    @Test
    fun `leaves the business kind out when none was picked`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut.startDemo(demoStart(businessKind = null))

        then()
        assertNull(fixture.request?.businessKind)
    }

    @Test
    fun `sends every picked business kind`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sent = DemoBusinessKind.entries.map {
            fixture.sut.startDemo(demoStart(businessKind = it))
            fixture.request?.businessKind?.name
        }

        then()
        assertEquals(DemoBusinessKind.entries.map { it.name }, sent)
    }
}
