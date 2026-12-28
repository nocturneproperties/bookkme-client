package me.bookk.feature.dashboard.presentation.screen.clienthome

import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import com.varabyte.kobweb.compose.css.AlignSelf
import com.varabyte.kobweb.compose.css.BoxSizing
import com.varabyte.kobweb.compose.css.FontWeight
import com.varabyte.kobweb.compose.css.WhiteSpace
import com.varabyte.kobweb.compose.foundation.layout.Arrangement
import com.varabyte.kobweb.compose.foundation.layout.Box
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.foundation.layout.Row
import com.varabyte.kobweb.compose.foundation.layout.Spacer
import com.varabyte.kobweb.compose.ui.Alignment
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.alignSelf
import com.varabyte.kobweb.compose.ui.modifiers.backgroundColor
import com.varabyte.kobweb.compose.ui.modifiers.borderRadius
import com.varabyte.kobweb.compose.ui.modifiers.boxSizing
import com.varabyte.kobweb.compose.ui.modifiers.display
import com.varabyte.kobweb.compose.ui.modifiers.fillMaxWidth
import com.varabyte.kobweb.compose.ui.modifiers.flexGrow
import com.varabyte.kobweb.compose.ui.modifiers.flexShrink
import com.varabyte.kobweb.compose.ui.modifiers.fontWeight
import com.varabyte.kobweb.compose.ui.modifiers.gap
import com.varabyte.kobweb.compose.ui.modifiers.lineHeight
import com.varabyte.kobweb.compose.ui.modifiers.margin
import com.varabyte.kobweb.compose.ui.modifiers.maxWidth
import com.varabyte.kobweb.compose.ui.modifiers.minHeight
import com.varabyte.kobweb.compose.ui.modifiers.minWidth
import com.varabyte.kobweb.compose.ui.modifiers.padding
import com.varabyte.kobweb.compose.ui.modifiers.size
import com.varabyte.kobweb.compose.ui.modifiers.whiteSpace
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.toModifier
import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.android.feature.dashboard.resources.DashboardRes
import me.bookk.designsystem.components.AppCard
import me.bookk.designsystem.components.Avatar
import me.bookk.designsystem.components.BannerErrorView
import me.bookk.designsystem.components.CardButton
import me.bookk.designsystem.components.EmptyStateView
import me.bookk.designsystem.components.Heading
import me.bookk.designsystem.components.HeadingLevel
import me.bookk.designsystem.components.HorizontalDivider
import me.bookk.designsystem.components.IconButton
import me.bookk.designsystem.components.InitialLoadingView
import me.bookk.designsystem.components.ListRowButton
import me.bookk.designsystem.components.NumberedSteps
import me.bookk.designsystem.components.StatusDot
import me.bookk.designsystem.components.TextBlock
import me.bookk.designsystem.components.TextButton
import me.bookk.designsystem.components.TintedIcon
import me.bookk.designsystem.components.fillScreenHeight
import me.bookk.designsystem.components.maxLines
import me.bookk.designsystem.resources.color.ColorToken
import me.bookk.designsystem.theme.BodyLargeTextStyle
import me.bookk.designsystem.theme.BodyMediumTextStyle
import me.bookk.designsystem.theme.BodySmallTextStyle
import me.bookk.designsystem.theme.HeadlineLargeTextStyle
import me.bookk.designsystem.theme.LeadTextStyle
import me.bookk.designsystem.theme.TitleMediumTextStyle
import me.bookk.designsystem.theme.active
import me.bookk.designsystem.theme.secondary
import me.bookk.designsystem.theme.themed
import me.bookk.designsystem.uistate.ButtonState
import me.bookk.designsystem.uistate.ListState
import me.bookk.designsystem.uistate.simple.BannerErrorState
import org.jetbrains.compose.web.css.DisplayStyle
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.css.px
import org.jetbrains.compose.web.dom.Div

private const val TITLE_FONT_SIZE = "clamp(1.5rem, 8.2vw, 2rem)"
private const val UPCOMING_BOOKING_LINES = 2
private const val UPCOMING_BOOKING_NAME_LINE_HEIGHT = 1.5
private const val UPCOMING_BOOKING_TIME_LINE_HEIGHT = 1.43
private const val SAVED_BUSINESS_COLUMNS = 2
private const val SAVED_BUSINESS_NAME_LINES = 2
private const val SAVED_BUSINESS_NAME_LINE_HEIGHT = 1.3
private const val SAVED_BUSINESS_SUBTITLE_LINES = 2
private const val SAVED_BUSINESS_SUBTITLE_LINE_HEIGHT = 1.43

private val ClientHomeModifier = Modifier
    .fillMaxWidth()
    .maxWidth(40.cssRem)
    .fillScreenHeight()
    .boxSizing(BoxSizing.BorderBox)
    .padding(top = 0.5.cssRem, bottom = 1.5.cssRem, leftRight = 1.cssRem)
    .gap(1.25.cssRem)

