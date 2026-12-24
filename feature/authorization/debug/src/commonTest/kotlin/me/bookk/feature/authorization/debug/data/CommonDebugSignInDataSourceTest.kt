package me.bookk.feature.authorization.debug.data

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
import me.bookk.core.data.dataSerializer
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.authorization.domain.datasource.authorization.SignInData
import me.bookk.feature.authorization.domain.entity.TokenInfo
import kotlin.test.Test
import kotlin.test.assertEquals

class CommonDebugSignInDataSourceTest {

    private class Fixture {
        var url: String? = null
        var request: SignInWithoutPasskeyRequestRemote? = null
        val client = HttpClient(
            MockEngine {
                url = it.url.toString()
                request = dataSerializer.decodeFromByteArray(
                    SignInWithoutPasskeyRequestRemote.serializer(),
                    (it.body as OutgoingContent.ByteArrayContent).bytes(),
                )
                respond(
                    dataSerializer.encodeToByteArray(
                        AuthTokensRemote.serializer(),
                        AuthTokensRemote("access", "refresh"),
                    ),
                    HttpStatusCode.OK,
                    headersOf(HttpHeaders.ContentType, ContentType.Application.ProtoBuf.toString()),
                )
            },
        ) {
            install(Resources)
            install(ContentNegotiation) { protobuf(dataSerializer) }
            defaultRequest {
                url("https://dev.example.com/api")
                contentType(ContentType.Application.ProtoBuf)
            }
        }
        val sut = CommonDebugSignInDataSource(client)
    }

    @Test
    fun `posts the email and the device to the debug route and returns its tokens`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val result = fixture.sut.signIn(
            "owner@example.com",
            SignInData.DeviceInfo("device-uuid", "iPhone 17"),
        )

        then()
        assertEquals("https://dev.example.com/api/debug/sign_in", fixture.url)
        assertEquals("owner@example.com", fixture.request?.email)
        assertEquals("device-uuid", fixture.request?.deviceInfo?.deviceUUID)
        assertEquals("iPhone 17", fixture.request?.deviceInfo?.deviceName)
        assertEquals(TokenInfo("access", "refresh"), result)
    }
}
