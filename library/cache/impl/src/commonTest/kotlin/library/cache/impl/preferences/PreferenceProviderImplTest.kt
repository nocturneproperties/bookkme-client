package library.cache.impl.preferences

import library.cache.api.Preferences
import library.cache.api.get
import library.cache.api.set
import library.cache.impl.preferences.encrypted.EncryptedPreferences
import library.cache.impl.preferences.encrypted.FakePreferenceValueCipher
import library.cache.impl.preferences.standard.PreferencesImpl
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame

class PreferenceProviderImplTest {
    private class Fixture {
        val requestedNames = mutableListOf<String>()
        val encryptedBuckets = mutableListOf<String>()
        val dataStore = FakePreferencesDataStore()
        val encryptedPreferences =
            EncryptedPreferences("authorization_prefs", dataStore, FakePreferenceValueCipher())
        val sut = PreferenceProviderImpl(
            dataStoreProducer = { name ->
                requestedNames += name
                dataStore
            },
            encryptedPreferencesFactory = { name ->
                encryptedBuckets += name
                encryptedPreferences
            },
        )
    }

    @Test
    fun `opens the data store named after the bucket`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut.get("clients_prefs")

        then()
        assertEquals(listOf("clients_prefs"), fixture.requestedNames)
    }

    @Test
    fun `stores values in the produced data store`() = runUnitTest {
        given()
        val fixture = Fixture()
        val key = Preferences.Key<String>("value")

        whenn()
        fixture.sut.get("clients_prefs").set(key, "stored")

        then()
        assertEquals("stored", PreferencesImpl(fixture.dataStore).get(key))
    }

    @Test
    fun `opens an encrypted bucket through the encrypted factory without a plain data store`() =
        runUnitTest {
            given()
            val fixture = Fixture()

            whenn()
            val preferences = fixture.sut.getEncrypted("authorization_prefs")

            then()
            assertEquals(emptyList(), fixture.requestedNames)
            assertEquals(listOf("authorization_prefs"), fixture.encryptedBuckets)
            assertSame(fixture.encryptedPreferences, preferences)
        }
}
