package me.bookk.feature.settings.presentation.di

import me.bookk.feature.settings.presentation.accdelete.DeleteAccountViewModel
import me.bookk.feature.settings.presentation.dashboard.SettingsDashboardViewModel
import me.bookk.feature.settings.presentation.deletionbanner.AccountDeletionBannerViewModel
import me.bookk.feature.settings.presentation.demobanner.DemoBannerViewModel
import me.bookk.feature.settings.presentation.editprofile.EditProfileViewModel
import me.bookk.feature.settings.presentation.editprofile.ProfileAudience
import me.bookk.feature.settings.presentation.export.PersonalDataExportViewModel
import me.bookk.feature.settings.presentation.notifications.NotificationSettingsViewModel
import me.bookk.feature.settings.presentation.passkey.PasskeyViewModel
import me.bookk.feature.settings.presentation.privacy.PrivacySettingsViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

internal actual fun platformSettingsDiModule(): Module = module {
    viewModelOf(::SettingsDashboardViewModel)
    viewModelOf(::EditProfileViewModel)
    single { ProfileAudience.BUSINESS }
    viewModelOf(::DeleteAccountViewModel)
    viewModelOf(::AccountDeletionBannerViewModel)
    viewModelOf(::DemoBannerViewModel)
    viewModelOf(::PasskeyViewModel)
    viewModelOf(::NotificationSettingsViewModel)
    viewModelOf(::PersonalDataExportViewModel)
    viewModelOf(::PrivacySettingsViewModel)
}
