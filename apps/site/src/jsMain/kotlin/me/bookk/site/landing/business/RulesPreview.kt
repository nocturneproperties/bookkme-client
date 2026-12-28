package me.bookk.site.landing.business

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.BoxSizing
import com.varabyte.kobweb.compose.css.FontWeight
import com.varabyte.kobweb.compose.css.TextAlign
import com.varabyte.kobweb.compose.foundation.layout.Arrangement
import com.varabyte.kobweb.compose.foundation.layout.Box
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.foundation.layout.Row
import com.varabyte.kobweb.compose.foundation.layout.RowScope
import com.varabyte.kobweb.compose.ui.Alignment
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.attrsModifier
import com.varabyte.kobweb.compose.ui.graphics.Color
import com.varabyte.kobweb.compose.ui.modifiers.aspectRatio
import com.varabyte.kobweb.compose.ui.modifiers.backgroundColor
import com.varabyte.kobweb.compose.ui.modifiers.borderRadius
import com.varabyte.kobweb.compose.ui.modifiers.boxSizing
import com.varabyte.kobweb.compose.ui.modifiers.color
import com.varabyte.kobweb.compose.ui.modifiers.fillMaxWidth
import com.varabyte.kobweb.compose.ui.modifiers.flexBasis
import com.varabyte.kobweb.compose.ui.modifiers.flexGrow
import com.varabyte.kobweb.compose.ui.modifiers.flexShrink
import com.varabyte.kobweb.compose.ui.modifiers.fontSize
import com.varabyte.kobweb.compose.ui.modifiers.fontWeight
import com.varabyte.kobweb.compose.ui.modifiers.gap
import com.varabyte.kobweb.compose.ui.modifiers.height
import com.varabyte.kobweb.compose.ui.modifiers.lineHeight
import com.varabyte.kobweb.compose.ui.modifiers.margin
import com.varabyte.kobweb.compose.ui.modifiers.maxWidth
import com.varabyte.kobweb.compose.ui.modifiers.minHeight
import com.varabyte.kobweb.compose.ui.modifiers.minWidth
import com.varabyte.kobweb.compose.ui.modifiers.padding
import com.varabyte.kobweb.compose.ui.modifiers.rotate
import com.varabyte.kobweb.compose.ui.modifiers.size
import com.varabyte.kobweb.compose.ui.modifiers.textAlign
import com.varabyte.kobweb.compose.ui.modifiers.width
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.toModifier
import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.plus
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.core.presentation.date.DateStyle
import me.bookk.core.presentation.date.JsDateLocalizer
import me.bookk.designsystem.components.HorizontalDivider
import me.bookk.designsystem.components.TextBlock
import me.bookk.designsystem.components.TintedIcon
import me.bookk.designsystem.resources.color.ColorToken
import me.bookk.designsystem.theme.SurfaceCardColor
import me.bookk.designsystem.theme.active
import me.bookk.designsystem.theme.secondary
import me.bookk.designsystem.theme.themed
import me.bookk.designsystem.uistate.schedule.DateRangePickerPresentation
import me.bookk.site.resources.SiteRes
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.css.deg
import org.jetbrains.compose.web.css.percent
import org.jetbrains.compose.web.css.px

private const val DAY_OFF_PATTERN = "d MMM"
private const val SPECIAL_HOURS_PATTERN = "EEE, d MMM"
private const val TIME_RANGE_DASH = "–"
private const val BUFFER_MINUTES = "15"
private const val SWITCH_OFF_ALPHA = 0.8f

private val weekStart = LocalDate(2027, 2, 15)
private val dayOffEnd = LocalDate(2027, 2, 17)
private val specialHoursDate = LocalDate(2027, 2, 20)
private val specialHoursFrom = LocalTime(10, 0)
private val specialHoursTo = LocalTime(14, 0)
private val weekend = setOf(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY)

private val weekdayFormat = JsDateLocalizer().forStyle(DateStyle.NARROW_WEEKDAY)
private val dayOffFormat = JsDateLocalizer().strict(DAY_OFF_PATTERN, respectUserSettings = true)
private val specialHoursFormat =
    JsDateLocalizer().strict(SPECIAL_HOURS_PATTERN, respectUserSettings = true)

val RulesPreviewStyle = CssStyle.base {
    Modifier
        .fillMaxWidth()
        .maxWidth(27.cssRem)
        .gap(1.75.cssRem)
}

val RulesCardTitleStyle = CssStyle.base {
    Modifier
        .margin(topBottom = 0.px, leftRight = 1.25.cssRem)
        .fontSize(1.0625.cssRem)
        .lineHeight(1.3)
        .fontWeight(FontWeight.SemiBold)
}

val RulesCardStyle = CssStyle.base {
    Modifier
        .fillMaxWidth()
        .padding(leftRight = 1.25.cssRem)
        .borderRadius(1.625.cssRem)
        .backgroundColor(SurfaceCardColor.value())
}

