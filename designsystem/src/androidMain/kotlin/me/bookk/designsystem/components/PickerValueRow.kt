package me.bookk.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.icerock.moko.resources.compose.localized
import dev.icerock.moko.resources.desc.desc
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.designsystem.theme.AppTheme
import me.bookk.designsystem.theme.color.LocalColors
import me.bookk.designsystem.theme.typography.error
import me.bookk.designsystem.theme.typography.primary
import me.bookk.designsystem.theme.typography.secondary
import me.bookk.designsystem.uistate.AndroidDatePickerFieldState
import me.bookk.designsystem.uistate.DatePickerFieldState
import me.bookk.designsystem.uistate.TimePickerFieldState

@Composable
fun PickerValueRow(
    label: String,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
    value: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .padding(contentPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyLarge.primary(),
        )
        value()
    }
}

@Composable
fun DatePickerRow(state: DatePickerFieldState, modifier: Modifier = Modifier) {
    val error = state.textField.supportingTextRes
    Column(modifier) {
        PickerValueRow(label = state.textField.label.localized()) {
            DatePickerChip(state)
        }
        if (error != null) {
            Text(
                text = error.localized(),
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                style = MaterialTheme.typography.bodySmall.error(),
            )
        }
    }
}

@Composable
fun DatePickerChip(state: DatePickerFieldState) {
    val text = state.textField.text
    PickerChip(
        text = text.ifEmpty { DesignSystem.strings.common_select_date.desc().localized() },
        isPlaceholder = text.isEmpty(),
        isEnabled = state.textField.enabled,
        minWidth = 140.dp,
        onClick = { state.datePicker.isDatePickerVisible = true },
    )
    if (state.datePicker.isDatePickerVisible) {
        AppDatePicker(state.datePicker)
    }
}

@Composable
fun TimePickerChip(state: TimePickerFieldState) {
    val text = state.textField.text
    PickerChip(
        text = text.ifEmpty { state.textField.placeholder.localized() },
        isPlaceholder = text.isEmpty(),
        isEnabled = state.textField.enabled,
        minWidth = 68.dp,
        onClick = { state.timePicker.isTimePickerVisible = true },
    )
    if (state.timePicker.isTimePickerVisible) {
        AppTimePicker(state.timePicker)
    }
}

@Composable
private fun PickerChip(
    text: String,
    isPlaceholder: Boolean,
    isEnabled: Boolean,
    minWidth: Dp,
    onClick: () -> Unit,
) {
    val style = MaterialTheme.typography.bodyLarge
    Text(
        text = text,
        modifier = Modifier
            .clip(MaterialTheme.shapes.small)
            .background(LocalColors.current.background)
            .clickable(enabled = isEnabled, onClick = onClick)
            .widthIn(min = minWidth)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        style = if (isPlaceholder) style.secondary() else style.primary(),
        textAlign = TextAlign.Center,
        maxLines = 1,
    )
}

@Preview(showBackground = true)
@Composable
private fun DatePickerRowPreview() {
    AppTheme {
        AppCard {
            DatePickerRow(
                AndroidDatePickerFieldState().apply {
                    textField.label = "From".desc()
                    textField.text = "Thu, 24 Dec 2026"
                },
            )
        }
    }
}
