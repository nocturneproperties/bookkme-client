package library.cache.impl.preferences.encrypted

import library.encryption.api.SecretKeyRead
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertTrue

class KeystorePreferenceCipherTest {

    @Test
    fun `creates a 256-bit preferences key when none is stored`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut.seal(PLAINTEXT, ASSOCIATED_DATA)

        then()
        assertEquals(listOf("preferences" to 32), fixture.keyStore.created)
    }

    @Test
    fun `seals with the created key`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut.seal(PLAINTEXT, ASSOCIATED_DATA)

        then()
        val createdKey = ByteArray(32) { (it + FakeSecretKeyStore.CREATED_KEY_OFFSET).toByte() }
        assertContentEquals(createdKey, fixture.cipher.sealedWith.single())
    }

    @Test
    fun `seals with the stored key without creating one`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.keyStore.stored = SecretKeyRead.Available(STORED_KEY)

        whenn()
        fixture.sut.seal(PLAINTEXT, ASSOCIATED_DATA)

        then()
        assertContentEquals(STORED_KEY, fixture.cipher.sealedWith.single())
        assertTrue(fixture.keyStore.created.isEmpty())
    }

    @Test
    fun `opens what it sealed`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.keyStore.stored = SecretKeyRead.Available(STORED_KEY)
        val sealed = fixture.sut.seal(PLAINTEXT, ASSOCIATED_DATA)

        whenn()
        val opened = fixture.sut.open(sealed, ASSOCIATED_DATA)

        then()
        assertContentEquals(PLAINTEXT, opened)
    }

    @Test
    fun `reads the key once for every later operation`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.keyStore.stored = SecretKeyRead.Available(STORED_KEY)
        val sealed = fixture.sut.seal(PLAINTEXT, ASSOCIATED_DATA)

        whenn()
        fixture.sut.open(sealed, ASSOCIATED_DATA)
        fixture.sut.seal(PLAINTEXT, ASSOCIATED_DATA)

        then()
        assertEquals(listOf("preferences"), fixture.keyStore.readNames)
    }

    @Test
    fun `replaces a stored key of the wrong size`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.keyStore.stored = SecretKeyRead.Available(ByteArray(16))

        whenn()
        fixture.sut.seal(PLAINTEXT, ASSOCIATED_DATA)

        then()
        assertEquals(listOf("preferences" to 32), fixture.keyStore.created)
    }

    @Test
    fun `fails without creating a key while the stored key cannot be read`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.keyStore.stored = SecretKeyRead.Unavailable(FakeKeyUnavailableException())

        whenn()
        val error = runCatching { fixture.sut.seal(PLAINTEXT, ASSOCIATED_DATA) }.exceptionOrNull()

        then()
        assertIs<PreferencesKeyUnavailableException>(error)
        assertTrue(fixture.keyStore.created.isEmpty())
    }

    @Test
    fun `reads the key again after it could not be read`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.keyStore.stored = SecretKeyRead.Unavailable(FakeKeyUnavailableException())
        assertFailsWith<PreferencesKeyUnavailableException> {
            fixture.sut.seal(PLAINTEXT, ASSOCIATED_DATA)
        }
        fixture.keyStore.stored = SecretKeyRead.Available(STORED_KEY)

        whenn()
        fixture.sut.seal(PLAINTEXT, ASSOCIATED_DATA)

        then()
        assertContentEquals(STORED_KEY, fixture.cipher.sealedWith.single())
    }

    private class Fixture {
        val keyStore = FakeSecretKeyStore()
        val cipher = FakeAuthenticatedCipher()
        val sut = KeystorePreferenceCipher(keyStore, cipher)
    }

    private companion object {
        val STORED_KEY = ByteArray(32) { it.toByte() }
        val PLAINTEXT = "token".encodeToByteArray()
        val ASSOCIATED_DATA = "authorization_prefs/access_token".encodeToByteArray()
    }
}
