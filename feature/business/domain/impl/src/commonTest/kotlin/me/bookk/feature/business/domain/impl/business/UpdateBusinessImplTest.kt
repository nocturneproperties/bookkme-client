package me.bookk.feature.business.domain.impl.business

import dev.mokkery.answering.returns
import dev.mokkery.answering.throws
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.matcher.matches
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import library.money.api.Currency
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.business.domain.api.business.UpdateBusiness
import me.bookk.feature.business.domain.api.entity.Business
import me.bookk.feature.business.domain.api.entity.ExtraWorkDay
import me.bookk.feature.business.domain.api.entity.ResourcePermission
import me.bookk.feature.business.domain.api.entity.WorkHour
import me.bookk.feature.business.domain.api.entity.WorkingSchedule
import me.bookk.feature.business.domain.datasource.BusinessDataSource
import me.bookk.feature.business.domain.datasource.BusinessErrorCodes
import me.bookk.feature.business.domain.datasource.BusinessLogoDataSource
import me.bookk.feature.business.domain.impl.stubBusiness
import me.bookk.feature.business.domain.impl.stubBusinessPermissions
import me.bookk.feature.business.domain.impl.stubDayOff
import me.bookk.feature.business.domain.impl.stubDaySchedule
import me.bookk.feature.business.domain.impl.stubWorkingSchedule
import me.bookk.feature.employees.domain.api.GetEmployees
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.uuid.Uuid
import me.bookk.core.domain.entity.Error as DomainError

@OptIn(ExperimentalCoroutinesApi::class)
class UpdateBusinessImplTest {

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
        val dataSource = mock<BusinessDataSource>()
        val logoDataSource = mock<BusinessLogoDataSource>()
        val getEmployees = mock<GetEmployees>()
        val sut = UpdateBusinessImpl(dataSource, logoDataSource, getEmployees)

        fun stubSave(business: Business) {
            everySuspend { dataSource.getBusinessById(business.id) } returns business
            everySuspend { dataSource.updateBusiness(any()) } returns Unit
            everySuspend { dataSource.saveBusinessInDB(any()) } returns Unit
        }

