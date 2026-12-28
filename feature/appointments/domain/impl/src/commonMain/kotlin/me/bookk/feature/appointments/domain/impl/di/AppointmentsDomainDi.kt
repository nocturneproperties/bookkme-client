package me.bookk.feature.appointments.domain.impl.di

import library.notifications.api.DataPushHandler
import library.notifications.api.OpenedPushHandler
import me.bookk.core.domain.fetch.BusinessDataFetchAction
import me.bookk.core.domain.fetch.PublicDataFetchAction
import me.bookk.feature.appointments.domain.api.ApproveAppointmentRequest
import me.bookk.feature.appointments.domain.api.CancelAppointment
import me.bookk.feature.appointments.domain.api.CompleteAppointment
import me.bookk.feature.appointments.domain.api.CreateAppointment
import me.bookk.feature.appointments.domain.api.CreateAppointmentRequest
import me.bookk.feature.appointments.domain.api.DeclineAppointmentRequest
import me.bookk.feature.appointments.domain.api.DismissAppointmentRequestNotification
import me.bookk.feature.appointments.domain.api.GetAppointment
import me.bookk.feature.appointments.domain.api.GetAppointmentFeatureFlags
import me.bookk.feature.appointments.domain.api.GetAppointmentHistory
import me.bookk.feature.appointments.domain.api.GetAppointmentOptions
import me.bookk.feature.appointments.domain.api.GetAppointmentRequest
import me.bookk.feature.appointments.domain.api.GetAppointmentSettings
import me.bookk.feature.appointments.domain.api.GetAppointmentsForBusiness
import me.bookk.feature.appointments.domain.api.GetAssignedAppointmentRequests
import me.bookk.feature.appointments.domain.api.GetBookingInfo
import me.bookk.feature.appointments.domain.api.GetClientAppointment
import me.bookk.feature.appointments.domain.api.GetClientAppointmentRequest
import me.bookk.feature.appointments.domain.api.GetClientBookings
import me.bookk.feature.appointments.domain.api.GetClientSnapshot
import me.bookk.feature.appointments.domain.api.GetFreeSlots
import me.bookk.feature.appointments.domain.api.GetSavedBusinesses
import me.bookk.feature.appointments.domain.api.GetUpcomingBookings
import me.bookk.feature.appointments.domain.api.MarkAppointmentNoShow
import me.bookk.feature.appointments.domain.api.ObserveAppointmentOptions
import me.bookk.feature.appointments.domain.api.ObserveBusinessEmployees
import me.bookk.feature.appointments.domain.api.ObserveCurrentBusiness
import me.bookk.feature.appointments.domain.api.ObserveCurrentBusinessId
import me.bookk.feature.appointments.domain.api.ObservePushedScheduleDay
import me.bookk.feature.appointments.domain.api.ResumeOnlineBooking
import me.bookk.feature.appointments.domain.api.SaveBusiness
import me.bookk.feature.appointments.domain.api.UpdateAppointment
import me.bookk.feature.appointments.domain.api.UpdateAppointmentRequest
import me.bookk.feature.appointments.domain.api.UpdateAppointmentSettings
import me.bookk.feature.appointments.domain.api.WithdrawAppointmentRequest
import me.bookk.feature.appointments.domain.impl.AppointmentRequestCache
import me.bookk.feature.appointments.domain.impl.ApproveAppointmentRequestImpl
import me.bookk.feature.appointments.domain.impl.CancelAppointmentImpl
import me.bookk.feature.appointments.domain.impl.CompleteAppointmentImpl
import me.bookk.feature.appointments.domain.impl.CreateAppointmentImpl
import me.bookk.feature.appointments.domain.impl.CreateAppointmentRequestImpl
import me.bookk.feature.appointments.domain.impl.DeclineAppointmentRequestImpl
import me.bookk.feature.appointments.domain.impl.DismissAppointmentRequestNotificationImpl
import me.bookk.feature.appointments.domain.impl.GetAppointmentFeatureFlagsImpl
import me.bookk.feature.appointments.domain.impl.GetAppointmentHistoryImpl
import me.bookk.feature.appointments.domain.impl.GetAppointmentImpl
import me.bookk.feature.appointments.domain.impl.GetAppointmentOptionsImpl
import me.bookk.feature.appointments.domain.impl.GetAppointmentRequestImpl
import me.bookk.feature.appointments.domain.impl.GetAppointmentSettingsImpl
import me.bookk.feature.appointments.domain.impl.GetAppointmentsForBusinessImpl
import me.bookk.feature.appointments.domain.impl.GetAssignedAppointmentRequestsImpl
import me.bookk.feature.appointments.domain.impl.GetBookingInfoImpl
import me.bookk.feature.appointments.domain.impl.GetClientAppointmentImpl
import me.bookk.feature.appointments.domain.impl.GetClientAppointmentRequestImpl
import me.bookk.feature.appointments.domain.impl.GetClientBookingsImpl
import me.bookk.feature.appointments.domain.impl.GetClientSnapshotImpl
import me.bookk.feature.appointments.domain.impl.GetFreeSlotsImpl
import me.bookk.feature.appointments.domain.impl.GetSavedBusinessesImpl
import me.bookk.feature.appointments.domain.impl.GetUpcomingBookingsImpl
import me.bookk.feature.appointments.domain.impl.MarkAppointmentNoShowImpl
import me.bookk.feature.appointments.domain.impl.ObserveAppointmentOptionsImpl
import me.bookk.feature.appointments.domain.impl.ObserveBusinessEmployeesImpl
import me.bookk.feature.appointments.domain.impl.ObserveCurrentBusinessIdImpl
import me.bookk.feature.appointments.domain.impl.ObserveCurrentBusinessImpl
import me.bookk.feature.appointments.domain.impl.ResumeOnlineBookingImpl
import me.bookk.feature.appointments.domain.impl.SaveBusinessImpl
import me.bookk.feature.appointments.domain.impl.UpdateAppointmentImpl
import me.bookk.feature.appointments.domain.impl.UpdateAppointmentRequestImpl
import me.bookk.feature.appointments.domain.impl.UpdateAppointmentSettingsImpl
import me.bookk.feature.appointments.domain.impl.WithdrawAppointmentRequestImpl
import me.bookk.feature.appointments.domain.impl.push.AppointmentDaySummaryPushHandler
import me.bookk.feature.appointments.domain.impl.push.AppointmentPushHandler
import me.bookk.feature.appointments.domain.impl.push.AppointmentRequestCreatedPushHandler
import me.bookk.feature.appointments.domain.impl.push.AppointmentRequestResolvedPushHandler
import me.bookk.feature.appointments.domain.impl.push.ObservePushedScheduleDayImpl
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.binds
import org.koin.dsl.module

