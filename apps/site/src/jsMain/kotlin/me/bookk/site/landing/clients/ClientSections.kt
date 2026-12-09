package me.bookk.site.landing.clients

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.foundation.layout.Row
import com.varabyte.kobweb.compose.ui.Alignment
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.attrsModifier
import com.varabyte.kobweb.compose.ui.modifiers.backgroundColor
import com.varabyte.kobweb.compose.ui.modifiers.borderRadius
import com.varabyte.kobweb.compose.ui.modifiers.borderTop
import com.varabyte.kobweb.compose.ui.modifiers.fillMaxWidth
import com.varabyte.kobweb.compose.ui.modifiers.gap
import com.varabyte.kobweb.compose.ui.modifiers.maxWidth
import com.varabyte.kobweb.compose.ui.modifiers.padding
import com.varabyte.kobweb.silk.components.layout.SimpleGrid
import com.varabyte.kobweb.silk.components.layout.numColumns
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.breakpoint.Breakpoint
import com.varabyte.kobweb.silk.style.toModifier
import dev.icerock.moko.resources.desc.desc
import me.bookk.designsystem.components.ButtonLink
import me.bookk.designsystem.components.ButtonLinkVariant
import me.bookk.designsystem.components.Heading
import me.bookk.designsystem.components.HeadingLevel
import me.bookk.designsystem.components.IconTile
import me.bookk.designsystem.components.MediaFrame
import me.bookk.designsystem.components.MediaPlaceholder
import me.bookk.designsystem.components.StatusLabel
import me.bookk.designsystem.components.StepCard
import me.bookk.designsystem.components.TextBlock
import me.bookk.designsystem.resources.WebLocalization
import me.bookk.designsystem.resources.color.ColorToken
import me.bookk.designsystem.theme.BandTone
import me.bookk.designsystem.theme.BodyLargeTextStyle
import me.bookk.designsystem.theme.BodyMediumTextStyle
import me.bookk.designsystem.theme.SurfaceCardColor
import me.bookk.designsystem.theme.TitleMediumTextStyle
import me.bookk.designsystem.theme.resolve
import me.bookk.designsystem.theme.secondary
import me.bookk.designsystem.theme.webColors
import me.bookk.site.landing.ClosingBand
import me.bookk.site.landing.LandingBand
import me.bookk.site.landing.LandingSection
import me.bookk.site.landing.PersonalKeyDiagram
import me.bookk.site.landing.PrivacyPanel
import me.bookk.site.landing.SectionIntro
import me.bookk.site.landing.SplitBand
import me.bookk.site.landing.SplitIntro
import me.bookk.site.landing.SplitTextColumnStyle
import me.bookk.site.landing.SplitVisualColumnStyle
import me.bookk.site.landing.Statement
import me.bookk.site.landing.TelegramSection
import me.bookk.site.landing.business.SplitSectionStyle
import me.bookk.site.navigation.SiteNavigation
import me.bookk.site.resources.SiteRes
import org.jetbrains.compose.web.css.LineStyle
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.css.px

val ClientStepGridStyle = CssStyle.base {
    Modifier.gap(1.25.cssRem)
}

val BookingsSnippetStyle = CssStyle {
    base {
        Modifier
            .maxWidth(30.cssRem)
            .padding(topBottom = 0.5.cssRem, leftRight = 1.25.cssRem)
            .borderRadius(1.5.cssRem)
            .backgroundColor(SurfaceCardColor.value())
    }
    Breakpoint.MD { Modifier.padding(topBottom = 1.cssRem, leftRight = 2.cssRem) }
}

val SampleBookingRowStyle = CssStyle.base {
    Modifier
        .fillMaxWidth()
        .gap(0.25.cssRem)
        .padding(topBottom = 1.cssRem)
}

val DividedSampleBookingRowStyle = CssStyle.base {
    Modifier.borderTop(1.px, LineStyle.Solid, ColorToken.Divider.resolve(colorMode.webColors()))
}

val PromiseRowStyle = CssStyle.base {
    Modifier
        .fillMaxWidth()
        .gap(1.cssRem)
        .padding(topBottom = 1.5.cssRem)
}

val DividedPromiseRowStyle = CssStyle.base {
    Modifier.borderTop(1.px, LineStyle.Solid, ColorToken.Divider.resolve(colorMode.webColors()))
}

@Composable
fun ClientStepsSection() {
    LandingBand(LandingSection.HOW, BandTone.ALTERNATE) {
        SectionIntro(
            SiteRes.strings.site_how_title.desc(),
            SiteRes.strings.site_clients_how_subtitle.desc(),
        )
        SimpleGrid(numColumns(1, md = 3), ClientStepGridStyle.toModifier()) {
            ClientContent.steps.forEachIndexed { index, step ->
                StepCard(index + 1, step.title, step.description)
            }
        }
    }
}

