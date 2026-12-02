package me.bookk.designsystem.uistate

interface PickerOptionsState<T : PickerPresentation> {
    val options: List<T>

    fun replaceOptions(options: List<T>)
}

interface PickerSelectionState<T : PickerPresentation> {
    val selectedItems: List<T>

    fun replaceSelected(items: List<T>)
}
