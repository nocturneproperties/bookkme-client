package me.bookk.feature.clients.presentation.di

import me.bookk.core.UsedInSwift
import me.bookk.feature.clients.presentation.create.CreateClientViewModel
import me.bookk.feature.clients.presentation.details.ClientDetailsViewModel
import me.bookk.feature.clients.presentation.edit.EditClientViewModel
import me.bookk.feature.clients.presentation.list.ClientsListViewModel
import me.bookk.feature.clients.presentation.select.SelectClientViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.core.parameter.parametersOf
import org.koin.dsl.module
import org.koin.mp.KoinPlatform
import kotlin.uuid.Uuid

internal actual fun platformClientsDiModule(): Module = module {
    factoryOf(::ClientsListViewModel)
    factoryOf(::CreateClientViewModel)
    factoryOf(::ClientDetailsViewModel)
    factoryOf(::EditClientViewModel)
    factoryOf(::SelectClientViewModel)
}

@UsedInSwift
fun clientsListVM(): ClientsListViewModel = KoinPlatform.getKoin().get()

@UsedInSwift
fun selectClientVM(): SelectClientViewModel = KoinPlatform.getKoin().get()

@UsedInSwift
fun createClientVM(businessId: Uuid, searchText: String): CreateClientViewModel =
    KoinPlatform.getKoin().get(parameters = { parametersOf(businessId, searchText) })

@UsedInSwift
fun createClientDetailsVM(id: Uuid, name: String): ClientDetailsViewModel =
    KoinPlatform.getKoin().get(parameters = { parametersOf(id, name) })

@UsedInSwift
fun editClientVM(id: Uuid): EditClientViewModel =
    KoinPlatform.getKoin().get(parameters = { parametersOf(id) })
