package me.bookk.designsystem.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.icerock.moko.resources.compose.localized
import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.desc.image.ImageDesc
import kotlinx.datetime.LocalDate
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.designsystem.resources.icon.add
import me.bookk.designsystem.theme.AppTheme
import me.bookk.designsystem.theme.color.LocalColors
import me.bookk.designsystem.theme.typography.primary
import me.bookk.designsystem.theme.typography.secondary
import me.bookk.designsystem.uistate.TimePickerFieldState
import me.bookk.designsystem.uistate.schedule.AndroidScheduleState
import me.bookk.designsystem.uistate.schedule.DateRangePickerPresentation
import me.bookk.designsystem.uistate.schedule.DaySettingsState
import me.bookk.designsystem.uistate.schedule.ExtraWorkDayEditorState
import me.bookk.designsystem.uistate.schedule.ExtraWorkDayItem
import me.bookk.designsystem.uistate.schedule.ExtraWorkDaysState
import me.bookk.designsystem.uistate.schedule.ScheduleState
import me.bookk.designsystem.uistate.schedule.TimeSettingState

@Composable
fun ScheduleSection(
    state: ScheduleState,
    modifier: Modifier = Modifier,
    dayOffsNote: String? = null,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        WeeklyHoursSection(state)
        DayOffsSection(state, dayOffsNote)
        ExtraWorkDaysSection(state)
    }
}

@Composable
fun ExtraWorkDaysSection(state: ScheduleState) {
    val extraDays = state.extraWorkDays
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Column(Modifier.fillMaxWidth()) {
            Header(DesignSystem.strings.schedule_extra_work_days.desc().localized())
            AppCard(Modifier.fillMaxWidth()) {
                ExtraWorkDayRows(extraDays)
            }
        }
        extraDays.notes.forEach { note ->
            Text(
                text = note.localized(),
                style = MaterialTheme.typography.bodySmall,
                color = LocalColors.current.secondaryText,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }
    }
    if (extraDays.editor.isVisible) {
        ExtraWorkDaySheet(extraDays.editor)
    }
}

