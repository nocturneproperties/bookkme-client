package me.bookk.feature.settings.presentation.factory

import me.bookk.feature.settings.presentation.SettingsStateFactory
import me.bookk.feature.settings.presentation.accdelete.AndroidDeleteAccountState
import me.bookk.feature.settings.presentation.accdelete.DeleteAccountState
import me.bookk.feature.settings.presentation.dashboard.AndroidDashboardState
import me.bookk.feature.settings.presentation.dashboard.SettingsState
import me.bookk.feature.settings.presentation.deletionbanner.AccountDeletionBannerState
import me.bookk.feature.settings.presentation.deletionbanner.AndroidAccountDeletionBannerState
import me.bookk.feature.settings.presentation.demobanner.AndroidDemoBannerState
import me.bookk.feature.settings.presentation.demobanner.DemoBannerState
import me.bookk.feature.settings.presentation.editprofile.AndroidEditProfileState
import me.bookk.feature.settings.presentation.editprofile.EditProfileState
import me.bookk.feature.settings.presentation.export.AndroidPersonalDataExportState
import me.bookk.feature.settings.presentation.export.PersonalDataExportState
import me.bookk.feature.settings.presentation.notifications.AndroidNotificationSettingsState
import me.bookk.feature.settings.presentation.notifications.NotificationSettingsState
import me.bookk.feature.settings.presentation.passkey.AndroidPasskeyState
import me.bookk.feature.settings.presentation.passkey.PasskeyState
import me.bookk.feature.settings.presentation.privacy.AndroidPrivacySettingsState
import me.bookk.feature.settings.presentation.privacy.PrivacySettingsState

class AndroidSettingsStateFactory : SettingsStateFactory {
    override fun createPersonalDataExportState(): PersonalDataExportState {
        return AndroidPersonalDataExportState()
    }

    override fun createSettingsState(initData: SettingsState.InitData): SettingsState {
        return AndroidDashboardState(initData = initData)
    }

    override fun createEditProfileState(): EditProfileState {
        return AndroidEditProfileState()
    }

    override fun createDeleteAccountState(): DeleteAccountState {
        return AndroidDeleteAccountState()
    }

    override fun createAccountDeletionBannerState(): AccountDeletionBannerState {
        return AndroidAccountDeletionBannerState()
    }

    override fun createDemoBannerState(): DemoBannerState {
        return AndroidDemoBannerState()
    }

    override fun createPasskeyState(initData: PasskeyState.InitData): PasskeyState {
        return AndroidPasskeyState(initData)
    }

    override fun createNotificationSettingsState(): NotificationSettingsState {
        return AndroidNotificationSettingsState()
    }

    override fun createPrivacySettingsState(): PrivacySettingsState {
        return AndroidPrivacySettingsState()
    }
}
