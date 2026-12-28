package me.bookk.feature.appointments.data.datasource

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
import io.ktor.http.contentType
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.protobuf.protobuf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.serialization.builtins.ListSerializer
import library.cache.api.PreferenceProvider
import library.cache.api.Preferences
import me.bookk.core.data.dataSerializer
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.appointments.data.remote.model.FeatureFlagStateRemote
import me.bookk.feature.appointments.domain.api.entity.AppointmentFeatureFlag
import kotlin.reflect.KClass
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails

@OptIn(ExperimentalCoroutinesApi::class)
class AppointmentFeatureFlagDataSourceTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private val enabled = setOf(AppointmentFeatureFlag.BOOKING_SUBSCRIPTION)

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private class Fixture(
        private val answer: List<FeatureFlagStateRemote> = emptyList(),
        private val status: HttpStatusCode = HttpStatusCode.OK,
    ) {
        var request: HttpRequestData? = null
        private val client = HttpClient(
            MockEngine {
                request = it
                respond(
                    dataSerializer.encodeToByteArray(
                        ListSerializer(FeatureFlagStateRemote.serializer()),
                        answer,
                    ),
                    status,
                    headersOf(HttpHeaders.ContentType, ContentType.Application.ProtoBuf.toString()),
                )
            },
        ) {
            expectSuccess = true
            install(Resources)
            install(ContentNegotiation) { protobuf(dataSerializer) }
            defaultRequest { contentType(ContentType.Application.ProtoBuf) }
        }
        private val provider = mock<PreferenceProvider> {
            every { get("appointment_feature_flags_prefs") } returns InMemoryPreferences()
        }
        val sut = CommonAppointmentFeatureFlagDataSource(client, provider)
    }

    private class InMemoryPreferences : Preferences {
        private val values = MutableStateFlow<Map<String, Any>>(emptyMap())

        @Suppress("UNCHECKED_CAST")
        override fun <T : Any> getFlow(key: Preferences.Key<T>, cls: KClass<T>): Flow<T?> {
            return values.map { it[key.name] as T? }
        }

        override suspend fun <T : Any> get(key: Preferences.Key<T>, cls: KClass<T>): T? {
            return getFlow(key, cls).first()
        }

        override suspend fun <T : Any> set(key: Preferences.Key<T>, value: T?, cls: KClass<T>) {
            setAll(listOf(Preferences.Entry(key, value, cls)))
        }

        override suspend fun setAll(entries: List<Preferences.Entry<*>>) {
            val removed = entries.filter { it.value == null }.map { it.key.name }.toSet()
            val changed = entries.mapNotNull { entry -> entry.value?.let { entry.key.name to it } }
            values.value = values.value - removed + changed
        }

        override suspend fun <T : Any> remove(key: Preferences.Key<T>, cls: KClass<T>) {
            values.value -= key.name
        }

        override suspend fun clear() {
            values.value = emptyMap()
        }
    }

    @Test
    fun `asks the public flags route`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut.getEnabledFlags()

        then()
        assertEquals("/api/appointments/flags", fixture.request?.url?.encodedPathAndQuery)
    }

    @Test
    fun `turns a flag on when the server has it on`() = runUnitTest {
        given()
        val fixture = Fixture(listOf(FeatureFlagStateRemote("booking_subscription", true)))

        whenn()
        val flags = fixture.sut.getEnabledFlags()

        then()
        assertEquals(enabled, flags)
    }

    @Test
    fun `turns a flag off when the server has it off`() = runUnitTest {
        given()
        val fixture = Fixture(listOf(FeatureFlagStateRemote("booking_subscription", false)))

        whenn()
        val flags = fixture.sut.getEnabledFlags()

        then()
        assertEquals(emptySet(), flags)
    }

    @Test
    fun `skips a flag the app does not know`() = runUnitTest {
        given()
        val fixture = Fixture(
            listOf(
                FeatureFlagStateRemote("a_later_feature", true),
                FeatureFlagStateRemote("booking_subscription", true),
            ),
        )

        whenn()
        val flags = fixture.sut.getEnabledFlags()

        then()
        assertEquals(enabled, flags)
    }

    @Test
    fun `fails when the server answers with an error`() = runUnitTest {
        given()
        val fixture = Fixture(status = HttpStatusCode.InternalServerError)

        whenn()
        val result = runCatching { fixture.sut.getEnabledFlags() }

        then()
        assertFails { result.getOrThrow() }
    }

    @Test
    fun `has every flag off when nothing is stored`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val flags = fixture.sut.observeStoredEnabledFlags().first()

        then()
        assertEquals(emptySet(), flags)
    }

    @Test
    fun `keeps a stored flag on`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut.saveEnabledFlags(enabled)

        then()
        assertEquals(enabled, fixture.sut.observeStoredEnabledFlags().first())
    }

    @Test
    fun `turns a stored flag off when it is missing from the new answer`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut.saveEnabledFlags(enabled)

        whenn()
        fixture.sut.saveEnabledFlags(emptySet())

        then()
        assertEquals(emptySet(), fixture.sut.observeStoredEnabledFlags().first())
    }
}
