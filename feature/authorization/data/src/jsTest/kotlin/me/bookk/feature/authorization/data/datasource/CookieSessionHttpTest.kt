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
import io.ktor.client.request.HttpRequestData
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.OutgoingContent
import io.ktor.http.contentType
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.protobuf.protobuf
import library.cache.api.PreferenceProvider
import me.bookk.core.data.dataSerializer
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.authorization.data.remote.model.TokenInfoResponse
import me.bookk.feature.authorization.data.remote.model.VerifyAccountCreationRequest
import me.bookk.feature.authorization.data.remote.model.VerifyAuthRequest
import me.bookk.feature.authorization.domain.datasource.authorization.SignInData
import me.bookk.feature.authorization.domain.datasource.registration.RegistrationData
import me.bookk.feature.authorization.domain.entity.AcceptedLegalDocuments
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.uuid.Uuid

class CookieSessionHttpTest {

    private class Fixture {
        val requests = mutableListOf<HttpRequestData>()
        val client = HttpClient(
            MockEngine { request ->
                requests += request
                respond(
                    dataSerializer.encodeToByteArray(
                        TokenInfoResponse.serializer(),
                        TokenInfoResponse("access", null),
                    ),
                    HttpStatusCode.OK,
                    headersOf(HttpHeaders.ContentType, ContentType.Application.ProtoBuf.toString()),
                )
            },
        ) {
            expectSuccess = true
            install(Resources)
            install(ContentNegotiation) { protobuf(dataSerializer) }
            defaultRequest { contentType(ContentType.Application.ProtoBuf) }
        }
        val provider = mock<PreferenceProvider>()

        init {
            every { provider.getEncrypted("authorization_prefs") } returns mock()
        }

        val authorization = CommonAuthorizationDataSource(client, client, provider, mock())
        val registration = CommonRegistrationDataSource(client)

        fun sentBody(): ByteArray {
            return (requests.single().body as OutgoingContent.ByteArrayContent).bytes()
        }
    }

    @Test
    fun `asks for a cookie session when signing in with a passkey in a browser`() = runUnitTest {
        given()
        val fixture = Fixture()
        val signIn = SignInData("request", SignInData.DeviceInfo(DEVICE_UUID, "Browser"), "{}")

        whenn()
        fixture.authorization.verifyAuthorization(signIn)

        then()
        val sent = dataSerializer.decodeFromByteArray(
            VerifyAuthRequest.serializer(),
            fixture.sentBody(),
        )
        assertEquals(true, sent.cookieSession)
    }

    @Test
    fun `asks for a cookie session when signing up with a passkey in a browser`() = runUnitTest {
        given()
        val fixture = Fixture()
        val registration = RegistrationData(
            requestId = "request",
            deviceInfo = RegistrationData.DeviceInfo(DEVICE_UUID, "Browser"),
            userInfo = RegistrationData.UserInfo("Ann Lee", "ann@example.com"),
            publicKeyCredentialJson = "{}",
            acceptedDocuments = AcceptedLegalDocuments(),
            verificationId = Uuid.parse("00000000-0000-0000-0000-0000000000a1"),
            emailCode = "123456",
        )

        whenn()
        fixture.registration.finishRegistration(registration)

        then()
        val sent = dataSerializer.decodeFromByteArray(
            VerifyAccountCreationRequest.serializer(),
            fixture.sentBody(),
        )
        assertEquals(true, sent.cookieSession)
    }

    private companion object {
        const val DEVICE_UUID = "00000000-0000-0000-0000-000000000001"
    }
}
