package me.bookk.feature.analytics.presentation.screen.figures

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.icerock.moko.resources.compose.localized
import me.bookk.designsystem.resources.color.themed
import me.bookk.designsystem.theme.color.LocalColors
import me.bookk.designsystem.theme.typography.primary
import me.bookk.designsystem.theme.typography.secondary

@Composable
internal fun TeamTotalSection(total: UIAnalyticsTeamTotal) {
    AnalyticsSection {
        Column {
            Text(
                text = total.title.localized(),
                style = MaterialTheme.typography.bodySmall.secondary(),
            )
            Text(
                text = total.value.localized(),
                style = MaterialTheme.typography.headlineMedium.primary(),
                fontWeight = FontWeight.Bold,
            )
        }
        FadingSlot(total.segments.takeIf { it.isNotEmpty() }) {
            SegmentedBar(it, total.segmentsDescription, height = 20.dp)
        }
    }
}

@Composable
internal fun TeamMemberSection(member: UIAnalyticsTeamMember) {
    AnalyticsSection(onClick = member.onClick) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(member.color.themed),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = member.name,
                    style = MaterialTheme.typography.bodyLarge.primary(),
                    fontWeight = FontWeight.SemiBold,
                )
                FadingSlot(member.label) {
                    Text(text = it, style = MaterialTheme.typography.bodySmall.secondary())
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = member.revenue.localized(),
                    style = MaterialTheme.typography.bodyLarge.primary(),
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = member.share.localized(),
                    style = MaterialTheme.typography.bodySmall.secondary(),
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = null,
                tint = LocalColors.current.secondaryText,
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.small)
                .background(LocalColors.current.background)
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            member.stats.forEach { StatCell(it, Modifier.weight(1f)) }
        }
    }
}

@Composable
private fun StatCell(stat: UIAnalyticsStat, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            text = stat.value.localized(),
            style = MaterialTheme.typography.bodyLarge.primary(),
            fontWeight = FontWeight.SemiBold,
        )
        Text(text = stat.label.localized(), style = MaterialTheme.typography.labelSmall.secondary())
    }
}
