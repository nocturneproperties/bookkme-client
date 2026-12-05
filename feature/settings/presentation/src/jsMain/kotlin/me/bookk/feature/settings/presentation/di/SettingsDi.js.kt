package me.bookk.feature.settings.presentation.di

import me.bookk.feature.settings.presentation.ClientSettingsStateFactory
import me.bookk.feature.settings.presentation.SettingsStateFactory
import me.bookk.feature.settings.presentation.accdelete.DeleteAccountViewModel
import me.bookk.feature.settings.presentation.confirmaction.ConfirmActionViewModel
import me.bookk.feature.settings.presentation.dashboard.SettingsDashboardViewModel
import me.bookk.feature.settings.presentation.deletionbanner.AccountDeletionBannerViewModel
import me.bookk.feature.settings.presentation.editprofile.EditProfileViewModel
import me.bookk.feature.settings.presentation.editprofile.ProfileAudience
import me.bookk.feature.settings.presentation.export.PersonalDataExportViewModel
import me.bookk.feature.settings.presentation.factory.WebClientSettingsStateFactory
import me.bookk.feature.settings.presentation.factory.WebSettingsStateFactory
import me.bookk.feature.settings.presentation.notifications.NotificationSettingsViewModel
import me.bookk.feature.settings.presentation.privacy.PrivacySettingsViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.bind
import org.koin.dsl.module

internal actual fun platformSettingsDiModule(): Module = module {
    factoryOf(::WebSettingsStateFactory) bind SettingsStateFactory::class
    factoryOf(::WebClientSettingsStateFactory) bind ClientSettingsStateFactory::class
    factoryOf(::SettingsDashboardViewModel)
    factoryOf(::EditProfileViewModel)
    single { ProfileAudience.CLIENT }
    factoryOf(::NotificationSettingsViewModel)
    factoryOf(::PrivacySettingsViewModel)
    factoryOf(::PersonalDataExportViewModel)
    factoryOf(::DeleteAccountViewModel)
    factoryOf(::AccountDeletionBannerViewModel)
    factoryOf(::ConfirmActionViewModel)
}
