package me.bookk.designsystem.components

import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import dev.icerock.moko.resources.desc.desc
import me.bookk.designsystem.theme.AppTheme
import me.bookk.designsystem.theme.color.LocalColors
import me.bookk.designsystem.theme.typography.secondary
import me.bookk.designsystem.uistate.AndroidSingleSelectFieldState
import me.bookk.designsystem.uistate.MinimalPickerPresentation
import me.bookk.designsystem.uistate.PickerPresentation
import me.bookk.designsystem.uistate.SingleSelectFieldState

@Composable
fun <T : PickerPresentation> SingleSelectRow(
    state: SingleSelectFieldState<T>,
    modifier: Modifier = Modifier,
) {
    ValueRow(
        label = state.textField.label,
        hint = state.textField.supportingTextRes,
        modifier = modifier.clickable(
            enabled = state.textField.enabled && state.options.isNotEmpty(),
            onClick = { state.isPickerVisible = true },
        ),
    ) {
        Text(
            text = state.textField.text,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyLarge.secondary(),
            textAlign = TextAlign.End,
        )
        Icon(
            imageVector = Icons.Filled.ArrowDropDown,
            tint = LocalColors.current.secondaryText,
            contentDescription = null,
        )
    }
    PickerBottomSheet(state)
}

@Preview(showBackground = true)
@Composable
private fun PreviewSingleSelectRow() {
    AppTheme {
        SingleSelectRow(
            AndroidSingleSelectFieldState<MinimalPickerPresentation>().apply {
                textField.label = "Booking window".desc()
                textField.text = "Up to 2 months ahead"
                textField.supportingTextRes = "How far ahead clients can book online.".desc()
            },
        )
    }
}
