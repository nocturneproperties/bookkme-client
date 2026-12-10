package me.bookk.feature.analytics.presentation.screen.period

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.icerock.moko.resources.compose.localized
import me.bookk.designsystem.components.DateRangePicker
import me.bookk.designsystem.painter
import me.bookk.designsystem.theme.color.LocalColors
import me.bookk.designsystem.theme.typography.primary
import me.bookk.designsystem.theme.typography.secondary
import me.bookk.designsystem.uistate.ButtonState
import me.bookk.designsystem.uistate.RadioButtonState

@Composable
internal fun AnalyticsPeriodBar(state: AnalyticsPeriodState, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .shadow(elevation = 8.dp, shape = CircleShape)
            .clip(CircleShape)
            .background(LocalColors.current.elevated)
            .padding(horizontal = 4.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StepButton(state.previous)
        PeriodMenu(state)
        StepButton(state.next)
    }
    DateRangePicker(state = state.customRange)
}

@Composable
private fun PeriodMenu(state: AnalyticsPeriodState) {
    var isMenuVisible by remember { mutableStateOf(false) }
    Box {
        PeriodTitle(state = state, onClick = { isMenuVisible = true })
        DropdownMenu(
            expanded = isMenuVisible,
            containerColor = LocalColors.current.elevated,
            onDismissRequest = { isMenuVisible = false },
        ) {
            listOf(state.week, state.month, state.custom).forEach { option ->
                PeriodOption(option = option, onPicked = { isMenuVisible = false })
            }
        }
    }
}

@Composable
private fun PeriodTitle(state: AnalyticsPeriodState, onClick: () -> Unit) {
    val label = state.label.localized()
    val title = state.title.localized()
    val kind = state.kind.localized()
    val titleStyle = MaterialTheme.typography.titleSmall.primary().copy(
        fontWeight = FontWeight.SemiBold,
    )
    val kindStyle = MaterialTheme.typography.labelMedium.secondary()
    val width by animateDpAsState(
        targetValue = textWidth(listOf(title to titleStyle, kind to kindStyle))
            .coerceAtLeast(MIN_TITLE_WIDTH),
    )
    Column(
        modifier = Modifier
            .width(width + TITLE_PADDING * 2)
            .defaultMinSize(minHeight = 48.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .semantics {
                contentDescription = label
                stateDescription = "$title, $kind"
            }
            .padding(horizontal = TITLE_PADDING, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            modifier = Modifier.wrapContentWidth(unbounded = true),
            text = title,
            style = titleStyle,
            maxLines = 1,
        )
        Text(
            modifier = Modifier.wrapContentWidth(unbounded = true),
            text = kind,
            style = kindStyle,
            maxLines = 1,
        )
    }
}

@Composable
private fun textWidth(lines: List<Pair<String, TextStyle>>): Dp {
    val measurer = rememberTextMeasurer()
    val widest = lines.maxOf { (text, style) ->
        measurer.measure(text, style, maxLines = 1).size.width
    }
    return with(LocalDensity.current) { widest.toDp() }
}

@Composable
private fun PeriodOption(option: RadioButtonState, onPicked: () -> Unit) {
    DropdownMenuItem(
        text = { Text(option.text.localized()) },
        trailingIcon = {
            if (option.isSelected) {
                Icon(Icons.Filled.Check, contentDescription = null)
            }
        },
        enabled = option.isEnabled,
        onClick = {
            onPicked()
            option.onClick?.invoke()
        },
    )
}

@Composable
private fun StepButton(state: ButtonState) {
    val colors = LocalColors.current
    IconButton(
        onClick = { state.onClick?.invoke() },
        enabled = state.isEnabled,
        colors = IconButtonDefaults.iconButtonColors(
            contentColor = colors.actionText,
            disabledContentColor = colors.secondaryText.copy(alpha = 0.4f),
        ),
    ) {
        state.icon?.let {
            Icon(painter = it.painter(), contentDescription = state.text.localized())
        }
    }
}

private val MIN_TITLE_WIDTH = 116.dp
private val TITLE_PADDING = 12.dp
