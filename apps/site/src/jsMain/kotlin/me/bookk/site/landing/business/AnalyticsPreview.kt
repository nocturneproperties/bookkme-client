package me.bookk.site.landing.business

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.AlignSelf
import com.varabyte.kobweb.compose.css.FontWeight
import com.varabyte.kobweb.compose.css.Overflow
import com.varabyte.kobweb.compose.foundation.layout.Box
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.foundation.layout.Row
import com.varabyte.kobweb.compose.ui.Alignment
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.attrsModifier
import com.varabyte.kobweb.compose.ui.graphics.Color
import com.varabyte.kobweb.compose.ui.modifiers.alignSelf
import com.varabyte.kobweb.compose.ui.modifiers.backgroundColor
import com.varabyte.kobweb.compose.ui.modifiers.border
import com.varabyte.kobweb.compose.ui.modifiers.borderRadius
import com.varabyte.kobweb.compose.ui.modifiers.boxShadow
import com.varabyte.kobweb.compose.ui.modifiers.color
import com.varabyte.kobweb.compose.ui.modifiers.fillMaxWidth
import com.varabyte.kobweb.compose.ui.modifiers.flexBasis
import com.varabyte.kobweb.compose.ui.modifiers.flexGrow
import com.varabyte.kobweb.compose.ui.modifiers.flexShrink
import com.varabyte.kobweb.compose.ui.modifiers.fontSize
import com.varabyte.kobweb.compose.ui.modifiers.fontWeight
import com.varabyte.kobweb.compose.ui.modifiers.gap
import com.varabyte.kobweb.compose.ui.modifiers.height
import com.varabyte.kobweb.compose.ui.modifiers.left
import com.varabyte.kobweb.compose.ui.modifiers.lineHeight
import com.varabyte.kobweb.compose.ui.modifiers.margin
import com.varabyte.kobweb.compose.ui.modifiers.maxWidth
import com.varabyte.kobweb.compose.ui.modifiers.minWidth
import com.varabyte.kobweb.compose.ui.modifiers.overflow
import com.varabyte.kobweb.compose.ui.modifiers.padding
import com.varabyte.kobweb.compose.ui.modifiers.position
import com.varabyte.kobweb.compose.ui.modifiers.right
import com.varabyte.kobweb.compose.ui.modifiers.size
import com.varabyte.kobweb.compose.ui.modifiers.top
import com.varabyte.kobweb.compose.ui.modifiers.width
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.toModifier
import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.format
import kotlinx.datetime.LocalDate
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.core.presentation.date.JsDateLocalizer
import me.bookk.designsystem.components.HorizontalDivider
import me.bookk.designsystem.components.TextBlock
import me.bookk.designsystem.components.TintedIcon
import me.bookk.designsystem.resources.WebLocalization
import me.bookk.designsystem.resources.color.ColorToken
import me.bookk.designsystem.resources.color.InitialsAvatarBackground
import me.bookk.designsystem.resources.localized
import me.bookk.designsystem.theme.BodyLargeTextStyle
import me.bookk.designsystem.theme.BodyMediumTextStyle
import me.bookk.designsystem.theme.BodySmallTextStyle
import me.bookk.designsystem.theme.LabelMediumTextStyle
import me.bookk.designsystem.theme.SurfaceCardColor
import me.bookk.designsystem.theme.SurfaceInsetColor
import me.bookk.designsystem.theme.error
import me.bookk.designsystem.theme.secondary
import me.bookk.designsystem.theme.themed
import me.bookk.designsystem.theme.webColors
import me.bookk.site.landing.clients.ClientDemoPerson
import me.bookk.site.landing.clients.ClientDemoPrice
import me.bookk.site.landing.clients.formatted
import me.bookk.site.resources.SiteRes
import org.jetbrains.compose.web.css.CSSSizeValue
import org.jetbrains.compose.web.css.CSSUnit
import org.jetbrains.compose.web.css.LineStyle
import org.jetbrains.compose.web.css.Position
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.css.percent
import org.jetbrains.compose.web.css.px
import org.jetbrains.compose.web.css.rgba
import org.jetbrains.compose.web.dom.Text

private const val STRIPE_ALPHA = 0.6f
private const val STRIPE_GAP_ALPHA = 0.25f
private const val PERIOD_PILL_SHADOW_ALPHA = 0.16
private const val PERCENT = 100
private const val DAY_PATTERN = "d MMMM"
private const val MONTH_PATTERN = "LLLL yyyy"

private val dayFormat = JsDateLocalizer().strict(DAY_PATTERN, respectUserSettings = true)
private val monthFormat = JsDateLocalizer().strict(MONTH_PATTERN, respectUserSettings = true)

val AnalyticsPreviewStyle = CssStyle.base {
    Modifier
        .fillMaxWidth()
        .maxWidth(24.cssRem)
        .gap(1.cssRem)
}

