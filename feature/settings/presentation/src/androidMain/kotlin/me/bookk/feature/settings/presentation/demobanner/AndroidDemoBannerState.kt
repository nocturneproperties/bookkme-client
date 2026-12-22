package me.bookk.feature.settings.presentation.demobanner

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.desc.image.ImageDesc
import me.bookk.designsystem.uistate.AndroidButtonState
import me.bookk.designsystem.uistate.AndroidNavigationState

internal class AndroidDemoBannerState : DemoBannerState {
    override var isVisible: Boolean by mutableStateOf(false)
    override var icon: ImageDesc? by mutableStateOf(null)
    override var message: StringDesc by mutableStateOf("".desc())
    override val keepButton = AndroidButtonState()
    override val navigation = AndroidNavigationState<DemoBannerDestinations>()
}
