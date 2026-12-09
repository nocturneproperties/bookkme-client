package me.bookk.designsystem.uistate

interface PickedItem<T : PickerPresentation> {
    val item: T
    var quantity: Int
}

class PickedGroup<T : PickerPresentation>(
    val group: PickerGroup?,
    val items: List<PickedItem<T>>,
)

fun <T : PickerPresentation> QuantitySelectPickerState<T>.pickedGroups(): List<PickedGroup<T>> {
    return selectedItems
        .groupBy { it.item.group?.id }
        .map { (_, items) -> PickedGroup(items.first().item.group, items) }
}

fun <T : PickerPresentation> QuantitySelectPickerState<T>.quantityOf(item: T): Int {
    return pickedItemOf(item)?.quantity ?: 0
}

fun <T : PickerPresentation> QuantitySelectPickerState<T>.selectedUnits(): List<T> {
    return selectedItems.flatMap { picked -> List(picked.quantity) { picked.item } }
}

fun <T : PickerPresentation> QuantitySelectPickerState<T>.increaseQuantity(item: T) {
    val picked = pickedItemOf(item)
    if (picked == null) {
        replaceSelected(selectedItems + createPickedItem(item, 1))
    } else {
        picked.quantity += 1
    }
}

fun <T : PickerPresentation> QuantitySelectPickerState<T>.decreaseQuantity(item: T) {
    val picked = pickedItemOf(item) ?: return
    if (picked.quantity > 1) {
        picked.quantity -= 1
    } else {
        replaceSelected(selectedItems - picked)
    }
}

fun <T : PickerPresentation> QuantitySelectPickerState<T>.pick(items: List<T>) {
    val added = items
        .distinctBy { it.pickerItemId }
        .filter { quantityOf(it) == 0 }
        .map { createPickedItem(it, 1) }
    replaceSelected(selectedItems + added)
}

fun <T : PickerPresentation> QuantitySelectPickerState<T>.unpick(items: List<T>) {
    val removedIds = items.map { it.pickerItemId }.toSet()
    replaceSelected(selectedItems.filterNot { it.item.pickerItemId in removedIds })
}

fun <T : PickerPresentation> QuantitySelectPickerState<T>.keepPicked(items: List<T>) {
    val keptIds = items.map { it.pickerItemId }.toSet()
    val kept = selectedItems.filter { it.item.pickerItemId in keptIds }
    val keptPickedIds = kept.map { it.item.pickerItemId }.toSet()
    val added = items
        .distinctBy { it.pickerItemId }
        .filterNot { it.pickerItemId in keptPickedIds }
        .map { createPickedItem(it, 1) }
    replaceSelected(kept + added)
}

fun <T : PickerPresentation> QuantitySelectPickerState<T>.replacePicked(items: List<T>) {
    replaceSelected(items.map { createPickedItem(it, 1) })
}

private fun <T : PickerPresentation> QuantitySelectPickerState<T>.pickedItemOf(
    item: T,
): PickedItem<T>? {
    return selectedItems.firstOrNull { it.item.pickerItemId == item.pickerItemId }
}
