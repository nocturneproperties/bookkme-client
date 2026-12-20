package me.bookk.designsystem.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.SheetState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import dev.icerock.moko.resources.compose.localized
import dev.icerock.moko.resources.desc.desc
import kotlinx.coroutines.launch
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.designsystem.theme.color.LocalColors
import me.bookk.designsystem.uistate.AndroidButtonState
import me.bookk.designsystem.uistate.ButtonState
import me.bookk.designsystem.uistate.DateRangePickerState

@Composable
fun DateRangePicker(state: DateRangePickerState) {
    if (state.isPickerVisible) {
        DateRangePickerSheet(state = state, onDismiss = { state.isPickerVisible = false })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateRangePickerSheet(
    state: DateRangePickerState,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    confirmButton: ButtonState =
        remember { AndroidButtonState(DesignSystem.strings.action_select.desc()) },
    onDismiss: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val dismiss: () -> Unit = {
        scope.launch {
            sheetState.hide()
            onDismiss()
        }
    }

    DesignSystemBottomSheet(
        sheetState = sheetState,
        title = state.title.localized(),
        onDismiss = dismiss,
        onClose = dismiss,
        action = {
            StateTextButton(
                state = confirmButton,
                onClick = {
                    scope.launch {
                        sheetState.hide()
                        state.onDateRangeSelected()
                        onDismiss()
                    }
                },
            )
        },
    ) {
        AppCard(Modifier.fillMaxWidth()) {
            Column {
                DatePickerRow(state.startDate)
                HorizontalDivider(color = LocalColors.current.divider)
                DatePickerRow(state.endDate)
            }
        }
    }
}
