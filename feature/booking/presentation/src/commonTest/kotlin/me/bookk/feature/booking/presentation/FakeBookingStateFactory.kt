package me.bookk.feature.booking.presentation

import dev.icerock.moko.resources.desc.StringDesc
import me.bookk.designsystem.test.FakeAppBarState
import me.bookk.designsystem.test.FakeButtonState
import me.bookk.designsystem.test.FakeDatePickerState
import me.bookk.designsystem.test.FakeListState
import me.bookk.designsystem.test.FakeNavigationState
import me.bookk.designsystem.test.FakeNotificationState
import me.bookk.designsystem.test.FakeQuantitySelectPickerState
import me.bookk.designsystem.test.FakeRadioButtonState
import me.bookk.designsystem.test.FakeTextFieldState
import me.bookk.designsystem.uistate.WeekPages
import me.bookk.feature.booking.presentation.screen.BookingBusinessItem
import me.bookk.feature.booking.presentation.screen.BookingTotal
import me.bookk.feature.booking.presentation.screen.DemoBusinessNotice
import me.bookk.feature.booking.presentation.screen.bookings.BookingsDestinations
import me.bookk.feature.booking.presentation.screen.bookings.BookingsListItem
import me.bookk.feature.booking.presentation.screen.bookings.BookingsState
import me.bookk.feature.booking.presentation.screen.datetime.BookingDateTimeDestinations
import me.bookk.feature.booking.presentation.screen.datetime.BookingDateTimeState
import me.bookk.feature.booking.presentation.screen.datetime.BookingDayItem
import me.bookk.feature.booking.presentation.screen.datetime.SlotGroupItem
import me.bookk.feature.booking.presentation.screen.details.BookingDetailsDestinations
import me.bookk.feature.booking.presentation.screen.details.BookingDetailsItem
import me.bookk.feature.booking.presentation.screen.details.BookingDetailsState
import me.bookk.feature.booking.presentation.screen.review.BookingReviewDestinations
import me.bookk.feature.booking.presentation.screen.review.BookingReviewState
import me.bookk.feature.booking.presentation.screen.review.BusinessMessage
import me.bookk.feature.booking.presentation.screen.review.ReviewSummary
import me.bookk.feature.booking.presentation.screen.sent.BookingSentDestinations
import me.bookk.feature.booking.presentation.screen.sent.BookingSentState
import me.bookk.feature.booking.presentation.screen.sent.SentBookingItem
import me.bookk.feature.booking.presentation.screen.services.BookingServicesDestinations
import me.bookk.feature.booking.presentation.screen.services.BookingServicesState
import me.bookk.feature.booking.presentation.screen.services.ServiceGroupItem
import me.bookk.feature.booking.presentation.screen.services.ServiceOption
import me.bookk.feature.booking.presentation.screen.specialist.BookingSpecialistDestinations
import me.bookk.feature.booking.presentation.screen.specialist.BookingSpecialistState
import me.bookk.feature.booking.presentation.screen.specialist.SpecialistItem

class FakeBookingStateFactory : BookingStateFactory {
    override fun createBookingServicesState(): BookingServicesState {
        return FakeBookingServicesState()
    }

    override fun createBookingSpecialistState(): BookingSpecialistState {
        return FakeBookingSpecialistState()
    }

    override fun createBookingDateTimeState(): BookingDateTimeState {
        return FakeBookingDateTimeState()
    }

    override fun createBookingReviewState(): BookingReviewState {
        return FakeBookingReviewState()
    }

    override fun createBookingSentState(): BookingSentState {
        return FakeBookingSentState()
    }

    override fun createBookingDetailsState(): BookingDetailsState {
        return FakeBookingDetailsState()
    }

    override fun createBookingsState(): BookingsState {
        return FakeBookingsState()
    }
}

class FakeBookingServicesState : BookingServicesState {
    override val appBar = FakeAppBarState()
    override var businessName: StringDesc? = null
    override var demoNotice: DemoBusinessNotice? = null
    override val groups = FakeListState<ServiceGroupItem>()
    override val services = FakeQuantitySelectPickerState<ServiceOption>()
    override var total: BookingTotal? = null
    override val continueButton = FakeButtonState()
    override val notifications = FakeNotificationState()
    override val navigation = FakeNavigationState<BookingServicesDestinations>()
}

class FakeBookingSpecialistState : BookingSpecialistState {
    override val appBar = FakeAppBarState()
    override var businessName: StringDesc? = null
    override val specialists = FakeListState<SpecialistItem>()
    override var total: BookingTotal? = null
    override val continueButton = FakeButtonState()
    override val notifications = FakeNotificationState()
    override val navigation = FakeNavigationState<BookingSpecialistDestinations>()
}

class FakeBookingDateTimeState : BookingDateTimeState {
    override val appBar = FakeAppBarState()
    override var businessName: StringDesc? = null
    override var specialistName: StringDesc? = null
    override var monthTitle: StringDesc? = null
    override val pickDateButton = FakeButtonState()
    override val datePicker = FakeDatePickerState()
    override var weeks: WeekPages<BookingDayItem> = WeekPages.empty()
    override var onPreviousWeek: () -> Unit = {}
    override var onNextWeek: () -> Unit = {}
    override var minNotice: StringDesc? = null
    override val slots = FakeListState<SlotGroupItem>()
    override var total: BookingTotal? = null
    override val continueButton = FakeButtonState()
    override val notifications = FakeNotificationState()
    override val navigation = FakeNavigationState<BookingDateTimeDestinations>()
}

class FakeBookingReviewState : BookingReviewState {
    override val appBar = FakeAppBarState()
    override var businessName: StringDesc? = null
    override var demoNotice: DemoBusinessNotice? = null
    override var summary: ReviewSummary? = null
    override var businessMessage: BusinessMessage? = null
    override val note = FakeTextFieldState()
    override var confirmationNotice: StringDesc? = null
    override val sendButton = FakeButtonState()
    override val notifications = FakeNotificationState()
    override val navigation = FakeNavigationState<BookingReviewDestinations>()
}

class FakeBookingSentState : BookingSentState {
    override val appBar = FakeAppBarState()
    override var booking: SentBookingItem? = null
    override var business: BookingBusinessItem? = null
    override val bookAgainButton = FakeButtonState()
    override val doneButton = FakeButtonState()
    override val notifications = FakeNotificationState()
    override val navigation = FakeNavigationState<BookingSentDestinations>()
}

class FakeBookingDetailsState : BookingDetailsState {
    override val appBar = FakeAppBarState()
    override var business: BookingBusinessItem? = null
    override var booking: BookingDetailsItem? = null
    override val actionButton = FakeButtonState()
    override val notifications = FakeNotificationState()
    override val navigation = FakeNavigationState<BookingDetailsDestinations>()
}

class FakeBookingsState : BookingsState {
    override val appBar = FakeAppBarState()
    override val upcomingTab = FakeRadioButtonState()
    override val pastTab = FakeRadioButtonState()
    override val upcoming = FakeListState<BookingsListItem>()
    override val past = FakeListState<BookingsListItem>()
    override val notifications = FakeNotificationState()
    override val navigation = FakeNavigationState<BookingsDestinations>()
}
