package me.bookk.feature.analytics.presentation.screen.figures

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.icerock.moko.resources.compose.localized
import dev.icerock.moko.resources.desc.StringDesc
import me.bookk.designsystem.components.AppCard
import me.bookk.designsystem.resources.color.InitialsAvatarBackground
import me.bookk.designsystem.resources.color.themed
import me.bookk.designsystem.theme.color.LocalColors
import me.bookk.designsystem.theme.typography.primary
import me.bookk.designsystem.theme.typography.secondary

private const val OUTCOME_LEGEND_SLOTS = 6
private const val PILL_ALPHA = 0.14f
private const val RESOLVE_BACKGROUND_ALPHA = 0.1f

@Composable
internal fun AnalyticsSection(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    AppCard(
        modifier = modifier.fillMaxWidth(),
        onClick = onClick ?: {},
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content,
        )
    }
}

@Composable
internal fun SectionTitle(title: StringDesc, subtitle: StringDesc?, showsChevron: Boolean = false) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                modifier = Modifier.weight(1f),
                text = title.localized(),
                style = MaterialTheme.typography.titleLarge.primary(),
                fontWeight = FontWeight.SemiBold,
            )
            if (showsChevron) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                    contentDescription = null,
                    tint = LocalColors.current.secondaryText,
                )
            }
        }
        subtitle?.let {
            Text(text = it.localized(), style = MaterialTheme.typography.bodySmall.secondary())
        }
    }
}

@Composable
internal fun ChangePill(change: UIAnalyticsChange?) {
    val shownChange = rememberLatest(change)
    val color = shownChange?.color?.themed ?: LocalColors.current.secondaryText
    Fading(isShown = change != null) {
        Text(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(color.copy(alpha = PILL_ALPHA))
                .padding(horizontal = 6.dp, vertical = 2.dp),
            text = shownChange?.text?.localized().orEmpty(),
            style = MaterialTheme.typography.bodySmall.copy(color = color),
        )
    }
}

@Composable
internal fun HeadlineGrid(headlines: List<UIAnalyticsHeadline>, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        headlines.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { HeadlineCard(it, Modifier.weight(1f)) }
                if (row.size == 1) Box(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun HeadlineCard(headline: UIAnalyticsHeadline, modifier: Modifier = Modifier) {
    AppCard(modifier = modifier) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = headline.title.localized(),
                style = MaterialTheme.typography.bodySmall.secondary(),
            )
            NumericText(
                text = headline.value.localized(),
                style = MaterialTheme.typography.headlineSmall.primary(),
                fontWeight = FontWeight.Bold,
            )
            ChangePill(headline.change)
            FadingSlot(headline.note) {
                Text(text = it.localized(), style = MaterialTheme.typography.labelSmall.secondary())
            }
        }
    }
}

@Composable
internal fun LegendRow(
    item: UIAnalyticsLegendItem,
    modifier: Modifier = Modifier,
    isValueStrong: Boolean = true,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Swatch(color = item.color.themed, isStriped = item.isStriped)
        Text(
            modifier = Modifier.weight(1f),
            text = item.label.localized(),
            style = MaterialTheme.typography.bodyMedium.primary(),
        )
        NumericText(
            text = item.value.localized(),
            style = if (isValueStrong) {
                MaterialTheme.typography.bodyMedium.primary()
            } else {
                MaterialTheme.typography.bodyMedium.secondary()
            },
            fontWeight = if (isValueStrong) FontWeight.SemiBold else FontWeight.Normal,
        )
    }
}

@Composable
internal fun FigureRow(figures: List<UIAnalyticsFigure>) {
    HorizontalDivider(color = LocalColors.current.divider, thickness = 0.5.dp)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        figures.forEach { figure ->
            Column(modifier = Modifier.weight(1f)) {
                NumericText(
                    text = figure.value.localized(),
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = figure.valueColor.themed,
                    ),
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = figure.label.localized(),
                    style = MaterialTheme.typography.bodySmall.secondary(),
                )
                FadingSlot(figure.note) {
                    Text(
                        text = it.text.localized(),
                        style = MaterialTheme.typography.labelMedium.copy(color = it.color.themed),
                    )
                }
            }
        }
    }
}

