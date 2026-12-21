package me.bookk.feature.business.presentation.screen.plugins

import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.desc.image.ImageDesc
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flowOn
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.android.feature.business.resources.BusinessRes
import me.bookk.core.coroutine.DispatcherProvider
import me.bookk.core.presentation.ViewModel
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.error.PresentationNotification
import me.bookk.core.presentation.memory.weakVMClosure
import me.bookk.designsystem.convenience.refreshErrorBanner
import me.bookk.designsystem.resources.icon.calendar
import me.bookk.designsystem.resources.icon.checkCircle
import me.bookk.designsystem.resources.icon.history
import me.bookk.designsystem.resources.icon.link
import me.bookk.designsystem.resources.icon.notifications
import me.bookk.designsystem.resources.icon.people
import me.bookk.designsystem.resources.icon.schedule
import me.bookk.designsystem.resources.icon.smartphone
import me.bookk.designsystem.uistate.TopBarSize
import me.bookk.designsystem.uistate.startLoading
import me.bookk.designsystem.uistate.stopLoading
import me.bookk.feature.business.domain.api.business.CanEditBusiness
import me.bookk.feature.business.domain.api.business.GetCachedBusinessAccess
import me.bookk.feature.business.domain.api.entity.Business
import me.bookk.feature.business.domain.api.plugin.EnableAppointmentsPlugin
import me.bookk.feature.business.domain.api.plugin.IsAppointmentsPluginEnabled
import me.bookk.feature.business.presentation.BusinessStateFactory
import me.bookk.feature.business.presentation.screen.plugins.BusinessPluginsDestinations.Back
import org.koin.core.annotation.InjectedParam
import kotlin.uuid.Uuid

