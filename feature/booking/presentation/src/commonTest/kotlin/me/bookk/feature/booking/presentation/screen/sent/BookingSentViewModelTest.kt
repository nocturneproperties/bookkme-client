package me.bookk.feature.booking.presentation.screen.sent

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.desc.joinToStringDesc
import dev.icerock.moko.resources.format
import dev.mokkery.MockMode
import dev.mokkery.answering.returns
import dev.mokkery.answering.throws
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.mock
import dev.mokkery.verify
import dev.mokkery.verifySuspend
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.datetime.LocalDateTime
import library.device.api.DeviceFacade
import library.money.api.Money
import me.bookk.android.feature.booking.resources.BookingRes
import me.bookk.core.config.ClientAppUrl
import me.bookk.core.presentation.VmArgs
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.designsystem.resources.color.ColorToken
import me.bookk.designsystem.test.FakeDateLocalizer
import me.bookk.designsystem.test.FakeErrorMapper
import me.bookk.designsystem.test.TestException
import me.bookk.designsystem.test.ViewModelTestDispatchers
import me.bookk.designsystem.test.assertMappedSingle
import me.bookk.designsystem.test.failOnceThenSuspend
import me.bookk.feature.booking.domain.api.GetBookingBusiness
import me.bookk.feature.booking.domain.api.GetSentBooking
import me.bookk.feature.booking.domain.api.entity.BookingBusiness
import me.bookk.feature.booking.domain.api.entity.BookingBusiness.Contact
import me.bookk.feature.booking.domain.api.entity.BookingBusiness.ContactKind
import me.bookk.feature.booking.domain.api.entity.SentBooking
import me.bookk.feature.booking.domain.api.entity.SentBooking.BookedService
import me.bookk.feature.booking.domain.api.entity.SentBooking.ServiceGroup
import me.bookk.feature.booking.domain.api.entity.SentBookingRequest
import me.bookk.feature.booking.presentation.FakeBookingStateFactory
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Instant
import kotlin.uuid.Uuid

class BookingSentViewModelTest {

    private val dispatchers = ViewModelTestDispatchers()

    @BeforeTest
    fun setUp() {
        dispatchers.install()
    }

    @AfterTest
    fun tearDown() {
        dispatchers.uninstall()
    }

    private val businessId = Uuid.random()
    private val request = SentBookingRequest(
        businessId = businessId,
        specialistId = Uuid.random(),
        startsAt = Instant.parse("2026-11-24T12:30:00Z"),
    )
    private val sentBooking = SentBooking(
        id = Uuid.random(),
        startsAt = LocalDateTime(2026, 11, 24, 14, 30),
        endsAt = LocalDateTime(2026, 11, 24, 15, 35),
        specialistName = "Anna Kovalenko",
        serviceGroups = listOf(
            ServiceGroup(
                "Hair",
                listOf(BookedService("Haircut", 1), BookedService("Beard trim", 2)),
            ),
            ServiceGroup("Nails", listOf(BookedService("Manicure", 1))),
        ),
        total = Money(14_000, Money.SupportedCurrency.EUR),
        status = SentBooking.Status.WAITING_FOR_CONFIRMATION,
    )

    private inner class Fixture {
        val booking = MutableStateFlow<SentBooking?>(sentBooking)
        val getSentBooking = mock<GetSentBooking> {
            every { flow(request) } returns booking
        }
        val business = MutableStateFlow<BookingBusiness?>(null)
        val getBookingBusiness = mock<GetBookingBusiness> {
            every { flow(businessId) } returns business
            everySuspend { refresh(businessId) } returns Unit
        }
        val device = mock<DeviceFacade>(MockMode.autofill)
        val errorMapper = FakeErrorMapper()

        fun sut(): BookingSentViewModel {
            return BookingSentViewModel(
                request = request,
                getSentBooking = getSentBooking,
                getBookingBusiness = getBookingBusiness,
                dateLocalizer = FakeDateLocalizer(),
                clientAppUrl = ClientAppUrl("https://app.bookkme.test"),
                device = device,
                stateFactory = FakeBookingStateFactory(),
                vmArgs = VmArgs(errorMapper),
            )
        }
    }

