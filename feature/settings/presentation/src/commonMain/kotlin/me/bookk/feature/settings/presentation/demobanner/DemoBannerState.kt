package me.bookk.feature.settings.presentation.demobanner

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.image.ImageDesc
import me.bookk.designsystem.uistate.ButtonState
import me.bookk.designsystem.uistate.NavigationState

interface DemoBannerState {
    var isVisible: Boolean
    var icon: ImageDesc?
    var message: StringDesc
    val keepButton: ButtonState
    val navigation: NavigationState<DemoBannerDestinations>
}
