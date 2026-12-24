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
import me.bookk.feature.authorization.data.remote.model.AccountRecoveryChallengeRemote
import me.bookk.feature.authorization.data.remote.model.AccountRecoveryChallengeRequestRemote
import me.bookk.feature.authorization.data.remote.model.AccountRecoveryFinishRequestRemote
import me.bookk.feature.authorization.data.remote.model.AccountRecoveryStartRequestRemote
import me.bookk.feature.authorization.data.remote.model.EmailVerificationStartedRemote
import me.bookk.feature.authorization.data.remote.model.TokenInfoResponse
import me.bookk.feature.authorization.domain.datasource.AuthErrorCodes
import me.bookk.feature.authorization.domain.datasource.recovery.AccountRecoveryChallenge
import me.bookk.feature.authorization.domain.datasource.recovery.AccountRecoveryData
import me.bookk.feature.authorization.domain.entity.EmailVerification
import me.bookk.feature.authorization.domain.entity.TokenInfo
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.time.Instant
import kotlin.uuid.Uuid

class AccountRecoveryHttpTest {

    private class Fixture(
        handler: MockRequestHandler,
    ) {
        val requests = mutableListOf<HttpRequestData>()
        val sut = CommonAccountRecoveryDataSource(
            HttpClient(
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
            },
        )
    }

    private val verificationId = Uuid.parse("7f0c2a4e-0b6a-4a53-9f0e-0d6f3d1f0a11")
    private val expiresAt = Instant.parse("2026-12-24T10:10:00Z")
    private val resendAvailableAt = Instant.parse("2026-12-24T10:01:00Z")
    private val recoveryData = AccountRecoveryData(
        requestId = "request-id",
        publicKeyCredentialJson = "{attestation}",
        deviceUuid = "device-uuid",
        deviceName = "iPhone 17",
    )

    @Test
    fun `asks for a code for the address`() = runUnitTest {
        given()
        val fixture = Fixture {
            respondProtobuf(
                EmailVerificationStartedRemote.serializer(),
                EmailVerificationStartedRemote(verificationId, expiresAt, resendAvailableAt),
            )
        }

        whenn()
        val verification = fixture.sut.startRecovery("john@example.com")

        then()
        val request = fixture.requests.single()
        val body = request.decodeBody(AccountRecoveryStartRequestRemote.serializer())
        assertEquals("/api/auth/recovery/start", request.url.encodedPath)
        assertEquals("john@example.com", body.email)
        assertEquals(
            EmailVerification(verificationId, expiresAt, resendAvailableAt),
            verification,
        )
    }

    @Test
    fun `exchanges the code for a passkey challenge`() = runUnitTest {
        given()
        val fixture = Fixture {
            respondProtobuf(
                AccountRecoveryChallengeRemote.serializer(),
                AccountRecoveryChallengeRemote(
                    requestId = "request-id",
                    challenge = "challenge",
                    challengeJson = "{challenge}",
                    userHandle = "handle",
                    displayName = "John Doe",
                ),
            )
        }

        whenn()
        val challenge = fixture.sut.getPasskeyChallenge(verificationId, "123456")

        then()
        val request = fixture.requests.single()
        val body = request.decodeBody(AccountRecoveryChallengeRequestRemote.serializer())
        assertEquals("/api/auth/recovery/challenge", request.url.encodedPath)
        assertEquals(verificationId to "123456", body.verificationId to body.code)
        assertEquals(
            AccountRecoveryChallenge(
                requestId = "request-id",
                displayName = "John Doe",
                jsonChallengeData = "{challenge}",
                challenge = "challenge",
                userHandle = "handle",
            ),
            challenge,
        )
    }

    @Test
    fun `exchanges the new passkey for tokens`() = runUnitTest {
        given()
        val fixture = Fixture {
            respondProtobuf(
                TokenInfoResponse.serializer(),
                TokenInfoResponse("access", "refresh"),
            )
        }

        whenn()
        val tokens = fixture.sut.finishRecovery(recoveryData)

        then()
        val request = fixture.requests.single()
        val body = request.decodeBody(AccountRecoveryFinishRequestRemote.serializer())
        assertEquals("/api/auth/recovery/finish", request.url.encodedPath)
        assertEquals("request-id", body.requestId)
        assertEquals("{attestation}", body.publicKeyCredentialJson)
        assertEquals("device-uuid", body.deviceInfo.deviceUUID)
        assertEquals("iPhone 17", body.deviceInfo.deviceName)
        assertEquals(TokenInfo("access", "refresh"), tokens)
    }

    @Test
    fun `sends each failed request once because its code works only once`() = runUnitTest {
        given()
        val fixture = Fixture { respond(ByteArray(0), HttpStatusCode.InternalServerError) }

        whenn()
        assertFailsWith<Error.InternalServerError> { fixture.sut.startRecovery("a@b.c") }
        assertFailsWith<Error.InternalServerError> {
            fixture.sut.getPasskeyChallenge(verificationId, "123456")
        }
        assertFailsWith<Error.InternalServerError> { fixture.sut.finishRecovery(recoveryData) }

        then()
        assertEquals(
            listOf("start", "challenge", "finish"),
            fixture.requests.map { it.url.encodedPath.substringAfterLast('/') },
        )
    }

    @Test
    fun `reports a closed recovery by its error code`() = runUnitTest {
        given()
        val fixture = Fixture {
            respondProtobuf(
                BusinessServerError.serializer(),
                BusinessServerError(AuthErrorCodes.ACCOUNT_RECOVERY_CLOSED, "closed"),
                HttpStatusCode.UnprocessableEntity,
            )
        }

        whenn()
        val failure = assertFailsWith<Error.BusinessError> {
            fixture.sut.finishRecovery(recoveryData)
        }

        then()
        assertEquals(AuthErrorCodes.ACCOUNT_RECOVERY_CLOSED, failure.errorCode)
    }

    private fun <T> HttpRequestData.decodeBody(serializer: KSerializer<T>): T {
        return dataSerializer.decodeFromByteArray(
            serializer,
            (body as OutgoingContent.ByteArrayContent).bytes(),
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
}