        fun stubLogoUpload(version: String) {
            everySuspend { logoDataSource.uploadLogo(any(), any()) } returns version
            everySuspend { logoDataSource.saveLogoInDb(any(), any(), any()) } returns Unit
        }
    }

    private fun businessWhoseEmployeesAreVisible(): Business {
        return stubBusiness(
            permissions = stubBusinessPermissions().copy(
                employees = ResourcePermission(view = true),
            ),
        )
    }

    private val saturdayOnly = stubWorkingSchedule(
        days = mapOf(DayOfWeek.SATURDAY to stubDaySchedule(dayOfWeek = DayOfWeek.SATURDAY)),
    )

    private fun stubUpdate(id: Uuid, schedule: WorkingSchedule = stubWorkingSchedule()) =
        Business.Update(
            id = id,
            name = "New Name",
            description = "New Desc",
            address = "New Address",
            location = null,
            currency = Currency("USD"),
            socials = emptyMap(),
            schedule = schedule,
        )

    @Test
    fun `returns updated business with new fields`() = runUnitTest {
        given()
        val fixture = Fixture()
        val id = Uuid.random()
        val update = stubUpdate(id)
        everySuspend { fixture.dataSource.getBusinessById(id) } returns stubBusiness(id)
        everySuspend { fixture.dataSource.updateBusiness(any()) } returns Unit
        everySuspend { fixture.dataSource.saveBusinessInDB(any()) } returns Unit

        whenn()
        val result = fixture.sut(update)

        then()
        assertEquals(update.name, result.name)
        assertEquals(update.description, result.description)
        assertEquals(update.address, result.address)
    }

    @Test
    fun `returns business carrying the updated working schedule`() = runUnitTest {
        given()
        val fixture = Fixture()
        val id = Uuid.random()
        val newSchedule = stubWorkingSchedule(
            days = mapOf(DayOfWeek.MONDAY to stubDaySchedule(isActive = false)),
            dayOffs = listOf(stubDayOff()),
        )
        val update = stubUpdate(id, schedule = newSchedule)
        everySuspend { fixture.dataSource.getBusinessById(id) } returns stubBusiness(id)
        everySuspend { fixture.dataSource.updateBusiness(any()) } returns Unit
        everySuspend { fixture.dataSource.saveBusinessInDB(any()) } returns Unit

        whenn()
        val result = fixture.sut(update)

        then()
        assertEquals(newSchedule, result.schedule)
    }

    @Test
    fun `sends the updated schedule to the data source`() = runUnitTest {
        given()
        val fixture = Fixture()
        val id = Uuid.random()
        val newSchedule = stubWorkingSchedule(dayOffs = listOf(stubDayOff()))
        val update = stubUpdate(id, schedule = newSchedule)
        everySuspend { fixture.dataSource.getBusinessById(id) } returns stubBusiness(id)
        everySuspend { fixture.dataSource.updateBusiness(any()) } returns Unit
        everySuspend { fixture.dataSource.saveBusinessInDB(any()) } returns Unit

        whenn()
        fixture.sut(update)

        then()
        verifySuspend {
            fixture.dataSource.updateBusiness(
                matches({ "business with updated schedule" }) {
                    it.schedule == newSchedule
                },
            )
        }
    }

    @Test
    fun `calls updateBusiness and saveBusinessInDB`() = runUnitTest {
        given()
        val fixture = Fixture()
        val id = Uuid.random()
        val update = stubUpdate(id)
        everySuspend { fixture.dataSource.getBusinessById(id) } returns stubBusiness(id)
        everySuspend { fixture.dataSource.updateBusiness(any()) } returns Unit
        everySuspend { fixture.dataSource.saveBusinessInDB(any()) } returns Unit

        whenn()
        fixture.sut(update)

        then()
        verifySuspend { fixture.dataSource.updateBusiness(any()) }
        verifySuspend { fixture.dataSource.saveBusinessInDB(any()) }
    }

    @Test
    fun `throws ActiveDayWithoutWorkHours on corresponding error code`() = runUnitTest {
        given()
        val fixture = Fixture()
        val id = Uuid.random()
        everySuspend { fixture.dataSource.getBusinessById(id) } returns stubBusiness(id)
        everySuspend { fixture.dataSource.updateBusiness(any()) } throws
            DomainError.BusinessError(
                BusinessErrorCodes.BUSINESS_ACTIVE_DAY_WITHOUT_WORK_HOURS,
                "msg",
            )

        whenn()
        then()
        assertFailsWith<UpdateBusiness.Error.ActiveDayWithoutWorkHours> {
            fixture.sut(stubUpdate(id))
        }
    }

    @Test
    fun `throws EmptyWorkHourRange on corresponding error code`() = runUnitTest {
        given()
        val fixture = Fixture()
        val id = Uuid.random()
        everySuspend { fixture.dataSource.getBusinessById(id) } returns stubBusiness(id)
        everySuspend { fixture.dataSource.updateBusiness(any()) } throws
            DomainError.BusinessError(
                BusinessErrorCodes.BUSINESS_EMPTY_WORK_HOUR_RANGE,
                "msg",
            )

        whenn()
        then()
        assertFailsWith<UpdateBusiness.Error.EmptyWorkHourRange> {
            fixture.sut(stubUpdate(id))
        }
    }

    @Test
    fun `throws InvalidDayOffRange on corresponding error code`() = runUnitTest {
        given()
        val fixture = Fixture()
        val id = Uuid.random()
        everySuspend { fixture.dataSource.getBusinessById(id) } returns stubBusiness(id)
        everySuspend { fixture.dataSource.updateBusiness(any()) } throws
            DomainError.BusinessError(BusinessErrorCodes.BUSINESS_INVALID_DAY_OFF_RANGE, "msg")

        whenn()
        then()
        assertFailsWith<UpdateBusiness.Error.InvalidDayOffRange> {
            fixture.sut(stubUpdate(id))
        }
    }

    @Test
    fun `throws ExtraWorkDayWithoutWorkHours on corresponding error code`() = runUnitTest {
        given()
        val fixture = Fixture()
        val id = Uuid.random()
        everySuspend { fixture.dataSource.getBusinessById(id) } returns stubBusiness(id)
        everySuspend { fixture.dataSource.updateBusiness(any()) } throws
            DomainError.BusinessError(
                BusinessErrorCodes.BUSINESS_EXTRA_WORK_DAY_WITHOUT_WORK_HOURS,
                "msg",
            )

        whenn()
        then()
        assertFailsWith<UpdateBusiness.Error.ExtraWorkDayWithoutWorkHours> {
            fixture.sut(stubUpdate(id))
        }
    }

    @Test
    fun `throws ExtraWorkDayInPast on corresponding error code`() = runUnitTest {
        given()
        val fixture = Fixture()
        val id = Uuid.random()
        everySuspend { fixture.dataSource.getBusinessById(id) } returns stubBusiness(id)
        everySuspend { fixture.dataSource.updateBusiness(any()) } throws
            DomainError.BusinessError(BusinessErrorCodes.BUSINESS_EXTRA_WORK_DAY_IN_PAST, "msg")

        whenn()
        then()
        assertFailsWith<UpdateBusiness.Error.ExtraWorkDayInPast> {
            fixture.sut(stubUpdate(id))
        }
    }

    @Test
    fun `throws DuplicateExtraWorkDay on corresponding error code`() = runUnitTest {
        given()
        val fixture = Fixture()
        val id = Uuid.random()
        everySuspend { fixture.dataSource.getBusinessById(id) } returns stubBusiness(id)
        everySuspend { fixture.dataSource.updateBusiness(any()) } throws
            DomainError.BusinessError(BusinessErrorCodes.BUSINESS_DUPLICATE_EXTRA_WORK_DAY, "msg")

        whenn()
        then()
        assertFailsWith<UpdateBusiness.Error.DuplicateExtraWorkDay> {
            fixture.sut(stubUpdate(id))
        }
    }

    @Test
    fun `throws ExtraWorkDaysLimitReached on corresponding error code`() = runUnitTest {
        given()
        val fixture = Fixture()
        val id = Uuid.random()
        everySuspend { fixture.dataSource.getBusinessById(id) } returns stubBusiness(id)
        everySuspend { fixture.dataSource.updateBusiness(any()) } throws
            DomainError.BusinessError(
                BusinessErrorCodes.BUSINESS_EXTRA_WORK_DAYS_LIMIT_REACHED,
                "msg",
            )

        whenn()
        then()
        assertFailsWith<UpdateBusiness.Error.ExtraWorkDaysLimitReached> {
            fixture.sut(stubUpdate(id))
        }
    }

    @Test
    fun `sends and stores the extra work days of the updated schedule`() = runUnitTest {
        given()
        val fixture = Fixture()
        val business = stubBusiness()
        fixture.stubSave(business)
        val extraWorkDay = ExtraWorkDay(
            date = LocalDate(2026, 12, 27),
            workingTime = listOf(WorkHour(LocalTime(10, 0), LocalTime(16, 0))),
        )
        val schedule = business.schedule.copy(extraWorkDays = listOf(extraWorkDay))

        whenn()
        val result = fixture.sut(stubUpdate(business.id).copy(schedule = schedule))

        then()
        assertEquals(listOf(extraWorkDay), result.schedule.extraWorkDays)
        verifySuspend {
            fixture.dataSource.updateBusiness(
                matches { it.schedule.extraWorkDays == listOf(extraWorkDay) },
            )
        }
        verifySuspend {
            fixture.dataSource.saveBusinessInDB(
                matches { it.schedule.extraWorkDays == listOf(extraWorkDay) },
            )
        }
    }

    @Test
    fun `does not persist the business when the update call fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        val id = Uuid.random()
        everySuspend { fixture.dataSource.getBusinessById(id) } returns stubBusiness(id)
        everySuspend { fixture.dataSource.updateBusiness(any()) } throws
            DomainError.BusinessError(BusinessErrorCodes.BUSINESS_INVALID_DAY_OFF_RANGE, "msg")

        whenn()
        runCatching { fixture.sut(stubUpdate(id)) }

        then()
        verifySuspend(dev.mokkery.verify.VerifyMode.not) {
            fixture.dataSource.saveBusinessInDB(any())
        }
    }

    @Test
    fun `throws when business not found`() = runUnitTest {
        given()
        val fixture = Fixture()
        val id = Uuid.random()
        everySuspend { fixture.dataSource.getBusinessById(id) } returns null

        whenn()
        val thrown = runCatching { fixture.sut(stubUpdate(id)) }.exceptionOrNull()

        then()
        assertNotNull(thrown)
    }

    @Test
    fun `preserves cached retention when the update omits it`() = runUnitTest {
        given()
        val fixture = Fixture()
        val business = stubBusiness().copy(clientDataRetentionMonths = 36)
        everySuspend { fixture.dataSource.getBusinessById(business.id) } returns business
        everySuspend { fixture.dataSource.updateBusiness(any()) } returns Unit
        everySuspend { fixture.dataSource.saveBusinessInDB(any()) } returns Unit

        whenn()
        val result = fixture.sut(stubUpdate(business.id).copy(clientDataRetentionMonths = null))

        then()
        assertEquals(36, result.clientDataRetentionMonths)
        verifySuspend {
            fixture.dataSource.saveBusinessInDB(
                matches({ "retention" }) { it.clientDataRetentionMonths == 36 },
            )
        }
    }

    @Test
    fun `updates retention when explicitly supplied`() = runUnitTest {
        given()
        val fixture = Fixture()
        val business = stubBusiness().copy(clientDataRetentionMonths = 36)
        everySuspend { fixture.dataSource.getBusinessById(business.id) } returns business
        everySuspend { fixture.dataSource.updateBusiness(any()) } returns Unit
        everySuspend { fixture.dataSource.saveBusinessInDB(any()) } returns Unit

        whenn()
        val result = fixture.sut(stubUpdate(business.id).copy(clientDataRetentionMonths = 60))

        then()
        assertEquals(60, result.clientDataRetentionMonths)
        verifySuspend {
            fixture.dataSource.saveBusinessInDB(
                matches({ "retention" }) { it.clientDataRetentionMonths == 60 },
            )
        }
    }

    @Test
    fun `maps backend error 200035 to InvalidCurrency`() = runUnitTest {
        given()
        val fixture = Fixture()
        val id = Uuid.random()
        everySuspend { fixture.dataSource.getBusinessById(id) } returns stubBusiness(id)
        everySuspend { fixture.dataSource.updateBusiness(any()) } throws
            me.bookk.core.domain.entity.Error.BusinessError(200035, "rejected")

        whenn()
        val result = runCatching { fixture.sut(stubUpdate(id)) }

        then()
        assertFailsWith<
            me.bookk.feature.business.domain.api.business.UpdateBusiness.Error.InvalidCurrency,
            > {
            result.getOrThrow()
        }
    }

    @Test
    fun `maps backend error 200036 to CurrencyLocked`() = runUnitTest {
        given()
        val fixture = Fixture()
        val id = Uuid.random()
        everySuspend { fixture.dataSource.getBusinessById(id) } returns stubBusiness(id)
        everySuspend { fixture.dataSource.updateBusiness(any()) } throws
            me.bookk.core.domain.entity.Error.BusinessError(200036, "rejected")

        whenn()
        val result = runCatching { fixture.sut(stubUpdate(id)) }

        then()
        assertFailsWith<
            me.bookk.feature.business.domain.api.business.UpdateBusiness.Error.CurrencyLocked,
            > {
            result.getOrThrow()
        }
    }

    @Test
    fun `maps backend error 200041 to InvalidRetentionPeriod`() = runUnitTest {
        given()
        val fixture = Fixture()
        val id = Uuid.random()
        everySuspend { fixture.dataSource.getBusinessById(id) } returns stubBusiness(id)
        everySuspend { fixture.dataSource.updateBusiness(any()) } throws
            me.bookk.core.domain.entity.Error.BusinessError(200041, "rejected")

        whenn()
        val result = runCatching { fixture.sut(stubUpdate(id)) }

        then()
        assertFailsWith<
            UpdateBusiness.Error.InvalidRetentionPeriod,
            > {
            result.getOrThrow()
        }
    }

    @Test
    fun `marks the work hours as saved in the cached business`() = runUnitTest {
        given()
        val fixture = Fixture()
        val id = Uuid.random()
        everySuspend { fixture.dataSource.getBusinessById(id) } returns
            stubBusiness(id, isScheduleSet = false)
        everySuspend { fixture.dataSource.updateBusiness(any()) } returns Unit
        everySuspend { fixture.dataSource.saveBusinessInDB(any()) } returns Unit

        whenn()
        fixture.sut(stubUpdate(id))

        then()
        verifySuspend {
            fixture.dataSource.saveBusinessInDB(
                matches({
                    "saved work hours"
                }) { it.isScheduleSet },
            )
        }
    }

    @Test
    fun `refreshes the employees after the schedule changes`() = runUnitTest {
        given()
        val fixture = Fixture()
        val business = businessWhoseEmployeesAreVisible()
        fixture.stubSave(business)
        everySuspend { fixture.getEmployees.refresh(business.id) } returns emptyList()

        whenn()
        fixture.sut(stubUpdate(business.id, schedule = saturdayOnly))

        then()
        verifySuspend(VerifyMode.order) {
            fixture.dataSource.saveBusinessInDB(any())
            fixture.getEmployees.refresh(business.id)
        }
    }

    @Test
    fun `does not refresh the employees when the schedule is unchanged`() = runUnitTest {
        given()
        val fixture = Fixture()
        val business = businessWhoseEmployeesAreVisible()
        fixture.stubSave(business)

        whenn()
        fixture.sut(stubUpdate(business.id, schedule = business.schedule))

        then()
        verifySuspend(VerifyMode.not) { fixture.getEmployees.refresh(any()) }
    }

    @Test
    fun `does not refresh the employees when the user may not see them`() = runUnitTest {
        given()
        val fixture = Fixture()
        val business = stubBusiness()
        fixture.stubSave(business)

        whenn()
        fixture.sut(stubUpdate(business.id, schedule = saturdayOnly))

        then()
        verifySuspend(VerifyMode.not) { fixture.getEmployees.refresh(any()) }
    }

    @Test
    fun `returns the updated business when the employees refresh fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        val business = businessWhoseEmployeesAreVisible()
        fixture.stubSave(business)
        everySuspend { fixture.getEmployees.refresh(business.id) } throws IllegalStateException()

        whenn()
        val result = fixture.sut(stubUpdate(business.id, schedule = saturdayOnly))

        then()
        assertEquals(saturdayOnly, result.schedule)
    }

    @Test
    fun `does not refresh the employees when the update fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        val business = businessWhoseEmployeesAreVisible()
        fixture.stubSave(business)
        everySuspend { fixture.dataSource.updateBusiness(any()) } throws IllegalStateException()

        whenn()
        val result = runCatching { fixture.sut(stubUpdate(business.id, schedule = saturdayOnly)) }

        then()
        assertFailsWith<IllegalStateException> { result.getOrThrow() }
        verifySuspend(VerifyMode.not) { fixture.getEmployees.refresh(any()) }
    }

    @Test
    fun `uploads the picked logo after the business is updated`() = runUnitTest {
        given()
        val fixture = Fixture()
        val business = stubBusiness()
        val logo = byteArrayOf(1, 2, 3)
        fixture.stubSave(business)
        fixture.stubLogoUpload("v2")

        whenn()
        fixture.sut(stubUpdate(business.id).copy(logo = logo))

        then()
        verifySuspend(VerifyMode.order) {
            fixture.dataSource.updateBusiness(any())
            fixture.logoDataSource.uploadLogo(business.id, logo)
        }
    }

    @Test
    fun `stores the uploaded logo under the version the server gives it`() = runUnitTest {
        given()
        val fixture = Fixture()
        val business = stubBusiness()
        val logo = byteArrayOf(1, 2, 3)
        fixture.stubSave(business)
        fixture.stubLogoUpload("v2")

        whenn()
        fixture.sut(stubUpdate(business.id).copy(logo = logo))

        then()
        verifySuspend { fixture.logoDataSource.saveLogoInDb(business.id, "v2", logo) }
        verifySuspend {
            fixture.dataSource.saveBusinessInDB(matches { it.logoVersion == "v2" })
        }
    }

    @Test
    fun `returns business carrying the uploaded logo version`() = runUnitTest {
        given()
        val fixture = Fixture()
        val business = stubBusiness()
        fixture.stubSave(business)
        fixture.stubLogoUpload("v2")

        whenn()
        val result = fixture.sut(stubUpdate(business.id).copy(logo = byteArrayOf(1)))

        then()
        assertEquals("v2", result.logoVersion)
    }

    @Test
    fun `keeps the stored logo version when no logo is picked`() = runUnitTest {
        given()
        val fixture = Fixture()
        val business = stubBusiness().copy(logoVersion = "v1")
        fixture.stubSave(business)

        whenn()
        val result = fixture.sut(stubUpdate(business.id))

        then()
        assertEquals("v1", result.logoVersion)
        verifySuspend(VerifyMode.not) { fixture.logoDataSource.uploadLogo(any(), any()) }
    }

    @Test
    fun `does not upload the logo when the business update fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        val business = stubBusiness()
        everySuspend { fixture.dataSource.getBusinessById(business.id) } returns business
        everySuspend { fixture.dataSource.updateBusiness(any()) } throws
            DomainError.BusinessError(BusinessErrorCodes.BUSINESS_INVALID_CURRENCY, "msg")

        whenn()
        val result =
            runCatching { fixture.sut(stubUpdate(business.id).copy(logo = byteArrayOf(1))) }

        then()
        assertFailsWith<UpdateBusiness.Error.InvalidCurrency> { result.getOrThrow() }
        verifySuspend(VerifyMode.not) { fixture.logoDataSource.uploadLogo(any(), any()) }
    }

    @Test
    fun `throws LogoRejected when the server rejects the logo image`() = runUnitTest {
        listOf(
            BusinessErrorCodes.BUSINESS_LOGO_FILE_TOO_LARGE,
            BusinessErrorCodes.BUSINESS_LOGO_FORMAT_UNSUPPORTED,
            BusinessErrorCodes.BUSINESS_LOGO_NOT_SQUARE,
            BusinessErrorCodes.BUSINESS_LOGO_DIMENSIONS_TOO_LARGE,
        ).forEach { code ->
            given()
            val fixture = Fixture()
            val business = stubBusiness()
            fixture.stubSave(business)
            everySuspend { fixture.logoDataSource.uploadLogo(any(), any()) } throws
                DomainError.BusinessError(code, "msg")

            whenn()
            val result = runCatching {
                fixture.sut(stubUpdate(business.id).copy(logo = byteArrayOf(1)))
            }

            then()
            assertFailsWith<UpdateBusiness.Error.LogoRejected> { result.getOrThrow() }
        }
    }

    @Test
    fun `does not store a rejected logo`() = runUnitTest {
        given()
        val fixture = Fixture()
        val business = stubBusiness()
        fixture.stubSave(business)
        everySuspend { fixture.logoDataSource.uploadLogo(any(), any()) } throws
            DomainError.BusinessError(BusinessErrorCodes.BUSINESS_LOGO_NOT_SQUARE, "msg")

        whenn()
        runCatching { fixture.sut(stubUpdate(business.id).copy(logo = byteArrayOf(1))) }

        then()
        verifySuspend(VerifyMode.not) { fixture.logoDataSource.saveLogoInDb(any(), any(), any()) }
        verifySuspend(VerifyMode.exactly(1)) { fixture.dataSource.saveBusinessInDB(any()) }
    }
}
