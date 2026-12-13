package me.bookk.feature.dashboard.presentation.screen.bookinglink

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.FontWeight
import com.varabyte.kobweb.compose.ui.Alignment
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.fontWeight
import com.varabyte.kobweb.compose.ui.modifiers.gap
import com.varabyte.kobweb.compose.ui.modifiers.margin
import com.varabyte.kobweb.silk.style.toModifier
import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import me.bookk.android.feature.dashboard.resources.DashboardRes
import me.bookk.designsystem.components.AppearingItem
import me.bookk.designsystem.components.ButtonLink
import me.bookk.designsystem.components.ButtonLinkVariant
import me.bookk.designsystem.components.Heading
import me.bookk.designsystem.components.HeadingLevel
import me.bookk.designsystem.components.InitialLoadingView
import me.bookk.designsystem.components.TextBlock
import me.bookk.designsystem.components.rememberItemAppearance
import me.bookk.designsystem.theme.BodyLargeTextStyle
import me.bookk.designsystem.theme.HeadlineLargeTextStyle
import me.bookk.designsystem.theme.LeadTextStyle
import me.bookk.designsystem.theme.secondary
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.css.px

@Composable
internal fun BookingLinkScreen(state: BookingLinkState) {
    AppearingItem(
        rememberItemAppearance(),
        state.phase,
        Modifier.gap(1.cssRem),
        Alignment.CenterHorizontally,
    ) {
        when (state.phase) {
            BookingLinkPhase.LOADING -> InitialLoadingView()
            BookingLinkPhase.READY -> ContinueInTelegram(state)
            BookingLinkPhase.NOT_FOUND -> NotFound()
        }
    }
}

@Composable
private fun ContinueInTelegram(state: BookingLinkState) {
    state.linkName?.let { LinkName(it) }
    Message(
        DashboardRes.strings.dashboard_client_link_title.desc(),
        DashboardRes.strings.dashboard_client_link_body.desc(),
    )
    ButtonLink(
        DashboardRes.strings.dashboard_client_link_telegram.desc(),
        state.telegramUrl,
        ButtonLinkVariant.FILLED,
        Modifier.margin(top = 0.5.cssRem),
        opensExternalInPlace = true,
    )
}

@Composable
private fun NotFound() {
    Message(
        DashboardRes.strings.dashboard_client_link_not_found_title.desc(),
        DashboardRes.strings.dashboard_client_link_not_found_body.desc(),
    )
}

@Composable
private fun LinkName(name: StringDesc) {
    TextBlock(
        name,
        BodyLargeTextStyle
            .toModifier()
            .margin(0.px)
            .fontWeight(FontWeight.SemiBold)
            .secondary(),
    )
}

@Composable
private fun Message(title: StringDesc, body: StringDesc) {
    Heading(
        title,
        HeadingLevel.H1,
        HeadlineLargeTextStyle
            .toModifier()
            .margin(0.px),
    )
    TextBlock(
        body,
        LeadTextStyle
            .toModifier()
            .margin(0.px)
            .secondary(),
    )
}
