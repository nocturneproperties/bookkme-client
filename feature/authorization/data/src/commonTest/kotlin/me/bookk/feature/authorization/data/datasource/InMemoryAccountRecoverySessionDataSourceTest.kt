package me.bookk.feature.authorization.data.datasource

import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.authorization.domain.datasource.recovery.AccountRecoverySession
import me.bookk.feature.authorization.domain.datasource.registration.PasskeyVerificationPayload
import me.bookk.feature.authorization.domain.entity.EmailVerification
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Instant
import kotlin.uuid.Uuid

class InMemoryAccountRecoverySessionDataSourceTest {

    private fun session(): AccountRecoverySession {
        return AccountRecoverySession(
            EmailVerification(
                id = Uuid.parse("00000000-0000-0000-0000-0000000000a1"),
                expiresAt = Instant.fromEpochSeconds(1_000),
                resendAvailableAt = Instant.fromEpochSeconds(100),
            ),
        )
    }

    @Test
    fun `has no session initially`() = runUnitTest {
        given()
        val sut = InMemoryAccountRecoverySessionDataSource()

        whenn()
        val result = sut.get()

        then()
        assertNull(result)
    }

    @Test
    fun `returns the last saved session`() = runUnitTest {
        given()
        val sut = InMemoryAccountRecoverySessionDataSource()
        sut.save(session())
        val withAttestation = session().copy(attestation = PasskeyVerificationPayload("{}"))

        whenn()
        sut.save(withAttestation)

        then()
        assertEquals(withAttestation, sut.get())
    }

    @Test
    fun `has no session once cleared`() = runUnitTest {
        given()
        val sut = InMemoryAccountRecoverySessionDataSource()
        sut.save(session())

        whenn()
        sut.clear()

        then()
        assertNull(sut.get())
    }

    @Test
    fun `clears the session on logout`() = runUnitTest {
        given()
        val sut = InMemoryAccountRecoverySessionDataSource()
        sut.save(session())

        whenn()
        sut.doOnLogOut()

        then()
        assertNull(sut.get())
    }
}
