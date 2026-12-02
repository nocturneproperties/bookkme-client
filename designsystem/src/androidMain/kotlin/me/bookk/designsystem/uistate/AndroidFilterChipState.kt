package me.bookk.designsystem.uistate

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc

@Immutable
class AndroidFilterChipState(
    text: StringDesc = "".desc(),
    isApplied: Boolean = false,
    isVisible: Boolean = true,
) : AndroidViewState(isVisible),
    FilterChipState {
    override var text: StringDesc by mutableStateOf(text)
    override var isApplied: Boolean by mutableStateOf(isApplied)
    override var onClick: (() -> Unit)? by mutableStateOf(null)
    override var onClear: (() -> Unit)? by mutableStateOf(null)
}
