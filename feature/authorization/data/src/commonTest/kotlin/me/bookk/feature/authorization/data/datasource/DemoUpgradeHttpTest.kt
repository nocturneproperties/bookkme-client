package me.bookk.feature.authorization.data.datasource

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.MockRequestHandler
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.HttpRequestRetry
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.resources.Resources
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.OutgoingContent
import io.ktor.http.contentType
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.protobuf.protobuf
import kotlinx.serialization.KSerializer
import me.bookk.core.data.BusinessServerError
import me.bookk.core.data.dataSerializer
import me.bookk.core.domain.entity.Error
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.authorization.data.remote.model.DemoUpgradeFinishRequestRemote
import me.bookk.feature.authorization.data.remote.model.DemoUpgradeStartRequestRemote
import me.bookk.feature.authorization.data.remote.model.EmailVerificationStartedRemote
import me.bookk.feature.authorization.data.remote.model.SignUpChallengeResponseRemote
import me.bookk.feature.authorization.data.remote.model.TokenInfoResponse
import me.bookk.feature.authorization.domain.datasource.AuthErrorCodes
import me.bookk.feature.authorization.domain.datasource.demo.DemoUpgradeData
import me.bookk.feature.authorization.domain.entity.TokenInfo
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.time.Instant
import kotlin.uuid.Uuid

class DemoUpgradeHttpTest {

    private class Fixture(
        handler: MockRequestHandler,
    ) {
        val signedInRequests = mutableListOf<HttpRequestData>()
        val noAuthRequests = mutableListOf<HttpRequestData>()
        val sut = CommonDemoUpgradeDataSource(
            httpClient = client(signedInRequests, handler),
            noAuthHttpClient = client(noAuthRequests, handler),
        )

        private fun client(
            requests: MutableList<HttpRequestData>,
            handler: MockRequestHandler,
        ): HttpClient {
            return HttpClient(
                MockEngine { request ->
                    requests += request
                    handler(request)
                },
            ) {
                expectSuccess = true
                install(Resources)
                install(ContentNegotiation) { protobuf(dataSerializer) }
                install(HttpRequestRetry) {
                    retryOnServerErrors(maxRetries = 3)
                    delayMillis { 0 }
                }
                defaultRequest { contentType(ContentType.Application.ProtoBuf) }
            }
        }
    }

    private val verificationId = Uuid.parse("7f0c2a4e-0b6a-4a53-9f0e-0d6f3d1f0a11")
    private val expiresAt = Instant.parse("2026-12-22T10:10:00Z")
    private val resendAvailableAt = Instant.parse("2026-12-22T10:01:00Z")

    private fun upgradeData(refreshToken: String? = null): DemoUpgradeData {
        return DemoUpgradeData(
            requestId = "request-id",
            publicKeyCredentialJson = "{attestation}",
            verificationId = verificationId,
            emailCode = "123456",
            name = "Jane Doe",
            refreshToken = refreshToken,
        )
    }

    @Test
    fun `asks for the code with the signed-in client while the demo runs`() = runUnitTest {
        given()
        val fixture = Fixture { respondChallenge() }

        whenn()
        val challenge = fixture.sut.startUpgrade("Jane Doe", "jane@example.com", null)

        then()
        val request = fixture.signedInRequests.single()
        val body = request.decodeBody(DemoUpgradeStartRequestRemote.serializer())
        assertEquals("/api/auth/demo/upgrade/challenge", request.url.encodedPath)
        assertEquals("Jane Doe" to "jane@example.com", body.name to body.email)
        assertNull(body.refreshToken)
        assertEquals(0, fixture.noAuthRequests.size)
        assertEquals("request-id", challenge.requestId)
        assertEquals("handle", challenge.userHandle)
        assertEquals(verificationId, challenge.emailVerification.id)
        assertEquals(resendAvailableAt, challenge.emailVerification.resendAvailableAt)
    }

    @Test
    fun `asks for the code with the refresh token and no authorization after the demo ended`() =
        runUnitTest {
            given()
            val fixture = Fixture { respondChallenge() }

            whenn()
            fixture.sut.startUpgrade("Jane Doe", "jane@example.com", "refresh")

            then()
            val request = fixture.noAuthRequests.single()
            val body = request.decodeBody(DemoUpgradeStartRequestRemote.serializer())
            assertEquals("/api/auth/demo/upgrade/challenge", request.url.encodedPath)
            assertEquals("refresh", body.refreshToken)
            assertNull(request.headers[HttpHeaders.Authorization])
            assertEquals(0, fixture.signedInRequests.size)
        }

