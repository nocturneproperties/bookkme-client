package library.encryption.impl

import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

class AesGcmCipherTest {

    @Test
    fun `opens what it sealed with the same key and associated data`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sealed = fixture.sut.seal(KEY, PLAINTEXT, ASSOCIATED_DATA)

        whenn()
        val opened = fixture.sut.open(KEY, sealed, ASSOCIATED_DATA)

        then()
        assertContentEquals(PLAINTEXT, opened)
    }

    @Test
    fun `does not keep the plaintext readable in the sealed bytes`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sealed = fixture.sut.seal(KEY, PLAINTEXT, ASSOCIATED_DATA)

        then()
        assertFalse(sealed.decodeToString().contains(PLAINTEXT.decodeToString()))
    }

    @Test
    fun `seals the same plaintext differently each time`() = runUnitTest {
        given()
        val fixture = Fixture()
        val first = fixture.sut.seal(KEY, PLAINTEXT, ASSOCIATED_DATA)

        whenn()
        val second = fixture.sut.seal(KEY, PLAINTEXT, ASSOCIATED_DATA)

        then()
        assertFalse(first.contentEquals(second))
    }

    @Test
    fun `opens nothing with another key`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sealed = fixture.sut.seal(KEY, PLAINTEXT, ASSOCIATED_DATA)

        whenn()
        val opened = fixture.sut.open(ByteArray(KEY_SIZE) { 7 }, sealed, ASSOCIATED_DATA)

        then()
        assertNull(opened)
    }

    @Test
    fun `opens nothing sealed for other associated data`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sealed = fixture.sut.seal(KEY, PLAINTEXT, ASSOCIATED_DATA)

        whenn()
        val opened = fixture.sut.open(
            KEY,
            sealed,
            "authorization_prefs/refresh_token".encodeToByteArray(),
        )

        then()
        assertNull(opened)
    }

    @Test
    fun `opens nothing from tampered bytes`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sealed = fixture.sut.seal(KEY, PLAINTEXT, ASSOCIATED_DATA)
        sealed[sealed.lastIndex] = (sealed.last() + 1).toByte()

        whenn()
        val opened = fixture.sut.open(KEY, sealed, ASSOCIATED_DATA)

        then()
        assertNull(opened)
    }

    @Test
    fun `opens nothing from bytes too short to hold the nonce and tag`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val opened = fixture.sut.open(KEY, ByteArray(27), ASSOCIATED_DATA)

        then()
        assertNull(opened)
    }

    private class Fixture {
        val sut = AesGcmCipher()
    }

    private companion object {
        const val KEY_SIZE = 32
        val KEY = ByteArray(KEY_SIZE) { it.toByte() }
        val PLAINTEXT = "access token value".encodeToByteArray()
        val ASSOCIATED_DATA = "authorization_prefs/access_token".encodeToByteArray()
    }
}
