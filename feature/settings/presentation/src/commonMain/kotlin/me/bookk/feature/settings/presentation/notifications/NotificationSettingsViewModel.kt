package me.bookk.feature.settings.presentation.notifications

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import kotlinx.coroutines.flow.flowOn
import library.permissions.api.PermissionManager
import library.permissions.api.PermissionType
import me.bookk.android.feature.settings.resources.SettingsRes
import me.bookk.core.coroutine.DispatcherProvider
import me.bookk.core.presentation.LaunchBehaviour
import me.bookk.core.presentation.ViewModel
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.error.PresentationNotification
import me.bookk.core.presentation.memory.weakVMClosure
import me.bookk.designsystem.convenience.refreshErrorBanner
import me.bookk.designsystem.uistate.BooleanState
import me.bookk.feature.settings.domain.api.GetNotificationSettings
import me.bookk.feature.settings.domain.api.GetSettings
import me.bookk.feature.settings.domain.api.ObserveWorksInBusiness
import me.bookk.feature.settings.domain.api.UpdateNotificationSettings
import me.bookk.feature.settings.domain.api.UpdateNotificationToken
import me.bookk.feature.settings.domain.api.entity.NotificationChannel
import me.bookk.feature.settings.domain.api.entity.NotificationChannel.EMAIL
import me.bookk.feature.settings.domain.api.entity.NotificationChannel.PUSH_NOTIFICATIONS
import me.bookk.feature.settings.domain.api.entity.NotificationChannel.TELEGRAM
import me.bookk.feature.settings.domain.api.entity.NotificationSettings
import me.bookk.feature.settings.domain.api.entity.SettingsProfile
import me.bookk.feature.settings.presentation.SettingsStateFactory

