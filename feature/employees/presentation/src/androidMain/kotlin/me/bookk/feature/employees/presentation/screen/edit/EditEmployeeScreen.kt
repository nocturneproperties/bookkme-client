package me.bookk.feature.employees.presentation.screen.edit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.icerock.moko.resources.compose.localized
import dev.icerock.moko.resources.desc.desc
import me.bookk.android.feature.employees.resources.EmployeesRes
import me.bookk.designsystem.components.ActionButton
import me.bookk.designsystem.components.AnimatedBannerError
import me.bookk.designsystem.components.AppCard
import me.bookk.designsystem.components.AppTopBar
import me.bookk.designsystem.components.CircleSymbol
import me.bookk.designsystem.components.CircleSymbolButton
import me.bookk.designsystem.components.Header
import me.bookk.designsystem.components.InfoSection
import me.bookk.designsystem.components.QuantitySelectPicker
import me.bookk.designsystem.components.ScheduleSection
import me.bookk.designsystem.components.StateSwitch
import me.bookk.designsystem.components.StateTextButton
import me.bookk.designsystem.components.TextField
import me.bookk.designsystem.modifier.topShadow
import me.bookk.designsystem.theme.color.LocalColors
import me.bookk.designsystem.theme.typography.primary
import me.bookk.designsystem.theme.typography.secondary
import me.bookk.feature.employees.presentation.ServicesPicker

@Composable
internal fun EditEmployeeScreen(state: EditEmployeeState, servicesPicker: ServicesPicker) {
    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .imePadding(),
        topBar = {
            AppTopBar(
                state = state.appBar,
                actions = {
                    if (state.save.isVisible) {
                        StateTextButton(state = state.save)
                    }
                },
            )
        },
    ) { paddingValues ->
        Column(Modifier.fillMaxSize().padding(paddingValues)) {
            AnimatedBannerError(state.bannerError)
            EditEmployeeContent(state, servicesPicker)
        }
    }
}

@Composable
private fun EditEmployeeContent(state: EditEmployeeState, servicesPicker: ServicesPicker) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .topShadow(24.dp, colorFrom = LocalColors.current.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (state.isContentVisible) {
            AppCard(Modifier.fillMaxWidth()) {
                state.contacts.items.forEachIndexed { index, line ->
                    InfoSection(line, showsDivider = index < state.contacts.items.lastIndex)
                }
            }
            TextField(state.labelField, Modifier.fillMaxWidth(), singleLine = true)
            ScheduleSection(state.schedule)
            QuantitySelectPicker(
                state.services,
                screenPicker = { picker, onDismiss, _ ->
                    servicesPicker(
                        picker.pickedServiceIds(),
                        {
                            state.onServicesPicked(it)
                            onDismiss()
                        },
                        onDismiss,
                    )
                },
            ) { item, onItemRemove ->
                ServiceItem(item, onItemRemove.takeIf { state.services.isEditable })
            }
            if (state.suspension.isVisible) {
                ActionButton(state.suspension, Modifier.fillMaxWidth())
            }
            if (state.isPermissionsVisible || state.permissionsHint != null) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Header(EmployeesRes.strings.employees_edit_permissions.desc().localized())
                    if (state.isPermissionsVisible) {
                        state.permissions.items.forEach { ResourcePermissionCard(it) }
                    } else {
                        state.permissionsHint?.let { PermissionsHint(it.localized()) }
                    }
                }
            }
        }
    }
}

@Composable
private fun PermissionsHint(text: String) {
    Text(
        text = text,
        modifier = Modifier.padding(horizontal = 16.dp),
        style = MaterialTheme.typography.bodySmall.secondary(),
    )
}

@Composable
private fun ResourcePermissionCard(state: ResourcePermissionState) {
    Column {
        Header(state.title.localized())
        AppCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(vertical = 8.dp)) {
                StateSwitch(state.canView)
                StateSwitch(state.canUpdate)
                StateSwitch(state.canDelete)
            }
        }
    }
}

@Composable
private fun ServiceItem(service: EmployeeServicePresentation, onItemRemove: (() -> Unit)?) {
    Row(
        modifier = Modifier
            .padding(vertical = 16.dp)
            .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.padding(start = 16.dp)) {
            Text(
                service.displayName.localized(),
                style = MaterialTheme.typography.titleMedium.primary(),
            )
            Text(
                service.duration.localized(),
                style = MaterialTheme.typography.labelMedium.secondary(),
            )
        }
        Spacer(Modifier.weight(1f))
        Text(service.price, style = MaterialTheme.typography.titleMedium.primary())
        if (onItemRemove != null) {
            CircleSymbolButton(
                symbol = CircleSymbol.MINUS,
                onClick = onItemRemove,
                modifier = Modifier.padding(horizontal = 8.dp),
            )
        } else {
            Spacer(Modifier.size(16.dp))
        }
    }
}
