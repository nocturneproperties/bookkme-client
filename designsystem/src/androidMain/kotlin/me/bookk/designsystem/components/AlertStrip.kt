package me.bookk.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.icerock.moko.resources.compose.localized
import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.image.ImageDesc
import me.bookk.designsystem.painter
import me.bookk.designsystem.theme.color.LocalColors
import me.bookk.designsystem.uistate.ButtonState

@Composable
fun AlertStrip(
    text: StringDesc,
    action: ButtonState?,
    icon: ImageDesc?,
    modifier: Modifier = Modifier,
    tone: AlertStripTone = AlertStripTone.ERROR,
) {
    val colors = tone.colors()
    Column(
        modifier
            .fillMaxWidth()
            .background(LocalColors.current.background)
            .background(colors.tint),
    ) {
        HorizontalDivider(color = colors.line)
        Row(
            Modifier
                .heightIn(min = 44.dp)
                .padding(start = 16.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            icon?.let {
                Icon(
                    painter = it.painter(),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = colors.content,
                )
            }
            Text(
                text = text.localized(),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.labelMedium,
                color = colors.content,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            action?.let { AlertStripAction(it, colors.content) }
        }
    }
}

@Composable
private fun AlertStripAction(action: ButtonState, color: Color) {
    if (action.isLoading) {
        CircularProgressIndicator(
            modifier = Modifier
                .padding(horizontal = 14.dp)
                .size(16.dp),
            strokeWidth = 2.dp,
            color = color,
        )
    } else {
        TextButton(
            onClick = { action.onClick?.invoke() },
            enabled = action.isEnabled,
        ) {
            Text(
                text = action.text.localized(),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = color,
            )
        }
    }
}

enum class AlertStripTone {
    ERROR,
    WARNING,
}

private class AlertStripColors(
    val content: Color,
    val tint: Color,
    val line: Color,
)

@Composable
private fun AlertStripTone.colors(): AlertStripColors {
    val content = when (this) {
        AlertStripTone.ERROR -> LocalColors.current.error
        AlertStripTone.WARNING -> LocalColors.current.warning
    }
    return AlertStripColors(
        content = content,
        tint = content.copy(alpha = TINT_ALPHA),
        line = content.copy(alpha = LINE_ALPHA),
    )
}

private const val TINT_ALPHA = 0.12f
private const val LINE_ALPHA = 0.2f