class NotificationSettingsViewModel(
    private val getNotificationSettings: GetNotificationSettings,
    private val updateNotificationSettings: UpdateNotificationSettings,
    private val updateNotificationToken: UpdateNotificationToken,
    private val permissionManager: PermissionManager,
    private val getSettings: GetSettings,
    private val observeWorksInBusiness: ObserveWorksInBusiness,
    settingsStateFactory: SettingsStateFactory,
    vmArgs: VmArgs,
) : ViewModel(vmArgs) {

    private var loadedSettings = NotificationSettings.stub()
    private var requestedSettings = NotificationSettings.stub()
    private var isEmailDeliverable = false
    private var isTelegramAttached = false

    val uiState: NotificationSettingsState =
        settingsStateFactory.createNotificationSettingsState().setup()

    init {
        loadSettings()
        loadProfile()
        observeBusinessSection()
    }

    private fun NotificationSettingsState.setup() = apply {
        appBar.title = SettingsRes.strings.settings_notifications_title.desc()
        appBar.onBackClick = weakVMClosure {
            it.uiState.navigation.push(NotificationSettingsDestinations.Back)
        }

        setupPersonalSwitches()
        setupBusinessSwitches()

        emailEnabled.text = SettingsRes.strings.settings_notifications_email_label.desc()
        emailEnabled.onCheckedChange = weakVMClosure { vm, v -> vm.onChannelChanged(EMAIL, v) }

        pushNotificationsEnabled.text = SettingsRes.strings.settings_notifications_push_label.desc()
        pushNotificationsEnabled.onCheckedChange = weakVMClosure { vm, v ->
            vm.onChannelChanged(PUSH_NOTIFICATIONS, v)
        }

        telegramEnabled.text = SettingsRes.strings.settings_notifications_telegram_label.desc()
        telegramEnabled.supportingTextRes =
            SettingsRes.strings.settings_notifications_telegram_hint.desc()
        telegramEnabled.onCheckedChange = weakVMClosure { vm, v ->
            vm.onChannelChanged(TELEGRAM, v)
        }
    }

    private fun NotificationSettingsState.setupPersonalSwitches() {
        personalAppointments.setupType(
            text = SettingsRes.strings.settings_notifications_personal_appointments.desc(),
            hint = SettingsRes.strings.settings_notifications_personal_appointments_hint.desc(),
        ) { copy(personal = personal.copy(appointments = it)) }
        personalReminders.setupType(
            text = SettingsRes.strings.settings_notifications_personal_reminders.desc(),
            hint = SettingsRes.strings.settings_notifications_personal_reminders_hint.desc(),
        ) { copy(personal = personal.copy(reminders = it)) }
    }

    private fun NotificationSettingsState.setupBusinessSwitches() {
        businessAppointments.setupType(
            text = SettingsRes.strings.settings_notifications_business_appointments.desc(),
            hint = SettingsRes.strings.settings_notifications_business_appointments_hint.desc(),
        ) { copy(business = business.copy(appointments = it)) }
        businessReminders.setupType(
            text = SettingsRes.strings.settings_notifications_business_reminders.desc(),
            hint = null,
        ) { copy(business = business.copy(reminders = it)) }
        businessSchedule.setupType(
            text = SettingsRes.strings.settings_notifications_business_schedule.desc(),
            hint = SettingsRes.strings.settings_notifications_business_schedule_hint.desc(),
        ) { copy(business = business.copy(schedule = it)) }
    }

    private fun BooleanState.setupType(
        text: StringDesc,
        hint: StringDesc?,
        change: NotificationSettings.(Boolean) -> NotificationSettings,
    ) {
        this.text = text
        supportingTextRes = hint
        onCheckedChange =
            weakVMClosure { vm, enabled -> vm.save(vm.requestedSettings.change(enabled)) }
    }

    private fun observeBusinessSection() {
        observeWorksInBusiness()
            .flowOn(DispatcherProvider.io)
            .safeOnEach { uiState.isBusinessSectionVisible = it }
            .observe()
    }

    private fun loadSettings() {
        launch(
            launchIn = DispatcherProvider.io,
            onStart = { uiState.bannerError = uiState.bannerError?.retrying() },
            call = { getNotificationSettings.refresh() },
            onComplete = { uiState.bannerError = null },
            onError = { showRefreshError(it) },
        )
    }

    private fun showRefreshError(error: Throwable) {
        uiState.bannerError = refreshErrorBanner(
            error = error,
            notifications = uiState.notifications,
            retry = weakVMClosure { it.loadSettings() },
        )
    }

    private fun loadProfile() {
        launch(
            launchIn = DispatcherProvider.io,
            call = { getSettings().profile },
            onComplete = { renderProfile(it) },
            onError = { handleError(it) },
            onTerminate = { observeSettings() },
        )
    }

    private fun renderProfile(profile: SettingsProfile) {
        isEmailDeliverable = profile.isEmailDeliverable
        isTelegramAttached = profile.isTelegramAttached
        uiState.emailEnabled.supportingTextRes = profile.email.takeIf { it.isNotBlank() }?.desc()
    }

    private fun observeSettings() {
        getNotificationSettings.flow()
            .flowOn(DispatcherProvider.io)
            .safeOnEach { settings ->
                settings?.let { applySavedSettings(it) }
            }
            .onError { uiState.notifications.add(it.notification()) }
            .observe()
    }

    private fun renderSettings(settings: NotificationSettings) {
        renderTypes(settings)
        renderChannels(settings)
    }

    private fun renderTypes(settings: NotificationSettings) {
        with(uiState) {
            personalAppointments.isChecked = settings.personal.appointments
            personalReminders.isChecked = settings.personal.reminders
            businessAppointments.isChecked = settings.business.appointments
            businessReminders.isChecked = settings.business.reminders
            businessSchedule.isChecked = settings.business.schedule
        }
    }

    private fun renderChannels(settings: NotificationSettings) {
        val shownChannels = settings.channels.filter { isShown(it.channel) }
        val isOnlyEnabledChannel = shownChannels.count { it.enabled } == 1
        NotificationChannel.entries.forEach { channel ->
            val switch = uiState.channelSwitch(channel)
            val shown = shownChannels.firstOrNull { it.channel == channel }
            switch.isVisible = shown != null
            shown?.let {
                switch.isChecked = it.enabled
                switch.isEnabled = !(it.enabled && isOnlyEnabledChannel)
            }
        }
    }

    private fun isShown(channel: NotificationChannel): Boolean {
        return when (channel) {
            EMAIL -> isEmailDeliverable
            PUSH_NOTIFICATIONS -> permissionManager.supports(PermissionType.NOTIFICATIONS)
            TELEGRAM -> isTelegramAttached
        }
    }

    private fun NotificationSettingsState.channelSwitch(
        channel: NotificationChannel,
    ): BooleanState {
        return when (channel) {
            EMAIL -> emailEnabled
            PUSH_NOTIFICATIONS -> pushNotificationsEnabled
            TELEGRAM -> telegramEnabled
        }
    }

    private fun onChannelChanged(channel: NotificationChannel, enabled: Boolean) {
        when (channel) {
            PUSH_NOTIFICATIONS -> onPushStatusChanged(enabled)
            else -> save(requestedSettings.withToggled(channel, enabled))
        }
    }

    private fun onPushStatusChanged(enabled: Boolean) {
        if (!enabled) {
            save(requestedSettings.withToggled(PUSH_NOTIFICATIONS, false))
            return
        }
        launch(
            launchIn = DispatcherProvider.main,
            call = { permissionManager.requestPermission(PermissionType.NOTIFICATIONS) },
            onComplete = { permissionGranted ->
                if (permissionGranted) {
                    save(requestedSettings.withToggled(PUSH_NOTIFICATIONS, true))
                    uploadNotificationToken()
                } else {
                    renderSettings(requestedSettings)
                }
            },
            onError = { uiState.notifications.add(it.notification()) },
        )
    }

    private fun uploadNotificationToken() {
        launch(
            launchIn = DispatcherProvider.io,
            call = { updateNotificationToken() },
            onError = { handleError(it) },
        )
    }

    private fun save(settings: NotificationSettings) {
        requestedSettings = settings
        launch(
            key = SAVE_KEY,
            launchBehaviour = LaunchBehaviour.DropOldest,
            launchIn = DispatcherProvider.io,
            call = { updateNotificationSettings(settings) },
            onComplete = {
                uiState.notifications.add(PresentationNotification.SuccessHaptic)
                applySavedSettings(it)
            },
            onError = { applySavedSettings(loadedSettings) },
        )
    }

    private fun applySavedSettings(settings: NotificationSettings) {
        loadedSettings = settings
        requestedSettings = settings
        renderSettings(settings)
    }

    private companion object {
        const val SAVE_KEY = "save_notification_settings"
    }
}
