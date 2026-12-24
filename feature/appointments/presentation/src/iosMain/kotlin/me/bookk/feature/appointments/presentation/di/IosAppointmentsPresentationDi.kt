package me.bookk.feature.appointments.presentation.di

import kotlinx.datetime.LocalDate
import me.bookk.core.UsedInSwift
import me.bookk.feature.appointments.presentation.screen.create.AppointmentCreateViewModel
import me.bookk.feature.appointments.presentation.screen.details.AppointmentDetailsArgs
import me.bookk.feature.appointments.presentation.screen.details.AppointmentDetailsViewModel
import me.bookk.feature.appointments.presentation.screen.edit.AppointmentEditViewModel
import me.bookk.feature.appointments.presentation.screen.history.AppointmentHistoryArgs
import me.bookk.feature.appointments.presentation.screen.history.AppointmentHistoryViewModel
import me.bookk.feature.appointments.presentation.screen.list.AppointmentListViewModel
import me.bookk.feature.appointments.presentation.screen.request.AppointmentRequestViewModel
import me.bookk.feature.appointments.presentation.screen.request.edit.AppointmentRequestEditViewModel
import me.bookk.feature.appointments.presentation.screen.settings.AppointmentSettingsViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.core.parameter.parametersOf
import org.koin.dsl.module
import org.koin.mp.KoinPlatform
import kotlin.uuid.Uuid

internal actual fun platformAppointmentsDiModule(): Module = module {
    factoryOf(::AppointmentListViewModel)
    factoryOf(::AppointmentCreateViewModel)
    factoryOf(::AppointmentDetailsViewModel)
    factoryOf(::AppointmentEditViewModel)
    factoryOf(::AppointmentSettingsViewModel)
    factoryOf(::AppointmentHistoryViewModel)
    factoryOf(::AppointmentRequestViewModel)
    factoryOf(::AppointmentRequestEditViewModel)
}

@UsedInSwift
fun appointmentListVM(): AppointmentListViewModel = KoinPlatform.getKoin().get()

@UsedInSwift
fun appointmentCreateVM(businessId: Uuid): AppointmentCreateViewModel =
    KoinPlatform.getKoin().get(parameters = { parametersOf(businessId) })

@UsedInSwift
fun appointmentDetailsVM(
    appointmentId: Uuid,
    reference: Int?,
    canEdit: Boolean,
): AppointmentDetailsViewModel = KoinPlatform.getKoin().get(
    parameters = { parametersOf(AppointmentDetailsArgs(appointmentId, reference, canEdit)) },
)

@UsedInSwift
fun appointmentEditVM(appointmentId: Uuid): AppointmentEditViewModel =
    KoinPlatform.getKoin().get(parameters = { parametersOf(appointmentId) })

@UsedInSwift
fun appointmentSettingsVM(businessId: Uuid): AppointmentSettingsViewModel =
    KoinPlatform.getKoin().get(parameters = { parametersOf(businessId) })

@UsedInSwift
fun appointmentHistoryVM(
    businessId: Uuid,
    clientId: Uuid?,
    unresolvedOnly: Boolean,
    from: LocalDate?,
    to: LocalDate?,
): AppointmentHistoryViewModel = KoinPlatform.getKoin().get(
    parameters = {
        parametersOf(AppointmentHistoryArgs(businessId, clientId, unresolvedOnly, from, to))
    },
)

@UsedInSwift
fun appointmentRequestVM(): AppointmentRequestViewModel = KoinPlatform.getKoin().get()

@UsedInSwift
fun appointmentRequestEditVM(requestId: Uuid): AppointmentRequestEditViewModel {
    return KoinPlatform.getKoin().get(parameters = { parametersOf(requestId) })
}