private val SectionModifier = Modifier
    .fillMaxWidth()
    .flexShrink(0)
    .gap(0.25.cssRem)

private val TitledSectionModifier = SectionModifier.margin(top = (-1).cssRem)

private val SavedBusinessGridModifier = Modifier
    .fillMaxWidth()
    .display(DisplayStyle.Grid)
    .gap(0.75.cssRem)
    .styleModifier {
        property("grid-template-columns", "repeat($SAVED_BUSINESS_COLUMNS, minmax(0, 1fr))")
    }

@Composable
internal fun ClientHomeScreen(state: ClientHomeState) {
    Column(ClientHomeModifier) {
        if (state.isLoading) {
            InitialLoadingView(Modifier.flexGrow(1))
        } else {
            LoadedContent(state)
        }
    }
}

@Composable
private fun LoadedContent(state: ClientHomeState) {
    if (state.hasNoBusiness) {
        TitleRow(DashboardRes.strings.dashboard_client_home_empty_title.desc(), state)
        NoBusinessYet()
    } else if (state.showsBookAgain) {
        TitleRow(DashboardRes.strings.dashboard_client_home_book_again.desc(), state)
        BookAgainSection(state)
        UpcomingSection(state)
    } else {
        TitleRow(DashboardRes.strings.dashboard_client_home_upcoming.desc(), state)
        Column(TitledSectionModifier) {
            SectionLinkRow(state.allBookingsButton)
            UpcomingBookings(state)
        }
    }
}

@Composable
private fun TitleRow(title: StringDesc, state: ClientHomeState) {
    Row(
        Modifier
            .fillMaxWidth()
            .flexShrink(0)
            .gap(0.5.cssRem),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Heading(
            title,
            HeadingLevel.H1,
            HeadlineLargeTextStyle
                .toModifier()
                .flexGrow(1)
                .minWidth(0.px)
                .fontWeight(FontWeight.ExtraBold)
                .margin(0.px)
                .styleModifier { property("font-size", TITLE_FONT_SIZE) },
        )
        SettingsButton(state)
    }
}

@Composable
private fun SettingsButton(state: ClientHomeState) {
    IconButton(
        onClick = { state.settingsButton.onClick?.invoke() },
        description = state.settingsButton.text,
        modifier = Modifier
            .size(2.75.cssRem)
            .minWidth(2.75.cssRem)
            .flexShrink(0)
            .backgroundColor(ColorToken.Elevated.themed),
    ) {
        val initials = state.profileInitials.orEmpty()
        if (initials.isEmpty() && state.profilePhotoUrl == null) {
            TintedIcon(DesignSystem.images.material_settings, ColorToken.PrimaryText)
        } else {
            Avatar(initials, state.profilePhotoUrl)
        }
    }
}

@Composable
private fun NoBusinessYet() {
    TextBlock(
        DashboardRes.strings.dashboard_client_home_empty_body.desc(),
        LeadTextStyle
            .toModifier()
            .secondary(),
    )
    NumberedSteps(
        listOf(
            DashboardRes.strings.dashboard_client_home_empty_step_link.desc(),
            DashboardRes.strings.dashboard_client_home_empty_step_pick.desc(),
            DashboardRes.strings.dashboard_client_home_empty_step_confirm.desc(),
        ),
    )
}

@Composable
private fun BookAgainSection(state: ClientHomeState) {
    Column(TitledSectionModifier) {
        SectionLinkRow(state.allBusinessesButton)
        ListContent(state.businesses) {
            Div(SavedBusinessGridModifier.toAttrs()) {
                state.firstBusinesses.forEach { key(it.id) { SavedBusinessCard(it) } }
            }
        }
    }
}

@Composable
private fun SavedBusinessCard(item: SavedBusinessItem) {
    CardButton(
        onClick = item.onClick,
        modifier = Modifier
            .display(DisplayStyle.Flex)
            .minHeight(11.cssRem)
            .padding(1.cssRem),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .minWidth(0.px)
                .alignSelf(AlignSelf.Stretch)
                .gap(0.75.cssRem),
        ) {
            Avatar(
                item.initials,
                item.logoUrl,
                Modifier
                    .size(3.cssRem)
                    .borderRadius(0.875.cssRem),
            )
            SavedBusinessText(item)
            Spacer()
            BookAction()
        }
    }
}

@Composable
private fun SavedBusinessText(item: SavedBusinessItem) {
    Column(Modifier.gap(0.125.cssRem)) {
        TextBlock(
            item.name.desc(),
            BodyLargeTextStyle
                .toModifier()
                .fontWeight(FontWeight.SemiBold)
                .margin(0.px)
                .maxLines(SAVED_BUSINESS_NAME_LINES, SAVED_BUSINESS_NAME_LINE_HEIGHT),
        )
        TextBlock(
            item.subtitle,
            BodyMediumTextStyle
                .toModifier()
                .margin(0.px)
                .maxLines(SAVED_BUSINESS_SUBTITLE_LINES, SAVED_BUSINESS_SUBTITLE_LINE_HEIGHT)
                .secondary(),
        )
    }
}

