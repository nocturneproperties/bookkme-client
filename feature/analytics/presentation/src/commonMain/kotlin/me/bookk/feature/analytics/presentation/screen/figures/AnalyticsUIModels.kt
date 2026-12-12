package me.bookk.feature.analytics.presentation.screen.figures

import dev.icerock.moko.resources.desc.StringDesc
import me.bookk.designsystem.resources.color.ColorToken

sealed class UIAnalyticsSection {
    abstract val id: String
}

data class UIAnalyticsHeadlines(
    val items: List<UIAnalyticsHeadline>,
) : UIAnalyticsSection() {
    override val id: String = "headlines"
}

data class UIAnalyticsFootnote(
    val text: StringDesc,
) : UIAnalyticsSection() {
    override val id: String = "footnote"
}

data class UIAnalyticsResolve(
    val text: StringDesc,
    val isVisible: Boolean,
    val onClick: () -> Unit,
)

data class UIAnalyticsChange(
    val text: StringDesc,
    val color: ColorToken,
)

data class UIAnalyticsHeadline(
    val id: String,
    val title: StringDesc,
    val value: StringDesc,
    val change: UIAnalyticsChange?,
    val note: StringDesc?,
)

data class UIAnalyticsFigure(
    val id: String,
    val value: StringDesc,
    val label: StringDesc,
    val note: UIAnalyticsChange?,
    val valueColor: ColorToken,
)

data class UIAnalyticsLegendItem(
    val id: String,
    val label: StringDesc,
    val value: StringDesc,
    val color: ColorToken,
    val isStriped: Boolean,
)

data class UIAnalyticsSegment(
    val id: String,
    val weight: Float,
    val color: ColorToken,
)

data class UIAnalyticsMarker(
    val fraction: Float,
    val label: StringDesc,
)

data class UIAnalyticsRevenue(
    val title: StringDesc,
    val subtitle: StringDesc,
    val earnedFraction: Float,
    val aheadFraction: Float,
    val marker: UIAnalyticsMarker?,
    val earned: UIAnalyticsLegendItem,
    val bookedAhead: UIAnalyticsLegendItem?,
    val figures: List<UIAnalyticsFigure>,
    val summary: StringDesc,
) : UIAnalyticsSection() {
    override val id: String = "revenue"
}

data class UIAnalyticsOutcomes(
    val title: StringDesc,
    val subtitle: StringDesc,
    val segments: List<UIAnalyticsSegment>,
    val legend: List<UIAnalyticsLegendItem>,
    val figures: List<UIAnalyticsFigure>,
    val summary: StringDesc,
    val resolve: UIAnalyticsResolve?,
) : UIAnalyticsSection() {
    override val id: String = "outcomes"
}

data class UIAnalyticsOnline(
    val title: StringDesc,
    val share: Float,
    val shareText: StringDesc,
    val lines: List<StringDesc>,
    val summary: StringDesc,
) : UIAnalyticsSection() {
    override val id: String = "online"
}

data class UIAnalyticsInitials(
    val id: String,
    val text: String,
    val color: ColorToken,
)

data class UIAnalyticsTeamSummary(
    val title: StringDesc,
    val initials: List<UIAnalyticsInitials>,
    val headline: StringDesc,
    val details: StringDesc,
    val onClick: () -> Unit,
) : UIAnalyticsSection() {
    override val id: String = "team"
}

data class UIAnalyticsClientsSummary(
    val title: StringDesc,
    val stats: List<UIAnalyticsStat>,
    val onClick: () -> Unit,
) : UIAnalyticsSection() {
    override val id: String = "clients"
}

data class UIAnalyticsServiceItem(
    val id: String,
    val rank: String,
    val name: StringDesc,
    val share: StringDesc,
    val fraction: Float,
    val details: StringDesc,
    val isFirst: Boolean,
)

data class UIAnalyticsChip(
    val id: String,
    val text: String,
)

data class UIAnalyticsServices(
    val title: StringDesc,
    val subtitle: StringDesc,
    val items: List<UIAnalyticsServiceItem>,
    val notBookedTitle: StringDesc,
    val notBooked: List<UIAnalyticsChip>,
) : UIAnalyticsSection() {
    override val id: String = "services"
}

data class UIAnalyticsWeekday(
    val id: String,
    val label: String,
    val count: String,
    val fraction: Float,
)

data class UIAnalyticsWorkingTime(
    val title: StringDesc,
    val subtitle: StringDesc,
    val bookedLabel: StringDesc,
    val bookedValue: StringDesc,
    val fraction: Float,
    val freeLeft: StringDesc?,
    val weekdaysTitle: StringDesc,
    val weekdays: List<UIAnalyticsWeekday>,
    val summary: StringDesc,
) : UIAnalyticsSection() {
    override val id: String = "working_time"
}

data class UIAnalyticsStat(
    val id: String,
    val value: StringDesc,
    val label: StringDesc,
)

data class UIAnalyticsTeamTotal(
    val title: StringDesc,
    val value: StringDesc,
    val segments: List<UIAnalyticsSegment>,
    val segmentsDescription: StringDesc,
) : UIAnalyticsSection() {
    override val id: String = "total"
}

data class UIAnalyticsTeamMember(
    override val id: String,
    val name: String,
    val label: String?,
    val revenue: StringDesc,
    val share: StringDesc,
    val color: ColorToken,
    val stats: List<UIAnalyticsStat>,
    val onClick: () -> Unit,
) : UIAnalyticsSection()