class BusinessPluginsViewModel(
    @InjectedParam private val businessId: Uuid,
    @InjectedParam private val closesWhenEnabled: Boolean,
    private val isAppointmentsPluginEnabled: IsAppointmentsPluginEnabled,
    private val enableAppointmentsPlugin: EnableAppointmentsPlugin,
    private val canEditBusiness: CanEditBusiness,
    private val getCachedBusinessAccess: GetCachedBusinessAccess,
    stateFactory: BusinessStateFactory,
    vmArgs: VmArgs,
) : ViewModel(vmArgs) {

    val uiState: BusinessPluginListState = stateFactory.createBusinessPluginListState().setup()

    init {
        cachedBusiness()?.let { renderEditPermission(it.permissions.business.update) }
        observePluginState()
        loadPluginState()
        loadEditPermission()
    }

    private fun cachedBusiness(): Business? {
        return getCachedBusinessAccess()?.business?.takeIf { it.id == businessId }
    }

    private fun observePluginState() {
        isAppointmentsPluginEnabled.flow(businessId)
            .flowOn(DispatcherProvider.io)
            .filterNotNull()
            .distinctUntilChanged()
            .safeOnEach { uiState.appointmentPlugin.renderEnabled(it) }
            .onError { uiState.notifications.add(it.notification()) }
            .observe()
    }

    private fun BusinessPluginState.renderEnabled(isEnabled: Boolean) {
        this.isEnabled = isEnabled
        isExpanded = !isEnabled
        isEnableSectionVisible = !isEnabled
        onClick = if (isEnabled) weakVMClosure { it.toggleFeatures() } else null
        subtitle = if (isEnabled) {
            BusinessRes.strings.business_plugins_booking_subtitle_on.desc()
        } else {
            BusinessRes.strings.business_plugins_booking_subtitle_off.desc()
        }
    }

    private fun toggleFeatures() {
        uiState.appointmentPlugin.isExpanded = !uiState.appointmentPlugin.isExpanded
    }

    private fun loadPluginState() {
        launch(
            launchIn = DispatcherProvider.io,
            onStart = { uiState.bannerError = uiState.bannerError?.retrying() },
            call = { isAppointmentsPluginEnabled.refresh(businessId) },
            onComplete = { uiState.bannerError = null },
            onError = { showRefreshError(it) },
        )
    }

    private fun showRefreshError(error: Throwable) {
        uiState.bannerError = refreshErrorBanner(
            error = error,
            notifications = uiState.notifications,
            retry = weakVMClosure { it.loadPluginState() },
        )
    }

    private fun loadEditPermission() {
        launch(
            launchIn = DispatcherProvider.io,
            call = { canEditBusiness(businessId) },
            onComplete = { renderEditPermission(it) },
            onError = { uiState.notifications.add(it.notification()) },
        )
    }

    private fun renderEditPermission(canEdit: Boolean) {
        uiState.appointmentPlugin.canEnable = canEdit
        uiState.appointmentPlugin.permissionHint = if (canEdit) {
            null
        } else {
            BusinessRes.strings.business_plugins_no_permission.desc()
        }
    }

    private fun enableAppointmentsPlugin() {
        launch(
            launchIn = DispatcherProvider.io,
            onStart = { uiState.appointmentPlugin.enable.startLoading() },
            call = { enableAppointmentsPlugin(businessId) },
            onComplete = {
                uiState.notifications.add(PresentationNotification.SuccessHaptic)
                onPluginEnabled()
            },
            onError = {
                when (it) {
                    is EnableAppointmentsPlugin.Error.AlreadyEnabled -> {
                        onPluginEnabled()
                    }

                    else -> {
                        uiState.notifications.add(it.notification())
                    }
                }
            },
            onTerminate = { uiState.appointmentPlugin.enable.stopLoading() },
        )
    }

    private fun onPluginEnabled() {
        uiState.appointmentPlugin.renderEnabled(true)
        if (closesWhenEnabled) {
            uiState.navigation.push(Back)
        }
    }

    private fun BusinessPluginListState.setup() = apply {
        appBar.size = TopBarSize.SMALL
        appBar.title = BusinessRes.strings.business_plugins_title.desc()
        appBar.onBackClick = weakVMClosure { it.uiState.navigation.push(Back) }
        with(appointmentPlugin) {
            title = BusinessRes.strings.business_plugins_booking_title.desc()
            features.replace(bookingFeatures())
            whatsIncluded = BusinessRes.strings.business_plugins_whats_included.desc()
            subtitle = BusinessRes.strings.business_plugins_booking_subtitle_off.desc()
            enable.text = DesignSystem.strings.action_enable.desc()
            enable.onClick = weakVMClosure { it.enableAppointmentsPlugin() }
        }
    }
}

private fun bookingFeatures(): List<PluginFeature> {
    val strings = BusinessRes.strings
    return listOf(
        PluginFeature(
            ImageDesc.link,
            strings.business_plugins_feature_link_title.desc(),
            strings.business_plugins_feature_link_description.desc(),
        ),
        PluginFeature(
            ImageDesc.notifications,
            strings.business_plugins_feature_reminders_title.desc(),
            strings.business_plugins_feature_reminders_description.desc(),
        ),
        PluginFeature(
            ImageDesc.schedule,
            strings.business_plugins_feature_free_times_title.desc(),
            strings.business_plugins_feature_free_times_description.desc(),
        ),
        PluginFeature(
            ImageDesc.people,
            strings.business_plugins_feature_choice_title.desc(),
            strings.business_plugins_feature_choice_description.desc(),
        ),
        PluginFeature(
            ImageDesc.checkCircle,
            strings.business_plugins_feature_approval_title.desc(),
            strings.business_plugins_feature_approval_description.desc(),
        ),
        PluginFeature(
            ImageDesc.smartphone,
            strings.business_plugins_feature_alerts_title.desc(),
            strings.business_plugins_feature_alerts_description.desc(),
        ),
        PluginFeature(
            ImageDesc.calendar,
            strings.business_plugins_feature_schedule_title.desc(),
            strings.business_plugins_feature_schedule_description.desc(),
        ),
        PluginFeature(
            ImageDesc.history,
            strings.business_plugins_feature_history_title.desc(),
            strings.business_plugins_feature_history_description.desc(),
        ),
    )
}
