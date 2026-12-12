package me.bookk.feature.analytics.presentation.screen.figures

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.icerock.moko.resources.compose.localized
import me.bookk.designsystem.resources.color.themed
import me.bookk.designsystem.theme.color.LocalColors
import me.bookk.designsystem.theme.typography.primary
import me.bookk.designsystem.theme.typography.secondary

private const val ACTION_BACKGROUND_ALPHA = 0.1f
private const val COMPARISON_LABEL_WEIGHT = 1.4f

@Composable
internal fun NewClientsSection(section: UIAnalyticsNewClients) {
    AnalyticsSection {
        SectionTitle(section.title, section.subtitle)
        SegmentedBar(section.segments, section.summary)
        Legend(section.legend)
        AnalyticsDivider()
        StatLine(section.firstVisits)
    }
}

@Composable
internal fun ComingBackSection(section: UIAnalyticsComingBack) {
    AnalyticsSection {
        SectionTitle(section.title, section.subtitle)
        ProgressBlock(section.returning)
        FigureRow(section.figures)
    }
}

@Composable
internal fun LostClientsSection(section: UIAnalyticsLostClients) {
    AnalyticsSection {
        SectionTitle(section.title, section.subtitle)
        FigureRow(section.figures)
        ClientRows(section.clients)
        FadingSlot(section.seeAll) { SeeAllButton(it) }
    }
}

@Composable
internal fun AccountsSection(section: UIAnalyticsAccounts) {
    AnalyticsSection {
        SectionTitle(section.title, section.subtitle)
        SegmentedBar(section.segments, section.summary)
        Legend(section.legend)
        AnalyticsDivider()
        ComparisonTable(section)
        Text(
            text = section.note.localized(),
            style = MaterialTheme.typography.bodySmall.secondary(),
        )
    }
}

@Composable
internal fun ClientListSection(section: UIAnalyticsClientList) {
    AnalyticsSection {
        SectionTitle(section.title, section.subtitle)
        ClientRows(section.clients)
    }
}

@Composable
internal fun HeatmapSection(section: UIAnalyticsHeatmap) {
    val description = section.summary.localized()
    AnalyticsSection {
        SectionTitle(section.title, section.subtitle)
        Column(
            modifier = Modifier.clearAndSetSemantics { contentDescription = description },
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            section.rows.forEach { HeatmapRow(it, section.color.themed) }
            HeatmapHours(section.hours)
        }
        HeatmapLegend(section)
    }
}

@Composable
internal fun LeadTimeSection(section: UIAnalyticsLeadTime) {
    AnalyticsSection {
        SectionTitle(section.title, section.subtitle)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            section.bars.forEach { LeadTimeBar(it) }
        }
    }
}

@Composable
private fun AnalyticsDivider() {
    HorizontalDivider(color = LocalColors.current.divider, thickness = 0.5.dp)
}

@Composable
private fun Legend(items: List<UIAnalyticsLegendItem>) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        items.forEach { LegendRow(it, isValueStrong = false) }
    }
}

@Composable
private fun StatLine(stat: UIAnalyticsStat) {
    Row {
        Text(
            modifier = Modifier.weight(1f),
            text = stat.label.localized(),
            style = MaterialTheme.typography.bodyMedium.primary(),
        )
        NumericText(
            text = stat.value.localized(),
            style = MaterialTheme.typography.bodyMedium.primary(),
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun ProgressBlock(progress: UIAnalyticsProgress) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row {
            Text(
                modifier = Modifier.weight(1f),
                text = progress.label.localized(),
                style = MaterialTheme.typography.bodyMedium.primary(),
            )
            NumericText(
                text = progress.value.localized(),
                style = MaterialTheme.typography.bodyMedium.primary(),
                fontWeight = FontWeight.SemiBold,
            )
        }
        ProgressLine(progress.fraction, height = 8.dp)
    }
}

@Composable
private fun ClientRows(clients: List<UIAnalyticsClientRow>) {
    Column {
        FadingSlots(clients) { ClientRow(it, isFirst = it == clients.firstOrNull()) }
    }
}

@Composable
internal fun ClientRow(client: UIAnalyticsClientRow, isFirst: Boolean) {
    Column {
        if (!isFirst) AnalyticsDivider()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .clickable(onClick = client.onClick.whenShown())
                .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ClientRowText(client, Modifier.weight(1f))
            ClientRowEnd(client)
        }
    }
}

