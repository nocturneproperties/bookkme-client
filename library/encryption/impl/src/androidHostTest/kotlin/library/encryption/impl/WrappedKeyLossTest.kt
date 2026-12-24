package library.encryption.impl

import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import java.security.InvalidKeyException
import java.security.ProviderException
import java.security.UnrecoverableKeyException
import javax.crypto.AEADBadTagException
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class WrappedKeyLossTest {

    @Test
    fun `an unrecoverable wrapping key means the key is lost`() = runUnitTest {
        given()
        val error = UnrecoverableKeyException()

        whenn()
        val isLost = error.meansWrappedKeyLost()

        then()
        assertTrue(isLost)
    }

    @Test
    fun `an invalid wrapping key means the key is lost`() = runUnitTest {
        given()
        val error = InvalidKeyException("Keystore operation failed")

        whenn()
        val isLost = error.meansWrappedKeyLost()

        then()
        assertTrue(isLost)
    }

    @Test
    fun `a failed authentication tag means the key is lost`() = runUnitTest {
        given()
        val error = AEADBadTagException()

        whenn()
        val isLost = error.meansWrappedKeyLost()

        then()
        assertTrue(isLost)
    }

    @Test
    fun `a provider failure without a keystore cause keeps the key`() = runUnitTest {
        given()
        val error = ProviderException("Keystore busy")

        whenn()
        val isLost = error.meansWrappedKeyLost()

        then()
        assertFalse(isLost)
    }

    @Test
    fun `an unrelated failure keeps the key`() = runUnitTest {
        given()
        val error = IllegalStateException("keystore busy")

        whenn()
        val isLost = error.meansWrappedKeyLost()

        then()
        assertFalse(isLost)
    }
}
