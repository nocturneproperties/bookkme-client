package me.bookk.designsystem.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchColors
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.icerock.moko.resources.compose.localized
import dev.icerock.moko.resources.desc.desc
import me.bookk.designsystem.color
import me.bookk.designsystem.html
import me.bookk.designsystem.theme.color.LocalColors
import me.bookk.designsystem.theme.typography.primary
import me.bookk.designsystem.uistate.AndroidBooleanState
import me.bookk.designsystem.uistate.BooleanState

@Composable
fun StateSwitch(state: BooleanState, modifier: Modifier = Modifier) {
    SwitchRow(
        state = state,
        modifier = modifier
            .clip(MaterialTheme.shapes.large)
            .background(LocalColors.current.elevated),
    )
}

@Composable
internal fun SwitchRow(state: BooleanState, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable(enabled = state.isEnabled) {
                state.onCheckedChange?.invoke(!state.isChecked)
            }
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        val text = state.text.html()
        if (text.isNotBlank()) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.titleMedium.primary(),
                )
                AnimatedVisibility(state.supportingTextRes != null) {
                    Text(
                        text = state.supportingTextRes?.localized().orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = state.validationState.color,
                    )
                }
            }
        }
        Switch(
            checked = state.isChecked,
            enabled = state.isEnabled,
            colors = SwitchDefaults.colors(
                checkedTrackColor = LocalColors.current.actionText,
                checkedThumbColor = Color.White,
                uncheckedThumbColor = Color.White,
            ).animated(checked = state.isChecked, enabled = state.isEnabled),
            onCheckedChange = { state.onCheckedChange?.invoke(it) },
        )
    }
}

@Composable
private fun SwitchColors.animated(checked: Boolean, enabled: Boolean): SwitchColors {
    val thumb by animateColorAsState(
        pick(
            checked = checked,
            enabled = enabled,
            checkedColor = checkedThumbColor,
            disabledCheckedColor = disabledCheckedThumbColor,
            uncheckedColor = uncheckedThumbColor,
            disabledUncheckedColor = disabledUncheckedThumbColor,
        ),
    )
    val track by animateColorAsState(
        pick(
            checked = checked,
            enabled = enabled,
            checkedColor = checkedTrackColor,
            disabledCheckedColor = disabledCheckedTrackColor,
            uncheckedColor = uncheckedTrackColor,
            disabledUncheckedColor = disabledUncheckedTrackColor,
        ),
    )
    val border by animateColorAsState(
        pick(
            checked = checked,
            enabled = enabled,
            checkedColor = checkedBorderColor,
            disabledCheckedColor = disabledCheckedBorderColor,
            uncheckedColor = uncheckedBorderColor,
            disabledUncheckedColor = disabledUncheckedBorderColor,
        ),
    )
    return copy(
        checkedThumbColor = thumb,
        checkedTrackColor = track,
        checkedBorderColor = border,
        uncheckedThumbColor = thumb,
        uncheckedTrackColor = track,
        uncheckedBorderColor = border,
        disabledCheckedThumbColor = thumb,
        disabledCheckedTrackColor = track,
        disabledCheckedBorderColor = border,
        disabledUncheckedThumbColor = thumb,
        disabledUncheckedTrackColor = track,
        disabledUncheckedBorderColor = border,
    )
}

private fun pick(
    checked: Boolean,
    enabled: Boolean,
    checkedColor: Color,
    disabledCheckedColor: Color,
    uncheckedColor: Color,
    disabledUncheckedColor: Color,
): Color {
    return when {
        checked && enabled -> checkedColor
        checked -> disabledCheckedColor
        enabled -> uncheckedColor
        else -> disabledUncheckedColor
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewSwitchButton() {
    StateSwitch(
        state = AndroidBooleanState(
            text = "Example text".desc(),
            isChecked = true,
        ).apply {
            supportingTextRes = "Supporting text".desc()
        },
    )
}
