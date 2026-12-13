package me.bookk.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.icerock.moko.resources.compose.localized
import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import me.bookk.designsystem.theme.color.LocalColors
import me.bookk.designsystem.uistate.AndroidBooleanState
import me.bookk.designsystem.uistate.BooleanState

@Composable
fun SwitchGroup(
    switches: List<BooleanState>,
    modifier: Modifier = Modifier,
    title: StringDesc? = null,
    footer: StringDesc? = null,
) {
    Column(
        modifier = modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (title != null) {
            Text(
                modifier = Modifier.padding(horizontal = 16.dp),
                text = title.localized(),
                style = MaterialTheme.typography.titleMedium,
                color = LocalColors.current.header,
            )
        }
        Column(
            modifier = Modifier.background(
                color = LocalColors.current.elevated,
                shape = MaterialTheme.shapes.large,
            ),
        ) {
            switches.filter { it.isVisible }.forEachIndexed { index, state ->
                if (index > 0) {
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = LocalColors.current.divider,
                    )
                }
                SwitchRow(state)
            }
        }
        if (footer != null) {
            Text(
                modifier = Modifier.padding(horizontal = 16.dp),
                text = footer.localized(),
                style = MaterialTheme.typography.bodySmall,
                color = LocalColors.current.secondaryText,
            )
        }
    }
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