val AnalyticsCardStyle = CssStyle.base {
    Modifier
        .fillMaxWidth()
        .gap(0.75.cssRem)
        .padding(topBottom = 0.875.cssRem, leftRight = 1.cssRem)
        .borderRadius(1.cssRem)
        .backgroundColor(SurfaceCardColor.value())
}

val AnalyticsTitleStyle = CssStyle.base {
    Modifier
        .fontSize(1.375.cssRem)
        .lineHeight(1.27)
        .fontWeight(FontWeight.SemiBold)
        .margin(0.px)
}

val AnalyticsFigureStyle = CssStyle.base {
    Modifier
        .fontSize(1.375.cssRem)
        .lineHeight(1.27)
        .fontWeight(FontWeight.Bold)
        .margin(0.px)
}

val AnalyticsFigureColumnStyle = CssStyle.base {
    Modifier
        .flexGrow(1)
        .flexBasis(0.px)
        .minWidth(0.px)
}

val AnalyticsBarStyle = CssStyle.base {
    Modifier
        .fillMaxWidth()
        .height(2.125.cssRem)
        .position(Position.Relative)
}

val AnalyticsTrackStyle = CssStyle.base {
    Modifier
        .position(Position.Absolute)
        .top(0.5.cssRem)
        .left(0.px)
        .right(0.px)
        .height(1.125.cssRem)
        .borderRadius(5.px)
        .overflow(Overflow.Hidden)
        .backgroundColor(SurfaceInsetColor.value())
}

val AnalyticsEarnedStyle = CssStyle.base {
    Modifier.backgroundColor(colorMode.webColors().actionText)
}

val AnalyticsBookedAheadStyle = CssStyle.base {
    Modifier.styleModifier {
        property("background-image", stripes(colorMode.webColors().actionText))
    }
}

val AnalyticsBarSegmentStyle = CssStyle.base {
    Modifier
        .height(100.percent)
        .flexShrink(0)
}

val AnalyticsBookedAheadEndStyle = CssStyle.base {
    Modifier.borderRadius(topRight = 5.px, bottomRight = 5.px)
}

val AnalyticsMarkerStyle = CssStyle.base {
    Modifier
        .position(Position.Absolute)
        .top(0.px)
        .width(2.px)
        .height(100.percent)
        .backgroundColor(colorMode.webColors().primaryText)
}

val AnalyticsSwatchStyle = CssStyle.base {
    Modifier
        .size(0.75.cssRem)
        .flexShrink(0)
        .borderRadius(4.px)
}

val AnalyticsBadgeStyle = CssStyle.base {
    Modifier
        .size(2.125.cssRem)
        .flexShrink(0)
        .borderRadius(50.percent)
        .border(2.px, LineStyle.Solid, SurfaceCardColor.value())
        .fontSize(0.875.cssRem)
        .fontWeight(FontWeight.SemiBold)
        .styleModifier { property("background-clip", "padding-box") }
}

val AnalyticsOverlappingBadgeStyle = CssStyle.base {
    Modifier.margin(left = (-0.5).cssRem)
}

val AnalyticsPeriodPillStyle = CssStyle.base {
    Modifier
        .alignSelf(AlignSelf.Center)
        .gap(0.25.cssRem)
        .padding(topBottom = 0.375.cssRem, leftRight = 0.75.cssRem)
        .borderRadius(2.cssRem)
        .backgroundColor(SurfaceCardColor.value())
        .boxShadow(
            offsetY = 4.px,
            blurRadius = 12.px,
            color = rgba(0, 0, 0, PERIOD_PILL_SHADOW_ALPHA),
        )
}

@Composable
fun AnalyticsPreview(sample: AnalyticsSample, modifier: Modifier) {
    Box(modifier, contentAlignment = Alignment.Center) {
        Column(
            AnalyticsPreviewStyle
                .toModifier()
                .attrsModifier { attr("aria-hidden", "true") },
        ) {
            RevenueCard(sample)
            TeamCard(sample.team)
            ClientsCard(sample.clients)
            PeriodPill(sample.period)
        }
    }
}

@Composable
private fun RevenueCard(sample: AnalyticsSample) {
    val revenue = sample.revenue
    Column(AnalyticsCardStyle.toModifier()) {
        Column {
            TextBlock(
                SiteRes.strings.site_analytics_sample_revenue_on_track.format(
                    revenue.onTrackFor.text(),
                ),
                AnalyticsTitleStyle.toModifier(),
            )
            TextBlock(
                revenueSubtitle(sample),
                BodySmallTextStyle
                    .toModifier()
                    .secondary(),
            )
        }
        RevenueBar(sample)
        RevenueLegend(revenue)
        HorizontalDivider()
        RevenueFigures(revenue)
    }
}