@Composable
private fun ClientRowText(client: UIAnalyticsClientRow, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        client.name?.let {
            Text(text = it.localized(), style = MaterialTheme.typography.bodyLarge.primary())
        }
        Text(
            text = client.details.localized(),
            style = MaterialTheme.typography.bodySmall.secondary(),
        )
    }
}

@Composable
private fun ClientRowEnd(client: UIAnalyticsClientRow) {
    if (client.value != null) {
        Text(
            text = client.value.localized(),
            style = MaterialTheme.typography.bodyLarge.copy(color = client.valueColor.themed),
            fontWeight = FontWeight.SemiBold,
        )
    } else {
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
            contentDescription = null,
            tint = LocalColors.current.secondaryText,
        )
    }
}

@Composable
private fun SeeAllButton(action: UIAnalyticsAction) {
    val accent = LocalColors.current.actionText
    Button(
        modifier = Modifier.heightIn(min = 40.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = accent.copy(alpha = ACTION_BACKGROUND_ALPHA),
            contentColor = accent,
        ),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
        onClick = action.onClick.whenShown(),
    ) {
        Text(text = action.text.localized(), style = MaterialTheme.typography.titleSmall)
    }
}

@Composable
private fun ComparisonTable(section: UIAnalyticsAccounts) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row {
            Spacer(Modifier.weight(COMPARISON_LABEL_WEIGHT))
            ComparisonHeader(section.firstHeader.localized(), Modifier.weight(1f))
            ComparisonHeader(section.secondHeader.localized(), Modifier.weight(1f))
        }
        section.rows.forEach { ComparisonRow(it) }
    }
}

@Composable
private fun ComparisonHeader(text: String, modifier: Modifier = Modifier) {
    Text(modifier = modifier, text = text, style = MaterialTheme.typography.bodySmall.secondary())
}

@Composable
private fun ComparisonRow(row: UIAnalyticsComparisonRow) {
    Row {
        Text(
            modifier = Modifier.weight(COMPARISON_LABEL_WEIGHT),
            text = row.label.localized(),
            style = MaterialTheme.typography.bodyMedium.primary(),
        )
        listOf(row.first, row.second).forEach {
            NumericText(
                modifier = Modifier.weight(1f),
                text = it.localized(),
                style = MaterialTheme.typography.bodyMedium.primary(),
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun HeatmapRow(row: UIAnalyticsHeatmapRow, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            modifier = Modifier.width(32.dp),
            text = row.label,
            style = MaterialTheme.typography.labelSmall.secondary(),
        )
        row.cells.forEach {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(18.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(color.copy(alpha = it.alpha)),
            )
        }
    }
}

@Composable
private fun HeatmapHours(hours: List<UIAnalyticsHeatmapHour>) {
    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        Spacer(Modifier.width(32.dp))
        hours.forEach {
            Text(
                modifier = Modifier.weight(1f),
                text = it.label.orEmpty(),
                style = MaterialTheme.typography.labelSmall.secondary(),
                textAlign = TextAlign.Start,
                softWrap = false,
            )
        }
    }
}

@Composable
private fun HeatmapLegend(section: UIAnalyticsHeatmap) {
    val color = section.color.themed
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = section.fewer.localized(),
            style = MaterialTheme.typography.labelSmall.secondary(),
        )
        section.legendAlphas.forEach {
            Box(
                modifier = Modifier
                    .size(width = 16.dp, height = 10.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(color.copy(alpha = it)),
            )
        }
        Text(
            text = section.more.localized(),
            style = MaterialTheme.typography.labelSmall.secondary(),
        )
    }
}

@Composable
private fun LeadTimeBar(bar: UIAnalyticsBar) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            modifier = Modifier.width(96.dp),
            text = bar.label.localized(),
            style = MaterialTheme.typography.bodySmall.primary(),
        )
        ProgressLine(bar.fraction, Modifier.weight(1f), height = 8.dp)
        Text(
            modifier = Modifier.width(40.dp),
            text = bar.value.localized(),
            style = MaterialTheme.typography.bodySmall.secondary(),
            textAlign = TextAlign.End,
        )
    }
}