val RulesWeekStyle = CssStyle.base {
    Modifier
        .fillMaxWidth()
        .boxSizing(BoxSizing.BorderBox)
        .padding(0.625.cssRem)
        .gap(0.25.cssRem)
        .borderRadius(1.625.cssRem)
        .backgroundColor(SurfaceCardColor.value())
}

val RulesDayStyle = CssStyle.base {
    Modifier
        .flexShrink(1)
        .flexBasis(2.5.cssRem)
        .minWidth(0.px)
        .aspectRatio(1)
        .borderRadius(50.percent)
}

val RulesRowStyle = CssStyle.base {
    Modifier
        .fillMaxWidth()
        .boxSizing(BoxSizing.BorderBox)
        .minHeight(3.25.cssRem)
        .padding(topBottom = 0.5.cssRem)
        .gap(0.75.cssRem)
}

val RulesTextStyle = CssStyle.base {
    Modifier
        .margin(0.px)
        .fontSize(1.0625.cssRem)
        .lineHeight(1.3)
}

val RulesHintStyle = CssStyle.base {
    Modifier
        .margin(0.px)
        .fontSize(0.8125.cssRem)
        .lineHeight(1.4)
}

val RulesRemoveStyle = CssStyle.base {
    Modifier
        .size(1.25.cssRem)
        .flexShrink(0)
        .borderRadius(50.percent)
}

val RulesSwitchStyle = CssStyle.base {
    Modifier
        .boxSizing(BoxSizing.BorderBox)
        .width(3.9375.cssRem)
        .height(1.75.cssRem)
        .flexShrink(0)
        .padding(2.px)
        .borderRadius(0.875.cssRem)
}

val RulesSwitchKnobStyle = CssStyle.base {
    Modifier
        .width(2.375.cssRem)
        .height(1.5.cssRem)
        .borderRadius(0.75.cssRem)
}

@Composable
fun RulesPreview() {
    Column(
        RulesPreviewStyle
            .toModifier()
            .attrsModifier { attr("aria-hidden", "true") },
    ) {
        WeekCard()
        DaysOffCard()
        SpecialHoursCard()
        OnlineBookingCard()
        AppointmentsCard()
    }
}

@Composable
private fun WeekCard() {
    TitledRules(DesignSystem.strings.schedule_title.desc()) {
        Row(RulesWeekStyle.toModifier(), horizontalArrangement = Arrangement.SpaceBetween) {
            DayOfWeek.entries.forEachIndexed { index, day ->
                DayCircle(weekStart.plus(DatePeriod(days = index)), isWorking = day !in weekend)
            }
        }
    }
}

@Composable
private fun DayCircle(date: LocalDate, isWorking: Boolean) {
    val colors = if (isWorking) {
        Modifier
            .backgroundColor(ColorToken.ActionText.themed)
            .color(ColorToken.OnAction.themed)
    } else {
        Modifier
    }
    Box(
        RulesDayStyle
            .toModifier()
            .then(colors),
        contentAlignment = Alignment.Center,
    ) {
        TextBlock(
            weekdayFormat.format(date).desc(),
            RulesTextStyle
                .toModifier()
                .fontWeight(FontWeight.SemiBold),
        )
    }
}

@Composable
private fun DaysOffCard() {
    val dayOff = DateRangePickerPresentation(weekStart, dayOffEnd, dayOffFormat)
    RulesCard(
        DesignSystem.strings.schedule_day_offs.desc(),
        { RemovableRow(dayOff.displayName, dayOff.length) },
        { AddRow(DesignSystem.strings.schedule_add_day_off.desc()) },
    )
}

@Composable
private fun SpecialHoursCard() {
    val hours = listOf(specialHoursFrom, specialHoursTo)
        .joinToString(TIME_RANGE_DASH) { weekdayFormat.format(it) }
    RulesCard(
        DesignSystem.strings.schedule_extra_work_days.desc(),
        { RemovableRow(specialHoursFormat.format(specialHoursDate).desc(), hours.desc()) },
        { AddRow(DesignSystem.strings.schedule_add_extra_work_day.desc()) },
    )
}

@Composable
private fun OnlineBookingCard() {
    RulesCard(
        SiteRes.strings.site_rules_sample_online_booking.desc(),
        { SwitchRow(SiteRes.strings.site_rules_sample_auto_approve.desc(), isOn = false) },
        {
            PickerRow(
                SiteRes.strings.site_rules_sample_booking_window.desc(),
                SiteRes.strings.site_rules_sample_booking_window_value.desc(),
                SiteRes.strings.site_rules_sample_booking_window_hint.desc(),
            )
        },
        {
            PickerRow(
                SiteRes.strings.site_rules_sample_min_notice.desc(),
                SiteRes.strings.site_rules_sample_min_notice_value.desc(),
                SiteRes.strings.site_rules_sample_min_notice_hint.desc(),
            )
        },
        {
            SwitchRow(
                SiteRes.strings.site_rules_sample_pause.desc(),
                isOn = false,
                SiteRes.strings.site_rules_sample_pause_hint.desc(),
            )
        },
    )
}

