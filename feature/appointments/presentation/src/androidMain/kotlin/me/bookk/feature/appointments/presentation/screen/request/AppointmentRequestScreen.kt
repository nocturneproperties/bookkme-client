package me.bookk.feature.appointments.presentation.screen.request

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.icerock.moko.resources.compose.localized
import dev.icerock.moko.resources.desc.desc
import me.bookk.android.feature.appointments.resources.AppointmentsRes
import me.bookk.designsystem.components.AppTopBar
import me.bookk.designsystem.components.InfoNote
import me.bookk.designsystem.components.List
import me.bookk.designsystem.components.PullToRefresh
import me.bookk.designsystem.resources.color.themed
import me.bookk.designsystem.theme.color.LocalColors
import me.bookk.designsystem.theme.typography.primary
import me.bookk.designsystem.theme.typography.secondary
import me.bookk.designsystem.uistate.ButtonState

@Composable
internal fun AppointmentRequestScreen(state: AppointmentRequestState) {
    Scaffold(
        modifier = Modifier
            .systemBarsPadding()
            .imePadding(),
        topBar = { AppTopBar(state = state.appBar) },
    ) { pv ->
        PullToRefresh(state.refresh, Modifier.padding(pv)) {
            List(
                state = state.requests,
                modifier = Modifier.fillMaxSize(),
                idProvider = { it.id },
                contentPadding = PaddingValues(16.dp),
            ) {
                RequestItem(it, Modifier.animateItem())
            }
        }
    }
}

@Composable
private fun RequestItem(item: AppointmentRequestItemState, modifier: Modifier) {
    Column(
        modifier
            .clip(cardShape(item.isFirst, item.isLast))
            .background(LocalColors.current.elevated)
            .clickable(onClick = item.onClick),
    ) {
        if (!item.isFirst) {
            HorizontalDivider(
                modifier = Modifier.padding(start = 16.dp),
                color = LocalColors.current.divider,
            )
        }
        RequestContent(item)
    }
}

@Composable
private fun cardShape(isFirst: Boolean, isLast: Boolean): Shape {
    val none = CornerSize(0.dp)
    val shape = MaterialTheme.shapes.large
    return shape.copy(
        topStart = if (isFirst) shape.topStart else none,
        topEnd = if (isFirst) shape.topEnd else none,
        bottomStart = if (isLast) shape.bottomStart else none,
        bottomEnd = if (isLast) shape.bottomEnd else none,
    )
}

@Composable
private fun RequestContent(item: AppointmentRequestItemState) {
    Column(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RequestDetails(item, Modifier.weight(1f))
            RequestActions(item)
        }
        item.note?.let { ClientNote(it) }
        item.blockedTime?.let { BlockedTimeBox(it) }
    }
}

@Composable
private fun RequestDetails(item: AppointmentRequestItemState, modifier: Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = item.clientName,
            style = MaterialTheme.typography.titleMedium.primary(),
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            text = item.schedule.localized(),
            style = MaterialTheme.typography.bodyMedium,
            color = item.scheduleColor.themed,
        )
        Text(
            text = item.total.localized(),
            style = MaterialTheme.typography.bodyMedium.secondary(),
        )
        Text(
            text = item.services,
            style = MaterialTheme.typography.bodyMedium.secondary(),
        )
    }
}

@Composable
private fun ClientNote(note: String) {
    InfoNote(
        text = note,
        title = AppointmentsRes.strings.appointments_details_client_note.desc().localized(),
        maxLines = 3,
    )
}

@Composable
private fun RequestActions(item: AppointmentRequestItemState) {
    val colors = LocalColors.current
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        RoundButton(
            state = item.declineButton,
            icon = Icons.Outlined.Close,
            contentColor = colors.error,
            borderColor = colors.divider,
        )
        if (item.approveButton.isVisible) {
            RoundButton(
                state = item.approveButton,
                icon = Icons.Outlined.Check,
                contentColor = Color.White,
                borderColor = colors.buttonActive,
                containerColor = colors.buttonActive,
            )
        }
        if (item.changeTimeButton.isVisible) {
            RoundButton(
                state = item.changeTimeButton,
                icon = Icons.Outlined.Schedule,
                contentColor = colors.actionText,
                borderColor = colors.actionText,
            )
        }
    }
}

@Composable
private fun RoundButton(
    state: ButtonState,
    icon: ImageVector,
    contentColor: Color,
    borderColor: Color,
    containerColor: Color = Color.Transparent,
) {
    OutlinedIconButton(
        onClick = { state.onClick?.invoke() },
        modifier = Modifier.size(40.dp),
        enabled = state.isEnabled,
        colors = IconButtonDefaults.outlinedIconButtonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = containerColor,
            disabledContentColor = contentColor,
        ),
        border = BorderStroke(1.dp, borderColor),
    ) {
        if (state.isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.dp,
                color = contentColor,
            )
        } else {
            Icon(
                imageVector = icon,
                contentDescription = state.text.localized(),
                modifier = Modifier.size(20.dp),
            )
        }
    }
}
