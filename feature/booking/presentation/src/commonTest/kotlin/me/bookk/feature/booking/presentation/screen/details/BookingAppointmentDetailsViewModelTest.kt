package me.bookk.feature.booking.presentation.screen.details

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.desc.image.ImageDesc
import dev.icerock.moko.resources.desc.image.asImageDesc
import dev.icerock.moko.resources.format
import dev.mokkery.MockMode
import dev.mokkery.answering.returns
import dev.mokkery.answering.throws
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.datetime.LocalDateTime
import library.device.api.DeviceFacade
import library.money.api.Money
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.android.feature.booking.resources.BookingRes
import me.bookk.core.config.ClientAppUrl
import me.bookk.core.domain.entity.BookingReference
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.error.PresentationNotification
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.designsystem.resources.color.ColorToken
import me.bookk.designsystem.resources.icon.chat
import me.bookk.designsystem.resources.icon.directions
import me.bookk.designsystem.resources.icon.phone
import me.bookk.designsystem.test.FakeDateLocalizer
import me.bookk.designsystem.test.FakeErrorMapper
import me.bookk.designsystem.test.TestException
import me.bookk.designsystem.test.ViewModelTestDispatchers
import me.bookk.designsystem.test.assertEmpty
import me.bookk.designsystem.test.assertMappedSingle
import me.bookk.designsystem.test.assertSingle
import me.bookk.designsystem.test.failOnceThenSuspend
import me.bookk.feature.booking.domain.api.GetBookingAppointmentDetails
import me.bookk.feature.booking.domain.api.GetBookingBusiness
import me.bookk.feature.booking.domain.api.entity.BookingAppointmentDetails
import me.bookk.feature.booking.domain.api.entity.BookingAppointmentDetails.Status
import me.bookk.feature.booking.domain.api.entity.BookingBusiness
import me.bookk.feature.booking.domain.api.entity.BookingBusiness.Contact
import me.bookk.feature.booking.domain.api.entity.BookingBusiness.ContactKind
import me.bookk.feature.booking.domain.api.entity.BookingSummary
import me.bookk.feature.booking.domain.api.entity.BookingSummary.BookedService
import me.bookk.feature.booking.presentation.FakeBookingStateFactory
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.uuid.Uuid

class BookingAppointmentDetailsViewModelTest {

    private val dispatchers = ViewModelTestDispatchers()

    @BeforeTest
    fun setUp() {
        dispatchers.install()
    }

    @AfterTest
    fun tearDown() {
        dispatchers.uninstall()
    }

    private val appointmentId = Uuid.random()
    private val businessId = Uuid.random()
    private val confirmed = BookingAppointmentDetails(
        id = appointmentId,
        businessId = businessId,
        summary = BookingSummary(
            businessName = "Studio Lumen",
            specialistName = "Anna Kovalenko",
            startsAt = LocalDateTime(2026, 11, 24, 14, 30),
            endsAt = LocalDateTime(2026, 11, 24, 15, 35),
            note = "Short at the back.",
            services = listOf(BookedService("Haircut", 1, Money(60_000, UAH))),
            total = Money(60_000, UAH),
        ),
        status = Status.CONFIRMED,
    )

