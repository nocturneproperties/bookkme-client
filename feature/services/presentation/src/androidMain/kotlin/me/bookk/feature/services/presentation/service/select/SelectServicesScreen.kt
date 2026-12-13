package me.bookk.feature.services.presentation.service.select

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import me.bookk.designsystem.components.AppTopBar
import me.bookk.designsystem.components.Header
import me.bookk.designsystem.components.List
import me.bookk.designsystem.components.PullToRefresh
import me.bookk.designsystem.components.TextField
import me.bookk.designsystem.theme.color.LocalColors
import me.bookk.designsystem.theme.typography.primary

@Composable
internal fun SelectServicesScreen(state: SelectServicesState) {
    Scaffold(
        modifier = Modifier.imePadding(),
        topBar = {
            Column {
                AppTopBar(state = state.appBar)
                TextField(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(top = 16.dp),
                    state = state.searchField,
                )
            }
        },
        content = { paddings ->
            Column(
                modifier = Modifier
                    .padding(paddings)
                    .fillMaxSize(),
            ) {
                PullToRefresh(state.refreshState) {
                    List(state.sections, idProvider = SelectServicesSection::id) {
                        ServicesSection(Modifier.animateItem(), it)
                    }
                }
            }
        },
    )
}

@Composable
private fun ServicesSection(modifier: Modifier, section: SelectServicesSection) {
    Column(modifier.fillMaxWidth()) {
        Column(modifier = Modifier.height(54.dp), verticalArrangement = Arrangement.Bottom) {
            Header(modifier = Modifier.padding(horizontal = 16.dp), text = section.name)
            HorizontalDivider(color = LocalColors.current.divider)
        }
        section.items.forEach {
            ServiceRow(it)
            HorizontalDivider(color = LocalColors.current.divider.copy(alpha = 0.5f))
        }
    }
}

@Composable
private fun ServiceRow(service: SelectableService) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clickable(onClick = service.onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = service.title,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyLarge.primary(),
        )
        AnimatedVisibility(service.isSelected) {
            Icon(
                Icons.Filled.Check,
                contentDescription = null,
                tint = LocalColors.current.actionText,
            )
        }
    }
}
