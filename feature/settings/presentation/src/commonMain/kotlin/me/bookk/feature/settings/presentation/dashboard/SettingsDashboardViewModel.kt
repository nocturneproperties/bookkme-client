package me.bookk.feature.settings.presentation.dashboard

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.desc.image.ImageDesc
import dev.icerock.moko.resources.format
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import library.device.api.DeviceFacade
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.android.feature.settings.resources.SettingsRes
import me.bookk.core.coroutine.DispatcherProvider
import me.bookk.core.presentation.LaunchBehaviour
import me.bookk.core.presentation.ViewModel
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.error.ActionType
import me.bookk.core.presentation.error.ButtonDescriptor
import me.bookk.core.presentation.error.PresentationNotification
import me.bookk.core.presentation.memory.weakVMClosure
import me.bookk.designsystem.leaveDemo
import me.bookk.designsystem.resources.icon.chevronRight
import me.bookk.designsystem.resources.icon.delete
import me.bookk.designsystem.resources.icon.document
import me.bookk.designsystem.resources.icon.download
import me.bookk.designsystem.resources.icon.email
import me.bookk.designsystem.resources.icon.key
import me.bookk.designsystem.resources.icon.logout
import me.bookk.designsystem.resources.icon.notifications
import me.bookk.designsystem.resources.icon.policy
import me.bookk.designsystem.resources.icon.schedule
import me.bookk.designsystem.resources.icon.shield
import me.bookk.designsystem.uistate.action
import me.bookk.feature.settings.domain.api.GetLegalDocumentStatuses
import me.bookk.feature.settings.domain.api.GetSettings
import me.bookk.feature.settings.domain.api.LogOutAccount
import me.bookk.feature.settings.domain.api.ObserveDemoAccount
import me.bookk.feature.settings.domain.api.UpdateColorScheme
import me.bookk.feature.settings.domain.api.entity.LegalDocumentStatus
import me.bookk.feature.settings.domain.api.entity.Settings
import me.bookk.feature.settings.domain.api.entity.SettingsProfile
import me.bookk.feature.settings.presentation.SettingsStateFactory
import me.bookk.feature.settings.presentation.dashboard.AppearanceSection.UIColorScheme
import me.bookk.feature.settings.presentation.demo.daysLeft
import kotlin.time.Clock

