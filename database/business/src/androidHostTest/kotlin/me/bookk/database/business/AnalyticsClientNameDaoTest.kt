package me.bookk.database.business

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.flow.first
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.database.business.migration.prepareSqliteTestDriver
import me.bookk.database.entity.AnalyticsClientNameEntity
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.uuid.Uuid

class AnalyticsClientNameDaoTest {

    private val databases = mutableListOf<BusinessDatabase>()
    private val anna = Uuid.parse("00000000-0000-0000-0000-000000000001")
    private val boris = Uuid.parse("00000000-0000-0000-0000-000000000002")

    @BeforeTest
    fun setUp() {
        prepareSqliteTestDriver()
    }

    @AfterTest
    fun tearDown() {
        databases.forEach { it.close() }
    }

    private inner class Fixture {
        val businessId = Uuid.random()
        val database = Room.inMemoryDatabaseBuilder<BusinessDatabase>()
            .setDriver(BundledSQLiteDriver())
            .build()
            .also { databases += it }
        val sut = database.analyticsClientNameDao()

        fun name(
            clientId: Uuid,
            name: String?,
            businessId: Uuid = this.businessId,
        ): AnalyticsClientNameEntity {
            return AnalyticsClientNameEntity(
                businessId,
                clientId,
                name,
                lastName = name?.let {
                    "L"
                },
            )
        }

        suspend fun storedNames(businessId: Uuid = this.businessId): Map<Uuid, String?> {
            return sut.observeNames(businessId).first().associate { it.clientId to it.name }
        }
    }

    @Test
    fun `replaces the stored name of a client asked again`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut.replaceNames(
            fixture.businessId,
            listOf(fixture.name(anna, "Anna"), fixture.name(boris, "Boris")),
        )

        whenn()
        fixture.sut.replaceNames(fixture.businessId, listOf(fixture.name(anna, null)))

        then()
        assertEquals(mapOf(anna to null, boris to "Boris"), fixture.storedNames())
    }

    @Test
    fun `keeps the names of each business apart`() = runUnitTest {
        given()
        val fixture = Fixture()
        val otherBusinessId = Uuid.random()
        fixture.sut.replaceNames(
            otherBusinessId,
            listOf(fixture.name(anna, "Other", otherBusinessId)),
        )

        whenn()
        fixture.sut.replaceNames(fixture.businessId, listOf(fixture.name(anna, "Anna")))

        then()
        assertEquals(mapOf(anna to "Anna"), fixture.storedNames())
        assertEquals(mapOf(anna to "Other"), fixture.storedNames(otherBusinessId))
    }
}
