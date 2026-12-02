package me.bookk.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.icerock.moko.resources.compose.localized
import dev.icerock.moko.resources.desc.desc
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.designsystem.theme.AppTheme
import me.bookk.designsystem.theme.color.LocalColors
import me.bookk.designsystem.uistate.AndroidFilterChipState
import me.bookk.designsystem.uistate.FilterChipState

private const val ACTIVE_BACKGROUND_ALPHA = 0.15f

@Composable
fun FilterChipRow(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp),
    content: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier = modifier
            .horizontalScroll(rememberScrollState())
            .padding(contentPadding),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

@Composable
fun FilterChip(state: FilterChipState, modifier: Modifier = Modifier) {
    if (state.isVisible) {
        val colors = LocalColors.current
        val contentColor = if (state.isApplied) colors.actionText else colors.primaryText
        Surface(
            modifier = modifier
                .heightIn(min = 32.dp)
                .clip(CircleShape)
                .clickable(enabled = state.onClick != null) { state.onClick?.invoke() },
            shape = CircleShape,
            color = if (state.isApplied) {
                colors.actionText.copy(alpha = ACTIVE_BACKGROUND_ALPHA)
            } else {
                colors.elevated
            },
            border = if (state.isApplied) null else BorderStroke(1.dp, colors.divider),
            contentColor = contentColor,
        ) {
            Row(
                modifier = Modifier.padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = state.text.localized(),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (state.isApplied) FontWeight.SemiBold else FontWeight.Normal,
                    maxLines = 1,
                )
                FilterChipTrailingIcon(
                    state,
                    if (state.isApplied) contentColor else colors.secondaryText,
                )
            }
        }
    }
}

@Composable
private fun FilterChipTrailingIcon(state: FilterChipState, tint: Color) {
    val onClear = state.onClear
    if (state.isApplied && onClear != null) {
        Icon(
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape)
                .clickable(onClick = onClear),
            imageVector = Icons.Filled.Close,
            contentDescription = DesignSystem.strings.action_clear_filter.desc().localized(),
            tint = tint,
        )
    } else {
        Icon(
            modifier = Modifier.size(20.dp),
            imageVector = Icons.Filled.ArrowDropDown,
            contentDescription = null,
            tint = tint,
        )
    }
}

@Preview
@Composable
private fun FilterChipPreview() {
    AppTheme {
        FilterChipRow {
            FilterChip(AndroidFilterChipState("Status".desc()))
            FilterChip(
                AndroidFilterChipState("Completed +1".desc(), isApplied = true).apply {
                    onClear = {}
                },
            )
        }
    }
}
