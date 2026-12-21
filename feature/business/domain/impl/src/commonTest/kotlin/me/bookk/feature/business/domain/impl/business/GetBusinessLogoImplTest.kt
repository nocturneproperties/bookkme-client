package me.bookk.feature.business.domain.impl.business

import dev.mokkery.answering.calls
import dev.mokkery.answering.returns
import dev.mokkery.answering.throws
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.business.domain.datasource.BusinessDataSource
import me.bookk.feature.business.domain.datasource.BusinessErrorCodes
import me.bookk.feature.business.domain.datasource.BusinessLogoDataSource
import me.bookk.feature.business.domain.impl.stubBusiness
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.uuid.Uuid
import me.bookk.core.domain.entity.Error as DomainError

@OptIn(ExperimentalCoroutinesApi::class)
class GetBusinessLogoImplTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private class Fixture {
        val businessId = Uuid.parse("00000000-0000-0000-0000-000000000001")
        val storedVersion = MutableStateFlow<String?>(null)
        val storedImage = MutableStateFlow<ByteArray?>(null)
        val businessDataSource = mock<BusinessDataSource>()
        val logoDataSource = mock<BusinessLogoDataSource> {
            every { observeLogoInDb(businessId) } returns storedImage
            everySuspend { getLogoVersionInDb(businessId) } calls { storedVersion.value }
            everySuspend { saveLogoInDb(businessId, any(), any()) } calls
                { (_: Uuid, version: String, image: ByteArray) ->
                    storedVersion.value = version
                    storedImage.value = image
                }
            everySuspend { deleteLogoInDb(businessId) } calls {
                storedVersion.value = null
                storedImage.value = null
            }
        }
        val sut = GetBusinessLogoImpl(businessDataSource, logoDataSource)

        fun stubBusinessLogo(version: String?) {
            everySuspend { businessDataSource.getBusinessById(businessId) } returns
                stubBusiness(businessId).copy(logoVersion = version)
        }

        fun stubStoredLogo(version: String, image: ByteArray) {
            storedVersion.value = version
            storedImage.value = image
        }
    }

    @Test
    fun `emits the stored logo of the business`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubStoredLogo("v1", byteArrayOf(1, 2))

        whenn()
        val logo = fixture.sut.flow(fixture.businessId).first()

        then()
        assertContentEquals(byteArrayOf(1, 2), logo)
    }

    @Test
    fun `downloads and stores the logo when the business has a new version`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubStoredLogo("v1", byteArrayOf(1))
        fixture.stubBusinessLogo("v2")
        everySuspend { fixture.logoDataSource.downloadLogo(fixture.businessId, "v2") } returns
            byteArrayOf(2)

        whenn()
        fixture.sut.refresh(fixture.businessId)

        then()
        assertContentEquals(byteArrayOf(2), fixture.sut.flow(fixture.businessId).first())
        verifySuspend { fixture.logoDataSource.saveLogoInDb(fixture.businessId, "v2", any()) }
    }

    @Test
    fun `does not download the logo again when the stored version is current`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubStoredLogo("v1", byteArrayOf(1))
        fixture.stubBusinessLogo("v1")

        whenn()
        fixture.sut.refresh(fixture.businessId)

        then()
        verifySuspend(VerifyMode.not) { fixture.logoDataSource.downloadLogo(any(), any()) }
        assertContentEquals(byteArrayOf(1), fixture.sut.flow(fixture.businessId).first())
    }

    @Test
    fun `removes the stored logo when the business has no logo`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubStoredLogo("v1", byteArrayOf(1))
        fixture.stubBusinessLogo(null)

        whenn()
        fixture.sut.refresh(fixture.businessId)

        then()
        assertNull(fixture.sut.flow(fixture.businessId).first())
        verifySuspend(VerifyMode.not) { fixture.logoDataSource.downloadLogo(any(), any()) }
    }

    @Test
    fun `removes the stored logo when the server no longer has it`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubStoredLogo("v1", byteArrayOf(1))
        fixture.stubBusinessLogo("v2")
        everySuspend { fixture.logoDataSource.downloadLogo(any(), any()) } throws
            DomainError.BusinessError(BusinessErrorCodes.BUSINESS_LOGO_NOT_FOUND, "msg")

        whenn()
        fixture.sut.refresh(fixture.businessId)

        then()
        assertNull(fixture.sut.flow(fixture.businessId).first())
    }

    @Test
    fun `keeps the stored logo when the download fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubStoredLogo("v1", byteArrayOf(1))
        fixture.stubBusinessLogo("v2")
        everySuspend { fixture.logoDataSource.downloadLogo(any(), any()) } throws
            IllegalStateException()

        whenn()
        val result = runCatching { fixture.sut.refresh(fixture.businessId) }

        then()
        assertFailsWith<IllegalStateException> { result.getOrThrow() }
        assertContentEquals(byteArrayOf(1), fixture.sut.flow(fixture.businessId).first())
    }

    @Test
    fun `downloads the logo of the dashboard business on the business data fetch`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubBusinessLogo("v1")
        everySuspend { fixture.logoDataSource.downloadLogo(fixture.businessId, "v1") } returns
            byteArrayOf(3)

        whenn()
        fixture.sut.doOnBusinessDataFetch(fixture.businessId)

        then()
        assertContentEquals(byteArrayOf(3), fixture.sut.flow(fixture.businessId).first())
    }
}
