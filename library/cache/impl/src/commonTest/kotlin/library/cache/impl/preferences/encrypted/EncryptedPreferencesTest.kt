package library.cache.impl.preferences.encrypted

import androidx.datastore.preferences.core.byteArrayPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.first
import library.cache.api.Preferences
import library.cache.api.get
import library.cache.api.getFlow
import library.cache.api.set
import library.cache.api.withValue
import library.cache.impl.preferences.FakePreferencesDataStore
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull

class EncryptedPreferencesTest {

    @Test
    fun `returns the value stored under a key`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut.set(ACCESS_TOKEN, "access")

        whenn()
        val result = fixture.sut.get(ACCESS_TOKEN)

        then()
        assertEquals("access", result)
    }

    @Test
    fun `keeps values of every supported type`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut.set(Preferences.Key<Boolean>("authorized"), true)
        fixture.sut.set(Preferences.Key<Long>("synced_at"), 1_700_000_000_000L)
        fixture.sut.set(Preferences.Key<Int>("count"), 3)
        fixture.sut.set(Preferences.Key<Double>("ratio"), 0.5)
        fixture.sut.set(Preferences.Key<Float>("scale"), 1.5f)
        fixture.sut.set(Preferences.Key<ByteArray>("blob"), byteArrayOf(1, 2, 3))

        whenn()
        val authorized = fixture.sut.get(Preferences.Key<Boolean>("authorized"))
        val syncedAt = fixture.sut.get(Preferences.Key<Long>("synced_at"))
        val count = fixture.sut.get(Preferences.Key<Int>("count"))
        val ratio = fixture.sut.get(Preferences.Key<Double>("ratio"))
        val scale = fixture.sut.get(Preferences.Key<Float>("scale"))
        val blob = fixture.sut.get(Preferences.Key<ByteArray>("blob"))

        then()
        assertEquals(true, authorized)
        assertEquals(1_700_000_000_000L, syncedAt)
        assertEquals(3, count)
        assertEquals(0.5, ratio)
        assertEquals(1.5f, scale)
        assertContentEquals(byteArrayOf(1, 2, 3), blob)
    }

    @Test
    fun `stores the value sealed under the key name with the encrypted suffix`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut.set(ACCESS_TOKEN, "secret access token")

        then()
        val stored = assertIs<ByteArray>(fixture.storedValue("access_token_encrypted"))
        assertFalse(stored.decodeToString().contains("secret access token"))
        assertNull(fixture.storedValue("access_token"))
    }

    @Test
    fun `reads nothing from a value moved to another key`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut.set(ACCESS_TOKEN, "access")
        val sealedAccess = assertIs<ByteArray>(fixture.storedValue("access_token_encrypted"))
        fixture.dataStore.edit {
            it[byteArrayPreferencesKey("refresh_token_encrypted")] = sealedAccess
        }

        whenn()
        val result = fixture.sut.get(REFRESH_TOKEN)

        then()
        assertNull(result)
    }

    @Test
    fun `reads nothing from a value sealed in another bucket`() = runUnitTest {
        given()
        val fixture = Fixture()
        val otherBucket =
            EncryptedPreferences("notification_prefs", fixture.dataStore, fixture.cipher)
        otherBucket.set(ACCESS_TOKEN, "access")

        whenn()
        val result = fixture.sut.get(ACCESS_TOKEN)

        then()
        assertNull(result)
    }

    @Test
    fun `reads nothing from a value sealed under a key that was replaced`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut.set(ACCESS_TOKEN, "access")
        fixture.cipher.keyGeneration = 2

        whenn()
        val result = fixture.sut.get(ACCESS_TOKEN)

        then()
        assertNull(result)
    }

    @Test
    fun `reads nothing from a value stored in plain text before the bucket was encrypted`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            fixture.dataStore.edit { it[stringPreferencesKey("access_token")] = "plain access" }

            whenn()
            val result = fixture.sut.get(ACCESS_TOKEN)

            then()
            assertNull(result)
        }

    @Test
    fun `fails to read while the key cannot be read`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut.set(ACCESS_TOKEN, "access")
        fixture.cipher.unavailable = FakeKeyUnavailableException()

        whenn()
        val error = assertFailsWith<FakeKeyUnavailableException> { fixture.sut.get(ACCESS_TOKEN) }

        then()
        assertEquals("Keystore busy", error.message)
    }

    @Test
    fun `keeps the stored value when a read failed because the key could not be read`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            fixture.sut.set(ACCESS_TOKEN, "access")
            fixture.cipher.unavailable = FakeKeyUnavailableException()
            assertFailsWith<FakeKeyUnavailableException> { fixture.sut.get(ACCESS_TOKEN) }
            fixture.cipher.unavailable = null

            whenn()
            val result = fixture.sut.get(ACCESS_TOKEN)

            then()
            assertEquals("access", result)
        }

    @Test
    fun `removes the key when set to null`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut.set(ACCESS_TOKEN, "access")

        whenn()
        fixture.sut.set(ACCESS_TOKEN, null)

        then()
        assertNull(fixture.storedValue("access_token_encrypted"))
    }

    @Test
    fun `removes only the requested key`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut.set(ACCESS_TOKEN, "access")
        fixture.sut.set(REFRESH_TOKEN, "refresh")

        whenn()
        fixture.sut.remove(ACCESS_TOKEN, String::class)

        then()
        assertNull(fixture.storedValue("access_token_encrypted"))
        assertEquals("refresh", fixture.sut.get(REFRESH_TOKEN))
    }

    @Test
    fun `writes entries written together in a single update`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut.setAll(
            listOf(ACCESS_TOKEN.withValue("access"), REFRESH_TOKEN.withValue("refresh")),
        )

        then()
        assertEquals(1, fixture.dataStore.updates)
        assertEquals("access", fixture.sut.get(ACCESS_TOKEN))
        assertEquals("refresh", fixture.sut.get(REFRESH_TOKEN))
    }

    @Test
    fun `removes a key written together with a null value`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut.set(ACCESS_TOKEN, "old access")

        whenn()
        fixture.sut.setAll(listOf(ACCESS_TOKEN.withValue(null), REFRESH_TOKEN.withValue("refresh")))

        then()
        assertNull(fixture.storedValue("access_token_encrypted"))
        assertEquals("refresh", fixture.sut.get(REFRESH_TOKEN))
    }

    @Test
    fun `clear removes every key`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut.set(ACCESS_TOKEN, "access")
        fixture.sut.set(Preferences.Key<Boolean>("authorized"), true)

        whenn()
        fixture.sut.clear()

        then()
        assertEquals(emptyMap(), fixture.dataStore.data.first().asMap())
    }

    @Test
    fun `flow emits the latest stored value`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut.set(Preferences.Key<Boolean>("authorized"), true)

        whenn()
        val result = fixture.sut.getFlow(Preferences.Key<Boolean>("authorized")).first()

        then()
        assertEquals(true, result)
    }

    private class Fixture {
        val dataStore = FakePreferencesDataStore()
        val cipher = FakePreferenceValueCipher()
        val sut = EncryptedPreferences("authorization_prefs", dataStore, cipher)

        suspend fun storedValue(name: String): Any? {
            return dataStore.data.first().asMap().entries.firstOrNull { it.key.name == name }?.value
        }
    }

    private companion object {
        val ACCESS_TOKEN = Preferences.Key<String>("access_token")
        val REFRESH_TOKEN = Preferences.Key<String>("refresh_token")
    }
}
