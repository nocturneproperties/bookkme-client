package me.bookk.feature.appointments.presentation.screen.request.edit

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.outlined.EventBusy
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.icerock.moko.resources.compose.localized
import me.bookk.designsystem.theme.color.LocalColors
import me.bookk.designsystem.theme.typography.primary
import me.bookk.designsystem.theme.typography.secondary

private const val TINT_ALPHA = 0.12f

@Composable
internal fun BlockedTimeNotice(
    notice: BlockedTimeNoticePresentation,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(LocalColors.current.error.copy(alpha = TINT_ALPHA))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        NoticeReason(notice)
        BlockingAppointment(notice)
    }
}

@Composable
private fun NoticeReason(notice: BlockedTimeNoticePresentation) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Icon(
            imageVector = Icons.Outlined.EventBusy,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = LocalColors.current.error,
        )
        NoticeLines(
            title = notice.title.localized(),
            details = notice.hint.localized(),
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun BlockingAppointment(notice: BlockedTimeNoticePresentation) {
    val colors = LocalColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.small)
            .background(colors.elevated)
            .clickable(role = Role.Button, onClick = notice.onClick)
            .heightIn(min = 48.dp)
            .padding(start = 12.dp, top = 8.dp, end = 8.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NoticeLines(
            title = notice.appointment.localized(),
            details = notice.services,
            modifier = Modifier.weight(1f),
        )
        Icon(
            imageVector = Icons.Filled.ChevronRight,
            contentDescription = null,
            tint = colors.secondaryText,
        )
    }
}

@Composable
private fun NoticeLines(title: String, details: String, modifier: Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium.primary(),
            fontWeight = FontWeight.Medium,
        )
        Text(
            text = details,
            style = MaterialTheme.typography.bodySmall.secondary(),
        )
    }
}