@Composable
fun ClientPromisesSection() {
    LandingBand(LandingSection.BOOKING, BandTone.ALTERNATE) {
        Row(SplitSectionStyle.toModifier(), verticalAlignment = Alignment.Top) {
            Column(SplitTextColumnStyle.toModifier()) {
                SectionIntro(
                    SiteRes.strings.site_clients_booking_title.desc(),
                    SiteRes.strings.site_clients_booking_subtitle.desc(),
                )
            }
            Column(SplitVisualColumnStyle.toModifier()) {
                ClientContent.promises.forEachIndexed { index, promise ->
                    PromiseRow(promise, isDivided = index > 0)
                }
            }
        }
    }
}

@Composable
private fun PromiseRow(promise: Promise, isDivided: Boolean) {
    val divider = if (isDivided) DividedPromiseRowStyle.toModifier() else Modifier
    Row(
        PromiseRowStyle
            .toModifier()
            .then(divider),
        verticalAlignment = Alignment.Top,
    ) {
        IconTile(promise.icon)
        Column(Modifier.gap(0.375.cssRem)) {
            Heading(promise.title, HeadingLevel.H3, TitleMediumTextStyle.toModifier())
            TextBlock(
                promise.description,
                BodyLargeTextStyle
                    .toModifier()
                    .secondary(),
            )
        }
    }
}

@Composable
fun ClientTelegramSection() {
    TelegramSection(
        SiteRes.strings.site_clients_telegram_title.desc(),
        SiteRes.strings.site_clients_telegram_subtitle.desc(),
        ClientContent.telegramPoints,
        ClientContent.telegramChat,
    )
}

@Composable
fun ClientBookingsSection() {
    SplitBand(
        null,
        BandTone.ALTERNATE,
        text = {
            SplitIntro(
                SiteRes.strings.site_clients_bookings_title.desc(),
                SiteRes.strings.site_clients_bookings_description.desc(),
            )
        },
        visual = { BookingsSnippet(ClientContent.sampleBookings, it) },
    )
}

@Composable
private fun BookingsSnippet(bookings: List<SampleBooking>, modifier: Modifier) {
    Column(
        BookingsSnippetStyle
            .toModifier()
            .then(modifier)
            .attrsModifier { attr("aria-hidden", "true") },
    ) {
        bookings.forEachIndexed { index, booking ->
            SampleBookingRow(booking, isDivided = index > 0)
        }
    }
}

@Composable
private fun SampleBookingRow(booking: SampleBooking, isDivided: Boolean) {
    val divider = if (isDivided) DividedSampleBookingRowStyle.toModifier() else Modifier
    Column(
        SampleBookingRowStyle
            .toModifier()
            .then(divider),
    ) {
        TextBlock(booking.business, TitleMediumTextStyle.toModifier())
        TextBlock(
            booking.details,
            BodyMediumTextStyle
                .toModifier()
                .secondary(),
        )
        StatusLabel(booking.status, booking.statusColor)
    }
}

@Composable
fun AnytimeBookingSection() {
    SplitBand(
        null,
        BandTone.PLAIN,
        text = {
            SplitIntro(
                SiteRes.strings.site_clients_anytime_title.desc(),
                SiteRes.strings.site_clients_anytime_description.desc(),
            )
        },
        visual = {
            MediaPlaceholder(SiteRes.strings.site_media_coming_soon.desc(), MediaFrame.PANEL, it)
        },
    )
}

@Composable
fun ClientPrivacySection() {
    PrivacyPanel(
        SiteRes.strings.site_clients_privacy_title.desc(),
        SiteRes.strings.site_clients_privacy_subtitle.desc(),
        ClientContent.privacy,
        BandTone.PLAIN,
    ) {
        PersonalKeyDiagram(ClientContent.keyFields, it)
    }
}

@Composable
fun LeavingStatement() {
    Statement(
        SiteRes.strings.site_clients_leave_title_start.desc(),
        SiteRes.strings.site_clients_leave_title_accent.desc(),
        SiteRes.strings.site_clients_leave_description.desc(),
        accentOnNewLine = false,
    )
}

@Composable
fun BusinessInviteSection() {
    ClosingBand(
        SiteRes.strings.site_clients_invite_title.desc(),
        SiteRes.strings.site_clients_invite_subtitle.desc(),
    ) {
        ButtonLink(
            SiteRes.strings.site_nav_business.desc(),
            WebLocalization.localize(SiteNavigation.HOME_PATH),
            ButtonLinkVariant.FILLED,
        )
    }
}
