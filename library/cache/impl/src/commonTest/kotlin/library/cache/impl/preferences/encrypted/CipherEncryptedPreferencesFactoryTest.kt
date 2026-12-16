package library.cache.impl.preferences.encrypted

import library.cache.api.Preferences
import library.cache.api.set
import library.cache.impl.preferences.FakePreferencesDataStore
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertEquals

class CipherEncryptedPreferencesFactoryTest {
    private class Fixture {
        val requestedNames = mutableListOf<String>()
        val dataStore = FakePreferencesDataStore()
        val sut = CipherEncryptedPreferencesFactory(
            dataStoreProducer = { name ->
                requestedNames += name
                dataStore
            },
            cipher = FakePreferenceValueCipher(),
        )
    }

    @Test
    fun `opens the data store named after the bucket`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut.create("authorization_prefs")

        then()
        assertEquals(listOf("authorization_prefs"), fixture.requestedNames)
    }

    @Test
    fun `writes sealed values into the produced data store`() = runUnitTest {
        given()
        val fixture = Fixture()
        val preferences = fixture.sut.create("authorization_prefs")

        whenn()
        preferences.set(Preferences.Key<String>("access_token"), "token")

        then()
        assertEquals(1, fixture.dataStore.updates)
    }
}
