package me.bookk.feature.business.presentation.screen.plugins

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import me.bookk.designsystem.uistate.AndroidButtonState
import me.bookk.designsystem.uistate.AndroidListState
import me.bookk.designsystem.uistate.ButtonState
import me.bookk.designsystem.uistate.ListState

internal class AndroidBusinessPluginState : BusinessPluginState {

    override var title: StringDesc by mutableStateOf("".desc())
    override var subtitle: StringDesc by mutableStateOf("".desc())
    override var isEnabled: Boolean by mutableStateOf(false)
    override var canEnable: Boolean by mutableStateOf(false)
    override var isExpanded: Boolean by mutableStateOf(false)
    override val features: ListState<PluginFeature> = AndroidListState()
    override var whatsIncluded: StringDesc by mutableStateOf("".desc())
    override var onClick: (() -> Unit)? by mutableStateOf(null)
    override var isEnableSectionVisible: Boolean by mutableStateOf(false)
    override var permissionHint: StringDesc? by mutableStateOf(null)
    override val enable: ButtonState = AndroidButtonState()
}
