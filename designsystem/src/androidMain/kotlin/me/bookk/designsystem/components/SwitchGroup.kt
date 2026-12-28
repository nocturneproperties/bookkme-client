package me.bookk.designsystem.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import me.bookk.designsystem.uistate.AndroidBooleanState
import me.bookk.designsystem.uistate.BooleanState

@Composable
fun SwitchGroup(
    switches: List<BooleanState>,
    modifier: Modifier = Modifier,
    title: StringDesc? = null,
    footer: StringDesc? = null,
) {
    RowGroup(
        rows = switches.filter { it.isVisible }.map { state -> { SwitchRow(state) } },
        modifier = modifier,
        title = title,
        footer = footer,
    )
}

@Preview(showBackground = true)
@Composable
private fun PreviewSwitchGroup() {
    SwitchGroup(
        title = "Channels".desc(),
        footer = "Footer text".desc(),
        switches = listOf(
            AndroidBooleanState(text = "Email".desc(), isChecked = true),
            AndroidBooleanState(text = "Telegram".desc()).apply {
                supportingTextRes = "Connect the bot first".desc()
            },
        ),
    )
}