@Composable
private fun BookAction() {
    Row(Modifier.gap(0.125.cssRem), verticalAlignment = Alignment.CenterVertically) {
        TextBlock(
            DashboardRes.strings.dashboard_client_home_book.desc(),
            BodyLargeTextStyle
                .toModifier()
                .fontWeight(FontWeight.SemiBold)
                .margin(0.px)
                .active(),
        )
        TintedIcon(
            DesignSystem.images.material_chevron_right,
            ColorToken.ActionText,
            Modifier.size(1.cssRem),
        )
    }
}

@Composable
private fun UpcomingSection(state: ClientHomeState) {
    Column(SectionModifier) {
        Row(
            Modifier
                .fillMaxWidth()
                .minHeight(2.75.cssRem),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Heading(
                DashboardRes.strings.dashboard_client_home_upcoming.desc(),
                HeadingLevel.H2,
                TitleMediumTextStyle
                    .toModifier()
                    .margin(0.px),
            )
            Spacer()
            SectionLink(state.allBookingsButton)
        }
        UpcomingBookings(state)
    }
}

@Composable
private fun SectionLinkRow(button: ButtonState) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        SectionLink(button)
    }
}

@Composable
private fun SectionLink(button: ButtonState) {
    TextButton(
        button,
        Modifier
            .flexShrink(0)
            .padding(topBottom = 0.5.cssRem, leftRight = 0.25.cssRem)
            .fontWeight(FontWeight.SemiBold),
    )
}

@Composable
private fun UpcomingBookings(state: ClientHomeState) {
    val emptyState = state.upcoming.emptyState
    if (state.hasNoUpcomingBookings && emptyState != null) EmptyStateView(emptyState)
    ListContent(state.upcoming) { bookings ->
        if (bookings.isNotEmpty()) UpcomingBookingsCard(bookings)
    }
}

@Composable
private fun UpcomingBookingsCard(bookings: List<UpcomingBookingItem>) {
    AppCard(
        Modifier
            .fillMaxWidth()
            .flexShrink(0)
            .padding(0.px)
            .gap(0.px),
    ) {
        bookings.forEachIndexed { index, booking ->
            key(booking.id) {
                if (index > 0) UpcomingBookingDivider()
                UpcomingBookingRow(booking)
            }
        }
    }
}

@Composable
private fun UpcomingBookingDivider() {
    Box(
        Modifier
            .fillMaxWidth()
            .boxSizing(BoxSizing.BorderBox)
            .padding(leftRight = 1.cssRem),
    ) {
        HorizontalDivider()
    }
}

@Composable
private fun UpcomingBookingRow(item: UpcomingBookingItem) {
    ListRowButton(item.onClick) {
        UpcomingBookingDate(item)
        Column(
            Modifier
                .flexGrow(1)
                .minWidth(0.px),
        ) {
            TextBlock(
                item.businessName.desc(),
                BodyLargeTextStyle
                    .toModifier()
                    .fontWeight(FontWeight.SemiBold)
                    .margin(0.px)
                    .maxLines(UPCOMING_BOOKING_LINES, UPCOMING_BOOKING_NAME_LINE_HEIGHT),
            )
            TextBlock(
                item.time,
                BodyMediumTextStyle
                    .toModifier()
                    .margin(0.px)
                    .maxLines(UPCOMING_BOOKING_LINES, UPCOMING_BOOKING_TIME_LINE_HEIGHT)
                    .secondary(),
            )
        }
        StatusDot(item.status, item.statusColor)
    }
}

@Composable
private fun UpcomingBookingDate(item: UpcomingBookingItem) {
    Column(
        Modifier
            .minWidth(4.cssRem)
            .flexShrink(0)
            .whiteSpace(WhiteSpace.NoWrap),
    ) {
        TextBlock(
            item.weekday.desc(),
            BodySmallTextStyle
                .toModifier()
                .fontWeight(FontWeight.SemiBold)
                .margin(0.px)
                .secondary(),
        )
        TextBlock(
            item.date.desc(),
            BodyLargeTextStyle
                .toModifier()
                .fontWeight(FontWeight.SemiBold)
                .lineHeight(1.25)
                .margin(0.px),
        )
    }
}

@Composable
private fun <T> ListContent(state: ListState<T>, content: @Composable (List<T>) -> Unit) {
    val errorState = state.errorState
    if (errorState != null) {
        InitialLoadError(errorState.subtitle, errorState.onRetryClick)
    } else {
        state.bannerError?.let { BannerErrorView(it) }
        content(state.items)
    }
}

@Composable
private fun InitialLoadError(message: StringDesc, onRetry: () -> Unit) {
    val banner =
        remember(message, onRetry) { BannerErrorState(text = message, onRetryClick = onRetry) }
    BannerErrorView(banner)
}
