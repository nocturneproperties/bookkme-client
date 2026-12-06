package me.bookk.designsystem.uistate

import dev.icerock.moko.resources.desc.StringDesc

interface QuantitySelectPickerState<T : PickerPresentation> :
    ViewState,
    PickerOptionsState<T> {

    var pickerTitle: StringDesc
    var pickerType: SingleSelectFieldState.PickerType
    var placeholder: StringDesc?
    val selectedItems: List<PickedItem<T>>
    val isFirstPickHappened: Boolean

    var onItemsPicked: (List<T>) -> Unit
    var onItemsRemoveRequested: (List<T>) -> Unit
    var onQuantityIncreaseRequested: (T) -> Unit
    var onQuantityDecreaseRequested: (T) -> Unit
    var addItemText: StringDesc
    var isEditable: Boolean
    var isQuantityEditable: Boolean

    fun createPickedItem(item: T, quantity: Int): PickedItem<T>
    fun replaceSelected(selected: List<PickedItem<T>>)
}
