package me.bookk.feature.authorization.data.di

import me.bookk.core.data.HttpClientType
import me.bookk.core.domain.logout.LogOutAction
import me.bookk.feature.authorization.data.datasource.CommonAccountDeletionDataSource
import me.bookk.feature.authorization.data.datasource.CommonAccountRecoveryDataSource
import me.bookk.feature.authorization.data.datasource.CommonAuthorizationDataSource
import me.bookk.feature.authorization.data.datasource.CommonDemoUpgradeDataSource
import me.bookk.feature.authorization.data.datasource.CommonDeviceDataSource
import me.bookk.feature.authorization.data.datasource.CommonEmailChangeDataSource
import me.bookk.feature.authorization.data.datasource.CommonRegistrationDataSource
import me.bookk.feature.authorization.data.datasource.CommonSignUpLegalDocumentsDataSource
import me.bookk.feature.authorization.data.datasource.CommonUserProfileDataSource
import me.bookk.feature.authorization.data.datasource.InMemoryAccountRecoverySessionDataSource
import me.bookk.feature.authorization.data.datasource.InMemorySignUpSessionDataSource
import me.bookk.feature.authorization.domain.datasource.SignUpLegalDocumentsDataSource
import me.bookk.feature.authorization.domain.datasource.authorization.AuthorizationDataSource
import me.bookk.feature.authorization.domain.datasource.deletion.AccountDeletionDataSource
import me.bookk.feature.authorization.domain.datasource.demo.DemoUpgradeDataSource
import me.bookk.feature.authorization.domain.datasource.device.DeviceDataSource
import me.bookk.feature.authorization.domain.datasource.email.EmailChangeDataSource
import me.bookk.feature.authorization.domain.datasource.profile.UserProfileDataSource
import me.bookk.feature.authorization.domain.datasource.recovery.AccountRecoveryDataSource
import me.bookk.feature.authorization.domain.datasource.recovery.AccountRecoverySessionDataSource
import me.bookk.feature.authorization.domain.datasource.registration.RegistrationDataSource
import me.bookk.feature.authorization.domain.datasource.registration.SignUpSessionDataSource
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.core.qualifier.named
import org.koin.dsl.bind
import org.koin.dsl.binds
import org.koin.dsl.module

internal expect fun authDataPlatformModule(): Module

fun authDataModule() = module {
    includes(authDataPlatformModule())
    single {
        CommonAuthorizationDataSource(
            get(),
            get(named(HttpClientType.NO_AUTH)),
            get(),
            get(),
        )
    } binds arrayOf(AuthorizationDataSource::class, LogOutAction::class)
    singleOf(::CommonAccountDeletionDataSource) binds
        arrayOf(AccountDeletionDataSource::class, LogOutAction::class)
    singleOf(::CommonRegistrationDataSource) bind RegistrationDataSource::class
    single {
        CommonDemoUpgradeDataSource(get(), get(named(HttpClientType.NO_AUTH)))
    } bind DemoUpgradeDataSource::class
    single {
        CommonAccountRecoveryDataSource(get(named(HttpClientType.NO_AUTH)))
    } bind AccountRecoveryDataSource::class
    singleOf(::InMemoryAccountRecoverySessionDataSource) binds
        arrayOf(AccountRecoverySessionDataSource::class, LogOutAction::class)
    singleOf(::CommonEmailChangeDataSource) bind EmailChangeDataSource::class
    singleOf(::InMemorySignUpSessionDataSource) binds
        arrayOf(SignUpSessionDataSource::class, LogOutAction::class)
    singleOf(::CommonSignUpLegalDocumentsDataSource) bind SignUpLegalDocumentsDataSource::class
    singleOf(::CommonDeviceDataSource) bind DeviceDataSource::class
    singleOf(::CommonUserProfileDataSource) binds
        arrayOf(UserProfileDataSource::class, LogOutAction::class)
}
