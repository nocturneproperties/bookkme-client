package me.bookk.feature.booking.demo

import dev.icerock.moko.resources.desc.desc
import me.bookk.android.feature.booking.resources.BookingRes
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.designsystem.test.ViewModelTestDispatchers
import me.bookk.feature.booking.demo.di.bookingDemoModule
import me.bookk.feature.booking.domain.api.entity.SentBookingRequest
import me.bookk.feature.booking.presentation.screen.datetime.BookingDateTimeDestinations
import me.bookk.feature.booking.presentation.screen.datetime.BookingDateTimeViewModel
import me.bookk.feature.booking.presentation.screen.review.BookingReviewDestinations
import me.bookk.feature.booking.presentation.screen.review.BookingReviewViewModel
import me.bookk.feature.booking.presentation.screen.sent.BookingSentViewModel
import me.bookk.feature.booking.presentation.screen.services.BookingServicesDestinations
import me.bookk.feature.booking.presentation.screen.services.BookingServicesViewModel
import me.bookk.feature.booking.presentation.screen.specialist.BookingSpecialistDestinations
import me.bookk.feature.booking.presentation.screen.specialist.BookingSpecialistViewModel
import org.koin.core.parameter.parametersOf
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Instant

class BookingDemoFlowTest {

    private val dispatchers = ViewModelTestDispatchers()

    @BeforeTest
    fun setUp() {
        dispatchers.install()
    }

    @AfterTest
    fun tearDown() {
        dispatchers.uninstall()
    }

    private class Fixture {
        private val koin = koinApplication {
            modules(
                bookingDemoModule(),
                module { single<Clock> { FixedClock(Instant.parse("2026-12-09T08:00:00Z")) } },
            )
        }.koin
        val store = koin.get<BookingDemoStore>().also { it.open(stubSample()) }

        fun servicesStep(): BookingServicesViewModel {
            return koin.get { parametersOf(store.businessId) }
        }

        fun specialistStep(): BookingSpecialistViewModel {
            return koin.get { parametersOf(store.businessId) }
        }

        fun dateTimeStep(): BookingDateTimeViewModel {
            return koin.get { parametersOf(store.businessId) }
        }

        fun reviewStep(): BookingReviewViewModel {
            return koin.get { parametersOf(store.businessId) }
        }

        fun sentStep(request: SentBookingRequest): BookingSentViewModel {
            return koin.get { parametersOf(request) }
        }

        fun approveService(step: BookingServicesViewModel = servicesStep()) {
            val services = step.uiState.services
            services.onQuantityIncreaseRequested(services.options.first())
            step.uiState.continueButton.onClick?.invoke()
        }

        fun approveSpecialist(step: BookingSpecialistViewModel = specialistStep()) {
            step.uiState.continueButton.onClick?.invoke()
        }

        fun approveTime(step: BookingDateTimeViewModel = dateTimeStep()) {
            step.uiState.slots.items.first().slots.first().onClick()
            step.uiState.continueButton.onClick?.invoke()
        }

        fun sendRequest(step: BookingReviewViewModel = reviewStep()): SentBookingRequest {
            step.uiState.sendButton.onClick?.invoke()
            val sent = step.uiState.navigation.navigationDestination.single()
            return (sent as BookingReviewDestinations.Sent).request
        }
    }

    @Test
    fun `lists the sample's services on the first step`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val step = fixture.servicesStep()

        then()
        assertEquals(
            listOf("Haircut".desc(), "Coloring".desc()),
            step.uiState.services.options.map { it.displayName },
        )
    }

    @Test
    fun `lists another sample's services on the open first step`() = runUnitTest {
        given()
        val fixture = Fixture()
        val step = fixture.servicesStep()

        whenn()
        fixture.store.open(stubOtherSample())

        then()
        assertEquals(
            listOf("Trial lesson".desc()),
            step.uiState.services.options.map { it.displayName },
        )
    }

    @Test
    fun `clears the picked services when another sample opens`() = runUnitTest {
        given()
        val fixture = Fixture()
        val step = fixture.servicesStep()
        step.uiState.services.onQuantityIncreaseRequested(step.uiState.services.options.first())

        whenn()
        fixture.store.open(stubOtherSample())

        then()
        assertTrue(step.uiState.services.selectedItems.isEmpty())
        assertFalse(step.uiState.continueButton.isEnabled)
    }

    @Test
    fun `continues to the specialist step with a picked service`() = runUnitTest {
        given()
        val fixture = Fixture()
        val step = fixture.servicesStep()

        whenn()
        fixture.approveService(step)

        then()
        assertEquals(
            listOf(BookingServicesDestinations.Specialist(fixture.store.businessId)),
            step.uiState.navigation.navigationDestination.toList(),
        )
    }

    @Test
    fun `continues to the date and time step with the first specialist`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.approveService()
        val step = fixture.specialistStep()

        whenn()
        fixture.approveSpecialist(step)

        then()
        assertEquals(
            listOf(BookingSpecialistDestinations.DateTime(fixture.store.businessId)),
            step.uiState.navigation.navigationDestination.toList(),
        )
    }

    @Test
    fun `offers free times when the date and time step opens`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.approveService()
        fixture.approveSpecialist()

        whenn()
        val step = fixture.dateTimeStep()

        then()
        assertTrue(step.uiState.slots.items.flatMap { it.slots }.isNotEmpty())
    }

    @Test
    fun `continues to the review step with a picked time`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.approveService()
        fixture.approveSpecialist()
        val step = fixture.dateTimeStep()

        whenn()
        fixture.approveTime(step)

        then()
        assertEquals(
            listOf(BookingDateTimeDestinations.Review(fixture.store.businessId)),
            step.uiState.navigation.navigationDestination.toList(),
        )
    }

    @Test
    fun `opens request sent for the approved specialist once the request is sent`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.approveService()
        fixture.approveSpecialist()
        fixture.approveTime()

        whenn()
        val request = fixture.sendRequest()

        then()
        assertEquals(fixture.store.businessId, request.businessId)
        assertEquals(fixture.store.specialists.value.first().id, request.specialistId)
    }

    @Test
    fun `shows the sent request waiting for confirmation`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.approveService()
        fixture.approveSpecialist()
        fixture.approveTime()
        val request = fixture.sendRequest()

        whenn()
        val step = fixture.sentStep(request)

        then()
        assertEquals(
            BookingRes.strings.booking_sent_status_waiting.desc(),
            step.uiState.booking?.status,
        )
    }

    @Test
    fun `shows the sample business with its contacts once the request is sent`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.approveService()
        fixture.approveSpecialist()
        fixture.approveTime()
        val request = fixture.sendRequest()

        whenn()
        val step = fixture.sentStep(request)

        then()
        val strings = BookingRes.strings
        val business = step.uiState.business
        assertEquals("Studio Lina".desc(), business?.name)
        assertEquals(strings.booking_details_navigate.desc(), business?.navigate?.label)
        assertEquals(
            listOf(
                strings.booking_details_call.desc(),
                strings.booking_details_instagram.desc(),
                strings.booking_details_telegram.desc(),
            ),
            business?.contacts?.map { it.label },
        )
    }
}
