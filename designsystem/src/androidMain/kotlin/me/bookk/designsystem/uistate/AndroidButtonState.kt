package me.bookk.designsystem.uistate

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.desc.image.ImageDesc

@Immutable
class AndroidButtonState(
    text: StringDesc = "".desc(),
    isLoading: Boolean = false,
    isEnabled: Boolean = true,
    isVisible: Boolean = true,
    onClick: (() -> Unit)? = null,
    icon: ImageDesc? = null,
    endIcon: ImageDesc? = null,
) : AndroidViewState(isVisible),
    ButtonState {
    override var icon: ImageDesc? by mutableStateOf(icon)
    override var endIcon: ImageDesc? by mutableStateOf(endIcon)
    override var text: StringDesc by mutableStateOf(text)
    override var isLoading: Boolean by mutableStateOf(isLoading)
    override var isEnabled: Boolean by mutableStateOf(isEnabled)
    override var onClick: (() -> Unit)? by mutableStateOf(onClick)
}
