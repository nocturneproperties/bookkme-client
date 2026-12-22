package me.bookk.database.business

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.flow.first
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.database.business.migration.prepareSqliteTestDriver
import me.bookk.database.entity.BusinessEntity
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant
import kotlin.uuid.Uuid

class BusinessDemoDaoTest {

    private val databases = mutableListOf<BusinessDatabase>()

    @BeforeTest
    fun setUp() {
        prepareSqliteTestDriver()
    }

    @AfterTest
    fun tearDown() {
        databases.forEach { it.close() }
    }

    private inner class Fixture {
        val sut = Room.inMemoryDatabaseBuilder<BusinessDatabase>()
            .setDriver(BundledSQLiteDriver())
            .build()
            .also { databases += it }
            .businessDao()

        suspend fun stored(): BusinessEntity {
            return sut.observeAllBusinesses().first().single().entity
        }
    }

    @Test
    fun `clearing the demo keeps the business and drops everything about the demo`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut.insertBusiness(demoBusiness())

        whenn()
        fixture.sut.clearDemo()

        then()
        val stored = fixture.stored()
        assertEquals("Salon", stored.name)
        assertEquals(false, stored.isDemo)
        assertEquals(
            listOf<Any?>(null, null, null),
            listOf(stored.demoStartedAt, stored.demoExpiresAt, stored.demoKind),
        )
    }

    private fun demoBusiness(): BusinessEntity {
        return BusinessEntity(
            id = Uuid.random(),
            name = "Salon",
            description = "",
            address = "",
            locationLat = null,
            locationLng = null,
            currencyCode = "EUR",
            phone = null,
            insta = null,
            viber = null,
            whatsApp = null,
            telegram = null,
            timeZone = "UTC",
            isDemo = true,
            demoStartedAt = Instant.parse("2026-12-17T10:00:00Z"),
            demoExpiresAt = Instant.parse("2026-12-31T10:00:00Z"),
            demoKind = "BEAUTY",
        )
    }
}