    @Test
    fun `shows the day of the sent request`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val state = fixture.sut().uiState

        then()
        assertEquals("2026-11-24".desc(), state.booking?.day)
    }

    @Test
    fun `shows the time and specialist of the sent request`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val state = fixture.sut().uiState

        then()
        val strings = BookingRes.strings
        assertEquals(
            strings.booking_review_details.format(
                strings.booking_review_time_range.format("14:30", "15:35"),
                "Anna Kovalenko",
            ),
            state.booking?.details,
        )
    }

    @Test
    fun `shows the total price of the sent request`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val state = fixture.sut().uiState

        then()
        assertEquals(sentBooking.total.toString().desc(), state.booking?.total)
    }

    @Test
    fun `lists the booked services on a line per service group`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val state = fixture.sut().uiState

        then()
        val strings = BookingRes.strings
        val hair = listOf(
            "Haircut".desc(),
            strings.booking_review_service_count.format("Beard trim", 2),
        ).joinToStringDesc(", ")
        val nails = listOf("Manicure".desc()).joinToStringDesc(", ")
        assertEquals(
            listOf<StringDesc>(
                strings.booking_sent_service_group.format("Hair", hair),
                strings.booking_sent_service_group.format("Nails", nails),
            ),
            state.booking?.serviceGroups,
        )
    }

    @Test
    fun `lists only the services of a group without a name`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.booking.value = sentBooking.copy(
            serviceGroups = listOf(ServiceGroup("", listOf(BookedService("Haircut", 1)))),
        )

        whenn()
        val state = fixture.sut().uiState

        then()
        assertEquals(
            listOf(listOf("Haircut".desc()).joinToStringDesc(", ")),
            state.booking?.serviceGroups,
        )
    }

    @Test
    fun `shows the request waiting for confirmation`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val state = fixture.sut().uiState

        then()
        assertEquals(BookingRes.strings.booking_sent_status_waiting.desc(), state.booking?.status)
        assertEquals(ColorToken.ChartOrange, state.booking?.statusColor)
    }

    @Test
    fun `shows the request confirmed once the business confirms it`() = runUnitTest {
        given()
        val fixture = Fixture()
        val state = fixture.sut().uiState

        whenn()
        fixture.booking.value = sentBooking.copy(status = SentBooking.Status.CONFIRMED)

        then()
        assertEquals(BookingRes.strings.booking_sent_status_confirmed.desc(), state.booking?.status)
        assertEquals(ColorToken.Success, state.booking?.statusColor)
    }

    @Test
    fun `shows no request card until the sent request is cached`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.booking.value = null

        whenn()
        val state = fixture.sut().uiState

        then()
        assertNull(state.booking)
    }

    @Test
    fun `shows the error when the sent request cannot be read`() = runUnitTest {
        given()
        val fixture = Fixture()
        every { fixture.getSentBooking.flow(request) } returns failOnceThenSuspend(TestException())

        whenn()
        fixture.sut()

        then()
        fixture.errorMapper.assertMappedSingle(TestException::class)
    }

    @Test
    fun `shows the business the request was sent to`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.business.value = BookingBusiness(
            name = "Lumen Hair Studio",
            description = "Hair, colour and styling",
            logoPath = "/files/logo.webp",
        )

        whenn()
        val state = fixture.sut().uiState

        then()
        assertEquals("Lumen Hair Studio".desc(), state.business?.name)
        assertEquals("Hair, colour and styling".desc(), state.business?.description)
        assertEquals("https://app.bookkme.test/files/logo.webp", state.business?.logoUrl)
    }

    @Test
    fun `skips quotes around a word of the business's name in its initials`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.business.value = BookingBusiness("Студія «Ліна» & Ко")

        whenn()
        val state = fixture.sut().uiState

        then()
        assertEquals("СЛ", state.business?.initials)
    }

    @Test
    fun `opens the business's address in maps when navigate is tapped`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.business.value = BookingBusiness("Lumen", address = "12 Rynok Square, Lviv")
        val state = fixture.sut().uiState

        whenn()
        state.business?.navigate?.onClick?.invoke()

        then()
        verify { fixture.device.openMapFor("12 Rynok Square, Lviv") }
    }

    @Test
    fun `calls the business when its phone is tapped`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.business.value = BookingBusiness(
            name = "Lumen",
            contacts = listOf(Contact(ContactKind.PHONE, "+380 44 123 45 67")),
        )
        val state = fixture.sut().uiState

        whenn()
        state.business?.contacts?.single()?.onClick?.invoke()

        then()
        verify { fixture.device.dial("+380441234567") }
    }

    @Test
    fun `leaves out navigate and contacts the business has not filled in`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.business.value = BookingBusiness("Lumen")

        whenn()
        val state = fixture.sut().uiState

        then()
        assertNull(state.business?.navigate)
        assertEquals(emptyList(), state.business?.contacts)
    }

    @Test
    fun `shows no business until it is cached`() = runUnitTest {
        given()
        val fixture = Fixture()
        val state = fixture.sut().uiState
        val businessBefore = state.business

        whenn()
        fixture.business.value = BookingBusiness("Lumen")

        then()
        assertNull(businessBefore)
        assertEquals("Lumen".desc(), state.business?.name)
    }

    @Test
    fun `refreshes the business when the step opens`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut()

        then()
        verifySuspend { fixture.getBookingBusiness.refresh(businessId) }
    }

    @Test
    fun `keeps the cached business and shows no message when refreshing it fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.business.value = BookingBusiness("Lumen")
        everySuspend { fixture.getBookingBusiness.refresh(businessId) } throws TestException()

        whenn()
        val state = fixture.sut().uiState

        then()
        assertEquals("Lumen".desc(), state.business?.name)
        assertEquals(emptyList(), fixture.errorMapper.mappedErrors.toList())
    }

    @Test
    fun `opens the request details when the waiting request is tapped`() = runUnitTest {
        given()
        val fixture = Fixture()
        val state = fixture.sut().uiState

        whenn()
        state.booking?.onClick?.invoke()

        then()
        assertEquals(
            listOf<BookingSentDestinations>(BookingSentDestinations.RequestDetails(sentBooking.id)),
            state.navigation.navigationDestination,
        )
    }

    @Test
    fun `opens the appointment details when the confirmed booking is tapped`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.booking.value = sentBooking.copy(status = SentBooking.Status.CONFIRMED)
        val state = fixture.sut().uiState

        whenn()
        state.booking?.onClick?.invoke()

        then()
        assertEquals(
            listOf<BookingSentDestinations>(
                BookingSentDestinations.AppointmentDetails(sentBooking.id),
            ),
            state.navigation.navigationDestination,
        )
    }

    @Test
    fun `labels the main button done`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val state = fixture.sut().uiState

        then()
        assertEquals(BookingRes.strings.booking_sent_done.desc(), state.doneButton.text)
    }

    @Test
    fun `returns home when done is tapped`() = runUnitTest {
        given()
        val fixture = Fixture()
        val state = fixture.sut().uiState

        whenn()
        state.doneButton.onClick?.invoke()

        then()
        assertEquals(
            listOf<BookingSentDestinations>(BookingSentDestinations.Home),
            state.navigation.navigationDestination,
        )
    }

    @Test
    fun `returns home on back instead of to the review`() = runUnitTest {
        given()
        val fixture = Fixture()
        val state = fixture.sut().uiState

        whenn()
        state.appBar.onBackClick?.invoke()

        then()
        assertEquals(
            listOf<BookingSentDestinations>(BookingSentDestinations.Home),
            state.navigation.navigationDestination,
        )
    }

    @Test
    fun `opens the same business's services to book something else`() = runUnitTest {
        given()
        val fixture = Fixture()
        val state = fixture.sut().uiState

        whenn()
        state.bookAgainButton.onClick?.invoke()

        then()
        assertEquals(BookingRes.strings.booking_sent_book_again.desc(), state.bookAgainButton.text)
        assertEquals(
            listOf<BookingSentDestinations>(BookingSentDestinations.Services(businessId)),
            state.navigation.navigationDestination,
        )
    }
}
