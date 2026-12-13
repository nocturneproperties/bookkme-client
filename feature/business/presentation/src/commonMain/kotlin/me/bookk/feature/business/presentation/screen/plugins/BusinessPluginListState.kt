package me.bookk.feature.business.presentation.screen.plugins

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.image.ImageDesc
import me.bookk.designsystem.uistate.AppBarState
import me.bookk.designsystem.uistate.ButtonState
import me.bookk.designsystem.uistate.ListState
import me.bookk.designsystem.uistate.NavigationState
import me.bookk.designsystem.uistate.PresentationNotificationState
import me.bookk.designsystem.uistate.simple.BannerErrorState

interface BusinessPluginListState {
    val appBar: AppBarState

    val appointmentPlugin: BusinessPluginState

    val notifications: PresentationNotificationState

    var bannerError: BannerErrorState?
    val navigation: NavigationState<BusinessPluginsDestinations>
}

interface BusinessPluginState {
    var title: StringDesc
    var subtitle: StringDesc
    var isEnabled: Boolean
    var canEnable: Boolean
    var isExpanded: Boolean
    val features: ListState<PluginFeature>
    var whatsIncluded: StringDesc
    var onClick: (() -> Unit)?
    var isEnableSectionVisible: Boolean
    var permissionHint: StringDesc?
    val enable: ButtonState
}

data class PluginFeature(
    val icon: ImageDesc,
    val title: StringDesc,
    val summary: StringDesc,
)
