package me.bookk.feature.business.presentation.screen.plugins

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import me.bookk.designsystem.uistate.AndroidAppBarState
import me.bookk.designsystem.uistate.AndroidNavigationState
import me.bookk.designsystem.uistate.AndroidNotificationState
import me.bookk.designsystem.uistate.AppBarState
import me.bookk.designsystem.uistate.NavigationState
import me.bookk.designsystem.uistate.PresentationNotificationState
import me.bookk.designsystem.uistate.simple.BannerErrorState

internal class AndroidBusinessPluginListState : BusinessPluginListState {
    override val appBar: AppBarState = AndroidAppBarState()
    override val appointmentPlugin: BusinessPluginState = AndroidBusinessPluginState()

    override val notifications: PresentationNotificationState = AndroidNotificationState()

    override var bannerError: BannerErrorState? by mutableStateOf(null)
    override val navigation: NavigationState<BusinessPluginsDestinations> = AndroidNavigationState()
}
