package me.bookk.feature.services.presentation.group

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import dev.icerock.moko.resources.compose.localized
import dev.icerock.moko.resources.desc.desc
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.android.feature.services.resources.ServicesRes
import me.bookk.designsystem.components.List
import me.bookk.designsystem.components.PullToRefresh
import me.bookk.designsystem.theme.color.LocalColors
import me.bookk.designsystem.theme.typography.primary
import me.bookk.designsystem.theme.typography.secondary
import me.bookk.designsystem.uistate.ListState
import me.bookk.designsystem.uistate.RefreshState

@Composable
internal fun ServiceGroupList(
    groups: ListState<ServiceGroupItem>,
    refreshState: RefreshState,
    modifier: Modifier = Modifier,
) {
    PullToRefresh(refreshState) {
        List(
            groups,
            modifier = modifier.animateContentSize(),
            idProvider = ServiceGroupItem::id,
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
        ) {
            val index = groups.items.indexOfFirst { group -> group.id == it.id }
            Column(
                Modifier
                    .animateItem()
                    .clip(cardShape(isFirst = index == 0, isLast = index == groups.items.lastIndex))
                    .background(LocalColors.current.elevated),
            ) {
                if (index > 0) {
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 16.dp),
                        color = LocalColors.current.divider,
                    )
                }
                ServiceGroupRow(it)
            }
        }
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
private fun ServiceGroupRow(item: ServiceGroupItem) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .clickable(onClick = item.onItemClick)
            .padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            Modifier
                .weight(1f)
                .padding(end = 12.dp),
        ) {
            Text(
                text = item.name,
                style = MaterialTheme.typography.bodyLarge.primary(),
            )
            Text(
                text = item.serviceCount.localized(),
                style = MaterialTheme.typography.bodyMedium.secondary(),
            )
        }
        if (item.onRenameClick != null || item.onDeleteClick != null) {
            GroupActions(item)
        }
    }
}

@Composable
private fun GroupActions(item: ServiceGroupItem) {
    var menuExpanded by remember { mutableStateOf(false) }
    Box {
        val description = ServicesRes.strings.services_group_more_actions.desc().localized()
        IconButton(onClick = { menuExpanded = true }) {
            Icon(
                imageVector = Icons.Filled.MoreVert,
                contentDescription = description,
                tint = LocalColors.current.secondaryText,
            )
        }
        DropdownMenu(
            expanded = menuExpanded,
            containerColor = LocalColors.current.elevated,
            onDismissRequest = { menuExpanded = false },
        ) {
            item.onRenameClick?.let { onRenameClick ->
                DropdownMenuItem(
                    text = {
                        Text(
                            ServicesRes.strings.services_group_rename.desc().localized(),
                            color = LocalColors.current.primaryText,
                        )
                    },
                    onClick = {
                        menuExpanded = false
                        onRenameClick()
                    },
                )
            }
            item.onDeleteClick?.let { onDeleteClick ->
                DropdownMenuItem(
                    text = {
                        Text(
                            DesignSystem.strings.action_delete.desc().localized(),
                            color = LocalColors.current.error,
                        )
                    },
                    onClick = {
                        menuExpanded = false
                        onDeleteClick()
                    },
                )
            }
        }
    }
}