fun appointmentsDomainModule() = module {
    factoryOf(::GetAppointmentFeatureFlagsImpl) binds
        arrayOf(GetAppointmentFeatureFlags::class, PublicDataFetchAction::class)
    factoryOf(::GetAppointmentOptionsImpl) bind GetAppointmentOptions::class
    factoryOf(::GetClientSnapshotImpl) bind GetClientSnapshot::class
    factoryOf(::ObserveBusinessEmployeesImpl) bind ObserveBusinessEmployees::class
    factoryOf(::ObserveAppointmentOptionsImpl) bind ObserveAppointmentOptions::class
    factoryOf(::GetAppointmentSettingsImpl) binds
        arrayOf(GetAppointmentSettings::class, BusinessDataFetchAction::class)
    factoryOf(::CreateAppointmentImpl) bind CreateAppointment::class
    factoryOf(::CreateAppointmentRequestImpl) bind CreateAppointmentRequest::class
    factoryOf(::GetAppointmentImpl) bind GetAppointment::class
    factoryOf(::GetAppointmentHistoryImpl) bind GetAppointmentHistory::class
    factoryOf(::CancelAppointmentImpl) bind CancelAppointment::class
    factoryOf(::CompleteAppointmentImpl) bind CompleteAppointment::class
    factoryOf(::MarkAppointmentNoShowImpl) bind MarkAppointmentNoShow::class
    factoryOf(::UpdateAppointmentImpl) bind UpdateAppointment::class
    factoryOf(::UpdateAppointmentSettingsImpl) bind UpdateAppointmentSettings::class
    factoryOf(::ResumeOnlineBookingImpl) bind ResumeOnlineBooking::class
    factoryOf(::AppointmentRequestCache)
    factoryOf(::GetAssignedAppointmentRequestsImpl) bind GetAssignedAppointmentRequests::class
    factoryOf(::GetAppointmentRequestImpl) bind GetAppointmentRequest::class
    factoryOf(::UpdateAppointmentRequestImpl) bind UpdateAppointmentRequest::class
    factoryOf(::ApproveAppointmentRequestImpl) bind ApproveAppointmentRequest::class
    factoryOf(::DeclineAppointmentRequestImpl) bind DeclineAppointmentRequest::class
    factoryOf(::DismissAppointmentRequestNotificationImpl) bind
        DismissAppointmentRequestNotification::class
    factoryOf(::AppointmentRequestResolvedPushHandler) bind DataPushHandler::class
    singleOf(::AppointmentRequestCreatedPushHandler) binds
        arrayOf(DataPushHandler::class, OpenedPushHandler::class)
    factoryOf(::AppointmentPushHandler) bind OpenedPushHandler::class
    factoryOf(::AppointmentDaySummaryPushHandler) bind OpenedPushHandler::class
    factoryOf(::ObservePushedScheduleDayImpl) bind ObservePushedScheduleDay::class
    factoryOf(::ObserveCurrentBusinessIdImpl) bind ObserveCurrentBusinessId::class
    factoryOf(::ObserveCurrentBusinessImpl) bind ObserveCurrentBusiness::class
    factoryOf(::GetAppointmentsForBusinessImpl) bind GetAppointmentsForBusiness::class
}

fun clientAppointmentsDomainModule() = module {
    factoryOf(::GetAppointmentFeatureFlagsImpl) binds
        arrayOf(GetAppointmentFeatureFlags::class, PublicDataFetchAction::class)
    factoryOf(::GetUpcomingBookingsImpl) bind GetUpcomingBookings::class
    factoryOf(::GetSavedBusinessesImpl) bind GetSavedBusinesses::class
    factoryOf(::SaveBusinessImpl) bind SaveBusiness::class
    factoryOf(::GetFreeSlotsImpl) bind GetFreeSlots::class
    factoryOf(::CreateAppointmentRequestImpl) bind CreateAppointmentRequest::class
    factoryOf(::GetBookingInfoImpl) bind GetBookingInfo::class
    factoryOf(::WithdrawAppointmentRequestImpl) bind WithdrawAppointmentRequest::class
    factoryOf(::GetClientAppointmentRequestImpl) bind GetClientAppointmentRequest::class
    factoryOf(::GetClientAppointmentImpl) bind GetClientAppointment::class
    factoryOf(::GetClientBookingsImpl) bind GetClientBookings::class
}