@Composable
private fun revenueSubtitle(sample: AnalyticsSample): StringDesc {
    val byDate = SiteRes.strings.site_analytics_sample_by_date.format(
        dayFormat.format(sample.periodEnd),
    )
    val comparison = SiteRes.strings.site_analytics_sample_more_than_before.format(
        sample.revenue.moreThanBefore.text(),
    )
    return SiteRes.strings.site_analytics_sample_joined.format(
        byDate.localized(),
        comparison.localized(),
    )
}

@Composable
private fun RevenueBar(sample: AnalyticsSample) {
    val revenue = sample.revenue
    Column(
        Modifier
            .fillMaxWidth()
            .gap(0.125.cssRem),
    ) {
        Box(AnalyticsBarStyle.toModifier()) {
            Row(AnalyticsTrackStyle.toModifier()) {
                Box(
                    AnalyticsBarSegmentStyle
                        .toModifier()
                        .then(AnalyticsEarnedStyle.toModifier())
                        .width(revenue.earnedFraction.asPercent()),
                )
                Box(
                    AnalyticsBarSegmentStyle
                        .toModifier()
                        .then(AnalyticsBookedAheadStyle.toModifier())
                        .then(AnalyticsBookedAheadEndStyle.toModifier())
                        .width(revenue.bookedAheadFraction.asPercent()),
                )
            }
            Box(
                AnalyticsMarkerStyle
                    .toModifier()
                    .left(revenue.previousFraction.asPercent()),
            )
        }
        PreviousPeriodLabel(sample)
    }
}

@Composable
private fun PreviousPeriodLabel(sample: AnalyticsSample) {
    val fraction = sample.revenue.previousFraction
    Row(Modifier.fillMaxWidth()) {
        Box(Modifier.flexGrow(fraction))
        TextBlock(
            SiteRes.strings.site_analytics_sample_joined.format(
                monthFormat.format(sample.previousPeriod),
                sample.revenue.previous.text(),
            ),
            BodySmallTextStyle
                .toModifier()
                .flexShrink(0)
                .secondary(),
        )
        Box(Modifier.flexGrow(1 - fraction))
    }
}

@Composable
private fun RevenueLegend(revenue: SampleRevenue) {
    Column(
        Modifier
            .fillMaxWidth()
            .gap(0.375.cssRem),
    ) {
        LegendRow(
            AnalyticsEarnedStyle.toModifier(),
            SiteRes.strings.site_analytics_sample_earned.desc(),
            revenue.earned.text(),
        )
        LegendRow(
            AnalyticsBookedAheadStyle.toModifier(),
            SiteRes.strings.site_analytics_sample_booked_ahead.format(
                revenue.bookedAheadAppointments,
            ),
            revenue.bookedAhead.text(),
        )
    }
}

@Composable
private fun LegendRow(swatch: Modifier, label: StringDesc, value: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .gap(0.5.cssRem),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            AnalyticsSwatchStyle
                .toModifier()
                .then(swatch),
        )
        TextBlock(
            label,
            BodyMediumTextStyle
                .toModifier()
                .flexGrow(1)
                .minWidth(0.px),
        )
        TextBlock(
            value.desc(),
            BodyMediumTextStyle
                .toModifier()
                .fontWeight(FontWeight.SemiBold),
        )
    }
}

@Composable
private fun RevenueFigures(revenue: SampleRevenue) {
    FigureRow {
        Figure(
            revenue.averageTicket.text(),
            SiteRes.strings.site_analytics_sample_average_ticket.desc(),
        ) {
            FigureNote(
                SiteRes.strings.site_analytics_sample_change_up.format(
                    revenue.averageTicketChange.text(),
                ),
                Modifier.color(ColorToken.Success.themed),
            )
        }
        Figure(
            revenue.upsell.text(),
            SiteRes.strings.site_analytics_sample_upsell.desc(),
        ) {
            FigureNote(
                SiteRes.strings.site_analytics_sample_share_of_visits.format(
                    percentText(revenue.upsellSharePercent),
                ),
                Modifier.secondary(),
            )
        }
        Figure(
            revenue.lost.text(),
            SiteRes.strings.site_analytics_sample_lost.desc(),
            Modifier.error(),
        )
    }
}

@Composable
private fun FigureRow(content: @Composable () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .gap(0.5.cssRem),
    ) {
        content()
    }
}

@Composable
private fun Figure(
    value: String,
    label: StringDesc,
    valueModifier: Modifier = Modifier,
    note: @Composable () -> Unit = {},
) {
    Column(AnalyticsFigureColumnStyle.toModifier()) {
        TextBlock(
            value.desc(),
            AnalyticsFigureStyle
                .toModifier()
                .then(valueModifier),
        )
        TextBlock(
            label,
            BodySmallTextStyle
                .toModifier()
                .secondary(),
        )
        note()
    }
}

