package me.bookk.feature.services.presentation.service.list

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import dev.icerock.moko.resources.compose.localized
import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.designsystem.components.AppTopBar
import me.bookk.designsystem.components.List
import me.bookk.designsystem.components.PullToRefresh
import me.bookk.designsystem.components.TextField
import me.bookk.designsystem.theme.color.LocalColors
import me.bookk.designsystem.theme.typography.primary
import me.bookk.designsystem.theme.typography.secondary
import me.bookk.designsystem.uistate.simple.Action
import me.bookk.feature.services.presentation.service.list.ServiceListState.ServiceGroupUI
import me.bookk.feature.services.presentation.service.list.ServiceListState.ServiceUI

@Composable
internal fun ServiceListScreen(state: ServiceListState) {
    Scaffold(
        modifier = Modifier
            .systemBarsPadding()
            .imePadding(),
        topBar = {
            Column {
                AppTopBar(state = state.appBar)
                TextField(
                    state = state.searchField,
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .padding(top = 16.dp),
                    singleLine = true,
                    leadingIcon = {
                        Icon(Icons.Outlined.Search, contentDescription = null)
                    },
                )
                ServiceGroupsRow(
                    section = state.groupsSection,
                    summary = state.groupsSummary,
                    modifier = Modifier
                        .padding(top = 16.dp)
                        .padding(horizontal = 16.dp),
                )
            }
        },
        content = { pv ->
            Column(
                modifier = Modifier
                    .padding(pv)
                    .fillMaxSize(),
            ) {
                PullToRefresh(state.refreshState) {
                    List(
                        state = state.services,
                        idProvider = ServiceGroupUI::id,
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    ) {
                        ServiceGroupSection(Modifier.animateItem(), it)
                    }
                }
            }
        },
    )
}

@Composable
private fun ServiceGroupsRow(section: Action, summary: StringDesc?, modifier: Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clip(MaterialTheme.shapes.large)
            .background(LocalColors.current.elevated)
            .clickable(onClick = section.onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = section.title.localized(),
                style = MaterialTheme.typography.titleMedium.primary(),
            )
            summary?.let {
                Text(
                    text = it.localized(),
                    style = MaterialTheme.typography.bodyMedium.secondary(),
                )
            }
        }
        RowChevron()
    }
}

@Composable
private fun ServiceGroupSection(modifier: Modifier, group: ServiceGroupUI) {
    Column(modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                modifier = Modifier.weight(1f),
                text = group.name,
                style = MaterialTheme.typography.titleMedium,
                color = LocalColors.current.header,
            )
            Text(
                text = group.serviceCount,
                style = MaterialTheme.typography.titleMedium,
                color = LocalColors.current.header,
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.large)
                .background(LocalColors.current.elevated),
        ) {
            group.items.forEachIndexed { index, service ->
                if (index > 0) {
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 16.dp),
                        color = LocalColors.current.divider,
                    )
                }
                ServiceRow(group, service)
            }
        }
    }
}

@Composable
private fun ServiceRow(group: ServiceGroupUI, service: ServiceUI) {
    val haptics = LocalHapticFeedback.current
    var menuExpanded by remember { mutableStateOf(false) }
    val onClick = group.onItemClick
    val onDeleteClick = group.onItemDeleteClick
    Box {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 60.dp)
                .combinedClickable(
                    enabled = onClick != null || onDeleteClick != null,
                    onLongClick = onDeleteClick?.let {
                        {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            menuExpanded = true
                        }
                    },
                    onClick = { onClick?.invoke(service) },
                )
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = service.title,
                    style = MaterialTheme.typography.bodyLarge.primary(),
                )
                Text(
                    text = service.details.localized(),
                    style = MaterialTheme.typography.bodyMedium.secondary(),
                )
            }
            service.badge?.let { StaffOnlyBadge(it) }
            if (onClick != null) {
                RowChevron()
            }
        }
        onDeleteClick?.let {
            DropdownMenu(
                expanded = menuExpanded,
                containerColor = LocalColors.current.elevated,
                onDismissRequest = { menuExpanded = false },
            ) {
                DropdownMenuItem(
                    text = {
                        Text(
                            DesignSystem.strings.action_delete.desc().localized(),
                            color = LocalColors.current.error,
                        )
                    },
                    onClick = {
                        menuExpanded = false
                        it(service)
                    },
                )
            }
        }
    }
}

@Composable
private fun StaffOnlyBadge(text: StringDesc) {
    Row(
        modifier = Modifier
            .clip(MaterialTheme.shapes.small)
            .background(LocalColors.current.background)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(
            modifier = Modifier.size(14.dp),
            imageVector = Icons.Outlined.VisibilityOff,
            contentDescription = null,
            tint = LocalColors.current.secondaryText,
        )
        Text(
            text = text.localized(),
            style = MaterialTheme.typography.labelMedium.secondary(),
        )
    }
}

@Composable
private fun RowChevron() {
    Icon(
        modifier = Modifier.size(16.dp),
        imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
        contentDescription = null,
        tint = LocalColors.current.secondaryText,
    )
}