@Composable
private fun AppointmentsCard() {
    RulesCard(
        SiteRes.strings.site_rules_sample_appointments.desc(),
        {
            BufferRow(
                SiteRes.strings.site_rules_sample_buffer.desc(),
                SiteRes.strings.site_rules_sample_buffer_hint.desc(),
            )
        },
        {
            SwitchRow(
                SiteRes.strings.site_rules_sample_auto_complete.desc(),
                isOn = true,
                SiteRes.strings.site_rules_sample_auto_complete_hint.desc(),
            )
        },
    )
}

@Composable
private fun TitledRules(title: StringDesc, content: @Composable () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .gap(0.5.cssRem),
    ) {
        TextBlock(
            title,
            RulesCardTitleStyle
                .toModifier()
                .secondary(),
        )
        content()
    }
}

@Composable
private fun RulesCard(title: StringDesc, vararg rows: @Composable RowScope.() -> Unit) {
    TitledRules(title) {
        Column(
            RulesCardStyle
                .toModifier()
                .boxSizing(BoxSizing.BorderBox),
        ) {
            rows.forEachIndexed { index, row ->
                if (index > 0) {
                    HorizontalDivider()
                }
                Row(
                    RulesRowStyle.toModifier(),
                    verticalAlignment = Alignment.CenterVertically,
                    content = row,
                )
            }
        }
    }
}

@Composable
private fun RemovableRow(title: StringDesc, value: StringDesc) {
    Box(
        RulesRemoveStyle
            .toModifier()
            .backgroundColor(ColorToken.Error.themed),
        contentAlignment = Alignment.Center,
    ) {
        TintedIcon(
            DesignSystem.images.material_remove,
            ColorToken.OnAction,
            Modifier.size(1.cssRem),
        )
    }
    RowTitle(title)
    TextBlock(
        value,
        RulesTextStyle
            .toModifier()
            .textAlign(TextAlign.End)
            .secondary(),
    )
}

@Composable
private fun AddRow(text: StringDesc) {
    Row(
        Modifier
            .flexGrow(1)
            .gap(0.375.cssRem),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TintedIcon(
            DesignSystem.images.material_add,
            ColorToken.ActionText,
            Modifier
                .size(1.25.cssRem)
                .flexShrink(0),
        )
        TextBlock(
            text,
            RulesTextStyle
                .toModifier()
                .active(),
        )
    }
}

@Composable
private fun SwitchRow(title: StringDesc, isOn: Boolean, hint: StringDesc? = null) {
    Column(
        Modifier
            .flexGrow(1)
            .flexBasis(0.px)
            .minWidth(0.px),
    ) {
        TextBlock(title, RulesTextStyle.toModifier())
        hint?.let { Hint(it) }
    }
    SwitchPicture(isOn)
}

@Composable
private fun PickerRow(title: StringDesc, value: StringDesc, hint: StringDesc) {
    ValueColumn(title, hint) {
        TextBlock(
            value,
            RulesTextStyle
                .toModifier()
                .textAlign(TextAlign.End),
        )
        TintedIcon(
            DesignSystem.images.material_chevron_right,
            ColorToken.SecondaryText,
            Modifier
                .size(1.25.cssRem)
                .margin(leftRight = (-0.25).cssRem)
                .flexShrink(0)
                .rotate(90.deg),
        )
    }
}

@Composable
private fun BufferRow(title: StringDesc, hint: StringDesc) {
    ValueColumn(title, hint) {
        TextBlock(BUFFER_MINUTES.desc(), RulesTextStyle.toModifier())
        TextBlock(
            DesignSystem.strings.common_min.desc(),
            RulesHintStyle
                .toModifier()
                .margin(left = 0.25.cssRem)
                .secondary(),
        )
    }
}

@Composable
private fun ValueColumn(
    title: StringDesc,
    hint: StringDesc,
    value: @Composable RowScope.() -> Unit,
) {
    Column(
        Modifier
            .flexGrow(1)
            .minWidth(0.px),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .gap(0.25.cssRem),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RowTitle(title)
            value()
        }
        Hint(hint)
    }
}

@Composable
private fun RowTitle(title: StringDesc) {
    TextBlock(
        title,
        RulesTextStyle
            .toModifier()
            .flexGrow(1)
            .minWidth(0.px),
    )
}

@Composable
private fun Hint(text: StringDesc) {
    TextBlock(
        text,
        RulesHintStyle
            .toModifier()
            .secondary(),
    )
}

@Composable
private fun SwitchPicture(isOn: Boolean) {
    val track = if (isOn) ColorToken.Success.themed else switchOffColor()
    Box(
        RulesSwitchStyle
            .toModifier()
            .backgroundColor(track),
        contentAlignment = if (isOn) Alignment.CenterEnd else Alignment.CenterStart,
    ) {
        Box(
            RulesSwitchKnobStyle
                .toModifier()
                .backgroundColor(ColorToken.OnAction.themed),
        )
    }
}

@Composable
private fun switchOffColor(): Color {
    return ColorToken.ChartGray.themed
        .toRgb()
        .copyf(alpha = SWITCH_OFF_ALPHA)
}
