package me.bookk.feature.booking.demo.di

import library.device.api.DeviceFacade
import me.bookk.core.config.ClientAppUrl
import me.bookk.core.presentation.di.presentationCoreModule
import me.bookk.core.presentation.error.ErrorMapper
import me.bookk.feature.booking.demo.BookingDemoStore
import me.bookk.feature.booking.demo.DemoDeviceFacade
import me.bookk.feature.booking.demo.DemoErrorMapper
import me.bookk.feature.booking.demo.usecase.DemoGetBookingBusiness
import me.bookk.feature.booking.demo.usecase.DemoGetBookingCatalog
import me.bookk.feature.booking.demo.usecase.DemoGetBookingPreparation
import me.bookk.feature.booking.demo.usecase.DemoGetBookingSlots
import me.bookk.feature.booking.demo.usecase.DemoGetBookingSpecialists
import me.bookk.feature.booking.demo.usecase.DemoGetBookingTimetable
import me.bookk.feature.booking.demo.usecase.DemoGetBusinessMessage
import me.bookk.feature.booking.demo.usecase.DemoGetSentBooking
import me.bookk.feature.booking.demo.usecase.DemoSendBookingRequest
import me.bookk.feature.booking.demo.usecase.DemoSetBookingServices
import me.bookk.feature.booking.demo.usecase.DemoSetBookingSlot
import me.bookk.feature.booking.demo.usecase.DemoSetBookingSpecialist
import me.bookk.feature.booking.domain.api.GetBookingBusiness
import me.bookk.feature.booking.domain.api.GetBookingCatalog
import me.bookk.feature.booking.domain.api.GetBookingPreparation
import me.bookk.feature.booking.domain.api.GetBookingSlots
import me.bookk.feature.booking.domain.api.GetBookingSpecialists
import me.bookk.feature.booking.domain.api.GetBookingTimetable
import me.bookk.feature.booking.domain.api.GetBusinessMessage
import me.bookk.feature.booking.domain.api.GetSentBooking
import me.bookk.feature.booking.domain.api.SendBookingRequest
import me.bookk.feature.booking.domain.api.SetBookingServices
import me.bookk.feature.booking.domain.api.SetBookingSlot
import me.bookk.feature.booking.domain.api.SetBookingSpecialist
import me.bookk.feature.booking.presentation.di.bookingPresentationModule
import org.koin.core.Koin
import org.koin.core.context.startKoin
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module
import org.koin.mp.KoinPlatform
import kotlin.time.Clock

internal fun bookingDemoModule() = module {
    includes(
        presentationCoreModule(),
        bookingPresentationModule(),
    )
    single<ErrorMapper> { DemoErrorMapper() }
    single<Clock> { Clock.System }
    single { ClientAppUrl("") }
    singleOf(::DemoDeviceFacade) bind DeviceFacade::class
    singleOf(::BookingDemoStore)
    factoryOf(::DemoGetBookingCatalog) bind GetBookingCatalog::class
    factoryOf(::DemoGetBookingPreparation) bind GetBookingPreparation::class
    factoryOf(::DemoSetBookingServices) bind SetBookingServices::class
    factoryOf(::DemoGetBookingSpecialists) bind GetBookingSpecialists::class
    factoryOf(::DemoSetBookingSpecialist) bind SetBookingSpecialist::class
    factoryOf(::DemoGetBookingTimetable) bind GetBookingTimetable::class
    factoryOf(::DemoGetBookingSlots) bind GetBookingSlots::class
    factoryOf(::DemoSetBookingSlot) bind SetBookingSlot::class
    factoryOf(::DemoGetBusinessMessage) bind GetBusinessMessage::class
    factoryOf(::DemoSendBookingRequest) bind SendBookingRequest::class
    factoryOf(::DemoGetSentBooking) bind GetSentBooking::class
    factoryOf(::DemoGetBookingBusiness) bind GetBookingBusiness::class
}

internal fun bookingDemoKoin(): Koin {
    return KoinPlatform.getKoinOrNull() ?: startKoin { modules(bookingDemoModule()) }.koin
}
