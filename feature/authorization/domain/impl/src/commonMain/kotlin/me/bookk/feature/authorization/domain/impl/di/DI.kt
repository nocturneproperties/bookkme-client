package me.bookk.feature.authorization.domain.impl.di

import me.bookk.feature.authorization.domain.api.ConfirmActionWithTelegram
import me.bookk.feature.authorization.domain.api.ConfirmEmailChange
import me.bookk.feature.authorization.domain.api.ConfirmSensitiveAction
import me.bookk.feature.authorization.domain.api.EndSession
import me.bookk.feature.authorization.domain.api.FinishAccountRecovery
import me.bookk.feature.authorization.domain.api.FinishDemoUpgrade
import me.bookk.feature.authorization.domain.api.FinishSignUp
import me.bookk.feature.authorization.domain.api.GetSettingsColorScheme
import me.bookk.feature.authorization.domain.api.GetSignUpLegalDocuments
import me.bookk.feature.authorization.domain.api.GetTokenInfo
import me.bookk.feature.authorization.domain.api.InitialAppDataFetch
import me.bookk.feature.authorization.domain.api.InitiateBusinessSuspend
import me.bookk.feature.authorization.domain.api.IsUserLoggedIn
import me.bookk.feature.authorization.domain.api.KeepBusinessAccessCached
import me.bookk.feature.authorization.domain.api.LogOut
import me.bookk.feature.authorization.domain.api.ObserveDemo
import me.bookk.feature.authorization.domain.api.ObserveSignUpRejection
import me.bookk.feature.authorization.domain.api.RefreshToken
import me.bookk.feature.authorization.domain.api.ResendSignUpCode
import me.bookk.feature.authorization.domain.api.SignIn
import me.bookk.feature.authorization.domain.api.SignInWithTelegram
import me.bookk.feature.authorization.domain.api.StartAccountRecovery
import me.bookk.feature.authorization.domain.api.StartDemo
import me.bookk.feature.authorization.domain.api.StartDemoUpgrade
import me.bookk.feature.authorization.domain.api.StartEmailChange
import me.bookk.feature.authorization.domain.api.StartSignUp
import me.bookk.feature.authorization.domain.api.StartTelegramActionConfirmation
import me.bookk.feature.authorization.domain.api.UserProfileCRUD
import me.bookk.feature.authorization.domain.impl.ConfirmActionWithTelegramImpl
import me.bookk.feature.authorization.domain.impl.ConfirmEmailChangeImpl
import me.bookk.feature.authorization.domain.impl.ConfirmSensitiveActionImpl
import me.bookk.feature.authorization.domain.impl.EndSessionImpl
import me.bookk.feature.authorization.domain.impl.FinishAccountRecoveryImpl
import me.bookk.feature.authorization.domain.impl.FinishDemoUpgradeImpl
import me.bookk.feature.authorization.domain.impl.FinishSignUpImpl
import me.bookk.feature.authorization.domain.impl.GetSettingsColorSchemeImpl
import me.bookk.feature.authorization.domain.impl.GetSignUpLegalDocumentsImpl
import me.bookk.feature.authorization.domain.impl.GetTokenInfoImpl
import me.bookk.feature.authorization.domain.impl.InitialAppDataFetchImpl
import me.bookk.feature.authorization.domain.impl.InitiateBusinessSuspendImpl
import me.bookk.feature.authorization.domain.impl.IsUserLoggedInImpl
import me.bookk.feature.authorization.domain.impl.KeepBusinessAccessCachedImpl
import me.bookk.feature.authorization.domain.impl.LogOutImpl
import me.bookk.feature.authorization.domain.impl.ObserveDemoImpl
import me.bookk.feature.authorization.domain.impl.ObserveSignUpRejectionImpl
import me.bookk.feature.authorization.domain.impl.RefreshTokenImpl
import me.bookk.feature.authorization.domain.impl.ResendSignUpCodeImpl
import me.bookk.feature.authorization.domain.impl.SignInImpl
import me.bookk.feature.authorization.domain.impl.SignInWithTelegramImpl
import me.bookk.feature.authorization.domain.impl.StartAccountRecoveryImpl
import me.bookk.feature.authorization.domain.impl.StartDemoImpl
import me.bookk.feature.authorization.domain.impl.StartDemoUpgradeImpl
import me.bookk.feature.authorization.domain.impl.StartEmailChangeImpl
import me.bookk.feature.authorization.domain.impl.StartSignUpImpl
import me.bookk.feature.authorization.domain.impl.StartTelegramActionConfirmationImpl
import me.bookk.feature.authorization.domain.impl.UserProfileCRUDImpl
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.bind
import org.koin.dsl.module
import kotlin.time.Clock

fun authDomainModule() = module {
    factoryOf(::ConfirmSensitiveActionImpl) bind ConfirmSensitiveAction::class
    factoryOf(::StartTelegramActionConfirmationImpl) bind StartTelegramActionConfirmation::class
    factoryOf(::ConfirmActionWithTelegramImpl) bind ConfirmActionWithTelegram::class
    single<Clock> { Clock.System }
    factoryOf(::GetSignUpLegalDocumentsImpl) bind GetSignUpLegalDocuments::class
    factoryOf(::StartSignUpImpl) bind StartSignUp::class
    factoryOf(::FinishSignUpImpl) bind FinishSignUp::class
    factoryOf(::ResendSignUpCodeImpl) bind ResendSignUpCode::class
    factoryOf(::ObserveSignUpRejectionImpl) bind ObserveSignUpRejection::class
    factoryOf(::StartEmailChangeImpl) bind StartEmailChange::class
    factoryOf(::ConfirmEmailChangeImpl) bind ConfirmEmailChange::class
    factoryOf(::GetTokenInfoImpl) bind GetTokenInfo::class
    factoryOf(::RefreshTokenImpl) bind RefreshToken::class
    factoryOf(::SignInImpl) bind SignIn::class
    factoryOf(::SignInWithTelegramImpl) bind SignInWithTelegram::class
    factoryOf(::StartDemoImpl) bind StartDemo::class
    factoryOf(::StartDemoUpgradeImpl) bind StartDemoUpgrade::class
    factoryOf(::FinishDemoUpgradeImpl) bind FinishDemoUpgrade::class
    factoryOf(::StartAccountRecoveryImpl) bind StartAccountRecovery::class
    factoryOf(::FinishAccountRecoveryImpl) bind FinishAccountRecovery::class
    factoryOf(::ObserveDemoImpl) bind ObserveDemo::class
    factoryOf(::EndSessionImpl) bind EndSession::class
    factoryOf(::IsUserLoggedInImpl) bind IsUserLoggedIn::class
    factoryOf(::UserProfileCRUDImpl) bind UserProfileCRUD::class
    factory {
        InitialAppDataFetchImpl(
            get(),
            get(),
            get(),
            get(),
            get(),
            get(),
            getAll(),
            getAll(),
            getAll(),
            getAll(),
            getAll(),
        )
    } bind InitialAppDataFetch::class
    single { LogOutImpl(get(), getAll()) } bind LogOut::class
    factoryOf(::InitiateBusinessSuspendImpl) bind InitiateBusinessSuspend::class
    factoryOf(::KeepBusinessAccessCachedImpl) bind KeepBusinessAccessCached::class
    factoryOf(::GetSettingsColorSchemeImpl) bind GetSettingsColorScheme::class
}