@Composable
internal fun RevenueSection(revenue: UIAnalyticsRevenue) {
    AnalyticsSection {
        RevenueTitle(revenue.title, revenue.subtitle)
        RevenueBar(revenue)
        RevenueLegend(revenue)
        FigureRow(revenue.figures)
    }
}

@Composable
private fun RevenueTitle(title: StringDesc, subtitle: StringDesc) {
    Column {
        NumericText(
            text = title.localized(),
            style = MaterialTheme.typography.titleLarge.primary(),
            fontWeight = FontWeight.SemiBold,
        )
        AnimatedContent(
            targetState = subtitle,
            transitionSpec = {
                fadeIn(analyticsMotion()) togetherWith fadeOut(analyticsMotion()) using null
            },
            label = "revenue subtitle",
        ) {
            Text(text = it.localized(), style = MaterialTheme.typography.bodySmall.secondary())
        }
    }
}

@Composable
private fun RevenueLegend(revenue: UIAnalyticsRevenue) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        LegendRow(revenue.earned)
        LegendSlot(item = revenue.bookedAhead, placeholder = revenue.earned)
    }
}

@Composable
private fun LegendSlot(
    item: UIAnalyticsLegendItem?,
    placeholder: UIAnalyticsLegendItem,
    modifier: Modifier = Modifier,
    isValueStrong: Boolean = true,
) {
    val shownItem = rememberLatest(item) ?: placeholder
    Fading(isShown = item != null, modifier = modifier) {
        LegendRow(item = shownItem, isValueStrong = isValueStrong)
    }
}

@Composable
internal fun OutcomesSection(outcomes: UIAnalyticsOutcomes) {
    AnalyticsSection {
        SectionTitle(outcomes.title, outcomes.subtitle)
        SegmentedBar(outcomes.segments, outcomes.summary)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            (0 until maxOf(outcomes.legend.size, OUTCOME_LEGEND_SLOTS)).chunked(2).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    row.forEach {
                        LegendSlot(
                            item = outcomes.legend.getOrNull(it),
                            placeholder = outcomes.legend.first(),
                            modifier = Modifier.weight(1f),
                            isValueStrong = false,
                        )
                    }
                    if (row.size == 1) Box(Modifier.weight(1f))
                }
            }
        }
        FigureRow(outcomes.figures)
        outcomes.resolve?.let { ResolveButton(it) }
    }
}

@Composable
private fun ResolveButton(resolve: UIAnalyticsResolve) {
    val accent = LocalColors.current.actionText
    Fading(isShown = resolve.isVisible) {
        Button(
            modifier = Modifier.heightIn(min = 48.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = accent.copy(alpha = RESOLVE_BACKGROUND_ALPHA),
                contentColor = accent,
            ),
            shape = MaterialTheme.shapes.large,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            onClick = resolve.onClick.whenShown(),
        ) {
            Text(text = resolve.text.localized(), style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
internal fun OnlineSection(online: UIAnalyticsOnline) {
    AnalyticsSection {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ShareRing(online.share, online.shareText, online.summary)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = online.title.localized(),
                    style = MaterialTheme.typography.titleMedium.primary(),
                    fontWeight = FontWeight.SemiBold,
                )
                FadingSlots(online.lines) {
                    Text(
                        text = it.localized(),
                        style = MaterialTheme.typography.bodySmall.secondary(),
                    )
                }
            }
        }
    }
}

@Composable
internal fun TeamSummarySection(team: UIAnalyticsTeamSummary) {
    AnalyticsSection(onClick = team.onClick) {
        SectionTitle(team.title, subtitle = null, showsChevron = true)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(horizontalArrangement = Arrangement.spacedBy((-8).dp)) {
                team.initials.forEach { InitialsBadge(it) }
            }
            Column(modifier = Modifier.padding(start = 12.dp)) {
                Text(
                    text = team.headline.localized(),
                    style = MaterialTheme.typography.bodyLarge.primary(),
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = team.details.localized(),
                    style = MaterialTheme.typography.bodySmall.secondary(),
                )
            }
        }
    }
}

