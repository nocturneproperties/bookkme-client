package me.bookk.designsystem.uistate

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

open class AndroidSingleSelectFilterState<T : PickerPresentation> : SingleSelectFilterState<T> {
    override val chip: FilterChipState = AndroidFilterChipState()
    override val picker: SingleSelectFieldState<T> = AndroidSingleSelectFieldState()
    override var isPickerVisible: Boolean by mutableStateOf(false)
}

class AndroidMultiSelectFilterState<T : PickerPresentation> : MultiSelectFilterState<T> {
    override val chip: FilterChipState = AndroidFilterChipState()
    override val picker: MultiSelectPickerState<T> = AndroidMultiSelectPickerState()
    override var isPickerVisible: Boolean by mutableStateOf(false)
}
