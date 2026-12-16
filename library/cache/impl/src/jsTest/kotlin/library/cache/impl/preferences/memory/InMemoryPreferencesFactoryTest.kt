package library.cache.impl.preferences.memory

import library.cache.api.Preferences
import library.cache.api.get
import library.cache.api.set
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class InMemoryPreferencesFactoryTest {
    private class Fixture {
        val removedItems = mutableListOf<String>()
        val sut = InMemoryPreferencesFactory(removeStoredItem = { removedItems += it })
    }

    @Test
    fun `keeps the values it is given`() = runUnitTest {
        given()
        val fixture = Fixture()
        val preferences = fixture.sut.create("authorization_prefs")

        whenn()
        preferences.set(ACCESS_TOKEN, "token")

        then()
        assertEquals("token", preferences.get(ACCESS_TOKEN))
    }

    @Test
    fun `does not share values between buckets`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut.create("authorization_prefs").set(ACCESS_TOKEN, "token")

        whenn()
        val stored = fixture.sut.create("notification_prefs").get(ACCESS_TOKEN)

        then()
        assertNull(stored)
    }

    @Test
    fun `deletes the bucket's localStorage entries an earlier version wrote`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut.create("authorization_prefs")

        then()
        assertEquals(
            listOf(
                "authorization_prefs.preferences_pb",
                "datastore_LOCAL_authorization_prefs.preferences_pb_version",
            ),
            fixture.removedItems,
        )
    }

    private companion object {
        val ACCESS_TOKEN = Preferences.Key<String>("access_token")
    }
}
