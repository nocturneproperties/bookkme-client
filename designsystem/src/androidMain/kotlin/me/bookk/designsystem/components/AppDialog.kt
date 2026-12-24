package me.bookk.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import dev.icerock.moko.resources.desc.desc
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.core.presentation.error.ActionType
import me.bookk.core.presentation.error.ButtonDescriptor
import me.bookk.designsystem.theme.AppTheme
import me.bookk.designsystem.theme.color.LocalColors
import me.bookk.designsystem.uistate.AndroidButtonState

private val DIALOG_MIN_WIDTH = 280.dp
private val DIALOG_MAX_WIDTH = 560.dp
private const val MAX_BUTTONS_IN_ROW = 2

@Composable
fun AppDialog(
    title: String? = null,
    subtitle: String? = null,
    content: (@Composable () -> Unit)? = null,
    buttonDescriptors: List<ButtonDescriptor>,
    onDismiss: () -> Unit,
) {
    AppDialogScreenContainer(onDismiss) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            title?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.headlineSmall,
                    color = LocalColors.current.primaryText,
                )
            }
            subtitle?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = LocalColors.current.secondaryText,
                )
            }
            content?.invoke()
            DialogButtons(buttonDescriptors, onDismiss)
        }
    }
}

@Composable
private fun DialogButtons(descriptors: List<ButtonDescriptor>, onDismiss: () -> Unit) {
    if (descriptors.size > MAX_BUTTONS_IN_ROW) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalAlignment = Alignment.End,
        ) {
            descriptors.forEach { DialogButton(it, onDismiss) }
        }
    } else {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            descriptors.forEach { DialogButton(it, onDismiss) }
        }
    }
}

@Composable
private fun DialogButton(descriptor: ButtonDescriptor, onDismiss: () -> Unit) {
    StateTextButton(
        onClick = {
            descriptor.onClick.invoke()
            onDismiss()
        },
        state = AndroidButtonState(text = descriptor.text),
        textStyle = MaterialTheme.typography.labelLarge,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = when (descriptor.actionType) {
                ActionType.POSITIVE -> LocalColors.current.actionText
                ActionType.NEGATIVE -> LocalColors.current.error
                ActionType.CANCEL -> LocalColors.current.actionText
                ActionType.CONFIRM -> LocalColors.current.actionText
            },
        ),
    )
}

@Composable
fun AppDialogScreenContainer(onDismiss: () -> Unit, content: @Composable () -> Unit) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Card(
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(
                containerColor = LocalColors.current.elevated,
            ),
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .widthIn(min = DIALOG_MIN_WIDTH, max = DIALOG_MAX_WIDTH),
        ) {
            content()
        }
    }
}

@Preview
@Composable
private fun Preview() {
    AppTheme {
        AppDialog(
            title = "Title",
            subtitle = "Subtitle",
            buttonDescriptors = listOf(
                ButtonDescriptor(
                    text = DesignSystem.strings.action_cancel.desc(),
                    actionType = ActionType.NEGATIVE,
                ),
                ButtonDescriptor(
                    text = DesignSystem.strings.action_confirm.desc(),
                    actionType = ActionType.POSITIVE,
                ),
                ButtonDescriptor(
                    text = DesignSystem.strings.action_cancel.desc(),
                    actionType = ActionType.CANCEL,
                ),
            ),
            onDismiss = {},
        )
    }
}
