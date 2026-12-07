package me.bookk.feature.settings.domain.impl

import kotlinx.coroutines.flow.first
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertFalse

class ClientObserveWorksInBusinessImplTest {

    private class Fixture {
        val sut = ClientObserveWorksInBusinessImpl()
    }

    @Test
    fun `emits false for people who book`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val result = fixture.sut().first()

        then()
        assertFalse(result)
    }
}
