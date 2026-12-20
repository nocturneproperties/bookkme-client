package me.bookk.feature.authorization.domain.impl

import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.mock
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.business.domain.api.business.CacheBusinessAccess
import kotlin.test.Test
import kotlin.test.assertEquals

class KeepBusinessAccessCachedImplTest {

    private class Fixture {
        val cacheBusinessAccess = mock<CacheBusinessAccess>()
        val sut = KeepBusinessAccessCachedImpl(cacheBusinessAccess)
    }

    @Test
    fun `emits every cached business access update`() = runUnitTest {
        given()
        val fixture = Fixture()
        every { fixture.cacheBusinessAccess() } returns flowOf(null, null)

        whenn()
        val updates = fixture.sut().toList()

        then()
        assertEquals(listOf(null, null), updates)
    }
}
