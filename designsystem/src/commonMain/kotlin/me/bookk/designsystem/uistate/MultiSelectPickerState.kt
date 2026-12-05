package me.bookk.designsystem.uistate

import dev.icerock.moko.resources.desc.StringDesc

interface MultiSelectPickerState<T : PickerPresentation> :
    PickerOptionsState<T>,
    PickerSelectionState<T> {
    var pickerTitle: StringDesc
    var onItemToggled: (T) -> Unit
    val applyButton: ButtonState
    val resetButton: ButtonState
    var isPickerVisible: Boolean
}

fun <T : PickerPresentation> MultiSelectPickerState<T>.toggle(item: T) {
    if (item in selectedItems) {
        replaceSelected(selectedItems - item)
    } else {
        replaceSelected(selectedItems + item)
    }
}
