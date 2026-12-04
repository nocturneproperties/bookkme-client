package me.bookk.feature.settings.domain.impl

import dev.mokkery.answering.returns
import dev.mokkery.answering.throws
import dev.mokkery.everySuspend
import dev.mokkery.mock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.settings.domain.api.entity.LegalDocument
import me.bookk.feature.settings.domain.api.entity.LegalDocumentVersion
import me.bookk.feature.settings.domain.datasource.LegalDocumentsDataSource
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class GetLegalDocumentVersionsImplTest {
    private val testDispatcher = UnconfinedTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private class Fixture(
        audience: LegalDocumentAudience = LegalDocumentAudience.BUSINESS,
    ) {
        val dataSource = mock<LegalDocumentsDataSource>()
        val sut = GetLegalDocumentVersionsImpl(dataSource, audience)
    }

    private fun version(document: LegalDocument): LegalDocumentVersion {
        return LegalDocumentVersion(
            document,
            "2027-01-01",
            "https://example.com/${document.name}",
            Instant.parse("2027-01-01T00:00:00Z"),
        )
    }

    @Test
    fun `business audience returns the data processing agreement`() = runUnitTest {
        given()
        val fixture = Fixture(LegalDocumentAudience.BUSINESS)
        val versions = LegalDocument.entries.map { version(it) }
        everySuspend { fixture.dataSource.getVersions() } returns versions

        whenn()
        val result = fixture.sut()

        then()
        assertEquals(versions, result)
    }

    @Test
    fun `client audience leaves the data processing agreement out`() = runUnitTest {
        given()
        val fixture = Fixture(LegalDocumentAudience.CLIENT)
        val privacy = version(LegalDocument.PRIVACY_POLICY)
        val terms = version(LegalDocument.TERMS_OF_SERVICE)
        val agreement = version(LegalDocument.DATA_PROCESSING_AGREEMENT)
        everySuspend { fixture.dataSource.getVersions() } returns listOf(privacy, agreement, terms)

        whenn()
        val result = fixture.sut()

        then()
        assertEquals(listOf(privacy, terms), result)
    }

    @Test
    fun `returns the backend records including optional or disabled values`() = runUnitTest {
        given()
        val fixture = Fixture()
        val records =
            listOf(
                LegalDocumentVersion(
                    LegalDocument.PRIVACY_POLICY,
                    "2026-11",
                    "https://example.com/privacy",
                    Instant.parse("2026-11-01T00:00:00Z"),
                ),
            )
        everySuspend { fixture.dataSource.getVersions() } returns records

        whenn()
        val result = fixture.sut()

        then()
        assertEquals(records, result)
    }

    @Test
    fun `returns an empty list when there are no records`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.dataSource.getVersions() } returns emptyList()

        whenn()
        val result = fixture.sut()

        then()
        assertEquals(emptyList(), result)
    }

    @Test
    fun `propagates backend failures`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.dataSource.getVersions() } throws
            IllegalStateException("unavailable")

        whenn()
        val result = runCatching { fixture.sut() }

        then()
        assertFailsWith<IllegalStateException> { result.getOrThrow() }
    }
}
