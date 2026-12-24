package me.bookk.feature.business.domain.impl.business

import dev.mokkery.answering.returns
import dev.mokkery.everySuspend
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.business.domain.datasource.BusinessDataSource
import kotlin.test.Test

class ForgetDemoImplTest {

    private class Fixture {
        val businessDataSource = mock<BusinessDataSource> {
            everySuspend { clearDemoInDb() } returns Unit
        }
        val sut = ForgetDemoImpl(businessDataSource)
    }

    @Test
    fun `makes the stored business a regular one without asking the server`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut()

        then()
        verifySuspend(VerifyMode.exhaustiveOrder) { fixture.businessDataSource.clearDemoInDb() }
    }
}
