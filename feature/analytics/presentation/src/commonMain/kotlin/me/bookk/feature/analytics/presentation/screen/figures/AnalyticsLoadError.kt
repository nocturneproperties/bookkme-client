package me.bookk.feature.analytics.presentation.screen.figures

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import me.bookk.android.feature.analytics.resources.AnalyticsRes
import me.bookk.designsystem.uistate.simple.BannerErrorState
import me.bookk.feature.analytics.domain.api.GetAnalyticsClientDetails
import me.bookk.feature.analytics.domain.api.GetAnalyticsEmployee
import me.bookk.feature.analytics.domain.api.GetAnalyticsLostClientList
import me.bookk.feature.analytics.domain.api.GetAnalyticsOverview
import me.bookk.feature.analytics.domain.api.GetAnalyticsReport
import me.bookk.feature.analytics.domain.api.GetAnalyticsTeam
import me.bookk.feature.analytics.presentation.screen.period.AnalyticsRefreshTrigger

internal fun Throwable.analyticsBannerError(onRetryClick: () -> Unit): BannerErrorState {
    return when (this) {
        is GetAnalyticsReport.Error.AccessDenied,
        is GetAnalyticsTeam.Error.AccessDenied,
        is GetAnalyticsOverview.Error.AccessDenied,
        is GetAnalyticsEmployee.Error.AccessDenied,
        is GetAnalyticsClientDetails.Error.AccessDenied,
        is GetAnalyticsLostClientList.Error.AccessDenied,
        -> BannerErrorState(
            text = AnalyticsRes.strings.analytics_error_access_denied.desc(),
            onRetryClick = onRetryClick,
        )

        else -> BannerErrorState.default(onRetryClick = onRetryClick)
    }
}

internal fun BannerErrorState?.whileRefreshing(
    trigger: AnalyticsRefreshTrigger,
): BannerErrorState? {
    return this?.takeIf { trigger == AnalyticsRefreshTrigger.RETRY }?.retrying()
}

internal fun analyticsLoading(isLoading: Boolean): StringDesc? {
    return if (isLoading) AnalyticsRes.strings.analytics_loading.desc() else null
}