@Composable
private fun FigureNote(text: StringDesc, modifier: Modifier) {
    TextBlock(
        text,
        LabelMediumTextStyle
            .toModifier()
            .fontWeight(FontWeight.Medium)
            .then(modifier),
    )
}

@Composable
private fun TeamCard(team: SampleTeam) {
    Column(AnalyticsCardStyle.toModifier()) {
        CardTitle(SiteRes.strings.site_feature_team_title.desc())
        Row(Modifier.gap(0.75.cssRem), verticalAlignment = Alignment.CenterVertically) {
            Row {
                team.people.forEachIndexed { index, person ->
                    InitialsBadge(person, isOverlapping = index > 0)
                }
            }
            TeamSummary(team)
        }
    }
}

@Composable
private fun TeamSummary(team: SampleTeam) {
    Column(Modifier.minWidth(0.px)) {
        TextBlock(
            SiteRes.strings.site_analytics_sample_team_leader.format(
                team.people.first().name.desc().localized(),
                team.topEarnerRevenue.text(),
            ),
            BodyLargeTextStyle
                .toModifier()
                .fontWeight(FontWeight.SemiBold),
        )
        TextBlock(
            SiteRes.strings.site_analytics_sample_team_people_occupancy.format(
                team.people.size,
                percentText(team.occupancyPercent),
            ),
            BodySmallTextStyle
                .toModifier()
                .secondary(),
        )
    }
}

@Composable
private fun InitialsBadge(person: ClientDemoPerson, isOverlapping: Boolean) {
    val overlap = if (isOverlapping) AnalyticsOverlappingBadgeStyle.toModifier() else Modifier
    val tint = ColorToken.PrimaryText.themed
        .toRgb()
        .copyf(alpha = InitialsAvatarBackground.ALPHA)
    Box(
        AnalyticsBadgeStyle
            .toModifier()
            .backgroundColor(SurfaceCardColor.value())
            .styleModifier { property("background-image", "linear-gradient($tint, $tint)") }
            .color(ColorToken.Background.themed)
            .then(overlap),
        contentAlignment = Alignment.Center,
    ) {
        Text(person.initials())
    }
}

@Composable
private fun ClientsCard(clients: SampleClients) {
    Column(AnalyticsCardStyle.toModifier()) {
        CardTitle(SiteRes.strings.site_feature_clients_title.desc())
        FigureRow {
            Figure(
                clients.new.toString(),
                SiteRes.strings.site_analytics_sample_clients_new.desc(),
            )
            Figure(
                percentText(clients.returningSharePercent),
                SiteRes.strings.site_analytics_sample_clients_returning.desc(),
            )
            Figure(
                clients.lost.toString(),
                SiteRes.strings.site_analytics_sample_clients_lost.desc(),
            )
        }
    }
}

@Composable
private fun CardTitle(title: StringDesc) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        TextBlock(
            title,
            AnalyticsTitleStyle
                .toModifier()
                .flexGrow(1),
        )
        TintedIcon(DesignSystem.images.material_chevron_right, ColorToken.SecondaryText)
    }
}

@Composable
private fun PeriodPill(period: LocalDate) {
    Row(AnalyticsPeriodPillStyle.toModifier(), verticalAlignment = Alignment.CenterVertically) {
        TintedIcon(DesignSystem.images.material_chevron_left, ColorToken.PrimaryText)
        Column(
            Modifier.padding(leftRight = 0.75.cssRem),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            TextBlock(
                monthFormat.format(period).desc(),
                BodyMediumTextStyle
                    .toModifier()
                    .fontWeight(FontWeight.SemiBold),
            )
            TextBlock(
                SiteRes.strings.site_analytics_sample_period_month.desc(),
                BodySmallTextStyle
                    .toModifier()
                    .secondary(),
            )
        }
        TintedIcon(DesignSystem.images.material_chevron_right, ColorToken.PrimaryText)
    }
}

@Composable
private fun ClientDemoPrice.text(): String {
    return formatted(WebLocalization.language).localized()
}

@Composable
private fun percentText(percent: Int): String {
    return SiteRes.strings.site_analytics_sample_percent
        .format(percent)
        .localized()
}

@Composable
private fun ClientDemoPerson.initials(): String {
    return name.desc().localized().take(1) + lastName.desc().localized().take(1)
}

private fun Double.asPercent(): CSSSizeValue<CSSUnit.percent> {
    return (this * PERCENT).percent
}

private fun stripes(accent: Color): String {
    val stripe = accent
        .toRgb()
        .copyf(alpha = STRIPE_ALPHA)
    val gap = accent
        .toRgb()
        .copyf(alpha = STRIPE_GAP_ALPHA)
    return "repeating-linear-gradient(135deg, $stripe 0 3px, $gap 3px 8px)"
}
