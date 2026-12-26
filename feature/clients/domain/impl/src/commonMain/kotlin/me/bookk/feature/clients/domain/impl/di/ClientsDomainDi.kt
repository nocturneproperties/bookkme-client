package me.bookk.feature.clients.domain.impl.di

import me.bookk.core.domain.fetch.BusinessDataFetchAction
import me.bookk.feature.clients.domain.api.CreateClient
import me.bookk.feature.clients.domain.api.DeleteClient
import me.bookk.feature.clients.domain.api.EditClient
import me.bookk.feature.clients.domain.api.GetClient
import me.bookk.feature.clients.domain.api.GetClientsList
import me.bookk.feature.clients.domain.api.GetClientsPermissions
import me.bookk.feature.clients.domain.api.GetDeviceContacts
import me.bookk.feature.clients.domain.api.ImportClients
import me.bookk.feature.clients.domain.api.ObserveCachedClients
import me.bookk.feature.clients.domain.api.ObserveCurrentBusinessId
import me.bookk.feature.clients.domain.api.SetClientSuspended
import me.bookk.feature.clients.domain.impl.CreateClientImpl
import me.bookk.feature.clients.domain.impl.DeleteClientImpl
import me.bookk.feature.clients.domain.impl.EditClientImpl
import me.bookk.feature.clients.domain.impl.GetClientImpl
import me.bookk.feature.clients.domain.impl.GetClientsListImpl
import me.bookk.feature.clients.domain.impl.GetClientsPermissionsImpl
import me.bookk.feature.clients.domain.impl.GetDeviceContactsImpl
import me.bookk.feature.clients.domain.impl.ImportClientsImpl
import me.bookk.feature.clients.domain.impl.ObserveCachedClientsImpl
import me.bookk.feature.clients.domain.impl.ObserveCurrentBusinessIdImpl
import me.bookk.feature.clients.domain.impl.SetClientSuspendedImpl
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.bind
import org.koin.dsl.binds
import org.koin.dsl.module

fun clientsDomainModule() = module {
    factoryOf(::GetClientsListImpl) binds
        arrayOf(GetClientsList::class, BusinessDataFetchAction::class)
    factoryOf(::CreateClientImpl) bind CreateClient::class
    factoryOf(::ImportClientsImpl) bind ImportClients::class
    factoryOf(::GetDeviceContactsImpl) bind GetDeviceContacts::class
    factoryOf(::EditClientImpl) bind EditClient::class
    factoryOf(::SetClientSuspendedImpl) bind SetClientSuspended::class
    factoryOf(::DeleteClientImpl) bind DeleteClient::class
    factoryOf(::GetClientImpl) bind GetClient::class
    factoryOf(::ObserveCurrentBusinessIdImpl) bind ObserveCurrentBusinessId::class
    factoryOf(::GetClientsPermissionsImpl) bind GetClientsPermissions::class
    factoryOf(::ObserveCachedClientsImpl) bind ObserveCachedClients::class
}
