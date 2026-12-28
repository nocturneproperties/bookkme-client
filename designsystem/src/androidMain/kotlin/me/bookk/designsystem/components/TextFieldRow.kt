package me.bookk.designsystem.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import dev.icerock.moko.resources.compose.localized
import dev.icerock.moko.resources.desc.desc
import me.bookk.designsystem.theme.AppTheme
import me.bookk.designsystem.theme.typography.secondary
import me.bookk.designsystem.uistate.AndroidTextFieldState
import me.bookk.designsystem.uistate.TextFieldState

@Composable
fun TextFieldRow(state: TextFieldState, modifier: Modifier = Modifier) {
    val focusRequester = remember { FocusRequester() }
    ValueRow(
        label = state.label,
        hint = state.supportingTextRes,
        modifier = modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            enabled = state.enabled,
            onClick = { focusRequester.requestFocus() },
        ),
    ) {
        FlatTextField(
            state = state,
            onValueChange = { state.onTextChanged?.invoke(it) },
            modifier = Modifier.weight(1f),
            textStyle = MaterialTheme.typography.bodyLarge.copy(textAlign = TextAlign.End),
            singleLine = true,
            focusRequester = focusRequester,
        )
        state.suffix?.let {
            Text(
                text = it.localized(),
                style = MaterialTheme.typography.bodyLarge.secondary(),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewTextFieldRow() {
    AppTheme {
        TextFieldRow(
            AndroidTextFieldState(
                label = "Buffer".desc(),
                text = "10",
                suffix = "min".desc(),
                supportingTextRes = "Minimal break between appointments".desc(),
            ),
        )
    }
}
