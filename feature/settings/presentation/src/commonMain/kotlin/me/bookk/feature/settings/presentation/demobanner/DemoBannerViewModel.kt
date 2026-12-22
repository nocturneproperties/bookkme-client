package me.bookk.feature.settings.presentation.demobanner

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.desc.image.ImageDesc
import dev.icerock.moko.resources.format
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import me.bookk.android.feature.settings.resources.SettingsRes
import me.bookk.core.coroutine.DispatcherProvider
import me.bookk.core.presentation.ViewModel
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.memory.weakVMClosure
import me.bookk.designsystem.resources.icon.schedule
import me.bookk.feature.settings.domain.api.ObserveDemoAccount
import me.bookk.feature.settings.presentation.SettingsStateFactory
import me.bookk.feature.settings.presentation.demo.daysLeft
import kotlin.time.Clock

class DemoBannerViewModel(
    private val observeDemoAccount: ObserveDemoAccount,
    private val clock: Clock,
    settingsStateFactory: SettingsStateFactory,
    vmArgs: VmArgs,
) : ViewModel(vmArgs) {

    val uiState: DemoBannerState = settingsStateFactory.createDemoBannerState().setup()
    private val resumedAt = MutableStateFlow(clock.now())

    init {
        observeDemo()
    }

    fun onAppResumed() {
        resumedAt.value = clock.now()
    }

    private fun DemoBannerState.setup() = apply {
        isVisible = false
        icon = ImageDesc.schedule
        keepButton.text = SettingsRes.strings.settings_demo_banner_keep.desc()
        keepButton.onClick = weakVMClosure {
            it.uiState.navigation.push(DemoBannerDestinations.KeepDemo)
        }
    }

    private fun observeDemo() {
        observeDemoAccount()
            .combine(resumedAt) { demo, now -> demo?.daysLeft(now) }
            .flowOn(DispatcherProvider.io)
            .safeOnEach { renderDaysLeft(it) }
            .observe()
    }

    private fun renderDaysLeft(daysLeft: Int?) {
        uiState.isVisible = daysLeft != null && daysLeft <= LAST_DAYS
        daysLeft?.let { uiState.message = message(it) }
    }

    private fun message(daysLeft: Int): StringDesc {
        return if (daysLeft == 0) {
            SettingsRes.strings.settings_demo_banner_today.desc()
        } else {
            SettingsRes.plurals.settings_demo_banner.format(daysLeft, daysLeft)
        }
    }

    private companion object {
        const val LAST_DAYS = 3
    }
}
