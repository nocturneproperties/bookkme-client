package me.bookk.designsystem.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import me.bookk.designsystem.uistate.MultiSelectFilterState
import me.bookk.designsystem.uistate.PickerPresentation
import me.bookk.designsystem.uistate.SingleSelectFilterState

@Composable
fun <T : PickerPresentation> SingleSelectFilter(
    state: SingleSelectFilterState<T>,
    modifier: Modifier = Modifier,
) {
    FilterChip(state.chip, modifier)
    if (state.isPickerVisible) {
        PickerBottomSheet(
            state = state.picker,
            onItemPicked = { state.picker.onItemPicked(it) },
            dismissAction = { state.isPickerVisible = false },
        )
    }
}

@Composable
fun <T : PickerPresentation> MultiSelectFilter(
    state: MultiSelectFilterState<T>,
    modifier: Modifier = Modifier,
) {
    FilterChip(state.chip, modifier)
    if (state.isPickerVisible) {
        MultiSelectPickerSheet(state.picker) { state.isPickerVisible = false }
    }
}