    @Test
    fun `finishes the upgrade with the signed-in client while the demo runs`() = runUnitTest {
        given()
        val fixture = Fixture { respondTokens() }

        whenn()
        val tokens = fixture.sut.finishUpgrade(upgradeData())

        then()
        val request = fixture.signedInRequests.single()
        val body = request.decodeBody(DemoUpgradeFinishRequestRemote.serializer())
        assertEquals("/api/auth/demo/upgrade", request.url.encodedPath)
        assertEquals("request-id", body.requestId)
        assertEquals("{attestation}", body.publicKeyCredentialJson)
        assertEquals(verificationId, body.verificationId)
        assertEquals("123456", body.emailCode)
        assertEquals("Jane Doe", body.name)
        assertNull(body.refreshToken)
        assertEquals(0, fixture.noAuthRequests.size)
        assertEquals(TokenInfo("access", "refresh-2"), tokens)
    }

    @Test
    fun `finishes the upgrade with the refresh token and no authorization after the demo ended`() =
        runUnitTest {
            given()
            val fixture = Fixture { respondTokens() }

            whenn()
            fixture.sut.finishUpgrade(upgradeData(refreshToken = "refresh"))

            then()
            val request = fixture.noAuthRequests.single()
            val body = request.decodeBody(DemoUpgradeFinishRequestRemote.serializer())
            assertEquals("/api/auth/demo/upgrade", request.url.encodedPath)
            assertEquals("refresh", body.refreshToken)
            assertNull(request.headers[HttpHeaders.Authorization])
            assertEquals(0, fixture.signedInRequests.size)
        }

    @Test
    fun `sends a failed upgrade without authorization once because its code works only once`() =
        runUnitTest {
            given()
            val fixture = Fixture { respond(ByteArray(0), HttpStatusCode.InternalServerError) }

            whenn()
            assertFailsWith<Error.InternalServerError> {
                fixture.sut.finishUpgrade(upgradeData(refreshToken = "refresh"))
            }

            then()
            assertEquals(1, fixture.noAuthRequests.size)
        }

    @Test
    fun `reports a demo that can no longer be kept by its error code`() = runUnitTest {
        given()
        val fixture = Fixture { respondUnauthorized(AuthErrorCodes.DEMO_EXPIRED) }

        whenn()
        val failures = listOf(
            assertFailsWith<Error.BusinessError> {
                fixture.sut.startUpgrade("Jane Doe", "jane@example.com", "refresh")
            },
            assertFailsWith<Error.BusinessError> {
                fixture.sut.finishUpgrade(upgradeData(refreshToken = "refresh"))
            },
        )

        then()
        assertEquals(
            listOf(AuthErrorCodes.DEMO_EXPIRED, AuthErrorCodes.DEMO_EXPIRED),
            failures.map { it.errorCode },
        )
    }

    @Test
    fun `reports an unknown session as unauthorized`() = runUnitTest {
        given()
        val fixture = Fixture { respondUnauthorized(INVALID_CREDENTIALS) }

        whenn()
        val failure = runCatching {
            fixture.sut.startUpgrade("Jane Doe", "jane@example.com", "refresh")
        }.exceptionOrNull()

        then()
        assertEquals(Error.Unauthorized::class, failure!!::class)
    }

    private fun <T> HttpRequestData.decodeBody(serializer: KSerializer<T>): T {
        return dataSerializer.decodeFromByteArray(
            serializer,
            (body as OutgoingContent.ByteArrayContent).bytes(),
        )
    }

    private fun MockRequestHandleScope.respondChallenge(): HttpResponseData {
        return respondProtobuf(
            SignUpChallengeResponseRemote.serializer(),
            SignUpChallengeResponseRemote(
                requestId = "request-id",
                challenge = "challenge",
                challengeJson = "{challenge}",
                userHandle = "handle",
                displayName = "Jane Doe",
                emailVerification = EmailVerificationStartedRemote(
                    verificationId = verificationId,
                    expiresAt = expiresAt,
                    resendAvailableAt = resendAvailableAt,
                ),
            ),
        )
    }

    private fun MockRequestHandleScope.respondTokens(): HttpResponseData {
        return respondProtobuf(
            TokenInfoResponse.serializer(),
            TokenInfoResponse("access", "refresh-2"),
        )
    }

    private fun MockRequestHandleScope.respondUnauthorized(errorCode: Int): HttpResponseData {
        return respondProtobuf(
            BusinessServerError.serializer(),
            BusinessServerError(errorCode, "refused"),
            HttpStatusCode.Unauthorized,
        )
    }

    private fun <T> MockRequestHandleScope.respondProtobuf(
        serializer: KSerializer<T>,
        body: T,
        status: HttpStatusCode = HttpStatusCode.OK,
    ): HttpResponseData {
        return respond(
            dataSerializer.encodeToByteArray(serializer, body),
            status,
            headersOf(HttpHeaders.ContentType, ContentType.Application.ProtoBuf.toString()),
        )
    }

    private companion object {
        const val INVALID_CREDENTIALS = 8
    }
}
