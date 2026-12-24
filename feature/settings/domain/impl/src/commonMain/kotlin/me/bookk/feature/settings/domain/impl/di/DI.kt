package me.bookk.feature.settings.domain.impl.di

import library.notifications.api.OpenedPushHandler
import me.bookk.core.domain.fetch.AppStartAction
import me.bookk.core.domain.fetch.BackgroundDataFetchAction
import me.bookk.feature.settings.domain.api.AcceptLegalDocuments
import me.bookk.feature.settings.domain.api.CancelAccountDeletion
import me.bookk.feature.settings.domain.api.CompleteTelegramConfirmation
import me.bookk.feature.settings.domain.api.CreateNewPasskey
import me.bookk.feature.settings.domain.api.DeleteExpiredPersonalDataExportFile
import me.bookk.feature.settings.domain.api.DeletePasskey
import me.bookk.feature.settings.domain.api.DownloadPersonalDataExport
import me.bookk.feature.settings.domain.api.EditProfile
import me.bookk.feature.settings.domain.api.GetAccountDeletion
import me.bookk.feature.settings.domain.api.GetAvailablePasskeys
import me.bookk.feature.settings.domain.api.GetColorScheme
import me.bookk.feature.settings.domain.api.GetCrashReportingEnabled
import me.bookk.feature.settings.domain.api.GetLegalDocumentStatuses
import me.bookk.feature.settings.domain.api.GetLegalDocumentVersions
import me.bookk.feature.settings.domain.api.GetNotificationSettings
import me.bookk.feature.settings.domain.api.GetPersonalDataExport
import me.bookk.feature.settings.domain.api.GetSettings
import me.bookk.feature.settings.domain.api.LogOutAccount
import me.bookk.feature.settings.domain.api.ObserveDemoAccount
import me.bookk.feature.settings.domain.api.ObserveWorksInBusiness
import me.bookk.feature.settings.domain.api.RequestAccountDeletion
import me.bookk.feature.settings.domain.api.StartPersonalDataExport
import me.bookk.feature.settings.domain.api.UpdateColorScheme
import me.bookk.feature.settings.domain.api.UpdateCrashReportingEnabled
import me.bookk.feature.settings.domain.api.UpdateNotificationSettings
import me.bookk.feature.settings.domain.api.UpdateNotificationToken
import me.bookk.feature.settings.domain.impl.AcceptLegalDocumentsImpl
import me.bookk.feature.settings.domain.impl.CancelAccountDeletionImpl
import me.bookk.feature.settings.domain.impl.ClientObserveWorksInBusinessImpl
import me.bookk.feature.settings.domain.impl.CompleteTelegramConfirmationImpl
import me.bookk.feature.settings.domain.impl.CreateNewPasskeyImpl
import me.bookk.feature.settings.domain.impl.DeleteExpiredPersonalDataExportFileImpl
import me.bookk.feature.settings.domain.impl.DeletePasskeyImpl
import me.bookk.feature.settings.domain.impl.DownloadPersonalDataExportImpl
import me.bookk.feature.settings.domain.impl.EditProfileImpl
import me.bookk.feature.settings.domain.impl.GetAccountDeletionImpl
import me.bookk.feature.settings.domain.impl.GetAvailablePasskeysImpl
import me.bookk.feature.settings.domain.impl.GetColorSchemeImpl
import me.bookk.feature.settings.domain.impl.GetCrashReportingEnabledImpl
import me.bookk.feature.settings.domain.impl.GetLegalDocumentStatusesImpl
import me.bookk.feature.settings.domain.impl.GetLegalDocumentVersionsImpl
import me.bookk.feature.settings.domain.impl.GetNotificationSettingsImpl
import me.bookk.feature.settings.domain.impl.GetPersonalDataExportImpl
import me.bookk.feature.settings.domain.impl.GetSettingsImpl
import me.bookk.feature.settings.domain.impl.LegalDocumentAudience
import me.bookk.feature.settings.domain.impl.LogOutAccountImpl
import me.bookk.feature.settings.domain.impl.ObserveDemoAccountImpl
import me.bookk.feature.settings.domain.impl.ObserveWorksInBusinessImpl
import me.bookk.feature.settings.domain.impl.RequestAccountDeletionImpl
import me.bookk.feature.settings.domain.impl.StartPersonalDataExportImpl
import me.bookk.feature.settings.domain.impl.TelegramRequestAccountDeletionImpl
import me.bookk.feature.settings.domain.impl.TelegramStartPersonalDataExportImpl
import me.bookk.feature.settings.domain.impl.UpdateColorSchemeImpl
import me.bookk.feature.settings.domain.impl.UpdateCrashReportingEnabledImpl
import me.bookk.feature.settings.domain.impl.UpdateNotificationSettingsImpl
import me.bookk.feature.settings.domain.impl.UpdateNotificationTokenImpl
import me.bookk.feature.settings.domain.impl.push.AccountDeletionPushHandler
import me.bookk.feature.settings.domain.impl.push.PersonalDataExportReadyPushHandler
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.binds
import org.koin.dsl.module

