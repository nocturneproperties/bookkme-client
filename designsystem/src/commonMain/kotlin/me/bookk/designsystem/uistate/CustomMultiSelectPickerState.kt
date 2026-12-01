package me.bookk.designsystem.uistate

import dev.icerock.moko.resources.desc.StringDesc

interface CustomMultiSelectPickerState<T : PickerPresentation> : ViewState {
    var pickerTitle: StringDesc
    var placeholder: StringDesc?
    val selectedItems: List<T>
    var onItemsPicked: (List<T>) -> Unit
    var onItemsRemoveRequested: (List<T>) -> Unit
    var addItemButton: ButtonState
    var isEditable: Boolean
    var isPickerVisible: Boolean

    fun replaceSelected(items: List<T>)
}
