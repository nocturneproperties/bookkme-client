package me.bookk.feature.services.presentation.di

import me.bookk.core.UsedInSwift
import me.bookk.feature.services.presentation.group.list.ServiceGroupListViewModel
import me.bookk.feature.services.presentation.service.add.AddServiceViewModel
import me.bookk.feature.services.presentation.service.edit.EditServiceViewModel
import me.bookk.feature.services.presentation.service.list.ServiceListViewModel
import me.bookk.feature.services.presentation.service.select.SelectServicesViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.core.parameter.parametersOf
import org.koin.dsl.module
import org.koin.mp.KoinPlatform
import kotlin.uuid.Uuid

internal actual fun platformServicesDiModule(): Module = module {
    factoryOf(::ServiceGroupListViewModel)
    factoryOf(::ServiceListViewModel)
    factoryOf(::AddServiceViewModel)
    factoryOf(::EditServiceViewModel)
    factoryOf(::SelectServicesViewModel)
}

@UsedInSwift
fun serviceListVM(): ServiceListViewModel = KoinPlatform.getKoin().get()

@UsedInSwift
fun addServiceVM(businessId: Uuid): AddServiceViewModel =
    KoinPlatform.getKoin().get { parametersOf(businessId) }

@UsedInSwift
fun editServiceVM(serviceId: Uuid): EditServiceViewModel =
    KoinPlatform.getKoin().get { parametersOf(serviceId) }

@UsedInSwift
fun serviceGroupListVM(isPicker: Boolean): ServiceGroupListViewModel =
    KoinPlatform.getKoin().get { parametersOf(isPicker) }

@UsedInSwift
fun selectServicesVM(selectedIds: List<Uuid>): SelectServicesViewModel =
    KoinPlatform.getKoin().get { parametersOf(selectedIds) }