@Composable
internal fun ClientsSummarySection(clients: UIAnalyticsClientsSummary) {
    AnalyticsSection(onClick = clients.onClick) {
        SectionTitle(clients.title, subtitle = null, showsChevron = true)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            clients.stats.forEach { ClientStat(it, Modifier.weight(1f)) }
        }
    }
}

@Composable
private fun ClientStat(stat: UIAnalyticsStat, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        NumericText(
            text = stat.value.localized(),
            style = MaterialTheme.typography.titleLarge.primary(),
            fontWeight = FontWeight.Bold,
        )
        Text(text = stat.label.localized(), style = MaterialTheme.typography.bodySmall.secondary())
    }
}

@Composable
private fun InitialsBadge(initials: UIAnalyticsInitials, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(LocalColors.current.elevated)
            .padding(2.dp)
            .clip(CircleShape)
            .background(
                LocalColors.current.primaryText.copy(alpha = InitialsAvatarBackground.ALPHA),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = initials.text,
            style = MaterialTheme.typography.labelLarge.copy(
                color = LocalColors.current.background,
            ),
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
internal fun ServicesSection(services: UIAnalyticsServices) {
    AnalyticsSection {
        SectionTitle(services.title, services.subtitle)
        FadingSlots(services.items) { ServiceRow(it) }
        FadingSlot(services.notBooked.takeIf { it.isNotEmpty() }) {
            NotBookedServices(services.notBookedTitle, it)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NotBookedServices(title: StringDesc, chips: List<UIAnalyticsChip>) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        HorizontalDivider(color = LocalColors.current.divider, thickness = 0.5.dp)
        Text(text = title.localized(), style = MaterialTheme.typography.bodySmall.secondary())
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            chips.forEach {
                Text(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(LocalColors.current.background)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    text = it.text,
                    style = MaterialTheme.typography.bodySmall.primary(),
                )
            }
        }
    }
}

@Composable
private fun ServiceRow(item: UIAnalyticsServiceItem) {
    val accent = LocalColors.current.actionText
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(MaterialTheme.shapes.small)
                .background(if (item.isFirst) accent else accent.copy(alpha = PILL_ALPHA)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = item.rank,
                style = MaterialTheme.typography.titleSmall.copy(
                    color = if (item.isFirst) LocalColors.current.onAction else accent,
                ),
                fontWeight = FontWeight.Bold,
            )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row {
                Text(
                    modifier = Modifier.weight(1f),
                    text = item.name.localized(),
                    style = MaterialTheme.typography.bodyLarge.primary(),
                )
                Text(
                    text = item.share.localized(),
                    style = MaterialTheme.typography.bodyLarge.primary(),
                    fontWeight = FontWeight.SemiBold,
                )
            }
            ProgressLine(item.fraction)
            Text(
                text = item.details.localized(),
                style = MaterialTheme.typography.bodySmall.secondary(),
            )
        }
    }
}

@Composable
internal fun WorkingTimeSection(workingTime: UIAnalyticsWorkingTime) {
    AnalyticsSection {
        SectionTitle(workingTime.title, workingTime.subtitle)
        val description = workingTime.summary.localized()
        Column(
            modifier = Modifier.semantics { contentDescription = description },
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row {
                Text(
                    modifier = Modifier.weight(1f),
                    text = workingTime.bookedLabel.localized(),
                    style = MaterialTheme.typography.bodyMedium.primary(),
                )
                Text(
                    text = workingTime.bookedValue.localized(),
                    style = MaterialTheme.typography.bodyMedium.primary(),
                    fontWeight = FontWeight.SemiBold,
                )
            }
            ProgressLine(workingTime.fraction, height = 10.dp)
            FadingSlot(workingTime.freeLeft) {
                Text(text = it.localized(), style = MaterialTheme.typography.bodySmall.secondary())
            }
        }
        HorizontalDivider(color = LocalColors.current.divider, thickness = 0.5.dp)
        Text(
            text = workingTime.weekdaysTitle.localized(),
            style = MaterialTheme.typography.bodySmall.secondary(),
        )
        WeekdayBars(workingTime.weekdays)
    }
}

@Composable
internal fun Footnote(text: StringDesc) {
    Text(
        modifier = Modifier.padding(horizontal = 4.dp),
        text = text.localized(),
        style = MaterialTheme.typography.bodySmall.secondary(),
    )
}
