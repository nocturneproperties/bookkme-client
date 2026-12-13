package me.bookk.feature.services.domain.impl.di

import me.bookk.core.domain.fetch.BusinessDataFetchAction
import me.bookk.feature.services.domain.api.GetBusinessCurrency
import me.bookk.feature.services.domain.api.GetServicesPermissions
import me.bookk.feature.services.domain.api.ObserveCurrentBusinessId
import me.bookk.feature.services.domain.api.group.CreateServiceGroup
import me.bookk.feature.services.domain.api.group.DeleteServiceGroup
import me.bookk.feature.services.domain.api.group.GetServiceGroups
import me.bookk.feature.services.domain.api.group.RenameServiceGroup
import me.bookk.feature.services.domain.api.quote.CreateQuote
import me.bookk.feature.services.domain.api.service.CreateService
import me.bookk.feature.services.domain.api.service.DeleteService
import me.bookk.feature.services.domain.api.service.EditService
import me.bookk.feature.services.domain.api.service.GetBusinessServices
import me.bookk.feature.services.domain.api.service.GetService
import me.bookk.feature.services.domain.api.service.GetServiceEmployees
import me.bookk.feature.services.domain.api.service.GetServices
import me.bookk.feature.services.domain.impl.GetBusinessCurrencyImpl
import me.bookk.feature.services.domain.impl.GetServicesPermissionsImpl
import me.bookk.feature.services.domain.impl.ObserveCurrentBusinessIdImpl
import me.bookk.feature.services.domain.impl.group.CreateServiceGroupImpl
import me.bookk.feature.services.domain.impl.group.DeleteServiceGroupImpl
import me.bookk.feature.services.domain.impl.group.GetServiceGroupsImpl
import me.bookk.feature.services.domain.impl.group.RenameServiceGroupImpl
import me.bookk.feature.services.domain.impl.quote.CreateQuoteImpl
import me.bookk.feature.services.domain.impl.service.CreateServiceImpl
import me.bookk.feature.services.domain.impl.service.DeleteServiceImpl
import me.bookk.feature.services.domain.impl.service.EditServiceImpl
import me.bookk.feature.services.domain.impl.service.GetBusinessServicesImpl
import me.bookk.feature.services.domain.impl.service.GetServiceEmployeesImpl
import me.bookk.feature.services.domain.impl.service.GetServiceImpl
import me.bookk.feature.services.domain.impl.service.GetServicesImpl
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.bind
import org.koin.dsl.binds
import org.koin.dsl.module

fun servicesDomainModule() = module {
    includes(clientServicesDomainModule())
    factoryOf(::CreateServiceImpl) bind CreateService::class
    factoryOf(::DeleteServiceImpl) bind DeleteService::class
    factoryOf(::EditServiceImpl) bind EditService::class
    factoryOf(::GetServicesImpl) bind GetServices::class
    factoryOf(::GetServiceImpl) bind GetService::class
    factoryOf(::GetServiceEmployeesImpl) bind GetServiceEmployees::class

    factoryOf(::CreateServiceGroupImpl) bind CreateServiceGroup::class
    factoryOf(::RenameServiceGroupImpl) bind RenameServiceGroup::class
    factoryOf(::DeleteServiceGroupImpl) bind DeleteServiceGroup::class
    factoryOf(::GetServiceGroupsImpl) binds
        arrayOf(GetServiceGroups::class, BusinessDataFetchAction::class)
    factoryOf(::GetBusinessCurrencyImpl) bind GetBusinessCurrency::class
    factoryOf(::ObserveCurrentBusinessIdImpl) bind ObserveCurrentBusinessId::class
    factoryOf(::GetServicesPermissionsImpl) bind GetServicesPermissions::class
}

fun clientServicesDomainModule() = module {
    factoryOf(::GetBusinessServicesImpl) bind GetBusinessServices::class
    factoryOf(::CreateQuoteImpl) bind CreateQuote::class
}
