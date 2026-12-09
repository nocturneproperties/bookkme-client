package me.bookk.feature.booking.demo

import me.bookk.core.presentation.navigation.BackStack
import me.bookk.feature.booking.presentation.navigation.BookingNavigation

internal fun demoBookingNavigation(stack: BackStack<DemoScreen>): BookingNavigation {
    return BookingNavigation(
        onBack = { stack.pop() },
        onLeave = { stack.replaceAll(DemoScreen.Services) },
        toSpecialist = { stack.push(DemoScreen.Specialist) },
        toDateTime = { stack.push(DemoScreen.DateTime) },
        toReview = { stack.push(DemoScreen.Review) },
        toSent = { stack.replaceAboveRoot(DemoScreen.Sent(it)) },
        toNewBooking = { stack.replaceAll(DemoScreen.Services) },
        toRequestDetails = {},
        toAppointmentDetails = {},
        toBookings = {},
    )
}

internal fun BackStack<DemoScreen>.restartWithoutTransition() {
    popToRoot()
    finishTransition()
}
