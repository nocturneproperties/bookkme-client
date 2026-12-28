package me.bookk.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import dev.icerock.moko.resources.compose.localized
import dev.icerock.moko.resources.desc.StringDesc
import me.bookk.designsystem.theme.color.LocalColors
import me.bookk.designsystem.theme.typography.primary
import me.bookk.designsystem.theme.typography.secondary

@Composable
fun RowGroup(
    rows: List<@Composable () -> Unit>,
    modifier: Modifier = Modifier,
    title: StringDesc? = null,
    footer: StringDesc? = null,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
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
        RowGroupCard(rows)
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

@Composable
private fun RowGroupCard(rows: List<@Composable () -> Unit>) {
    Column(
        modifier = Modifier
            .clip(MaterialTheme.shapes.large)
            .background(LocalColors.current.elevated),
    ) {
        rows.forEachIndexed { index, row ->
            if (index > 0) {
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = LocalColors.current.divider,
                )
            }
            row()
        }
    }
}

@Composable
internal fun ValueRow(
    label: StringDesc,
    hint: StringDesc?,
    modifier: Modifier = Modifier,
    value: @Composable RowScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = label.localized(),
                style = MaterialTheme.typography.titleMedium.primary(),
            )
            value()
        }
        if (hint != null) {
            Text(
                text = hint.localized(),
                style = MaterialTheme.typography.bodySmall.secondary(),
            )
        }
    }
}
