package me.bookk.feature.analytics.presentation.screen.figures

import dev.icerock.moko.resources.desc.StringDesc
import me.bookk.designsystem.resources.color.ColorToken

data class UIAnalyticsProgress(
    val label: StringDesc,
    val value: StringDesc,
    val fraction: Float,
)

data class UIAnalyticsAction(
    val text: StringDesc,
    val onClick: () -> Unit,
)

data class UIAnalyticsClientRow(
    val id: String,
    val name: StringDesc?,
    val details: StringDesc,
    val value: StringDesc?,
    val valueColor: ColorToken,
    val onClick: () -> Unit,
)

data class UIAnalyticsComparisonRow(
    val id: String,
    val label: StringDesc,
    val first: StringDesc,
    val second: StringDesc,
)

data class UIAnalyticsBar(
    val id: String,
    val label: StringDesc,
    val value: StringDesc,
    val fraction: Float,
)

data class UIAnalyticsHeatmapCell(
    val id: String,
    val alpha: Float,
)

data class UIAnalyticsHeatmapRow(
    val id: String,
    val label: String,
    val cells: List<UIAnalyticsHeatmapCell>,
)

data class UIAnalyticsHeatmapHour(
    val id: String,
    val label: String?,
)

data class UIAnalyticsNewClients(
    val title: StringDesc,
    val subtitle: StringDesc,
    val segments: List<UIAnalyticsSegment>,
    val legend: List<UIAnalyticsLegendItem>,
    val firstVisits: UIAnalyticsProgress,
    val summary: StringDesc,
) : UIAnalyticsSection() {
    override val id: String = "new_clients"
}

data class UIAnalyticsComingBack(
    val title: StringDesc,
    val subtitle: StringDesc,
    val returning: UIAnalyticsProgress,
    val figures: List<UIAnalyticsFigure>,
) : UIAnalyticsSection() {
    override val id: String = "coming_back"
}

data class UIAnalyticsLostClients(
    val title: StringDesc,
    val subtitle: StringDesc,
    val figures: List<UIAnalyticsFigure>,
    val clients: List<UIAnalyticsClientRow>,
    val seeAll: UIAnalyticsAction?,
) : UIAnalyticsSection() {
    override val id: String = "lost_clients"
}

data class UIAnalyticsAccounts(
    val title: StringDesc,
    val subtitle: StringDesc,
    val segments: List<UIAnalyticsSegment>,
    val legend: List<UIAnalyticsLegendItem>,
    val firstHeader: StringDesc,
    val secondHeader: StringDesc,
    val rows: List<UIAnalyticsComparisonRow>,
    val note: StringDesc,
    val summary: StringDesc,
) : UIAnalyticsSection() {
    override val id: String = "accounts"
}

data class UIAnalyticsClientList(
    override val id: String,
    val title: StringDesc,
    val subtitle: StringDesc,
    val clients: List<UIAnalyticsClientRow>,
) : UIAnalyticsSection()

data class UIAnalyticsHeatmap(
    val title: StringDesc,
    val subtitle: StringDesc,
    val color: ColorToken,
    val rows: List<UIAnalyticsHeatmapRow>,
    val hours: List<UIAnalyticsHeatmapHour>,
    val fewer: StringDesc,
    val more: StringDesc,
    val legendAlphas: List<Float>,
    val summary: StringDesc,
) : UIAnalyticsSection() {
    override val id: String = "heatmap"
}

data class UIAnalyticsLeadTime(
    val title: StringDesc,
    val subtitle: StringDesc,
    val bars: List<UIAnalyticsBar>,
) : UIAnalyticsSection() {
    override val id: String = "lead_time"
}
