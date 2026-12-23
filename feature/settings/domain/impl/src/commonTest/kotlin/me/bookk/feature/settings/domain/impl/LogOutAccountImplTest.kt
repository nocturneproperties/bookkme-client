package me.bookk.feature.settings.domain.impl

import dev.mokkery.answering.returns
import dev.mokkery.everySuspend
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.authorization.domain.api.LogOut
import kotlin.test.Test

class LogOutAccountImplTest {

    private class Fixture {
        val logOut = mock<LogOut> { everySuspend { invoke() } returns Unit }
        val sut = LogOutAccountImpl(logOut)
    }

    @Test
    fun `logs the account out`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut()

        then()
        verifySuspend(VerifyMode.exactly(1)) { fixture.logOut() }
    }
}