    private inner class Fixture {
        val details = MutableStateFlow<BookingAppointmentDetails?>(confirmed)
        val getBookingAppointmentDetails = mock<GetBookingAppointmentDetails> {
            every { flow(appointmentId) } returns details
        }
        val business = MutableStateFlow<BookingBusiness?>(null)
        val getBookingBusiness = mock<GetBookingBusiness> {
            every { flow(businessId) } returns business
            everySuspend { refresh(any()) } returns Unit
        }
        val device = mock<DeviceFacade>(MockMode.autofill)
        val errorMapper = FakeErrorMapper()

        fun failRefreshing(error: Throwable) {
            everySuspend { getBookingBusiness.refresh(any()) } throws error
        }

        fun showBusiness(business: BookingBusiness) {
            this.business.value = business
        }

        fun tapContact(kind: ContactKind, value: String) {
            showBusiness(BookingBusiness("Studio Lumen", contacts = listOf(Contact(kind, value))))
            sut().uiState.business?.contacts?.single()?.onClick?.invoke()
        }

        fun sut(): BookingAppointmentDetailsViewModel {
            return BookingAppointmentDetailsViewModel(
                appointmentId = appointmentId,
                getBookingAppointmentDetails = getBookingAppointmentDetails,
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
    fun `shows the business, when, with whom and the client's note`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val state = fixture.sut().uiState

        then()
        val strings = BookingRes.strings
        assertEquals("Studio Lumen".desc(), state.business?.name)
        assertEquals(
            listOf(
                Pair(
                    strings.booking_details_when.desc(),
                    strings.booking_details_when_value.format(
                        "2026-11-24",
                        strings.booking_review_time_range.format("14:30", "15:35"),
                    ),
                ),
                Pair(strings.booking_details_with.desc(), "Anna Kovalenko".desc()),
                Pair(strings.booking_details_note.desc(), "Short at the back.".desc()),
            ),
            state.booking?.rows?.map { it.title to it.value },
        )
    }

    @Test
    fun `shows the booking reference of the appointment as a number`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.details.value = confirmed.copy(reference = BookingReference(4829137))

        whenn()
        val state = fixture.sut().uiState

        then()
        assertEquals(
            BookingRes.strings.booking_details_reference_number.format("482 9137"),
            state.booking?.reference,
        )
    }

    @Test
    fun `keeps the booking reference of the appointment out of the rows`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.details.value = confirmed.copy(reference = BookingReference(4829137))

        whenn()
        val state = fixture.sut().uiState

        then()
        assertEquals(
            false,
            state.booking?.rows?.any { it.value == "482 9137".desc() },
        )
    }

    @Test
    fun `shows no booking reference when the appointment has none`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.details.value = confirmed.copy(reference = null)

        whenn()
        val state = fixture.sut().uiState

