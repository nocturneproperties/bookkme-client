package me.bookk.designsystem.uistate

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc

class AndroidMultiSelectPickerState<T : PickerPresentation> : MultiSelectPickerState<T> {
    override var pickerTitle: StringDesc by mutableStateOf("".desc())
    override val options = mutableStateListOf<T>()
    override val selectedItems = mutableStateListOf<T>()
    override var onItemToggled: (T) -> Unit = {}
    override val applyButton: ButtonState = AndroidButtonState()
    override val resetButton: ButtonState = AndroidButtonState()
    override var isPickerVisible: Boolean by mutableStateOf(false)

    override fun replaceOptions(options: List<T>) {
        this.options.clear()
        this.options.addAll(options)
    }

    override fun replaceSelected(items: List<T>) {
        selectedItems.clear()
        selectedItems.addAll(items)
    }
}
