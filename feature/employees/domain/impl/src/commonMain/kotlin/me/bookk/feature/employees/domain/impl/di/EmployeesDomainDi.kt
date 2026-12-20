package me.bookk.feature.employees.domain.impl.di

import library.notifications.api.OpenedPushHandler
import me.bookk.core.domain.fetch.BusinessDataFetchAction
import me.bookk.feature.employees.domain.api.CanEditEmployees
import me.bookk.feature.employees.domain.api.CreateEmployeeInvitation
import me.bookk.feature.employees.domain.api.GetAssignableServices
import me.bookk.feature.employees.domain.api.GetBookableEmployees
import me.bookk.feature.employees.domain.api.GetEmployee
import me.bookk.feature.employees.domain.api.GetEmployeeInvitations
import me.bookk.feature.employees.domain.api.GetEmployees
import me.bookk.feature.employees.domain.api.IsBusinessOwner
import me.bookk.feature.employees.domain.api.ObserveBusinessSchedule
import me.bookk.feature.employees.domain.api.ObserveCurrentBusinessId
import me.bookk.feature.employees.domain.api.RedeemEmployeeInvitation
import me.bookk.feature.employees.domain.api.RevokeEmployeeInvitation
import me.bookk.feature.employees.domain.api.SaveServiceProviders
import me.bookk.feature.employees.domain.api.SetEmployeeSuspension
import me.bookk.feature.employees.domain.api.UpdateEmployee
import me.bookk.feature.employees.domain.impl.CanEditEmployeesImpl
import me.bookk.feature.employees.domain.impl.CreateEmployeeInvitationImpl
import me.bookk.feature.employees.domain.impl.GetAssignableServicesImpl
import me.bookk.feature.employees.domain.impl.GetBookableEmployeesImpl
import me.bookk.feature.employees.domain.impl.GetEmployeeImpl
import me.bookk.feature.employees.domain.impl.GetEmployeeInvitationsImpl
import me.bookk.feature.employees.domain.impl.GetEmployeesImpl
import me.bookk.feature.employees.domain.impl.IsBusinessOwnerImpl
import me.bookk.feature.employees.domain.impl.ObserveBusinessScheduleImpl
import me.bookk.feature.employees.domain.impl.ObserveCurrentBusinessIdImpl
import me.bookk.feature.employees.domain.impl.RedeemEmployeeInvitationImpl
import me.bookk.feature.employees.domain.impl.RevokeEmployeeInvitationImpl
import me.bookk.feature.employees.domain.impl.SaveServiceProvidersImpl
import me.bookk.feature.employees.domain.impl.SetEmployeeSuspensionImpl
import me.bookk.feature.employees.domain.impl.UpdateEmployeeImpl
import me.bookk.feature.employees.domain.impl.push.EmployeeJoinedPushHandler
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.bind
import org.koin.dsl.binds
import org.koin.dsl.module

fun employeesDomainModule() = module {
    factoryOf(::UpdateEmployeeImpl) bind UpdateEmployee::class
    factoryOf(::ObserveBusinessScheduleImpl) bind ObserveBusinessSchedule::class
    factoryOf(::CreateEmployeeInvitationImpl) bind CreateEmployeeInvitation::class
    factoryOf(::GetEmployeeInvitationsImpl) bind GetEmployeeInvitations::class
    factoryOf(::GetEmployeesImpl) binds
        arrayOf(GetEmployees::class, BusinessDataFetchAction::class)
    factoryOf(::GetEmployeeImpl) bind GetEmployee::class
    factoryOf(::GetAssignableServicesImpl) bind GetAssignableServices::class
    factoryOf(::RevokeEmployeeInvitationImpl) bind RevokeEmployeeInvitation::class
    factoryOf(::RedeemEmployeeInvitationImpl) bind RedeemEmployeeInvitation::class
    factoryOf(::ObserveCurrentBusinessIdImpl) bind ObserveCurrentBusinessId::class
    factoryOf(::IsBusinessOwnerImpl) bind IsBusinessOwner::class
    factoryOf(::CanEditEmployeesImpl) bind CanEditEmployees::class
    factoryOf(::SetEmployeeSuspensionImpl) bind SetEmployeeSuspension::class
    factoryOf(::SaveServiceProvidersImpl) bind SaveServiceProviders::class
    factoryOf(::EmployeeJoinedPushHandler) bind OpenedPushHandler::class
}

fun clientEmployeesDomainModule() = module {
    factoryOf(::GetBookableEmployeesImpl) bind GetBookableEmployees::class
}
