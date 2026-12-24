package me.bookk.feature.settings.presentation

import me.bookk.feature.settings.presentation.accdelete.DeleteAccountState
import me.bookk.feature.settings.presentation.dashboard.SettingsState
import me.bookk.feature.settings.presentation.deletionbanner.AccountDeletionBannerState
import me.bookk.feature.settings.presentation.demobanner.DemoBannerState
import me.bookk.feature.settings.presentation.editprofile.EditProfileState
import me.bookk.feature.settings.presentation.export.PersonalDataExportState
import me.bookk.feature.settings.presentation.notifications.NotificationSettingsState
import me.bookk.feature.settings.presentation.passkey.PasskeyState
import me.bookk.feature.settings.presentation.privacy.PrivacySettingsState

interface SettingsStateFactory {
    fun createPersonalDataExportState(): PersonalDataExportState
    fun createSettingsState(initData: SettingsState.InitData): SettingsState
    fun createEditProfileState(): EditProfileState
    fun createDeleteAccountState(): DeleteAccountState
    fun createAccountDeletionBannerState(): AccountDeletionBannerState
    fun createDemoBannerState(): DemoBannerState
    fun createPasskeyState(initData: PasskeyState.InitData): PasskeyState
    fun createNotificationSettingsState(): NotificationSettingsState
    fun createPrivacySettingsState(): PrivacySettingsState
}
