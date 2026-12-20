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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.icerock.moko.resources.StringResource
import dev.icerock.moko.resources.compose.localized
import dev.icerock.moko.resources.desc.desc
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.android.feature.employees.resources.EmployeesRes
import me.bookk.designsystem.components.ActionButton
import me.bookk.designsystem.components.AnimatedBannerError
import me.bookk.designsystem.components.AppCard
import me.bookk.designsystem.components.AppTopBar
import me.bookk.designsystem.components.CircleSymbol
import me.bookk.designsystem.components.CircleSymbolButton
import me.bookk.designsystem.components.DayOffsSection
import me.bookk.designsystem.components.ExtraWorkDaysSection
import me.bookk.designsystem.components.Header
import me.bookk.designsystem.components.InfoSection
import me.bookk.designsystem.components.QuantitySelectPicker
import me.bookk.designsystem.components.SingleSelectField
import me.bookk.designsystem.components.StateSwitch
import me.bookk.designsystem.components.StateTextButton
import me.bookk.designsystem.components.TextField
import me.bookk.designsystem.components.WeeklyHoursSection
import me.bookk.designsystem.modifier.topShadow
import me.bookk.designsystem.theme.AppTheme
import me.bookk.designsystem.theme.color.LocalColors
import me.bookk.designsystem.theme.typography.primary
import me.bookk.designsystem.theme.typography.secondary
import me.bookk.designsystem.uistate.schedule.ScheduleState
import me.bookk.designsystem.uistate.simple.InfoLine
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
            SingleSelectField(state.scheduleFollowing)
            WeeklyHoursSection(state.schedule)
            DayOffsSection(state.schedule)
            ExtraWorkDaysSection(state.schedule)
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

@Preview(heightDp = 1300)
@Composable
private fun EditEmployeeFollowingBusinessHoursPreview() {
    AppTheme {
        EditEmployeeScreen(
            state = previewState(
                following = EmployeesRes.strings.employees_edit_schedule_following_working_week,
                note = EmployeesRes.strings.employees_edit_schedule_following_working_week_note,
            ),
            servicesPicker = { _, _, _ -> },
        )
    }
}

@Preview(heightDp = 1700)
@Composable
private fun EditEmployeeOwnHoursPreview() {
    AppTheme {
        EditEmployeeScreen(
            state = previewState(
                following = EmployeesRes.strings.employees_edit_schedule_following_own,
                note = null,
            ),
            servicesPicker = { _, _, _ -> },
        )
    }
}

private fun previewState(following: StringResource, note: StringResource?): EditEmployeeState {
    return AndroidEditEmployeeState().apply {
        appBar.title = "Anna Kowalska".desc()
        save.text = DesignSystem.strings.action_save.desc()
        contacts.replace(
            listOf(
                InfoLine(EmployeesRes.strings.employees_edit_phone, "+48 600 100 200"),
                InfoLine(EmployeesRes.strings.employees_edit_email, "anna@example.com"),
            ),
        )
        labelField.label = EmployeesRes.strings.employees_edit_label.desc()
        labelField.placeholder = EmployeesRes.strings.employees_edit_label_placeholder.desc()
        labelField.text = "Senior stylist"
        services.pickerTitle = EmployeesRes.strings.employees_edit_services.desc()
        services.addItemText = EmployeesRes.strings.employees_edit_services_add.desc()
        services.placeholder = EmployeesRes.strings.employees_edit_services_empty.desc()
        scheduleFollowing.textField.label =
            EmployeesRes.strings.employees_edit_schedule_following.desc()
        scheduleFollowing.textField.updateText(following.desc())
        scheduleFollowing.textField.supportingTextRes = note?.desc()
        schedule.renderPreviewWeek()
        schedule.isWeeklyHoursVisible = note == null
        permissions.replace(listOf(previewClientsPermission()))
        isPermissionsVisible = true
        isContentVisible = true
    }
}

private fun ScheduleState.renderPreviewWeek() {
    val days = listOf(monday, tuesday, wednesday, thursday, friday, saturday, sunday)
    days.zip(listOf("M", "T", "W", "T", "F", "S", "S")).forEachIndexed { index, (day, indicator) ->
        day.dayIndicator = indicator.desc()
        day.isActive.isChecked = index < WORKING_DAYS
        day.addTimeButton.text = DesignSystem.strings.schedule_add_working_time.desc()
        day.replaceIntervals(
            List(if (index < WORKING_DAYS) 1 else 0) {
                day.createTimeSettingState().apply {
                    timeFromPicker.textField.text = "09:00"
                    timeToPicker.textField.text = "18:00"
                }
            },
        )
    }
    monday.title = "Monday".desc()
    monday.isVisible = true
    list.replace(days)
    dayOffs.pickerTitle = DesignSystem.strings.schedule_day_offs.desc()
    dayOffs.placeholder = DesignSystem.strings.schedule_no_day_offs.desc()
    dayOffs.addItemButton.text = DesignSystem.strings.schedule_add_day_off.desc()
}

private fun previewClientsPermission(): ResourcePermissionState {
    return AndroidResourcePermissionState().apply {
        title = EmployeesRes.strings.employees_edit_permission_clients.desc()
        canView.text = EmployeesRes.strings.employees_edit_permission_view.desc()
        canView.isChecked = true
        canUpdate.text = EmployeesRes.strings.employees_edit_permission_update.desc()
        canUpdate.isChecked = true
        canDelete.text = EmployeesRes.strings.employees_edit_permission_delete.desc()
    }
}

private const val WORKING_DAYS = 5