class SettingsDashboardViewModel(
    private val getSettings: GetSettings,
    private val getLegalDocumentStatuses: GetLegalDocumentStatuses,
    private val observeDemoAccount: ObserveDemoAccount,
    private val logOutAccount: LogOutAccount,
    private val updateColorScheme: UpdateColorScheme,
    private val device: DeviceFacade,
    private val clock: Clock,
    settingsStateFactory: SettingsStateFactory,
    vmArgs: VmArgs,
) : ViewModel(vmArgs) {

    val uiState: SettingsState = settingsStateFactory.createSettingsState(createInitData()).setup()
    private val presentedAt = MutableStateFlow(clock.now())
    private var isDemo = false

    init {
        observeSettings()
        observeDemo()
        observeLegalDocumentStatuses()
    }

    private fun SettingsState.setup(): SettingsState = apply {
        profile.setup()
        account.setup()
        support.setup()
        appBar.actions.replace(
            listOf(
                appBar.action(
                    contentDescription = SettingsRes.strings.settings_profile_edit.desc(),
                    onClick = weakVMClosure { it.open(SettingsDashboardDestination.EditProfile) },
                ),
            ),
        )
    }

    private fun ProfileSection.setup() {
        edit.text = SettingsRes.strings.settings_profile_edit_booking.desc()
        edit.endIcon = ImageDesc.chevronRight
        edit.onClick = weakVMClosure { it.open(SettingsDashboardDestination.EditProfile) }
    }

    private fun AccountSection.setup() {
        keepDemo.icon = ImageDesc.schedule
        keepDemo.text = SettingsRes.strings.settings_demo_keep.desc()
        keepDemo.isVisible = false
        keepDemo.onClick = weakVMClosure { it.open(SettingsDashboardDestination.KeepDemo) }
        notifications.icon = ImageDesc.notifications
        changeEmail.icon = ImageDesc.email
        passkey.icon = ImageDesc.key
        privacy.icon = ImageDesc.shield
        dataExport.icon = ImageDesc.download
        logout.icon = ImageDesc.logout
        deleteAccount.icon = ImageDesc.delete
        changeEmail.text = SettingsRes.strings.settings_account_change_email_label.desc()
        notifications.onClick = weakVMClosure {
            it.open(SettingsDashboardDestination.Notifications)
        }
        privacy.text = SettingsRes.strings.settings_privacy_title.desc()
        privacy.onClick = weakVMClosure { it.open(SettingsDashboardDestination.Privacy) }
        dataExport.text = SettingsRes.strings.settings_export_title.desc()
        dataExport.onClick = weakVMClosure {
            it.open(SettingsDashboardDestination.PersonalDataExport)
        }
        deleteAccount.onClick = weakVMClosure {
            it.open(SettingsDashboardDestination.DeleteAccount)
        }
    }

    private fun SupportSection.setup() {
        contact.icon = ImageDesc.email
        contactPage.icon = ImageDesc.email
        terms.icon = ImageDesc.document
        policy.icon = ImageDesc.policy
        onContactClick = weakVMClosure { it.device.mail(SUPPORT_EMAIL) }
        contactPage.onClick = weakVMClosure { it.open(SettingsDashboardDestination.ContactPage) }
        terms.onClick = weakVMClosure { it.open(SettingsDashboardDestination.TermsOfUse) }
        policy.onClick = weakVMClosure { it.open(SettingsDashboardDestination.PrivacyPolicy) }
    }

    private fun open(destination: SettingsDashboardDestination) {
        uiState.navigation.push(destination)
    }

    private fun observeSettings() {
        getSettings.flow()
            .flowOn(DispatcherProvider.io)
            .safeOnEach { render(it) }
            .observe()
    }

    private fun render(settings: Settings) {
        uiState.appearance.colorScheme = UIColorScheme.from(settings.colorScheme)
        uiState.profile.render(settings.profile)
    }

    private fun ProfileSection.render(profile: SettingsProfile) {
        val names = listOf(profile.firstName, profile.lastName)
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        email = profile.shownEmail()
        fullName = names.joinToString(" ").desc()
        initials = names.joinToString("") { it.first().uppercase() }
    }

    private fun SettingsProfile.shownEmail(): StringDesc {
        return if (isDemo) SettingsRes.strings.settings_demo_account.desc() else email.desc()
    }

    private fun observeDemo() {
        observeDemoAccount()
            .combine(presentedAt) { demo, now -> demo?.daysLeft(now) }
            .flowOn(DispatcherProvider.io)
            .safeOnEach { renderDaysLeft(it) }
            .observe()
    }

    private fun renderDaysLeft(daysLeft: Int?) {
        isDemo = daysLeft != null
        uiState.account.keepDemo.isVisible = isDemo
        daysLeft?.let { uiState.account.keepDemoStatus = demoStatus(it) }
    }

    private fun demoStatus(daysLeft: Int): StringDesc {
        return if (daysLeft == 0) {
            SettingsRes.strings.settings_demo_ends_today.desc()
        } else {
            SettingsRes.plurals.settings_demo_days_left.format(daysLeft, daysLeft)
        }
    }

    private fun observeLegalDocumentStatuses() {
        getLegalDocumentStatuses.flow()
            .flowOn(DispatcherProvider.io)
            .safeOnEach { uiState.account.privacyStatus = it.privacyStatus() }
            .observe()
    }

    private fun List<LegalDocumentStatus>.privacyStatus(): StringDesc? {
        return if (any { it.acceptedAt == null }) {
            SettingsRes.strings.settings_privacy_action_required.desc()
        } else {
            null
        }
    }

    override fun onViewPresented() {
        presentedAt.value = clock.now()
        fetchMissingProfile()
        refreshLegalDocumentStatuses()
    }

    private fun fetchMissingProfile() {
        launch(
            launchIn = DispatcherProvider.io,
            call = { getSettings() },
            onError = { uiState.notification.add(errorMapper.mapToNotification(it)) },
        )
    }

    private fun refreshLegalDocumentStatuses() {
        launch(
            key = REFRESH_LEGAL_DOCUMENTS_KEY,
            launchBehaviour = LaunchBehaviour.DropLatest,
            launchIn = DispatcherProvider.io,
            call = { getLegalDocumentStatuses.refresh() },
            onError = { handleError(it) },
        )
    }

    fun onSchemeSelected(scheme: UIColorScheme) {
        launch(
            launchIn = DispatcherProvider.io,
            call = { updateColorScheme.invoke(scheme.toDomain()) },
            onComplete = {
                uiState.notification.add(PresentationNotification.SuccessHaptic)
                uiState.appearance.colorScheme = scheme
            },
            onError = { uiState.notification.add(errorMapper.mapToNotification(it)) },
        )
    }

    fun onProfilePhotoProvided(photoUrl: String?) {
        uiState.profile.photoUrl = photoUrl?.takeIf { it.isNotBlank() }
    }

    fun onLogOutClick() {
        uiState.notification.add(if (isDemo) leaveDemoMessage() else logOutMessage())
    }

    private fun leaveDemoMessage(): PresentationNotification.Message {
        return PresentationNotification.Message.leaveDemo(
            onKeep = weakVMClosure { it.open(SettingsDashboardDestination.KeepDemo) },
            onLogOut = weakVMClosure { it.logOut() },
        )
    }

    private fun logOutMessage(): PresentationNotification.Message {
        return PresentationNotification.Message(
            title = SettingsRes.strings.settings_account_logout_label.desc(),
            message = SettingsRes.strings.settings_account_logout_message.desc(),
            buttons = listOf(
                ButtonDescriptor(
                    text = DesignSystem.strings.action_cancel.desc(),
                    actionType = ActionType.CANCEL,
                ),
                ButtonDescriptor(
                    text = DesignSystem.strings.action_confirm.desc(),
                    actionType = ActionType.NEGATIVE,
                    onClick = weakVMClosure { it.logOut() },
                ),
            ),
        )
    }

    private fun logOut() {
        launch(
            key = LOG_OUT_KEY,
            launchBehaviour = LaunchBehaviour.DropLatest,
            launchIn = DispatcherProvider.io,
            call = { logOutAccount() },
            onError = { uiState.notification.add(it.notification()) },
        )
    }

    companion object {
        private const val LOG_OUT_KEY = "logOut"
        private const val REFRESH_LEGAL_DOCUMENTS_KEY = "refreshLegalDocuments"
        private const val SUPPORT_EMAIL = "support@bookkme.com"

        fun createInitData() = SettingsState.InitData(
            appearance = AppearanceSection.InitData(
                title = SettingsRes.strings.settings_appearance_title.desc(),
            ),
            account = AccountSection.InitData(
                title = SettingsRes.strings.settings_account_title.desc(),
                passkeyLabel = SettingsRes.strings.settings_account_passkey_label.desc(),
                logoutLabel = SettingsRes.strings.settings_account_logout_label.desc(),
                deleteAccountLabel = SettingsRes.strings.settings_account_delete_acc_label.desc(),
                notificationsLabel = SettingsRes.strings.settings_account_notifications_lable
                    .desc(),
            ),
            support = SupportSection.InitData(
                title = SettingsRes.strings.settings_support_title.desc(),
                contactLabel = SettingsRes.strings.settings_support_contact_label.desc(),
                featureLabel = SettingsRes.strings.settings_support_feature_label.desc(),
                termsLabel = SettingsRes.strings.settings_support_terms_label.desc(),
                policyLabel = SettingsRes.strings.settings_support_privacy_label.desc(),
                reportErrorLabel = SettingsRes.strings.settings_support_report_label.desc(),
            ),
        )
    }
}