        then()
        assertNull(state.booking?.reference)
    }

    @Test
    fun `shows the booked services and their total`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val state = fixture.sut().uiState

        then()
        val price = Money(60_000, UAH).toString().desc()
        assertEquals(
            listOf(Pair("Haircut".desc(), price)),
            state.booking?.services?.map { it.title to it.value },
        )
        assertEquals(price, state.booking?.total)
    }

    @Test
    fun `shows a scheduled appointment confirmed`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val state = fixture.sut().uiState

        then()
        assertStatus(
            state,
            BookingRes.strings.booking_sent_status_confirmed.desc(),
            ColorToken.Success,
            BookingRes.strings.booking_details_confirmed_explanation.format("Studio Lumen"),
        )
    }

    @Test
    fun `shows a past appointment done`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.details.value = confirmed.copy(status = Status.COMPLETED)

        whenn()
        val state = fixture.sut().uiState

        then()
        assertStatus(
            state,
            BookingRes.strings.booking_details_status_done.desc(),
            ColorToken.SecondaryText,
            BookingRes.strings.booking_details_done_explanation.desc(),
        )
    }

    @Test
    fun `shows a cancelled appointment cancelled`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.details.value = confirmed.copy(status = Status.CANCELLED)

        whenn()
        val state = fixture.sut().uiState

        then()
        assertStatus(
            state,
            BookingRes.strings.booking_details_status_cancelled.desc(),
            ColorToken.Error,
            BookingRes.strings.booking_details_cancelled_explanation.desc(),
        )
    }

    @Test
    fun `shows a no-show appointment missed`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.details.value = confirmed.copy(status = Status.MISSED)

        whenn()
        val state = fixture.sut().uiState

        then()
        assertStatus(
            state,
            BookingRes.strings.booking_details_status_missed.desc(),
            ColorToken.Error,
            BookingRes.strings.booking_details_missed_explanation.desc(),
        )
    }

    @Test
    fun `offers no action on an appointment`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val state = fixture.sut().uiState

        then()
        assertFalse(state.actionButton.isVisible)
    }

    @Test
    fun `goes back once the appointment is gone`() = runUnitTest {
        given()
        val fixture = Fixture()
        val state = fixture.sut().uiState

        whenn()
        fixture.details.value = null

        then()
        assertEquals(
            listOf<BookingDetailsDestinations>(BookingDetailsDestinations.Back),
            state.navigation.navigationDestination,
        )
    }

    @Test
    fun `shows a failed appointment load once`() = runUnitTest {
        given()
        val fixture = Fixture()
        every { fixture.getBookingAppointmentDetails.flow(appointmentId) } returns
            failOnceThenSuspend(TestException())

        whenn()
        val state = fixture.sut().uiState

        then()
        state.notifications.assertSingle<PresentationNotification.GlobalMessage>()
        fixture.errorMapper.assertMappedSingle(TestException::class)
    }

    @Test
    fun `goes back from the native back button`() = runUnitTest {
        given()
        val fixture = Fixture()
        val state = fixture.sut().uiState

        whenn()
        state.appBar.onBackClick?.invoke()

        then()
        assertEquals(
            listOf<BookingDetailsDestinations>(BookingDetailsDestinations.Back),
            state.navigation.navigationDestination,
        )
    }

    private fun assertStatus(
        state: BookingDetailsState,
        label: StringDesc,
        color: ColorToken,
        explanation: StringDesc,
    ) {
        assertEquals(label, state.booking?.status)
        assertEquals(color, state.booking?.statusColor)
        assertEquals(explanation, state.booking?.statusExplanation)
    }

    private companion object {
        val UAH = Money.SupportedCurrency.UAH
    }

    @Test
    fun `refreshes the business when the appointment opens`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut()

        then()
        verifySuspend { fixture.getBookingBusiness.refresh(businessId) }
    }

    @Test
    fun `keeps the booking and shows no message when refreshing the business fails`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            fixture.failRefreshing(TestException())

            whenn()
            val state = fixture.sut().uiState

            then()
            state.notifications.assertEmpty()
            assertNotNull(state.booking)
        }

    @Test
    fun `shows the logo, description, navigation and contacts of the business`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.showBusiness(
            BookingBusiness(
                name = "Studio Lumen",
                description = "Hair, colour and styling",
                logoPath = "/logo?version=v1",
                address = "12 Rynok Square, Lviv",
                contacts = ContactKind.entries.map { Contact(it, "380501234567") },
            ),
        )

        whenn()
        val business = fixture.sut().uiState.business

        then()
        val strings = BookingRes.strings
        val images = DesignSystem.images
        assertEquals("SL", business?.initials)
        assertEquals("Hair, colour and styling".desc(), business?.description)
        assertEquals("https://app.bookkme.test/logo?version=v1", business?.logoUrl)
        assertEquals(strings.booking_details_navigate.desc(), business?.navigate?.label)
        assertEquals(ImageDesc.directions, business?.navigate?.icon)
        assertEquals(
            listOf(
                strings.booking_details_call.desc() to ImageDesc.phone,
                strings.booking_details_instagram.desc() to images.instagram.asImageDesc(),
                strings.booking_details_telegram.desc() to images.telegram.asImageDesc(),
                strings.booking_details_viber.desc() to images.viber.asImageDesc(),
                strings.booking_details_whatsapp.desc() to ImageDesc.chat,
            ),
            business?.contacts?.map { it.label to it.icon },
        )
    }

    @Test
    fun `shows only the name and initials of a business with nothing filled in`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val business = fixture.sut().uiState.business

        then()
        assertEquals("Studio Lumen".desc(), business?.name)
        assertEquals("SL", business?.initials)
        assertNull(business?.logoUrl)
        assertNull(business?.description)
        assertNull(business?.navigate)
        assertEquals(emptyList(), business?.contacts)
    }

    @Test
    fun `navigates to the location of the business when it has one`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.showBusiness(
            BookingBusiness(
                name = "Studio Lumen",
                address = "12 Rynok Square, Lviv",
                location = BookingBusiness.Location(lat = 49.84, lng = 24.03),
            ),
        )
        val state = fixture.sut().uiState

        whenn()
        state.business?.navigate?.onClick?.invoke()

        then()
        verify { fixture.device.openMapAt(49.84, 24.03) }
        verify(VerifyMode.not) { fixture.device.openMapFor(any()) }
    }

    @Test
    fun `navigates to the address of a business without a location`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.showBusiness(
            BookingBusiness(name = "Studio Lumen", address = "12 Rynok Square, Lviv"),
        )
        val state = fixture.sut().uiState

        whenn()
        state.business?.navigate?.onClick?.invoke()

        then()
        verify { fixture.device.openMapFor("12 Rynok Square, Lviv") }
    }

    @Test
    fun `calls the phone number without its spaces and brackets`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.tapContact(ContactKind.PHONE, "+380 (50) 123-45-67")

        then()
        verify { fixture.device.dial("+380501234567") }
    }

    @Test
    fun `opens each messenger with the contact however the business wrote it`() = runUnitTest {
        given()
        val expectedUrls = listOf(
            Contact(ContactKind.INSTAGRAM, "lumen.hair") to "https://instagram.com/lumen.hair",
            Contact(ContactKind.INSTAGRAM, "@lumen.hair") to "https://instagram.com/lumen.hair",
            Contact(ContactKind.INSTAGRAM, "https://www.instagram.com/lumen.hair/?hl=uk") to
                "https://instagram.com/lumen.hair",
            Contact(ContactKind.TELEGRAM, "@lumen_hair") to "https://t.me/lumen_hair",
            Contact(ContactKind.TELEGRAM, "t.me/lumen_hair") to "https://t.me/lumen_hair",
            Contact(ContactKind.TELEGRAM, "+380 50 123 45 67") to "https://t.me/+380501234567",
            Contact(ContactKind.VIBER, "+380 50 123 45 67") to
                "viber://chat?number=%2B380501234567",
            Contact(ContactKind.WHATSAPP, "+380 50 123 45 67") to "https://wa.me/380501234567",
            Contact(ContactKind.WHATSAPP, "00380501234567") to "https://wa.me/380501234567",
        )

        whenn()
        val fixtures = expectedUrls.map { (contact, _) ->
            Fixture().apply { tapContact(contact.kind, contact.value) }
        }

        then()
        fixtures.zip(expectedUrls).forEach { (fixture, expected) ->
            verify { fixture.device.openUrlPreview(expected.second) }
        }
    }

    @Test
    fun `leaves out contacts that cannot be opened`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.showBusiness(
            BookingBusiness(
                name = "Studio Lumen",
                contacts = listOf(
                    Contact(ContactKind.PHONE, "ask at the desk"),
                    Contact(ContactKind.INSTAGRAM, "our page"),
                    Contact(ContactKind.TELEGRAM, "@"),
                    Contact(ContactKind.VIBER, "lumen"),
                    Contact(ContactKind.WHATSAPP, "lumen"),
                    Contact(ContactKind.VIBER, "050 123 45 67"),
                    Contact(ContactKind.WHATSAPP, "050 123 45 67"),
                ),
            ),
        )

        whenn()
        val state = fixture.sut().uiState

        then()
        assertEquals(emptyList(), state.business?.contacts)
    }

    @Test
    fun `shows the business's name from the booking until the business is cached`() = runUnitTest {
        given()
        val fixture = Fixture()
        val state = fixture.sut().uiState
        val nameBefore = state.business?.name

        whenn()
        fixture.business.value = BookingBusiness(name = "New name")

        then()
        assertEquals("Studio Lumen".desc(), nameBefore)
        assertEquals("New name".desc(), state.business?.name)
    }

    @Test
    fun `observes the business once while the booking changes`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut()

        whenn()
        fixture.details.value = fixture.details.value?.copy(reference = BookingReference(4829137))

        then()
        verify(VerifyMode.exactly(1)) { fixture.getBookingBusiness.flow(businessId) }
        verifySuspend(VerifyMode.exactly(1)) { fixture.getBookingBusiness.refresh(businessId) }
    }
}