fun settingsDomainModule(): Module {
    return module {
        includes(sharedSettingsDomainModule())
        single { LegalDocumentAudience.BUSINESS }
        factoryOf(::GetAvailablePasskeysImpl) binds
            arrayOf(GetAvailablePasskeys::class, BackgroundDataFetchAction::class)
        factoryOf(::RequestAccountDeletionImpl) bind RequestAccountDeletion::class
        factoryOf(::StartPersonalDataExportImpl) bind StartPersonalDataExport::class
        factoryOf(::PersonalDataExportReadyPushHandler) bind OpenedPushHandler::class
        factoryOf(::AccountDeletionPushHandler) bind OpenedPushHandler::class
        factoryOf(::ObserveWorksInBusinessImpl) bind ObserveWorksInBusiness::class
    }
}

fun clientSettingsDomainModule(): Module {
    return module {
        includes(sharedSettingsDomainModule())
        single { LegalDocumentAudience.CLIENT }
        factoryOf(::GetAvailablePasskeysImpl) bind GetAvailablePasskeys::class
        factoryOf(::TelegramRequestAccountDeletionImpl) bind RequestAccountDeletion::class
        factoryOf(::TelegramStartPersonalDataExportImpl) bind StartPersonalDataExport::class
        factoryOf(::CompleteTelegramConfirmationImpl) bind CompleteTelegramConfirmation::class
        factoryOf(::ClientObserveWorksInBusinessImpl) bind ObserveWorksInBusiness::class
    }
}

private fun sharedSettingsDomainModule() = module {
    factoryOf(::DeleteExpiredPersonalDataExportFileImpl) binds
        arrayOf(DeleteExpiredPersonalDataExportFile::class, AppStartAction::class)
    factoryOf(::DownloadPersonalDataExportImpl) bind DownloadPersonalDataExport::class
    factoryOf(::GetPersonalDataExportImpl) bind GetPersonalDataExport::class
    factoryOf(::AcceptLegalDocumentsImpl) bind AcceptLegalDocuments::class
    factoryOf(::GetLegalDocumentStatusesImpl) bind GetLegalDocumentStatuses::class
    factoryOf(::GetLegalDocumentVersionsImpl) bind GetLegalDocumentVersions::class
    factoryOf(::GetColorSchemeImpl) bind GetColorScheme::class
    factoryOf(::UpdateColorSchemeImpl) bind UpdateColorScheme::class
    factoryOf(::GetCrashReportingEnabledImpl) bind GetCrashReportingEnabled::class
    factoryOf(::UpdateCrashReportingEnabledImpl) bind UpdateCrashReportingEnabled::class
    factoryOf(::GetSettingsImpl) bind GetSettings::class
    factoryOf(::ObserveDemoAccountImpl) bind ObserveDemoAccount::class
    factoryOf(::LogOutAccountImpl) bind LogOutAccount::class
    factoryOf(::EditProfileImpl) bind EditProfile::class
    factoryOf(::GetAccountDeletionImpl) bind GetAccountDeletion::class
    factoryOf(::CancelAccountDeletionImpl) bind CancelAccountDeletion::class
    factoryOf(::DeletePasskeyImpl) bind DeletePasskey::class
    factoryOf(::CreateNewPasskeyImpl) bind CreateNewPasskey::class
    factoryOf(::GetNotificationSettingsImpl) bind GetNotificationSettings::class
    factoryOf(::UpdateNotificationSettingsImpl) bind UpdateNotificationSettings::class
    singleOf(::UpdateNotificationTokenImpl) binds
        arrayOf(UpdateNotificationToken::class, BackgroundDataFetchAction::class)
}
