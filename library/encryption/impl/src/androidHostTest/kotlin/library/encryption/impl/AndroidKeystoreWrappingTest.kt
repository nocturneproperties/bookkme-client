package library.encryption.impl

import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertNull

class AndroidKeystoreWrappingTest {

    @Test
    fun `unwraps nothing from a key file too short to hold the nonce and tag`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val key = fixture.sut.unwrap(ByteArray(27), wrappingKeyName = "business_database")

        then()
        assertNull(key)
    }

    private class Fixture {
        val sut = AndroidKeystoreWrapping()
    }
}
