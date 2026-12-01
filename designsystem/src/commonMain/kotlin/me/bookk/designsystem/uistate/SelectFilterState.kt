package me.bookk.designsystem.uistate

interface SingleSelectFilterState<T : PickerPresentation> {
    val chip: FilterChipState
    val picker: SingleSelectFieldState<T>
    var isPickerVisible: Boolean
}

interface MultiSelectFilterState<T : PickerPresentation> {
    val chip: FilterChipState
    val picker: MultiSelectPickerState<T>
    var isPickerVisible: Boolean
}
