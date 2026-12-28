package me.bookk.feature.appointments.data.di

import me.bookk.core.data.HttpClientType
import me.bookk.core.domain.logout.LogOutAction
import me.bookk.feature.appointments.data.datasource.CommonAppointmentDataSource
import me.bookk.feature.appointments.data.datasource.CommonAppointmentFeatureFlagDataSource
import me.bookk.feature.appointments.data.datasource.CommonAppointmentRequestDataSource
import me.bookk.feature.appointments.data.datasource.CommonAppointmentSettingsDataSource
import me.bookk.feature.appointments.data.datasource.CommonBookingConflictDataSource
import me.bookk.feature.appointments.data.datasource.CommonClientBookingDataSource
import me.bookk.feature.appointments.domain.datasource.AppointmentDataSource
import me.bookk.feature.appointments.domain.datasource.AppointmentFeatureFlagDataSource
import me.bookk.feature.appointments.domain.datasource.AppointmentRequestDataSource
import me.bookk.feature.appointments.domain.datasource.AppointmentSettingsDataSource
import me.bookk.feature.appointments.domain.datasource.BookingConflictDataSource
import me.bookk.feature.appointments.domain.datasource.ClientBookingDataSource
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.core.qualifier.named
import org.koin.dsl.bind
import org.koin.dsl.binds
import org.koin.dsl.module

fun appointmentsDataModule() = module {
    includes(featureFlagsDataModule())
    singleOf(::CommonAppointmentDataSource) binds
        arrayOf(AppointmentDataSource::class, LogOutAction::class)
    singleOf(::CommonAppointmentRequestDataSource) binds
        arrayOf(AppointmentRequestDataSource::class, LogOutAction::class)
    singleOf(::CommonAppointmentSettingsDataSource) binds
        arrayOf(AppointmentSettingsDataSource::class, LogOutAction::class)
    singleOf(::CommonBookingConflictDataSource) binds
        arrayOf(BookingConflictDataSource::class, LogOutAction::class)
}

fun clientAppointmentsDataModule() = module {
    includes(featureFlagsDataModule())
    singleOf(::CommonClientBookingDataSource) binds
        arrayOf(ClientBookingDataSource::class, LogOutAction::class)
    singleOf(::CommonAppointmentRequestDataSource) binds
        arrayOf(AppointmentRequestDataSource::class, LogOutAction::class)
}

private fun featureFlagsDataModule(): Module = module {
    single {
        CommonAppointmentFeatureFlagDataSource(get(named(HttpClientType.NO_AUTH)), get())
    } bind AppointmentFeatureFlagDataSource::class
}
