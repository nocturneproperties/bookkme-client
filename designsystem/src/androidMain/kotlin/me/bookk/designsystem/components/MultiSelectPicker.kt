package me.bookk.designsystem.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.icerock.moko.resources.compose.localized
import me.bookk.designsystem.uistate.MultiSelectPickerState
import me.bookk.designsystem.uistate.PickerPresentation

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T : PickerPresentation> MultiSelectPickerSheet(state: MultiSelectPickerState<T>) {
    if (state.isPickerVisible) {
        MultiSelectPickerSheetContent(state)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun <T : PickerPresentation> MultiSelectPickerSheetContent(
    state: MultiSelectPickerState<T>,
) {
    DesignSystemBottomSheet(
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        title = state.pickerTitle.localized(),
        onDismiss = { state.isPickerVisible = false },
    ) {
        Column(Modifier.verticalScroll(rememberScrollState())) {
            SelectorSection(state.options) { _, option ->
                StandardSelectorItem(
                    item = option,
                    isSelected = option in state.selectedItems,
                    onClick = { state.onItemToggled(option) },
                    stringify = { it.displayName.localized() },
                )
            }
        }
        if (state.applyButton.isVisible) {
            ActionButton(state = state.applyButton, modifier = Modifier.fillMaxWidth())
        }
        if (state.resetButton.isVisible) {
            StateTextButton(state = state.resetButton, modifier = Modifier.fillMaxWidth())
        }
    }
}
