package me.bookk.feature.business.data.datasource

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.resources.Resources
import io.ktor.client.request.HttpRequestData
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.OutgoingContent
import io.ktor.http.contentType
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.protobuf.protobuf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import me.bookk.core.data.dataSerializer
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.business.data.remote.model.BusinessLogoRemote
import me.bookk.feature.business.data.remote.model.BusinessLogoRequest
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.uuid.Uuid

class CommonBusinessLogoDataSourceTest {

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
        responseBody: ByteArray = byteArrayOf(),
        responseType: ContentType = ContentType.Application.ProtoBuf,
    ) {
        val businessId: Uuid = Uuid.parse("00000000-0000-0000-0000-000000000001")
        val requests = mutableListOf<HttpRequestData>()
        val dao = FakeBusinessLogoDao()
        val client = HttpClient(
            MockEngine { request ->
                requests += request
                respond(
                    responseBody,
                    HttpStatusCode.OK,
                    headersOf(HttpHeaders.ContentType, responseType.toString()),
                )
            },
        ) {
            expectSuccess = true
            install(Resources)
            install(ContentNegotiation) { protobuf(dataSerializer) }
            defaultRequest { contentType(ContentType.Application.ProtoBuf) }
        }
        val sut = CommonBusinessLogoDataSource(client, dao)
    }

    private fun logoResponse(version: String): ByteArray {
        return dataSerializer.encodeToByteArray(
            BusinessLogoRemote.serializer(),
            BusinessLogoRemote(path = "/api/business/1/logo?version=$version", version = version),
        )
    }

    @Test
    fun `uploads the logo image to the business logo endpoint`() = runUnitTest {
        given()
        val fixture = Fixture(responseBody = logoResponse("v2"))

        whenn()
        fixture.sut.uploadLogo(fixture.businessId, byteArrayOf(7, 8))

        then()
        val request = fixture.requests.single()
        assertEquals(HttpMethod.Put, request.method)
        assertEquals("/api/business/${fixture.businessId}/logo", request.url.encodedPath)
        assertEquals("", request.url.encodedQuery)
        val body = (request.body as OutgoingContent.ByteArrayContent).bytes()
        val sent = dataSerializer.decodeFromByteArray(BusinessLogoRequest.serializer(), body)
        assertContentEquals(byteArrayOf(7, 8), sent.image)
    }

    @Test
    fun `returns the version the server gives the uploaded logo`() = runUnitTest {
        given()
        val fixture = Fixture(responseBody = logoResponse("v2"))

        whenn()
        val version = fixture.sut.uploadLogo(fixture.businessId, byteArrayOf(7, 8))

        then()
        assertEquals("v2", version)
    }

    @Test
    fun `downloads the logo image of the asked version`() = runUnitTest {
        given()
        val fixture =
            Fixture(responseBody = byteArrayOf(1, 2, 3), responseType = ContentType.Image.PNG)

        whenn()
        val image = fixture.sut.downloadLogo(fixture.businessId, "v1")

        then()
        val request = fixture.requests.single()
        assertEquals(HttpMethod.Get, request.method)
        assertEquals("/api/business/${fixture.businessId}/logo", request.url.encodedPath)
        assertEquals("v1", request.url.parameters["version"])
        assertContentEquals(byteArrayOf(1, 2, 3), image)
    }

    @Test
    fun `stores the logo image with its version`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut.saveLogoInDb(fixture.businessId, "v1", byteArrayOf(4))

        then()
        assertEquals("v1", fixture.sut.getLogoVersionInDb(fixture.businessId))
        assertContentEquals(byteArrayOf(4), fixture.sut.observeLogoInDb(fixture.businessId).first())
    }

    @Test
    fun `logout removes every stored logo`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut.saveLogoInDb(fixture.businessId, "v1", byteArrayOf(4))

        whenn()
        fixture.sut.doOnLogOut()

        then()
        assertNull(fixture.sut.getLogoVersionInDb(fixture.businessId))
        assertNull(fixture.sut.observeLogoInDb(fixture.businessId).first())
    }
}