@Composable
private fun ExtraWorkDayRows(extraDays: ExtraWorkDaysState) {
    Column(Modifier.animateContentSize()) {
        if (extraDays.rows.isEmpty()) {
            Text(
                DesignSystem.strings.schedule_no_extra_work_days.desc().localized(),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp)
                    .padding(top = 4.dp),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium.secondary(),
            )
        }
        extraDays.rows.forEach { item ->
            key(item.id) {
                ExtraWorkDayRow(item)
            }
        }
        if (extraDays.isEditable) {
            HorizontalDivider(color = LocalColors.current.divider)
            StateTextButton(extraDays.addButton, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun ExtraWorkDayRow(item: ExtraWorkDayItem) {
    val onClick = item.onClick
    val notice = item.notice
    ScheduleValueRow(
        value = item.hours.localized(),
        onRemoveClick = item.onRemoveClick,
        modifier = Modifier.clickable(enabled = onClick != null) { onClick?.invoke() },
    ) {
        Text(item.title.localized(), style = MaterialTheme.typography.bodyLarge.primary())
        if (notice != null) {
            Text(
                text = notice.localized(),
                style = MaterialTheme.typography.bodySmall,
                color = LocalColors.current.warning,
                modifier = Modifier.padding(vertical = 4.dp),
            )
        }
    }
}

@Composable
private fun ScheduleValueRow(
    value: String,
    onRemoveClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    title: @Composable ColumnScope.() -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .padding(start = 16.dp, end = if (onRemoveClick != null) 4.dp else 16.dp)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column(Modifier.weight(1f), content = title)
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.secondary(),
            textAlign = TextAlign.End,
        )
        if (onRemoveClick != null) {
            RemoveButton(Icons.Filled.Delete, onRemoveClick)
        }
    }
}

@Composable
private fun RemoveButton(icon: ImageVector, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(
            icon,
            contentDescription = DesignSystem.strings.action_delete.desc().localized(),
            tint = LocalColors.current.error,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExtraWorkDaySheet(editor: ExtraWorkDayEditorState) {
    val close = { editor.isVisible = false }
    DesignSystemBottomSheet(
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        title = DesignSystem.strings.schedule_extra_work_day_title.desc().localized(),
        onDismiss = close,
        onClose = close,
        action = { StateTextButton(editor.saveButton) },
    ) {
        AppCard(Modifier.fillMaxWidth()) {
            DatePickerRow(editor.date)
        }
        AppCard(Modifier.fillMaxWidth()) {
            Column(Modifier.animateContentSize()) {
                editor.daySettings.intervals.forEach { interval ->
                    key(interval) {
                        HoursRow(interval) { editor.daySettings.onDeleteInterval(interval) }
                        HorizontalDivider(color = LocalColors.current.divider)
                    }
                }
                AlignStartTextButton(
                    editor.daySettings.addTimeButton,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun HoursRow(interval: TimeSettingState, onRemoveClick: () -> Unit) {
    PickerValueRow(
        label = DesignSystem.strings.schedule_extra_work_day_hours.desc().localized(),
        contentPadding = PaddingValues(start = 16.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
    ) {
        TimePickerChip(interval.timeFromPicker)
        Text("–", style = MaterialTheme.typography.bodyLarge.secondary())
        TimePickerChip(interval.timeToPicker)
        RemoveButton(Icons.Filled.Close, onRemoveClick)
    }
}

@Composable
fun DayOffsSection(state: ScheduleState, note: String? = null) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        CustomMultiSelectPicker(
            state.dayOffs,
            pickerContent = {
                DateRangePickerSheet(
                    state = state.dateRange,
                    onDismiss = { state.dayOffs.isPickerVisible = false },
                )
            },
            itemContent = { item, onItemRemove ->
                DayOffItem(item, onItemRemove.takeIf { state.dayOffs.isEditable })
            },
        )
        if (note != null) {
            Text(
                text = note,
                style = MaterialTheme.typography.bodySmall,
                color = LocalColors.current.secondaryText,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }
    }
}

@Composable
private fun DayOffItem(item: DateRangePickerPresentation, onDeleteClick: (() -> Unit)?) {
    ScheduleValueRow(value = item.length.localized(), onRemoveClick = onDeleteClick) {
        Text(item.displayName.localized(), style = MaterialTheme.typography.bodyLarge.primary())
    }
}

@Composable
fun WeeklyHoursSection(schedule: ScheduleState) {
    AnimatedVisibility(schedule.isWeeklyHoursVisible) {
        WeeklyHours(schedule)
    }
}

@Composable
private fun WeeklyHours(schedule: ScheduleState) {
    val note = schedule.weeklyHoursNote
    var selectedState by remember(schedule) { mutableStateOf(schedule.monday) }
    Column(Modifier.fillMaxWidth()) {
        Header(DesignSystem.strings.schedule_title.desc().localized())
        Row(
            modifier = Modifier.fillMaxWidth()
                .animateContentSize()
                .background(
                    LocalColors.current.elevated,
                    MaterialTheme.shapes.large,
                )
                .padding(vertical = 8.dp, horizontal = 16.dp),
        ) {
            schedule.list.items.forEach { day ->
                DayOfWeekCell(
                    modifier = Modifier.weight(1f),
                    state = day,
                    onClick = {
                        day.isVisible = !day.isVisible
                        schedule.list.items.forEach {
                            if (it !== day) it.isVisible = false
                        }
                        selectedState = day
                    },
                )
            }
        }
        AnimatedVisibility(note != null) {
            Text(
                text = note?.localized().orEmpty(),
                style = MaterialTheme.typography.bodySmall,
                color = LocalColors.current.secondaryText,
                modifier = Modifier.padding(start = 16.dp, top = 8.dp, end = 16.dp),
            )
        }
        AnimatedVisibility(selectedState.isVisible) {
            ScheduleDay(selectedState, schedule.isEditable)
        }
    }
}

@Composable
private fun DayOfWeekCell(modifier: Modifier, state: DaySettingsState, onClick: () -> Unit) {
    val colors = LocalColors.current
    val background = if (state.isActive.isChecked) colors.buttonPrimary else Color.Transparent
    val animatedBg by animateColorAsState(background)
    Column(
        modifier = modifier
            .clip(MaterialTheme.shapes.large)
            .clickable { onClick() }
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = state.dayIndicator.localized(),
            textAlign = TextAlign.Center,
            color = if (state.isActive.isChecked) {
                LocalColors.current.onAction
            } else {
                LocalColors.current.primaryText
            },
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.background(animatedBg, CircleShape)
                .border(
                    width = if (state.isVisible) 2.dp else 0.dp,
                    color = if (state.isVisible) {
                        LocalColors.current.primaryText
                    } else {
                        Color.Transparent
                    },
                    shape = CircleShape,
                )
                .size(40.dp)
                .wrapContentHeight(align = Alignment.CenterVertically),
        )
    }
}

@Composable
private fun ScheduleDay(state: DaySettingsState, isEditable: Boolean) {
    AppCard(
        modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
    ) {
        Column {
            Column(
                Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                val bgColor by
                    animateColorAsState(
                        if (state.isActive.isChecked) {
                            LocalColors.current.actionText
                        } else {
                            LocalColors.current.inactive
                        },
                    )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = state.dayIndicator.localized(),
                        textAlign = TextAlign.Center,
                        color = if (state.isActive.isChecked) {
                            LocalColors.current.onAction
                        } else {
                            LocalColors.current.primaryText
                        },
                        modifier = Modifier.background(bgColor, CircleShape)
                            .size(40.dp)
                            .wrapContentHeight(align = Alignment.CenterVertically),
                    )
                    Text(
                        state.title.localized(),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    StateSwitch(
                        state.isActive,
                        modifier = Modifier.width(IntrinsicSize.Min),
                    )
                }
            }
            Column(Modifier.animateContentSize()) {
                state.intervals.forEach { interval ->
                    key(interval) {
                        TimeRow(
                            timeSettings = interval,
                            onDeleteClick = {
                                state.onDeleteInterval(interval)
                            }.takeIf { isEditable },
                        )
                    }
                }
            }
            if (isEditable) {
                AlignStartTextButton(
                    state.addTimeButton,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun TimeRow(timeSettings: TimeSettingState, onDeleteClick: (() -> Unit)?) {
    Row(
        modifier = Modifier.padding(
            start = 16.dp,
            end = if (onDeleteClick != null) 4.dp else 16.dp,
            bottom = 8.dp,
        ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TimeField(timeSettings.timeFromPicker, modifier = Modifier.weight(1f))
        Text(
            "-",
            modifier = Modifier.padding(horizontal = 8.dp),
            style = MaterialTheme.typography.titleSmall.secondary(),
        )
        TimeField(timeSettings.timeToPicker, modifier = Modifier.weight(1f))
        if (onDeleteClick != null) {
            IconButton(onClick = onDeleteClick) {
                Icon(Icons.Filled.Close, contentDescription = null)
            }
        }
    }
}

@Composable
private fun TimeField(state: TimePickerFieldState, modifier: Modifier) {
    val text = state.textField.text
    val style = MaterialTheme.typography.bodyLarge
    Text(
        text = text.ifEmpty { state.textField.placeholder.localized() },
        modifier = modifier
            .clip(MaterialTheme.shapes.small)
            .background(LocalColors.current.background)
            .clickable(enabled = state.textField.enabled) {
                state.timePicker.isTimePickerVisible = true
            }
            .padding(12.dp),
        style = if (text.isEmpty()) style.secondary() else style.primary(),
        maxLines = 1,
    )
    if (state.timePicker.isTimePickerVisible) {
        AppTimePicker(state.timePicker)
    }
}

@Preview(showBackground = true, heightDp = 1200)
@Composable
private fun ScheduleSectionPreview() {
    AppTheme {
        ScheduleSection(
            state = previewSchedule().apply {
                weeklyHoursNote =
                    "Employees who follow the business hours get these changes too.".desc()
            },
            modifier = Modifier.padding(16.dp),
            dayOffsNote = "Clients can't book on day offs.",
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ScheduleSectionHiddenHoursPreview() {
    AppTheme {
        ScheduleSection(
            state = previewSchedule().apply { isWeeklyHoursVisible = false },
            modifier = Modifier.padding(16.dp),
        )
    }
}

private fun previewSchedule(): ScheduleState {
    return AndroidScheduleState().apply {
        monday.preview("M", "Monday", listOf("09:00" to "13:00", "14:00" to "18:00"))
        tuesday.preview("T", "Tuesday", listOf("09:00" to "18:00"))
        wednesday.preview("W", "Wednesday", listOf("09:00" to "18:00"))
        thursday.preview("T", "Thursday", listOf("09:00" to "18:00"))
        friday.preview("F", "Friday", listOf("10:00" to "16:00"))
        saturday.preview("S", "Saturday", emptyList())
        sunday.preview("S", "Sunday", emptyList())
        monday.isVisible = true
        list.replace(listOf(monday, tuesday, wednesday, thursday, friday, saturday, sunday))
        dayOffs.pickerTitle = DesignSystem.strings.schedule_day_offs.desc()
        dayOffs.placeholder = DesignSystem.strings.schedule_no_day_offs.desc()
        dayOffs.addItemButton.text = DesignSystem.strings.schedule_add_day_off.desc()
        dayOffs.addItemButton.icon = ImageDesc.add
        dayOffs.replaceSelected(
            listOf(
                DateRangePickerPresentation(
                    dateFrom = LocalDate(2026, 12, 24),
                    dateTo = LocalDate(2026, 12, 26),
                    displayName = "24 Dec 2026 - 26 Dec 2026".desc(),
                    length = "3 days".desc(),
                ),
            ),
        )
        extraWorkDays.addButton.text = DesignSystem.strings.schedule_add_extra_work_day.desc()
        extraWorkDays.addButton.icon = ImageDesc.add
        extraWorkDays.notes = listOf(
            "Employees who follow the whole business schedule get these days too.".desc(),
        )
        extraWorkDays.rows = listOf(
            previewExtraWorkDay(LocalDate(2026, 12, 20), "Sun, 20 Dec", "10:00–16:00", null),
            previewExtraWorkDay(
                LocalDate(2026, 12, 27),
                "Sun, 27 Dec",
                "10:00–14:00\n15:00–18:00",
                "Outside the business hours.",
            ),
        )
    }
}

private fun previewExtraWorkDay(
    date: LocalDate,
    title: String,
    hours: String,
    notice: String?,
): ExtraWorkDayItem {
    return ExtraWorkDayItem(
        date = date,
        title = title.desc(),
        hours = hours.desc(),
        notice = notice?.desc(),
        onClick = {},
        onRemoveClick = {},
    )
}

private fun DaySettingsState.preview(
    indicator: String,
    name: String,
    hours: List<Pair<String, String>>,
) {
    dayIndicator = indicator.desc()
    title = name.desc()
    isActive.isChecked = hours.isNotEmpty()
    addTimeButton.text = DesignSystem.strings.schedule_add_working_time.desc()
    addTimeButton.icon = ImageDesc.add
    replaceIntervals(hours.map { (from, to) -> createTimeSettingState().preview(from, to) })
}

private fun TimeSettingState.preview(from: String, to: String): TimeSettingState {
    timeFromPicker.textField.text = from
    timeToPicker.textField.text = to
    return this
}
