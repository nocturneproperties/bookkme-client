package me.bookk.designsystem.uistate

import dev.icerock.moko.resources.desc.StringDesc
import me.bookk.core.UsedInSwift

/**
 * Child class should be data class. Not using data class can cause inconsistencies when
 * selectedItem instance is the same by property values but the instance is not the same as in
 * options list
 */
abstract class PickerPresentation {
    abstract val pickerItemId: String
    abstract val displayName: StringDesc
    open val subtitle: StringDesc? = null
    open val displayIconUrl: String? = null
    open val group: PickerGroup? = null

    abstract override fun hashCode(): Int

    abstract override fun equals(other: Any?): Boolean
}

data class PickerGroup(
    val id: String,
    val name: StringDesc,
)

@UsedInSwift
data class MinimalPickerPresentation(
    override val pickerItemId: String,
    override val displayName: StringDesc,
) : PickerPresentation()

@UsedInSwift
data class SimplePickerPresentation<T>(
    override val pickerItemId: String,
    override val displayName: StringDesc,
    val domain: T,
    override val subtitle: StringDesc? = null,
) : PickerPresentation()

interface SingleSelectFieldState<T : PickerPresentation> :
    ViewState,
    PickerOptionsState<T> {
    val textField: TextFieldState
    var pickerType: PickerType
    var pickerTitle: StringDesc
    var selectedItem: T?
    var requiresConfirmation: Boolean
    var isPickerVisible: Boolean
    var onItemPicked: (T?) -> Unit

    enum class PickerType {
        BOTTOM_SHEET,
        SCREEN,
    }
}
